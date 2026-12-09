# Plan: fallible writes on the Affine carrier (#117), for 2.0.0

Status: implemented for 2.0.0 (P0–P7, 2026-12-09); revised 2026-12-08. Maintainer decisions:

1. Fallible writes ("BiAffine") **re-use the `Affine` carrier and the `Optional` family** instead of
   adding a parallel carrier: no new arms, instances, composers or fused paths.
2. Multi-focus writes are **all-or-nothing**: every refusal is collected, no partially written document.
3. The `*Ior` write tier and circe's `*Unsafe` writes are **removed in 2.0**.
4. circe, avro and jsoniter all support **strict and lenient miss handling**, chosen at construction
   through a `ConditionalMode` enum that defaults to `Strict`.

Inputs: issue #117, `docs/brainstorms/2026-06-10-failure-typed-build-biaffine.md`,
`docs/research/2026-09-22-exception-audit.md`.

## 1. Design: failure lives in `T` and `B`, the carrier stays `Affine`

### Why Affine already has every arm

`Affine[X, A]` with `X = (T, M)` has two arms: `Miss(fst: T)` (pass a `T` through) and
`Hit(snd: M, b: A)`. Both kinds of failure fit once `T` can carry a rejection:

| Situation | Today | Fallible optic |
|---|---|---|
| Hit, write succeeds | `Hit(m, a)` → `rebuild(m, b): T` | same; `rebuild` returns the new `S` |
| Hit, encoder/rebuild refuses | caught and swallowed, or thrown | `rebuild` returns a `Rejection` |
| Lenient miss | `Miss(s)` | `Miss(s)` — unchanged |
| Strict miss / malformed input | (not expressible) | `Miss(Rejection(reason))` — the pass-through `T` *is* the rejection |
| Inner write refused in a chain | n/a | outer `rebuild` receives `b: Conditional[E, A]` that is a `Rejection` and returns it |

So "BiAffine" is a **shape of `Optional`**, not a carrier:

```scala
// core/.../data/Conditional.scala
final class Rejection[+E](val failures: NonEmptyChain[E])        // equals/hashCode; allocated only on failure
opaque type Conditional[+E, +T] >: T = Rejection[E] | T               // erases to Object; success is T itself
object Conditional:
  inline def reject[E](e: E): Conditional[E, Nothing]
  extension [E, T](w: Conditional[E, T])
    inline def fold[C](onRejected: NonEmptyChain[E] => C, onOk: T => C): C   // one type test
    def toEither: Either[NonEmptyChain[E], T]; def toIor: Ior[Chain[E], T]; inline def getOrElse(t: => T): T
  given applicative[E]: Applicative[Conditional[E, *]]                // accumulating (Validated-style), no Monad

// core/.../optics/Optional.scala — a type alias, no new class
type ConditionalOptional[S, A, E] = Optional[S, Conditional[E, S], A, Conditional[E, A]]
```

`B = Conditional[E, A]` is what makes chains work with the existing machinery: an inner fallible optic's
`T` (`Conditional[E, A]`) is exactly the outer's `B`, so `Optional`'s fused `andThen` and
`Affine.assoc` compose two fallible optics **unchanged**. And because `Conditional[E, A] >: A`, a plain
`f: A => A` already conforms to `A => Conditional[E, A]`: callers write `.modify(_.toUpperCase)`, and a
user function may itself reject.

### Read failures, builds and `create` (decided 2026-12-08)

An attempt to add a `BiAffine` carrier with a third read case (`Unreadable(snd, fst)`) was built
and reverted (5f6a1ef5..9aded6c8, reverted in 2e326cea). It put the second failure on the focus
axis. The taxonomy's BiAffine is fallible focus × fallible *source*, and a carrier wraps `A` / `B`,
never `T`: a failing rebuild can only live in `T`. What was decided instead:

- **Three read outcomes, on `Affine` as it is.** `Hit`, `Miss(s)` (no focus, lenient) and
  `Miss(rejection)` (no focus when strict, or a focus that is there but does not read). This is
  `Schemes.elgotM` at one level: the coalgebra `S => M[Either[T, F[A]]]` fails, stops early with
  the answer, or yields a layer, and `M[Either[T, H]]` has the same three values as
  `Either[M[T], H]`. A stopped read keeps no address.
