package dev.constructive.eo.schemes

import scala.annotation.{publicInBinary, tailrec}
import scala.collection.mutable.ArrayBuffer
import scala.compiletime.{summonFrom, uninitialized}

import cats.{Foldable, Functor, Id, Monad, Traverse}

/** The engines under [[Schemes]]. */
private[schemes] object Engine:

  /** Depth past which [[layered]], the fused schemes, a derived basis' loops and the untyped
    * schemes hand a subtree to the heap engine — mirrors `Plated.transformRecursionLimit`. Balanced
    * trees (depth ~log n) never reach it.
    */
  final private[schemes] val OnStackLimit = 512

  /** How the heap engine reads a node: its layer, or (`Either`) a finished result in its place —
    * plainly, or in `M`; `Stopping` is a pure read to the layer, or to a [[Stop]] holding the
    * finished result, with no `Either` per node.
    */
  enum Step[M[_], F[_], N, R]:
    case Layer(f: N => F[N])
    case Early(f: N => Either[R, F[N]])
    case Stopping(f: N => Any)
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
  def layered[F[_], N, R](body: (N, N => R) => R, walk: Walk[Id, F, N, R]): N => R =
    val deep = heap(walk)
    n => new Layered(body, deep).apply(n)

  /** The pure heap engine alone, for a subtree too deep for the stack: each node read and folded
    * through `walk`.
    */
  def heap[F[_], N, R](walk: Walk[Id, F, N, R]): N => R = heap(new Walked(walk))

  /** The pure heap engine, each node opened and closed by `shape`. */
  def heap[N, R](shape: Shape): N => R = n =>
    HeapStack.run[Any](n, false)(shape.open(_, _), shape.close(_, _, _)).asInstanceOf[R]

  /** How the pure heap engine ([[HeapStack]]) reads a node and folds it. Types are erased to `Any`,
    * so a derived basis' generated code can implement it without type arguments.
    */
  abstract class Shape:

    /** Push `n`'s children onto `st` (`st.push`), in the order `close` reads their results, and
      * return what `close` needs of `n`; or return a [[Stop]] holding `n`'s finished result.
      */
    def open(n: Any, st: HeapStack): Any

    /** `n`'s result, from `held` (what `open` returned) and its children's results, read in order
      * by `st.next()` (`st.nextOne` as a function); `st.hasChildren` says whether it has any.
      */
    def close(n: Any, held: Any, st: HeapStack): Any

  /** `l`, a layer or a [[Stop]], with a layer's children pushed onto `st`. */
  def opened[F[_], N](l: Any, st: HeapStack)(using F: Foldable[F]): Any =
    l match
      case _: Stop => l
      case _       =>
        val _ = F.foldLeft(l.asInstanceOf[F[N]], st)(HeapStack.pushTo)
        l

  /** A pure step as a function to the node's layer, or to a [[Stop]] holding its finished result.
    */
  def reader[F[_], N, R](step: Step[Id, F, N, R]): N => Any =
    def early(f: N => Either[R, F[N]]): N => Any = n =>
      f(n) match
        case Left(r)  => new Stop(r)
        case Right(l) => l
    step match
      case Step.Layer(f)    => f
      case Step.LayerM(f)   => f
      case Step.Stopping(f) => f
      case Step.Early(f)    => early(f)
      case Step.EarlyM(f)   => early(f)

  /** What a [[Step.Stopping]] read gives, as the `Either` the effectful engines expect. */
  def unstopped[F[_], N, R](l: Any): Either[R, F[N]] = l match
    case s: Stop => Left(s.value.asInstanceOf[R])
    case _       => Right(l.asInstanceOf[F[N]])

  /** A [[Walk]] as a [[Shape]]: `open` reads the node's layer and pushes its children; `close`
    * refills the layer with their results and folds it.
    */
  final private class Walked[F[_], N, R](walk: Walk[Id, F, N, R]) extends Shape:
    import walk.F

    private val read = reader(walk.step)

    private val alg: (N, F[R]) => R = walk.alg match
      case Alg.Pure(g) => g
      case Alg.InM(g)  => g

    def open(n: Any, st: HeapStack): Any = opened[F, N](read(n.asInstanceOf[N]), st)

    def close(n: Any, held: Any, st: HeapStack): Any =
      val l = held.asInstanceOf[F[N]]
      val rs = if st.hasChildren then F.map(l)(st.nextOne) else noChildren(l)
      alg(n.asInstanceOf[N], rs.asInstanceOf[F[R]])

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

  /** The effectful engine, `Plated.transformM`'s hybrid: recurses on the stack while shallow,
    * sequencing each node's children left to right through `M.flatMap`, and hands a subtree that
    * would nest past [[OnStackMLimit]] — too deep or too wide — to the heap engine ([[Run]]). Each
    * effectful step and fold is sequenced before the next one starts, so a short-circuiting `M`
    * (`Option`, `Either`) stops at the first failure. The walk's state is made when the returned
    * `M` runs, not when it is made, so running that `M` again (an `Eval` forced twice, a `State`
    * run twice, an `IO` retried) walks again from a fresh state. Within one run it is single-shot,
    * like [[Run]].
    */
  def refold[M[_], N, R](walk: Walk[M, ?, N, R]): N => M[R] =
    import walk.M
    n => M.flatMap(M.unit)(_ => new OnStack(walk).run(n))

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
          case Step.Layer(f)    => expand(f(n))
          case Step.Early(f)    => early(f(n))
          case Step.Stopping(f) => early(unstopped(f(n)))
          case Step.LayerM(f)   =>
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

  /** The effectful heap engine, under [[refold]]: one run of a post-order walk on an `ArrayBuffer`
    * stack, driven by `M.tailRecM`, so it is stack-safe at any depth when `M.tailRecM` is (every
    * cats instance). Plain steps and folds run in place; each effectful one is sequenced before the
    * walk moves on, so a short-circuiting `M` (`Option`, `Either`) stops it at the first failure.
    * Single-shot: the run's state is mutable, so a monad that re-runs a continuation (`List`) is
    * unsupported.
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
            case Step.Stopping(f) =>
              val _ = early(unstopped(f(n)))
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

/** The state of one run of the pure heap engine ([[HeapStack.run]]): a post-order walk on arrays. A
  * node's children wait in `slots`; each child's result is written over its slot, so the node is
  * closed reading them back in place (an `Int`, `Long` or `Double` result goes, as raw bits, on a
  * stack of its own: [[HeapStack.Bits]]). An open node's frame is what `open` returned (`held`) and
  * where its children start with the one running (`marks`; only the running one where each case's
  * child count is known: a counted run): no object per node. The node itself is still in its
  * parent's child slot (the root in slot 0) until its own result replaces it, and the innermost
  * node's children end at `top`, since each child's own children are popped before the next one
  * runs. Each thread keeps one stack per kind and reuses it from run to run, so a run allocates
  * nothing once the arrays have grown. Public only for the code a derived basis and a fused scheme
  * generate.
  */
