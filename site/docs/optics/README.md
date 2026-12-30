# Optics reference

One page per family — the shape, the carrier, the primary use case and
a minimal runnable example. This page holds what the families share:
the [taxonomy](#family-taxonomy), the
[composition matrix](#composition-matrix), the
[read-only and write-only collapse](#read-only-and-write-only-collapse)
and the [composition limits](#composition-limits). For the per-method
reference see the [Scaladoc](https://eo.constructive.dev/api/).

Everything here is the **construction side** of the library's core
doctrine — *consume via capability, construct via optic*. The
concrete families (`Lens`, `Prism`, `Getter`, …) are what you
build and compose; when a *signature* consumes an optic — an API
seam, a `using` parameter — take the weakest
[capability trait](../decisions/capabilities.md) (`CanGet`, `CanModify`,
`CanFold`, …) instead of a concrete type. And if a signature must
take a raw `Optic[…, F]` together with a typeclass gate on `F`,
read the
[using-clause ordering footgun](../decisions/capabilities.md#writing-your-own-capability-gated-methods)
before writing it.

## Family taxonomy

Every family is a specialisation of the same `Optic[S, T, A, B, F]`
trait, differing only in the carrier `F[_, _]` — and the family space
is **three-axis**:

- **focus nature** — how `to` lands the focus: *total* (always
  there), *fallible* (may miss), or *multiple* (an `F`-layer of
  foci). This is exactly the lattice `ReadCompose` joins along.
- **source nature** — what `from` needs to rebuild the source:
  *total* (no context — a bijection or a `mend`), *contextual*
  (carries the leftover `X`), or *fallible* (the rebuild itself can
  reject, so `from` returns `Conditional[E, S]`).
- **capability** — which sides exist at all: read-only (top layer),
  read-write (middle), write/build-only (bottom).

![The three-axis optic family taxonomy: focus nature × source nature × capability](../static/optic-taxonomy-3d.svg)

How to read it:

- The **top layer** is read-only: Getter (total), AffineFold
  (fallible), Fold (multiple), each drawn as a bar **spanning the
  whole source axis**. That span is meaningful, not decorative: read-only
  optics pin their write side to `Unit` — the *terminal* type, not
  the bottom type `Nothing` — and a function into `Unit` exists
  uniformly for every input, so the vestigial `from` is vacuously
  satisfied at *every* source nature. (Had `B` been `Nothing`, no
  `from` could exist at all.) It is the exact dual of `Modify`
  spanning the focus axis below. Any chain that touches a read-only
  optic projects **up** onto this layer, landing at the join of the
  focus natures — `lens ∘ getter` → Getter, `prism ∘ getter` →
  AffineFold, `traversal ∘ getter` → Fold. That join is exactly what
  `ReadCompose` computes.
- The **middle layer** is the full grid, and with these axes it is
  *completely inhabited* — every cell is shipped, no accidental
  holes. Iso is total in both focus and source; Lens reads
  totally but rebuilds contextually; Prism reads fallibly but mends
  totally; Optional is fallible-focus, contextual-source (the
  `Affine` carrier). At multiple focus, context-free
  `Indexed.Grate` rebuilds *totally* via tabulation, while
  container Traversal (`MultiFocus[PSVec]`, including `two` / `three` /
  `four`) rebuilds *contextually*, keeping its structural skeleton.
  General `Indexed` can also retain nontrivial residual `X`.
- The **bottom layer** is write/build-only — but unlike the top
  layer it is a **full plane**, not a rail: a write-only optic's
  `from` is real (only its `to` is vestigial), so both axes still
  apply, and each family sits **directly below the read-write cells
  whose build half it is**. Review spans the cells below *both* Iso
  and Prism — a `mend` is total, so the two share one build half;
  Unfold below Traversal's total flank (multiple focus:
  `embed: F[B] => T`, Fold's mirror on the same `Forget[F]`
  carrier); `Modify` is the whole contextual row — it *is* the
  contextual write half of Lens / Optional / `each`, never observing
  the focus shape it lands on; fallible build is a build that may
  refuse (a `ConditionalPrism`'s `reverseGet`). Build-side composition projects **down** onto this layer
  (`iso ∘ review` → Review, `review ∘ unfold` → Unfold,
  `lens ∘ modify` → Modify).
- The **fallible-source row** is the tier where the rebuild itself
  can refuse: *fallible write* (a total read, a smart-constructor
  replace that can reject — a lens composed with a fallible optic,
  `lens.andThen(fallible)`, which implies `lens.conditional[E]`),
  **Conditional** (fallible in both focus and source)
  and *fallible each* (`Traversal#conditional[E]`: all-or-nothing, one
  rejection with every refusal). None of them is a new carrier. A
  carrier wraps the focus, never the rebuilt source, so a failing
  rebuild lives in the result type — `T = Conditional[E, S]`, the new
  source or a `Rejection` — on the same `Affine` / `Either` /
  `MultiFocus` carriers as the row below.

  The drawing folds one distinction away: fallibility is independent
  of context, so the Conditional cell comes in both source natures.
  `Prism.conditional` gives a `ConditionalPrism` — a partial read and a
  context-free *build* that can refuse, the shape of a codec whose
  decode and encode may both fail; its `reverseGet` is the *fallible
  build* of the bottom layer. `Optional.conditional` gives a
  `ConditionalOptional`, whose refusing write needs the source. See
  [Conditional](conditional.md).

`Affine` is the carrier shared by `Optional` (read and write) and
`AffineFold` (read-only). `MultiFocus[F]` is the container multi-focus
carrier; fixed-index `Indexed` uses `GlassF[I]` instead.
`Forget[F]` is the one-way many carrier shared by
`Fold` (read-only) and `Unfold` (build-only).

## The families

Read and write:

| Family | Focus | Carrier |
|--------|-------|---------|
| [Iso](iso.md) | a bijection: the whole source, in another shape | `Direct` |
| [Lens](lens.md) | one field, always present | `Tuple2` |
| [Prism](prism.md) | one branch of a sum type | `Either` |
| [Optional](optional.md) | zero or one focus | `Affine` |
| [Traversal](traversal.md) | every element of a container | `MultiFocus[PSVec]` |

Single direction — these keep a read side, a write side or a build
side, but not the round trip:

| Family | Direction | Carrier |
|--------|-----------|---------|
| [Getter](getter.md) | read one focus | `Direct` |
| [AffineFold](affine-fold.md) | read zero or one focus | `Affine` |
| [Fold](fold.md) | read many foci | `Forget[F]` |
| [Modify](modify.md) | write without reading | `ModifyF` |
| [Review](review.md) | build a source from one focus | `Direct` |
| [Unfold](unfold.md) | build a source from a layer of parts | `Forget[F]` |

Beyond the classical families:

- [Conditional](conditional.md) — optics whose write or build can
  refuse (`ConditionalOptional`, `ConditionalPrism`, and
  `.conditional[E]` on the total families), and their result type
  `Conditional[E, T]`: the written value itself or a `Rejection`.
- [MultiFocus](multifocus.md) — many foci at once: the container
  carrier behind traversal, aggregation and algebraic lenses, and
  `Indexed` (Grates and Glasses) for a fixed index space.
- [Recursion schemes](schemes.md) — folds and unfolds of recursive
  types as optics.

## Composition matrix

The full 11-family grid. Every cell is pinned by
[`CompositionMatrixSpec`](https://github.com/Constructive-Programming/eo/blob/main/tests/src/test/scala/dev/constructive/eo/CompositionMatrixSpec.scala):
an inhabited cell composes via plain `.andThen` with **no expected-type
ascription and no `given` imports**, landing at the family shown; ∅
cells do not compile, **by design** (writing through a read-only optic,
reading through a build-only one, building through a write-incapable
one). 87 of 121 cells compose; 34 are void.

| outer ∘ inner | Iso | Lens | Prism | Optional | Traversal | Getter | AffineFold | Fold | Modify | Review | Unfold |
|---------------|-----|------|-------|----------|-----------|--------|------------|------|--------|--------|--------|
| **Iso**       | Iso | Lens | Prism | Optional | Traversal | Getter | AffineFold | Fold | Modify | Review | Unfold |
| **Lens**      | Lens | Lens | Optional | Optional | Traversal | Getter | AffineFold | Fold | Modify | ∅ | ∅ |
| **Prism**     | Prism | Optional | Prism | Optional | Traversal | AffineFold | AffineFold | Fold | Modify | Review | Unfold |
| **Optional**  | Optional | Optional | Optional | Optional | Traversal | AffineFold | AffineFold | Fold | Modify | ∅ | ∅ |
| **Traversal** | Traversal | Traversal | Traversal | Traversal | Traversal | Fold | Fold | Fold | Modify | ∅ | ∅ |
| **Getter**    | Getter | Getter | AffineFold | AffineFold | Fold | Getter | AffineFold | Fold | ∅ | ∅ | ∅ |
| **AffineFold**| AffineFold | AffineFold | AffineFold | AffineFold | Fold | AffineFold | AffineFold | Fold | ∅ | ∅ | ∅ |
| **Fold**      | Fold | Fold | Fold | Fold | Fold | Fold | Fold | Fold | ∅ | ∅ | ∅ |
| **Modify**    | Modify | Modify | Modify | Modify | Modify | ∅ | ∅ | ∅ | Modify | ∅ | ∅ |
| **Review**    | Review | ∅ | Review | ∅ | ∅ | ∅ | ∅ | ∅ | ∅ | Review | Unfold |
| **Unfold**    | Unfold | ∅ | Unfold | ∅ | ∅ | ∅ | ∅ | ∅ | ∅ | Unfold | Unfold |

The structure of the voids is the taxonomy speaking:

- The **Modify column/row corner**: a Modify exposes no focus to read
  and no value to build with, so only write-capable pairs survive.
- The **Review / Unfold columns** are void for every outer that cannot
  build totally (Lens, Optional, Traversal — their write-back needs a
  leftover the build-only inner never produces; Getter / AffineFold /
  Fold — their back-focus is `Unit`, so there is nothing to
  build *with*). Only the reversible outers (Iso, Prism, Review,
  Unfold) reach them.
- The **Review / Unfold rows** mirror the columns: a build-only outer
  exposes no readable focus, so only build halves (Iso / Prism via
  `ReverseAccessor`, Review, Unfold) compose in.

One method, `.andThen`, produces the inhabited cells. When both classes
are known a `Composition` rule writes it out from their own `get` /
`getOption` / `reverseGet` (see
[What `.andThen` writes](../decisions/composition.md#what-andthen-writes)).
Otherwise one of four mechanisms applies, all resolved at compile
time: same-carrier `AssociativeFunctor`, cross-carrier
`Morph`/`Composer` bridges, the `ReadCompose` read-collapse (any pair
with a read-only side), and the `ReverseAccessor`-gated build-collapse
(the Review / Unfold cells). See
[Composition → Composition lattice](../decisions/composition.md#composition-lattice) for
the carrier-level bridge graph.

The grid is **carrier-level**: `Traversal` is `MultiFocus[PSVec]`
(`each`, `Plated`). `Indexed` uses `GlassF[I]` and dedicated
product-index composition; its classical-family bridges are not
installed. See [QA → The Indexed footprint](../quality-assurance/composition-matrix.md#the-indexed-footprint).
A ✓ asserts that a chain type-checks without import or ascription,
not a universal proof of its runtime laws. Behaviour tests provide
separate evidence.

Every page here shows optics constructed by hand. For the
macro-derived `lens[S](_.field)` / `prism[S, A]` flavour, see
[Generics](../integrations/generics.md).

## Read-only and write-only collapse

Composing *any* optic with a
read-only `Getter` projects it to its **read-only counterpart**:
the `Getter`'s `Unit` back-focus can't thread through a writable
`B`, so the write side is forgotten (`T = B = Unit`). The
`ReadCompose[F, G]` join picks the result from the two read
strengths — total ∘ total yields a `Getter`, any partial side an
`AffineFold`, any many-focus side a `Fold`:

```scala
lens.andThen(getter)       // Getter
optional.andThen(getter)   // AffineFold  (partial read)
prism.andThen(getter)      // AffineFold
traversal.andThen(getter)  // Fold        (many reads)
```

The same join fires with the read-only optic on the *outside*
(`getter.andThen(lens)` → Getter, `fold.andThen(prism)` → Fold), so
a chain that touches a read-only optic anywhere collapses to the
read-only rung at the join of all its read strengths.

Dually, composing with a write-only `Modify` collapses the *read*
side and yields a `Modify` (`lens.andThen(modify)`,
`optional.andThen(modify)`, …) — it modifies the focus through the
inner modifier. One rule per side, across the whole algebra, rather
than a per-family special case.

## Composition limits

A few categories of pair are either intentionally **not** bridged or
only bridged through a user-opt-in side-channel. Each entry states the
structural shape, the rationale, and the idiomatic workaround:

**Lens / Prism / Optional × `Fold[F]` when the outer focuses on a
scalar `A`** — the outer never produces an `F`-shape, so there's
nothing for the `Fold` to traverse. Use `fold.foldMap(f)(lens.get(s))`
directly. If your outer *does* focus on an `F[A]` (e.g.
`Lens[Row, List[Int]]`), use one of the `MultiFocus.fromLensF` /
`fromPrismF` / `fromOptionalF` factories to lift into `MultiFocus[F]`
and chain there.

**`Traversal.each` × `MultiFocus[G]` read-write** — `MultiFocus[PSVec]`
(the `Traversal.each` carrier) cannot widen into another `MultiFocus[G]`'s
per-candidate cardinality model without a synthetic count, so the full
read-*write* pairing across different multi-focus carriers doesn't
bridge. The **read side is not limited**: `traversal.andThen(fold)` and
`traversal.andThen(otherReadOnly)` collapse via `ReadCompose` to a
`Fold` (see the [composition matrix](#composition-matrix)). For a
read-write inner, push it under the traversal instead:
`traversal.modify(a => inner.replace(b)(a))(s)`.

**Cross-F `Fold[F].andThen(Fold[G])`** — there is no
`Composer[Forget[F], Forget[G]]` (Composer's signature has no slot for
a per-call natural transformation). The read-collapse covers the
composition anyway: any fold ∘ fold pair lands a List-backed `Fold`
via `ReadCompose`'s many-fold join, and the *same-F* pair takes the
container's own `flatMap` (`read(s).flatMap(inner.read)`,
when `F` has a `FlatMap`). If you need the result in a specific `G`
(e.g. streaming via `LazyList`), apply your own `F ~> G` to the fold's
output rather than composing carriers.

**`ModifyF` outbound** — Modify is a write-side terminal: there is no
outbound `Composer[ModifyF, _]`, so a chain that reaches Modify cannot
widen back into a Forget / MultiFocus / Lens. Same-carrier
`modify.andThen(modify)` *does* work — `ModifyF.assocModifyF` ships
`AssociativeFunctor[ModifyF, Xo, Xi]` with `Z = (Fst[Xo], Snd[Xi])`,
so the standard `Optic.andThen` resolves transparently.

**Fixed-arity traversal (`Traversal.two` / `.three` / `.four`)** —
these factories tabulate their (construction-time-known) arity straight
into `MultiFocus[PSVec]`, so they compose exactly like `each`: past a
Lens, a Prism, another traversal, in both directions
(`FixedArityTraversalSpec` pins the sweep).

The authoritative cell-by-cell record is
[`CompositionMatrixSpec`](https://github.com/Constructive-Programming/eo/blob/main/tests/src/test/scala/dev/constructive/eo/CompositionMatrixSpec.scala)
— every inhabited and void cell of the
[composition matrix](#composition-matrix) above is asserted there via
`compiletime.testing.typeChecks`, so a regression in any cell turns the
build red.
