package dev.constructive.eo
package data

import cats.{Applicative, Monoid}

import accessor.PartialAccessor
import forgetful.*
import compose.*
import optics.Optic

/** Carrier for fallible single-focus optics ([[optics.BiOptional]]): three read states.
  *
  *   - [[BiAffine.Miss]]`(fst)` — no focus; `fst` is the pass-through value (the source, or a
  *     rejection, per the optic's [[MissMode]]).
  *   - [[BiAffine.Unreadable]]`(snd, fst)` — the focus is there but does not read; `snd` keeps the
  *     rebuild context, `fst` is the read failure (a `Rejection` for every lawful optic).
  *   - [[BiAffine.Hit]]`(snd, b)` — the focus read.
  *
  * A `modify` refuses an unreadable focus with its read failure in either mode (the function has
  * nothing to run on); a whole-focus write overwrites it through `snd` ([[placed]]).
  *
  * [[Affine]] is the weaker carrier: an `Affine` optic is raised into a `BiAffine` one by
  * [[BiAffine.affine2bi]], which builds a new optic. There is no way back down.
  *
  * @tparam A
  *   existential leftover tuple
  * @tparam B
  *   focus type
  */
sealed trait BiAffine[A, +B]:
  import BiAffine.*

  /** One branch per case, handed the case itself. `inline`, so each call site expands to the match
    * (and a lambda argument is beta-reduced into its branch).
    */
  inline def cases[C](
      inline onMiss: Miss[A] => C,
      inline onUnreadable: Unreadable[A] => C,
      inline onHit: Hit[A, B] => C,
  ): C =
    this match
      case h: Hit[A, B]     => onHit(h)
      case m: Miss[A]       => onMiss(m)
      case u: Unreadable[A] => onUnreadable(u)

  /** A hit runs `onHit`; a miss and an unreadable focus give their pass-through value to `onPass`.
    */
  inline def foldHit[C](inline onPass: Fst[A] => C, inline onHit: (Snd[A], B) => C): C =
    cases(m => onPass(m.fst), u => onPass(u.fst), h => onHit(h.snd, h.b))

  /** A hit and an unreadable focus give their rebuild context to `onAddress` (the focus is there to
    * write over); a miss gives its pass-through value to `onMiss`.
    */
  inline def foldAddress[C](inline onMiss: Fst[A] => C, inline onAddress: Snd[A] => C): C =
    cases(m => onMiss(m.fst), u => onAddress(u.snd), h => onAddress(h.snd))

  /** The whole-focus write at the seam: a hit or an unreadable focus becomes a hit carrying `c` (no
    * old focus is read), a miss passes through.
    */
  def placed[C](c: C): BiAffine[A, C] =
    foldAddress[BiAffine[A, C]](new Miss[A](_), new Hit[A, C](_, c))

