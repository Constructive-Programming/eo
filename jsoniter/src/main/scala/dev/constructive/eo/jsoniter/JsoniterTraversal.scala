package dev.constructive.eo.jsoniter

import scala.annotation.tailrec
import scala.language.dynamics
import scala.util.control.NonFatal

import cats.data.NonEmptyChain
import com.github.plokhotnyuk.jsoniter_scala.core.{readFromSubArray, writeToArray, JsonValueCodec}
import dev.constructive.eo.data.{Conditional, ConditionalMode, MultiFocus, PSVec}
import dev.constructive.eo.optics.Traversal

/** Read-WRITE Traversal over JSON byte buffers, whose writes are all-or-nothing. Resolves a
  * wildcard-bearing JSONPath against `Array[Byte]`, decodes each matched span via
  * `JsonValueCodec[A]` on read, and encodes-and-splices every focus back in one pass on write. No
  * runtime AST.
  *
  * Carrier: `MultiFocus[PSVec]` — the same carrier `Traversal.each` uses, peer to all the classical
  * Traversal idioms. `JsoniterTraversal[A].andThen(Traversal.each[List, A].conditional[E])` and
  * similar same-carrier chains work via the existing `mfAssocPSVec` `AssociativeFunctor` instance,
  * with zero-copy per-element reassembly.
  *
  *   - `type X = (Array[Byte], List[JsonPathScanner.Span], List[JsoniterFailure])` — the source
  *     bytes, each decoded focus's span (1:1 with the foci), and the source's own refusals in
  *     document order: elements whose span does not decode, and (`Strict`) every place the path
  *     does not resolve.
  *   - `to` runs [[JsonPathScanner.findAll]] and decodes every span into a single `Array[Any]`,
  *     wrapped as a PSVec. A span that does not decode is not a focus: reads fold the foci that
  *     exist.
  *   - `from` encodes each focus and splices all spans back in a single pass (segments between
  *     spans are `arraycopy`d verbatim).
  *
  * '''Writes are all-or-nothing''': every refusal is collected into one
  * [[dev.constructive.eo.data.Rejection]] — the source's own (above), then each focus's in focus
  * order: the caller's function refused it, or the codec refused to encode it (`EncodeRefused`) —
  * and no partially written document is ever returned. Under `ConditionalMode.Strict` (the default)
  * a path that does not resolve, at the prefix or in an element, is a refusal; under
  * `ConditionalMode.Lenient` it is skipped (a missing array returns the input itself, an element
  * without the focus keeps its bytes). An element whose focus is there but does not decode refuses
  * every write (`DecodeFailed`) in either mode; [[create]] overwrites it. A span↔foci length
  * mismatch (an aggregate `from` after a shape-changing carrier op) and an empty focus set write
  * nothing.
  *
  * Composability: standard eo extensions on `Optic[..., MultiFocus[PSVec]]` light up automatically
  * via `mfFold[PSVec]`, `mfFunctor[PSVec]`, `mfAssocPSVec`, etc. — `.foldMap`, `.modify`,
  * `.headOption`, `.length`, `.exists`, `.modifyF`, same-carrier `.andThen`. Mirrors
  * `dev.constructive.eo.avro.AvroTraversal`'s byte-carried write semantics. `JsoniterPrism`'s
  * '''Laws & preconditions''' apply verbatim (`ConditionalTraversalLaws` here): laws hold up to
  * canonical re-encoding of the focused slices, and a `Rejection` is never a legitimate focus or
  * document.
  *
  * A document inside a larger buffer is read where it lies by the in-place face,
  * [[JsoniterTraversal.inPlace]]: the same traversal over a [[JsonSlice]], nothing copied (see
  * [[JsoniterInPlaceTraversal]] for what that asks of the caller). This traversal's whole-array
  * splice is the `(0, length)` case of the in-place face's.
  *
  * Typed drilling continues past the wildcard, mirroring eo-circe's `JsonTraversal`:
  * `JsoniterPrism[Basket].field(_.items).each.field(_.price)` focuses `price` of every element.
  * Each step is compile-time checked against the case-class schema and appends to the path.
  *
  * @group Optics
  */
