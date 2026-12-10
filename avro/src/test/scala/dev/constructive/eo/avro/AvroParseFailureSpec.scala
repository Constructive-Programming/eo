package dev.constructive.eo
package avro

/** Regression pins for issue #101.
  *
  * `AvroCodec.parseInputUnsafe` used to turn an unparseable `Array[Byte]` / Avro-JSON `String` into
  * a fresh empty `GenericData.Record` built from the reader schema, so `*Unsafe` writes on the
  * record face returned a structurally valid empty record with every field erased. The entire
  * `*Unsafe` surface is gone; every record-face operation accepting `Array[Byte]` / `String` routes
  * through `AvroCodec.parseInput` and returns the structured parse failure: a read as `Ior.Left`, a
  * write as a rejection.
  */
class AvroParseFailureSpec extends Specification:

  import AvroSpecFixtures.*

  private type In = IndexedRecord | Array[Byte] | String

  private val namePrism: AvroRecordPrism[String] =
    codecPrism[Person].field(_.name).record

  private val namesTraversal: AvroRecordTraversal[String] =
    codecPrism[Basket].items.each.name.record

  /** Unparseable under the `Person` schema: `0x04` declares a two-byte `name` string and only one
    * byte follows, so both the root decode and the focused-span locate run past EOF.
    */
  private val junkBytes: Array[Byte] = Array[Byte](0x04, 0x41)

  private val junkJson = "not json at all"

  private def binaryParse(failure: AvroFailure): Boolean = failure match
    case _: AvroFailure.BinaryParseFailed => true
    case _                                => false

  private def jsonParse(failure: AvroFailure): Boolean = failure match
    case _: AvroFailure.JsonParseFailed => true
    case _                              => false

  /** A read's first failure, when it reads nothing. */
  private def reported(ior: Ior[Chain[AvroFailure], Any]): Option[AvroFailure] =
    ior match
      case Ior.Left(chain) => chain.headOption
      case _               => None

  private def recordWriteAndReadOps(
      prism: AvroRecordPrism[String],
      traversal: AvroRecordTraversal[String],
      in: In,
  ): List[(String, Option[AvroFailure])] =
    List(
      "prism.modify" -> prism.modify(_.toUpperCase)(in).refusals.headOption,
      "prism.transform" -> prism.transform(identity[IndexedRecord])(in).refusals.headOption,
      "prism.place" -> prism.place("Zed")(in).refusals.headOption,
      "prism.transfer" -> prism
        .transfer((s: String) => s.toUpperCase)(in)("zed")
        .refusals
        .headOption,
      "prism.get" -> reported(prism.get(in)),
      "traversal.modify" -> traversal.modify(_.toUpperCase)(in).refusals.headOption,
      "traversal.transform" -> traversal.transform(identity[IndexedRecord])(in).refusals.headOption,
      "traversal.place" -> traversal.place("Zed")(in).refusals.headOption,
      "traversal.transfer" -> traversal
        .transfer((s: String) => s.toUpperCase)(in)("zed")
        .refusals
        .headOption,
      "traversal.getAll" -> reported(traversal.getAll(in)),
    )

  // covers: every triple-input record-face op on both AvroRecordPrism and AvroRecordTraversal
  //   reports BinaryParseFailed | JsonParseFailed on junk input (reads as Ior.Left, writes as a
  //   rejection) — never fabricates an empty GenericData.Record
  "record-face ops report BinaryParseFailed | JsonParseFailed on junk input" >> {
    val unmatched = List(
      "bytes" -> recordWriteAndReadOps(namePrism, namesTraversal, junkBytes)
        .filterNot(_._2.exists(binaryParse))
        .map(_._1),
      "json" -> recordWriteAndReadOps(namePrism, namesTraversal, junkJson)
        .filterNot(_._2.exists(jsonParse))
        .map(_._1),
    )

    unmatched.filter(_._2.nonEmpty) === Nil
  }

  // covers: byte-face sliceBytes / graftBytes return Left(BinaryParseFailed) on junk bytes,
  //   getOption does not fabricate data, and Optic.modify refuses with BinaryParseFailed (in the
  //   lenient mode too — ConditionalMode governs absence only)
  "byte-face sliceBytes / graftBytes return Left(BinaryParseFailed) on junk bytes" >> {
    val nameP = codecPrism[Person].field(_.name)
    val namesT = codecPrism[Basket].items.each.name

    (nameP.sliceBytes(junkBytes).left.exists(binaryParse) === true)
      .and(nameP.graftBytes(junkBytes, Array[Byte](1, 2)).left.exists(binaryParse) === true)
      .and(nameP.getOption(junkBytes) === None)
      .and(nameP.modify(_.toUpperCase)(junkBytes).refusals.headOption.exists(binaryParse) === true)
      .and(namesT.modify(_.toUpperCase)(junkBytes).refusals.headOption.exists(binaryParse) === true)
      .and(
        nameP
          .withConditionalMode(ConditionalMode.Lenient)
          .modify(_.toUpperCase)(junkBytes)
          .refusals
          .headOption
          .exists(binaryParse) === true
      )
  }

end AvroParseFailureSpec