/** Cases and instances for [[BiAffine]]. */
object BiAffine:

  /** No focus: `fst` is the pass-through value. */
  final case class Miss[A](fst: Fst[A]) extends BiAffine[A, Nothing]

  /** The focus `b` read; `snd` is the rebuild context. */
  final case class Hit[A, +B](snd: Snd[A], b: B) extends BiAffine[A, B]

  /** The focus is addressed but does not read: `snd` is the rebuild context (as a [[Hit]] keeps
    * it), `fst` the read failure, returned by every write that needs the old focus.
    */
  final case class Unreadable[A](snd: Snd[A], fst: Fst[A]) extends BiAffine[A, Nothing]

  /** `ForgetfulFunctor[BiAffine]` — maps a hit's focus; a miss and an unreadable focus pass through
    * (so a seam `modify` on an unreadable focus returns its read failure).
    *
    * @group Instances
    */
  given map: ForgetfulFunctor[BiAffine] with

    def map[X, A, B](fa: BiAffine[X, A], f: A => B): BiAffine[X, B] =
      fa.cases(identity, identity, h => new Hit[X, B](h.snd, f(h.b)))

  /** `ForgetfulFold[BiAffine]` — a hit folds its focus; a miss and an unreadable focus are empty.
    *
    * @group Instances
    */
  given fold: ForgetfulFold[BiAffine] with

    def foldMap[X, A, M: Monoid](f: A => M, fa: BiAffine[X, A]): M =
      fa.foldHit(_ => Monoid[M].empty, (_, a) => f(a))

  /** `ForgetfulTraverse[BiAffine, Applicative]` — runs `f` on a hit; a miss and an unreadable focus
    * are `pure` (so `modifyF` on an unreadable focus also refuses with the read failure).
    *
    * @group Instances
    */
  given traverse: ForgetfulTraverse[BiAffine, Applicative] with

    def traverse[X, A, B, G[_]: Applicative](fa: BiAffine[X, A], f: A => G[B]): G[BiAffine[X, B]] =
      fa.cases(
        Applicative[G].pure(_),
        Applicative[G].pure(_),
        h => Applicative[G].map(f(h.b))(new Hit[X, B](h.snd, _)),
      )

  /** `PartialAccessor[BiAffine]` — `Some` on a hit, `None` on a miss or an unreadable focus.
    *
    * @group Instances
    */
  given accessor: PartialAccessor[BiAffine] with

    def getOption[X, A](fa: BiAffine[X, A]): Option[A] = fa.foldHit(_ => None, (_, a) => Some(a))

  /** A fallible optic seen as an `Affine` one, for the multi-focus lifts only (not a `Composer`: it
    * loses the unreadable state). An unreadable focus reads as a miss passing its read failure
    * through, so it contributes no focus and every write returns that failure. One carrier value
    * per read and per write, re-wrapped case for case.
    */
  private[eo] def unreadableAsMiss[S, T, A, B](o: Optic[S, T, A, B, BiAffine]) =
    new Optic[S, T, A, B, Affine]:
      type X = o.X
      def to(s: S): Affine[X, A] =
        o.to(s).foldHit(new Affine.Miss[X](_), new Affine.Hit[X, A](_, _))
      def from(xb: Affine[X, B]): T = o.from(xb.fold(new Miss[X](_), new Hit[X, B](_, _)))

  /** Composition functor. Miss tagging as in [[Affine.assoc]], extended to unreadable foci:
    *
    *   - outer miss → miss (the outer `Miss` is the tag);
    *   - outer unreadable → unreadable, tagged by the outer `Unreadable` in both slots: its
    *     `modify` and its whole-focus write both return the outer read failure (there is no inner
    *     source to write into);
    *   - outer hit, inner miss → miss, the inner leftover written back through the outer seam;
    *   - outer hit, inner unreadable → unreadable whose whole-focus write goes through both seams;
    *   - outer hit, inner hit → hit.
    *
    * @group Instances
    */
  given assoc[Xo, Xi]: AssociativeFunctor[BiAffine, Xo, Xi] with
    type Z = (Miss[Xo] | Unreadable[Xo] | FstXi, Unreadable[Xo] | SndXi)
    type SndXi = (Snd[Xo], Snd[Xi])
    type FstXi = (Snd[Xo], Fst[Xi])
    private type Outer[S, T, A, B] = Optic[S, T, A, B, BiAffine] { type X = Xo }
    private type Inner[A, B, C, D] = Optic[A, B, C, D, BiAffine] { type X = Xi }

    def composeTo[S, T, A, B, C, D](
        s: S,
        outer: Outer[S, T, A, B],
        inner: Inner[A, B, C, D]
    ): BiAffine[Z, C] = outer
      .to(s)
      .cases(
        new Miss[Z](_),
        ou => new Unreadable[Z](ou, ou),
        oh =>
          inner
            .to(oh.b)
            .cases(
              im => new Miss[Z]((oh.snd, im.fst)),
              iu => new Unreadable[Z]((oh.snd, iu.snd), (oh.snd, iu.fst)),
              ih => new Hit[Z, C]((oh.snd, ih.snd), ih.b),
            ),
      )

    def composeFrom[S, T, A, B, C, D](
        xd: BiAffine[Z, D],
        inner: Inner[A, B, C, D],
        outer: Outer[S, T, A, B],
    ): T =
      // A pair tag is the inner's leftover beside the outer's context; an outer case is handed
      // back to the outer as is (its write is the outer's own pass-through).
      def passThrough(fst: Miss[Xo] | Unreadable[Xo] | FstXi): T = fst match
        case fstXi: FstXi @unchecked =>
          outer.from(new Hit[Xo, B](fstXi._1, inner.from(new Miss[Xi](fstXi._2))))
        case om: Miss[Xo @unchecked]       => outer.from(om)
        case ou: Unreadable[Xo @unchecked] => outer.from(ou)
      xd.cases(
        m => passThrough(m.fst),
        u => passThrough(u.fst),
        h =>
          h.snd match
            case pair: SndXi @unchecked =>
              outer.from(new Hit[Xo, B](pair._1, inner.from(new Hit[Xi, D](pair._2, h.b))))
            case ou: Unreadable[Xo @unchecked] => outer.from(ou),
      )

  /** Optional → fallible: a new optic over the same leftover `X = o.X`. `to` maps a miss to a miss
    * and a hit to a hit (never unreadable); `from` maps them back, and an unreadable focus to the
    * source optic's miss carrying its pass-through value, so it is total. One carrier value per
    * read and per write.
    *
    * @group Instances
    */
  given affine2bi: Composer[Affine, BiAffine] with

    def to[S, T, A, B](o: Optic[S, T, A, B, Affine]): Optic[S, T, A, B, BiAffine] =
      new Optic[S, T, A, B, BiAffine]:
        type X = o.X
        def to(s: S): BiAffine[X, A] = o.to(s).fold(new Miss[X](_), new Hit[X, A](_, _))
        def from(xb: BiAffine[X, B]): T =
          o.from(xb.foldHit(new Affine.Miss[X](_), new Affine.Hit[X, B](_, _)))

  /** Lens → fallible: through [[Affine.tuple2affine]] and [[affine2bi]] (never unreadable).
    *
    * @group Instances
    */
  given tuple2bi: Composer[Tuple2, BiAffine] with

    def to[S, T, A, B](o: Optic[S, T, A, B, Tuple2]): Optic[S, T, A, B, BiAffine] =
      affine2bi.to(Affine.tuple2affine.to(o))

  /** Prism → fallible: through [[Affine.either2affine]] and [[affine2bi]] (never unreadable).
    *
    * @group Instances
    */
  given either2bi: Composer[Either, BiAffine] with

    def to[S, T, A, B](o: Optic[S, T, A, B, Either]): Optic[S, T, A, B, BiAffine] =
      affine2bi.to(Affine.either2affine.to(o))
