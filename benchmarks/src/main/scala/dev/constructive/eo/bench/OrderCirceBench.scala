package dev.constructive.eo
package bench

import scala.compiletime.uninitialized

import io.circe.Json
import io.circe.syntax.*

import fixture.*
import circe.JsonFailure
import data.Conditional

/** Canonical-schema circe bench (plan 009, Phase 1 proof-of-concept).
  *
  * One realistic [[Order]] document, two foci, four baselines side-by-side per metric so a single
  * JMH report row tells the whole story:
  *
  *   - `eo*` — the EO `JsonPrism` / `JsonTraversal` `modify`, returning
  *     `Conditional[JsonFailure, Json]` (the document itself on success). The street focus adds
  *     three failure rows: `eoStreetStrictMiss` (the street is absent: a `Rejection` with the
  *     walk's reason), `eoStreetLenientMiss` (same document, `ConditionalMode.Lenient`: the input
  *     passes through) and `eoStreetRejected` (a hit whose write function refuses). The whole-focus
  *     writes are paired: `eoStreetPlace` (a partial put: decodes the old street, then writes)
  *     against `eoStreetCreate` (writes at the path, decoding nothing). Two more cover a street
  *     that does not decode (present but not a string): `eoStreetUnreadable` (a lenient `modify`
  *     refuses with `DecodeFailed` — it used to pass the document through) and
  *     `eoStreetCreateUnreadable` (`create` overwrites it).
  *   - `naive*` — decode the whole `Order`, rebuild via `copy`, re-encode (what you'd write without
  *     optics).
  *   - `hcursor*` — circe's `HCursor` navigation. `.top` replays the zipper to rebuild the root, so
  *     this is often *slower* than a full decode — a cautionary datapoint, not an optimum.
  *   - `direct*` — direct `JsonObject` surgery (rebuild only the touched parents, no cursor). The
  *     hand-written shape of what `JsonPrism` does, so it lands near `eo*`.
  *   - `monocle*` — decode to the case class, run a Monocle optic, re-encode. A general optics
  *     library that has *no* AST carrier, so it pays the same full decode/encode round-trip as
  *     `naive*` — a reference point alongside the hand-written baseline, not a separate story.
  *
  * Two foci:
  *   - **depth-3 scalar** `customer.address.street` — touched once. The `@Param size` makes the
  *     surrounding document grow, so the naive / monocle decode cost climbs while the cursor walk
  *     stays flat.
  *   - **array traversal** `lines[*].name` — uppercases every line name across an N-element array.
  *   - **array traversal read** `lines[*].price` — `eoSumPrices` folds circe's `JsonTraversal`
  *     through the generic optic (`to`, as a capability consumer does); `eoSumPricesMiss` folds a
  *     document whose lines all lack the price, under `Strict`.
  */
