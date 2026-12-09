package dev.constructive.eo.avro.jsoniter

import scala.annotation.tailrec
import scala.jdk.CollectionConverters.*
import scala.util.control.NonFatal

import com.github.plokhotnyuk.jsoniter_scala.core.{
  readFromArrayReentrant,
  writeToArray,
  JsonReader,
  JsonValueCodec,
  JsonWriter
}
import dev.constructive.eo.avro.{
  AbsentField,
  AvroBinaryCursor,
  AvroCodec,
  AvroFailure,
  AvroPrism,
  AvroTraversal
}
import dev.constructive.eo.data.{Affine, Conditional, MultiFocus, PSVec}
import dev.constructive.eo.jsoniter.{JsoniterFailure, JsoniterPrism}
import dev.constructive.eo.optics.{Getter, MendTearPrism, Optic, Prism}
import java.nio.ByteBuffer
import org.apache.avro.Schema
import org.apache.avro.generic.{GenericData, GenericEnumSymbol, GenericFixed, IndexedRecord}

/** Structural Avro ↔ JSON-'''bytes''' bridge: move between Avro generic runtime values / payload
  * bytes and UTF-8 JSON byte arrays through jsoniter-scala's streaming `JsonWriter` / `JsonReader`,
  * '''without''' a typed case class — and without a JSON AST — in the middle. The AST-free sibling
  * of `dev.constructive.eo.avro.circe.AvroJson`: same walks, same conventions both ways, but the
  * JSON side is `Array[Byte]` instead of `io.circe.Json`, so circe never touches the classpath.
  * Lives inside `eo-avro` with jsoniter-scala-core as an `Optional` dependency (the rendering runs
  * through its `JsonWriter`) — add `com.github.plokhotnyuk.jsoniter-scala:jsoniter-scala-core` to
  * use this package.
  *
  * The bidirectional entry point is [[record]], a lawful `Prism[JsoniterBytes, IndexedRecord]` per
  * schema — `getOption` the strict schema-directed parse, `reverseGet` the total structural walk
  * [[avroToJson]] — plus [[recordWithDefaults]] (the same prism with the schema's own defaults
  * applied to '''absent''' fields) and [[withDefaults]] (the total `JsoniterBytes => JsoniterBytes`
  * form of that fill, for callers who normalise a body and stay on the lawful [[record]]).
  *
  * ==Rendering conventions (record → JSON bytes)==
  *
  * [[avroToJson]] mirrors `AvroJson.avroToJson` case for case, so the two bridges render
  * parse-equivalent documents for the same record:
  *   - `IndexedRecord` → object (field name from `getSchema.getFields`, recurse on value, schema
  *     declaration order);
  *   - `java.util.Map` → object (stringify keys, recurse on values, entry iteration order);
  *   - `java.util.List` → array (recurse);
  *   - `CharSequence` (incl. `org.apache.avro.util.Utf8`) → JSON string;
  *   - `Integer` / `Long` → JSON number; `Float` / `Double` → JSON number via jsoniter's
  *     shortest-round-trip rendering, non-finite values → `null` (matching circe's
  *     `fromFloatOrNull` / `fromDoubleOrNull`);
  *   - `Boolean` → JSON boolean; a resolved `null` union branch → `null`;
  *   - `GenericEnumSymbol` → JSON string;
  *   - `ByteBuffer` / `GenericFixed` → array of signed byte ints (circe's `Encoder[Array[Byte]]`
  *     convention, same as `AvroJson`);
  *   - any other runtime type → JSON string of `value.toString` — a lenient last resort (the walk
  *     is total), not a convention to rely on.
  *
  * Unions are resolved at the value level (the runtime value IS the branch), so dispatch on the
  * runtime type needs no union special-casing.
  *
  * ==Codec diagonals==
  *
  * The typed prism family mirrors `AvroJson`'s, with [[JsoniterBytes]] in the `Json` slot: the
  * fundamental diagonal [[valuePrism]] tears a generic runtime value into a typed `A` and mends any
  * generic value out as JSON bytes; [[bytesPrism]] and [[recordPrism]] pre-compose its input slots
  * via `tearFrom` / `mendFrom`. The [[AvroBytes]] / [[JsoniterBytes]] aliases (see the package
  * object) keep the two `Array[Byte]` roles apart in the signatures.
  *
  * ==Drilled cursors (`.json` and `.avro` faces)==
  *
  * The full `AvroPrism` cursor sugar — `.field(_.x)` / `.fields(...)` / `.at(i)` / `.union[B]` /
  * `.each` / Dynamic selection — reaches this bridge through the [[json]] extensions on `AvroPrism`
  * / `AvroTraversal` (drill first, flip last, like `.record`): reads yield the typed focus, writes
  * render the whole modified document as JSON bytes. [[render]] is the focus-as-standalone-JSON
  * terminal for the read side.
  *
  * The reverse cursor is the [[avro]] extension on `JsoniterPrism`: drill a JSON document with the
  * jsoniter sugar and the '''drilled focus itself''' converts — reads structurally parse the
  * focused slice under the focus codec's schema and yield its Avro binary encoding, writes accept
  * Avro binary, render it structurally, and splice the JSON slice back. Both directions are
  * schema-directed walks; no typed value is ever materialised.
  *
  * ==Parsing conventions (JSON bytes → record)==
  *
  * [[record]]'s `getOption` (and the `.avro` face's read) is the '''strict''' schema-directed
  * inverse — a streaming `JsonReader` walk, no AST — mirroring `AvroJson`'s parsing conventions: a
  * record object's key set must equal the schema's field names exactly; `enum` requires a schema
  * symbol; `fixed` the exact byte length; `bytes` / `fixed` the signed-byte-int array rendering; a
  * `union` is matched '''first branch that parses wins''' (the branch slice is captured raw once
  * and re-attempted per branch — a streaming reader cannot backtrack). Two deliberate
  * strictness-only divergences from the AST parse: numeric syntax is token-level (`1.0` misses an
  * `int` schema where circe's `toInt` accepts it), and a duplicate object key misses (circe's
  * `JsonObject` silently de-duplicates before `AvroJson` ever sees it).
  *
  * [[recordWithDefaults]] is the same walk with ONE extra rule for an ABSENT field: a field the
  * schema declares a `default` for takes apache-avro's own resolved default — the Avro semantics
  * `GenericRecordBuilder` implements. A PRESENT field is parsed exactly as strictly as before, an
  * absent field with no declared default is still a miss, and an unknown key is still a miss (it is
  * refused by name inside the key loop, before any default is looked up). Defaults are resolved
  * lazily, per absent field, at parse time. The fill is deliberately NOT folded into [[record]]: a
  * read that supplies a default no longer reproduces its input on re-render, which is the one thing
  * a lawful prism must do. The lenient prism's law boundary is stated on [[recordWithDefaults]];
  * [[withDefaults]] is the total `JsoniterBytes => JsoniterBytes` form of the same fill.
  *
  * ==Non-goals (deliberate)==
  *
  * Same as `AvroJson`: the bridge sees only the '''runtime''' Avro value, never the logical type —
  * an `Instant` stored as timestamp-millis renders as a JSON number, not an ISO-8601 string.
  *
  * @groupname prism Bidirectional prism (JSON bytes ↔ record)
  * @groupprio prism 0
  * @groupname defaults Schema-defaulted reads
  * @groupprio defaults 1
  * @groupname diagonal Codec diagonals (tearFrom / mendFrom of valuePrism)
  * @groupprio diagonal 2
  * @groupname base Structural walk
  * @groupprio base 3
  * @groupname optic Read optic (Avro bytes → JSON bytes)
  * @groupprio optic 4
  */
