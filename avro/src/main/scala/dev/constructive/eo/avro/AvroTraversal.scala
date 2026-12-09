package dev.constructive.eo.avro

import scala.language.dynamics

import cats.data.NonEmptyChain
import dev.constructive.eo.data.{Conditional, ConditionalMode, MultiFocus, PSVec}
import dev.constructive.eo.optics.Traversal
import org.apache.avro.Schema

/** Multi-focus counterpart to [[AvroPrism]], carried on the BINARY WIRE FORM like the prism, whose
  * writes are all-or-nothing:
  *
  * {{{
  *   AvroTraversal[A] <: dev.constructive.eo.optics.Traversal[Array[Byte],
  *                         Conditional[AvroFailure, Array[Byte]], A, Conditional[AvroFailure, A]]
  *   type X = (Array[Byte], Option[ElementSpans], List[AvroFailure])
  * }}}
  *
  * `to` resolves the prefix to an array-typed field, walks the array's block framing, and locates +
  * slice-decodes the focus inside every element (`AvroBinaryCursor.locateElements`); `from`
  * re-encodes each focus and splices all spans back in one pass. Avro's standard (positive-count)
  * array framing carries no byte lengths, so per-element splices can change size freely; payloads
  * whose array used the negative-count (byte-sized) framing are RE-FRAMED on write — the whole
  * array region is rebuilt as one canonical positive-count block with the focus splices applied
  * (`AvroBinaryCursor.reframeArray`). Same carrier as
  * `dev.constructive.eo.jsoniter.JsoniterTraversal` (`MultiFocus[PSVec]`), so `.foldMap` / `.all` /
  * `.modify` / `.headOption` / same-carrier `.andThen` light up from the standard extension
  * catalogue.
  *
  * Read semantics are "fold the focuses that exist": elements whose focus walk or slice decode
  * refuses keep their bytes but leave the focus set. The context `X` carries the source's own
  * refusals, in element order: every element whose focus does not decode (`DecodeFailed`, in either
  * mode), bytes that do not parse (in either mode) and, under `ConditionalMode.Strict`, every place
  * the path does not locate (the prefix, or an element's focus).
  *
  * '''Writes are all-or-nothing''': every refusal is collected into one
  * [[dev.constructive.eo.data.Rejection]] — the source's own (above), then each focus's in focus
  * order: the caller's function refused it, or the codec refused to encode it (`EncodeRefused`) —
  * and no partially written payload is ever returned. Under `ConditionalMode.Lenient` a path that
  * does not locate is skipped (a missing array returns the input itself, an element without the
  * focus keeps its bytes). [[create]] overwrites elements whose focus does not decode.
  *
  * [[AvroPrism]]'s '''Laws & preconditions''' section applies verbatim (`ConditionalTraversalLaws`
  * here): laws hold up to canonical re-encoding of the focused slices, a `Rejection` is never a
  * legitimate payload or focus, and the payload must be encoded under exactly this traversal's
  * reader schema.
  *
  * The record-carried face — the member write surface (`modify` / `transform` / `place` /
  * `transfer` / `create`) and the Ior-bearing `getAll` over `IndexedRecord | Array[Byte] | String`
  * input — lives behind ONE factory: [[record]] ([[AvroRecordTraversal]]). Drilling (`.field` /
  * `.at` / `.union[Branch]` / `.fields` / Dynamic selection) stays here, the single mechanism;
  * drill first, flip last.
  *
  * The Fields-vs-Leaf split lives entirely inside `focus` (per `AvroFocus`).
  */