final class JsoniterTraversal[A] private[jsoniter] (
    private[jsoniter] val steps: List[PathStep],
    final val conditionalMode: ConditionalMode,
)(using codec: JsonValueCodec[A])
    extends Traversal[
      Array[Byte],
      Conditional[JsoniterFailure, Array[Byte]],
      A,
      Conditional[JsoniterFailure, A],
    ],
      JsoniterPath[A, JsoniterTraversal]:

  type X = (Array[Byte], List[JsonPathScanner.Span], List[JsoniterFailure])

  def to(bytes: Array[Byte]): MultiFocus[PSVec][X, A] =
    JsoniterTraversal.read(bytes, bytes, 0, bytes.length, steps, conditionalMode)

  def from(
      mf: MultiFocus[PSVec][X, Conditional[JsoniterFailure, A]]
  ): Conditional[JsoniterFailure, Array[Byte]] =
    val (bytes, spans, refusals) = mf.context
    // The whole array is the `(0, length)` case of the ranged splice the in-place face uses.
    JsoniterTraversal.write(bytes, spans, refusals, mf.foci, steps)(
      JsoniterTraversal.spliceAll(bytes, 0, bytes.length, _)
    )

  /** Write the encoding of `a` at every focus's address, whatever is there: no focus is decoded, so
    * this also overwrites elements that do not decode. Paths that do not resolve follow the
    * [[conditionalMode]], and a refused encode refuses the whole write.
    */
  def create(a: A): Array[Byte] => Conditional[JsoniterFailure, Array[Byte]] = bytes =>
    JsoniterTraversal.create(bytes, bytes, 0, bytes.length, steps, conditionalMode, a)(
      JsoniterTraversal.spliceAll(bytes, 0, bytes.length, _)
    )

  /** This traversal with another [[dev.constructive.eo.data.ConditionalMode]]; same path and codec.
    */
  def withConditionalMode(mode: ConditionalMode): JsoniterTraversal[A] =
    new JsoniterTraversal[A](steps, mode)

  /** This traversal, reading its document '''in place''': same path, same foci, same mode, but the
    * source is a [[JsonSlice]] — a range of a larger byte array — scanned and decoded where it
    * lies. `JsoniterPrism[Basket].field(_.items).each.inPlace` is the same optic as
    * `JsoniterPrism.inPlace[Basket].field(_.items).each`: drill before or after.
    *
    * '''No copy is made''': the optic reads the caller's array where it lies. So:
    *
    *   - '''Don't mutate the array''' while the slice, or anything read from it, is in use.
    *   - A slice keeps the '''whole''' underlying array reachable: call [[JsonSlice.toArray]] for
    *     anything kept long-term.
    *   - '''Writes never mutate the source.''' A write that splices returns a slice over a
    *     '''fresh''' array holding only the slice's bytes (offset 0); one that changes nothing (no
    *     foci) hands back the input slice itself.
    *
    * See [[JsoniterInPlaceTraversal]].
    */
  def inPlace: JsoniterInPlaceTraversal[A] = new JsoniterInPlaceTraversal[A](steps, conditionalMode)

  // ---- Path building (for the JsoniterPath macros) ----------------

  private[jsoniter] def withSteps[B](steps: List[PathStep])(using
      JsonValueCodec[B]
  ): JsoniterTraversal[B] =
    new JsoniterTraversal[B](steps, conditionalMode)

