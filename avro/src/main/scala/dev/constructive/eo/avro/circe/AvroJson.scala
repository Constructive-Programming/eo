package dev.constructive.eo.avro.circe

import scala.jdk.CollectionConverters.*

import dev.constructive.eo.avro.{
  AbsentField,
  AvroBinaryCursor,
  AvroBytes,
  AvroCodec,
  AvroFailure,
  AvroPrism,
  AvroTraversal
}
import dev.constructive.eo.circe.{JsonFailure, JsonPrism}
import dev.constructive.eo.data.{Affine, Conditional, MultiFocus, PSVec}
import dev.constructive.eo.optics.{Getter, MendTearPrism, Optic, Prism}
import io.circe.Json
import java.nio.ByteBuffer
import org.apache.avro.{AvroTypeException, Schema}
import org.apache.avro.generic.{GenericData, GenericEnumSymbol, GenericFixed, IndexedRecord}

/** Structural Avro ↔ circe bridge: move between an Avro generic runtime value and a circe
  * [[io.circe.Json]] document '''without''' a typed case class in the middle. The Avro mirror of
  * `dev.constructive.eo.circe`. Lives inside `eo-avro` with circe as an `Optional` dependency — the
  * API surface names `io.circe.Json`, so any caller already depends on circe directly; add
  * `circe-core` to use this package.
  *
  * The bidirectional entry points are [[record]], a lawful `Prism[Json, IndexedRecord]` per schema
  * — `getOption` is the strict schema-guided parse (Json → record, misses on any shape the schema
  * does not pin), `reverseGet` the total structural walk [[avroToJson]] (record → Json) —
  * [[recordWithDefaults]], the same prism with the schema's own defaults applied to '''absent'''
  * fields (the Avro semantics `GenericRecordBuilder` implements), and [[withDefaults]], the total
  * `Json => Json` form of that fill for callers who would rather normalise a body and stay on the
  * lawful [[record]]. The polymorphic diagonal family is rooted at [[valuePrism]] — [[pPrism]],
  * [[bytesPrism]], [[recordPrism]] and [[pRecord]] pre-compose its inputs via `tearFrom` /
  * `mendFrom`, tearing generic values / payload bytes / records into a typed `A` and mending back
  * out as `Json`.
  *
  * ==Rendering conventions (record → Json)==
  *
  * [[avroToJson]] is a purely structural walk of the Avro value model:
  *   - `IndexedRecord` → object (field name from `getSchema.getFields`, recurse on value, schema
  *     declaration order);
  *   - `java.util.Map` → object (stringify keys, recurse on values) — matches
  *     `Encoder[Map[String, ?]]`;
  *   - `java.util.List` → array (recurse);
  *   - `CharSequence` (incl. `org.apache.avro.util.Utf8`) → `Json.fromString`;
  *   - `Integer` / `Long` → `Json.fromLong` (`Json.fromInt(i) == Json.fromLong(i.toLong)`);
  *   - `Double` → `Json.fromDoubleOrNull` (matches circe's `Encoder[Double]`);
  *   - `Float` → `Json.fromFloatOrNull` (matches circe's `Encoder[Float]`). NB widening
  *     float→double first would change the value (`0.1f` → `0.10000000149…`) and break `JsonNumber`
  *     equality, so the float branch must not;
  *   - `Boolean` → `Json.fromBoolean`; a resolved `null` union branch → `Json.Null`;
  *   - `GenericEnumSymbol` → `Json.fromString`;
  *   - `ByteBuffer` / `GenericFixed` → array of signed byte ints (circe's `Encoder[Array[Byte]]`
  *     convention);
  *   - any other runtime type → `Json.fromString(value.toString)` — a lenient last resort (the walk
  *     is total), not a convention to rely on.
  *
  * Unions are resolved at the value level (the runtime value IS the branch), so dispatch on the
  * runtime type needs no union special-casing.
  *
  * ==Parsing conventions (Json → record, the prism's `getOption`)==
  *
  * The parse inverts the walk under the schema, and is '''strict''' so [[record]] stays lawful
  * (`getOption(j).map(reverseGet)` must reproduce `j`, so nothing may be guessed, defaulted, or
  * dropped):
  *   - a record object's key set must equal the schema's field names exactly — an extra key would
  *     be silently dropped on re-render, a missing one has NO schema default applied; both miss;
  *   - `int` / `long` parse via `JsonNumber.toInt` / `toLong` — non-integral or out-of-range
  *     numbers miss; `float` / `double` accept any JSON number (`toFloat` / `toDouble`);
  *   - `enum` requires a string among the schema's symbols; `fixed` requires the exact byte length;
  *     `bytes` / `fixed` parse the signed-byte-int array rendering;
  *   - a `union` is matched '''first branch that parses wins''' (`Json.Null` only ever matches a
  *     `null` branch). For the ubiquitous `["null", X]` this is exact; a union whose branches
  *     overlap structurally (e.g. `["int", "long"]`) resolves to the first — and the prism laws
  *     only hold up to that choice.
  *
  * [[recordWithDefaults]] is that same walk with ONE extra rule for an ABSENT field: if the schema
  * declares a `default` for it, the field takes apache-avro's own resolved default. A field that is
  * PRESENT is parsed exactly as strictly as before (an explicit `null` under a non-nullable field
  * is still a miss, a bad value never falls back to the default), and an absent field with no
  * declared default is still a miss. Defaults are resolved lazily, per absent field, at parse time
  * — never at optic-construction time — so a schema whose defaults are never needed never pays for
  * them. The fill is deliberately NOT folded into [[record]]: a read that supplies a default no
  * longer reproduces its input on re-render, which is the one thing a lawful prism must do. The
  * lenient prism's law boundary is stated on [[recordWithDefaults]]; [[withDefaults]] is the total
  * `Json => Json` form of the same fill for callers who normalise a body and stay on [[record]].
  *
  * ==Non-goals (deliberate)==
  *
  * The bridge sees only the '''runtime''' Avro value, never the logical type or a case-class field
  * type — so a source whose circe encoder does a '''non-structural''' transform is not reproducible
  * structurally and the bridge is not a drop-in there. Two representative cases:
  *   - '''logical types''': an `Instant` stored as timestamp-millis is a `long` at runtime; the
  *     bridge renders `Json.fromLong`, not the ISO-8601 string a `Encoder[Instant]` would emit;
  *   - '''stringified numerics''': an encoder that renders a `long` as a decimal '''string''' has
  *     no structural counterpart — the bridge renders `Json.fromLong`.
  *
  * These are the caller's concern (post-process the `Json`, or decode the typed value): the walk is
  * defined by the wire shape, not the intended semantic type.
  *
  * ==Drilled cursors (`.json` and `.avro` faces)==
  *
  * The full `AvroPrism` cursor sugar — `.field(_.x)` / `.fields(...)` / `.at(i)` / `.union[B]` /
  * `.each` / Dynamic selection — reaches this bridge through the [[json]] extensions on `AvroPrism`
  * / `AvroTraversal` (drill first, flip last, like `.record`): reads yield the typed focus, writes
  * render the whole modified document as `Json`. [[render]] is the focus-as-standalone-`Json`
  * terminal for the read side. The reverse cursor is the [[avro]] extension on
  * `dev.constructive.eo.circe.JsonPrism`: the drilled focus itself converts — subtree ↔ Avro
  * binary, both directions the structural walks above. Same face family as
  * `dev.constructive.eo.avro.jsoniter`, landing on the AST instead of bytes; the `.avro` face is
  * why `eo-circe` is a second `Optional` dependency next to circe-core.
  *
  * @groupname prism Bidirectional prism (Json ↔ record)
  * @groupprio prism 0
  * @groupname defaults Schema-defaulted reads
  * @groupprio defaults 1
  * @groupname diagonal Codec diagonals (tearFrom / mendFrom of valuePrism)
  * @groupprio diagonal 2
  * @groupname base Structural walk
  * @groupprio base 3
  * @groupname optic Read optic (bytes → Json)
  * @groupprio optic 4
  */
