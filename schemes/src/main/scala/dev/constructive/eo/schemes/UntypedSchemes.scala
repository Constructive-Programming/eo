package dev.constructive.eo
package schemes

import scala.annotation.tailrec
import scala.collection.mutable.ArrayBuffer

import data.PSVec
import optics.{Getter, Plated, Review, Unfold}

/** Recursion schemes over any `Plated[S]`, with no pattern functor: an algebra sees the node and
  * its children's results as a `PSVec` (an `Array[AnyRef]`-backed vector). The children are indexed
  * by position, so an arity mismatch is a runtime error.
  *
  * The layer for recursive types that have a `Plated` and no pattern functor: third-party trees
  * (circe `Json`, Spark `DataType` / `Row`, kyo `Structure.Value`, zio-schema `DynamicValue`) and
  * Multiplate families (`plate[A | B]`). For a type you own, prefer the typed [[Schemes]] over a
  * derived `Basis`: its algebras are checked by the compiler, and its `cata` / `ana` / `hylo` are
  * fused, several times faster than these, which are never fused.
  *
  * The *fold* schemes ([[cata]] / [[hylo]]) take an algebra `(N, PSVec[R]) => R` — a node plus its
  * already-folded children. The *build* scheme ([[ana]]) takes a [[Coalg]]: a seed yields its child
  * seeds together with how to assemble the node. All run on one stack-safe engine: a `< 512`-deep
  * on-stack fast path that falls back, per deep subtree, to a heap `ArrayBuffer` machine. Because
  * they are optics, `ana(…).cross(cata(…))` is the materializing `hylo`.
  *
  * Reached as `Schemes.untyped`.
  */
object UntypedSchemes:

  /** Closure-carrying coalgebra (the anamorphism input): a seed yields its child seeds plus a
    * combiner from the built/folded child results. A leaf is `(PSVec.empty, _ => value)`. The
    * combiner is handed a `PSVec[R]` of the same length and order as the child-seed vector — index
    * it consistently with that arity (reading `children(1)` of a 1-element vector throws
    * `IndexOutOfBounds`; ignoring `children(2)` of a 3-element one silently drops that subtree). A
    * builder that captures nothing (e.g. `ks => Node(ks(0), ks(1))`) is a singleton in Scala 3, so
    * the per-node cost of this bundled shape is just the tuple.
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

  /** Anamorphism as a `Review` (reverse-construction optic): a stack-safe unfold `Seed => S` driven
    * by a [[Coalg]]. Materializing — the built `S` is `O(nodes)`.
    *
    * Stack-safety contract: below the 512-frame on-stack limit the unfold recurses directly on the
    * JVM stack; past it, each deep subtree is handed to a heap `ArrayBuffer` machine — so any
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

  /** Depth at which the on-stack recursion hands a subtree to the heap machine — mirrors
    * `Plated.transformRecursionLimit`. Balanced trees (depth ~log n) never reach it.
    */
  final private val OnStackLimit = 512

  /** Engine for the *build* scheme ([[ana]]) and — via a per-node `(children, combine)` bundling of
    * `expand` + `alg` — for the fused [[hylo]]. One [[Coalg]] call per node yields its children and
    * its combiner closure (stored in the frame on the heap path). On-stack fast path below
    * [[OnStackLimit]], heap `ArrayBuffer` machine past it; stack-safe for any terminating
    * coalgebra.
    */
  private def unfoldCoalg[N, R](coalg: Coalg[N, R]): N => R =
    n0 => unfoldCoalgRec(coalg, n0, 0)

  /** On-stack fast path for [[unfoldCoalg]]: one [[Coalg]] call per node yields its children and
    * combiner; recurses directly up to [[OnStackLimit]], then defers to [[unfoldCoalgHeap]]. The
    * inner `@tailrec loop` fills the child-result slots left to right.
    */
  private def unfoldCoalgRec[N, R](coalg: Coalg[N, R], n: N, depth: Int): R =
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
  private def unfoldCoalgHeap[N, R](coalg: Coalg[N, R], root: N): R =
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

  /** In-place fold engine for [[cata]]. `childrenOf` returns a **fresh, owned** `Array[Any]` of the
    * node's children (via `Plated.childrenArray`); the engine folds each child and **overwrites its
    * slot with the result**, reusing that one array as the result accumulator instead of allocating
    * a separate out-array per node — then wraps it once for `alg`. Same on-stack/heap hybrid and
    * stack-safety as [[unfoldCoalg]]. Safe because `childrenArray`'s contract guarantees the array
    * is freshly allocated and not aliased.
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
