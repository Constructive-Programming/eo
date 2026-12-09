# Quality Assurance

`eo` is mostly a *type-level* library: a large part of its correctness is
discharged by the compiler before any test runs. The quality signals it tracks
reflect that, in roughly increasing cost-to-fool order:

1. **Types as tests** — the [composition matrix](#composition-matrix) pins, at
   compile time, exactly which optic families compose with which (and at what
   strength), and which combinations are deliberately rejected. A regression
   that loosened or broke the lattice fails to compile.
2. **Fixed-index footprint** — `Indexed` uses dedicated full-grid
   composition, not the classical carrier seams. Its pinned
   [footprint](#the-indexed-footprint) is separate.
3. **Discipline law suites** — `eo-laws` defines the optic and typeclass
   laws; `eo-tests` and the integration modules run them against concrete
   instances.
4. **Statement / branch [coverage](#coverage)** (scoverage) — the project's
   primary runtime-quality signal. The 2026-12-04 aggregate is 90.4 % of
   statements and 83.9 % of branches. What stays uncovered is mostly pure
   type-level machinery with no runtime footprint, or code reachable only
   once a downstream carrier instance is added.
5. **[Mutation testing](#mutation-testing)** (stryker4s) — the strongest and
   most expensive signal, and the one that historically did *not* pay its way
   here. It was reintroduced once the `schemes` module grew real runtime
   machinery (the `ArrayBuffer`-stack fold machine, the effectful M-drivers, `PSVec`)
   and the opaque-carrier compose work added runtime dispatch to `core`.

The numbers below are regenerated from the live reports by
[`site/tools/gen-qa-report.py`](https://github.com/Constructive-Programming/eo/blob/main/site/tools/gen-qa-report.py);
see [Regenerating these numbers](#regenerating-these-numbers).

## Composition matrix

Every `(outer family ∘ inner family)` pair either composes — *import-free and
without a type ascription*, landing at the strength described in the
[optic taxonomy](optics/README.md) — or it does **not** compile, because the cell is
void by design (building through a non-invertible optic, writing through a
read-only one, reading through a write-only one). The grid is the pass/fail
projection of
[`CompositionMatrixSpec`](https://github.com/Constructive-Programming/eo/blob/main/tests/src/test/scala/dev/constructive/eo/CompositionMatrixSpec.scala),
which is the single source of truth — if a cell starts needing an import or an
ascription, that spec goes red.

<!-- BEGIN GENERATED: matrix -->

| outer ∘ inner | iso | lens | prism | optional | trav | getter | affold | fold | modify | review | unfold |
|---|---|---|---|---|---|---|---|---|---|---|---|
| **iso** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| **lens** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ |
| **prism** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ |
| **optional** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ |
| **trav** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ |
| **getter** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ |
| **affold** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ |
| **fold** | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ |
| **modify** | ✓ | ✓ | ✓ | ✓ | ✓ | ✗ | ✗ | ✗ | ✓ | ✗ | ✗ |
| **review** | ✓ | ✗ | ✓ | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | ✓ | ✓ |
| **unfold** | ✓ | ✗ | ✓ | ✗ | ✗ | ✗ | ✗ | ✗ | ✗ | ✓ | ✓ |

*✓ composes import-free at the strength shown in the [optic taxonomy](optics/README.md); ✗ does not compile (void by design — building through a read-only optic, reading through a write-only one, etc.). 87 composing / 34 void cells, pinned by `CompositionMatrixSpec`.*

*✓ is a **typing claim**: the chain resolves with no expected-type ascription and no `given` imports, landing at the family shown. It does not say the composite is *behaved* — runtime semantics are pinned by behaviour specs (`MultiFocusCrossFamilySpec` for the container carrier's composition rules). The grid is also carrier-level: `trav` and `fold` describe `MultiFocus[PSVec]` (the `Traversal` class, `each`, `Plated`); the fixed-index `Indexed` prototype has its own table below.*

<!-- END GENERATED: matrix -->

### The Indexed footprint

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
  <a href="optics/indexed.md">Indexed reference</a> ·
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

## Coverage

Statement and branch coverage per package, from the cross-module scoverage
**aggregate** (`sbt coverageAll`). `BC/SC` is the branch-coverage ÷
statement-coverage ratio — a value well below 1 flags a package whose
conditionals are under-exercised relative to its straight-line code, even when
its statement coverage looks healthy. Packages with no branch statements show
`—`.

<!-- BEGIN GENERATED: coverage -->

| Package | Statements | Stmt&nbsp;% | Branches | Branch&nbsp;% | BC/SC |
|---|--:|--:|--:|--:|--:|
| `dev.constructive.eo` | 47/50 | 94.0% | 2/2 | 100.0% | 1.06 |
| `dev.constructive.eo.accessor` | 8/8 | 100.0% | — | — | — |
| `dev.constructive.eo.avro` | 2607/2891 | 90.2% | 555/665 | 83.5% | 0.93 |
| `dev.constructive.eo.avro.circe` | 254/266 | 95.5% | 47/51 | 92.2% | 0.97 |
| `dev.constructive.eo.avro.jsoniter` | 404/431 | 93.7% | 91/103 | 88.3% | 0.94 |
| `dev.constructive.eo.avro.vulcan` | 334/414 | 80.7% | 85/115 | 73.9% | 0.92 |
| `dev.constructive.eo.chimney` | 81/95 | 85.3% | 8/13 | 61.5% | 0.72 |
| `dev.constructive.eo.circe` | 643/804 | 80.0% | 136/181 | 75.1% | 0.94 |
| `dev.constructive.eo.compose` | 123/144 | 85.4% | 11/14 | 78.6% | 0.92 |
| `dev.constructive.eo.data` | 1066/1159 | 92.0% | 186/199 | 93.5% | 1.02 |
| `dev.constructive.eo.forgetful` | 26/26 | 100.0% | — | — | — |
| `dev.constructive.eo.generics` | 965/1106 | 87.3% | 203/243 | 83.5% | 0.96 |
| `dev.constructive.eo.iron` | 28/28 | 100.0% | 6/6 | 100.0% | 1.00 |
| `dev.constructive.eo.jsoniter` | 909/919 | 98.9% | 228/230 | 99.1% | 1.00 |
| `dev.constructive.eo.kyo` | 233/270 | 86.3% | 39/50 | 78.0% | 0.90 |
| `dev.constructive.eo.kyo.schema` | 194/238 | 81.5% | 52/75 | 69.3% | 0.85 |
| `dev.constructive.eo.laws` | 212/212 | 100.0% | 6/6 | 100.0% | 1.00 |
| `dev.constructive.eo.laws.data` | 29/29 | 100.0% | — | — | — |
| `dev.constructive.eo.laws.data.discipline` | 21/21 | 100.0% | — | — | — |
| `dev.constructive.eo.laws.discipline` | 268/268 | 100.0% | 3/3 | 100.0% | 1.00 |
| `dev.constructive.eo.laws.discipline.internal` | 42/44 | 95.5% | 1/2 | 50.0% | 0.52 |
| `dev.constructive.eo.laws.eo` | 95/95 | 100.0% | — | — | — |
| `dev.constructive.eo.laws.eo.discipline` | 141/147 | 95.9% | — | — | — |
| `dev.constructive.eo.laws.typeclass` | 52/52 | 100.0% | — | — | — |
| `dev.constructive.eo.laws.typeclass.discipline` | 58/58 | 100.0% | — | — | — |
| `dev.constructive.eo.optics` | 1029/1175 | 87.6% | 144/171 | 84.2% | 0.96 |
| `dev.constructive.eo.schemes` | 634/663 | 95.6% | 123/134 | 91.8% | 0.96 |
| `dev.constructive.eo.schemes.laws` | 112/112 | 100.0% | — | — | — |
| `dev.constructive.eo.schemes.laws.discipline` | 61/61 | 100.0% | — | — | — |
| `dev.constructive.eo.spark` | 838/915 | 91.6% | 83/105 | 79.0% | 0.86 |
| `dev.constructive.eo.zio` | 102/106 | 96.2% | 3/4 | 75.0% | 0.78 |
| `dev.constructive.eo.zio.json` | 162/183 | 88.5% | 45/61 | 73.8% | 0.83 |
| `dev.constructive.eo.zio.prelude` | 23/37 | 62.2% | 7/12 | 58.3% | 0.94 |
| `dev.constructive.eo.zio.schema` | 175/224 | 78.1% | 39/63 | 61.9% | 0.79 |

<!-- END GENERATED: coverage -->

## Mutation testing

stryker4s mutates each module's `main` sources and re-runs that module's own
test suite per mutant. *Score (total)* counts no-coverage mutants against the
score; *Score (covered)* is restricted to mutants on exercised lines. `Timeout`
mutants count as detected (the mutant visibly broke the run). `Compile err`
mutants — mutations that don't type-check, common in this codebase's
match-type / opaque-carrier code — are excluded from both scores.

**StringLiteral mutants are excluded build-wide**
(`ThisBuild / strykerExcludedMutations`): in this codebase string literals are
error messages, vestigial-arm labels, and discipline rule-set names — nothing
any suite asserts on, so they survive as pure noise and drown the genuine
survivors (in `laws`, 99 of 101 unfiltered survivors were rule-set name
labels). They appear as *Ignored* in the HTML reports and are counted in no
score.

Caveats that keep the table honest:

- **`core`** — its behavioural suite lives in the separate `tests/` module
  (which depends on `laws` and `generics`, so core can't `dependsOn` it back —
  that's a project cycle). `mutationAll` instead *task-borrows* the compiled
  suite: it appends `tests/Test/definedTests` and `tests/Test/fullClasspath`
  to core's Test scope for the mutation run only. This is sound because
  stryker compiles every mutant into core's classes behind runtime switches
  (binary-compatible), so specs compiled against unmutated core still
  exercise the mutated bytecode. Core's row below is scored against the full
  cross-module suite.
- **`generics`** is macro code: it expands at *compile* time, so its mutants
  leave no runtime footprint for a test *run* to cover. Mutation testing
  structurally can't score it — the derived-optic laws in `generics/test`
  guard it instead.
- **`laws`** has no in-module tests, so it borrows the `tests/` suite the same
  way core does. Mutating the law *definitions* is the "who tests the tests"
  probe: a killed mutant means the discipline suites notice a corrupted law; a
  survivor pinpoints a law whose discriminating power nothing exercises. A
  *law-weakening* mutation (a guard → `false`, `&&` → `||`) leaves every
  lawful instance passing, so only **negative fixtures** — deliberately
  unlawful instances pinned to fail — can kill it.
  [`UnlawfulFixturesSpec`](https://github.com/Constructive-Programming/eo/blob/main/tests/src/test/scala/dev/constructive/eo/UnlawfulFixturesSpec.scala)
  supplies them, and the 2026-12-04 run kills every `AffineFoldLaws` and
  `ModifyFLaws` mutant (including `missIsEmpty` and the
  `functorIdentity` / `functorComposition` `&&` → `||` flips). The six laws
  survivors left are the same kind in rule sets with no negative fixture yet:
  five in `PlatedTests` (lines 22, 28, 40) and one `&&` → `||` in
  `ForgetfulTraverseLaws.scala:55`. The five no-coverage mutants are in
  `NavigationLaws.scala:46,50`, which the borrowed `tests/` suite never runs.

Two "can't be scored" caveats that used to sit here are **retired** — both were
re-tested on 2026-09-18, and the 2026-12-04 run confirms neither reproduces:

- **`jsoniter`** was recorded as un-mutatable because instrumenting
  `PathParser.parseField` supposedly overflowed the JVM's 64 KB per-method
  bytecode limit. It does not: the module mutates and runs clean end to end
  (430 mutants, **0 compile errors**), and `PathParser.scala` itself yields 78
  mutants. Nothing needs splitting or excluding.
- **`avro`** was recorded as unscoreable because stryker's forked test-runner
  failed to initialise in the sandbox. It now completes and produces a full
  report. The row's numbers are real.

What *is* structural and permanent — do not spend a test-writing budget on it:

- **`generics`** — 164 `NoCoverage` mutants, every one inside a quoted macro
  (`LensMacro`, `MacroSelectors`, `PlateMacro`, `PrismMacro`). Macro bodies run
  inside the *compiler*, so stryker's runtime coverage probe never observes
  them. The only tests that can reach them are `must not compile` negative
  specs, which register no coverage. The module's 13 covered mutants (9
  killed, 4 survived) are all in `PlateMacro`: its runtime helpers
  (`mapOne` / `mapOption` / `mapSeq`) and quoted code its expansions splice
  into test sources, hence the 5.1 % total score.
- **`avro`'s macros** — 46 `NoCoverage` mutants, identical cause: 20 in
  `AvroPrismMacro`, 26 in `vulcan/RecordBuilderMacro`. The rest of avro's 74
  are not macros: `AvroProbe` (13), `vulcan/WholeRecordBuilder` (14) and
  `AvroWalk` (1) are code paths the suite does not reach (the generated note
  in the table predates them).
- **`kyo`'s `RecordIsoMacro`** — 28 `NoCoverage` mutants, identical cause; it
  is the entire reason kyo's *total* score reads far below its *covered* score.

The high-signal rows are `core` and `laws` (via the borrowed suite), `schemes`,
`circe`, `jsoniter`, `avro`, `iron` and `zio` — modules whose mutated code is
genuinely exercised at run time by the suite stryker runs. `spark` is in the
coverage table but not in `mutationAll`.

<!-- BEGIN GENERATED: mutation -->

| Module | Killed | Timeout | Survived | No&nbsp;cov | Compile&nbsp;err | Score (total) | Score (covered) | Notes |
|---|--:|--:|--:|--:|--:|--:|--:|---|
| `core` | 231 | 5 | 44 | 13 | 1 | 80.5% | 84.3% | Scored against the cross-module suite in `tests/`, task-borrowed into core's Test scope by `mutationAll`. |
| `laws` | 95 | 0 | 6 | 5 | 0 | 89.6% | 94.1% | Borrowed `tests/` suite; the negative fixtures in `UnlawfulFixturesSpec` keep the law-weakening mutants dead — see prose. |
| `generics` | 9 | 0 | 4 | 164 | 0 | 5.1% | 69.2% | Macro code: it expands at compile time, so mutants leave no runtime footprint for the test run to cover. |
| `schemes` | 118 | 6 | 29 | 1 | 0 | 80.5% | 81.0% |  |
| `schemes-laws` | 20 | 0 | 5 | 0 | 0 | 80.0% | 80.0% | Recursion-scheme laws (hylo fusion so far; more expected). Like `laws`, mutating it probes whether the law spec notices a corrupted law. |
| `circe` | 44 | 0 | 6 | 0 | 0 | 88.0% | 88.0% |  |
| `avro` | 565 | 1 | 75 | 74 | 9 | 79.2% | 88.3% | Scores fine (~2 min): the old "forked test-runner fails to initialise" caveat no longer reproduces. Its no-coverage mutants are `AvroPrismMacro` quoted-macro bodies — compile-time only, like `generics`. |
| `jsoniter` | 359 | 4 | 62 | 5 | 0 | 84.4% | 85.4% | Mutates clean end to end (0 compile errors): the old `PathParser.parseField` 64 KB method-size caveat no longer reproduces. |
| `iron` | 7 | 0 | 0 | 0 | 0 | 100.0% | 100.0% |  |
| `zio` | 37 | 0 | 6 | 0 | 0 | 86.0% | 86.0% |  |
| `chimney` | 0 | 0 | 0 | 0 | 0 | n/a | n/a |  |
| `kyo` | 27 | 0 | 8 | 28 | 0 | 42.9% | 77.1% | The no-coverage block is all `RecordIsoMacro`: quoted-macro code that expands at compile time, so like `generics` its mutants leave no runtime footprint. The covered score is the one that reads the hand-written optics. |

<!-- END GENERATED: mutation -->

The table is regenerated only on release tags, so between releases it lags the
tree. The numbers above come from the **2026-12-04** CI Quality run
(`coverageAll` + `mutationAll`, `project <m>; stryker` per module). Across the
twelve modules it scored 1 512 killed / 16 timeout / 245 survived / 290 no
coverage: **74.1 %** total, **86.2 %** on covered code. Compared with the
2026-09-18 sweep, `core` (44 survivors, up from 19) and `schemes` (29, up from
8) grew new runtime code (`optics/Children.scala`, the typed `schemes/Engine.scala`)
whose survivors are not yet triaged; see
[Known equivalent mutants](#known-equivalent-mutants) for the ones that are.

Two integration rows need one line of reading:

- **`zio`** is a clean, high-signal row: 37 killed / 6 survived, **no**
  no-coverage block at all. Everything stryker can mutate in the module — the
  `DynamicValue` and `zio.json` tree navigation, the `JsonCursor` write descent,
  the `Chunk` index guards — is genuinely executed by the suite. (It was not
  always: before the ecosystem optics landed, the module was `ZEnvironment` /
  `ZLayer` / `Ref` wiring that delegated straight into ZIO's own API and offered
  a mutator no operator, literal or branch to change.)
- **`kyo`**'s low *total* score is a macro artefact, not a coverage hole: every
  one of its 28 no-coverage mutants is in `RecordIsoMacro`, quoted-macro code
  that expands at compile time — the same structural reason `generics` scores
  near 0 %. The *covered* column, 77.1 % (27/35; all 8 survivors are in
  `schema/StructureOptics.scala`), is the one that describes the hand-written
  optics.

Both modules score at all only because their single-method `extension` clauses
are **braced**. Re-printed by stryker4s, a significant-indentation `extension`
clause with a Scaladoc'd body loses its method to column 0, the file stops
compiling, and the whole module run aborts before scoring anything — see the
comment on `kyo/schema/StructureOptics.scala` for the mechanism. Any new
single-method `extension` in these modules needs the same treatment.

The generator distinguishes a module that produced **no mutants at all** from
one with **no report**: the first renders `n/a`, the second an em-dash.
`chimney` is the current `n/a` row: its report holds no mutants. Printing
`0.0 %` for a module a mutator cannot touch would read as a test-quality
failure where there is no bar to fail.


### Known equivalent mutants

A mutation score is not a coverage target: some mutants are **equivalent** —
the mutated program computes the same observable value as the original, so *no*
test can kill them. Chasing them is how a suite grows LOC without gaining
kill capacity. The 40 mutants below were each read against the source and
carry a checkable reason. **Re-triaging them is wasted work; if one of them is
ever killed, the equivalence claim was wrong and this table is the bug report.**

Keyed `(file, line:column, mutator → replacement)` so a key survives
renumbering only as far as the next edit to the file — re-verify a row whose
line has moved rather than trusting it. Lines below are the current tree's;
all 40 are still present (survived or timed out) in the 2026-12-04 report,
which ran a few commits earlier, so its own line numbers can differ by a few.

#### `core` — 18 (16 of its 44 survivors, 2 of its 5 timeouts)

Every one is a perf fast path whose general path computes the same value. Not
certified here: the remaining survivors, in code added since the last triage —
`optics/Children.scala` (14, plus 13 no-coverage), `Plated.scala:77,80,332,333,356`
(10) and `PSVec.scala:179,356` (3); `IntArrBuilder:17:8` is under
[Timeout oscillation](#timeout-oscillation).

| file | line:col | mutation | why it cannot be killed |
|---|---|---|---|
| `data/IntArrBuilder.scala` | 17:12 | `len == arr.length` → `!=` (`append`) | With `!=` the builder grows on every *non-full* append, so `len` never reaches `arr.length` and the would-be overflow is unreachable; `freeze` trims to `len`, so the returned array is identical — only extra allocation. (Timed out this run.) |
| `data/IntArrBuilder.scala` | 28:10 | `cap < minCap` → `false` (`doubleTo`) | Returns `arr.length * 2` at once. `grow` is only ever called as `grow(len + 1)` with `len == arr.length ≥ 1`, and `2L ≥ L + 1` for every `L ≥ 1`, so capacity still suffices. |
| `data/IntArrBuilder.scala` | 28:14 | `<` → `<=` | Doubles one step further than needed; capacity still `≥ minCap`. |
| `data/IntArrBuilder.scala` | 28:14 | `<` → `==` | The loop body runs only while `cap == minCap` (reachable only at `L = 1`), and every exit value is still `≥ minCap`. |
| `data/IntArrBuilder.scala` | 37:8 | `len == arr.length` → `false` (`freeze`) | Always trim-copies instead of aliasing; same elements, one extra array. |
| `data/ObjArrBuilder.scala` | 17:8 | guard → `true` (`append`) | Grows before every append; `grow(len + 1)` guarantees the slot. (Timed out this run.) |
| `data/ObjArrBuilder.scala` | 43:12 | guard → `true` (`appendAllFromPSVec`) | Grows unconditionally; capacity is `≥ len + n` either way. |
| `data/ObjArrBuilder.scala` | 43:20 | `>` → `>=` | Grows one element early. |
| `data/ObjArrBuilder.scala` | 49:14 | `<` → `<=` (`doubleTo`) | As `IntArrBuilder` 28:14. |
| `data/ObjArrBuilder.scala` | 65:8 | `len == arr.length` → `false` (`freezeArr`) | Always trim-copies. |
| `data/PSVec.scala` | 74:16 | `i >= length` → `==` (`equals` loop) | `i` starts at 0 and advances by exactly 1, so `>=` first holds precisely where `==` does. |
| `data/PSVec.scala` | 113:10 | `n == 0` → `false` (`Functor.map`) | The general path allocates a 0-length array and `PSVec.unsafeWrap` normalises length 0 back to `Empty`. |
| `data/PSVec.scala` | 142:14 | `i >= n` → `==` (`foldRight` loop) | `i` advances by one. |
| `optics/Plated.scala` | 250:12 | `depth >= transformRecursionLimit` → `true` | Routes every internal node to the heap machine, which computes the same value — only the on-stack → heap switch point moves. |
| `optics/Plated.scala` | 250:18 | `>=` → `<` | Same: everything goes to the heap machine. |
| `optics/Plated.scala` | 250:18 | `>=` → `>` | Switches one level deeper. |
| `optics/Plated.scala` | 250:18 | `>=` → `==` | `depth` advances by one, so `==` fires at the same node `>=` would. |
| `data/MultiFocus.scala` | 395:39 | `math.max(n, 16)` → `math.min` | A capacity *floor*: `ObjArrBuilder` grows on demand and floors its own capacity at 1. Deliberate perf tuning, invisible to any value assertion. |

A deep-`transform` test is still worth having as a **stack-safety** test — but
it will not kill the four `Plated:250` mutants, so it must be justified on its
own terms.

#### `circe` — 4 (all of circe's survivors)

Measured on 2026-12-08, after the fallible-write rework (`project
circeIntegrationJVM; stryker`): 54 killed, 4 survived, none uncovered. The
generated table above still shows the last release's run.

| file | line:col | mutation | why it cannot be killed |
|---|---|---|---|
| `JsonFocus.scala` | 121:10 | `path.length == 0` → `false` (`Leaf.to`) | Falls through to `readPath(json, [])`, which returns `Right(json)` at `i = 0`; the same decode runs, and the deferred writer evaluates `modifyPath(json, [])(_ => encoder(b))`, which is `encoder(b)` — exactly the shortcut's value. |
| `JsonFocus.scala` | 141:10 | `path.length == 0` → `false` (`Leaf.create`) | `modifyPath(json, [])(_ => encoder(a))` is `encoder(a)`, and settling a walk that did not miss returns it unchanged. |
| `JsonWalk.scala` | 39:12 | `i >= path.length` → `==` (`readPath` loop) | `i` starts at 0 and the only recursive call is `i + 1` from inside the `i < path.length` arm. |
| `JsonWalk.scala` | 100:12 | `i >= path.length` → `==` (`modifyPath` loop) | Same. |

The fused `write` and `transform` have no root shortcut, so the two mutants the
old `modifyImpl` / `placeIor` shortcuts carried are gone with them.

The *other* copy of the array-bounds check in this file (`JsonWalk.scala:53`,
`readPath`) is **not** equivalent — it survived for years because
`JsonIndexBoundsSpec` drove only the write twin, and a differential oracle
killed all six of its variants in 2026-09.

#### `schemes` — 8 of 29

All eight are in
[`UntypedSchemes.scala`](https://github.com/Constructive-Programming/eo/blob/main/schemes/src/main/scala/dev/constructive/eo/schemes/UntypedSchemes.scala),
the `Plated`-driven engine. Not certified here: the 21 survivors (plus 6
timeouts and 1 no-coverage) in `Engine.scala`, the typed pattern-functor engine
added in 2026-12.

| file | line:col | mutation | why it cannot be killed |
|---|---|---|---|
| `UntypedSchemes.scala` | 106:14 | `depth >= OnStackLimit` → `==` (`unfoldCoalgRec`) | `depth` advances by one, so the switch happens at the same node. |
| `UntypedSchemes.scala` | 106:14 | `depth >= OnStackLimit` → `>` | Switch-point shift by one frame; `unfoldCoalgHeap` computes the same value. |
| `UntypedSchemes.scala` | 110:10 | `k == 0` → `false` | Leaf fast path: the general path builds a 0-length array and `combine(PSVec.unsafeWrap(empty)) == combine(PSVec.empty)`. |
| `UntypedSchemes.scala` | 138:10 | `children.isEmpty` → `false` (`unfoldCoalgHeap.enter`) | Pushes a frame with a 0-length `out`; the driver immediately takes the `else` arm and calls the same `combine(Empty)`. |
| `UntypedSchemes.scala` | 176:14 | `depth >= OnStackLimit` → `==` (`foldInPlaceRec`) | As 106:14. |
| `UntypedSchemes.scala` | 176:14 | `depth >= OnStackLimit` → `>` | As 106:14. |
| `UntypedSchemes.scala` | 180:10 | `k == 0` → `false` | As 110:10, with `alg` in place of `combine`. |
| `UntypedSchemes.scala` | 207:10 | `arr.length == 0` → `false` (`foldInPlaceHeap.enter`) | As 138:10. |

#### `jsoniter` — 8 of 62

| file | line:col | mutation | why it cannot be killed |
|---|---|---|---|
| `JsoniterTraversal.scala` | 66:8 | `spans.isEmpty` → `false` (`to`) | `decodeSpans` on an empty span list returns `(Nil, PSVec.unsafeWrap(new Array(0)))` = `(Nil, Empty)` — the same `MultiFocus`. |
| `JsoniterTraversal.scala` | 230:8 | `spans.isEmpty` → `false` (in-place `to`) | As 66:8. |
| `JsoniterTraversal.scala` | 156:10 | `written == n` → `false` | Falls to the tight-copy branch, which copies `written == n` elements: same contents. |
| `JsoniterTraversal.scala` | 157:15 | `written == 0` → `false` | Tight-copies a 0-length array; `unsafeWrap` normalises it to `Empty`. |
| `PathParser.scala` | 37:12 | `pos >= s.length` → `==` (`parseSteps`) | Every call site passes `pos ≤ s.length` (`1` on a non-empty input, `end` from a scanner that stops at `s.length`, `pos + 2` under `pos + 1 < s.length`, `end + 1` under `s.charAt(end) == ']'`), so `>=` and `==` coincide. |
| `PathParser.scala` | 49:12 | `pos >= s.length` → `==` (`parseField`) | Called only as `parseField(s, pos + 1, …)` under `pos < s.length`, so `pos ≤ s.length`; the `charAt` in the right disjunct is still guarded at the only dangerous value. |
| `PathParser.scala` | 65:18 | `pos + 1 >= s.length` → `==` (`parseIndex`) | Guarded by `pos < s.length`, so `pos + 1 ≤ s.length`. |
| `PathParser.scala` | 74:19 | `end >= s.length` → `==` (`parseIndex`) | `scanEnd` stops at `s.length`, so `end ≤ s.length`. |

**Not certified here:** the 50 `JsonPathScanner.scala` survivors, the 3 in
`JsonSlice.scala:54` (`hashCode` loop) and `JsoniterPrism.scala:209:8`. The
scanner's were triaged into classes (end-of-input `>=` → `==` on cursors that
advance by one; empty-container fast paths), but one class was measured
*wrong* in 2026-09: a key guard of the shape
`kpos >= until || bytes(kpos) != '"'` was called equivalent under `>=` → `>`
and is in fact killable, because with `>` the left disjunct is dead-false at
`kpos == until` and the right disjunct then reads a byte past the slice.
**Any guard whose right-hand side indexes the array needs the reachability of
`pos == length` checked individually** before it may be called equivalent —
which is why those rows are absent from the table above.

#### Timeout oscillation

A handful of the builder mutants (`IntArrBuilder:17:8` / `17:12`,
`ObjArrBuilder:17:8` / `17:12`, `IntArrBuilder:28:10 → true`,
`ObjArrBuilder:49:10 → true`) alternate between `Timeout` and `Survived`
between runs: forcing a grow on every append makes the builder quadratic,
which sometimes trips the per-mutant timeout and sometimes does not. Both
statuses are equivalent-mutant outcomes, but only `Timeout` counts as
*detected*, so a module's survivor count can move by one or two with no change
to the suite. Do not read such a delta as a regression.


## Regenerating these numbers

```sh
# Statement / branch coverage (cross-module aggregate):
SBT_OPTS="-Xmx6g" sbt coverageAll
#   → target/scala-3.9.0/scoverage-report/  (HTML + scoverage.xml)

# Mutation testing across the runtime-logic modules:
SBT_OPTS="-Xmx6g" sbt mutationAll
#   → <module>/target/stryker4s-report/<ts>/  (index.html + report.json)

# Rewrite the tables above from those reports + CompositionMatrixSpec:
python3 site/tools/gen-qa-report.py            # in place
python3 site/tools/gen-qa-report.py --check     # CI: non-zero if stale
```

Both aliases relax the always-on `-Werror` (`tlFatalWarnings`) first, since
instrumented sources can surface `-Wunused` warnings; the larger heap is
because the `set` reapply re-evaluates the Laika docs settings. Mutation runs
use `project <m>; stryker`; the module-scoped `<m>/stryker` form works too
(upstream fixed it in 0.20.4 — before that it resolved `loadedTestFrameworks`
from the aggregating root project and marked every mutant `NoCoverage`) — see
[`project/plugins.sbt`](https://github.com/Constructive-Programming/eo/blob/main/project/plugins.sbt).

The [`quality.yml`](https://github.com/Constructive-Programming/eo/blob/main/.github/workflows/quality.yml)
workflow runs all three on every release tag (and on demand via
`workflow_dispatch`), uploading the HTML reports and the regenerated tables as
build artifacts.
