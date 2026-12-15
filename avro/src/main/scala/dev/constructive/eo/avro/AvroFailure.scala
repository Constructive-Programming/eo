package dev.constructive.eo.avro

import cats.Eq

/** Structured failure reported by the Avro optics: in the `Ior` of a read (`get` / `getAll`) and in
  * the [[dev.constructive.eo.data.Rejection]] of a refused write.
  *
  * Every case carries a [[PathStep]] so the walk that produced the failure can point at the
  * specific cursor position that refused. The default enum `toString` keeps the structural
  * representation for testability; [[message]] gives a human-readable diagnostic.
  *
  * Mirrors `dev.constructive.eo.circe.JsonFailure` case-for-case, plus the schema-driven cases that
  * Avro adds: [[AvroFailure.UnionResolutionFailed]], [[AvroFailure.BadEnumSymbol]]. The two tied
  * carriers differ on exactly the schema-aware concept set; like [[PathStep]], this ADT is a
  * deliberate divergence from `JsonFailure` — sharing would force Avro-specific cases into
  * eo-circe.
  */
enum AvroFailure:

  /** Named field absent from its parent record at `step` (or absent map key). */
  case PathMissing(step: PathStep)

  /** Parent wasn't a record at `step` (so the walker couldn't look up a field). */
  case NotARecord(step: PathStep)

  /** Parent wasn't an array at `step` (so the walker couldn't index). */
  case NotAnArray(step: PathStep)

  /** Index was outside `[0, size)` at `step`. `size` is the actual array length. */
  case IndexOutOfRange(step: PathStep, size: Int)

  /** Codec refused at `step`. `step` is `PathStep.Field("")` at root-level decode failures on a
    * path-empty prism. The wrapped [[Throwable]] is whatever the kindlings decoder threw —
    * typically an `AvroRuntimeException`, an `AvroTypeException`, or a `ClassCastException` when
    * the runtime payload doesn't line up with the schema.
    */
  case DecodeFailed(step: PathStep, cause: Throwable)

  /** Input `Array[Byte]` didn't parse as an Avro binary record under the supplied schema. Surfaced
    * only by the `Avro | Array[Byte]` overloads; when the caller passes a parsed
    * `org.apache.avro.generic.IndexedRecord` directly this case cannot fire.
    */
  case BinaryParseFailed(cause: Throwable)

  /** Input `String` didn't parse as Avro JSON wire format under the supplied schema. Surfaced by
    * the `IndexedRecord | Array[Byte] | String` overloads (record / bytes input cannot trigger this
    * case), and by the `.avro` faces of `JsonPrism` / `JsoniterPrism` when the focused JSON is not
    * a value of the Avro schema (a focus that does not read: every write refuses with it). The
    * wrapped [[Throwable]] is whatever apache-avro's `JsonDecoder` / `GenericDatumReader` threw —
    * typically an `AvroTypeException` for shape mismatches, an `IOException` for malformed JSON, or
    * an `org.apache.avro.AvroRuntimeException` for misc apache-avro complaints.
    */
  case JsonParseFailed(cause: Throwable)

  /** Walker reached a `union<...>` value but none of the candidate branches matched the runtime
    * type. `branches` is the list of schema-declared alternatives; `step` carries the
    * [[PathStep.UnionBranch]] the walker was attempting to resolve. Schema-driven; no JSON
    * analogue.
    */
  case UnionResolutionFailed(branches: List[String], step: PathStep)

  /** Walker resolved a union branch to an enum value whose runtime symbol is not a member of the
    * schema's declared symbol set (`EnumSymbol` doesn't validate at construction, so hand-built
    * payloads can carry one). Schema-driven; no JSON analogue.
    */
  case BadEnumSymbol(symbol: String, valid: List[String], step: PathStep)

  /** The byte-offset locator (`AvroBinaryCursor`) reached a [[PathStep]] kind it cannot resolve to
    * a byte span — currently [[PathStep.Index]]: array elements sit inside length-prefixed blocks,
    * so a single element's span is not graftable without rewriting the block framing. Surfaced only
    * by `sliceBytes` / `graftBytes`; the decode-based surfaces (`get` / `modify` / `at`) keep
    * supporting Index steps.
    */
  case UnsupportedSpanStep(step: PathStep)

  /** Input bytes are not a Confluent-framed payload — shorter than the 5-byte header, or the magic
    * byte isn't `0x00`. Surfaced only by [[ConfluentWire.strip]]; `reason` names the specific check
    * that refused.
    */
  case NotConfluentFramed(reason: String)

  /** The [[ConfluentWire.SchemaById]] hook failed (returned a `Left`) while resolving `schemaId` to
    * a writer schema — a registry miss, a network error, whatever the injected lookup raised.
    * Surfaced only by [[ConfluentWire.resolve]] / [[ConfluentWire.confluent]].
    */
  case SchemaResolutionFailed(schemaId: Int, cause: Throwable)

  /** A Confluent-framed payload's writer schema (id `schemaId`) is not byte-identical to the reader
    * schema — their Avro parsing-canonical-form fingerprints differ — so the direct byte walk would
    * misread it. [[ConfluentWire.resolve]] / [[ConfluentWire.confluent]] GATE (refuse) here rather
    * than hand back bytes that would misdecode. To TRANSLATE the drift instead of refusing, use the
    * resolving reader ([[ConfluentWire.reader]] / [[ConfluentWire.resolving]]), which resolves
    * writer→reader via Avro's `ResolvingDecoder`. Surfaced only by the gating surface.
    */
  case SchemaMismatch(schemaId: Int, writerFingerprint: Long, readerFingerprint: Long)

  /** Encoding a value back to Avro binary failed — the write-side counterpart of [[DecodeFailed]].
    * Surfaced by the fallible-build seam (`T = Either[Chain[AvroFailure], Array[Byte]]`), e.g.
    * [[AvroBridge]]'s `from`, when the codec's `Any` payload can't be written under the target
    * schema. The wrapped [[Throwable]] is whatever apache-avro's `GenericDatumWriter` threw.
    */
  case EncodeFailed(cause: Throwable)

  /** The codec refused to encode the value being written at `step` — [[AvroCodec.encode]] returned
    * a rejection, or apache-avro's `GenericDatumWriter` refused the encoded datum under the focus's
    * schema. Reported by the optics' writes in either `ConditionalMode`; the step-less
    * [[EncodeFailed]] is the standalone binary helpers' counterpart.
    */
  case EncodeRefused(step: PathStep, cause: Throwable)

  /** Avro schema resolution refused — the read schema (what the bytes were written under) and the
    * write schema (the resolve target) aren't compatible, so `ResolvingDecoder` can't translate the
    * payload. The wrapped [[Throwable]] is whatever apache-avro's resolving `GenericDatumReader`
    * threw (typically an `AvroTypeException`). Surfaced by [[AvroCodec.decodeResolvedRecord]] /
    * `decodeResolvedValue` and the `ConfluentWire` resolving reader.
    */
  case ResolveFailed(cause: Throwable)

  /** Human-readable diagnostic. Kept separate from `toString` so the default enum representation
    * remains useful for structural inspection / pattern-matching-in-tests.
    */
  def message: String = throwable.fold(context)(c => s"$context: ${AvroFailure.describe(c)}")

  /** [[message]] without the cause, which [[message]] appends after a colon. */
  private def context: String = this match
    case PathMissing(s)              => s"path missing at $s"
    case NotARecord(s)               => s"expected Avro record at $s"
    case NotAnArray(s)               => s"expected Avro array at $s"
    case DecodeFailed(s, _)          => s"decode failed at $s"
    case IndexOutOfRange(s, n)       => s"index out of range at $s (size=$n)"
    case BinaryParseFailed(_)        => "input bytes didn't parse as Avro binary"
    case JsonParseFailed(_)          => "input string didn't parse as Avro JSON"
    case UnionResolutionFailed(b, s) =>
      s"union resolution failed at $s (branches: ${b.mkString(", ")})"
    case BadEnumSymbol(sym, valid, s) =>
      s"bad enum symbol '$sym' at $s (valid: ${valid.mkString(", ")})"
    case UnsupportedSpanStep(s)        => s"byte-span location unsupported at $s"
    case NotConfluentFramed(r)         => s"not a Confluent-framed payload: $r"
    case SchemaResolutionFailed(id, _) => s"could not resolve writer schema for id $id"
    case SchemaMismatch(id, w, r)      =>
      s"writer schema (id $id, fingerprint $w) differs from reader schema (fingerprint $r);"
        + " a resolving writer→reader decode is required"
    case EncodeFailed(_)     => "value didn't encode to Avro binary"
    case EncodeRefused(s, _) => s"encode refused at $s"
    case ResolveFailed(_)    => "writer→reader schema resolution failed"

  /** The [[Throwable]] this failure wraps (its case's `cause` field), if it has one.
    * [[AvroFailureException]] reports it as its `getCause`.
    */
  def throwable: Option[Throwable] = this match
    case DecodeFailed(_, c)           => Some(c)
    case BinaryParseFailed(c)         => Some(c)
    case JsonParseFailed(c)           => Some(c)
    case SchemaResolutionFailed(_, c) => Some(c)
    case EncodeFailed(c)              => Some(c)
    case EncodeRefused(_, c)          => Some(c)
    case ResolveFailed(c)             => Some(c)
    case _                            => None

  /** Structural equality: the same case with the same arguments. A [[Throwable]] cause compares by
    * class and message — a codec or apache-avro throws a fresh exception per call, so two writes
    * refused for the same reason report equal failures (and equal rejections).
    */
  override def equals(other: Any): Boolean = other match
    case that: AvroFailure =>
      ordinal == that.ordinal && productIterator.corresponds(that.productIterator) {
        case (c: Throwable, d: Throwable) =>
          c.getClass == d.getClass && c.getMessage == d.getMessage
        case (x, y) => x == y
      }
    case _ => false

  override def hashCode: Int =
    (ordinal, productIterator.filterNot(_.isInstanceOf[Throwable]).toList).##

object AvroFailure:

  /** [[AvroFailure]]'s own structural equality (causes compared by class and message). Required for
    * `Eq[Chain[AvroFailure]]` to be summonable at specs2-`===` call sites.
    */
  given Eq[AvroFailure] = Eq.fromUniversalEquals

  /** A cause's message, or its `toString` (its class name) when it has none. */
  private def describe(c: Throwable): String = Option(c.getMessage).getOrElse(c.toString)

end AvroFailure

/** Carries an [[AvroFailure]] as a `Throwable`, so an effectful reader (e.g.
  * [[ConfluentWire.reader]] under a `MonadThrow[F]`) can `raiseError` the structured failure into
  * `F`'s error channel. The pure surface keeps returning `Either[AvroFailure, …]`; this is only the
  * bridge to an `F` that fails. The failure's [[AvroFailure.throwable]], if any, is the exception's
  * `getCause`.
  */
final class AvroFailureException(val failure: AvroFailure)
    extends RuntimeException(failure.message, failure.throwable.orNull)
