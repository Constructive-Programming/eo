package dev.constructive.eo.circe

import dev.constructive.eo.data.{Conditional, ConditionalMode}
import dev.constructive.eo.laws.ConditionalWriteLaws
import hearth.kindlings.circederivation.KindlingsCodecAsObject
import io.circe.syntax.*
import io.circe.{Codec, Decoder, Encoder, Json}
import org.scalacheck.{Arbitrary, Cogen, Gen}

import JsonSpecFixtures.{Address, Person}

/** Generators and NamedTuple codecs shared by the [[JsonPrismSuite]] properties (framework-free, so
  * every platform's test sources can use them).
  */
object JsonPrismFixtures:

  // ---- Generators (light) -------------------------------------------

  given Arbitrary[Address] = Arbitrary(
    for
      s <- Gen.alphaStr.map(_.take(10)).suchThat(_.nonEmpty)
      z <- Gen.choose(0, 99999)
    yield Address(s, z)
  )

  given Arbitrary[Person] = Arbitrary(
    for
      n <- Gen.alphaStr.map(_.take(10)).suchThat(_.nonEmpty)
      a <- Gen.choose(0, 120)
      addr <- Arbitrary.arbitrary[Address]
    yield Person(n, a, addr)
  )

  /** Write refusals for the fallible-write laws (a refusal is any failure value). */
  given Arbitrary[JsonFailure] = Arbitrary(
    Gen.alphaStr.map(s => JsonFailure.PathMissing(PathStep.Field(s.take(5))))
  )

  // Common ADTs (`Address`, `Person`, `Order`, `Basket`) live in
  // `JsonSpecFixtures` — this object holds only the spec-specific
  // NamedTuple aliases + their codec instances.

  // ---- NamedTuple codec givens for multi-field (.fields) specs ----

  type NameAge = NamedTuple.NamedTuple[("name", "age"), (String, Int)]
  given Codec.AsObject[NameAge] = KindlingsCodecAsObject.derived

  type NameAgeAddress =
    NamedTuple.NamedTuple[("name", "age", "address"), (String, Int, Address)]

  given Codec.AsObject[NameAgeAddress] = KindlingsCodecAsObject.derived

  type AgeName = NamedTuple.NamedTuple[("age", "name"), (Int, String)]
  given Codec.AsObject[AgeName] = KindlingsCodecAsObject.derived

  // ---- Fallible-write laws through the optic's own writes -----------

  /** [[ConditionalWriteLaws]] for a circe prism, writing through its own fused `modify` / `place`,
    * so the laws check the fused walks against the carrier seam's reads. A focus does not read when
    * the walk reaches it and its decode fails.
    */
  def fallibleLaws[A](
      p: JsonPrism[A],
      m: ConditionalMode
  ): ConditionalWriteLaws[Json, JsonFailure, A] =
    new ConditionalWriteLaws[Json, JsonFailure, A]:
      val optic = p
      val mode = m
      override def write(f: A => Conditional[JsonFailure, A])(s: Json) = p.modify(f)(s)
      override def place(a: A)(s: Json) = p.place(a)(s)

      override def readFails(s: Json) =
        p.get(s).left.exists(_.exists(_.isInstanceOf[JsonFailure.DecodeFailed]))

  // ---- Codecs that do not round-trip --------------------------------
  //
  // Neither direction is assumed to invert the other, so these are LAWFUL fixtures.

  /** Lossy: encodes rounded down to a multiple of 10, decodes exactly. */
  final case class Ten(v: Int)

  object Ten:
    given Encoder[Ten] = Encoder.encodeInt.contramap(t => t.v / 10 * 10)
    given Decoder[Ten] = Decoder.decodeInt.map(Ten(_))
    given Arbitrary[Ten] = Arbitrary(Gen.choose(-100, 100).map(Ten(_)))
    given Cogen[Ten] = Cogen[Int].contramap(_.v)

  /** Asymmetric: a negative encodes as `"neg"`, which the decoder refuses. */
  final case class Pos(v: Int)

  object Pos:

    given Encoder[Pos] =
      Encoder.instance(p => if p.v < 0 then Json.fromString("neg") else Json.fromInt(p.v))

    given Decoder[Pos] = Decoder.decodeInt.map(Pos(_))
    given Arbitrary[Pos] = Arbitrary(Gen.choose(-100, 100).map(Pos(_)))
    given Cogen[Pos] = Cogen[Int].contramap(_.v)

  final case class Box(ten: Ten, pos: Pos)

  object Box:
    given Codec.AsObject[Box] = KindlingsCodecAsObject.derived

  /** Box documents: written ones (so `"neg"` appears), plus a missing field and a wrong shape. */
  val boxJson: Gen[Json] =
    Gen.oneOf(
      Gen.zip(Arbitrary.arbitrary[Ten], Arbitrary.arbitrary[Pos]).map((t, p) => Box(t, p).asJson),
      Gen.choose(-100, 100).map(i => Json.obj("ten" -> Json.fromInt(i))),
      Gen.const(Json.fromString("not a box")),
    )
