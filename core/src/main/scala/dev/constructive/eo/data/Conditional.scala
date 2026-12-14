package dev.constructive.eo
package data

import cats.Applicative
import cats.data.NonEmptyChain

/** Why a write was refused: one or more failures. Allocated only when a write fails; a successful
  * [[Conditional]] is the written value itself.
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
  * a `Conditional[E, T]`, so a successful write returns its value unchanged and a plain `A => A`
  * conforms to `A => Conditional[E, A]`. Only a refusal allocates (the `Rejection` and its chain).
  *
  * A fallible optic carries `Conditional` in its result types — `Optional[S, Conditional[E, S], A,
  * Conditional[E, A]]` (alias [[optics.ConditionalOptional]]) — and keeps the ordinary [[Affine]]
  * carrier: a strict miss is an `Affine.Miss` whose pass-through value is a `Rejection`, a refused
  * write is a `rebuild` that returns one.
  *
  * '''Precondition.''' A `Rejection` is never a legitimate value of `T`: success and failure are
  * told apart by one type test. Neither is `null`: the success branch is a type test on `T`, which
  * erases to `isInstanceOf[Object]` and is false for `null`, so every success branch first refuses
  * a `null` with an `IllegalArgumentException` (a broken precondition, not a write failure). A Java
  * API whose values may be `null` maps it to a value of its own at the boundary, as eo-avro does
  * with `AvroCodec.AvroNull`.
  */
opaque type Conditional[+E, +T] >: T = Rejection[E] | T

object Conditional:

  /** The message of the `IllegalArgumentException` a `null` success raises. */
  inline val NullRefused =
    "Conditional prohibits null as a valid T: map a nullable value to a value of its own first"

  /** A refused write with one failure. */
  inline def reject[E](e: E): Conditional[E, Nothing] = new Rejection(NonEmptyChain.one(e))

  /** A refused write with the given failures. */
  inline def rejectAll[E](es: NonEmptyChain[E]): Conditional[E, Nothing] = new Rejection(es)

  /** Lift an `Either` (left = failures) into a `Conditional`. */
  def fromEither[E, T](e: Either[NonEmptyChain[E], T]): Conditional[E, T] = e match
    case Right(t)  => t
    case Left(nec) => new Rejection(nec)

  /** The fallible `rebuild` rule: if the incoming focus `b` is already a rejection (an inner write
    * or the caller's function refused), return it unchanged; otherwise build with `ok`. Every
    * fallible optic's write goes through this one test.
    */
  inline def rebuildWith[E, B, T](b: Conditional[E, B])(
      inline ok: B => Conditional[E, T]
  ): Conditional[E, T] =
    b match
      case r: Rejection[E @unchecked] => r
      case null                       => throw new IllegalArgumentException(NullRefused)
      case v: B @unchecked            => ok(v)

  extension [E, T](w: Conditional[E, T])

    /** One type test: the failures of a rejection, or the written value. */
    inline def fold[C](inline onRejected: NonEmptyChain[E] => C, inline onOk: T => C): C =
      w match
        case r: Rejection[E @unchecked] => onRejected(r.failures)
        case null                       => throw new IllegalArgumentException(NullRefused)
        case v: T @unchecked            => onOk(v)

    def isRejected: Boolean = w.isInstanceOf[Rejection[?]]

    def toEither: Either[NonEmptyChain[E], T] = w.fold(Left(_), Right(_))

    def toOption: Option[T] = w.fold(_ => None, Some(_))

    inline def getOrElse[U >: T](inline orElse: => U): U = w.fold(_ => orElse, identity)

    /** Map the written value; a rejection passes through. */
    def map[U](f: T => U): Conditional[E, U] = w.fold(new Rejection(_), f)

  /** Accumulating `Applicative` (Validated-style): `ap` / `map2` collect the failures of every
    * rejected side. No `Monad` — sequencing would have to drop the second side's failures.
    */
  given applicative[E]: Applicative[[x] =>> Conditional[E, x]] with
    def pure[A](a: A): Conditional[E, A] = a

    def ap[A, B](ff: Conditional[E, A => B])(fa: Conditional[E, A]): Conditional[E, B] =
      map2(ff, fa)(_(_))

    override def map2[A, B, Z](fa: Conditional[E, A], fb: Conditional[E, B])(
        f: (A, B) => Z
    ): Conditional[E, Z] =
      (fa, fb) match
        case (ra: Rejection[E @unchecked], rb: Rejection[E @unchecked]) =>
          new Rejection(ra.failures ++ rb.failures)
        case (ra: Rejection[E @unchecked], _)   => ra
        case (_, rb: Rejection[E @unchecked])   => rb
        case (null, _) | (_, null)              => throw new IllegalArgumentException(NullRefused)
        case (a: A @unchecked, b: B @unchecked) => f(a, b)

    override def map[A, B](fa: Conditional[E, A])(f: A => B): Conditional[E, B] = fa.map(f)

/** What a fallible optic ([[optics.ConditionalOptional]]) does when its focus is absent from the
  * source.
  *
  * Both modes keep the ordinary `Affine.Miss` arm and differ only in the value it passes through:
  * the source itself, or a [[Rejection]] saying why the focus was not found. A hit costs the same
  * in either mode.
  */
enum ConditionalMode:

  /** A miss is a rejection carrying the reason: a write that finds no focus is refused, so
    * `.modify` on a missing path reports it instead of returning the input.
    */
  case Strict

  /** A miss passes the source through unchanged: a write that finds no focus is a no-op, as for a
    * total `Optional`.
    */
  case Lenient
