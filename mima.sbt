import com.typesafe.tools.mima.core._

// MiMa setup — binary-compatibility checking, wired transitively
// through sbt-typelevel-ci-release.
//
// MiMa is ON from 1.0.0. There is no `tlMimaPreviousVersions` override
// here: sbt-typelevel's default computes the previous versions from git
// tags — every earlier non-prerelease `vX.Y.Z` tag that early-semver says
// the current version must stay binary-compatible with (same major, and
// major > 0). So 1.0.0 itself compares against nothing (every earlier tag
// is 0.x), and every later 1.x release is checked against 1.0.0 and each
// 1.x release after it. `mimaReportBinaryIssues` runs in CI.
//
// Exception: `eo-kyo` is EXPERIMENTAL and opts out
// (`kyoIntegration / tlMimaPreviousVersions := Set.empty` in build.sbt):
// it builds on kyo 1.0.0-RC7, a release candidate. Lift that override once
// kyo 1.0.0 final ships.
//
// When a 1.x change trips MiMa, the default answer is: don't make it on
// 1.x. Accompany a genuinely internal change with a justified
// ProblemFilter, e.g.
//
//   ThisBuild / mimaBinaryIssueFilters ++= Seq(
//     ProblemFilters.exclude[MissingClassProblem]("dev.constructive.eo.internal.Foo"),
//   )
//
// Only exclude symbols that are genuinely internal (`private` or
// `private[pkg]`); exclusions on the public API are binary-compat
// breakage and belong in a major version bump instead.
//
// History. MiMa was disabled across the 0.x line: every 0.x minor was a
// deliberate breaking release, kept here for reference, newest first.
//
//   2.0.0 (breaking vs 1.3): one effectful-modify capability.
//         (a) `CanModifyAP` / `CanModifyA` and their `modifyA` / `modifyAP`
//         subject-first extensions are removed; `CanModifyFP[S, T, A, B, -C[_[_]]]`
//         (alias `CanModifyF[S, A, C]`) replaces both, contravariant in the
//         effect gate `C` the carrier needs (Functor for a Lens, Applicative
//         for a Prism / Optional / Traversal).
//         (b) `ForgetfulTraverse[F, -C[_[_]]]` is contravariant in `C`; the
//         duplicate `tupleFTraverseApplicative` instance is removed (the
//         `Functor` instance now answers `Applicative` queries too).
//
//   1.0.0 (breaking vs 0.18; the changes listed for 0.19 before 1.0 was
//         chosen, which was never released, ship here):
//         (a) `Optional` becomes a sealed abstract class with an
//         existential intermediate (`type M`, `X = (T, M)`) so every write
//         tears its source once; `new Optional(...)` is gone (use
//         `Optional.apply`) and `getOrModify` / `reverseGet` are methods
//         instead of constructor vals (source-compatible for callers,
//         binary-breaking).
//         (b) the legacy MultiFocus Function1 Grate kernel is removed —
//         tuple / representable / representableAt factories, zip /
//         zipWith, the Direct bridge (`forgetful2multifocusFunction1`) and
//         the short-lived `RepresentativeIndex` witness. Indexed is the
//         fixed-index replacement; its composition addresses the full
//         product grid, not the old diagonal. Source- and binary-breaking
//         for callers of the removed APIs. Container MultiFocus and
//         Traversal APIs are retained.
//         (c) `Optic.all` returns `List[A]` (every focus) instead of
//         `List[F[X, A]]` (binary-breaking descriptor change).
//         (d) built with Scala 3.9.0: the TASTy is 28.9, so downstream
//         compilers older than 3.9 cannot read it.
//   0.17: (a) jsoniter's string-path constructors keep the failure in the type
//         — `JsoniterPrism.fromPath` / `JsoniterTraversal.fromPath` return
//         `Either[String, _]`, the throwing `fromPath` is gone, and
//         `JsoniterTraversal.apply(path)` with it (source- and binary-
//         breaking; build from a path via `fromPath` and handle the `Left`).
//         (b) avro's `AvroVulcan.codec[A]` (the `using`-form) returns
//         `Either[Exception, AvroCodec[A]]`; the old total form is
//         `codec(schema)` (source- and binary-breaking for direct callers;
//         the opt-in given is unchanged).
//   0.15: additive (kyo Record optics + kyo-schema bridge incl.
//         Structure.Value optics), but eo-kyo now REQUIRES JDK 25
//         (kyo 1.0.0-RC5+ ships Java-25-only bytecode).
//   0.13: `Affine` covariant in B; `Affine.Miss` drops its phantom B type
//         parameter (now `Miss[A] <: Affine[A, Nothing]`) and `widenB` is
//         deleted — retyping a miss is a plain upcast (source- and
//         binary-breaking for direct `Miss`/`widenB` users).
//   0.12: core Traversal constructors + Optional.readOnly/selectReadOnly
//         return types narrowed to the new concrete `Traversal` class /
//         `PickFold` (binary-breaking descriptor changes); `type
//         AffineFold` alias removed (source-breaking).
//   0.11: the same narrowing move for JsoniterPrism / JsoniterTraversal.
//   0.10: #77's ConfluentWire threadLocalStorage defaulted params are
//         binary-breaking.
//   0.6.0: kindlings 0.2.0 fully-qualifies derived Avro record names by
//         enclosing path (namespace) — a wire-format break vs 0.5.x.
//   Earlier: 0.2.0 JsonPrism → Affine `Optional` #31, 0.3.0 avro
//         field-naming #35, 0.4.0 additive #37/#38, 0.5.0 Confluent surface #41.

