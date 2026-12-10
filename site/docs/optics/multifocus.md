# MultiFocus

Two carriers focus many values at once. Choose by the shape of the
index space:

| Shape of the foci | Optic | Carrier | Example |
|-------------------|-------|---------|---------|
| a varying number, found in the source | `MultiFocus` | `MultiFocus[F][X, A] = (X, F[A])` | the elements of a list, the children of a tree node |
| one per coordinate of a fixed index space | `Indexed` (Grates and Glasses) | `GlassF[I][X, A] = (context: X, values: I => A)` | a setting per environment, a reading per sensor |

The two stay apart because they nest differently. Nesting two
containers concatenates their foci. Nesting two tabulations makes a
grid, and a single shared index could address only its diagonal, so
`Indexed` composes with a product index instead.

## Containers: MultiFocus

`MultiFocus[F][X, A] = (X, F[A])` pairs a structural leftover `X`
with an `F`-shaped focus vector. `List`, `PSVec`, `Option` and other
containers supply the mapping, folding and traversal.

### Sub-shapes

| Sub-shape | Container | What it's for |
|-----------|-----------|---------------|
| Algebraic lens | `F: Functor` | Batch-relative rewrites and broadcasts, or a single-focus optic lifted over a container. |
| Aggregation (historically Kaleidoscope) | `F: Functor` | `.collectWith` / `.collectMap`; List additionally supports `.collectList`. |
| PowerSeries | `PSVec` | `Traversal.each`, downstream composition, and specialized flattening/reconstruction fast paths. |
| Fixed-arity traversal | `PSVec` | `Traversal.two`, `three`, and `four`; these remain ordinary container traversals. |

The available operations depend on the container's typeclasses and
the reconstruction algebra, not merely the source and target types.

### The capability set

```scala mdoc:silent
import cats.data.ZipList
import cats.instances.list.given
import cats.instances.option.given
import dev.constructive.eo.optics.Optic.*
import dev.constructive.eo.data.MultiFocus
import dev.constructive.eo.data.MultiFocus.given
import dev.constructive.eo.data.MultiFocus.{collectList, collectMap, collectWith}

val listMF = MultiFocus.apply[List, Int]
```

#### `.modify` — `Functor[F]`

```scala mdoc
listMF.modify(_ + 1)(List(1, 2, 3))
```

`mfFunctor` supplies `ForgetfulFunctor`. Mapping keeps the focus
vector's shape; reconstruction receives this source's observed context.

#### `.foldMap` — `Foldable[F]`

```scala mdoc
listMF.foldMap(identity[Int])(List(1, 2, 3, 4))
```

`mfFold` supplies `ForgetfulFold`; this is a read-only aggregation.

#### `.modifyF` — `Traverse[F]`

```scala mdoc:silent
def safeRecip(d: Double): Option[Double] =
  if d == 0.0 then None else Some(1.0 / d)
val doubleMF = MultiFocus.apply[List, Double]
```

```scala mdoc
doubleMF.modifyF[Option](safeRecip)(List(1.0, 2.0, 4.0))
doubleMF.modifyF[Option](safeRecip)(List(1.0, 0.0, 4.0))
```

`mfTraverse` supplies `ForgetfulTraverse[MultiFocus[F], Applicative]`.
The chosen effect determines failure and sequencing.

#### `.collectMap` — Functor-broadcast aggregation

```scala mdoc:silent
val zipMF = MultiFocus.apply[ZipList, Double]
```

```scala mdoc
zipMF.collectMap[Double](zl => zl.value.sum / zl.value.size.toDouble)(
  ZipList(List(1.0, 2.0, 3.0, 4.0))
)
```

`.collectMap[B](agg: F[A] => B)` computes a summary and maps that
value into every focus position, preserving the container shape.

#### `.collectWith` — the algebraic-lens universal

`.collectWith(agg: F[A] => A => B)` computes a per-position function
from the whole batch once, then maps it over the focus vector.
It requires `Functor[F]`. `collectMap(agg)` is the constant-function
case; `modify(f)` is the batch-independent case (laws MF4 / MF5).

