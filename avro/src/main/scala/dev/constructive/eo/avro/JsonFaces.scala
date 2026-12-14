package dev.constructive.eo
package avro

import org.apache.avro.Schema
import org.apache.avro.generic.IndexedRecord

import data.{Affine, Conditional, MultiFocus, PSVec}
import optics.{Getter, MendTearPrism, Optic, Prism}

/** What the circe and jsoniter bridges (`AvroJson`, `AvroJsoniter`) share: the structural walk to
  * the JSON carrier `J`, and the diagonals and read optics built on it.
  */
trait JsonBridge[J]:

  /** The structural walk of an Avro generic record into a `J` document. Allocates no typed case
    * class; field order is the schema's field declaration order.
    * @group base
    */
  def avroToJson(record: IndexedRecord): J

  /** [[avroToJson]] generalised to any Avro generic runtime value. */
  private[avro] def valueToJson(value: Any): J

  /** The fundamental codec diagonal: tear an Avro '''generic runtime value''' into a typed `A` via
    * the codec's decode; a miss surrenders the '''structural `J` view''' of the value instead of
    * the raw input, so a payload that is valid Avro but not a valid `A` still lands somewhere
    * inspectable. The mend renders any generic value back the same way. The other diagonals are
    * this one with their '''input''' slots pre-composed via `MendTearPrism.tearFrom` / `mendFrom`.
    * @group diagonal
    */
  def valuePrism[A](using codec: AvroCodec[A]): MendTearPrism[Any, J, A, Any] =
    Prism.pPrism[Any, J, A, Any](
      value => codec.decodeEither(value).left.map(_ => valueToJson(value)),
      valueToJson,
    )

  /** Typed-both-ways byte diagonal: tear Avro '''payload bytes''' into a typed `A`, mend `A` out as
    * `J` through the codec's encode, so `modify(f: A => A)` works in one hop. A value the codec
    * refuses to encode is a rejection ([[AvroFailure.EncodeFailed]]); a tear miss is the structural
    * `J` view, as for [[valuePrism]]. Same parse contract as [[bytesToJson]] (position-based under
    * `codec.schema`, no writer/reader resolution).
    * @group diagonal
    */
  def bytesPrism[A](using
      codec: AvroCodec[A]
  ): MendTearPrism[AvroBytes, Conditional[AvroFailure, J], A, A] =
    AvroCodec.diagonal(AvroBinaryCursor.leaves.parser(codec.schema), valueToJson)

  /** The read optic: [[avroToJson]] composed onto a bytes → record read — a total `Getter` from
    * Avro payload bytes to a `J` document.
    *
    * The `schema` must be the exact writer schema the bytes were encoded under: the parse is
    * position-based and does no writer/reader resolution, so a mismatched schema silently misreads.
    * For a mixed-schema stream, resolve writer → reader first (e.g. `ConfluentWire.recordReader` /
    * `ConfluentWire.resolvingBytes`) and walk the resolved record / bytes.
    * @group optic
    */
  def bytesToJson(schema: Schema): Getter[AvroBytes, J] =
    new Getter(AvroBinaryCursor.records.parser(schema)).andThen(new Getter(avroToJson))

  /** Focus-as-JSON terminal: render a typed focus as a '''standalone `J` document''' through the
    * codec's encode and the structural walk. Compose it after any drilled optic to read just the
    * focused value, e.g. `codecPrism[Person].field(_.address).andThen(render[Address])`. A value
    * the codec refuses to encode reads as that refusal ([[AvroFailure.EncodeFailed]]). For the
    * whole-document face (drilled writes included) use the `.json` extension instead.
    * @group optic
    */
  def render[A](using AvroCodec[A]): Getter[A, Conditional[AvroFailure, J]] =
    new Getter(a =>
      AvroCodec.encodeOrReject(a).map(v => valueToJson(AvroCodec.AvroNull.toDatum(v)))
    )

end JsonBridge

/** The faces both bridges install as extensions, generic in the JSON carrier `J`. */
private[avro] object JsonFaces:

  /** The `.json` face of an [[AvroPrism]]: its `.record` face, Avro bytes in, `J` out. */
  def prism[A, J](p: AvroPrism[A])(render: IndexedRecord => J): AvroBytesOptic[J, A, Affine] =
    Optic
      .outerProfunctor[A, Written[A], Affine]
      .dimap(p.record)(AvroBinaryCursor.records.parser(p.rootSchemaCached))(_.map(render))

  /** The `.json` face of an [[AvroTraversal]]: the byte face, the spliced document rendered. */
  def traversal[A, J](t: AvroTraversal[A])(
      bytesToJson: Schema => Getter[AvroBytes, J]
  ): AvroBytesOptic[J, A, MultiFocus[PSVec]] =
    val render = bytesToJson(t.rootSchemaCached)
    Optic
      .outerProfunctor[A, Written[A], MultiFocus[PSVec]]
      .dimap(t)(identity[AvroBytes])(_.map(render.get))

  /** The `.avro` face of a drilled JSON cursor: re-focus it on its raw subtree (`raw`, of carrier
    * `R`) and convert subtree ↔ Avro binary under `schema`. `Fst[X]` is the cursor's own miss, or
    * the rejection of a subtree that is not a value of the schema (`parse`); `Snd[X]` (`W`) is the
    * cursor's own writer, so a write splices the rendered (`render`) value back without re-walking.
    */
  final class SubtreeFace[J, E, R, W](
      raw: Optic[J, Conditional[E, J], R, Conditional[E, R], Affine] {
        type X = (Conditional[E, J], W)
      },
      schema: Schema,
      parse: R => Written[Any],
      render: Any => R,
  ) extends Optic[
        J,
        Conditional[E | AvroFailure, J],
        AvroBytes,
        Conditional[E | AvroFailure, AvroBytes],
        Affine
      ]:

    type X = (Conditional[E | AvroFailure, J], W)

    def to(json: J): Affine[X, AvroBytes] =
      raw.to(json) match
        case m: Affine.Miss[raw.X @unchecked]              => new Affine.Miss[X](m.fst)
        case h: Affine.Hit[raw.X @unchecked, R @unchecked] =>
          // explicit: `Conditional[AvroFailure, Any]` is `Any`-wide, so `.fold` infers `E = Any`
          Conditional.fold[AvroFailure, Any](AvroCodec.nonNull(parse(h.b)))(
            es => new Affine.Miss[X](Conditional.rejectAll(es)),
            value =>
              new Affine.Hit[X, AvroBytes](h.snd, AvroBinaryCursor.writeDatum(value, schema)),
          )

    def from(
        aff: Affine[X, Conditional[E | AvroFailure, AvroBytes]]
    ): Conditional[E | AvroFailure, J] =
      aff.fold(
        identity,
        (at, b) =>
          Conditional.rebuildWith(b)(bytes =>
            Conditional.rebuildWith(
              AvroCodec.nonNull(AvroBinaryCursor.leaves.parseOrReject(bytes, schema))
            )(value =>
              raw.from(
                new Affine.Hit[raw.X, Conditional[E, R]](
                  at,
                  render(AvroCodec.AvroNull.toDatum(value))
                )
              )
            )
          ),
      )

  end SubtreeFace

end JsonFaces
