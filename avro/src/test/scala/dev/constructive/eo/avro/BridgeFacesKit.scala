package dev.constructive.eo
package avro

import data.{Affine, MultiFocus, PSVec}

/** What the circe and jsoniter bridge specs share: the [[Combo]] / [[Bag]] fixtures and the
  * behaviour of the bridges' cursor faces, run once per bridge.
  */
trait BridgeFacesKit:
  self: Specification =>

  val comboCodec = summon[AvroCodec[Combo]]
  val combo = Combo("x", 9L, active = true)
  def comboRec: IndexedRecord = encoded(comboCodec, combo)
  def nameSchema: Schema = comboCodec.schema.getField("name").schema

  val bagCodec = summon[AvroCodec[Bag]]
  val bag = Bag("t", List(1, 2, 3))
  def bagRec(b: Bag): IndexedRecord = encoded(bagCodec, b)

  def toAvroBinary(rec: IndexedRecord): Array[Byte] =
    AvroBinaryCursor.writeDatum(rec, rec.getSchema)

  def encoded[A](codec: AvroCodec[A], a: A): IndexedRecord =
    codec.encode(a).accepted.asInstanceOf[IndexedRecord]

  /** The diagonal examples for a bridge whose documents are `J`, compared through `show`. */
  def diagonalExamples[J](bridge: JsonBridge[J], show: J => String) =
    def rendered(rec: IndexedRecord) = show(bridge.avroToJson(rec))

    /** A [[Combo]] codec that decodes nothing and refuses every encode. */
    val rejecting = new AvroCodec[Combo]:
      def schema = comboCodec.schema
      def encode(c: Combo) = Conditional.reject(new IllegalStateException("encode boom"))
      def decodeEither(any: Any) = Left(new RuntimeException("rejected"))

    "valuePrism: typed tear, the mend renders, a decode miss falls back to the structural view" in {
      val p = bridge.valuePrism[Combo]
      (p.getOption(comboRec) === Some(combo))
        .and(show(p.reverseGet(comboRec)) === rendered(comboRec))
        .and(
          bridge.valuePrism[Combo](using rejecting).tear(comboRec).left.map(show) ===
            Left(rendered(comboRec))
        )
    }

    "bytesPrism: tear typed off Avro bytes, mend typed back out as a document" in {
      val bytes = toAvroBinary(comboRec)
      val upper = bridge.bytesPrism[Combo].modify(_.copy(name = "X"))(bytes)
      (bridge.bytesPrism[Combo].getOption(bytes) === Some(combo))
        .and(show(upper.accepted) === rendered(encoded(comboCodec, combo.copy(name = "X"))))
    }

    "bytesPrism and render: a value the codec refuses to encode is EncodeFailed" in {
      bridge
        .bytesPrism[Combo](using rejecting)
        .reverseGet(combo)
        .refusals
        .refusedAs[AvroFailure.EncodeFailed]
        .and(
          bridge
            .render[Combo](using rejecting)
            .get(combo)
            .refusals
            .refusedAs[AvroFailure.EncodeFailed]
        )
    }

  /** The `.json` face examples for a bridge whose documents are `J`, compared through `show`. */
  def jsonFaceExamples[J](
      bridge: JsonBridge[J],
      show: J => String,
      json: [A] => AvroPrism[A] => AvroBytesOptic[J, A, Affine],
      jsonEach: [A] => AvroTraversal[A] => AvroBytesOptic[J, A, MultiFocus[PSVec]],
  ) =
    def renders(written: Conditional[AvroFailure, J], rec: IndexedRecord) =
      show(written.accepted) === show(bridge.avroToJson(rec))

    ".json face" should {
      "read the typed focus and modify the whole document out" in {
        val bytes = toAvroBinary(comboRec)
        val p = json(codecPrism[Combo].field(_.name))
        (p.getOption(bytes) === Some("x"))
          .and(renders(p.modify(_.toUpperCase)(bytes), encoded(comboCodec, combo.copy(name = "X"))))
      }

      ".at drills an element; .each folds and rewrites every element" in {
        val bytes = toAvroBinary(bagRec(bag))
        val each = jsonEach(codecPrism[Bag].field(_.items).each)
        (json(codecPrism[Bag].field(_.items).at(1)).getOption(bytes) === Some(2))
          .and(renders(each.modify(_ + 1)(bytes), bagRec(Bag("t", List(2, 3, 4)))))
      }

      "a path miss renders the document unchanged when Lenient, refuses when Strict; dynamic drilling works" in {
        val bytes = toAvroBinary(bagRec(bag))
        val lenient = json(codecPrism[Bag](ConditionalMode.Lenient).field(_.items).at(9))
        renders(lenient.replace(0)(bytes), bagRec(bag))
          .and(
            json(codecPrism[Bag].field(_.items).at(9))
              .replace(0)(bytes)
              .refusals
              .refusedAs[AvroFailure.IndexOutOfRange]
          )
          .and(json(codecPrism[Combo].name).getOption(toAvroBinary(comboRec)) === Some("x"))
      }

      "render: read the drilled focus as a standalone document" in {
        codecPrism[Combo]
          .field(_.name)
          .andThen(bridge.render[String])
          .getOption(toAvroBinary(comboRec))
          .map(j => show(j.accepted)) === Some("\"x\"")
      }
    }

  /** A `.avro` face over a subtree that does not parse under the focus schema (`bad`): the read
    * misses and every write is refused with `JsonParseFailed`. Bytes written back to a `good`
    * document that do not parse under the focus schema are refused with `BinaryParseFailed`.
    */
  def refusesUnparsable[J, E](face: AvroFace[J, E], bad: J, good: J) =
    (face.getOption(bad) === None)
      .and(face.modify(identity)(bad).refusals.refusedAs[AvroFailure.JsonParseFailed])
      // a varint cut off after its continuation bit: no Avro value of any schema
      .and(face.replace(Array(0x80.toByte))(good).refusals.refusedAs[AvroFailure.BinaryParseFailed])

  /** The `.avro` face on a nullable focus: Avro's null reads as its binary form (one zero byte, the
    * null branch's index) and writes back as the document's null.
    */
  def readsAndWritesNull[J, E](face: AvroFace[J, E], absent: J, present: J, show: J => String) =
    (face.getOption(absent).map(_.toSeq) === Some(Seq[Byte](0)))
      .and(face.replace(Array[Byte](0))(present).toEither.map(show) === Right(show(absent)))

end BridgeFacesKit

/** A nullable-field fixture: `n` is the Avro union `["null", "int"]`. */
case class Holder(n: Option[Int])

object Holder:
  given AvroEncoder[Holder] = AvroEncoder.derived
  given AvroDecoder[Holder] = AvroDecoder.derived
  given AvroSchemaFor[Holder] = AvroSchemaFor.derived

/** The bridge specs' record fixture (top level, so kindlings derivation needs no outer accessor).
  */
case class Combo(name: String, size: Long, active: Boolean)

object Combo:
  given AvroEncoder[Combo] = AvroEncoder.derived
  given AvroDecoder[Combo] = AvroDecoder.derived
  given AvroSchemaFor[Combo] = AvroSchemaFor.derived

/** The bridge specs' array fixture, for the `.at` / `.each` faces. */
case class Bag(tag: String, items: List[Int])