object AvroJson:

  /** The bidirectional bridge: a `Prism[Json, IndexedRecord]` for `schema`. Reading (`getOption` /
    * `to`) is the strict schema-guided parse — see ''Parsing conventions''; it misses (`Left` of
    * the untouched `Json`) on anything the schema does not pin. Writing (`reverseGet`) is the total
    * structural walk [[avroToJson]] — use it directly for the record → Json direction.
    * @group prism
    */
  def record(schema: Schema): MendTearPrism[Json, Json, IndexedRecord, IndexedRecord] =
    Prism[Json, IndexedRecord](
      json => jsonToRecord(json, schema, AbsentField.Refuse).toRight(json),
      avroToJson,
    )

  /** [[record]] with the schema's own defaults applied to '''absent''' fields — the Avro semantics
    * `GenericRecordBuilder.build()` and JSON decoding with schema resolution implement: a field the
    * schema declares a `default` for resolves to that default, and only an absent field with no
    * declared default is a miss.
    *
    * '''Law boundary, stated rather than glossed.''' `getOption ∘ reverseGet` and the miss contract
    * (a miss surrenders the untouched `Json`) hold unconditionally. `reverseGet ∘ getOption` — the
    * equation that makes a prism lawful — reproduces its input only for documents that spell out
    * every default-carrying field: a body that omits one is rendered back with the default filled
    * in, because that IS the record the parse produced. `modify(identity)` inherits the same
    * boundary. Run no `PrismTests` on this optic; it is a normalising reader, not a lawful prism,
    * and it exists because operator-facing bodies are written with only the fields that carry a
    * value. [[record]] stays the strict, lawful prism; [[withDefaults]] is the total `Json => Json`
    * form of the same fill, for callers who normalise first and stay on [[record]].
    *
    * Everything else is unchanged from [[record]]: an unknown key is a miss, a PRESENT field is
    * parsed exactly as strictly (an explicit `null` under a non-nullable field is a miss, and a bad
    * value never falls back to the field's default), and defaults are resolved lazily per absent
    * field at parse time — a schema whose defaults are never needed never pays for them.
    *
    * @group defaults
    */
  def recordWithDefaults(schema: Schema): MendTearPrism[Json, Json, IndexedRecord, IndexedRecord] =
    recordWithDefaults(schema, absentAsNull = false)

  /** [[recordWithDefaults]], optionally also accepting an absent NULLABLE field (a `null` type, or
    * a union with a `null` branch in any position — `Option[A]`'s `["null", A]` or a wider union)
    * that declares no default: with `absentAsNull = true` it reads as `null`, the way
    * `Option[A]`-shaped producers routinely omit such a field. A declared default still wins; a
    * non-nullable field without a default is still a miss. This goes beyond Avro's own resolution
    * (apache-avro has no implied `null` default), hence opt-in. Same law boundary as
    * [[recordWithDefaults]]: a body omitting such a field renders back with an explicit `null`.
    *
    * @group defaults
    */
  def recordWithDefaults(
      schema: Schema,
      absentAsNull: Boolean,
  ): MendTearPrism[Json, Json, IndexedRecord, IndexedRecord] =
    val absent = lenient(absentAsNull)
    Prism[Json, IndexedRecord](
      json => jsonToRecord(json, schema, absent).toRight(json),
      avroToJson,
    )

  /** The total `Json => Json` form of [[recordWithDefaults]]'s fill: the body with every field the
    * schema declares a default for present, rendered through the structural walk. A document the
    * schema does not pin (unknown key, absent field without a default, value the field schema
    * rejects) comes back '''unchanged''' — the fill is additive, so the strict [[record]] refuses
    * exactly what it refused before, and a caller can normalise a body and stay on the lawful
    * prism:
    *
    * {{{
    *   AvroJson.record(schema).getOption(AvroJson.withDefaults(body, schema))
    * }}}
    *
    * Equivalently `recordWithDefaults(schema).getOption(json).map(avroToJson).getOrElse(json)`,
    * without constructing the optic per call. The rendered document is canonical (schema
    * declaration order, defaults in place), which is what makes it a valid input for [[record]].
    *
    * @group defaults
    */
  def withDefaults(json: Json, schema: Schema): Json =
    withDefaults(json, schema, absentAsNull = false)

  /** [[withDefaults]] with `recordWithDefaults(schema, absentAsNull)`'s `absentAsNull` rule: an
    * absent `Option[A]`-shaped field with no declared default is rendered as `null`.
    *
    * @group defaults
    */
  def withDefaults(json: Json, schema: Schema, absentAsNull: Boolean): Json =
    jsonToRecord(json, schema, lenient(absentAsNull)) match
      case Some(record) => avroToJson(record)
      case None         => json

  private def lenient(absentAsNull: Boolean): AbsentField =
    if absentAsNull then AbsentField.DefaultOrNull else AbsentField.Default

  /** The fundamental codec diagonal — every prism below is this one with its inputs pre-composed
    * via `MendTearPrism.tearFrom` / `mendFrom`. Tears an Avro '''generic runtime value''' into a
    * typed `A` via the codec's decode; a miss surrenders the '''structural Json view''' of the
    * value (the [[avroToJson]] walk generalised to any value) instead of the raw input, so a
    * payload that is valid Avro but not a valid `A` still lands somewhere inspectable. The mend
    * renders any generic value back as `Json` — the same structural walk.
    *
    * The family below varies the two '''input''' slots only: what the tear consumes (generic value
    * / payload bytes / record) and what the mend accepts (generic value / `A` / `IndexedRecord`).
    * The outputs — typed focus `A`, Json fallback — are fixed here.
    * @group diagonal
    */
  def valuePrism[A](using codec: AvroCodec[A]): MendTearPrism[Any, Json, A, Any] =
    Prism.pPrism[Any, Json, A, Any](
      value => codec.decodeEither(value).left.map(_ => valueToJson(value)),
      valueToJson,
    )

  /** [[valuePrism]] torn from a binary parse — tear Avro '''payload bytes''' into a typed `A`, mend
    * a generic record out as `Json`.
    *
    * Same parse contract as [[bytesToJson]]: position-based under `codec.schema`, no writer/reader
    * resolution — malformed or schema-mismatched bytes throw rather than miss. For a mixed-schema
    * stream use the writer-schema overload of [[bytesPrism]] (or `ConfluentWire.resolvingBytes`).
    * @group diagonal
    */
  def pPrism[A](using codec: AvroCodec[A]): MendTearPrism[AvroBytes, Json, A, IndexedRecord] =
    valuePrism[A]
      .tearFrom(AvroBinaryCursor.leaves.parser(codec.schema))
      .mendFrom((r: IndexedRecord) => r)

  /** Typed-both-ways byte diagonal — [[pPrism]] with the mend routed through the codec's encode, so
    * `modify(f: A => A): AvroBytes => Conditional[AvroFailure, Json]` works in one hop with no
    * generic record at the call site. A value the codec refuses to encode is a rejection
    * ([[dev.constructive.eo.avro.AvroFailure.EncodeFailed]]); a tear miss is the structural `Json`
    * view, as for [[valuePrism]].
    * @group diagonal
    */
  def bytesPrism[A](using
      codec: AvroCodec[A]
  ): MendTearPrism[AvroBytes, Conditional[AvroFailure, Json], A, A] =
    AvroCodec.diagonal(AvroBinaryCursor.leaves.parser(codec.schema), valueToJson)

  /** [[bytesPrism]] for a stream written under a '''different''' (but compatible) writer schema:
    * the tear resolves writer → `codec.schema` (Avro schema resolution — field reordering,
    * defaults, promotions) before decoding.
    * @group diagonal
    */
  def bytesPrism[A](writer: Schema)(using
      codec: AvroCodec[A]
  ): MendTearPrism[AvroBytes, Conditional[AvroFailure, Json], A, A] =
    AvroCodec.diagonal(AvroBinaryCursor.leaves.parser(writer, codec.schema), valueToJson)

  /** Record-sourced diagonal — for streams already resolved to generic records (e.g. the output of
    * `ConfluentWire.recordReader`): tear an `IndexedRecord` into a typed `A`, mend `A` out as
    * `Json` (or the encode's refusal, as for [[bytesPrism]]).
    * @group diagonal
    */
  def recordPrism[A](using
      codec: AvroCodec[A]
  ): MendTearPrism[IndexedRecord, Conditional[AvroFailure, Json], A, A] =
    AvroCodec.diagonal((r: IndexedRecord) => r, valueToJson)

  /** Untyped byte diagonal — no codec, no case class: [[bytesPrism]] instantiated at
    * `IndexedRecord` via a trivial per-schema codec (encode = identity, decode = runtime-type
    * check). For registry / dynamic-schema consumers; effectively [[bytesToJson]] upgraded to a
    * writable prism.
    * @group diagonal
    */
  def pRecord(
      schema: Schema
  ): MendTearPrism[AvroBytes, Conditional[AvroFailure, Json], IndexedRecord, IndexedRecord] =
    bytesPrism[IndexedRecord](using recordCodec(schema))

  /** The trivial `AvroCodec[IndexedRecord]` that lets [[pRecord]] reuse the typed family. */
  private def recordCodec(schema0: Schema): AvroCodec[IndexedRecord] =
    new AvroCodec[IndexedRecord]:
      def schema: Schema = schema0
      def encode(r: IndexedRecord): Conditional[Throwable, Any] = r
      def decodeEither(any: Any): Either[Throwable, IndexedRecord] = any match
        case r: IndexedRecord => Right(r)
        case other            => Left(new IllegalArgumentException(s"not an IndexedRecord: $other"))

  /** The whole substance of the write side: a recursive structural walk of an Avro generic record
    * into a circe [[io.circe.Json]] object. Allocates no typed case class; field order is the
    * schema's field declaration order. Also [[record]]'s `reverseGet`.
    * @group base
    */
  def avroToJson(record: IndexedRecord): Json =
    val fields = record.getSchema.getFields
    Json.fromFields(
      (0 until fields.size).map(i => fields.get(i).name -> valueToJson(record.get(i)))
    )

  /** Dispatch on the Avro runtime type. Order matters: structured / enum / fixed cases precede
    * `CharSequence` (`Utf8` is also a `CharSequence`).
    */
  private[circe] def valueToJson(value: Any): Json = value match
    case null             => Json.Null
    case r: IndexedRecord => avroToJson(r)
    // entry ITERATION order preserved: mapping through an intermediate scala Map would re-hash
    // (reordering entries, deduping stringified-equal keys) — order is visible to the prism's
    // round-trip law, where Avro's binary map encoding is order-sensitive
    case m: java.util.Map[?, ?] =>
      Json.fromFields(m.asScala.iterator.map((k, v) => k.toString -> valueToJson(v)).toList)
    case l: java.util.List[?]    => Json.fromValues(l.asScala.map(valueToJson))
    case e: GenericEnumSymbol[?] => Json.fromString(e.toString)
    case f: GenericFixed         => bytesFieldToJson(f.bytes)
    case b: ByteBuffer           => bytesFieldToJson(AvroBinaryCursor.byteBufferBytes(b))
    case s: CharSequence         => Json.fromString(s.toString)
    case b: java.lang.Boolean    => Json.fromBoolean(b)
    case i: java.lang.Integer    => Json.fromLong(i.toLong)
    case l: java.lang.Long       => Json.fromLong(l)
    case f: java.lang.Float      => Json.fromFloatOrNull(f)
    case d: java.lang.Double     => Json.fromDoubleOrNull(d)
    case other                   => Json.fromString(other.toString)

  /** circe's `Encoder[Array[Byte]]` convention: a JSON array of signed byte values. */
  private def bytesFieldToJson(bytes: Array[Byte]): Json =
    Json.fromValues(bytes.map(b => Json.fromInt(b.toInt)))

  // ---- Json → Avro (the prism's read side) ---------------------------

  /** Schema-guided parse of a JSON object into a generic record — [[record]]'s `getOption`
    * (`AbsentField.Refuse`) or [[recordWithDefaults]]'s (`Default` / `DefaultOrNull`). `None` on a
    * non-object, a key set the schema does not cover, or any field value the field schema rejects.
    *
    * The two paths share the walk and differ only in the refusal rules, so the strict one keeps its
    * O(1) cover check and its allocation profile:
    *   - strict: an exact cover — `obj.size == fields.size` plus every field present is the same
    *     key set (circe's `JsonObject` has de-duplicated keys), and it costs one comparison before
    *     the record is allocated;
    *   - lenient: the cover may be a strict SUBSET, so the key set is checked by counting the
    *     fields the body spells out — `present != obj.size` means some key names no schema field (a
    *     field alias is not a claim: the walk looks names up canonically) — and an absent field
    *     must carry a default (or, under `DefaultOrNull`, be `Option[A]`-shaped).
    */
  private def jsonToRecord(json: Json, schema: Schema, absent: AbsentField): Option[IndexedRecord] =
    json.asObject.flatMap { obj =>
      val fields = schema.getFields
      // strict: an exact cover is ONE comparison — same count plus every field present is the same
      //   key set (circe's JsonObject has de-duplicated keys), and it refuses before the record is
      //   ever allocated.
      // lenient: the cover may be a strict SUBSET, so the key set is checked by counting the fields
      //   the body spells out — `present != obj.size` means some key names no schema field. One
      //   counter threaded through the walk: no extra pass over the schema, no pre-scan of the body.
      if absent == AbsentField.Refuse && obj.size != fields.size then None
      else
        var present = 0
        val rec = fields.asScala.foldLeft(Option(new GenericData.Record(schema))) { (acc, field) =>
          acc.flatMap { r =>
            obj(field.name) match
              case Some(value) =>
                present += 1
                jsonToValue(value, field.schema, absent).map { v => r.put(field.pos, v); r }
              // absent: only the lenient path looks for a default, so the strict one never pays
              // for hasDefaultValue / getDefaultValue on a field the body omits
              case None =>
                absent.fill(field).map { v => r.put(field.pos, v); r }
          }
        }
        if absent != AbsentField.Refuse && present != obj.size then None else rec
    }

  /** Schema-directed inverse of [[valueToJson]]: `None` is the prism miss. `Some(null)` is a
    * legitimate hit (a `null` schema / union branch). `absent` threads the absent-field rule
    * through nested records, array / map elements and union branches — Avro's resolution is
    * recursive, so a nested record that omits a defaulted field of its own is filled too.
    */
  private[circe] def jsonToValue(json: Json, schema: Schema, absent: AbsentField): Option[Any] =
    schema.getType match
      case Schema.Type.RECORD => jsonToRecord(json, schema, absent)
      case Schema.Type.UNION  =>
        // first branch that parses wins; Json.Null only ever matches the NULL branch
        schema.getTypes.asScala.iterator.map(jsonToValue(json, _, absent)).collectFirst {
          case Some(v) =>
            v
        }
      case Schema.Type.ARRAY =>
        json
          .asArray
          .flatMap(
            _.foldLeft(Option(new java.util.ArrayList[Any]())) { (acc, elem) =>
              acc.flatMap(list =>
                jsonToValue(elem, schema.getElementType, absent).map { v => list.add(v); list }
              )
            }
          )
      case Schema.Type.MAP =>
        json
          .asObject
          .flatMap(
            _.toIterable.foldLeft(Option(new java.util.LinkedHashMap[String, Any]())) {
              case (acc, (key, value)) =>
                acc.flatMap(map =>
                  jsonToValue(value, schema.getValueType, absent).map { v =>
                    map.put(key, v); map
                  }
                )
            }
          )
      case Schema.Type.ENUM =>
        json
          .asString
          .filter(schema.getEnumSymbols.contains)
          .map(new GenericData.EnumSymbol(schema, _))
      case Schema.Type.FIXED =>
        jsonBytes(json)
          .filter(_.length == schema.getFixedSize)
          .map(new GenericData.Fixed(schema, _))
      case Schema.Type.BYTES   => jsonBytes(json).map(ByteBuffer.wrap)
      case Schema.Type.STRING  => json.asString
      case Schema.Type.INT     => json.asNumber.flatMap(_.toInt).map(Int.box)
      case Schema.Type.LONG    => json.asNumber.flatMap(_.toLong).map(Long.box)
      case Schema.Type.FLOAT   => json.asNumber.map(n => Float.box(n.toFloat))
      case Schema.Type.DOUBLE  => json.asNumber.map(n => Double.box(n.toDouble))
      case Schema.Type.BOOLEAN => json.asBoolean.map(Boolean.box)
      case Schema.Type.NULL    => Option.when(json.isNull)(null)

  /** Inverse of [[bytesFieldToJson]]: a JSON array of signed byte ints (each in `[-128, 127]`,
    * integral) back to raw bytes; `None` on any other shape.
    */
  private def jsonBytes(json: Json): Option[Array[Byte]] =
    json
      .asArray
      .flatMap(
        _.foldLeft(Option(Vector.empty[Byte])) { (acc, elem) =>
          acc.flatMap(bytes => elem.asNumber.flatMap(_.toByte).map(bytes :+ _))
        }.map(_.toArray)
      )

  /** The read optic: the base [[avroToJson]] composed onto a bytes → record read
    * [[dev.constructive.eo.optics.Getter]]. The parse step reads payload bytes to a generic
    * `IndexedRecord` (no typed decode), and eo's fused `Getter.andThen(Getter)` maps the structural
    * walk over it, yielding a total `Getter[AvroBytes, Json]`.
    *
    * The `schema` must be the exact writer schema the bytes were encoded under: the parse is
    * position-based and does no writer/reader resolution, so a mismatched schema silently misreads.
    * For a mixed-schema stream, resolve writer→reader first (e.g. `ConfluentWire.recordReader` /
    * `ConfluentWire.resolvingBytes`) and walk the resolved record / bytes.
    * @group optic
    */
  def bytesToJson(schema: Schema): Getter[AvroBytes, Json] =
    new Getter(AvroBinaryCursor.records.parser(schema)).andThen(new Getter(avroToJson))

  /** Focus-as-JSON terminal: render a typed focus as a standalone [[io.circe.Json]] through the
    * codec's encode + the structural walk. Compose it after any drilled optic to read just the
    * focused field as `Json`:
    *
    * {{{
    *   codecPrism[Person].field(_.address).andThen(AvroJson.render[Address])
    *     .getOption(avroBytes)                       // Option[Json] of the address alone
    * }}}
    *
    * A value the codec refuses to encode reads as that refusal
    * ([[dev.constructive.eo.avro.AvroFailure.EncodeFailed]]). For the whole-document face (drilled
    * writes included) use the [[json]] extension instead.
    * @group optic
    */
  def render[A](using AvroCodec[A]): Getter[A, Conditional[AvroFailure, Json]] =
    new Getter(a => AvroCodec.encodeOrReject(a).map(valueToJson))

