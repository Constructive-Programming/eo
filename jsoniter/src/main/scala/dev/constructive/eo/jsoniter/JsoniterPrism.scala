package dev.constructive.eo.jsoniter

import scala.language.dynamics
import scala.util.control.NonFatal

import com.github.plokhotnyuk.jsoniter_scala.core.{
  readFromSubArray,
  writeToArray,
  JsonReader,
  JsonValueCodec,
  JsonWriter
}
import dev.constructive.eo.data.{Affine, Conditional, ConditionalMode}
import dev.constructive.eo.optics.Optic

/** Read-write optic over a JSON byte buffer, whose writes can be refused. Resolves a JSONPath
  * subset against `Array[Byte]`, decodes the focused slice via `JsonValueCodec[A]` on read,
  * encodes-and-splices on write. No runtime AST.
  *
  * '''Two usage modes''' — pick deliberately:
  *
  *   - '''Layer on an existing codec''' (hot-path reads): you keep materialising your case class
  *     elsewhere and use a prism for the one or two fields on the hot path.
  *   - '''Replace the materialised model''' (optics-as-evidence): the wire `Array[Byte]` IS the
  *     data structure. Instead of `JsonCodecMaker.make[Whole]` + decoding the whole document, hold
  *     the bytes and read/write individual fields through [[JsoniterPrism.apply]] / `.field` with
  *     leaf codecs only. Consuming code then follows the standard doctrine — consume via
  *     capability, construct via optic — leaving the CARRIER generic: signatures demand
  *     `CanGetOption[T, WhatYouWant]` (or `CanWrite` / `CanFold`), never naming the optic or the
  *     wire format,
  *     {{{
  *     def validateId[T](idCarrier: T)(using CanGetOption[T, Id]): Boolean
  *     }}}
  *     and a prism given at the use site is the evidence that instantiates `T = Array[Byte]`. No
  *     `JsonValueCodec[Whole]` is ever derived — do NOT go looking for a codec-derivation API in
  *     this module; not needing one is the point. See the migration recipe in the jsoniter
  *     integration docs.
  *
  * Carrier: [[dev.constructive.eo.data.Affine]]. Shape `Optic[Array[Byte],
  * Conditional[JsoniterFailure, Array[Byte]], A, Conditional[JsoniterFailure, A], Affine]`:
  *
  *   - `type X = (Conditional[JsoniterFailure, Array[Byte]], (Array[Byte], Int, Int))`
  *     - `Fst[X]` — what a miss returns: the source bytes (a `Lenient` miss), or a
  *       [[dev.constructive.eo.data.Rejection]] (a `Strict` miss, or a focus that does not decode)
  *     - `Snd[X] = (Array[Byte], Int, Int)` — bytes + the focused span (Hit carries this; the
  *       splice write uses the span to memcpy the new encoding back in)
  *   - `to` runs the path scanner; on a hit, decodes the slice via `readFromSubArray`.
  *   - `from` on a Hit encodes the new focus via `writeToArray` and splices it into the source
  *     bytes at the recorded `[start, end)` span: three `arraycopy`s into a fresh buffer,
  *     O(src.length). A focus that is already a rejection (the caller's function refused) is
  *     returned as is.
  *
  * '''When a write is refused.''' A write returns the new bytes themselves on success (no wrapper),
  * or a `Rejection` listing [[JsoniterFailure]]s:
  *
  *   - the path does not resolve — `PathMissing`, `WrongShape`, `Malformed` — under
  *     `ConditionalMode.Strict` (the default). Under `ConditionalMode.Lenient` the input bytes pass
  *     through instead, and the miss allocates nothing.
  *   - the focus is there but does not decode — `DecodeFailed`, in '''either''' mode
  *     (`ConditionalMode` governs absence only, so corrupt data never passes through silently);
  *   - the codec refuses to encode the new value — `EncodeRefused`, in either mode;
  *   - the caller's function refuses (`modify` takes `A => Conditional[JsoniterFailure, A]`, and a
  *     plain `A => A` conforms).
  *
  * `.replace` / `.modify` are partial puts: they write where the focus reads. [[create]] writes the
  * encoding at the path whatever is there (it decodes nothing), so it also overwrites a focus that
  * does not decode. The mode is fixed at construction (`JsoniterPrism[A]` and `path` are `Strict`;
  * `JsoniterPrism[A](ConditionalMode.Lenient)` or [[withConditionalMode]] picks the other) and
  * every derived optic (`.field`, `.at`, `.each`, [[raw]], [[inPlace]]) keeps it.
  *
  * Typed drilling (compile-time checked against the case-class schema, mirroring eo-circe's
  * `JsonPrism` surface):
  *
  * {{{
  * val streetP = JsoniterPrism[Person].field(_.address).field(_.street)
  * val street2 = JsoniterPrism[Person].address.street        // Dynamic sugar, same optic
  * val firstT  = JsoniterPrism[Basket].field(_.items).at(0)  // array index
  * val allT    = JsoniterPrism[Basket].field(_.items).each   // JsoniterTraversal
  * }}}
  *
  * '''In place.''' A document inside a larger buffer (one network read holding several messages,
  * say) is read where it lies by the in-place face: `prism.inPlace` — or
  * `JsoniterPrism.inPlace[A]`, to drill from there — is the same prism over a [[JsonSlice]]
  * (`JsonSlice(bytes, offset, length)`, a view, nothing copied), with the same laws. This prism's
  * whole-array scan and splice are the `(0, length)` case of the in-place face's. See
  * [[JsoniterInPlacePrism]] for what not copying asks of the caller, and what writes return.
  *
  * Each drilled step needs a `JsonValueCodec` for its focus type in scope (derive leaf codecs via
  * `JsonCodecMaker.make` from `jsoniter-scala-macros`, which callers add themselves). To skip
  * intermediate codecs entirely, use the string-path factory — `JsoniterPrism.fromPath[String]`
  * needs only the leaf codec, and returns the prism in an `Either` (a path is data).
  *
  * '''Laws & preconditions''' (normative):
  *
  *   - A lawful fallible optic (`ConditionalWriteLaws`) in either mode, with no round trip assumed:
  *     the codec may be lossy or asymmetric. `modify` is read-then-`replace`, the last write wins,
  *     a written document is canonical, and a refusal is returned as is, never written.
  *   - A `Rejection` is never a legitimate focus or document: success and refusal are told apart by
  *     one type test.
  *   - The laws hold '''up to canonical re-encoding of the focused slice''': `modify(identity)`
  *     re-encodes the focus through the codec, normalising number forms (`1e0` → `1.0`), escapes,
  *     and key order INSIDE the span. Bytes outside the span (whitespace, sibling formatting) are
  *     never touched.
  *   - Only the ROOT prism ([[JsoniterPrism.apply]], empty path) is additionally a full-cover
  *     Prism: there [[reverseGet]] is a genuine build.
  *
  * @group Optics
  */
