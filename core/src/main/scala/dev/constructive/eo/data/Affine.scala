package dev.constructive.eo
package data

import cats.{Applicative, Monoid}

import accessor.PartialAccessor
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

/** Carrier for fallible single-focus optics ([[optics.BiOptional]]): [[Affine]]'s two cases plus
  * [[BiAffine.Unreadable]], a focus whose address exists (so the seam can rebuild there) but whose
  * value does not read (a decode failure). Three states, then:
  *
  *   - [[Affine.Miss]]`(fst)` — no focus; `fst` is the pass-through value (the source, or a
  *     rejection, per the optic's [[MissMode]]).
  *   - [[BiAffine.Unreadable]]`(snd, fst)` — the focus is there but does not read; `snd` keeps the
  *     rebuild context, `fst` is the read failure (a `Rejection` for every lawful optic).
  *   - [[Affine.Hit]]`(snd, b)` — the focus read.
  *
  * `Affine` is a subtype, so every `Affine` value already is a `BiAffine` one and
  * `Composer[Affine, BiAffine]` is free. A `modify` refuses an unreadable focus with its read
  * failure in either mode (the function has nothing to run on); a whole-focus write overwrites it
  * through `snd` ([[placed]]).
  *
  * @tparam A
  *   existential leftover tuple
  * @tparam B
  *   focus type
  */
sealed trait BiAffine[A, +B]:

  /** A hit runs `onHit`; a miss and an unreadable focus give their pass-through value to `onPass`.
    * `inline`, so each call site expands to the match.
    */
  inline def foldHit[C](inline onPass: Fst[A] => C, inline onHit: (Snd[A], B) => C): C =
    this match
      case h: Affine.Hit[A, B]       => onHit(h.snd, h.b)
      case m: Affine.Miss[A]         => onPass(m.fst)
      case u: BiAffine.Unreadable[A] => onPass(u.fst)

  /** A hit and an unreadable focus give their rebuild context to `onAddress` (the focus is there to
    * write over); a miss gives its pass-through value to `onMiss`.
    */
  inline def foldAddress[C](inline onMiss: Fst[A] => C, inline onAddress: Snd[A] => C): C =
    this match
      case h: Affine.Hit[A, B]       => onAddress(h.snd)
      case u: BiAffine.Unreadable[A] => onAddress(u.snd)
      case m: Affine.Miss[A]         => onMiss(m.fst)

  /** The whole-focus write at the seam: a hit or an unreadable focus becomes a hit carrying `c` (no
    * old focus is read), a miss passes through.
    */
  def placed[C](c: C): BiAffine[A, C] =
    foldAddress[BiAffine[A, C]](new Affine.Miss[A](_), new Affine.Hit[A, C](_, c))

