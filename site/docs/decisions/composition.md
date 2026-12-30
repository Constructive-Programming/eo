# Composition

## Same-carrier: `Optic.andThen`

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

## Cross-family: `.andThen` across carriers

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

// The Lens (Tuple2) and the Optional (Affine) compose directly.
// Typed as plain `Optic`s they would meet through
// `Morph[Tuple2, Affine]`, which picks up `Composer[Tuple2, Affine]`
// and lifts the Lens, so the result is an `Optic[..., Affine]`.
val mainStreet = wrappedMaybe.andThen(mainOnly)
```

`Composer[Tuple2, Affine]` is one of the stdlib instances;
[`dev.constructive.eo.data.Affine`](https://eo.constructive.dev/api/dev/constructive/eo/data/Affine$.html)
ships it. Other bridges: `Tuple2 → ModifyF`, `Tuple2 →
MultiFocus[F]`, `Either → Affine`, `Either → ModifyF`,
`Either → MultiFocus[F]`, `Affine → ModifyF`, `Affine →
MultiFocus[F]`, `MultiFocus[F] → ModifyF`, `Direct → Tuple2`,
`Direct → Either`, `Direct → MultiFocus[F]`, and the
`Forget[F]` bridges below.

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
[existential encoding](encoding.md)): the
ergonomics of one carrier, extended across all of them.

## What `.andThen` writes

There is one `.andThen`, a member of `Optic`. It asks for a
`Composition[O, I, R]`: a given that says how an `O` and an `I` join,
and into what. Each result class keeps its rules in its own file, and
the compiler writes a rule's body out at the call site, so the result
has the most precise class and calls the two optics directly:

| Outer ∘ inner | Result | Body |
|---------------|--------|------|
| Iso ∘ Iso | `BijectionIso` | both directions composed |
| Lens / Iso ∘ Lens / Iso | `Lens` | one read, one rebuild per level |
| Prism / Iso ∘ Prism / Iso | `Prism` | one match per level |
| any other pair with one focus at most | `Optional` | one read, then one write from what the read kept |
| one focus or many ∘ Traversal, Traversal ∘ any of these | `Traversal` | the two traversals on `MultiFocus[PSVec]` |
| anything ∘ Getter / AffineFold / Fold, and the reverse | `Getter`, `AffineFold` or `Fold` | the optics' own reads; nothing is kept for a write |
| anything ∘ Modify, and the reverse | `Modify` | the two `modify`s, nested |
| Review / Unfold ∘ a build side, a build side ∘ Unfold | `Review` or `Unfold` | the two builds composed |
| single focus or Traversal ∘ a fallible inner | the same with `Conditional[E, T]` | a rejection is returned unwritten |

The recursion schemes need no rules of their own: `cata` is a `Getter`,
`ana` a `Review`, an algebra an `Unfold` and a coalgebra a `Fold`, so
`lens.andThen(cata)` is a `Getter` and `iso.andThen(ana)` a `Review`.

A pair whose classes are not known, because an operand is typed as a
plain `Optic[…]` or comes from another module, goes through the
carriers as described above. A pair that reads or builds different
types is a compile error.

An optic class of your own can say what it composes into, with a rule in
its companion:

```scala
object MyLens:
  given [S, A, C] => Composition[MyLens[S, A], MyLens[A, C], MyLens[S, C]] =
    new Composition((outer, inner) => ???)
```

## Composition lattice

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
  Either --> ModifyF
  Either --> MFocus
  Affine --> ModifyF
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
`MultiFocus[F]` carries the container traversal and aggregation
shapes. `Indexed` also extends
`Optic`, but changes the index under composition to `(I, J)` and
the existential context to `(outer.X, I => inner.X)`. It therefore
uses its own `andThen`, not a same-carrier `AssociativeFunctor`.
No generic classical-family Glass bridges are installed (see
[Composing Indexed optics](../optics/multifocus.md#composing-indexed-optics)).
