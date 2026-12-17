# Recursion schemes

`eo-schemes` ships two layers. They differ in how a scheme navigates from a node to its children,
and so in which types they serve:

- **Typed — `Schemes`: for recursive types you own.** Navigation goes through a **pattern
  functor** `F` with a `Basis[F, S]`: one layer of the recursive type, with each recursive
  position replaced by a type parameter. You declare the functor; `Basis.derived` and
  `Basis.traverse` write the rest. Algebras match `F`'s constructors by name, so the compiler
  checks their arity and their types. `cata`, `ana` and `hylo` are **fused** at the call site into
  one recursive method, and with the algebra written in place they run as fast as the recursion
  you would write by hand and allocate as little (see [Fusion](#fusion-cata-ana-and-hylo-at-the-call-site)).
  The whole zoo is typed: `cata`, `para`, `zygo`, `mutu`, `histo`, `ana`, `hylo`, `apo`, `futu`,
  `elgot`, and the effectful `cataM` / `paraM` / `histoM` / `hyloM` / `anaM` / `apoM` / `futuM` /
  `elgotM`.
- **Untyped — `Schemes.untyped`: for types that only have a `Plated`.** Navigation goes through
  `PSVec`, the children vector a `Plated[S]` hands out; no pattern functor is needed. This is the
  layer for recursive types you cannot give a pattern functor: third-party trees eo ships a
  `Plated` for (circe `Json`, Spark `DataType` and `Row`, kyo `Structure.Value`, zio-schema
  `DynamicValue`, Spark `VariantVal`), and mutually recursive families derived as one
  `plate[A | B]` (a *Multiplate*), which no single functor describes. It has `cata` / `ana` /
  `hylo`. Children are positional: the combiner indexes child results by position, so an arity
  mismatch is a runtime error, not a compile error. It is never fused: on a shallow tree it runs three to
  five times slower than a fused typed scheme. Choose it because the type has nothing but a
  `Plated`, not for speed. See [Untyped schemes](#untyped-schemes) below. (Before 2.0 these were `Schemes.cata` /
  `ana` / `hylo` / `Coalg`; 2.0 gives those names to the typed schemes.)

The API is stable from 2.0: the 2.x binary-compatibility check covers it, except the `…M` schemes,
which took the `Trampolined[M]` evidence in 2.1 (source-compatible, binary-incompatible). Every
scheme, in both layers, is stack-safe.

`eo-schemes` expresses the recursion schemes **as optics**, so they compose with the rest
of the optic algebra rather than living in a separate world:

| Scheme | Optic | Direction |
|--------|-------|-----------|
| `cata` and the other folds | `Getter[S, A]` | fold an existing `S` to an `A` |
| `ana` and the other builds | `Review[S, Seed]` | build an `S` from a seed |
| `hylo` / `elgot` | `Getter[Seed, A]` (**fused** — no intermediate `S`) | unfold-and-fold in one pass |

Task routing: fold an existing tree → `cata`; build one from a seed → `ana`; unfold-then-fold
without keeping the tree → `hylo`; rewrite a tree *in place* (`S => S`) → **not this module** —
that is `Plated.transform` / `Plated.rewrite` in core.

> **Coming from droste / Matryoshka?** There is no fixpoint wrapper — do not look for `Fix` /
> `Mu` / `Nu`. The recursive type `S` is used directly, beside its pattern functor:

| droste / Matryoshka | `eo-schemes` |
|---------------------|-------------------|
| `Fix[F]` / `Mu[F]` / `Nu[F]` | the recursive type `S` itself — no wrapper |
| `Basis[F, S]` / `Recursive` + `Corecursive` | `Basis[F, S]`, given in `F`'s companion |
| `Algebra[F, A]` — `F[A] => A` | `Unfold.algebra[A, A, F]` — an `Unfold[A, A, F]` |
| `Coalgebra[F, A]` — `A => F[A]` | `Fold.coalgebra[A, F, A]` — a `ForgetFold[A, F, A]` |
| `scheme.cata(alg)` | `Schemes.cata(alg)` — **is** a `Getter[S, A]` |
| `scheme.ana(coalg)` | `Schemes.ana(coalg)` — **is** a `Review[S, A]` |
| `scheme.hylo(alg, coalg)` | `Schemes.hylo(coalg, alg)` — a **fused** `Getter[A, B]` |

Every scheme is stack-safe, so do **not** wrap your algebras in a trampoline or `cats.Eval`
layer of your own — that only adds allocation on top of an engine that is already safe. The pure
schemes recurse directly on the JVM stack while shallower than 512 frames (balanced trees never
leave the fast path), then hand each deeper subtree to a heap machine; the effectful `…M` ones do
the same through `M.flatMap`, handing the rest of the walk to a heap machine driven by
`M.tailRecM` once it would nest too deep, too wide, or too many deferred `flatMap` continuations.
That last case is what keeps `StateT` / `Kleisli` / `ReaderT` over a strict `F` safe: their
`flatMap` defers the continuation into `F`'s frames, so eo hands the walk over instead of nesting
one block of frames per step. The `…M` schemes take a `Trampolined[M]` evidence: `Eval`, `State`,
and the cats transformers over a trampolined `F` satisfy it and keep the original on-stack fast
path; a custom trampolined monad declares an instance. Without it the hand-off above applies. The
guarantee is exactly `M.tailRecM`'s (every cats instance has a stack-safe one). Depths a
hand-written recursion would overflow are fine, and a *non-terminating* coalgebra fails by
exhausting the heap (`OutOfMemoryError`), not by `StackOverflowError`.

## Pattern functors and `Basis`

`Schemes` runs over a **pattern functor**: the recursive type with each recursive
position replaced by a type parameter. You declare the functor; two macros write its `Traverse`
and the `Basis`, how one node splits into one layer and back. Put both in the functor's
companion, so a scheme finds them from the algebra's type alone.

```scala mdoc:silent
import cats.Traverse
import dev.constructive.eo.optics.{Fold, Getter, Review, Unfold}
import dev.constructive.eo.optics.Optic.*   // get, andThen, cross
import dev.constructive.eo.schemes.{Attr, Basis, Schemes}

enum Tree:
  case Leaf(n: Int)
  case Node(l: Tree, r: Tree)

enum TreeF[+A]:
  case LeafF(n: Int) extends TreeF[Nothing]
  case NodeF(l: A, r: A)

object TreeF:
  given Traverse[TreeF] = Basis.traverse
  given Basis[TreeF, Tree] = Basis.derived

import TreeF.{LeafF, NodeF}
```

`Basis.derived` pairs each case of the type with the functor's case of the same name plus `F`
(`Node` with `NodeF`), or of the same name. Paired cases list the same fields in the same order:

- where the type has itself, the functor has `A`;
- where the type builds on itself with type constructors that each have a `Traverse`, the
  functor has the same type with `A` in its place: `List[Tree]` and `List[A]`, but also
  `List[Option[Tree]]`, `Either[String, Tree]` or `(Int, Tree)`;
- every other field has the same type in both.

Anything else is a compile error that names the field. `Basis.traverse` reads the same three
shapes off the functor alone, composing the containers' `Traverse` instances for a nested field.
Both work on enums, sealed traits (case objects included) and a single case class.

A functor with more type parameters is derived at one of them, the way a recursive type with its
own parameters needs:

```scala
enum Expr[N]:
  case Lit(n: N)
  case Add(l: Expr[N], r: Expr[N])

enum ExprF[N, +A]:
  case LitF[N](n: N) extends ExprF[N, Nothing]
  case AddF(l: A, r: A)

object ExprF:
  given [N]: Traverse[[x] =>> ExprF[N, x]] = Basis.traverse
  given [N]: Basis[[x] =>> ExprF[N, x], Expr[N]] = Basis.derived
```

The macros write a class each, as a hand-written instance would be: `projectMap` / `embedMap` are
fused, and `traverse` builds each case with one `mapN`. The derived basis also carries its own
recursive fold and build loops, which every fold (`para`, `zygo`, `mutu`, `histo`) and build
(`apo`, `futu`) over it runs instead of the generic engine, as do `cata` and `ana` called where
`F` is a type parameter: in `SchemesBench` a derived `para` takes about 25% less time than the
same `para` over a hand-written basis (`eoDerivedPara` vs `eoTypedPara`). `cata`, `ana` and `hylo`
go further, fused at the call site: see [Fusion](#fusion-cata-ana-and-hylo-at-the-call-site).

### Writing them by hand

A hand-written `Basis` needs the two directions, `project` and `embed`. It may also override two
fused forms, and should when the schemes are hot:

- `projectMap(s, f)` — `s`'s layer with `f` applied to each child, which every fold builds per
  node. The default projects, then maps: two layers per node instead of one.
- `embedMap(fa, f)` — the node built from `fa` with `f` applied to each child, which every build
  makes per node. The default maps, then embeds: a layer and a node instead of the node alone.

With both, a `cata` allocates one `F[A]` layer per node — what droste's allocates, and the floor
for any `F[A] => A` algebra, which must be handed a layer — and an `ana` one `S` per node beside
its coalgebra's layer. The derived basis overrides both; this is what it writes for `Tree`:

```scala mdoc:compile-only
import cats.{Applicative, Eval, Functor, Traverse}
import dev.constructive.eo.optics.{Fold, Unfold}
import dev.constructive.eo.schemes.Basis

enum Tree:
  case Leaf(n: Int)
  case Node(l: Tree, r: Tree)

enum TreeF[+A]:
  case LeafF(n: Int) extends TreeF[Nothing]
  case NodeF(l: A, r: A)

object TreeF:
  given Traverse[TreeF] with
    def traverse[G[_], A, B](fa: TreeF[A])(f: A => G[B])(using G: Applicative[G]): G[TreeF[B]] =
      fa match
        case l @ LeafF(_) => G.pure(l)
        case NodeF(l, r)  => G.map2(f(l), f(r))(NodeF(_, _))
    def foldLeft[A, B](fa: TreeF[A], b: B)(f: (B, A) => B): B =
      fa match
        case LeafF(_)    => b
        case NodeF(l, r) => f(f(b, l), r)
    def foldRight[A, B](fa: TreeF[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      fa match
        case LeafF(_)    => lb
        case NodeF(l, r) => f(l, Eval.defer(f(r, lb)))

  given Basis[TreeF, Tree] with
    val project = Fold.coalgebra[Tree, TreeF, Tree] {
      case Tree.Leaf(n)    => LeafF(n)
      case Tree.Node(l, r) => NodeF(l, r)
    }
    val embed = Unfold.algebra[Tree, Tree, TreeF] {
      case LeafF(n)    => Tree.Leaf(n)
      case NodeF(l, r) => Tree.Node(l, r)
    }
    override def projectMap[A](s: Tree, f: Tree => A)(using Functor[TreeF]): TreeF[A] =
      s match
        case Tree.Leaf(n)    => LeafF(n)
        case Tree.Node(l, r) => NodeF(f(l), f(r))
    override def embedMap[A](fa: TreeF[A], f: A => Tree)(using Functor[TreeF]): Tree =
      fa match
        case LeafF(n)    => Tree.Leaf(n)
        case NodeF(l, r) => Tree.Node(f(l), f(r))
```


An algebra is an `Unfold.algebra` (`F[A] => A`), a coalgebra a `Fold.coalgebra` (`A => F[A]`) — the
same optics `Basis`'s own `embed` and `project` are. Folds return a `Getter`, builds a `Review`.
(`Basis(project = …, embed = …)` builds a `Basis` from two plain functions when the defaults
will do.)

```scala mdoc:silent
val leafSum = Unfold.algebra[Int, Int, TreeF] {
  case LeafF(n)    => n
  case NodeF(l, r) => l + r
}

// seed d grows a perfect tree of 2^d leaves, each Leaf(1)
val perfect = Fold.coalgebra[Int, TreeF, Int](d => if d <= 0 then LeafF(1) else NodeF(d - 1, d - 1))

val treeSum: Getter[Tree, Int] = Schemes.cata(leafSum)
val grow: Review[Tree, Int] = Schemes.ana(perfect)
```

```scala mdoc
treeSum.get(grow.reverseGet(3))
Schemes.hylo(perfect, leafSum).get(20) // fused: no tree is built
```

| Scheme | Takes | Returns |
|--------|-------|---------|
| `cata(alg)` | `Unfold[A, A, F]` | `Getter[S, A]` |
| `para(alg)` | `Unfold[A, (S, A), F]` — each child's subtree beside its result | `Getter[S, A]` |
| `zygo(aux, alg)` | `Unfold[B, B, F]`, `Unfold[A, (B, A), F]` — a helper fold alongside | `Getter[S, A]` |
| `mutu(f, g)` | `Unfold[A, (A, B), F]`, `Unfold[B, (A, B), F]` — two folds that see each other | `Getter[S, A]` |
| `histo(alg)` | `Unfold[A, Attr[F, A], F]` — each child's whole history of results | `Getter[S, A]` |
| `cataM` / `paraM` / `histoM` | the same, returning `M[A]` (`Monad[M]`) | `Getter[S, M[A]]` |
| `hyloM(coalg, alg)` / `elgotM` | `A => M[F[A]]` (`elgotM`: `A => M[Either[B, F[A]]]`), `Unfold[M[B], B, F]` | `Getter[A, M[B]]` |
| `anaM` / `apoM` / `futuM` | the coalgebra returning `M[…]` | `Review[M[S], A]` |
| `ana(coalg)` | `ForgetFold[A, F, A]` | `Review[S, A]` |
| `apo(coalg)` | `ForgetFold[A, F, Either[S, A]]` — `Left` grafts a finished `S` as is | `Review[S, A]` |
| `futu(coalg)` | `ForgetFold[A, F, Coattr[F, A]]` — `Roll` emits a whole layer at once | `Review[S, A]` |
| `hylo(coalg, alg)` | `ForgetFold[A, F, A]`, `Unfold[B, B, F]` — no `S` built | `Getter[A, B]` |
| `elgot(coalg, alg)` | `A => Either[B, F[A]]` — `Left` ends that branch early | `Getter[A, B]` |

All are stack-safe at any depth. The `…M` schemes take a `Trampolined[M]` evidence (a low-priority
default keeps every call site compiling), recurse on the stack through `M.flatMap` while shallow,
and hand the rest of the walk to a heap walk driven by `M.tailRecM` once it would nest too deep,
too wide, or too many deferred `flatMap` continuations — so they are stack-safe whenever
`M.tailRecM` is (every cats instance, `Eval` included), including the `StateT` / `Kleisli` /
`ReaderT` monads whose `flatMap` defers its continuation into a strict `F`'s frames; in `Id` they
give the pure schemes' results, slower, so call the pure scheme there. They sequence every step and
every algebra call before visiting the next node, so a short-circuiting `M` (`None`, `Left`) stops
the walk at the first failure: no further node is projected, no further seed unfolded. The `M` they
return can be run again (an `Eval` forced twice, a `State` run twice, an `IO` retried): each run
walks from a fresh state. Within one run they are single-shot — a monad that re-runs a
continuation (`List`) is not supported. `Basis.plated` turns a `Basis` into a `Plated[S]`, so the
same type also gets `Schemes.untyped` and core's `Plated.transform` / `rewrite` / `universe`.

Keep algebras as plain values, not `given`s: a given `Unfold` is found by the capability
extensions as a fold over `Unit`, and its read side throws.

### Fusion: `cata`, `ana` and `hylo` at the call site

`Schemes.cata`, `ana` and `hylo` are `inline`: a macro writes each call as one recursive method
over the input, the way the scheme would be written by hand. Each child is a direct call one
level deeper, and at 512 levels the subtree goes to the heap engine, so the fused scheme is as
stack-safe as the rest.

Write the algebra or coalgebra **in place**, as the scheme's argument, and the macro reads it too.
An algebra written as a pattern match (`Unfold.algebra { case … }`) is matched at compile time
against the node the fold has in hand, so the case's binders become the children's results and no
layer is built. A coalgebra written in place has each layer it returns turned straight into the
node (`ana`) or handed to the algebra (`hylo`):

```scala mdoc:silent
val fusedSum: Getter[Tree, Int] = Schemes.cata(Unfold.algebra[Int, Int, TreeF] {
  case LeafF(n)    => n
  case NodeF(l, r) => l + r
})
val fusedCount = Schemes.hylo(
  Fold.coalgebra[Int, TreeF, Int](d => if d <= 0 then LeafF(1) else NodeF(d - 1, d - 1)),
  Unfold.algebra[Int, Int, TreeF] {
    case LeafF(n)    => n
    case NodeF(l, r) => l + r
  },
)
```

```scala mdoc
fusedSum.get(grow.reverseGet(3))
fusedCount.get(20)
```

An algebra kept in a `val` (like `leafSum` above) still runs in the fused method, called on each
layer. An `inline def` returning the algebra counts as written in place. A case the macro cannot
read that way (a nested pattern, a type test) is not an error: the algebra is called on the built
layer for that case.

`cata` and `ana` fuse over a **derived** basis (`Basis.derived`), whose cases pair with the
functor's by name as the macro reads them. Where the call cannot fuse, it falls back one tier at a
time:

| Call site | What runs |
|-----------|-----------|
| derived basis, algebra / coalgebra written in place | fused, no layer built |
| derived basis, algebra / coalgebra in a `val` | fused, the algebra called on each built layer |
| `F` a type parameter (a method generic in the functor), derived basis | the derived basis' own fold / build loops |
| hand-written basis | the generic engine |

`hylo` needs no basis: it fuses whenever `F`'s cases can be read, and runs the generic engine
where `F` is a type parameter.

On a perfect tree of 4 096 leaves (`SchemesTiersBench`), each cell is the average time per call
in microseconds, then the bytes allocated per call (`-prof gc`) in kilobytes (1 KB = 1 000 bytes;
`0 B` is exactly none):

| Scheme | Fused, written in place | Fused, `val` algebra | Hand-written basis (engine) | Plain recursion |
|--------|------|------|------|------|
| `cata` | 19 µs, 0 B | 25 µs, 0 B | 56 µs, 165 KB | 18 µs, 0 B |
| `ana` | 27 µs, 164 KB | 40 µs, 262 KB | 56 µs, 328 KB | 27 µs, 164 KB |
| `hylo` | 19 µs, 0 B | 43 µs, 98 KB | — | 18 µs, 0 B |

Past 512 levels the subtree goes to the heap engine, which costs more per node: on a spine
4 096 levels deep, the fused `cata` takes about 4.5 times plain recursion's time, and still
allocates nothing: each thread reuses the engine's arrays from run to run. A fused scheme
gets its own copy of the heap engine's walk, inlined at the call site: it folds each node with
the algebra matched in place, building no layer of results, and an `Int` result is never boxed.
That is the price of stack safety; the [benchmarks page](../benchmarks/schemes.md) prices every
path on both shapes.

## Recipes

The rest of the classical zoo is one line on top of these:

| Scheme | Recipe |
|--------|--------|
| `dyna` (fused `histo ∘ ana`) | `hylo(coalg, Unfold.algebra[Attr[F, A], Attr[F, A], F](l => Attr(alg.embed(l), l))).get(seed).head` |
| `chrono` (`histo ∘ futu`) | `histo(alg).get(futu(coalg).reverseGet(seed))` |
| `meta` (fold, then unfold the result) | `ana(coalg).reverseGet(cata(alg).get(s))` |
| `coelgot` | `Schemes.untyped.hylo`: its algebra already sees the seed |
| codec (parse, render) | `Optional.conditional(hyloM(layer, embed).get(_).left.map(Conditional.reject), (_, t) => cata(render).get(t))`: see [Recursive codecs](../cookbook/recursive-codecs.md) |
| constructor prism | `basis.prism[Case[S]]`: `S ⇀ Case[S]`, the same optic as `basis.iso.andThen(prism[F[S], Case[S]])` |

For example, `dyna` counts the paths through a staircase without recounting shared steps —
`histo`'s `Attr` keeps every result below a node, so the algebra reads the result two steps down
directly:

```scala mdoc:silent
// seed n: n steps left; the second child is a placeholder the algebra ignores
val stairs = Fold.coalgebra[Int, TreeF, Int](n => if n <= 1 then LeafF(1) else NodeF(n - 1, 0))

val paths = Unfold.algebra[Attr[TreeF, Int], Attr[TreeF, Int], TreeF] {
  case l @ LeafF(n) => Attr(n, l)
  case l @ NodeF(Attr(one, NodeF(Attr(two, _), _)), _) => Attr(one + two, l)
  case l @ NodeF(Attr(one, _), _)                      => Attr(one + 1, l)
}
```

```scala mdoc
Schemes.hylo(stairs, paths).get(30).head
```

## Checking the laws

`eo-schemes-laws` ships `BasisLaws` (`embed(project(s)) == s`, `project(embed(fs)) == fs`,
`projectMap` / `embedMap` agreeing with `project` then `map` / `map` then `embed`) and `SchemesLaws`: the hylo law
(`hylo(coalg, alg)` equals `cata(alg)` of `ana(coalg)`), the degeneration laws — a richer scheme
fed an algebra that ignores its extra is the plain scheme (`para`, `zygo`, `histo` → `cata`;
`apo`, `futu` → `ana`; `elgot` → `hylo`) — and every `…M` scheme in `Id` equal to its pure twin.
Wire them with `discipline.BasisTests` / `SchemesTests` as for `HyloTests` below.


## Untyped schemes

`Schemes.untyped` needs no pattern functor: `Plated[S]` is the **entire** requirement. That makes
it the layer for recursive types you cannot give one: a third-party tree eo already ships a
`Plated` for (the examples below use circe's `Json`, through `eo-circe`'s `Plated[Json]`; Spark,
kyo and zio-schema have theirs), or a mutually recursive family derived as one `Plated` over a
union (a *Multiplate*,
[`plate[Stm | Expr | Var]`](../integrations/generics.md#multiplate-families)). A `Plated` can also
be hand-written as a self-traversal (`Traversal.selfChildren(children, rebuild)`) turned into one
with `.asPlated`, or derived with [`generics.plate[S]`](../integrations/generics.md#plate-s-recursive-self-traversal-plated).

For a recursive type you own, prefer the typed layer: declare the pattern functor, derive its
`Basis`, and the schemes are checked by the compiler and fused. The untyped schemes are never
fused: they run on their own stack-safe engine, three to five times slower than a fused typed
scheme on a shallow tree (see the [benchmarks](../benchmarks/schemes.md), which also price every
path on a deep one).

| droste / Matryoshka | `Schemes.untyped` |
|---------------------|-------------------|
| pattern functor `F[A]` | `PSVec[A]` — the (untyped) children vector |
| `Algebra[F, A]` — `F[A] => A` | `(S, PSVec[A]) => A` — node plus its folded children |
| `Coalgebra[F, A]` | `Coalg[Seed, S]` — `Seed => (PSVec[Seed], PSVec[S] => S)` |

```scala mdoc:silent
import dev.constructive.eo.schemes.Schemes.untyped
import dev.constructive.eo.data.PSVec
import dev.constructive.eo.circe.platedJson  // given Plated[Json]
import io.circe.Json
```

### `cata` — a fold that is a `Getter`

The algebra sees each node plus its already-folded children. Here, sum every number anywhere
in a JSON document:

```scala mdoc:silent
val sumNumbers: Getter[Json, Int] =
  untyped.cata[Json, Int]((node, folded) =>
    node.asNumber.flatMap(_.toInt).getOrElse(0) + folded.toList.sum
  )

val doc = Json.obj(
  "a" -> Json.fromInt(1),
  "b" -> Json.arr(Json.fromInt(2), Json.fromInt(3)),
  "c" -> Json.fromString("ignored"),
)
```

```scala mdoc
sumNumbers.get(doc)
```

Because `cata` is a `Getter`, it composes onto any optic that ends in the recursive type:

```scala mdoc:silent
final case class Payload(label: String, body: Json)
val bodySum: Getter[Payload, Int] =
  Getter[Payload, Json](_.body).andThen(sumNumbers)
```

```scala mdoc
bodySum.get(Payload("p", doc))
```

#### The algebra as an optic — `cata(Unfold)`

The *input* of a fold is itself a citizen of the optic algebra: a pure algebra
`PSVec[A] => A` is an [`Unfold[A, A, PSVec]`](unfold.md) — the build-only/many
optic — and `cata` accepts it directly. The payoff is that algebras can be **assembled
by optic composition** (`Review ∘ Unfold` post-processes each layer's result,
`Unfold ∘ Review` pre-processes each part) before the engine consumes them:

```scala mdoc:silent
// node-blind algebra (counts nodes) carried as a build-only optic …
val sizeAlg = Unfold.algebra[Int, Int, PSVec](kids => 1 + kids.toList.sum)

// … and a per-layer post-processing step composed in front of it
val weighted = Review[Int, Int](_ * 2).andThen(sizeAlg)

val docSize: Getter[Json, Int] = untyped.cata[Json, Int](sizeAlg)
```

```scala mdoc
docSize.get(doc)
```

One caveat: a `PSVec` layer is **node-blind** — the children arrive positionally
with the constructor erased — so a pure `PSVec`-algebra can only express
constructor-independent folds (sizes, counts, child aggregations). Folds that dispatch
on the node (like `sumNumbers` above) use the para-flavored `(S, PSVec[A]) => A`
overload, which stays the primary form on this untyped path — or the typed `Schemes`, whose
`F[A] => A` algebras see the constructor.

### `ana` — an unfold that is a `Review`

A coalgebra maps a seed to its child seeds plus a builder for the node (the canonical anamorphism
shape — children and assembly decided together). It returns a `Review`, so `.reverseGet` runs the
unfold:

```scala mdoc:silent
// seed n builds a right-nested pair tree of depth n, leaves = 1
val buildTree =
  untyped.ana[Int, Json] { n =>
    if n <= 0 then (PSVec.empty[Int], (_: PSVec[Json]) => Json.fromInt(1))
    else (PSVec.of(0, n - 1), (ks: PSVec[Json]) => Json.arr(ks(0), ks(1)))
  }
```

```scala mdoc
buildTree.reverseGet(2)
```

### `hylo` — the fused refold

`hylo` unfolds and folds in one pass, **never building the intermediate structure**. The same
`expand` drives the unfold; `alg` folds the children's results directly:

```scala mdoc:silent
// fused: count the leaves of that same tree, with no Json ever constructed
val countLeaves: Getter[Int, Int] =
  untyped.hylo[Int, Int](
    expand = n => if n <= 0 then PSVec.empty[Int] else PSVec.of(0, n - 1),
    alg = (n, rs) => if n <= 0 then 1 else rs.toList.sum,
  )
```

```scala mdoc
countLeaves.get(2)
countLeaves.get(20)  // stack-safe; no 2^20-node tree is materialised
```

### `cross` — build, then read (structure-preserving)

The core `cross` combinator joins a *build* optic to a *read* optic at their shared middle type.
It is `self.reverse.andThen(that)`: it flips the reversible builder so it reads what it would have
built, then composes. The result is a **full `Optic`**, not a collapsed getter — its read
capability follows the composed carrier (`.get` through a Getter, `.getOption` through a Prism,
`.foldMap` through a Fold), and it works **cross-carrier** via `Morph`. With `ana` and `cata` it
is exactly the **materializing** hylo (`cata ∘ ana` — it *does* build the `S`):

```scala mdoc:silent
val refoldSum = buildTree.cross(sumNumbers) // Optic[Int, Unit, Int, Unit, Direct]
```

```scala mdoc
refoldSum.get(2)
```

`refoldSum` and the fused `countLeaves` compute the same value (the **hylo law**,
`hylo == cata ∘ ana`); the difference is that the fused `hylo` never allocates the intermediate
`Json`, while `ana.cross(cata)` builds it and then folds. Reach for the fused `hylo` when the
intermediate structure is large; reach for `ana` / `cata` / `cross` when you want the
intermediate `S`, or want to drop the schemes into a larger optic pipeline.

`cross` is overloaded (like `andThen`): a trait-member overload composes under a single carrier,
and a `Morph`-bridged overload (same name) composes *across* carriers — overload resolution picks
the right one. So crossing a builder with a **`Fold`** (not just a single-focus getter) bridges
`Direct → Forget` via `Morph` and reads *many* foci from what was built — read-many falls out of
`cross`:

```scala mdoc:silent
import dev.constructive.eo.data.Forget.given
import cats.instances.list.given

// build a List[Int] from a seed, then fold every element
val buildList = Review[List[Int], Int](n => (1 to n).toList)
val sumBuilt = buildList.cross(Fold[List, Int])
```

```scala mdoc
sumBuilt.foldMap[Int](identity)(4) // 1+2+3+4
```

### Checking the hylo law — `eo-schemes-laws`

The hylo law above is not just prose: it ships as a Discipline law in its own published
artifact, so you can pin your coalgebra / algebra pairs against it in your test suite:

```scala
libraryDependencies += "dev.constructive" %%% "eo-schemes-laws" % "@VERSION@" % Test
```

`dev.constructive.eo.schemes.laws.HyloLaws[Seed, S, A]` states the untyped fusion contract:
`hylo(expand, fusedAlg).get(seed) == ana(coalg).cross(cata(alg)).get(seed)`, where the seed
expansion is *derived* from the coalgebra (`coalg(_)._1`) — so the only coherence an instance
asserts is that its `fusedAlg` corresponds to its `alg` over the nodes the coalgebra builds;
an incoherent pair fails the law, which is the point. The Discipline wrapper,
`dev.constructive.eo.schemes.laws.discipline.HyloTests`, is wired like the core `eo-laws`
rule-sets: an abstract class whose `laws` member you override with a `HyloLaws` instance
supplying your `coalg`, `alg`, and `fusedAlg`, then `checkAll` its `hylo` rule-set. You bring
the `Arbitrary[Seed]` — the artifact ships no generators — and the seed generator should
straddle the engine's 512-frame on-stack depth limit so both the recursive fast path and the
heap machine are exercised under the equality. The comparison uses `equals`, so pick a result
type `A` with structural equality (any case class, enum, or primitive).

The artifact is separate from `eo-laws` because its laws quantify over `schemes` types; it also
carries the typed layer's `BasisLaws` / `SchemesLaws` ([above](#checking-the-laws)).
