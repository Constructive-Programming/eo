package dev.constructive.eo.circe

import io.circe.syntax.*

/** Behaviour spec for [[JsonFieldsTraversal]] — the multi-field array traversal produced by
  * `JsonTraversal.fields(_.a, _.b, ...)` (Unit 4).
  *
  * '''2026-04-25 consolidation.''' 12 → 5 named blocks. The pre-image had:
  *
  *   - Three "happy path" specs (Unsafe + default Ior + sibling preservation + getAll +
  *     *Unsafe-agreement) that hit the same code path. Collapsed into one happy-path test that
  *     asserts all those invariants.
  *   - Three default-Ior atomicity specs all asserting "Ior.Both with chain" and only differing in
  *     element layout. Collapsed into one one-broken-elem case + one two-failures-accumulate case.
  *   - Two place/placeUnsafe specs paired into one parity test.
  *
  * '''2026-12 fallible writes (#117).''' Writes return `Conditional`: strict refuses the whole
  * write with every element's failures, lenient leaves an unfocusable element as it is.
  */
class JsonFieldsTraversalSpec extends JsonSpecBase:

  import JsonFieldsTraversalSpec.*
  import JsonFieldsTraversalSpec.given

  /** The multi-field traversal under test: every order's `(name, price)`. */
  private def namePrices(mode: ConditionalMode = ConditionalMode.Strict) =
    codecPrism[Basket](mode).items.each.fields(_.name, _.price)

  /** Upper-case the name, double the price. */
  private val shout: NamePrice => NamePrice =
    nt => (name = nt.name.toUpperCase, price = nt.price * 2)

  /** Build a basket whose `items` array holds `elems`, then run the multi-field traversal
    * `.modify(f)`.
    */
  private def runFieldsModify(
      elems: Seq[Json],
      f: NamePrice => NamePrice = identity,
      mode: ConditionalMode = ConditionalMode.Strict,
  ): Conditional[JsonFailure, Json] =
    namePrices(mode).modify(f)(JsonSpecFixtures.basketRoot(elems))

  // ---- Happy path --------------------------------------------------

  // covers: modify upper-cases name + doubles price on every element, leaves non-focused fields
  // byte-identical (qty), getAll returns every element's NamedTuple
  "JsonFieldsTraversal happy path: modify+getAll, qty preserved" >> {
    val basket = Basket(
      "Alice",
      Vector(
        Order("x", 1.0, qty = 7),
        Order("y", 2.0, qty = 2),
        Order("z", 3.0, qty = 3),
      ),
    )
    val json = basket.asJson

    val expected = basket
      .copy(items =
        Vector(
          Order("X", 2.0, qty = 7),
          Order("Y", 4.0, qty = 2),
          Order("Z", 6.0, qty = 3),
        )
      )
      .asJson

    val out = namePrices().modify(shout)(json)
    val correct = out === expected

    val getAllOk = namePrices().getAll(json).map(_.map(nt => (nt.name, nt.price))) ===
      Ior.Right(Vector(("x", 1.0), ("y", 2.0), ("z", 3.0)))

    // Sibling field qty preserved.
    val qtyOk = out
      .toEither
      .toOption
      .flatMap(_.hcursor.downField("items").downN(0).downField("qty").as[Int].toOption) ===
      Some(7)

    correct.and(getAllOk).and(qtyOk)
  }

  // ---- Per-element atomicity (D4) ---------------------------------

  // covers: element with ONE focused field missing — strict: the whole write is one
  //   PathMissing(price) rejection; lenient: the broken element's slots are NOT touched (modify
  //   never produces a partial NT) but the good elements still apply the modify (witnessed via
  //   downN(0) and downN(2)); element with BOTH focused fields missing contributes TWO PathMissing
  //   entries to the strict rejection (one per missing field) — same accumulation across
  //   cross-element splits
  "atomicity: per-element failures (single-field miss + both-missing + cross-element split)" >> {
    val good = Order("x", 1.0, qty = 1).asJson
    val brokenElem = Json.obj(
      "name" -> Json.fromString("y"),
      "qty" -> Json.fromInt(2),
      // "price" missing
    )
    val elems = Seq(good, brokenElem, Order("z", 3.0, qty = 3).asJson)
    val strictOk = runFieldsModify(elems, shout) ===
      Conditional.reject(JsonFailure.PathMissing(PathStep.Field("price")))
    val lenientOk = runFieldsModify(elems, shout, ConditionalMode.Lenient).toEither.toOption match
      case Some(out) =>
        val outArr = out.hcursor.downField("items").focus.flatMap(_.asArray)
        (out.hcursor.downField("items").downN(0).downField("name").as[String] === Right("X"))
          .and(out.hcursor.downField("items").downN(0).downField("price").as[Double] === Right(2.0))
          .and(outArr.map(_(1)) === Some(brokenElem))
          .and(out.hcursor.downField("items").downN(2).downField("name").as[String] === Right("Z"))
      case None => ko("expected the lenient write to land")
    val singleOk = strictOk.and(lenientOk)

    def assertNamePriceMissing(elems: Seq[Json]) =
      runFieldsModify(elems).toEither.left.map(_.toChain.toList) match
        case Left(failures) =>
          (failures.length === 2)
            .and(failures.contains(JsonFailure.PathMissing(PathStep.Field("name"))) === true)
            .and(failures.contains(JsonFailure.PathMissing(PathStep.Field("price"))) === true)
        case other => ko(s"expected a rejection, got $other")

    val emptyElem = Json.obj("qty" -> Json.fromInt(2))
    val missingName = Json.obj("price" -> Json.fromDoubleOrNull(1.0), "qty" -> Json.fromInt(1))
    val missingPrice = Json.obj("name" -> Json.fromString("y"), "qty" -> Json.fromInt(2))
    val good2 = Order("z", 3.0, qty = 3).asJson
    val bothMissOk = assertNamePriceMissing(Seq(good, emptyElem))
      .and(assertNamePriceMissing(Seq(missingName, missingPrice, good2)))

    singleOk.and(bothMissOk)
  }

  // covers: empty array — modify returns the input,
  //   missing prefix — strict modify is a rejection (nothing to iterate);
  //   place overwrites every element's focused fields with a constant
  "empty / missing prefix + place overwrites" >> {
    val emptyB = Basket("Alice", Vector.empty)
    val emptyJson = emptyB.asJson
    val emptyOk = namePrices()
      .modify(nt => (name = nt.name, price = nt.price))(emptyJson) === emptyJson

    val stump = Json.obj("owner" -> Json.fromString("Alice"))
    val missingOk = namePrices()
      .modify(nt => (name = nt.name, price = nt.price))(stump)
      .isRejected === true

    val basket = Basket("Alice", Vector(Order("a", 0.5, qty = 1), Order("b", 0.6, qty = 2)))
    val nt: NamePrice = (name = "Z", price = 99.0)
    val expectedZ = basket
      .copy(items = Vector(Order("Z", 99.0, qty = 1), Order("Z", 99.0, qty = 2)))
      .asJson
    val place = namePrices().place(nt)(basket.asJson)

    val placeChain = place === expectedZ
    emptyOk.and(missingOk).and(placeChain)
  }

object JsonFieldsTraversalSpec:

  import hearth.kindlings.circederivation.KindlingsCodecAsObject
  import io.circe.Codec

  case class Order(name: String, price: Double, qty: Int)

  object Order:
    given Codec.AsObject[Order] = KindlingsCodecAsObject.derived

  case class Basket(owner: String, items: Vector[Order])

  object Basket:
    given Codec.AsObject[Basket] = KindlingsCodecAsObject.derived

  type NamePrice = NamedTuple.NamedTuple[("name", "price"), (String, Double)]
  given Codec.AsObject[NamePrice] = KindlingsCodecAsObject.derived
