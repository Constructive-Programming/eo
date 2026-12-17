import sbtcrossproject.CrossProject

val scala3Version = "3.9.0"

// ---- Publishing metadata -------------------------------------------
//
// `sbt-typelevel-ci-release` derives the project version from git
// tags (`v0.1.0` → `0.1.0`, untagged commits → a snapshot). The
// fields below are ThisBuild-scoped so every published sub-module
// inherits them.

// 1.x is binary-compatible (MiMa-checked from 1.0.0; see mima.sbt, which
// also keeps the 0.x breaking-change history).
ThisBuild / tlBaseVersion := "2.1"
ThisBuild / organization := "dev.constructive"
ThisBuild / organizationName := "Constructive"
ThisBuild / startYear := Some(2025)
ThisBuild / licenses := Seq(License.Apache2)
ThisBuild / homepage := Some(url("https://github.com/Constructive-Programming/eo"))
ThisBuild / scmInfo := Some(
  ScmInfo(
    url("https://github.com/Constructive-Programming/eo"),
    "scm:git:https://github.com/Constructive-Programming/eo.git",
    Some("scm:git:git@github.com:Constructive-Programming/eo.git"),
  )
)
ThisBuild / developers := List(
  tlGitHubDev("kryptt", "Rodolfo Hansen")
)

// MiMa setup and history live in mima.sbt.

// The minimum Java runtime we support (`-java-output-version 17` on the
// scalac side, `javacOptions --release 17` on the javac side). JDK 25+
// no longer accepts `--release 8`, and our CI matrix tests 17 and 21 —
// so 17 is the honest floor for every module EXCEPT `kyo`, which
// overrides to 25 (kyo RC5+ is Java-25-only bytecode). Downstream
// consumers on older JDKs must use the pre-2.0 `0.1.x`-era artifacts
// compiled with a pre-25 toolchain.
ThisBuild / tlJdkRelease := Some(17)

// GitHub Actions matrix: JDK 25 FIRST — the head entry is the primary
// JVM for the publish / site / dependency-submission jobs, and it must
// be 25 because the kyo module (and the docs site that depends on it)
// only builds there (kyo RC5+ ships Java-25-only bytecode). The 17
// (LTS floor) and 21 (LTS) lanes still test every other module; the kyo
// module leaves the aggregate on those JVMs (see `kyoBuildActive`).
// Scala version comes from the scalaVersion ThisBuild setting
// below via `crossScalaVersions`.
ThisBuild / scalaVersion := scala3Version
ThisBuild / crossScalaVersions := Seq(scala3Version)
ThisBuild / githubWorkflowJavaVersions := Seq(
  JavaSpec.temurin("25"),
  JavaSpec.temurin("17"),
  JavaSpec.temurin("21"),
)
// No generated clean.yml: the per-push artifact-deletion job is redundant —
// quality.yml / bench workflows set explicit retention-days on their uploads.
ThisBuild / githubWorkflowIncludeClean := false
// Run `sbt test` + `sbt doc` + scalafmt check on every PR. MiMa
// is wired transitively through sbt-typelevel-ci-release. The
// scalafix check runs via `--check` so any rule drift fails CI
// without rewriting files; devs run `sbt scalafixAll` locally to
// auto-fix.
// Platform matrix (sbt-typelevel `tlCrossRootProject`): every build job runs ONE of `rootJVM` /
// `rootJS` / `rootNative`, JS and Native on the primary JDK only. The checks below that name
// JVM-only projects (demos, benchmarks, spark bench) run on the `rootJVM` leg alone.
val jvmLeg = Some("matrix.project == 'rootJVM'")

// Scala Native links with the system clang. No install step: the ubuntu-22.04 runner image ships
// clang (13–15) and libstdc++ (gcc 12), and Scala Native vendors its own libunwind — as in
// typelevel/cats' native lanes. An apt step only added a failure mode (Ubuntu mirror outages).

// Run `sbt test` + `sbt doc` + scalafmt check on every PR. MiMa
// is wired transitively through sbt-typelevel-ci-release. The
// scalafix check runs via `--check` so any rule drift fails CI
// without rewriting files; devs run `sbt scalafixAll` locally to
// auto-fix.
ThisBuild / githubWorkflowBuildPreamble ++= Seq(
  WorkflowStep.Sbt(
    List("scalafmtCheckAll", "scalafmtSbtCheck"),
    name = Some("Check formatting"),
  ),
  WorkflowStep.Sbt(
    List(
      "benchmarks/scalafmtCheck",
      "benchKit/scalafmtCheck",
      "demoUplcJvm/scalafmtCheckAll",
      "demoUplcJvmValidators/scalafmtCheckAll",
      "demoUplcJvmBench/scalafmtCheckAll",
      "demoGrpcFilter/scalafmtCheckAll",
      "demoGrpcFilterBench/scalafmtCheckAll",
      "sparkBench/scalafmtCheckAll",
    ),
    name = Some("Check formatting (JVM-only projects)"),
    cond = jvmLeg,
  ),
  WorkflowStep.Sbt(
    List("scalafixAll --check"),
    name = Some("Check scalafix"),
  ),
  WorkflowStep.Sbt(
    List(
      "benchKit/scalafixAll --check",
      "demoUplcJvm/scalafixAll --check",
      "demoUplcJvmValidators/scalafixAll --check",
      "demoUplcJvmBench/scalafixAll --check",
      "demoGrpcFilter/scalafixAll --check",
      "demoGrpcFilterBench/scalafixAll --check",
      "sparkBench/scalafixAll --check",
    ),
    name = Some("Check scalafix (JVM-only projects)"),
    cond = jvmLeg,
  ),
  // Copy-paste detection at 25 tokens, ratcheted on the change (project/Cpd.scala).
  WorkflowStep.Sbt(List("cpdCheck"), name = Some("Check duplication (CPD)")),
)

// The UPLC → JVM demo sits outside the root aggregate (Scalus drags in JNI
// crypto bindings, bouncycastle, borer, upickle, monocle), so `sbt test` and
// the pre-push hook stay lean; CI runs its differential suite as its own step.
ThisBuild / githubWorkflowBuild += WorkflowStep.Sbt(
  List("demoUplcJvm/test", "demoUplcJvmBench/Jmh/compile"),
  name = Some("Test UPLC → JVM demo (differential vs Scalus CEK)"),
  cond = jvmLeg,
)
ThisBuild / githubWorkflowBuild += WorkflowStep.Sbt(
  List("demoGrpcFilter/test", "demoGrpcFilterBench/Jmh/compile"),
  name = Some("Test gRPC filter demo (eo-jsoniter + fs2)"),
  cond = jvmLeg,
)
ThisBuild / githubWorkflowBuild += WorkflowStep.Sbt(
  List("sparkBench/Jmh/compile"),
  name = Some("Compile spark benchmarks"),
  cond = jvmLeg,
)

// -------------------------------------------------------------------
// Scalafix wiring. SemanticDB exports are required by the semantic
// rules (RemoveUnused, OrganizeImports). Rule set lives in
// `.scalafix.conf` at the repo root; typelevel-scalafix is brought in
// via `scalafixDependencies` so its cats-module rules
// (TypelevelMapSequence, TypelevelAs) are discoverable by name.
//
// `-Wunused:all` is the broadest unused-warning surface; it
// supersedes the narrower `-Wunused:implicits,explicits,imports,
// locals,params,privates` that sbt-typelevel-settings 0.8.5 ships,
// adding `unused pattern bindings` and `unused nowarn annotations`.
//
// `tlFatalWarnings := true` flips warnings-as-errors from CI-only
// (the plugin default) to always-on. Surgical `-Wconf` silences in
// `commonSettings` / `scala3LibrarySettings` continue to work — they
// whitelist specific known-noisy patterns rather than blanket-
// suppressing.
// -------------------------------------------------------------------
ThisBuild / semanticdbEnabled := true
ThisBuild / semanticdbVersion := scalafixSemanticdb.revision
ThisBuild / scalafixDependencies +=
  "org.typelevel" %% "typelevel-scalafix" % "0.6.0"
ThisBuild / scalacOptions += "-Wunused:all"
// Raise kindlings' per-derivation macro-expansion budget from its 5s default (which a loaded
// machine intermittently trips: `derived timed out after 5000ms`) to 30s. One namespace per
// kindlings module (circe / cats / avro derivation); read by kindlings 0.4.x's `DerivationTimeout`.
// Comma-separated so Scala's `-Xmacro-settings` MultiStringSetting splits them.
//
// THE UNIT SUFFIX IS LOAD-BEARING. `DerivationTimeout` parses the value with
//   ^\s*(\d+)\s*(ms|millis|milliseconds|s|seconds?|m|minutes?)\s*$
// and the call site is `settings.flatMap(parse).getOrElse(Default)`, so a BARE INTEGER does not
// match, falls through silently, and leaves the 5s default in force — no warning, no error. This
// build carried `timeout=30` (no unit) from the 0.3.0 pin onward and was therefore running on 5s
// the whole time. Re-check with the canary after any kindlings bump: set one namespace to `1ms`
// and confirm a derivation fails with `timed out after 1ms`; if it compiles, the key is dead
// again.
//
// NB this reaches REGULAR compilation only — mdoc's fence compiler ignores the
// -Xmacro-settings that arrive via mdoc.properties (verified: a 1ms canary never fires
// through that route). Fences get the budget through mdoc's OWN --scalac-options CLI
// argument instead (`mdocExtraArguments` on the docs project, same canary fires there),
// and the heaviest doc derivations are additionally hosted in site/src compiled samples.
ThisBuild / scalacOptions +=
  "-Xmacro-settings:circeDerivation.timeout=30s,catsDerivation.timeout=30s,avroDerivation.timeout=30s"
ThisBuild / tlFatalWarnings := true

// `unused-code-plugin` (xuwei-k) ships a Scalafix `SyntacticRule`
// (`WarnUnusedCode`) that finds unused PUBLIC classes/objects/methods.
// It complements stdlib `RemoveUnused`, which only catches
// private/local definitions. Run it with `sbt unusedCode` (the task
// scans every module's Compile sources, then applies the rule in a
// forked scalafix run); quality.yml runs it on every release tag as a
// non-gating report. We use the WARN variant — never the
// REMOVE / ERROR variant — because eo's public optic
// constructors are intentionally part of the published API even when
// no internal call site invokes them yet (downstream users are the
// consumers).
//
// `excludePath` patterns: tests / benchmarks / circe-test fixtures
// host top-level helpers that look unused across compilation but are
// referenced via reflection (specs2 discovery, JMH @Benchmark) or
// only inside their owning module's test runs (which the plugin's
// scan can't see).
ThisBuild / unusedCodeConfig ~= { c =>
  c.copy(
    excludePath = c.excludePath ++ Set(
      "glob:**/src/test/**",
      "glob:**/benchmarks/**",
    ),
    excludeMainMethod = false,
    dialect = unused_code.Dialect.Scala3,
  )
}