- **A focus that does not read refuses in either mode.** `ConditionalMode` governs absence only. This
  fixes the lenient `modify` that passed an undecodable circe focus through.
- **`replace` / `place` are partial puts**: they write where the focus reads, and return the read's
  rejection elsewhere. Laws: `readFails` (the fixture names such sources) and
  `readFailureRefuses`; `placePlace` applies when the written source still reads.
- **The source axis has two dimensions**: context-free or contextual, total or fallible. A codec is
  fallible focus × fallible context-free build: `Prism.conditional` / `ConditionalPrism` (`build: A =>
  Conditional[E, S]`). `Optional.conditional` is the contextual one.
- **`create` is build-then-write**: `path.replace(codec.reverseGet(a))(s)`. The address lives in
  the path optic's `Hit`, one optic out. A format module's prism is path ∘ codec fused, and exposes
  it as `create(a)` (circe: the former no-decode `place`).
- `B = Conditional[E, A]` stays (stock `andThen`); a plain-`B` form with a `WriteCompose` join, as the
  schemes use (`Unfold[M[B], B, F]`), is not built.

### What is re-used, unchanged

- `Affine`, `Affine.Miss` / `Hit`, and its `map`, `fold`, `traverse`, `assoc` instances.
- `Composer[Tuple2, Affine]`, `Composer[Either, Affine]`, `chainViaTuple2`, `Morph`.
- `Optional` (sealed class, `M`, `getOrModify`, `to`, `rebuild`, `modifyAt`, `modifyF`, every fused
  `andThen` overload, `Optional.fused`).
- `PartialAccessor[Affine]`, `ReadCompose` (`totalPartial`, `partialPartial`, `forgetPartial`): reads
  through a fallible optic need nothing new; a strict miss reads as `None`.
- Capabilities: `CanGetOption`, `CanModifyP`, `CanModifyF`, `CanFold` as they are.
- `MultiFocus[PSVec]` and the traversal classes for multi-focus (with `T = Conditional[E, S]`,
  `B = Conditional[E, A]`).
- The generic `.modify` / `.replace` extensions: on a fallible optic they return `S => Conditional[E, S]`.
  Total optics never see `Conditional` and pay nothing.

### What is new (small)

1. `Conditional` / `Rejection` (above).
2. **One rule for fallible `rebuild`s**: if `b` is a `Rejection`, return it unchanged. Provided once
   as `Conditional.rebuildWith(m, b)(ok: (M, A) => Conditional[E, T])` (an `inline` type test), used by every
   module optic and by the constructor below.
3. **Constructor** `Optional.conditional[S, A, E](getOrModify: S => Either[Conditional[E, S], A],
   write: (S, A) => Conditional[E, S]): ConditionalOptional[S, A, E]` — a `FromFunctions` instance whose write is
   wrapped by `rebuildWith`.
4. **Total → fallible lift** (`WriteCompose`), needed only because `B` differs (`A` vs `Conditional[E, A]`):
   `.conditional[E]` extensions on `GetReplaceLens`, `SimpleLens`, `MendTearPrism`, `BijectionIso`,
   `Optional` and the traversal classes. Each re-uses the class's own read and wraps its write with
   `rebuildWith` — e.g. a lens becomes `Optional.fused(getOrModify = s => Right(get(s)), …,
   rebuild = (s, b) => b.fold(Rejection(_), a => replace(a)(s)))`. Then
   `lens.conditional[E].andThen(jsonPrism)` is an existing fused `Optional ∘ Optional` path.
   For convenience, `andThen(inner: ConditionalOptional[A, C, E])` overloads on those classes call
   `.conditional` implicitly (concrete members, so they can also be added in 2.x).
5. `CanWrite[S, E, A] = CanModifyP[S, Conditional[E, S], A, Conditional[E, A]]` alias +
   `s.write[A, E](f)` extension.
6. `ConditionalMode` (below).

