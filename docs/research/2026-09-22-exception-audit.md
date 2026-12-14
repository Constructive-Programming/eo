---
date: 2026-09-22
topic: exception-audit
status: pass 1 landed (circe walk + jsoniter path construction); P1 decided — (a) documented + pinned, carrier tracked as #117; classes C, F, G closed by #117 P3/P4/P6 (2026-12-09)
scope: src/main of core, laws, circe, avro, jsoniter, zio, kyo, schemes, generics
---

# Exception audit — `throw` as control flow, and its sibling `catch NonFatal`

Trigger: "find anywhere we might be abusing exceptions, e.g. using `throw` as control flow."
This is the inventory, the verdict per site, and what changed.

## Headline

- **One real control-flow exception existed** — circe's `JsonWalk.MissSignal` (a private
  `ControlThrowable` used as a non-local exit). Removed in this pass; the walk threads `Either`.
- **One public constructor family threw on parseable input** — `JsoniterPrism.fromPath` /
  `JsoniterTraversal(path)`. Both are now a SINGLE `fromPath` that returns `Either[String, …]`; the
  throwing forms are gone (breaking change, recorded in `mima.sbt`).
- **33 `catch NonFatal` sites, 20 `throw`/`sys.error` statements** in `src/main`. Most catches are
  the *correct* boundary pattern (a third-party throwing API converted into `Either`/`Ior` once).
  The ones that matter are the **silent write fallbacks** in `avro`/`jsoniter`, because they report
  success while writing nothing — a product decision, not a mechanical fix (P1 below).
- **`core`, `laws`, `zio`, `kyo`, `generics` contain no exception-based control flow at all, and
  `schemes` none at run time.** Every `throw` there is a JDK collection contract, an unreachable
  invariant guard, or the documented poisoned read of `Unfold.algebra` (since removed: #117 P1 made
  it unrepresentable). The one compile-time exception is `schemes`' `FuseMacro.CannotFuse` (A
  below): a macro-internal escape, kept with its verdict.

## How to re-run the inventory

```sh
# throw statements + sys.error (statement position; ignores prose mentions)
grep -rn --include=*.scala -E '^\s*(else )?throw new|sys\.error|fold\([a-z] => throw' */src/main

# every NonFatal catch (both spellings: bare and scala.util.control-qualified)
grep -rn --include=*.scala -c 'case NonFatal' */src/main
grep -rn --include=*.scala -E 'case scala\.util\.control\.NonFatal' */src/main

# throwable-as-control-flow markers
grep -rn --include=*.scala -E 'ControlThrowable|NonLocalReturn|ControlFlow' */src
```

### What is out of scope, and why

`src/test` and `benchmarks/src/main` were read but not counted: the throws there are
`throwAn[…]` assertions, fixture helpers (`fold(f => throw …, identity)`), and `ConfluentWire.SchemaById`
stubs — which exist *because* of G, not as separate findings. `src/main` is where a throw can reach a
library user.

## Taxonomy and verdicts

### A. Throwable as a control-flow signal — the abuse class

| Site | Pattern | Verdict |
|------|---------|---------|
| `circe/.../JsonWalk.scala` (was `MissSignal`, `miss()`, `try`/`catch` in `modifyPath`) | private `ControlThrowable` thrown by the walk and by the terminal callback, caught in the same method | **Removed (2026-09-22).** `modifyPath` now takes `f: Json => WalkResult` (`JsonFailure \| Json`) and short-circuits on the failure arm; the module has no `try`/`catch` left. Zero cost — see below. |

The design was *disciplined* — `ControlThrowable` carries no stack trace, is invisible to
`NonFatal`, and could not escape `modifyPath`. But it was the one place in the codebase where a
failure was signalled by unwinding the stack instead of by returning a value, and it made every
consumer (`JsonFocus`: 8 `modifyPath` call sites raising `miss` 7 times; `JsonTraversal`: 1) spell a
failure as `JsonWalk.miss(...): Nothing` — a signature that lies about what the call does. Nothing
else in the tree does this at run time.