// -------------------------------------------------------------------
// Mutation testing (sbt-stryker4s). The plugin auto-derives the Scala
// dialect from `scalaVersion` (3.x → scalameta `Scala3`) and resolves
// each sub-project's base-dir / mutate globs from its own `Compile`
// sources, so `project <m>; stryker` mutates that module and runs its
// OWN `Test / test` — no per-module config files needed. We only pin
// the cross-cutting knobs here on ThisBuild (the plugin leaves these
// unset by default, so ThisBuild values are inherited by every module):
//
//   - reporters: console for the live log, html + json for the report
//     artifacts the release workflow uploads and gen-qa-report.py reads.
//   - thresholds/break = 0: stryker is a REPORT, never a CI gate. A low
//     mutation score must not fail the build (most of eo is
//     type-level; see site/docs/quality-assurance/mutation-testing.md for why).
//   - StringLiteral mutants excluded everywhere: in this codebase string
//     literals are error messages, vestigial-arm labels, and discipline
//     rule-set names — nothing a suite asserts on, so they survive as
//     pure noise (laws: 99 of 101 unfiltered survivors were name labels).
//     The trade-off (losing kills on semantically-meaningful strings) is
//     acceptable here because behaviour-bearing strings don't exist on
//     the main-source hot paths.
//
// Run with fatal warnings relaxed (`set ThisBuild/tlFatalWarnings :=
// false`) since instrumented/mutated sources can trip `-Wunused` under
// the always-on `-Werror` above. The `mutationAll` alias and the
// `quality.yml` release workflow both do this.
// -------------------------------------------------------------------
ThisBuild / strykerReporters := Seq("console", "html", "json")
ThisBuild / strykerThresholdsBreak := 0
ThisBuild / strykerExcludedMutations := Seq("StringLiteral")

// -------------------------------------------------------------------
// Bump hardcoded GitHub Action versions that sbt-typelevel 0.8.6
// pins to older releases:
//
//   - actions/upload-artifact           v5 → v7
//   - actions/download-artifact         v6 → v8
//   - scalacenter/sbt-dependency-submission  v2 → v3
//
// Dependabot repeatedly tries to update these by hand-editing
// ci.yml, which conflicts with sbt-typelevel's `githubWorkflowCheck`
// gate. Rewriting the generated steps here keeps the emitted ci.yml
// and Dependabot's expectations aligned.
//
// Remove this block (and re-run `sbt githubWorkflowGenerate`) when
// sbt-typelevel ships a release that already pins these newer
// versions upstream — see
// https://github.com/typelevel/sbt-typelevel/releases. The hardcoded
// references today live in:
//   - GenerativePlugin.scala (upload @ v5, download @ v6)
//   - WorkflowStep.scala     (sbt-dependency-submission @ v2)
// -------------------------------------------------------------------

def bumpActionVersion(
    owner: String,
    repo: String,
    newRef: String,
): WorkflowStep => WorkflowStep = {
  case s: WorkflowStep.Use =>
    s.ref match {
      case UseRef.Public(o, r, _) if o == owner && r == repo =>
        s.withRef(UseRef.Public(owner, repo, newRef))
      case _ => s
    }
  case other => other
}

ThisBuild / githubWorkflowGeneratedUploadSteps ~= { steps =>
  steps.map(bumpActionVersion("actions", "upload-artifact", "v7"))
}

ThisBuild / githubWorkflowGeneratedDownloadSteps ~= { steps =>
  steps.map(bumpActionVersion("actions", "download-artifact", "v8"))
}

// sbt-typelevel 0.8.x still generates `actions/checkout@v6`; we run @v7
// (Dependabot's bump). `githubWorkflowCheck` enforces ci.yml == the
// generated output, so pin newer refs at the source — in the shared job
// setup — rather than hand-editing the YAML (which the check would
// reject). Same story for `actions/setup-java`: the plugin pins @v5,
// we run @v6. Drop these once the plugin ships a release that
// generates the newer versions upstream — see
// https://github.com/typelevel/sbt-typelevel/releases.
ThisBuild / githubWorkflowJobSetup ~= { steps =>
  val bumped = steps
    .map(bumpActionVersion("actions", "checkout", "v7"))
    .map(bumpActionVersion("actions", "setup-java", "v6"))

  // Explicit coursier/ivy/boot caching instead of setup-java's `cache: sbt`:
  // that preset only SAVES on a primary-key miss, so anything the jobs fetch
  // after a key was minted (scalafix-cli when a check step lands, Steward
  // bumps, ...) is re-downloaded from Central on every later run — and one
  // flaky fetch fails the job (PR #116: `scalafix-cli_3.8.4:0.14.7` flaked
  // twice while main's identical step stayed green). restore-keys keep the
  // chain warm across key changes, and actions/cache saves on every
  // non-exact-key run, so the cache refreshes instead of fossilising.
  bumped.flatMap {
    case s: WorkflowStep.Use if s.id.exists(_.startsWith("setup-java-")) =>
      val javaId = s.id.get.stripPrefix("setup-java-")
      val cacheStep = WorkflowStep.Use(
        UseRef.Public("actions", "cache", "v6"),
        params = Map(
          "path" -> Seq(
            "~/.cache/coursier",
            "~/.ivy2/cache",
            "~/.sbt",
          ).mkString("\n"),
          "key" -> "${{ runner.os }}-sbt-${{ hashFiles('**/*.sbt', 'project/build.properties', 'project/**/*.scala') }}",
          "restore-keys" -> "${{ runner.os }}-sbt-",
        ),
        id = Some(s"coursier-cache-$javaId"),
        name = Some("Cache coursier + ivy + sbt boot"),
        cond = s.cond,
      )
      Seq(s.withParams(s.params - "cache"), cacheStep)
    case s: WorkflowStep.Sbt if s.cond.exists(_.contains("outputs.cache-hit == 'false'")) =>
      val rewired = s
        .cond
        .get
        .replace("setup-java-", "coursier-cache-")
        .replace("outputs.cache-hit == 'false'", "outputs.cache-hit != 'true'")
      Seq(s.withCond(Some(rewired)))
    case other => Seq(other)
  }
}

ThisBuild / githubWorkflowAddedJobs ~= { jobs =>
  jobs.map { job =>
    if (job.id == "dependency-submission")
      job.withSteps(
        job
          .steps
          .map(
            bumpActionVersion("scalacenter", "sbt-dependency-submission", "v3")
          )
      )
    // sbt-typelevel 0.8.x pins the steward-validate job to temurin@11,
    // but scala-steward releases are now compiled for JDK 17 — the
    // coursier-resolved launcher dies with UnsupportedClassVersionError
    // on 11. Bump the matrix AND the literal setup step (whose `if:` is
    // hardcoded to temurin@11 and would otherwise never fire, leaving
    // the runner-default JDK 11). Drop when the plugin bumps upstream.
    else if (job.id == "validate-steward")
      job
        .withJavas(List(JavaSpec.temurin("17")))
        .withSteps(job.steps.map {
          case s: WorkflowStep.Use if s.id.exists(_.startsWith("setup-java")) =>
            s.withRef(UseRef.Public("actions", "setup-java", "v6"))
              .withParams(s.params.updated("java-version", "17"))
              .withId(Some("setup-java-temurin-17"))
              .withName(Some("Setup Java (temurin@17)"))
              .withCond(Some("matrix.java == 'temurin@17'"))
          // Dependabot bumps (checkout v6→v7, coursier/setup-action v1→v3)
          // that the plugin doesn't generate yet — same rationale as the
          // githubWorkflowJobSetup checkout bump above.
          case s =>
            bumpActionVersion("actions", "checkout", "v7")
              .andThen(bumpActionVersion("coursier", "setup-action", "v3"))(s)
        })
    else job
  }
}

// -------------------------------------------------------------------
// Drop the legacy `SONATYPE_CREDENTIAL_HOST` env var that
// sbt-typelevel-sonatype-ci-release 0.8.5 still emits on the
// `Publish` step (see TypelevelSonatypeCiReleasePlugin.scala:66).
// The host is no longer parameterised: TypelevelSonatypePlugin pins
// `publishTo` to https://central.sonatype.com/... unconditionally.
// Carrying the env var means we'd also need a matching repo secret
// for it, which is a constant masquerading as a secret. Remove this
// override when sbt-typelevel ships a release that drops the env var
// upstream.
// -------------------------------------------------------------------
ThisBuild / githubWorkflowPublish := Seq(
  WorkflowStep.Sbt(
    List("tlCiRelease"),
    name = Some("Publish"),
    env = Map(
      "SONATYPE_USERNAME" -> "${{ secrets.SONATYPE_USERNAME }}",
      "SONATYPE_PASSWORD" -> "${{ secrets.SONATYPE_PASSWORD }}",
    ),
  )
)

val Typelevel = "org.typelevel"
val ScalaCheckOrg = "org.scalacheck"
val Optics = "dev.optics"
val Kubuszok = "com.kubuszok"
val Circe = "io.circe"
val ApacheAvro = "org.apache.avro"
val Plokhotnyuk = "com.github.plokhotnyuk.jsoniter-scala"
val Ziverge = "dev.zio"
val GetKyo = "io.getkyo"