final class JsoniterPrism[A] private[jsoniter] (
    private[jsoniter] val steps: List[PathStep],
    final val conditionalMode: ConditionalMode,
)(using codec: JsonValueCodec[A])
    extends Optic[
      Array[Byte],
      Conditional[JsoniterFailure, Array[Byte]],
      A,
      Conditional[JsoniterFailure, A],
      Affine,
    ],
      JsoniterPrismPath[A, JsoniterPrism, JsoniterTraversal]:

  type X = (Conditional[JsoniterFailure, Array[Byte]], (Array[Byte], Int, Int))

  // `to` / `from` are 1-call forwarders; the large bodies live in private
  // methods so the abstract-`def` entry stays a few bytes and inlines into
  // every caller without blowing its C2 inlining budget — PrintInlining
  // showed the direct 103/175-byte bodies failing with "callee is too
  // large" at hot use sites, where the old `val to` encoding's 12-byte
  // Function1 bridges inlined everywhere (the big body compiled
  // separately). The forwarders recreate that shape under the `def`
  // encoding: `to (6 bytes) inline` at every site.
  def to(bytes: Array[Byte]): Affine[X, A] = scan(bytes)

  def from(aff: Affine[X, Conditional[JsoniterFailure, A]]): Conditional[JsoniterFailure, Array[
    Byte
  ]] = splice(aff)

  /** Encode `a` standalone, or `EncodeRefused`. Lawful only for the ROOT prism (a real
    * `Prism.reverseGet` — `Array[Byte] <-> A` whole-document); on a drilled prism it cannot restore
    * siblings, which is why the Optic seam carries the source bytes instead of calling this.
    */
  def reverseGet(a: A): Conditional[JsoniterFailure, Array[Byte]] =
    JsoniterPrism.encodeOrReject(steps)(writeToArray(a)(using codec))

  /** Write the encoding of `a` at the focus's address, whatever is there: the old focus is never
    * decoded, so this also overwrites one that does not decode (and pays for no decode). The path
    * must still resolve — a miss follows the [[conditionalMode]]. Equal to
    * `raw.replace(encode(a))`: build with the codec, write with the path.
    */
  def create(a: A): Array[Byte] => Conditional[JsoniterFailure, Array[Byte]] = bytes =>
    JsoniterPrism.scanRange[Array[Byte], Unit, Conditional[JsoniterFailure, Array[Byte]]](
      bytes,
      bytes,
      0,
      bytes.length,
      steps,
      conditionalMode,
    )(
      (_, _) => (),
      identity,
      (start, end, _) => write(bytes, start, end, a),
    )

  /** This prism with another [[dev.constructive.eo.data.ConditionalMode]]; same path and codec. */
  def withConditionalMode(mode: ConditionalMode): JsoniterPrism[A] =
    new JsoniterPrism[A](steps, mode)

  /** Re-focus this prism on the '''raw encoded slice''': same path, same span scan, but the focus
    * is the focused value's own JSON bytes — captured verbatim on read (`readRawValAsBytes`),
    * spliced verbatim on write (`writeRawVal`). No typed decode ever runs. The seam for
    * format-level consumers that transform the slice as a document of its own — e.g. the avro
    * bridge's structural `.avro` face (`dev.constructive.eo.avro.jsoniter`).
    *
    * The focus is a '''copy''' of the span, in an array of its own. The in-place face's `.raw`
    * ([[JsoniterInPlacePrism.raw]]) focuses a [[JsonSlice]] view of the span instead.
    */
  def raw: JsoniterPrism[Array[Byte]] =
    new JsoniterPrism[Array[Byte]](steps, conditionalMode)(using JsoniterPrism.rawCodec)

  /** This prism, reading its document '''in place''': same path, same focus, same mode, but the
    * source is a [[JsonSlice]] — a range of a larger byte array — scanned and decoded where it
    * lies. `JsoniterPrism[Person].field(_.age).inPlace` is the same optic as
    * `JsoniterPrism.inPlace[Person].field(_.age)`: drill before or after.
    *
    * '''No copy is made''': the optic reads, and with `.raw` focuses, the caller's array where it
    * lies. So:
    *
    *   - '''Don't mutate the array''' while the slice, or anything read from it, is in use.
    *   - A slice, and any slice focus (`.raw`), keeps the '''whole''' underlying array reachable:
    *     call [[JsonSlice.toArray]] for anything kept long-term.
    *   - '''Writes never mutate the source.''' A write that splices returns a slice over a
    *     '''fresh''' array holding only the slice's bytes, the new focus spliced in (offset 0); a
    *     lenient miss hands back the input slice itself.
    *
    * See [[JsoniterInPlacePrism]].
    */
  def inPlace: JsoniterInPlacePrism[A] =
    new JsoniterInPlacePrism[A](steps, InPlaceFocus.typed, conditionalMode)

  // The whole array is the `(0, length)` case of the ranged scan and splice the in-place face uses.
  private def scan(bytes: Array[Byte]): Affine[X, A] =
    JsoniterPrism.scanRange[Array[Byte], A, Affine[X, A]](
      bytes,
      bytes,
      0,
      bytes.length,
      steps,
      conditionalMode,
    )(
      (start, end) => readFromSubArray(bytes, start, end)(using codec),
      missed => new Affine.Miss[X](missed),
      (start, end, a) => new Affine.Hit[X, A]((bytes, start, end), a),
    )

  private def splice(
      aff: Affine[X, Conditional[JsoniterFailure, A]]
  ): Conditional[JsoniterFailure, Array[Byte]] =
    aff match
      case h: Affine.Hit[X, Conditional[JsoniterFailure, A]] =>
        // h.snd carries (src, start, end); the user's `.modify` / `.replace` arrives baked into h.b.
        val at = h.snd
        write(at._1, at._2, at._3, h.b)
      case m: Affine.Miss[X] => m.fst

  /** `b` encoded via the codec and spliced over `src`'s `[start, end)` in a fresh buffer; a
    * rejected focus, or a refused encode, is the result as is. Shared with [[create]].
    */
  private def write(
      src: Array[Byte],
      start: Int,
      end: Int,
      b: Conditional[JsoniterFailure, A],
  ): Conditional[JsoniterFailure, Array[Byte]] =
    Conditional.rebuildWith(b) { a =>
      Conditional.rebuildWith(reverseGet(a)) { enc =>
        JsoniterPrism.spliceRange(src, 0, src.length, start, end, enc, 0, enc.length)
      }
    }

  // ---- Path building (for the JsoniterPath macros) ----------------

  private[jsoniter] def withSteps[B](steps: List[PathStep])(using
      JsonValueCodec[B]
  ): JsoniterPrism[B] =
    new JsoniterPrism[B](steps, conditionalMode)

  private[jsoniter] def toTraversal[B](using JsonValueCodec[B]): JsoniterTraversal[B] =
    new JsoniterTraversal[B](steps :+ PathStep.Wildcard, conditionalMode)

