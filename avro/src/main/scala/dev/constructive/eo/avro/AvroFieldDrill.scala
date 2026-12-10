package dev.constructive.eo.avro

import org.apache.avro.Schema

/** The `.field` / `.fields` construction [[AvroPrism]] and [[AvroTraversal]] share: resolve each
  * selected case field to its schema field name against the record the optic's path points at, then
  * extend the path. The drilling macros emit [[widenField]] / [[toFields]]; each optic supplies
  * only where that parent record is and how a step or a field batch extends it.
  */
private[avro] trait AvroFieldDrill[A, Self[_]]:

  private[avro] def focus: AvroFocus[A]

  /** `"AvroPrism"` / `"AvroTraversal"`: names the caller in diagnostics. */
  protected def drillLabel: String

  /** The record the next field step resolves against. Throws loudly (never a silent miss) on a
    * schema/path mismatch — issue #35.
    */
  protected def fieldParent(who: String, scalaName: String): Schema

  /** This optic with `step` appended to the path its focus reads. */
  protected def withStep[B](step: PathStep)(using codecB: AvroCodec[B]): Self[B]

  /** This optic refocused on the `names` fields of its parent record, an [[AvroFocus.Fields]]. */
  protected def withFields[B](names: Array[String])(using codecB: AvroCodec[B]): Self[B]

  /** Extend the path by a field step. Used by `.field` / `selectDynamic`. `scalaName` is the
    * case-class field name, `declIdx` its declaration index and `caseNames` the parent's whole
    * case-field list; the actual schema field name (which may differ under a snake/custom transform
    * or vulcan overrides) is resolved off the schema by the probe-then-name-then-position rule —
    * see [[AvroWalk.fieldNameAt]] (issues #35, #95 and #100).
    *
    * `slots` is the parent's sentinel-synthesiser ([[AvroProbe.Slots]]), BY NAME so a codec whose
    * verdict is already cached never builds one; it is absent — `None` — when the parent's case
    * fields have a type the probe cannot synthesise, and the probe then abstains.
    */
  final private[avro] def widenField[B](
      scalaName: String,
      declIdx: Int,
      caseNames: List[String],
      slots: => Option[AvroProbe.Slots[A]],
  )(using codecB: AvroCodec[B]): Self[B] =
    val who = s"$drillLabel.field"
    withStep[B](
      PathStep.Field(
        AvroWalk.fieldNameAt(
          fieldParent(who, scalaName),
          scalaName,
          declIdx,
          caseNames,
          who,
          focus.fieldProbe(codecB, slots, declIdx),
        )
      )
    )

  /** Refocus on the selected fields. Used by `.fields`. `scalaNames` / `declIdxs` align 1:1 in
    * selector order; each resolves to its schema field name as in [[widenField]], so the
    * parent-record overlay hits under any codec name transform.
    *
    * The probe here is the WEAKER variant — [[AvroProbe.fieldNameByChange]], which accepts a single
    * moved slot — because a `.fields` call site holds the NamedTuple codec, not the selected
    * fields' own codecs, so there is no expected value to compare a slot against.
    */
  final private[avro] def toFields[B](
      scalaNames: Array[String],
      declIdxs: Array[Int],
      caseNames: List[String],
      slots: => Option[AvroProbe.Slots[A]],
  )(using codecNT: AvroCodec[B]): Self[B] =
    val who = s"$drillLabel.fields"
    withFields[B](
      Array.tabulate(scalaNames.length)(i =>
        AvroWalk.fieldNameAt(
          fieldParent(who, scalaNames(i)),
          scalaNames(i),
          declIdxs(i),
          caseNames,
          who,
          AvroProbe.fieldNameByChange(focus.codec, slots, declIdxs(i)),
        )
      )
    )
