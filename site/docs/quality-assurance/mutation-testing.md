# Mutation testing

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

Caveats on the table:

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
  The fallible-write laws (#117) shipped with their negative fixtures, N1–N13
  in the same spec: each breaks one clause of `ConditionalWriteLaws` /
  `ConditionalTraversalLaws` (a refused write that keeps the focus, a partial
  multi-focus write, a Strict optic passing a miss through, a rebuild that
  drops an inner rejection, …) and must fail it while a lawful fixture passes.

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


## Known equivalent mutants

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

### `core` — 18 (16 of its 44 survivors, 2 of its 5 timeouts)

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

### `circe` — 4 (all of circe's survivors)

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

### `schemes` — 8 of 29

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

### `jsoniter` — 8 of 62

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

### Timeout oscillation

A handful of the builder mutants (`IntArrBuilder:17:8` / `17:12`,
`ObjArrBuilder:17:8` / `17:12`, `IntArrBuilder:28:10 → true`,
`ObjArrBuilder:49:10 → true`) alternate between `Timeout` and `Survived`
between runs: forcing a grow on every append makes the builder quadratic,
which sometimes trips the per-mutant timeout and sometimes does not. Both
statuses are equivalent-mutant outcomes, but only `Timeout` counts as
*detected*, so a module's survivor count can move by one or two with no change
to the suite. Do not read such a delta as a regression.
