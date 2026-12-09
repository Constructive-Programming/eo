package dev.constructive.eo.avro

import dev.constructive.eo.data.{Conditional, ConditionalMode}
import org.apache.avro.Schema
import org.apache.avro.generic.IndexedRecord

/** Public write surface shared by the record-carried Avro optics [[AvroRecordPrism]] and
  * [[AvroRecordTraversal]] — the `.record` faces of [[AvroPrism]] / [[AvroTraversal]]: the
  * `IndexedRecord | Array[Byte] | String`-accepting `modify` / `transform` / `place` / `transfer` /
  * `create`, each returning `Conditional[AvroFailure, IndexedRecord]` — the rewritten record, or a
  * [[dev.constructive.eo.data.Rejection]] carrying every reason the write was refused. Byte and
  * `String` (Avro JSON) input is parsed first; a parse failure is a `BinaryParseFailed` /
  * `JsonParseFailed` rejection in either `ConditionalMode`.
  *
  * A deliberate copy of `dev.constructive.eo.circe.JsonOpticOps`'s surface. Each face takes its
  * focus, mode and reader schema from the cursor it flips; the three per-record hooks write the
  * single focus, and a multi-focus face overrides them. The trait threads the parse step uniformly.
  *
  * @param conditionalMode
  *   what a write that finds no focus returns: a rejection (`Strict`) or the input (`Lenient`)
  * @param rootSchema
  *   the reader schema used to decode `Array[Byte]` and `String` (Avro JSON wire format) inputs
  */
private[avro] trait AvroOpticOps[A](
    private[avro] val focus: AvroFocus[A],
    val conditionalMode: ConditionalMode,
    protected val rootSchema: Schema,
):

  // ---- Per-record hooks: the single focus, unless overridden ----------

  protected def writeRecord(record: IndexedRecord, f: A => Written[A]): Written[IndexedRecord] =
    focus.write(record, f, conditionalMode)

  protected def transformRecord(
      record: IndexedRecord,
      f: IndexedRecord => IndexedRecord,
  ): Written[IndexedRecord] =
    focus.transform(record, f, conditionalMode)

  protected def createRecord(record: IndexedRecord, a: A): Written[IndexedRecord] =
    focus.create(record, a, conditionalMode)

  // ---- Write surface --------------------------------------------------

  /** Decode each focus, apply `f`, re-encode in place. `f` may refuse by returning a rejection; a
    * plain `A => A` conforms. A refused, undecodable or (under `ConditionalMode.Strict`) missing
    * focus refuses the whole write; `Lenient` passes a missing one through. A refused encode is
    * [[AvroFailure.EncodeRefused]].
    */
  def modify(
      f: A => Conditional[AvroFailure, A]
  ): (IndexedRecord | Array[Byte] | String) => Conditional[AvroFailure, IndexedRecord] =
    parsed(writeRecord(_, f))

  /** Apply `f` to the raw `IndexedRecord` at the focused position (no decode / encode through the
    * codec layer). Same parse / miss behaviour as [[modify]]; a focus that is not a record is a
    * miss.
    */
  def transform(
      f: IndexedRecord => IndexedRecord
  ): (IndexedRecord | Array[Byte] | String) => Conditional[AvroFailure, IndexedRecord] =
    parsed(transformRecord(_, f))

  /** Replace each focus with the encoding of `a`. A partial put: it writes where the focus reads,
    * so it is `modify(_ => a)` — a focus that does not decode refuses with `DecodeFailed`. To write
    * over whatever is there, use [[create]].
    */
  def place(
      a: A
  ): (IndexedRecord | Array[Byte] | String) => Conditional[AvroFailure, IndexedRecord] =
    modify(_ => a)

  /** [[place]] from a foreign source: replace each focus with the encoding of `f(c)`. */
  def transfer[C](f: C => A): (IndexedRecord | Array[Byte] | String) => C => Conditional[
    AvroFailure,
    IndexedRecord,
  ] = input => c => place(f(c))(input)

  /** Write the encoding of `a` at each focus's address, whatever is there: the old focus is never
    * decoded, so this also overwrites one that does not decode (and pays for no decode). The path
    * must still be there — a missing one follows the [[conditionalMode]].
    */
  def create(
      a: A
  ): (IndexedRecord | Array[Byte] | String) => Conditional[AvroFailure, IndexedRecord] = parsed(
    createRecord(_, a)
  )

  /** Parse the input under [[rootSchema]], then run `write` on the record; a parse failure refuses
    * with `BinaryParseFailed` / `JsonParseFailed`. Inline, so `write` is not a second closure.
    */
  private inline def parsed(
      inline write: IndexedRecord => Written[IndexedRecord]
  ): (IndexedRecord | Array[Byte] | String) => Conditional[AvroFailure, IndexedRecord] =
    input => Conditional.rebuildWith(AvroCodec.parseInput(input, rootSchema))(write)

end AvroOpticOps
