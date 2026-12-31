# Agent guide

## Project

`eo` — an Existential Optics library for Scala 3, built on top of
[cats](https://typelevel.org/cats/). Scala `3.9.0` (the `scala3Version` pin in
`build.sbt`) via sbt `1.13.1` (`project/build.properties`), runs on JDK 17, 21, or 25 — but the `kyo` module (and therefore the docs site) needs JDK 25; on older JVMs it drops out of the root aggregate.

Human contributors: see [`CONTRIBUTING.md`](./CONTRIBUTING.md) for the
day-one bootstrap. This file is the parallel guide for AI agents.

Runtime dependency: `org.typelevel:cats-core_3:2.13.0`.
Test-only: `org.typelevel:discipline-specs2_3:2.0.0`.

### Module structure

| Module | Directory | Artifact | Purpose |
|--------|-----------|----------|---------|
| `core` | `core/` | `eo` | Hand-written optics and data structures; cats-typeclass bridges live as CONSTRUCTORS on optic companions, not givens (`Traversal.each`/`first`/`second`/`both`, `Modify.functor`, `Fold[F, A]`, `Lens.representable(r)` positional Lens, `Indexed.representable(r)` fixed-index tabulation). Clients declare their own givens, since multiple lawful optics per `(F[A], A)` pair rule out a canonical one. `Optional` is a sealed abstract class with an existential intermediate (`type M`, `X = (T, M)`): every fused composition supplies a one-tear `modify` (`write`) and `to` / `rebuild` (`keep` / `restore`), `getOption` has a read of its own (`look`) that builds nothing a write would need (`OptionalBench.eoGetOptionMiss_chain`: 0 B/op against 112), and so has its write (derived from `keep`, `eoModify_firstQty` takes about half as long again), so no write re-runs its outer `tear` (its private implementations: `FromFunctions` from `Optional.apply` / `Optional.conditional`, `Composed` from the private inline `Optional.composed` (one class per call site, its types named by the parameters of the local `join`, through the proof `Optional.Same`: named by the call site's own types they erase to concrete classes, and each method needs a bridge, a second inlining frame per level: `OptionalBench.eoGetOption_chain` 48 B/op against 16; the same on the composed lenses gained nothing), `Lifted` from `.conditional[E]`, `OfAffine` for an `Affine`-carrier inner of a fallible `andThen`; no write may re-read `S`, so never re-add a `reverseGet` that does). `Optional.modify` / `replace` are `inline` and forward to the two-argument `modifyAt(s, f)`, so `optional.modify(f)(s)` allocates no `S => T` closure — implementations override `modifyAt`, never `modify`. ONE `andThen`, a member of `Optic`: `andThen(inner)(using Composition[this.type, I, R])`. A `Composition[-O, -I, +R]` is a RULE, a given kept in the file of the class it PRODUCES (`LensShape` in `Lens.scala`, `OptionalShape` in `Optional.scala`, …); never add an overload or a central table, add a rule beside its result. Several rules may fit a pair: each `…Shape` trait extends the one that yields to it (`UnfoldShape` → `ReviewShape` → `GetterShape` → `PickFoldShape` → `FoldShape` → `ReadShape` → `IsoShape` → `SplitLensShape` → `LensShape` → `PickPrismShape` → `TearPrismShape` → `OptionalShape` → `TraversalShape` → `ModifyShape` → `CarrierShape`), and `object Composition` extends the first; two rules in ONE trait may fit the same pair only when one is plainly the more specific, and `Lens`, `Prism` and `Fold` need the traits they have (merged, their rules are ambiguous). A module or client optic puts its rule in its own companion (`ClientCompositionSpec`). Operands are bounded by the small traits in `SingleFocus.scala` / `CanFold.scala` that say what a rule needs (`Known`, `Total`, `Built`, `Picks`, `AtMostOne`), whose `inline` members are what the rules call: put a new per-operand helper there as a MEMBER. Never bound an operand by a union of classes (member lookup breaks). A rule that also takes evidence about `O` / `I` returns `Composition.Exact` (invariant), or the compiler infers the bound instead of the operand's class and its `inline` members do not expand ("Deferred inline method"). Rules are `inline`, so each call site gets its OWN class (a named local class overriding `get` / `modifyAt`), never lambdas held by one shared class: a shared `read(s)` call site goes megamorphic in a deep chain and lambda layers burn C2's `MaxInlineLevel`; lambdas for a constructor are bound BEFORE the class, or it captures the enclosing instance. `Getter`, `BijectionIso` and `Review` need no subclass: their `get` / `reverseGet` are `inline`, keep them so (the `_mixed` rows of `GetterBench` / `IsoBench` / `ReviewBench`); a rule that stores composed functions joins the functions the optics store (`Composition.fuse` over `Getter.reader` / `Review.builder` / `Prism.picker` / `build`), never lambdas over the optics, which load one more field per level (`GetterBench.eoGet_6`, `PrismBench.eoGetOption_6`, `ReviewBench.eoReverseGet_6`). Every pair landing in an `Optional` shares `SingleFocus.via`. `ComposedSerializationSpec` serializes one composition per rule, add a new rule's there. `PLens.modify` follows the same pattern (`SplitCombineLens` overrides `modifyAt` and `modifyF` to split once). `Traversal.modify` / `replace` are one virtual `modifyAt(s, f)` and skip the carrier: `TraverseTraversal` maps its container, `ComposedTraversal` calls its outer's `modifyAt` with the inner's as the function (`data.DirectModify`, also mixed into the carrier bridges), anything else falls back to `to` / `from`; `modifyF` and composed folds still use the carrier, so `mfAssocPSVec`'s fast paths stay (one shared composition class is enough here, measured: `TraversalBench.eoModify_mixed`). Operands typed as a plain `Optic` compose through the carriers: `CarrierShape` writes a carrier's `inline` `AssociativeFunctor` `composeTo` / `composeFrom` (`Tuple2`, `Either`, `Affine`, `Direct`) out at each call site, through `Optic.associate`; it passes the `summonInline` straight in as an argument, never bound to a `val` first, which widens it and stops the `inline` members from expanding. The read-only rules call the optics' own reads; `ReadCompose` is their fallback, and reads through an optic's own `get` / `getOption` (`CanGet` / `CanGetOption`) instead of its carrier `to(s)`, and a `ForgetFold[S, F, A]` composed with a single-focus inner stays in `F` (`forgetTotal`: cats `Functor[F]`; `forgetPartial`, middle priority: cats `FunctorFilter[F]`, an inner miss is `F`'s empty) — only multi-focus inners or containers without those instances fall back to `ForgetFold[S, List, C]`. `MultiFocus` backs container traversal/aggregation; `optics.Indexed` (in `optics/Indexed.scala`) extends `Optic` with carrier `data.GlassF[I] = [X, A] =>> (context: X, values: I => A)` (in `data/Glass.scala`) and existential `X`, using only `to` / `from`. Its dedicated `andThen` takes product indexes; `Indexed.Grate` is the `X = Unit` alias, with Unit-context composition normalization still open. No generic classical-family Glass bridges or top-level Grate companion are installed. Fallible writes (#117) put the failure in the result types (`T = Conditional[E, S]`, `B = Conditional[E, A]`; `ConditionalOptional` / `ConditionalPrism` are aliases of `Optional` / `MendTearPrism`), never in a carrier: a carrier wraps the focus, not the rebuilt source, so never add a carrier case for a read or write failure — a focus that does not read is an `Affine.Miss` whose pass-through is a `Rejection`, in either `ConditionalMode`. `replace` is a partial put; overwriting what does not read is build-then-write, `path.replace(codec.reverseGet(a))`. |
| `laws` | `laws/` | `eo-laws` | Discipline-style law definitions (reusable by downstream projects) |
| `tests` | `tests/` | — (not published) | Law-based and behavioural test suites |
| `generics` | `generics/` | `eo-generics` | Auto-derivation of Lens/Prism/Plated via Scala 3 quoted macros (`plate[S]` descends into direct `S` fields, `Option`/`List`/`Vector`/`ArraySeq`/`Seq`/`Array`/`Traverse` containers — nested, so `Option[List[S]]` works — and through product holder records that reach `S`; union types `S₁ \| … \| Sₖ` for Multiplate mutually recursive families; `Plated.children` shares a single `List[S]` field; the non-strict read is `Plated.childrenView` / opaque `Children`). `plate[S]` emits the internal `Plated.derived` (`@publicInBinary private[eo]`); `Plated.fromChildren` is `private[eo]` too, so outside eo a `Plated` is derived or hand-written as `Traversal.selfChildren(...).asPlated` |
| `schemes` | `schemes/` | `eo-schemes` | Recursion schemes as composable optics. `Schemes.*` runs over a pattern functor with a `Basis[F, S]` (members are optics: `project` a `Fold.coalgebra`, `embed` an `Unfold.algebra`; put the given in `F`'s companion; override the fused `projectMap` / `embedMap` for one layer per fold node / one `S` per build node — a typed `cata` then allocates exactly droste's one `F[A]` per node, the floor for an `F[A] => A` algebra): algebras `Unfold[A, B, F]`, coalgebras `ForgetFold[A, F, B]`, folds return `Getter`, builds `Review`. `Schemes.untyped.*` is the old `Plated` / `PSVec` layer (cata/ana/hylo/`Coalg`); its 1.x names on `Schemes` are the typed schemes now, with no forwarders (2.0 breaks binary compatibility on purpose). Engines live in `Engine.scala`: `layered` (pure: a fused per-node body recursing on the stack, subtrees past 512 deep go to `heap`), `heap` (the pure heap engine: `HeapStack.run`, an `inline` walk taking inline `open` / `close` — FArray's trick: each caller gets its own monomorphic copy; the runtime paths share ONE copy at `Any` behind `Engine.Shape` (`Walked` for a generic `Walk`, `DerivedBasis.foldShape` (generated `pushAny` + `projectMap`) / `buildShape` (generated `pushLayerAny` + `embedMap`)), every fused `cata` / `ana` / `hylo` gets its own. Raw arrays, NO object per node: per open node only `held` + first/running child marks; the node itself is read back from its parent's child slot (root = slot 0); each child's result is written over its slot; the innermost node's children end at `top`. An `Int` / `Long` / `Double` result (`summonFrom` on `R =:= …`) goes as raw bits on `HeapStack.Bits`' compact stack of pending results — never a parallel per-slot array, which cost more bytes than the boxes it saved. Each thread reuses one stack per kind (`HeapStack.Cache`, a `ThreadLocal`; `busy` ⇒ a nested run gets a fresh one; `release` keeps the primitive `marks` / `bits`, dropped past `Keep` = 262 144 entries or after `Idle` = 8 deep runs in a row using under a quarter; it replaces `slots` / `held` with fresh ones at the size a deep run used, since reused reference arrays get promoted and pay G1's post-write barrier (#220), while a run that fits `Initial` = 16 only clears what it wrote: a leaf handed off at depth 512 must not shrink the arrays the next deep run needs), so steady state allocates only those two arrays per deep run (49 KB at 4 096 levels). A COUNTED run (fused, every case Const/Rec, no container field) keeps one mark per frame: the generated close starts with `HeapStack.window(st, k)`, `k` the case's child count); a LINEAR functor (counted, at most one `Rec` field per case, e.g. an event stream) skips `HeapStack.run` (#221): `cata` hands off to the inline `HeapStack.linear` (holds each input node; its no-child sentinel is made inside the inline body, so call sites reference no new member), and `ana` / `hylo` to a method `walk` the macro writes beside `go` (`FuseMacro.walked`), its down step the coalgebra's body from a THIRD copy of it (taken apart by `tails`), the seed typed (an `Int` seed never boxed). Each node holds only what the fold reads of its layer: a singleton itself, a case whose only field is its child one shared layer built once per optic (a `val` beside `go`, child null), a case with constants a layer of its constants; the child's result is a local, so reading back hits one cached object instead of every old layer (perfasm: ~21% of cycles stalled there). Keep each walk ONE `@tailrec`-shaped loop for both directions: a separate up-loop runs once per call, so C2 treats it as cold where it is called, inlines no algebra into it, and the rebuilt layer escapes (+62 B/node, `SchemesChainBench.hyloFusedValue`) and `refold` (effectful heap: `ArrayBuffer` post-order walk driven by `M.tailRecM`; plain steps/folds run in place, each effectful one is sequenced before the walk moves on, so `Option`/`Either` stop at the first failure; the walk's state is created INSIDE the returned `M` (`refold` = `M.flatMap(M.unit)(_ => new OnStack(walk).run(n))`), so re-running that `M` — `Eval` forced twice, `State` run twice, `IO` retried — starts fresh; within one run single-shot — never sequence through cats' `traverse_`/`void`). The `…M` schemes have no `Id` fast path (no runtime check, no `=:=` proof): every call runs the effectful engine, so `SchemesLaws`' `…M[Id]` == pure-twin laws check it; in `Id` call the pure scheme. `Basis.derived` / `Basis.traverse` (`BasisMacro.scala`, on Hearth — a compile dep of `schemes`, not via `generics`) write the `Basis` and `Traverse` of a pattern functor the user declares (Scala 3 macros cannot add a type user code can name). A field is classified by comparing its type at two marker arguments (`Slot`, `Other`): `A`, constant, or an applied type differing in ONE argument — a type lambda over that position gets its `Traverse` summoned and the inner argument recursed into (nested containers compose via `DerivedOps.compose`, instances hoisted into `val`s). Field types come from `memberType`, never Hearth's `Parameter.tpe` (unsubstituted class type params). The output is a CLASS (`Symbol.newClass`) overriding `Traverse`'s `map` / `traverse` / `foldLeft` / `foldRight` and `Basis`'s `projectMap` / `embedMap` directly (`DerivedBasis` only adds `projectAny` / `embedAny` behind the `project` / `embed` vals, taking `Any` so no bridge): passing function objects to a wrapper class cost ~15–18% ns/op in `SchemesBench`. `make` binds every constructor argument that calls something (a child's `f(x)`) to a `val` BEFORE the constructor: passed inline, Scala emits `new; dup; f(l); f(r); <init>`, so the node is allocated before the recursive calls that build its children and held uninitialised across them — `eoDerivedAna` ran ~15% slower with equal B/op and C2 compiled `Engine.Layered.apply` to ~40% more code (found via `-XX:+LogCompilation`; hand-written `Node(f(l), f(r))` goes through `apply`, args first). Build any lambda with reflect `Lambda` and explicit owners and `changeOwner` bodies into their method; never nested `'{ … ${ … } }` splices: the derivation holds the outer `Quotes`, which is out of scope inside them. `Basis#prism[C]` (a `TypeTest`) is `iso.andThen(prism)` in one step. FUSION (two tiers): (1) `DerivedBasis` (constructor `private[schemes]`, only the macro extends it; the fused call site tests `basis.isInstanceOf[DerivedBasis[?, ?]]` inline, a wildcard type test, so there is no binary member for it) also carries generated `foldAny` / `buildAny` recursive loops (depth-guarded, `Engine.OnStackLimit` = 512, then the `deep` function = `Engine.heap(foldShape / buildShape)`); `Schemes.fold` / `build` dispatch to `foldWith` / `buildWith` on a derived basis (a build step returns `Stop(s)` for a subtree finished early; `apo` reads its seeds with `Step.Stopping`, a layer or a `Stop`, so no `Either` is made per seed). (2) `Schemes.cata` / `ana` / `hylo` are `inline` + `FuseMacro` (extends `BasisMacro`, whose `fail` it overrides to throw `CannotFuse`, so a type it cannot read falls back to `cataRun` / `anaRun` / `hyloRun`): one `def go(in, depth)` at the call site; at the limit it hands the input to the heap engine ONLY (calling the runtime scheme there nests another 512 frames and broke `SchemesStackSpec`): an inline `HeapStack.run[out]` call with two reflect lambdas (`FuseMacro.Deep`: open = `DerivedBasis.pushChildren` for `cata`, the coalgebra's layer with its children pushed by its case in field order (`BasisMacro.pushLayer`) for `ana` / `hylo` (`fromLayer`); close = the algebra matched in place again (`ana`: `make`), children's results read by the inline `HeapStack.nextOf[out]`). Inline calls in macro output ARE expanded (javap: per-site `int go$N(..., int, int, boolean)`). `cata` / `ana` fuse only behind that type test (cases pair by name, as the macro assumes); `hylo` needs no basis. PUSH ORDER = READ ORDER: every heap path's `close` reads children's results in FIELD order (`nextOf` per `Rec` field, containers through the macro's hoisted `traverses`), so every `open` pushes in field order from the layer's case (`pushes` / `pushLayer` / generated `pushAny` / `pushLayerAny`) — never through the user's `Traverse[F]` / `Foldable[F]`, whose visiting order a lawful instance may choose (`DuoF` in the testkit visits the right child first; `FusedSchemesSuite` checks it past 512 levels). Generic paths (`Walked`) push and read through the same `F`, so they stay consistent. Case-of-known-constructor: an algebra written in place as `Unfold.algebra { case … }` is matched at compile time (patterns arrive as `TypedOrTest(Unapply(…))`); a case it cannot read makes the algebra run on the built layer. The algebra / coalgebra is passed several times to the macro (`'alg, 'alg, 'alg` for an algebra — value, `go`, heap `close`; three times for a coalgebra — value, `go`, linear `walk`): inlining copies each inline-param use with fresh symbols, so one copy is bound to a `val` and each other one taken apart without duplicate definitions (`fold`'s `used` set allows each case once per copy). Trees lifted from the user's lambda go through `subst`, which ends in `changeOwner(Symbol.spliceOwner)` (`-Xcheck-macros`: all definitions in a `Block` must share an owner). BINARY SURFACE: everything the inline `HeapStack.run` / `put` / `window` / `nextOf` bodies touch is `@publicInBinary` (including the `slots` / `top` / `cursor` / `held` / `marks` / `fp` vars), and the macro objects `BasisMacro` / `FuseMacro` are `@publicInBinary private[schemes]` (the inline splices reach them); `schemes` and `schemesLaws` compile with `-WunstableInlineAccessors`, so `-Werror` refuses any compiler-named `inline$…` accessor. `FuseMacro.CannotFuse` is recorded in `docs/research/2026-09-22-exception-audit.md` (class A) as a compile-time escape. `Engine.OnStackLimit` (512) is the one limit: `UntypedSchemes` reads it too. Users of the fused schemes need Hearth at compile time (transitive via eo-schemes' POM). POSITIONING: typed `Schemes` is the layer for recursive types the user owns (derive the basis; fused); `Schemes.untyped` stays, for types that only have a `Plated` (third-party trees: circe `Json`, Spark `DataType` / `Row` / `VariantVal`, kyo `Structure.Value`, zio-schema `DynamicValue`; Multiplate `plate[A \| B]` families) — never fused, never sold on speed. `SchemesTiersBench` prices every eo path (fused in place / fused value / generic `F` = derived loops / hand-written basis = engine / untyped / hand) on a balanced tree and a 4 096-deep spine (`@Param shape`); its rows are what `site/docs/benchmarks/schemes.md` reports |
| `schemesLaws` | `schemes-laws/` | `eo-schemes-laws` | Laws for the recursion schemes (untyped hylo fusion in `HyloLaws`; `BasisLaws` round trips + `projectMap`; `SchemesLaws`: typed hylo fusion, degeneration laws, every `…M[Id]` == its pure twin — over the UNFUSED engines, since `F` is abstract in the trait; fused code is checked by `FusedSchemesSuite`'s differential tests at concrete `F`; `BasisTests`' `embedMap` law uses a constant, non-identity function; its munit suites read the schemes testkit via `test->test`) — separate from `laws` because they quantify over `schemes` types |
| `circe` | `circe/` | `eo-circe` | `Plated[Json]` and circe optic integration |
| `avro` | `avro/` | `eo-avro` | Apache Avro optic integration. Writes are fallible (#117): `AvroPrism` / `AvroTraversal` (bytes) and their `.record` faces write `Conditional[AvroFailure, _]` on the unchanged `Affine` / multi-focus carriers — no `Ior` write tier, no silent byte pass-through. `ConditionalMode` (fixed at `codecPrism[S](mode)`, kept by every derived optic) governs ABSENCE only (`PathMissing` / `NotARecord` / `NotAnArray` / `IndexOutOfRange` / `UnionResolutionFailed`, decided in `AvroFocus.refuses`): an undecodable focus, an encode the codec refuses (`EncodeRefused`, from `AvroCodec.encode: Conditional[Throwable, Any]` — never catch around it), unparseable input and `UnsupportedSpanStep` refuse in both modes; `create(a)` writes without decoding; traversal writes are all-or-nothing. `AvroRecordTraversal` is still not an `Optic` (its laws run on the byte traversal). `ConfluentWire.SchemaById = Int => Either[Throwable, Schema]` (`SchemaById.catching` for throwing clients). The `eo.avro.circe` sub-package is the structural Avro ↔ circe bridge (`AvroJson` + the `.json` / `.avro` cursor faces on `AvroPrism`/`JsonPrism`), `eo.avro.jsoniter` the AST-free Avro ↔ JSON-bytes twin (`AvroJsoniter` + the same faces on `JsoniterPrism`) — both bridges extend `JsonBridge[J]` and build their faces through `JsonFaces` (`JsonFaces.scala`; the bridge specs share `BridgeFacesKit`), so a fix lands once — and `eo.avro.vulcan` bridges `vulcan.Codec` → `AvroCodec` (`AvroVulcan`) — circe, eo-circe, jsoniter-scala-core, eo-jsoniter, and vulcan are `Optional` deps, callers add them themselves. NB avro depends on the circe/jsoniter MODULES (Optional); the reverse would be a project cycle, so the cross-format bridge specs live in `avro/src/test` |
| `jsoniter` | `jsoniter/` | `eo-jsoniter` | jsoniter-scala optic integration. Codecs: `JsoniterCodec[A]` (= jsoniter-scala's `JsonValueCodec[A]`) and inline `JsoniterCodec.derived` (`JsonCodecMaker.make`; jsoniter-scala-macros is `% Optional`, the caller has it). Paths: both companions extend `JsoniterPathConstructors` — `fromPath` (runtime path → `Either`, no throwing twin) and `path` (LITERAL path parsed at compile time by `JsoniterPrismMacro.path`: a bad path is a compile error with `fromPath`'s message, steps emitted as a literal). Never write a `fromPath(...).fold(throw …)` wrapper: use `path`. Reads never build a write's refusal: a prism's scan returns a packed `Long` (`JsonPathScanner.scan`), and a strict miss's `Rejection` is the prism's shared one (`JsoniterPrism.Misses`, built once on the first strict miss), so a read miss allocates nothing in either mode; a traversal's context keeps raw miss spans (`JsoniterTraversal.Entry`) and only `from` builds their failures. Never make a read path call `JsoniterFailure.ofMiss` / `Conditional.reject`. Writes are fallible (#117): `Conditional[JsoniterFailure, S]` (`PathMissing` / `WrongShape` / `Malformed` / `DecodeFailed` / `EncodeRefused`, each with the path prefix); `ConditionalMode` (default `Strict`) on every root constructor, kept by derived optics, `.withConditionalMode`; Strict miss = `Rejection`, Lenient miss = the source; an undecodable focus refuses in BOTH modes; `create(a)` writes without decoding; traversal writes all-or-nothing. Whole-array and in-place optics share one scan and splice through the private `Doc[S]` (`Array[Byte]` or `JsonSlice`). Hot-path B/op hinges on C2 inlining: `JsonPathScanner.walk` packs its result in a `Long` (the one `Span` is built in the small `find`, scalar-replaced at the caller) and stays above C2's 325-byte FreqInlineSize (`enter` / `shapeMiss` are `inline`), so it never inlines into a scan and `scanRange`'s failure paths (`missed` / `decodeFailed` / `encodeRefused`) are out of line — grow either and a hit's `Span` or a lenient miss's `Affine.Miss` escapes (`JsoniterBench`: hit 936 / 968 B, lenient miss 0 B) |
| `iron` (sbt id `ironIntegration`) | `iron/` | `eo-iron` | Iron refined types as optics: `IronPrism[A, C]` turns any runtime-checkable refinement (`RuntimeConstraint[A, C]`, derived by Iron from every `Constraint`) into the lawful Prism `A ⇀ A :| C` (`getOption` tests, `reverseGet` forgets); `IronPrism.refined[T]` for `RefinedType`/`RefinedSubtype` newtypes (via Iron's `RefinedType.Mirror`), `IronPrism.all[F, A, C]` all-or-nothing over a `Foldable`, and a `.prism` extension (top-level in `iron/syntax.scala`) on `RuntimeConstraint[A, C]` and — inline, so the receiver must be statically known — Iron `Constraint[A, C]` instances, plus `RefinedType`/`RefinedSubtype` companions (`Age.prism`; twin extensions — Iron's common `Refined` base is `private[iron]`); refining the container in place (a cast — `A :\| C` is opaque over `A`). Constructors only, no givens, no carrier: all build the stock `MendTearPrism`, so Lens → Optional and Traversal → filtering Traversal are the core fused compositions |
| `zio` | `zio/` | `eo-zio` | ZIO 2 integration: `ZEnvironment` service lens, capability-driven `Ref` focus ops, `ZLayer` projection through `CanGet`; STM focus ops on `TRef`/`TMap` (USTM-returning — multi-focus updates compose into one transaction); `Chunks.each/at/eachNonEmpty` constructors (private Traverse adapters — the orphan given belongs to zio-interop-cats). Three `% Optional` sub-packages (callers add the artifact, avro/circe/kyo pattern): `eo.zio.schema` — `EoAccessorBuilder` fills zio-schema's own AccessorBuilder extension point (Lens per field / Prism per case / Traversal per collection, no macros), `DynamicValues` untyped-tree kit (constructor prisms + generic `primitive(st)`, `field`/`at`/`key`/`variant`/`each`, `Plated`), `schema.dynamicPrism` typed↔untyped, `BinaryCodec.prism` byte face (json/protobuf/avro/msgpack/thrift); `eo.zio.json` — circe playbook on `zio.json.ast.Json` (`JsonValues` prisms + navigation + `Plated` + `text` String↔Json face, `JsonCodec.stringPrism`) plus `JsonCursor.optional` bridging zio-json's own typed paths; `eo.zio.prelude` — `Validations.success` (Optional; prism would drop the log) + `eachFailure` (error-polymorphic traversal). Cross-format spec fuel: zio-schema-derivation + zio-schema-json are Test-scope |
| `kyo` | `kyo/` | `eo-kyo` | Kyo integration (kyo-prelude 1.0.0-RC7 — kyo RC5+ ships Java-25-only bytecode, so this module REQUIRES JDK 25 and leaves the root aggregate on older JVMs; CI's primary lane is 25): `TypeMap` service lens, `Env.focus` / `Layer.focus`, `Var` focus ops; `Record.iso[T]` (quoted macro, NamedTuple OR case class ↔ `Record`, no arity ceiling) + `Record.lens[F]("name")` field lenses via `Fields.Have`; `StructureValues.field`/`key` target the FIRST match (Chunk-backed ⇒ duplicates representable; write-all breaks `modify(identity)`), and `atField` is the At-shaped create/delete optic — lawful up to field ORDER only (delete destroys the position a later insert would restore, so put-put fails; `NavigationTests` yes, `SeamTests` no — the zio kits hide the same behaviour behind order-insensitive equality); the `eo.kyo.schema` sub-package bridges kyo-schema (`% Optional` — callers add it themselves, avro/circe pattern): `Focus` → Lens/Optional, `Schema.prism[Codec]` / `stringPrism` byte-face prisms, and `StructureValues` — optics over the untyped `Structure.Value` tree (constructor prisms, `field`/`at`/`key`/`each`/`variant` navigation, `Plated[Value]`, `Schema.valuePrism` typed↔untyped; `variant` accepts both the declared `VariantCase` spelling, which RC7's `Structure.encode` emits (RC6 emitted the wrapper), AND the single-field wrapper record a `Value` decoded from untyped JSON carries — `Structure.decode` takes both; `StructureOpticsSpec` pins the two shapes). Module opts out of `-Yexplicit-nulls` (kyo's inline kernel isn't nulls-clean) and `-Wconf`-silences kyo-schema-origin warnings |
| `chimney` | `chimney/` | `eo-chimney` | chimney 2.1.1 integration (chimney 2.x is hearth-based, like `generics`). chimney → eo: `Chimney.getter` (`Transformer` → `Getter`, read-only — no way back), `Chimney.iso` (chimney `Iso` → `BijectionIso`), `Chimney.prism[Domain, Dto]` (`Codec` → `PickMendPrism[Dto, Domain, Domain]`: decode = getOption, encode = reverseGet), `Chimney.resultFold` / `.toResultFold()` (`PartialTransformer` → core `ForgetFold[S, PartialResult, T]`; `PartialResult` is an opaque alias of chimney's `partial.Result` whose companion carries `Monad` / `Foldable` / `FunctorFilter`, so core's `ReadCompose` keeps the errors through `.andThen` with no import — lens/iso/`Getter` map, prism/optional/`AffineFold` `mapFilter` (inner miss → `fromEmpty`), another result fold `flatMap`s; `.result` / `.either` / `.getOption` / `.affineFold` are extensions on `ForgetFold[S, PartialResult, A]`; multi-focus inners fall back to core's `List` fold. There is no chimney-specific fold class: never re-add one — extend core's `ForgetFold` instead), `Chimney.patching` (`Patcher[A, P]` → `Modify[A, A, Unit, P]`, `replace(p)` patches); each also a `.toX` extension on the chimney value. `Chimney.iso` / `prism` are `inline` (chimney's `Iso.derive` / `Codec.derive` are macros, no given); the rest summon — chimney 2's `Transformer` / `PartialTransformer` / `Patcher` companions carry an `inline given derive`. eo → chimney at a focus (`Optic` extensions, like core's ops): `.patch(p)`; `.transformFocus[C]` (`Transformer[C, B]` pre-composed onto the write side — returns `Optic[S, T, A, C, F]` written with a `C`, reads untouched: `to` is the original's, so no identity `map` on reads (core's `innerProfunctor.lmap` would pay one); works on generics' monomorphic lenses; on a polymorphic optic, `.transformFocus[A].modify(f)` edits in the read type and writes the converted `B` — never document a `modify(identity)` idiom for it), `.transformFocusPartial[C]` (`PartialTransformer[C, B]` → `Optic[S, partial.Result[T], A, C, F]`; its `from` is one pass: the carrier's `map` turns every written `C` into `B | Null` with errors collected on the side, and the original `from` rebuilds only if nothing failed — the optic's write never sees a null; the `ForgetfulTraverse` gate is kept, unused, to restrict it to carriers whose `map` is eager); on the S → T side, `.transformImage[U]` / `.transformImagePartial[U]` (`Transformer[T, U]` / `PartialTransformer[T, U]` post-composed onto the write side via core's `Optic.outerProfunctor.rmap` — a generic `Optic[S, U, A, B, F]`, reads unchanged, a miss's `T` is transformed too). Laws hold only as far as chimney's directions invert: `ChimneyLawsSpec` runs `IsoTests` / `PrismTests` / `OptionalTests` / `GetterTests` on derived fixtures. generics + laws are Test-only deps. `ChimneyBench` (benchmarks/) runs each op three ways — `eo*` (this module) / `chimney*` (chimney alone) / `hand*`; results table on `site/docs/integrations/chimney.md` (BENCHMARKS.md only pairs eo vs Monocle). Known gaps: a getter∘lens read still allocates chimney's converted value (JIT-elided when chimney is called alone), and on a decode miss the JIT removes less of chimney's own error chain through the optic than in a direct call — eo itself allocates nothing there (JFR-verified) |
| `spark` | `spark/` | `eo-spark` | Spark 4.x optics over symbolic `Column` expressions (plan `docs/plans/2026-10-25-001-feat-eo-spark-module-plan.md`, all 7 phases done; findings `docs/research/2026-10-25-eo-spark-phase0-spike.md`; user docs `site/docs/integrations/spark.md` + cookbook `spark-nested-rewrite.md` — their mdoc fences print real Column expressions, session-bound ones are compile-only, and the docs classpath has `spark-sql-api` but NOT the Connect client). Compiles against `spark-sql-api` ONLY (`% Provided`, `_2.13` via `for3Use2_13`). `Col[A]` = opaque typed `Column`; optics are CORE constructors on `Col` values — struct field = `Lens` (`getField`/`withField`, lawful on non-NULL structs), a per-row partial focus = core `Optional` that is always a plan-time Hit and guards its rebuild `when(present, …).otherwise(source)` (source from the complement), a plan-time miss (schema lacks the field) = `Left` — NO new carrier. RUNTIME = SPARK CONNECT: Spark Classic cannot run on Scala 3.8+'s Scala-3-compiled stdlib (its Scala 2 runtime reflection dies: "class Array does not have a member apply"), so never use `SparkSession.builder()` from sql-api (reflective lookup) nor Spark's `ProductEncoder` (decode initialises `ScalaReflection`): `SparkEncoders.derived` (a Hearth macro, `SparkEncodersMacro`) encodes case classes as `TransformingEncoder[T, Row]` over a `RowEncoder`, through a generated codec (field reads, direct constructor call) that is ONE anonymous `Codec` class per type, never lambdas — `mapThrough` ships encoders to the server and a lambda deserializes through its enclosing class, dragging that class's dependencies along; macro-expanded code must not construct Spark's `EncoderField` (its Scala 2 existential raises E098 at the call site), so `SparkEncoders.product` builds them. Tests: Connect CLIENT in the test JVM (sql-api + unshaded `arrow-*` jars filtered off `Test / dependencyClasspath` — the fat client shades them), server = child JVM launched by `Sessions.connect` from the classpath-only Scala 2.13 project `sparkConnectServer` (`spark-connect` dep, not published / aggregated; log in `spark/target/spark-connect-server.log`). `sparkJvmOptions` adds `--sun-misc-unsafe-memory-access=allow` on JDK ≥ 23 (Arrow's netty). Containers: `ColumnOptics.each`/`values` are core `Modify`s (`transform`/`transform_values` — a symbolic array has no plan-time foci, so no Traversal / `modifyF`), reads are aggregate `Getter`s (`aggregate`/`size`/`exists`/`forall`); `DatasetOptics` lifts any `Col[S]` optic to a one-projection `editRows` and consumes via `CanModify`/`CanGet` (`modifyAll`/`replaceAll`/`getAll`/`foldAll`). Partial column foci (all guarded `Optional`s): `key`/`atKey` (map entry; `atKey` = create/update/delete, lawful for non-NULL values), `index` (array, `get` + positional `transform`), `cast` (`try_cast`, canonical inputs only), `json` (`from_json` WITH a reserved corrupt-record column — plain PERMISSIVE `from_json` decodes garbage to a struct of NULLs, not NULL, so a naive presence test rewrites it as `{}`; `StructType` only), `parseJson`, read-only `variantGet` (no variant update in Spark). Selector macro `ColumnOptics.path[S](_.a.get.b)` → `ColumnPath.Total` (Lens + eager Lens) / `.Partial` (guarded Optional + eager Optional; `.get` marks a nullable step, presence = AND of `isNotNull` over every Option prefix); symbolic write = ONE dotted, back-quoted `withField`, eager write = per-level `Mirror.fromProduct` (no generics dep); constructors `@publicInBinary` for the quote. Consumers (`DatasetOptics`): `filterHits` (partial-focus hits), `joinOn` (inner equi-join on `CanGet` keys), `groupAggregate`, `explodeAll`; eager bridge `mapThrough` = typed `Dataset.map` through an eager optic — WORKS over Connect once the session has the Scala 3 runtime + cats + eo + app classes (`ScalaRuntime.addTo`; class dirs via `REPLClassDirMonitor`), hence core's `Optic extends Serializable`; bridge lambdas must live where the server can load their implementing class (top-level object, not a spec). Tuples encode as eo products (Spark's tuple `ProductEncoder` needs dead reflection); `rowCol` binds via `ds.col` (join-safe). Collection encoders (`List`/`Vector`/`Seq`/`Map`) are `TransformingEncoder`s over `immutable.ArraySeq` / `java.util.Map` — Spark's Scala-collection decode resolves companions via `currentMirror` (dead on Scala 3.8+). Specs are differential (symbolic on Spark == eager twin in Scala, one Dataset per check) plus optimized-plan shape assertions. Session-free value kits: `Schemas` (`DataType` / `StructField` navigation + `Plated[DataType]` + `Plated[Schemas.Node]` Multiplate over `DataType \| StructField` derived by `generics.plate`, `everyField`, `StructField` lenses; NOT `DataTypes` — Spark's Java factory of that name shadows it under `types.*`) `Rows` (typed `field[A]`/`at[A]` via `ClassTag`, `Plated[Row]`) and `Variants` (over `VariantVal`: scalar prisms, `field`/`at`/`each`, `Plated`, `obj`/`arr`/`nullValue`; every value handed out or written is re-encoded through `VariantBuilder` CANONICALLY — keys added sorted, depth-first, matching `appendVariant` — so `VariantVal`'s byte `equals` is structural), run through the shared Optional/Seam/Navigation/Prism/Lens/Plated rule sets |
| `sparkBench` | `spark-bench/` | — (not published) | JMH for the spark module: one nested edit as symbolic optic vs hand-written `withField` vs eager `mapThrough`, over a cached server-side Dataset; depends on `sparkIntegration % "compile->test"` to reuse the Connect fixture (`Sessions.connect`, plus `Sessions.ship` for the bench's own classes, which the bridge needs server-side). Numbers in the spark plan (Phase 6): symbolic ≈ hand-written, eager ≈ 1.75× slower = a hand-written typed `Dataset.map` (`handMap` / `identityMap` baselines: the cost is Spark's object round trip, not the optic). It was 5× until a server JFR profile found `Row.fromSeq` in the generated codec; never build per-row `Row`s from a `Seq`. Not in the root aggregate; CI only compiles it (`sparkBench/Jmh/compile`) |
| `benchmarks` | `benchmarks/` | — (not published) | JMH benchmarks vs Monocle (not part of root aggregate) |
| `sampleKit` | `sample-kit/` | — (not published) | Shared sample ADTs (`Expr`, `Bin` in `dev.constructive.eo.samples`) for the specs, benchmarks and docs; no givens (the docs teach the `plate[...]` derivation). Cross-built, in the root aggregate |
| `specKit` | `spec-kit/` | — (not published) | `SpecPrelude`: specs2 / ScalaCheck / discipline names exported into `dev.constructive.eo`, seen by any spec whose package clause chains through it. JVM + JS only, like specs2; Test-scoped dep of `tests`, `avro`, `jsoniter` |
| `benchKit` | `bench-kit/` | — (not published) | `JmhDefaults`, the abstract class every bench module's classes extend: it carries the shared JMH annotations (`@State`, `@BenchmarkMode`, `@OutputTimeUnit`, `@Fork`, `@Warmup`, `@Measurement`), which JMH reads off SUPERCLASSES but not interfaces, so it must never become a `trait`. A bench overrides a setting by carrying its own annotation. `benchmarks`, `sparkBench` and the demo bench modules depend on it |
| `demoUplcJvm` | `demos/uplc-jvm/` | — (not published) | Demo: UPLC (Cardano Plutus Core) → JVM bytecode as a chain of LAWFUL monomorphic eo optics, `CborScript ⇀ TypedProgram ≅ JvmClass ⇀ JvmClassScript` (stages `toTyped`, `lowering`, `compiling` — the last is `UplcJvm.compile` / `decompile`; callers use `UplcJvm.toTyped` / `toJvmClass` / `toBytecode`, all from the script, all `MendTearPrism`s). Two PRISMS around one iso: Scalus decodes ANY declared Plutus Core version, but the ledger takes only those Plutus V3 has at PV11 (`Semantics.versions` = 1.0.0, 1.1.0), so `toTyped` misses on any other; a class can exceed the JVM's 64 KB method / 65 535-constant limits, so `compiling` misses (`UplcJvm.compile` gives the limit as a `Left` — the one catch of ASM's `MethodTooLargeException` / `ClassTooLargeException`). `lowering`'s way back types the embedded script WITHOUT the version check (only a typed program is lowered). Lawful because every stage keeps its script — `TypedProgram` its source, the class the script as Base64 constants — so `reverseGet` walks back exactly; `OpticSpec` runs eo-laws' `PrismTests` on `toTyped` and `toBytecode` (JvmClass has no equality, so no `IsoTests` for `lowering`); tests reach stages through `Oracle.typed` / `jvmClass` / `classFile`, and `Oracle.compare` checks the round trips on every program. The four types hand out COPIES only (`bytes`, `tree`), so nothing changes a value after the compiler made or checked it. Compile time is STACK SAFE (`OpticSpec` compiles 100 000-deep programs on a 1 MB stack): decode, `Typer` and `Lower` are walks of `Step`s (`Step.scala`) — plain calls while shallow, `cats.Eval` on the heap from `Walk.Deep` (128) calls deep — so EVERY recursive call must go through `Walk.nested`. Trampolining every node (plain `Eval`) made translation ~2× slower. Steps run once each, in order, so `Lower` writes instructions as a step is made. Never sequence effectful `Eval`s with cats' `traverse_` / `void`: cats treats `Eval` as pure and drops a step whose result is unused. Scalus' flat decoder/encoder still recurse (overflow at 2 000–20 000 deep on 1 MB). `CborScript` / `JvmClassScript` are opaque over Scalus' `ByteString` (value equality, so the laws can use `==`), `JvmClass` opaque over ASM's `ClassNode` (made only by `Lower` and `UplcJvm.decompile`; `.tree` to inspect); `CborScript.parse` is the checked entry for untrusted bytes. Compiled with `-opt -opt-inline:**,!scala.**`: inlining from the Scala library made the short validations 12–27% slower (it grows `Rt.force` past what the JIT inlines), everything else measured neutral to ~5% faster. Keep generated code free of unreachable instructions (the typer drops what follows a failure): dead code leaves constant-pool entries that break the class file's read/write fixpoint. TypedProgram = typed Scala-like expression over Scalus' own `Term`s (hybrid typing: types are Scalus `DefaultUni`s, builtin signatures its `TypeScheme`s, instantiated at argument types; unboxed `BigInt`/`boolean`/`ByteString`/`String` where provable, boxed Scalus `Constant`s elsewhere), JvmClass written by asm-commons' `InstructionAdapter` (no own IR — and not a library above ASM: those cost translation speed), class file by ASM `ClassWriter` (computes frames). Saturated builtins are direct JVM calls of `scalus.uplc.builtin.Builtins` (or lazy-`Data` natives in `Rt`); the rest, and builtins used as values, run Scalus' CEK meanings. Reuse Scalus code before adding demo-local code: failures are `MachineError`, `Exec.run` returns `eval.Result`. Correctness is DIFFERENTIAL against the Scalus 1.5.0 CEK machine (Plutus V3 @ PV11, variant E — `Semantics.scala`): vendored Plutus conformance suite (`src/test/resources/plutus-conformance`, regenerate with `scripts/refresh-conformance.sh`, never hand-edit) + validators. `ConformanceSpec` pins its skipped cases by name (`expectedSkips`: the free-variable program and seven non-canonical `value` literals Scalus 1.5.0's parser rejects) and shows the tally in its example title; a new skip fails it, so a Scalus bump cannot shrink what is compared unnoticed. Result/error only — no budget metering. Not in the root aggregate (Scalus pulls JNI crypto); CI runs `demoUplcJvm/test` as its own step. See its README |
| `demoUplcJvmValidators` | `demos/uplc-jvm-validators/` | — (not published) | On-chain validators compiled to UPLC by `scalus-plugin` (isolated so the plugin never sees the compiler's sources), plus the shared off-chain fixtures (`Contexts`, `Scenarios`); test-scope dep of `demoUplcJvm` |
| `demoUplcJvmBench` | `demos/uplc-jvm-bench/` | — (not published) | JMH for the demo: CEK machine vs generated class per validator, Fibonacci scaling, translation cost. NOT part of `benchmarks/`, the nightly sweep or `BENCHMARKS.md`; its numbers live on `site/docs/cookbook/uplc-jvm.md` (the cookbook's "Smart-contract compilation" page). CI only compiles it (`demoUplcJvmBench/Jmh/compile`) |
| `demoGrpcFilter` | `demos/grpc-filter/` | — (not published) | Demo: an fs2 filter on a gRPC stream read as raw bytes off a TCP socket — Length-Prefixed-Message frames (`GrpcFrames.splitFrames` / `joinFrames` pipes) of JSON `Issue`s (64 fields; the 61st, `detail`, a 3-case enum nested 3 objects deep). It classifies and filters every message with eo-jsoniter prisms WITHOUT decoding it (all IN PLACE, nothing copied: `splitFrames` hands out `Chunk.ArraySlice` views of the socket's reads, `Wire.json` = `JsonSlice(chunk.toByteBuffer)`; `Wire.detail` = `JsoniterPrism.inPlace[Issue](Lenient).field(_.detail).raw` (every wire optic is `Lenient`: a miss reads as `None` and allocates nothing; their type is `WireFocus`, `Model`'s the total `Focus`) focuses the detail as a `JsonSlice` VIEW of the message — the opaque `DetailJson` — and typed per-case leaf prisms, `JsoniterPrism.inPlace[Detail.Incident].field(_.impact)…`, read it; `detail andThen severity` is one optic. Views share the read's array: judge, forward, keep nothing) and forwards kept frames byte for byte. `Policy.keep` is written ONCE against `CanGetOption` and runs on bytes (`Wire` givens) and on a decoded `Detail` (`Model` givens: eo-generics `prism`/`lens` chains, checked with `OptionalTests`); the differential tests compare the two on every message. Leaf prisms don't check the kind — the policy classifies first. `Wire.kind` is the one string path (`"type"` is the codec's tag, not a model field), `JsoniterPrism.path` — checked at compile time; `Issue.decode` the one catch of jsoniter-scala's throwing decode. `GrpcFrames.Malformed` fails the stream (compressed / oversized / truncated frames): no HTTP/2, no compression. Sockets are read 256 KiB at a time (`Net.reads`): fs2's 8 KiB `reads` was the loopback bottleneck. `Issues` = ScalaCheck generators DERIVED from the model by scalacheck-derived (only leaves hand-written: text, JSON-safe doubles, the opaque `Module` / `Votes`); `Issues(seed)` samples at `Issues.Size` (7, ~4 KB/message) with `Seed.slide` — consecutive `Seed.next` seeds draw overlapping, correlated values; derived sums shrink the size by one per level and fail at 0, so properties start at `minSize = 2`. Not in the root aggregate; CI runs `demoGrpcFilter/test` |
| `demoGrpcFilterBench` | `demos/grpc-filter-bench/` | — (not published) | JMH for that demo: one message judged (full decode vs optics, with `detail` late as written or moved first) and the in-memory filter pipe. Numbers live on `site/docs/cookbook/grpc-filter.md` (the cookbook's "Allocation-free data processing" page). CI only compiles it (`demoGrpcFilterBench/Jmh/compile`) |

The root project (`tlCrossRootProject`) aggregates `core`, `laws`, `tests`, `sampleKit`, `specKit`, `generics`, `schemes`,
`schemesLaws`, `circe`, `avro`, `jsoniter`, `iron`, `zio`, `chimney`, `spark`, and `kyo`. `sbt compile`
and `sbt test` cover those on every platform; benchmarks and the demos must be invoked explicitly
(see below; `sbt demoUplcJvm/test`, `sbt demoGrpcFilter/test`).

### Platforms (JVM, Scala.js, Scala Native)

Cross-built (`crossProject(JVMPlatform, JSPlatform, NativePlatform)`, `CrossType.Pure`):
**`core`, `laws`, `tests`, `generics`, `schemes`, `schemesLaws`, `circe`, `jsoniter`, `iron`, `zio`, `chimney`, `kyo`** (all dependencies publish `_sjs1_3` / `_native0.5_3`; `kyo` still needs a JDK 25 build JVM on every platform, hence `kyoBuildActive`).
Project ids are `<id>JVM` / `<id>JS` / `<id>Native` (`coreJS`, `circeIntegrationNative`, `zioIntegrationJS`, …); the
sbt-typelevel aggregates are `rootJVM` / `rootJS` / `rootNative` (`sbt rootJS/test`,
`sbt rootNative/test`; plain `sbt test` runs all three). Deps are `%%%`; the dependency vals in
`build.sbt` are `Def.setting`s, so a use is `libraryDependencies += cats.value`.

- **Layout.** `CrossType.Pure`: the ordinary `<module>/src/{main,test}/scala` tree is SHARED by all
  platforms (no moved files); platform projects live in `<module>/.jvm`, `.js`, `.native` (their
  `target/` too — e.g. `core/.jvm/target`). Platform-only sources go in `<module>/.jvm/src/...` etc.
  (wired by `platformSources`; today only `schemes/.jvm/src/test` and `tests/.jvm/src/test` exist). Keep JDK-only code out of shared sources: the Scala.js / Native javalib lacks
  JDK 9+ APIs (`Arrays.equals(range)`, `Objects.checkFromIndexSize`, `ByteBuffer.get(int, byte[])`
  — `JsonSlice` hit all three) and `Thread.getStackTrace` is a stub.
- **No `java.util.ArrayDeque` in shared code.** Scala.js 1.22's returns `null` from `peek()` on a
  non-empty deque once it has grown and wrapped (reproduced) — `Plated.transformMachine` and the
  `Schemes` heap machines use `ArrayBuffer` stacks instead.
- **Compiler flags.** `-opt` / `-opt-inline` are JVM-backend flags: `scala3OptSettings`, applied
  through `.jvmSettings` only. Everything else in `scala3LibrarySettings` is in
  `scala3CrossSettings`. Wiring lives in `eoCross` / `eoCrossBase` / `eoCrossMacro` (`tests` takes
  `eoCrossBase`: no library flags, as before). JVM-only modules still use `scala3LibrarySettings`.
- **Test stacks — split by framework, never copied per platform.** specs2 + discipline-specs2 have
  **no Scala Native artifact**, so each module's tests live in up to three shared dirs:
  `src/test/scala` (specs2 — JVM + Scala.js only), `src/munit/scala` (munit + discipline-munit +
  munit-scalacheck — EVERY platform, the only suites Native runs) and `src/testkit/scala`
  (framework-free fixtures / generators / optic definitions both kinds read; scalacheck and core
  only). On Native `Test / unmanagedSourceDirectories` is exactly testkit + munit (`nativeMunit`);
  `munitStack` puts munit on every platform. A spec that must run on Native is MOVED to munit (full
  conversion, not a subset) or has its fixtures lifted into the testkit — never duplicated (the CPD
  gate would flag a copy). Moved so far: `HyloLawsSuite`, `ZioOpticsSuite`, `ChunksLawsSuite`,
  `KyoOpticsSuite`, `ChimneyLawsSuite`, `GenericsSuite`, `IronPrismSuite`, `JsonPrismSuite`,
  `JsoniterPrismSuite` / `JsoniterPrismWriteSuite` (+ `JsonSlicePortabilitySuite`, the JDK-9+
  API replacements), and `tests`' `OpticLawsSuite` (base-family laws on the testkit's
  `OpticFixtures`). Everything else (the ≈500-example composition / fused-path / carrier matrix in
  `tests`, macro-error specs, the larger circe / jsoniter / zio-schema / kyo-schema specs) stays
  specs2 and is a known Native gap. munit-scalacheck must stay above discipline-munit's own 1.0.0
  (that one fails Native's interop phase against munit ≥ 1.1). Native tests link with the
  system clang.
- **MiMa.** `tlBaseVersion` is 2.0, a deliberate major release: binary compatibility with 1.x
  (published as `cats-eo*`) is not a goal. sbt-typelevel's default baseline takes same-major tags
  only, so it is EMPTY for every module until a 2.x release; no module carries a hand-written
  baseline. JS / Native artifacts first shipped in 1.3.0 (`newPlatform` sets
  `tlVersionIntroduced := Map("3" -> "1.3.0")`). Never keep a method, class or
  constructor only for code compiled against an older release: delete it and list the exclusion in
  `mima.sbt`.
- **JVM-only modules and why.** `avro` (Apache Avro is a Java library: reflection / `IndexedRecord`
  / `GenericData`, plus the Optional vulcan / jsoniter / circe bridges), `spark` (Spark has no
  Scala.js / Native build and the specs need a Connect server JVM), `benchmarks` / `sparkBench` /
  the demos (JMH, Scalus, ASM, fs2-io sockets — JVM by nature), `docs` / `unidocs` (mdoc over JVM
  classpaths). They depend on the JVM projects (`core.jvm`, `laws.jvm`, …).
- **Local worktrees.** In a git worktree whose common repo is bare-ish, sbt-git can die at load
  with `NoWorkTreeException`; a git-ignored `zz-local-worktree.sbt` with
  `ThisBuild / com.github.sbt.git.SbtGit.git.gitUncommittedChanges := false` works around it;
  `orca.yaml`'s setup script writes it into every new Orca worktree.
- **CI.** The build matrix is `project: [rootJVM, rootJS, rootNative]` × JDKs (JS / Native on the
  primary JDK only). Steps naming JVM-only projects (demos, spark bench, their format / scalafix
  checks) are gated to `rootJVM`; the Native leg installs nothing (the ubuntu-22.04 image ships clang + libstdc++, Scala Native vendors libunwind). Regenerate with
  `sbt githubWorkflowGenerate`.

Published modules compile with Scala 3's bytecode optimizer (`scala3OptSettings` in `build.sbt`,
JVM backend only — cross modules apply it via `.jvmSettings`): `-opt`, plus
`-opt-inline:dev.constructive.eo.**` — the inliner may copy code only from eo's own packages, never from cats, the JDK or the Scala library, whose next
releases would leave stale copies in our jars.

## Toolchain

Every tool below is installed via [Coursier](https://get-coursier.io). One-shot
bootstrap:

```sh
# Coursier launcher (native)
curl -fLo /usr/local/bin/cs \
  https://github.com/coursier/coursier/releases/latest/download/cs-x86_64-pc-linux.gz \
  && gunzip -f /usr/local/bin/cs && chmod +x /usr/local/bin/cs

# A recent JVM (the project runs on JDK 17, 21, or 25; `kyo` needs 25)
cs java --jvm temurin:21 --setup        # writes JAVA_HOME into ~/.profile

# Scala dev tools
cs install --install-dir /usr/local/bin sbt scala scalafmt scalafix metals metals-mcp
```

After `cs java --setup`, open a fresh shell (or `source ~/.profile`) so
`JAVA_HOME` is on your PATH.

Installed versions in this environment: `sbt 1.12.9` (the launcher script — it
boots the sbt version pinned in `project/build.properties`), `scala-runner
1.12.4`, `scalafmt 3.11.0` (honours the `version` pin in `.scalafmt.conf`),
`scalafix 0.14.6`, `metals 1.6.7`, `metals-mcp 1.6.7`.

### Day-to-day commands

```sh
sbt compile                           # full project compile (every platform)
sbt test                              # run all test suites, JVM + Scala.js + Scala Native
sbt rootJVM/test                      # one platform: rootJVM | rootJS | rootNative
sbt coreJS/test lawsNative/test       # one module on one platform: <id>JVM | <id>JS | <id>Native
sbt "~compile"                        # watch compile
scalafmt                              # format in place per .scalafmt.conf
scalafmt --check                      # CI-style verify
                                      # (`project.git = true`: untracked files are skipped —
                                      #  `git add` new files before formatting them)
scalafix --rules RemoveUnused         # example rewrite
scala -e 'println(1 + 2)'             # quick REPL eval
```

### Git hooks

A `.githooks/` directory ships two scripts that mirror the CI gates so you
don't land a broken commit on main:

```sh
.githooks/install.sh                  # one-shot: points git at .githooks/
git commit --no-verify                # bypass pre-commit if you need to
git push   --no-verify                # bypass pre-push if you need to
```

- `pre-commit` — `sbt scalafmtCheckAll; docs/mdoc; docs/laikaSite`. Only
  runs when staged files touch `*.scala` / `*.sbt` / `*.md` / `.scalafmt.conf`
  / `site/` / `build.sbt`, so unrelated commits (tag moves, merges) pay
  nothing.
- `pre-push` — `sbt test`. Full root-aggregate test sweep before push.
  Does not run benchmarks / circe-integration / docs builds — those are
  covered by pre-commit and CI.

### Test-suite quality

[`sbt-scoverage`](https://github.com/scoverage/sbt-scoverage) lives in
[`project/plugins.sbt`](./project/plugins.sbt) for statement / branch
coverage:

```sh
SBT_OPTS="-Xmx6g" sbt coverageAll
# alias for: set ThisBuild/tlFatalWarnings := false; clean; coverage;
#            test; coverageReport; coverageAggregate
# HTML + XML under <module>/target/scala-<ver>/scoverage-report/
# Aggregate report at target/scala-<ver>/scoverage-report/
```

`coverageAll` runs the whole root-aggregate `test`, so every module's
suite is exercised and `coverageAggregate` rolls them into one
cross-module per-package view at the repo root. It relaxes the always-on
`-Werror` (`tlFatalWarnings`) first because scoverage-instrumented
sources can surface `-Wunused` warnings, and wants a larger heap because
the `set` reapply re-evaluates the Laika docs settings.

The report directory sits under `target/` and is `.gitignore`d.

Coverage is the project's primary quality signal — see the
[Quality Assurance docs pages](./site/docs/quality-assurance/README.md) for the
live per-package numbers (statement %, branch %, BC/SC ratio). The rest
is either pure type-level machinery (no runtime footprint) or code
reachable only when someone adds the matching carrier / composer
instances.

### Mutation testing (stryker4s)

[`sbt-stryker4s`](https://stryker-mutator.io/docs/stryker4s/) lives in
[`project/plugins.sbt`](./project/plugins.sbt). It was dropped in an
earlier pass (a whole-project run found a single mutable runtime
expression — EO was almost entirely type-level) and reintroduced once
`schemes` grew real runtime machinery and core gained opaque-carrier
dispatch.

```sh
SBT_OPTS="-Xmx6g" sbt mutationAll
# per-module reports under <module>/target/stryker4s-report/<ts>/
```

Key facts, all the hard-won kind:

- **Invoke as `project <m>; stryker`** — the `mutationAll` alias uses the
  project-switch form across core, laws, generics, schemes, schemesLaws,
  circe, avro, jsoniter, iron, zio, kyo, chimney. The module-scoped `<m>/stryker` form works
  again since 0.20.4; before that it resolved `loadedTestFrameworks` from the
  aggregating root project (no test deps), so specs2 was invisible and
  *every* mutant came back `NoCoverage`.
- **It's a report, not a gate** (`strykerThresholdsBreak := 0`): a low
  score never fails the build.
- **`core` and `laws` are scored against the `tests/` suite via
  task-level borrowing.** `core.dependsOn(tests % Test)` would be a
  project cycle (tests → laws/generics → core), but cross-project *task*
  references are legal: `mutationAll` appends `tests/Test/definedTests` +
  `tests/Test/fullClasspath` to each module's Test scope for the run.
  Sound because stryker compiles mutants behind runtime switches
  (binary-compatible), so tests' specs — compiled against the unmutated
  modules — still exercise the mutated bytecode (verified: core 3% →
  ~63%/78% covered; laws unscoreable → ~97%). Works even though laws has
  NO test framework of its own — specs2 is detected from the borrowed
  classpath. Deliberately scoped to the alias: a permanent setting would
  make root `sbt test` run the suite twice.
- **StringLiteral mutants are excluded build-wide**
  (`ThisBuild / strykerExcludedMutations`): string literals here are
  error messages, vestigial-arm labels, and discipline rule-set names —
  nothing any suite asserts on, so they survive as pure noise (laws: 99
  of 101 unfiltered survivors were name labels).
- **Mutating `laws` is the "who tests the tests" probe.** Killed mutant =
  the discipline suites notice a corrupted law definition. The surviving
  mutants are law-WEAKENING mutations (guard → `false` in
  `AffineFoldLaws.missIsEmpty`, `&&` → `||` in
  `ModifyFLaws.functorIdentity`/`functorComposition`): all instances
  under test satisfy the weakened law too, so only **negative fixtures**
  (deliberately unlawful instances pinned to fail) would kill them — a
  known follow-up.
  **`generics`** is macro code (expands at compile time → no runtime
  mutants to cover), so it structurally can't be scored. Caveats are
  documented in the QA page. The high-signal modules are `core`, `laws`,
  `schemes`, `circe`.

The [`quality.yml`](./.github/workflows/quality.yml) workflow runs
`coverageAll` + `mutationAll` + `site/tools/gen-qa-report.py` on every
release tag, refreshing the QA page tables and uploading the HTML reports
as artifacts. The `improve-test-leverage` skill
(`.claude/skills/improve-test-leverage/SKILL.md`) consumes both reports
to plan high-leverage test additions. *Future work:* EO-specific mutators
(swapping the `to` / `from` halves of an `Optic`, flipping
`AssociativeFunctor` associators) would beat the default AST-level
mutations — a good entry into stryker's mutator plugin API.

### Benchmarks (JMH vs Monocle)

A separate `benchmarks/` sub-project, built on
[`sbt-jmh`](https://github.com/sbt/sbt-jmh), benchmarks EO's optics
against the equivalent operations on
[`dev.optics:monocle-core`](https://www.optics.dev/Monocle/). It is
**not** part of the root aggregate, so `sbt compile` and `sbt test` skip
it; invoke it explicitly:

```sh
# Full Lens / Prism / Iso / Traversal sweep:
sbt "benchmarks/Jmh/run -i 5 -wi 3 -f 1 -t 1"

# Single benchmark, quick smoke check:
sbt "benchmarks/Jmh/run -i 1 -wi 1 -f 1 LensBench.eoGet"

# Filter by class or method via regex (sbt-jmh syntax):
sbt "benchmarks/Jmh/run -i 5 -wi 3 -f 1 .*PrismBench.*"
```

`benchmarks/src/main/scala/eo/bench/OpticsBench.scala` defines four
benchmark classes — `LensBench`, `PrismBench`, `IsoBench`,
`TraversalBench` — each with paired `eo*` / `m*` methods so a single
report row gives the side-by-side comparison.

JMH's own caveats apply: trustworthy numbers need a quiet machine, a
fork count of at least 3 (the annotation defaults are `@Fork(3)`), the
`-prof` profilers when investigating specific suspicions, and the usual
reminder that "the numbers below are just data".

#### Benchmark CI pipeline

Three hand-written workflows (NOT in the generated ci.yml) automate this:
`bench-pr.yml` posts a same-VM A/B delta comment on PRs touching
benchmark-mapped paths (reduced profile, `perf:full` label escalates,
same-repo PRs only). It runs on the default branch after successful PR CI,
not as a check on the PR head; read-only measurement and trusted comment
publication use separate jobs. Manual dispatch from `main` with `pr=<number>`
reruns A/B, or `mode=aa` calibrates the default branch. `bench-sweep.yml`
runs the nightly-if-changed /
release-tag full sweep, appends `bench/series.jsonl` on gh-pages, renders
the chart, bot-commits `BENCHMARKS.md` (generated — never hand-edit), and
attaches results to releases. Logic lives in
`.github/bench/bench_tools.py` and `.github/bench/pr_bench.py`
(stdlib-only, unit-tested — run
`python3 -m unittest discover .github/bench`); the path→bench mapping is
its `MODULE_BENCHES` dict (import-derived; `core/` or harness changes ⇒
full suite). Doctrine: **B/op warns against calibrated thresholds (once
`.github/bench/thresholds.json` exists, set from A/A calibration), ns/op
advises; PR benchmark comments never gate merges**.
Operator runbook: `.github/bench/README.md`.

### Auto-derivation: `eo-generics`

`generics/` is a separate sub-project that synthesises boilerplate
optics at compile time, built on top of Mateusz Kubuszok's
[`com.kubuszok:hearth_3:0.4.5`](https://github.com/MateuszKubuszok/hearth)
macro-commons library. Two entry points so far:

```scala
import dev.constructive.eo.generics.{lens, prism}

// Product-type Lens (GenLens-style partial application):
case class Person(name: String, age: Int)
val ageL  = lens[Person](_.age)            // SimpleLens[Person, Int, <NamedTuple complement>]
val nameL = lens[Person](_.name)

// Nested path through case classes: one direct read, one constructor call per level.
// val streetL = lens[Person](_.address.street)  // GetReplaceLens[Person, Person, String, String]

// Varargs: multiple selectors in one call. Focus is a Scala 3
// NamedTuple in SELECTOR order, complement in DECLARATION order
// among non-focused fields. Partial cover → SimpleLens.
case class OrderItem(sku: String, quantity: Int, price: Double)
val qtyAndPrice = lens[OrderItem](_.quantity, _.price)
// → SimpleLens[OrderItem, NamedTuple[("quantity", "price"), (Int, Double)],
//                          NamedTuple[("sku",), (String,)]]

// Full cover (selectors span every case field) → BijectionIso.
// This is the sole change in return-type at arity 1: `lens[Wrapper](_.value)`
// on a 1-field case class now returns a BijectionIso, not a SimpleLens.
val nameAgeIso = lens[Person](_.name, _.age)
// → BijectionIso[Person, Person, NamedTuple[("name", "age"), (String, Int)], ...]

// Sum-type Prism from a Scala 3 enum, sealed trait, OR union type:
enum Shape:
  case Circle(r: Double), Square(s: Double), Triangle(b: Double, h: Double)

val circleP = prism[Shape, Shape.Circle]   // MendTearPrism[Shape, Shape, Shape.Circle, Shape.Circle]
val intP    = prism[Int | String, Int]     // Scala 3 union type works too

// Recursive parameterised ADTs are also fine:
enum Tree[+N]:
  case Leaf(value: N)
  case Branch(left: Tree[N], right: Tree[N])

val branchLeftL = lens[Tree.Branch[Int]](_.left)
val leafP       = prism[Tree[Int], Tree.Leaf[Int]]
```

How the macros use Hearth:

- `lens[S](_.field)` parses the selector lambda with vanilla
  `quotes.reflect`, then routes setter construction through Hearth's
  `CaseClass.parse[S]` + `caseFieldValuesAt(s)` + `construct[Id]`.
  The emitted setter calls `new S(...)` (NOT `s.copy(...)`), which
  means it works uniformly for case classes AND for Scala 3 enum
  cases — the latter don't expose `.copy` at all.

- `prism[S, A]` recognises sealed traits, enums, and union types
  through Hearth's `Enum.parse[S]`. The deconstruct is generated
  by `Enum.matchOn`, which automatically picks `MatchCase.eqValue`
  for parameterless enum cases (whose erased type would otherwise
  collide with each other) and `MatchCase.typeMatch` for the rest.
  The emitted reconstruct is a plain upcast `(a: A) => a: S`.

Macro-generated `new T(...)` calls don't carry an outer accessor,
so test ADTs live at top level in `generics/src/test/scala/eo/generics/samples/`
rather than nested inside the spec class — otherwise the back-end
trips on "missing outer accessor in class GenericsSpec".

Behaviour specs in `generics/src/test/scala/eo/generics/GenericsSpec.scala`
check the three Lens laws and three Prism laws on derived instances
across all the supported shapes (case class, enum, union, recursive
parameterised ADT). Independent of `eo-laws` at runtime.

## Code conventions

**Key principle: avoid unnecessary work.** An optic should cost no more than
the hand-written code it replaces. Every operation does the least work its
result needs — before writing or reviewing a code path, ask what it computes
that the caller never uses:

- **A read never pays for a write.** Read-only paths use an optic's direct
  `get` / `getOption`, not its carrier `to(s)`, whose leftover exists only so
  `from` can rebuild (a split-combine lens's `(complement, focus)` tuple is
  built and thrown away on every read otherwise). `ReadCompose` does this.
- **Run each step once.** A composite must not repeat its outer step's work:
  no `reverseGet` that re-runs a `tear` / decode the read already did, no
  second traversal to finish what the first pass could have collected.
- **Stop early.** A miss passes through without building anything; a failed
  validation returns its errors without rebuilding the structure it would
  discard (`transformFocusPartial` maps the foci, then calls `from` only if
  nothing failed).
- **Measure it.** A new fused path or bridge gets a benchmark row next to the
  hand-written equivalent, and B/op (allocation per call) is the figure that
  must not regress. Generic `Morph` / `AssociativeFunctor` routes are the
  fallback, not the destination: when a common composition lands there, give
  the concrete class a fused overload.

Beyond the scalafix `DisableSyntax` bans in `.scalafix.conf` (no `return`,
no XML, no `finalize`) — and, for main code only, `.scalafix-main.conf`'s ban on
`.modify(identity)` (it writes back what it read: dead work, or an idiom hiding the real
operation). `commonSettings` points every project's `Compile / scalafixConfig` at
`.scalafix-main.conf`, which `include`s `.scalafix.conf`; `Test` scopes and the `laws` /
`schemesLaws` modules (whose `src/main` is law code — `modify(identity)` IS the identity law)
stay on `.scalafix.conf`:

- **No `while` loops.** Write a tail-recursive `@tailrec` function instead —
  it compiles to the same loop bytecode (no perf or stack cost) while keeping
  the code expression-oriented. Thread loop counters / accumulators / cursor
  positions as immutable recursion params and return the final value where an
  imperative loop would read a `var` afterward; every recursive call must be in
  tail position (the annotation enforces it). `var` is still allowed for the
  genuine mutable *fields* of the perf-critical builders (`IntArrBuilder`,
  `ObjArrBuilder`, `PSVec` cursors) — it's the `while` *control flow* that's
  banned, in new code as well. (No scalafix rule enforces this: `DisableSyntax`
  has no `noWhile`, and a regex ban false-positives on the word "while" in
  prose — so it's a review convention.)

- **Shared imports go in a prelude, not in every file.** A test (or bench) package with imports
  that most of its files repeat gets a `TestPrelude.scala` (`BenchPrelude.scala`) of top-level
  `export`s; sub-packages see it through a chained package clause (`package dev.constructive.eo`
  then `package avro`). Names every module's specs share live once in `specKit`'s `SpecPrelude`;
  a module prelude adds only its own. `avro/src/test` is the model. Limits found there: a Java class whose
  statics are called needs a type alias plus an `object` re-exporting its statics (`Schema`,
  `GenericData`; a nested Java enum gets its own `object`, and its constants still compile to the
  enum constant in annotation arguments); packages can't be wildcard-exported; never export a
  higher-kinded carrier (`Direct`, `Affine`: the type-lambda alias hides its companion's givens)
  or `Optic.*` into `dev.constructive.eo` (it shadows the capability extensions, `s.get[A]`);
  `scala.compiletime.uninitialized` and old-style implicits (`cats.syntax.all.*`) can't go through
  an export; a language import becomes a scope's `scalacOptions` flag instead. Copy-paste
  detection (`cpdCheck`) bans `// CPD-OFF` suppression, so a repeated import block that a change
  touches fails the gate: move it into the prelude. Duplications where one occurrence is at most a
  restated signature plus one body line, one signature split over several lines with none of its
  body, one code line, or only overload-family skeleton (closing brackets, one-line named arguments,
  call openings, and signatures whose same-line body is empty or one of those) are exempt by rule in
  `project/Cpd.scala`; anything else spanning lines is gated.

- **Consume via capability, construct via optic.** Method parameters that
  *use* an optic take the weakest capability trait (`CanGet`, `CanGetOption`,
  `CanModify`, `CanFold`, … — top-level in `dev.constructive.eo`), never a
  concrete optic type; concrete types (`Lens`, `Prism`, `Getter`, …) are for
  construction and composition. Every capability ships `inline` subject-first
  extension methods parameterized by the target type (`s.get[A]`, `s.getOption[A]`,
  `b.reverseGet[T]`, `s.modify[A](f)`, `s.replace[A](a)`, `s.foldMap[A](f)`,
  `s.headOption[A]`, `s.length[A]`, `s.exists[A](p)`, `s.foci[A]`, `a.put[T](f)`,
  `s.modifyF[A](f)` (one effectful modify: `CanModifyF[S, A, C]` is contravariant in the
  effect gate `C`, inferred per carrier — `Functor` for a Lens, `Applicative` for a Prism /
  Traversal), `t.place[B](b)`, `t.transfer[B](f)`,
  `t.transform[B](f)`, and for fallible optics `s.write[E, A](f)` (`CanWrite`) and
  `s.read[E, A]` (`CanRead`: `Some(a)`, the `Rejection` saying why the focus cannot be read, or
  `None` for a lenient miss; the optic-side twin is `optic.read(s)`), plus `*P` polymorphic
  variants), so consuming signatures can
  take unnamed `using` evidence and act on `s` directly. Keep ONE optic given per
  `(S, A)` pair in scope — capabilities are keyed by their type params only, so two
  same-typed foci need newtypes or explicit `(using myLens)` passing. A read-then-write
  method demands one `CanModify`, not split `CanGet` + `CanModify` evidence
  (nothing ties two summons to the same optic).

- **Optic before gate typeclass in `using` clauses.** When a signature takes
  an `Optic[…, F]` together with a typeclass on `F`, both go in the SAME
  using clause with the optic first (left-to-right resolution pins `F`).
  Never write the gate as a context bound (`F[_, _]: Accessor`): SIP-64
  desugars it to a clause searched BEFORE the optic, with `F` still free —
  it fails with a misleading "given was not considered" error whenever the
  gate has more than one instance. `CapsMatrixSpec` pins this for the
  capability companions.

- **Source, then error, then target in type parameters.** A type-parameter list that carries an
  error type next to source / focus types puts the source (`S`, `T`) first, then the error `E`,
  then the focus (`A`, `B`, …), ZIO-style: `ConditionalOptional[S, E, A]`, `ConditionalPrism[S, E,
  A]`, `CanWrite[S, E, A]`, `s.write[E, A](f)`, `CanRead[S, E, A]`, `s.read[E, A]`,
  `ConditionalWriteLaws[S, E, A]`.

- **No exceptions as control flow.** A failure is a value: return
  `Either`/`Ior`/`Option`, a `Conditional` rejection for a refused write, or
  miss through the carrier. `throw` is legitimate
  in exactly three places — (1) converting a third-party throwing API into a
  structured failure at ONE boundary (`AvroCodec`, `AvroBinaryCursor`'s
  `*Uncaught` split — the catch *is* the design there), (2) a fail-fast
  argument check at optic-construction time, (3) an unreachable invariant
  guard. Never `throw` to signal an ordinary miss, and never catch a
  throwable just to decide control flow. The full inventory, verdict per
  site, and the write-side decision (#117: refusals are `Conditional` rejections) live in
  [`docs/research/2026-09-22-exception-audit.md`](./docs/research/2026-09-22-exception-audit.md)
  — read it before adding a `throw` or a `catch NonFatal` to `src/main`.

## Metals MCP (stdio)

`metals-mcp` (new in v1.6.7) is registered as a project-local MCP server in
[`.mcp.json`](./.mcp.json):

```json
{
  "mcpServers": {
    "metals": {
      "type": "stdio",
      "command": "metals-mcp",
      "args": ["--workspace", ".", "--transport", "stdio"]
    }
  }
}
```

When Claude Code (or any MCP client) starts in this repo, it spawns
`metals-mcp` over stdio and exposes these tools to the agent:

| Tool | Use for |
|------|---------|
| `compile-file`, `compile-module`, `compile-full` | Fast feedback on a change |
| `test` | Run a specific test class / method (`testClass` required) |
| `glob-search`, `typed-glob-search` | Find a symbol by name across workspace + deps |
| `inspect` | Dump full signature, members, docstrings of a symbol |
| plus `find-dep`, `list-modules`, `import-build`, `file-decode`, … | see `tools/list` |

On first use Metals runs `sbt bloopInstall`, creates `.bloop/` and `.metals/`
(both `.gitignored`), and indexes the project. Subsequent calls are cached.

If you prefer the HTTP transport instead, regenerate the config with:

```sh
metals-mcp --workspace . --client claude-code   # writes HTTP .mcp.json, starts server
```

Metals knows about the current project graph, so prefer `glob-search` /
`inspect` for symbols **inside this project** (optics, accessors, instances),
and use `cellar` (below) for symbols **published to Maven** when you want to
answer without spinning up a build.

## JVM API lookups: `cellar`

[`cellar`](https://github.com/VirtusLab/cellar) answers signature, package,
and source queries straight from the `.tasty`/classfile a dependency ships to
Maven. Use it as the first line of investigation for cats, discipline, or any
other library — it is more reliable than guessing at API shapes and faster
than booting metals for external deps.

Install: native binary from
<https://github.com/VirtusLab/cellar/releases/latest>, or
`nix profile install github:VirtusLab/cellar`.

### External queries (no build tool needed)

```sh
cellar get-external     org.typelevel:cats-core_3:2.12.0 cats.Monad
cellar list-external    org.typelevel:cats-core_3:2.12.0 cats.data
cellar search-external  org.typelevel:cats-core_3:2.12.0 Traverse
cellar get-source       org.typelevel:cats-core_3:2.12.0 cats.Monad
cellar deps             org.typelevel:cats-core_3:2.12.0
cellar meta             org.typelevel:cats-core_3:2.12.0
```

### Project-aware queries (uses sbt)

From the repo root, auto-detect `build.sbt` and resolve against the project's
classpath. The module is named `root` in `build.sbt`.

```sh
cellar get    --module root cats.Monad
cellar list   --module root cats.data
cellar search --module root Traverse
```

### Workflow

When uncertain about a symbol:
1. `search` / `search-external` — locate the right name
2. `list`   / `list-external`  — see neighbours in the package
3. `get`    / `get-external`   — read the signature
4. `get-source`                — only when implementation details matter

Prefer `metals`-mcp for intra-project symbols (it knows your sources and local
overrides), `cellar` for dependency symbols (no build required, works offline
against the coursier cache).
