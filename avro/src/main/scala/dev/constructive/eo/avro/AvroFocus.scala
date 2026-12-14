package dev.constructive.eo
package avro

import scala.annotation.tailrec
import scala.util.control.NonFatal

import cats.data.{Chain, Ior, NonEmptyChain}
import org.apache.avro.Schema
import org.apache.avro.generic.{GenericData, IndexedRecord}

import data.{Affine, Conditional, ConditionalMode}

/** Focus on a value of type `A` somewhere inside an Avro [[IndexedRecord]]. Mirrors
  * `circe.JsonFocus` for the Avro carrier. Storage decomposition along two axes:
  *
  *   1. Where the focus lives — at a leaf reached by a path (Leaf), or as a NamedTuple assembled
  *      from selected fields under a parent record (Fields).
  *   2. Single- vs multi-focus — applied once at the root ([[AvroPrism]]) or per-element after a
  *      prefix walk ([[AvroTraversal]]).
  *
  * Each focus exposes the optic seam ([[navigateForWrite]]), three fused writes returning
  * `Conditional[AvroFailure, IndexedRecord]` (a miss settles per
  * [[dev.constructive.eo.data.ConditionalMode]]; a focus that does not decode refuses in either
  * mode; a refused encode is [[AvroFailure.EncodeRefused]]) and one read.
  *
  * @param path
  *   the storage path: the focus itself for a Leaf, the parent record for Fields
  * @param codec
  *   codec for `A`: the user's `AvroCodec[A]` for a Leaf, the synthesised NamedTuple codec for
  *   Fields
  */
sealed abstract private[avro] class AvroFocus[A](
    private[avro] val path: Array[PathStep],
    private[avro] val codec: AvroCodec[A],
):

  /** Terminal path step — used by failure surfaces. `PathStep.Field("")` for root-level focuses. */
  private[avro] def terminalStep: PathStep = AvroWalk.terminalOf(path)

  /** The probe a `.field` step hands the field-name resolution: `declIdx`'s schema field name in a
    * parent schema, from this focus's codec ([[AvroProbe.fieldName]]).
    */
  final private[avro] def fieldProbe(
      fieldCodec: AvroCodec[?],
      slots: => Option[AvroProbe.Slots[A]],
      declIdx: Int,
  ): Schema => Option[String] =
    parent => AvroProbe.fieldName(codec, fieldCodec, slots, declIdx, parent)

  /** The codec's encode, a refusal reported as [[AvroFailure.EncodeRefused]] at the terminal step.
    *
    * CODEC BOUNDARY, the optics' one catch around a user codec: a codec written against the 1.x SPI
    * (`def encode(a: A): Any`, which still overrides, since `Conditional[Throwable, Any]` is
    * bounded below by `Any`) refuses by throwing; its throw is the same `EncodeRefused` a returned
    * rejection gives, never an exception out of a write.
    */
  final private[avro] def encode(a: A): Written[Any] =
    AvroFocus.refusedAt(terminalStep)(
      try AvroCodec.nonNull(codec.encode(a))
      catch case NonFatal(t) => Conditional.reject(t)
    )

  /** Read counterpart of the writes — decode → `Ior.Right(a)` or `Ior.Left(chain)`. */
  final protected def decodeOrLeft(cur: Any): Ior[Chain[AvroFailure], A] =
    codec.decodeEither(cur) match
      case Right(a) => Ior.Right(a)
      case Left(t)  => Ior.Left(Chain.one(AvroFailure.DecodeFailed(terminalStep, t)))

  /** The optic seam at a walked focus `cur`: a success is a hit carrying `writer`; a decode failure
    * is a miss whose pass-through is the `DecodeFailed` rejection in EITHER mode — the focus is
    * there but does not read (`ConditionalMode` governs absence only).
    */
  final protected inline def decodeHit(cur: Any)(
      inline writer: A => Written[IndexedRecord]
  ): Affine[AvroFocus.Seam[A], A] =
    codec.decodeEither(cur) match
      case Left(t) =>
        new Affine.Miss[AvroFocus.Seam[A]](
          Conditional.reject(AvroFailure.DecodeFailed(terminalStep, t))
        )
      case Right(a) => new Affine.Hit[AvroFocus.Seam[A], A](writer, a)

  /** The terminal step of a fused write: decode `cur`, apply `f` (which may refuse), write back
    * with `put`. A decode failure is a rejection in either mode.
    */
  final protected inline def decodeWrite(cur: Any, f: AvroFocus.Rewrite[A])(
      inline put: A => Written[IndexedRecord]
  ): Written[IndexedRecord] =
    codec.decodeEither(cur) match
      case Right(a) => Conditional.rebuildWith(f(a))(b => put(b))
      case Left(t)  => Conditional.reject(AvroFailure.DecodeFailed(terminalStep, t))

  /** Navigate + decode the focus in ONE walk, and capture a writer that places a new focus back
    * WITHOUT walking again — the writer closes over the walk this call already did (parents for a
    * Leaf, resolved parent + walk for a Fields). Backs [[AvroRecordPrism]]'s `Affine` `to`/`from`
    * seam so a generic/composed `modify` is a single tree walk, mirroring how the byte face
    * captures a `BinarySpan`.
    *
    * A navigation failure is a `Miss` settled per `mode` (the source when lenient, the reason as a
    * rejection when strict); a decode failure is a `Miss` carrying its `DecodeFailed` rejection in
    * either mode. The writer returns the rebuilt record, or [[AvroFailure.EncodeRefused]] when the
    * codec refuses the new focus.
    */
  def navigateForWrite(record: IndexedRecord, mode: ConditionalMode): Affine[AvroFocus.Seam[A], A]

  /** Decode the focus, apply `f` (which may refuse), re-encode in place — one fused walk. */
  def write(
      record: IndexedRecord,
      f: AvroFocus.Rewrite[A],
      mode: ConditionalMode
  ): Written[IndexedRecord]

  /** Rewrite the raw record at the focus — no decode through the codec. */
  def transform(
      record: IndexedRecord,
      f: IndexedRecord => IndexedRecord,
      mode: ConditionalMode,
  ): Written[IndexedRecord]

  /** Overwrite whatever is at the focus's address with the encoding of `a` — no decode of the old
    * focus, so it also writes over one that does not read.
    */
  def create(record: IndexedRecord, a: A, mode: ConditionalMode): Written[IndexedRecord]

  def readIor(record: IndexedRecord): Ior[Chain[AvroFailure], A]

