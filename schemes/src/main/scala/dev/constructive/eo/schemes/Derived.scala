package dev.constructive.eo
package schemes

import scala.annotation.publicInBinary

import cats.{Applicative, Eval, Foldable, Traverse}

import optics.{Fold, ForgetFold, Unfold}

/** The parent of the `Basis[F, S]` that [[Basis.derived]] derives. The generated subclass writes
  * each direction as one pattern match: `projectAny` / `embedAny` here, and overrides of
  * `projectMap` / `embedMap` that build their one layer or node straight from the input.
  */
abstract class DerivedBasis[F[_], S](using Foldable[F]) extends Basis[F, S]:

  // `S` and `F[S]` are passed as `Any`, so the generated overrides need no bridge methods.

  protected def projectAny(s: Any): Any

  protected def embedAny(fa: Any): Any

  val project: ForgetFold[S, F, S] = Fold.coalgebra(s => projectAny(s).asInstanceOf[F[S]])
  val embed: Unfold[S, S, F] = Unfold.algebra(fs => embedAny(fs).asInstanceOf[S])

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

  @publicInBinary private[schemes] def foldRight(
      t: AnyRef,
      ga: Any,
      lb: Eval[Any],
      f: (Any, Eval[Any]) => Eval[Any],
  ): Eval[Any] = ops(t).foldRight(ga, lb)(f)
