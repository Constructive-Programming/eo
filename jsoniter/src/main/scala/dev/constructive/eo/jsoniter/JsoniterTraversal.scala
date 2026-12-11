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
  *   - `type X = (Array[Byte], List[JsonPathScanner.Span | JsoniterFailure])` — the source bytes
  *     and, in document order, every place the path reaches: a decoded focus's span (1:1 with the
  *     foci), the `DecodeFailed` of a span that does not decode, and (`Strict`) a raw miss span
  *     where the path does not resolve, whose failure only a write builds.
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
    val conditionalMode: ConditionalMode,
)(using codec: JsonValueCodec[A])
    extends Traversal[
      Array[Byte],
      Conditional[JsoniterFailure, Array[Byte]],
      A,
      Conditional[JsoniterFailure, A]
    ],
      JsoniterPath[A, JsoniterTraversal],
      dev.constructive.eo.optics.NoSingleRead[Array[Byte]]:

  type X = (Array[Byte], List[JsonPathScanner.Span | JsoniterFailure])

  def to(bytes: Array[Byte]): MultiFocus[PSVec][X, A] =
    JsoniterTraversal.read(bytes, steps, conditionalMode)

  def from(
      mf: MultiFocus[PSVec][X, Conditional[JsoniterFailure, A]]
  ): Conditional[JsoniterFailure, Array[Byte]] =
    JsoniterTraversal.write(mf, steps)

  /** Write the encoding of `a` at every focus's address, whatever is there: no focus is decoded, so
    * this also overwrites elements that do not decode. Paths that do not resolve follow the
    * [[conditionalMode]], and a refused encode refuses the whole write.
    */
  def create(a: A): Array[Byte] => Conditional[JsoniterFailure, Array[Byte]] = bytes =>
    JsoniterTraversal.create(bytes, steps, conditionalMode, a)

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

  protected def withSteps[B](steps: List[PathStep])(using
      JsonValueCodec[B]
  ): JsoniterTraversal[B] =
    new JsoniterTraversal[B](steps, conditionalMode)