final class AvroTraversal[A] private[avro] (
    private[avro] val prefix: Array[PathStep],
    private[avro] val focus: AvroFocus[A],
    private[avro] val rootSchemaCached: Schema,
    final val conditionalMode: ConditionalMode,
) extends Traversal[
      Array[Byte],
      Conditional[AvroFailure, Array[Byte]],
      A,
      Conditional[AvroFailure, A],
    ],
      Dynamic:

  /** Structural leftover: the original payload, the located element-span plan (`None` on a
    * whole-walk failure) and the source's own refusals in element order.
    */
  type X = (Array[Byte], Option[AvroBinaryCursor.ElementSpans], List[AvroFailure])

  /** The per-element focus path (`path` for a Leaf focus, `parentPath` for a Fields focus). */
  private[avro] def suffix: Array[PathStep] = focus match
    case l: AvroFocus.Leaf[A]   => l.path
    case f: AvroFocus.Fields[A] => f.parentPath

  private[avro] def codec: AvroCodec[A] = focus.codec

  // ---- Dynamic field sugar -----------------------------------------

  /** Dynamic field sugar — `basket.items.each.name` lowers to `.field(_.name)` via the macro. An
    * Avro field named like a real member of this class must be drilled with the explicit
    * `.field(_.x)` form.
    */
  transparent inline def selectDynamic(inline name: String): Any =
    ${ AvroPrismMacro.selectFieldTraversalImpl[A]('{ this }, 'name) }

  // ---- Abstract Optic members ---------------------------------------

  /** Locate every element's focused span and slice-decode the focuses that exist; whole-walk
    * failure yields no foci (and a `None` plan).
    */
  def to(bytes: Array[Byte]): MultiFocus[PSVec][X, A] = scan(bytes)

  /** All-or-nothing rebuild: re-encode each focus and splice all spans back in one pass (re-framing
    * the array region when the original framing was byte-sized), or one rejection carrying every
    * refusal — the source's own, then each focus's.
    */
  def from(
      mf: MultiFocus[PSVec][X, Conditional[AvroFailure, A]]
  ): Conditional[AvroFailure, Array[Byte]] =
    val (bytes, planOpt, refusals) = mf.context
    val foci = mf.foci
    // No plan (a whole-walk miss), or spans and foci out of step: nothing to write.
    planOpt.fold(AvroTraversal.settle(refusals, bytes)) { plan =>
      val active = activeSpans(plan)
      if active.length != foci.length then AvroTraversal.settle(refusals, bytes)
      else
        writeSpans(
          bytes,
          plan,
          active,
          refusals,
          active.zipWithIndex.map { (span, i) =>
            Conditional.rebuildWith(foci(i))(AvroBinaryCursor.encodeAt(bytes, span, focus, _))
          },
        )
    }

  /** Write the encoding of `a` at every focus's address, whatever is there: no focus is decoded, so
    * this also overwrites elements that do not decode. Paths that do not locate follow the
    * [[conditionalMode]], and a refused encode refuses the whole write.
    */
  def create(a: A): Array[Byte] => Conditional[AvroFailure, Array[Byte]] = bytes =>
    AvroBinaryCursor.locateElements(bytes, rootSchemaCached, prefix, suffix) match
      case Left(failure) => AvroFocus.settle(bytes, failure, conditionalMode)
      case Right(plan)   =>
        val misses = plan
          .elements
          .flatMap(_.focus.left.toOption.filter(AvroFocus.refuses(_, conditionalMode)))
          .toList
        val active = activeSpans(plan)
        writeSpans(
          bytes,
          plan,
          active,
          misses,
          active.map(AvroBinaryCursor.encodeAt(bytes, _, focus, a))
        )

  /** This traversal with another [[dev.constructive.eo.data.ConditionalMode]]; same paths and
    * codec.
    */
  def withConditionalMode(mode: ConditionalMode): AvroTraversal[A] =
    new AvroTraversal[A](prefix, focus, rootSchemaCached, mode)

  private def scan(bytes: Array[Byte]): MultiFocus[PSVec][X, A] =
    AvroBinaryCursor.locateElements(bytes, rootSchemaCached, prefix, suffix) match
      case Left(failure) =>
        val refusals = if AvroFocus.refuses(failure, conditionalMode) then List(failure) else Nil
        MultiFocus((bytes, None, refusals), PSVec.empty[A])
      case Right(es) =>
        // Decode each focused span; an element whose decode refuses is DEMOTED to focus-less
        // (its bytes survive untouched) so the span↔focus alignment `from` relies on survives,
        // and its failure joins the source's refusals. A strict element miss is one too.
        val decoded = Vector.newBuilder[Any]
        val refusals = List.newBuilder[AvroFailure]
        val elements = es
          .elements
          .map { e =>
            e.focus match
              case Left(failure) =>
                if AvroFocus.refuses(failure, conditionalMode) then refusals += failure
                e
              case Right(span) =>
                AvroBinaryCursor.decodeSlice(bytes, span, codec) match
                  case Right(a) =>
                    decoded += a
                    e
                  case Left(t) =>
                    val failure = AvroFailure.DecodeFailed(focus.terminalStep, t)
                    refusals += failure
                    e.copy(focus = Left(failure))
          }
        MultiFocus(
          (bytes, Some(es.copy(elements = elements)), refusals.result()),
          PSVec.unsafeWrap[A](decoded.result().toArray),
        )

  /** The spans of the elements that have a focus, in element order. */
  private def activeSpans(
      plan: AvroBinaryCursor.ElementSpans
  ): Vector[AvroBinaryCursor.BinarySpan] =
    plan.elements.flatMap(_.focus.toOption)

  /** The all-or-nothing tail shared by [[from]] and [[create]]: `refusals`, then every refused
    * `encoded` focus (aligned with `active`), in one rejection; else the spans spliced (or the
    * array re-framed, when its original framing was byte-sized). No spans writes nothing.
    */
  private def writeSpans(
      bytes: Array[Byte],
      plan: AvroBinaryCursor.ElementSpans,
      active: Vector[AvroBinaryCursor.BinarySpan],
      refusals: List[AvroFailure],
      encoded: Vector[Written[Array[Byte]]],
  ): Written[Array[Byte]] =
    val failed = encoded.flatMap(_.fold(_.toChain.toList, _ => Nil))
    if refusals.nonEmpty || failed.nonEmpty then AvroTraversal.settle(refusals ++ failed, bytes)
    else if encoded.isEmpty then bytes
    else
      // No focus is a rejection, so every encoded focus is a byte array.
      val encs = encoded.asInstanceOf[Vector[Array[Byte]]]
      if plan.canonicalFraming then AvroBinaryCursor.spliceAll(bytes, active.zip(encs))
      else
        // Byte-sized block framing: in-place splices would falsify the recorded block
        // sizes, so rebuild the whole array region with canonical framing instead.
        AvroBinaryCursor.reframeArray(bytes, plan, encs)

  // ---- Record-carried face -------------------------------------------

  /** The `IndexedRecord`-carried counterpart of this traversal — same paths, same
    * [[conditionalMode]] — with the member write surface (`modify` / `transform` / `place` /
    * `transfer` / `create`) and the Ior-bearing `getAll` over
    * `IndexedRecord | Array[Byte] | String` input:
    *
    * {{{
    *   codecPrism[Basket].items.each.name.record.modify(_.toUpperCase)(record)
    * }}}
    */
  def record: AvroRecordTraversal[A] =
    new AvroRecordTraversal[A](prefix, focus, rootSchemaCached, conditionalMode)

  // ---- Path extension (used by field / at / selectDynamic macros) --

  // See `AvroPrism`'s note: the traversal's path-extension plumbing mirrors the prism's by design,
  // parameter for parameter.
  /** Extend the per-element suffix by a named field. `slots` is the ELEMENT type's
    * sentinel-synthesiser ([[AvroProbe.Slots]]), BY NAME so a cached verdict never builds one; the
    * probe resolves against the element record this traversal's prefix already points at.
    */
  private[avro] def widenSuffix[B](
      scalaName: String,
      declIdx: Int,
      caseNames: List[String],
      slots: => Option[AvroProbe.Slots[A]],
  )(using codecB: AvroCodec[B]): AvroTraversal[B] =
    widenSuffixStep[B](
      PathStep.Field(
        AvroWalk.fieldNameAt(
          suffixParentRecord,
          scalaName,
          declIdx,
          caseNames,
          "AvroTraversal.field",
          parent => AvroProbe.fieldName(codec, codecB, slots, declIdx, parent),
        )
      )
    )

  /** Extend the per-element suffix by an EXPLICIT schema field name — the traversal counterpart of
    * [[AvroPrism.widenPathNamed]] (issue #35 escape hatch). Used by [[AvroTraversal.fieldNamed]].
    */
  private[avro] def widenSuffixNamed[B](
      schemaName: String
  )(using codecB: AvroCodec[B]): AvroTraversal[B] =
    AvroWalk.requireFieldIn(suffixParentRecord, schemaName, "AvroTraversal.fieldNamed")
    widenSuffixStep[B](PathStep.Field(schemaName))

  /** The record schema the per-element suffix currently points at: walk the prefix to the array
    * field, descend to its element type, then walk the suffix. The parent for the next `.field` /
    * `.fields` resolution. Throws loudly (never silently) on a schema/path mismatch — issue #35.
    */
  private def suffixParentRecord: Schema =
    val arr = AvroWalk.schemaAt(rootSchemaCached, prefix) match
      case Right(s)  => s
      case Left(err) =>
        throw new IllegalArgumentException(s"AvroTraversal.field: cannot resolve the array — $err.")
    if arr.getType != Schema.Type.ARRAY then
      throw new IllegalArgumentException(
        s"AvroTraversal.field: prefix does not point at an array (found ${arr.getType})."
      )
    else
      AvroWalk.schemaAt(arr.getElementType, suffix) match
        case Right(s)  => s
        case Left(err) =>
          throw new IllegalArgumentException(
            s"AvroTraversal.field: cannot resolve the focus — $err."
          )

  private[avro] def widenSuffixIndex[B](
      i: Int
  )(using codecB: AvroCodec[B]): AvroTraversal[B] =
    widenSuffixStep[B](PathStep.Index(i))

  /** Extend the per-element suffix by a union-branch step. Used by `.union[Branch]`. */
  private[avro] def widenSuffixUnion[B](
      branchName: String
  )(using codecB: AvroCodec[B]): AvroTraversal[B] =
    widenSuffixStep[B](PathStep.UnionBranch(branchName))

  private def widenSuffixStep[B](
      step: PathStep
  )(using codecB: AvroCodec[B]): AvroTraversal[B] =
    val newSuffix = new Array[PathStep](suffix.length + 1)
    System.arraycopy(suffix, 0, newSuffix, 0, suffix.length)
    newSuffix(suffix.length) = step
    new AvroTraversal[B](
      prefix,
      new AvroFocus.Leaf[B](newSuffix, codecB),
      rootSchemaCached,
      conditionalMode,
    )

  /** Hand off the current (prefix, suffix) as a multi-field [[AvroTraversal]] whose focus is an
    * [[AvroFocus.Fields]] enumerating `fieldNames`.
    */
  private[avro] def toFieldsTraversal[B](
      scalaNames: Array[String],
      declIdxs: Array[Int],
      caseNames: List[String],
      slots: => Option[AvroProbe.Slots[A]],
  )(using codecB: AvroCodec[B]): AvroTraversal[B] =
    val parent = suffixParentRecord
    val resolved = Array.tabulate(scalaNames.length)(i =>
      AvroWalk.fieldNameAt(
        parent,
        scalaNames(i),
        declIdxs(i),
        caseNames,
        "AvroTraversal.fields",
        _ => AvroProbe.fieldNameByChange(codec, slots, declIdxs(i), parent),
      )
    )
    new AvroTraversal[B](
      prefix,
      new AvroFocus.Fields[B](suffix, resolved, codecB),
      rootSchemaCached,
      conditionalMode,
    )

