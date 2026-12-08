package dev.constructive.eo
package data

import cats.{Applicative, Monoid}

import forgetful.*
import compose.*
import optics.Optic

/** Extract the first element type of a `Tuple2`. Stays as an unreduced match type when `T` is not a
  * `Tuple2` — this is load bearing for [[Affine.assoc]] accepting unbounded existentials.
  */
type Fst[T] = T match
  case (f, s) => f

/** Extract the second element type of a `Tuple2`. See [[Fst]]. */
type Snd[T] = T match
  case (f, s) => s

/** Carrier for the `Optional` family — sealed hierarchy: [[Affine.Miss]] (no focus; carries
  * `Fst[A]`) and [[Affine.Hit]] (focus present; carries `Snd[A]` + `B`). Miss / Hit store fields
  * directly (no Either / Tuple2 wrapper); match `Miss(...)` / `Hit(...)` or use [[fold]] for
  * zero-alloc access.
  *
  * At every constructor site `A` is a concrete `Tuple2` (so `Fst[A]` / `Snd[A]` reduce); when
  * carried through an `Optic[…, Affine]` existential, `A` is abstract and the match types stay
  * inert.
  *
  * @tparam A
  *   existential leftover tuple
  * @tparam B
  *   focus type
  */
sealed trait Affine[A, +B]:
  import Affine.*

  /** Monomorphic fold — pattern-match on Miss/Hit and run the matching branch.
    *
    * @tparam C
    *   output type
    */
  def fold[C](onMiss: Fst[A] => C, onHit: (Snd[A], B) => C): C = this match
    case m: Miss[A]   => onMiss(m.fst)
    case h: Hit[A, B] => onHit(h.snd, h.b)

  /** Fold both branches into a new `Affine[A, C]`. Dispatches via direct pattern match (no
    * intermediate Either).
    *
    * @tparam C
    *   focus type of the output
    */
  def aFold[C](
      f: Fst[A] => Affine[A, C],
      g: ((Snd[A], B)) => Affine[A, C],
  ): Affine[A, C] = this match
    case m: Miss[A]   => f(m.fst)
    case h: Hit[A, B] => g((h.snd, h.b))

  /** Effectful traversal — runs `f` on the hit branch, passes the miss branch through via
    * `Applicative.pure`.
    *
    * @tparam C
    *   focus produced by `f`
    * @tparam G
    *   effect constructor
    */
  def aTraverse[C, G[_]: Applicative](f: B => G[C]): G[Affine[A, C]] = this match
    case m: Miss[A] =>
      Applicative[G].pure[Affine[A, C]](m)
    case h: Hit[A, B] =>
      Applicative[G].map(f(h.b))(c => new Hit[A, C](h.snd, c))

