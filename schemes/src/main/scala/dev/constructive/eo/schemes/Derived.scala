package dev.constructive.eo
package schemes

import scala.annotation.publicInBinary

import cats.{Applicative, Eval, Foldable, Functor, Traverse}

import optics.{Fold, ForgetFold, Unfold}

/** The parent of the `Basis[F, S]` that [[Basis.derived]] derives. The generated subclass writes
  * each direction as one pattern match: `projectAny` / `embedAny` here, overrides of `projectMap` /
  * `embedMap` that build their one layer or node straight from the input, and the loops `foldAny` /
  * `buildAny` that [[Schemes]]' folds and builds run on a derived basis.
  *
  * Only the macro extends it (the constructor is private to the package), so a basis of this class
  * is known to pair each case of `S` with its namesake in `F`: the fused schemes rely on that.
  */
abstract class DerivedBasis[F[_], S] @publicInBinary private[schemes] (using Foldable[F])
    extends Basis[F, S]:

  // `S` and `F[S]` are passed as `Any`, so the generated overrides need no bridge methods.

  protected def projectAny(s: Any): Any

  protected def embedAny(fa: Any): Any

  /** `combine(s, layer)`, the layer's children each folded by this same loop one level deeper; at
    * `Engine.OnStackLimit` levels, `deep(s)` instead (the heap engine).
    */
  protected def foldAny(s: Any, combine: (Any, Any) => Any, deep: Any => Any, depth: Int): Any

  /** The node built from `step(n)`, its children each built by this same loop one level deeper, or
    * the value of a [[Stop]] that `step` returns; at `Engine.OnStackLimit` levels, `deep(n)`.
    */
  protected def buildAny(n: Any, step: Any => Any, deep: Any => Any, depth: Int): Any

  /** Push `s`'s children onto `st`, in field order: the heap engine's read of a node. */
  protected def pushAny(s: Any, st: HeapStack): Unit

  /** Push the children of `fa`, a layer, onto `st`, in field order, as `embedMap` reads them. */
  protected def pushLayerAny(fa: Any, st: HeapStack): Unit

  /** [[pushAny]], for a fused `cata`'s heap engine. */
  @publicInBinary final private[schemes] def pushChildren(s: Any, st: HeapStack): Unit =
    pushAny(s, st)

  val project: ForgetFold[S, F, S] = Fold.coalgebra(s => projectAny(s).asInstanceOf[F[S]])
  val embed: Unfold[S, S, F] = Unfold.algebra(fs => embedAny(fs).asInstanceOf[S])

  /** The fold whose node `s` with its layer of results `l` is `combine(s, l)`. */
  final private[schemes] def foldWith[R](combine: (S, F[R]) => R, deep: S => R): S => R =
    val c = combine.asInstanceOf[(Any, Any) => Any]
    val d = deep.asInstanceOf[Any => Any]
    s => foldAny(s, c, d, 0).asInstanceOf[R]

  /** The build reading each seed by `step`: a layer of seeds, or a [[Stop]] holding a finished `S`.
    */
  final private[schemes] def buildWith[N](step: N => Any, deep: N => S): N => S =
    val st = step.asInstanceOf[Any => Any]
    val d = deep.asInstanceOf[Any => Any]
    n => buildAny(n, st, d, 0).asInstanceOf[S]

  /** [[foldWith]]'s fold on the heap engine: a node's children pushed straight from its fields, and
    * its layer of results made from its case by `projectMap`.
    */
  final private[schemes] def foldShape[R](combine: (S, F[R]) => R)(using Functor[F]): Engine.Shape =
    new Engine.Shape:
      def open(n: Any, st: HeapStack): Any =
        pushAny(n, st)
        n

      def close(n: Any, held: Any, st: HeapStack): Any =
        val s = n.asInstanceOf[S]
        combine(s, projectMap(s, st.nextOne.asInstanceOf[S => R]))

  /** [[buildWith]]'s build on the heap engine: each node made from its layer of seeds by
    * `embedMap`, no layer of `S` in between. The layer's children are pushed by its case, in the
    * field order `embedMap` reads them in, not by `F`'s `Foldable`.
    */
  final private[schemes] def buildShape[N](step: N => Any)(using Functor[F]): Engine.Shape =
    new Engine.Shape:
      def close(n: Any, held: Any, st: HeapStack): Any =
        embedMap(held.asInstanceOf[F[N]], st.nextOne.asInstanceOf[N => S])

      def open(n: Any, st: HeapStack): Any =
        val l = step(n.asInstanceOf[N])
        l match
          case _: Stop => l
          case _       =>
            pushLayerAny(l, st)
            l

/** What a build step returns in place of a layer for a subtree it finished early (`apo`'s grafted
  * `S`, `elgot`'s result).
  */
final private[schemes] class Stop(val value: Any)

/** What derived code calls on a container field `G[A]`, given its `Traverse[G]` as `t`. Every type
  * is erased to `Any`, so the generated code needs no type arguments.
  */
@publicInBinary
private[schemes] object DerivedOps:

  /** Every type applied to it is `Any`: the erased stand-in for an effect or a container. */
  type Ap = [x] =>> Any

  private inline def ops(t: AnyRef): Traverse[Ap] = t.asInstanceOf[Traverse[Ap]]

  /** `outer` composed with `inner`: the `Traverse` of `G[H[_]]` for a nested container field. */
  @publicInBinary private[schemes] def compose(outer: AnyRef, inner: AnyRef): AnyRef =
    ops(outer).compose[Ap](using ops(inner))

  @publicInBinary private[schemes] def map(t: AnyRef, ga: Any, f: Any => Any): Any =
    ops(t).map(ga)(f)

  @publicInBinary private[schemes] def traverse(
      t: AnyRef,
      ga: Any,
      f: Any => Any,
      g: Applicative[Ap],
  ): Any = ops(t).traverse[Ap, Any, Any](ga)(f)(using g)

  @publicInBinary private[schemes] def foldLeft(
      t: AnyRef,
      ga: Any,
      b: Any,
      f: (Any, Any) => Any
  ): Any = ops(t).foldLeft(ga, b)(f)

  /** Push each child in the container `ga` onto `st`. */
  @publicInBinary private[schemes] def pushAll(t: AnyRef, ga: Any, st: HeapStack): Unit =
    val _ = ops(t).foldLeft(ga, st)(HeapStack.pushTo)

  @publicInBinary private[schemes] def foldRight(
      t: AnyRef,
      ga: Any,
      lb: Eval[Any],
      f: (Any, Eval[Any]) => Eval[Any],
  ): Eval[Any] = ops(t).foldRight(ga, lb)(f)
