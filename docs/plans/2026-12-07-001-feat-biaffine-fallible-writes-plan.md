# Plan: fallible writes on the Affine carrier (#117), for 2.0.0

Status: proposed, revised 2026-12-08. Maintainer decisions:

1. Fallible writes ("BiAffine") **re-use the `Affine` carrier and the `Optional` family** instead of
   adding a parallel carrier: no new arms, instances, composers or fused paths. **Superseded for
   codec optics on 2026-12-08: see section 8.**
2. Multi-focus writes are **all-or-nothing**: every refusal is collected, no partially written document.
3. The `*Ior` write tier and circe's `*Unsafe` writes are **removed in 2.0**.
4. circe, avro and jsoniter all support **strict and lenient miss handling**, chosen at construction
   through a `MissMode` enum that defaults to `Strict`.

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
| Inner write refused in a chain | n/a | outer `rebuild` receives `b: Written[E, A]` that is a `Rejection` and returns it |

So "BiAffine" is a **shape of `Optional`**, not a carrier:

```scala
// core/.../data/Written.scala
final class Rejection[+E](val failures: NonEmptyChain[E])        // equals/hashCode; allocated only on failure
opaque type Written[+E, +T] >: T = Rejection[E] | T               // erases to Object; success is T itself
object Written:
  inline def reject[E](e: E): Written[E, Nothing]
  extension [E, T](w: Written[E, T])
    inline def fold[C](onRejected: NonEmptyChain[E] => C, onOk: T => C): C   // one type test
    def toEither: Either[NonEmptyChain[E], T]; def toIor: Ior[Chain[E], T]; inline def getOrElse(t: => T): T
  given applicative[E]: Applicative[Written[E, *]]                // accumulating (Validated-style), no Monad

// core/.../optics/Optional.scala — a type alias, no new class
type BiOptional[S, A, E] = Optional[S, Written[E, S], A, Written[E, A]]
```

`B = Written[E, A]` is what makes chains work with the existing machinery: an inner fallible optic's
`T` (`Written[E, A]`) is exactly the outer's `B`, so `Optional`'s fused `andThen` and
`Affine.assoc` compose two fallible optics **unchanged**. And because `Written[E, A] >: A`, a plain
`f: A => A` already conforms to `A => Written[E, A]`: callers write `.modify(_.toUpperCase)`, and a
user function may itself reject.

### What is re-used, unchanged

- `Affine`, `Affine.Miss` / `Hit`, and its `map`, `fold`, `traverse`, `assoc` instances.
- `Composer[Tuple2, Affine]`, `Composer[Either, Affine]`, `chainViaTuple2`, `Morph`.
- `Optional` (sealed class, `M`, `getOrModify`, `to`, `rebuild`, `modifyAt`, `modifyF`, every fused
  `andThen` overload, `Optional.fused`).
- `PartialAccessor[Affine]`, `ReadCompose` (`totalPartial`, `partialPartial`, `forgetPartial`): reads
  through a fallible optic need nothing new; a strict miss reads as `None`.
- Capabilities: `CanGetOption`, `CanModifyP`, `CanModifyF`, `CanFold` as they are.
- `MultiFocus[PSVec]` and the traversal classes for multi-focus (with `T = Written[E, S]`,
  `B = Written[E, A]`).
- The generic `.modify` / `.replace` extensions: on a fallible optic they return `S => Written[E, S]`.
  Total optics never see `Written` and pay nothing.

### What is new (small)

1. `Written` / `Rejection` (above).
2. **One rule for fallible `rebuild`s**: if `b` is a `Rejection`, return it unchanged. Provided once
   as `Written.rebuildWith(m, b)(ok: (M, A) => Written[E, T])` (an `inline` type test), used by every
   module optic and by the constructor below.
3. **Constructor** `Optional.fallible[S, A, E](getOrModify: S => Either[Written[E, S], A],
   write: (S, A) => Written[E, S]): BiOptional[S, A, E]` — a `FromFunctions` instance whose write is
   wrapped by `rebuildWith`.
4. **Total → fallible lift** (`WriteCompose`), needed only because `B` differs (`A` vs `Written[E, A]`):
   `.failing[E]` extensions on `GetReplaceLens`, `SimpleLens`, `MendTearPrism`, `BijectionIso`,
   `Optional` and the traversal classes. Each re-uses the class's own read and wraps its write with
   `rebuildWith` — e.g. a lens becomes `Optional.fused(getOrModify = s => Right(get(s)), …,
   rebuild = (s, b) => b.fold(Rejection(_), a => replace(a)(s)))`. Then
   `lens.failing[E].andThen(jsonPrism)` is an existing fused `Optional ∘ Optional` path.
   For convenience, `andThen(inner: BiOptional[A, C, E])` overloads on those classes call
   `.failing` implicitly (concrete members, so they can also be added in 2.x).