object AvroJsoniter:

  /** The bidirectional bridge — `AvroJson.record` without the AST: a
    * `Prism[JsoniterBytes, IndexedRecord]` for `schema`. Reading (`getOption` / `to`) is the strict
    * schema-directed streaming parse — see ''Parsing conventions''; it misses (`Left` of the
    * untouched JSON bytes) on anything the schema does not pin. Writing (`reverseGet`) is the total
    * structural walk [[avroToJson]].
    * @group prism
    */
  def record(
      schema: Schema
  ): MendTearPrism[JsoniterBytes, JsoniterBytes, IndexedRecord, IndexedRecord] =
    Prism[Array[Byte], IndexedRecord](
      json => jsonToRecord(json, schema).toRight(json),
      avroToJson,
    )

  /** [[record]] with the schema's own defaults applied to '''absent''' fields — the Avro semantics
    * `GenericRecordBuilder.build()` and JSON decoding with schema resolution implement, and the
    * AST-free twin of `AvroJson.recordWithDefaults`: a field the schema declares a `default` for
    * resolves to that default, and only an absent field with no declared default is a miss.
    *
    * '''Law boundary, stated rather than glossed.''' `getOption ∘ reverseGet` and the miss contract
    * (a miss surrenders the untouched JSON bytes) hold unconditionally. `reverseGet ∘ getOption` —
    * the equation that makes a prism lawful — reproduces its input only for documents that spell
    * out every default-carrying field: a body that omits one is rendered back with the default
    * filled in, because that IS the record the parse produced. `modify(identity)` inherits the same
    * boundary. Run no `PrismTests` on this optic; it is a normalising reader, not a lawful prism,
    * and it exists because operator-facing bodies are written with only the fields that carry a
    * value. [[record]] stays the strict, lawful prism; [[withDefaults]] is the total
    * `JsoniterBytes => JsoniterBytes` form of the same fill.
    *
    * Everything else is unchanged from [[record]]: an unknown key is a miss (refused by name in the
    * key loop, before any default is looked up), a PRESENT field is parsed exactly as strictly, and
    * defaults are resolved lazily per absent field at parse time — a schema whose defaults are
    * never needed never pays for them.
    *
    * @group defaults
    */
  def recordWithDefaults(
      schema: Schema
  ): MendTearPrism[JsoniterBytes, JsoniterBytes, IndexedRecord, IndexedRecord] =
    recordWithDefaults(schema, absentAsNull = false)

  /** [[recordWithDefaults]], optionally also accepting an absent NULLABLE field (a `null` type, or
    * a union with a `null` branch in any position) that declares no default: with
    * `absentAsNull = true` it reads as `null`, the way `Option[A]`-shaped producers routinely omit
    * such a field. AST-free twin of `AvroJson.recordWithDefaults(schema, absentAsNull)`, same rules
    * and law boundary.
    *
    * @group defaults
    */
  def recordWithDefaults(
      schema: Schema,
      absentAsNull: Boolean,
  ): MendTearPrism[JsoniterBytes, JsoniterBytes, IndexedRecord, IndexedRecord] =
    Prism[Array[Byte], IndexedRecord](
      json => jsonToRecordWithDefaults(json, schema, absentAsNull).toRight(json),
      avroToJson,
    )

  /** The total `JsoniterBytes => JsoniterBytes` form of [[recordWithDefaults]]'s fill: the document
    * with every field the schema declares a default for present, rendered through the structural
    * walk. A document the schema does not pin (unknown key, absent field without a default, value
    * the field schema rejects) comes back '''unchanged''' — the fill is additive, so the strict
    * [[record]] refuses exactly what it refused before, and a caller can normalise a body and stay
    * on the lawful prism:
    *
    * {{{
    *   AvroJsoniter.record(schema).getOption(AvroJsoniter.withDefaults(body, schema))
    * }}}
    *
    * Equivalently `recordWithDefaults(schema).getOption(json).map(avroToJson).getOrElse(json)`,
    * without constructing the optic per call. The rendered document is canonical (schema
    * declaration order, defaults in place), which is what makes it a valid input for [[record]].
    *
    * @group defaults
    */
  def withDefaults(json: JsoniterBytes, schema: Schema): JsoniterBytes =
    withDefaults(json, schema, absentAsNull = false)

  /** [[withDefaults]] with `recordWithDefaults(schema, absentAsNull)`'s `absentAsNull` rule: an
    * absent `Option[A]`-shaped field with no declared default is rendered as `null`.
    *
    * @group defaults
    */
  def withDefaults(json: JsoniterBytes, schema: Schema, absentAsNull: Boolean): JsoniterBytes =
    jsonToRecordWithDefaults(json, schema, absentAsNull) match
      case Some(record) => avroToJson(record)
      case None         => json

  /** Strict schema-directed structural parse of a JSON document into a generic record —
    * [[record]]'s `getOption`. `None` on anything the schema does not pin; no typed case class and
    * no AST in the middle.
    * @group prism
    */
  def jsonToRecord(json: JsoniterBytes, schema: Schema): Option[IndexedRecord] =
    parseSlice(json, schema, AbsentField.Refuse) match
      case Some(r: IndexedRecord) => Some(r)
      case _                      => None

  /** [[recordWithDefaults]]'s read: the same parse, with an ABSENT field the schema declares a
    * `default` for taking it. Everything else is refused exactly as [[jsonToRecord]] refuses it.
    * @group defaults
    */
  def jsonToRecordWithDefaults(json: JsoniterBytes, schema: Schema): Option[IndexedRecord] =
    jsonToRecordWithDefaults(json, schema, absentAsNull = false)

  /** [[jsonToRecordWithDefaults]], with `absentAsNull = true` also reading an absent
    * `Option[A]`-shaped field that declares no default as `null`.
    * @group defaults
    */
  def jsonToRecordWithDefaults(
      json: JsoniterBytes,
      schema: Schema,
      absentAsNull: Boolean,
  ): Option[IndexedRecord] =
    val absent = if absentAsNull then AbsentField.DefaultOrNull else AbsentField.Default
    parseSlice(json, schema, absent) match
      case Some(r: IndexedRecord) => Some(r)
      case _                      => None

  /** The fundamental codec diagonal — the prisms below are this one with their '''input''' slots
    * pre-composed via `MendTearPrism.tearFrom` / `mendFrom`. Tears an Avro '''generic runtime
    * value''' into a typed `A` via the codec's decode; a miss surrenders the '''structural
    * JSON-bytes view''' of the value (the [[avroToJson]] walk generalised to any value) instead of
    * the raw input, so a payload that is valid Avro but not a valid `A` still lands somewhere
    * inspectable. The mend renders any generic value back as JSON bytes — the same structural walk.
    * `AvroJson.valuePrism` with [[JsoniterBytes]] in the `Json` slot.
    * @group diagonal
    */
  def valuePrism[A](using codec: AvroCodec[A]): MendTearPrism[Any, JsoniterBytes, A, Any] =
    Prism.pPrism[Any, JsoniterBytes, A, Any](
      value => codec.decodeEither(value).left.map(_ => valueToJson(value)),
      valueToJson,
    )

  /** Typed-both-ways byte diagonal — tear Avro '''payload bytes''' ([[AvroBytes]]) into a typed
    * `A`, mend `A` out as JSON bytes through the codec's encode, so
    * `modify(f: A => A): AvroBytes => Conditional[AvroFailure, JsoniterBytes]` works in one hop. A
    * value the codec refuses to encode is a rejection
    * ([[dev.constructive.eo.avro.AvroFailure.EncodeFailed]]). The counterpart of
    * `AvroJson.bytesPrism`; same parse contract as [[bytesToJson]] (position-based under
    * `codec.schema`, no writer/reader resolution).
    * @group diagonal
    */
  def bytesPrism[A](using
      codec: AvroCodec[A]
  ): MendTearPrism[AvroBytes, Conditional[AvroFailure, JsoniterBytes], A, A] =
    AvroCodec.diagonal(AvroBinaryCursor.leaves.parser(codec.schema), valueToJson)

  /** Record-sourced diagonal — for streams already resolved to generic records (e.g. the output of
    * `ConfluentWire.recordReader`): tear an `IndexedRecord` into a typed `A`, mend an
    * `IndexedRecord` out as JSON bytes.
    * @group diagonal
    */
  def recordPrism[A](using
      AvroCodec[A]
  ): MendTearPrism[IndexedRecord, JsoniterBytes, A, IndexedRecord] =
    valuePrism[A].tearFrom((r: IndexedRecord) => r).mendFrom((r: IndexedRecord) => r)

  /** The whole substance of the bridge: the recursive structural walk of an Avro generic record,
    * rendered to UTF-8 JSON bytes via jsoniter's `JsonWriter`. Allocates no typed case class and no
    * AST; field order is the schema's field declaration order.
    * @group base
    */
  def avroToJson(record: IndexedRecord): JsoniterBytes =
    valueToJson(record)

  /** The read optic: [[avroToJson]] composed onto a bytes → record read
    * [[dev.constructive.eo.optics.Getter]] — a total `Getter[Array[Byte], Array[Byte]]` from Avro
    * payload bytes to JSON document bytes. The AST-free counterpart of `AvroJson.bytesToJson`.
    *
    * The `schema` must be the exact writer schema the bytes were encoded under: the parse is
    * position-based and does no writer/reader resolution, so a mismatched schema silently misreads.
    * For a mixed-schema stream, resolve writer → reader first (e.g.
    * `dev.constructive.eo.avro.ConfluentWire.recordReader`) and walk the resolved record with
    * [[avroToJson]].
    * @group optic
    */
  def bytesToJson(schema: Schema): Getter[AvroBytes, JsoniterBytes] =
    new Getter(AvroBinaryCursor.records.parser(schema)).andThen(new Getter(avroToJson))

  /** Focus-as-JSON terminal: render a typed focus as a '''standalone JSON document''' through the
    * codec's encode + the structural walk. Compose it after any drilled optic to read just the
    * focused field as JSON bytes:
    *
    * {{{
    *   codecPrism[Person].field(_.address).andThen(AvroJsoniter.render[Address])
    *     .getOption(avroBytes)                       // Option[JsoniterBytes] of the address alone
    * }}}
    *
    * A value the codec refuses to encode reads as that refusal
    * ([[dev.constructive.eo.avro.AvroFailure.EncodeFailed]]). For the whole-document face (drilled
    * writes included) use the [[json]] extension instead.
    * @group optic
    */
  def render[A](using AvroCodec[A]): Getter[A, Conditional[AvroFailure, JsoniterBytes]] =
    new Getter(a => AvroCodec.encodeOrReject(a).map(valueToJson))

  /** [[avroToJson]] generalised to any Avro generic runtime value — [[valuePrism]]'s mend, its
    * tear's miss fallback, and the `.avro` face's write-side render.
    */
  private[jsoniter] def valueToJson(value: Any): JsoniterBytes =
    writeToArray[Any](value)(using anyCodec)

  /** Write-only `JsonValueCodec` hosting the walk — the adapter jsoniter's `writeToArray` needs.
    * The decode side is unreachable by construction (nothing in this object reads).
    */
  private val anyCodec: JsonValueCodec[Any] = new JsonValueCodec[Any]:
    def encodeValue(value: Any, out: JsonWriter): Unit = writeValue(value, out)
    def decodeValue(in: JsonReader, default: Any): Any =
      in.decodeError("AvroJsoniter renders only; no JSON → value decode")
    def nullValue: Any = null.asInstanceOf[Any]

  private def writeRecord(record: IndexedRecord, out: JsonWriter): Unit =
    val fields = record.getSchema.getFields
    out.writeObjectStart()
    (0 until fields.size).foreach { i =>
      out.writeKey(fields.get(i).name)
      writeValue(record.get(i), out)
    }
    out.writeObjectEnd()

  /** Dispatch on the Avro runtime type — mirrors `AvroJson.valueToJson`. Order matters: structured
    * / enum / fixed cases precede `CharSequence` (`Utf8` is also a `CharSequence`).
    */
  private def writeValue(value: Any, out: JsonWriter): Unit = value match
    case null                   => out.writeNull()
    case r: IndexedRecord       => writeRecord(r, out)
    case m: java.util.Map[?, ?] =>
      out.writeObjectStart()
      m.forEach { (k, v) =>
        out.writeKey(k.toString)
        writeValue(v, out)
      }
      out.writeObjectEnd()
    case l: java.util.List[?] =>
      out.writeArrayStart()
      l.forEach(v => writeValue(v, out))
      out.writeArrayEnd()
    case e: GenericEnumSymbol[?] => out.writeVal(e.toString)
    case f: GenericFixed         => writeBytesField(f.bytes, out)
    case b: ByteBuffer           => writeBytesField(AvroBinaryCursor.byteBufferBytes(b), out)
    case s: CharSequence         => out.writeVal(s.toString)
    case b: java.lang.Boolean    => out.writeVal(b.booleanValue)
    case i: java.lang.Integer    => out.writeVal(i.intValue)
    case l: java.lang.Long       => out.writeVal(l.longValue)
    case f: java.lang.Float      =>
      // jsoniter's writeVal(Float) throws on non-finite; circe's fromFloatOrNull yields Null
      if f.isNaN || f.isInfinite then out.writeNull() else out.writeVal(f.floatValue)
    case d: java.lang.Double =>
      if d.isNaN || d.isInfinite then out.writeNull() else out.writeVal(d.doubleValue)
    case other => out.writeVal(other.toString)

  /** circe's `Encoder[Array[Byte]]` convention: a JSON array of signed byte values. */
  private def writeBytesField(bytes: Array[Byte], out: JsonWriter): Unit =
    out.writeArrayStart()
    bytes.foreach(b => out.writeVal(b.toInt))
    out.writeArrayEnd()

  // ---- JSON bytes → Avro (the strict streaming parse) ----------------

  /** Parse a JSON slice under `schema` into a generic Avro runtime value — `Some(null)` is a
    * legitimate hit (a `null` schema / union branch), `None` the strict miss. Whole-slice
    * strictness (no trailing input) comes from the read's end-of-input check.
    *
    * MUST be the reentrant read: [[readUnion]] recurses through here mid-parse, and the pooled
    * `readFromArray` would hand the nested parse the OUTER call's thread-local reader, corrupting
    * its position.
    */
  private[jsoniter] def parseSlice(
      json: Array[Byte],
      schema: Schema,
      absent: AbsentField
  ): Option[Any] =
    try Some(readFromArrayReentrant[Any](json)(using new SchemaCodec(schema, absent)))
    catch case NonFatal(_) => None

  /** [[parseSlice]] (absent fields refused) keeping the cause: the parsed value, or the parse's
    * failure as a [[dev.constructive.eo.avro.AvroFailure.JsonParseFailed]] rejection.
    */
  private[jsoniter] def parseSliceOrReject(
      json: Array[Byte],
      schema: Schema
  ): Conditional[AvroFailure, Any] =
    try readFromArrayReentrant[Any](json)(using new SchemaCodec(schema, AbsentField.Refuse))
    catch case NonFatal(t) => Conditional.reject(AvroFailure.JsonParseFailed(t))

  /** Schema-directed `JsonValueCodec` — the adapter that lets `readFromArray` drive the
    * [[readValue]] walk (and, symmetrically, `writeToArray` the [[writeValue]] walk).
    */
  final private class SchemaCodec(schema: Schema, absent: AbsentField) extends JsonValueCodec[Any]:
    def decodeValue(in: JsonReader, default: Any): Any = readValue(in, schema, absent)
    def encodeValue(value: Any, out: JsonWriter): Unit = writeValue(value, out)
    def nullValue: Any = null.asInstanceOf[Any]

  /** Schema-directed streaming inverse of [[writeValue]] — `in.decodeError` (an exception caught by
    * [[parseSlice]]) is the strict miss. `absent` threads the absent-field rule through nested
    * records, array / map elements and union branches — Avro's resolution is recursive, so a nested
    * record that omits a defaulted field of its own is filled too.
    */
  private def readValue(in: JsonReader, schema: Schema, absent: AbsentField): Any =
    schema.getType match
      case Schema.Type.RECORD => readRecord(in, schema, absent)
      case Schema.Type.UNION  => readUnion(in, schema, absent)
      case Schema.Type.ARRAY  => readArray(in, schema.getElementType, absent)
      case Schema.Type.MAP    => readMap(in, schema.getValueType, absent)
      case Schema.Type.ENUM   =>
        // NB a null `default` makes jsoniter treat JSON null as a decode error — the strictness
        // we want (null only ever matches a NULL schema / union branch)
        val s = in.readString(null.asInstanceOf[String])
        if schema.getEnumSymbols.contains(s) then new GenericData.EnumSymbol(schema, s)
        else in.decodeError(s"not a symbol of ${schema.getFullName}")
      case Schema.Type.FIXED =>
        val bytes = readByteArray(in)
        if bytes.length == schema.getFixedSize then new GenericData.Fixed(schema, bytes)
        else in.decodeError(s"fixed ${schema.getFullName} needs ${schema.getFixedSize} bytes")
      case Schema.Type.BYTES   => ByteBuffer.wrap(readByteArray(in))
      case Schema.Type.STRING  => in.readString(null.asInstanceOf[String])
      case Schema.Type.INT     => Int.box(in.readInt())
      case Schema.Type.LONG    => Long.box(in.readLong())
      case Schema.Type.FLOAT   => Float.box(in.readFloat())
      case Schema.Type.DOUBLE  => Double.box(in.readDouble())
      case Schema.Type.BOOLEAN => Boolean.box(in.readBoolean())
      case Schema.Type.NULL    =>
        // readNullOrError refuses a null default, so consume "null" against a sentinel and
        // return the actual null the Avro model wants
        if in.isNextToken('n'.toByte) then
          in.readNullOrError(NullSentinel, "expected JSON null")
          nullAny
        else in.decodeError("expected JSON null")

  private object NullSentinel

  private def nullAny: Any = null.asInstanceOf[Any]

  /** Strict exact-cover record parse with `AbsentField.Refuse`: every key must be a schema field
    * (any order), no duplicate, none missing.
    *
    * Otherwise a missing key is filled (`AbsentField.fill`) instead of refused — but only if the
    * field declares a default (or, under `DefaultOrNull`, is `Option[A]`-shaped), and only for keys
    * that are ABSENT: an unknown key is already refused by name in the loop (before any default is
    * consulted), a duplicate is still a miss, and a present key is parsed exactly as strictly. The
    * fill therefore runs only on the lenient path's shortfall, one `hasDefaultValue` per unseen
    * field, never per field.
    */
  private def readRecord(in: JsonReader, schema: Schema, absent: AbsentField): IndexedRecord =
    if !in.isNextToken('{'.toByte) then in.decodeError("expected JSON object")
    val fields = schema.getFields
    val rec = new GenericData.Record(schema)
    val seen = new Array[Boolean](fields.size)
    @tailrec def loop(count: Int): Int =
      val field = schema.getField(in.readKeyAsString())
      if (field eq null) || seen(field.pos) then
        in.decodeError(s"not exactly the fields of ${schema.getFullName}")
      seen(field.pos) = true
      rec.put(field.pos, readValue(in, field.schema, absent))
      if in.isNextToken(','.toByte) then loop(count + 1) else count + 1
    val count =
      if in.isNextToken('}'.toByte) then 0
      else
        in.rollbackToken()
        val n = loop(0)
        if !in.isCurrentToken('}'.toByte) then in.objectEndOrCommaError()
        n
    if count != fields.size then
      if absent == AbsentField.Refuse then
        in.decodeError(s"expected exactly the ${fields.size} fields of ${schema.getFullName}")
      else
        // one pass: refuse the first unseen field with no fill, fill the rest
        @tailrec def fill(i: Int): Unit =
          if i != fields.size then
            if !seen(i) then
              val field = fields.get(i)
              absent.fill(field) match
                case Some(v) => rec.put(field.pos, v)
                case None    =>
                  in.decodeError(s"no default for field ${field.name()} of ${schema.getFullName}")
            fill(i + 1)
        fill(0)
    rec

  /** First branch that parses wins (mirrors `AvroJson`): the slice is captured raw ONCE, then each
    * branch attempts it on a fresh reader — a streaming reader cannot backtrack across branches.
    */
  private def readUnion(in: JsonReader, schema: Schema, absent: AbsentField): Any =
    val raw = in.readRawValAsBytes()
    schema.getTypes.asScala.iterator.map(parseSlice(raw, _, absent)).collectFirst {
      case Some(v) => v
    } match
      case Some(v) => v
      case None    => in.decodeError("no union branch parses")

  private def readArray(
      in: JsonReader,
      elem: Schema,
      absent: AbsentField
  ): java.util.ArrayList[Any] =
    if !in.isNextToken('['.toByte) then in.decodeError("expected JSON array")
    val list = new java.util.ArrayList[Any]()
    if in.isNextToken(']'.toByte) then list
    else
      in.rollbackToken()
      @tailrec def loop(): Unit =
        list.add(readValue(in, elem, absent))
        if in.isNextToken(','.toByte) then loop()
      loop()
      if in.isCurrentToken(']'.toByte) then list else in.arrayEndOrCommaError()

  private def readMap(
      in: JsonReader,
      value: Schema,
      absent: AbsentField
  ): java.util.LinkedHashMap[String, Any] =
    if !in.isNextToken('{'.toByte) then in.decodeError("expected JSON object")
    val map = new java.util.LinkedHashMap[String, Any]()
    if in.isNextToken('}'.toByte) then map
    else
      in.rollbackToken()
      @tailrec def loop(): Unit =
        map.put(in.readKeyAsString(), readValue(in, value, absent))
        if in.isNextToken(','.toByte) then loop()
      loop()
      if in.isCurrentToken('}'.toByte) then map else in.objectEndOrCommaError()

  /** Inverse of [[writeBytesField]]: a JSON array of signed byte ints (each integral, in
    * `[-128, 127]` — `readByte` enforces both) back to raw bytes.
    */
  private def readByteArray(in: JsonReader): Array[Byte] =
    if !in.isNextToken('['.toByte) then in.decodeError("expected JSON array of byte values")
    if in.isNextToken(']'.toByte) then Array.emptyByteArray
    else
      in.rollbackToken()
      val buf = scala.collection.mutable.ArrayBuffer.empty[Byte]
      @tailrec def loop(): Unit =
        buf += in.readByte()
        if in.isNextToken(','.toByte) then loop()
      loop()
      if in.isCurrentToken(']'.toByte) then buf.toArray else in.arrayEndOrCommaError()

