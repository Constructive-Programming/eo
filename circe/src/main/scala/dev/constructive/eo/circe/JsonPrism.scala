package dev.constructive.eo.circe

import cats.data.{Chain, Ior}
import dev.constructive.eo.data.{Affine, Conditional, ConditionalMode}
import io.circe.{Decoder, Encoder, Json}

/** Specialised optic from [[io.circe.Json]] to native `A`, whose writes can be refused.
  *
  * {{{
  *   JsonPrism[A] <: Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A], Affine]
  *   type X = (Conditional[JsonFailure, Json], A => Json)  // Fst = miss pass-through; Snd = writer
  * }}}
  *
  * A write returns `Conditional[JsonFailure, Json]`: the rewritten document itself on success (no
  * wrapper), or a [[dev.constructive.eo.data.Rejection]] listing why it was refused — the focus was
  * missing (under `ConditionalMode.Strict`), the focus did not decode (in either mode), the
  * caller's function refused, or a `String` input did not parse. Under `ConditionalMode.Lenient` a
  * missing focus passes the input through instead.
  *
  * '''Path and codec.''' A `JsonPrism[A]` is two optics fused: a path into the document (an
  * Optional onto the raw `Json` there — [[raw]]) and the codec for `A` (a partial read, a build). A
  * missing path follows the mode. A focus that is there but does not decode is a read failure:
  * `modify` / `place` / `replace` refuse it with `DecodeFailed` in both modes, so corrupt data
  * never passes through silently. `create` writes at the path without reading: it overwrites
  * whatever is there. The mode is fixed at construction (`codecPrism[S]` is `Strict`;
  * `codecPrism[S](ConditionalMode.Lenient)` or [[withConditionalMode]] picks the other) and every
  * derived optic (`.field`, `.at`, `.each`, `.fields`, [[raw]]) keeps it.
  *
  * '''Two usage modes''' — pick deliberately:
  *
  *   - '''Layer on an existing model''' (hot-path edits): you keep decoding your case class
  *     elsewhere and use a prism for the one or two fields on the hot path.
  *   - '''Replace the materialised model''' (optics-as-evidence): the `Json` — or the wire
  *     `String`, parsed on the fly — IS the data structure. `json.as[Whole]` never runs — do NOT go
  *     looking for a whole-document decode step; not needing one is the point. Hold the `Json` and
  *     read/write individual fields through `codecPrism` with leaf codecs only. Consuming code then
  *     follows the standard doctrine — consume via capability, construct via optic — leaving the
  *     CARRIER generic:
  *     {{{
  *     def widenStreet[T](t: T)(using cw: CanWrite[T, JsonFailure, String]): Conditional[JsonFailure, T] =
  *       t.write[String, JsonFailure](_ => "Broadway")
  *     }}}
  *     and a `JsonPrism` given at the use site is the evidence that instantiates `T = Json`. See
  *     the migration recipe in the circe integration docs.
  *
  * '''An Optional, not a Prism.''' A drilled focus lives INSIDE a document, so rebuilding needs the
  * siblings — which a `Prism`'s `from(reverseGet)` cannot see (it gets the focus alone). Carrying
  * the source on the `Affine` seam fixes that at the carrier level: `to` captures a writer over the
  * walk it already did, and `from(Hit)` applies it — so `.modify` / `.replace` preserve siblings
  * whether called directly, upcast to `Optic[…, Affine]`, or composed via `andThen`. Only the root
  * full-cover prism is also a lawful Prism, and [[reverseGet]] stays for it. Mirrors
  * `dev.constructive.eo.avro.AvroRecordPrism`.
  *
  * Reads stay `Ior`-bearing: [[get]] accumulates `Chain[JsonFailure]`; [[getOptionUnsafe]] is the
  * silent read.
  *
  * '''Laws & preconditions.''' A lawful fallible optic (`ConditionalWriteLaws`, through its own
  * `modify` / `place`) in either mode, with no round trip assumed: the codec may be lossy or
  * asymmetric. `modify` is read-then-`place`, the last `place` wins, a written document is
  * canonical, and a refusal is returned as is, never written. A `Rejection` is never a JSON value,
  * so success and refusal are told apart by one type test. Laws hold up to circe's structural
  * `Json` equality.
  *
  * Storage decomposition: a `JsonPrism[A]` holds a `JsonFocus` (Leaf vs Fields).
  */
