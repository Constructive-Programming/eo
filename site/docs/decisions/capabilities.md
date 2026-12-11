# Capabilities

The capability traits — `CanGet`, `CanGetOption`, `CanReverseGet`, `CanModify`, `CanFold`,
`CanPut`, `CanModifyF`, `CanPlace`, `CanTransform`, `CanWrite`, `CanRead` — are the **consuming
surface** of eo, living at the top of the package hierarchy (`dev.constructive.eo`)
because they are how most code should *reference* optics:

> **Consume via capability, construct via optic.** A method that *uses* an optic takes the
> weakest capability trait that covers what it does. Concrete optic types (`Lens`, `Prism`,
> `Getter`, …) appear where optics are built and composed.

## Late binding

A capability erases everything about the optic except what the consumer needs — the carrier
`F[_, _]` and the existential leftover `X` are gone, leaving a plain two-to-four-parameter
trait. That makes it a legal, ergonomic `using` parameter, which is what unlocks the pattern
this library was written for: leave the subject type generic, and demand only the evidence.

```scala mdoc:silent
import dev.constructive.eo.*
import dev.constructive.eo.generics.lens

import java.time.{Duration, Instant}

// This function knows NOTHING about the shape of T — only that an
// Instant can be rewritten inside it.
def adjustTimes[T](delta: Duration)(using CanModify[T, Instant]): T => T =
  _.modify[Instant](_.plus(delta))

// Each domain type supplies its own evidence — a derived lens
// IS the capability, so the given can be declared at the
// capability type directly.
case class Meeting(title: String, start: Instant)
given CanModify[Meeting, Instant] = lens[Meeting](_.start)
```

```scala mdoc
val shift = adjustTimes[Meeting](Duration.ofHours(1))
val standup = Meeting("standup", Instant.EPOCH)
shift(standup)
```

The module that defines `adjustTimes` never depends on `Meeting` — new types opt in by
bringing an optic given (or passing one explicitly at the call site with `(using myLens)`).

## Subject-first syntax

Every capability trait ships `inline` extension methods called **directly on the source
value**: `s.modify[A](f)` instead of `optic.modify(f)(s)`. The receiver is the value you hold
(the subject `S`, or the focus `B` / `A` for `CanReverseGet` / `CanPut`), the type argument
names the focus `A`, and the one given in scope for that `(S, A)` pair supplies the optic, so
the call site names no optic at all. They cover derived operations too: `replace`,
`headOption`, `length`, `exists`, `foci` and `transfer`:

```scala mdoc
val delay = Duration.ofHours(1)
standup.modify[Instant](_.plus(delay))
standup.replace[Instant](Instant.EPOCH.plusSeconds(60))
```

### Why it matters: simplicity and multi-focus utility

1. **No throwaway `using` names.** Without subject-first extensions, every consuming method has
   to invent a local identifier (`using cm: CanModify[T, Instant]`) solely to flip the receiver
   and write `cm.modify(f)(t)`. With the extension syntax, the `using` clause stays anonymous
   evidence — `(using CanModify[T, Instant])` — and the body calls the operation on the value:
   `t.modify[Instant](f)` or `t.replace[Instant](x)`.
2. **Direct value operations when evidence is in scope.** At call sites where capability givens
   are already in scope, you act on the value directly (`s.modify[A](_ + x)`, `s.replace[A](x)`,
   `s.get[A]`) without naming an optic or calling `summon`.
3. **Unambiguous multi-focus operations on the same `S`.** Because capabilities are keyed by
   `(S, A)`, a single subject `S` routinely has several capability givens in scope at once — one
   per focus type `A`. The receiver `s` pins `S` and the type argument `[A]` pins `A`, so a
   function that coordinates several foci of the same generic `T` selects each capability inline
   by its focus type:

```scala mdoc:silent
given CanGet[Meeting, String] = lens[Meeting](_.title)
given CanGet[Meeting, Instant] = lens[Meeting](_.start)

def reschedule[T](newTitle: String, delta: Duration)(t: T)(using
    CanGet[T, String],
    CanModify[T, Instant],
): (String, T) =
  (t.get[String], t.modify[Instant](_.plus(delta)))
```