end AvroJsoniter

/** JSON-carried face of a drilled [[dev.constructive.eo.avro.AvroPrism]] — the prism's `.record`
  * face with Avro bytes in and '''JSON document bytes out'''. Drill with the full cursor sugar
  * (`.field(_.x)` / `.fields(...)` / `.at(i)` / `.union[B]` / Dynamic selection) and flip last:
  *
  * {{{
  *   import dev.constructive.eo.avro.codecPrism
  *   import dev.constructive.eo.avro.jsoniter.*
  *
  *   codecPrism[Person].name.json.modify(_.toUpperCase)(avroBytes)  // JsoniterBytes of the WHOLE
  *                                                                  // doc, name uppercased
  * }}}
  *
  * Reads (`.getOption`) still yield the typed focus `A`; every write (`.modify` / `.replace`)
  * rebuilds the record through the record face's single-walk writer and renders it via
  * [[AvroJsoniter.avroToJson]] — no byte splice, no re-parse. Routing through `.record` (rather
  * than the byte-span face) is what makes `.at(i)` navigable here: index steps are unsupported by
  * the byte-span locate but fine on the record walk. Writes refuse as the prism's do and in its
  * `ConditionalMode`: a missing focus renders the document unchanged (`Lenient`) or refuses
  * (`Strict`); a focus that does not decode, or a value the codec refuses, is a rejection.
  * Genuinely '''malformed bytes throw''' at the eager parse. Implemented as
  * `Optic.outerProfunctor.dimap`, so the generic capability surface applies at this terminal hop.
  */
