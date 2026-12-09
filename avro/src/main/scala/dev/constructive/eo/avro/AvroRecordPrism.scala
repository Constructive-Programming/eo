package dev.constructive.eo.avro

import cats.data.{Chain, Ior}
import dev.constructive.eo.data.{Affine, Conditional, ConditionalMode}
import dev.constructive.eo.optics.Optic
import org.apache.avro.Schema
import org.apache.avro.generic.IndexedRecord

/** The `org.apache.avro.generic.IndexedRecord`-carried face of an [[AvroPrism]], whose writes can
  * be refused — reachable ONLY through [[AvroPrism.record]], never constructed directly:
  *
  * {{{
  *   AvroRecordPrism[A] <: Optic[IndexedRecord, Conditional[AvroFailure, IndexedRecord], A,
  *                               Conditional[AvroFailure, A], Affine]
  *   type X = (Conditional[AvroFailure, IndexedRecord], A => Conditional[AvroFailure, IndexedRecord])
  * }}}
  *
  * '''An Optional, not a Prism.''' A drilled record focus lives INSIDE a record, so rebuilding the
  * record needs the siblings — which a `Prism`'s `from(reverseGet)` cannot see (it gets the focus
  * alone). Carrying the source on the `Affine` seam fixes that at the carrier level: `to` captures
  * a writer over the walk it already did, and `from(Hit)` applies it — so `.modify` / `.replace`
  * preserve siblings whether called directly, upcast to `Optic[…, Affine]`, or composed via
  * `andThen` (the composite threads the writer end-to-end). Same carrier and law story as the byte
  * face; only the root full-cover prism is also a lawful Prism, and [[reverseGet]] stays for it.
  *
  * '''When a write is refused.''' A write returns the rewritten record itself on success (no
  * wrapper), or a [[dev.constructive.eo.data.Rejection]] listing [[AvroFailure]]s: the path does
  * not resolve (under `ConditionalMode.Strict`, the default; `ConditionalMode.Lenient` returns the
  * input instead), the focus is there but does not decode (`DecodeFailed`, in either mode), the
  * codec refuses the new value (`EncodeRefused`, in either mode), the caller's function refuses, or
  * a byte / `String` input does not parse. The mode is inherited from the [[AvroPrism]] this face
  * came from; [[withConditionalMode]] picks the other.
  *
  * The member surface (via `AvroOpticOps`) — `modify` / `transform` / `place` / `transfer` /
  * `create` — accepts `IndexedRecord | Array[Byte] | String` (where `String` is the Avro JSON wire
  * format). `place` is a partial put (it writes where the focus decodes); `create` writes at the
  * path whatever is there. Reads stay `Ior`-bearing: [[get]] accumulates `Chain[AvroFailure]`.
  *
  * Drilling (`.field` / `.fields` / `.union` / `.at` / `.each` / Dynamic selection) lives on
  * [[AvroPrism]] alone — drill there, then flip with `.record` at the end. One drilling mechanism,
  * two carriers.
  *
  * '''Laws & preconditions.''' A lawful fallible optic (`ConditionalWriteLaws`, through its own
  * `modify` / `place`) in either mode, with no round trip assumed: the codec may be lossy or
  * asymmetric. A `Rejection` is never a legitimate record or focus: success and refusal are told
  * apart by one type test.
  */
final class AvroRecordPrism[A] private[avro] (
    private[avro] val focus: AvroFocus[A],
    private[avro] val rootSchemaCached: Schema,
    final val conditionalMode: ConditionalMode,
) extends Optic[
      IndexedRecord,
      Conditional[AvroFailure, IndexedRecord],
      A,
      Conditional[AvroFailure, A],
      Affine,
    ],
      AvroOpticOps[A]:

  /** Structural leftover: `Fst[X]` is the miss's pass-through (the source when lenient, a rejection
    * when strict or when the focus does not decode), `Snd[X]` the single-walk writer captured by
    * [[to]].
    */
  type X = AvroFocus.Seam[A]

  override protected def rootSchema: Schema = rootSchemaCached

  // ---- Abstract Optic members ---------------------------------------

  /** Navigate + decode the focus in one walk; a `Hit` carries the writer that walk captured. */
  def to(record: IndexedRecord): Affine[X, A] = focus.navigateForWrite(record, conditionalMode)

  /** Apply the captured writer to the new focus, unless it is already a rejection, which is
    * returned as is; a `Miss` returns its pass-through.
    */
  def from(aff: Affine[X, Conditional[AvroFailure, A]]): Conditional[AvroFailure, IndexedRecord] =
    aff.fold(identity, (write, b) => Conditional.rebuildWith(b)(write))

  /** This face with another [[dev.constructive.eo.data.ConditionalMode]]; same path and codec. */
  def withConditionalMode(mode: ConditionalMode): AvroRecordPrism[A] =
    new AvroRecordPrism[A](focus, rootSchemaCached, mode)

  // ---- Read surface --------------------------------------------------

  /** Decode the focused value, threading parse failures (for `Array[Byte]` input) and walk failures
    * through the Ior channel.
    */
  def get(input: IndexedRecord | Array[Byte] | String): Ior[Chain[AvroFailure], A] =
    AvroCodec.parseInputIor(input, rootSchemaCached).flatMap(focus.readIor)

  /** Encode `a` standalone into the codec's `IndexedRecord` payload — [[AvroFailure.EncodeRefused]]
    * when the codec refuses, [[AvroFailure.NotARecord]] when its encoding is not a record. Lawful
    * only for the ROOT full-cover prism (a real `Prism.reverseGet`); on a drilled prism it cannot
    * restore siblings, which is exactly why the Optic seam carries the source instead of calling
    * this.
    */
  def reverseGet(a: A): Conditional[AvroFailure, IndexedRecord] =
    Conditional.rebuildWith(focus.encode(a)) {
      case rec: IndexedRecord => rec
      case _                  => Conditional.reject(AvroFailure.NotARecord(focus.terminalStep))
    }

  // ---- AvroOpticOps wiring -------------------------------------------

  override protected def writeRecord(
      record: IndexedRecord,
      f: A => Written[A],
  ): Written[IndexedRecord] =
    focus.write(record, f, conditionalMode)

  override protected def transformRecord(
      record: IndexedRecord,
      f: IndexedRecord => IndexedRecord,
  ): Written[IndexedRecord] =
    focus.transform(record, f, conditionalMode)

  override protected def createRecord(record: IndexedRecord, a: A): Written[IndexedRecord] =
    focus.create(record, a, conditionalMode)

end AvroRecordPrism