Multi-focus all-or-nothing: the traversal's rebuild runs every focus's `B`, collects each
`Rejection` with `Conditional.applicative`, and returns either the rebuilt `S` or the combined
`Rejection` — never a partial `S`.

Brainstorm forks: Q1 `from` unchanged; Q2 accumulate, all-or-nothing; Q3 `.conditional` embeds every
total and partial family; Q4 a fallible optic is any optic whose `T`/`B` are `Conditional` — the
"fallible source" row of the lattice is filled without a new carrier; Q5 see §3.

### `ConditionalMode` — `core/.../data/ConditionalMode.scala`

- `enum ConditionalMode { case Strict, Lenient }` in core; the laws mention it.
- Picks what a module optic's `to` puts in `Miss`: `Lenient` → `Miss(s)`; `Strict` →
  `Miss(Rejection(reason))`. Same arm, same allocation count as today on the lenient path.
- Stored as a `final val conditionalMode` on every module optic, copied by derived optics (`.field`, `.at`,
  `.each`, `.fields`, `.raw`, `.inPlace`, `.record`, `.json` / `.avro`). Zero cost on a hit.
- Root constructors take a trailing `mode: ConditionalMode = ConditionalMode.Strict`: `JsonPrism.path` /
  `fromPath`, `JsoniterPrism` / `JsoniterTraversal` `.path` / `.fromPath` (through
  `JsoniterPathConstructors.build` and the `path` macro, as an ordinary argument). Parameterless
  constructors (`codecPrism[S]` in circe and avro, `JsonPrism[S]`, `JsoniterPrism[S]`) get an
  overload taking `mode`. Every optic gets `.withConditionalMode(m)`.
- circe: `JsonWalk` already reports a reason. avro: `AvroWalk.walkPathArr` already returns
  `Left(failure)`.
- jsoniter, so Strict can tell absent from malformed: `JsonPathScanner.find` / `findAll` take
  `detail: Boolean`. False: the shared `Miss` sentinel as today (Lenient miss stays 0 B). True: a miss
  is `Span(-code, stepIndex)` (1 Absent, 2 WrongShape, 3 Malformed); 24 B, only on a Strict miss. A
  hit costs nothing extra. A decode that throws after a clean scan is a codec shape mismatch →
  `DecodeFailed` (settles audit C.2). New `JsoniterFailure`: `PathMissing`, `WrongShape`,
  `Malformed`, `DecodeFailed`, `EncodeRefused`.

## 2. Allocation budget and benchmarks

Hit: B/op unchanged (one `Affine.Hit`, as today). Lenient miss: unchanged. Strict miss: `Rejection` +
`NonEmptyChain` + failure (+24 B jsoniter `Span`). Refused encode: `Rejection` + `NonEmptyChain` +
failure (replaces a caught stack trace). Write path: one extra type test on `b`.

Rows: `OrderCirceBench` (`eoStreet` stays at its 2026-12-04 B/op; add `…StrictMiss`, `…LenientMiss`,
`…Rejected`); `OrderJsoniterBench` / `JsoniterBench` (hit replace, traversal modify, Lenient miss
stays 0 B, Strict miss, rejected); `OrderAvroBench` / `AvroEncodeRouteBench` (hit, Strict miss,
rejected); `CompositionBench` (`lens.conditional.andThen(jsonPrism)` vs hand-written: 0 B over the plain
prism); `OptionalBench` guard row (total `Lens ∘ Optional` unchanged).

## 3. Laws

No carrier laws needed (the carrier is `Affine`, already covered). New:

- `ConditionalWriteLaws[S, A, E]` over any Affine-carried fallible optic and a mode. No round trip is
  assumed (BiAffine: `decode(encode(a)) == a` may be false), so no law compares a value read back
  with the value written: `modifyIsReadThenPlace`, `placePlace` (last write wins),
  `canonicalAfterWrite`, `readValueAccepted`, `refusalPropagates`
  (`modify(_ => reject(e))(s)` on a hit is that rejection), `strictMissReports`,
  `lenientMissPassesThrough`, `getOrFailConsistent`. Overridable `write` / `place` let a module
  run the laws through its own fused writes.
