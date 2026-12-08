# Concepts

eo unifies every optic family behind one trait:

```scala
trait Optic[S, T, A, B, F[_, _]]:
  type X
  def to:   S      => F[X, A]
  def from: F[X, B] => T
```

Every family — Lens, Prism, Iso, Optional, Modify, Getter, Fold,
Traversal — is a specialisation of this shape differing only in
the **carrier** `F[_, _]`. Composition crosses families by
morphing from one carrier to another rather than hand-rolling
`.andThen` overloads for every pair.

## Existential vs. profunctor encoding

The classical profunctor presentation quantifies *universally*
over a profunctor:

```scala
type Optic[S, T, A, B] = [P[_, _]] => Profunctor[P] ?=> P[A, B] => P[S, T]
```

Each optic is a polymorphic method. Every call site re-runs the
profunctor argument through the universal quantifier.

The **existential** presentation flips the quantifier: a carrier
`F[_, _]` and an existential witness `X` are *exposed* rather
than quantified over. The optic is then a plain pair of
functions:

```scala
(S => F[X, A], F[X, B] => T)
```

Written as a value — not a method. That one shift has three
consequences:

1. **Every optic is a plain `trait` instance.** No polymorphic
   method invocation at the call site, no inlining-visible
   typeclass dispatch through a forall.
2. **The carrier exposes capability.** Whether you can `get`
   depends on whether `F` has an `Accessor[F]` — not on an
   abstract ProfunctorThing. One capability typeclass per
   operation, one instance per carrier.
3. **Cross-family composition is a bridge problem, not a
   polymorphism problem.** Lens → Optional composition comes
   from a `Composer[Tuple2, Affine]` value, not from cleverness
   in the Optic trait itself.

Coming from the profunctor world, the reflexes to *unlearn*: do not
search for `Strong` / `Choice` / `Wander` constraints,
`P[A, B] => P[S, T]` lifts, or `Each` / `At` / `Ix` *typeclasses* —
none exist here. (`Each` / `Index` / `At` do exist by name, but as
plain constructor objects returning ordinary optics — nothing to
instance.) The capability typeclasses on the carrier replaced the profunctor
constraints (one per operation — the table below), and a
`Composer[F, G]` is an ordinary value you write once per carrier
pair, not framework plumbing. Supplying those instances is the
*whole* cost of adding a new optic kind;
[Extensibility](extensibility.md) walks through it end to end.

## Carriers

A carrier `F[_, _]` answers: "what shape does the *middle* of
this optic have?"

| Carrier         | Shape                                          | Family                 |
|-----------------|------------------------------------------------|------------------------|
| `Direct`        | `A` — identity; no leftover (forgetful functor) | `Iso`, `Getter`, `Review` |
| `Tuple2`        | `(X, A)` — both halves always present          | `Lens`                 |
| `Either`        | `Either[X, A]` — branch present or absent      | `Prism`                |
| `Affine`        | `Either[Fst[X], (Snd[X], A)]`                  | `Optional`, `AffineFold` |
| `MultiFocus[F]` | `(X, F[A])` — leftover and container focus vector | container traversal and aggregation; `PSVec` backs `Traversal.each` and `two` / `three` / `four` — see [MultiFocus](multifocus.md) |
| `GlassF[I]` | `(context: X, values: I => A)` — leftover and fixed-index tabulation | [Indexed](indexed.md); `Indexed.Grate` and `Indexed.PGrate` specialize `X = Unit` for monomorphic and polymorphic optics respectively |
| `Forget[F]`     | `F[A]` — an `F`-layer with no leftover         | `Fold` (read-only, `F: Foldable`), `Unfold` (build-only, `embed: F[B] => T`) |
| `ModifyF`       | `(Fst[X], Snd[X] => A)`                        | `Modify`               |

What a carrier supports is *exactly* what its typeclass
instances provide:

| Typeclass                            | Unlocks on `Optic[…, F]`                 |
|--------------------------------------|------------------------------------------|
| `Accessor[F]`                        | `.get(s)`                                 |
| `ReverseAccessor[F]`                 | `.reverseGet(b)`                          |
| `ForgetfulFunctor[F]`                | `.modify(f)`, `.replace(b)`               |
| `ForgetfulApplicative[F]`            | `.put(f)`                                 |
| `ForgetfulTraverse[F, C]`            | `.modifyF[G]` for any `G` with `C[G]`     |
| `ForgetfulFold[F]`                   | `.foldMap[M](f)`, `.all(s)`               |
| `AssociativeFunctor[F, X, Y]`        | `.andThen(other)` under the same `F`      |
| `Composer[F, G]`                     | cross-carrier `.andThen` bridge `F → G`   |
| `Morph[F, G]`                        | picks the morph direction for `.andThen`  |