```scala mdoc
reschedule("retro", Duration.ofMinutes(30))(standup)
```

4. **Zero overhead.** Every extension is `inline` (the two-type-parameter operations `foldMap`,
   `modifyF` and `transfer` route through `AnyVal` partially-applied wrappers with
   `inline def apply`, so the second type parameter `M` / `G[_]` / `C` is inferred from the
   lambda without boxing), expanding straight to the underlying capability call at compile time.

| Capability | Subject-first extensions | Polymorphic variant |
|---|---|---|
| `CanGet[S, A]` | `s.get[A]` | — |
| `CanGetOption[S, A]` | `s.getOption[A]` | — |
| `CanReverseGet[T, B]` | `b.reverseGet[T]` | — |
| `CanModify[S, A]` | `s.modify[A](f)`, `s.replace[A](a)` | `s.modifyP[T, A, B](f)`, `s.replaceP[T, A, B](b)` |
| `CanFold[S, A]` | `s.foldMap[A](f)`, `s.headOption[A]`, `s.length[A]`, `s.exists[A](p)`, `s.foci[A]` | — |
| `CanPut[T, A]` | `a.put[T](f)` | `a.putP[T, B](f)` |
| `CanModifyF[S, A, C]` | `s.modifyF[A](f)` | `s.modifyFP[T, A, B](f)` |
| `CanPlace[T, B]` | `t.place[B](b)`, `t.transfer[B](f)` | — |
| `CanTransform[T, D, B]` | `t.transform[B](f)` | `t.transformP[D, B](f)` |
| `CanWrite[S, E, A]` | `s.write[E, A](f)` | — |
| `CanRead[S, E, A]` | `s.read[E, A]` | — |

### Every extension, by example

Each block below brings the optic givens once; after that, every call is made on a plain value.
A lens and an optional on an `Order`:

```scala mdoc:silent
import dev.constructive.eo.optics.{Iso, Lens, Optional, SimpleLens, Traversal}

case class Order(id: String, qty: Int, note: Option[String])

given Lens[Order, Int] = Lens[Order, Int](_.qty, (o, q) => o.copy(qty = q))
given Optional[Order, Order, String, String] =
  Optional[Order, Order, String, String](o => o.note.toRight(o), (o, n) => o.copy(note = Some(n)))

val order = Order("A-1", 2, None)
val gift = Order("A-2", 1, Some("gift wrap"))
```

```scala mdoc
order.get[Int]
order.modify[Int](_ + 1)
order.replace[Int](5)
order.modifyF[Int](q => Option.when(q > 1)(q - 1))
order.getOption[String]
gift.getOption[String]
gift.modify[String](_.toUpperCase)
order.replace[String]("rush") // no note: a miss leaves the order unchanged
```

The fold operations, on every element of a `Vector` through `Traversal.each`:

```scala mdoc:silent
given Traversal[Vector[Long], Vector[Long], Long, Long] = Traversal.each

val sizes = Vector(3L, 10L, 7L)
```

```scala mdoc
sizes.foldMap[Long](identity)
sizes.headOption[Long]
sizes.length[Long]
sizes.exists[Long](_ > 9)
sizes.foci[Long]
sizes.modify[Long](_ * 2)
```

The build direction starts from the focus: `b.reverseGet[T]` builds a `T`, and `a.put[T](f)`
builds one from `f(a)`. An iso has both:

```scala mdoc:silent
case class Celsius(degrees: Double)

given Iso[Celsius, Double] = Iso[Celsius, Celsius, Double, Double](_.degrees, Celsius(_))
```

```scala mdoc
Celsius(21.5).get[Double]
21.5.reverseGet[Celsius]
21.5.put[Celsius](_ + 1)
```

`place`, `transfer` and `transform` write into an already-built `T`. They have no derived given
(see the matrix below), so the evidence is built once with `CanPlace.from` / `CanTransform.from`.
`SimpleLens.transformEvidence` supplies the lens's split as the `T`-side evidence they need:

