package dev.constructive.eo

import accessor.ReverseAccessor
import optics.Optic

/** Capability: a `T` can be built from a `B` — the carrier-free surface of any optic whose carrier
  * admits [[accessor.ReverseAccessor]] (Iso, Prism, Review).
  *
  * Prefer this trait in consuming signatures; see [[CanGet]] for the doctrine and the coherence
  * rule.
  */
@FunctionalInterface
trait CanReverseGet[T, B]:
  def reverseGet(b: B): T

/** Holds the given that derives a [[CanReverseGet]] from any `Optic` in scope whose carrier has a
  * `ReverseAccessor`. The subject-first extension `b.reverseGet[T]` is top-level in
  * `dev.constructive.eo`.
  */
object CanReverseGet:

  /** Derive from any optic in scope whose carrier can build. Optic before gate in the same using
    * clause — see [[CanGet]] for the SIP-64 ordering rationale.
    */
  given [S, T, A, B, F[_, _]](using
      o: Optic[S, T, A, B, F],
      ra: ReverseAccessor[F],
  ): CanReverseGet[T, B] = o.reverseGet

export optics.Optic.reverseGet

extension [B](b: B)
  /** Build a `T` from `b` via the [[CanReverseGet]] instance in scope. */
  inline def reverseGet[T](using crg: CanReverseGet[T, B]): T = crg.reverseGet(b)
