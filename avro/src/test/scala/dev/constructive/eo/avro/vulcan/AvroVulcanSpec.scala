package dev.constructive.eo
package avro
package vulcan

import cats.data.NonEmptyChain
import cats.syntax.all.*

import circe.{json, AvroJson}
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
    // kindlings' codec, named: the package's vulcan bridge given would win a plain summon here
    val kindlingsLong = AvroCodec.derived[Option[Long]]

    "write through an optional field, from the vulcan bridge and from kindlings" in {
      val viaVulcan = codecPrism[Maybe].field(_.n).replace(None)(bytes).accepted
      val tx = AvroCodec.encodeValue(Transaction("t", Some(5L))).toOption.get
      val viaKindlings =
        codecPrism[Transaction].field(_.amount)(using kindlingsLong).replace(None)(tx).accepted
      (codecPrism[Maybe].getOption(viaVulcan) must beSome(Maybe("ada", None)))
        .and(codecPrism[Transaction].getOption(viaKindlings) must beSome(Transaction("t", None)))
    }

    "write through the record and JSON faces as a record apache-avro still takes" in {
      val rec = codecPrism[Maybe].field(_.n).record.place(None)(bytes).accepted
      (AvroCodec.encodeRecord(rec, rec.getSchema).map(_.toSeq) must beRight(
        AvroCodec.encodeValue(Maybe("ada", None)).map(_.toSeq).toOption.get
      )).and(
        codecPrism[Maybe].field(_.n).json.replace(None)(bytes).toEither.map(_.noSpaces) must
          beRight("""{"name":"ada","n":null}""")
      )
    }

    "encode standalone, to bytes and to JSON" in {
      val none: Option[Int] = None
      (AvroCodec.encodeValue(none).map(_.toSeq) must beRight(Seq[Byte](0)))
        .and(AvroJson.render[Option[Int]].get(none).toEither must beRight(io.circe.Json.Null))
    }

    "is AvroNull from the codec's own encode, decodes back, and toDatum gives avro's null" in {
      val vulcan = summon[AvroCodec[Option[Int]]]
      val none = vulcan.encode(None).toEither
      val record = new org.apache.avro.generic.GenericRecordBuilder(summon[AvroCodec[Maybe]].schema)
        .set("name", "ada")
        .set("n", none.map(AvroCodec.AvroNull.toDatum).toOption.get)
        .build()
      (none must beRight(AvroCodec.AvroNull))
        .and(none.flatMap(vulcan.decodeEither) must beRight(None))
        .and(
          kindlingsLong.encode(None).toEither.flatMap(kindlingsLong.decodeEither) must beRight(None)
        )
        .and(AvroCodec.encodeRecord(record, record.getSchema).isRight must beTrue)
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

// A vulcan record over an eo codec's field: `default = Some(None)` makes vulcan encode the default
// through that codec while it builds the schema.
case class Opt(n: Option[Int])

class AsVulcanSpec extends Specification with ScalaCheck:

  // kindlings' codec, named: the package's vulcan bridge given would win a plain summon here
  private val eoInt = AvroCodec.derived[Option[Int]]
  private val none: Option[Int] = None

  private val refusing: AvroCodec[Int] = new AvroCodec[Int]:
    val schema = Schema.create(Schema.Type.INT)
    def encode(a: Int): Conditional[Throwable, Any] =
      Conditional.rejectAll(NonEmptyChain(RuntimeException(), RuntimeException("second")))
    def decodeEither(any: Any) = Right(any.asInstanceOf[Int])

  "asVulcan" should {

    "encode Avro's null as null, writing the bytes eo writes" in {
      (eoInt.asVulcan.encode(None) must beRight(beNull[Any]))
        .and(
          VCodec.toBinary(none)(using eoInt.asVulcan).map(_.toSeq) must
            beRight(AvroCodec.encodeValue(none)(using eoInt).map(_.toSeq).toOption.get)
        )
    }

    "serve a vulcan record field, defaulting to None" in {
      val opt: VCodec[Opt] = VCodec.record("Opt", "dev.constructive.eo.avro.vulcan") { fb =>
        fb("n", _.n, default = Some(None))(using eoInt.asVulcan).map(Opt(_))
      }
      def roundTrip(o: Opt) =
        for
          schema <- opt.schema
          bytes <- VCodec.toBinary(o)(using opt)
          back <- VCodec.fromBinary(bytes, schema)(using opt)
        yield back
      (opt.schema must beRight)
        .and(roundTrip(Opt(None)) must beRight(Opt(None)))
        .and(roundTrip(Opt(Some(3))) must beRight(Opt(Some(3))))
    }

    "refuse an encode with every failure's message, a null one included" in {
      (refusing.asVulcan.encode(1).left.map(_.message) must
        beLeft("java.lang.RuntimeException; second"))
        .and(VCodec.toBinary(1)(using refusing.asVulcan) must beLeft)
    }

    "decode null and AvroNull to None" in {
      (eoInt.asVulcan.decode(null, eoInt.schema) must beRight(none))
        .and(eoInt.asVulcan.decode(AvroCodec.AvroNull, eoInt.schema) must beRight(none))
    }

    "round-trip a vulcan codec through both bridges" >> forAll { (o: Option[Int]) =>
      val v = summon[VCodec[Option[Int]]]
      val back = AvroVulcan.codec(v.schema.toOption.get)(using v).asVulcan
      back.encode(o) == v.encode(o) && back.encode(o).flatMap(back.decode(_, eoInt.schema)) ==
        Right(o)
    }

    "round-trip an eo codec through both bridges" >> forAll { (o: Option[Int]) =>
      AvroVulcan.codec(using eoInt.asVulcan).exists { back =>
        back.encode(o).toEither == eoInt.encode(o).toEither &&
        back.encode(o).toEither.flatMap(back.decodeEither) == Right(o)
      }
    }

    "fail through both bridges with the same messages" in {
      AvroVulcan.codec(using refusing.asVulcan).map(_.encode(1).refusals.map(_.getMessage)) must
        beRight(List("java.lang.RuntimeException; second"))
    }
  }