- `ConditionalTraversalLaws`: success `t` ⇒ no refusal and `t` canonical (`modify(identity)(t) == t`);
  any refused focus ⇒ rejection containing every refusal.
- `WriteComposeLaws`: `(o.conditional ∘ bi).replace(c)(s) == bi.replace(c)(o.get(s)).map(o.replace(_)(s))`.
- Discipline wrappers in `laws/.../discipline/`.
- Negative fixtures (`tests/src/testkit`, asserted in `UnlawfulFixturesSpec`): N1 silent pass-through
  on a refused encode; N2 partial multi-focus write; N3 rejects every write; N4 "Strict" optic
  passing through on a miss; N5 "Lenient" optic rejecting or inventing a document; N6 a `rebuild`
  that drops an inner `Rejection` (writes anyway).
- Registration: core fixtures in munit `OpticLawsSuite`; circe `JsonPrismSuite`; jsoniter
  `JsoniterPrismWriteSuite`; avro `AvroPrismLawsSpec`. Both modes per module.

## 4. Migration per site

| Site | Before → after |
|---|---|
| `JsonPrism` / `JsonTraversal` | `Optic[Json, Json, A, A, Affine]` → `Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A], Affine]`; `JsonFocus.*Ior` / `*Impl` deleted |
| `JsonOpticOps` | `*Ior` write hooks and `*Unsafe` writes removed; `Json \| String` members return `Conditional`; read-side `get` / `getAll` stay `Ior` |
| `AvroCodec.encode` | returns `Conditional[Throwable, Any]` |
| `AvroFailure` | add `EncodeRefused(step, cause)` |
| `AvroFocus.scala:110,123,222` | closures return `Conditional[AvroFailure, IndexedRecord]`; no catch |
| `AvroFocus.scala:43,159,172,335,344` | deleted with the `*Ior` write tier |
| `AvroPrism`, `AvroRecordPrism`, `AvroTraversal`, `AvroRecordTraversal`, `AvroOpticOps` | `T` / `B` become `Conditional[AvroFailure, …]` |
| `AvroJson.scala:569`, `AvroJsoniter.scala:646` | silent `writer(slice)` → `Rejection(BinaryParseFailed)` |
| `JsoniterPrism.splice` (`:162-171`) | `encodeOrReject` boundary → `EncodeRefused`; `scanRange` (`:214`) → `DecodeFailed` in Strict |
| `JsoniterTraversal.encodeAll` (`:124`) | collects every refusal, rejects the whole write |
| `AvroVulcan.scala:42` | `throw` → `Rejection` |
| `Unfold.scala:127` | `Optic[Nothing, T, Nothing, B, Forget[F]]`; `vestigialTo` and the throw deleted |
| `ConfluentWire.scala:64` | `SchemaById = Int => Either[Throwable, Schema]` + `SchemaById.catching` |

Behaviour change: Strict default, so a generic `.modify` that finds no focus now returns a rejection
instead of the input. `withConditionalMode(Lenient)` restores it. Pinned specs flip
(`AvroWriteCorrectnessSpec:111`, `JsoniterTraversalWriteSpec:77`); `OptionalTests` registrations on
module optics move to `ConditionalWriteTests` in the same PR.

## 5. Phases (one PR each)

1. **P0 spike**: `Conditional`'s `>: T` bound in `Optional[S, Conditional[E, S], A, Conditional[E, A]]`; `f: A => A`
   accepted by `.modify`; `CanWrite` infers `E`; fused `Optional ∘ Optional` and `ReadCompose` fire
   unchanged; one circe street-write end to end. Fallback: transparent alias (same bytecode).
2. **P1 core + laws**: `Conditional`, `ConditionalOptional` alias, `rebuildWith`, `Optional.conditional`, `.conditional`,
   `CanWrite`, `ConditionalMode`, `Unfold` fix, laws, N1–N6.
3. **P2 circe**. 4. **P3 jsoniter** (scanner detail codes, `JsoniterFailure`, mode threading).
5. **P4 avro**. 6. **P5** `andThen(ConditionalOptional)` convenience overloads + `CompositionMatrixSpec` row.
7. **P6** `SchemaById`. 8. **P7** docs and site (§7).