sealed class HeapStack @publicInBinary private[schemes] ():
  import HeapStack.{Initial, Keep}
  // read and written by the inline `HeapStack.run` / `put` / `window`, so by the caller's code
  @publicInBinary private[schemes] var slots = new Array[Any](Initial)
  @publicInBinary private[schemes] var top = 0
  @publicInBinary private[schemes] var cursor = 0
  @publicInBinary private[schemes] var held = new Array[Any](Initial)
  @publicInBinary private[schemes] var marks = new Array[Int](Initial * 2) // first, running child
  @publicInBinary private[schemes] var fp = 0
  // how far `slots` / `held` were written in this run: what `release` clears
  private var used = 0
  private var usedFrames = 0
  // taken from the thread's cache by a run that has not finished
  private[schemes] var busy = false

  /** Push a child of the node being opened. */
  @publicInBinary private[schemes] def push(c: Any): Unit =
    if top >= used then grow()
    slots(top) = c
    top += 1

  private def grow(): Unit =
    if top == slots.length then slots = Array.copyOf(slots, top * 2)
    used = top + 1

  /** The next result of the node being closed. */
  @publicInBinary private[schemes] def next(): Any =
    cursor += 1
    slots(cursor - 1)

  /** [[next]] as a function, for a container's `map`. */
  @publicInBinary private[schemes] val nextOne: Any => Any = _ => next()

  /** Whether the node being closed has children. */
  private[schemes] def hasChildren: Boolean = cursor < top

  /** Open a frame: `h` from `open`, its children from `first`, the first one running. */
  @publicInBinary private[schemes] def enter(h: Any, first: Int): Unit =
    frame(h)
    marks(fp * 2) = first
    marks(fp * 2 + 1) = first
    fp += 1

  /** [[enter]] for a counted run: only the running child is kept. */
  @publicInBinary private[schemes] def enterCounted(h: Any, first: Int): Unit =
    frame(h)
    marks(fp) = first
    fp += 1

  private def frame(h: Any): Unit =
    if fp >= usedFrames then
      if fp == held.length then
        held = Array.copyOf(held, fp * 2)
        marks = Array.copyOf(marks, fp * 4)
      usedFrames = fp + 1
    held(fp) = h

  /** Ready for the next run: what this one wrote dropped, so no value outlives its run. Arrays that
    * grew past `Keep` are let go rather than kept for the thread.
    */
  private[schemes] def release(): Unit =
    if slots.length > Keep || held.length > Keep then
      slots = new Array[Any](Initial)
      held = new Array[Any](Initial)
      marks = new Array[Int](Initial * 2)
    else
      java.util.Arrays.fill(slots.asInstanceOf[Array[AnyRef]], 0, used, null)
      java.util.Arrays.fill(held.asInstanceOf[Array[AnyRef]], 0, usedFrames, null)
    top = 0
    cursor = 0
    fp = 0
    used = 0
    usedFrames = 0

