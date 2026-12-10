package dev.constructive.eo
package schemes

import scala.annotation.publicInBinary

import cats.{Applicative, Eval, Foldable, Functor, Traverse}

import optics.{Fold, ForgetFold, Unfold}

/** The `Traverse[F]` that [[Basis.traverse]] derives. The macro writes each operation once, over
  * `F[Any]`, as one pattern match on `F`'s cases; this class only casts those monomorphic functions
  * to the polymorphic signatures (the casts are erased).
  */
final class DerivedTraverse[F[_]] @publicInBinary private[schemes] (
    mapAny: (F[Any], Any => Any) => F[Any],
    traverseAny: (F[Any], Any => Any, Applicative[DerivedOps.Ap]) => Any,
    foldLeftAny: (F[Any], Any, (Any, Any) => Any) => Any,
    foldRightAny: (F[Any], Eval[Any], (Any, Eval[Any]) => Eval[Any]) => Eval[Any],
) extends Traverse[F]:

  override def map[A, B](fa: F[A])(f: A => B): F[B] =
    mapAny(fa.asInstanceOf[F[Any]], f.asInstanceOf[Any => Any]).asInstanceOf[F[B]]

  def traverse[G[_], A, B](fa: F[A])(f: A => G[B])(using G: Applicative[G]): G[F[B]] =
    traverseAny(
      fa.asInstanceOf[F[Any]],
      f.asInstanceOf[Any => Any],
      G.asInstanceOf[Applicative[DerivedOps.Ap]],
    ).asInstanceOf[G[F[B]]]

  def foldLeft[A, B](fa: F[A], b: B)(f: (B, A) => B): B =
    foldLeftAny(fa.asInstanceOf[F[Any]], b, f.asInstanceOf[(Any, Any) => Any]).asInstanceOf[B]

  def foldRight[A, B](fa: F[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
    foldRightAny(
      fa.asInstanceOf[F[Any]],
      lb,
      f.asInstanceOf[(Any, Eval[Any]) => Eval[Any]],
    ).asInstanceOf[Eval[B]]

/** The `Basis[F, S]` that [[Basis.derived]] derives: all four directions are one pattern match
  * each, and `projectMap` / `embedMap` build their one layer or node straight from the input.
  */
final class DerivedBasis[F[_], S] @publicInBinary private[schemes] (
    projectAny: S => F[Any],
    embedAny: F[Any] => S,
    projectMapAny: (S, Any => Any) => F[Any],
    embedMapAny: (F[Any], Any => S) => S,
)(using Foldable[F])
    extends Basis[F, S]:

  val project: ForgetFold[S, F, S] = Fold.coalgebra(projectAny.asInstanceOf[S => F[S]])
  val embed: Unfold[S, S, F] = Unfold.algebra(embedAny.asInstanceOf[F[S] => S])

  override def projectMap[A](s: S, f: S => A)(using Functor[F]): F[A] =
    projectMapAny(s, f.asInstanceOf[Any => Any]).asInstanceOf[F[A]]

  override def embedMap[A](fa: F[A], f: A => S)(using Functor[F]): S =
    embedMapAny(fa.asInstanceOf[F[Any]], f.asInstanceOf[Any => S])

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