final class JsonPrism[A] private[circe] (
    private[circe] val focus: JsonFocus[A],
    final val conditionalMode: ConditionalMode,
) extends JsonOpticOps[A, Affine]:

  /** Existential seam: `Fst[X]` = the miss's pass-through (for a missing path the source when
    * lenient and a rejection when strict; for a focus that does not decode its `DecodeFailed`
    * rejection); `Snd[X]` = the single-walk sibling-preserving writer captured by [[to]].
    */
  type X = (Conditional[JsonFailure, Json], A => Json)

  /** The focus's storage path (`path` for a Leaf focus, `parentPath` for a Fields focus). */
  private[circe] def path: Array[PathStep] = focus match
    case l: JsonFocus.Leaf[A]   => l.path
    case f: JsonFocus.Fields[A] => f.parentPath

  /** Codec accessors — kept for the `widenPath*` paths and external readers. */
  private[circe] def encoder: Encoder[A] = focus.encoder
  private[circe] def decoder: Decoder[A] = focus.decoder

  /** Dynamic field sugar — `codecPrism[Person].name` lowers to `codecPrism[Person].field(_.name)`.
    * Compile-time checked against `A`'s case fields; the field's codecs are summoned at the call
    * site, so the result is a precisely-typed child `JsonPrism`.
    */
  transparent inline def selectDynamic(inline name: String): Any =
    ${ JsonPrismMacro.selectFieldImpl[A]('{ this }, 'name) }

  // ---- Abstract Optic members ---------------------------------------

  /** Navigate + decode in ONE walk. Hit carries the decoded focus and a writer that splices a new
    * focus back into the SOURCE json (siblings preserved); Miss carries what a write returns — for
    * a missing path the source (lenient) or the reason as a rejection (strict), for a focus that
    * does not decode the `DecodeFailed` rejection.
    */
  def to(json: Json): Affine[X, A] = focus.to(json, conditionalMode)

  /** Rebuild: Hit applies the captured writer to the new focus, unless that focus is already a
    * rejection, which is returned as is; Miss returns its pass-through.
    */
  def from(aff: Affine[X, Conditional[JsonFailure, A]]): Conditional[JsonFailure, Json] =
    aff.fold(identity, (write, b) => Conditional.rebuildWith(b)(write))

  /** This prism with another [[dev.constructive.eo.data.ConditionalMode]]; same path and codecs. */
  def withConditionalMode(mode: ConditionalMode): JsonPrism[A] = new JsonPrism[A](focus, mode)

  // ---- Read surface (single-focus specific) -------------------------

  /** Read the focus. `String` input is parsed first (parse failures arrive as
    * `JsonFailure.ParseFailed`); navigation / decode failures surface as `Ior.Left(chain)`.
    */
  def get(input: Json | String): Ior[Chain[JsonFailure], A] =
    JsonFailure.parseInputIor(input).flatMap(focus.readIor)

  /** Encode `a` standalone. Lawful only for the ROOT full-cover prism (a real `Prism.reverseGet`);
    * on a drilled prism it cannot restore siblings, which is why the Optic seam carries the source
    * instead of calling this. Kept for root full-cover users and the reverseGet round-trip laws.
    */
  inline def reverseGet(a: A): Json = focus.encoder(a)

  /** Re-focus this prism on the '''raw `Json` subtree''': same path, same walk, but the focus is
    * the focused node itself (identity codecs) — no typed decode ever runs. For a `.fields` prism
    * the path addresses the PARENT node, so `raw` focuses that parent. The seam for format-level
    * consumers that transform the subtree as a document of its own — e.g. the avro bridge's
    * structural `.avro` face (`dev.constructive.eo.avro.circe`). Mirrors
    * `dev.constructive.eo.jsoniter.JsoniterPrism.raw`.
    */
  def raw: JsonPrism[Json] =
    new JsonPrism[Json](
      new JsonFocus.Leaf[Json](path, Encoder[Json], Decoder[Json]),
      conditionalMode
    )

  /** Silent read — `None` on any parse / navigation / decode failure. */
  inline def getOptionUnsafe(input: Json | String): Option[A] =
    focus.readImpl(JsonFailure.parseInputUnsafe(input))

  // ---- JsonOpticOps wiring ------------------------------------------

  protected def writeJson(json: Json, f: JsonFocus.Rewrite[A]): Conditional[JsonFailure, Json] =
    focus.write(json, f, conditionalMode)

  protected def transformJson(json: Json, f: Json => Json): Conditional[JsonFailure, Json] =
    focus.transform(json, f, conditionalMode)

  protected def createJson(json: Json, a: A): Conditional[JsonFailure, Json] =
    focus.create(json, a, conditionalMode)

  // ---- Path widening (used by the macro extensions) ----------------

  /** Extend the Leaf path by a field step. Used by [[field]] / `selectDynamic`. */
  private[circe] def widenPath[B](
      step: String
  )(using encB: Encoder[B], decB: Decoder[B]): JsonPrism[B] =
    widenPathStep[B](PathStep.Field(step))

  /** Extend by an array-index step. Used by [[at]]. */
  private[circe] def widenPathIndex[B](
      i: Int
  )(using encB: Encoder[B], decB: Decoder[B]): JsonPrism[B] =
    widenPathStep[B](PathStep.Index(i))

  private def widenPathStep[B: Encoder: Decoder](step: PathStep): JsonPrism[B] =
    new JsonPrism[B](
      new JsonFocus.Leaf[B](PathSteps.appended(path, step), Encoder[B], Decoder[B]),
      conditionalMode
    )

  /** Hand off as a `JsonTraversal[B]` over the iterated element type. Used by `.each`. */
  private[circe] def toTraversal[B](using
      encB: Encoder[B],
      decB: Decoder[B],
  ): JsonTraversal[B] =
    new JsonTraversal[B](
      path,
      new JsonFocus.Leaf[B](Array.empty[PathStep], encB, decB),
      conditionalMode,
    )

  /** Hand off as a `JsonPrism[B]` with a Fields focus over `fieldNames`. Used by `.fields`. */
  private[circe] def toFieldsPrism[B: Encoder: Decoder](fieldNames: Array[String]): JsonPrism[B] =
    new JsonPrism[B](
      new JsonFocus.Fields[B](path, fieldNames, Encoder[B], Decoder[B]),
      conditionalMode
    )