```scala mdoc:silent
import dev.constructive.eo.optics.SimpleLens.transformEvidence

given firstOf: SimpleLens[(String, Int), String, Int] = Lens.first
given CanPlace[(String, Int), String] = CanPlace.from(firstOf)
given CanTransform[(String, Int), String, String] = CanTransform.from(firstOf)
```

```scala mdoc
("draft", 1).place[String]("final")
("draft", 1).transfer[String]((n: Int) => s"v$n")(2)
("draft", 1).transform[String](_.toUpperCase)
```

The polymorphic variants (`modifyP`, `replaceP`, `putP`, `modifyFP`, `transformP`) take every
type parameter explicitly, for optics that change the type they write. The fallible pair,
`s.write[E, A](f)` and `s.read[E, A]`, has its own examples in
[Writes that can fail](#writes-that-can-fail-canwrite).

## The capability × family matrix

Every concrete optic class **implements** its capabilities directly, so a capability call on
a Lens, Prism, Getter, … dispatches straight into the same fused method a direct call uses —
no wrapper, no allocation (see [Benchmarks](../benchmarks/capability-dispatch.md)). Optics that
implement no capability directly — results of generic composition, and the concrete
`Traversal` class, which declares no capability mixins yet — are served by a **derived
given** in each capability's companion instead — a thin wrapper delegating to the same
extension methods.

Reading one focus is folding it: `CanGet` and `CanGetOption` both extend `CanFold`, with a
`foldMap` derived from `get` / `getOption` (a miss folds to `Monoid.empty`). So every
single-focus optic serves `CanFold` through its read capability, and a consumer holding a
`CanGet[S, A]` can call `foldMap`, `headOption`, `exists`, … on it. A query for
`CanFold[S, A]` still searches only `CanFold`'s own companion, so the subtyping adds no
ambiguity.

| Capability | Operations | Lens | Iso | Prism | Optional | Traversal | Getter | AffineFold | Fold | Review | Modify |
|---|---|---|---|---|---|---|---|---|---|---|---|
| `CanGet[S, A]` | `get` | ● | ● | | | | ● | | | | |
| `CanGetOption[S, A]` | `getOption` | | | ● | ● | | | ● | | | |
| `CanReverseGet[T, B]` | `reverseGet` | | ● | ● | | | | | | ● | |
| `CanModify[S, A]`¹ | `modify`, `replace` | ● | ● | ● | ● | ○ | | | | | ● |
| `CanFold[S, A]` | `foldMap`, `headOption`, `length`, `exists`, `foci` | ● | ● | ● | ● | ○ | ● | ● | ● | | |
| `CanPut[T, A]`¹ | `put` | | ○ | | | | | | | ○ | |
| `CanModifyF[S, A, C]`¹ ³ | `modifyF` | ● | ● | ● | ● | ○ | | | | | ● |
| `CanPlace[T, B]` | `place`, `transfer` | ²| | | | | | | | | |
| `CanTransform[T, D, B]` | `transform` | ² | | | | | | | | | |

● implemented by the concrete class (hot path) · ○ derived given (wrapper) ·
¹ monomorphic alias; the polymorphic trait carries a `P` suffix (`CanModifyP[S, T, A, B]`, …) ·
² no derived given — these two need `T`-side evidence over the optic's existential `X`, so
they are constructed explicitly: `CanPlace.from(myLens)`. ·
³ `C` is the constraint the optic needs on the effect `G`, inferred from the carrier:
`Functor` (Lens), `Invariant` (Iso), `Applicative` (Prism, Optional, Traversal),
`Distributive` (Modify).

### One effectful modify, gated by what the optic needs

`CanModifyF[S, A, C]` is **contravariant** in `C`. A lens needs only `map` to rewrite its
focus, so it derives `CanModifyF[S, A, Functor]`; a prism must hand back the untouched `S` on
a miss (`pure`) and a traversal must combine its foci (`map2`), so they derive
`CanModifyF[S, A, Applicative]`. Because `Applicative extends Functor`, contravariance makes
`CanModifyF[S, A, Functor] <: CanModifyF[S, A, Applicative]` — a consumer names the effects
it will use, and every optic that needs no more than that qualifies:

```scala
// Any optic that can be rewritten under an Applicative effect: lens, prism, traversal, …
def bump[S](s: S)(using cm: CanModifyF[S, Int, Applicative]): Option[S] =
  cm.modifyF[Option](n => Option(n + 1))(s)

// Only optics that need no more than map: lenses and isos.
def relabel[S, G[_]: Functor](s: S, f: String => G[String])(using CanModifyF[S, String, Functor]): G[S] =
  s.modifyF[String](f)
```

At the call site `s.modifyF[A](f)` infers `C` from the optic in scope, so a lens accepts an
effect that is only a `Functor`, while a prism asks for an `Applicative`.

`CanFold.foci` returns the plain `List[A]` of visited foci, in traversal order. On a raw
`Optic` the same operation is spelled `all` — an alias of `foci`, available on any carrier
with a `ForgetfulFold` instance.

### Writes that can fail: `CanWrite`

`CanWrite[S, E, A]` is the capability of a fallible optic (see
[Writes that can fail](../optics/conditional.md#fallible-optics)): an alias of
`CanModifyP[S, Conditional[E, S], A, Conditional[E, A]]`, so any fallible optic in scope provides it.
`s.write[E, A](f)` returns the new `S`, or the `Rejection` saying why the write was refused;
`f` may itself refuse by returning `Conditional.reject(e)`.

```scala mdoc:silent
import dev.constructive.eo.data.Conditional
import dev.constructive.eo.optics.{ConditionalOptional, Optional}

def rename[T](t: T, label: String)(using CanWrite[T, String, String]): Conditional[String, T] =
  t.write[String, String](_ => label)

case class Tag(label: String)
given ConditionalOptional[Tag, String, String] = Optional.conditional[Tag, String, String](
  t => Right(t.label),
  (t, l) => if l.isEmpty then Conditional.reject("empty label") else t.copy(label = l),
)
```

```scala mdoc
rename(Tag("draft"), "final")
rename(Tag("draft"), "")
```

`CanRead[S, E, A]` is its read twin, provided by the same optics:
`s.read[E, A]` returns `Some(a)`, the `Rejection` saying why the focus
cannot be read, or `None` when a lenient optic finds no focus (see
[Reading the reason](../optics/conditional.md#reading-the-reason-read)).

```scala mdoc:silent
def describe[T](t: T)(using CanRead[T, String, Int]): String =
  t.read[String, Int].fold(_.toChain.toList.mkString("; "), _.fold("no port")(n => s"port $n"))

case class Listener(port: String)
given ConditionalOptional[Listener, String, Int] = Optional.conditional[Listener, String, Int](
  l => l.port.toIntOption.toRight(Conditional.reject(s"not a number: ${l.port}")),
  (_, n) => Listener(n.toString),
)
```

```scala mdoc
describe(Listener("8080"))
describe(Listener("junk"))
```

## Coherence: one optic given per `(S, A)`

A capability is keyed by its type parameters only — *which* optic backs it is erased. Treat
capability evidence like any other typeclass:

- **Keep one optic given per `(S, A)` pair in scope.** Two same-typed foci
  (`Person(name: String, alias: String)`) cannot be told apart by `CanModify[Person, String]`;
  wrap such foci in distinct types, or pass the optic explicitly at the call site.
- **Don't split what must agree.** `(using g: CanGet[T, Int], m: CanModify[T, Int])` gives no
  guarantee both came from the same optic. A read-then-write method should demand one
  `CanModify` — its `modify` observes and rewrites in a single pass.

## Writing your own capability-gated methods

If you take an `Optic[…, F]` and a typeclass on `F` in the same signature, put the **optic
first, in the same `using` clause**:

```scala
def render[T, T2, B, F[_, _]](t: T)(using
    o: Optic[T, T2, Json, B, F],  // pins F …
    acc: Accessor[F],             // … before the gate is searched
): Doc = ???
```

Same-clause parameters resolve left to right, so the optic pins the carrier before
`Accessor[F]` is looked up. A context bound (`F[_, _]: Accessor`) desugars — since Scala 3.6
— to a clause placed *before* the explicit one, searching `Accessor[F]` while `F` is still
free: with more than one instance in scope it fails with a misleading error. (Or skip the
issue entirely: take `CanGet[T, Json]` and let the library do this for you.)

## Cats containers as capability evidence

The optic companions derive lawful optics straight from cats typeclasses — as
**constructors, not givens**. A cats container admits several lawful optics at once
(the whole-container traversal, a positional lens, a slot traversal, a grate), so no
single one can be THE canonical given for its `(F[A], A)` pair. You pick the optic you
mean and declare the given in your own scope — exactly the
[coherence rule](#coherence-one-optic-given-per-s-a), with the choice where it belongs.

| cats class | constructor | optic | capabilities |
|---|---|---|---|
| `Traverse[F]` | `Traversal.each` | `Traversal` over the elements | `CanModify` + `CanFold` |
| `Functor[F]` | `Modify.functor` | write-only `Modify` (`= F.map`) | `CanModify` |
| `Foldable[F]` | `Fold[F, A]` | read-only `Fold` | `CanFold` |
| `Bitraverse[F]` | `Traversal.first` / `second` / `both` | `Traversal` over one slot (or every `A` of an `F[A, A]`) | `CanModify` + `CanFold` |
| `Representable[F]` | `Lens.representable(r)` | lawful `Lens` at ONE representation point | `CanGet` + `CanModify` + `CanFold` |
| `Representable[F]` | `Indexed.representable(r)` / `representableP(r)` | fixed-index tabulation with `X = Unit`, monomorphic / polymorphic | full-grid rebuilds; dedicated indexed operations, not generic capability seams |

`Indexed` has dedicated indexed operations; its inclusion above
does not imply generic `Can*` derivations or classical-family composition
bridges; see [Composing Indexed optics](../optics/multifocus.md#composing-indexed-optics).

For the capability-backed constructors, two ways to turn one into evidence — bind it as an optic given (the
capability derivations do the rest), or skip optics entirely with a direct capability
instance (the `Can*` traits are SAM-convertible):

```scala mdoc
import dev.constructive.eo.*
import dev.constructive.eo.optics.{Lens, Traversal}

def bump[S](s: S)(using CanModify[S, Int]): S = s.modify[Int](_ + 1)

locally {
  given Traversal[List[Int], List[Int], Int, Int] = Traversal.each
  bump(List(1, 2, 3))
  List(1, 2, 3).modify[Int](_ + 10)
  List(1, 2, 3).replace[Int](0)
}

locally {
  given CanModify[Vector[Int], Int] = f => _.map(f) // direct instance, no optic
  bump(Vector(1, 2))
}

// The positional Lens no whole-container bridge can produce — one point of a function:
val atK = Lens.representable[[x] =>> String => x, Int](using summon)("k")
atK.replace(99)((_: String).length)("k")

atK.replace(99)((_: String).length)("other") // siblings survive
```

Two bridges are left for the reader:
`Applicative` ⇒ `CanReverseGet` — `pure` is `reverseGet`, but ship it as a *direct*
capability given, not a `Review` optic given, or it ambiguates against any element
optic on the same container — and the more interesting `Comonad`/Review dual:
`extract` is a lawful direct `CanGet`, though `extract` + `map` is NOT a lawful Lens
on any multi-position container.

## When not to use capabilities

In a hot inner loop where the optic is statically known, call the concrete optic directly —
the fused members and `inline` composition are the fastest path, and a capability bound
through the *derived given* pays a per-summon wrapper. On concrete optics the capability
methods **are** the fused members, so ordinary API seams lose nothing. Numbers:
[capability dispatch benchmarks](../benchmarks/capability-dispatch.md).
