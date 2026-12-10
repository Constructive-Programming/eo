package dev.constructive.eo.circe

import cats.data.{Chain, Ior, NonEmptyChain}
import dev.constructive.eo.data
import dev.constructive.eo.data.{Affine, Conditional, ConditionalMode}
import io.circe.*

import JsonWalk.{getOrElse, settle, WalkResult}

/** Focus on a value of type `A` somewhere inside a `Json`. Storage decomposition along two axes:
  *
  *   1. Where the focus lives — at a leaf reached by a path (Leaf), or as a NamedTuple assembled
  *      from selected fields under a parent record (Fields).
  *   2. Single- vs multi-focus — applied once at the root ([[JsonPrism]]) or per-element after a
  *      prefix walk ([[JsonTraversal]]).
  *
  * Each focus exposes the optic seam ([[to]]), three fused writes returning
  * `Conditional[JsonFailure, Json]` (a miss settles per
  * [[dev.constructive.eo.data.ConditionalMode]]), and two reads.
  */
sealed abstract private[circe] class JsonFocus[A]:

  /** Codec for `A`. Leaf: user's `Encoder[A]` / `Decoder[A]`. Fields: synthesised NT codec. */
  private[circe] def encoder: Encoder[A]
  private[circe] def decoder: Decoder[A]

  /** Terminal path step — used by failure surfaces. `PathStep.Field("")` for root-level focuses. */
  protected def terminalStep: PathStep

  /** Read counterpart of the writes — decode → `Ior.Right(a)` or `Ior.Left(chain)`. */
  final protected def decodeOrLeft(cur: Json): Ior[Chain[JsonFailure], A] =
    decoder.decodeJson(cur) match
      case Right(a) => Ior.Right(a)
      case Left(df) => Ior.Left(Chain.one(JsonFailure.DecodeFailed(terminalStep, df)))

  /** The optic seam at a walked focus `cur`: a success is a hit carrying `writer`, which places a
    * new focus back into the source; a decode failure is a miss whose pass-through is the
    * `DecodeFailed` rejection in EITHER mode — the focus is there but does not read, so every write
    * through the seam refuses with it (`ConditionalMode` governs absence only).
    */
  final protected inline def decodeHit(cur: Json)(
      inline writer: A => Json
  ): Affine[JsonFocus.Seam[A], A] =
    decoder.decodeJson(cur) match
      case Left(df) =>
        new Affine.Miss[JsonFocus.Seam[A]](
          Conditional.reject(JsonFailure.DecodeFailed(terminalStep, df))
        )
      case Right(a) => new Affine.Hit[JsonFocus.Seam[A], A](writer, a)

  /** [[readInto]]'s decode of a walked focus `cur`: into `out(k)`, `null` returned, or its
    * `DecodeFailed`.
    */
  final protected def decodeInto(cur: Json, out: Array[Any], k: Int): JsonFailure | Null =
    decoder.decodeJson(cur) match
      case Right(a) =>
        out(k) = a
        null
      case Left(df) => JsonFailure.DecodeFailed(terminalStep, df)

  /** The terminal frame of a fused write: decode `cur`, apply `f` (which may refuse), re-encode
    * through `encode`. A decode failure or a refusal aborts the walk, so no partial rebuild is
    * observable. A decode failure is a rejection, not a miss: `settle` returns it in either
    * `ConditionalMode` (a focus that does not read never passes through a write).
    */
  final protected inline def decodeWrite(cur: Json, f: A => Conditional[JsonFailure, A])(
      inline encode: A => Json
  ): WalkResult =
    decoder.decodeJson(cur) match
      case Right(a) => Conditional.rebuildWith(f(a))(b => encode(b))
      case Left(df) => Conditional.reject(JsonFailure.DecodeFailed(terminalStep, df))

  /** A miss on the optic seam: the reason as a rejection when strict, the source when lenient (no
    * failure chain is built then).
    */
  final protected def missWith(json: Json, failure: JsonFailure, mode: ConditionalMode): Affine[
    JsonFocus.Seam[A],
    A,
  ] =
    new Affine.Miss[JsonFocus.Seam[A]]((failure: WalkResult).settle(json, mode))

  /** Navigate + decode the focus in ONE walk, and capture a writer that places a new focus back
    * into the SOURCE json (preserving siblings) — backs [[JsonPrism]]'s `Affine` `to`/`from` seam
    * so a generic/composed `.modify` rebuilds around the original document rather than
    * reconstructing the focus standalone. A navigation failure is a `Miss` settled per `mode`; a
    * decode failure is a `Miss` carrying its rejection in either mode (see [[decodeHit]]). Mirrors
    * `dev.constructive.eo.avro.AvroFocus.navigateForWrite`.
    */
  def to(json: Json, mode: ConditionalMode): Affine[JsonFocus.Seam[A], A]

  /** Place `b` at the focus of `json`, siblings kept: the writer [[to]] captures, re-walking the
    * path on invocation. Called only where the read just resolved on this same immutable `json`, so
    * the walk cannot miss; its fallback is dead.
    */
  def placeAt(json: Json, b: A): Json

  /** Read the focus at `json` into `out(k)` and return `null`, or return why there is none: a
    * [[JsonFailure]] (a `DecodeFailed` when it is there but does not decode), or every missing
    * field of a Fields focus. No seam, no writer, no rejection: a traversal's read pays for none of
    * them, and [[JsonFocus.missed]] turns the reason into a write's result only when a write needs
    * it.
    */
  def readInto(json: Json, out: Array[Any], k: Int): JsonFocus.Missed | Null

  /** Decode the focus, apply `f` (which may refuse), re-encode in place — one fused walk. */
  def write(json: Json, f: JsonFocus.Rewrite[A], mode: ConditionalMode): JsonFocus.Conditional

  /** Rewrite the raw `Json` at the focus — no decode. */
  def transform(json: Json, f: Json => Json, mode: ConditionalMode): JsonFocus.Conditional

  /** Overwrite whatever is at the focus's address with the encoding of `a` — no decode of the old
    * focus, so it also writes over one that does not read.
    */
  def create(json: Json, a: A, mode: ConditionalMode): JsonFocus.Conditional

  def readIor(json: Json): Ior[Chain[JsonFailure], A]

  /** Silent read — `None` on any failure. */
  def readImpl(json: Json): Option[A]

