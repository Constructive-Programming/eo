package dev.constructive.eo.avro

import scala.language.dynamics

import dev.constructive.eo.data.{Affine, Conditional, ConditionalMode}
import dev.constructive.eo.optics.Optic
import java.util.Arrays
import org.apache.avro.Schema

/** Optic from the Avro BINARY WIRE FORM to a native type `A`, whose writes can be refused — the
  * wire bytes are the default carrier:
  *
  * {{{
  *   AvroPrism[A] <: Optic[Array[Byte], Conditional[AvroFailure, Array[Byte]], A,
  *                         Conditional[AvroFailure, A], Affine]
  *   type X = (Conditional[AvroFailure, Array[Byte]], (Array[Byte], BinarySpan))
  * }}}
  *
  * Reads locate the focused field's byte span via `AvroBinaryCursor` and decode only that slice;
  * writes re-encode the focus and splice it in place (three `arraycopy`s, union branch index
  * re-synthesised). The ROOT object is never materialised — neither as a case class nor as a
  * generic record; a record-SHAPED focus is materialised only as that branch's own
  * `org.apache.avro.generic.IndexedRecord` during the slice decode / re-encode. Mirrors
  * `dev.constructive.eo.jsoniter.JsoniterPrism` shape-for-shape:
  *
  *   - `Fst[X]` — what a miss returns: the original payload (a `Lenient` miss), or a
  *     [[dev.constructive.eo.data.Rejection]] (a `Strict` miss — path miss, union-branch mismatch —
  *     or, in either mode, bytes that do not parse, an index step the byte face cannot locate, or
  *     a focus that does not decode).
  *   - `Snd[X] = (Array[Byte], BinarySpan)` — payload + located span, so `from` can splice.
  *
  * '''When a write is refused.''' A write returns the new payload itself on success (no wrapper),
  * or a `Rejection` listing [[AvroFailure]]s: the path does not locate under
  * `ConditionalMode.Strict` (the default — `ConditionalMode.Lenient` returns the input bytes
  * instead, allocating nothing); the payload does not parse (`BinaryParseFailed`) or the path has
  * an index step the byte face cannot locate (`UnsupportedSpanStep`), in either mode; the focus is
  * there but does not decode (`DecodeFailed`, in either mode — `ConditionalMode` governs absence
  * only); the codec refuses the new value
  * (`EncodeRefused`, in either mode); or the caller's function refuses (`modify` takes
  * `A => Conditional[AvroFailure, A]`, and a plain `A => A` conforms). `.replace` / `.modify` are
  * partial puts: they write where the focus decodes. [[create]] writes the encoding at the path
  * whatever is there. The mode is fixed at construction (`codecPrism[S]` is `Strict`;
  * `codecPrism[S](ConditionalMode.Lenient)` or [[withConditionalMode]] picks the other) and every
  * derived optic (`.field`, `.fields`, `.at`, `.union`, `.each`, [[record]], the bridges' `.json`)
  * keeps it.
  *
  * The whole capability-gated extension surface lights up on the bytes — `.getOption`, `.modify`,
  * `.replace`, `.foldMap`, `.andThen`, … Drill with the same macro sugar as ever (`.field(_.x)` /
  * `.fields(...)` / `.union[B]` / `.at(i)` / `.each` / Dynamic field selection).
  *
  * '''Two usage modes — pick deliberately:'''
  *
  *   - '''Layer on an existing codec''': keep decoding to your case class elsewhere; point a prism
  *     at the one or two hot-path fields.
  *   - '''Optics-as-evidence''': the wire `Array[Byte]` IS the data structure. `codecPrism[S]` uses
  *     `AvroCodec[S]` as SCHEMA evidence only — the root decode never runs on the byte path; only
  *     the drilled leaf's codec decodes its slice. Do NOT look for an avro4s-style whole-record
  *     mapping API here: no `S` is ever materialised. Consuming signatures demand the weakest
  *     capability (`def validateId[T](idCarrier: T)(using CanGetOption[T, Id]): Boolean`), and a
  *     drilled-prism given is the evidence that instantiates their `T` at `Array[Byte]`. See the
  *     docs page's migration recipe for the runnable shape.
  *
  * '''Field navigation reads the CODEC (issues #35, #95, #100).''' `.field(_.x)` — and equally
  * `.fields(...)`, `selectDynamic` and the `.each.field` / `.each.fields` traversal siblings, which
  * all share one resolver — maps the case-class field `x` to whatever schema field the codec
  * actually emitted for it. Resolution happens ONCE, at prism construction, off the cached schema
  * (zero per-operation cost), by three rungs:
  *
  *   0. '''By DIFFERENTIAL PROBE of the codec''' ([[AvroProbe]]): encode a baseline parent instance
  *      and one that differs in exactly this field, diff the records, and take the slot that moved
  *      AND holds the field's own value. Measurement instead of inference, so it reaches what no
  *      name or arity signal can: a field list renamed beyond recognition AND reordered, two
  *      same-physical-type columns renamed and reversed, and a column that bears a case field's
  *      name while holding something else (a derived public id, a stale legacy column). It runs
  *      first because it is ground truth; `None` — no synthesisable sentinel, a codec that refuses
  *      one, an ambiguous diff — falls through to the rungs below unchanged.
  *   1. '''By NAME, all-or-nothing.''' If EVERY case field of the parent maps to a DISTINCT schema
  *      field — exactly, or uniquely up to `_` / `-` / `.` and case — then the codec has named the
  *      whole correspondence and `x`'s answer is read off that map. Partial or colliding coverage
  *      is treated as no signal at all and the rung abstains for every field, because one lucky
  *      name match on a schema whose OTHER columns are legacy is how a working call site gets
  *      re-aimed at the wrong column.
  *   1. '''By DECLARATION POSITION''' — the i-th case field is the i-th schema field. This is where
  *      a name transform lands (a kindlings snake-case config, a custom `transformFieldNames`, a
  *      vulcan per-field override map), because a transform REMOVES the literal Scala name by
  *      construction, so rung 1 cannot have fired.
  *
  * '''The positional rung is only right when the codec's schema is positionally 1:1 with the case
  * class.''' Kindlings-derived codecs are, by construction. A hand-written or `vulcan.Codec` field
  * list need not be: a COMPUTED/derived schema column, a dropped field, or a reordered field list
  * all break it. The probe and the name rung recover that population; what NOTHING recovers is a
  * field the codec never writes — no slot holds its value, so the probe abstains and position keeps
  * its old answer. `ResolutionResidualSpec` pins every one of those shapes, closed or not, as an
  * executable example.
  *
  * Behaviour change against the previous release: a hand-written codec that PERMUTES the Scala
  * names (writes case field `a` into a schema field literally named `b`, and vice versa) resolved
  * correctly by position, then wrongly by name once the nominal rung shipped, and now resolves
  * correctly again — the probe reads the slot the value lands in. Map keys are data, not
  * schema-named fields, and keep their literal key.
  *
  * Two sibling surfaces, one mechanism each (deliberately NOT duplicated here):
  *
  *   - [[record]] — the `IndexedRecord`-carried optic ([[AvroRecordPrism]]) with the member write
  *     surface (`modify` / `transform` / `place` / `transfer` / `create`) and the Ior-bearing
  *     `get` over `IndexedRecord | Array[Byte] | String` input. Use it when you hold parsed
  *     records.
  *   - [[sliceBytes]] / [[graftBytes]] — the encoded-fragment surface for hashing / shipping /
  *     splicing a field's raw encoding across payloads without decoding the focus at all.
  *
  * Storage decomposition: an `AvroPrism[A]` holds an `AvroFocus` (Leaf vs Fields) and a cached root
  * schema; the byte walk uses the focus's path, the slice decode uses its codec.
  *
  * '''Laws & preconditions''' (normative):
  *
  *   - A lawful fallible optic (`ConditionalWriteLaws`) in either mode, with no round trip
  *     assumed: the codec may be lossy or asymmetric. `modify` is read-then-`replace`, the last
  *     write wins, a written payload is canonical, and a refusal is returned as is, never written.
  *   - A `Rejection` is never a legitimate payload or focus: success and refusal are told apart by
  *     one type test.
  *   - The laws hold '''up to canonical re-encoding of the focused slice''': `modify(identity)`
  *     re-encodes the focus, so a payload whose focused slice used non-canonical (but spec-legal)
  *     encodings — non-minimal varints, byte-sized array blocks — comes back canonicalised.
  *     Byte-for-byte identity holds for payloads from conformant writers (apache-avro's own
  *     encoders included).
  *   - '''Writes require a decodable current focus''': the Affine `to` decodes eagerly, so
  *     `.replace` onto a span whose current value doesn't decode as `A` refuses with
  *     `DecodeFailed`, and a `.union[B]` focus sitting on a different runtime branch is a miss.
  *     [[create]] writes without decoding; [[graftBytes]] is the decode-free fragment write (and
  *     the only one that can SWITCH union branches).
  *   - '''The payload must be encoded under exactly this prism's reader schema.''' This is about
  *     PAYLOAD drift — a name absent from the READER schema is a construction-time refusal on both
  *     `.field` and `.fieldNamed`, not a runtime miss. The byte walk performs no writer/reader
  *     schema resolution: structurally drifted payloads Miss silently, and a same-typed field
  *     REORDER between writer and reader is undetectable from the bytes — the walk reads the wrong
  *     field with full confidence. Confluent-framed payloads are handled by composing
  *     [[ConfluentWire.confluent]] (a byte Prism that strips the header, resolves the writer
  *     schema, and fingerprint-gates) BEFORE this optic — `confluent.andThen(thisWalk)`; past a
  *     fingerprint mismatch a mixed-schema topic still needs a resolving decode (the record face
  *     with the right schema per payload).
  *   - Dynamic field sugar is shadowed by real members: an Avro field named like a member of this
  *     class (`record`, `field`, `at`, `union`, `each`, `fields`, …) must be drilled with the
  *     explicit `.field(_.record)` form.
  */