| Site | Pattern | Verdict |
|------|---------|---------|
| `schemes/.../FuseMacro.scala` (`CannotFuse`, `fail`, `attempt`) | `FuseMacro` extends `BasisMacro` and overrides its `fail` (a `report.errorAndAbort` for `Basis.derived`) to throw a private `NoStackTrace` object, caught in `attempt` to expand the unfused `cataRun` / `anaRun` / `hyloRun` instead | **Kept (macro-internal escape, recorded 2026-12-10).** It runs only inside the compiler, while a fused `cata` / `ana` / `hylo` expands; nothing is thrown or caught in the code it writes, and it cannot escape `attempt`. The fallback is the design: where `F`'s cases cannot be read (`F` a type parameter, a functor the derivation does not take) the scheme is not fused and runs the runtime version, which is correct, only slower. The cost of the escape: a classification bug reachable from `fuse` also degrades silently to the runtime version, with no message. Returning `Either` from every `BasisMacro` reader `fuse` calls (`casesOf`, `shape`, `paired`, …) would replace it; not worth the churn while the fallback is lawful. The differential suites (`FusedSchemesSuite`) cannot tell a scheme that fell back from one that fused (both give the same result); only the `SchemesTiersBench` rows show it. |

### B. `throw` on input that has a representable failure

| Site | Pattern | Verdict |
|------|---------|---------|
| `jsoniter/.../JsoniterPrism.scala` (`fromPath`), `JsoniterTraversal.scala` (`apply`) | `PathParser.parse` returns `Either[String, ...]`; the caller discarded it and re-threw as `IllegalArgumentException` | **Fixed (2026-09-22), the honest way round:** both companions now expose ONE string-path constructor, `fromPath`, returning `Either[String, …]`. The throwing `fromPath` and `JsoniterTraversal.apply(path)` were REMOVED rather than kept as edges (breaking; `mima.sbt` records it) — a path is data, so the type says so and there is no throwing twin to reach for. |

### C. Silent fallbacks driven by `catch NonFatal` — the consequential class (P1, closed 2026-12-09)

**Closed by #117 P3 (jsoniter) and P4 (avro).** Writes now return `Conditional[…Failure, T]` on the
unchanged carriers, so `from` has somewhere to put a failure: every write-side catch below either
became a rejection (`EncodeRefused`, `BinaryParseFailed`, `JsonParseFailed`, `DecodeFailed`) or was
deleted. No write in `avro` or `jsoniter` reports success while writing nothing. The remaining
`catch NonFatal` sites in `avro/src/main` are the class-D boundaries (apache-avro, Jackson, kindlings
and jsoniter-scala throw) and the read-side downgrades of C.2. The table keeps the original
findings, each with its resolution.

These are the sites that can lose data quietly. All of them sit at `Optic.from`, which is **total by
type** (`from: F[X, B] => T`): there is nowhere in the signature to put a failure, so the code catches
the throwable and returns the input unchanged.

