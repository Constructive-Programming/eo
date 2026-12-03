package dev.constructive.eo
package schemes

import scala.annotation.tailrec
import scala.collection.mutable.ArrayBuffer

import cats.{Id, Monad, Traverse}

import data.PSVec
import optics.{ForgetFold, Getter, Plated, Review, Unfold}
import Engine.{layered, refold, Alg, Step, Walk}

/** A fold result decorating one layer of already-decorated children — what [[Schemes.histo]]'s
  * algebra sees for each child: its result (`head`) and its whole decorated history (`tail`).
  */
final case class Attr[F[_], A](head: A, tail: F[Attr[F, A]])

/** A seed, or a layer of further steps — what [[Schemes.futu]]'s coalgebra returns for each child:
  * `Pure(seed)` to keep unfolding there, `Roll(layer)` to emit a whole layer at once.
  */
enum Coattr[F[_], A]:
  case Pure(a: A)
  case Roll(layer: F[Coattr[F, A]])

/** Recursion schemes as composable optics.
  *
  * The schemes run over a pattern functor `F` with a [[Basis]]: algebras are `Unfold[A, B, F]`
  * (`F[B] => A`, from `Unfold.algebra`), so they match `F`'s constructors by name; coalgebras are
  * `ForgetFold[A, F, B]` (`A => F[B]`, from `Fold.coalgebra`), or plain functions for the effectful
  * ones. Folds return a `Getter`, builds a `Review`, so they compose with the rest of the optic
  * algebra and satisfy the capability traits (`CanGet`, `CanReverseGet`).
  *
  * Every scheme is stack-safe at any depth. The pure ones recurse on the stack while shallow and
  * hand a subtree past 512 levels to a heap engine; the effectful ones (`…M`) recurse through
  * `M.flatMap` while shallow, hand a deeper or wider subtree to a heap engine driven by
  * `M.tailRecM`, and stop at the first failure of a short-circuiting `M`. In `Id` they are the pure
  * schemes.
  *
  * [[untyped]] holds the schemes over `Plated[S]` with `PSVec` children, no pattern functor needed.
  */
