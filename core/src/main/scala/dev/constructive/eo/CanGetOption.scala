package dev.constructive.eo

import cats.Monoid

import accessor.PartialAccessor
import optics.Optic

/** Capability: an `A` may be read out of an `S` — the carrier-free surface of any optic whose
  * carrier admits [[accessor.PartialAccessor]] (Prism, Optional, AffineFold).
  *
  * Prefer this trait in consuming signatures; see [[CanGet]] for the doctrine and the one-optic-
  * given-per-`(S, A)` coherence rule.
  *
  * Every `CanGetOption` is a [[CanFold]] over its at-most-one focus (a miss folds to
  * `Monoid.empty`).
  */
@FunctionalInterface
trait CanGetOption[S, A] extends CanFold[S, A], AtMostOne[S, A]:
  def getOption(s: S): Option[A]

  private[eo] inline def peek(s: S): Option[A] = getOption(s)

  def foldMap[M: Monoid](f: A => M)(s: S): M =
    getOption(s) match
      case Some(a) => f(a)
      case None    => Monoid[M].empty

/** Holds the given that derives a [[CanGetOption]] from any `Optic` in scope whose carrier has a
  * `PartialAccessor`. The subject-first extension `s.getOption[A]` is top-level in
  * `dev.constructive.eo`.
  */
object CanGetOption:

  /** Derive from any optic in scope whose carrier can partially read. Optic before gate in the same
    * using clause — see [[CanGet]] for the SIP-64 ordering rationale.
    */
  given [S, T, A, B, F[_, _]](using
      o: Optic[S, T, A, B, F],
      acc: PartialAccessor[F],
  ): CanGetOption[S, A] = o.getOption

export optics.Optic.getOption

extension [S](s: S)
  /** Read the optional `A` focus out of `s` via the [[CanGetOption]] instance in scope. */
  inline def getOption[A](using cgo: CanGetOption[S, A]): Option[A] = cgo.getOption(s)