/** The [[BiAffine]]-only case and the carrier's instances. */
object BiAffine:

  /** The focus is addressed but does not read: `snd` is the rebuild context (as a [[Affine.Hit]]
    * keeps it), `fst` the read failure, returned by every write that needs the old focus.
    */
  final class Unreadable[A](val snd: Snd[A], val fst: Fst[A]) extends BiAffine[A, Nothing]:
    override def toString(): String = s"Unreadable($snd, $fst)"

    override def equals(that: Any): Boolean = that match
      case other: Unreadable[?] => snd == other.snd && fst == other.fst
      case _                    => false

    override def hashCode(): Int = snd.hashCode * 31 + fst.hashCode

  /** `ForgetfulFunctor[BiAffine]` — [[Affine.map]]; an unreadable focus passes through (so a seam
    * `modify` on it returns its read failure).
    *
    * @group Instances
    */
  given map: ForgetfulFunctor[BiAffine] with

    def map[X, A, B](fa: BiAffine[X, A], f: A => B): BiAffine[X, B] = fa match
      case a: Affine[X, A] @unchecked => Affine.map.map(a, f)
      case u: Unreadable[X]           => u

  /** `ForgetfulFold[BiAffine]` — a hit folds its focus; a miss and an unreadable focus are empty.
    *
    * @group Instances
    */
  given fold: ForgetfulFold[BiAffine] with

    def foldMap[X, A, M: Monoid](f: A => M, fa: BiAffine[X, A]): M =
      fa.foldHit(_ => Monoid[M].empty, (_, a) => f(a))

  /** `ForgetfulTraverse[BiAffine, Applicative]` — [[Affine.traverse]]; an unreadable focus is
    * `pure` (so `modifyF` on it also refuses with the read failure).
    *
    * @group Instances
    */
  given traverse: ForgetfulTraverse[BiAffine, Applicative] with

    def traverse[X, A, B, G[_]: Applicative](fa: BiAffine[X, A], f: A => G[B]): G[BiAffine[X, B]] =
      fa match
        case a: Affine[X, A] @unchecked => Applicative[G].widen(a.aTraverse(f))
        case u: Unreadable[X]           => Applicative[G].pure[BiAffine[X, B]](u)

  /** `PartialAccessor[BiAffine]` — `Some` on a hit, `None` on a miss or an unreadable focus.
    *
    * @group Instances
    */
  given accessor: PartialAccessor[BiAffine] with

    def getOption[X, A](fa: BiAffine[X, A]): Option[A] = fa.foldHit(_ => None, (_, a) => Some(a))

  /** A fallible optic seen as an `Affine` one, an unreadable focus read as a miss passing its read
    * failure through: what a multi-focus lift needs (no focus, the failure written back). One
    * `Miss` per unreadable read; a hit or a miss is re-used as is.
    */
  private[eo] def unreadableAsMiss[S, T, A, B](
      o: Optic[S, T, A, B, BiAffine]
  ): Optic[S, T, A, B, Affine] =
    new Optic[S, T, A, B, Affine]:
      def from(a: Affine[X, B]): T = o.from(a)
      type X = o.X
      def to(s: S): Affine[X, A] = o.to(s) match
        case a: Affine[X, A] @unchecked => a
        case u: Unreadable[X]           => new Affine.Miss[X](u.fst)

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
    type FstXi = (Snd[Xo], Fst[Xi])
    type SndXi = (Snd[Xo], Snd[Xi])
    type Z = (Affine.Miss[Xo] | Unreadable[Xo] | FstXi, Unreadable[Xo] | SndXi)
    private type Outer[S, T, A, B] = Optic[S, T, A, B, BiAffine] { type X = Xo }
    private type Inner[A, B, C, D] = Optic[A, B, C, D, BiAffine] { type X = Xi }

    def composeTo[S, T, A, B, C, D](
        s: S,
        outer: Outer[S, T, A, B],
        inner: Inner[A, B, C, D]
    ): BiAffine[Z, C] = outer.to(s) match
      case om: Affine.Miss[Xo]   => new Affine.Miss[Z](om)
      case ou: Unreadable[Xo]    => new Unreadable[Z](ou, ou)
      case oh: Affine.Hit[Xo, A] =>
        inner.to(oh.b) match
          case im: Affine.Miss[Xi]   => new Affine.Miss[Z]((oh.snd, im.fst))
          case iu: Unreadable[Xi]    => new Unreadable[Z]((oh.snd, iu.snd), (oh.snd, iu.fst))
          case ih: Affine.Hit[Xi, C] => new Affine.Hit[Z, C]((oh.snd, ih.snd), ih.b)

    def composeFrom[S, T, A, B, C, D](
        xd: BiAffine[Z, D],
        inner: Inner[A, B, C, D],
        outer: Outer[S, T, A, B],
    ): T =
      def passThrough(fst: Affine.Miss[Xo] | Unreadable[Xo] | FstXi): T = fst match
        case om: Affine.Miss[Xo @unchecked] => outer.from(om)
        case ou: Unreadable[Xo @unchecked]  => outer.from(ou)
        case fstXi: FstXi @unchecked        =>
          outer.from(new Affine.Hit[Xo, B](fstXi._1, inner.from(new Affine.Miss[Xi](fstXi._2))))
      xd match
        case m: Affine.Miss[Z]   => passThrough(m.fst)
        case u: Unreadable[Z]    => passThrough(u.fst)
        case h: Affine.Hit[Z, D] =>
          h.snd match
            case ou: Unreadable[Xo @unchecked] => outer.from(ou)
            case pair: SndXi @unchecked        =>
              val b: B = inner.from(new Affine.Hit[Xi, D](pair._2, h.b))
              outer.from(new Affine.Hit[Xo, B](pair._1, b))

  /** Optional → fallible: free. An `Affine` value already is a `BiAffine` one, and the result's
    * `from` is only ever handed what its own `to` produced (a miss or a hit), so `o` is re-typed as
    * is.
    *
    * @group Instances
    */
  given affine2bi: Composer[Affine, BiAffine] with

    def to[S, T, A, B](o: Optic[S, T, A, B, Affine]): Optic[S, T, A, B, BiAffine] =
      o.asInstanceOf[Optic[S, T, A, B, BiAffine]]

  /** Lens → fallible, through [[Affine.tuple2affine]] (never unreadable).
    *
    * @group Instances
    */
  given tuple2bi: Composer[Tuple2, BiAffine] with

    def to[S, T, A, B](o: Optic[S, T, A, B, Tuple2]): Optic[S, T, A, B, BiAffine] =
      affine2bi.to(Affine.tuple2affine.to(o))

  /** Prism → fallible, through [[Affine.either2affine]] (never unreadable).
    *
    * @group Instances
    */
  given either2bi: Composer[Either, BiAffine] with

    def to[S, T, A, B](o: Optic[S, T, A, B, Either]): Optic[S, T, A, B, BiAffine] =
      affine2bi.to(Affine.either2affine.to(o))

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
sealed trait Affine[A, +B] extends BiAffine[A, B]:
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
  final class Miss[A](val fst: Fst[A]) extends Affine[A, Nothing]:
    override def toString(): String = s"Miss($fst)"

    override def equals(that: Any): Boolean = that match
      case other: Miss[?] => fst == other.fst
      case _              => false

    override def hashCode(): Int = fst.hashCode

  /** Hit-branch variant: focus present. Stores `snd` and `b` as direct fields. */
  final class Hit[A, +B](val snd: Snd[A], val b: B) extends Affine[A, B]:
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
  given assoc[Xo, Xi]: AssociativeFunctor[Affine, Xo, Xi] =
    // [[BiAffine.assoc]] re-typed: on `Affine` optics it only ever builds and receives misses and
    // hits — the same values, tagged the same way — so the instance is shared as is.
    BiAffine.assoc[Xo, Xi].asInstanceOf[AssociativeFunctor[Affine, Xo, Xi]]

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
