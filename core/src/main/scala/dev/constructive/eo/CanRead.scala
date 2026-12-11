package dev.constructive.eo

import scala.annotation.implicitNotFound

import accessor.PartialAccessor
import data.Conditional
import optics.Optic

/** Capability: the `A` focus inside an `S` can be read, or the reason it cannot — the read twin of
  * [[CanWrite]], the consuming surface of a fallible optic ([[optics.ConditionalOptional]],
  * [[optics.ConditionalPrism]], a module optic such as eo-circe's `JsonPrism`).
  *
  * The result is one flat `Conditional[E, Option[A]]`: `Some(a)` on a hit, a [[data.Rejection]]
  * when the read is refused, `None` when a lenient miss passes the source through. Prefer it in
  * consuming signatures over a concrete optic type; see [[CanGet]] for the doctrine and the
  * one-optic-given-per-`(S, A)` coherence rule.
  */
@implicitNotFound(
  "No CanRead[${S}, ${E}, ${A}]: put ONE fallible single-focus optic from ${S} to ${A} in scope " +
    "as a given (a ConditionalOptional[${S}, ${E}, ${A}], a ConditionalPrism, or a module prism " +
    "such as eo-circe's JsonPrism), whose miss type is Conditional[${E}, _]. A total optic has no " +
    "failure to report: read it with getOption. A traversal has many foci: fold them instead."
)
@FunctionalInterface
trait CanRead[S, E, A]:
  def read(s: S): Conditional[E, Option[A]]

/** Holds the given that derives a [[CanRead]] from any fallible optic in scope whose carrier has a
  * `PartialAccessor`. The subject-first extension `s.read[E, A]` is top-level in
  * `dev.constructive.eo`.
  */
object CanRead:

  /** Derive from any optic in scope whose miss type is a `Conditional[E, T]`. Optic before gate in
    * the same using clause — see [[CanGet]] for the SIP-64 ordering rationale.
    */
  given [S, E, T, A, B, F[_, _]](using
      o: Optic[S, Conditional[E, T], A, B, F],
      pa: PartialAccessor[F],
  ): CanRead[S, E, A] = o.read(_)

export optics.Optic.read

extension [S](s: S)

  /** Read the `A` focus out of `s` via the [[CanRead]] instance in scope: `Some(a)`, the rejection
    * saying why it cannot be read, or `None` for a lenient miss.
    */
  inline def read[E, A](using cr: CanRead[S, E, A]): Conditional[E, Option[A]] = cr.read(s)
