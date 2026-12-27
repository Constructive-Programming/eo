package dev.constructive.eo
package optics

import compose.AssociativeFunctor

/** `outer ∘ inner` for the `inline` `andThen`s: a lambda of its own at every compose site (see
  * [[Getter.andThen]]), holding the two functions only (see [[holding]]).
  */
private[optics] inline def fuse[A, B, C](outer: B => C, inner: A => B): A => C =
  holding(outer, inner)((f, g) => a => f(g(a)))

/** `body` over two operands bound to `val`s first. An `inline` `andThen` puts its operands' paths
  * into the lambdas it writes, so composing two fields of a class would capture that class, and the
  * optic would serialize only if the class does. `Singleton` keeps each operand's precise type, and
  * with it the `inline` members of a concrete optic.
  */
private[optics] inline def holding[X <: Singleton, Y <: Singleton, R](outer: X, inner: Y)(
    inline body: (X, Y) => R
): R =
  val o: X = outer
  val i: Y = inner
  body(o, i)

/** `outer ∘ inner` under their shared carrier. `af`'s members, when `inline`, expand into the class
  * written here, so it calls these two operands and no shared code. The class is named: an
  * anonymous one in an `inline` method is a compiler warning.
  */
private[optics] inline def associate[S, T, A, B, C, D, F[_, _]](
    outer: Optic[S, T, A, B, F],
    inner: Optic[A, B, C, D, F],
)(af: AssociativeFunctor[F, outer.X, inner.X]): Optic[S, T, C, D, F] =
  holding(outer, inner): (o, i) =>
    final class Composed extends Optic[S, T, C, D, F]:
      type X = af.Z
      def to(s: S): F[X, C] = af.composeTo(s, o, i)
      def from(xd: F[X, D]): T = af.composeFrom(xd, i, o)
    new Composed