One optic trait, one instance per operation per carrier. Adding
a new carrier means supplying the typeclass instances the
operations it wants to support need — not rewriting `Optic` or
the existing families.

One **standalone** type — the circe-specific `JsonTraversal` —
deliberately sits *outside* the Optic trait: it has no need for
`AssociativeFunctor`, and [extending as little as you
need](extensibility.md) is cheaper than fabricating trait members
you won't use. (`Review` once sat outside too, on the grounds that
"a pure builder has no `to`" — but with source `Unit` the read side
is exactly as vestigial as `Getter`'s write side, so it was folded
in as a full `Optic`; `Unfold` followed the same pattern on the
many rung.)

## Composition

### Same-carrier: `Optic.andThen`

When two optics share `F`, `Optic.andThen` composes them under
that carrier:

```scala mdoc:silent
import dev.constructive.eo.optics.Lens

case class Address(street: String)
case class Person(address: Address)

val personAddress =
  Lens[Person, Address](_.address, (p, a) => p.copy(address = a))
val addressStreet =
  Lens[Address, String](_.street, (a, s) => a.copy(street = s))

val streetL = personAddress.andThen(addressStreet)
```

Both pieces live in `Tuple2`; `.andThen` requires
`AssociativeFunctor[Tuple2, X, Y]`, which is defined globally
for any `X, Y`.

### Cross-family: `.andThen` across carriers

The point of the implicit morph layer is that cross-carrier
composition reads *exactly* like same-carrier composition. You
write the same `.andThen(inner)` whether `inner` shares your
carrier or not — there is no `.morph`, no lift, no carrier
annotation, no "which direction" decision at the call site. A
Lens-then-Optional chain looks the same as a Lens-then-Lens
chain, and the result type is inferred to whichever carrier the
two ends bridge into. The seam exists only in the implicit
search, never in the surface syntax:

```scala mdoc:silent
import dev.constructive.eo.optics.Optional

case class Maybe(flag: Option[String])
case class Wrapped(maybe: Maybe)

val mainOnly = Optional[Maybe, Maybe, String, String](
  getOrModify = m => m.flag.filter(_.startsWith("M")).toRight(m),
  reverseGet  = { case (m, s) => m.copy(flag = Some(s)) },
)

val wrappedMaybe =
  Lens[Wrapped, Maybe](_.maybe, (w, m) => w.copy(maybe = m))

// The Lens (Tuple2) and the Optional (Affine) compose directly;
// cross-carrier `.andThen` summons `Morph[Tuple2, Affine]`, which
// in turn picks up `Composer[Tuple2, Affine]` and lifts the Lens
// into the Affine carrier so the result is an `Optic[..., Affine]`.
val mainStreet = wrappedMaybe.andThen(mainOnly)
```

`Composer[Tuple2, Affine]` is one of the stdlib instances;
[`dev.constructive.eo.data.Affine`](https://javadoc.io/doc/dev.constructive/eo_3/latest/api/eo/data/Affine$.html)
ships it. Other bridges: `Tuple2 → ModifyF`, `Tuple2 →
MultiFocus[F]`, `Either → Affine`, `Either → MultiFocus[F]`,
`Affine → MultiFocus[F]`, `Direct → Tuple2`, `Direct →
Either`, `Direct → MultiFocus[F]`.

The transitive `Composer.chainViaTuple2` given lets you hop
across two bridges using `Tuple2` as the fixed intermediate.
`Morph`'s four instances (`same`, `leftToRight`, `rightToLeft`,
and the low-priority `bothViaAffine`) are what let `.andThen`
auto-select the morph direction from the available `Composer`s
between `F` and `G`. `bothViaAffine` fills the gap for pairs
that have no direct bridge in either direction — a Prism
(`Either`) composed with a Lens (`Tuple2`), for instance — by
lifting both sides into `Affine`, which both carriers reach.

