package dev.constructive.eo
package bench

import cats.data.{EitherT, StateT}
import cats.{Applicative, Eval, Monad, Traverse}
import io.circe.Json
import org.openjdk.jmh.annotations.*

import optics.{Getter, Unfold}
import schemes.Schemes

/** The workload from issue #216's follow-up comment (a downstream `hyloM` that parses a nested
  * key/value text into a circe `Json` tree once per record), so the engine's cost can be checked
  * against the hand-written parser it replaces.
  *
  * Same input through four paths:
  *
  *   - **handWritten** — compact recursive descent straight to `Json`, no optics.
  *   - **eoStateTEither** — `hyloM` with `M = StateT[Either[E, *], Int, *]`, the monad that used to
  *     overflow. The walk hands itself to the `tailRecM` heap engine after `OnStackDeferLimit`
  *     deferred continuations; the `Getter` is built once ([[Level.Trial]]).
  *   - **eoStateTEitherTEval** — the workaround from the comment,
  *     `M = StateT[EitherT[Eval, E, *], Int, *]`: `Trampolined`, so it stays on the on-stack path.
  *   - **eoEval** — `M = Eval`, the reference on-stack path.
  *
  * `…PerCall` variants build the scheme inside the benchmark, matching the comment's measurement
  * (their coalgebra closes over the input).
  *
  * `@Param("small")` is a 20-entry dict (~1 KB); `"large"` is 1000 entries. Values are strings,
  * 3-element arrays and nested 2-field objects, rendered by circe's compact printer; both parsers
  * are checked against the model in `@Setup`.
  *
  * Like the other benches: B/op (`-prof gc`) is the steady signal, ns/op is advisory.
  */
class HyloMJsonBench extends JmhDefaults:
  import HyloMJsonBench.*

  @Param(Array("small", "large"))
  var size: String = ""

  private var text = ""
  private var stOr: Getter[Int, MStOr[Json]] = null
  private var stOrEval: Getter[Int, MStOrEval[Json]] = null
  private var eval: Getter[Int, Eval[Json]] = null

  @Setup(Level.Trial)
  def setup(): Unit =
    val model = HyloMJsonBench.model(if size == "small" then 20 else 1000)
    text = model.noSpaces
    require(Parser.parse(text) == Right(model), "hand-written parser disagrees with the model")
    stOr = Schemes.hyloM[MStOr, Layer, Int, Json](coalg[MStOr](text), alg[MStOr])
    stOrEval = Schemes.hyloM[MStOrEval, Layer, Int, Json](coalg[MStOrEval](text), alg[MStOrEval])
    eval = Schemes.hyloM[Eval, Layer, Int, Json](coalg[Eval](text), alg[Eval])
    require(stOr.get(0).runA(0) == Right(model), "StateT[Either] walk disagrees with the model")
    require(
      stOrEval.get(0).runA(0).value.value == Right(model),
      "StateT[EitherT[Eval]] walk disagrees with the model",
    )
    require(eval.get(0).value == model, "Eval walk disagrees with the model")

  private def result(e: Either[String, Json]): Json =
    e.fold(e => throw new IllegalStateException(e), identity)

  @Benchmark
  def handWritten(): Json = result(Parser.parse(text))

  @Benchmark
  def eoStateTEither(): Json = result(stOr.get(0).runA(0))

  @Benchmark
  def eoStateTEitherTEval(): Json = result(stOrEval.get(0).runA(0).value.value)

  @Benchmark
  def eoEval(): Json = eval.get(0).value

  @Benchmark
  def eoStateTEitherPerCall(): Json =
    result(Schemes.hyloM[MStOr, Layer, Int, Json](coalg[MStOr](text), alg[MStOr]).get(0).runA(0))

  @Benchmark
  def eoStateTEitherTEvalPerCall(): Json =
    result(
      Schemes
        .hyloM[MStOrEval, Layer, Int, Json](coalg[MStOrEval](text), alg[MStOrEval])
        .get(0)
        .runA(0)
        .value
        .value
    )

