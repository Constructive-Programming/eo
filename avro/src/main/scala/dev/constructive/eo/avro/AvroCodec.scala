package dev.constructive.eo.avro

import scala.util.control.NonFatal

import cats.data.{Chain, Ior}
import dev.constructive.eo.data.Conditional
import dev.constructive.eo.optics.{MendTearPrism, Prism}
import hearth.kindlings.avroderivation.{AvroConfig, AvroDecoder, AvroEncoder, AvroSchemaFor}
import org.apache.avro.Schema
import org.apache.avro.generic.{GenericDatumReader, GenericRecord, IndexedRecord}
import org.apache.avro.io.DecoderFactory

/** A unified read/write/schema codec for Avro values, combining the kindlings-avro-derivation
  * triplet `(AvroEncoder[A], AvroDecoder[A], AvroSchemaFor[A])` into a single typeclass that user
  * code summons once per type.
  *
  * Why an extra wrapper at all? kindlings ships three independent typeclasses so users can encode-
  * only or decode-only — but eo-avro's optics always need both sides to be honest (a Prism's `get`
  * decodes, its `reverseGet` / `place` encodes). Forcing every call site to thread two `using`
  * parameters is noisy. `AvroCodec[A]` is the project-internal shorthand.
  *
  * Why not vulcan? Vulcan 1.13.x pins apache-avro 1.11.5; kindlings-avro-derivation 0.3.2 pins
  * 1.12.2. eo-avro chose kindlings + avro 1.12 because it lines up with the rest of the ecosystem
  * moving forward, and the typeclass surface is simpler (no `Either[AvroError, A]` threading on
  * every call — kindlings' decoders throw on failure, which the prism layer wraps into
  * [[AvroFailure]]).
  *
  * '''Per the eo-avro plan (OQ-avro-1):''' the codec library at v0.1.0 is
  * `com.kubuszok:kindlings-avro-derivation` — a choice of derivation BACKEND, not of typeclass
  * surface. A codebase whose codecs are vulcan bridges them into this typeclass instead (issue
  * #73): `import dev.constructive.eo.avro.vulcan.given` makes every in-scope `vulcan.Codec[A]`
  * serve as an `AvroCodec[A]`, or name it explicitly via
  * [[dev.constructive.eo.avro.vulcan.AvroVulcan.codec]] — see the
  * [[dev.constructive.eo.avro.vulcan.AvroVulcan]] scaladoc for the error mapping.
  */
trait AvroCodec[A]:

  /** The Avro schema describing this codec's wire shape. Pulled off the encoder (or decoder — they
    * agree by construction) so callers don't have to summon `AvroSchemaFor[A]` separately.
    */
  def schema: Schema

  /** Encode an `A` to an Avro-shaped runtime value (an `org.apache.avro.generic.IndexedRecord`, a
    * primitive box, an `org.apache.avro.util.Utf8`, or an `org.apache.avro.generic.GenericArray` —
    * varies by `A`), or refuse: a [[dev.constructive.eo.data.Rejection]] carrying why (kindlings'
    * encoder throwing on a value its schema cannot carry, a vulcan codec's `AvroError`). Success is
    * the value itself, unwrapped, so a codec that cannot refuse just returns it.
    *
    * '''SPI contract.''' Report a refusal as a rejection, never by throwing: the optics turn it
    * into [[AvroFailure.EncodeRefused]] and refuse the write. A `Rejection` is never a legitimate
    * encoded value. Avro's null value (how `None` encodes) is [[AvroCodec.AvroNull]], never `null`:
    * a `Conditional` holds no `null`. eo-avro's own codecs return it, and the optics read a `null`
    * from any other codec as `AvroNull` too.
    */
  def encode(a: A): Conditional[Throwable, Any]

  /** Decode an Avro-shaped runtime value to an `A`, or surface the kindlings decoder's exception
    * via [[Left]]. The decoder itself throws on bad input; this method wraps the throw to match the
    * project's structured-failure conventions.
    *
    * '''SPI contract.''' Avro's null value may arrive as [[AvroCodec.AvroNull]] (from eo-avro) or
    * as `null` (from apache-avro or vulcan, e.g. through `asVulcan`): accept both.
    */
  def decodeEither(any: Any): Either[Throwable, A]

end AvroCodec