extension [A](p: AvroPrism[A])

  def json: Optic[
    AvroBytes,
    Conditional[AvroFailure, JsoniterBytes],
    A,
    Conditional[AvroFailure, A],
    Affine
  ] =
    Optic
      .outerProfunctor[A, Conditional[AvroFailure, A], Affine]
      .dimap(p.record)(AvroBinaryCursor.records.parser(p.rootSchemaCached))(
        _.map(AvroJsoniter.avroToJson)
      )

/** JSON-carried face of a drilled [[dev.constructive.eo.avro.AvroTraversal]] — `.each`'s
  * multi-focus counterpart of the prism extension above: `.foldMap` / `.all` read the typed
  * elements, `.modify` splices every element (this one stays on the byte face — the traversal's
  * record face is not an `Optic`) and renders the whole spliced document as JSON bytes. Writes are
  * all-or-nothing like the traversal's: any refusal rejects the whole write. Reads on malformed
  * bytes fold zero foci (byte-walk semantics).
  */
extension [A](t: AvroTraversal[A])

  def json: Optic[
    AvroBytes,
    Conditional[AvroFailure, JsoniterBytes],
    A,
    Conditional[AvroFailure, A],
    MultiFocus[PSVec]
  ] =
    val render = AvroJsoniter.bytesToJson(t.rootSchemaCached)
    Optic
      .outerProfunctor[A, Conditional[AvroFailure, A], MultiFocus[PSVec]]
      .dimap(t)(identity[AvroBytes])(_.map(render.get))