```scala mdoc
zipMF.collectWith { zl =>
  val mean = zl.value.sum / zl.value.size.toDouble
  v => v - mean
}(ZipList(List(1.0, 2.0, 3.0, 4.0)))

MultiFocus.pApply[List, Double, (Double, Double)].collectWith { xs =>
  val mean = xs.sum / xs.size
  v => (v, v - mean)
}(List(1.0, 2.0, 3.0, 4.0))
```

#### `.collectList` — singleton focus vector

```scala mdoc
listMF.collectList(_.sum)(List(1, 2, 3, 4))
```

This List-only operation passes `List(agg(foci))` to `from`, with
the context returned by this source's `to`. **The singleton guarantee
is about the focus vector, not the reconstructed source.**

`MultiFocus.apply[List, A]` and `pApply[List, A, B]` reconstruct by
identity, so they return a singleton List for any input length.
Other optics can retain surrounding structure or a miss branch.
Shape/count-coupled composites can reject the cardinality mismatch:
their observed context may require more or fewer than one written
focus. Neither `S = List[A]` nor `T = List[B]` promises that arbitrary
`collectList` calls work. Use shape-preserving `collectMap` /
`collectWith` when reconstruction requires the original focus count.

#### Why two collect variants

Mapping a summary preserves shape; supplying a singleton vector changes
the focus count. These are different operations. The historical
`Reflector[List]` chose a singleton, while `Reflector[ZipList]`
broadcast into existing positions. The explicit split preserves
that distinction without suggesting that every reconstruction supports
cardinality changes.

### Composability profile

#### Inbound bridges

| Bridge | Composer | Container constraints |
|--------|----------|-----------------------|
| `Iso → MF[F]` | `forgetful2multifocus` | `Applicative + Foldable` |
| `Lens → MF[F]` | `tuple2multifocus` | `Applicative + Foldable` |
| `Prism → MF[F]` | `either2multifocus` | `Alternative + Foldable` |
| `Optional → MF[F]` | `affine2multifocus` | `Alternative + Foldable` |
| `Forget[F] → MF[F]` | `forget2multifocus` | none |

The `PSVec`-specialized Lens / Prism / Optional bridges construct
singleton or empty vectors directly. Their private
`MultiFocusSingleton` / `MultiFocusPSMaybeHit` markers support the
flattening fast paths.

#### Same-carrier `.andThen`

The generic `mfAssoc` requires `Traverse[F] + MultiFocusFromList`.
It records inner contexts and counts, flattens the focus vectors, and
re-slices on reconstruction. `mfAssocPSVec` implements the same
container semantics with specialized builders and parallel-array
context storage.

#### Outbound — ModifyF and read-only Forget

```scala mdoc:silent
import dev.constructive.eo.compose.Composer
import dev.constructive.eo.data.ModifyF
val modify = summon[Composer[MultiFocus[List], ModifyF]].to(listMF)
```

```scala mdoc
modify.modify(_ * 2)(List(1, 2, 3))
```

`multifocus2modify[F: Functor]` provides a write-oriented projection.
`multifocus2forget[F]` drops the context for read-only `Forget[F]`
optics, restricted to `T = Unit`: dropping context cannot reconstruct
an arbitrary target.

#### Composition limits

