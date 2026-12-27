package dev.constructive.eo

import cats.Monoid

import accessor.Accessor
import optics.Optic

/** Capability: an `A` can be read out of an `S` — the carrier-free surface of any optic whose
  * carrier admits [[accessor.Accessor]] (Lens, Iso, Getter).
  *
  * This is the type to name in a *consuming* signature: leave the subject generic and demand only
  * the evidence the method needs — `def render[T](t: T)(using id: CanGet[T, OrderId])`. Concrete
  * optic types belong where optics are constructed and composed. One optic given per `(S, A)` pair
  * should be in scope at a call site — capabilities follow ordinary typeclass coherence; newtype
  * same-typed foci apart rather than relying on implicit priority to pick between them.
  *
  * Every `CanGet` is a [[CanFold]] over its one focus: `foldMap(f)(s) = f(get(s))`. A query for
  * `CanFold[S, A]` searches only `CanFold`'s companion, so the subtyping adds no ambiguity there.
  */
@FunctionalInterface
trait CanGet[S, A] extends CanFold[S, A], AtMostOne[S, A]:
  def get(s: S): A

  private[eo] inline def peek(s: S): Option[A] = new Some(get(s))

  def foldMap[M: Monoid](f: A => M)(s: S): M = f(get(s))

/** Holds the given that derives a [[CanGet]] from any `Optic` in scope whose carrier has an
  * `Accessor`. The subject-first extension `s.get[A]` is top-level in `dev.constructive.eo`.
  */
object CanGet:

  /** Derive from any optic in scope whose carrier can always read. The optic parameter precedes the
    * gate typeclass in the same using clause deliberately: same-clause resolution runs left to
    * right, so the optic pins the carrier `F` before `Accessor[F]` is searched. (A context bound
    * `F[_, _]: Accessor` would desugar — SIP-64, Scala 3.6+ — to a clause searched FIRST, with `F`
    * still free, and fail.) Concrete optic classes implement [[CanGet]] directly, and a concrete
    * given wins over this one by specificity, so this instance only serves optics known at the
    * generic `Optic[…, F]` type.
    */
  given [S, T, A, B, F[_, _]](using o: Optic[S, T, A, B, F], acc: Accessor[F]): CanGet[S, A] = o.get

export optics.Optic.get

extension [S](s: S)
  /** Read the `A` focus out of `s` via the [[CanGet]] instance in scope. */
  inline def get[A](using cg: CanGet[S, A]): A = cg.get(s)
