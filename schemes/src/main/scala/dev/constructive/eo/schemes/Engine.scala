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

  /** One run of [[refold]]'s on-stack path. No heap frame per node: each open node keeps its node,
    * its layer and its children (each overwritten by its result) in `vals`, and four ints (start,
    * current child, end, budget) in `ints`. The continuations — `this` for a child's result,
    * `onLayer` / `onEarly` for an effectful step — are shared by every node: whichever runs belongs
    * to the innermost open node, because `M` sequences them in the walk's own order, even when it
    * defers them (`Eval`).
    *
    * A value ready at once skips `M`: a pure fold or an early `Left` hands its result over as
    * `done` (`M.pure` of [[Plain]]), the value in `plain`. [[seq]] arms each continuation before
    * `M.flatMap` calls it: one that `M` runs at once (`Option`, `Either`) only hands its value back
    * the same way, and the walk goes on in the caller's frame — no `M.pure` per node, and no
    * `flatMap` frame left under the subtree. One that `M` defers runs the walk itself.
    */
  final private class OnStack[M[_], F[_], N, R](walk: Walk[M, F, N, R]) extends (R => M[R]):
    import walk.{alg, step, F, M}
    private var vals = new Array[Any](32)
    private var top = 0
    private var ints = new Array[Int](32)
    private var fp = 0
    private var plain: Any = null
    private var cursor = 0
    private var armed = false

    private val push: (Unit, N) => Unit = (_, c) => pushVal(c)

    private val refill: Any => Any = _ =>
      cursor += 1
      vals(cursor - 1)

    /** `M`'s [[Plain]]: what a step hands back for a result it put in `plain`. */
    private val done: M[R] = M.pure(Plain.asInstanceOf[R])

    private val onLayer: F[N] => M[R] = l => if disarm() then plainly(l) else expand(l)
    private val onEarly: Either[R, F[N]] => M[R] = e => if disarm() then plainly(e) else early(e)
    private val expandAny: Any => M[R] = l => expand(l.asInstanceOf[F[N]])
    private val earlyAny: Any => M[R] = e => early(e.asInstanceOf[Either[R, F[N]]])
    private val childAny: Any => M[R] = child

    def run(n: N): M[R] =
      val m = rec(n, 0)
      if isDone(m) then M.pure(plain.asInstanceOf[R]) else M.map(m)(resolve)

    def apply(r: R): M[R] = if disarm() then plainly(resolve(r)) else child(resolve(r))

    private def resolve(r: R): R =
      if r.asInstanceOf[AnyRef] eq Plain then plain.asInstanceOf[R] else r

    private def isDone(m: M[R]): Boolean = m.asInstanceOf[AnyRef] eq done.asInstanceOf[AnyRef]

    private def plainly(r: Any): M[R] =
      plain = r
      done

    private def disarm(): Boolean =
      val a = armed
      armed = false
      a

    /** `M.flatMap(fa)(k)`, `k` armed. `done` (the value in `plain`) when `M` ran `k` at once and
      * purely; else what goes on with `go` — `k` itself, if `M` defers it or fails.
      */
    private def seq[A](fa: M[A], k: A => M[R], go: Any => M[R]): M[R] =
      armed = true
      val m = M.flatMap(fa)(k)
      if disarm() then m
      else if isDone(m) then m
      else
        val v = plain // ran at once, but `M` wraps the result (`Writer`): go on under its effects
        M.flatMap(m)(_ => go(v))

    private def pushVal(v: Any): Unit =
      if top == vals.length then
        vals = java
          .util
          .Arrays
          .copyOf(vals.asInstanceOf[Array[AnyRef]], top * 2)
          .asInstanceOf[Array[Any]]
      vals(top) = v
      top += 1

    /** `n`'s result; past the budget, the heap engine's. */
    private def rec(n: N, budget: Int): M[R] =
      if budget >= OnStackMLimit then new Run(walk).from(n)
      else
        if fp == ints.length then ints = java.util.Arrays.copyOf(ints, fp * 2)
        ints(fp) = top
        ints(fp + 3) = budget
        fp += 4
        pushVal(n)
        pushVal(null)
        step match
          case Step.Layer(f)  => expand(f(n))
          case Step.Early(f)  => early(f(n))
          case Step.LayerM(f) =>
            val m = seq(f(n), onLayer, expandAny)
            if isDone(m) then expand(plain.asInstanceOf[F[N]]) else m
          case Step.EarlyM(f) =>
            val m = seq(f(n), onEarly, earlyAny)
            if isDone(m) then early(plain.asInstanceOf[Either[R, F[N]]]) else m

    private def early(e: Either[R, F[N]]): M[R] =
      e match
        case Left(r) =>
          pop()
          plainly(r)
        case Right(l) => expand(l)

    /** The innermost open node's layer is `l`: list its children and start on the first. */
    private def expand(l: F[N]): M[R] =
      val f = fp - 4
      val start = ints(f)
      vals(start + 1) = l
      F.foldLeft(l, ())(push)
      val first = start + 2
      if top == first then
        fold(l.asInstanceOf[F[R]]) // no child: the layer already is a layer of results
      else if ints(f + 3) + top - first >= OnStackMLimit then
        val n = vals(start).asInstanceOf[N]
        pop()
        new Run(walk).resume(n, l)
      else
        ints(f + 2) = top
        children(f, first)

    /** Run the children of the node at `f` from slot `i` on, each result in its slot, then fold. */
    @tailrec private def children(f: Int, i: Int): M[R] =
      ints(f + 1) = i
      val m = rec(vals(i).asInstanceOf[N], ints(f + 3) + i - ints(f) - 1)
      val r = if isDone(m) then m else seq(m, this, childAny)
      if !isDone(r) then r
      else
        vals(i) = plain
        if i + 1 < ints(f + 2) then children(f, i + 1) else close(f)

    /** `r` is the innermost open node's current child's result: start on the next, or fold. */
    private def child(r: Any): M[R] =
      val f = fp - 4
      val i = ints(f + 1)
      vals(i) = r
      if i + 1 < ints(f + 2) then children(f, i + 1) else close(f)

    /** Fold the node at `f`, its children's slots all results. */
    private def close(f: Int): M[R] =
      cursor = ints(f) + 2
      fold(F.map(vals(ints(f) + 1).asInstanceOf[F[Any]])(refill).asInstanceOf[F[R]])

    /** Close the innermost open node and fold its layer of results. */
    private def fold(l: F[R]): M[R] =
      val n = vals(ints(fp - 4)).asInstanceOf[N]
      pop()
      alg match
        case Alg.Pure(g) => plainly(g(n, l))
        case Alg.InM(g)  => g(n, l)

    private def pop(): Unit =
      fp -= 4
      top = ints(fp)

  /** [[OnStack]]'s marker for a result handed over plainly. */
  private val Plain = new AnyRef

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
    * `value` is what `phase` says: the node to visit, the layer to expand or fold, or a finished
    * result; `node` the node a layer belongs to.
    */
  final private class Run[M[_], F[_], N, R](walk: Walk[M, F, N, R]):
    import walk.{alg, step, F, M}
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

    /** Continue from `n`, whose step already gave the layer `l`. */
    def resume(n: N, l: F[N]): M[R] =
      node = n
      val _ = set(Expand, l)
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
          val children = childArray(value.asInstanceOf[F[N]])(using F)
          if children.length == 0 then
            phase = Fold // no child: the layer already is a layer of results
          else
            stack.append(new Frame(node.asInstanceOf[N], value, children))
            val _ = set(Visit, children(0))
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
  final private class Frame[N](val node: N, layer: Any, children: Array[Any]) extends (Any => Any):
    private var i = 0

    /** Record `r` as the current child's result; `true` while children remain. */
    def offer(r: Any): Boolean =
      children(i) = r
      i += 1
      i < children.length

    def next(): Any = children(i)

    /** The layer with each child replaced, in order, by its result. */
    def refilled[F[_]](using F: Functor[F]): Any =
      i = 0
      F.map(layer.asInstanceOf[F[Any]])(this)

    def apply(child: Any): Any =
      val r = children(i)
      i += 1
      r

  private val NoChildren = new Array[Any](0)

  /** `l`'s children in a fresh array (a shared empty one for a leaf). */
  private def childArray[F[_], N](l: F[N])(using F: Foldable[F]): Array[Any] =
    val n = F.foldLeft(l, 0)((i, _) => i + 1)
    if n == 0 then NoChildren
    else
      val arr = new Array[Any](n)
      val _ = F.foldLeft(l, 0) { (i, c) =>
        arr(i) = c
        i + 1
      }
      arr
