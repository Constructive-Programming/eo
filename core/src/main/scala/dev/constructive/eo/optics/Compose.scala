package dev.constructive.eo
package optics

import scala.annotation.publicInBinary
import scala.compiletime.{erasedValue, error, summonInline}

import compose.Morph
import data.Conditional
import Bodies.*
import Operand.{writingBack, Building, ReadingIn}

/** The composition table behind [[Optic.andThen]]: picks the result's class from the operands'
  * static types, then writes that class out at the call site.
  *
  * [[at]] looks at where the pair meets ([[Seam]]) and hands it to the table for that: [[builds]],
  * [[reads]] or [[writes]]. A row names two classes and calls the body for them, in [[Bodies]].
  */
@publicInBinary
private[optics] object Compose:

  /** Where two optics meet. The outer's focus `A` is the source `IS` the inner reads, and what the
    * inner builds, `IT`, is the `B` the outer writes back; `Kind` says which of the two hold. A
    * given search decides, not a row: in generic code an inline match may take two abstract types
    * for equal.
    */
  sealed trait Seam[A, B, IS, IT]:
    type Kind

  sealed trait LowPrioritySeam:
    given reads: [A, B, IT] => Seam.Of[A, B, A, IT, Seam.Reads] = new Seam.Of
    given builds: [A, B, IS] => Seam.Of[A, B, IS, B, Seam.Builds] = new Seam.Of

  sealed trait MidPrioritySeam extends LowPrioritySeam:
    given oneWay: [A, B] => Seam.Of[A, B, A, Unit, Seam.OneWay] = new Seam.Of

    given refusable: [E, A, B] => Seam.Of[A, B, A, Conditional[E, B], Seam.Refusable[E]] =
      new Seam.Of

  object Seam extends MidPrioritySeam:
    sealed trait Reads
    sealed trait Builds
    sealed trait Both extends Reads, Builds

    /** The inner never writes. */
    sealed trait OneWay extends Reads

    /** The inner builds a `B`, or a rejection. */
    sealed trait Refusable[E] extends Reads

    final class Of[A, B, IS, IT, K] extends Seam[A, B, IS, IT]:
      type Kind = K

    given both: [A, B] => Of[A, B, A, B, Both] = new Of

  // The classes a row names. Their arguments do not matter there: the seam says the types meet.
  private type AnyOptic = Optic[?, ?, ?, ?, ?]
  private type AnIso = BijectionIso[?, ?, ?, ?]
  private type ATear = MendTearPrism[?, ?, ?, ?]
  private type ATraversal = Traversal[?, ?, ?, ?]
  private type AModify = Modify[?, ?, ?, ?]
  private type AGetter = Getter[?, ?]
  private type APick = PickFold[?, ?]
  private type AFold = ForgetFold[?, ?, ?]
  private type AnUnfold = Unfold[?, ?, ?]
  private type ReadOnly = AGetter | APick | AFold
  private type BuildOnly = Review[?, ?] | AnUnfold

  /** One focus at most, read by the optic's own `get` / `getOption`. */
  private type AtMostOne = CanGet[?, ?] | CanGetOption[?, ?]

  // Capabilities of the concrete single-focus classes only: a module's optic may have the same ones.
  private type OneFocus = SingleFocus[?, ?, ?, ?, ?, ?]
  private type Total = OneFocus & CanGet[?, ?]
  private type Built = OneFocus & CanReverseGet[?, ?]
  private type Known = Total | Built | Optional[?, ?, ?, ?]

  transparent inline def apply[S, T, A, B, F[_, _], IS, IT, C, D, G[_, _]](
      outer: Optic[S, T, A, B, F],
      inner: Optic[IS, IT, C, D, G],
  ): AnyOptic = at(outer, inner)(summonInline[Seam[A, B, IS, IT]])

  // ---- The tables ----------------------------------------------------------------------------
  //
  // Rows look at types only and bodies bind the operands. In a chain scalac 3.9 lifts what a row
  // binds out of the inlined code, then crashes if it names a `private` member of another class:
  // optics kept in a companion, say (ClientCompositionSpec). A body's result type stops the lifting.

  private transparent inline def at[S, T, A, B, F[_, _], IS, IT, C, D, G[_, _]](
      outer: Optic[S, T, A, B, F],
      inner: Optic[IS, IT, C, D, G],
  )(seam: Seam[A, B, IS, IT]): AnyOptic =
    inline erasedValue[(seam.Kind, outer.type, inner.type)] match
      case _: (Seam.Builds, BuildOnly, ?)                             => builds(outer, inner)
      case _: ((Seam.Reads, ReadOnly, ?) | (Seam.Reads, ?, ReadOnly)) => reads(outer, inner)
      case _: (Seam.Both, ?, ?)                                       => writes(outer, inner)
      case _: (Seam.Builds, ?, BuildOnly)                             => builds(outer, inner)
      case _: (Seam.Refusable[e], OneFocus, ?)   => fallible[S, T, A, B, C, D, e](outer, inner)
      case _: (Seam.Refusable[e], ATraversal, ?) =>
        fallibleTraversal[S, T, A, B, C, D, G, e](outer, inner)
      // a prism that writes back its own source, where only evidence says that `B` is `A`
      case _: (Seam.Reads, Known, PickMendPrism[?, ?, ?]) =>
        writes(writingBack(outer)(summonInline[A =:= B]), inner)
      case _: (Seam.OneWay, ?, ?) => readsByCarrier(outer, inner)
      case _                      =>
        error("These optics do not compose: they read or build different types.")

  private transparent inline def classes(outer: AnyOptic, inner: AnyOptic): Any =
    erasedValue[(outer.type, inner.type)]

  /** One side only builds. */
  private transparent inline def builds[T, B, F[_, _], D](
      outer: Optic[?, T, ?, B, F],
      inner: Building[?, D],
  ): AnyOptic =
    inline classes(outer, inner) match
      case _: (AnUnfold, Unfold[?, ?, f] & Optic[?, ?, ?, ?, F]) => layers[T, B, D, f](outer, inner)
      case _: (?, Unfold[?, ?, g])                               => whole[T, B, D, g](outer, inner)
      case _: (Unfold[?, ?, f], ?)                               => parts[T, B, D, f](outer, inner)
      case _                                                     => review(outer, inner)

  /** One side only reads. */
  private transparent inline def reads[S, A, F[_, _], C, G[_, _]](
      outer: ReadingIn[S, A, F],
      inner: ReadingIn[?, C, G],
  ): AnyOptic =
    inline classes(outer, inner) match
      case _: (ForgetFold[?, f, ?] & Optic[?, ?, ?, ?, G], AFold) =>
        folds[S, A, F, C, G, f](outer, inner)
      case _: ((AGetter, CanGet[?, ?]) | (CanGet[?, ?], AGetter))           => getter(outer, inner)
      case _: ((AGetter | APick, AtMostOne) | (AtMostOne, AGetter | APick)) => affine(outer, inner)
      case _: (ATraversal, AGetter | APick)                                 => list(outer, inner)
      case _ => readsByCarrier(outer, inner)

  /** Both sides write. */
  private transparent inline def writes[S, T, A, B, F[_, _], C, D, G[_, _]](
      outer: Optic[S, T, A, B, F],
      inner: Optic[?, ?, C, D, G],
  ): AnyOptic =
    inline classes(outer, inner) match
      // one focus
      case _: (AnIso, AnIso) => iso(outer, inner)
      case _: (SplitCombineLens[?, ?, ?, ?, xo], SplitCombineLens[?, ?, ?, ?, xi]) =>
        split[S, T, A, B, C, D, xo, xi](outer, inner)
      case _: (Total, Total)                    => lens(outer, inner)
      case _: ((ATear, Built) | (Built, ATear)) => tear(outer, inner)
      case _: (Built, Built)                    => pick(outer, inner)
      case _: (Known, Known)                    => optional(outer, inner)

      // many foci
      case _: ((ATraversal | OneFocus, ATraversal) | (ATraversal, CanFold[?, ?])) =>
        traversal(outer, inner)

      // write-only
      case _: ((AModify, CanModifyP[?, ?, ?, ?]) | (?, AModify)) => modify(outer, inner)

      // classes not known here: through the carriers
      case _: (?, Optic[?, ?, ?, ?, F]) => associated(outer, inner)
      case _: (?, BuildOnly)            => builds(outer, inner)
      case _                            => morphed(outer, inner)(summonInline[Morph[F, G]])