class OrderCirceBench extends JmhDefaults:

  import DomainCirce.{
    namesTraversal,
    pricesEach,
    refuseStreet,
    streetPrism,
    streetPrismLenient,
    given
  }
  import cats.instances.double.given

  @Param(Array("8", "64", "512"))
  var size: Int = uninitialized

  var order: Order = uninitialized
  var json: Json = uninitialized

  /** [[json]] without `customer.address.street` — the miss rows' document. */
  var streetless: Json = uninitialized

  /** [[json]] with `customer.address.street` a number — the document of the rows whose street does
    * not decode.
    */
  var streetCorrupt: Json = uninitialized

  /** [[json]] with no line's `price` — the strict traversal read-miss row's document. */
  var priceless: Json = uninitialized

  @Setup(Level.Iteration)
  def init(): Unit =
    order = Domain.mkOrder(size)
    json = order.asJson
    streetless =
      json.hcursor.downField("customer").downField("address").downField("street").delete.top.get
    streetCorrupt = json
      .hcursor
      .downField("customer")
      .downField("address")
      .downField("street")
      .set(Json.fromInt(1))
      .top
      .get
    priceless = json
      .hcursor
      .downField("lines")
      .withFocus(_.mapArray(_.map(_.mapObject(_.remove("price")))))
      .top
      .get

  // ---- depth-3 scalar: customer.address.street ----------------------

  @Benchmark def eoStreet: Conditional[JsonFailure, Json] =
    streetPrism.modify(_.toUpperCase)(json)

  @Benchmark def eoStreetStrictMiss: Conditional[JsonFailure, Json] =
    streetPrism.modify(_.toUpperCase)(streetless)

  @Benchmark def eoStreetLenientMiss: Conditional[JsonFailure, Json] =
    streetPrismLenient.modify(_.toUpperCase)(streetless)

  @Benchmark def eoStreetRejected: Conditional[JsonFailure, Json] =
    streetPrism.modify(refuseStreet)(json)

  @Benchmark def eoStreetUnreadable: Conditional[JsonFailure, Json] =
    streetPrismLenient.modify(_.toUpperCase)(streetCorrupt)

  @Benchmark def eoStreetCreateUnreadable: Conditional[JsonFailure, Json] =
    streetPrismLenient.create("Broadway")(streetCorrupt)

  @Benchmark def eoStreetPlace: Conditional[JsonFailure, Json] =
    streetPrismLenient.place("Broadway")(json)

  @Benchmark def eoStreetCreate: Conditional[JsonFailure, Json] =
    streetPrismLenient.create("Broadway")(json)

  @Benchmark def naiveStreet: Json =
    json
      .as[Order]
      .map(o =>
        o.copy(customer =
          o.customer
            .copy(address = o.customer.address.copy(street = o.customer.address.street.toUpperCase))
        )
      )
      .toOption
      .get
      .asJson

  // hcursor walk: `.top` replays the zipper from the focus back to the root
  // to rebuild — the surprising "slower than a full decode" cost.
  @Benchmark def hcursorStreet: Json =
    json
      .hcursor
      .downField("customer")
      .downField("address")
      .downField("street")
      .withFocus(_.mapString(_.toUpperCase))
      .top
      .get

  // Direct AST surgery: destructure the JsonObjects on the path and rebuild
  // only the touched parents — no cursor, no `.top` rewalk. The hand-written
  // shape of what `JsonPrism` does internally.
  @Benchmark def directStreet: Json =
    (for
      obj <- json.asObject
      cust <- obj("customer").flatMap(_.asObject)
      addr <- cust("address").flatMap(_.asObject)
      street <- addr("street").flatMap(_.asString)
    yield
      val addr2 = addr.add("street", Json.fromString(street.toUpperCase))
      val cust2 = cust.add("address", Json.fromJsonObject(addr2))
      Json.fromJsonObject(obj.add("customer", Json.fromJsonObject(cust2)))
    ).getOrElse(json)

  @Benchmark def monocleStreet: Json =
    val o = json.as[Order].toOption.get
    DomainMonocle.street.modify(_.toUpperCase)(o).asJson

  // ---- array traversal: lines[*].name -------------------------------

  // ---- array traversal read through the generic optic: lines[*].price ---

  @Benchmark def eoSumPrices: Double = pricesEach.foldMap(identity[Double])(json)

  // Every line misses its price (Strict): the read builds no rejection.
  @Benchmark def eoSumPricesMiss: Double = pricesEach.foldMap(identity[Double])(priceless)

  @Benchmark def eoNames: Conditional[JsonFailure, Json] =
    namesTraversal(json)

  @Benchmark def naiveNames: Json =
    json
      .as[Order]
      .map(o => o.copy(lines = o.lines.map(li => li.copy(name = li.name.toUpperCase))))
      .toOption
      .get
      .asJson

  @Benchmark def hcursorNames: Json =
    json
      .hcursor
      .downField("lines")
      .withFocus(
        _.mapArray(
          _.map(
            _.mapObject(obj =>
              obj("name").flatMap(_.asString).fold(obj) { s =>
                obj.add("name", Json.fromString(s.toUpperCase))
              }
            )
          )
        )
      )
      .top
      .get

  // Direct AST surgery: rebuild the `lines` array in place, no cursor.
  @Benchmark def directNames: Json =
    (for
      obj <- json.asObject
      arr <- obj("lines").flatMap(_.asArray)
    yield
      val arr2 = arr.map(
        _.mapObject(o =>
          o("name").flatMap(_.asString).fold(o)(s => o.add("name", Json.fromString(s.toUpperCase)))
        )
      )
      Json.fromJsonObject(obj.add("lines", Json.fromValues(arr2)))
    ).getOrElse(json)

  @Benchmark def monocleNames: Json =
    val o = json.as[Order].toOption.get
    DomainMonocle.names.modify(_.toUpperCase)(o).asJson
