package dev.constructive.eo
package bench
package fixture

import cats.instances.list.given
import hearth.kindlings.circederivation.KindlingsCodecAsObject
import io.circe.{Codec, Json}

import circe.{codecPrism, JsonFailure, JsonPrism, JsonTraversal}
import data.{ConditionalMode, Conditional}
import optics.{Lens as EoLens, Traversal as EoTraversal}

/** circe `Codec.AsObject` instances and EO circe optics for the canonical [[Order]] schema, shared
  * by every circe-flavoured bench (`OrderCirceBench`, `OpticBuildBench`, the eo-circe side of
  * `JsoniterBench`).
  *
  * Centralised here — rather than re-derived in each bench companion — so the codecs and the foci
  * are defined exactly once and every bench measures the *same* optic against the *same* document.
  */
object DomainCirce:

  // ---- codecs (every type on every focus path) ----------------------

  given Codec.AsObject[Address] = KindlingsCodecAsObject.derived
  given Codec.AsObject[Customer] = KindlingsCodecAsObject.derived
  given Codec.AsObject[LineItem] = KindlingsCodecAsObject.derived
  given Codec.AsObject[Order] = KindlingsCodecAsObject.derived

  // ---- EO circe optics ----------------------------------------------

  /** depth-1 scalar `$.id` (`Long`). */
  val idPrism: JsonPrism[Long] = codecPrism[Order].field(_.id)

  /** depth-3 scalar `$.customer.address.street` (`String`). */
  val streetPrism: JsonPrism[String] =
    codecPrism[Order].field(_.customer).field(_.address).field(_.street)

  /** [[streetPrism]] passing a document without the street through instead of refusing it. */
  val streetPrismLenient: JsonPrism[String] =
    streetPrism.withConditionalMode(ConditionalMode.Lenient)

  /** A write function that refuses every focus — the `eoStreetRejected` row. */
  val refuseStreet: String => Conditional[JsonFailure, String] =
    _ => Conditional.reject(JsonFailure.PathMissing(circe.PathStep.Field("street")))

  /** array fold focus `$.lines[*].price` (`Double`) — read side for the cross-EO fold comparison.
    * Built through the core `Traversal.each` (not circe's `Dynamic` `.each`) so it carries a real
    * `foldMap`.
    */
  val pricesFold =
    codecPrism[Order]
      .field(_.lines)
      .andThen(EoTraversal.each[List, LineItem].conditional[JsonFailure])
      .andThen(
        EoLens[LineItem, Double](_.price, (li, p) => li.copy(price = p)).conditional[JsonFailure]
      )

  /** `$.lines[*].price` as circe's own `JsonTraversal`, read through the generic optic (`to`): the
    * traversal read rows of `OrderCirceBench`.
    */
  val pricesEach: JsonTraversal[Double] = codecPrism[Order].lines.each.price

  /** `lines[*].name` write traversal, pre-built into the `Json => …` rewrite so the bench loop
    * measures only the modify.
    */
  val namesTraversal: Json => Conditional[JsonFailure, Json] =
    codecPrism[Order].lines.each.name.modify(_.toUpperCase)
