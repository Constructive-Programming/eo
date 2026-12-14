package dev.constructive.eo.avro.vulcan

import _root_.vulcan.{AvroError, Codec as VCodec}
import cats.data.NonEmptyChain
import dev.constructive.eo.avro.AvroCodec
import dev.constructive.eo.data.Conditional
import org.apache.avro.Schema

/** vulcan → eo bridge: derive an [[AvroCodec]] from a `vulcan.Codec` (issue #73).
  *
  * Every typed entry point in eo-avro — `codecPrism[A]`, `AvroPrism.field` / `widenPath*`,
  * `AvroTraversal`, the `AvroJson` diagonals — is keyed on eo's own [[AvroCodec]] evidence. A
  * codebase whose codecs are vulcan gets in through this bridge instead of hand-writing the same
  * four-line adapter per use site:
  *
  * {{{
  * import dev.constructive.eo.avro.vulcan.given   // every vulcan.Codec[A] now serves as AvroCodec[A]
  *
  * val p = codecPrism[ClickInfo].field(_.entities) // summons through the bridge
  * }}}
  *
  * The bridge comes in two shapes. `codec(schema)` is total: the schema is in hand, there is
  * nothing to resolve. `codec(using)` resolves the schema from the codec and can fail, so it
  * returns `Either[Exception, AvroCodec[A]]`. The opt-in given below is the one site with no
  * failure channel — a summon must produce a codec — so a schema that will not resolve fails
  * eagerly, at the given site.
  *
  * Error mapping — vulcan is `Either`-typed; eo's `AvroCodec` is `Conditional` / `Either`-typed:
  *   - schema resolution: `Left` from `codec(using)`; impossible for `codec(schema)`; eager at the
  *     given site for the given (see above).
  *   - `encode` errors surface as a [[dev.constructive.eo.data.Rejection]] carrying
  *     `AvroError.throwable` — nothing throws, and an optic writing through the codec refuses the
  *     write with `AvroFailure.EncodeRefused`.
  *   - `decode` errors surface as `Left` via `AvroError.throwable`, matching [[AvroCodec]]'s
  *     structured-failure convention.
  *
  * vulcan rides on `eo-avro` as an `Optional` dependency (the `AvroJson` / circe pattern): this
  * sub-package's API surface names `vulcan.Codec`, so any caller already depends on vulcan directly
  * — `Optional` keeps it off downstream classpaths, and avro-only users never load these
  * classfiles.
  */