lazy val cats = Def.setting(Typelevel %%% "cats-core" % "2.13.0")
// cats-laws — discipline rule sets for the cats typeclasses themselves. Test-only, in `tests` and
// `zioIntegration`, wherever eo hand-writes a cats instance: `tests` law-checks core's
// `Traverse[PSVec]` (the instance every `Traversal.each(...).modifyA` runs through), the zio module
// its `Traverse[Chunk]` / `Traverse[NonEmptyChunk]` adapters (zio ships no cats instances), where
// `TraverseTraversal` reassembles foci through `Functor.map` while collecting them in fold order —
// so map/traverse coherence is load-bearing for write correctness, not just hygiene. Law-check the
// instances rather than eyeball them.
lazy val catsLaws = Def.setting(Typelevel %%% "cats-laws" % "2.13.0")
lazy val disciplineCore = Def.setting(Typelevel %%% "discipline-core" % "1.7.0")
// specs2 publishes for JVM and Scala.js ONLY (no Scala Native artifact), so `discipline-specs2` is the
// JVM + JS test stack (Scala Native runs munit + testkit sources only; see `platformSources`).
lazy val discipline = Def.setting(Typelevel %%% "discipline-specs2" % "2.0.0")
// munit / munit-scalacheck pinned ABOVE discipline-munit 2.0.0's own 1.0.0: that munit-scalacheck
// fails Scala Native's interop phase against munit >= 1.1 ("wrong number of arguments ... expected 3").
lazy val munit = Def.setting("org.scalameta" %%% "munit" % "1.3.6")
lazy val munitScalacheck = Def.setting("org.scalameta" %%% "munit-scalacheck" % "1.3.1")
lazy val disciplineMunit = Def.setting(Typelevel %%% "discipline-munit" % "2.0.0")
lazy val scalacheck = Def.setting(ScalaCheckOrg %%% "scalacheck" % "1.20.0")
lazy val monocle = Optics %% "monocle-core" % "3.3.0"
// droste — the recursion-scheme baseline for the schemes benchmarks (pattern
// functor + Fix encoding). Benchmark-only; never a published dependency.
lazy val drosteCore = "io.higherkindness" %% "droste-core" % "0.10.0"
// kindlings 0.4.x (all three) ship a configurable macro-expansion timeout
// (`DerivationTimeout`, default 5s) and pull hearth + kindlings-derivation-commons
// (0.4.1 → hearth 0.4.6).
// We raise it to 30s via `-Xmacro-settings:{circe,cats,avro}Derivation.timeout=30s`
// (see the `ThisBuild / scalacOptions` above) so a loaded CI runner stops tripping the
// default budget (the recurring `deriveAsObject timed out` flake). The `s` is not
// decoration: until this bump the build spelled the value `=30`, which kindlings'
// DurationPattern rejects, so the budget silently stayed at the 5s default — the flake was
// never actually mitigated. See the scalacOptions comment for the regex and the canary.
// The setting keys and namespaces are unchanged at 0.4.1 (`DerivationTimeout`'s duration
// regex and the `circeDerivation` namespace were re-checked against the 0.4.1 classfiles);
// 0.3.1 added an OPT-IN `<ns>.policy.enabled` key under the same
// namespace whose default (`always-allowed`) is exactly the 0.3.0 behaviour, so we set none.
// NB kindlings fully-qualifies derived Avro record names (namespace = enclosing path) —
// established in 0.2.0, unchanged in 0.3.x (re-verified against 0.3.2: derived schema text
// for a NamedTuple focus is byte-identical to 0.3.0 on the <= 22 path).
//
// hearth 0.4.2 is what breaks the 23-element tuple ceiling for `.fields(...)`:
// `SyntheticNamedTupleConstructor.unsafeApply` gained an arity dispatch (hearth #313/#314,
// landed in 0.4.1) — `case 0 => EmptyTuple`, `case n if n < 23 => new TupleN(...)`,
// `case _ => Tuple.fromArray(Array[Object](...))`. 0.4.0 unconditionally called the
// underlying tuple type's primary constructor, which for the `*:` cons chain a >22-ary
// NamedTuple must be spelled as takes ZERO value params ("expected: 0, found: 23").
// The `n < 23` boundary is why `MacroSelectors.tupleTypeOf` must KEEP spelling TupleN at
// arity <= 22 and a cons chain only above it: a cons chain still fails below 23 on 0.4.x.
lazy val hearth = Def.setting(Kubuszok %%% "hearth" % "0.4.6")
lazy val kindlingsCats = Def.setting(Kubuszok %%% "kindlings-cats-derivation" % "0.4.1")
lazy val kindlingsCirce = Def.setting(Kubuszok %%% "kindlings-circe-derivation" % "0.4.1")
lazy val kindlingsAvro = Kubuszok %% "kindlings-avro-derivation" % "0.4.1"
lazy val circe = Def.setting(Circe %%% "circe-core" % "0.14.17")
// vulcan pins apache-avro 1.11.x transitively; our explicit avro 1.12.2 pin
// below wins on the compile classpath, and as an Optional dep vulcan forces
// nothing downstream anyway.
lazy val vulcan = "com.github.fd4s" %% "vulcan" % "1.14.1"
lazy val circeParser = Def.setting(Circe %%% "circe-parser" % "0.14.17")
// Pin apache-avro 1.12.2 explicitly even though kindlings-avro-derivation
// brings it transitively — keeps the reachable runtime jar visible in
// dependency reports. eo-avro touches `IndexedRecord` /
// `GenericData` / `Schema` directly on the hot path.
// The version tracks what kindlings-avro-derivation 0.3.2 depends on (1.12.2;
// 0.3.0 depended on 1.12.1). Keeping the old 1.12.1 here would have turned a
// visibility pin into a silent DOWNGRADE of the transitive, so it moves with it.
lazy val avro = ApacheAvro % "avro" % "1.12.2"
// NO jackson / commons-lang3 `dependencyOverrides` any more — deliberately. Both used to be
// forced here (jackson-core/-databind at 2.21.5, commons-lang3 at 3.18.0 before the avro 1.12.2
// bump) as a guard against `apache-avro`'s transitives drifting onto a CVE-affected release.
// Three facts retired that guard:
//
//  1. It never protected a consumer. sbt's `dependencyOverrides` is BUILD-LOCAL: it does not
//     emit `<dependencyManagement>`, and the published POMs carry none (verified on all four of
//     eo, -avro, -circe, -generics). Anyone depending on `eo-avro` resolved jackson
//     through avro's own parent BOM, so before this bump they got jackson-databind 2.20.0 — five
//     OSV advisories, two HIGH — while eo's own CI compiled against the overridden 2.21.5 and
//     `dependency-submission` reported that safe version. The override made the exposure
//     INVISIBLE rather than absent.
//  2. The jackson half is now a pure no-op that could only bite later. avro 1.12.2's parent POM
//     raises `jackson-bom` 2.20.0 -> 2.22.1, so core/databind resolve at 2.22.1 with or without
//     the override (measured: `avroIntegration/Compile/dependencyClasspath` is jar-for-jar
//     identical either way). Meanwhile the trio is BOM-managed and only two thirds of it was
//     ever overridden — jackson-bom 2.22.1 pairs core/databind 2.22.1 with annotations 2.22
//     (annotations dropped its patch component at 2.20) and `jackson-annotations` was never in
//     the list — so the next jackson-bom lift inside avro-parent would have moved annotations
//     alone while core/databind stayed frozen, splitting the BOM across two minors. That is the
//     precise hazard the override existed to avoid.
//  3. The commons-lang3 half was masking, not fixing. Dropping it moves this build 3.20.0 ->
//     3.18.0, and 3.18.0 is what a consumer of `eo-avro` resolves: commons-lang3 arrives
//     via `avro -> commons-compress 1.28.0`, whose POM declares 3.18.0 outright, and
//     avro-parent's `commons-lang3.version` 3.20.0 property manages only avro's OWN direct
//     dependencies — it never reaches a consumer's resolution. 3.18.0 is the first release
//     patched against CVE-2025-48924 and carries zero OSV advisories, so the override bought
//     freshness for CI alone while consumers stayed on 3.18.0 unwatched.
//
// So the build now resolves jackson and commons-lang3 exactly as a downstream consumer does.
// That is the point: `dependency-submission` in ci.yml submits the build's resolved graph, so
// Dependabot now sees the graph consumers actually get instead of a locally-sweetened one, and
// an advisory against avro's transitives shows up here as a real alert instead of being silently
// overridden away. eo never enables polymorphic/default typing, so the jackson PTV bypasses were
// never reachable in eo's own code either way. If avro ever drags one of these onto a vulnerable
// release, bump `avro` — or ask upstream — rather than reintroducing a partial, non-propagating
// override that hides the problem from the very tooling meant to catch it.
// jsoniter-scala — high-perf JSON codec (~5–10× circe on hot paths).
// Used by `eo-jsoniter` to back byte-cursor JSON optics that decode
// directly from `Array[Byte]` without allocating a runtime AST. The
// `-macros` artifact ships `JsonCodecMaker` so callers can derive a
// `JsonValueCodec[A]` per focus type at compile time.
// zio — runtime + ZEnvironment/ZLayer/Ref, the DI surface `eo-zio`
// integrates with. Compile-scope there: the module's whole API names
// ZIO types.
lazy val zioCore = Def.setting(Ziverge %%% "zio" % "2.1.27")
// zio-schema / zio-json / zio-prelude — Optional in `eo-zio`: only
// the `eo.zio.schema` / `eo.zio.json` / `eo.zio.prelude` sub-packages name
// their types, callers who want a seam add its artifact themselves (the
// avro/circe/kyo-schema pattern). They pin zio 2.1.23–2.1.26 transitively;
// the module's direct 2.1.27 wins within the 2.1.x line.
// Derivation + the json codec artifact are test-only fuel (DeriveSchema
// fixtures, a concrete BinaryCodec for the byte-face prisms).
val ZioSchemaVersion = "1.9.2"
lazy val zioSchema = Def.setting(Ziverge %%% "zio-schema" % ZioSchemaVersion)
lazy val zioSchemaDerivation = Def.setting(Ziverge %%% "zio-schema-derivation" % ZioSchemaVersion)
lazy val zioSchemaJson = Def.setting(Ziverge %%% "zio-schema-json" % ZioSchemaVersion)
lazy val zioJson = Def.setting(Ziverge %%% "zio-json" % "1.1.3")
lazy val zioPrelude = Def.setting(Ziverge %%% "zio-prelude" % "1.0.0-RC49")
// kyo-prelude — Kyo's dependency-light pure layer: Env / Var / Layer /
// TypeMap all live here (kyo-data + kyo-kernel come transitively; no
// kyo-core IO runtime). `eo-kyo` deliberately depends on nothing
// above it, matching Kyo's own module-granularity doctrine.
// NB kyo 1.0.0-RC5+ ships Java 25 bytecode (class file 69) wholesale, so
// kyo's macro classes can only LOAD in a JDK 25+ compiler JVM. The kyo
// module therefore builds on a 25 toolchain (`tlJdkRelease := 25` there)
// and drops out of the root aggregate on older JVMs — see `kyoBuildActive`.
val KyoVersion = "1.0.0-RC7"
lazy val kyoPrelude = Def.setting(GetKyo %%% "kyo-prelude" % KyoVersion)
// kyo-schema — schema-driven codecs/foci (kyo-data only; no kyo-core).
// Optional in `eo-kyo`: only the `eo.kyo.schema` sub-package names
// its types, callers who want it add it themselves (avro/circe pattern).
// The json codec artifact is test-only fuel for the byte-face prisms.
lazy val kyoSchema = Def.setting(GetKyo %%% "kyo-schema" % KyoVersion)
lazy val kyoSchemaJson = Def.setting(GetKyo %%% "kyo-schema-json" % KyoVersion)

// kyo requires a Java 25 runtime (see the KyoVersion note): on older JVMs
// the kyo module leaves the aggregate entirely — `sbt test` / `compile` /
// scalafmt sweeps skip it, and the 17/21 CI lanes cover everything else.
// The primary CI lane (and publish / site jobs) run JDK 25 with the whole
// build; other modules keep emitting -release 17 bytecode regardless.
val kyoBuildActive: Boolean =
  sys
    .props
    .get("java.specification.version")
    .exists(v => scala.util.Try(v.toInt).getOrElse(0) >= 25)

// chimney 2.x is built on hearth (like eo-generics) and published for Scala 3.9.0.
lazy val chimneyCore = Def.setting("io.scalaland" %%% "chimney" % "2.1.1")

// Apache Spark 4.x publishes ONLY `_2.13` artifacts (no Scala 3 build), so
// every Spark dependency is consumed through `CrossVersion.for3Use2_13`.
// `eo-spark` compiles against the shared `spark-sql-api` alone — the
// Column / functions / Dataset / Encoder / AgnosticEncoders surface common
// to Spark Classic and Spark Connect — and leaves it `Provided`: clusters
// and Connect clients supply their own Spark. The specs run on the Connect
// client (Test-only) against a server JVM — see `sparkIntegration`.
val ApacheSpark = "org.apache.spark"
val SparkVersion = "4.3.0"

lazy val sparkSqlApi =
  (ApacheSpark %% "spark-sql-api" % SparkVersion).cross(CrossVersion.for3Use2_13)

lazy val sparkConnectClient =
  (ApacheSpark %% "spark-connect-client-jvm" % SparkVersion).cross(CrossVersion.for3Use2_13)

lazy val jsoniterCore = Def.setting(Plokhotnyuk %%% "jsoniter-scala-core" % "2.43.0")
lazy val jsoniterMacros = Def.setting(Plokhotnyuk %%% "jsoniter-scala-macros" % "2.43.0")

// Iron refined types. A runtime-checked refinement `A :| C` is a lawful Prism `A ⇀ A :| C`, so
// the integration module ships constructors only — no carrier, no givens.
lazy val iron = Def.setting("io.github.iltotore" %%% "iron" % "3.4.1")

lazy val commonSettings = Seq(
  // Main code is checked against `.scalafix-main.conf` (the shared rules + main-only bans such as
  // `.modify(identity)`); Test scopes stay on `.scalafix.conf`. `laws` / `schemesLaws` opt back out:
  // their `src/main` is law code, where `modify(identity)` is the identity law.
  Compile / scalafixConfig := Some((ThisBuild / baseDirectory).value / ".scalafix-main.conf"),
  // Explicit, not inherited: `Test` extends `Compile`, so leaving it unset would hand specs the
  // main-only bans.
  Test / scalafixConfig := Some((ThisBuild / baseDirectory).value / ".scalafix.conf"),
  // `version` is NOT set here — sbt-typelevel-ci-release derives it
  // from the current git tag (`tlBaseVersion` above gives the
  // untagged snapshot prefix).
  scalaVersion := scala3Version,
  // `-groups` renders @group tags as Scaladoc sections. Applied on
  // every published module so any `@group Constructors` /
  // `@group Operations` / `@group Instances` bucket on an optic
  // companion shows up as a collapsible section in the API docs.
  Compile / doc / scalacOptions ++= Seq("-groups"),
  // Silence unchecked-type-test warnings that bubble up from Hearth's
  // kindlings-cats-derivation macro expansions. The generated match
  // patterns reference our abstract enum cases ("the type test for
  // Problem.X cannot be checked at runtime"); we don't own that
  // library's code and the warning is a Hearth-side concern rather
  // than an eo bug.
  Test / scalacOptions += "-Wconf:src=.*/cats-derivation/.*:silent",
  // NB no jackson / commons-lang3 `dependencyOverrides` here — see the comment above the `avro`
  // dependency for why the build now resolves avro's transitives exactly as consumers do.
)