5. `CanWrite[S, E, A] = CanModifyP[S, Written[E, S], A, Written[E, A]]` alias +
   `s.write[A, E](f)` extension.
6. `MissMode` (below).

Multi-focus all-or-nothing: the traversal's rebuild runs every focus's `B`, collects each
`Rejection` with `Written.applicative`, and returns either the rebuilt `S` or the combined
`Rejection` — never a partial `S`.

Brainstorm forks: Q1 `from` unchanged; Q2 accumulate, all-or-nothing; Q3 `.failing` embeds every
total and partial family; Q4 a fallible optic is any optic whose `T`/`B` are `Written` — the
"fallible source" row of the lattice is filled without a new carrier; Q5 see §3.

### `MissMode` — `core/.../data/MissMode.scala`

- `enum MissMode { case Strict, Lenient }` in core; the laws mention it.
- Picks what a module optic's `to` puts in `Miss`: `Lenient` → `Miss(s)`; `Strict` →
  `Miss(Rejection(reason))`. Same arm, same allocation count as today on the lenient path.
- Stored as a `final val missMode` on every module optic, copied by derived optics (`.field`, `.at`,
  `.each`, `.fields`, `.raw`, `.inPlace`, `.record`, `.json` / `.avro`). Zero cost on a hit.
- Root constructors take a trailing `mode: MissMode = MissMode.Strict`: `JsonPrism.path` /
  `fromPath`, `JsoniterPrism` / `JsoniterTraversal` `.path` / `.fromPath` (through
  `JsoniterPathConstructors.build` and the `path` macro, as an ordinary argument). Parameterless
  constructors (`codecPrism[S]` in circe and avro, `JsonPrism[S]`, `JsoniterPrism[S]`) get an
  overload taking `mode`. Every optic gets `.withMissMode(m)`.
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
rejected); `CompositionBench` (`lens.failing.andThen(jsonPrism)` vs hand-written: 0 B over the plain
prism); `OptionalBench` guard row (total `Lens ∘ Optional` unchanged).

## 3. Laws

No carrier laws needed (the carrier is `Affine`, already covered). New:

- `FallibleWriteLaws[S, A, E]` over any Affine-carried fallible optic and a mode. No round trip is
  assumed (BiAffine: `decode(encode(a)) == a` may be false), so no law compares a value read back
  with the value written: `modifyIsReadThenPlace`, `placePlace` (last write wins),
  `canonicalAfterWrite`, `readValueAccepted`, `refusalPropagates`
  (`modify(_ => reject(e))(s)` on a hit is that rejection), `strictMissReports`,
  `lenientMissPassesThrough`, `getOrFailConsistent`. Overridable `write` / `place` let a module
  run the laws through its own fused writes.
- `FallibleTraversalLaws`: success `t` ⇒ no refusal and `t` canonical (`modify(identity)(t) == t`);
  any refused focus ⇒ rejection containing every refusal.
- `WriteComposeLaws`: `(o.failing ∘ bi).replace(c)(s) == bi.replace(c)(o.get(s)).map(o.replace(_)(s))`.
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
| `JsonPrism` / `JsonTraversal` | `Optic[Json, Json, A, A, Affine]` → `Optic[Json, Written[JsonFailure, Json], A, Written[JsonFailure, A], Affine]`; `JsonFocus.*Ior` / `*Impl` deleted |
| `JsonOpticOps` | `*Ior` write hooks and `*Unsafe` writes removed; `Json \| String` members return `Written`; read-side `get` / `getAll` stay `Ior` |
| `AvroCodec.encode` | returns `Written[Throwable, Any]` |
| `AvroFailure` | add `EncodeRefused(step, cause)` |
| `AvroFocus.scala:110,123,222` | closures return `Written[AvroFailure, IndexedRecord]`; no catch |
| `AvroFocus.scala:43,159,172,335,344` | deleted with the `*Ior` write tier |
| `AvroPrism`, `AvroRecordPrism`, `AvroTraversal`, `AvroRecordTraversal`, `AvroOpticOps` | `T` / `B` become `Written[AvroFailure, …]` |
| `AvroJson.scala:569`, `AvroJsoniter.scala:646` | silent `writer(slice)` → `Rejection(BinaryParseFailed)` |
| `JsoniterPrism.splice` (`:162-171`) | `encodeOrReject` boundary → `EncodeRefused`; `scanRange` (`:214`) → `DecodeFailed` in Strict |
| `JsoniterTraversal.encodeAll` (`:124`) | collects every refusal, rejects the whole write |
| `AvroVulcan.scala:42` | `throw` → `Rejection` |
| `Unfold.scala:127` | `Optic[Nothing, T, Nothing, B, Forget[F]]`; `vestigialTo` and the throw deleted |
| `ConfluentWire.scala:64` | `SchemaById = Int => Either[Throwable, Schema]` + `SchemaById.catching` |

