package dev.constructive.eo.schemes

import scala.annotation.tailrec
import scala.collection.mutable.ArrayBuffer

import cats.{Foldable, Functor, Id, Monad, Traverse}

/** The engines under [[Schemes]]. */
private[schemes] object Engine:

  /** Depth past which [[layered]] hands a subtree to the heap engine. */
  final private val OnStackLimit = 512

  /** How the heap engine reads a node: its layer, or (`Either`) a finished result in its place —
    * plainly, or in `M`.
    */
  enum Step[M[_], F[_], N, R]:
    case Layer(f: N => F[N])
    case Early(f: N => Either[R, F[N]])
    case LayerM(f: N => M[F[N]])
    case EarlyM(f: N => M[Either[R, F[N]]])

  /** How the heap engine folds a node's layer of results — plainly, or in `M`. */
  enum Alg[M[_], F[_], N, R]:
    case Pure(f: (N, F[R]) => R)
    case InM(f: (N, F[R]) => M[R])

  /** The pure engine. `body(n, rec)` is `n`'s result, calling `rec` on each child — a fused read
    * that builds no more than the layer the algebra needs. Recurses on the stack while shallow and
    * hands a subtree past 512 levels to the heap engine, which reads the same node through `step`
    * and `alg`.
    */
  def layered[F[_]: Traverse, N, R](
      body: (N, N => R) => R,
      step: Step[Id, F, N, R],
      alg: (N, F[R]) => R,
  ): N => R =
    val deep = refold[Id, F, N, R](step, Alg.Pure(alg))
    n => new Layered(body, deep).apply(n)

  /** One run of [[layered]]'s on-stack path; `depth` is per run, so a scheme is thread-safe. */
  final private class Layered[N, R](body: (N, N => R) => R, deep: N => R) extends (N => R):
    private var depth = 0

    def apply(n: N): R =
      if depth == OnStackLimit then deep(n)
      else
        depth += 1
        val r = body(n, this)
        depth -= 1
        r

  /** The heap engine: a post-order walk on an `ArrayBuffer` stack, driven by `M.tailRecM`, so it is
    * stack-safe at any depth when `M.tailRecM` is (every cats instance). Plain steps and folds run
    * in place; each effectful one is sequenced before the walk moves on, so a short-circuiting `M`
    * (`Option`, `Either`) stops it at the first failure. Single-shot: the run's state is mutable,
    * so a monad that re-runs a continuation (`List`) is unsupported.
    */
  def refold[M[_]: Monad, F[_]: Traverse, N, R](
      step: Step[M, F, N, R],
      alg: Alg[M, F, N, R]
  ): N => M[R] =
    n => new Run(step, alg).from(n)

  private val Continue: Either[Unit, Nothing] = Left(())

  // What a Run holds: a node to step, its layer to expand, a layer of results to fold, or a result.
  final private val Visit = 0
  final private val Expand = 1
  final private val Fold = 2
  final private val Done = 3

  /** One run of [[refold]]. `value` is what `phase` says: the node to visit, the layer to expand or
    * fold, or a finished result; `node` the node a layer belongs to.
    */
  final private class Run[M[_], F[_], N, R](step: Step[M, F, N, R], alg: Alg[M, F, N, R])(using
      M: Monad[M],
      F: Traverse[F],
  ):
    private val stack = new ArrayBuffer[Frame[N]]()
    private var phase = Visit
    private var node: Any = null
    private var value: Any = null

    // the continuations of the effectful steps and folds: record, then go round again
    private val onLayer: F[N] => Either[Unit, R] = l => set(Expand, l)
    private val onEarly: Either[R, F[N]] => Either[Unit, R] = e => early(e)
    private val onResult: R => Either[Unit, R] = r => set(Done, r)

    private def set(p: Int, v: Any): Either[Unit, R] =
      phase = p
      value = v
      Continue

    private def early(e: Either[R, F[N]]): Either[Unit, R] =
      e match
        case Left(r)  => set(Done, r)
        case Right(l) => set(Expand, l)

    def from(root: N): M[R] =
      val _ = set(Visit, root)
      M.tailRecM(())(_ => drive())

    @tailrec private def drive(): M[Either[Unit, R]] =
      phase match
        case Visit =>
          val n = value.asInstanceOf[N]
          node = n
          step match
            case Step.Layer(f) =>
              val _ = set(Expand, f(n))
              drive()
            case Step.Early(f) =>
              val _ = early(f(n))
              drive()
            case Step.LayerM(f) => M.map(f(n))(onLayer)
            case Step.EarlyM(f) => M.map(f(n))(onEarly)
        case Expand =>
          val kids = childArray(value.asInstanceOf[F[N]])
          if kids.length == 0 then phase = Fold // no child: the layer already is a layer of results
          else
            stack.append(new Frame(node.asInstanceOf[N], value, kids))
            val _ = set(Visit, kids(0))
          drive()
        case Fold =>
          val n = node.asInstanceOf[N]
          val l = value.asInstanceOf[F[R]]
          alg match
            case Alg.Pure(f) =>
              val _ = set(Done, f(n, l))
              drive()
            case Alg.InM(f) => M.map(f(n, l))(onResult)
        case _ =>
          if stack.isEmpty then M.pure(Right(value.asInstanceOf[R]))
          else
            val fr = stack.last
            if fr.offer(value) then
              val _ = set(Visit, fr.next())
            else
              val _ = stack.dropRightInPlace(1)
              node = fr.node
              val _ = set(Fold, fr.refilled(using F))
            drive()

  /** A node on [[Run]]'s stack: its layer and its children, each slot overwritten with that child's
    * result. Doubles as the function that refills the layer, so a fold allocates no closure.
    */
  final private class Frame[N](val node: N, layer: Any, kids: Array[Any]) extends (Any => Any):
    private var i = 0

    /** Record `r` as the current child's result; `true` while children remain. */
    def offer(r: Any): Boolean =
      kids(i) = r
      i += 1
      i < kids.length

    def next(): Any = kids(i)

    /** The layer with each child replaced, in order, by its result. */
    def refilled[F[_]](using F: Functor[F]): Any =
      i = 0
      F.map(layer.asInstanceOf[F[Any]])(this)

    def apply(child: Any): Any =
      val r = kids(i)
      i += 1
      r

  private val NoKids = new Array[Any](0)

  /** `l`'s children in a fresh array (a shared empty one for a leaf). */
  private def childArray[F[_], N](l: F[N])(using F: Foldable[F]): Array[Any] =
    val n = F.foldLeft(l, 0)((i, _) => i + 1)
    if n == 0 then NoKids
    else
      val arr = new Array[Any](n)
      val _ = F.foldLeft(l, 0) { (i, c) =>
        arr(i) = c
        i + 1
      }
      arr
