package dev.constructive.eo
package avro
package circe

import dev.constructive.eo.circe.JsonPrism
import io.circe.{Decoder, Encoder, Json}

/** Behaviour of the drilled cursor faces on the circe bridge — `.json` on `AvroPrism` /
  * `AvroTraversal` (Avro bytes drilled, whole document out as [[io.circe.Json]]) and the reverse
  * `.avro` on `JsonPrism` (Json drilled, the focused subtree converts to Avro binary). The `.json`
  * examples are [[BridgeFacesKit]]'s, shared with the jsoniter module's `AvroJsoniterSpec`.
  */
class AvroJsonFacesSpec extends Specification with BridgeFacesKit:

  import AvroJsonFacesSpec.given

  jsonFaceExamples(
    bridge = AvroJson,
    show = _.noSpaces,
    json = [A] => (p: AvroPrism[A]) => p.json,
    jsonEach = [A] => (t: AvroTraversal[A]) => t.json,
  )

  ".avro face" should {
    def comboJson: Json = AvroJson.avroToJson(comboRec)

    "read the drilled focus as its Avro binary encoding" in {
      JsonPrism[Combo].field(_.name).avro.getOption(comboJson).map(_.toSeq) ===
        Some(AvroBinaryCursor.writeDatum("x", nameSchema).toSeq)
    }

    "write Avro binary back as a Json subtree splice (structural, no typed value)" in {
      val face = JsonPrism[Combo].field(_.name).avro
      face.replace(AvroBinaryCursor.writeDatum("Z", nameSchema))(comboJson) ===
        comboJson.mapObject(_.add("name", Json.fromString("Z")))
    }

    "drill via Dynamic selection" in {
      JsonPrism[Combo].name.avro.getOption(comboJson).map(_.toSeq) ===
        Some(AvroBinaryCursor.writeDatum("x", nameSchema).toSeq)
    }

    "miss on read and refuse every write on an unparsable subtree; refuse unparsable bytes" in {
      refusesUnparsable(
        JsonPrism[Combo].field(_.size).avro,
        comboJson.mapObject(_.add("size", Json.fromString("oops"))),
        comboJson,
      )
    }

    "read and write Avro's null at a nullable focus" in {
      readsAndWritesNull(
        JsonPrism[Holder].field(_.n).avro,
        Json.obj("n" -> Json.Null),
        Json.obj("n" -> Json.fromInt(1)),
        _.noSpaces,
      )
    }
  }

object AvroJsonFacesSpec:

  // circe codecs for the JsonPrism drilling (root + each drilled focus type); circe-core has the
  // String/Long leaf instances already
  given Encoder[Combo] =
    Encoder.forProduct3("name", "size", "active")(c => (c.name, c.size, c.active))

  given Decoder[Combo] = Decoder.forProduct3("name", "size", "active")(Combo.apply)

  given Encoder[Holder] = Encoder.forProduct1("n")(_.n)
  given Decoder[Holder] = Decoder.forProduct1("n")(Holder.apply)

end AvroJsonFacesSpec
