package dev.constructive.eo.avro

import scala.annotation.tailrec
import scala.util.control.NonFatal

import dev.constructive.eo.data.Conditional
import java.io.{ByteArrayOutputStream, InputStream}
import java.util.{Arrays, HashMap, List as JList}
import org.apache.avro.Schema
import org.apache.avro.generic.{GenericDatumReader, GenericDatumWriter, IndexedRecord}
import org.apache.avro.io.{
  BinaryData,
  BinaryDecoder,
  BinaryEncoder,
  Decoder,
  DecoderFactory,
  EncoderFactory
}

/** Internal byte-offset locator behind [[AvroPrism]]'s byte-carried optic (`to`/`from`) and its
  * slice/graft surface.
  *
  * Given the binary encoding of a record under `rootSchema`, [[locate]] resolves an optic path to
  * the byte span `[fieldStart, end)` of the focused field's encoded value — WITHOUT materialising
  * an `IndexedRecord`. The walk drives apache-avro's `directBinaryDecoder` (the non-buffering
  * variant, so stream position == logical decode position) over a position-counting
  * [[InputStream]], skipping non-target fields in schema order via a hand-rolled skip switch over
  * `Schema.Type`.
  *
  * '''Scope (Phase 1 of the zero-copy plan).''' Only the offset machinery needed by `sliceBytes` /
  * `graftBytes` lives here — [[PathStep.Field]] descent through records and
  * [[PathStep.UnionBranch]] resolution. [[PathStep.Index]] is deliberately unsupported (array
  * elements sit inside length-prefixed blocks whose framing a graft would have to rewrite) and
  * surfaces as [[AvroFailure.UnsupportedSpanStep]] — the byte optic Misses on such paths; the
  * record face (`.record`) keeps supporting Index steps through the parsed walk.
  *
  * Every failure is structured ([[AvroFailure]]), never thrown: truncated / malformed bytes arrive
  * as [[AvroFailure.BinaryParseFailed]], schema misses as [[AvroFailure.PathMissing]] /
  * [[AvroFailure.NotARecord]] / [[AvroFailure.UnionResolutionFailed]].
  */