object JsoniterPrism
    extends JsoniterPathConstructors[JsoniterPrism](
      [A] =>
        (steps: List[PathStep], codec: JsonValueCodec[A], mode: ConditionalMode) =>
          new JsoniterPrism[A](steps, mode)(using codec),
      (path, steps) =>
        if steps.contains(PathStep.Wildcard) then
          Left(
            s"JsoniterPrism path '$path' contains '[*]' — use JsoniterTraversal for wildcard paths"
          )
        else Right(steps),
    ):

  /** Scan the document in `bytes[from, until)` for `steps` and read the focused span with `decode`
    * (which may throw): `hit(start, end, value)` with the span's absolute positions, or
    * `miss(passThrough)` — `source` on a lenient miss, else a rejection saying why (the scan's
    * reason on a strict miss, `DecodeFailed` in either mode when the span does not decode). Inline,
    * so the whole-array prism and its in-place face share one body (and the one decode `catch`)
    * without a call or a closure between them. A lenient scan asks the scanner for no reason, so
    * its miss allocates nothing.
    */
  private[jsoniter] inline def scanRange[S, A, R](
      source: S,
      bytes: Array[Byte],
      from: Int,
      until: Int,
      steps: List[PathStep],
      mode: ConditionalMode,
  )(
      inline decode: (Int, Int) => A,
      inline miss: Conditional[JsoniterFailure, S] => R,
      inline hit: (Int, Int, A) => R,
  ): R =
    val span = JsonPathScanner.find(bytes, from, until, steps, mode eq ConditionalMode.Strict)
    if !span.isHit then miss(missed(span, steps, source))
    else
      // The boundary with jsoniter-scala's throwing decode: its one catch. `hit` itself never
      // throws (an encode has its own boundary, `encodeOrReject`).
      try
        val a = decode(span.start, span.end)
        hit(span.start, span.end, a)
      catch case e: Throwable => miss(decodeFailed(steps, e))

  // The failure paths stay out of line: inlined into `scanRange`, they grew every scan past what
  // C2 inlines into its caller, and a lenient miss's `Affine.Miss` escaped (+16 B).
  // A lenient scan's miss is `JsonPathScanner.Miss`, with no reason: `source` passes through.
  private[jsoniter] def missed[S](
      span: JsonPathScanner.Span,
      steps: List[PathStep],
      source: S
  ): Conditional[JsoniterFailure, S] =
    if span eq JsonPathScanner.Miss then source
    else Conditional.reject(JsoniterFailure.ofMiss(span, steps))

  /** `DecodeFailed`; a fatal throwable (`NonFatal` says no) is rethrown. */
  private[jsoniter] def decodeFailed(
      steps: List[PathStep],
      e: Throwable
  ): Conditional[JsoniterFailure, Nothing] =
    if NonFatal(e) then Conditional.reject(JsoniterFailure.DecodeFailed(steps, e)) else throw e

  /** The boundary with jsoniter-scala's throwing encode: `encode`'s value, or `EncodeRefused`. */
  private[jsoniter] inline def encodeOrReject[R](steps: List[PathStep])(
      inline encode: R
  ): Conditional[JsoniterFailure, R] =
    try encode
    catch case e: Throwable => encodeRefused(steps, e)

  /** `EncodeRefused`; a fatal throwable is rethrown. Out of line, as [[decodeFailed]]. */
  private[jsoniter] def encodeRefused(
      steps: List[PathStep],
      e: Throwable
  ): Conditional[JsoniterFailure, Nothing] =
    if NonFatal(e) then Conditional.reject(JsoniterFailure.EncodeRefused(steps, e)) else throw e

  /** `src[from, start) ++ enc[encFrom, encFrom + encLength) ++ src[end, until)` in a fresh array:
    * the document in `src[from, until)` with its `[start, end)` span replaced by the encoded focus.
    * Three `arraycopy`s.
    */
  private[jsoniter] def spliceRange(
      src: Array[Byte],
      from: Int,
      until: Int,
      start: Int,
      end: Int,
      enc: Array[Byte],
      encFrom: Int,
      encLength: Int,
  ): Array[Byte] =
    val head = start - from
    val tail = until - end
    val out = new Array[Byte](head + encLength + tail)
    System.arraycopy(src, from, out, 0, head)
    System.arraycopy(enc, encFrom, out, head, encLength)
    System.arraycopy(src, end, out, head + encLength, tail)
    out

  /** Raw-slice codec behind [[JsoniterPrism.raw]]: decode captures the focused value's encoded
    * bytes verbatim, encode splices them back verbatim.
    */
  private[jsoniter] val rawCodec: JsonValueCodec[Array[Byte]] = new JsonValueCodec[Array[Byte]]:
    def decodeValue(in: JsonReader, default: Array[Byte]): Array[Byte] = in.readRawValAsBytes()
    def encodeValue(bs: Array[Byte], out: JsonWriter): Unit = out.writeRawVal(bs)
    def nullValue: Array[Byte] = null.asInstanceOf[Array[Byte]]

  /** Root-level Prism from a JSON byte buffer to a native type `A`, with `ConditionalMode.Strict`:
    * `to` decodes the WHOLE document via the codec (a `DecodeFailed` rejection when it doesn't
    * decode as `A`), `from` / [[JsoniterPrism.reverseGet]] encode via `writeToArray`. Drill from
    * here with `.field`: `JsoniterPrism[Person].field(_.age)`.
    *
    * @group Optics
    */
  def apply[A](using JsonValueCodec[A]): JsoniterPrism[A] =
    fromSteps(Nil)

  /** [[apply]] with the given miss handling. */
  def apply[A](mode: ConditionalMode)(using JsonValueCodec[A]): JsoniterPrism[A] =
    fromSteps(Nil, mode)

  /** The root prism, reading its document '''in place''' — `JsoniterPrism[A].inPlace`, a
    * `Prism[JsonSlice, A]` to drill from: `JsoniterPrism.inPlace[Issue].field(_.detail).raw`.
    *
    * '''No copy is made''': the optic reads, and with `.raw` focuses, the caller's array where it
    * lies. Don't mutate the array while the slice or anything read from it is in use; a slice, and
    * any slice focus, keeps the whole underlying array reachable (call [[JsonSlice.toArray]] for
    * anything kept long-term); writes never mutate the source, but return a slice over a fresh
    * array. See [[JsoniterInPlacePrism]].
    *
    * @group Optics
    */
  def inPlace[A](using JsonValueCodec[A]): JsoniterInPlacePrism[A] =
    fromSteps[A](Nil).inPlace

  /** [[inPlace]] with the given miss handling. */
  def inPlace[A](mode: ConditionalMode)(using JsonValueCodec[A]): JsoniterInPlacePrism[A] =
    fromSteps[A](Nil, mode).inPlace

