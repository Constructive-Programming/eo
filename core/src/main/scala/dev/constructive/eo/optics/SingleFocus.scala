package dev.constructive.eo
package optics

import scala.annotation.targetName
import scala.compiletime.summonFrom

import compose.Composer
import data.{Affine, Conditional, MultiFocus, PSVec}

/** The shared row of the concrete single-focus optics — lens, iso, prism, optional: their write row
  * ([[Writes]]) at the carrier's effect gate `C`, plus the compositions that need a single focus
  * (with a [[Traversal]], with a [[Modify]]).
  */
trait SingleFocus[S, T, A, B, F[_, _], -C[_[_]]]
    extends Optic[S, T, A, B, F],
      Writes[S, T, A, B, C]:

  /** What a hit keeps for the write. */
  type Kept

  /** One read: a hit with what the write needs, or the miss's `T`. */
  private[optics] inline def foldHit[R](s: S)(inline miss: T => R)(inline hit: (Kept, A) => R): R

  /** One read that nothing will write back: what [[foldHit]] keeps is never built. */
  private[optics] inline def peek(s: S): Option[A]

  /** Write `b` back from what a hit kept. */
  private[optics] inline def close(kept: Kept, b: B): T

  /** One read and one write. */
  private[optics] inline def writeAt(s: S)(inline f: A => B): T

  /** The one body behind every fused `andThen` that lands in an [[Optional]]. `inline`, on `inline`
    * members of both operands, so each overload expands to what one would write by hand for its
    * pair, in a class of its own.
    */
  private[optics] inline def via[C, D](
      inner: SingleFocus[A, B, C, D, ?, ?]
  ): Optional[S, T, C, D] =
    joinWith[T, B, C, D](inner)((s, f) => writeAt(s)(inner.writeAt(_)(f)), close(_, _))

  /** [[via]] for the prism whose result is its own source type. */
  @targetName("viaPick")
  private[optics] inline def via[C, D](inner: PickMendPrism[A, C, D])(using ev: A =:= B) =
    joinWith[T, A, C, D](inner)(
      (s, f) => writeAt(s)(a => ev(inner.writeAt(a)(f))),
      (k, a) => close(k, ev(a)),
    )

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
      look = s =>
        peek(s) match
          case Some(a) => inner.peek(a)
          case None    => None,
      write = write,
      keep = s =>
        foldHit[Affine[(T2, M), C]](s)(new Affine.Miss(_))((k, a) =>
          inner.foldHit[Affine[(T2, M), C]](a)(b => new Affine.Miss(back(k, b)))((l, c) =>
            new Affine.Hit(pack(k, l), c)
          )
        ),
      restore = (m, d) => back(ofOuter(m), inner.close(ofInner(m), d)),
    )

  /** Fused `andThen(Traversal)`: this optic lifted once onto `MultiFocus[PSVec]` through its
    * carrier's `Composer` and composed with the traversal, returning the concrete [[Traversal]] —
    * so the composite stays nameable as a `Traversal` and keeps its fused inline `modify` /
    * `replace` / streaming `foldMap` (the generic `Morph` route would yield an anonymous
    * `Optic[…, MultiFocus[PSVec]]`). A prism or optional that misses contributes zero foci, so
    * writes pass the source through.
    */
  def andThen[C0, D](inner: Traversal[A, B, C0, D])(using
      br: Composer[F, MultiFocus[PSVec]]
  ): Traversal[S, T, C0, D] =
    Traversal.composed(br.to(this), inner)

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

  // ---- A fallible inner: `.conditional[E]` implied ------------------------------------------
  // An inner whose `T` is this optic's `B` inside `Conditional[E, _]` (a ConditionalOptional, a
  // ConditionalPrism, a module prism such as eo-circe's JsonPrism) composes into the fallible
  // composite `conditional[E].andThen(inner)`: an inner refusal (or strict miss) is returned as
  // is, anything else is written back by this optic. Each class fuses it in `fallibleThen`.

  /** This optic composed with a fallible `Optional` inner, `.conditional[E]` implied. */
  private[optics] def fallibleThen[C, D, E](
      o: Optional[A, Conditional[E, B], C, D]
  ): Optional[S, Conditional[E, T], C, D]

  /** `andThen` a [[ConditionalOptional]]: the fallible composite, no `.conditional`. */
  @targetName("andThenConditional")
  def andThen[E, C, D](inner: Optional[A, Conditional[E, B], C, D]) = fallibleThen(inner)

  /** `andThen` a [[ConditionalPrism]]: the fallible composite, no `.conditional`. */
  @targetName("andThenConditional")
  def andThen[E, C, D](inner: MendTearPrism[A, Conditional[E, B], C, D]) =
    fallibleThen(Optional.ofPrism(inner))

  /** `andThen` a fallible optic of any `Affine`-carrier class (a module prism): the fallible
    * composite, no `.conditional`.
    */
  def andThen[E, C, D](inner: Optic[A, Conditional[E, B], C, D, Affine]) =
    fallibleThen(new Optional.OfAffine(inner))

  /** Fused `andThen(Modify)`: the composite writer is this optic's own `modify` around the inner
    * writer — a [[Modify]], with no `ModifyF` carrier round-trip (the generic writable ∘ `Modify`
    * extension writes through the carrier on every call).
    */
  def andThen[C0, D](inner: Modify[A, B, C0, D]): Modify[S, T, C0, D] =
    new Modify(g => modify(inner.modifyFn(g)))