// Library-appropriate scalac options layered on top of the baseline set
// that sbt-typelevel-settings contributes automatically (`-deprecation
// -feature -unchecked -Wunused:implicits,explicits,imports,locals,params,privates
// -Wvalue-discard -Xkind-projector:underscores`, plus `-Werror` in CI
// via `tlFatalWarnings`). Applied to published modules.
//
// `-opt` was ported from Scala 2 to Scala 3.8.3 in January 2026 and is
// safe on published artifacts: it only rewrites bytecode within a
// method (box elim, null-check folding, dead-code elim, copy
// propagation) and touches neither TASTy nor call boundaries, so
// downstream binary-compat checks see nothing. `-opt-inline` DOES cross
// method/class boundaries, so it is scoped to this library's own
// packages, `dev.constructive.eo.**`: nothing from cats / the JDK / the
// Scala library is baked into our jars (a future cats release can't be
// invalidated by stale inline copies), while one eo module may inline
// another's code, as all of them are released together.
//
// `-Yretain-trees` keeps full ASTs in published TASTy so downstream
// callers' `inline def` expansions can see through our bodies.
// `-Wsafe-init` catches `val` init-order bugs in companion objects,
// zero runtime cost.
//
// Deferred: `-language:strictEquality` (SIP-67). Enabling it requires
// threading `CanEqual` witnesses through every `equals(that: Any)`
// that currently compares match-type-valued fields (Affine's Fst/Snd,
// PSVec's leaf-structural equality, ...). Tracked for a later pass
// once we decide how CanEqual should flow through the existential
// optic hierarchy.
// JVM-backend-only flags. `-opt` / `-opt-inline` drive scalac's BYTECODE optimizer (GenBCode),
// which the Scala.js and Scala Native backends never run, so cross modules apply these through
// `.jvmSettings(scala3OptSettings *)` and nothing else.
lazy val scala3OptSettings = Seq(
  scalacOptions ++= Seq(
    "-opt", // method-local JVM bytecode optimizer
    "-opt-inline:dev.constructive.eo.**", // inline across methods, from eo's own code only
  )
)

// Platform-neutral half of the library flags (every cross module, on every platform).
lazy val scala3CrossSettings = Seq(
  scalacOptions ++= Seq(
    "-Yretain-trees", // downstream `inline def` / macros see our bodies
    "-Wsafe-init", // catch `val` init-order bugs in companion objects
    "-Yexplicit-nulls", // non-nullable reference types by default
    // `-Yexplicit-nulls` + `-Xcheck-macros` + Hearth's `lens[S](_.field)`
    // expansion trip a Scala 3 compiler bug at quote expansion time
    // ("Missing symbol position ... method productIterator / productPrefix").
    // The emitted code still works and the tests pass; we silence the
    // internal compiler-bug note until Hearth / Scala 3 patch the
    // interaction.
    "-Wconf:msg=Missing symbol position:silent",
  )
)

// JVM-only modules (avro, zio, chimney, spark, kyo, ...) take the whole set.
lazy val scala3LibrarySettings = scala3OptSettings ++ scala3CrossSettings

// Macro-bearing modules additionally enable `-Xcheck-macros` so
// malformed quotes surface at macro-compile time rather than as NPEs
// in downstream builds.
lazy val scala3MacroSettings = scala3LibrarySettings ++ Seq(
  scalacOptions += "-Xcheck-macros"
)

lazy val scala3CrossMacroSettings = scala3CrossSettings ++ Seq(
  scalacOptions += "-Xcheck-macros"
)

// ---- Platforms ---------------------------------------------------------
//
// Cross modules use `CrossType.Pure`: the existing `<module>/src/...` tree is the SHARED source
// (no file moves), the platform projects live in `<module>/.jvm`, `.js`, `.native` (target dirs
// only). Platform-specific code, if any ever appears, goes in `<module>/.jvm/src/...` etc. and is
// picked up by `platformSources` below.
//
// Test sources are split by FRAMEWORK, not copied per platform. specs2 (+ discipline-specs2) has NO
// Scala Native artifact, so:
//   - `src/test/scala`    specs2 specs — JVM + Scala.js only;
//   - `src/munit/scala`   munit suites — every platform (the only tests Native runs);
//   - `src/testkit/scala` framework-free fixtures and law rule-set builders (scalacheck /
//                         discipline-core only) that BOTH kinds of suite consume, so nothing is
//                         written twice. A spec that has to run on Native is moved to munit or
//                         has its fixtures lifted into the testkit; never duplicated.
// `Test / unmanagedSourceDirectories` on Native is exactly testkit + munit.
def moduleDir(base: File): File = base.getParentFile

lazy val platformSources = Seq(
  Compile / unmanagedSourceDirectories += baseDirectory.value / "src" / "main" / "scala",
  Test / unmanagedSourceDirectories += baseDirectory.value / "src" / "test" / "scala",
  Test / unmanagedSourceDirectories ++= Seq(
    moduleDir(baseDirectory.value) / "src" / "testkit" / "scala",
    moduleDir(baseDirectory.value) / "src" / "munit" / "scala",
  ),
)

lazy val munitStack = Seq(
  libraryDependencies ++= Seq(
    munit.value % Test,
    munitScalacheck.value % Test,
    disciplineMunit.value % Test,
  )
)

lazy val nativeMunit = Seq(
  Test / unmanagedSourceDirectories := Seq(
    moduleDir(baseDirectory.value) / "src" / "testkit" / "scala",
    moduleDir(baseDirectory.value) / "src" / "munit" / "scala",
  )
)

// JS / Native first shipped in 1.3.0: from the next release on, MiMa checks them against it.
lazy val newPlatform = Seq(tlVersionIntroduced := Map("3" -> "1.3.0"))

// Shared wiring of every cross module: common + platform-neutral scalac flags everywhere, the
// bytecode optimizer on the JVM only, Native on munit (see `nativeMunit`).
def eoCrossBase(p: CrossProject): CrossProject =
  p.settings(commonSettings *)
    .jvmSettings(platformSources *)
    .jsSettings(platformSources *)
    .nativeSettings(platformSources *)
    .jsSettings(newPlatform *)
    .nativeSettings(newPlatform *)
    .nativeSettings(nativeMunit *)
    .settings(munitStack *)
    // specs2 stack: JVM + Scala.js (Native has only the munit + testkit sources, above).
    .jvmSettings(libraryDependencies += discipline.value % Test)
    .jsSettings(libraryDependencies += discipline.value % Test)

// Published library modules: the base plus the library scalac flags (optimizer on the JVM only).
def eoCross(p: CrossProject): CrossProject =
  eoCrossBase(p).settings(scala3CrossSettings *).jvmSettings(scala3OptSettings *)

def eoCrossMacro(p: CrossProject): CrossProject =
  eoCross(p).settings(scalacOptions += "-Xcheck-macros")

lazy val root = tlCrossRootProject
  .settings(Cpd.settings)
  .aggregate(
    (Seq[CompositeProject](
      core,
      laws,
      tests,
      sampleKit,
      specKit,
      generics,
      edit,
      circeIntegration,
      avroIntegration,
      jsoniterIntegration,
      ironIntegration,
      zioIntegration,
      chimneyIntegration,
      sparkIntegration,
      schemes,
      schemesLaws,
    ) ++ (if (kyoBuildActive) Seq[CompositeProject](kyoIntegration) else Seq.empty)) *
  )
  .settings(commonSettings *)
  .settings(
    name := "eo-root",
    publish / skip := true,
    // Never published, so there is no 1.0.0 artifact for MiMa to compare against.
    mimaPreviousArtifacts := Set.empty,
  )

lazy val core = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("core"))
)
  .settings(
    name := "eo",
    libraryDependencies += cats.value,
    // Core runs its own in-module smoke specs (currently just FoldSpec) on the specs2 stack
    // eoCross adds; the richer suites all live in eo-tests.
  )

lazy val laws = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("laws"))
    .dependsOn(core)
)
  .settings(
    name := "eo-laws",
    Compile / scalafixConfig := Some((ThisBuild / baseDirectory).value / ".scalafix.conf"),
    libraryDependencies += cats.value,
    libraryDependencies += disciplineCore.value,
    libraryDependencies += scalacheck.value,
  )

// Shared sample ADTs (`Expr`, `Bin`) for the specs, benchmarks and docs, so none of them keeps its
// own copy. Unpublished.
lazy val sampleKit = eoCrossBase(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("sample-kit"))
    .dependsOn(core)
)
  .settings(
    name := "eo-sample-kit",
    publish / skip := true,
    mimaPreviousArtifacts := Set.empty,
  )

// The specs2 / ScalaCheck / discipline names every module's specs share (`SpecPrelude`), so no
// module's prelude repeats them. JVM + Scala.js only, like specs2. Unpublished.
lazy val specKit = crossProject(JVMPlatform, JSPlatform)
  .crossType(CrossType.Pure)
  .in(file("spec-kit"))
  .settings(commonSettings *)
  .settings(
    name := "eo-spec-kit",
    publish / skip := true,
    mimaPreviousArtifacts := Set.empty,
    libraryDependencies += discipline.value,
    libraryDependencies += scalacheck.value,
  )

lazy val tests = eoCrossBase(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("tests"))
    .dependsOn(core, laws, generics % Test, sampleKit % Test)
    .jvmConfigure(_.dependsOn(specKit.jvm % Test))
    .jsConfigure(_.dependsOn(specKit.js % Test))
)
  .settings(
    name := "eo-tests",
    publish / skip := true,
    // The specs lean on implicit conversions; one flag instead of a language import per file.
    Test / scalacOptions += "-language:implicitConversions",
    // Never published, so there is no 1.0.0 artifact for MiMa to compare against.
    mimaPreviousArtifacts := Set.empty,
    // cats' own Traverse laws for the hand-written `Traverse[PSVec]` (PSVecTraverseLawsSpec).
    libraryDependencies += catsLaws.value % Test,
    // circe-core powers the CRUD round-trip example specs
    // (examples/CrudRoundtrip*), which drive derived optics through a
    // circe Json AST.
    libraryDependencies += circe.value % Test,
    libraryDependencies += circeParser.value % Test,
    // Kubuszok's kindlings library provides Hearth-powered derivation
    // for cats typeclasses (Show / Eq / Monoid / ...) and circe codecs.
    // Used by the motivating CRUD round-trip example to keep the
    // typeclass boilerplate out of the way of the optics story.
    libraryDependencies += kindlingsCats.value % Test,
    libraryDependencies += kindlingsCirce.value % Test,
  )