/** A [[JsoniterPrism]] that reads its document '''in place''': the source is a [[JsonSlice]], a
  * range of a larger byte array, scanned and decoded where it lies. Made by `prism.inPlace`, or at
  * the root by [[JsoniterPrism.inPlace]] to drill from there with the same `.field` / `.at` /
  * `.each` / Dynamic surface ([[JsoniterPrismPath]]). Same path, same codec, same
  * [[dev.constructive.eo.data.ConditionalMode]], the same refusals and the same '''Laws &
  * preconditions''' as the whole-array prism, with slices compared by content.
  *
  * '''No copy is made.''' The optic reads the caller's array where it lies, and `.raw` focuses a
  * view of it. So:
  *
  *   - '''Don't mutate the array''' while the slice, or anything read from it (a `.raw` focus), is
  *     in use: the optic reads the bytes as they are when it runs.
  *   - A slice, and any slice focus, keeps the '''whole''' underlying array reachable, however few
  *     bytes it covers. Call [[JsonSlice.toArray]] for anything kept long-term.
  *   - '''Writes never mutate the source.''' A write that splices (a `Hit`) returns a slice over a
  *     '''fresh''' array holding only the slice's bytes — `array[offset, start) ++ encoded ++
  *     array[end, until)` — at offset 0; the bytes around the slice are neither copied nor touched.
  *     A lenient miss hands back the input slice itself.
  *
  * Carrier: [[dev.constructive.eo.data.Affine]]. Shape `Optic[JsonSlice,
  * Conditional[JsoniterFailure, JsonSlice], A, Conditional[JsoniterFailure, A], Affine]`:
  *
  *   - `type X = (Conditional[JsoniterFailure, JsonSlice], (JsonSlice, Int, Int))` — a miss carries
  *     what a write returns (the source slice, or a rejection); a hit carries the source slice with
  *     the focused span's ABSOLUTE `[start, end)` in its array.
  *   - `to` scans `slice.array` from `slice.offset` to `slice.until` and decodes the span via
  *     `readFromSubArray`. Nothing outside the slice is read, and nothing is copied.
  *   - `from` on a Hit encodes the new focus and splices it in, as above.
  *
  * The whole-array [[JsoniterPrism]] runs the same scan and splice over `(0, length)`, so a slice
  * reads and writes exactly like the same bytes copied out.
  *
  * @group Optics
  */
