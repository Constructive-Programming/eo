package dev.constructive.eo
package avro
package vulcan

import cats.syntax.all.*

import circe.AvroJson

// Top-level so the vulcan record codec and the derived prisms see a plain classfile.
case class Combo(name: String, size: Long, active: Boolean)

given VCodec[Combo] =
  VCodec.record(name = "Combo", namespace = "dev.constructive.eo.avro.vulcan") { fb =>
    (fb("name", _.name), fb("size", _.size), fb("active", _.active)).mapN(Combo.apply)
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
