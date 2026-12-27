package dev.constructive.eo
package optics

import scala.annotation.{publicInBinary, tailrec}
import scala.compiletime.{summonFrom, summonInline}

import cats.{Applicative, FlatMap, Functor}

import compose.{AssociativeFunctor, Morph, ReadCompose}
import data.{Affine, Conditional}
import Operand.*

/** What the rows of [[Compose]] write: one body per result, in the order of its tables. Each call
  * site gets a class or a lambda of its own, holding the two operands only.
  */
@publicInBinary
private[optics] object Bodies:

  private type AnyOptic = Optic[?, ?, ?, ?, ?]

  // ---- Build-only ----------------------------------------------------------------------------

  inline def review[T, B, D](outer: Building[T, B], inner: Building[?, D]): Review[T, D] =
    building(outer, inner)((o, i) => Review(d => o.buildFrom(i.buildFrom(d))))

  inline def whole[T, B, D, G[_]](outer: Building[T, B], inner: Building[?, D]): Unfold[T, D, G] =
    building(outer, inner)((o, i) => Unfold(gd => o.buildFrom(i.embedding[G](gd))))

  inline def parts[T, B, D, F[_]](outer: Building[T, B], inner: Building[?, D]): Unfold[T, D, F] =
    val F = summonInline[Functor[F]]
    building(outer, inner)((o, i) => Unfold(fd => o.embedding[F](F.map(fd)(d => i.buildFrom(d)))))

  inline def layers[T, B, D, F[_]](outer: Building[T, B], inner: Building[?, D]): Unfold[T, D, F] =
    val F = summonInline[Applicative[F]]
    building(outer, inner)((o, i) => Unfold(fuse(o.embedding[F], fuse(F.pure[B], i.embedding[F]))))

  // ---- Read-only -----------------------------------------------------------------------------

  inline def getter[S, A, C](outer: Reading[S, A], inner: Reading[?, C]): Getter[S, C] =
    reading(outer, inner)((o, i) => Getter(s => i.getFrom(o.getFrom(s))))

  inline def affine[S, A, C](outer: Reading[S, A], inner: Reading[?, C]): PickFold[S, C] =
    reading(outer, inner)((o, i) => new PickFold(s => peekBoth(o, i)(s)))

  /** The inner's focus at the outer's. */
  private inline def peekBoth[S, A, C](o: Reading[S, A], i: Reading[A, C])(s: S): Option[C] =
    o.peekAt(s) match
      case Some(a) => i.peekAt(a)
      case None    => None

  inline def list[S, A, C](outer: Reading[S, A], inner: Reading[?, C]): ForgetFold[S, List, C] =
    reading(outer, inner): (o, i) =>
      new ForgetFold[S, List, C]((s: S) =>
        val foci = o.fociOf(s)
        @tailrec def go(n: Int, acc: List[C]): List[C] =
          if n < 0 then acc else go(n - 1, i.prepend(foci(n), acc))
        go(foci.length - 1, Nil)
      )

  /** Folds over one container: its `flatMap` when there is one, else the foci of both. */
  transparent inline def folds[S, A, F[_, _], C, G[_, _], H[_]](
      outer: ReadingIn[S, A, F],
      inner: ReadingIn[?, C, G],
  ): AnyOptic =
    summonFrom {
      case fm: FlatMap[H] => flatMapped[S, A, C, H](outer, inner)(fm)
      case _              => readsByCarrier(outer, inner)
    }

  private inline def flatMapped[S, A, C, H[_]](outer: AnyOptic, inner: AnyOptic)(
      fm: FlatMap[H]
  ): ForgetFold[S, H, C] =
    inline outer match
      case o: ForgetFold[S, H, A] =>
        inline inner match
          case i: ForgetFold[A, H, C] => o.flatMapped(i)(using fm)

  transparent inline def readsByCarrier[S, A, F[_, _], C, G[_, _]](
      outer: ReadingIn[S, A, F],
      inner: ReadingIn[?, C, G],
  ): AnyOptic =
    readsBy(outer, summonInline[inner.type <:< ReadingIn[A, C, G]](inner))(
      summonInline[ReadCompose[F, G]]
    )

  private transparent inline def readsBy[S, A, F[_, _], C, G[_, _]](
      outer: ReadingIn[S, A, F],
      inner: ReadingIn[A, C, G],
  )(rc: ReadCompose[F, G]): AnyOptic = rc.compose(outer, inner)

  // ---- One focus -----------------------------------------------------------------------------

  inline def iso[S, T, A, B, C, D](
      outer: Optic[S, T, A, B, ?],
      inner: Optic[?, ?, C, D, ?],
  ): BijectionIso[S, T, C, D] =
    inline outer match
      case o: BijectionIso[S, T, A, B] =>
        inline inner match
          case i: BijectionIso[A, B, C, D] =>
            new BijectionIso(read = fuse(i.read, o.read), build = fuse(o.build, i.build))

  inline def lens[S, T, A, B, C, D](
      outer: Optic[S, T, A, B, ?],
      inner: Optic[?, ?, C, D, ?],
  ): GetReplaceLens[S, T, C, D] =
    joining(outer, inner): (o, i) =>
      // outside the class: a lambda in the `extends` clause captures the enclosing instance
      val read = (s: S) => i.getFrom(o.getFrom(s))
      val write = (s: S, d: D) => o.putAt(s, i.putAt(o.getFrom(s), d))
      final class Composed extends GetReplaceLens[S, T, C, D](read, write):
        override def get(s: S): C = i.getFrom(o.getFrom(s))
        override def modifyAt(s: S, f: C => D): T = o.putAt(s, i.rewriteAt(o.getFrom(s))(f))
      new Composed

  inline def split[S, T, A, B, C, D, XO, XI](
      outer: AnyOptic,
      inner: AnyOptic,
  ): SplitCombineLens[S, T, C, D, (XO, XI)] =
    inline outer match
      case o: SplitCombineLens[S, T, A, B, XO] =>
        inline inner match
          case i: SplitCombineLens[A, B, C, D, XI] =>
            val read = (s: S) => i.get(o.get(s))
            val splitBoth = (s: S) =>
              val (x, a) = o.split(s)
              val (y, c) = i.split(a)
              ((x, y), c)
            val combine = (x: (XO, XI), d: D) => o.combine(x._1, i.combine(x._2, d))
            final class Composed
                extends SplitCombineLens[S, T, C, D, (XO, XI)](read, splitBoth, combine):
              override def get(s: S): C = i.get(o.get(s))
              override def modifyAt(s: S, f: C => D): T =
                val p = o.split(s)
                o.combine(p._1, i.modifyAt(p._2, f))
            new Composed

  inline def optional[S, T, A, B, C, D](
      outer: Optic[S, T, A, B, ?],
      inner: Optic[?, ?, C, D, ?],
  ): Optional[S, T, C, D] =
    inline inner match
      case i: SingleFocus[A, B, C, D, ?, ?] =>
        inline outer match
          case o: SingleFocus[S, T, A, B, ?, ?] => o.via(i)

  inline def tear[S, T, A, B, C, D](
      outer: Optic[S, T, A, B, ?],
      inner: Optic[?, ?, C, D, ?],
  ): MendTearPrism[S, T, C, D] =
    joining(outer, inner): (o, i) =>
      new MendTearPrism(
        tear = s =>
          o.foldAt[Either[T, C]](s)(Left(_))(a =>
            i.foldAt[Either[T, C]](a)(b => Left(o.buildFrom(b)))(Right(_))
          ),
        mend = d => o.buildFrom(i.buildFrom(d)),
      )

  /** An `Option`-shaped prism; behind an iso whose `S` and `T` differ, a [[MendTearPrism]]. */
  transparent inline def pick[S, T, A, B, C, D](
      outer: Optic[S, T, A, B, ?],
      inner: Optic[?, ?, C, D, ?],
  ): AnyOptic =
    summonFrom {
      case ev: (S =:= T) => picked(outer, inner)(ev)
      case _             => tear(outer, inner)
    }

  private inline def picked[S, T, A, B, C, D](
      outer: Optic[S, T, A, B, ?],
      inner: Optic[?, ?, C, D, ?],
  )(ev: S =:= T): PickTo[S, T, C, D] =
    joining(outer, inner): (o, i) =>
      ev.liftCo[[X] =>> PickTo[S, X, C, D]](
        new PickMendPrism(
          pick = s => peekBoth(o, i)(s),
          mend = d => ev.flip(o.buildFrom(i.buildFrom(d))),
        )
      )

  /** A [[PickMendPrism]] also typed by its `T`, which is `S`. */
  private type PickTo[S, T, A, B] = PickMendPrism[S, A, B] &
    SingleFocus[S, T, A, B, Either, Applicative]

  // ---- Many foci, and write-only -------------------------------------------------------------

  inline def traversal[S, T, A, B, F[_, _], C, D, G[_, _]](
      outer: Optic[S, T, A, B, F],
      inner: Optic[?, ?, C, D, G],
  ): Traversal[S, T, C, D] =
    joining(outer, inner)((o, i) => Traversal.composed(o.lifted, i.lifted))

  inline def modify[S, T, A, B, C, D](
      outer: Optic[S, T, A, B, ?],
      inner: Optic[?, ?, C, D, ?],
  ): Modify[S, T, C, D] =
    joining(outer, inner)((o, i) => Modify(f => o.modifier(i.modifier(f))))

  // ---- An inner that may refuse the write ----------------------------------------------------

  inline def fallible[S, T, A, B, C, D, E](
      outer: AnyOptic,
      inner: AnyOptic,
  ): Optional[S, Conditional[E, T], C, D] =
    inline outer match
      case o: SingleFocus[S, T, A, B, ?, ?] => o.via[C, D, E](asOptional(inner))

  private inline def asOptional[A, B, C, D](o: AnyOptic): Optional[A, B, C, D] =
    inline o match
      case x: Optional[A, B, C, D]      => x
      case x: MendTearPrism[A, B, C, D] => Optional.ofPrism(x)
      case x: Optic[A, B, C, D, Affine] => Optional.ofAffine(x)

  inline def fallibleTraversal[S, T, A, B, C, D, G[_, _], E](
      outer: AnyOptic,
      inner: AnyOptic,
  ): Traversal[S, Conditional[E, T], C, D] =
    inline outer match
      case o: Traversal[S, T, A, B] =>
        inline inner match
          case i: Optic[A, Conditional[E, B], C, D, G] =>
            Traversal.composed(o.conditional[E], i.lifted)

  // ---- Through the carriers ------------------------------------------------------------------
  //
  // A summoned instance goes straight into a call: a `val` would widen its type, and with it hide its
  // `inline` members and its result type.

  inline def associated[S, T, A, B, F[_, _], C, D](
      outer: Optic[S, T, A, B, F],
      inner: Optic[?, ?, C, D, ?],
  ): Optic[S, T, C, D, F] =
    inline inner match
      case i: Optic[A, B, C, D, F] =>
        associate(outer, i)(summonInline[AssociativeFunctor[F, outer.X, i.X]])

  /** `af`'s members, when `inline`, expand into the class written here, so it calls these two
    * operands and no shared code. The class is named: an anonymous one in an `inline` method is a
    * compiler warning.
    */
  private inline def associate[S, T, A, B, C, D, F[_, _]](
      outer: Optic[S, T, A, B, F],
      inner: Optic[A, B, C, D, F],
  )(af: AssociativeFunctor[F, outer.X, inner.X]): Optic[S, T, C, D, F] =
    val o: outer.type = outer
    val i: inner.type = inner
    final class Composed extends Optic[S, T, C, D, F]:
      type X = af.Z
      def to(s: S): F[X, C] = af.composeTo(s, o, i)
      def from(xd: F[X, D]): T = af.composeFrom(xd, i, o)
    new Composed

  transparent inline def morphed[S, T, A, B, F[_, _], C, D, G[_, _]](
      outer: Optic[S, T, A, B, F],
      inner: Optic[?, ?, C, D, G],
  )(m: Morph[F, G]): AnyOptic =
    associated(
      m.morphSelf(outer),
      m.morphO(summonInline[inner.type <:< Optic[A, B, C, D, G]](inner)),
    )