final class JsoniterInPlacePrism[A] private[jsoniter] (
    private[jsoniter] val steps: List[PathStep],
    focus: InPlaceFocus[A],
    final val conditionalMode: ConditionalMode,
) extends Optic[
      JsonSlice,
      Conditional[JsoniterFailure, JsonSlice],
      A,
      Conditional[JsoniterFailure, A],
      Affine,
    ],
      JsoniterPrismPath[A, JsoniterInPlacePrism, JsoniterInPlaceTraversal]:

  type X = (Conditional[JsoniterFailure, JsonSlice], (JsonSlice, Int, Int))

  // 1-call forwarders, for the same inlining reason as JsoniterPrism's.
  def to(slice: JsonSlice): Affine[X, A] = scan(slice)

  def from(
      aff: Affine[X, Conditional[JsoniterFailure, A]]
  ): Conditional[JsoniterFailure, JsonSlice] =
    splice(aff)

  /** Encode `a` standalone, as a slice over an array of its own, or `EncodeRefused`. Lawful only
    * for the ROOT prism, as [[JsoniterPrism.reverseGet]] is.
    */
  def reverseGet(a: A): Conditional[JsoniterFailure, JsonSlice] =
    JsoniterPrism.encodeOrReject(steps)(focus.standalone(a))

  /** Write the encoding of `a` at the focus's address, whatever is there — as
    * [[JsoniterPrism.create]], into a fresh array.
    */
  def create(a: A): JsonSlice => Conditional[JsoniterFailure, JsonSlice] = slice =>
    JsoniterPrism.scanRange[JsonSlice, Unit, Conditional[JsoniterFailure, JsonSlice]](
      slice,
      slice.array,
      slice.offset,
      slice.until,
      steps,
      conditionalMode,
    )((_, _) => (), identity, (start, end, _) => write(slice, start, end, a))

  /** This prism with another [[dev.constructive.eo.data.ConditionalMode]]; same path and focus. */
  def withConditionalMode(mode: ConditionalMode): JsoniterInPlacePrism[A] =
    new JsoniterInPlacePrism[A](steps, focus, mode)

  /** Re-focus on the '''raw encoded span''', as a [[JsonSlice]]: same path, same scan, but the
    * focus is the focused value's own JSON bytes — a '''view''' of them where they lie in the
    * source array, not a copy (the whole-array [[JsoniterPrism.raw]] copies them out). No typed
    * decode runs. The span is checked to be one well-formed JSON value (jsoniter-scala's `skip`,
    * which allocates nothing), so a malformed one is refused (`DecodeFailed`), as it is for
    * `JsoniterPrism.raw`.
    *
    * The focus is a slice of the '''source''' array, under the rules above: don't mutate the array
    * while it's in use, and it keeps the whole array reachable (`.toArray` to keep it). It is the
    * source of further in-place optics, through ordinary `andThen`:
    * `JsoniterPrism.inPlace[Issue].field(_.detail).raw.andThen(severityP)`, with
    * `severityP = JsoniterPrism.inPlace[Detail].field(_.severity)`, is one fallible optic from the
    * message to its severity, nothing copied on the way down.
    *
    * '''Writing''' through it splices the new focus's bytes '''verbatim''' — no re-encoding and no
    * validation, as `JsoniterPrism.raw` writes — into a fresh array, by the write rule above:
    * neither the source array nor the new focus's own array is changed. A composed write (`(raw
    * andThen severityP).replace(s)`) re-encodes only the leaf: the inner prism splices it into a
    * fresh copy of the focused span, and this one splices that into a fresh copy of the document.
    */
  def raw: JsoniterInPlacePrism[JsonSlice] =
    new JsoniterInPlacePrism[JsonSlice](steps, InPlaceFocus.raw, conditionalMode)

  private def scan(slice: JsonSlice): Affine[X, A] =
    val bytes = slice.array
    JsoniterPrism.scanRange[JsonSlice, A, Affine[X, A]](
      slice,
      bytes,
      slice.offset,
      slice.until,
      steps,
      conditionalMode,
    )(
      (start, end) => focus.read(bytes, start, end),
      missed => new Affine.Miss[X](missed),
      (start, end, a) => new Affine.Hit[X, A]((slice, start, end), a),
    )

  private def splice(
      aff: Affine[X, Conditional[JsoniterFailure, A]]
  ): Conditional[JsoniterFailure, JsonSlice] =
    aff match
      case h: Affine.Hit[X, Conditional[JsoniterFailure, A]] =>
        val at = h.snd
        write(at._1, at._2, at._3, h.b)
      case m: Affine.Miss[X] => m.fst

  /** `b` encoded and spliced over `src`'s `[start, end)`, in a fresh array; a rejected focus, or a
    * refused encode (`EncodeRefused`), is the result as is.
    */
  private def write(
      src: JsonSlice,
      start: Int,
      end: Int,
      b: Conditional[JsoniterFailure, A],
  ): Conditional[JsoniterFailure, JsonSlice] =
    Conditional.rebuildWith(b) { a =>
      Conditional.rebuildWith(JsoniterPrism.encodeOrReject(steps)(focus.encode(a))) { enc =>
        JsonSlice(
          JsoniterPrism.spliceRange(
            src.array,
            src.offset,
            src.until,
            start,
            end,
            enc.array,
            enc.offset,
            enc.length,
          )
        )
      }
    }

  // ---- Path building (for the JsoniterPath macros) ----------------

  private[jsoniter] def withSteps[B](steps: List[PathStep])(using
      JsonValueCodec[B]
  ): JsoniterInPlacePrism[B] =
    new JsoniterInPlacePrism[B](steps, InPlaceFocus.typed[B], conditionalMode)

  private[jsoniter] def toTraversal[B](using JsonValueCodec[B]): JsoniterInPlaceTraversal[B] =
    new JsoniterInPlaceTraversal[B](steps :+ PathStep.Wildcard, conditionalMode)

