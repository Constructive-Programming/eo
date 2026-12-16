# eo

[![CI](https://github.com/Constructive-Programming/eo/actions/workflows/ci.yml/badge.svg)](https://github.com/Constructive-Programming/eo/actions/workflows/ci.yml)
[![Maven Central](https://img.shields.io/maven-central/v/dev.constructive/eo_3.svg)](https://central.sonatype.com/artifact/dev.constructive/eo_3)
[![Scaladoc](https://img.shields.io/maven-central/v/dev.constructive/eo_3.svg?label=scaladoc&color=blue)](https://eo.constructive.dev/api/)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](./LICENSE)

`eo` is an existential optics library for Scala 3, layered on
[cats](https://typelevel.org/cats/). One `Optic[S, T, A, B, F]` trait
parameterised over a carrier `F[_, _]` unifies every optic family;
cross-family composition goes through `Composer[F, G]` bridges instead
of N&sup2; hand-written `.andThen` overloads.

## Design principle: no unnecessary work

An optic should cost no more than the code you would write by hand.
Every operation should do the least work its result needs: a read
shouldn't build what only a write needs, a composed optic shouldn't
repeat a step, and a miss should stop early instead of computing
what it then throws away. Where the generic machinery does more, the
concrete optic classes carry fused paths that don't, and the
benchmarks (allocation per call included) hold them to it. A path
that does extra work is treated as a bug to fix.

## Install

```scala
libraryDependencies += "dev.constructive" %%% "eo" % "2.0.2"
// Optional submodules:
libraryDependencies += "dev.constructive" %%% "eo-laws"         % "2.0.2" % Test
libraryDependencies += "dev.constructive" %%% "eo-generics"     % "2.0.2"
libraryDependencies += "dev.constructive" %%% "eo-edit"         % "2.1.0"
libraryDependencies += "dev.constructive" %%% "eo-schemes"      % "2.0.2"
libraryDependencies += "dev.constructive" %%% "eo-schemes-laws" % "2.0.2" % Test
libraryDependencies += "dev.constructive" %%% "eo-circe"        % "2.0.2"
libraryDependencies += "dev.constructive" %% "eo-avro"         % "2.0.2"
libraryDependencies += "dev.constructive" %%% "eo-jsoniter"     % "2.0.2"
libraryDependencies += "dev.constructive" %%% "eo-iron"         % "2.0.2"
libraryDependencies += "dev.constructive" %%% "eo-zio"          % "2.0.2"
libraryDependencies += "dev.constructive" %%% "eo-kyo"          % "2.0.2" // JDK 25; experimental
libraryDependencies += "dev.constructive" %%% "eo-chimney"      % "2.0.2"
libraryDependencies += "dev.constructive" %% "eo-spark"        % "2.0.2" // plus a Spark Connect client
```

Requires Scala 3.9.x on JDK 17, 21, or 25 — except `eo-kyo`,
which requires JDK 25 (kyo 1.0.0-RC5+ ships Java-25-only bytecode).

### Scala.js and Scala Native

`eo`, `-laws`, `-generics`, `-edit`, `-schemes`, `-schemes-laws`, `-circe`, `-jsoniter`, `-iron`,
`-zio`, `-chimney` and `-kyo` are also published for Scala.js 1.x and Scala Native 0.5 — use `%%%` (as above) and sbt picks
the artifact for your platform. `%%%` on a JVM project resolves exactly like `%%`. The other
modules (`-avro`, `-spark`) are JVM-only because their dependencies (Apache Avro, Spark) have no
Scala.js / Scala Native build, so keep `%%` for those.

## 60-second tour

```scala
import dev.constructive.eo.*
import dev.constructive.eo.optics.Lens
import dev.constructive.eo.generics.lens

case class Address(street: String, zip: Int)
case class Person(name: String, address: Address)

// Hand-written Lens:
val streetL = Lens[Address, String](_.street, (a, s) => a.copy(street = s))

// Macro-derived Lens, composed across two case classes:
val personStreet = lens[Person](_.address).andThen(streetL)

val alice = Person("Alice", Address("Main St", 12345))
personStreet.get(alice)                       // "Main St"
personStreet.replace("Broadway")(alice)       // address.street := "Broadway"
personStreet.modify(_.toUpperCase)(alice)     // address.street := "MAIN ST"

// Or consume via capability with subject-first syntax:
given CanModify[Person, String] = personStreet
alice.modify[String](_.toUpperCase)           // address.street := "MAIN ST"
alice.replace[String]("Broadway")             // address.street := "Broadway"
```

## What's in eo

- [`Iso`](https://eo.constructive.dev/optics/iso.html) — a bijective
  one-focus optic; the carrier is `Forgetful`.
- [`Lens`](https://eo.constructive.dev/optics/lens.html) — a
  one-focus optic into an always-present field of a product.
- [`Prism`](https://eo.constructive.dev/optics/prism.html) — a
  one-focus optic into a sum-type branch.
- [`Optional`](https://eo.constructive.dev/optics/optional.html) — a
  one-focus optic where the focus may be absent.
- [`AffineFold`](https://eo.constructive.dev/optics/affine-fold.html) —
  a read-only `Optional`; partial projection without a write side.
- [`Getter`](https://eo.constructive.dev/optics/getter.html) — a
  read-only one-focus projection.
- [`Modify`](https://eo.constructive.dev/optics/modify.html) — a
  write-only optic; modify without observing.
- [`Fold`](https://eo.constructive.dev/optics/fold.html) — N foci
  summarised through a `Monoid`.
- [`Traversal`](https://eo.constructive.dev/optics/traversal.html) —
  N foci, each individually modifiable, via `.each` over the
  `MultiFocus[PSVec]` carrier.
- [`MultiFocus`](https://eo.constructive.dev/optics/multifocus.html) —
  classifier-shaped update where the whole `F[A]` is visible (adaptive
  KNN, one-vs-rest), plus Kaleidoscope-style aggregation universals
  (`.collectMap` / `.collectList`).
- [`Indexed`](https://eo.constructive.dev/optics/multifocus.html#fixed-index-spaces-indexed) —
  fixed-index tabulations with residual context and full-grid product-index
  composition; `Indexed.Grate` / `PGrate` specialize `X = Unit` for
  monomorphic / polymorphic optics.
- [`Review`](https://eo.constructive.dev/optics/review.html) — the
  reverse-only half of a `Prism`; build, never observe.
- [`Unfold`](https://eo.constructive.dev/optics/unfold.html) — the
  build-only many optic (`embed: F[B] => T`); assemble one whole from
  an `F`-layer of parts — the algebra of a recursion scheme.
- [Writes that can fail](https://eo.constructive.dev/optics/conditional.html) —
  `ConditionalOptional` / `ConditionalPrism`: a write returns the new
  source or a `Conditional`
  rejection carrying every failure, on the ordinary `Affine` carrier;
  `lens.andThen(fallible)` joins a total optic to a fallible chain, and a
  traversal's write is all-or-nothing.
- [`JsonPrism`](https://eo.constructive.dev/integrations/circe.html#jsonprism) —
  cursor-backed JSON optic whose writes return the new document or a
  `Rejection` with every failure (strict or lenient misses);
  [multi-field foci](https://eo.constructive.dev/integrations/circe.html#multi-field-focus----fields-_a-_b)
  via `.fields`.
- [`JsonTraversal`](https://eo.constructive.dev/integrations/circe.html#jsontraversal-each) —
  `.each` traversal across JSON arrays, with the same `.fields` multi-field flavour.
- [`AvroPrism`](https://eo.constructive.dev/integrations/avro.html) —
  schema-aware Avro optic over `IndexedRecord`, with the same failure
  surface as `JsonPrism` (`Ior` reads, `Conditional` writes) plus a `.union[Branch]` macro for
  Avro union types. Triple input — parsed record, binary wire bytes,
  or Avro JSON.
- [`AvroFieldsPrism`](https://eo.constructive.dev/integrations/avro.html) — multi-
  field flavour of `AvroPrism`.
- [`AvroTraversal`](https://eo.constructive.dev/integrations/avro.html) — `.each`
  traversal across Avro arrays.
- [`AvroFieldsTraversal`](https://eo.constructive.dev/integrations/avro.html) —
  multi-field flavour of `AvroTraversal`.
- [`JsoniterPrism`](https://eo.constructive.dev/integrations/jsoniter.html) —
  AST-free JSON-bytes optic over jsoniter-scala, with the same cursor
  sugar as `JsonPrism` and writes that return the new bytes or a
  `Rejection` naming why (absent, wrong shape, malformed, decode or
  encode refused).
- [`IronPrism`](https://eo.constructive.dev/integrations/iron.html) —
  Iron refined types as lawful prisms: every runtime-checked
  refinement `A :| C` is a `Prism` `A ⇀ A :| C`, plus `RefinedType`
  newtypes and all-or-nothing container refinement (`eo-iron`).
- [Recursion schemes](https://eo.constructive.dev/optics/schemes.html) —
  cata / ana / hylo and the full typed zoo (para, apo, histo, futu,
  zygo, …) as composable optics (`eo-schemes`, laws in
  `eo-schemes-laws`).
- [ZIO integration](https://eo.constructive.dev/integrations/zio.html) —
  `ZEnvironment` service lens, `Ref` / `TRef` / `TMap` focus ops,
  `ZLayer` projection through `CanGet`, `Chunk` element optics, and
  optional sub-packages for zio-schema (`AccessorBuilder` optics, the
  untyped `DynamicValue` kit, `BinaryCodec` byte faces), zio-json
  (AST optics + `JsonCursor` bridge), and zio-prelude (`ZValidation`)
  (`eo-zio`).
- [Kyo integration](https://eo.constructive.dev/integrations/kyo.html) —
  `TypeMap` service lens, `Env` / `Layer` / `Var` focus ops,
  `Record.iso` / `Record.lens` for kyo Records, and the optional
  kyo-schema bridge: `Focus` → optics, codec byte-face prisms, and
  optics over the untyped `Structure.Value` tree (`eo-kyo`,
  JDK 25). **Experimental**: built on kyo 1.0.0-RC7, so it is outside
  the 2.x binary-compatibility promise until kyo 1.0.0 final ships.
- [chimney integration](https://eo.constructive.dev/integrations/chimney.html) —
  chimney's derived conversions as optics: `Transformer` → `Getter`,
  `Iso` → `Iso`, `Codec` → prism, `PartialTransformer` → a fold into
  chimney's result (a read that keeps chimney's errors), `Patcher` → write-only
  `Modify`, plus `.patch` to run chimney at an optic's focus and
  `.transformFocus` / `.transformImage` to build optics written with,
  or returning, another type (`eo-chimney`).

Every optic ships a discipline-checked law set in `eo-laws`, so
downstream projects can `checkAll` custom instances the same way they do
for cats typeclasses.

## Where to go next

- Getting started: <https://eo.constructive.dev/getting-started.html>
- Macro-derived optics (`generics`): <https://eo.constructive.dev/integrations/generics.html>
- One-pass copy builder (`eo-edit`): <https://eo.constructive.dev/integrations/edit.html>
- Recursion schemes (`schemes`): <https://eo.constructive.dev/optics/schemes.html>
- circe integration: <https://eo.constructive.dev/integrations/circe.html>
- Avro integration: <https://eo.constructive.dev/integrations/avro.html>
- jsoniter-scala integration: <https://eo.constructive.dev/integrations/jsoniter.html>
- Iron integration (refined types as prisms): <https://eo.constructive.dev/integrations/iron.html>
- ZIO integration: <https://eo.constructive.dev/integrations/zio.html>
- Kyo integration (Records, kyo-schema bridge): <https://eo.constructive.dev/integrations/kyo.html>
- Cookbook (recipes): <https://eo.constructive.dev/cookbook/index.html>
- Demo — a UPLC (Cardano Plutus Core) → JVM bytecode compiler built as a
  chain of lawful eo optics (two prisms around an iso), checked against the
  Scalus CEK machine:
  [`demos/uplc-jvm`](./demos/uplc-jvm/README.md)
- Benchmarks vs Monocle: [`BENCHMARKS.md`](./BENCHMARKS.md) (generated
  each sweep; B/op is the comparable metric, ns/op is directional)
- Composition gap analysis (research):
  [`docs/research/2026-04-23-composition-gap-analysis.md`](./docs/research/2026-04-23-composition-gap-analysis.md)

## Project status

`2.0.0` breaks binary compatibility with `1.x` on purpose (the artifacts
are renamed from `cats-eo*` to `eo*`; the CHANGELOG lists every change
with its migration). From here on, MiMa checks the whole `2.x` series on
JVM, Scala.js and Scala Native: every `2.x` release is binary-compatible
with `2.0.0`. The exception is `eo-kyo`, which is **experimental** and
outside that check while it builds on a kyo release candidate; the
exclusion lifts once kyo 1.0.0 final ships. The `0.x` releases made no
compatibility promise. Every release lists its changes
in [`CHANGELOG.md`](./CHANGELOG.md).

## License

Apache License 2.0. See [`LICENSE`](./LICENSE).

## Acknowledgements

- [cats](https://typelevel.org/cats/) — the typeclass foundation every
  carrier instance plugs into.
- [Monocle](https://www.optics.dev/Monocle/) — the prior art the
  optic-family vocabulary descends from, and the benchmark baseline.
- [Hearth](https://github.com/MateuszKubuszok/hearth) — the macro-commons
  library that powers `eo-generics`.
- [kindlings](https://github.com/MateuszKubuszok/kindlings) — the
  Hearth-powered codec-derivation library backing `eo-circe`
  (kindlings-circe-derivation) and `eo-avro`
  (kindlings-avro-derivation).
- [discipline](https://github.com/typelevel/discipline) — the rule-set
  harness behind `eo-laws`.