final class AvroPrism[A] private[avro] (
    private[avro] val focus: AvroFocus[A],
    private[avro] val rootSchemaCached: Schema,
    final val conditionalMode: ConditionalMode,
) extends Optic[
      Array[Byte],
      Conditional[AvroFailure, Array[Byte]],
      A,
      Conditional[AvroFailure, A],
      Affine,
    ],
      Dynamic:

  /** Structural leftover: `Fst[X]` is what a miss returns (the payload, or a rejection), `Snd[X]`
    * the payload plus the located span so `from` can splice without re-walking.
    */
  type X = (Written[Array[Byte]], (Array[Byte], AvroBinaryCursor.BinarySpan))

  /** The focus's storage path (`path` for a Leaf focus, `parentPath` for a Fields focus). Used by
    * the byte walk, the `widenPath*` helpers, and tests that introspect the cursor position.
    */
  private[avro] def path: Array[PathStep] = focus match
    case l: AvroFocus.Leaf[A]   => l.path
    case f: AvroFocus.Fields[A] => f.parentPath

  /** Codec accessor — the slice decode / splice encode side of the focus. */
  private[avro] def codec: AvroCodec[A] = focus.codec

  /** Dynamic field sugar — `codecPrism[Person].name` lowers to `codecPrism[Person].field(_.name)`
    * via the macro. Shadowed by real members ([[record]], `field`, `at`, …); use the explicit
    * `.field(_.x)` form for an Avro field named like one of them.
    */
  transparent inline def selectDynamic(inline name: String): Any =
    ${ AvroPrismMacro.selectFieldImpl[A]('{ this }, 'name) }

  // ---- Abstract Optic members ---------------------------------------

  // 1-call forwarders; the big bodies live in private methods so the abstract-`def` entry stays
  // a few bytes and inlines at hot use sites (same PrintInlining rationale as JsoniterPrism).

  /** Locate + slice-decode the focus — `Hit` carries the span for [[from]], `Miss` the payload. */
  def to(bytes: Array[Byte]): Affine[X, A] = scan(bytes)

  /** Re-encode the focus and splice it over the located span; a focus that is already a rejection,
    * or a refused encode, is the result as is; a `Miss` returns its pass-through.
    */
  def from(aff: Affine[X, Conditional[AvroFailure, A]]): Conditional[AvroFailure, Array[Byte]] =
    spliceAff(aff)

  /** Write the encoding of `a` at the focus's address, whatever is there: the old focus is never
    * decoded, so this also overwrites one that does not decode (and pays for no decode). The path
    * must still locate — a miss follows the [[conditionalMode]].
    */
  def create(a: A): Array[Byte] => Conditional[AvroFailure, Array[Byte]] = bytes =>
    AvroBinaryCursor.locate(bytes, rootSchemaCached, path, strictTerminalUnion = true) match
      case Left(failure) => AvroFocus.settle(bytes, failure, conditionalMode)
      case Right(span)   => spliceAt(bytes, span, a)

  /** This prism with another [[dev.constructive.eo.data.ConditionalMode]]; same path and codec. */
  def withConditionalMode(mode: ConditionalMode): AvroPrism[A] =
    new AvroPrism[A](focus, rootSchemaCached, mode)

  private def scan(bytes: Array[Byte]): Affine[X, A] =
    AvroBinaryCursor.locate(bytes, rootSchemaCached, path, strictTerminalUnion = true) match
      case Left(failure) => new Affine.Miss[X](AvroFocus.settle(bytes, failure, conditionalMode))
      case Right(span)   =>
        val decoded = focus match
          // A Fields span addresses the PARENT record — project the selected fields by resolved
          // name before decoding (a whole-parent decode through the NT codec misreads or fails
          // whenever the NT's names or arity diverge; see AvroBinaryCursor.decodeFieldsProjection).
          case f: AvroFocus.Fields[A] => AvroBinaryCursor.decodeFieldsProjection(bytes, span, f)
          case _: AvroFocus.Leaf[A]   => AvroBinaryCursor.decodeSlice(bytes, span, codec)
        decoded match
          case Right(a) => new Affine.Hit[X, A]((bytes, span), a)
          case Left(t)  =>
            new Affine.Miss[X](
              Conditional.reject(AvroFailure.DecodeFailed(focus.terminalStep, t))
            )

  private def spliceAff(aff: Affine[X, Written[A]]): Written[Array[Byte]] =
    aff match
      case m: Affine.Miss[X]            => m.fst
      case h: Affine.Hit[X, Written[A]] =>
        val (src, span) = h.snd
        Conditional.rebuildWith(h.b)(spliceAt(src, span, _))

  /** `a` encoded at `span` and spliced into `src`, or the refused encode. */
  private def spliceAt(
      src: Array[Byte],
      span: AvroBinaryCursor.BinarySpan,
      a: A,
  ): Written[Array[Byte]] =
    Conditional.rebuildWith(AvroBinaryCursor.encodeAt(src, span, focus, a)) { encoded =>
      AvroBinaryCursor.splice(src, span, encoded)
    }

  // ---- Record-carried face -------------------------------------------

  /** The `IndexedRecord`-carried counterpart of this prism — same focus, same [[conditionalMode]],
    * but `IndexedRecord`-carried, plus the member write surface over
    * `IndexedRecord | Array[Byte] | String`. Drill here on the byte prism, then flip at the end:
    *
    * {{{
    *   codecPrism[Person].field(_.name).record.modify(_.toUpperCase)(record)
    * }}}
    */
  def record: AvroRecordPrism[A] = new AvroRecordPrism[A](focus, rootSchemaCached, conditionalMode)

  // ---- Byte-span surface (slice / graft) -----------------------------
  //
  // The encoded-FRAGMENT face of the same locate machinery the optic's to/from use: where
  // .getOption / .modify decode and re-encode the focus, these keep it as raw bytes so the
  // fragment can be hashed, passed around, and spliced into another payload with no decode at all.

  /** Slice the focused field's encoded value bytes out of a binary payload.
    *
    * The returned [[AvroFragment]] carries the value bytes (union branch index STRIPPED when the
    * prism focuses a union branch), the resolved field / branch schema, and the branch ordinal. The
    * runtime branch must match the prism's focused branch — a payload sitting on a different branch
    * surfaces [[AvroFailure.UnionResolutionFailed]].
    *
    * Array-index steps are unsupported ([[AvroFailure.UnsupportedSpanStep]]); for a `.fields(...)`
    * prism the span addressed is the PARENT record enclosing the selected fields (the selected
    * fields themselves are not contiguous).
    *
    * The located [[AvroFailure]] is a bare `Left` (the span locate yields exactly one failure,
    * nothing to accumulate); the fragment a `Right`.
    */
  def sliceBytes(bytes: Array[Byte]): Either[AvroFailure, AvroFragment] =
    AvroBinaryCursor.locate(bytes, rootSchemaCached, path, strictTerminalUnion = true) match
      case Left(failure) => Left(failure)
      case Right(span)   =>
        Right(
          AvroFragment(
            Arrays.copyOfRange(bytes, span.valueStart, span.end),
            span.valueSchema,
            span.branchOrdinal,
          )
        )

  /** Graft an encoded fragment into a binary payload at the focused field — splice bytes in place
    * of the field's current encoding, decode-free: prefix copy + (when the prism focuses a union
    * branch: the zigzag-encoded index of the prism's focused branch, re-synthesised from the path —
    * the payload's current branch is discarded, so grafting can SWITCH branches) + the fragment
    * bytes + suffix copy.
    *
    * '''NO SCHEMA VALIDATION.''' The fragment bytes are spliced verbatim — this method does NOT
    * check that `fragment` is a valid encoding of the focused field's schema. A fragment encoded
    * under a different (or drifted) schema produces a payload that is silently corrupt until
    * something decodes it. The caller owns schema-fingerprint checks (compare the writer schema /
    * Confluent schema id of the fragment's source against the receiving field's schema) BEFORE
    * grafting — the [[ConfluentWire.graftGated]] / [[ConfluentWire.graftResolving]] factories are
    * the fingerprint-gated wrappers that do exactly that.
    *
    * The located [[AvroFailure]] is a bare `Left` (the graft locate yields exactly one failure,
    * nothing to accumulate); the spliced payload a `Right`.
    */
  def graftBytes(
      bytes: Array[Byte],
      fragment: Array[Byte],
  ): Either[AvroFailure, Array[Byte]] =
    AvroBinaryCursor.locate(bytes, rootSchemaCached, path, strictTerminalUnion = false) match
      case Left(failure) => Left(failure)
      case Right(span)   => Right(AvroBinaryCursor.splice(bytes, span, fragment))

  // ---- Path widening (used by macro extensions) ---------------------

  // The path-extension plumbing is a MIRROR of `AvroTraversal`'s: one resolver entry, one step
  // append, one Fields batch. The two classes deliberately read alike (same parameters, same order,
  // same rules) so a change to one is obviously a change to the other.
  /** Extend the Leaf path by a field step. Used by [[field]] / `selectDynamic`. `scalaName` is the
    * case-class field name, `declIdx` its declaration index and `caseNames` the parent's whole
    * case-field list; the actual schema field name (which may differ under a snake/custom transform
    * or vulcan overrides) is resolved off the cached schema by the probe-then-name-then-position
    * rule — see [[AvroWalk.fieldNameAt]] (issues #35, #95 and #100).
    *
    * `slots` is the parent's sentinel-synthesiser ([[AvroProbe.Slots]]), BY NAME so a codec whose
    * verdict is already cached never builds one; it is absent — `None` — when the parent's case
    * fields have a type the probe cannot synthesise, and the probe then abstains.
    */
  private[avro] def widenPath[B](
      scalaName: String,
      declIdx: Int,
      caseNames: List[String],
      slots: => Option[AvroProbe.Slots[A]],
  )(using codecB: AvroCodec[B]): AvroPrism[B] =
    widenPathStep[B](
      PathStep.Field(
        AvroWalk.resolveFieldName(
          rootSchemaCached,
          path,
          scalaName,
          declIdx,
          caseNames,
          "AvroPrism.field",
          parent => AvroProbe.fieldName(codec, codecB, slots, declIdx, parent),
        )
      )
    )

  /** Extend the Leaf path by an EXPLICIT schema field name — the escape hatch for a hand-written
    * codec whose schema field order diverges from case-class declaration order (position resolution
    * would land on the wrong field). Used by [[fieldNamed]].
    */
  private[avro] def widenPathNamed[B](schemaName: String)(using
      codecB: AvroCodec[B]
  ): AvroPrism[B] =
    AvroWalk.requireFieldNamed(rootSchemaCached, path, schemaName, "AvroPrism.fieldNamed")
    widenPathStep[B](PathStep.Field(schemaName))

  /** Extend by an array-index step. Used by [[at]]. */
  private[avro] def widenPathIndex[B](i: Int)(using codecB: AvroCodec[B]): AvroPrism[B] =
    widenPathStep[B](PathStep.Index(i))

  /** Extend by a union-branch step. Used by `.union[Branch]`. */
  private[avro] def widenPathUnion[B](
      branchName: String
  )(using codecB: AvroCodec[B]): AvroPrism[B] =
    widenPathStep[B](PathStep.UnionBranch(branchName))

  private def widenPathStep[B](
      step: PathStep
  )(using codecB: AvroCodec[B]): AvroPrism[B] =
    val newPath = new Array[PathStep](path.length + 1)
    System.arraycopy(path, 0, newPath, 0, path.length)
    newPath(path.length) = step
    new AvroPrism[B](new AvroFocus.Leaf[B](newPath, codecB), rootSchemaCached, conditionalMode)

  /** Hand off as an `AvroPrism` whose focus is a Fields focus over the selected fields. Used by
    * `.fields`. `scalaNames` / `declIdxs` align 1:1 in selector order; each is resolved to the
    * actual schema field name by the probe, then by name, then by position (issues #35, #95, #100)
    * so the parent-record overlay hits under any codec name transform.
    *
    * The probe here is the WEAKER variant — [[AvroProbe.fieldNameByChange]], which accepts a single
    * moved slot — because a `.fields` call site holds the NamedTuple codec, not the selected
    * fields' own codecs, so there is no expected value to compare a slot against.
    */
  private[avro] def toFieldsPrism[B](
      scalaNames: Array[String],
      declIdxs: Array[Int],
      caseNames: List[String],
      slots: => Option[AvroProbe.Slots[A]],
  )(using codecB: AvroCodec[B]): AvroPrism[B] =
    new AvroPrism[B](
      new AvroFocus.Fields[B](
        path,
        resolveFieldNames(scalaNames, declIdxs, caseNames, slots),
        codecB
      ),
      rootSchemaCached,
      conditionalMode,
    )

  /** Resolve a selector-order batch of `(scalaName, declIdx)` to schema field names against this
    * prism's parent record. Shared by [[toFieldsPrism]].
    */
  private def resolveFieldNames(
      scalaNames: Array[String],
      declIdxs: Array[Int],
      caseNames: List[String],
      slots: => Option[AvroProbe.Slots[A]],
  ): Array[String] =
    Array.tabulate(scalaNames.length)(i =>
      AvroWalk.resolveFieldName(
        rootSchemaCached,
        path,
        scalaNames(i),
        declIdxs(i),
        caseNames,
        "AvroPrism.fields",
        parent => AvroProbe.fieldNameByChange(codec, slots, declIdxs(i), parent),
      )
    )

  /** Hand off as an `AvroTraversal[B]` over the iterated element type. Used by `.each`. */
  private[avro] def toTraversal[B](using codecB: AvroCodec[B]): AvroTraversal[B] =
    new AvroTraversal[B](
      path,
      new AvroFocus.Leaf[B](Array.empty[PathStep], codecB),
      rootSchemaCached,
      conditionalMode,
    )