// Recursion schemes as composable optics: `cata` (a Getter on Plated), `ana`
// (a Review), and a FUSED `hylo` (Getter[Seed, A], no intermediate S), plus the
// materializing `ana.cross(cata)` composition via core's `cross` combinator.
// `core`-only main dependency; tests use generics' `plate[S]` and circe's
// `platedJson`. See docs/plans/2026-06-09-001-feat-schemes-module-plan.md.
lazy val schemes = eoCrossMacro(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("schemes"))
    .dependsOn(core, generics % Test, circeIntegration % Test)
)
  .settings(
    name := "eo-schemes",
    // the fused schemes inline engine code into the caller: an accessor the compiler would make
    // for a private member there is binary API it names itself, so `-Werror` refuses it
    scalacOptions += "-WunstableInlineAccessors",
    libraryDependencies += cats.value,
    // `Basis.derived` / `Basis.traverse` are Hearth macros (as eo-generics' are).
    libraryDependencies += hearth.value,
    libraryDependencies += scalacheck.value % Test,
  )

// Discipline-style laws for the recursion-scheme module. Lives outside
// `laws` because the statements quantify over `schemes` types (Coalg,
// cata / ana / hylo) and `laws` sits upstream of `schemes` in the build
// graph. First citizen is the hylo fusion law; more scheme laws are
// expected to land here (para / apo / histo fusion, cata-compose, ...).
lazy val schemesLaws = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("schemes-laws"))
    // test->test: the law suites run on the schemes testkit's fixtures.
    .dependsOn(schemes % "compile->compile;test->test")
)
  .settings(
    name := "eo-schemes-laws",
    scalacOptions += "-WunstableInlineAccessors",
    Compile / scalafixConfig := Some((ThisBuild / baseDirectory).value / ".scalafix.conf"),
    libraryDependencies += cats.value,
    libraryDependencies += disciplineCore.value,
    libraryDependencies += scalacheck.value,
    // The derived `Traverse[TmF]` is checked against cats' own Traverse laws.
    libraryDependencies += catsLaws.value % Test,
  )

// Auto-derivation of optics for product / sum types via quoted macros,
// built on Mateusz Kubuszok's `hearth` macro-commons library. Kept out
// of `core` so agents that only want the hand-written optics don't
// pull in a macro dep.
lazy val generics = eoCrossMacro(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("generics"))
    .dependsOn(core, laws % Test)
)
  .settings(
    name := "eo-generics",
    libraryDependencies += cats.value,
    libraryDependencies += hearth.value,
    // The Hearth-quote-driven lens macro emits a `'{ (x, a) => ... }`
    // lambda whose `a` is only referenced from inside a nested splice,
    // which `-Wunused:explicits` can't follow across the quote/splice
    // boundary (no amount of `val _ = a` in the quote body or `@nowarn`
    // on the enclosing def dislodges it). Silence the false positive
    // for this one file only.
    Compile / scalacOptions += "-Wconf:src=.*/LensMacro\\.scala:silent",
  )

// One-pass copy builder: several paths of one value rewritten with a single construction
// (`root.a := x`, `root.sum.pick[Case].field := y`, `root.list.each ~> f`). Not an optic — it
// decouples nothing and is reused nowhere — so it is its own opt-in module rather than part of
// `eo-generics`; the DSL import is the opt-in. Hearth-backed, so it shares the macro flags.
lazy val edit = eoCrossMacro(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("edit"))
    // Test-only: the coexistence spec compares against eo's `CanModify.modify` and a derived lens.
    .dependsOn(core % Test, generics % Test)
)
  .settings(
    name := "eo-edit",
    // 2.1.0 shipped without this module; it first ships in the next 2.1.x release.
    tlVersionIntroduced := Map("3" -> "2.1.1"),
    libraryDependencies += cats.value,
    libraryDependencies += hearth.value,
  )

// Cross-representation optics that bridge a native Scala source type
// (a case class) and its circe-serialised form (JsonObject). The
// flagship is `JsonLens[S, A]` — a polymorphic lens whose write path
// lets you `transform` a JsonObject field in place without
// round-tripping through S. Kept in its own module so projects that
// only want the base library don't pull in circe.
lazy val circeIntegration = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("circe"))
    .dependsOn(core, generics, laws % Test)
)
  .settings(
    name := "eo-circe",
    libraryDependencies += cats.value,
    libraryDependencies += circe.value,
    // Compile-scope: the `Json | String` overloads on JsonPrism /
    // JsonTraversal parse String inputs via io.circe.parser.parse
    // before proceeding with the Json path. Parse failures surface via JsonFailure.ParseFailed.
    libraryDependencies += circeParser.value,
    libraryDependencies += kindlingsCirce.value % Test,
    // JsonPrism / JsonTraversal extend `Dynamic` (the `.field` sugar) through JsonOpticOps; the
    // feature flag stands in for a `scala.language.dynamics` import in each file.
    Compile / scalacOptions += "-language:dynamics",
    Test / scalacOptions += "-language:implicitConversions",
  )

// Cross-representation optics that bridge a native Scala source type
// (a case class) and its Apache Avro on-the-wire form (`IndexedRecord`
// / `Array[Byte]`). The flagship is `AvroPrism[S, A]` — a Prism whose
// write path lets you `transform` an `IndexedRecord` field in place
// without round-tripping through S. Mirrors `circeIntegration`'s
// architecture decisions; built on Mateusz Kubuszok's
// `kindlings-avro-derivation` for the codec surface (the
// `AvroEncoder[A]` / `AvroDecoder[A]` / `AvroSchemaFor[A]` triplet,
// macro-derived via Hearth). eo-avro wraps the triplet in its own
// `AvroCodec[A]` shorthand so user code summons one thing per type.
// Kept in its own module so projects that only want the base library
// don't pull in kindlings / avro.
lazy val avroIntegration: Project = project
  .in(file("avro"))
  .dependsOn(
    core.jvm,
    generics.jvm,
    // Optional: the `dev.constructive.eo.avro.jsoniter` sub-package extends `JsoniterPrism` with
    // the structural `.avro` face — its API surface *names* JsoniterPrism, so any caller already
    // depends on eo-jsoniter directly. Optional keeps it off avro-only classpaths. (The
    // reverse dep would be a cycle — see the jsoniterIntegration comment.)
    jsoniterIntegration.jvm % Optional,
    // Same doctrine for eo-circe: the `dev.constructive.eo.avro.circe` cursor faces extend
    // `JsonPrism` with the structural `.avro` face — callers of it already depend on eo-circe
    // directly. circe-core alone (below) still serves the AvroJson walk/prism surface.
    circeIntegration.jvm % Optional,
    laws.jvm % Test,
    specKit.jvm % Test,
  )
  .settings(commonSettings *)
  .settings(scala3LibrarySettings *)
  .settings(
    name := "eo-avro",
    // The specs lean on implicit conversions throughout; one flag instead of a language import
    // in every file.
    Test / scalacOptions += "-language:implicitConversions",
    libraryDependencies += cats.value,
    libraryDependencies += kindlingsAvro,
    // Pin apache-avro explicitly even though kindlings-avro-derivation
    // brings it transitively — the optic surface uses `IndexedRecord` /
    // `GenericData` directly for hot-path walks, so the dep is part
    // of our reachable API.
    libraryDependencies += avro,
    // circe is Optional: only the `dev.constructive.eo.avro.circe` sub-package (the structural
    // Avro ↔ circe bridge, `AvroJson`) touches it, and its API surface *names* `io.circe.Json` —
    // so any caller already depends on circe directly to write the call site. Optional keeps it
    // off downstream classpaths; avro-only users never load the bridge's classfiles.
    libraryDependencies += circe.value % Optional,
    // vulcan is Optional for the same reason: only `dev.constructive.eo.avro.vulcan` (the
    // vulcan.Codec → AvroCodec bridge, issue #73) touches it, and its API surface *names*
    // `vulcan.Codec` — callers already depend on vulcan directly.
    libraryDependencies += vulcan % Optional,
    // jsoniter-scala-core is Optional too, with a twist: only `dev.constructive.eo.avro.jsoniter`
    // (the structural Avro ↔ JSON-bytes bridge, `AvroJsoniter`) touches it, but the walk/parse API
    // surface is `Array[Byte]` — no jsoniter type is named. Callers of that sub-package must add
    // jsoniter-scala-core themselves (the bridge reads/writes through `JsonReader`/`JsonWriter`);
    // the package scaladoc says so. Optional keeps it off every other consumer's classpath. (The
    // `.avro` face additionally names JsoniterPrism — covered by the jsoniterIntegration Optional
    // project dep above.)
    libraryDependencies += jsoniterCore.value % Optional,
    // jsoniter-scala-macros backs the cross-format bridge specs (JsonCodecMaker fixtures) that
    // live here because the reverse project dep would be a cycle.
    libraryDependencies += jsoniterMacros.value % Test,
    libraryDependencies += discipline.value % Test,
  )

// Byte-cursor JSON optics over `Array[Byte]`, backed by
// jsoniter-scala. Reuses the existing `Affine` carrier — the optic
// shape `Optic[Array[Byte], Array[Byte], A, A, Affine]` keeps the
// source bytes in the structural leftover (Hit's `snd` carries
// `(bytes, span)`, Miss's `fst` carries `bytes` for pass-through) and
// writes splice into the recorded spans. No runtime AST allocation:
// the path scanner walks raw bytes and the focus is decoded via
// `JsonValueCodec[A]` only when the user reads it. avroIntegration is
// Test-scoped for the cross-format Avro-bytes → JSON-bytes bridge spec.
lazy val jsoniterIntegration = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("jsoniter"))
    // NO dependency on avroIntegration in EITHER scope: avroIntegration depends on THIS module
    // (Optional, for the `dev.constructive.eo.avro.jsoniter` bridge faces), and sbt treats even a
    // Test-scoped back-reference as a project cycle. The cross-format bridge specs live in
    // avro/src/test instead.
    // MacroSelectors for the `.field(_.x)` / `.at` / `.each` cursor macros, same as circeIntegration.
    .dependsOn(core, generics, laws % Test)
    .jvmConfigure(_.dependsOn(specKit.jvm % Test))
    .jsConfigure(_.dependsOn(specKit.js % Test))
)
  .settings(
    name := "eo-jsoniter",
    // The specs lean on implicit conversions; one flag instead of a language import per file.
    Test / scalacOptions += "-language:implicitConversions",
    libraryDependencies += cats.value,
    libraryDependencies += jsoniterCore.value,
    // The optic factories only need `JsonValueCodec[A]` evidence. `JsoniterCodec.derived` is an
    // inline call of jsoniter-scala's derivation macro: it expands at the caller, who needs
    // jsoniter-scala-macros anyway to derive a codec. Optional keeps it off the published
    // dependencies (the specs get it through Compile).
    libraryDependencies += jsoniterMacros.value % Optional,
  )

// Iron integration: every runtime-checkable refinement (`RuntimeConstraint[A, C]`) becomes a lawful
// `Prism[A, A :| C]` — `getOption` tests the constraint, `reverseGet` forgets it. Same for Iron's
// `RefinedType` newtypes (`IronPrism.refined[T]`) and whole containers (`IronPrism.all`). Built on
// the stock `MendTearPrism`, so every fused composition (Lens → Optional, Traversal → filtering
// Traversal) comes for free.
lazy val ironIntegration = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("iron"))
    .dependsOn(core, laws % Test)
)
  .settings(
    name := "eo-iron",
    libraryDependencies += cats.value,
    libraryDependencies += iron.value,
  )