object HeapStack:

  private inline val Initial = 16

  // ponytail: each thread keeps up to Keep slots (~200 KB with the frames); many threads each
  // running a deep scheme once (virtual threads) keep that much each. Lower it, or pool, if so.
  private inline val Keep = 1 << 14

  /** Push a child onto the stack: `F.foldLeft(layer, st)(pushTo)` pushes a layer's children. */
  private[schemes] val pushTo: (HeapStack, Any) => HeapStack = (st, c) =>
    st.push(c)
    st

  /** A [[HeapStack]] for primitive results: an `Int`, `Long` or `Double` result is pushed as its
    * raw bits on `bits`, never boxed. Only the finished children waiting for their parent are on
    * it, in order: a node about to close pops its children's results (`closing`), then reads them
    * in order (`nextBits`).
    */
  final class Bits @publicInBinary private[schemes] () extends HeapStack:
    private var bits = new Array[Long](Initial)
    private var btop = 0
    private var bcursor = 0

    @publicInBinary private[schemes] def putBits(b: Long): Unit =
      if btop == bits.length then bits = Array.copyOf(bits, btop * 2)
      bits(btop) = b
      btop += 1

    @publicInBinary private[schemes] def closing(k: Int): Unit =
      btop -= k
      bcursor = btop

    @publicInBinary private[schemes] def nextBits(): Long =
      bcursor += 1
      bits(bcursor - 1)

    override private[schemes] def release(): Unit =
      super.release()
      if bits.length > Keep then bits = new Array[Long](Initial)
      btop = 0
      bcursor = 0

  /** One stack of a kind per thread, handed to one run at a time: a run started while it is busy (a
    * scheme inside another's algebra) gets a fresh one.
    */
  final private[schemes] class Cache[S <: HeapStack](fresh: () => S) extends ThreadLocal[S]:
    override protected def initialValue(): S = fresh()

    @publicInBinary private[schemes] def take(): S =
      val s = get()
      if s.busy then fresh()
      else
        s.busy = true
        s

  @publicInBinary private[schemes] val plain: Cache[HeapStack] = new Cache(() => new HeapStack)
  @publicInBinary private[schemes] val raw: Cache[Bits] = new Cache(() => new Bits)

  /** Hand `st` back to its thread's cache, if it came from there. */
  @publicInBinary private[schemes] def give(st: HeapStack): Unit =
    if st.busy then
      st.release()
      st.busy = false

  /** Whether `R` is kept as raw bits: `Int`, `Long` or `Double`. */
  private transparent inline def primitive[R]: Boolean =
    summonFrom {
      case _: (R =:= Int)    => true
      case _: (R =:= Long)   => true
      case _: (R =:= Double) => true
      case _                 => false
    }

  /** The stack for results of type `R`. */
  @publicInBinary private[schemes] inline def make[R]: HeapStack =
    inline if primitive[R] then raw.take() else plain.take()

  /** `r` as raw bits. */
  private inline def toBits[R](r: R): Long =
    summonFrom {
      case _: (R =:= Double) => java.lang.Double.doubleToRawLongBits(r.asInstanceOf[Double])
      case _: (R =:= Long)   => r.asInstanceOf[Long]
      case _                 => r.asInstanceOf[Int].toLong
    }

  /** Keep `r`, the result of the child at `i`, for its parent. */
  @publicInBinary private[schemes] inline def put[R](st: HeapStack, i: Int, r: R): Unit =
    inline if primitive[R] then st.asInstanceOf[Bits].putBits(toBits(r)) else st.slots(i) = r

  /** The next result of the node being closed, of type `R`. */
  @publicInBinary private[schemes] inline def nextOf[R](st: HeapStack): R =
    inline if primitive[R] then
      val b = st.asInstanceOf[Bits].nextBits()
      summonFrom {
        case _: (R =:= Double) => java.lang.Double.longBitsToDouble(b).asInstanceOf[R]
        case _: (R =:= Long)   => b.asInstanceOf[R]
        case _                 => b.toInt.asInstanceOf[R]
      }
    else st.next().asInstanceOf[R]

  /** In a counted run, the first thing `close` does for a node with `k` children: they are popped,
    * to be read in order.
    */
  @publicInBinary private[schemes] inline def window[R](st: HeapStack, k: Int): Unit =
    st.top -= k
    st.cursor = st.top
    inline if primitive[R] then st.asInstanceOf[Bits].closing(k)

  /** The pure heap engine on `root`, results of type `R`: each node opened by `open(n, st)`, which
    * pushes its children and returns what `close` needs of it (or a [[Stop]] holding its result),
    * and closed by `close(n, held, st)`, which reads its children's results in order. `inline`,
    * with `open` and `close` inlined into the walk, so each caller gets its own walk: its calls
    * stay monomorphic, and a primitive result stays unboxed. In a `counted` run `close` knows its
    * node's child count from the node's case and starts with [[window]], so a frame keeps only its
    * running child.
    */
  @publicInBinary private[schemes] inline def run[R](root: Any, inline counted: Boolean)(
      inline open: (Any, HeapStack) => Any,
      inline close: (Any, Any, HeapStack) => R,
  ): R =
    val st = make[R]
    try
      st.push(root)
      // `i` the slot of the node to open (`down`), or `r` the result of the node that just closed
      @tailrec def go(i: Int, r: R, down: Boolean): R =
        if down then
          val n = st.slots(i)
          val first = st.top
          inline if !counted then st.cursor = first
          open(n, st) match
            case s: Stop =>
              st.top = first
              go(i, s.value.asInstanceOf[R], false)
            case h =>
              if st.top == first then go(i, close(n, h, st), false)
              else
                inline if counted then st.enterCounted(h, first) else st.enter(h, first)
                go(first, r, true)
        else if st.fp == 0 then r
        else
          val f = st.fp - 1
          val m = inline if counted then f else f * 2 + 1 // the running child's mark
          val c = st.marks(m)
          put[R](st, c, r)
          if c + 1 < st.top then
            st.marks(m) = c + 1
            go(c + 1, r, true)
          else
            st.fp = f
            val self = if f == 0 then 0 else st.marks(m - (inline if counted then 1 else 2))
            inline if counted then go(self, close(st.slots(self), st.held(f), st), false)
            else
              val first = st.marks(m - 1)
              st.cursor = first
              inline if primitive[R] then st.asInstanceOf[Bits].closing(st.top - first)
              val result = close(st.slots(self), st.held(f), st)
              st.top = first
              go(self, result, false)
      go(0, null.asInstanceOf[R], true)
    finally give(st)
