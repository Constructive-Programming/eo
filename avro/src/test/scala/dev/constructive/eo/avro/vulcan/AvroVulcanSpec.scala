package dev.constructive.eo
package avro
package vulcan

import cats.syntax.all.*

import circe.AvroJson
import AvroSpecFixtures.Transaction

// Top-level so the vulcan record codec and the derived prisms see a plain classfile.
case class Combo(name: String, size: Long, active: Boolean)

given VCodec[Combo] =
  VCodec.record(name = "Combo", namespace = "dev.constructive.eo.avro.vulcan") { fb =>
    (fb("name", _.name), fb("size", _.size), fb("active", _.active)).mapN(Combo.apply)
  }

// An optional field: vulcan (like Avro) encodes `None` as the null value.
case class Maybe(name: String, n: Option[Int])

object Maybe:

  given VCodec[Maybe] =
    VCodec.record(name = "Maybe", namespace = "dev.constructive.eo.avro.vulcan") { fb =>
      (fb("name", _.name), fb("n", _.n)).mapN(Maybe.apply)
    }

class AvroVulcanSpec extends Specification:

  private val original = Combo("ada", 42L, active = true)

  "AvroVulcan.codec" should {

    "round-trip encode → decodeEither through the bridged codec" in {
      AvroVulcan.codec[Combo] match
        case Right(bridged) => bridged.decodeEither(bridged.encode(original)) must beRight(original)
        case Left(e)        => ko(e.getMessage)
    }

    "surface decode failures as Left, never throw" in {
      AvroVulcan.codec[Combo].map(_.decodeEither("not a record")) must beRight(beLeft)
    }

    "surface a refused encode as a rejection carrying vulcan's error, never throw" in {
      AvroVulcan.codec[Picky].map(_.encode(Picky("")).refusals.map(_.getMessage)) must beRight(
        beLike[List[String]] { case List(m) => m must contain("empty Picky") }
      )
    }

    "bridge under an EXPLICIT schema — the total form" in {
      val bridged = AvroVulcan.codec(summon[VCodec[Combo]].schema.toOption.get)
      bridged.decodeEither(bridged.encode(original)) must beRight(original)
    }
  }

  "the vulcanAvroCodec given" should {

    "power AvroCodec-keyed entry points from a vulcan.Codec alone" in {
      // `codecPrism` demands `AvroCodec[Combo]`; only the vulcan codec is defined above —
      // evidence arrives through the bridge given (downstream: `import eo.avro.vulcan.given`).
      val bytes = AvroCodec.encodeValue(original).toOption.get
      codecPrism[Combo].getOption(bytes) must beSome(original)
    }

    "refuse an optic write the vulcan codec refuses with EncodeRefused at the focus" in {
      val bytes = AvroCodec.encodeValue(PickyHolder.ok).toOption.get
      codecPrism[PickyHolder].field(_.top).replace(Picky(""))(bytes).refusals must beLike {
        case List(AvroFailure.EncodeRefused(PathStep.Field("top"), cause)) =>
          cause.getMessage must contain("empty Picky")
      }
    }

    "collapse the issue-#73 decode-or-throw sites onto the AvroJson diagonals" in {
      val rec = summon[AvroCodec[Combo]].encode(original).accepted.asInstanceOf[IndexedRecord]
      AvroJson.recordPrism[Combo].getOption(rec) must beSome(original)
    }
  }

  "Avro's null value (an encoded None)" should {

    val bytes = AvroCodec.encodeValue(Maybe("ada", Some(1))).toOption.get

    "write through an optional field, from the vulcan bridge and from kindlings" in {
      val viaVulcan = codecPrism[Maybe].field(_.n).replace(None)(bytes).accepted
      val tx = AvroCodec.encodeValue(Transaction("t", Some(5L))).toOption.get
      val viaKindlings = codecPrism[Transaction].field(_.amount).replace(None)(tx).accepted
      (codecPrism[Maybe].getOption(viaVulcan) must beSome(Maybe("ada", None)))
        .and(codecPrism[Transaction].getOption(viaKindlings) must beSome(Transaction("t", None)))
    }

    "encode standalone, to bytes and to JSON" in {
      val none: Option[Int] = None
      (AvroCodec.encodeValue(none).map(_.toSeq) must beRight(Seq[Byte](0)))
        .and(AvroJson.render[Option[Int]].get(none).toEither must beRight(io.circe.Json.Null))
    }

    "is a success of the codec's own encode, and decodes back" in {
      val codec = summon[AvroCodec[Option[Int]]]
      codec.encode(None).toEither.flatMap(codec.decodeEither) must beRight(None)
    }

    "from a hand-written codec that returns null, still writes" in {
      val kindlings = AvroCodec.derived[Option[Int]]
      val raw: AvroCodec[Option[Int]] = new AvroCodec[Option[Int]]:
        val schema = kindlings.schema
        def encode(a: Option[Int]): Conditional[Throwable, Any] = a.fold(null)(identity)
        def decodeEither(any: Any) = kindlings.decodeEither(any)
      val written = codecPrism[Maybe].field(_.n)(using raw).replace(None)(bytes).accepted
      codecPrism[Maybe].getOption(written) must beSome(Maybe("ada", None))
    }
  }
