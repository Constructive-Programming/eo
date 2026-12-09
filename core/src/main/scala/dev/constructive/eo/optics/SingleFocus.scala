package dev.constructive.eo
package optics

import scala.annotation.targetName

import compose.Composer
import data.{Affine, Conditional, MultiFocus, PSVec}

/** The shared row of the concrete single-focus optics — lens, iso, prism, optional: their write row
  * ([[Writes]]) at the carrier's effect gate `C`, plus the compositions that need a single focus
  * (with a [[Traversal]], with a [[Modify]]).
  */
trait SingleFocus[S, T, A, B, F[_, _], -C[_[_]]]
    extends Optic[S, T, A, B, F],
      Writes[S, T, A, B, C]:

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
      inner: Optional[A, Conditional[E, B], C, D]
  ): Optional[S, Conditional[E, T], C, D]

  /** `andThen` a [[ConditionalOptional]]: the fallible composite, no `.conditional`. */
  @targetName("andThenConditional")
  def andThen[C, D, E](inner: Optional[A, Conditional[E, B], C, D]) = fallibleThen(inner)

  /** `andThen` a [[ConditionalPrism]]: the fallible composite, no `.conditional`. */
  @targetName("andThenConditional")
  def andThen[C, D, E](inner: MendTearPrism[A, Conditional[E, B], C, D]) =
    fallibleThen(Optional.ofPrism(inner))

  /** `andThen` a fallible optic of any `Affine`-carrier class (a module prism): the fallible
    * composite, no `.conditional`.
    */
  def andThen[C, D, E](inner: Optic[A, Conditional[E, B], C, D, Affine]) =
    fallibleThen(new Optional.OfAffine(inner))

  /** Fused `andThen(Modify)`: the composite writer is this optic's own `modify` around the inner
    * writer — a [[Modify]], with no `ModifyF` carrier round-trip (the generic writable ∘ `Modify`
    * extension writes through the carrier on every call).
    */
  def andThen[C0, D](inner: Modify[A, B, C0, D]): Modify[S, T, C0, D] =
    new Modify(g => modify(inner.modifyFn(g)))
