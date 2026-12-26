package dev.constructive.eo
package compose

import cats.syntax.either.*

import optics.Optic

/** Composition algebra for a two-parameter carrier `F[_, _]`. [[composeTo]] threads the focus
  * through inner ∘ outer to produce `F[Z, C]`; [[composeFrom]] unfolds it back. `Xo` / `Xi` are the
  * outer / inner optics' existentials; named distinct from `Optic#X` so `composeTo` / `composeFrom`
  * can refinement-type on them. Carriers can specialise by pattern-matching on the `outer` /
  * `inner` arguments.
  *
  * @tparam F
  *   carrier
  * @tparam Xo
  *   outer-optic existential
  * @tparam Xi
  *   inner-optic existential
  */
trait AssociativeFunctor[F[_, _], Xo, Xi] extends Serializable:
  /** Combined existential carried through the composed optic. */
  type Z

  /** Push-side: `outer.to(s)` → focus through `inner.to` → reassemble as `F[Z, C]`. */
  def composeTo[S, T, A, B, C, D](
      s: S,
      outer: Optic[S, T, A, B, F] { type X = Xo },
      inner: Optic[A, B, C, D, F] { type X = Xi },
  ): F[Z, C]

  /** Pull-side: unfold `F[Z, D]` back through `inner.from` and `outer.from`. */
  def composeFrom[S, T, A, B, C, D](
      xd: F[Z, D],
      inner: Optic[A, B, C, D, F] { type X = Xi },
      outer: Optic[S, T, A, B, F] { type X = Xo },
  ): T

/** Typeclass instances for [[AssociativeFunctor]]. */
object AssociativeFunctor:

  /** An [[AssociativeFunctor]] that also has its two passes as `inline` kernels over the operands'
    * steps. `Optic.andThen` writes them out at each call site, so every composed optic calls its
    * own operands there, instead of all of them sharing the one megamorphic `outer.to` / `inner.to`
    * in `composeTo` / `composeFrom`. Both forms must agree (`InlinedKernelsSpec`).
    *
    * The steps are plain parameters, not `inline` ones: Scala 3.9 crashes in `LambdaLift` on an
    * `inline` step whose argument is `Unit` (two composed Getters).
    */
  trait Inlined[F[_, _], Xo, Xi] extends AssociativeFunctor[F, Xo, Xi]:
    /** `composeTo`, from what the outer read. */
    inline def joinTo[A, C](fa: F[Xo, A])(inner: A => F[Xi, C]): F[Z, C]

    /** `composeFrom`, given both write-backs. */
    inline def joinFrom[T, B, D](
        fd: F[Z, D]
    )(inner: F[Xi, D] => B, outer: F[Xo, B] => T): T

  /** `Tuple2` — `Z = (Xo, Xi)`. Powers `lens.andThen(lens)`.
    *
    * @group Instances
    */
  given tupleAssocF[Xo, Xi]: Inlined[Tuple2, Xo, Xi] with
    type Z = (Xo, Xi)

    def composeTo[S, T, A, B, C, D](
        s: S,
        outer: Optic[S, T, A, B, Tuple2] { type X = Xo },
        inner: Optic[A, B, C, D, Tuple2] { type X = Xi },
    ): (Z, C) =
      val (x, a) = outer.to(s)
      val (y, c) = inner.to(a)
      (x -> y, c)

    def composeFrom[S, T, A, B, C, D](
        xd: (Z, D),
        inner: Optic[A, B, C, D, Tuple2] { type X = Xi },
        outer: Optic[S, T, A, B, Tuple2] { type X = Xo },
    ): T =
      val ((x, y), d) = xd
      outer.from(x, inner.from(y, d))

    inline def joinTo[A, C](fa: (Xo, A))(inner: A => (Xi, C)): (Z, C) =
      val fc = inner(fa._2)
      ((fa._1, fc._1), fc._2)

    inline def joinFrom[T, B, D](
        fd: (Z, D)
    )(inner: ((Xi, D)) => B, outer: ((Xo, B)) => T): T =
      outer((fd._1._1, inner((fd._1._2, fd._2))))

  /** `Either` — bubbles `Left` miss branches up. Powers `prism.andThen(prism)`.
    *
    * @group Instances
    */
  given eitherAssocF[Xo, Xi]: Inlined[Either, Xo, Xi] with
    type Z = Either[Xo, Xi]

    def composeTo[S, T, A, B, C, D](
        s: S,
        outer: Optic[S, T, A, B, Either] { type X = Xo },
        inner: Optic[A, B, C, D, Either] { type X = Xi },
    ): Either[Z, C] =
      outer.to(s).fold(_.asLeft[Xi].asLeft[C], inner.to(_).leftMap(_.asRight[Xo]))

    def composeFrom[S, T, A, B, C, D](
        xd: Either[Z, D],
        inner: Optic[A, B, C, D, Either] { type X = Xi },
        outer: Optic[S, T, A, B, Either] { type X = Xo },
    ): T =
      xd match
        case r @ Right(_)   => outer.from(Right(inner.from(r.widenLeft[Xi])))
        case Left(Right(y)) => outer.from(Right(inner.from(Left(y))))
        case Left(Left(x))  => outer.from(Left(x))

    inline def joinTo[A, C](fa: Either[Xo, A])(inner: A => Either[Xi, C]): Either[Z, C] =
      fa match
        case Left(x)  => Left(Left(x))
        case Right(a) =>
          inner(a) match
            case Left(y)      => Left(Right(y))
            case r @ Right(_) => r.widenLeft[Z]

    inline def joinFrom[T, B, D](
        fd: Either[Z, D]
    )(inner: Either[Xi, D] => B, outer: Either[Xo, B] => T): T =
      fd match
        case r @ Right(_)   => outer(Right(inner(r.widenLeft[Xi])))
        case Left(Right(y)) => outer(Right(inner(Left(y))))
        case Left(Left(x))  => outer(Left(x))