end AvroPrism

object AvroPrism:

  /** Root `AvroPrism[S]`, summoning the schema from the codec (`AvroCodec[S].schema`), with
    * `ConditionalMode.Strict`: a write that finds no focus is refused. The reader schema always
    * matches the codec's — there is no explicit-schema overload, since a reader schema diverging
    * from its codec is a footgun (silent misreads on structural drift).
    */
  def codecPrism[S](using codec: AvroCodec[S]): AvroPrism[S] =
    codecPrism[S](ConditionalMode.Strict)

  /** [[codecPrism]] with the given miss handling. */
  def codecPrism[S](mode: ConditionalMode)(using codec: AvroCodec[S]): AvroPrism[S] =
    new AvroPrism[S](new AvroFocus.Leaf[S](Array.empty[PathStep], codec), codec.schema, mode)

  /** `.field(_.x)` — drill via selector lambda. */
  extension [A](o: AvroPrism[A])

    transparent inline def field[B](
        inline selector: A => B
    )(using codecB: AvroCodec[B]): AvroPrism[B] =
      ${ AvroPrismMacro.fieldImpl[A, B]('o, 'selector, 'codecB) }

  /** `.fieldNamed[B]("schema_name")` — drill by the EXPLICIT schema field name, bypassing
    * resolution entirely. The escape hatch for a hand-written codec the resolver cannot read (a
    * field list that both renames beyond recognition and reorders, a column bearing another field's
    * name, two columns normalising alike); the common (derived / order-preserving /
    * name-transformed) codecs need `.field(_.x)` instead, which resolves the name for you.
    *
    * The name is CHECKED against the schema it will be looked up in, at construction (issue #95): a
    * name the record does not carry throws rather than Missing silently at runtime. A MAP parent is
    * carved out — `.fieldNamed` is also how a map KEY is addressed, and an absent key is data, not
    * a mistake. To feature-detect a RECORD field, ask the schema: `codec.schema.getField(name)`.
    */
  extension [A](o: AvroPrism[A])

    def fieldNamed[B](schemaName: String)(using codecB: AvroCodec[B]): AvroPrism[B] =
      o.widenPathNamed[B](schemaName)

  /** `.at(i)` — drill into the i-th array element / map entry. */
  extension [A](o: AvroPrism[A])

    transparent inline def at(i: Int): Any =
      ${ AvroPrismMacro.atImpl[A]('o, 'i) }

  /** `.union[Branch]` — drill into a union alternative by branch type. */
  extension [A](o: AvroPrism[A])

    transparent inline def union[Branch]: Any =
      ${ AvroPrismMacro.unionImpl[A, Branch]('o) }

  /** `.each` — split into an `AvroTraversal` over the iterated array. */
  extension [A](o: AvroPrism[A])

    transparent inline def each: Any =
      ${ AvroPrismMacro.eachImpl[A]('o) }

  /** `.fields(_.a, _.b, ...)` — focus a NamedTuple over selected fields.
    *
    * The `AvroCodec` for the synthesised NamedTuple is summoned at the call site; with no
    * hand-written given in scope it auto-derives through kindlings. The 22-selector ceiling is
    * gone: up to 22 selectors the focus is spelled `TupleN` and hearth builds it with that tuple's
    * constructor; at 23 and above the focus type IS a `*:` cons chain, which hearth ≥ 0.4.2 builds
    * through `Tuple.fromArray` instead. (Both spellings are needed — hearth's constructor branch
    * below 23 cannot build a cons chain, and there is no `TupleN` above 22.)
    *
    * That is not the same as "unbounded". `.fields` selects from a case class, so '''254 selectors
    * is a hard, permanent ceiling''' — the JVM caps a parameter list at 254 slots and a 255-field
    * case class does not compile at all. Well below that, the binding limit is the compiler
    * thread's stack, because the derivation recurses per field: measured, `-Xss1m` (the JVM
    * default) tops out around 32 selectors, `-Xss4m` around 150, and `-Xss8m` — what this repo's
    * `.jvmopts` sets — reaches 254. A downstream build gets none of that automatically, so raise
    * `-Xss` there before concluding a cover is too wide. Compile time is the third cost: the
    * derivation grows superlinearly in arity, so a wide cover may also want a higher
    * `-Xmacro-settings:avroDerivation.timeout=30s` — the unit suffix is required, a bare integer is
    * silently ignored. (Issue #96.)
    */
  extension [A](o: AvroPrism[A])

    transparent inline def fields(inline selectors: (A => Any)*): Any =
      ${ AvroPrismMacro.fieldsImpl[A]('o, 'selectors) }

end AvroPrism