Different containers need an explicit relationship to convert focus
vectors; no generic `F[A] => G[A]` exists. The same-container
`Forget[F]` escape does not supply that relationship. MultiFocus and
`Indexed` do not compose with each other: see
[Composing Indexed optics](#composing-indexed-optics).

### MultiFocus constructors

- `MultiFocus.apply[F, A]`: container identity reconstruction.
- `MultiFocus.pApply[F, A, B]`: type-changing container reconstruction.
- `MultiFocus.fromLensF`, `fromPrismF`, `fromOptionalF`: lift a
  single-focus optic over a container-valued focus.
- `Traversal.each` / `pEach`, `two` / `three` / `four`: PSVec-backed
  container traversals.

The [Cookbook](../cookbook/navigating-structures.md#compute-aggregations)
shows container aggregation and batch-relative rewrites. For chains
that continue through collections, use `Traversal.each` / `pEach`,
including `Lens → each → Lens` and recursive `Plated` traversals.

## Fixed index spaces: Indexed

Use `Indexed` when every coordinate of a fixed index space has a
value: settings for every environment, readings at every sensor, or
a grid formed by nesting those shapes. Reads address a coordinate;
writes supply a value for every coordinate. `Indexed` replaces the
Function1-based Grate of eo 1.x.

The optic lives in `dev.constructive.eo.optics.Indexed`. Its carrier,
defined in `data/Glass.scala`, is the named tuple:

```scala
type GlassF[I] = [X, A] =>> (context: X, values: I => A)
```

`to` splits a source into a residual context `X` and a tabulation
`I => A`; `from` rebuilds the target from a context and new values.
Two names describe what `X` holds:

- A **Glass** keeps source metadata in `X`: a device label, an
  installation name. `Indexed.Aux[S, T, A, B, I, X0]` names a
  particular `X`.
- A **Grate** keeps nothing: `Indexed.Grate[S, A, I]` fixes
  `X = Unit`, and `Indexed.PGrate[S, T, A, B, I]` is its
  type-changing form.

`Index` is a different thing: it gives an `Optional` for a
collection entry that may be missing. `Indexed` is total over its
index; it neither inserts nor removes coordinates.

### The smallest glass

A glass over `Boolean => Int`, built from a cats `Representable`
witness. `at` reads one coordinate, `modify` sees the index as well
as the value, and `replace` fills every coordinate.

```scala mdoc:silent:reset
import cats.Representable
import cats.instances.function.given
import dev.constructive.eo.optics.Indexed
import dev.constructive.eo.data.GlassF

val booleanReader = summon[Representable.Aux[[a] =>> Boolean => a, Boolean]]
val paymentGlass = Indexed.representable[[a] =>> Boolean => a, Int](booleanReader)
val payment: Boolean => Int = b => if b then 100 else 0
```

```scala mdoc
paymentGlass.at(true)(payment)
val adjusted = paymentGlass.modify((i, a) => if i then a + 1 else a)(payment)
(adjusted(false), adjusted(true))
val cleared = paymentGlass.replace(0)(payment)
(cleared(false), cleared(true))
```

### Environment-dependent settings

A reader over named environments is a small, useful product. Rather
than choose one environment, a Grate rewrites the settings for all
of them. Each environment also records the Git commit it deploys.
Pass an explicit `Representable.Aux` witness so the concrete index
stays `Environment`, not an abstract `Representation`.

```scala mdoc:silent
sealed trait Environment:
  def gitSha: String

object Environment:
  case object Dev extends Environment:
    val gitSha: String = "0292103"
  case object Prod extends Environment:
    val gitSha: String = "8f14e45"

type ByEnvironment[A] = Environment => A

val environments: Representable.Aux[ByEnvironment, Environment] =
  summon[Representable.Aux[ByEnvironment, Environment]]

val settings: Indexed.Grate[ByEnvironment[Int], Int, Environment] =
  Indexed.representable[ByEnvironment, Int](environments)

val timeout: ByEnvironment[Int] =
  case Environment.Dev  => 5
  case Environment.Prod => 30

val path: ByEnvironment[String] = env =>
  if env == Environment.Prod then "/opt/app/" else s"/dev/app/${env.gitSha}"
require(path(Environment.Dev) == "/dev/app/0292103")
require(path(Environment.Prod) == "/opt/app/")
```

`modify` supplies **both the index and the old value**; `replace`
broadcasts to the entire index space.

```scala mdoc:silent
val tuned = settings.modify((env, seconds) =>
  if env == Environment.Prod then seconds + 10 else seconds
)(timeout)
val maintenance = settings.replace(60)(timeout)
```

```scala mdoc
settings.at(Environment.Prod)(timeout)
(path(Environment.Dev), path(Environment.Prod))
(tuned(Environment.Dev), tuned(Environment.Prod))
(maintenance(Environment.Dev), maintenance(Environment.Prod))
```

A type-changing write can render the whole product as user-facing
settings:

```scala mdoc:silent
val renderSettings: Indexed.PGrate[
  ByEnvironment[Int], ByEnvironment[String], Int, String, Environment
] = Indexed.representableP[ByEnvironment, Int, String](environments)
val rendered = renderSettings.modify((env, seconds) =>
  s"${env}: ${seconds}s"
)(timeout)
require(rendered(Environment.Dev) == "Dev: 5s")
require(rendered(Environment.Prod) == "Prod: 30s")
val disabled = renderSettings.replace("disabled")(timeout)
```

```scala mdoc
(rendered(Environment.Dev), rendered(Environment.Prod))
(disabled(Environment.Dev), disabled(Environment.Prod))
```

With `X = Unit`, rebuilding needs no previous source:

```scala mdoc:silent
val fresh = settings.from((context = (), values = (env: Environment) =>
  if env == Environment.Prod then 45 else 10
))
```

```scala mdoc
(fresh(Environment.Dev), fresh(Environment.Prod))
```

### Nested settings: the full grid

Now each environment holds settings for three priorities: `Low`,
`Mid` and `High`. The two axes have different types and sizes.
Composition creates all **six** coordinates, not a shared-index
diagonal.

```scala mdoc:silent
enum Priority:
  case Low, Mid, High

type ByPriority[A] = Priority => A
val priorities = summon[Representable.Aux[ByPriority, Priority]]
val prioritySettings = Indexed.representable[ByPriority, Int](priorities)

val rows = Indexed.representable[
  ByEnvironment, ByPriority[Int]
](environments)
val grid = rows.andThen(prioritySettings)

val timeouts: ByEnvironment[ByPriority[Int]] = env => priority =>
  timeout(env) + priority.ordinal * 2

def gridValues(g: ByEnvironment[ByPriority[Int]]): (Int, Int, Int, Int, Int, Int) =
  (
    g(Environment.Dev)(Priority.Low), g(Environment.Dev)(Priority.Mid),
    g(Environment.Dev)(Priority.High), g(Environment.Prod)(Priority.Low),
    g(Environment.Prod)(Priority.Mid), g(Environment.Prod)(Priority.High)
  )
```

The composite's index is the **product** `(Environment, Priority)`,
so an update can target Dev's high-priority channel alone:

```scala mdoc:silent
val priorityDev = grid.modify((coordinate, seconds) =>
  if coordinate == (Environment.Dev, Priority.High) then seconds + 100 else seconds
)(timeouts)
val allMaintenance = grid.replace(60)(timeouts)
require(gridValues(priorityDev) == (5, 7, 109, 30, 32, 34))
require(gridValues(allMaintenance) == (60, 60, 60, 60, 60, 60))
```

```scala mdoc
grid.at((Environment.Dev, Priority.High))(timeouts)
gridValues(priorityDev)
gridValues(allMaintenance)
```

The equality test on coordinates is this application's choice, not
a requirement of `Indexed`. `at` is a read, **not a one-coordinate
setter**: an arbitrary index type need not supply equality.

Both parts are Grates, yet the composite is not:
[composing](#composing-indexed-optics) keeps the residual context
`(Unit, Environment => Unit)`, so do not annotate `grid` as
`Indexed.Grate`.

### Device readings: a context-bearing Glass

A device has a reading for every named sensor and a label that must
survive updates. Its total `Sensor => A` tabulation supports both
`Device[Int]` measurements and type-changing writes to
`Device[String]`:

```scala mdoc:silent
enum Sensor:
  case Humidity, Temperature, Preasure

case class Device[A](label: String, readings: Sensor => A)
```

Every `Sensor` has an `A`, so the focus needs neither `Option` nor a
missing-reading policy. The label is the residual `X`; the readings
are the values being rewritten:

```scala mdoc:silent
def device[A, B]: Indexed.Aux[
  Device[A], Device[B], A, B, Sensor, String
] =
  Indexed.apply[Device[A], Device[B], A, B, Sensor, String](
    source => (source.label, source.readings)
  )((label, values) => Device[B](label, values))

val readings = device[Int, Int]
val boiler = Device[Int](
  "boiler",
  sensor => sensor match
    case Sensor.Humidity    => 40
    case Sensor.Temperature => 20
    case Sensor.Preasure    => 1010
)
```

Calibration sees the sensor name as well as its reading. Broadcast
replacement zeroes **all three** readings. Both keep the label:

```scala mdoc:silent
val calibrated = readings.modify((sensor, value) =>
  value + (if sensor == Sensor.Temperature then 2 else 1)
)(boiler)
val reset = readings.replace(0)(boiler)
require(calibrated.label == boiler.label)
require(reset.label == boiler.label)
require(readings.at(Sensor.Humidity)(calibrated) == 41)
require(readings.at(Sensor.Temperature)(calibrated) == 22)
require(Sensor.values.forall(sensor => readings.at(sensor)(reset) == 0))
```

```scala mdoc
(
  calibrated.label,
  readings.at(Sensor.Humidity)(calibrated),
  readings.at(Sensor.Temperature)(calibrated),
  readings.at(Sensor.Preasure)(calibrated)
)
(reset.label, reset.readings(Sensor.Temperature), reset.readings(Sensor.Preasure))
```

`from` accepts **any** context and values, not only ones that came
from `to`. The carrier's named fields make that contract explicit:

```scala mdoc:silent
val supplied: GlassF[Sensor][String, Int] =
  (
    context = "outdoor",
    values = (sensor: Sensor) => sensor match
      case Sensor.Humidity    => 75
      case Sensor.Temperature => 12
      case Sensor.Preasure    => 1012
  )
val outdoor = readings.from(supplied)
val recovered = readings.to(outdoor)
require(recovered.context == supplied.context)
require(Sensor.values.forall(sensor => recovered.values(sensor) == supplied.values(sensor)))
val roundTrip = readings.from(readings.to(boiler))
require(roundTrip.label == boiler.label)
require(Sensor.values.forall(sensor => roundTrip.readings(sensor) == boiler.readings(sensor)))

val reports = device[Int, String].modify((sensor, value) =>
  s"$sensor: $value"
)(boiler)
require(reports.label == boiler.label)
require(reports.readings(Sensor.Temperature) == "Temperature: 20")
```

```scala mdoc
(
  outdoor.label,
  recovered.values(Sensor.Humidity),
  recovered.values(Sensor.Temperature),
  recovered.values(Sensor.Preasure)
)
(reports.label, reports.readings(Sensor.Temperature))
```

Unlike the Grate above, this Glass needs a `String` context to
rebuild. It needs no old source, but values alone are not enough.
A hand-written `Indexed.apply` must satisfy both round trips:
`from(to(source))` recovers the source, and `to(from(bundle))`
recovers any context and values pointwise. Functions are compared
at their coordinates here, not with Scala function equality. A
polymorphic constructor also needs the matching target-side
decomposition to state the second law.

### Rebuild a grid without losing device metadata

An installation holds a device in each environment. Compose its
environment axis with the sensor axis to keep **each device's
label**, not just the installation's label or one representative
device.

```scala mdoc:silent
case class Installation[A](label: String, devices: ByEnvironment[Device[A]])

def installationOf[A, B]: Indexed.Aux[
  Installation[A], Installation[B], Device[A], Device[B], Environment, String
] =
  Indexed.apply[
    Installation[A], Installation[B], Device[A], Device[B], Environment, String
  ](source => (source.label, source.devices))((label, values) => Installation[B](label, values))

val installationRows = installationOf[Int, Int]
val installationGrid = installationRows.andThen(readings)

val installation = Installation[Int](
  "plant",
  env => env match
    case Environment.Dev =>
      Device[Int]("dev-boiler", sensor => sensor match
        case Sensor.Humidity    => 20
        case Sensor.Temperature => 10
        case Sensor.Preasure    => 1000
      )
    case Environment.Prod =>
      Device[Int](
        "prod-boiler",
        sensor => sensor match
          case Sensor.Humidity    => 50
          case Sensor.Temperature => 30
          case Sensor.Preasure    => 1010
      )
)

val original = installationGrid.to(installation)
val rebuilt = installationGrid.from((
  context = original.context,
  values = (coordinate: (Environment, Sensor)) =>
    (if coordinate._1 == Environment.Prod then 300 else 100) + coordinate._2.ordinal
))

require(rebuilt.label == "plant")
require(rebuilt.devices(Environment.Dev).label == "dev-boiler")
require(rebuilt.devices(Environment.Prod).label == "prod-boiler")
require(installationGrid.at((Environment.Dev, Sensor.Temperature))(rebuilt) == 101)
require(installationGrid.at((Environment.Prod, Sensor.Humidity))(rebuilt) == 300)
require(installationGrid.at((Environment.Dev, Sensor.Preasure))(rebuilt) == 102)

val blankInstallation = installationGrid.replace(0)(installation)
require(blankInstallation.label == installation.label)
require(blankInstallation.devices(Environment.Dev).label == installation.devices(Environment.Dev).label)
require(blankInstallation.devices(Environment.Prod).label == installation.devices(Environment.Prod).label)
require(List(Environment.Dev, Environment.Prod).forall(env =>
  Sensor.values.forall(sensor => installationGrid.at((env, sensor))(blankInstallation) == 0)
))
```

```scala mdoc
(
  original.context._1,
  original.context._2(Environment.Dev),
  original.context._2(Environment.Prod)
)
(rebuilt.label, rebuilt.devices(Environment.Dev).label, rebuilt.devices(Environment.Prod).label)
(
  installationGrid.at((Environment.Dev, Sensor.Humidity))(rebuilt),
  installationGrid.at((Environment.Dev, Sensor.Temperature))(rebuilt),
  installationGrid.at((Environment.Dev, Sensor.Preasure))(rebuilt),
  installationGrid.at((Environment.Prod, Sensor.Humidity))(rebuilt),
  installationGrid.at((Environment.Prod, Sensor.Temperature))(rebuilt),
  installationGrid.at((Environment.Prod, Sensor.Preasure))(rebuilt)
)
(
  blankInstallation.label,
  blankInstallation.devices(Environment.Dev).label,
  blankInstallation.devices(Environment.Prod).label,
  installationGrid.at((Environment.Dev, Sensor.Humidity))(blankInstallation),
  installationGrid.at((Environment.Prod, Sensor.Preasure))(blankInstallation)
)
```

Here `X` is `(String, Environment => String)`: the installation
label and a tabulation of device labels. `from` pairs each new
sensor row with its own label before rebuilding the outer structure,
and `modify` and `replace` follow the same rule.

### Composing Indexed optics

- **Product index.** `Indexed`'s own `andThen` pairs the indexes, as
  in the grids above. Nesting three levels gives nested pairs, so
  comparing the two groupings of a three-level composite needs an
  explicit reassociation.
- **Composing two Grates does not give a Grate.** The composite keeps
  the residual context `(outer.X, I => inner.X)` even when both
  contexts are `Unit`, so its `X` is `(Unit, I => Unit)`. It is a
  general `Indexed` (a Glass), and cannot be annotated as
  `Indexed.Grate`.
- **No classical bridges.** No `Composer` connects the classical
  families or `MultiFocus` to `GlassF[I]`, and there is no
  `AssociativeFunctor[GlassF[I]]`. The classical composition matrix
  promises no Glass seams.
- **Write-only inner optics.** The writable-outer `Optic` extension
  accepts `glass.andThen(modify)` with a `Modify` inner. That is not
  a Glass `Composer` bridge, and it does not give the reverse
  direction.
- **Combining sources.** `zip` and `collect` are not installed:
  choosing the residual context when combining Glass sources needs
  its own design.

### Indexed constructors

- `Indexed.representable(r)`: a monomorphic `Grate` from a cats
  `Representable` witness; `representableP(r)` is the type-changing
  `PGrate`.
- `Indexed.apply`: a hand-written split and rebuild (a Glass, when
  its `X` carries metadata).
- `Indexed.iso`: a single `Unit` coordinate; `Indexed.unit` is the
  type-changing identity at that coordinate.

`Grate` and `PGrate` are type aliases inside `Indexed`; there is no
top-level `Grate` companion.

For the surrounding optic families, see the
[Optics reference](README.md); for task-oriented examples, see the
[Cookbook](../cookbook/README.md).