/** Constructors and typeclass instances for [[Affine]]. */
object Affine:

  /** Miss-branch variant — no focus, stores `fst: Fst[A]` directly. There is no `B` parameter at
    * all: a miss carries no focus, so it extends `Affine[A, Nothing]` and covariance retypes it
    * across any focus change as a plain upcast — the old `widenB` cast helper is subsumed by the
    * type system.
    */
  final class Miss[A](val fst: Fst[A]) extends Affine[A, Nothing] with BiAffine[A, Nothing]:
    override def toString(): String = s"Miss($fst)"

    override def equals(that: Any): Boolean = that match
      case other: Miss[?] => fst == other.fst
      case _              => false

    override def hashCode(): Int = fst.hashCode

  /** Hit-branch variant: focus present. Stores `snd` and `b` as direct fields. */
  final class Hit[A, +B](val snd: Snd[A], val b: B) extends Affine[A, B] with BiAffine[A, B]:
    override def toString(): String = s"Hit($snd, $b)"

    override def equals(that: Any): Boolean = that match
      case other: Hit[?, ?] => snd == other.snd && b == other.b
      case _                => false

    override def hashCode(): Int = snd.hashCode * 31 + (if b == null then 0 else b.hashCode)

  /** `ForgetfulFunctor[Affine]` — maps the focus `B`, passing the miss branch through. One
    * allocation per hit-branch map; pure pass-through on miss.
    *
    * @group Instances
    */
  given map: ForgetfulFunctor[Affine] with

    def map[X, A, B](fa: Affine[X, A], f: A => B): Affine[X, B] = fa match
      case m: Miss[X]   => m
      case h: Hit[X, A] => new Hit[X, B](h.snd, f(h.b))

  /** `ForgetfulFold[Affine]` — miss empty, hit runs `f` on the focus. Unlocks `.foldMap` / `.all`.
    * Carrier-owned (like [[map]] / [[traverse]]), so it resolves through Affine's companion with no
    * import.
    *
    * @group Instances
    */
  given fold: ForgetfulFold[Affine] with

    def foldMap[X, A, M: Monoid](f: A => M, fa: Affine[X, A]): M = fa match
      case _: Miss[X]   => Monoid[M].empty
      case h: Hit[X, A] => f(h.b)

  /** `ForgetfulTraverse[Affine, Applicative]` — lifts a focus-level `A => G[B]` into an
    * `Affine[X, A] => G[Affine[X, B]]`. Unlocks `.modifyF` on Affine-carrier optics.
    *
    * @group Instances
    */
  given traverse: ForgetfulTraverse[Affine, Applicative] with

    def traverse[X, A, B, G[_]: Applicative](fa: Affine[X, A], f: A => G[B]): G[Affine[X, B]] =
      fa.aTraverse(f)

  /** Composition functor for `Affine` carriers. `Xo` / `Xi` are deliberately unbounded — Affine's
    * `Fst[X]` / `Snd[X]` match types stay inert when `X` is not a `Tuple`, which is sound for every
    * shipped concrete optic (every concrete X is a Tuple2). A `ValidCarrier[F, X]` threading is a
    * possible future cleanup.
    *
    * @group Instances
    */
  given assoc[Xo, Xi]: AssociativeFunctor[Affine, Xo, Xi] with
    // Miss discrimination: an untagged `Fst[Xo] | FstXi` union is NOT runtime-separable
    // (Fst[Xo] is abstract and may itself be a Tuple2), so the outer Miss object doubles
    // as the tag — it is already allocated, its B is phantom, and it can never be a Tuple2.
    type FstXi = (Snd[Xo], Fst[Xi])
    type SndXi = (Snd[Xo], Snd[Xi])
    type Z = (Miss[Xo] | FstXi, SndXi)

    def composeTo[S, T, A, B, C, D](
        s: S,
        outer: Optic[S, T, A, B, Affine] { type X = Xo },
        inner: Optic[A, B, C, D, Affine] { type X = Xi },
    ): Affine[Z, C] = outer.to(s) match
      case om: Miss[Xo] =>
        new Miss[Z](om)
      case oh: Hit[Xo, A] =>
        inner.to(oh.b) match
          case im: Miss[Xi] =>
            new Miss[Z]((oh.snd, im.fst))
          case ih: Hit[Xi, C] =>
            new Hit[Z, C]((oh.snd, ih.snd), ih.b)

    def composeFrom[S, T, A, B, C, D](
        xd: Affine[Z, D],
        inner: Optic[A, B, C, D, Affine] { type X = Xi },
        outer: Optic[S, T, A, B, Affine] { type X = Xo },
    ): T = xd match
      case m: Miss[Z] =>
        m.fst match
          case om: Miss[Xo @unchecked] =>
            outer.from(om)
          case fstXi: FstXi @unchecked =>
            val b: B = inner.from(new Miss[Xi](fstXi._2))
            outer.from(new Hit[Xo, B](fstXi._1, b))
      case h: Hit[Z, D] =>
        val pair = h.snd
        val xoSnd = pair._1
        val xiSnd = pair._2
        val b: B = inner.from(new Hit[Xi, D](xiSnd, h.b))
        outer.from(new Hit[Xo, B](xoSnd, b))

  /** Lens → Affine. Always-Hit at read; lets `lens.andThen(optional)` type-check via the
    * cross-carrier `Morph[Tuple2, Affine]` that picks up this composer.
    *
    * @group Instances
    */
  given tuple2affine: Composer[Tuple2, Affine] with
    import optics.Optic

    def to[S, T, A, B](o: Optic[S, T, A, B, Tuple2]): Optic[S, T, A, B, Affine] =
      new Optic[S, T, A, B, Affine]:
        type X = (T, o.X)
        def to(s: S): Affine[X, A] =
          val (xo, a) = o.to(s)
          new Hit[X, A](xo, a)

        def from(a: Affine[X, B]): T =
          a match
            case m: Miss[X]   => m.fst
            case h: Hit[X, B] => o.from((h.snd, h.b))

  // Iso → Affine is handled by the low-priority `chainViaTuple2` fallback in
  // `LowPriorityComposerInstances`. No direct `Composer[Direct, Affine]` is shipped.

  /** Prism → Affine — reuses the `Either` decomposition for Affine's miss / hit branches.
    *
    * @group Instances
    */
  given either2affine: Composer[Either, Affine] with
    import optics.Optic

    def to[S, T, A, B](o: Optic[S, T, A, B, Either]): Optic[S, T, A, B, Affine] =
      new Optic[S, T, A, B, Affine]:
        type X = (o.X, S)
        def to(s: S): Affine[X, A] =
          o.to(s) match
            case Right(a) => new Hit[X, A](s, a)
            case Left(x)  => new Miss[X](x)
        def from(xb: Affine[X, B]): T =
          xb match
            case m: Miss[X]   => o.from(Left(m.fst))
            case h: Hit[X, B] => o.from(Right(h.b))