object AvroVulcan:

  /** Bridge `c` under an EXPLICIT schema — the total form: nothing is resolved, so nothing can fail
    * at construction. Use when the schema is already in hand (a parsed `.avsc`, a registry lookup,
    * the filer's own maintained schema).
    */
  def codec[A](schema: Schema)(using c: VCodec[A]): AvroCodec[A] =
    val v = c
    val s = schema
    new AvroCodec[A]:
      val schema: Schema = s
      def encode(a: A): Conditional[Throwable, Any] =
        v.encode(a).fold(e => Conditional.reject(e.throwable), AvroCodec.nonNull)
      def decodeEither(any: Any): Either[Throwable, A] =
        v.decode(AvroCodec.AvroNull.toDatum(any), schema).left.map(_.throwable)

  /** Bridge the in-scope `vulcan.Codec[A]`, resolving its schema — `Left` (vulcan's own error, as
    * an [[Exception]]) when the schema will not resolve. The schema-resolved codec is returned
    * whole; nothing throws.
    */
  def codec[A](using c: VCodec[A]): Either[Exception, AvroCodec[A]] =
    c.schema
      .fold(
        e =>
          Left(e.throwable match
            case ex: Exception => ex
            case other         => IllegalStateException("vulcan schema resolution failed", other),
          ),
        schema => Right(codec(schema))
      )

  /** The derived whole-record builder (issue #95): `A ⇒ GenericData.Record`, leaf by leaf, at
    * hand-built cost with zero hand-maintained lines.
    *
    * The macro walks `A`'s case fields at COMPILE time; construction resolves every case field's
    * schema slot by NAME (all-or-nothing, issue #105's doctrine) and validates every arm against
    * the schema it writes into — so [[WholeRecordBuilder.toRecord]] is pure positional puts. This
    * is the positional-over-held-leaf-codecs builder the issue filer benchmarked and rejected, with
    * the missing piece: it RECURSES into nested case classes (each sub-record built by the same
    * rule against its own schema) instead of re-entering `Codec[Sub].encode` — the composition
    * their prototype kept paying per sub-record, which is what cost them the 7.5x time / 16.9x
    * allocation regression on the real nested ClickInfo.
    *
    * Per-field arms, classified from the case-class shape at expansion:
    *   - Boolean / Int / Long / Float / Double / String → the value itself (the Avro datum);
    *   - nested case class → a sub-record level (recursive; self-recursive types resolve through
    *     the runtime level chain, so recursive case classes terminate);
    *   - `Option[X]` → `None` puts null exactly as vulcan's `OptionCodec`, `Some(v)` recurses;
    *   - everything else (enums, bytes, logical types, collections, sums, value classes) → the
    *     field type's own `vulcan.Codec`, summoned HERE — a missing leaf codec is a compile error
    *     pointing at the field.
    *
    * Construction is TOTAL: every way assembly can fail comes back as the [[Exception]] half,
    * naming the field and the record, before any record is built — a case field naming no schema
    * column (computed/derived schema columns are fine and keep their in-record default), two case
    * fields claiming one column, an arm disagreeing with its schema field's shape, or the codec's
    * schema itself refusing to resolve. Hold the builder in a `val` / `given`: construction is the
    * once-cost, `toRecord` is the hot path.
    *
    * Wire-compatible with [[codec]]'s encode on the fields the case class holds; the one documented
    * difference is schema-only columns (see [[WholeRecordBuilder]]). The common install:
    *
    * {{{
    *   val clickBuilder = AvroVulcan.recordBuilder[ClickInfo]   // Exception | WholeRecordBuilder
    *   given AvroCodec[ClickInfo] = clickBuilder.fold(e => throw e, _.asAvroCodec)
    * }}}
    */
  inline def recordBuilder[A](using c: VCodec[A]): Exception | WholeRecordBuilder[A] =
    ${ RecordBuilderMacro.builderImpl[A]('c) }

/** `import dev.constructive.eo.avro.vulcan.given` makes every in-scope `vulcan.Codec[A]` usable
  * wherever eo demands `AvroCodec[A]` evidence. Opt-in by import — don't combine with
  * kindlings-derived `AvroCodec` givens for the same `A` in one scope, or the summon turns
  * ambiguous. A given must produce its value, so a schema that will not resolve fails HERE — prefer
  * the explicit [[AvroVulcan.codec]] forms where an `Either` can be surfaced.
  */
given vulcanAvroCodec[A](using VCodec[A]): AvroCodec[A] =
  AvroVulcan.codec[A].fold(e => throw e, identity)

extension [A](codec: AvroCodec[A])

  /** `codec` as a `vulcan.Codec[A]` (issue #211), the eo → vulcan direction of [[AvroVulcan]]: for
    * vulcan records, fs2-kafka serdes or anything else that demands a vulcan codec.
    *
    * Avro's null leaves as apache-avro's `null` ([[AvroCodec.AvroNull.toDatum]]); a refused encode
    * or a failed decode becomes a `Left(AvroError)` whose message joins every failure's message
    * (its `toString` when the message is `null`). vulcan's `AvroError` takes no cause, so the
    * original `Throwable`s are lost. The datum vulcan hands `decode` passes through unchanged,
    * `null` for Avro's null. Explicit, not a given: a reverse given beside [[vulcanAvroCodec]]
    * would turn every summon into a round trip through both bridges.
    */
  def asVulcan: VCodec[A] =
    VCodec.instance[Any, A](
      Right(codec.schema),
      a =>
        codec.encode(a).fold(es => Left(avroError(es)), v => Right(AvroCodec.AvroNull.toDatum(v))),
      (datum, _) => codec.decodeEither(datum).left.map(e => avroError(NonEmptyChain.one(e)))
    )

private def avroError(failures: NonEmptyChain[Throwable]): AvroError =
  AvroError(failures.iterator.map(e => Option(e.getMessage).getOrElse(e.toString)).mkString("; "))