// ZIO DI integration: optics into `ZEnvironment` (each tagged service
// is a lawful Lens slot), capability-driven focus ops on `Ref`, and
// `ZLayer` projection (derive a sub-service layer from an aggregate
// service via `CanGet`). Consumes capabilities, constructs nothing new:
// no new carrier — the service lens is a plain `GetReplaceLens`, so all
// fused composition and the capability mixins come for free.
lazy val zioIntegration = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("zio"))
    .dependsOn(core, laws % Test)
)
  .settings(
    name := "eo-zio",
    libraryDependencies += cats.value,
    libraryDependencies += zioCore.value,
    libraryDependencies += zioSchema.value % Optional,
    libraryDependencies += zioJson.value % Optional,
    libraryDependencies += zioPrelude.value % Optional,
    libraryDependencies += zioSchemaDerivation.value % Test,
    libraryDependencies += zioSchemaJson.value % Test,
    libraryDependencies += catsLaws.value % Test,
  )

// chimney integration: chimney's derived transformations as eo optics — `Transformer` → Getter,
// chimney `Iso` → Iso, `Codec` → Prism, `PartialTransformer` → `ResultFold` (an affine fold whose
// miss keeps chimney's errors), `Patcher` → write-only Modify — plus `.patch` / `.transformFocus`
// running chimney at an eo optic's focus. eo-generics is Test-only: callers compose the bridges
// with whichever eo optics they like, derived or hand-written.
lazy val chimneyIntegration = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("chimney"))
    .dependsOn(core, generics % Test, laws % Test)
)
  .settings(
    name := "eo-chimney",
    libraryDependencies += cats.value,
    libraryDependencies += chimneyCore.value,
  )

// Spark integration: optics over Spark's symbolic `Column` expressions.
// A typed column is a plain Scala value, so a struct-field lens is an
// ordinary core `Lens[Col[S], Col[A]]` (`getField` / `withField`) and a
// per-row partial focus is a core `Optional` whose rebuild is guarded by
// `when(present, ...)` — no new carrier. Compiles against `spark-sql-api`
// only; see docs/plans/2026-10-25-001-feat-eo-spark-module-plan.md.
//
// RUNTIME = SPARK CONNECT. Spark Classic cannot run in a JVM whose stdlib is
// Scala 3.8+'s (Scala-3-compiled) `scala-library`: Catalyst initialises
// Scala 2 runtime reflection (`ScalaReflection`, the session-companion
// lookup), which dies with "class Array does not have a member apply". The
// Connect CLIENT never touches it, so the specs run the client in-process and
// the Classic engine in a separate server JVM on the genuine 2.13 stdlib
// (`sparkConnectServer` below; findings in
// docs/research/2026-10-25-eo-spark-phase0-spike.md).
lazy val sparkIntegration: Project = project
  .in(file("spark"))
  .dependsOn(
    core.jvm,
    generics.jvm,
    laws.jvm % Test,
  )
  .settings(commonSettings *)
  .settings(scala3LibrarySettings *)
  .settings(
    name := "eo-spark",
    // New after 1.0.0: MiMa has no earlier artifact of this module to compare against.
    tlVersionIntroduced := Map("3" -> "1.1.0"),
    libraryDependencies += cats.value,
    // `SparkEncoders.derived` is a Hearth macro, as eo-generics' derivations are.
    libraryDependencies += hearth.value,
    libraryDependencies += sparkSqlApi % Provided,
    libraryDependencies += sparkConnectClient % Test,
    libraryDependencies += discipline.value % Test,
    // The specs start a Spark Connect server as a child process (see
    // `Sessions` in the test sources): hand them its 2.13 classpath and the
    // JVM flags Spark needs. Forked so the properties reach the test JVM,
    // which needs the same flags itself (the client's Arrow allocator
    // reflects into java.nio).
    Test / fork := true,
    // The Connect client is a SHADED fat jar that carries every spark-sql-api
    // class, wired to its own shaded Arrow / netty. The Provided
    // `spark-sql-api` jar holds the same classes wired to UNshaded Arrow
    // (whose netty its POM excludes): next to the client they collide
    // (`NoClassDefFoundError: io/netty/buffer/AbstractByteBuf`). The specs
    // run on the client alone, so drop the duplicates from the Test classpath.
    Test / dependencyClasspath ~= (_.filterNot { f =>
      val n = f.data.getName
      n.startsWith("spark-sql-api_") || n.startsWith("arrow-")
    }),
    Test / javaOptions ++= sparkJvmOptions ++ Seq(
      "-Xmx1g",
      s"-Deo.spark.connect.classpath=${(sparkConnectServer / Runtime / fullClasspath).value.files.mkString(java.io.File.pathSeparator)}",
      s"-Deo.spark.connect.jvmOptions=${sparkJvmOptions.mkString(" ")}",
      s"-Deo.spark.connect.log=${(target.value / "spark-connect-server.log").getAbsolutePath}",
    ),
  )

// The JDK internals Spark reflects on — the list Spark's own launcher passes
// (`JavaModuleOptions` in spark-launcher).
lazy val sparkJvmOptions = Seq(
  "-XX:+IgnoreUnrecognizedVMOptions",
  "--add-opens=java.base/java.lang=ALL-UNNAMED",
  "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
  "--add-opens=java.base/java.lang.reflect=ALL-UNNAMED",
  "--add-opens=java.base/java.io=ALL-UNNAMED",
  "--add-opens=java.base/java.net=ALL-UNNAMED",
  "--add-opens=java.base/java.nio=ALL-UNNAMED",
  "--add-opens=java.base/java.util=ALL-UNNAMED",
  "--add-opens=java.base/java.util.concurrent=ALL-UNNAMED",
  "--add-opens=java.base/java.util.concurrent.atomic=ALL-UNNAMED",
  "--add-opens=java.base/jdk.internal.ref=ALL-UNNAMED",
  "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED",
  "--add-opens=java.base/sun.nio.cs=ALL-UNNAMED",
  "--add-opens=java.base/sun.security.action=ALL-UNNAMED",
  "--add-opens=java.base/sun.util.calendar=ALL-UNNAMED",
  "--enable-native-access=ALL-UNNAMED",
  "-Djdk.reflect.useDirectMethodHandle=false",
  "-Dio.netty.tryReflectionSetAccessible=true",
) ++ (
  // JDK 24+ denies `sun.misc.Unsafe` memory access by default, and the
  // (shaded) netty under Arrow then cannot address direct buffers. JDK < 23
  // rejects the flag outright (IgnoreUnrecognizedVMOptions covers `-XX` only).
  if (
    sys
      .props
      .get("java.specification.version")
      .exists(v => scala.util.Try(v.toInt).getOrElse(0) >= 23)
  )
    Seq("--sun-misc-unsafe-memory-access=allow")
  else Seq.empty
)

// JMH for the spark module: one nested edit three ways — the symbolic optic,
// the same edit hand-written with `withField`, and the eager `Dataset.map`
// bridge — over a cached server-side Dataset. Not in the root aggregate; CI
// only compiles it. Reuses the spark specs' Connect fixture (`Sessions`), hence
// the `compile->test` dependency and the same classpath / JVM-flag wiring.
// Run with `sbt "sparkBench/Jmh/run -i 3 -wi 1 -f 1"`.
lazy val sparkBench: Project = project
  .in(file("spark-bench"))
  .enablePlugins(JmhPlugin)
  .dependsOn(benchKit, LocalProject("sparkIntegration") % "compile->test")
  .settings(commonSettings *)
  .settings(
    name := "eo-spark-bench",
    publish / skip := true,
    // JMH's sources are generated from bytecode, so they need no annotation processing — and the
    // `compile->test` classpath carries a processor that claims none of JMH's annotations, which
    // CI's `-Xlint:all -Werror` turns into a failure.
    Jmh / javacOptions += "-proc:none",
    // the Connect client shades spark-sql-api + Arrow: drop the unshaded copies (see sparkIntegration)
    Compile / dependencyClasspath ~= (_.filterNot { f =>
      val n = f.data.getName
      n.startsWith("spark-sql-api_") || n.startsWith("arrow-")
    }),
    Jmh / run / fork := true,
    Jmh / run / javaOptions ++= sparkJvmOptions ++ Seq(
      "-Xmx2g",
      s"-Deo.spark.connect.classpath=${(sparkConnectServer / Runtime / fullClasspath).value.files.mkString(java.io.File.pathSeparator)}",
      s"-Deo.spark.connect.jvmOptions=${sparkJvmOptions.mkString(" ")}",
      s"-Deo.spark.connect.log=${(target.value / "spark-connect-server.log").getAbsolutePath}",
    ),
  )

// Classpath-only Scala 2.13 project: the Spark Connect server (Classic engine)
// the spark specs launch as a child JVM. No sources, never published, not in
// the root aggregate — `sparkIntegration / Test` pulls its classpath.
lazy val sparkConnectServer: Project = project
  .in(file("spark-connect-server"))
  .settings(
    scalaVersion := "2.13.18",
    crossScalaVersions := Seq("2.13.18"),
    publish / skip := true,
    mimaPreviousArtifacts := Set.empty,
    libraryDependencies += ApacheSpark %% "spark-connect" % SparkVersion,
  )

// Kyo DI integration, mirror of `zioIntegration` at kyo-prelude's
// seams: `TypeMap` slots are lawful lenses (the ZEnvironment analog),
// `Env.focus` routes reads through `CanGet`, `Var` gets the same
// capability-driven focus ops as `zio.Ref`, and `Layer.focus` projects
// an aggregate service into a sub-service layer (`Layer.from` is
// CanGet-shaped). Depends on kyo-prelude ONLY — no kyo-core IO.
lazy val kyoIntegration = eoCross(
  crossProject(JVMPlatform, JSPlatform, NativePlatform)
    .crossType(CrossType.Pure)
    .in(file("kyo"))
    .dependsOn(core, laws % Test)
)
  // kyo RC5+ ships Java-25-only bytecode: the JVM artifact targets 25, and every platform needs a
  // JDK 25 compiler JVM to load kyo's macro classes (hence `kyoBuildActive` gates the whole module).
  .jvmSettings(tlJdkRelease := Some(25))
  .settings(
    name := "eo-kyo",
    scalacOptions -= "-Yexplicit-nulls",
    Test / scalacOptions -= "-Yexplicit-nulls",
    scalacOptions += "-Wconf:src=kyo-schema/.*:s",
    tlMimaPreviousVersions := Set.empty,
    libraryDependencies += cats.value,
    libraryDependencies += kyoPrelude.value,
    libraryDependencies += kyoSchema.value % Optional,
    libraryDependencies += kyoSchemaJson.value % Test,
  )

