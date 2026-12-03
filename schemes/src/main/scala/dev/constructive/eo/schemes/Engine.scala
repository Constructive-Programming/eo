package dev.constructive.eo.schemes

import scala.annotation.tailrec
import scala.collection.mutable.ArrayBuffer
import scala.compiletime.uninitialized

import cats.{Functor, Id, Monad, Traverse}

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

  /** A scheme as the engines walk it: how a node is read (`step`) and folded (`alg`), in `M`. */
  final class Walk[M[_], F[_], N, R](val step: Step[M, F, N, R], val alg: Alg[M, F, N, R])(using
      val M: Monad[M],
      val F: Traverse[F],
  )

  /** The pure engine. `body(n, rec)` is `n`'s result, calling `rec` on each child — a fused read
    * that builds no more than the layer the algebra needs. Recurses on the stack while shallow and
    * hands a subtree past 512 levels to the heap engine, which reads the same node through `walk`.
    */
  def layered[N, R](body: (N, N => R) => R, walk: Walk[Id, ?, N, R]): N => R =
    val deep: N => R = n => new Run(walk).from(n)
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

  private val IdMonad: Monad[Id] = Monad[Id]

  /** Whether `M` is cats' `Id`, whose effectful schemes are the pure ones. */
  inline def isId(M: Monad[?]): Boolean = M eq IdMonad

  /** The effectful engine, `Plated.transformM`'s hybrid: recurses on the stack while shallow,
    * sequencing each node's children left to right through `M.flatMap`, and hands a subtree that
    * would nest past [[OnStackMLimit]] — too deep or too wide — to the heap engine ([[Run]]). Each
    * effectful step and fold is sequenced before the next one starts, so a short-circuiting `M`
    * (`Option`, `Either`) stops at the first failure. Single-shot, like [[Run]].
    */
  def refold[M[_], N, R](walk: Walk[M, ?, N, R]): N => M[R] = n => new OnStack(walk).run(n)

  /** Nesting budget for [[refold]]'s on-stack path: one per level plus one per earlier sibling,
    * since under a strict `M` that wraps each result (`Writer`) each sibling runs inside the
    * previous one's `flatMap`. `Option`, `Either` and a lazy `M` (`Eval`) nest less, so the count
    * over-estimates there. `Plated.transformM`'s limit.
    */
  final private val OnStackMLimit = 256

  /** One run of [[refold]]'s on-stack path. No heap frame per node: an [[Open]] per nesting level,
    * reused, holds the open node there and its layer; the open nodes' children wait on `waiting`,
    * their finished children's results on `results`. The continuations (`onLayer`, `onEarly`,
    * `onResult`) are shared by every node: whichever runs belongs to the innermost open node,
    * because `M` sequences them in the walk's own order, even when it defers them (`Eval`).
    *
    * A node's result never travels inside `M`: it is in `value` when the walk hands back `done`
    * (`M.unit`), and goes straight on to the parent otherwise. Each continuation is *armed* before
    * `M.flatMap` calls it ([[seq]]): one that `M` runs at once (`Option`, `Either`) only records
    * its value, and the walk goes on in the caller's frame — no `M.pure` per node, and no `flatMap`
    * frame left under the subtree. One that `M` defers runs the walk itself: the open nodes' frames
    * are gone by then (`live`), so a node it closes hands its result on to its parent directly.
    */
  final private class OnStack[M[_], F[_], N, R](walk: Walk[M, F, N, R]) extends Stacks[N, R]:
    import walk.{alg, step, F, M}

    /** An open node: its layer, where its children sit on `waiting` and its children's results on
      * `results`, the child running, and its nesting budget.
      */
    final private class Open:
      var node: N = uninitialized
      var layer: F[N] = uninitialized
      var first = 0
      var end = 0
      var current = 0
      var resultsFrom = 0
      var budget = 0

    private val frames = new ArrayBuffer[Open]()
    private var fp = 0

    /** Open nodes below `live` were left by a pending `M`: nothing waits for their result. */
    private var live = 0

    /** What a walk that did not hand back `done` handed back: an `M` still to run (`true`), or one
      * that already ran but wraps the result in `value` in effects (`false`, `Writer`).
      */
    private var pending = false
    private var armed = false
    private var value: R = uninitialized
    private var layerNow: F[N] = uninitialized
    private var earlyNow: Either[R, F[N]] = uninitialized

    private val done: M[Unit] = M.unit

    private val doneRef: AnyRef = done match
      case d: AnyRef => d
      case _         => new AnyRef

    private val onLayer: F[N] => M[Unit] = l =>
      if disarm() then
        layerNow = l
        done
      else
        live = fp
        expand(l)

    private val onEarly: Either[R, F[N]] => M[Unit] = e =>
      if disarm() then
        earlyNow = e
        done
      else
        live = fp
        early(e)

    private val onResult: R => M[Unit] = r =>
      if disarm() then
        value = r
        done
      else
        live = fp
        handOn(r)

    def run(n: N): M[R] =
      val m = rec(n, 0)
      if isDone(m) then M.pure(value) else M.map(m)(_ => value)

    /** Whether `m` is `done` itself: `M.flatMap` ran an armed continuation at once and kept no
      * effect.
      */
    private def isDone(m: M[Unit]): Boolean = m match
      case m: AnyRef => m eq doneRef
      case _         => false

    private def disarm(): Boolean =
      val a = armed
      armed = false
      a

    /** `M.flatMap(fa)(k)`, `k` armed; `pending` if `M` did not run `k` (deferred or failed). */
    private def seq[A](fa: M[A], k: A => M[Unit]): M[Unit] =
      armed = true
      val m = M.flatMap(fa)(k)
      pending = disarm()
      m

    /** Go on with `body` under `m`, an `M` that ran at once but wraps its result (`Writer`). */
    private def under(m: M[Unit], body: => M[Unit]): M[Unit] =
      armed = true
      val u = M.flatMap(m) { _ =>
        if !disarm() then live = fp // `M` deferred this: the open nodes' frames are gone
        val x = body
        if isDone(x) then pending = false
        x
      }
      if disarm() then pending = true
      u

    /** `n`'s result; past the budget, the heap engine's. */
    private def rec(n: N, budget: Int): M[Unit] =
      if budget >= OnStackMLimit then settle(new Run(walk).from(n), false)
      else
        open(n, budget)
        step match
          case Step.Layer(f)  => expand(f(n))
          case Step.Early(f)  => early(f(n))
          case Step.LayerM(f) =>
            val m = seq(f(n), onLayer)
            if isDone(m) then expand(layerNow)
            else if pending then m
            else
              val l = layerNow
              under(m, expand(l))
          case Step.EarlyM(f) =>
            val m = seq(f(n), onEarly)
            if isDone(m) then early(earlyNow)
            else if pending then m
            else
              val e = earlyNow
              under(m, early(e))

    private def open(n: N, budget: Int): Unit =
      if fp == frames.length then frames += new Open
      val o = frames(fp)
      o.node = n
      o.budget = budget
      o.first = waitingTop
      o.resultsFrom = resultsTop
      fp += 1

    /** Close the innermost open node; whether a pending `M` had left it. */
    private def pop(): Boolean =
      fp -= 1
      val o = frames(fp)
      waitingTop = o.first
      resultsTop = o.resultsFrom
      val left = fp < live
      if left then live = fp
      left

    private def early(e: Either[R, F[N]]): M[Unit] =
      e match
        case Left(r)  => finish(r, pop())
        case Right(l) => expand(l)

    /** The innermost open node's layer is `l`: list its children and start on the first. */
    private def expand(l: F[N]): M[Unit] =
      val o = frames(fp - 1)
      o.layer = l
      F.foldLeft(l, ())(push)
      if waitingTop == o.first then fold(o, noChildren(l))
      else if o.budget + waitingTop - o.first >= OnStackMLimit then
        val n = o.node
        val left = pop()
        settle(new Run(walk).resume(n, l), left)
      else
        o.end = waitingTop
        children(o, o.first)

    /** Run the children of `o` from `i` on, each result onto `results`, then fold. */
    @tailrec private def children(o: Open, i: Int): M[Unit] =
      o.current = i
      val m = rec(waitingAt(i), o.budget + i - o.first + 1)
      if !isDone(m) then
        if pending then m
        else
          val r = value
          under(m, next(r))
      else
        putResult(value)
        if i + 1 < o.end then children(o, i + 1) else close(o)

    /** `r` is the innermost open node's current child's result: start on the next, or fold. */
    private def next(r: R): M[Unit] =
      val o = frames(fp - 1)
      putResult(r)
      if o.current + 1 < o.end then children(o, o.current + 1) else close(o)

    /** Fold `o`, its children's results all on `results`. */
    private def close(o: Open): M[Unit] =
      fold(o, refilled(o.layer, o.resultsFrom)(using F))

    /** Close `o`, the innermost open node, and fold its layer of results. */
    private def fold(o: Open, l: F[R]): M[Unit] =
      val n = o.node
      val left = pop()
      alg match
        case Alg.Pure(g) => finish(g(n, l), left)
        case Alg.InM(g)  => settle(g(n, l), left)

    /** The node just closed has result `r`: hand it back, or on to its parent if it was `left`. */
    private def finish(r: R, left: Boolean): M[Unit] =
      if left then handOn(r)
      else
        value = r
        done

    /** The node just closed has its result in `m`. */
    private def settle(m: M[R], left: Boolean): M[Unit] =
      val u = seq(m, onResult)
      if isDone(u) then finish(value, left)
      else if pending || !left then u // `onResult` hands it on when `M` runs it / `value` has it
      else
        val r = value
        under(u, handOn(r))

    /** Hand the result of a node no frame waits for to its parent, or keep it as the run's. */
    private def handOn(r: R): M[Unit] =
      if fp == 0 then
        value = r
        done
      else next(r)

  /** What both engines keep beside their open nodes: the children waiting to run (`waiting`, up to
    * `waitingTop`) and the results of the finished ones (`results`, up to `resultsTop`).
    */
  abstract private class Stacks[N, R]:
    private val waiting = new ArrayBuffer[N]()
    private val results = new ArrayBuffer[R]()
    private var cursor = 0
    protected var waitingTop = 0
    protected var resultsTop = 0

    /** Push a child onto `waiting`: `F.foldLeft(layer, ())(push)` lists a layer's children. */
    protected val push: (Unit, N) => Unit = (_, c) =>
      if waitingTop < waiting.length then waiting(waitingTop) = c else waiting += c
      waitingTop += 1

    private val refill: N => R = _ =>
      cursor += 1
      results(cursor - 1)

    protected def waitingAt(i: Int): N = waiting(i)

    protected def putResult(r: R): Unit =
      if resultsTop < results.length then results(resultsTop) = r else results += r
      resultsTop += 1

    /** `layer` with its children replaced, in order, by the results from `from` on. */
    protected def refilled[F[_]](layer: F[N], from: Int)(using F: Functor[F]): F[R] =
      cursor = from
      F.map(layer)(refill)

  /** A layer with no child already is a layer of results — the one cast in the engines: every other
    * route to an `F[R]` maps the layer, allocating a copy of every leaf.
    */
  private def noChildren[F[_], N, R](l: F[N]): F[R] = l.asInstanceOf[F[R]]

  private val Continue: Either[Unit, Nothing] = Left(())

  // What a Run holds: a node to step, its layer to expand, a layer of results to fold, or a result.
  final private val Visit = 0
  final private val Expand = 1
  final private val Fold = 2
  final private val Done = 3

  /** The heap engine: one run of a post-order walk on an `ArrayBuffer` stack, driven by
    * `M.tailRecM`, so it is stack-safe at any depth when `M.tailRecM` is (every cats instance).
    * Plain steps and folds run in place; each effectful one is sequenced before the walk moves on,
    * so a short-circuiting `M` (`Option`, `Either`) stops it at the first failure. Single-shot: the
    * run's state is mutable, so a monad that re-runs a continuation (`List`) is unsupported.
    *
    * `phase` says which of `seed` (the node to visit), `layer` (its layer to expand), `folded` (a
    * layer of results to fold) and `result` (a finished result) is current; `node` is the node a
    * layer belongs to. The open nodes' children wait on `waiting`, their results on `results`.
    */
  final private class Run[M[_], F[_], N, R](walk: Walk[M, F, N, R]) extends Stacks[N, R]:
    private val stack = new ArrayBuffer[Frame[F, N]]()
    import walk.{F, M}
    private var phase = Visit
    private var node: N = uninitialized
    private var seed: N = uninitialized
    private var layer: F[N] = uninitialized
    private var folded: F[R] = uninitialized
    private var result: R = uninitialized

    // the continuations of the effectful steps and folds: record, then go round again
    private val onLayer: F[N] => Either[Unit, R] = l => expandNext(l)
    private val onEarly: Either[R, F[N]] => Either[Unit, R] = e => early(e)
    private val onResult: R => Either[Unit, R] = r => doneWith(r)

    private def visit(n: N): Either[Unit, R] =
      phase = Visit
      seed = n
      Continue

    private def expandNext(l: F[N]): Either[Unit, R] =
      phase = Expand
      layer = l
      Continue

    private def doneWith(r: R): Either[Unit, R] =
      phase = Done
      result = r
      Continue

    private def early(e: Either[R, F[N]]): Either[Unit, R] =
      e match
        case Left(r)  => doneWith(r)
        case Right(l) => expandNext(l)

    def from(root: N): M[R] =
      val _ = visit(root)
      M.tailRecM(())(_ => drive())

    /** Continue from `n`, whose step already gave the layer `l`. */
    def resume(n: N, l: F[N]): M[R] =
      node = n
      val _ = expandNext(l)
      M.tailRecM(())(_ => drive())

    @tailrec private def drive(): M[Either[Unit, R]] =
      phase match
        case Visit =>
          val n = seed
          node = n
          walk.step match
            case Step.Layer(f) =>
              val _ = expandNext(f(n))
              drive()
            case Step.Early(f) =>
              val _ = early(f(n))
              drive()
            case Step.LayerM(f) => M.map(f(n))(onLayer)
            case Step.EarlyM(f) => M.map(f(n))(onEarly)
        case Expand =>
          val l = layer
          val first = waitingTop
          F.foldLeft(l, ())(push)
          if waitingTop == first then
            folded = noChildren(l)
            phase = Fold
          else
            stack.append(new Frame(node, l, first, waitingTop, resultsTop))
            val _ = visit(waitingAt(first))
          drive()
        case Fold =>
          walk.alg match
            case Alg.Pure(f) =>
              val _ = doneWith(f(node, folded))
              drive()
            case Alg.InM(f) => M.map(f(node, folded))(onResult)
        case _ =>
          if stack.isEmpty then M.pure(Right(result))
          else
            val fr = stack.last
            putResult(result)
            fr.next += 1
            if fr.next < fr.end then
              val _ = visit(waitingAt(fr.next))
            else
              val _ = stack.dropRightInPlace(1)
              waitingTop = fr.first
              node = fr.node
              folded = refilled(fr.layer, fr.resultsFrom)(using F)
              resultsTop = fr.resultsFrom
              phase = Fold
            drive()

  /** A node on [[Run]]'s stack: its layer, where its children sit on the run's `waiting` (`first`
    * until `end`, `next` the one running) and where their results start on its `results`.
    */
  final private class Frame[F[_], N](
      val node: N,
      val layer: F[N],
      val first: Int,
      val end: Int,
      val resultsFrom: Int,
  ):
    var next: Int = first