end AvroJson

/** JSON-carried face of a drilled [[dev.constructive.eo.avro.AvroPrism]] — the circe sibling of the
  * jsoniter module's `.json` face, byte-identical in shape but landing on the [[io.circe.Json]]
  * AST: drill with the full cursor sugar (`.field(_.x)` / `.fields(...)` / `.at(i)` / `.union[B]` /
  * Dynamic selection) and flip last, like `.record`:
  *
  * {{{
  *   import dev.constructive.eo.avro.codecPrism
  *   import dev.constructive.eo.avro.circe.*
  *
  *   codecPrism[Person].name.json.modify(_.toUpperCase)(avroBytes)  // Json of the WHOLE doc,
  *                                                                  // name uppercased
  * }}}
  *
  * Reads (`.getOption`) still yield the typed focus `A`; every write (`.modify` / `.replace`)
  * rebuilds the record through the record face's single-walk writer and renders it via
  * [[AvroJson.avroToJson]]. Routing through `.record` is what makes `.at(i)` navigable (index steps
  * are unsupported by the byte-span locate) and gives single-walk writes. Writes refuse as the
  * prism's do and in its `ConditionalMode`: a missing focus renders the document unchanged
  * (`Lenient`) or refuses (`Strict`); a focus that does not decode, or a value the codec refuses,
  * is a rejection. Genuinely malformed bytes throw at the eager parse.
  */
