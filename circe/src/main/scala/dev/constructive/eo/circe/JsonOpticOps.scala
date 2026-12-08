package dev.constructive.eo.circe

import dev.constructive.eo.data.{Conditional, ConditionalMode}
import dev.constructive.eo.optics.Optic
import io.circe.Json

/** Public write surface shared by the two Json optics, [[JsonPrism]] and [[JsonTraversal]]: the
  * `Json | String`-accepting `modify` / `transform` / `place` / `transfer` / `create`, each
  * returning `Conditional[JsonFailure, Json]` — the rewritten document, or a
  * [[dev.constructive.eo.data.Rejection]] carrying every reason the write was refused. `String`
  * input is parsed first (a parse failure is a `ParseFailed` rejection in either
  * `ConditionalMode`).
  *
  * Concrete classes supply three per-Json hooks; the trait threads the parse step uniformly.
  */
private[circe] trait JsonOpticOps[A, F[_, _]]
    extends Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A], F],
      Dynamic:

  /** What a write that finds no focus returns: a rejection (`Strict`) or the input (`Lenient`). */
  def conditionalMode: ConditionalMode

  // ---- Abstract members supplied by each optic ----------------------

  protected def writeJson(json: Json, f: JsonFocus.Rewrite[A]): Conditional[JsonFailure, Json]

  protected def transformJson(json: Json, f: Json => Json): Conditional[JsonFailure, Json]
  protected def createJson(json: Json, a: A): Conditional[JsonFailure, Json]

  // ---- Write surface --------------------------------------------------

  /** Decode each focus, apply `f`, re-encode in place. `f` may refuse by returning a rejection; a
    * plain `A => A` conforms. A refused or missing focus refuses the whole write (a miss only under
    * `ConditionalMode.Strict`; `Lenient` passes it through).
    */
  def modify(
      f: A => Conditional[JsonFailure, A]
  ): (Json | String) => Conditional[JsonFailure, Json] =
    input => Conditional.rebuildWith(JsonFailure.parseInput(input))(writeJson(_, f))

  /** Rewrite the raw `Json` at each focus — no decode of the focus, so `f` sees (and must return)
    * plain Json. Same parse / miss behaviour as [[modify]].
    */
  def transform(f: Json => Json): (Json | String) => Conditional[JsonFailure, Json] =
    input => Conditional.rebuildWith(JsonFailure.parseInput(input))(transformJson(_, f))

  /** Replace each focus with the encoding of `a`. A partial put: it writes where the focus reads,
    * so it is `modify(_ => a)` — a focus that does not decode refuses with `DecodeFailed`, like
    * every other write through the optic. To write over whatever is there, use [[create]].
    */
  def place(a: A): (Json | String) => Conditional[JsonFailure, Json] =
    input => Conditional.rebuildWith(JsonFailure.parseInput(input))(writeJson(_, _ => a))

  /** [[place]] from a foreign source: replace each focus with the encoding of `f(c)`. */
  def transfer[C](f: C => A): (Json | String) => C => Conditional[JsonFailure, Json] =
    input => c => Conditional.rebuildWith(JsonFailure.parseInput(input))(writeJson(_, _ => f(c)))

  /** Write the encoding of `a` at each focus's address, whatever is there: the old focus is never
    * decoded, so this also overwrites one that does not decode (and pays for no decode). The path
    * must still be there — a missing one follows the [[conditionalMode]]. Equal to
    * `raw.replace(encode(a))`: build with the codec, write with the path.
    */
  def create(a: A): (Json | String) => Conditional[JsonFailure, Json] =
    input => Conditional.rebuildWith(JsonFailure.parseInput(input))(createJson(_, a))