object JsoniterTraversal
    extends JsoniterPathConstructors[JsoniterTraversal](
      [A] =>
        (steps: List[PathStep], mode: ConditionalMode) => new JsoniterTraversal[A](steps, mode),
      (_, steps) => Right(steps), // `[*]` is what a traversal is for
    ):

  /** What a traversal's context holds per place the path reaches, in document order: a hit `Span`
    * (a focus, 1:1 with the foci in order), a miss `Span` (a strict scan's miss, kept raw: its
    * failure is built only by a write that needs it) or the `DecodeFailed` of a span that does not
    * decode.
    */
  private[jsoniter] type Entry = JsonPathScanner.Span | JsoniterFailure

  /** A read's result: the source and its entries as context, the decoded foci. */
  private[jsoniter] type Read[S, A] = MultiFocus[PSVec][(S, List[Entry]), A]

  /** Scan the document `source` and decode every span: the foci, with `source` and the scan's
    * [[Entry]]s as the context. A strict scan keeps a raw miss span per place the path does not
    * resolve, and a lenient one keeps nothing; neither builds a failure, so a read pays for no
    * write's refusal.
    */
  private[jsoniter] def read[S, A](source: S, steps: List[PathStep], mode: ConditionalMode)(using
      doc: Doc[S],
      codec: JsonValueCodec[A],
  ): Read[S, A] =
    val spans = doc.findAll(source, steps, mode)
    val hits = spans.count(_.isHit)
    if hits == 0 then MultiFocus((source, spans), PSVec.empty[A])
    else decodeSpans[S, A](source, spans, steps, hits)

  /** The all-or-nothing write: every refusal — the source's own (a strict miss, a span that does
    * not decode) in document order, then each focus's (a rejected focus, a refused encode) in focus
    * order — in one rejection, or the splice of every focus's encoding. A hit-span↔foci length
    * mismatch, or no foci, writes nothing.
    */
  private[jsoniter] def write[S, A](
      mf: Read[S, Written[A]],
      steps: List[PathStep],
  )(using doc: Doc[S], codec: JsonValueCodec[A]): Written[S] =
    val (source, entries) = mf.context
    val foci = mf.foci
    val own = ownRefusals(entries, steps, Nil)
    if hitCount(entries, 0) != foci.length then settle(own, source)
    else
      val reps = List.newBuilder[(JsonPathScanner.Span, Array[Byte])]
      @tailrec def loop(
          rest: List[Entry],
          i: Int,
          failed: List[JsoniterFailure]
      ): List[JsoniterFailure] =
        rest match
          case (span: JsonPathScanner.Span) :: tail if span.isHit =>
            val encoded = Conditional.rebuildWith(foci(i)) { a =>
              JsoniterPrism.encodeOrReject(steps)(writeToArray(a)(using codec))
            }
            val next = encoded.fold(
              es => es.iterator.foldLeft(failed)((acc, e) => e :: acc),
              enc => { reps += ((span, enc)); failed },
            )
            loop(tail, i + 1, next)
          case _ :: tail => loop(tail, i, failed)
          case Nil       => failed
      val failed = loop(entries, 0, Nil)
      if own.isEmpty && failed.isEmpty then
        if foci.length == 0 then source else spliceAll(source, reps.result())
      else settle(own ++ failed.reverse, source)

  /** The source's own refusals among `entries`, in document order: a strict miss's failure, built
    * here, or a `DecodeFailed`.
    */
  @tailrec private def ownRefusals(
      entries: List[Entry],
      steps: List[PathStep],
      acc: List[JsoniterFailure],
  ): List[JsoniterFailure] =
    entries match
      case (f: JsoniterFailure) :: tail                        => ownRefusals(tail, steps, f :: acc)
      case (span: JsonPathScanner.Span) :: tail if !span.isHit =>
        ownRefusals(tail, steps, JsoniterFailure.ofMiss(span, steps) :: acc)
      case _ :: tail => ownRefusals(tail, steps, acc)
      case Nil       => acc.reverse

  @tailrec private def hitCount(entries: List[Entry], n: Int): Int =
    entries match
      case (span: JsonPathScanner.Span) :: tail if span.isHit => hitCount(tail, n + 1)
      case _ :: tail                                          => hitCount(tail, n)
      case Nil                                                => n

  /** Write `a`'s encoding over every span that resolves, decoding nothing: the scan's refusals
    * (strict misses), or one refused encode, refuse the whole write.
    */
  private[jsoniter] def create[S, A](source: S, steps: List[PathStep], mode: ConditionalMode, a: A)(
      using
      doc: Doc[S],
      codec: JsonValueCodec[A],
  ): Written[S] =
    val (hits, misses) = doc.findAll(source, steps, mode).partition(_.isHit)
    if misses.nonEmpty then settle(misses.map(JsoniterFailure.ofMiss(_, steps)), source)
    else if hits.isEmpty then source
    else
      Conditional.rebuildWith(JsoniterPrism.encodeOrReject(steps)(writeToArray(a))) { enc =>
        spliceAll(source, hits.map((_, enc)))
      }

  /** `source` when there are no refusals, else one rejection carrying them all. */
  private def settle[T](refusals: List[JsoniterFailure], source: T): Written[T] =
    NonEmptyChain.fromSeq(refusals).fold[Written[T]](source)(Conditional.rejectAll)

  /** Decode the `hits` hit spans among `spans` via the codec, into one `Array[Any]` of that size. A
    * span whose decode throws (the boundary with jsoniter-scala's throwing decode) is not a focus:
    * its `DecodeFailed` takes its place among the entries, and only then are the foci packed
    * tighter and the entries rebuilt. Otherwise the entries are the scan's spans as they are.
    */
  private def decodeSpans[S, A](
      source: S,
      spans: List[JsonPathScanner.Span],
      steps: List[PathStep],
      hits: Int,
  )(using doc: Doc[S], codec: JsonValueCodec[A]): Read[S, A] =
    val bytes = doc.array(source)
    val arr = new Array[Any](hits)
    // The spans that do not decode, with their failures, latest first.
    @tailrec def loop(
        rest: List[JsonPathScanner.Span],
        written: Int,
        failed: List[(JsonPathScanner.Span, JsoniterFailure)],
    ): List[(JsonPathScanner.Span, JsoniterFailure)] =
      rest match
        case span :: tail if span.isHit =>
          val after =
            try
              arr(written) = readFromSubArray[A](bytes, span.start, span.end)
              failed
            catch case NonFatal(e) => (span, JsoniterFailure.DecodeFailed(steps, e)) :: failed
          if after eq failed then loop(tail, written + 1, failed) else loop(tail, written, after)
        case _ :: tail => loop(tail, written, failed)
        case Nil       => failed
    val failed = loop(spans, 0, Nil)
    if failed.isEmpty then MultiFocus((source, spans), PSVec.unsafeWrap[A](arr))
    else
      val written = hits - failed.length
      val tight = new Array[Any](written)
      System.arraycopy(arr, 0, tight, 0, written)
      val failures = failed.toMap
      val entries = spans.map(span => failures.getOrElse(span, span): Entry)
      MultiFocus(
        (source, entries),
        if written == 0 then PSVec.empty[A] else PSVec.unsafeWrap[A](tight)
      )

  /** One-pass multi-span splice of the document `source` into a fresh array: `replacements` are
    * (span, encodedValue) pairs sorted by span start (document order, guaranteed by
    * [[JsonPathScanner.findAll]]), non-overlapping, and inside the document.
    */
  private def spliceAll[S](source: S, replacements: List[(JsonPathScanner.Span, Array[Byte])])(using
      doc: Doc[S]
  ): S =
    val bytes = doc.array(source)
    val from = doc.from(source)
    val until = doc.until(source)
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
    doc.wrap(out)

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
  *   - `type X = (JsonSlice, List[JsonPathScanner.Span | JsoniterFailure])` — the source slice and
  *     its entries, as the whole-array traversal's, with each span ABSOLUTE in the slice's array.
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
    mode: ConditionalMode,
)(using codec: JsonValueCodec[A])
    extends Traversal[
      JsonSlice,
      Conditional[JsoniterFailure, JsonSlice],
      A,
      Conditional[JsoniterFailure, A]
    ],
      JsoniterPath[A, JsoniterInPlaceTraversal],
      dev.constructive.eo.optics.NoSingleRead[JsonSlice]:

  type X = (JsonSlice, List[JsonPathScanner.Span | JsoniterFailure])

  /** What a miss is: see [[dev.constructive.eo.data.ConditionalMode]]. */
  def conditionalMode: ConditionalMode = mode

  def to(slice: JsonSlice): MultiFocus[PSVec][X, A] =
    JsoniterTraversal.read(slice, steps, conditionalMode)

  def from(
      foci: MultiFocus[PSVec][X, Conditional[JsoniterFailure, A]]
  ): Conditional[JsoniterFailure, JsonSlice] =
    JsoniterTraversal.write(foci, steps)

  /** Write the encoding of `a` at every focus's address, whatever is there — as
    * [[JsoniterTraversal.create]], into a fresh array.
    */
  def create(a: A): JsonSlice => Conditional[JsoniterFailure, JsonSlice] = slice =>
    JsoniterTraversal.create(slice, steps, conditionalMode, a)

  /** This traversal with another [[dev.constructive.eo.data.ConditionalMode]]; same path and codec.
    */
  def withConditionalMode(mode: ConditionalMode): JsoniterInPlaceTraversal[A] =
    new JsoniterInPlaceTraversal[A](steps, mode)

  // ---- Path building (for the JsoniterPath macros) ----------------

  protected def withSteps[B](steps: List[PathStep])(using
      JsonValueCodec[B]
  ): JsoniterInPlaceTraversal[B] =
    new JsoniterInPlaceTraversal[B](steps, conditionalMode)