Behaviour change: Strict default, so a generic `.modify` that finds no focus now returns a rejection
instead of the input. `withMissMode(Lenient)` restores it. Pinned specs flip
(`AvroWriteCorrectnessSpec:111`, `JsoniterTraversalWriteSpec:77`); `OptionalTests` registrations on
module optics move to `FallibleWriteTests` in the same PR.

## 5. Phases (one PR each)

1. **P0 spike**: `Written`'s `>: T` bound in `Optional[S, Written[E, S], A, Written[E, A]]`; `f: A => A`
   accepted by `.modify`; `CanWrite` infers `E`; fused `Optional ∘ Optional` and `ReadCompose` fire
   unchanged; one circe street-write end to end. Fallback: transparent alias (same bytecode).
2. **P1 core + laws**: `Written`, `BiOptional` alias, `rebuildWith`, `Optional.fallible`, `.failing`,
   `CanWrite`, `MissMode`, `Unfold` fix, laws, N1–N6.
3. **P2 circe**. 4. **P3 jsoniter** (scanner detail codes, `JsoniterFailure`, mode threading).
5. **P4 avro**. 6. **P5** `andThen(BiOptional)` convenience overloads + `CompositionMatrixSpec` row.
7. **P6** `SchemaById`. 8. **P7** docs and site (§7).

Each phase updates the docs for what it changes, so every PR leaves `docs/mdoc` (0 errors) and
`docs/laikaSite` green; P7 sweeps what is left.

## 7. Docs and site

Scaladoc (in the phase that adds or changes the API): `Written`, `Rejection`, `BiOptional`,
`Optional.fallible`, `.failing`, `CanWrite`, `MissMode`, each module optic's "Laws & preconditions"
(strict / lenient, a `Rejection` is never a focus), and the changed `AvroCodec.encode` /
`SchemaById` / `Unfold` signatures. No scaladoc link to a private member.

Site pages:

| Page | Change |
|---|---|
| `site/docs/concepts.md` | new section "Writes that can fail": `Written`, strict vs lenient misses, why the carrier is still `Affine` |
| `site/docs/optics.md` | fallible row of the taxonomy (`BiOptional`, fallible traversal), regenerate the SVG (`site/tools/gen-taxonomy-svg.py`); drop any `*Ior` write mentions |
| `site/docs/capabilities.md` | `CanWrite` and `s.write(f)` |
| `site/docs/extensibility.md` | writing a fallible optic: `Optional.fallible`, `rebuildWith`, the "a rejection is never a focus" rule |
| `site/docs/integrations/circe.md` | `MissMode` section; `Written` results replace the `*Ior` / `*Unsafe` write tiers; read-side `Ior` unchanged |
| `site/docs/integrations/jsoniter.md` | `MissMode` section (absent / wrong shape / malformed), `JsoniterFailure`, all-or-nothing traversal writes |
| `site/docs/integrations/avro.md` | `MissMode`, `EncodeRefused`, `AvroCodec.encode` SPI change, vulcan bridge, `SchemaById` |
| `site/docs/cookbook/navigating-structures.md`, `cookbook/decoupling.md`, `cookbook/README.md` | replace `*Ior` / `*Unsafe` write examples |
| `site/docs/migration-from-monocle.md` | fallible writes have no Monocle equivalent: one short note |
| `site/docs/benchmarks.md` | strict-miss / lenient-miss / rejected rows from §2 |
| `site/docs/quality-assurance.md` | negative fixtures N1–N6 |
| `README.md` | any `*Ior` / `*Unsafe` example; mention fallible writes in the feature list |

Repo docs: close classes C, F and G in `docs/research/2026-09-22-exception-audit.md`; mark
`docs/brainstorms/2026-06-10-failure-typed-build-biaffine.md` decided (link this plan); CLAUDE.md
(core / circe / avro / jsoniter rows, "No exceptions as control flow" paragraph); CHANGELOG
`[2.0.0]` — Added (`Written`, `BiOptional`, `MissMode`, `CanWrite`, `.failing`, laws), Changed
BREAKING (module optics' `T` / `B`, Strict default, all-or-nothing traversal writes,
`AvroCodec.encode`, `SchemaById`, `Unfold`), Removed (`*Ior` write tier, circe `*Unsafe`), each with
its migration line; close #117.