object Schemes:

  // ----- folds ------------------------------------------------------------------------------

  /** Fold: `alg` sees each node's layer with the children already folded. */
  def cata[F[_]: Traverse, S, A](alg: Unfold[A, A, F])(using Basis[F, S]): Getter[S, A] =
    fold[F, S, A, A]((_, l) => alg.embed(l), identity)

  /** Fold whose algebra also sees each child's original subtree. */
  def para[F[_]: Traverse, S, A](alg: Unfold[A, (S, A), F])(using Basis[F, S]): Getter[S, A] =
    fold[F, S, (S, A), A]((s, l) => (s, alg.embed(l)), _._2)

  /** Fold with a helper fold `aux` running alongside; `alg` sees both results per child. */
  def zygo[F[_], S, A, B](aux: Unfold[B, B, F], alg: Unfold[A, (B, A), F])(using
      F: Traverse[F],
      Bs: Basis[F, S],
  ): Getter[S, A] =
    fold[F, S, (B, A), A]((_, l) => (aux.embed(F.map(l)(_._1)), alg.embed(l)), _._2)

  /** Two folds that each see both results per child; returns the first. */
  def mutu[F[_]: Traverse, S, A, B](f: Unfold[A, (A, B), F], g: Unfold[B, (A, B), F])(using
      Basis[F, S]
  ): Getter[S, A] =
    fold[F, S, (A, B), A]((_, l) => (f.embed(l), g.embed(l)), _._1)

  /** Fold whose algebra sees every child's whole history of results ([[Attr]]). */
  def histo[F[_]: Traverse, S, A](alg: Unfold[A, Attr[F, A], F])(using Basis[F, S]): Getter[S, A] =
    fold[F, S, Attr[F, A], A]((_, l) => Attr(alg.embed(l), l), _.head)

  /** [[cata]] with an effectful algebra. A failing `M` (`None`, `Left`) ends the fold: no further
    * node is visited.
    */
  def cataM[M[_]: Monad, F[_]: Traverse, S, A](alg: Unfold[M[A], A, F])(using
      Basis[F, S]
  ): Getter[S, M[A]] =
    foldM[M, F, S, A, A]((_, l) => alg.embed(l), identity)

  /** [[para]] with an effectful algebra; stops like [[cataM]]. */
  def paraM[M[_], F[_]: Traverse, S, A](alg: Unfold[M[A], (S, A), F])(using
      M: Monad[M],
      B: Basis[F, S],
  ): Getter[S, M[A]] =
    foldM[M, F, S, (S, A), A]((s, l) => M.map(alg.embed(l))((s, _)), _._2)

  /** [[histo]] with an effectful algebra; stops like [[cataM]]. */
  def histoM[M[_], F[_]: Traverse, S, A](alg: Unfold[M[A], Attr[F, A], F])(using
      B: Basis[F, S],
      M: Monad[M],
  ): Getter[S, M[A]] =
    foldM[M, F, S, Attr[F, A], A]((_, l) => M.map(alg.embed(l))(Attr(_, l)), _.head)

  // ----- builds and refolds -----------------------------------------------------------------

  /** Unfold a seed and fold it in one pass, building no `S`. */
  def hylo[F[_]: Traverse, A, B](coalg: ForgetFold[A, F, A], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(refoldPure(Walk[Id, F, A, B](Step.Layer(coalg.read), embedding(alg)), through(alg)))

  /** [[hylo]] whose unfold may stop early: `Left(b)` is that subtree's result. */
  def elgot[F[_]: Traverse, A, B](coalg: A => Either[B, F[A]], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(refoldPure(Walk[Id, F, A, B](Step.Early(coalg), embedding(alg)), through(alg)))

  /** Build an `S` from a seed. */
  def ana[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, A])(using Basis[F, S]): Review[S, A] =
    Review(build[F, A, S](Step.Layer(coalg.read)))

  /** Build an `S` where a coalgebra step may emit several layers at once ([[Coattr]]). */
  def futu[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, Coattr[F, A]])(using
      Basis[F, S]
  ): Review[S, A] =
    val run = build[F, Coattr[F, A], S](Step.Layer(rolled(coalg.read, identity)))
    Review(a => run(Coattr.Pure(a)))

  /** Build an `S` where a child may be a finished `S` (`Left`), grafted as is, or a seed (`Right`).
    */
  def apo[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, Either[S, A]])(using
      Basis[F, S]
  ): Review[S, A] =
    Review(build[F, Either[S, A], S](Step.Early(_.map(coalg.read))).compose(Right(_)))

  /** [[hylo]] with an effectful coalgebra and algebra; stops at the first failing `M`. */
  def hyloM[M[_]: Monad, F[_]: Traverse, A, B](
      coalg: A => M[F[A]],
      alg: Unfold[M[B], B, F]
  ): Getter[A, M[B]] =
    Getter(refoldM(Walk(Step.LayerM(coalg), Alg.InM((_, l) => alg.embed(l))), throughId(alg)))

  /** [[elgot]] with an effectful coalgebra and algebra; stops at the first failing `M`. */
  def elgotM[M[_]: Monad, F[_]: Traverse, A, B](
      coalg: A => M[Either[B, F[A]]],
      alg: Unfold[M[B], B, F],
  ): Getter[A, M[B]] =
    Getter(
      refoldM(Walk[M, F, A, B](Step.EarlyM(coalg), Alg.InM((_, l) => alg.embed(l))), throughId(alg))
    )

  /** [[ana]] with an effectful coalgebra; stops at the first failing `M`. */
  def anaM[M[_]: Monad, F[_]: Traverse, A, S](coalg: A => M[F[A]])(using
      Basis[F, S]
  ): Review[M[S], A] =
    Review(refoldM(Walk[M, F, A, S](Step.LayerM(coalg), embedAlg), embedMap))

  /** [[futu]] with an effectful coalgebra; stops at the first failing `M`. */
  def futuM[M[_]: Monad, F[_]: Traverse, A, S](coalg: A => M[F[Coattr[F, A]]])(using
      Basis[F, S]
  ): Review[M[S], A] =
    val run =
      refoldM(
        Walk[M, F, Coattr[F, A], S](Step.LayerM(rolled(coalg, Monad[M].pure)), embedAlg),
        embedMap
      )
    Review(a => run(Coattr.Pure(a)))

  /** [[apo]] with an effectful coalgebra; stops at the first failing `M`. */
  def apoM[M[_], F[_]: Traverse, A, S](coalg: A => M[F[Either[S, A]]])(using
      M: Monad[M],
      B: Basis[F, S],
  ): Review[M[S], A] =
    val step: Either[S, A] => M[Either[S, F[Either[S, A]]]] = {
      case Right(a) => M.map(coalg(a))(Right(_))
      case Left(s)  => M.pure(Left(s))
    }
    Review(
      refoldM(Walk[M, F, Either[S, A], S](Step.EarlyM(step), embedAlg), embedMap).compose(Right(_))
    )

  // ----- the schemes' shapes on the engines -------------------------------------------------

  /** A fold over `S`'s layers, each read through `projectMap`, finished by `out`. */
  private def fold[F[_]: Traverse, S, R, A](combine: (S, F[R]) => R, out: R => A)(using
      B: Basis[F, S]
  ): Getter[S, A] =
    val body: (S, S => R) => R = (s, rec) => combine(s, B.projectMap(s, rec))
    Getter(
      layered(body, Walk[Id, F, S, R](Step.Layer(B.project.read), Alg.Pure(combine))).andThen(out)
    )

  /** [[fold]] with an effectful `combine`. In `Id` it is [[fold]] itself, which reads each node
    * through `projectMap` — one layer per node, where the effectful engine must read a layer and
    * then refill it with the results `M` hands back.
    */
  private def foldM[M[_], F[_]: Traverse, S, R, A](
      combine: (S, F[R]) => M[R],
      out: R => A,
  )(using M: Monad[M], B: Basis[F, S]): Getter[S, M[A]] =
    if Engine.isId(M) then fold[F, S, R, A](combine.asInstanceOf[(S, F[R]) => R], out).asInstanceOf
    else
      val run = refold(Walk[M, F, S, R](Step.Layer(B.project.read), Alg.InM(combine)))
      Getter(s => M.map(run(s))(out))

  /** A pure refold: `walk` reads a seed and folds a layer of results, and `mapAlg(l, rec)` is the
    * fold of `l` with each child folded through `rec` — fused, where it can be.
    */
  private def refoldPure[F[_], N, R](walk: Walk[Id, F, N, R], mapAlg: (F[N], N => R) => R): N => R =
    def early(f: N => Either[R, F[N]]): (N, N => R) => R = (n, rec) =>
      f(n) match
        case Left(r)  => r
        case Right(l) => mapAlg(l, rec)
    val body: (N, N => R) => R = walk.step match
      case Step.Layer(f)  => (n, rec) => mapAlg(f(n), rec)
      case Step.LayerM(f) => (n, rec) => mapAlg(f(n), rec)
      case Step.Early(f)  => early(f)
      case Step.EarlyM(f) => early(f)
    layered(body, walk)

  /** An effectful refold on the effectful engine — in `Id`, the pure scheme: [[refoldPure]] with
    * `mapAlg`, which fuses what the effectful engine must do in two steps.
    */
  private def refoldM[M[_], F[_], N, R](
      walk: Walk[M, F, N, R],
      mapAlg: => (F[N], N => R) => R,
  ): N => M[R] =
    if !Engine.isId(walk.M) then refold(walk)
    else refoldPure(walk.asInstanceOf[Walk[Id, F, N, R]], mapAlg).asInstanceOf[N => M[R]]

  /** A build: [[refoldPure]] into `S`, each node made by `embedMap`. */
  private def build[F[_]: Traverse, N, S](step: Step[Id, F, N, S])(using B: Basis[F, S]): N => S =
    refoldPure(Walk[Id, F, N, S](step, embedAlg), embedMap)

  private def embedding[F[_], N, B](alg: Unfold[B, B, F]): Alg[Id, F, N, B] =
    Alg.Pure((_, l) => alg.embed(l))

  /** `alg` of a layer with each child folded through `rec`. */
  private def through[F[_], N, B](alg: Unfold[B, B, F])(using F: Traverse[F]): (F[N], N => B) => B =
    (l, rec) => alg.embed(F.map(l)(rec))

  /** [[through]] for an algebra in `M`, used only where `M` is `Id`. */
  private def throughId[M[_], F[_]: Traverse, N, B](alg: Unfold[M[B], B, F]): (F[N], N => B) => B =
    through(alg.asInstanceOf[Unfold[B, B, F]])

  private def embedMap[F[_]: Traverse, N, S](using B: Basis[F, S]): (F[N], N => S) => S =
    B.embedMap(_, _)

  /** A [[Coattr]]'s layer: `Roll`'s as is (`wrap`ped), `Pure`'s from `coalg`. */
  private def rolled[F[_], A, X](coalg: A => X, wrap: F[Coattr[F, A]] => X): Coattr[F, A] => X = {
    case Coattr.Pure(a)     => coalg(a)
    case Coattr.Roll(layer) => wrap(layer)
  }

  private def embedAlg[M[_], F[_], N, S](using B: Basis[F, S]): Alg[M, F, N, S] =
    Alg.Pure((_, l) => B.embed.embed(l))

  // ----- untyped ----------------------------------------------------------------------------

  /** Recursion schemes over any `Plated[S]`, with no pattern functor: an algebra sees the node and
    * its children's results as a `PSVec` (an `Array[AnyRef]`-backed vector). Fast, but the children
    * are indexed by position, so an arity mismatch is a runtime error.
    *
    * The *fold* schemes ([[cata]] / [[hylo]]) take an algebra `(N, PSVec[R]) => R` — a node plus
    * its already-folded children. The *build* scheme ([[ana]]) takes a [[Coalg]]: a seed yields its
    * child seeds together with how to assemble the node. All run on one stack-safe engine: a
    * `< 512`-deep on-stack fast path that falls back, per deep subtree, to a heap `ArrayBuffer`
    * machine. Because they are optics, `ana(…).cross(cata(…))` is the materializing `hylo`.
    */
  object untyped:

    /** Closure-carrying coalgebra (the anamorphism input): a seed yields its child seeds plus a
      * combiner from the built/folded child results. A leaf is `(PSVec.empty, _ => value)`. The
      * combiner is handed a `PSVec[R]` of the same length and order as the child-seed vector —
      * index it consistently with that arity (reading `children(1)` of a 1-element vector throws
      * `IndexOutOfBounds`; ignoring `children(2)` of a 3-element one silently drops that subtree).
      * A builder that captures nothing (e.g. `ks => Node(ks(0), ks(1))`) is a singleton in Scala 3,
      * so the per-node cost of this bundled shape is just the tuple.
      */
    type Coalg[N, R] = N => (PSVec[N], PSVec[R] => R)

    /** Catamorphism as a composable `Getter`, driven by `Plated[S]`. The algebra sees the original
      * node `S` (paramorphism-flavored) plus its already-folded children.
      *
      * Stack-safety contract: below the 512-frame on-stack limit the fold recurses directly on the
      * JVM stack (no heap frames); past it, each deep subtree is handed to a heap `ArrayBuffer`
      * machine — so any *finite* tree folds without `StackOverflowError`, at any depth, and a
      * `Plated` whose children never bottom out fails by exhausting the heap (`OutOfMemoryError`),
      * not the stack. Folds child results in place (see the private `foldInPlace` engine) so it
      * allocates one array per node, not two.
      */
    def cata[S, A](alg: (S, PSVec[A]) => A)(using P: Plated[S]): Getter[S, A] =
      Getter[S, A](foldInPlace[S, A](P.childrenArray, alg))

    /** Catamorphism from a build-only optic citizen: a *pure* algebra `PSVec[A] => A` carried as an
      * [[dev.constructive.eo.optics.Unfold]], so an algebra built by optic composition
      * (`review.andThen(unfold)`, `unfold.andThen(review)`) drops straight into the fold engine.
      *
      * A `PSVec` layer is node-blind, so a pure `PSVec[A] => A` can express only
      * constructor-independent folds (`size`, child counts, …): `eval`-style algebras need the
      * `(S, PSVec[A]) => A` overload above, or the typed [[Schemes.cata]] over a pattern functor.
      */
    def cata[S, A](alg: Unfold[A, A, PSVec])(using Plated[S]): Getter[S, A] =
      cata[S, A]((_, children) => alg.embed(children))

    /** Anamorphism as a `Review` (reverse-construction optic): a stack-safe unfold `Seed => S`
      * driven by a [[Coalg]]. Materializing — the built `S` is `O(nodes)`.
      *
      * Stack-safety contract: below the 512-frame on-stack limit the unfold recurses directly on
      * the JVM stack; past it, each deep subtree is handed to a heap `ArrayBuffer` machine — so any
      * ''terminating'' coalgebra builds without `StackOverflowError`, at any depth, and a
      * non-terminating one fails by exhausting the heap (`OutOfMemoryError`), not the stack.
      */
    def ana[Seed, S](coalg: Coalg[Seed, S]): Review[S, Seed] =
      Review[S, Seed](unfoldCoalg(coalg))

    /** Hylomorphism — the **fused** refold `Seed => A`, building **no intermediate `S`**: `expand`
      * unfolds seeds and `alg` folds to `A` in one post-order pass. Returned as a `Getter[Seed, A]`
      * so it composes further. Equal to `ana(…).cross(cata(alg))` on the same computation (the hylo
      * law), but without materializing the structure.
      *
      * Stack-safety contract (same as [[cata]] / [[ana]]): on-stack recursion below the 512-frame
      * limit, then a heap `ArrayBuffer` machine per deep subtree — safe for any ''terminating''
      * `expand` at any depth; a non-terminating `expand` fails by exhausting the heap
      * (`OutOfMemoryError`), not by `StackOverflowError`.
      */
    def hylo[Seed, A](
        expand: Seed => PSVec[Seed],
        alg: (Seed, PSVec[A]) => A,
    ): Getter[Seed, A] =
      // Routed through the one Coalg engine — B/op-checked vs the dedicated
      // unfoldFold engine it replaced (SchemesBench.eoHylo, -prof gc).
      Getter[Seed, A](unfoldCoalg[Seed, A](seed => (expand(seed), rs => alg(seed, rs))))

  // ----- deprecated: the untyped schemes' former home ---------------------------------------

  @deprecated("moved to Schemes.untyped.Coalg", "2.0.0")
  type Coalg[N, R] = untyped.Coalg[N, R]

  @deprecated("moved to Schemes.untyped.cata", "2.0.0")
  def cata[S, A](alg: (S, PSVec[A]) => A)(using Plated[S]): Getter[S, A] = untyped.cata(alg)

  @deprecated("moved to Schemes.untyped.cata", "2.0.0")
  def cata[S, A](alg: Unfold[A, A, PSVec])(using Plated[S]): Getter[S, A] = untyped.cata(alg)

  @deprecated("moved to Schemes.untyped.ana", "2.0.0")
  def ana[Seed, S](coalg: untyped.Coalg[Seed, S]): Review[S, Seed] = untyped.ana(coalg)

  @deprecated("moved to Schemes.untyped.hylo", "2.0.0")
  def hylo[Seed, A](expand: Seed => PSVec[Seed], alg: (Seed, PSVec[A]) => A): Getter[Seed, A] =
    untyped.hylo(expand, alg)

  /** Depth at which the on-stack recursion hands a subtree to the heap machine — mirrors
    * `Plated.transformRecursionLimit`. Balanced trees (depth ~log n) never reach it.
    */
  final private val OnStackLimit = 512

  /** Engine for the *build* scheme ([[untyped.ana]]) and — via a per-node `(children, combine)`
    * bundling of `expand` + `alg` — for the fused [[untyped.hylo]]. One [[untyped.Coalg]] call per
    * node yields its children and its combiner closure (stored in the frame on the heap path).
    * On-stack fast path below [[OnStackLimit]], heap `ArrayBuffer` machine past it; stack-safe for
    * any terminating coalgebra.
    */
  private def unfoldCoalg[N, R](coalg: untyped.Coalg[N, R]): N => R =
    n0 => unfoldCoalgRec(coalg, n0, 0)

  /** On-stack fast path for [[unfoldCoalg]]: one [[untyped.Coalg]] call per node yields its
    * children and combiner; recurses directly up to [[OnStackLimit]], then defers to
    * [[unfoldCoalgHeap]]. The inner `@tailrec loop` fills the child-result slots left to right.
    */
  private def unfoldCoalgRec[N, R](coalg: untyped.Coalg[N, R], n: N, depth: Int): R =
    if depth >= OnStackLimit then unfoldCoalgHeap(coalg, n)
    else
      val (children, combine) = coalg(n)
      val k = children.length
      if k == 0 then combine(PSVec.empty[R])
      else
        val out = new Array[Any](k)
        @tailrec def loop(i: Int): Unit =
          if i < k then
            out(i) = unfoldCoalgRec(coalg, children(i), depth + 1)
            loop(i + 1)
        loop(0)
        combine(PSVec.unsafeWrap[R](out))

  /** Heap trampoline for [[unfoldCoalg]]: an explicit `ArrayBuffer`-backed stack post-order walk
    * with each node's combiner closure stored in its frame. `enter` and the `@tailrec loop` driver
    * share the one `stack` + `ret` cell; `loop`'s self-call stays in tail position for
    * stack-safety.
    */
  private def unfoldCoalgHeap[N, R](coalg: untyped.Coalg[N, R], root: N): R =
    final class Frame(
        val combine: PSVec[R] => R,
        val children: PSVec[N],
        val out: Array[Any],
        var i: Int,
    )
    // ArrayBuffer, not java.util.ArrayDeque: Scala.js 1.22's ArrayDeque returns null from peek()
    // on a non-empty deque once it has grown and wrapped (reproduced), so the machine would NPE.
    val stack = new ArrayBuffer[Frame]()
    var ret: Any = null
    def enter(n: N): Unit =
      val (children, combine) = coalg(n)
      if children.isEmpty then ret = combine(PSVec.empty[R])
      else stack.append(new Frame(combine, children, new Array[Any](children.length), 0))
    enter(root)
    @tailrec def loop(): R =
      if stack.isEmpty then ret.asInstanceOf[R]
      else
        val fr = stack.last
        if fr.i > 0 then fr.out(fr.i - 1) = ret
        if fr.i < fr.children.length then
          val child = fr.children(fr.i)
          fr.i += 1
          enter(child)
        else
          ret = fr.combine(PSVec.unsafeWrap[R](fr.out))
          val _ = stack.dropRightInPlace(1)
        loop()
    loop()

  /** In-place fold engine for [[untyped.cata]]. `childrenOf` returns a **fresh, owned**
    * `Array[Any]` of the node's children (via `Plated.childrenArray`); the engine folds each child
    * and **overwrites its slot with the result**, reusing that one array as the result accumulator
    * instead of allocating a separate out-array per node — then wraps it once for `alg`. Same
    * on-stack/heap hybrid and stack-safety as [[unfoldCoalg]]. Safe because `childrenArray`'s
    * contract guarantees the array is freshly allocated and not aliased.
    */
  private def foldInPlace[S, A](childrenOf: S => Array[Any], alg: (S, PSVec[A]) => A): S => A =
    s0 => foldInPlaceRec(childrenOf, alg, s0, 0)

  /** On-stack fast path for [[foldInPlace]]: post-order recursion up to [[OnStackLimit]] that folds
    * each child **into its own slot** of the freshly-owned children array (reusing it as the result
    * accumulator), then defers deep subtrees to [[foldInPlaceHeap]].
    */
  private def foldInPlaceRec[S, A](
      childrenOf: S => Array[Any],
      alg: (S, PSVec[A]) => A,
      s: S,
      depth: Int,
  ): A =
    if depth >= OnStackLimit then foldInPlaceHeap(childrenOf, alg, s)
    else
      val arr = childrenOf(s)
      val k = arr.length
      if k == 0 then alg(s, PSVec.empty[A])
      else
        @tailrec def loop(i: Int): Unit =
          if i < k then
            val child = arr(i).asInstanceOf[S]
            arr(i) = foldInPlaceRec(childrenOf, alg, child, depth + 1)
            loop(i + 1)
        loop(0)
        alg(s, PSVec.unsafeWrap[A](arr))

  /** Heap trampoline for [[foldInPlace]]: the [[unfoldCoalgHeap]] walk specialised to overwrite
    * each child's slot in the owned array with its fold result (no separate out-array). `enter` and
    * the `@tailrec loop` driver share the one `stack` + `ret` cell; `loop`'s self-call stays in
    * tail position for stack-safety.
    */
  private def foldInPlaceHeap[S, A](
      childrenOf: S => Array[Any],
      alg: (S, PSVec[A]) => A,
      root: S,
  ): A =
    final class Frame(val node: S, val arr: Array[Any], var i: Int)
    // ArrayBuffer, not java.util.ArrayDeque: Scala.js 1.22's ArrayDeque returns null from peek()
    // on a non-empty deque once it has grown and wrapped (reproduced), so the machine would NPE.
    val stack = new ArrayBuffer[Frame]()
    var ret: Any = null
    def enter(s: S): Unit =
      val arr = childrenOf(s)
      if arr.length == 0 then ret = alg(s, PSVec.empty[A])
      else stack.append(new Frame(s, arr, 0))
    enter(root)
    @tailrec def loop(): A =
      if stack.isEmpty then ret.asInstanceOf[A]
      else
        val fr = stack.last
        if fr.i > 0 then fr.arr(fr.i - 1) = ret // overwrite the just-folded child's slot
        if fr.i < fr.arr.length then
          val child = fr.arr(fr.i).asInstanceOf[S]
          fr.i += 1
          enter(child)
        else
          ret = alg(fr.node, PSVec.unsafeWrap[A](fr.arr))
          val _ = stack.dropRightInPlace(1)
        loop()
    loop()
