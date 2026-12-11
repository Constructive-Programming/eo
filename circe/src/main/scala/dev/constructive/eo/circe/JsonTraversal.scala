package dev.constructive.eo.circe

import scala.annotation.tailrec

import cats.data.{Chain, Ior, NonEmptyChain}
import dev.constructive.eo.data.*
import io.circe.{Decoder, Encoder, Json}

import JsonWalk.{getOrElse, settle, WalkResult}

/** Multi-focus counterpart to [[JsonPrism]]: walks the JSON to some array, then applies the focus
  * update to every element. Two pieces: `prefix: Array[PathStep]` (root-to-array, walked once) and
  * `focus: JsonFocus[A]` (per-element). The Leaf-vs-Fields split lives in `focus`.
  *
  * {{{
  *   JsonTraversal[A] <: Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A],
  *                             MultiFocus[PSVec]]
  * }}}
  *
  * Writes are '''all-or-nothing''': every element's refusal is collected into one
  * [[dev.constructive.eo.data.Rejection]] (in element order) and no partially rewritten document is
  * ever returned. What counts as a refusal follows the [[conditionalMode]] (inherited from the
  * prism it came from): under `ConditionalMode.Strict` a missing prefix and an element whose focus
  * is missing are refusals; under `ConditionalMode.Lenient` they are skipped (the prefix miss
  * returns the input, the element keeps its JSON). An element whose focus is there but does not
  * decode refuses `modify` / `place` in either mode; `create` overwrites it. A refusal from the
  * caller's function is always one. Reads stay `Ior`-bearing ([[getAll]]) or silent
  * ([[getAllUnsafe]]).
  */
