package dev.constructive.eo
package optics

import scala.annotation.publicInBinary
import scala.compiletime.summonInline

import accessor.ReverseAccessor
import compose.Composer
import data.{MultiFocus, PSVec}
import forgetful.ForgetfulFunctor

/** What a body of [[Compose]] does with an operand: each call expands to the operand's own code for
  * it, chosen by the class its static type names.
  */
@publicInBinary
private[optics] object Operand:

  /** An optic as one direction sees it. */
  type ReadingIn[S, A, F[_, _]] = Optic[S, ?, A, ?, F]
  type Reading[S, A] = Optic[S, ?, A, ?, ?]
  type Building[T, B] = Optic[?, T, ?, B, ?]

  /** `body` over two operands bound to `val`s first, the inner also at the type `I` it has once the
    * seam holds. An `inline` `andThen` puts its operands' paths into the lambdas it writes, so
    * composing two fields of a class would capture that class, and the optic would serialize only
    * if the class does. The singleton types keep each operand's class, and with it its `inline`
    * members.
    */
  private inline def holding[I, R](outer: Optic[?, ?, ?, ?, ?], inner: Optic[?, ?, ?, ?, ?])(
      inline body: (outer.type, inner.type & I) => R
  ): R =
    val o: outer.type = outer
    val i: inner.type & I = summonInline[inner.type <:< (inner.type & I)](inner)
    body(o, i)

  /** `outer ∘ inner`, holding the two functions and not the optics they came from: a chain of isos
    * would load a field more at each level (`IsoBench.eoGet_6`).
    */
  inline def fuse[A, B, C](outer: B => C, inner: A => B): A => C =
    val f = outer
    val g = inner
    a => f(g(a))

  /** `body` over a pair that meets where it reads. */
  inline def reading[S, A, C, R](outer: Reading[S, A], inner: Reading[?, C])(
      inline body: (outer.type, inner.type & Reading[A, C]) => R
  ): R = holding[Reading[A, C], R](outer, inner)(body)

  /** `body` over a pair that meets where it builds. */
  inline def building[T, B, D, R](outer: Building[T, B], inner: Building[?, D])(
      inline body: (outer.type, inner.type & Building[B, D]) => R
  ): R = holding[Building[B, D], R](outer, inner)(body)

  /** `body` over a pair that meets at both seams. */
  inline def joining[S, T, A, B, F[_, _], C, D, G[_, _], R](
      outer: Optic[S, T, A, B, F],
      inner: Optic[?, ?, C, D, G],
  )(inline body: (outer.type, inner.type & Optic[A, B, C, D, G]) => R): R =
    holding[Optic[A, B, C, D, G], R](outer, inner)(body)

  /** The optic as one that writes back the `A` it reads. */
  transparent inline def writingBack[S, T, A, B, F[_, _]](o: Optic[S, T, A, B, F])(
      ev: A =:= B
  ): Optic[S, T, A, A, F] =
    inline o match
      case x: BijectionIso[S, T, A, B]  => ev.flip.liftCo[[X] =>> BijectionIso[S, T, A, X]](x)
      case x: PLens[S, T, A, B]         => ev.flip.liftCo[[X] =>> PLens[S, T, A, X]](x)
      case x: MendTearPrism[S, T, A, B] => ev.flip.liftCo[[X] =>> MendTearPrism[S, T, A, X]](x)
      case x: Optional[S, T, A, B]      => ev.flip.liftCo[[X] =>> Optional[S, T, A, X]](x)
      case x: PickMendPrism[S, A, B]    => ev.flip.liftCo[[X] =>> PickMendPrism[S, A, X]](x)

  extension [S, A](o: Reading[S, A])

    /** The focus of an optic that always has one. */
    inline def getFrom(s: S): A =
      inline o match
        case x: CanGet[S, A] => x.get(s)

    /** The focus of an optic that has one at most. */
    inline def peekAt(s: S): Option[A] =
      inline o match
        case x: SingleFocus[S, ?, A, ?, ?, ?] => x.peek(s)
        case x: CanGet[S, A]                  => new Some(x.get(s))
        case x: CanGetOption[S, A]            => x.getOption(s)

    /** The focus, if any, in front of `rest`. */
    inline def prepend(s: S, rest: List[A]): List[A] =
      inline o match
        case x: CanGet[S, A] => x.get(s) :: rest
        case _               =>
          o.peekAt(s) match
            case Some(a) => a :: rest
            case None    => rest

    /** The foci of a traversal. */
    inline def fociOf(s: S): PSVec[A] =
      inline o match
        case x: Traversal[S, ?, A, ?] => x.to(s).foci

  extension [T, B](o: Building[T, B])

    /** The write of an optic that keeps nothing. */
    inline def buildFrom(b: B): T =
      inline o match
        case x: CanReverseGet[T, B]  => x.reverseGet(b)
        case x: Optic[?, T, ?, B, f] =>
          Optic.reverseGet(x)(using summonInline[ReverseAccessor[f]])(b)

    /** The write of an [[Unfold]]. */
    inline def embedding[F[_]]: F[B] => T =
      inline o match
        case x: Unfold[T, B, F] => x.embed

  extension [S, T, A, B](o: Optic[S, T, A, B, ?])

    /** One read: the miss's `T`, or the focus. */
    inline def foldAt[R](s: S)(inline miss: T => R)(inline hit: A => R): R =
      inline o match
        case x: SingleFocus[S, T, A, B, ?, ?] => x.foldHit[R](s)(miss)((_, a) => hit(a))

    /** The write of a lens or an iso. */
    inline def putAt(s: S, b: B): T =
      inline o match
        case x: PLens[S, T, A, B] => x.enplace(s, b)
        case _                    => o.buildFrom(b)

    /** One read and one write. */
    inline def rewriteAt(s: S)(inline f: A => B): T =
      inline o match
        case x: SingleFocus[S, T, A, B, ?, ?] => x.writeAt(s)(f)

    inline def modifier(f: A => B): S => T =
      inline o match
        case x: CanModifyP[S, T, A, B] => x.modify(f)
        case x: Traversal[S, T, A, B]  => x.modify(f)
        case x: Optic[S, T, A, B, f]   =>
          Optic.modify(x)(using summonInline[ForgetfulFunctor[f]])(f)

    /** The optic on the traversal's carrier. */
    inline def lifted: Optic[S, T, A, B, MultiFocus[PSVec]] =
      inline o match
        case x: Traversal[S, T, A, B] => x
        case x: Optic[S, T, A, B, f]  => summonInline[Composer[f, MultiFocus[PSVec]]].to(x)
