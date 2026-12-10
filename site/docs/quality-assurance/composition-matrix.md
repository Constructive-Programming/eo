# Composition matrix

Every `(outer family ∘ inner family)` pair either composes — *import-free and
without a type ascription*, landing at the strength described in the
[optic taxonomy](../optics/README.md) — or it does **not** compile, because the cell is
void by design (building through a non-invertible optic, writing through a
read-only one, reading through a write-only one). The grid is the pass/fail
projection of
[`CompositionMatrixSpec`](https://github.com/Constructive-Programming/eo/blob/main/tests/src/test/scala/dev/constructive/eo/CompositionMatrixSpec.scala),
which is the single source of truth — if a cell starts needing an import or an
ascription, that spec goes red.

<!-- BEGIN GENERATED: matrix -->

| outer ∘ inner | iso | lens | prism | optional | trav | getter | affold | fold | modify | review | unfold | fallible |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| **iso** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| **lens** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✓ |
| **prism** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| **optional** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✓ |
| **trav** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✓ |
| **getter** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ | ✓ |
| **affold** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ | ✓ |
| **fold** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ | ✓ |
| **modify** | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ | ✓ | ✗ | ✗ | ✗ |
| **review** | ✓ | ✗ | ✓ | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | ✓ | ✓ | ✗ |
| **unfold** | ✓ | ✗ | ✓ | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | ✓ | ✓ | ✗ |

*✓ composes import-free at the strength shown in the [optic taxonomy](../optics/README.md); ✗ does not compile (void by design — building through a read-only optic, reading through a write-only one, etc.). 87 composing / 34 void cells, pinned by `CompositionMatrixSpec`.*

*The `fallible` column is a write that may be refused (a `ConditionalOptional`, a `ConditionalPrism` or a module prism such as `JsonPrism`): the writable outers imply `.conditional[E]`, so the composite's write is fallible; read-only outers read through it. `modify` ∘ fallible is not supported yet (it needs a fallible `Modify`); `review` and `unfold` cannot read the focus. 8 composing / 3 non-composing cells.*

*✓ is a **typing claim**: the chain resolves with no expected-type ascription and no `given` imports, landing at the family shown. It does not say the composite is *behaved* — runtime semantics are pinned by behaviour specs (`MultiFocusCrossFamilySpec` for the container carrier's composition rules). The grid is also carrier-level: `trav` and `fold` describe `MultiFocus[PSVec]` (the `Traversal` class, `each`, `Plated`); the fixed-index `Indexed` prototype has its own table below.*

<!-- END GENERATED: matrix -->

## The Indexed footprint

`trav` and `fold` in the grid above mean `MultiFocus[PSVec]` — the
Traversal container carrier. `Indexed` instead extends `Optic`
over `GlassF[I] = [X, A] =>> (context: X, values: I => A)` with
existential residual `X`. `Indexed.Grate` fixes `X = Unit` for monomorphic
optics; `Indexed.PGrate` does the same for polymorphic optics.
Its dedicated `andThen` uses product indexes, but no generic
classical-family bridges or `AssociativeFunctor[GlassF[I]]` are
installed. Rejected seams describe today's API, not a proof that
every possible explicit bridge is structurally impossible.
The supported `glass.andThen(modify)` direction uses the existing
writable-outer `Optic` extension, not a Glass Composer bridge;
`modify.andThen(glass)` is not supported.

<p align="center">
  <a href="optics/multifocus.md#fixed-index-spaces-indexed">Indexed reference</a> ·
  <a href="optics/multifocus.md#composition-limits">Composition limits</a>
</p>

<!-- BEGIN GENERATED: grate -->

| family `f` | `f` ∘ grate | grate ∘ `f` |
|---|---|---|
| **iso** | ✗ | ✗ |
| **lens** | ✗ | ✗ |
| **prism** | ✗ | ✗ |
| **optional** | ✗ | ✗ |
| **trav** | ✗ | ✗ |
| **getter** | ✗ | ✗ |
| **affold** | ✗ | ✗ |
| **fold** | ✗ | ✗ |
| **modify** | ✗ | ✓ |
| **review** | ✗ | ✗ |
| **unfold** | ✗ | ✗ |
| **grate** | ✓ | ✓ |

*The fixed-index `Indexed` prototype, constructed with `Indexed.representable`: 3 composing / 21 void cells, pinned by `GrateShapeSpec`.
Full-grid glass composition retains both index axes; it does not sample a representative coordinate or compare indexes. An Iso can be constructed explicitly with `Indexed.iso`, which has a `Unit` index; this is not an automatic bridge from the classical Iso family. A ✗ cell records the current API's unsupported seam, not a proof that such an optic cannot exist. Runtime round trips, polymorphic writes and reassociated nested grids are exercised by `GlassSpec`.*

<!-- END GENERATED: grate -->

The two tables answer different questions: the grid covers classical
composition, while this table records the current `Indexed` seams. Cell
verdicts come from [`GrateShapeSpec`](https://github.com/Constructive-Programming/eo/blob/main/tests/src/test/scala/dev/constructive/eo/GrateShapeSpec.scala)
(compile-level); runtime evidence comes from
[`GlassSpec`](https://github.com/Constructive-Programming/eo/blob/main/core/src/test/scala/dev/constructive/eo/GlassSpec.scala):
round trips, arbitrary tabulations, full-grid writes and reassociated
composition. Passing tests are evidence, not universal proof of the
constructor laws. Unit-context composition normalization remains open.