final class JsonTraversal[A] private[circe] (
    private[circe] val prefix: Array[PathStep],
    private[circe] val focus: JsonFocus[A],
    final val conditionalMode: ConditionalMode,
) extends JsonOpticOps[A, MultiFocus[PSVec]],
      dev.constructive.eo.optics.NoSingleRead[Json]:

  /** Reassembly context: the source (or, on a prefix miss, the write's result already — the source
    * when lenient, a rejection when strict), the walked array's elements (`null` on a prefix miss),
    * and, per element, why its focus is missing (a [[JsonFocus.Missed]], `null` for a hit; the
    * whole array `null` when every element hit). No writer and no rejection is built by a read:
    * `from` re-walks each hit and turns each reason into its result.
    */
  type X = (Conditional[JsonFailure, Json], Vector[Json] | Null, Array[Any] | Null)

  /** Compat shim — historically the suffix was a bare `val`; the read-side accessor is preserved
    * for `widenSuffix*` macro extensions.
    */
  private[circe] def suffix: Array[PathStep] = focus match
    case l: JsonFocus.Leaf[A]   => l.path
    case f: JsonFocus.Fields[A] => f.parentPath

  private[circe] def encoder: Encoder[A] = focus.encoder
  private[circe] def decoder: Decoder[A] = focus.decoder

  // ---- Dynamic field sugar -----------------------------------------

  /** Dynamic field sugar — `traversal.name` lowers to `traversal.field(_.name)`. Compile-time
    * checked against `A`'s case fields; codecs for the field type are summoned at the call site.
    */
  transparent inline def selectDynamic(inline name: String): Any =
    ${ JsonPrismMacro.selectFieldTraversalImpl[A]('{ this }, 'name) }

  // ---- Read surface (multi-focus specific) --------------------------

  /** Read every focus. `String` input is parsed first; a prefix-walk miss (or non-array terminal)
    * is `Ior.Left(chain)`, per-element failures accumulate — elements that fail drop out of the
    * Vector while their failures join the chain (`Ior.Both`).
    */
  def getAll(input: Json | String): Ior[Chain[JsonFailure], Vector[A]] =
    JsonFailure.parseInputIor(input).flatMap(getAllIor)

  /** Silent read — prefix miss yields `Vector.empty`; undecodable elements are dropped. */
  inline def getAllUnsafe(input: Json | String): Vector[A] =
    val json = JsonFailure.parseInputUnsafe(input)
    walkPrefixOpt(json).fold(Vector.empty[A])(arr => arr.flatMap(focus.readImpl))

  // ---- Path extension (used by field / at / selectDynamic macros) --

  private[circe] def widenSuffix[B](
      step: String
  )(using encB: Encoder[B], decB: Decoder[B]): JsonTraversal[B] =
    widenSuffixStep[B](PathStep.Field(step))

  private[circe] def widenSuffixIndex[B](
      i: Int
  )(using encB: Encoder[B], decB: Decoder[B]): JsonTraversal[B] =
    widenSuffixStep[B](PathStep.Index(i))

  private def widenSuffixStep[B: Encoder: Decoder](step: PathStep): JsonTraversal[B] =
    new JsonTraversal[B](
      prefix,
      new JsonFocus.Leaf[B](PathSteps.appended(suffix, step), Encoder[B], Decoder[B]),
      conditionalMode
    )

  /** Hand off as a multi-field traversal whose focus is `JsonFocus.Fields` over `fieldNames`. */
  private[circe] def toFieldsTraversal[B: Encoder: Decoder](
      fieldNames: Array[String]
  ): JsonTraversal[B] =
    new JsonTraversal[B](
      prefix,
      new JsonFocus.Fields[B](suffix, fieldNames, Encoder[B], Decoder[B]),
      conditionalMode
    )

  // ---- Optic seam ---------------------------------------------------

  /** Walk the prefix once and read every element's focus; the hits' foci, in element order. */
  def to(json: Json): MultiFocus[PSVec][X, A] =
    JsonWalk.readPath(json, prefix).flatMap(walkedArray) match
      case Left(failure) =>
        MultiFocus(
          ((failure: WalkResult).settle(json, conditionalMode), null, null),
          PSVec.empty[A]
        )
      case Right(arr) =>
        val n = arr.length
        val foci = new Array[Any](n)
        @tailrec def loop(i: Int, k: Int, misses: Array[Any] | Null): MultiFocus[PSVec][X, A] =
          if i == n then
            val hits: PSVec[A] =
              if k == n then PSVec.unsafeWrap[A](foci)
              else if k == 0 then PSVec.empty[A]
              else
                val tight = new Array[Any](k)
                System.arraycopy(foci, 0, tight, 0, k)
                PSVec.unsafeWrap[A](tight)
            MultiFocus((json, arr, misses), hits)
          else
            focus.readInto(arr(i), foci, k) match
              case null   => loop(i + 1, k + 1, misses)
              case reason =>
                val m = if misses == null then new Array[Any](n) else misses
                m(i) = reason
                loop(i + 1, k, m)
        loop(0, 0, null)

  /** All-or-nothing rebuild: every element's new JSON (the next focus placed at a hit) or its
    * refusal (a rejected focus, a focus that does not decode, or a strict element miss); one
    * rejection with every failure, or the source with the array replaced.
    */
  def from(mf: MultiFocus[PSVec][X, Conditional[JsonFailure, A]]): Conditional[JsonFailure, Json] =
    val (source, elems, misses) = mf.context
    elems match
      case null                => source
      case elems: Vector[Json] =>
        val foci = mf.foci
        val out = Vector.newBuilder[Conditional[JsonFailure, Json]]
        out.sizeHint(elems.length)
        @tailrec def rebuild(i: Int, k: Int): Unit =
          if i < elems.length then
            val reason: Any = if misses == null then null else misses(i)
            if reason == null then
              out += Conditional.rebuildWith(foci(k))(focus.placeAt(elems(i), _))
              rebuild(i + 1, k + 1)
            else
              out += JsonFocus.missed(
                elems(i),
                reason.asInstanceOf[JsonFocus.Missed],
                conditionalMode
              )
              rebuild(i + 1, k)
        rebuild(0, 0)
        // The prefix resolved in `to`, so this splice cannot miss.
        Conditional.rebuildWith(allOrNothing(out.result())) { arr =>
          JsonWalk.modifyPath(source.asInstanceOf[Json], prefix)(_ => arr).getOrElse(arr)
        }

  /** This traversal with another [[dev.constructive.eo.data.ConditionalMode]]; same paths and
    * codecs.
    */
  def withConditionalMode(mode: ConditionalMode): JsonTraversal[A] =
    new JsonTraversal[A](prefix, focus, mode)

  // ---- Prefix walks -------------------------------------------------

  private def walkedArray(cur: Json): Either[JsonFailure, Vector[Json]] =
    cur.asArray.toRight(JsonFailure.NotAnArray(JsonWalk.terminalOf(prefix)))

  private def walkPrefixOpt(json: Json): Option[Vector[Json]] =
    JsonWalk.readPath(json, prefix).toOption.flatMap(_.asArray)

  private def walkPrefixIor(
      json: Json
  ): Either[Ior.Left[Chain[JsonFailure]], Vector[Json]] =
    JsonWalk
      .readPath(json, prefix)
      .flatMap(walkedArray)
      .left
      .map(failure => Ior.Left(Chain.one(failure)))

  // ---- Fused writes (JsonOpticOps hooks) -----------------------------

  protected def writeJson(json: Json, f: JsonFocus.Rewrite[A]): Conditional[JsonFailure, Json] =
    mapElements(json)(focus.write(_, f, conditionalMode))

  protected def transformJson(json: Json, f: Json => Json): Conditional[JsonFailure, Json] =
    mapElements(json)(focus.transform(_, f, conditionalMode))

  protected def createJson(json: Json, a: A): Conditional[JsonFailure, Json] =
    mapElements(json)(focus.create(_, a, conditionalMode))

  /** One fused prefix walk: rewrite every element of the focused array all-or-nothing and splice
    * the new array back on the way up. A non-array terminal is a miss.
    */
  private def mapElements(json: Json)(
      elemUpdate: Json => Conditional[JsonFailure, Json]
  ): Conditional[JsonFailure, Json] =
    JsonWalk
      .modifyPath(json, prefix) { cur =>
        cur.asArray match
          case Some(arr) => allOrNothing(arr.map(elemUpdate))
          case None      => JsonFailure.NotAnArray(JsonWalk.terminalOf(prefix))
      }
      .settle(json, conditionalMode)

  private def getAllIor(json: Json): Ior[Chain[JsonFailure], Vector[A]] =
    walkPrefixIor(json) match
      case Left(l)    => l
      case Right(arr) =>
        // A failed element drops out; its failures join the chain in element order.
        val (failures, values) =
          arr.foldLeft((Chain.empty[JsonFailure], Vector.empty[A])) { (acc, elem) =>
            focus.readIor(elem) match
              case Ior.Right(a)    => (acc._1, acc._2 :+ a)
              case Ior.Left(es)    => (acc._1 ++ es, acc._2)
              case Ior.Both(es, a) => (acc._1 ++ es, acc._2 :+ a)
          }
        if failures.isEmpty then Ior.Right(values) else Ior.Both(failures, values)

  /** All-or-nothing: the element vector as a new array, or one rejection carrying every element's
    * failures in element order. A success allocates nothing beyond the array node.
    */
  private def allOrNothing(
      elems: Vector[Conditional[JsonFailure, Json]]
  ): Conditional[JsonFailure, Json] =
    val failures =
      elems.foldLeft(Chain.empty[JsonFailure])((acc, w) => w.fold(acc ++ _.toChain, _ => acc))
    NonEmptyChain.fromChain(failures) match
      case Some(es) => Conditional.rejectAll(es)
      // No element is a rejection, so every element is a Json: the vector is reused as is.
      case None => Json.fromValues(elems.asInstanceOf[Vector[Json]])

object JsonTraversal:

  /** `.field(_.x)` sugar — extend the suffix by a named field. */
  extension [A](t: JsonTraversal[A])

    transparent inline def field[B](
        inline selector: A => B
    )(using encB: Encoder[B], decB: Decoder[B]): JsonTraversal[B] =
      ${ JsonPrismMacro.fieldTraversalImpl[A, B]('t, 'selector, 'encB, 'decB) }

  /** `.at(i)` sugar — extend the suffix by an array index. */
  extension [A](t: JsonTraversal[A])

    transparent inline def at(i: Int): Any =
      ${ JsonPrismMacro.atTraversalImpl[A]('t, 'i) }

  /** `.fields(_.a, _.b, ...)` — focus a NamedTuple per element. */
  extension [A](t: JsonTraversal[A])

    transparent inline def fields(inline selectors: (A => Any)*): Any =
      ${ JsonPrismMacro.fieldsTraversalImpl[A]('t, 'selectors) }
