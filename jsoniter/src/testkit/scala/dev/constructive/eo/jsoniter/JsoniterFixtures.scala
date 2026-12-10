package dev.constructive.eo.jsoniter

import com.github.plokhotnyuk.jsoniter_scala.core.{JsonReader, JsonWriter}
import dev.constructive.eo.data.{Affine, Conditional, ConditionalMode}
import dev.constructive.eo.laws.ConditionalWriteLaws
import dev.constructive.eo.optics.Optic
import org.scalacheck.{Arbitrary, Cogen, Gen}

/** Fixtures for the fallible-write laws and specs on eo-jsoniter optics (framework-free, so every
  * platform's test sources can use them).
  *
  * The laws compare sources with `==`, which an `Array[Byte]` answers by reference, so they run on
  * [[JsonSlice]] sources (compared by content): the in-place faces directly, a whole-array prism
  * through [[sliced]].
  */
object JsoniterFixtures:

  /** The written value of a write the test expects to succeed. */
  extension [T](w: Conditional[JsoniterFailure, T])

    def written: T =
      w.fold(es => throw AssertionError(s"refused: ${es.toChain.toList.map(_.message)}"), identity)

  /** The failures of a write the test expects to be refused (`Nil` when it was not). */
  extension [T](w: Conditional[JsoniterFailure, T])
    def refusals: List[JsoniterFailure] = w.fold(_.toChain.toList, _ => Nil)

  def slice(s: String): JsonSlice = JsonSlice(s.getBytes("UTF-8"))

  given JsoniterCodec[Long] = JsoniterCodec.derived

  /** Write refusals for `refusalPropagates` (a refusal is any failure value). */
  given arbitraryFailure: Arbitrary[JsoniterFailure] = Arbitrary(
    Gen.alphaStr.map(s => JsoniterFailure.PathMissing(List(PathStep.Field(s.take(5)))))
  )

  // ---- Codecs that do not round-trip ---------------------------------
  //
  // Neither direction is assumed to invert the other, so these are LAWFUL fixtures.

  /** Lossy: encodes rounded down to a multiple of 10, decodes exactly. */
  final case class Ten(v: Int)

  object Ten:

    given JsoniterCodec[Ten] = new JsoniterCodec[Ten]:
      def decodeValue(in: JsonReader, default: Ten): Ten = Ten(in.readInt())
      def encodeValue(t: Ten, out: JsonWriter): Unit = out.writeVal(t.v / 10 * 10)
      def nullValue: Ten = Ten(0)

    given Arbitrary[Ten] = Arbitrary(Gen.choose(-100, 100).map(Ten(_)))
    given Cogen[Ten] = Cogen[Int].contramap(_.v)

  /** Asymmetric: a negative encodes as `"neg"`, which the decoder refuses. */
  final case class Pos(v: Int)

  object Pos:

    given JsoniterCodec[Pos] = new JsoniterCodec[Pos]:
      def decodeValue(in: JsonReader, default: Pos): Pos = Pos(in.readInt())

      def encodeValue(p: Pos, out: JsonWriter): Unit =
        if p.v < 0 then out.writeVal("neg") else out.writeVal(p.v)

      def nullValue: Pos = Pos(0)

    given Arbitrary[Pos] = Arbitrary(Gen.choose(-100, 100).map(Pos(_)))
    given Cogen[Pos] = Cogen[Int].contramap(_.v)

  /** Refuses odd values both ways: an odd focus does not decode, an odd write does not encode. */
  final case class Even(v: Int)

  object Even:

    given JsoniterCodec[Even] = new JsoniterCodec[Even]:

      def decodeValue(in: JsonReader, default: Even): Even =
        val v = in.readInt()
        if v % 2 != 0 then in.decodeError("odd") else Even(v)

      def encodeValue(e: Even, out: JsonWriter): Unit =
        if e.v % 2 != 0 then throw IllegalArgumentException(s"odd: ${e.v}")
        else out.writeVal(e.v)

      def nullValue: Even = Even(0)

    given Arbitrary[Even] = Arbitrary(Gen.choose(-100, 100).map(Even(_)))
    given Cogen[Even] = Cogen[Int].contramap(_.v)

  /** Box documents: written ones (so `"neg"` and odd values appear), and documents every `$.ten` /
    * `$.pos` / `$.even` prism misses — the key absent, the wrong shape, malformed bytes.
    */
  val boxJson: Gen[JsonSlice] =
    Gen.oneOf(
      Gen
        .zip(Gen.choose(-100, 100), Gen.choose(-100, 100), Gen.choose(-100, 100))
        .map((t, p, e) =>
          slice(s"""{"ten":$t,"pos":${if p < 0 then "\"neg\"" else p.toString},"even":$e}""")
        ),
      Gen.choose(-100, 100).map(i => slice(s"""{"ten":$i}""")),
      Gen.const(slice("\"not a box\"")),
      Gen.const(slice("""[1,2]""")),
      Gen.const(slice("""{"ten":""")),
    )

  /** Documents with an `items` array of `{"n": …}` objects: mostly numbers, sometimes an object
    * without `n` (a miss), a non-object (the wrong shape) or an `n` that does not decode.
    */
  val itemsJson: Gen[JsonSlice] =
    val item: Gen[String] = Gen.frequency(
      8 -> Gen.choose(-1000L, 1000L).map(n => s"""{"n":$n}"""),
      1 -> Gen.const("{}"),
      1 -> Gen.const("3"),
      1 -> Gen.const("""{"n":"x"}"""),
    )
    Gen.listOf(item).map(is => slice(is.mkString("""{"tag":"t","items":[""", ",", "]}")))

  /** What the elements of an [[itemsJson]] document refuse on their own under `$.items[*].n`, in
    * element order — the oracle for `ConditionalTraversalLaws.elementRefusals`. Each element is
    * read where it lies by the ELEMENT prism `$.n`, and its refusal re-rooted at `$.items[*]`: an
    * `n` that does not decode in either mode, a missing `n` or a non-object element when strict.
    */
  def itemRefusals(s: JsonSlice, m: ConditionalMode): List[JsoniterFailure] =
    val at = List(PathStep.Field("items"), PathStep.Wildcard)
    val nP = JsoniterPrism.path[Long]("$.n", m).inPlace
    JsonPathScanner.findAll(s.array, s.offset, s.until, at).flatMap { span =>
      nP.to(JsonSlice(s.array, span.start, span.end - span.start))
        .fold(_.refusals.map(rooted(at, _)), (_, _) => Nil)
    }

  private def rooted(at: List[PathStep], f: JsoniterFailure): JsoniterFailure = f match
    case JsoniterFailure.PathMissing(p)      => JsoniterFailure.PathMissing(at ++ p)
    case JsoniterFailure.WrongShape(p)       => JsoniterFailure.WrongShape(at ++ p)
    case JsoniterFailure.Malformed(p)        => JsoniterFailure.Malformed(at ++ p)
    case JsoniterFailure.DecodeFailed(p, c)  => JsoniterFailure.DecodeFailed(at ++ p, c)
    case JsoniterFailure.EncodeRefused(p, c) => JsoniterFailure.EncodeRefused(at ++ p, c)

  /** [[ConditionalWriteLaws]] for an in-place prism. A focus does not read when the scan resolves
    * it and its decode fails.
    */
  def prismLaws[A](
      p: Optic[JsonSlice, Conditional[JsoniterFailure, JsonSlice], A, Conditional[
        JsoniterFailure,
        A,
      ], Affine],
      m: ConditionalMode,
  ): ConditionalWriteLaws[JsonSlice, JsoniterFailure, A] =
    new ConditionalWriteLaws[JsonSlice, JsoniterFailure, A]:
      val optic = p
      val mode = m

      override def readFails(s: JsonSlice) =
        p.to(s)
          .fold(
            _.refusals.exists(_.isInstanceOf[JsoniterFailure.DecodeFailed]),
            (_, _) => false,
          )

  /** A whole-array prism over [[JsonSlice]] sources, so its writes compare by content: reads copy
    * the slice out, and what a write or a miss returns is wrapped back.
    */
  def sliced[A](
      p: JsoniterPrism[A]
  ): Optic[JsonSlice, Conditional[JsoniterFailure, JsonSlice], A, Conditional[
    JsoniterFailure,
    A,
  ], Affine] =
    new Optic[JsonSlice, Conditional[JsoniterFailure, JsonSlice], A, Conditional[
      JsoniterFailure,
      A,
    ], Affine]:
      type X = (Conditional[JsoniterFailure, JsonSlice], (Array[Byte], Int, Int))

      def to(s: JsonSlice): Affine[X, A] =
        p.to(s.toArray) match
          case m: Affine.Miss[p.X]   => new Affine.Miss[X](m.fst.map(JsonSlice(_)))
          case h: Affine.Hit[p.X, A] => new Affine.Hit[X, A](h.snd, h.b)

      def from(
          x: Affine[X, Conditional[JsoniterFailure, A]]
      ): Conditional[JsoniterFailure, JsonSlice] =
        x match
          case m: Affine.Miss[X]                                 => m.fst
          case h: Affine.Hit[X, Conditional[JsoniterFailure, A]] =>
            p.from(new Affine.Hit[p.X, Conditional[JsoniterFailure, A]](h.snd, h.b))
              .map(JsonSlice(_))

  /** A whole-array prism with plain `Array[Byte]` results, for the laws stated on a monomorphic
    * optic (targeting). Give it a lenient prism over sources whose focus always decodes: its writes
    * are then never refused.
    */
  def settled[A](p: JsoniterPrism[A]): Optic[Array[Byte], Array[Byte], A, A, Affine] =
    new Optic[Array[Byte], Array[Byte], A, A, Affine]:
      type X = p.X
      def to(s: Array[Byte]): Affine[X, A] = p.to(s)
      def from(x: Affine[X, A]): Array[Byte] = p.from(x).written
