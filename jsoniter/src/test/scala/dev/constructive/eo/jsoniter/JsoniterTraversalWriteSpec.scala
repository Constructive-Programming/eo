package dev.constructive.eo
package jsoniter

import com.github.plokhotnyuk.jsoniter_scala.core.{JsonReader, JsonValueCodec, JsonWriter}

import JsoniterFixtures.{refusals, written}
import SpecCodecs.given

/** Write spec for `JsoniterTraversal`. Exercises:
  *
  *   - `.modify` over a wildcard path splices EVERY element in one pass, siblings preserved
  *   - length-changing encodings (longer and shorter) shift the following spans correctly
  *   - `.modify(identity)` is byte-equivalent for canonical encodings
  *   - an empty array writes nothing (the input itself); a missing one is refused (`Strict`) or
  *     passed through by reference (`Lenient`)
  *   - writes are all-or-nothing: an element whose decode, encode or the caller's function refuses
  *     refuses the whole write with every element's failure, never a partially written document
  *   - nested wildcard paths (`\$.outer[*].inner`) write each element's sub-field
  *   - `create` overwrites every element, decodable or not
  */

class JsoniterTraversalWriteSpec extends Specification:

  private def bytes(s: String): Array[Byte] = s.getBytes("UTF-8")
  private def str(b: Array[Byte]): String = new String(b, "UTF-8")

  private val sample = bytes("""{"items":[1,2,3,4,5],"empty":[],"name":"alice"}""")
  private val itemsT = JsoniterTraversal.path[Long]("$.items[*]")
  private val items = List(PathStep.Field("items"), PathStep.Wildcard)

  "JsoniterTraversal .modify: every wildcard element spliced, siblings preserved" >> {
    str(itemsT.modify(_ * 10)(sample).written) ===
      """{"items":[10,20,30,40,50],"empty":[],"name":"alice"}"""
  }

  "JsoniterTraversal .modify: longer and shorter encodings shift subsequent spans" >> {
    val longer = str(itemsT.modify(_ + 1000)(sample).written) ===
      """{"items":[1001,1002,1003,1004,1005],"empty":[],"name":"alice"}"""
    val wide = bytes("""{"items":[100,200,300],"name":"bob"}""")
    val shorter = str(itemsT.modify(_ / 100)(wide).written) === """{"items":[1,2,3],"name":"bob"}"""
    longer.and(shorter)
  }

  "JsoniterTraversal .modify(identity): byte-equivalent for canonical encodings" >> {
    itemsT.modify(identity[Long])(sample).written.toSeq === sample.toSeq
  }

  "JsoniterTraversal .modify: an empty array writes nothing; a missing one follows the mode" >> {
    val emptyT = JsoniterTraversal.path[Long]("$.empty[*]")
    val missingT = JsoniterTraversal.path[Long]("$.absent[*]")
    val lenient = missingT.withConditionalMode(ConditionalMode.Lenient)
    ((emptyT.modify(_ * 10)(sample) == sample) === true)
      .and((lenient.modify(_ * 10)(sample) == sample) === true)
      .and(
        missingT.modify(_ * 10)(sample).refusals ===
          List(JsoniterFailure.PathMissing(List(PathStep.Field("absent"))))
      )
  }

  // covers: the lenient-decode bug class of #117 on the traversal — an element that does not
  //   decode is a read failure in BOTH modes: the whole write is refused, not written around
  "JsoniterTraversal .modify: an undecodable element refuses the whole write, in both modes" >> {
    val mixed = bytes("""{"items":[1,"x",3],"name":"carol"}""")
    forall(ConditionalMode.values.toList) { m =>
      itemsT.withConditionalMode(m).modify(_ * 2)(mixed).refusals must beLike {
        case List(JsoniterFailure.DecodeFailed(`items`, _)) => ok
      }
    }
  }

  "JsoniterTraversal .modify: an element without the focus — Strict refuses, Lenient keeps it" >> {
    val ragged = bytes("""{"outer":[{"inner":"a"},{"keep":2},{"inner":"c"}]}""")
    val innerT = JsoniterTraversal.path[String]("$.outer[*].inner")
    val inner = List(PathStep.Field("outer"), PathStep.Wildcard, PathStep.Field("inner"))
    (innerT.modify(_.toUpperCase)(ragged).refusals === List(JsoniterFailure.PathMissing(inner)))
      .and(
        str(
          innerT.withConditionalMode(ConditionalMode.Lenient).modify(_.toUpperCase)(ragged).written
        ) ===
          """{"outer":[{"inner":"A"},{"keep":2},{"inner":"C"}]}"""
      )
  }

  "JsoniterTraversal .modify: nested wildcard path writes each element's sub-field" >> {
    val nested = bytes("""{"outer":[{"inner":"a","keep":1},{"inner":"b","keep":2}]}""")
    val innerT = JsoniterTraversal.path[String]("$.outer[*].inner")
    str(innerT.modify(_.toUpperCase)(nested).written) ===
      """{"outer":[{"inner":"A","keep":1},{"inner":"B","keep":2}]}"""
  }

  "JsoniterTraversal round-trip: read after write yields the new values" >> {
    import cats.instances.list.given
    val written = itemsT.modify(_ * 10)(sample).written
    itemsT.foldMap(List(_))(written) === List(10L, 20L, 30L, 40L, 50L)
  }

  // covers: the #117 flip of the old pin (an element whose ENCODE refused kept its original bytes
  //   while its siblings were written, and the partial write reported success). Writes are now
  //   all-or-nothing: every refusal — the codec's EncodeRefused and the caller's own — is collected
  //   in focus order into ONE rejection, and no partially written document is returned.
  "JsoniterTraversal .modify: every refusal is collected, nothing is written" >> {
    // Local given shadows the spec's Long codec at this call site: decodes everything, refuses to
    // encode odd values.
    given oddCodec: JsonValueCodec[Long] = new JsonValueCodec[Long]:
      def decodeValue(in: JsonReader, default: Long): Long = in.readLong()
      def encodeValue(value: Long, out: JsonWriter): Unit =
        if value % 2 == 0 then out.writeVal(value)
        else throw new IllegalArgumentException(s"refuses to encode $value")
      def nullValue: Long = 0L

    val oddT = JsoniterTraversal.path[Long]("$.items[*]")
    val doc = bytes("""{"items":[1,2,3]}""")
    def refused(n: Long) = JsoniterFailure.EncodeRefused(
      items,
      new IllegalArgumentException(s"refuses to encode $n"),
    )
    val veto = JsoniterFailure.PathMissing(List(PathStep.Field("veto")))
    // 1->2 encodes, 2->3 refuses, 3->4 encodes: one refusal, nothing written.
    (oddT.modify(_ + 1)(doc).refusals === List(refused(3)))
      // Every new value is odd: every element's refusal, in element order.
      .and(oddT.modify(_ * 2 - 1)(doc).refusals === List(refused(1), refused(3), refused(5)))
      // The caller's own refusal joins the codec's, in focus order.
      .and(
        oddT.modify(n => if n == 1 then Conditional.reject(veto) else n + 1)(doc).refusals ===
          List(veto, refused(3))
      )
  }

  "JsoniterTraversal .create: overwrites every element, decodable or not" >> {
    val mixed = bytes("""{"items":[1,"x",3]}""")
    (str(itemsT.create(7L)(mixed).written) === """{"items":[7,7,7]}""")
      .and(
        itemsT.create(7L)(bytes("""{"other":1}""")).refusals ===
          List(JsoniterFailure.PathMissing(List(PathStep.Field("items"))))
      )
  }

end JsoniterTraversalWriteSpec