object JsoniterTraversal
    extends JsoniterPathConstructors[JsoniterTraversal](
      [A] =>
        (steps: List[PathStep], codec: JsonValueCodec[A], mode: ConditionalMode) =>
          new JsoniterTraversal[A](steps, mode)(using codec),
      (_, steps) => Right(steps), // `[*]` is what a traversal is for
    ):

  /** Scan the document in `bytes[from, until)` and decode every span: the foci, with `source`, the
    * decoded spans and the source's own refusals as the context. A strict scan asks the scanner why
    * the path misses; a lenient one does not, and allocates nothing for a miss.
    */
  private[jsoniter] def read[S, A](
      source: S,
      bytes: Array[Byte],
      from: Int,
      until: Int,
      steps: List[PathStep],
      mode: ConditionalMode,
  )(using
      JsonValueCodec[A]
  ): MultiFocus[PSVec][(S, List[JsonPathScanner.Span], List[JsoniterFailure]), A] =
    val spans =
      JsonPathScanner.findAll(bytes, from, until, steps, mode eq ConditionalMode.Strict)
    if spans.isEmpty then MultiFocus((source, spans, Nil), PSVec.empty[A])
    else
      val (kept, psv, refusals) = decodeSpans[A](bytes, spans, steps)
      MultiFocus((source, kept, refusals), psv)

  /** The all-or-nothing write: every refusal — the source's own, then each focus's (a rejected
    * focus, a refused encode) in focus order — in one rejection, or `splice` of every focus's
    * encoding. `spans` and `foci` are 1:1; a mismatch, or no foci, writes nothing.
    */
  private[jsoniter] def write[A, T](
      source: T,
      spans: List[JsonPathScanner.Span],
      refusals: List[JsoniterFailure],
      foci: PSVec[Conditional[JsoniterFailure, A]],
      steps: List[PathStep],
  )(splice: List[(JsonPathScanner.Span, Array[Byte])] => T)(using
      codec: JsonValueCodec[A]
  ): Conditional[JsoniterFailure, T] =
    if spans.length != foci.length then settle(refusals, source)
    else
      val reps = List.newBuilder[(JsonPathScanner.Span, Array[Byte])]
      @tailrec def loop(
          rest: List[JsonPathScanner.Span],
          i: Int,
          failed: List[JsoniterFailure]
      ): List[JsoniterFailure] =
        rest match
          case span :: tail =>
            val encoded = Conditional.rebuildWith(foci(i)) { a =>
              JsoniterPrism.encodeOrReject(steps)(writeToArray(a)(using codec))
            }
            val next = encoded.fold(
              es => es.iterator.foldLeft(failed)((acc, e) => e :: acc),
              enc => { reps += ((span, enc)); failed },
            )
            loop(tail, i + 1, next)
          case Nil => failed
      val failed = loop(spans, 0, Nil)
      if refusals.isEmpty && failed.isEmpty then
        if spans.isEmpty then source else splice(reps.result())
      else settle(refusals ++ failed.reverse, source)

  /** Write `a`'s encoding over every span that resolves, decoding nothing: the scan's refusals
    * (strict misses), or one refused encode, refuse the whole write.
    */
  private[jsoniter] def create[S, A](
      source: S,
      bytes: Array[Byte],
      from: Int,
      until: Int,
      steps: List[PathStep],
      mode: ConditionalMode,
      a: A,
  )(splice: List[(JsonPathScanner.Span, Array[Byte])] => S)(using
      codec: JsonValueCodec[A]
  ): Conditional[JsoniterFailure, S] =
    val spans =
      JsonPathScanner.findAll(bytes, from, until, steps, mode eq ConditionalMode.Strict)
    val (hits, misses) = spans.partition(_.isHit)
    if misses.nonEmpty then settle(misses.map(JsoniterFailure.ofMiss(_, steps)), source)
    else if hits.isEmpty then source
    else
      Conditional.rebuildWith(JsoniterPrism.encodeOrReject(steps)(writeToArray(a)(using codec))) {
        enc => splice(hits.map((_, enc)))
      }

  /** `source` when there are no refusals, else one rejection carrying them all. */
  private def settle[T](
      refusals: List[JsoniterFailure],
      source: T
  ): Conditional[JsoniterFailure, T] =
    NonEmptyChain
      .fromSeq(refusals)
      .fold[Conditional[JsoniterFailure, T]](source)(
        Conditional.rejectAll
      )

  /** Decode every hit span via the codec into a single `Array[Any]`, tight-packing only when some
    * span is not a focus: a strict scan's miss span, or a span whose decode throws (the boundary
    * with jsoniter-scala's throwing decode). Those become the source's refusals, in document order,
    * and are dropped together with their slot so spans↔foci stay 1:1 for the write side. `spans`
    * must be non-empty.
    */
  private[jsoniter] def decodeSpans[A](
      bytes: Array[Byte],
      spans: List[JsonPathScanner.Span],
      steps: List[PathStep],
  )(using codec: JsonValueCodec[A]): (List[JsonPathScanner.Span], PSVec[A], List[JsoniterFailure]) =
    val n = spans.length
    val arr = new Array[Any](n)
    val keptSpans = List.newBuilder[JsonPathScanner.Span]
    // Every span is either written or refused, so the count written is `n - refused.length`: the
    // loop returns the refusals alone (no tuple per scan).
    @tailrec def loop(
        rest: List[JsonPathScanner.Span],
        written: Int,
        refused: List[JsoniterFailure],
    ): List[JsoniterFailure] =
      rest match
        case span :: tail =>
          if !span.isHit then loop(tail, written, JsoniterFailure.ofMiss(span, steps) :: refused)
          else
            val after =
              try
                arr(written) = readFromSubArray[A](bytes, span.start, span.end)
                keptSpans += span
                refused
              catch case NonFatal(e) => JsoniterFailure.DecodeFailed(steps, e) :: refused
            if after eq refused then loop(tail, written + 1, refused)
            else loop(tail, written, after)
        case Nil => refused
    val refused = loop(spans, 0, Nil)
    val written = n - refused.length
    val psv: PSVec[A] =
      if written == n then PSVec.unsafeWrap[A](arr)
      else if written == 0 then PSVec.empty[A]
      else
        val tight = new Array[Any](written)
        System.arraycopy(arr, 0, tight, 0, written)
        PSVec.unsafeWrap[A](tight)
    (keptSpans.result(), psv, refused.reverse)

  /** One-pass multi-span splice of the document in `bytes[from, until)` into a fresh array:
    * `replacements` are (span, encodedValue) pairs sorted by span start (document order, guaranteed
    * by [[JsonPathScanner.findAll]]), non-overlapping, and inside the range.
    */
  private[jsoniter] def spliceAll(
      bytes: Array[Byte],
      from: Int,
      until: Int,
      replacements: List[(JsonPathScanner.Span, Array[Byte])],
  ): Array[Byte] =
    var total = until - from
    replacements.foreach { (span, enc) =>
      total += enc.length - (span.end - span.start)
    }
    val out = new Array[Byte](total)
    var src = from
    var dst = 0
    replacements.foreach { (span, enc) =>
      val pre = span.start - src
      System.arraycopy(bytes, src, out, dst, pre)
      dst += pre
      System.arraycopy(enc, 0, out, dst, enc.length)
      dst += enc.length
      src = span.end
    }
    System.arraycopy(bytes, src, out, dst, until - src)
    out