Each phase updates the docs for what it changes, so every PR leaves `docs/mdoc` (0 errors) and
`docs/laikaSite` green; P7 sweeps what is left.

## 7. Docs and site

Scaladoc (in the phase that adds or changes the API): `Conditional`, `Rejection`, `ConditionalOptional`,
`Optional.conditional`, `.conditional`, `CanWrite`, `ConditionalMode`, each module optic's "Laws & preconditions"
(strict / lenient, a `Rejection` is never a focus), and the changed `AvroCodec.encode` /
`SchemaById` / `Unfold` signatures. No scaladoc link to a private member.

Site pages:

| Page | Change |
|---|---|
| `site/docs/concepts.md` | new section "Writes that can fail": `Conditional`, strict vs lenient misses, why the carrier is still `Affine` |
| `site/docs/optics.md` | fallible row of the taxonomy (`ConditionalOptional`, fallible traversal), regenerate the SVG (`site/tools/gen-taxonomy-svg.py`); drop any `*Ior` write mentions |
| `site/docs/capabilities.md` | `CanWrite` and `s.write(f)` |
| `site/docs/extensibility.md` | writing a fallible optic: `Optional.conditional`, `rebuildWith`, the "a rejection is never a focus" rule |
| `site/docs/integrations/circe.md` | `ConditionalMode` section; `Conditional` results replace the `*Ior` / `*Unsafe` write tiers; read-side `Ior` unchanged |
| `site/docs/integrations/jsoniter.md` | `ConditionalMode` section (absent / wrong shape / malformed), `JsoniterFailure`, all-or-nothing traversal writes |
| `site/docs/integrations/avro.md` | `ConditionalMode`, `EncodeRefused`, `AvroCodec.encode` SPI change, vulcan bridge, `SchemaById` |
| `site/docs/cookbook/navigating-structures.md`, `cookbook/decoupling.md`, `cookbook/README.md` | replace `*Ior` / `*Unsafe` write examples |
| `site/docs/migration-from-monocle.md` | fallible writes have no Monocle equivalent: one short note |
| `site/docs/benchmarks.md` | strict-miss / lenient-miss / rejected rows from §2 |
| `site/docs/quality-assurance.md` | negative fixtures N1–N6 |
| `README.md` | any `*Ior` / `*Unsafe` example; mention fallible writes in the feature list |

Repo docs: close classes C, F and G in `docs/research/2026-09-22-exception-audit.md`; mark
`docs/brainstorms/2026-06-10-failure-typed-build-biaffine.md` decided (link this plan); CLAUDE.md
(core / circe / avro / jsoniter rows, "No exceptions as control flow" paragraph); CHANGELOG
`[2.0.0]` — Added (`Conditional`, `ConditionalOptional`, `ConditionalMode`, `CanWrite`, `.conditional`, laws), Changed
BREAKING (module optics' `T` / `B`, Strict default, all-or-nothing traversal writes,
`AvroCodec.encode`, `SchemaById`, `Unfold`), Removed (`*Ior` write tier, circe `*Unsafe`), each with
its migration line; close #117.

## 6. Freeze list, cuts, risks

Fixed in 2.0.0: `Conditional` / `Rejection` erasure and names; the `ConditionalOptional` alias; module optics'
`T` / `B`; `ConditionalMode` location and constructor parameters; `AvroCodec.encode`, `SchemaById`,
`Unfold`'s source type; removal of the `*Ior` write tier and circe `*Unsafe`; `CanWrite`; `.conditional`.

Additive in 2.x: `andThen(ConditionalOptional)` convenience overloads (P5); joining error types (`E1 | E2`);
`Modify` ∘ fallible; jsoniter `findAll` skipped-element reasons.

Smallest useful slice: P0–P4.

Risks: inference through `Conditional` (P0); a `Rejection` must never be a legitimate focus (document per
module); Strict default breaks silent pass-through users (CHANGELOG); jsoniter scanner must not slow
hits; avro has no Native build (Native law coverage via circe and jsoniter).
