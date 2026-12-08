package dev.constructive.eo.circe

import dev.constructive.eo.data.{MissMode, Written}
import dev.constructive.eo.optics.Optic
import io.circe.Json

/** Public write surface shared by the two Json optics, [[JsonPrism]] and [[JsonTraversal]]: the
  * `Json | String`-accepting `modify` / `transform` / `place` / `transfer`, each returning
  * `Written[JsonFailure, Json]` — the rewritten document, or a
  * [[dev.constructive.eo.data.Rejection]] carrying every reason the write was refused. `String`
  * input is parsed first (a parse failure is a `ParseFailed` rejection in either `MissMode`).
  *
  * Concrete classes supply three per-Json hooks; the trait threads the parse step uniformly.
  */
private[circe] trait JsonOpticOps[A, F[_, _]]
    extends Optic[Json, Written[JsonFailure, Json], A, Written[JsonFailure, A], F],
      Dynamic:

  /** What a write that finds no focus returns: a rejection (`Strict`) or the input (`Lenient`). */
  def missMode: MissMode

  // ---- Abstract members supplied by each optic ----------------------

  protected def writeJson(json: Json, f: A => Written[JsonFailure, A]): Written[JsonFailure, Json]
  protected def transformJson(json: Json, f: Json => Json): Written[JsonFailure, Json]
  protected def placeJson(json: Json, a: A): Written[JsonFailure, Json]

  // ---- Write surface --------------------------------------------------

  /** Decode each focus, apply `f`, re-encode in place. `f` may refuse by returning a rejection; a
    * plain `A => A` conforms. A refused or missing focus refuses the whole write (a miss only under
    * `MissMode.Strict`; `Lenient` passes it through).
    */
  def modify(f: A => Written[JsonFailure, A]): (Json | String) => Written[JsonFailure, Json] =
    input => Written.rebuildWith(JsonFailure.parseInput(input))(writeJson(_, f))

  /** Rewrite the raw `Json` at each focus — no decode of the focus, so `f` sees (and must return)
    * plain Json. Same parse / miss behaviour as [[modify]].
    */
  def transform(f: Json => Json): (Json | String) => Written[JsonFailure, Json] =
    input => Written.rebuildWith(JsonFailure.parseInput(input))(transformJson(_, f))

  /** Replace each focus with the encoding of `a` (the old focus is not decoded). Same parse / miss
    * behaviour as [[modify]].
    */
  def place(a: A): (Json | String) => Written[JsonFailure, Json] =
    input => Written.rebuildWith(JsonFailure.parseInput(input))(placeJson(_, a))

  /** [[place]] from a foreign source: replace each focus with the encoding of `f(c)`. */
  def transfer[C](f: C => A): (Json | String) => C => Written[JsonFailure, Json] =
    input => c => Written.rebuildWith(JsonFailure.parseInput(input))(placeJson(_, f(c)))