private[circe] object JsonFocus:

  /** The `Affine` leftover of a circe focus: the miss's pass-through (`Fst`) and the
    * sibling-preserving writer (`Snd`).
    */
  type Seam[A] = (Conditional, A => Json)

  /** A caller's write function: the new focus, or a refusal. */
  type Rewrite[A] = A => data.Conditional[JsonFailure, A]

  /** What a write returns: the new document, or a refusal. */
  type Conditional = data.Conditional[JsonFailure, Json]

  /** Why [[JsonFocus.readInto]] found no focus: a [[JsonFailure]], or every missing field of a
    * Fields focus.
    */
  type Missed = JsonFailure | NonEmptyChain[JsonFailure]

  /** What a write through the seam returns for an element `json` whose focus [[JsonFocus.readInto]]
    * missed for `reason`: a focus that does not decode refuses in either mode, an absent one is
    * settled per `mode` — every missing field in a strict rejection, `json` itself when lenient.
    */
  def missed(json: Json, reason: Missed, mode: ConditionalMode): Conditional = reason match
    case f: JsonFailure.DecodeFailed => data.Conditional.reject(f)
    case f: JsonFailure              => (f: WalkResult).settle(json, mode)
    case fs                          =>
      if mode == ConditionalMode.Strict then
        data.Conditional.rejectAll(fs.asInstanceOf[NonEmptyChain[JsonFailure]])
      else json

  /** Single-leaf focus — reaches `A` via `path` and reads / writes through the user-supplied codec.
    * Powers root-level `JsonPrism[A]` and per-element steps of `JsonTraversal[A]`.
    */
  final class Leaf[A] private[circe] (
      private[circe] val path: Array[PathStep],
      private[circe] val encoder: Encoder[A],
      private[circe] val decoder: Decoder[A],
  ) extends JsonFocus[A]:

    protected def terminalStep: PathStep = JsonWalk.terminalOf(path)

    def to(json: Json, mode: ConditionalMode): Affine[Seam[A], A] =
      // Root full-cover: the writer IS the old reverseGet (encode standalone).
      if path.length == 0 then decodeHit(json)(b => encoder(b))
      else
        JsonWalk.readPath(json, path) match
          case Left(failure) => missWith(json, failure, mode)
          // Deferred writer: re-walk on invocation (fused, allocation-free per hop) instead of
          // capturing parents.
          case Right(cur) => decodeHit(cur)(b => placeAt(json, b))

    def placeAt(json: Json, b: A): Json =
      if path.length == 0 then encoder(b)
      else JsonWalk.modifyPath(json, path)(_ => encoder(b)).getOrElse(json)

    def readInto(json: Json, out: Array[Any], k: Int): Missed | Null =
      if path.length == 0 then decodeInto(json, out, k)
      else
        JsonWalk.readPath(json, path) match
          case Left(failure) => failure
          case Right(cur)    => decodeInto(cur, out, k)

    def write(json: Json, f: Rewrite[A], mode: ConditionalMode): Conditional =
      // ONE fused walk: decode + re-encode happen at the terminal frame.
      JsonWalk
        .modifyPath(json, path)(cur => decodeWrite(cur, f)(b => encoder(b)))
        .settle(json, mode)

    def transform(json: Json, f: Json => Json, mode: ConditionalMode): Conditional =
      JsonWalk.modifyPath(json, path)(f).settle(json, mode)

    def create(json: Json, a: A, mode: ConditionalMode): Conditional =
      if path.length == 0 then encoder(a)
      else JsonWalk.modifyPath(json, path)(_ => encoder(a)).settle(json, mode)

    def readImpl(json: Json): Option[A] =
      JsonWalk.readPath(json, path).toOption.flatMap(cur => decoder.decodeJson(cur).toOption)

    def readIor(json: Json): Ior[Chain[JsonFailure], A] =
      JsonWalk.readPath(json, path) match
        case Left(failure) => Ior.Left(Chain.one(failure))
        case Right(cur)    => decodeOrLeft(cur)

  /** Multi-field focus — reaches a parent `JsonObject` via `parentPath`, then assembles a
    * NamedTuple `A` from `fieldNames`. All-or-nothing: a partial read accumulates one `PathMissing`
    * per missing field (every one in a strict rejection) and no write lands.
    */
  final class Fields[A] private[circe] (
      private[circe] val parentPath: Array[PathStep],
      private[circe] val fieldNames: Array[String],
      private[circe] val encoder: Encoder[A],
      private[circe] val decoder: Decoder[A],
  ) extends JsonFocus[A]:

    protected def terminalStep: PathStep = JsonWalk.terminalOf(parentPath)

    /** Every selected field `obj` lacks, as a `PathMissing`, in selection order; `None` when all
      * are there.
      */
    private def absent(obj: JsonObject): Option[NonEmptyChain[JsonFailure]] =
      NonEmptyChain.fromChain(
        fieldNames.foldLeft(Chain.empty[JsonFailure])((chain, name) =>
          if obj.contains(name) then chain
          else chain :+ JsonFailure.PathMissing(PathStep.Field(name))
        )
      )

    /** Atomic read — succeeds only when ALL fields are present; missing → `PathMissing`. */
    private def readFields(obj: JsonObject): Either[NonEmptyChain[JsonFailure], JsonObject] =
      absent(obj).toLeft(
        fieldNames.foldLeft(JsonObject.empty)((sub, name) => obj(name).fold(sub)(sub.add(name, _)))
      )

    /** Overlay the encoder's output for `a` onto `parent`; encoders that omit a selected field
      * leave the parent's entry untouched.
      */
    private def writeFields(parent: JsonObject, a: A): JsonObject =
      overlayFields(parent, encoder(a).asObject.getOrElse(JsonObject.empty))

    /** Overlay a foreign sub-object (transform's result) onto `parent`. */
    private def overlayFields(parent: JsonObject, newSub: JsonObject): JsonObject =
      fieldNames.foldLeft(parent)((out, name) => newSub(name).fold(out)(v => out.add(name, v)))

    /** Walk the parent path (read-only) and project the terminal as a JsonObject. */
    private def readParent(json: Json): Either[JsonFailure, JsonObject] =
      JsonWalk.readPath(json, parentPath).flatMap { cur =>
        cur.asObject.toRight(JsonFailure.NotAnObject(terminalStep))
      }

    /** Fused walk + parent-object splice: `compute` sees the walked parent and returns its
      * replacement (or a [[JsonFailure]] / rejection to abort the walk); a non-object terminal
      * fails it.
      */
    private def spliceParent(json: Json)(compute: JsonObject => WalkResult): WalkResult =
      JsonWalk.modifyPath(json, parentPath) { cur =>
        cur.asObject match
          case Some(obj) => compute(obj)
          case None      => JsonFailure.NotAnObject(terminalStep)
      }

    /** Missing selected fields: every one in a strict rejection, the first as a (lenient) miss. */
    private def missingFields(
        failures: NonEmptyChain[JsonFailure],
        mode: ConditionalMode
    ): WalkResult =
      if mode == ConditionalMode.Strict then Conditional.rejectAll(failures) else failures.head

    def to(json: Json, mode: ConditionalMode): Affine[Seam[A], A] =
      readParent(json) match
        case Left(failure) => missWith(json, failure, mode)
        case Right(obj)    =>
          readFields(obj) match
            case Left(failures) =>
              new Affine.Miss[Seam[A]](missingFields(failures, mode).settle(json, mode))
            // Writer overlays the NT fields BY NAME onto the parent object, re-walking (fused,
            // per-hop-allocation-free) on invocation.
            case Right(sub) => decodeHit(Json.fromJsonObject(sub))(b => placeAt(json, b))

    def placeAt(json: Json, b: A): Json =
      spliceParent(json)(obj => Json.fromJsonObject(writeFields(obj, b))).getOrElse(json)

    def readInto(json: Json, out: Array[Any], k: Int): Missed | Null =
      readParent(json) match
        case Left(failure) => failure
        case Right(obj)    =>
          readFields(obj) match
            case Left(failures) => failures
            case Right(sub)     => decodeInto(Json.fromJsonObject(sub), out, k)

    // A missing selected field is a miss, as for `write`: no `Json.Null` is ever written for one.
    def transform(json: Json, f: Json => Json, mode: ConditionalMode): Conditional =
      spliceFields(json, mode) { (obj, sub) =>
        f(Json.fromJsonObject(sub)).asObject match
          case Some(newSub) => Json.fromJsonObject(overlayFields(obj, newSub))
          case None         => JsonFailure.NotAnObject(terminalStep)
      }

    def create(json: Json, a: A, mode: ConditionalMode): Conditional =
      spliceParent(json) { obj =>
        absent(obj) match
          case Some(failures) => missingFields(failures, mode)
          case None           => Json.fromJsonObject(writeFields(obj, a))
      }.settle(json, mode)

    def write(json: Json, f: Rewrite[A], mode: ConditionalMode): Conditional =
      // ONE fused walk: fields read + decode + overlay happen at the parent frame; any failure
      // aborts the walk, so no partial overlay is observable.
      spliceFields(json, mode) { (obj, sub) =>
        decodeWrite(Json.fromJsonObject(sub), f)(b => Json.fromJsonObject(writeFields(obj, b)))
      }

    /** Splice at the parent object with the selected fields read (`obj`, `sub`), settled per
      * `mode`; a missing selected field is a miss, never a `Json.Null`.
      */
    private inline def spliceFields(json: Json, mode: ConditionalMode)(
        inline compute: (JsonObject, JsonObject) => WalkResult
    ): Conditional =
      spliceParent(json) { obj =>
        readFields(obj) match
          case Left(failures) => missingFields(failures, mode)
          case Right(sub)     => compute(obj, sub)
      }.settle(json, mode)

    def readImpl(json: Json): Option[A] =
      readParent(json).toOption.flatMap { obj =>
        readFields(obj)
          .toOption
          .flatMap(sub => Json.fromJsonObject(sub).as[A](using decoder).toOption)
      }

    def readIor(json: Json): Ior[Chain[JsonFailure], A] =
      readParent(json) match
        case Left(failure) => Ior.Left(Chain.one(failure))
        case Right(obj)    =>
          readFields(obj) match
            case Left(failures) => Ior.Left(failures.toChain)
            case Right(sub)     => decodeOrLeft(Json.fromJsonObject(sub))