All of that resolution happens during implicit search at compile
time and collapses to a single composed `Optic` value — so from
the caller's side the carrier is an implementation detail the
compiler reconciles, not a concept they have to track. Adding a
new carrier that ships the right `Composer` bridges makes it
compose with everything reachable through the lattice, again with
no change to call sites. That is the whole payoff of treating
composition as a bridge problem (consequence 3 of the
[existential encoding](#existential-vs-profunctor-encoding)): the
ergonomics of one carrier, extended across all of them.

### Composition lattice

Every edge below is a shipping `Composer[F, G]` given; solid
arrows are tier-1 atomic bridges, dashed arrows are tier-2
transitive derivations via `Composer.chainViaTuple2`. `ModifyF`
is the only true sink — no outbound `Composer`. `MultiFocus[F]`
is near-terminal: its only outbound bridges are `→ ModifyF`
(write) and a restricted `→ Forget[F]` read-only escape
(`multifocus2forget`, available only when `T = Unit`) — so
chains effectively land there last.

```mermaid
flowchart LR
  Direct --> Tuple2
  Direct --> Either
  Direct --> MFocus["MultiFocus[F]"]
  Direct --> ForgetF["Forget[F]"]
  Tuple2 --> Affine
  Tuple2 --> ModifyF
  Tuple2 --> MFocus
  Either --> Affine
  Either --> MFocus
  Affine --> MFocus
  ForgetF --> MFocus
  MFocus --> ModifyF
  MFocus -.->|read-only, T=Unit| ForgetF
  Direct -.->|chainViaTuple2| Affine
  Direct -.->|chainViaTuple2| ModifyF
  Direct -.->|chainViaTuple2| MFocus
  ModifyF:::sink
  classDef sink stroke-dasharray: 0,stroke-width:2px,fill:#eef
```

`Forget[F]` has one outbound bridge (`→ MultiFocus[F]`) and two
inbound: `Direct → Forget[F]` (`direct2forget`, for
`F: Applicative: Foldable` — `pure` lifts the read side, a
singleton pick closes the build side, which `Unfold` chains
exercise) and the restricted `MultiFocus[F] → Forget[F]`
(the `T = Unit` read-only escape). Chains otherwise reach it via
`Fold` / `Unfold` at construction time.
`MultiFocus[F]` retains the container traversal and aggregation
branches of the historical consolidation. `Indexed` also extends
`Optic`, but changes the index under composition to `(I, J)` and
the existential context to `(outer.X, I => inner.X)`. It therefore
uses its own `andThen`, not a same-carrier `AssociativeFunctor`.
No generic classical-family Glass bridges are installed, and
Unit-context composition normalization remains open.

## Writes that can fail

Some writes can be refused: an encoder rejects a value, a path is
missing from the document, a validation fails. eo puts the failure
in the optic's result types, not in a new carrier: a carrier wraps
the focus, never the rebuilt source, so a failing rebuild can only
live in `T`. A fallible
optic is an ordinary `Optional` whose `T` and `B` are
`Conditional[E, _]`:

```scala
type ConditionalOptional[S, A, E] = Optional[S, Conditional[E, S], A, Conditional[E, A]]
```

`Conditional[E, T]` is either the written `T` itself or a `Rejection`
carrying one or more failures `E`. A successful write returns its
value unboxed (`T` is a subtype of `Conditional[E, T]`), so a plain
`A => A` is a valid write function and only a refusal allocates.

The carrier stays `Affine`, and both of its arms already fit:

- a **miss** passes its `T` through. A *lenient* miss passes the
  source through, as any `Optional` does; a *strict* miss passes a
  `Rejection` saying why the focus was not found. `ConditionalMode.Strict`
  / `ConditionalMode.Lenient` name the two choices.
- a **hit** rebuilds through `rebuild(m, b)`, which may return a
  `Rejection`. A focus `b` that is already a rejection (the caller's
  function or an inner optic refused) is returned unchanged
  (`Conditional.rebuildWith`).

Because an inner fallible optic's `T` is exactly the outer's `B`,
two fallible optics chain through the ordinary fused `andThen`. A
total optic joins a chain with `.conditional[E]`, which keeps its reads
and lets its write pass a rejection through:

```scala mdoc:silent
import dev.constructive.eo.data.Conditional

case class Shelf(stock: Int)

val stockL = Lens[Shelf, Int](_.stock, (s, n) => s.copy(stock = n))
val nonNegative = Optional.conditional[Int, Int, String](
  n => Right(n),
  (_, n) => if n < 0 then Conditional.reject(s"negative stock: $n") else n,
)

val shelfStock = stockL.conditional[String].andThen(nonNegative)
```

```scala mdoc
shelfStock.modify(_ - 3)(Shelf(5))
shelfStock.modify(_ - 9)(Shelf(5))
```

A traversal's `.conditional[E]` is all-or-nothing: if any focus is
refused, the write is one `Rejection` carrying every refusal, and
no partially written source is built.

A read therefore has three outcomes, all on the plain `Affine`
carrier:

| Read | Carrier value | Every write returns |
|------|---------------|---------------------|
| the focus | `Hit` | the rebuilt source, or the rebuild's rejection |
| no focus, lenient | `Miss(s)` | the source, unchanged |
| no focus (strict), or a focus that does not read | `Miss(rejection)` | that rejection |

A focus that is there but does not read (corrupt data, a value the
codec cannot decode) is a rejection in *either* mode: `ConditionalMode`
governs absence only, so a lenient optic never passes corrupt data
through.

### Builds that can fail

A rebuild that needs no context is a *build*: a prism's
`reverseGet`. `Prism.conditional` makes a prism whose read is partial
and whose build can refuse — the shape of a codec whose decode and
encode may both fail:

```scala mdoc:silent
import dev.constructive.eo.optics.Prism

val port = Prism.conditional[String, Int, String](
  s => s.toIntOption.filter(n => n >= 0 && n <= 65535).toRight(Conditional.reject(s"not a port: $s")),
  n => if n >= 0 && n <= 65535 then n.toString else Conditional.reject(s"out of range: $n"),
)
```

```scala mdoc
port.getOption("8080")
port.reverseGet(70000)
```

No round trip is assumed: a fallible optic's two directions need
not invert each other, so the laws (`ConditionalWriteLaws`) compare
written sources only, never a value read back with the value
written.

### Replace is a partial put

`replace` (and `modify`) write only where the focus reads. On a
source whose focus does not read they return the read's rejection:

```scala mdoc:silent
case class Server(port: String)

val portField = Lens[Server, String](_.port, (s, p) => s.copy(port = p)).conditional[String]
val serverPort = portField.andThen(port)
```

```scala mdoc
serverPort.replace(81)(Server("80"))
serverPort.replace(81)(Server("junk"))
```

To write over whatever is there, build first, then write with the
optic that addresses the focus. A refused build is a rejected
focus, which the outer optic returns as is:

```scala mdoc
portField.replace(port.reverseGet(81))(Server("junk"))
portField.replace(port.reverseGet(-1))(Server("junk"))
```

This is the same split as an Elgot algebra in the recursion
schemes (`Schemes.elgotM`): the read is a coalgebra that can stop
early with the final answer (a miss, which may be a failure), and
the rebuild is an algebra whose result can fail. A stopped read
keeps no address to write to; the address belongs to the optic one
step out.

## Why the existential encoding suits an eager language

The profunctor encoding and the existential encoding describe the
same optics — the choice between them is really a choice about
*when binding happens*, and that lands very differently on a lazy
runtime than on an eager one.

In the profunctor form, an optic is a polymorphic function
`[P] => Profunctor[P] ?=> P[A, B] => P[S, T]`. The concrete
behaviour isn't chosen until a call site fixes `P` and threads its
`Profunctor` instance through the universal quantifier; a composed
optic is a tower of such forall-quantified functions, each
deferring its work behind that instance. This is a natural fit for
**Haskell**: GHC specialises polymorphic code aggressively
(`SPECIALIZE`, cross-module inlining, rewrite rules), and laziness
means the intermediate profunctor structure is never forced into
existence — the late binding is erased before it costs anything.

On an **eager JVM language like Scala** that erasure doesn't
happen. The forall-threaded instance becomes a real interface
dispatch, a deeply composed optic is a real chain of allocated
closures, and the call sites the JIT sees are megamorphic — so the
optimisations that matter on the JVM (monomorphic inlining, escape
analysis / scalar replacement of the intermediate `P[_, _]`
values, devirtualisation) are exactly the ones the encoding
defeats. You get back an opaque `S => T` that the compiler can't
see through.

The existential encoding moves the binding *earlier*. By exposing
the carrier `F` and witness `X` as a plain value
`(S => F[X, A], F[X, B] => T)` instead of quantifying over them,
each optic is a concrete `trait` instance with a known carrier,
and each family ships a concrete specialisation
([`GetReplaceLens`](https://javadoc.io/doc/dev.constructive/eo_3/latest/api/eo/optics/GetReplaceLens.html),
[`MendTearPrism`](https://javadoc.io/doc/dev.constructive/eo_3/latest/api/eo/optics/MendTearPrism.html),
[`BijectionIso`](https://javadoc.io/doc/dev.constructive/eo_3/latest/api/eo/optics/BijectionIso.html))
that stores `get` / `replace` / `reverseGet` as plain fields and
fuses its hot-path `modify`. The result is monomorphic call sites
the JIT inlines, intermediate carrier values escape analysis can
stack-allocate or remove, and no per-call re-instantiation through
a quantifier — the shape an eager runtime can actually optimise.
The [benchmarks](benchmarks.md) bear this out: EO matches or beats
Monocle's hand-specialised classes on the single-optic hot paths,
without writing a bespoke method per family.

And the unification is the same win at the source level: `.modify`,
`.getOption`, `.reverseGet` are written *once* on `Optic` against a
capability typeclass (`ForgetfulFunctor[F]` for `.modify`), and any
family whose carrier supplies the instance gets the method — no
per-family surface to maintain.