extension [A](p: AvroPrism[A])

  def json
      : Optic[AvroBytes, Conditional[AvroFailure, Json], A, Conditional[AvroFailure, A], Affine] =
    Optic
      .outerProfunctor[A, Conditional[AvroFailure, A], Affine]
      .dimap(p.record)(AvroBinaryCursor.records.parser(p.rootSchemaCached))(
        _.map(AvroJson.avroToJson)
      )

/** JSON-carried face of a drilled [[dev.constructive.eo.avro.AvroTraversal]] — `.each`'s
  * multi-focus counterpart of the prism extension above: `.foldMap` / `.exists` read the typed
  * elements, `.modify` splices every element (byte face — the traversal's record face is not an
  * `Optic`) and renders the whole spliced document as `Json`. Writes are all-or-nothing like the
  * traversal's: any refusal rejects the whole write.
  */
extension [A](t: AvroTraversal[A])

  def json: Optic[
    AvroBytes,
    Conditional[AvroFailure, Json],
    A,
    Conditional[AvroFailure, A],
    MultiFocus[PSVec]
  ] =
    val render = AvroJson.bytesToJson(t.rootSchemaCached)
    Optic
      .outerProfunctor[A, Conditional[AvroFailure, A], MultiFocus[PSVec]]
      .dimap(t)(identity[AvroBytes])(_.map(render.get))