/** How a [[JsoniterInPlacePrism]] reads its focus out of a span and writes one back: decoded
  * through a codec, or (`.raw`) the span itself, as a view.
  */
sealed abstract private[jsoniter] class InPlaceFocus[A]:

  /** The focus in `bytes[start, end)`. Throws when the span doesn't decode: the scan's one `catch`
    * makes that a `DecodeFailed` refusal.
    */
  def read(bytes: Array[Byte], start: Int, end: Int): A

  /** `a`'s JSON, to splice in. May be a view of `a`'s own bytes: the splice copies them. Throws
    * when the codec refuses: the write's one `catch` makes that an `EncodeRefused` refusal.
    */
  def encode(a: A): JsonSlice

  /** `a`'s JSON, in an array of its own. Throws as [[encode]] does. */
  def standalone(a: A): JsonSlice

private[jsoniter] object InPlaceFocus:

  /** Decode and encode through `codec`. */
  def typed[A](using codec: JsonValueCodec[A]): InPlaceFocus[A] = new InPlaceFocus[A]:
    def read(bytes: Array[Byte], start: Int, end: Int): A =
      readFromSubArray(bytes, start, end)(using codec)
    def encode(a: A): JsonSlice = JsonSlice(writeToArray(a)(using codec))
    def standalone(a: A): JsonSlice = encode(a)

  /** The span itself, once checked to be one well-formed JSON value; written back verbatim. */
  val raw: InPlaceFocus[JsonSlice] = new InPlaceFocus[JsonSlice]:
    def read(bytes: Array[Byte], start: Int, end: Int): JsonSlice =
      readFromSubArray(bytes, start, end)(using skipCodec)
      JsonSlice.unchecked(bytes, start, end - start)
    def encode(a: JsonSlice): JsonSlice = a
    def standalone(a: JsonSlice): JsonSlice = JsonSlice(a.toArray)

  /** Checks that a span holds one JSON value and nothing after it, allocating nothing: skips it. */
  private val skipCodec: JsonValueCodec[Unit] = new JsonValueCodec[Unit]:
    def decodeValue(in: JsonReader, default: Unit): Unit = in.skip()
    def encodeValue(x: Unit, out: JsonWriter): Unit = out.writeNull()
    def nullValue: Unit = ()