object HyloMJsonBench:

  type Or[A] = Either[String, A]
  type MStOr[A] = StateT[Or, Int, A]
  type OrEval[A] = EitherT[Eval, String, A]
  type MStOrEval[A] = StateT[OrEval, Int, A]

  enum LayerKind:
    case Str, Arr, Obj

  /** One layer of the input: a leaf string, an array's children, or an object's keys + children.
    * The child positions are the `hyloM` seeds; the `StateT` state is the reporter's `Int` shape,
    * unused here (the coalgebra is `M.pure` for every monad, so the monads differ only in
    * `flatMap`).
    */
  final case class Layer[+A](kind: LayerKind, text: String, keys: List[String], children: List[A])

  given Traverse[Layer] with

    def traverse[G[_], A, B](fa: Layer[A])(f: A => G[B])(using G: Applicative[G]): G[Layer[B]] =
      G.map(Traverse[List].traverse(fa.children)(f))(cs => fa.copy(children = cs))

    def foldLeft[A, B](fa: Layer[A], b: B)(f: (B, A) => B): B =
      Traverse[List].foldLeft(fa.children, b)(f)

    def foldRight[A, B](fa: Layer[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      Traverse[List].foldRight(fa.children, lb)(f)

  def model(entries: Int): Json =
    val fields = (0 until entries).map { i =>
      val value =
        i % 10 match
          case 0 =>
            Json.arr(Json.fromString(s"a$i"), Json.fromString(s"b$i"), Json.fromString(s"c$i"))
          case 1 =>
            Json.obj(
              "n1" -> Json.fromString(s"n$i"),
              "n2" -> Json.arr(Json.fromString(s"x$i")),
            )
          case _ => Json.fromString(s"v$i")
      s"k$i" -> value
    }
    Json.obj(fields*)

  def coalg[M[_]](text: String)(using M: Monad[M]): Int => M[Layer[Int]] =
    pos => M.pure(Parser.layer(text, pos))

  def alg[M[_]](using M: Monad[M]): Unfold[M[Json], Json, Layer] =
    Unfold.algebra[M[Json], Json, Layer] {
      case Layer(LayerKind.Str, s, _, _)     => M.pure(Json.fromString(s))
      case Layer(LayerKind.Arr, _, _, kids)  => M.pure(Json.arr(kids*))
      case Layer(LayerKind.Obj, _, ks, kids) => M.pure(Json.obj(ks.zip(kids)*))
    }

  /** The minimal JSON the model prints: strings without escapes, arrays, objects, no whitespace. */
  object Parser:

    @annotation.tailrec
    private def stringEnd(text: String, i: Int): Int =
      if text.charAt(i) == '"' then i + 1 else stringEnd(text, i + 1)

    /** The string starting at `pos` (a quote) and the index just past its closing quote. */
    private def string(text: String, pos: Int): (String, Int) =
      val end = stringEnd(text, pos + 1) - 1
      (text.substring(pos + 1, end), end + 1)

    /** The array's child positions at `pos` and the index just past it. */
    private def items(text: String, pos: Int): (List[Int], Int) =
      @annotation.tailrec
      def go(i: Int, acc: List[Int]): (List[Int], Int) =
        if text.charAt(i) == ']' then (acc.reverse, i + 1)
        else
          val j = if text.charAt(i) == ',' then i + 1 else i
          go(skip(text, j), j :: acc)
      go(pos + 1, Nil)

    /** The object's keys and child positions at `pos`, and the index just past it. */
    private def fields(text: String, pos: Int): (List[String], List[Int], Int) =
      @annotation.tailrec
      def go(i: Int, keys: List[String], kids: List[Int]): (List[String], List[Int], Int) =
        if text.charAt(i) == '}' then (keys.reverse, kids.reverse, i + 1)
        else
          val start = if text.charAt(i) == ',' then i + 1 else i
          val keyEnd = stringEnd(text, start + 1) - 1
          val child = keyEnd + 2
          go(skip(text, child), text.substring(start + 1, keyEnd) :: keys, child :: kids)
      go(pos + 1, Nil, Nil)

    /** The index just past the value starting at `pos`. */
    private def skip(text: String, pos: Int): Int =
      text.charAt(pos) match
        case '"' => stringEnd(text, pos + 1)
        case '[' => items(text, pos)._2
        case '{' => fields(text, pos)._3
        case _   => throw new IllegalArgumentException(s"unexpected ${text.charAt(pos)} at $pos")

    /** One layer at `pos`: a string leaf, or an array's / object's child positions. */
    def layer(text: String, pos: Int): Layer[Int] =
      text.charAt(pos) match
        case '"' =>
          val (s, _) = string(text, pos)
          Layer(LayerKind.Str, s, Nil, Nil)
        case '[' =>
          val (kids, _) = items(text, pos)
          Layer(LayerKind.Arr, "", Nil, kids)
        case '{' =>
          val (keys, kids, _) = fields(text, pos)
          Layer(LayerKind.Obj, "", keys, kids)
        case _ => throw new IllegalArgumentException(s"unexpected ${text.charAt(pos)} at $pos")

    /** Compact recursive descent straight to `Json`. */
    def parse(text: String): Either[String, Json] =
      value(text, 0).map(_._1)

    private def values(text: String, positions: List[Int]): Either[String, List[Json]] =
      positions match
        case Nil     => Right(Nil)
        case p :: ps =>
          value(text, p).flatMap((v, _) => values(text, ps).map(v :: _))

    private def value(text: String, pos: Int): Either[String, (Json, Int)] =
      text.charAt(pos) match
        case '"' =>
          val (s, end) = string(text, pos)
          Right((Json.fromString(s), end))
        case '[' =>
          val (kids, end) = items(text, pos)
          values(text, kids).map(vs => (Json.arr(vs*), end))
        case '{' =>
          val (keys, kids, end) = fields(text, pos)
          values(text, kids).map(vs => (Json.obj(keys.zip(vs)*), end))
        case _ => Left(s"unexpected ${text.charAt(pos)} at $pos")