/** Avro-carried face of a drilled [[dev.constructive.eo.circe.JsonPrism]] — the reverse cursor,
  * mirror of the jsoniter `.avro` face: drill a `Json` document with the circe cursor sugar
  * (`.field(_.x)` / `.at(i)` / Dynamic selection) and flip last; the '''drilled focus itself''' is
  * the unit of conversion:
  *
  * {{{
  *   import dev.constructive.eo.circe.JsonPrism
  *   import dev.constructive.eo.avro.circe.*
  *
  *   val nameA = JsonPrism[Person].name.avro
  *   // Optic[Json, Conditional[JsonFailure | AvroFailure, Json],
  *   //       AvroBytes, Conditional[JsonFailure | AvroFailure, AvroBytes], Affine]
  *   nameA.getOption(jsonDoc)                      // Some(Avro binary of the name alone)
  *   nameA.replace(avroName)(jsonDoc)              // Json doc with the subtree spliced back
  * }}}
  *
  * Both directions are structural, schema-directed (the `AvroCodec[A]` is schema evidence only — no
  * typed `A` is ever materialised, matching `codecPrism`'s doctrine): reads take the focused
  * subtree raw ([[dev.constructive.eo.circe.JsonPrism.raw]]) and run the strict parse
  * [[AvroJson.jsonToValue]] before encoding to Avro binary; writes parse the Avro binary to a
  * generic value, render it with the structural walk, and splice the subtree back.
  *
  * Writes refuse like the prism's, in its `ConditionalMode`: a missing path passes the document
  * through (`Lenient`) or refuses (`Strict`). A subtree that is there but is not a value of the
  * schema refuses every write with [[dev.constructive.eo.avro.AvroFailure.JsonParseFailed]] in
  * either mode, and Avro bytes that do not parse under the schema refuse with
  * [[dev.constructive.eo.avro.AvroFailure.BinaryParseFailed]] — never a silent pass-through.
  */