// Issue #156 (schema defaults on the JSON → record bridges) threads ONE `Boolean` through three
// GENUINELY INTERNAL members — `AvroJson.jsonToValue`, `AvroJsoniter.parseSlice` and the
// `AvroJsoniter.SchemaCodec` constructor — so their descriptors move. All three are single-module
// implementation details (`private[circe]` / `private[jsoniter]` / a `final private class`), named
// in no other module's package, so no caller outside `eo-avro` can hold a reference to
// either. The PUBLIC surface is untouched: `record`, `recordPrism`, `jsonToRecord`, the `.json` /
// `.avro` faces and every diagonal keep their descriptors, and the new entry points
// (`recordWithDefaults` / `withDefaults` / `jsonToRecordWithDefaults`) are additive. These
// exclusions are per this file's own rule — internal symbols only.
ThisBuild / mimaBinaryIssueFilters ++= Seq(
  ProblemFilters.exclude[DirectMissingMethodProblem](
    "dev.constructive.eo.avro.circe.AvroJson.jsonToValue"
  ),
  ProblemFilters.exclude[DirectMissingMethodProblem](
    "dev.constructive.eo.avro.jsoniter.AvroJsoniter.parseSlice"
  ),
  ProblemFilters.exclude[DirectMissingMethodProblem](
    "dev.constructive.eo.avro.jsoniter.AvroJsoniter#SchemaCodec.this"
  ),
)

// `absentAsNull` (`Option[A]`-shaped fields omitted from the body read as `null`) widens that same internal
// `Boolean` to the three-state `AbsentField` (`Refuse` / `Default` / `DefaultOrNull`), so the SAME
// three internal descriptors move again, this time against 1.1.0. Public surface: the
// `recordWithDefaults` / `withDefaults` / `jsonToRecordWithDefaults` one-argument forms keep their
// descriptors and the `absentAsNull` overloads are additive.
ThisBuild / mimaBinaryIssueFilters ++= Seq(
  ProblemFilters.exclude[IncompatibleMethTypeProblem](
    "dev.constructive.eo.avro.circe.AvroJson.jsonToValue"
  ),
  ProblemFilters.exclude[IncompatibleMethTypeProblem](
    "dev.constructive.eo.avro.jsoniter.AvroJsoniter.parseSlice"
  ),
  ProblemFilters.exclude[IncompatibleMethTypeProblem](
    "dev.constructive.eo.avro.jsoniter.AvroJsoniter#SchemaCodec.this"
  ),
)

// Deliberate exception, 2.1.0 (#216): the `…M` schemes gained a `Trampolined[M]` evidence
// parameter. Source-compatible (the low-priority default instance), binary-incompatible: a client
// compiled against 2.0.x must recompile. Both the object and its static-forwarder class lose the
// eight old descriptors.
ThisBuild / mimaBinaryIssueFilters ++= Seq(
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes.cataM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes.paraM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes.histoM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes.hyloM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes.elgotM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes.anaM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes.futuM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes.apoM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes$.cataM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes$.paraM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes$.histoM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes$.hyloM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes$.elgotM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes$.anaM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes$.futuM"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.schemes.Schemes$.apoM"),
)

// Deliberate exception, 2.2.0: every optic's `andThen` overloads are removed for the one in
// `Optic`, which takes a `Composition`. Source-compatible, unless a subclass overrides `andThen`; binary-incompatible: a
// client compiled against 2.0.x / 2.1.x must recompile. `Optional.fused` / `refusing` / `ofPrism`, which only
// code inlined from those releases calls, go with them, and so does the 2.0 constructor of the
// schemes engine's private `OnStack`. `ReadCompose.Out` is now bounded by
// `Optic`, which changes the erased result of `compose`.
ThisBuild / mimaBinaryIssueFilters ++= Seq(
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.*andThen*"),
  ProblemFilters.exclude[IncompatibleMethTypeProblem]("dev.constructive.eo.*andThen*"),
  ProblemFilters.exclude[DirectMissingMethodProblem]("dev.constructive.eo.optics.Optional*.fused"),
  ProblemFilters.exclude[DirectMissingMethodProblem](
    "dev.constructive.eo.optics.Optional*.refusing"
  ),
  ProblemFilters.exclude[DirectMissingMethodProblem](
    "dev.constructive.eo.optics.Optional*.ofPrism"
  ),
  ProblemFilters.exclude[MissingClassProblem]("dev.constructive.eo.optics.Optional$Fused"),
  ProblemFilters.exclude[DirectMissingMethodProblem](
    "dev.constructive.eo.schemes.Engine#OnStack.this"
  ),
  ProblemFilters.exclude[IncompatibleResultTypeProblem](
    "dev.constructive.eo.compose.ReadCompose*.compose"
  ),
  ProblemFilters.exclude[ReversedMissingMethodProblem](
    "dev.constructive.eo.compose.ReadCompose.compose"
  ),
)