| Site | Behaviour on failure |
|------|----------------------|
| `avro/.../AvroFocus.scala` — 3 catches returning the input record (`navigateForWrite` on `Leaf` + `Fields`; 4 more on the old `*Impl` silent tier were deleted with `*Unsafe` in issue #101) | `replace` on a record focus returns the ORIGINAL record; the caller sees success. (5 further catches on the `Ior` tier return the input WITH an `Ior.Both` failure chain — same write result, but diagnosed.) **Resolved by #117 P4 (2026-12-09):** `AvroCodec.encode` returns `Conditional[Throwable, Any]`, the write closures return `Conditional` with no catch, and a refused encode refuses the write with `EncodeRefused(step, cause)` on every face. The `Ior` write tier is deleted. |
| `avro/.../circe/AvroJson.scala:442`, `avro/.../jsoniter/AvroJsoniter.scala:499` | unparseable Avro bytes re-apply the retained subtree: document bytes unchanged, success reported. **Resolved by #117 P4:** the `.avro` faces refuse with `BinaryParseFailed` (bytes written back that do not parse) or `JsonParseFailed` (a focused subtree that is not a value of the schema), in either mode. |
| `jsoniter/.../JsoniterTraversal.scala` (`encodeAll`, was `:71`; shared by the `inPlace` face since 2026-10-25) | a focus whose encode throws **keeps its original bytes** while the other foci are written — a partially applied write reported as success. **Resolved by #117 P3 (2026-12-09):** `JsoniterTraversal.write` collects every refusal (`EncodeRefused` among them) and refuses the whole write with one `Rejection`. |
| `jsoniter/.../JsoniterTraversal.scala` (`decodeSpans`), `JsoniterPrism.scala` (`scanRange`, was the root-prism `scan`; one inline body shared by the whole-array prism and its `inPlace` face since 2026-10-25, and by the in-place `.raw` focus, whose well-formedness check is a `readFromSubArray` of a `skip`-only codec) | a jsoniter decode throw downgrades to "no focus". **Resolved for writes by #117 P3 (2026-12-09):** the catch now yields `DecodeFailed`, and a write over such a focus is refused in either `ConditionalMode`; reads still treat it as a miss. |
| `avro/.../jsoniter/AvroJsoniter.scala:273` (`parseSlice`) | same, as `Option[Any]`. **Resolved for writes by #117 P4:** the write path uses `parseSliceOrReject` (`JsonParseFailed` with the real cause); `parseSlice` stays as the read-side miss. |

Two different things are mixed here and deserve different treatment:

1. **Write-side silence is a doctrine violation.** `AvroWalk.requireFieldNamed`'s own scaladoc
   (`avro/.../AvroWalk.scala:485-489`) names this exact failure class as the thing to avoid: *"reads
   return `None` and writes pass the payload through unchanged while reporting success"*. The
   fallbacks above are that shape, one layer below where the schema can check.
2. **Read-side downgrade is defensible** (a miss is a miss), but the exception does double duty:
   jsoniter hands back ONE exception type for "these bytes are malformed" *and* "these bytes are
   fine but not this codec's shape", so a corrupt document is indistinguishable from an ordinary
   miss. `avro`'s `AvroCodec` does not have this problem — it wraps into typed `AvroFailure` cases at
   the boundary.

The real fix is the **failure-typed write** already scoped in
`docs/brainstorms/2026-06-10-failure-typed-build-biaffine.md` — a carrier whose `from` can miss
(`BiAffine` / `WriteCompose`), which is exactly "every remaining hole in the family space". Interim
options, cheapest first:

- (a) **Document + pin**: keep the pass-through, state it on each member's scaladoc, and add tests
  pinning it as intended (today only the `Ior` surface's failures are pinned). — **DECIDED AND
  LANDED 2026-09-22**; see "What landed" items 4-5.
- (b) **Fail loud**: delete the `catch` and let the encoder's throwable propagate out of
  `replace`/`modify`. This is a **behaviour change** on a public API — writes that used to no-op now
  raise — so it needs an explicit decision. Rejected for now.
- (c) **Carrier**: change nothing locally; land it in the biaffine spike. — the destination, tracked
  as **issue #117**, which carries the site-by-site case list.

A diagnostic wart in the same family, worth fixing when (c) lands: on the avro record face an
**encode** failure surfaces as `AvroFailure.DecodeFailed` (`AvroFocus.decodeOrFail`'s `onHit` arm,
`AvroFocus.scala:41-46`), so the failure names the wrong seam. The pinned test asserts the case, not
the name. **Fixed by #117 P4:** an encode refusal is `AvroFailure.EncodeRefused(step, cause)`, and
`AvroWriteCorrectnessSpec` pins it on the record and byte faces, `create` included.

### D. Third-party throwing API → structured failure at one boundary — the correct pattern

| Site | Verdict |
|------|---------|
| `avro/.../AvroCodec.scala` (5 catches), `AvroBinaryCursor.scala` (6; an `*Uncaught` internal body plus a single public wrapper), `ConfluentWire.scala` (4) | **Keep.** apache-avro, Jackson and kindlings all throw; converting once at the edge into `AvroFailure.BinaryParseFailed` / `DecodeFailed` / `EncodeFailed` / `ResolveFailed` / `SchemaResolutionFailed` is what that type is for. The `walkElementsUncaught` ↔ `locateElements` naming split (`AvroBinaryCursor.scala:94`, `:129`) makes the boundary explicit. |
| `avro/.../AvroProbe.scala` (`encodeRecord`, `encodeValue`, `buildQuietly`, `pairsOf`; added 2026-11-25 with the differential codec probe, issue #100) | **Keep.** Two boundaries, both deliberate. The first two are the codec boundary proper: kindlings encoders throw on a value their schema cannot carry and a validating `vulcan.Codec` throws on one its validation rejects, and the probe's whole contract is that a refused SENTINEL degrades to the name/position rule instead of becoming a new failure surface at `.field` construction. The second two are the same contract for the extension point (`Slots` is user-implementable) — a throw there must not escape into optic construction either. Nothing is swallowed that a caller could act on: the probe's abstention is the pre-existing behaviour, not an error. |
| `avro/.../AvroFocus.scala` (`encode`; added 2026-12-10, 2.0 review) | **Keep.** The optics' one catch around a user `AvroCodec`. The 2.0 SPI says a codec refuses by returning a rejection, but a codec written against the 1.x SPI (`def encode(a: A): Any`) still compiles (`Conditional[Throwable, Any]` is bounded below by `Any`) and refuses by throwing, as 1.x codecs did; 1.3.0 caught that throw on every write path. Every optic write (record and byte faces, prisms and traversals, `.fields` overlays, `AvroRecordPrism.reverseGet`) encodes through `AvroFocus.encode`, so one catch there turns the throw into the same `EncodeRefused` a returned rejection gives. `AvroWriteCorrectnessSpec` pins it with a throwing codec on both faces. The standalone `AvroCodec.encodeValue` / `encodeOrReject` (bridge `bytesPrism` / `render`) do not catch: they hold the codec to the 2.0 contract. |
| `circe/.../JsonFailure.scala` (`parseInputIor` / `parseInputUnsafe`), every `Ior` member on `JsonPrism` / `JsonTraversal` | **Keep / exemplar.** No throwable anywhere in a public failure path. |
| `jsoniter` decode + scan (3 catches), `avro/.../AvroJsoniter.scala:273` | **Keep as mechanism** — jsoniter ships no `Either`-returning read API, so the catch *is* the boundary. See C.2 for the two-meaning caveat. |

### E. `throw` at optic-construction time (loud by design)

| Site | Verdict |
|------|---------|
| `avro/.../AvroWalk.scala:414`, `:466`, `:475`, `:510`; `avro/.../AvroTraversal.scala:192`, `:194`, `:201` | **Keep (for now).** These fire from macro-expanded `.field` / `.fieldNamed` calls when schema and case class disagree — i.e. at the call site that is wrong, with the candidate names in the message. Construction-time is eager, not deferred. An `Either`-returning constructor would push a schema-vs-case-class match into every user's happy path for a condition they cannot act on; the same shape as B is available if that changes. |
| `avro/.../AvroWalk.scala:272`, `:287` (`sys.error`) | **Keep.** Defensive arms of `rebuildStep`, unreachable while the walk's schema descent holds. Note they would surface as a silent no-op write through C's catch — one more argument for (a)/(b) above. |

### F. Invariant guards (unreachable by construction) — closed 2026-12-09

**Closed.** Every guard below was reviewed and is either kept as a contract or fixed; none is a
failure a caller could act on. Nothing in this class is open.

| Site | Verdict |
|------|---------|
| `core/.../data/Conditional.scala` (`fold`, `rebuildWith`, `map2`: `IllegalArgumentException(NullRefused)`; added 2026-12-14) | **Keep.** `null` is not a valid `T` of `Conditional`: its success branch is a type test on `T`, erased to `isInstanceOf[Object]`, so a `null` success would otherwise be a `MatchError`, and accepting it would take an unchecked cast. The throw is a precondition guard with a message naming the rule; boundaries that meet `null` (apache-avro's runtime model) map it to a value of their own first (`AvroCodec.AvroNull`), so eo's own paths never reach it. Pinned by `ConditionalWriteSpec`. |
| `core/.../MultiFocus.scala:289` (`pickSingletonOrThrow`) | **Keep.** Called only from `Composer` bridges whose source optic is single-focus by type; the 2026-04-23 code-quality review reached the same conclusion. Pinned by `InternalsCoverageSpec`. |
| `core/.../MultiFocus.scala:94` (`MultiFocusFromList[Option]`) | **Keep.** `Option`'s carrier cardinality is 0/1 by construction; reachable only if a user hand-writes an optic that lies about its focus count. |
| `core/.../PSVec.scala:191`, `:194`, `:204` | **Keep.** JDK collection contract (`apply` out of bounds, `head` on empty). Anything else makes `PSVec` the odd collection out. |
| `jsoniter/.../JsonSlice.scala` (`JsonSlice.apply(bytes, offset, length)`, `Objects.checkFromIndexSize`; added 2026-10-25, and reached by the `bytes.jsonSlice(offset, length)` extension; `JsonSlice(ByteBuffer)` takes its range from the buffer and cannot fail) | **Keep.** JDK range contract (`Arrays.copyOfRange`, `ByteBuffer.wrap`, jsoniter-scala's own `readFromSubArray`): a fail-fast check at the boundary, so no optic ever scans an out-of-range slice. Offsets are the caller's arithmetic over an array it holds, not data read off the wire — unlike a path (B), there is no input a caller would want to recover from. |
| `core/.../optics/Unfold.scala:127` | **Fixed (#117 P1).** `Unfold` is now `Optic[Nothing, T, Nothing, B, Forget[F]]`: the read side is unrepresentable (`to(s: Nothing) = s`), so the vestigial `to` and its throw are gone. `UnfoldSpec` pins that read-side operations do not type-check. |

### G. Throwing callback contracts (user code must throw) — closed 2026-12-09

**Closed by #117 P4 / P6.** No callback contract in `src/main` requires user code to throw.

| Site | Verdict |
|------|---------|
| `avro/.../ConfluentWire.scala:64` — `type SchemaById = Int => Schema` | **Fixed (#117 P6, 2026-12-09).** `type SchemaById = Int => Either[Throwable, Schema]`: a failed lookup is a `Left`, reported as `SchemaResolutionFailed(id, cause)`, and only successful lookups are cached. `SchemaById.catching(lookup)` adapts a client that throws — the one catch, at that third-party boundary (class D). Fixtures return `Left` instead of throwing. |
| `avro/.../vulcan/AvroVulcan.scala:42`, `:43` | **Fixed (#117 P4, 2026-12-09) for `encode`.** `AvroCodec.encode` returns `Conditional[Throwable, Any]`, so vulcan's encode `Left` becomes a rejection carrying `AvroError.throwable`, and `WholeRecordBuilder.toRecord` returns `Conditional` (its codec-leaf arms threw before). The schema resolution in the opt-in `given` still throws at the given site — a construction-time check (class E): a summon must produce a codec, and the `Either`-returning `AvroVulcan.codec[A]` is the non-throwing form. |

## What landed in this pass (2026-09-22)

1. **`circe/.../JsonWalk.scala`** — `MissSignal` / `miss` deleted; `modifyPath` takes
   `f: Json => WalkResult` and the union failure arm short-circuits every splice frame
   (`case failure: JsonFailure => failure`). Call sites updated in `JsonFocus.scala` (8) and
   `JsonTraversal.scala` (1). Public behaviour is unchanged: the whole root-aggregate suite passes
   (`sbt test`, every module green, 0 failures), including every law-based spec and
   `JsonIndexBoundsSpec`'s mutant-hunting bounds property.

   **The channel is a union, not an `Either`** (`type WalkResult = JsonFailure | Json`). Framing the
   failure as a value is what matters; `Either` would additionally box `Right`/`Left` once per
   splice frame for no information, since both arms are already heap objects. `[[readPath]]` keeps
   `Either` — it is tail-recursive, so it boxes once per *call* rather than once per hop, and its
   callers want the `Either` combinators.

   **Cost, measured** on the `OrderCirceBench.eoStreet` shape
   (`codecPrism[Order].field(_.customer).field(_.address).field(_.street).modifyUnsafe(_.toUpperCase)`,
   depth 3; B/op via `ThreadMXBean.getCurrentThreadAllocatedBytes`, 200k iterations after 4x200k
   warmup — the same quantity JMH's `-prof gc` reports, and the one the `JsonWalk` scaladoc quotes;
   three runs, identical to the byte):

   | | before (`ControlThrowable`) | after (union) | delta |
   |---|---|---|---|
   | hit | 1080 B/op | 1080 B/op | **0** — no box per frame |
   | miss | 80 B/op | 40 B/op | **-40 B/op** (the old design allocated a `MissSignal` Throwable on top of the failure) |

   (An intermediate `Either[JsonFailure, Json]` revision measured +64 B/op on the hit path, which is
   what motivated the union.) CI's `bench-pr.yml` should still confirm ns/op on a quiet machine: this
   pass could not run JMH locally, because the `benchmarks` project depends on `kyoIntegration`,
   which needs JDK 25.

2. **`jsoniter/.../JsoniterPrism.scala` + `JsoniterTraversal.scala`** — one string-path
   constructor each, `fromPath`, returning `Either[String, …]`; the throwing forms are deleted
   (breaking; `mima.sbt` + CHANGELOG carry the migration). Messages are unchanged, so
   `PathParserBoundarySpec`'s contract holds; the pins in `JsoniterPrismSpec` /
   `JsoniterTraversalSpec` assert the `Left` payloads (malformed path, `[*]` redirect). Call sites
   migrated across the jsoniter/avro specs (a test-scope `JsoniterPathFixtures` unwraps literal
   paths), the benchmark harnesses (fail-fast on literal paths), the docs site and the agent
   skill.

3. **`circe/src/test/.../JsonWalkSpec.scala`** — new contract pins: a terminal failure comes back
   as-is (the same object, never a partially rebuilt document), a miss below the root short-circuits
   every splice frame, `f` does not run on a miss, and a throwable from `f` propagates instead of
   being swallowed as a miss.

4. **P1 (a) — the write-side pass-through is now documented wherever a user meets it**: a normative
   bullet in `AvroPrism`'s and `JsoniterPrism`'s *Laws & preconditions*, a paragraph in
   `JsoniterTraversal`'s class doc, the `AvroFocus.navigateForWrite` writer contract, and the two
   user-facing pages (`site/docs/integrations/avro.md`, `.../jsoniter.md`). Each states the rule
   (silent tier: input unchanged, success reported; `*Ior` tier: the diagnostic), not just the
   behaviour.

5. **P1 (a) — pinned as INTENDED, so it cannot drift before the carrier lands**:
   `AvroWriteCorrectnessSpec` ("an encoder that throws on the NEW value passes the record through")
   proves the decode works and only the encode refuses, then asserts the silent tier returns the
   *same* record instance while the Ior twin carries `DecodeFailed`;
   `JsoniterTraversalWriteSpec` pins the PARTIAL case (`[1,2,3]` + `_+1` through an odd-refusing
   codec → `[2,2,4]`: one element keeps its ORIGINAL bytes while its siblings are written) and the
   all-refused case (payload byte-identical). Both cite issue #117.

6. **Issue [#117](https://github.com/Constructive-Programming/eo/issues/117)** opened — "the
   fallible-write carrier (BiAffine) — where a total `from` forces a throw or a silent pass-through":
   the site-by-site case list, the acceptance sketch (laws with negative fixtures, `WriteCompose`,
   migration, and the 0 B/op allocation bar this pass established) and the non-goals.

## What to do next (priority order)

1. **P1 — decided** (C): (a) landed, carrier tracked as [#117](https://github.com/Constructive-Programming/eo/issues/117).
   This was the only finding here that can silently lose data.
2. **P2 — `SchemaById` `Either` combinator** (G) — **done (#117 P6, 2026-12-09):** `SchemaById` is
   `Int => Either[Throwable, Schema]`, with `SchemaById.catching` for a throwing client.
3. **Hygiene — ratchet** (below), so new `throw` / `catch NonFatal` in `src/main` is a conscious
   choice rather than an accident.
4. **Optional** — `AvroWalk`'s construction-time throws into `Either`-returning constructors with the
   throwing ones kept as edges (the shape used in B). Only worth it if a caller wants to react to a
   schema/optic mismatch instead of crashing.
5. **Destinations** — `docs/brainstorms/2026-06-10-failure-typed-build-biaffine.md` (a fallible
   `from`) and `Unfold.algebra`'s read-side hole are two faces of the same missing thing: a
   build-side failure channel.

### Ratchet (proposal — not landed)

A `tests/` spec that walks `*/src/main/**/*.scala`, counts `throw` in statement position and
`catch NonFatal`, and fails unless every site appears in a checked-in allowlist (this file's
inventory). That turns "move away from this practice" into a reviewable invariant instead of a
convention that decays. It would read the source tree from the test JVM — a new shape for this repo —
so it is worth doing only if the allowlist is expected to shrink.