/** Avro-carried face of a drilled [[dev.constructive.eo.jsoniter.JsoniterPrism]] — the reverse
  * cursor: drill a JSON document with the full jsoniter sugar (`.field(_.x)` / `.at(i)` / Dynamic
  * selection) and flip last; the '''drilled focus itself''' is the unit of conversion:
  *
  * {{{
  *   import dev.constructive.eo.jsoniter.JsoniterPrism
  *   import dev.constructive.eo.avro.jsoniter.*
  *
  *   val nameA = JsoniterPrism[Person].name.avro
  *   // Optic[JsoniterBytes, Conditional[JsoniterFailure | AvroFailure, JsoniterBytes],
  *   //       AvroBytes, Conditional[JsoniterFailure | AvroFailure, AvroBytes], Affine]
  *   nameA.getOption(jsonBytes)                    // Some(Avro binary of the name alone)
  *   nameA.replace(avroName)(jsonBytes)            // JSON doc with the slice spliced back
  * }}}
  *
  * Both directions are '''structural, schema-directed''' walks under the focus codec's schema (the
  * `AvroCodec[A]` is schema evidence only — no typed `A` is ever materialised, matching
  * `codecPrism`'s doctrine): reads capture the focused slice raw
  * ([[dev.constructive.eo.jsoniter.JsoniterPrism!.raw]]) and run the strict streaming parse (see
  * ''Parsing conventions'' on [[AvroJsoniter]]) before encoding to Avro binary; writes parse the
  * Avro binary to a generic value, render it as a JSON slice, and splice.
  *
  * Writes refuse like the prism's, in its `ConditionalMode`: a missing path passes the document
  * through (`Lenient`) or refuses (`Strict`). A slice that is there but is not a value of the
  * schema refuses every write with [[dev.constructive.eo.avro.AvroFailure.JsonParseFailed]] in
  * either mode, Avro bytes that do not parse under the schema refuse with
  * [[dev.constructive.eo.avro.AvroFailure.BinaryParseFailed]], and a refusal of the raw splice is
  * returned as is — never a silent pass-through.
  */
