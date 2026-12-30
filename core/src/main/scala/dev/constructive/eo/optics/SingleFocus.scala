package dev.constructive.eo
package optics

import scala.annotation.{publicInBinary, targetName}
import scala.compiletime.summonFrom

import compose.Composer
import data.{Affine, Conditional}

/** The shared row of the concrete single-focus optics — lens, iso, prism, optional: their write row
  * ([[Writes]]) at the carrier's effect gate `C`, plus the read and write pieces [[Optic.andThen]]
  * joins into an [[Optional]].
  */
trait SingleFocus[S, T, A, B, F[_, _], -C[_[_]]]
    extends Optic[S, T, A, B, F],
      Writes[S, T, A, B, C],
      AtMostOne[S, A]:

  /** What a hit keeps for the write. */
  type Kept

  /** One read: a hit with what the write needs, or the miss's `T`. */
  private[optics] inline def foldHit[R](s: S)(inline miss: T => R)(inline hit: (Kept, A) => R): R

  /** Write `b` back from what a hit kept. */
  private[optics] inline def close(kept: Kept, b: B): T

  /** One read and one write. */
  private[optics] inline def writeAt(s: S)(inline f: A => B): T

  /** The one body behind every fused `andThen` that lands in an [[Optional]]. `inline`, on `inline`
    * members of both operands, so each call expands to what one would write by hand for its pair,
    * in a class of its own.
    */
  private[optics] inline def via[C, D](
      inner: SingleFocus[A, B, C, D, ?, ?]
  ): Optional[S, T, C, D] =
    joinWith[T, B, C, D](inner)((s, f) => writeAt(s)(inner.writeAt(_)(f)), close(_, _))

  /** [[via]] a fallible inner: a rejection is returned as is, unwritten. */
  @targetName("viaFallible")
  private[optics] inline def via[C, D, E](inner: Optional[A, Conditional[E, B], C, D]) =
    joinWith[Conditional[E, T], Conditional[E, B], C, D](inner)(
      (s, f) =>
        foldHit[Conditional[E, T]](s)(identity)((k, a) =>
          Conditional.rebuildWith(inner.writeAt(a)(f))(close(k, _))
        ),
      (k, b) => Conditional.rebuildWith(b)(close(k, _)),
    )

  /** What a hit keeps is both operands' leftovers, or the only one there is: an iso or a prism
    * keeps nothing (`Unit`), and a pair with `()` would cost every level of a chain 24 B.
    */
  private[optics] inline def joinWith[T2 >: T, B0, C, D](inner: SingleFocus[A, B0, C, D, ?, ?])(
      inline write: (S, C => D) => T2,
      inline back: (Kept, B0) => T2,
  ): Optional[S, T2, C, D] =
    summonFrom {
      case o: (Unit =:= Kept) =>
        joinAs[T2, B0, C, D, inner.Kept](back, inner, (_, l) => l, _ => o(()), identity)(write)
      case i: (Unit =:= inner.Kept) =>
        joinAs[T2, B0, C, D, Kept](back, inner, (k, _) => k, identity, _ => i(()))(write)
      case _ =>
        joinAs[T2, B0, C, D, (Kept, inner.Kept)](back, inner, (_, _), _._1, _._2)(write)
    }

  private[optics] inline def joinAs[T2 >: T, B0, C, D, M](
      inline back: (Kept, B0) => T2,
      inner: SingleFocus[A, B0, C, D, ?, ?],
      inline pack: (Kept, inner.Kept) => M,
      inline ofOuter: M => Kept,
      inline ofInner: M => inner.Kept,
  )(inline write: (S, C => D) => T2): Optional[S, T2, C, D] =
    Optional.composed[S, T2, C, D, M](
      look = peekThen(inner)(_),
      write = write,
      keep = s =>
        foldHit[Affine[(T2, M), C]](s)(new Affine.Miss(_))((k, a) =>
          inner.foldHit[Affine[(T2, M), C]](a)(b => new Affine.Miss(back(k, b)))((l, c) =>
            new Affine.Hit(pack(k, l), c)
          )
        ),
      restore = (m, d) => back(ofOuter(m), inner.close(ofInner(m), d)),
    )

  /** This optic as a fallible one: lifted onto the `Affine` carrier through its `Composer`, with
    * `Conditional[E, _]` result types, so it composes with [[ConditionalOptional]]s through the
    * ordinary `Optional.andThen`. Reads are unchanged; the write refuses a focus that is already a
    * rejection. The concrete classes' `andThen` into a fallible optic implies it
    * (`lens.andThen(fallible)`).
    */
  def conditional[E](using
      br: Composer[F, Affine]
  ): Optional[S, Conditional[E, T], A, Conditional[E, B]] =
    new Optional.Lifted[S, T, A, B, E](br.to(this))

/** The classes of this family written here: their `inline` members are there to expand, which a
  * plain [[SingleFocus]]'s are not.
  */
trait Known[S, T, A, B, F[_, _], -C[_[_]]] extends SingleFocus[S, T, A, B, F, C]

/** One focus, always there. */
trait Total[S, T, A, B, F[_, _], -C[_[_]]] extends Known[S, T, A, B, F, C], CanGet[S, A]:
  private[optics] inline def put(s: S, b: B): T

  /** The inner's focus at this one's. */
  private[optics] inline def getThen[C](inner: Total[A, ?, C, ?, ?, ?]): S => C =
    s => inner.get(get(s))

/** Writes that need no source. */
trait Built[S, T, A, B, F[_, _], -C[_[_]]] extends Known[S, T, A, B, F, C], CanReverseGet[T, B]:

  /** The stored function behind [[reverseGet]]. */
  @publicInBinary private[optics] def build: B => T

/** A miss, if there is one, is the source itself. */
trait Picks[S, T, A, B, F[_, _], -C[_[_]]] extends Built[S, T, A, B, F, C]