// Docs site — Laika + mdoc via sbt-typelevel-site. Rooted at
// `site/` on disk, named `docs` in sbt so `sbt docs/tlSite` /
// `sbt docs/mdoc` / `sbt docs/tlSitePreview` read naturally. Keeps
// docs out of the root aggregator so plain `sbt compile` / `sbt
// test` stay fast.
lazy val docs: Project = project
  .in(file("site"))
  .enablePlugins(TypelevelSitePlugin)
  .dependsOn(
    sampleKit.jvm,
    core.jvm,
    generics.jvm,
    edit.jvm,
    circeIntegration.jvm,
    LocalProject("avroIntegration"),
    jsoniterIntegration.jvm,
    ironIntegration.jvm,
    zioIntegration.jvm,
    kyoIntegration.jvm,
    chimneyIntegration.jvm,
    LocalProject("sparkIntegration"),
    laws.jvm,
    schemes.jvm,
  )
  .settings(commonSettings *)
  .settings(
    name := "eo-docs",
    publish / skip := true,
    // Disable sbt-typelevel-site's default ci.yml "Publish site" step.
    // That step pushes the rendered site to a `gh-pages` branch via
    // `peaceiris/actions-gh-pages`, but GitHub Pages is disabled on
    // this repo — `gh-pages` is consumed by nothing. Production is
    // served from Cloudflare Pages via .github/workflows/deploy-site.yml.
    // Leaving the default on means every push to main also pushes a
    // dead site to gh-pages, churns Dependabot on the peaceiris
    // version, and burns CI minutes.
    tlSitePublishBranch := None,
    tlSitePublishTags := false,
    // Laika's input tree is mdoc's output by default. Append a
    // `laika-static/` sibling so we can ship hand-authored CSS / JS
    // (under `static/`) without putting them through mdoc, which
    // only knows how to process Markdown.
    Laika / sourceDirectories += baseDirectory.value / "laika-static",
    // Pass raw HTML through to the output instead of escaping it to
    // visible text. the quality-assurance pages need this twice over: its
    // `<!-- BEGIN/END GENERATED -->` splice markers must stay invisible,
    // and the `&nbsp;` entities in the generated table headers must reach
    // the browser as entities.
    laikaConfig ~= (_.withRawContent),
    // kindlingsCirce is only in `circeIntegration`'s Test scope, so
    // docs examples that want circe Codec derivation need it
    // surfaced here as a Compile-scope dep.
    libraryDependencies += kindlingsCirce.value,
    // kindlingsAvro is only in `avroIntegration`'s test/runtime path
    // through the codec triplet — surface it here so avro.md mdoc
    // blocks can summon `AvroEncoder.derived` / `AvroDecoder.derived`
    // / `AvroSchemaFor.derived` against the live module classpath.
    libraryDependencies += kindlingsAvro,
    // jsoniter-scala-macros is `Test`-scoped on jsoniterIntegration; surface
    // it here so jsoniter.md mdoc blocks can derive `JsonValueCodec[A]` via
    // `JsonCodecMaker.make` against the live classpath.
    libraryDependencies += jsoniterMacros.value,
    // kyo-schema is `Optional` on kyoIntegration (callers add it
    // themselves); surface it plus the json codec here so kyo.md can
    // document the `eo.kyo.schema` bridge against the live classpath.
    libraryDependencies += kyoSchema.value,
    libraryDependencies += kyoSchemaJson.value,
    // Same for the zio side: zio-schema / zio-json / zio-prelude are
    // `Optional` on zioIntegration; surface them (plus derivation and
    // the json BinaryCodec artifact) so zio.md can document the
    // `eo.zio.schema` / `eo.zio.json` / `eo.zio.prelude` sub-packages.
    libraryDependencies += zioSchema.value,
    libraryDependencies += zioSchemaDerivation.value,
    libraryDependencies += zioSchemaJson.value,
    libraryDependencies += zioJson.value,
    libraryDependencies += zioPrelude.value,
    // fs2 (and, through it, cats-effect) for the "Streaming with fs2"
    // cookbook page — docs-only: no published module depends on fs2.
    libraryDependencies += fs2Core,
    // spark-sql-api is `Provided` on sparkIntegration; surface it so spark.md's
    // fences build (and print) Column expressions and run the value kits. No
    // session is needed for either.
    libraryDependencies += sparkSqlApi,
    // Point mdoc at the sub-project's own `docs/` directory. The
    // plugin's default resolves to the ROOT `docs/` directory,
    // which already contains internal notes (`plans/`,
    // `solutions/`, `ci-secrets.md`) that Laika should not ingest.
    mdocIn := (ThisBuild / baseDirectory).value / "site" / "docs",
    // The kindlings derivation budget for FENCES. mdoc's compiler ignores
    // the -Xmacro-settings that reach it via mdoc.properties but honours
    // its own --scalac-options argument (canary-verified both ways), so
    // this is the only channel that stops "timed out after 5000ms" fence
    // flakes on loaded machines — field-navigation macros (codecPrism)
    // summon kindlings derivations at expansion even when the doc ADTs
    // themselves are hosted in compiled samples.
    mdocExtraArguments ++= Seq(
      "--scalac-options",
      // 120s: the 60s budget still tripped intermittently inside cold-JVM
      // pre-commit hook sessions (the cookbook's avro fences on a loaded box).
      // The `s` suffix is required — kindlings' DurationPattern rejects a bare
      // integer and silently reverts to the 5s default (see the ThisBuild
      // scalacOptions comment above).
      "-Xmacro-settings:circeDerivation.timeout=120s,catsDerivation.timeout=120s,avroDerivation.timeout=120s",
    ),
    // mdoc variable substitutions — site pages can reference
    // `@VERSION@` to display the latest released version (the newest
    // `v*` tag; `tlBaseVersion` would render "2.0", which never resolves).
    mdocVariables ++= Map(
      "VERSION" -> tlLatestVersion.value.getOrElse(version.value)
    ),
    // Helium theme config — aligns eo.constructive.dev with the
    // constructive.dev brand identity:
    //   - Indigo accent (#3b3b8c light / #7878d6 dark) replacing the
    //     Typelevel-default red/blue.
    //   - System-sans body, JetBrains-Mono code stack — matches the
    //     $cp-sans / $cp-mono CSS variables in the main site.
    //   - OS-driven dark mode (prefers-color-scheme), augmented by a
    //     manual toggle injected from site/laika/js/cp-theme-toggle.js.
    //   - Top nav: keep the Helium default home link (the small
    //     home icon), and add an explicit pair of icons on the right
    //     — constructive.dev favicon (back to the brand site) first,
    //     GitHub source link second. To keep the favicon ahead of
    //     the GitHub icon in display order, we suppress the GitHub
    //     IconLink that `GenericSiteSettings` auto-derives from
    //     `scmInfo` (it would otherwise prepend and force the wrong
    //     order) and re-add it ourselves inside this call.
    scmInfo := None,
    tlSiteHelium ~= {
      import laika.ast.{Image, Path}
      import laika.helium.config.{HeliumIcon, IconLink, ImageLink, TextLink}
      import laika.theme.config.Color
      _.all
        .themeColors(
          primary = Color.hex("3b3b8c"),
          primaryMedium = Color.hex("8585c5"),
          primaryLight = Color.hex("eaeaf5"),
          secondary = Color.hex("5e5eb8"),
          text = Color.hex("23272e"),
          background = Color.hex("ffffff"),
          bgGradient = (Color.hex("ffffff"), Color.hex("ffffff")),
        )
        .site
        .darkMode
        .themeColors(
          primary = Color.hex("7878d6"),
          primaryMedium = Color.hex("5e5eb8"),
          primaryLight = Color.hex("2d333b"),
          secondary = Color.hex("a3a3e6"),
          text = Color.hex("e6edf3"),
          background = Color.hex("1f242b"),
          bgGradient = (Color.hex("1f242b"), Color.hex("23272e")),
        )
        // NB: Helium.fontFamilies wraps the value in
        //   "<value>", sans-serif    /  "<value>", monospace
        // which breaks any comma-separated stack we pass. The
        // --body-font / --header-font / --code-font CSS vars are
        // overridden in site/docs/static/cp-theme.css instead.
        .site
        .topNavigationBar(
          // Home link: project name as a text link to the docs root.
          // Helium's default home link (`DynamicHomeLink.default`)
          // expects a configured landing page; we don't have one.
          homeLink = TextLink.internal(Path.Root / "index.md", "eo"),
          // Right-side nav, in rendered order: API docs, benchmark
          // history, constructive.dev favicon (back to the brand site),
          // GitHub source link. The auto-derived IconLink from scmInfo
          // was suppressed above (scmInfo := None), so this list is the
          // full set.
          navLinks = Seq(
            // Merged scaladoc (the `unidocs` project) — mounted at
            // /api/ by deploy-site.yml AFTER the Laika render, so
            // Laika never sees it: the link must be external (an
            // internal one would fail validation). Root-relative so
            // previews and production both resolve.
            TextLink.external("/api/", "API"),
            // Benchmark history chart — a static page in laika-static/,
            // so an internal link (preview-deployment-safe).
            TextLink.internal(Path.Root / "bench" / "index.html", "bench history"),
            ImageLink.external(
              "https://www.constructive.dev/",
              Image.external("https://www.constructive.dev/assets/img/favicon.svg"),
            ),
            IconLink.external(
              "https://github.com/Constructive-Programming/eo",
              HeliumIcon.github,
            ),
          ),
        )
        .site
        .internalCSS(Path.Root / "static" / "cp-theme.css")
        .site
        .internalJS(Path.Root / "static" / "cp-theme-toggle.js")
    },
  )

// Merged scaladoc across the published modules, self-hosted on the
// docs site: deploy-site.yml runs `unidocs/unidoc` and copies the
// output into the Cloudflare Pages tree under `/api/` (the "API"
// top-nav link in `tlSiteHelium` above points there root-relatively,
// so previews and production both resolve). Not published to Maven —
// the site is the delivery channel — and not in the root aggregate,
// so `sbt test` / `sbt compile` don't pay for it.
lazy val unidocs: Project = project
  .in(file("unidocs"))
  .enablePlugins(ScalaUnidocPlugin)
  .settings(
    name := "eo-api-docs",
    publish / skip := true,
    // Same `-groups` the per-module docs get (commonSettings), so
    // @group buckets render as sections in the merged tree too.
    ScalaUnidoc / unidoc / scalacOptions ++= Seq("-groups"),
    // The merged tree documents every eo module itself, so links between eo
    // classes must stay inside it. Without this, the modules' own jars on the
    // unidoc classpath map to their `apiURL` (javadoc.io, or sbt-typelevel's
    // `javadoc.invalid` placeholder on snapshots) and every cross-link leaves the site.
    ScalaUnidoc / unidoc / apiMappings ~= (_.filterNot {
      case (_, url) =>
        url.toString.contains("/dev.constructive/")
    }),
    // Every published module. kyo needs a JDK 25 build JVM (deploy-site.yml
    // runs 25), so it joins only when `kyoBuildActive`.
    ScalaUnidoc / unidoc / unidocProjectFilter := inProjects(
      (Seq[ProjectReference](
        core.jvm,
        laws.jvm,
        generics.jvm,
        edit.jvm,
        schemes.jvm,
        schemesLaws.jvm,
        circeIntegration.jvm,
        avroIntegration,
        jsoniterIntegration.jvm,
        ironIntegration.jvm,
        zioIntegration.jvm,
        chimneyIntegration.jvm,
        sparkIntegration,
      ) ++ (if (kyoBuildActive) Seq[ProjectReference](kyoIntegration.jvm) else Seq.empty)) *
    ),
  )

// The shared JMH configuration (`JmhDefaults`) every bench module's classes extend; JMH reads
// the annotations off superclasses. Unpublished, not in the root aggregate. JmhPlugin is enabled
// only for its jmh-core dependency, so the version stays the plugin's.
lazy val benchKit: Project = project
  .in(file("bench-kit"))
  .enablePlugins(JmhPlugin)
  .settings(commonSettings *)
  .settings(
    name := "eo-bench-kit",
    publish / skip := true,
  )