extension [A](p: JsoniterPrism[A])

  def avro(using
      codec: AvroCodec[A]
  ): Optic[
    JsoniterBytes,
    Conditional[JsoniterFailure | AvroFailure, JsoniterBytes],
    AvroBytes,
    Conditional[JsoniterFailure | AvroFailure, AvroBytes],
    Affine
  ] =
    new AvroSliceFace(p.raw, codec.schema)

/** Implementation of the `.avro` face: re-focuses the drilled prism on its raw slice and converts
  * slice ↔ Avro binary at the seam. `Fst[X]` is the raw prism's miss pass-through, or the
  * `JsonParseFailed` rejection of a slice the schema does not pin; `Snd[X]` is the raw prism's own
  * (source bytes + span), so writes splice without re-walking.
  */
final private class AvroSliceFace(
    private val rawPrism: JsoniterPrism[Array[Byte]],
    private val schema: Schema,
) extends Optic[
      JsoniterBytes,
      Conditional[JsoniterFailure | AvroFailure, JsoniterBytes],
      AvroBytes,
      Conditional[JsoniterFailure | AvroFailure, AvroBytes],
      Affine
    ]:

  type X = (Conditional[JsoniterFailure | AvroFailure, JsoniterBytes], (Array[Byte], Int, Int))

  def to(json: JsoniterBytes): Affine[X, AvroBytes] =
    rawPrism.to(json) match
      case m: Affine.Miss[rawPrism.X]             => new Affine.Miss[X](m.fst)
      case h: Affine.Hit[rawPrism.X, Array[Byte]] =>
        AvroJsoniter
          .parseSliceOrReject(h.b, schema)
          .fold(
            es => new Affine.Miss[X](Conditional.rejectAll(es)),
            value =>
              new Affine.Hit[X, AvroBytes](h.snd, AvroBinaryCursor.writeDatum(value, schema)),
          )

  def from(
      aff: Affine[X, Conditional[JsoniterFailure | AvroFailure, AvroBytes]]
  ): Conditional[JsoniterFailure | AvroFailure, JsoniterBytes] =
    aff.fold(
      identity,
      (span, b) =>
        Conditional.rebuildWith(b)(bytes =>
          Conditional.rebuildWith(AvroBinaryCursor.leaves.parseOrReject(bytes, schema))(value =>
            rawPrism.from(
              new Affine.Hit[rawPrism.X, Conditional[JsoniterFailure, Array[Byte]]](
                span,
                AvroJsoniter.valueToJson(value)
              )
            )
          )
        ),
    )

end AvroSliceFace