object AvroCodec:

  /** Default project-wide kindlings config: identity field-name transform, no namespace override,
    * no decimal config. Users can shadow this with their own `given AvroConfig` if they need a
    * snake-cased schema or a forced namespace.
    */
  given default: AvroConfig = AvroConfig()

  /** Avro's null value as eo-avro hands it out: an encoded `None`, a `null`-typed field.
    * apache-avro's runtime model uses JVM `null` there, but a
    * [[dev.constructive.eo.data.Conditional]] prohibits `null`, so [[AvroCodec.encode]] returns
    * `AvroNull` instead. eo-avro turns it back into `null` wherever a value leaves it: the binary
    * writer, a record it splices the value into, and the JSON renderers. Code that hands an
    * encode's value to apache-avro itself (a `GenericRecordBuilder`, a `GenericDatumWriter`)
    * converts it with [[AvroNull.toDatum]].
    */
  object AvroNull:
    override def toString: String = "AvroNull"

    /** `v` as apache-avro's runtime model takes it: `AvroNull` is `null`, anything else itself. */
    def toDatum(v: Any): Any = if v == AvroNull then null else v

  /** A codec's encode, or a parsed Avro value, with a `null` success as [[AvroNull]]. */
  private[avro] def nonNull[E](c: Conditional[E, Any]): Conditional[E, Any] =
    if (c: Any) == null then AvroNull else c

  /** Combine kindlings' derived `AvroEncoder[A]` / `AvroDecoder[A]` / `AvroSchemaFor[A]` into a
    * single [[AvroCodec]]. Each kindlings typeclass is summoned independently, so this works
    * whether the user has hand-written one of the sides or used kindlings' macro derivation for
    * both.
    */
  given derived[A](using
      enc: AvroEncoder[A],
      dec: AvroDecoder[A],
      sf: AvroSchemaFor[A],
  ): AvroCodec[A] =
    new AvroCodec[A]:
      val schema: Schema = sf.schema
      // The boundary with kindlings' throwing encoder: its one catch.
      def encode(a: A): Conditional[Throwable, Any] =
        try nonNull(enc.encode(a))
        catch case NonFatal(t) => Conditional.reject(t)
      def decodeEither(any: Any): Either[Throwable, A] =
        try Right(dec.decode(AvroNull.toDatum(any)))
        catch case NonFatal(t) => Left(t)

  // ---- Serialization boundary (apache-avro binary / JSON) ------------
  //
  // The `Any` ↔ bytes/JSON wire boundary. Kindlings owns the native↔`Any` side (`encode` /
  // `decodeEither` above); apache-avro owns wire-format serialization, and the binary engine is
  // [[AvroBinaryCursor.readDatum]] / [[AvroBinaryCursor.writeDatum]] — the helpers below are its
  // failure-wrapped public adapters. Record-level (`*Record`) works under an explicit schema;
  // value-level (`*Value`) threads a codec's own schema plus its `Any` conversion.

  /** Binary-decode `bytes` under `schema` to a generic record — no typed codec involved. Catches
    * apache-avro's binary-decoder throws (`IOException` / `EOFException` / `AvroRuntimeException`)
    * into [[AvroFailure.BinaryParseFailed]].
    */
  def decodeRecord(bytes: Array[Byte], schema: Schema): Either[AvroFailure, IndexedRecord] =
    try
      Right(
        AvroBinaryCursor
          .records
          .read(
            bytes,
            0,
            bytes.length,
            schema,
            schema,
            threadLocalStorage = true
          )
      )
    catch case NonFatal(t) => Left(AvroFailure.BinaryParseFailed(t))

  /** [[decodeRecord]] under `codec`'s schema, then the codec's `Any ⇒ A` side —
    * [[AvroFailure.DecodeFailed]] when the parsed record doesn't line up with `A`.
    */
  def decodeValue[A](bytes: Array[Byte])(using codec: AvroCodec[A]): Either[AvroFailure, A] =
    decodeRecord(bytes, codec.schema).flatMap { record =>
      codec.decodeEither(record).left.map(t => AvroFailure.DecodeFailed(PathStep.Field(""), t))
    }

  /** Binary-decode `bytes` (encoded under `readSchema`) and RESOLVE them into `writeSchema` via
    * apache-avro's schema resolution (reorder / default / promotion / aliases) — the drift
    * counterpart of [[decodeRecord]] (which assumes one schema). Named from the reader's point of
    * view: `readSchema` is the schema the bytes are read in, `writeSchema` the shape they resolve
    * into (what you'd write). In apache-avro's own vocabulary these are the *writer* schema and the
    * *reader* schema respectively — hence `GenericDatumReader(readSchema, writeSchema)` below.
    * Incompatible schemas → [[AvroFailure.ResolveFailed]]. `threadLocalStorage = false` opts out of
    * the thread-local decoder-state cache (see [[AvroBinaryCursor.records]]); ConfluentWire's
    * translating surface threads its constructor-captured flag through here.
    */
  def decodeResolvedRecord(
      bytes: Array[Byte],
      readSchema: Schema,
      writeSchema: Schema,
      threadLocalStorage: Boolean = true,
  ): Either[AvroFailure, IndexedRecord] =
    try
      // apache-avro arg order is (writerSchema, readerSchema) = (readSchema, writeSchema) here.
      Right(
        AvroBinaryCursor
          .records
          .read(
            bytes,
            0,
            bytes.length,
            readSchema,
            writeSchema,
            threadLocalStorage
          )
      )
    catch case NonFatal(t) => Left(AvroFailure.ResolveFailed(t))

  /** [[decodeResolvedRecord]] resolving `readSchema` → `codec`'s schema (the write schema), then
    * the codec's `Any ⇒ A` side — the drift counterpart of [[decodeValue]].
    */
  def decodeResolvedValue[A](
      bytes: Array[Byte],
      readSchema: Schema,
      threadLocalStorage: Boolean = true,
  )(using codec: AvroCodec[A]): Either[AvroFailure, A] =
    decodeResolvedRecord(bytes, readSchema, codec.schema, threadLocalStorage).flatMap { record =>
      codec.decodeEither(record).left.map(t => AvroFailure.DecodeFailed(PathStep.Field(""), t))
    }

  /** Binary-encode an already-`Any`-shaped `datum` under `schema` — the write-side counterpart of
    * [[decodeRecord]]. `GenericDatumWriter` throws `AvroTypeException` / `NullPointerException` /
    * `ClassCastException` when the datum doesn't line up with the schema; caught into
    * [[AvroFailure.EncodeFailed]].
    */
  def encodeRecord(datum: Any, schema: Schema): Either[AvroFailure, Array[Byte]] =
    try Right(AvroBinaryCursor.writeDatum(datum, schema))
    catch case NonFatal(t) => Left(AvroFailure.EncodeFailed(t))

  /** The codec's `A ⇒ Any` side, then [[encodeRecord]] under `codec`'s schema. A refusal of the
    * codec's own is [[AvroFailure.EncodeFailed]] too (its first cause).
    */
  def encodeValue[A](value: A)(using codec: AvroCodec[A]): Either[AvroFailure, Array[Byte]] =
    nonNull(codec.encode(value))
      .fold(es => Left(AvroFailure.EncodeFailed(es.head)), encodeRecord(_, codec.schema))

  /** The codec's encode for a standalone value (no path to name): a refusal is
    * [[AvroFailure.EncodeFailed]], one per cause.
    */
  private[avro] def encodeOrReject[A](value: A)(using codec: AvroCodec[A]): Written[Any] =
    nonNull(codec.encode(value))
      .fold(es => Conditional.rejectAll(es.map(AvroFailure.EncodeFailed(_))), identity)

  /** The typed codec diagonal shared by the JSON bridges: tear `S` (parsed by `parse`) into a typed
    * `A`, surrendering the rendered value on a decode miss; mend `A` through the codec's encode
    * into the rendered value, or the encode's refusal.
    */
  private[avro] def diagonal[S, J, A](parse: S => Any, render: Any => J)(using
      codec: AvroCodec[A]
  ): MendTearPrism[S, Written[J], A, A] =
    Prism.pPrism[S, Written[J], A, A](
      s =>
        val value = parse(s)
        codec.decodeEither(value) match
          case Right(a) => Right(a)
          case Left(_)  => Left(render(value))
      ,
      a => encodeOrReject(a).map(v => render(AvroNull.toDatum(v))),
    )

  /** Resolve an `IndexedRecord | Array[Byte] | String` input to a parsed `IndexedRecord`, threading
    * parse failures through the Ior channel. Used by every dual-/triple-input-accepting overload on
    * [[AvroPrism]] / [[AvroTraversal]] so the parse step is uniform.
    *
    * Arms: `IndexedRecord` passes through (`Ior.Right`, no parse); `Array[Byte]` runs
    * [[decodeRecord]] (→ `BinaryParseFailed`); `String` runs the Avro-JSON wire format decoder (→
    * `JsonParseFailed`). The `String` arm matches the exact runtime type —
    * `org.apache.avro.util.Utf8` also implements `CharSequence` and would otherwise be miscaptured
    * as JSON.
    *
    * @param schema
    *   the reader schema used to decode binary / JSON input. Ignored for record input.
    */
  private[avro] def parseInputIor(
      input: IndexedRecord | Array[Byte] | String,
      schema: Schema,
  ): Ior[Chain[AvroFailure], IndexedRecord] =
    input match
      case r: IndexedRecord => Ior.Right(r)
      case bs: Array[Byte]  =>
        decodeRecord(bs, schema).fold(f => Ior.Left(Chain.one(f)), Ior.Right(_))
      case s: String =>
        decodeJsonString(s, schema) match
          case Right(r) => Ior.Right(r)
          case Left(t)  => Ior.Left(Chain.one(AvroFailure.JsonParseFailed(t)))

  /** [[parseInputIor]] for a write: the parsed record, or the parse failure as a rejection. A
    * record input is returned as is (no allocation).
    */
  private[avro] def parseInput(
      input: IndexedRecord | Array[Byte] | String,
      schema: Schema,
  ): Conditional[AvroFailure, IndexedRecord] =
    input match
      case r: IndexedRecord => r
      case bs: Array[Byte]  => decodeRecord(bs, schema).fold(Conditional.reject(_), identity)
      case s: String        =>
        decodeJsonString(s, schema).fold(
          t => Conditional.reject(AvroFailure.JsonParseFailed(t)),
          identity
        )

  /** Avro-JSON wire-format decode (Jackson-backed under the hood). Kept private — the public parse
    * surface is [[parseInputIor]]; there's no bare JSON-record caller yet.
    */
  private def decodeJsonString(s: String, schema: Schema): Either[Throwable, IndexedRecord] =
    try
      val reader = new GenericDatumReader[GenericRecord](schema)
      val decoder = DecoderFactory.get().jsonDecoder(schema, s)
      Right(reader.read(null, decoder))
    catch case NonFatal(t) => Left(t)

end AvroCodec