// Benchmarks deliberately stay OUT of the root aggregator: they're a
// JMH harness rather than a test, and we don't want `sbt test` or
// `sbt compile` to drag the JMH machinery / monocle dep in. Run them
// explicitly with e.g. `sbt benchmarks/Jmh/run -i 5 -wi 3 -f 1`.
lazy val benchmarks: Project = project
  .in(file("benchmarks"))
  .enablePlugins(JmhPlugin)
  .dependsOn(
    benchKit,
    sampleKit.jvm,
    core.jvm,
    generics.jvm,
    edit.jvm,
    schemes.jvm,
    circeIntegration.jvm,
    LocalProject("avroIntegration"),
    jsoniterIntegration.jvm,
    // DI-integration overhead benches (ZioDiBench / KyoDiBench):
    // eo-composed access into ZEnvironment / TypeMap vs the hand-written
    // equivalent. benchmarks/ has no -Yexplicit-nulls (commonSettings
    // only), so kyo's inline `.eval` machinery expands fine here.
    zioIntegration.jvm,
    kyoIntegration.jvm,
    // ChimneyBench: eo-chimney vs plain chimney vs hand-written transforms.
    chimneyIntegration.jvm,
  )
  .settings(commonSettings *)
  .settings(
    name := "eo-benchmarks",
    publish / skip := true,
    libraryDependencies += monocle,
    // droste — recursion-scheme baseline for SchemesBench.
    libraryDependencies += drosteCore,
    // circe-parser for the Json round-trip benches; kindlings for the
    // Codec derivation used by the OrderCirceBench / JsoniterBench fixtures.
    libraryDependencies += circeParser.value,
    libraryDependencies += kindlingsCirce.value,
    // kindlings-avro-derivation for the OrderAvroBench fixture codecs;
    // eo-avro itself is wired through the .dependsOn edge above so
    // AvroPrism / codecPrism are on the bench classpath.
    libraryDependencies += kindlingsAvro,
    // vulcan for AvroVulcanBench — avro's Optional dep doesn't propagate
    // through the .dependsOn edge, so the bench declares it directly.
    libraryDependencies += vulcan,
    // jsoniter-scala-macros for the OrderJsoniterBench / JsoniterBench
    // fixtures' JsonValueCodec[A] derivations. Compile-scope here so the
    // JMH class can `JsonCodecMaker.make` directly without a separate
    // codec module.
    libraryDependencies += jsoniterMacros.value,
  )

// -------------------------------------------------------------------
// Demo: a UPLC (Cardano Plutus Core) → JVM bytecode compiler built from eo isos,
// CborScript ⇀ TypedProgram ≅ JvmClass ⇀ JvmClassScript — the script in, a class
// file out, and the class hands its script back. Correctness
// is differential: every program runs through the generated class AND the
// Scalus CEK machine, and the two results must agree. Unpublished and OUT of
// the root aggregate (see the CI step above); run with `sbt demoUplcJvm/test`.
// -------------------------------------------------------------------
lazy val ScalusVersion = "1.5.0"
lazy val scalus = "org.scalus" %% "scalus" % ScalusVersion
// JvmClass is ASM's own in-memory class (asm-tree); asm-commons' InstructionAdapter writes it.
lazy val AsmVersion = "9.11.1"
lazy val asmCommons = "org.ow2.asm" % "asm-commons" % AsmVersion
lazy val asmUtil = "org.ow2.asm" % "asm-util" % AsmVersion

lazy val demoUplcJvm: Project = project
  .in(file("demos/uplc-jvm"))
  .dependsOn(
    core.jvm,
    // IsoTests: the suite checks the optics' round-trip laws with the library's own rule set.
    laws.jvm % Test,
    LocalProject("demoUplcJvmValidators") % Test,
  )
  .settings(commonSettings *)
  .settings(
    name := "eo-demo-uplc-jvm",
    publish / skip := true,
    libraryDependencies += scalus,
    libraryDependencies += asmCommons,
    // Textifier: the walkthrough prints a JvmClass as bytecode.
    libraryDependencies += asmUtil % Test,
    libraryDependencies += discipline.value % Test,
    // Unpublished, so the optimizer may inline from anything on the classpath (Scalus, ASM,
    // cats, eo) — except Scala's own library: inlining it into the runtime makes `Rt.force` too
    // big for the JIT to inline, and the short validations ran 12-27% slower (measured with the
    // demo's JMH benches; everything else inlined measures neutral to ~5% faster).
    scalacOptions ++= Seq("-opt", "-opt-inline:**,!scala.**"),
  )

// On-chain validators written in Scala and compiled to UPLC by the Scalus
// compiler plugin — the second half of the demo's oracle corpus. Isolated in
// its own module so the plugin (and the Scalus-flavoured Scala it accepts)
// never touches the compiler's own sources.
lazy val demoUplcJvmValidators: Project = project
  .in(file("demos/uplc-jvm-validators"))
  .settings(commonSettings *)
  .settings(
    name := "eo-demo-uplc-jvm-validators",
    publish / skip := true,
    libraryDependencies += scalus,
    addCompilerPlugin("org.scalus" % "scalus-plugin" % ScalusVersion cross CrossVersion.full),
  )

// JMH benchmarks for the demo: the CEK machine against the generated class, and what the
// translation itself costs. Kept apart from `benchmarks/` so the nightly sweep and
// BENCHMARKS.md stay about the library; results are reported on the demo's docs page.
// Run with `sbt "demoUplcJvmBench/Jmh/run -prof gc"`.
lazy val demoUplcJvmBench: Project = project
  .in(file("demos/uplc-jvm-bench"))
  .enablePlugins(JmhPlugin)
  .dependsOn(
    benchKit,
    LocalProject("demoUplcJvm"),
    LocalProject("demoUplcJvmValidators"),
  )
  .settings(commonSettings *)
  .settings(
    name := "eo-demo-uplc-jvm-bench",
    publish / skip := true,
  )

// -------------------------------------------------------------------
// Demo: triage a gRPC stream of JSON messages straight off a socket with
// eo-jsoniter optics and fs2 — every message is classified and filtered by
// reading only the few leaves the policy needs, never decoding the 64-field
// message, and kept messages are forwarded byte for byte. Unpublished and OUT
// of the root aggregate (CI runs it as its own step); run with
// `sbt demoGrpcFilter/test` or `sbt demoGrpcFilter/run`.
// -------------------------------------------------------------------
lazy val Fs2Version = "3.16.0"
lazy val fs2Io = "co.fs2" %% "fs2-io" % Fs2Version
// fs2-core alone (it brings cats-effect): the docs' "Streaming with fs2" cookbook page.
lazy val fs2Core = "co.fs2" %% "fs2-core" % Fs2Version
// Arbitrary / Cogen derivation from Scala 3 mirrors: the demo's issues are drawn from generators
// derived from the model.
lazy val scalacheckDerived = "io.github.martinhh" %% "scalacheck-derived" % "0.11.0"

lazy val demoGrpcFilter: Project = project
  .in(file("demos/grpc-filter"))
  .dependsOn(
    core.jvm,
    generics.jvm,
    jsoniterIntegration.jvm,
    // OptionalTests: the model's optics are checked against the library's own rule set.
    laws.jvm % Test,
  )
  .settings(commonSettings *)
  .settings(
    name := "eo-demo-grpc-filter",
    publish / skip := true,
    libraryDependencies += fs2Io,
    // The message model's codecs: the source encodes whole messages, the baseline decodes them.
    libraryDependencies += jsoniterMacros.value,
    // The stream's issues come from ScalaCheck generators derived from the model, in main code:
    // the demo's upstream service and the benchmarks draw from them too.
    libraryDependencies += scalacheck.value,
    libraryDependencies += scalacheckDerived,
    libraryDependencies += discipline.value % Test,
    Compile / run / fork := true,
  )

// JMH for the gRPC filter demo: full decode against eo-jsoniter triage, per message and per
// stream. Results are reported on the demo's docs page, like the UPLC demo's.
// Run with `sbt "demoGrpcFilterBench/Jmh/run -prof gc"`.
lazy val demoGrpcFilterBench: Project = project
  .in(file("demos/grpc-filter-bench"))
  .enablePlugins(JmhPlugin)
  .dependsOn(benchKit, LocalProject("demoGrpcFilter"))
  .settings(commonSettings *)
  .settings(
    name := "eo-demo-grpc-filter-bench",
    publish / skip := true,
  )

// Single source of truth for the JMH invocation (the config `JmhDefaults`' annotations
// pin). Append a filter: `sbt "bench .*OrderAvroBench.*"`.
addCommandAlias("bench", "benchmarks/Jmh/run -i 5 -wi 3 -f 3 -t 1")
addCommandAlias("benchQuick", "benchmarks/Jmh/run -i 3 -wi 2 -f 1 -t 1")

// -------------------------------------------------------------------
// Quality-assurance sweeps (scoverage + stryker4s). Both feed the
// numbers on site/docs/quality-assurance/ via site/tools/gen-qa-report.py
// and run at release time in .github/workflows/quality.yml. Both relax
// the always-on `-Werror` (tlFatalWarnings) first: scoverage- and
// stryker-instrumented sources can surface `-Wunused` warnings that
// would otherwise abort the run. Give sbt a generous heap when running
// these — `SBT_OPTS="-Xmx6g" sbt coverageAll` — the `set` reapply
// re-evaluates the Laika docs settings, which OOMs on a small heap.
// -------------------------------------------------------------------

// Full cross-module statement/branch coverage on the JVM (`rootJVM`): the specs2 suites run there
// in full, and scoverage's report is per-JVM-project. `rootJVM/test` exercises every JVM module's
// suite, so `coverageAggregate` rolls up a complete per-package view.
addCommandAlias(
  "coverageAll",
  "set ThisBuild/tlFatalWarnings := false; project rootJVM; clean; coverage; test; coverageReport; coverageAggregate; project root",
)

// Mutation testing across the published modules (tests/benchmarks/docs
// aren't published). Uses the `project <m>; stryker` form — the alias
// switches projects anyway, and the borrowed-tests `set` lines below are
// expressed against those switches. (The `<m>/stryker` form works too
// since 0.20.4; see the plugins.sbt note.)
//
// The `set` lines borrow the `tests` module's compiled suite into core's
// and laws' Test scopes so their mutants get killed by the behavioural
// suite that actually guards them (core alone has 3 smoke specs → a
// dishonest 3% score, borrowed ~63%/74% covered; laws has no in-module
// suite at all, borrowed ~97%). This is TASK-level borrowing:
// `core.dependsOn(tests % Test)` would be a project cycle (tests →
// laws/generics → core), but cross-project task references are legal. It
// works because stryker compiles all mutants into the sandbox classes
// behind runtime switches (binary-compatible), so tests' specs —
// compiled against the unmutated modules — still exercise the mutated
// bytecode at run time. Scoped to this alias on purpose: a permanent
// setting would make root `sbt test` run the tests suite twice.
//
// Mutating laws is the "who tests the tests" probe: a killed mutant
// means the discipline suites notice a corrupted law; a survivor
// pinpoints a law whose discriminating power nothing exercises (the
// known survivors are law-WEAKENING mutations — guard→false, &&→|| —
// killable only by negative fixtures, i.e. deliberately unlawful
// instances pinned to fail).
addCommandAlias(
  "mutationAll",
  "set ThisBuild/tlFatalWarnings := false; " +
    "set LocalProject(\"coreJVM\")/Test/definedTests ++= (LocalProject(\"testsJVM\")/Test/definedTests).value; " +
    "set LocalProject(\"coreJVM\")/Test/fullClasspath ++= (LocalProject(\"testsJVM\")/Test/fullClasspath).value; " +
    "set LocalProject(\"lawsJVM\")/Test/definedTests ++= (LocalProject(\"testsJVM\")/Test/definedTests).value; " +
    "set LocalProject(\"lawsJVM\")/Test/fullClasspath ++= (LocalProject(\"testsJVM\")/Test/fullClasspath).value; " +
    "project coreJVM; stryker; " +
    "project lawsJVM; stryker; " +
    "project genericsJVM; stryker; " +
    "project schemesJVM; stryker; " +
    "project schemesLawsJVM; stryker; " +
    "project circeIntegrationJVM; stryker; " +
    "project avroIntegration; stryker; " +
    "project jsoniterIntegrationJVM; stryker; " +
    "project ironIntegrationJVM; stryker; " +
    "project zioIntegrationJVM; stryker; " +
    "project kyoIntegrationJVM; stryker; " +
    "project chimneyIntegrationJVM; stryker; " +
    "project root",
)