end AvroFocus

private[avro] object AvroFocus:

  /** The `Affine` leftover of a record focus: the miss's pass-through (`Fst`) and the single-walk
    * writer (`Snd`).
    */
  type Seam[A] = (Written[IndexedRecord], A => Written[IndexedRecord])

  /** A caller's write function: the new focus, or a refusal. */
  type Rewrite[A] = A => Written[A]

  /** Whether `failure` refuses a write in `mode`. `ConditionalMode` governs absence only — a path
    * that is not there, a value of another shape, an untaken union branch — so those refuse only
    * when strict; anything else (bytes that do not parse, a step the byte face cannot locate)
    * refuses in either mode.
    */
  def refuses(failure: AvroFailure, mode: ConditionalMode): Boolean =
    mode == ConditionalMode.Strict || (failure match
      case _: (AvroFailure.PathMissing | AvroFailure.NotARecord | AvroFailure.NotAnArray |
            AvroFailure.IndexOutOfRange | AvroFailure.UnionResolutionFailed) =>
        false
      case _ => true)

  /** A codec's refusal (its throwables) as [[AvroFailure.EncodeRefused]] at `step`. */
  def refusedAt[T](step: PathStep)(c: Conditional[Throwable, T]): Written[T] =
    c.fold(es => Conditional.rejectAll(es.map(AvroFailure.EncodeRefused(step, _))), identity)

  /** What a miss writes: the reason as a rejection when it [[refuses]], else `source` itself (no
    * failure chain is built then).
    */
  def settle[S](source: S, failure: AvroFailure, mode: ConditionalMode): Written[S] =
    if refuses(failure, mode) then Conditional.reject(failure) else source

  /** [[settle]] for several failures (the missing fields of a `.fields` cover). */
  def settleAll[S](
      source: S,
      failures: NonEmptyChain[AvroFailure],
      mode: ConditionalMode
  ): Written[S] =
    if mode == ConditionalMode.Strict then Conditional.rejectAll(failures) else source

  /** A navigation failure as the seam's `Miss`: its pass-through is what [[settle]] writes. */
  def missAt[A](
      record: IndexedRecord,
      failure: AvroFailure,
      mode: ConditionalMode
  ): Affine[Seam[A], A] =
    new Affine.Miss[Seam[A]](settle(record, failure, mode))

  /** The seam's rebuild: a `Hit` applies its captured writer to the new focus unless that focus is
    * already a rejection, returned as is; a `Miss` returns its pass-through.
    */
  def rebuild[A](aff: Affine[Seam[A], Written[A]]): Written[IndexedRecord] =
    aff.fold(identity, (write, b) => Conditional.rebuildWith(b)(write))

  /** Single-leaf focus — reaches `A` via `path` and reads / writes through the user-supplied
    * [[AvroCodec]]. Powers root-level [[AvroPrism]]s and per-element steps of `AvroTraversal[A]`.
    */
  final class Leaf[A] private[avro] (path: Array[PathStep], codec: AvroCodec[A])
      extends AvroFocus[A](path, codec):

    /** Splice an encoded focus back up the walk. At the root the encoding IS the record: a codec
      * whose encoding is not a record cannot be written there.
      */
    private def rebuild(walked: AvroWalk.WalkRes, encoded: Any): Written[IndexedRecord] =
      if path.length != 0 then
        // the value leaves eo here: into a record apache-avro will read
        AvroWalk.rebuildRecordArr(
          walked.parents,
          walked.parentsLen,
          path,
          AvroCodec.AvroNull.toDatum(encoded),
        )
      else
        encoded match
          case rec: IndexedRecord => rec
          case _                  => Conditional.reject(AvroFailure.NotARecord(terminalStep))

    /** Encode `b` and splice it back up `walked`. */
    private def put(walked: AvroWalk.WalkRes)(b: A): Written[IndexedRecord] =
      Conditional.rebuildWith(encode(b))(rebuild(walked, _))

    /** Walk `path`, then write with `hit`; a walk failure settles per `mode`. */
    private inline def walked(record: IndexedRecord, mode: ConditionalMode)(
        inline hit: AvroWalk.WalkRes => Written[IndexedRecord]
    ): Written[IndexedRecord] =
      AvroWalk.walkPathArr(record, path) match
        case Left(failure) => settle(record, failure, mode)
        case Right(w)      => hit(w)

    def navigateForWrite(record: IndexedRecord, mode: ConditionalMode): Affine[Seam[A], A] =
      AvroWalk.walkPathArr(record, path) match
        case Left(failure) => missAt(record, failure, mode)
        case Right(w)      => decodeHit(w.cur)(put(w))

    def write(record: IndexedRecord, f: Rewrite[A], mode: ConditionalMode): Written[IndexedRecord] =
      walked(record, mode)(w => decodeWrite(w.cur, f)(put(w)))

    def transform(
        record: IndexedRecord,
        f: IndexedRecord => IndexedRecord,
        mode: ConditionalMode,
    ): Written[IndexedRecord] =
      walked(record, mode) { w =>
        w.cur match
          case asRecord: IndexedRecord => rebuild(w, f(asRecord))
          case _                       => settle(record, AvroFailure.NotARecord(terminalStep), mode)
      }

    def create(record: IndexedRecord, a: A, mode: ConditionalMode): Written[IndexedRecord] =
      walked(record, mode)(put(_)(a))

    def readIor(record: IndexedRecord): Ior[Chain[AvroFailure], A] =
      AvroWalk.walkPathArr(record, path) match
        case Left(failure) => Ior.Left(Chain.one(failure))
        case Right(w)      => decodeOrLeft(w.cur)

  end Leaf

  /** Multi-field focus — reaches a parent record via `path`, then assembles a NamedTuple `A` from
    * `fieldNames`. All-or-nothing: a partial read accumulates one `PathMissing` per missing field
    * (every one in a strict rejection) and no write lands.
    *
    * `fieldNames` are the resolved PARENT-record schema names, in selector order (issue #35). The
    * NT side is addressed by POSITION (selector index → NT schema field position), never by name,
    * so the parent and NT namespaces are free to differ — a snake_case parent with a
    * kindlings-identity NT codec, a vulcan-override parent, etc. — without a name collision or an
    * NPE.
    */
  final class Fields[A] private[avro] (
      path: Array[PathStep],
      private[avro] val fieldNames: Array[String],
      codec: AvroCodec[A],
  ) extends AvroFocus[A](path, codec):

    /** NT's schema. Addressed positionally (selector index i → `ntSchema.getFields.get(i)`); its
      * field NAMES need not match the parent's (issue #35).
      */
    private val ntSchema: Schema = codec.schema

    /** Overlay the NT fields of `b` BY NAME onto the resolved `parent` (writeFields) and rebuild
      * through the captured walk — one walk total.
      */
    private def put(parent: IndexedRecord, walked: AvroWalk.WalkRes)(b: A): Written[IndexedRecord] =
      Conditional.rebuildWith(writeFields(parent, b))(rebuild(_, walked))

    /** Walk to the parent, then write with `hit`; a walk failure settles per `mode`. */
    private inline def atParent(record: IndexedRecord, mode: ConditionalMode)(
        inline hit: (IndexedRecord, AvroWalk.WalkRes) => Written[IndexedRecord]
    ): Written[IndexedRecord] =
      walkParent(record) match
        case Left(failure)      => settle(record, failure, mode)
        case Right((parent, w)) => hit(parent, w)

    def navigateForWrite(record: IndexedRecord, mode: ConditionalMode): Affine[Seam[A], A] =
      walkParent(record) match
        case Left(failure)      => missAt(record, failure, mode)
        case Right((parent, w)) =>
          readFields(parent) match
            case Left(failures) => new Affine.Miss[Seam[A]](settleAll(record, failures, mode))
            case Right(sub)     => decodeHit(sub)(put(parent, w))

    def write(record: IndexedRecord, f: Rewrite[A], mode: ConditionalMode): Written[IndexedRecord] =
      atParent(record, mode) { (parent, w) =>
        readFields(parent) match
          case Left(failures) => settleAll(record, failures, mode)
          case Right(sub)     => decodeWrite(sub, f)(put(parent, w))
      }

    def transform(
        record: IndexedRecord,
        f: IndexedRecord => IndexedRecord,
        mode: ConditionalMode,
    ): Written[IndexedRecord] =
      atParent(record, mode)((parent, w) =>
        rebuild(overlayFields(parent, f(buildSubRecord(parent))), w)
      )

    /** Writes over selected fields that do not decode, but needs every one of them there: a missing
      * one settles per `mode`, as for [[write]] (the overlay would drop it silently).
      */
    def create(record: IndexedRecord, a: A, mode: ConditionalMode): Written[IndexedRecord] =
      atParent(record, mode) { (parent, w) =>
        NonEmptyChain.fromChain(project(parent, null)) match
          case Some(failures) => settleAll(record, failures, mode)
          case None           => put(parent, w)(a)
      }

    def readIor(record: IndexedRecord): Ior[Chain[AvroFailure], A] =
      walkParent(record) match
        case Left(failure)      => Ior.Left(Chain.one(failure))
        case Right((parent, _)) =>
          readFields(parent) match
            case Left(failures) => Ior.Left(failures.toChain)
            case Right(sub)     => decodeOrLeft(sub)

    /** Atomic read + decode off an already-resolved parent — the bytes-face counterpart of the
      * `readFields`-then-decode sequence in [[navigateForWrite]]. [[AvroBinaryCursor]] hands in the
      * parent it decoded from the located span; projecting here (never feeding the WHOLE parent
      * datum to the NT codec) is what honours the resolved schema field names — the read mirror of
      * `encodeFieldsOverlay`'s by-name overlay.
      */
    private[avro] def decodeProjected(parent: IndexedRecord): Either[Throwable, A] =
      readFields(parent) match
        case Left(failures) => Left(AvroFailureException(failures.head))
        case Right(sub)     => codec.decodeEither(sub)

    /** Atomic read — succeeds only when ALL selected fields are present; missing fields accumulate
      * as `PathMissing`.
      */
    private def readFields(
        parent: IndexedRecord
    ): Either[NonEmptyChain[AvroFailure], IndexedRecord] =
      val sub = new GenericData.Record(ntSchema)
      NonEmptyChain.fromChain(project(parent, sub)).toLeft(sub)

    /** Project selected fields out of `parent` for transform-shape ops; missing → `null`.
      * Non-atomic counterpart to [[readFields]].
      */
    private def buildSubRecord(parent: IndexedRecord): IndexedRecord =
      val sub = new GenericData.Record(ntSchema)
      project(parent, sub)
      sub

    /** Copy the selected fields of `parent` into `sub`, NT side by position i (selector order),
      * never by name — see the class doc. A missing field stays `null` and is reported as a
      * `PathMissing`, in selector order. A `null` `sub` only checks presence (copies nothing).
      */
    private def project(parent: IndexedRecord, sub: GenericData.Record | Null): Chain[AvroFailure] =
      val parentSchema = parent.getSchema
      @tailrec def loop(i: Int, missing: Chain[AvroFailure]): Chain[AvroFailure] =
        if i >= fieldNames.length then missing
        else
          val name = fieldNames(i)
          val parentField = parentSchema.getField(name)
          if parentField == null then
            loop(i + 1, missing :+ AvroFailure.PathMissing(PathStep.Field(name)))
          else
            if sub != null then sub.put(ntSchema.getFields.get(i).pos, parent.get(parentField.pos))
            loop(i + 1, missing)
      loop(0, Chain.empty)

    /** Overlay the encoder's output for `a` onto `parent`; encoders that omit a selected field
      * leave the parent's entry untouched. A refused encode is [[AvroFailure.EncodeRefused]]; an
      * encoding that is not a record cannot be overlaid ([[AvroFailure.NotARecord]]).
      */
    private[avro] def writeFields(parent: IndexedRecord, a: A): Written[IndexedRecord] =
      Conditional.rebuildWith(encode(a)) {
        case encoded: IndexedRecord => overlayFields(parent, encoded)
        case _                      => Conditional.reject(AvroFailure.NotARecord(terminalStep))
      }

    /** Overlay a foreign sub-record (transform's result, same NT shape) onto `parent`. Reads the
      * sub-record by POSITION (selector order), keys updates by the PARENT schema name.
      */
    private def overlayFields(parent: IndexedRecord, newSub: IndexedRecord): IndexedRecord =
      val newFields = newSub.getSchema.getFields
      val updates: Map[String, Any] =
        fieldNames
          .indices
          .iterator
          .map(i => fieldNames(i) -> newSub.get(newFields.get(i).pos))
          .toMap
      AvroWalk.replaceRecordFields(parent, updates)

    /** Walk the parent path; projects the terminal as `IndexedRecord`. Returns the array-shaped
      * `WalkRes` so [[rebuild]] re-uses parents without materialising a Vector.
      */
    private def walkParent(
        record: IndexedRecord
    ): Either[AvroFailure, (IndexedRecord, AvroWalk.WalkRes)] =
      AvroWalk.walkPathArr(record, path).flatMap { walked =>
        walked.cur match
          case rec: IndexedRecord => Right((rec, walked))
          case _                  => Left(AvroFailure.NotARecord(terminalStep))
      }

    private def rebuild(newParent: IndexedRecord, walked: AvroWalk.WalkRes): IndexedRecord =
      AvroWalk
        .rebuildRecordArr(walked.parents, walked.parentsLen, path, newParent)

  end Fields

end AvroFocus