## 6. Freeze list, cuts, risks

Fixed in 2.0.0: `Written` / `Rejection` erasure and names; the `BiOptional` alias; module optics'
`T` / `B`; `MissMode` location and constructor parameters; `AvroCodec.encode`, `SchemaById`,
`Unfold`'s source type; removal of the `*Ior` write tier and circe `*Unsafe`; `CanWrite`; `.failing`.

Additive in 2.x: `andThen(BiOptional)` convenience overloads (P5); joining error types (`E1 | E2`);
`Modify` ∘ fallible; jsoniter `findAll` skipped-element reasons.

Smallest useful slice: P0–P4.

Risks: inference through `Written` (P0); a `Rejection` must never be a legitimate focus (document per
module); Strict default breaks silent pass-through users (CHANGELOG); jsoniter scanner must not slow
hits; avro has no Native build (Native law coverage via circe and jsoniter).

## 8. Decision 2026-12-08: a third read state, the `BiAffine` carrier

Decision 1 (re-use `Affine`) is superseded for codec optics. Two read states could not tell "the
field is missing" from "the field is there but does not decode". A `Lenient` circe prism therefore
passed an undecodable focus through `modify` unchanged, so corrupt data looked like success.

`data.BiAffine[A, B]` is its own sealed carrier (in `data/Affine.scala`, beside `Affine`) with three cases; `Affine.Miss` and `Affine.Hit` are cases of both sealed hierarchies, `BiAffine.Unreadable` of `BiAffine` only:

| case | meaning | `modify(f)` | `place(b)` / `replace(b)` | `getOption` |
|:-----|:--------|:------------|:--------------------------|:------------|
| `Miss(fst)` | no focus at that address | pass-through per `MissMode` | pass-through per `MissMode` | `None` |
| `Unreadable(snd, fst)` | the address exists, the focus does not read | the read failure (`fst`), in both modes | rebuilt from `snd` with `b` | `None` |
| `Hit(snd, b)` | a readable focus | rebuilt with `f(b)` | rebuilt with `b` | `Some(b)` |

- `Affine` is NOT a subtype of `BiAffine`; only the two leaf classes are shared.
  `Composer[Affine, BiAffine]` raises an `Affine` optic into a new `BiAffine` one with the same
  leftover `X`: `to` hands the source's miss / hit on as is and `from` hands them back as is, so
  neither direction allocates. Its `from` is never given an `Unreadable` (the raised optic never
  reads one, and every caller of `from` passes only values derived from that optic's own `to`);
  that branch is an unreachable-invariant guard. Lenses and prisms reach `BiAffine` through `Affine` (`tuple2bi`,
  `either2bi`). There is no `Composer[BiAffine, Affine]`: a carrier is raised, never lowered.
- No `asInstanceOf` between the two carriers; `BiAffine.assoc` and `Affine.assoc` are separate
  instances.
- `optics.FallibleOptional` is the single-focus optic over `BiAffine`; `BiOptional[S, A, E]` is its
  `Written` alias, built by `BiOptional(read, write)`. `.failing` lifts any Affine-carried optic.
- Composition: outer miss gives miss; outer unreadable gives unreadable, whose `place` refuses with
  the outer read failure; outer hit with inner miss gives miss (written back through the outer);
  outer hit with inner unreadable gives unreadable, whose `place` writes through both seams.
- `BiAffine.assoc` is the one associativity instance; `Affine.assoc` is the same instance re-typed.
- `Composer[BiAffine, MultiFocus[F]]` / `[PSVec]` are direct (no lowering to `Affine`): an element's
  own read is its context, so an unreadable element keeps its address and read failure. It
  contributes no focus, so a traversal `modify` (and `replace`, which is `modify` with a constant)
  refuses it with its read failure, all-or-nothing. A core traversal has no whole-focus `place`
  that could overwrite it: that would need an address-walking write threaded through
  `Traversal.composed`. eo-circe's `JsonTraversal.place` does overwrite (it never decodes).
- Laws: `getOrFailConsistent` covers unreadable sources; new `unreadableModifyRefuses` and
  `unreadablePlaceOverwrites`; negative fixtures N11 (lenient pass-through of an unreadable focus,
  the circe bug) and N12 (place refuses an unreadable focus).
- eo-circe: `JsonPrism` / `JsonTraversal` are `BiAffine`-carried. jsoniter and avro stay on
  `Affine` for now.
