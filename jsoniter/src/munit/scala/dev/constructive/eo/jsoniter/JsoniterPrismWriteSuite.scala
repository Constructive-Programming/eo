package dev.constructive.eo.jsoniter

import dev.constructive.eo.data.{Affine, Conditional, ConditionalMode}
import dev.constructive.eo.laws.ConditionalTraversalLaws
import dev.constructive.eo.laws.discipline.{ConditionalTraversalTests, ConditionalWriteTests}
import dev.constructive.eo.optics.Optic.*
import org.scalacheck.Arbitrary

import JsoniterFixtures.{*, given}

/** Write spec for `JsoniterPrism` (munit: runs on every platform): the splice mechanics, the strict
  * / lenient miss split, refused writes, `create`, and the fallible-write laws in both
  * [[ConditionalMode]]s — on the whole-array prism (through [[JsoniterFixtures.sliced]]), its
  * in-place face and the in-place traversal, over codecs that do not round-trip.
  */
class JsoniterPrismWriteSuite extends munit.DisciplineSuite:

  given stringCodec: JsoniterCodec[String] = JsoniterCodec.derived

  private def bytes(s: String): Array[Byte] = s.getBytes("UTF-8")
  private def str(b: Array[Byte]): String = new String(b, "UTF-8")

  private val sample = bytes(
    """{"payload":{"user":{"id":42,"email":"alice@example.com"},"items":[1,2,3]}}"""
  )

  private val idP = JsoniterPrism.path[Long]("$.payload.user.id")
  private val emailP = JsoniterPrism.path[String]("$.payload.user.email")

  // ---- Laws: ConditionalWrite on prisms (both modes), ConditionalTraversal ---------------------

  locally {
    given Arbitrary[JsonSlice] = Arbitrary(boxJson)
    for m <- ConditionalMode.values do
      checkAll(
        s"ConditionalWrite — lossy codec, JsoniterPrism.path[Ten](\"$$.ten\") ($m)",
        new ConditionalWriteTests[JsonSlice, JsoniterFailure, Ten]:
          val laws = prismLaws(sliced(JsoniterPrism.path[Ten]("$.ten", m)), m)
        .fallibleWrite,
      )
      checkAll(
        s"ConditionalWrite — asymmetric codec, in place, $$.pos ($m)",
        new ConditionalWriteTests[JsonSlice, JsoniterFailure, Pos]:
          val laws = prismLaws(JsoniterPrism.path[Pos]("$.pos", m).inPlace, m)
        .fallibleWrite,
      )
      checkAll(
        s"ConditionalWrite — refusing codec, $$.even ($m)",
        new ConditionalWriteTests[JsonSlice, JsoniterFailure, Even]:
          val laws = prismLaws(sliced(JsoniterPrism.path[Even]("$.even", m)), m)
        .fallibleWrite,
      )
  }

  locally {
    given Arbitrary[JsonSlice] = Arbitrary(itemsJson)
    for m <- ConditionalMode.values do
      checkAll(
        s"ConditionalTraversal — in place, $$.items[*].n ($m)",
        new ConditionalTraversalTests[JsonSlice, JsoniterFailure, Long]:
          val laws = new ConditionalTraversalLaws[JsonSlice, JsoniterFailure, Long]:
            val traversal = JsoniterTraversal.path[Long]("$.items[*].n", m).inPlace
        .fallibleTraversal,
      )
  }

  // ---- Splices ----------------------------------------------------------

  test(".replace: same-length, longer and shorter scalars — surrounding bytes preserved") {
    assertEquals(
      str(idP.replace(99L)(sample).written),
      """{"payload":{"user":{"id":99,"email":"alice@example.com"},"items":[1,2,3]}}""",
    )
    assertEquals(
      str(idP.replace(1234567L)(sample).written),
      """{"payload":{"user":{"id":1234567,"email":"alice@example.com"},"items":[1,2,3]}}""",
    )
    assertEquals(
      str(idP.replace(7L)(sample).written),
      """{"payload":{"user":{"id":7,"email":"alice@example.com"},"items":[1,2,3]}}""",
    )
  }

  test(".replace on String — quotes preserved; .modify transforms through the codec") {
    assertEquals(
      str(emailP.replace("bob@x.org")(sample).written),
      """{"payload":{"user":{"id":42,"email":"bob@x.org"},"items":[1,2,3]}}""",
    )
    assertEquals(
      str(idP.modify(_ * 10)(sample).written),
      """{"payload":{"user":{"id":420,"email":"alice@example.com"},"items":[1,2,3]}}""",
    )
  }

  test("round-trip — read after write yields the new value") {
    idP.to(idP.replace(99L)(sample).written) match
      case h: Affine.Hit[idP.X, Long] => assertEquals(h.b, 99L)
      case _: Affine.Miss[idP.X]      => fail("expected a Hit")
  }

  test(".modify(identity): byte-equivalent output for canonical encodings") {
    assertEquals(idP.modify(identity[Long])(sample).written.toSeq, sample.toSeq)
    assertEquals(emailP.modify(identity[String])(sample).written.toSeq, sample.toSeq)
  }

  test(".replace at array index — splices the indexed element") {
    val secondP = JsoniterPrism.path[Long]("$.payload.items[1]")
    assertEquals(
      str(secondP.replace(20L)(sample).written),
      """{"payload":{"user":{"id":42,"email":"alice@example.com"},"items":[1,20,3]}}""",
    )
  }

  // ---- Misses and refusals ----------------------------------------------

  // covers: the scanner's three reasons, each at the step where the scan stopped, under Strict;
  //   Lenient returns the input itself for all three
  test("a miss: Strict refuses with why and where, Lenient passes the input through") {
    val cases = List(
      "$.payload.user.absent" -> JsoniterFailure.PathMissing(
        List(PathStep.Field("payload"), PathStep.Field("user"), PathStep.Field("absent"))
      ),
      "$.payload.items.id" -> JsoniterFailure.WrongShape(
        List(PathStep.Field("payload"), PathStep.Field("items"), PathStep.Field("id"))
      ),
      "$.payload.items[7]" -> JsoniterFailure.PathMissing(
        List(PathStep.Field("payload"), PathStep.Field("items"), PathStep.Index(7))
      ),
    )
    for (path, failure) <- cases do
      val strict = JsoniterPrism.fromPath[Long](path).toOption.get
      assertEquals(strict.replace(9L)(sample).refusals, List(failure), path)
      val lenient = strict.withConditionalMode(ConditionalMode.Lenient)
      assert(lenient.replace(9L)(sample) == sample, path) // by reference
    val truncated = bytes("""{"payload":{"user":""")
    assertEquals(
      idP.replace(9L)(truncated).refusals,
      List(
        JsoniterFailure.Malformed(
          List(PathStep.Field("payload"), PathStep.Field("user"), PathStep.Field("id"))
        )
      ),
    )
  }

  // covers: a focus that is there but does not decode is a read failure: modify and replace
  //   refuse with DecodeFailed in BOTH modes, create overwrites it, and a refused ENCODE is an
  //   EncodeRefused rejection, never a silent pass-through (the pre-#117 behaviour)
  test("a focus that does not decode refuses in both modes; create overwrites; encode refusals") {
    val corrupt = bytes("""{"ten":10,"even":3}""")
    for m <- ConditionalMode.values do
      val even = JsoniterPrism.path[Even]("$.even", m)
      for refused <- List(even.modify(e => Even(e.v + 1))(corrupt), even.replace(Even(4))(corrupt))
      do
        refused.refusals match
          case List(JsoniterFailure.DecodeFailed(p, _)) =>
            assertEquals(p, List(PathStep.Field("even")))
          case other => fail(s"$m: expected DecodeFailed, got $other")
      assertEquals(str(even.create(Even(4))(corrupt).written), """{"ten":10,"even":4}""")
      assertEquals(
        str(even.raw.replace(bytes("4"))(corrupt).written),
        """{"ten":10,"even":4}""",
      )
      even.create(Even(5))(corrupt).refusals match
        case List(JsoniterFailure.EncodeRefused(_, cause)) =>
          assertEquals(cause.getMessage, "odd: 5")
        case other => fail(s"$m: expected EncodeRefused, got $other")
      val fine = bytes("""{"even":2}""")
      assert(
        even
          .modify(e => Even(e.v + 1))(fine)
          .refusals
          .head
          .isInstanceOf[JsoniterFailure.EncodeRefused]
      )
    val missing = bytes("""{"ten":10}""")
    val lenient = JsoniterPrism.path[Even]("$.even", ConditionalMode.Lenient)
    assert(lenient.create(Even(4))(missing) == missing)
    assert(JsoniterPrism.path[Even]("$.even").create(Even(4))(missing).isRejected)
  }

  test(
    "a refusal from the caller's function is the result as is; the mode reaches derived optics"
  ) {
    val veto = JsoniterFailure.PathMissing(List(PathStep.Field("veto")))
    assertEquals(idP.modify(_ => Conditional.reject(veto))(sample).refusals, List(veto))
    val lenientRoot = JsoniterPrism.path[String]("$", ConditionalMode.Lenient)
    assertEquals(lenientRoot.raw.conditionalMode, ConditionalMode.Lenient)
    assertEquals(lenientRoot.inPlace.conditionalMode, ConditionalMode.Lenient)
    assertEquals(idP.inPlace.raw.conditionalMode, ConditionalMode.Strict)
  }
