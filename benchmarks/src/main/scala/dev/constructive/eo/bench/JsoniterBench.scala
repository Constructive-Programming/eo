package dev.constructive.eo
package bench

import scala.compiletime.uninitialized

import io.circe.Json
import io.circe.parser.parse as circeParse

import fixture.*
import fixture.DomainJsoniter.Written

/** `eo-jsoniter` vs `eo-circe` on the canonical [[Order]] — the cross-EO comparison the
  * `Order*Bench` baselines don't cover (those pit one backend against native/naive/monocle).
  *
  * eo-jsoniter walks the raw `Array[Byte]`; eo-circe parses the same bytes to an AST and drills it.
  * Parsing is part of eo-circe's realistic workflow, so the `c*` rows always `circeParse(bytes)`
  * first — the comparison is "byte-walk" vs "parse + AST-walk" on identical input.
  *
  * Foci, all on the shared schema + shared codecs ([[fixture.DomainJsoniter]] /
  * [[fixture.DomainCirce]]):
  *   - **read `$.id`** (depth-1 `Long`) and **read `$.customer.address.street`** (depth-3 `String`)
  *     — two depths confirm the byte-walk's advantage doesn't degrade as the focus sinks.
  *   - **fold `$.lines[*].price`** — array aggregation; a fold must visit every element either way,
  *     so this is the case where the gap is narrowest.
  *   - **miss `$.customer.absent`** — eo-jsoniter only. A typed circe codec can't drill a
  *     non-existent field, so there's no honest circe peer; this row is the byte-walker's own
  *     hit-vs-miss cost, not a cross-library comparison. `jMiss` is `Lenient`, `jMissStrict` the
  *     default `Strict` (a read builds no rejection in either), and `jSumAbsentStrict` a strict
  *     traversal fold over `$.lines[*].absent`, every element a miss.
  *   - **`.replace` / `.modify` `$.id`** — jsoniter splices the byte span; eo-circe modifies the
  *     AST and re-emits via `noSpaces`. A jsoniter write returns `Conditional[JsoniterFailure,
  *     Array[Byte]]`: the new document, or the `Rejection` saying why it was refused.
  *   - **jsoniter write failures** (eo-jsoniter only): `jModifyAbsentLenient` (a miss passes the
  *     document through, allocating nothing), `jModifyAbsentStrict` (a miss is a `Rejection` naming
  *     the path) and `jModifyIdRejected` (a hit whose write function refuses).
  *   - **`.modify` `$.lines[*].price`** (`jModifyPrices`) — the traversal write: every price
  *     decoded, re-encoded and spliced in one pass, all-or-nothing.
  *
  * `@Param size` grows the surrounding document so the parse cost (circe) climbs while the
  * byte-walk (jsoniter) stays focus-local.
  */
class JsoniterBench extends JmhDefaults:

  import DomainJsoniter.given
  import cats.instances.double.given
  import cats.instances.long.given
  import cats.instances.string.given

  @Param(Array("8", "64", "512"))
  var size: Int = uninitialized

  var bytes: Array[Byte] = uninitialized

  @Setup(Level.Iteration)
  def init(): Unit =
    bytes = writeToArray(Domain.mkOrder(size))

  private def json: Json = circeParse(new String(bytes, "UTF-8")).getOrElse(Json.Null)

  // ---- read $.id (depth-1, Long) ------------------------------------

  @Benchmark def jReadId: Long = DomainJsoniter.idPrism.foldMap(identity[Long])(bytes)
  @Benchmark def cReadId: Long = DomainCirce.idPrism.foldMap(identity[Long])(json)

  // ---- read $.customer.address.street (depth-3, String) -------------

  @Benchmark def jReadStreet: String = DomainJsoniter.streetPrism.foldMap(identity[String])(bytes)
  @Benchmark def cReadStreet: String = DomainCirce.streetPrism.foldMap(identity[String])(json)

  // ---- fold $.lines[*].price ----------------------------------------

  @Benchmark def jSumPrices: Double =
    DomainJsoniter.pricesTraversal.foldMap(identity[Double])(bytes)

  @Benchmark def cSumPrices: Double = DomainCirce.pricesFold.foldMap(identity[Double])(json)

  // ---- miss $.customer.absent (eo-jsoniter only — see scaladoc) -----

  @Benchmark def jMiss: Long = DomainJsoniter.absentPrism.foldMap(identity[Long])(bytes)

  // The same read miss in the default `Strict` mode: a read pays for no write's rejection.
  @Benchmark def jMissStrict: Long =
    DomainJsoniter.absentPrismStrict.foldMap(identity[Long])(bytes)

  // A strict traversal read where every element misses.
  @Benchmark def jSumAbsentStrict: Long =
    DomainJsoniter.absentTraversalStrict.foldMap(identity[Long])(bytes)

  // ---- .replace / .modify $.id --------------------------------------

  @Benchmark def jReplaceId: Written[Array[Byte]] = DomainJsoniter.idPrism.replace(99L)(bytes)

  @Benchmark def cReplaceId: String =
    DomainCirce.idPrism.create(99L)(json).getOrElse(Json.Null).noSpaces

  @Benchmark def jModifyId: Written[Array[Byte]] = DomainJsoniter.idPrism.modify(_ * 10)(bytes)

  @Benchmark def cModifyId: String =
    DomainCirce.idPrism.modify(_ * 10)(json).getOrElse(Json.Null).noSpaces

  // ---- jsoniter write failures and the traversal write --------------

  @Benchmark def jModifyAbsentLenient: Written[Array[Byte]] =
    DomainJsoniter.absentPrism.modify(_ + 1)(bytes)

  @Benchmark def jModifyAbsentStrict: Written[Array[Byte]] =
    DomainJsoniter.absentPrismStrict.modify(_ + 1)(bytes)

  @Benchmark def jModifyIdRejected: Written[Array[Byte]] =
    DomainJsoniter.idPrism.modify(DomainJsoniter.refuseId)(bytes)

  @Benchmark def jModifyPrices: Written[Array[Byte]] =
    DomainJsoniter.pricesTraversal.modify(_ * 2)(bytes)