object JsonPrism:

  /** Construct a root-level `JsonPrism[S]` — the focus is a Leaf with empty path — with
    * `ConditionalMode.Strict`: a write that finds no focus is refused.
    */
  def apply[S](using enc: Encoder[S], dec: Decoder[S]): JsonPrism[S] =
    apply[S](ConditionalMode.Strict)

  /** Construct a root-level `JsonPrism[S]` with the given miss handling. */
  def apply[S](mode: ConditionalMode)(using enc: Encoder[S], dec: Decoder[S]): JsonPrism[S] =
    new JsonPrism[S](new JsonFocus.Leaf[S](Array.empty[PathStep], enc, dec), mode)

  /** `.field(_.x)` — drill via selector lambda. */
  extension [A](o: JsonPrism[A])

    transparent inline def field[B](
        inline selector: A => B
    )(using encB: Encoder[B], decB: Decoder[B]): JsonPrism[B] =
      ${ JsonPrismMacro.fieldImpl[A, B]('o, 'selector, 'encB, 'decB) }

  /** `.at(i)` — drill into the i-th array element. */
  extension [A](o: JsonPrism[A])

    transparent inline def at(i: Int): Any =
      ${ JsonPrismMacro.atImpl[A]('o, 'i) }

  /** `.each` — split into a `JsonTraversal` over the iterated array. */
  extension [A](o: JsonPrism[A])

    transparent inline def each: Any =
      ${ JsonPrismMacro.eachImpl[A]('o) }

  /** `.fields(_.a, _.b, ...)` — focus a NamedTuple over selected fields. */
  extension [A](o: JsonPrism[A])

    transparent inline def fields(inline selectors: (A => Any)*): Any =
      ${ JsonPrismMacro.fieldsImpl[A]('o, 'selectors) }
