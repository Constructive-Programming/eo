package dev.constructive.eo

import forgetful.ForgetfulApplicative
import optics.Optic

/** Capability: a `T` can be constructed directly from an `A`, running `f: A => B` at the focus —
  * the carrier-free surface of any optic whose carrier admits [[forgetful.ForgetfulApplicative]]
  * (today: the `Direct`-carrier families, and Folds over an `Applicative`).
  *
  * Prefer this trait in consuming signatures; the monomorphic [[CanPut]] alias covers `A = B`. See
  * [[CanGet]] for the doctrine and the coherence rule.
  */
@FunctionalInterface
trait CanPutP[T, A, B]:
  def put(f: A => B): A => T

/** Monomorphic [[CanPutP]] (`A = B`). */
type CanPut[T, A] = CanPutP[T, A, A]

/** Holds the given that derives a [[CanPutP]] from any `Optic` in scope whose carrier has a
  * `ForgetfulApplicative`. The subject-first extensions `a.put[T]` / `a.putP[T, B]` are top-level
  * in `dev.constructive.eo`.
  */
object CanPutP:

  /** Derive from any optic in scope whose carrier can inject. Optic before gate in the same using
    * clause — see [[CanGet]] for the SIP-64 ordering rationale.
    */
  given [S, T, A, B, F[_, _]](using
      o: Optic[S, T, A, B, F],
      fa: ForgetfulApplicative[F],
  ): CanPutP[T, A, B] = o.put

export optics.Optic.put

extension [A](a: A)
  /** Construct a `T` from `a`, running `f` at the focus, via the [[CanPut]] instance in scope. */
  inline def put[T](f: A => A)(using cp: CanPut[T, A]): T = cp.put(f)(a)

  /** Polymorphic counterpart to [[put]] — allows the focus type to change from `A` to `B`. */
  inline def putP[T, B](f: A => B)(using cp: CanPutP[T, A, B]): T = cp.put(f)(a)
