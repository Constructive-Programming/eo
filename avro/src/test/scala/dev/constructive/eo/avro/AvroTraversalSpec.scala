package dev.constructive.eo
package avro

/** Behaviour spec for [[AvroTraversal]] — the array-walking traversal introduced in Unit 6.
  *
  * Mirrors `dev.constructive.eo.circe.JsonTraversalSpec` block-for-block (six named cases): one
  * happy-path block with default ↔ Unsafe parity, an empty-array case, a missing-prefix case, two
  * per-element-failure blocks (single + multi-element accumulation), and a place / transfer block.
  *
  * The Avro side surfaces failures structurally through [[AvroFailure]] rather than circe's parsed
  * `JsonFailure`; otherwise the assertions are byte-for-byte the same shape.
  */
class AvroTraversalSpec extends Specification:

  import AvroSpecFixtures.*

  /** An `Order` record whose schema lacks the `name` field: a per-element walk misses there. */
  private def nameless(qty: Int): GenericRecord =
    oneFieldRecord("Order", "qty", Schema.Type.INT, Integer.valueOf(qty))

  /** Build a basket whose items array holds `elems`, then run the per-element name traversal. */
  private def runItemsModify(elems: AnyRef*): Conditional[AvroFailure, IndexedRecord] =
    codecPrism[Basket].items.each.name.record.modify(_.toUpperCase)(basketRoot(elems))

  // covers: write the updated record when every element succeeds,
  // return Ior.Right(Vector) when every element decodes (getAll)
  "AvroTraversal happy path: modify+getAll" >> {
    val record = basketRecord(xyzBasket)
    val expected = xyzUpperRecord

    val written = codecPrism[Basket].items.each.name.record.modify(_.toUpperCase)(record)
    val correctM = sameWrite(written, expected)

    val getAllIor = codecPrism[Basket].items.each.name.record.getAll(record)
    val correctGA = getAllIor === Ior.Right(Vector("x", "y", "z"))

    (correctM === true).and(correctGA)
  }

  // covers: empty array — modify writes the record back (no elements to iterate),
  //   missing prefix — a Strict modify refuses with PathMissing(items),
  //   missing prefix — getAll surfaces Ior.Left
  "AvroTraversal empty / missing prefix: written on empty + PathMissing on missing" >> {
    val emptyBasket = Basket("Alice", List.empty)
    val emptyRecord = basketRecord(emptyBasket)
    val emptyOk =
      recordsEqual(
        codecPrism[Basket].items.each.name.record.modify(_.toUpperCase)(emptyRecord).accepted,
        emptyRecord,
      ) === true

    // Build a stump record whose schema lacks `items` entirely.
    val stump = ownerOnlyBasket

    val mResult = codecPrism[Basket].items.each.name.record.modify(_.toUpperCase)(stump)
    val mOk = mResult.refusals === List(AvroFailure.PathMissing(PathStep.Field("items")))
    val gaOk = codecPrism[Basket].items.each.name.record.getAll(stump).isLeft === true

    emptyOk.and(mOk).and(gaOk)
  }

  // covers: single per-element failure — a Strict write refuses with exactly PathMissing(name)
  //   and writes nothing (all-or-nothing);
  //   multiple per-element failures (two malformed elements) accumulate into one rejection of
  //   two PathMissing entries
  "AvroTraversal per-element failures: one refusal + cross-element accumulation" >> {
    val good = orderRecord(Order("x", 1.0, 1))
    val singleOk = runItemsModify(good, nameless(99), orderRecord(Order("z", 3.0, 3))).refusals ===
      List(AvroFailure.PathMissing(PathStep.Field("name")))

    val multiOk =
      runItemsModify(nameless(1), nameless(2), orderRecord(Order("z", 3.0, 3))).refusals ===
        List.fill(2)(AvroFailure.PathMissing(PathStep.Field("name")))

    singleOk.and(multiOk)
  }

  // covers: getAll's Ior.Both arm — a READ (getAll) over a MIX of
  //   decodable and malformed elements keeps every successful decode AND accumulates the
  //   malformed element's failure, rather than dropping either the good reads or the bad chain
  "AvroTraversal getAll on a mix of good + malformed elements: Ior.Both keeps both" >> {
    val mixed = Seq(orderRecord(Order("x", 1.0, 1)), nameless(99), orderRecord(Order("z", 3.0, 3)))
    codecPrism[Basket].items.each.name.record.getAll(basketRoot(mixed)) match
      case Ior.Both(chain, vec) =>
        (chain.length === 1L)
          .and(chain.headOption.get === AvroFailure.PathMissing(PathStep.Field("name")))
          .and(vec === Vector("x", "z"))
      case other =>
        unexpected("Ior.Both", other)
  }

  // covers: place overwrites every element's focused field with a constant,
  // transfer lifts C => A into element broadcaster, place on a missing prefix refuses
  "place / transfer — happy path + missing prefix" >> {
    val basket = Basket("Alice", List(Order("x", 1.0, 1), Order("y", 2.0, 2)))
    val record = basketRecord(basket)
    val expectedZ = basketRecord(
      basket.copy(items = List(Order("Z", 1.0, 1), Order("Z", 2.0, 2)))
    )

    val place = codecPrism[Basket].items.each.name.record.place("Z")(record)
    val placeOk = sameWrite(place, expectedZ)

    val upcase: String => String = _.toUpperCase
    val expectedZZZ = basketRecord(
      basket.copy(items = List(Order("ZZZ", 1.0, 1), Order("ZZZ", 2.0, 2)))
    )
    val transfer = codecPrism[Basket].items.each.name.record.transfer(upcase)(record)("zzz")
    val transferOk = sameWrite(transfer, expectedZZZ)
    val stump = ownerOnlyBasket

    val placeMissing =
      codecPrism[Basket].items.each.name.record.place("Z")(stump).isRejected === true

    (placeOk === true).and(transferOk === true).and(placeMissing)
  }

end AvroTraversalSpec