end AvroTraversal

object AvroTraversal:

  /** `source` when there are no refusals, else one rejection carrying them all. */
  private def settle[T](refusals: List[AvroFailure], source: T): Written[T] =
    NonEmptyChain.fromSeq(refusals).fold[Written[T]](source)(Conditional.rejectAll)

  /** `.field(_.x)` sugar — extend the suffix by a named field. */
  extension [A](t: AvroTraversal[A])

    transparent inline def field[B](
        inline selector: A => B
    )(using codecB: AvroCodec[B]): AvroTraversal[B] =
      ${ AvroPrismMacro.fieldTraversalImpl[A, B]('t, 'selector, 'codecB) }

  /** `.fieldNamed[B]("schema_name")` — drill by EXPLICIT schema field name, the traversal
    * counterpart of [[AvroPrism.fieldNamed]], and checked against the element record the same way
    * (issue #95).
    */
  extension [A](t: AvroTraversal[A])

    def fieldNamed[B](schemaName: String)(using codecB: AvroCodec[B]): AvroTraversal[B] =
      t.widenSuffixNamed[B](schemaName)

  /** `.at(i)` sugar — extend the suffix by an array index. */
  extension [A](t: AvroTraversal[A])

    transparent inline def at(i: Int): Any =
      ${ AvroPrismMacro.atTraversalImpl[A]('t, 'i) }

  /** `.union[Branch]` — narrow the per-element focus to one union alternative. */
  extension [A](t: AvroTraversal[A])

    transparent inline def union[Branch]: Any =
      ${ AvroPrismMacro.unionTraversalImpl[A, Branch]('t) }

  /** `.fields(_.a, _.b, ...)` — focus a NamedTuple per element. */
  extension [A](t: AvroTraversal[A])

    transparent inline def fields(inline selectors: (A => Any)*): Any =
      ${ AvroPrismMacro.fieldsTraversalImpl[A]('t, 'selectors) }

end AvroTraversal
