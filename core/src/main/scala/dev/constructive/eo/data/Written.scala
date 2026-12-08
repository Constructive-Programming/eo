package dev.constructive.eo
package data

import cats.Applicative
import cats.data.{Chain, Ior, NonEmptyChain}

/** Why a write was refused: one or more failures. Allocated only when a write fails; a successful
  * [[Written]] is the written value itself.
  *
  * @tparam E
  *   the failure type
  */
final class Rejection[+E](val failures: NonEmptyChain[E]):

  override def equals(other: Any): Boolean = other match
    case r: Rejection[?] => failures == r.failures
    case _               => false

  override def hashCode: Int = failures.hashCode

  override def toString: String = s"Rejection(${failures.toChain.toList.mkString(", ")})"

/** The result of a write that can fail: either the written `T` itself or a [[Rejection]].
  *
  * Erased to `Object` and never boxed on success: the lower bound `>: T` means every `T` already is
  * a `Written[E, T]`, so a successful write returns its value unchanged and a plain `A => A`
  * conforms to `A => Written[E, A]`. Only a refusal allocates (the `Rejection` and its chain).
  *
  * A fallible optic carries `Written` in its result types — `FallibleOptional[S, Written[E, S], A,
  * Written[E, A]]` (alias [[optics.BiOptional]]) over the [[BiAffine]] carrier: a strict miss is an
  * `BiAffine.Miss` whose pass-through value is a `Rejection`, an unreadable focus a
  * `BiAffine.Unreadable` whose read failure is one, and a refused write a `rebuild` that returns
  * one.
  *
  * '''Precondition.''' A `Rejection` is never a legitimate value of `T`: success and failure are
  * told apart by one type test.
  */
opaque type Written[+E, +T] >: T = Rejection[E] | T

object Written:

  /** A refused write with one failure. */
  inline def reject[E](e: E): Written[E, Nothing] = new Rejection(NonEmptyChain.one(e))

  /** A refused write with the given failures. */
  inline def rejectAll[E](es: NonEmptyChain[E]): Written[E, Nothing] = new Rejection(es)

  /** Lift an `Either` (left = failures) into a `Written`. */
  def fromEither[E, T](e: Either[NonEmptyChain[E], T]): Written[E, T] = e match
    case Right(t)  => t
    case Left(nec) => new Rejection(nec)

  /** The fallible `rebuild` rule: if the incoming focus `b` is already a rejection (an inner write
    * or the caller's function refused), return it unchanged; otherwise build with `ok`. Every
    * fallible optic's write goes through this one test.
    */
  inline def rebuildWith[E, B, T](b: Written[E, B])(inline ok: B => Written[E, T]): Written[E, T] =
    b match
      case r: Rejection[E @unchecked] => r
      case v                          => ok(v.asInstanceOf[B])

  extension [E, T](w: Written[E, T])

    /** One type test: the failures of a rejection, or the written value. */
    inline def fold[C](inline onRejected: NonEmptyChain[E] => C, inline onOk: T => C): C =
      w match
        case r: Rejection[E @unchecked] => onRejected(r.failures)
        case v                          => onOk(v.asInstanceOf[T])

    def isRejected: Boolean = w.isInstanceOf[Rejection[?]]

    def toEither: Either[NonEmptyChain[E], T] = w.fold(Left(_), Right(_))

    def toIor: Ior[Chain[E], T] = w.fold(nec => Ior.Left(nec.toChain), Ior.Right(_))

    def toOption: Option[T] = w.fold(_ => None, Some(_))

    inline def getOrElse[U >: T](inline orElse: => U): U = w.fold(_ => orElse, identity)

    /** Map the written value; a rejection passes through. */
    def map[U](f: T => U): Written[E, U] = w.fold(new Rejection(_), f)

  /** Accumulating `Applicative` (Validated-style): `ap` / `map2` collect the failures of every
    * rejected side. No `Monad` — sequencing would have to drop the second side's failures.
    */
  given applicative[E]: Applicative[[x] =>> Written[E, x]] with
    def pure[A](a: A): Written[E, A] = a

    def ap[A, B](ff: Written[E, A => B])(fa: Written[E, A]): Written[E, B] =
      map2(ff, fa)(_(_))

    override def map2[A, B, Z](fa: Written[E, A], fb: Written[E, B])(
        f: (A, B) => Z
    ): Written[E, Z] =
      (fa, fb) match
        case (ra: Rejection[E @unchecked], rb: Rejection[E @unchecked]) =>
          new Rejection(ra.failures ++ rb.failures)
        case (ra: Rejection[E @unchecked], _) => ra
        case (_, rb: Rejection[E @unchecked]) => rb
        case (a, b)                           => f(a.asInstanceOf[A], b.asInstanceOf[B])

    override def map[A, B](fa: Written[E, A])(f: A => B): Written[E, B] = fa.map(f)