end JsoniterTraversal

/** A [[JsoniterTraversal]] that reads its document '''in place''': the source is a [[JsonSlice]], a
  * range of a larger byte array, scanned and decoded where it lies. Made by
  * [[JsoniterTraversal.inPlace]], or by `.each` on an in-place prism; drills further with the same
  * `.field` / `.at` / Dynamic surface ([[JsoniterPath]]). Same path, same codec, same
  * [[dev.constructive.eo.data.ConditionalMode]], same laws and all-or-nothing writes as the
  * whole-array traversal, with slices compared by content.
  *
  * '''No copy is made.''' The optic reads the caller's array where it lies. So:
  *
  *   - '''Don't mutate the array''' while the slice, or anything read from it, is in use: the optic
  *     reads the bytes as they are when it runs.
  *   - A slice keeps the '''whole''' underlying array reachable, however few bytes it covers. Call
  *     [[JsonSlice.toArray]] for anything kept long-term.
  *   - '''Writes never mutate the source''': see `from` below.
  *
  * Carrier: `MultiFocus[PSVec]`, as the whole-array traversal's.
  *
  *   - `type X = (JsonSlice, List[JsonPathScanner.Span], List[JsoniterFailure])` — the source
  *     slice, each focus's ABSOLUTE span in its array, and the source's own refusals.
  *   - `to` scans `slice.array` from `slice.offset` to `slice.until` and decodes every span in
  *     place. Nothing outside the slice is read, and nothing is copied.
  *   - `from` splices every focus into a FRESH array holding only the slice's bytes, returned as a
  *     slice at offset 0; the source array is never written. No foci (or a span/foci mismatch)
  *     returns the input slice itself; any refusal returns one rejection.
  *
  * @group Optics
  */
final class JsoniterInPlaceTraversal[A] private[jsoniter] (
    private[jsoniter] val steps: List[PathStep],
    final val conditionalMode: ConditionalMode,
)(using codec: JsonValueCodec[A])
    extends Traversal[JsonSlice, Conditional[JsoniterFailure, JsonSlice], A, Conditional[
      JsoniterFailure,
      A,
    ]],
      JsoniterPath[A, JsoniterInPlaceTraversal]:

  type X = (JsonSlice, List[JsonPathScanner.Span], List[JsoniterFailure])

  def to(slice: JsonSlice): MultiFocus[PSVec][X, A] =
    JsoniterTraversal.read(slice, slice.array, slice.offset, slice.until, steps, conditionalMode)

  def from(
      mf: MultiFocus[PSVec][X, Conditional[JsoniterFailure, A]]
  ): Conditional[JsoniterFailure, JsonSlice] =
    val (slice, spans, refusals) = mf.context
    JsoniterTraversal.write(slice, spans, refusals, mf.foci, steps)(reps =>
      JsonSlice(JsoniterTraversal.spliceAll(slice.array, slice.offset, slice.until, reps))
    )

  /** Write the encoding of `a` at every focus's address, whatever is there — as
    * [[JsoniterTraversal.create]], into a fresh array.
    */
  def create(a: A): JsonSlice => Conditional[JsoniterFailure, JsonSlice] = slice =>
    JsoniterTraversal.create(
      slice,
      slice.array,
      slice.offset,
      slice.until,
      steps,
      conditionalMode,
      a,
    )(reps => JsonSlice(JsoniterTraversal.spliceAll(slice.array, slice.offset, slice.until, reps)))

  /** This traversal with another [[dev.constructive.eo.data.ConditionalMode]]; same path and codec.
    */
  def withConditionalMode(mode: ConditionalMode): JsoniterInPlaceTraversal[A] =
    new JsoniterInPlaceTraversal[A](steps, mode)

  // ---- Path building (for the JsoniterPath macros) ----------------

  private[jsoniter] def withSteps[B](steps: List[PathStep])(using
      JsonValueCodec[B]
  ): JsoniterInPlaceTraversal[B] =
    new JsoniterInPlaceTraversal[B](steps, conditionalMode)