/** Carrier for fallible single-focus optics ([[optics.BiOptional]]): three read states.
  *
  *   - [[Affine.Miss]]`(fst)` — no focus; `fst` is the pass-through value (the source, or a
  *     rejection, per the optic's [[MissMode]]).
  *   - [[BiAffine.Unreadable]]`(snd, fst)` — the focus is there but does not read; `snd` keeps the
  *     rebuild context, `fst` is the read failure (a `Rejection` for every lawful optic).
  *   - [[Affine.Hit]]`(snd, b)` — the focus read.
  *
  * The miss and hit cases are [[Affine]]'s own: `Affine.Miss` and `Affine.Hit` are cases of both
  * sealed hierarchies, `Unreadable` of this one only. The carriers themselves are unrelated
  * (`Affine` is not a `BiAffine`), so an `Affine` optic reaches this carrier only through
  * [[BiAffine.affine2bi]], which re-uses its miss and hit values as they are.
  *
  * A `modify` refuses an unreadable focus with its read failure in either mode (the function has
  * nothing to run on); a whole-focus write overwrites it through `snd` ([[placed]]).
  *
  * [[Affine]] is the weaker carrier: an `Affine` optic is raised into a `BiAffine` one by
  * [[BiAffine.affine2bi]]. There is no way back down.
  *
  * @tparam A
  *   existential leftover tuple
  * @tparam B
  *   focus type
  */
sealed trait BiAffine[A, +B]:
  import Affine.{Hit, Miss}
  import BiAffine.Unreadable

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
  import Affine.{Hit, Miss}

  /** The focus is addressed but does not read: `snd` is the rebuild context (as a hit keeps it),
    * `fst` the read failure, returned by every write that needs the old focus.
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
  given accessor: _root_.dev.constructive.eo.accessor.PartialAccessor[BiAffine] with

    def getOption[X, A](fa: BiAffine[X, A]): Option[A] = fa.foldHit(_ => None, (_, a) => Some(a))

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

  /** Optional → fallible: a new optic over the same leftover `X = o.X`, sharing `o`'s values. `to`
    * hands `o`'s miss or hit on as it is (they are `BiAffine` cases too), and `from` hands a miss
    * or a hit back to `o` as it is, so neither direction allocates.
    *
    * `from` is never given an `Unreadable`: this optic's `to` never produces one, and every caller
    * of an optic's `from` ([[assoc]], the multi-focus composers, the seam) hands it only values
    * derived from its own `to` (its own miss, its own unreadable, or a hit rebuilt from its own
    * `snd`). The branch is an unreachable-invariant guard.
    *
    * @group Instances
    */
  given affine2bi: Composer[Affine, BiAffine] with

    def to[S, T, A, B](o: Optic[S, T, A, B, Affine]): Optic[S, T, A, B, BiAffine] =
      new Optic[S, T, A, B, BiAffine]:
        type X = o.X
        def to(s: S): BiAffine[X, A] = o.to(s) match
          case m: Miss[X]   => m
          case h: Hit[X, A] => h
        def from(xb: BiAffine[X, B]): T = xb match
          case m: Miss[X]       => o.from(m)
          case h: Hit[X, B]     => o.from(h)
          case _: Unreadable[X] =>
            throw new IllegalStateException(
              "affine2bi: a raised Affine optic never reads Unreadable, so its from is never given one"
            )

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
