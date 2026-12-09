package dev.constructive.eo
package jsoniter

import dev.constructive.eo.optics.Optic.*
import dev.constructive.eo.optics.Traversal
import java.util.Arrays

import JsoniterFixtures.{refusals, written}
import SpecCodecs.given

/** Write-semantics pins for the JSON byte optics — born from the 2026-07-04 expert review. These
  * pin the DOCUMENTED contract so drift is caught:
  *
  *   - the Optional/Traversal laws hold up to CANONICAL RE-ENCODING of the focused slice: a
  *     non-canonical focus (`1e0`, `A` escapes, exotic number forms) is normalised by
  *     `modify(identity)` — the law is `modify(identity) == identity` on the canonical quotient,
  *     not on raw bytes. Bytes OUTSIDE the focused span (whitespace, sibling formatting) are never
  *     touched.
  *   - the Affine write decodes the current focus before splicing — `.replace` onto a span whose
  *     current value doesn't decode as `A` is refused (`DecodeFailed`, in either mode); `create`
  *     writes over it.
  *   - same-carrier composition (`JsoniterTraversal[List[A]].andThen(Traversal.each)`) is
  *     write-capable end to end — the review flagged it as advertised-but-untested.
  */

class JsoniterWriteSemanticsSpec extends Specification:

  given rowCodec: JsoniterCodec[List[Long]] = JsoniterCodec.derived

  private def bytes(s: String): Array[Byte] = s.getBytes("UTF-8")
  private def str(b: Array[Byte]): String = new String(b, "UTF-8")

  // covers: modify(identity) NORMALISES a non-canonical focused slice — the canonical-quotient
  //   law caveat, pinned so it stays documented behaviour rather than silent surprise. Bytes
  //   outside the span (the sibling and its spacing) survive verbatim.
  "modify(identity) canonicalises the focused slice; bytes outside the span are untouched" >> {
    val nonCanonical = bytes("""{"id":1e0,  "name":"x"}""")
    val idP = JsoniterPrism.path[Double]("$.id")
    val out = idP.modify(identity[Double])(nonCanonical).written
    (str(out) === """{"id":1.0,  "name":"x"}""")
      .and(Arrays.equals(out, nonCanonical) === false)
  }

  // covers: replace is a partial put — it writes where the focus reads. An invalid placeholder
  //   is refused with DecodeFailed (no longer a silent pass-through, #117); create overwrites it
  "replace onto an undecodable current focus is refused; create overwrites it" >> {
    val template = bytes("""{"id":{},"name":"x"}""")
    val idP = JsoniterPrism.path[Double]("$.id")
    (idP.replace(9.5)(template).refusals must beLike {
      case List(JsoniterFailure.DecodeFailed(List(PathStep.Field("id")), _)) => ok
    })
      .and(str(idP.create(9.5)(template).written) === """{"id":9.5,"name":"x"}""")
      .and(
        str(idP.replace(9.5)(bytes("""{"id":0.0,"name":"x"}""")).written) ===
          """{"id":9.5,"name":"x"}"""
      )
  }

  // covers: same-carrier andThen — byte traversal composed with the core each-traversal reads
  //   AND writes through both layers (the mfAssocPSVec composition the JsoniterTraversal doc
  //   advertises; previously untested for writes)
  "JsoniterTraversal[List[A]].andThen(Traversal.each.conditional): composed read and write" >> {
    import cats.instances.long.given
    val doc = bytes("""{"rows":[[1,2],[3]],"tag":"t"}""")
    val rowsT = JsoniterTraversal.path[List[Long]]("$.rows[*]")
    val comp = rowsT.andThen(Traversal.each[List, Long].conditional[JsoniterFailure])

    val readOk = comp.foldMap(identity[Long])(doc) === 6L
    val writeOk =
      str(comp.modify(_ * 10L)(doc).written) === """{"rows":[[10,20],[30]],"tag":"t"}"""
    readOk.and(writeOk)
  }

end JsoniterWriteSemanticsSpec
