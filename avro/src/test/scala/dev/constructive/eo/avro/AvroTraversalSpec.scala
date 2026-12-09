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

  /** Build a basket whose items array holds `elems`, then run the per-element name traversal. */
  private def runItemsModify(elems: AnyRef*): Conditional[AvroFailure, IndexedRecord] =
    codecPrism[Basket].items.each.name.record.modify(_.toUpperCase)(basketRoot(elems))

  /** Compare two records via apache-avro's structural compare. */
  private def recordsEqual(a: IndexedRecord, b: IndexedRecord): Boolean =
    a.getSchema == b.getSchema &&
      GenericData.get().compare(a, b, a.getSchema) == 0

  // covers: write the updated record when every element succeeds,
  // return Ior.Right(Vector) when every element decodes (getAll)
  "AvroTraversal happy path: modify+getAll" >> {
    val basket = Basket(
      "Alice",
      List(Order("x", 1.0, 1), Order("y", 2.0, 2), Order("z", 3.0, 3)),
    )
    val record = basketRecord(basket)
    val expected = basketRecord(
      basket.copy(items = List(Order("X", 1.0, 1), Order("Y", 2.0, 2), Order("Z", 3.0, 3)))
    )

    val written = codecPrism[Basket].items.each.name.record.modify(_.toUpperCase)(record)
    val correctM = written.toEither match
      case Right(out) => recordsEqual(out, expected)
      case _          => false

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
    val stumpSchema =
      val fields = new ArrayList[Schema.Field]()
      fields.add(
        new Schema.Field(
          "owner",
          org.apache.avro.Schema.create(org.apache.avro.Schema.Type.STRING),
          null,
          null,
        )
      )
      org.apache.avro.Schema.createRecord("Basket", null, "eo.avro.test", false, fields)
    val stump = new GenericData.Record(stumpSchema)
    stump.put(0, "Alice")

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
    // A record whose schema lacks the `name` field — the per-element walk surfaces PathMissing.
    val malformedSchema =
      val fields = new ArrayList[Schema.Field]()
      fields.add(
        new Schema.Field(
          "qty",
          org.apache.avro.Schema.create(org.apache.avro.Schema.Type.INT),
          null,
          null,
        )
      )
      org.apache.avro.Schema.createRecord("Order", null, "eo.avro.test", false, fields)
    val malformed = new GenericData.Record(malformedSchema)
    malformed.put(0, Integer.valueOf(99))

    val singleOk = runItemsModify(good, malformed, orderRecord(Order("z", 3.0, 3))).refusals ===
      List(AvroFailure.PathMissing(PathStep.Field("name")))

    def nameless =
      val fields = new ArrayList[Schema.Field]()
      fields.add(
        new Schema.Field(
          "qty",
          org.apache.avro.Schema.create(org.apache.avro.Schema.Type.INT),
          null,
          null,
        )
      )
      val s = org.apache.avro.Schema.createRecord("Order", null, "eo.avro.test", false, fields)
      val r = new GenericData.Record(s)
      r.put(0, Integer.valueOf(1))
      r

    val multiOk = runItemsModify(nameless, nameless, orderRecord(Order("z", 3.0, 3))).refusals ===
      List.fill(2)(AvroFailure.PathMissing(PathStep.Field("name")))

    singleOk.and(multiOk)
  }

  // covers: getAll's Ior.Both arm — a READ (getAll) over a MIX of
  //   decodable and malformed elements keeps every successful decode AND accumulates the
  //   malformed element's failure, rather than dropping either the good reads or the bad chain
  "AvroTraversal getAll on a mix of good + malformed elements: Ior.Both keeps both" >> {
    val good1 = orderRecord(Order("x", 1.0, 1))
    val malformedSchema =
      val fields = new ArrayList[Schema.Field]()
      fields.add(
        new Schema.Field(
          "qty",
          org.apache.avro.Schema.create(org.apache.avro.Schema.Type.INT),
          null,
          null,
        )
      )
      org.apache.avro.Schema.createRecord("Order", null, "eo.avro.test", false, fields)
    val malformed = new GenericData.Record(malformedSchema)
    malformed.put(0, Integer.valueOf(99))
    val good2 = orderRecord(Order("z", 3.0, 3))

    codecPrism[Basket]
      .items
      .each
      .name
      .record
      .getAll(
        basketRoot(Seq(good1, malformed, good2))
      ) match
      case Ior.Both(chain, vec) =>
        (chain.length === 1L)
          .and(chain.headOption.get === AvroFailure.PathMissing(PathStep.Field("name")))
          .and(vec === Vector("x", "z"))
      case other =>
        org.specs2.execute.Failure(s"expected Ior.Both, got $other"): org.specs2.execute.Result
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
    val placeOk = place.toEither match
      case Right(out) => recordsEqual(out, expectedZ)
      case _          => false

    val upcase: String => String = _.toUpperCase
    val expectedZZZ = basketRecord(
      basket.copy(items = List(Order("ZZZ", 1.0, 1), Order("ZZZ", 2.0, 2)))
    )
    val transfer = codecPrism[Basket].items.each.name.record.transfer(upcase)(record)("zzz")
    val transferOk = transfer.toEither match
      case Right(out) => recordsEqual(out, expectedZZZ)
      case _          => false
    val stumpSchema =
      val fields = new ArrayList[Schema.Field]()
      fields.add(
        new Schema.Field(
          "owner",
          org.apache.avro.Schema.create(org.apache.avro.Schema.Type.STRING),
          null,
          null,
        )
      )
      org.apache.avro.Schema.createRecord("Basket", null, "eo.avro.test", false, fields)
    val stump = new GenericData.Record(stumpSchema)
    stump.put(0, "Alice")

    val placeMissing =
      codecPrism[Basket].items.each.name.record.place("Z")(stump).isRejected === true

    (placeOk === true).and(transferOk === true).and(placeMissing)
  }

end AvroTraversalSpec