private[avro] object AvroBinaryCursor:

  /** Byte span of a focused field's encoding inside a binary-encoded record.
    *
    * When the focused position is a union branch (terminal [[PathStep.UnionBranch]]), the span
    * separates the branch-index bytes from the value bytes: `fieldStart` opens the zigzag branch
    * index, `valueStart` opens the branch value, and `branchOrdinal` carries the ordinal of the
    * path's REQUESTED branch (which is what a graft re-synthesises — not necessarily the runtime
    * branch of these bytes when located leniently). Otherwise `valueStart == fieldStart` and
    * `branchOrdinal` is `None` — for a union-TYPED field focused without a `.union[Branch]` step,
    * the branch index is part of the value span (the focus type's encoding IS index + value).
    *
    * @param fieldStart
    *   start (inclusive) of the focused field's full encoding
    * @param valueStart
    *   start (inclusive) of the value bytes (`== fieldStart` unless union-branch-focused)
    * @param end
    *   end (exclusive) of the focused field's encoding
    * @param valueSchema
    *   schema of the value bytes (the branch schema when union-branch-focused)
    * @param branchOrdinal
    *   ordinal of the path's requested union branch; `None` when the terminal step isn't a
    *   [[PathStep.UnionBranch]]
    */
  final case class BinarySpan(
      fieldStart: Int,
      valueStart: Int,
      end: Int,
      valueSchema: Schema,
      branchOrdinal: Option[Int],
  )

  /** Resolve `path` to the byte span of the focused value inside `bytes` (the binary encoding of a
    * record under `rootSchema`).
    *
    * @param strictTerminalUnion
    *   when the TERMINAL step is a [[PathStep.UnionBranch]]: `true` (slice) requires the runtime
    *   branch of `bytes` to match the requested branch (mismatch →
    *   [[AvroFailure.UnionResolutionFailed]]); `false` (graft) tolerates a mismatch — the span
    *   covers whatever branch the bytes currently carry, and `branchOrdinal` still reports the
    *   REQUESTED branch so the graft can re-synthesise its index. Non-terminal union steps are
    *   always strict (the walk cannot descend a branch that isn't there).
    */
  def locate(
      bytes: Array[Byte],
      rootSchema: Schema,
      path: Array[PathStep],
      strictTerminalUnion: Boolean,
  ): Either[AvroFailure, BinarySpan] =
    locateFrom(bytes, rootSchema, path, strictTerminalUnion, startPos = 0)

  /** [[locate]] starting at an interior offset — `bytes(startPos)` must open an encoding of
    * `schema`. Backs the per-element focus walk of [[locateElements]].
    */
  def locateFrom(
      bytes: Array[Byte],
      schema: Schema,
      path: Array[PathStep],
      strictTerminalUnion: Boolean,
      startPos: Int,
  ): Either[AvroFailure, BinarySpan] =
    try locateUncaught(bytes, schema, path, strictTerminalUnion, startPos)
    catch case NonFatal(t) => Left(AvroFailure.BinaryParseFailed(t))

  /** One array element's boundaries plus its focused sub-span. `focus` is the suffix walk's failure
    * when it refused this element (path miss, branch mismatch, index step) — or, later, the slice
    * decode's: the traversal demotes those so spans and foci stay 1:1.
    */
  final case class ElementSpan(start: Int, end: Int, focus: Either[AvroFailure, BinarySpan])

  /** The focused byte spans of an array-terminal walk — the traversal counterpart of [[locate]].
    *
    * Resolves `prefix` to an array-typed field, walks the array's block framing, and resolves
    * `suffix` inside EVERY element. Whole-walk failures (bad prefix, non-array terminal, truncated
    * bytes) surface as `Left`.
    *
    * `canonicalFraming = false` flags payloads whose array used the negative-count (byte-sized)
    * block framing: in-place splices would leave the recorded block byte-sizes stale, so write
    * paths must go through [[reframeArray]] instead of [[spliceAll]].
    */
  final case class ElementSpans(
      array: BinarySpan,
      elements: Vector[ElementSpan],
      canonicalFraming: Boolean,
  )

  def locateElements(
      bytes: Array[Byte],
      rootSchema: Schema,
      prefix: Array[PathStep],
      suffix: Array[PathStep],
  ): Either[AvroFailure, ElementSpans] =
    locate(bytes, rootSchema, prefix, strictTerminalUnion = true).flatMap { arr =>
      if arr.valueSchema.getType != Schema.Type.ARRAY then
        Left(AvroFailure.NotAnArray(AvroWalk.terminalOf(prefix)))
      else
        try Right(walkElementsUncaught(bytes, arr, suffix))
        catch case NonFatal(t) => Left(AvroFailure.BinaryParseFailed(t))
    }

  private def walkElementsUncaught(
      bytes: Array[Byte],
      arr: BinarySpan,
      suffix: Array[PathStep],
  ): ElementSpans =
    val elemSchema = arr.valueSchema.getElementType
    val in = new CountingInputStream(bytes, arr.valueStart)
    val d = DecoderFactory.get().directBinaryDecoder(in, null)
    val elements = Vector.newBuilder[ElementSpan]
    val canonical =
      walkElementBlocks(bytes, elemSchema, suffix, in, d, elements, d.readLong(), true)
    ElementSpans(arr, elements.result(), canonical)

  /** Walk `remaining` elements of one array block: skip each element's encoding, then run the
    * per-element focus locate (`suffix`) on a fresh cursor at the element start, recording an
    * [[ElementSpan]]. A focus-walk failure keeps the element (marked focus-less) so its bytes
    * survive a re-frame.
    */
  @tailrec private def walkElementItems(
      bytes: Array[Byte],
      elemSchema: Schema,
      suffix: Array[PathStep],
      in: CountingInputStream,
      d: Decoder,
      elements: scala.collection.mutable.Builder[ElementSpan, Vector[ElementSpan]],
      remaining: Long,
  ): Unit =
    if remaining > 0L then
      val elemStart = in.position
      skipValue(elemSchema, d)
      val focus = locateFrom(
        bytes,
        elemSchema,
        suffix,
        strictTerminalUnion = true,
        startPos = elemStart,
      )
      elements += ElementSpan(elemStart, in.position, focus)
      walkElementItems(bytes, elemSchema, suffix, in, d, elements, remaining - 1L)

  /** Walk one array's `d.readLong()`-framed block structure from an already-read leading `count`,
    * threading whether the framing has stayed canonical (positive counts only — negative byte-sized
    * blocks make in-place splices unsafe). Returns the final canonical flag; companion of
    * [[walkElementItems]].
    */
  @tailrec private def walkElementBlocks(
      bytes: Array[Byte],
      elemSchema: Schema,
      suffix: Array[PathStep],
      in: CountingInputStream,
      d: Decoder,
      elements: scala.collection.mutable.Builder[ElementSpan, Vector[ElementSpan]],
      count: Long,
      canonical: Boolean,
  ): Boolean =
    if count == 0L then canonical
    else
      // -Long.MinValue == Long.MinValue: negating leaves it negative, the item loop would be
      // skipped, and the walk would confidently misparse element data as block framing.
      val negative = count < 0L
      if negative && count == Long.MinValue then
        throw new java.io.IOException("array block count Long.MinValue is not a valid framing")
      val n = if negative then -count else count
      if negative then
        d.readLong(): Unit // block byte-size — goes stale across a size-changing splice
      walkElementItems(bytes, elemSchema, suffix, in, d, elements, n)
      walkElementBlocks(
        bytes,
        elemSchema,
        suffix,
        in,
        d,
        elements,
        d.readLong(),
        canonical && !negative,
      )

  /** Zigzag-varint encoding of `n` (Avro `long` wire form) — the block count emitted by
    * [[reframeArray]].
    */
  def zigZagLong(n: Long): Array[Byte] =
    val buf = new Array[Byte](10)
    val len = BinaryData.encodeLong(n, buf, 0)
    if len == 10 then buf else Arrays.copyOf(buf, len)

  /** Rebuild the whole array region with CANONICAL framing (one positive-count block + zero
    * terminator), applying per-element focus replacements — the write path for payloads whose
    * original framing carried block byte-sizes that an in-place splice would falsify.
    *
    * `encodedFoci` aligns 1:1, in order, with the elements that have a focus; the others keep their
    * original bytes.
    */
  def reframeArray(
      bytes: Array[Byte],
      plan: ElementSpans,
      encodedFoci: Vector[Array[Byte]],
  ): Array[Byte] =
    val out = new ByteArrayOutputStream(bytes.length + 16)
    out.write(bytes, 0, plan.array.valueStart)
    if plan.elements.nonEmpty then
      val countBytes = zigZagLong(plan.elements.length.toLong)
      out.write(countBytes, 0, countBytes.length)
    var k = 0
    plan.elements.foreach { e =>
      e.focus match
        case Right(f) =>
          val newBytes = encodedFoci(k)
          k += 1
          out.write(bytes, e.start, f.fieldStart - e.start)
          // Re-synthesise the requested union branch index when the element focus is a
          // `.each.union[B]` branch (branchOrdinal = Some) — mirrors spliceAll. For a leaf /
          // fields element focus branchOrdinal is None and this is a no-op.
          f.branchOrdinal.foreach { o =>
            val idx = zigZagInt(o)
            out.write(idx, 0, idx.length)
          }
          out.write(newBytes, 0, newBytes.length)
          out.write(bytes, f.end, e.end - f.end)
        case Left(_) => out.write(bytes, e.start, e.end - e.start)
    }
    out.write(0) // zero-count block terminator
    out.write(bytes, plan.array.end, bytes.length - plan.array.end)
    out.toByteArray

  /** Per-thread reusable read plumbing, shared by both [[DatumReaders]] instances (the decoder is
    * datum-type-agnostic). `decoder` is `null` until the thread's first binary decode; it is passed
    * as the `reuse` argument to `DecoderFactory.binaryDecoder`, which returns the same instance
    * reconfigured onto the new byte range, so a thread allocates a decoder only once. `busy` marks
    * a decode in progress on the thread: a decode nested in it (a logical-type `Conversion` that
    * decodes through this module while apache-avro reads) must not reconfigure the decoder the
    * outer one is reading from.
    */
  final private class ReadPlumbing:
    var decoder: BinaryDecoder | Null = null
    var busy: Boolean = false

  private val readPlumbing: ThreadLocal[ReadPlumbing] =
    ThreadLocal.withInitial(() => new ReadPlumbing)

  /** THE module's binary read — every binary Avro decode (the `AvroCodec` root-payload helpers, the
    * slice decodes below, the circe-bridge parses in `AvroJson`) funnels through [[read]] on one of
    * the two instances below.
    *
    * '''Why cache at all:''' `ConfluentWire.recordReader` (and every other per-record entry point)
    * drives a decode once per Kafka record, so allocating a fresh `GenericDatumReader` per call —
    * which rebuilds the writer→reader resolution each time — and a fresh `BinaryDecoder`
    * `ByteSource` per call made these the two dominant decode-path allocators. A topic decodes the
    * same schema(-pair) over and over, so the reader is built once per distinct pair and reused.
    *
    * '''Why `D` per cache:''' `D` is fixed per CACHE, not per call — every `GenericDatumReader` in
    * an instance's map is created and used at the same `D`, so the datum needs no unchecked
    * narrowing anywhere; the type is tied to the cache at construction. [[records]] serves
    * record-schema decodes (`IndexedRecord`); [[leaves]] serves slice decodes whose focused value
    * may be a primitive / `Utf8` / union branch (`Any`). A schema pair drilled through both
    * instances costs one duplicate reader per thread — rare (root record schemas vs focused
    * sub-schemas) and harmless.
    *
    * '''Opting out:''' `threadLocalStorage = false` on the `ConfluentWire` decode constructors —
    * captured as a field of the built optic / reader and routed here — allocates a fresh reader and
    * decoder per call, the pre-cache behaviour. Two reasons to: the cache has no eviction (it grows
    * by one reader per distinct schema pair per thread, for the thread's lifetime — fine for
    * consumers decoding a few schema versions on a fixed pool, wrong for dynamically-parsed schemas
    * on large pools), and virtual-thread-per-task executors (each task is a fresh thread, so
    * caching only adds ThreadLocal + map overhead to every decode).
    */
  /** A reader used for one decode, sharing no state with any other reader on the thread. With
    * apache-avro's fast reader on (the default) a fresh `GenericDatumReader` already shares none.
    * With it off (`GenericData.setFastReaderEnabled(false)`, `-Dorg.apache.avro.fastread=false`),
    * every reader of one `(writer, reader)` schema pair on a thread takes the same
    * `ResolvingDecoder` from avro's static per-thread cache, and reading reconfigures it: a decode
    * nested under the same schemas would reset the resolver the outer decode is part-way through.
    * So on that path this reader builds its own.
    */
  final private class OneShotReader[D](writer: Schema, reader: Schema)
      extends GenericDatumReader[D](writer, reader):

    def readOnce(in: Decoder): D =
      if getData.isFastReaderEnabled then read(null, in)
      else
        val resolver = DecoderFactory
          .get()
          .resolvingDecoder(Schema.applyAliases(writer, reader), reader, in)
        val datum = read(null, reader, resolver).asInstanceOf[D]
        resolver.drain()
        datum

  final private[avro] class DatumReaders[D]:

    /** One reader per distinct `(writer, reader)` schema pair, per thread. Keyed on BOTH schemas
      * (structural `Schema` equality) so a reader built for one writer→reader pair is never handed
      * a record of a different pair — schema evolution stays honest. `ThreadLocal` because
      * `GenericDatumReader` is mutable and NOT thread-safe, and decodes run concurrently.
      */
    private val cache: ThreadLocal[HashMap[(Schema, Schema), GenericDatumReader[D]]] =
      ThreadLocal.withInitial(() => new HashMap())

    /** One datum of `reader`-schema shape read from `bytes[from, from+len)` as written under
      * `writer`. With `threadLocalStorage` (the default everywhere except an opted-out
      * `ConfluentWire` optic) the thread's cached reader and reusable `BinaryDecoder` are used,
      * decoding straight from the array (no `ByteArrayInputStream`); without it, a fresh reader and
      * decoder are allocated per call. A decode nested in another one on the same thread (a
      * logical-type `Conversion` that decodes through this module) also takes the fresh path, so it
      * never reconfigures the decoder, the reader or the resolver the outer decode is using (see
      * [[OneShotReader]]).
      *
      * Datum reuse (`read(reuse, …)`) is deliberately NOT used: apache-avro aliases the reused
      * record's mutable `Utf8` / bytes / fixed buffers, which would corrupt any caller that retains
      * a decoded record past the next decode on the same thread. A fresh datum (`read(null, …)`)
      * keeps every returned record independent — the reader and decoder reuse are the
      * unconditionally-safe bulk of the allocation win.
      */
    def read(
        bytes: Array[Byte],
        from: Int,
        len: Int,
        writer: Schema,
        reader: Schema,
        threadLocalStorage: Boolean,
    ): D =
      val plumbing = if threadLocalStorage then readPlumbing.get() else null
      if plumbing == null || plumbing.busy then
        new OneShotReader[D](writer, reader)
          .readOnce(DecoderFactory.get().binaryDecoder(bytes, from, len, null))
      else
        plumbing.busy = true
        try
          val decoder = DecoderFactory.get().binaryDecoder(bytes, from, len, plumbing.decoder)
          plumbing.decoder = decoder
          cache
            .get()
            .computeIfAbsent((writer, reader), k => new GenericDatumReader[D](k._1, k._2))
            .read(null, decoder)
        finally plumbing.busy = false

    /** Whole-payload curried form of [[read]] (thread-local storage) — the parse step behind the
      * bridges' byte optics (`AvroJson` / `AvroJsoniter` diagonals and `bytesToJson`), shared here
      * so neither bridge holds its own wrapper.
      */
    def parser(writer: Schema, reader: Schema): Array[Byte] => D =
      bytes => read(bytes, 0, bytes.length, writer, reader, threadLocalStorage = true)

    /** Single-schema [[parser]] — no writer → reader resolution. */
    def parser(schema: Schema): Array[Byte] => D =
      parser(schema, schema)

    /** Decode the value slice addressed by `span` under its resolved schema (may throw). */
    def readSpan(bytes: Array[Byte], span: BinarySpan): D =
      read(
        bytes,
        span.valueStart,
        span.end - span.valueStart,
        span.valueSchema,
        span.valueSchema,
        threadLocalStorage = true,
      )

    /** Parse a whole payload for a write: bytes that do not parse under `schema` are a
      * [[AvroFailure.BinaryParseFailed]] rejection — the apache-avro boundary of the bridges'
      * `.avro` faces.
      */
    def parseOrReject(bytes: Array[Byte], schema: Schema): Written[D] =
      try read(bytes, 0, bytes.length, schema, schema, threadLocalStorage = true)
      catch case NonFatal(t) => Conditional.reject(AvroFailure.BinaryParseFailed(t))

  end DatumReaders

  /** Record-schema decodes: the `AvroCodec` root-payload helpers, `ConfluentWire`'s translating
    * decode, `AvroJson.parseRecord`, and [[encodeFieldsOverlay]]'s parent read.
    */
  private[avro] val records = new DatumReaders[IndexedRecord]

  /** Focused-value (leaf) decodes, where the datum may not be a record: [[decodeSlice]] and
    * `AvroJson`'s structural parses.
    */
  private[avro] val leaves = new DatumReaders[Any]

  /** Per-thread reusable binary-write plumbing — [[writeDatum]]'s engine, the write mirror of the
    * [[DatumReaders]] reader cache + [[readPlumbing]] decoder on the read side (issue #119).
    *
    * '''Why cache at all:''' every whole-record and leaf write funnels through [[writeDatum]]. Its
    * first form allocated a fresh `ByteArrayOutputStream` (32-byte start — a multi-KB payload
    * reallocates and copies its buffer a dozen times on the way up), a fresh `GenericDatumWriter`,
    * and a fresh `BufferedBinaryEncoder` (2 KB internal buffer) on EVERY call. Measured on a
    * 15-field record with an all-`Option` nested record and an 18-branch union (245 B output):
    * 2,928 B/op of write-side plumbing against a 392 B/op reused-plumbing floor and 397 B/op for a
    * hand-written direct-to-encoder writer — the plumbing, not `GenericDatumWriter` dispatch, is
    * the bulk of the allocation gap reported in issue #119 over hand-written producers.
    *
    * '''Rebind, not rebuild:''' `EncoderFactory.binaryEncoder(out, reuse)` reconfigures a
    * `BufferedBinaryEncoder` in place — same 2 KB buffer (only replaced when the factory buffer
    * size changes), position back to 0 once any leftover bytes are flushed (see [[write]]) — so
    * steady-state writes allocate exactly the returned `toByteArray` result. The writer cache is
    * keyed per `Schema` like the read cache is keyed per schema pair; `GenericDatumWriter` is
    * mutable and NOT thread-safe, hence the `ThreadLocal` — the same reason [[DatumReaders.cache]]
    * exists.
    *
    * '''Lifetime caveat (same as [[DatumReaders]]):''' the writer map has no eviction — it grows by
    * one entry per distinct schema written on the thread. Producers write one schema repeatedly, so
    * this is the intended shape; dynamically-built schemas on a huge pool would instead want fresh
    * writers per call, which is exactly what the pre-#119 form did.
    */
  final private class DatumWriters:

    private val out = new ByteArrayOutputStream(4096)
    private var encoder: BinaryEncoder = EncoderFactory.get().binaryEncoder(out, null)
    private val cache = new HashMap[Schema, GenericDatumWriter[Any]]()

    /** A write on this thread is in progress. */
    private var busy = false

    /** Encode `datum` (of `schema` shape) to a fresh, detached `Array[Byte]` that never holds bytes
      * of another write. Two ways another write's bytes could get in:
      *
      *   - '''A write that threw partway''' leaves its bytes in the ENCODER's buffer, not only in
      *     `out`: rebinding would flush them into `out` after the reset
      *     (`BufferedBinaryEncoder.configure` flushes a non-empty buffer to its old sink, which is
      *     `out`), prefixing the next result with them. So every encode first flushes what an
      *     aborted write left behind, THEN resets `out` — a no-op flush when the previous write
      *     finished.
      *   - '''A write nested in this one''' on the same thread — an `IndexedRecord.get` or a
      *     logical-type `Conversion` that encodes through this module while apache-avro reads it —
      *     would reset `out` and the encoder under the outer write. A nested write runs on its own
      *     stream, encoder and writer instead ([[fresh]]); only the outermost write uses the cached
      *     plumbing, so the usual write allocates nothing more.
      */
    def write(datum: Any, schema: Schema): Array[Byte] =
      if busy then fresh(datum, schema)
      else
        busy = true
        try
          encoder.flush()
          out.reset()
          encoder = EncoderFactory.get().binaryEncoder(out, encoder)
          cache
            .computeIfAbsent(schema, s => new GenericDatumWriter[Any](s))
            .write(datum, encoder)
          encoder.flush()
          out.toByteArray
        finally busy = false

    /** The pre-#119 write: its own stream, encoder and writer, sharing nothing with the cached
      * ones.
      */
    private def fresh(datum: Any, schema: Schema): Array[Byte] =
      val bytes = new ByteArrayOutputStream()
      val enc = EncoderFactory.get().binaryEncoder(bytes, null)
      new GenericDatumWriter[Any](schema).write(datum, enc)
      enc.flush()
      bytes.toByteArray

  end DatumWriters

  /** One [[DatumWriters]] plumbing set per writing thread — see its scaladoc for why reuse is
    * thread-local.
    */
  private val writeCache: ThreadLocal[DatumWriters] =
    ThreadLocal.withInitial(() => new DatumWriters)

  /** THE module's binary write — [[DatumReaders.read]]'s mirror: encode an `Any`-shaped `datum`
    * under `schema` to its binary wire form. Delegates to the per-thread [[DatumWriters]] plumbing
    * (issue #119); the returned array is always freshly copied.
    */
  private[avro] def writeDatum(datum: Any, schema: Schema): Array[Byte] =
    writeCache.get().write(AvroCodec.AvroNull.toDatum(datum), schema)

  /** Read a `ByteBuffer`'s remaining bytes without disturbing its position — how a `bytes` field
    * arrives in the generic runtime model. Shared by the bridges' structural walks (`AvroJson` /
    * `AvroJsoniter`).
    */
  private[avro] def byteBufferBytes(bb: java.nio.ByteBuffer): Array[Byte] =
    val dup = bb.duplicate()
    val bytes = new Array[Byte](dup.remaining())
    dup.get(bytes)
    bytes

  /** Decode the value slice addressed by `span` through `codec` — [[leaves]] under the span's
    * resolved schema, then the codec's Any→A side. Shared by [[AvroPrism]]'s `to` and
    * [[AvroTraversal]]'s per-element reads.
    */
  def decodeSlice[A](
      bytes: Array[Byte],
      span: BinarySpan,
      codec: AvroCodec[A],
  ): Either[Throwable, A] =
    try codec.decodeEither(leaves.readSpan(bytes, span))
    catch case NonFatal(t) => Left(t)

  /** Decode the focused `span` of `bytes` — the read step shared by the byte prism and traversal,
    * [[encodeAt]]'s mirror. A Fields span addresses the PARENT record, so its selected fields are
    * projected by resolved name first ([[decodeFieldsProjection]] — a whole-parent decode through
    * the NT codec misreads or fails whenever the NT's names or arity diverge); a Leaf focus decodes
    * the slice ([[decodeSlice]]).
    */
  def decodeAt[A](bytes: Array[Byte], span: BinarySpan, focus: AvroFocus[A]): Either[Throwable, A] =
    focus match
      case f: AvroFocus.Fields[A] => decodeFieldsProjection(bytes, span, f)
      case _: AvroFocus.Leaf[A]   => decodeSlice(bytes, span, focus.codec)

  /** Encode `a` for the focused `span` of `bytes` — the write step shared by the byte prism and
    * traversal. A Fields span addresses the PARENT record, so its NT fields are overlaid by name
    * onto the decoded parent slice ([[encodeFieldsOverlay]] — a positional write under the parent
    * schema would swap or drop values); a Leaf focus encodes under the span schema
    * ([[encodeValue]]).
    */
  def encodeAt[A](
      bytes: Array[Byte],
      span: BinarySpan,
      focus: AvroFocus[A],
      a: A
  ): Written[Array[Byte]] =
    focus match
      case f: AvroFocus.Fields[A] => encodeFieldsOverlay(bytes, span, f, a)
      case _: AvroFocus.Leaf[A]   => encodeValue(a, span, focus)

  /** Encode `a` under the span's resolved schema — the codec's A→Any side, then [[writeDatum]].
    * Mirror of [[decodeSlice]]; shared by the prism and traversal write paths for LEAF focuses (the
    * codec's runtime shape matches the span schema exactly). A refusal of the codec's, or of
    * apache-avro's writer, is [[AvroFailure.EncodeRefused]].
    */
  def encodeValue[A](a: A, span: BinarySpan, focus: AvroFocus[A]): Written[Array[Byte]] =
    Conditional.rebuildWith(focus.encode(a))(writeAt(_, span, focus.terminalStep))

  /** [[writeDatum]] under the span's schema — the boundary with apache-avro's throwing writer: a
    * datum it refuses is [[AvroFailure.EncodeRefused]] at `step`.
    */
  private def writeAt(datum: Any, span: BinarySpan, step: PathStep): Written[Array[Byte]] =
    try writeDatum(datum, span.valueSchema)
    catch case NonFatal(t) => Conditional.reject(AvroFailure.EncodeRefused(step, t))

  /** Decode step for FIELDS focuses — the read mirror of [[encodeFieldsOverlay]]. A `.fields(...)`
    * span addresses the PARENT record, and the parent datum must NOT be handed to the NT codec
    * whole: the NT's schema names need not match the parent's (issue #35) and its arity is a
    * subset, so a direct decode misreads or fails. Instead: decode the parent slice, project the
    * selected fields BY RESOLVED NAME into the NT sub-record (the same atomic [[AvroFocus.Fields]]
    * `readFields` the record face uses), and decode that.
    */
  def decodeFieldsProjection[A](
      bytes: Array[Byte],
      span: BinarySpan,
      fields: AvroFocus.Fields[A],
  ): Either[Throwable, A] =
    try fields.decodeProjected(records.readSpan(bytes, span))
    catch case NonFatal(t) => Left(t)

  /** Encode step for FIELDS focuses — a `.fields(...)` span addresses the PARENT record, and the
    * NamedTuple's runtime record (selected fields, selector order) must NOT be written under the
    * parent schema: avro's `GenericDatumWriter` fetches datum fields by POSITION, so a partial
    * cover blows past the NT arity and a reordered same-typed full cover silently swaps values.
    * Instead: decode the parent slice, overlay the NT fields BY NAME (the same
    * [[AvroFocus.Fields.writeFields]] overlay the record face uses), and re-encode the parent. A
    * parent slice that does not parse is [[AvroFailure.BinaryParseFailed]]; a refused encode
    * [[AvroFailure.EncodeRefused]].
    */
  def encodeFieldsOverlay[A](
      bytes: Array[Byte],
      span: BinarySpan,
      fields: AvroFocus.Fields[A],
      a: A,
  ): Written[Array[Byte]] =
    val parent: Written[IndexedRecord] =
      try records.readSpan(bytes, span)
      catch case NonFatal(t) => Conditional.reject(AvroFailure.BinaryParseFailed(t))
    Conditional.rebuildWith(parent) { p =>
      Conditional.rebuildWith(fields.writeFields(p, a))(writeAt(_, span, fields.terminalStep))
    }

  /** Zigzag-varint encoding of `n` (Avro `int` wire form) — used by graft to synthesise a union
    * branch index. Delegates to apache-avro's [[BinaryData.encodeInt]].
    */
  def zigZagInt(n: Int): Array[Byte] =
    val buf = new Array[Byte](5)
    val len = BinaryData.encodeInt(n, buf, 0)
    if len == 5 then buf else Arrays.copyOf(buf, len)

  /** Assemble prefix + (synthesised branch index, when `span` addresses a union branch) + fragment
    * + suffix — the splice step shared by [[AvroPrism.graftBytes]] and the byte optics' `from`.
    */
  def splice(bytes: Array[Byte], span: BinarySpan, fragment: Array[Byte]): Array[Byte] =
    spliceAll(bytes, Vector((span, fragment)))

  /** One-pass multi-span [[splice]]: `replacements` must be sorted by `fieldStart` and
    * non-overlapping (guaranteed by construction for [[locateElements]] output). Each span's branch
    * index is re-synthesised exactly as in the single-span case.
    */
  def spliceAll(
      bytes: Array[Byte],
      replacements: Vector[(BinarySpan, Array[Byte])],
  ): Array[Byte] =
    var total = bytes.length
    replacements.foreach { (span, enc) =>
      val idxLen = span.branchOrdinal.fold(0)(o => zigZagInt(o).length)
      total += idxLen + enc.length - (span.end - span.fieldStart)
    }
    val out = new Array[Byte](total)
    var src = 0
    var dst = 0
    replacements.foreach { (span, enc) =>
      val pre = span.fieldStart - src
      System.arraycopy(bytes, src, out, dst, pre)
      dst += pre
      span.branchOrdinal.foreach { o =>
        val idx = zigZagInt(o)
        System.arraycopy(idx, 0, out, dst, idx.length)
        dst += idx.length
      }
      System.arraycopy(enc, 0, out, dst, enc.length)
      dst += enc.length
      src = span.end
    }
    System.arraycopy(bytes, src, out, dst, bytes.length - src)
    out

  /** The walk body — may throw (EOF on truncated input, avro decode complaints); [[locate]] wraps
    * every NonFatal throw into [[AvroFailure.BinaryParseFailed]].
    */
  private def locateUncaught(
      bytes: Array[Byte],
      rootSchema: Schema,
      path: Array[PathStep],
      strictTerminalUnion: Boolean,
      startPos: Int,
  ): Either[AvroFailure, BinarySpan] =
    val in = new CountingInputStream(bytes, startPos)
    val d = DecoderFactory.get().directBinaryDecoder(in, null)
    // `unionSpan` is populated iff the terminal step is a UnionBranch (index bytes already read).
    val (failure, schema, unionSpan) =
      locateLoop(path, d, in, strictTerminalUnion, 0, rootSchema, null)
    if failure != null then Left(failure)
    else
      unionSpan match
        case span: BinarySpan =>
          // Terminal union: index bytes consumed; skip the runtime branch value to find the end.
          skipValue(schema, d)
          Right(span.copy(end = in.position))
        case null =>
          // Terminal field (or empty path = whole record): span opens here.
          val start = in.position
          skipValue(schema, d)
          Right(BinarySpan(start, start, in.position, schema, None))

  /** The path-walk step machine behind [[locateUncaught]] — advances `schema`/`unionSpan` step by
    * step, skipping non-target siblings via the decoder, until the path is exhausted or a step
    * fails. Returns `(failure, terminalSchema, unionSpan)`; a non-null first component is the
    * structured failure.
    */
  @tailrec private def locateLoop(
      path: Array[PathStep],
      d: Decoder,
      in: CountingInputStream,
      strictTerminalUnion: Boolean,
      i: Int,
      schema: Schema,
      unionSpan: BinarySpan | Null,
  ): (AvroFailure | Null, Schema, BinarySpan | Null) =
    if i >= path.length then (null, schema, unionSpan)
    else
      path(i) match
        case step @ PathStep.Field(name) =>
          if schema.getType != Schema.Type.RECORD then
            (AvroFailure.NotARecord(step), schema, unionSpan)
          else
            val field = schema.getField(name)
            if field == null then (AvroFailure.PathMissing(step), schema, unionSpan)
            else
              skipFieldsBefore(schema.getFields, d, 0, field.pos)
              locateLoop(path, d, in, strictTerminalUnion, i + 1, field.schema, unionSpan)

        case step @ PathStep.UnionBranch(branchName) =>
          if schema.getType != Schema.Type.UNION then
            (AvroFailure.UnionResolutionFailed(declaredBranches(schema), step), schema, unionSpan)
          else
            val requested = branchOrdinalOf(schema, branchName)
            if requested < 0 then
              (
                AvroFailure.UnionResolutionFailed(declaredBranches(schema), step),
                schema,
                unionSpan,
              )
            else
              val isTerminal = i == path.length - 1
              val indexStart = in.position
              val runtime = d.readIndex()
              val runtimeSchema = schema.getTypes.get(runtime)
              if runtime != requested && (strictTerminalUnion || !isTerminal) then
                (
                  AvroFailure.UnionResolutionFailed(declaredBranches(schema), step),
                  schema,
                  unionSpan,
                )
              else if isTerminal then
                val span = BinarySpan(
                  fieldStart = indexStart,
                  valueStart = in.position,
                  end = 0, // patched below once the branch value is skipped
                  valueSchema = schema.getTypes.get(requested),
                  branchOrdinal = Some(requested),
                )
                locateLoop(path, d, in, strictTerminalUnion, i + 1, runtimeSchema, span)
              else locateLoop(path, d, in, strictTerminalUnion, i + 1, runtimeSchema, unionSpan)

        case step @ PathStep.Index(_) =>
          (AvroFailure.UnsupportedSpanStep(step), schema, unionSpan)

  /** Skip one encoded value of `schema` — the hand-rolled switch over `Schema.Type`. Records
    * recurse field-by-field, arrays / maps consume block framing (negative block counts carry a
    * byte size that avro's `skipArray` / `skipMap` fast-forward directly), unions read the branch
    * index then skip the branch.
    */
  private def skipValue(schema: Schema, d: Decoder): Unit =
    schema.getType match
      case Schema.Type.NULL    => d.readNull()
      case Schema.Type.BOOLEAN => d.readBoolean(): Unit
      case Schema.Type.INT     => d.readInt(): Unit
      case Schema.Type.LONG    => d.readLong(): Unit
      case Schema.Type.FLOAT   => d.readFloat(): Unit
      case Schema.Type.DOUBLE  => d.readDouble(): Unit
      case Schema.Type.STRING  => d.skipString()
      case Schema.Type.BYTES   => d.skipBytes()
      case Schema.Type.FIXED   => d.skipFixed(schema.getFixedSize)
      case Schema.Type.ENUM    => d.readEnum(): Unit
      case Schema.Type.UNION   => skipValue(schema.getTypes.get(d.readIndex()), d)
      case Schema.Type.RECORD  =>
        val fields = schema.getFields
        skipFieldsBefore(fields, d, 0, fields.size)
      case Schema.Type.ARRAY => skipArrayBlocks(schema.getElementType, d, d.skipArray())
      case Schema.Type.MAP   => skipMapBlocks(schema.getValueType, d, d.skipMap())

  /** Skip the encodings of `fields` in the index range `[j, upTo)` — the leading siblings before a
    * `Field` step's target position (and, with `upTo = size`, a whole record).
    */
  @tailrec private def skipFieldsBefore(
      fields: JList[Schema.Field],
      d: Decoder,
      j: Int,
      upTo: Int,
  ): Unit =
    if j < upTo then
      skipValue(fields.get(j).schema, d)
      skipFieldsBefore(fields, d, j + 1, upTo)

  /** Skip `remaining` array elements of `elem`. */
  @tailrec private def skipArrayItems(elem: Schema, d: Decoder, remaining: Long): Unit =
    if remaining > 0L then
      skipValue(elem, d)
      skipArrayItems(elem, d, remaining - 1L)

  /** Skip a whole `d.skipArray()`-framed array of `elem`, block by block (avro's `skipArray` folds
    * negative byte-sized framing into a plain positive element count).
    */
  @tailrec private def skipArrayBlocks(elem: Schema, d: Decoder, count: Long): Unit =
    if count > 0L then
      skipArrayItems(elem, d, count)
      skipArrayBlocks(elem, d, d.skipArray())

  /** Skip `remaining` map entries (string key + `value` value). */
  @tailrec private def skipMapItems(value: Schema, d: Decoder, remaining: Long): Unit =
    if remaining > 0L then
      d.skipString()
      skipValue(value, d)
      skipMapItems(value, d, remaining - 1L)

  /** Skip a whole `d.skipMap()`-framed map of `value`, block by block. */
  @tailrec private def skipMapBlocks(value: Schema, d: Decoder, count: Long): Unit =
    if count > 0L then
      skipMapItems(value, d, count)
      skipMapBlocks(value, d, d.skipMap())

  /** Ordinal of the union alternative whose full name is `branchName`, or -1. Matches the naming
    * convention of [[PathStep.UnionBranch]] (schema full names — `"long"` for primitives,
    * `"my.ns.Record"` for records).
    */
  private def branchOrdinalOf(union: Schema, branchName: String): Int =
    val types = union.getTypes
    val n = types.size
    @tailrec def loop(i: Int): Int =
      if i >= n then -1
      else if types.get(i).getFullName == branchName then i
      else loop(i + 1)
    loop(0)

  /** Declared alternative names of a union schema (empty for non-unions) — the diagnostic payload
    * of [[AvroFailure.UnionResolutionFailed]].
    */
  private def declaredBranches(schema: Schema): List[String] =
    if schema.getType != Schema.Type.UNION then Nil
    else
      val types = schema.getTypes
      List.tabulate(types.size)(i => types.get(i).getFullName)

  /** Position-counting [[InputStream]] over an `Array[Byte]` — the substrate that makes the direct
    * (non-buffering) binary decoder's consumption observable as byte offsets. All three read shapes
    * plus `skip` keep [[position]] exact.
    */
  final private class CountingInputStream(bytes: Array[Byte], startPos: Int = 0)
      extends InputStream:

    private var pos: Int = startPos

    def position: Int = pos

    override def read(): Int =
      if pos >= bytes.length then -1
      else
        val b = bytes(pos) & 0xff
        pos += 1
        b

    override def read(b: Array[Byte], off: Int, len: Int): Int =
      if pos >= bytes.length then -1
      else
        val n = math.min(len, bytes.length - pos)
        System.arraycopy(bytes, pos, b, off, n)
        pos += n
        n

    override def skip(n: Long): Long =
      val k = math.min(n, (bytes.length - pos).toLong).max(0L)
      pos += k.toInt
      k

    override def available(): Int = bytes.length - pos

  end CountingInputStream

end AvroBinaryCursor