extension [A](p: JsonPrism[A])

  def avro(using
      codec: AvroCodec[A]
  ): Optic[
    Json,
    Conditional[JsonFailure | AvroFailure, Json],
    AvroBytes,
    Conditional[JsonFailure | AvroFailure, AvroBytes],
    Affine
  ] =
    new JsonAvroFace(p.raw, codec.schema)

/** Implementation of the `.avro` face: re-focuses the drilled prism on its raw subtree and converts
  * subtree ↔ Avro binary at the seam. `Fst[X]` is the raw prism's miss pass-through, or the
  * `JsonParseFailed` rejection of a subtree the schema does not pin; `Snd[X]` is the raw prism's
  * sibling-preserving writer.
  */
final private class JsonAvroFace(
    private val rawPrism: JsonPrism[Json],
    private val schema: Schema,
) extends Optic[
      Json,
      Conditional[JsonFailure | AvroFailure, Json],
      AvroBytes,
      Conditional[JsonFailure | AvroFailure, AvroBytes],
      Affine
    ]:

  type X = (Conditional[JsonFailure | AvroFailure, Json], Json => Json)

  def to(json: Json): Affine[X, AvroBytes] =
    rawPrism.to(json) match
      case m: Affine.Miss[rawPrism.X]      => new Affine.Miss[X](m.fst)
      case h: Affine.Hit[rawPrism.X, Json] =>
        AvroJson.jsonToValue(h.b, schema, AbsentField.Refuse) match
          case Some(value) =>
            new Affine.Hit[X, AvroBytes](h.snd, AvroBinaryCursor.writeDatum(value, schema))
          case None =>
            new Affine.Miss[X](
              Conditional.reject(
                AvroFailure.JsonParseFailed(
                  new AvroTypeException(s"focused JSON is not a value of ${schema.getFullName}")
                )
              )
            )

  def from(
      aff: Affine[X, Conditional[JsonFailure | AvroFailure, AvroBytes]]
  ): Conditional[JsonFailure | AvroFailure, Json] =
    aff.fold(
      identity,
      (writer, b) =>
        Conditional.rebuildWith(b)(bytes =>
          Conditional.rebuildWith(AvroBinaryCursor.leaves.parseOrReject(bytes, schema))(value =>
            writer(AvroJson.valueToJson(value))
          )
        ),
    )

end JsonAvroFace
