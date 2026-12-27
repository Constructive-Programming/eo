package dev.constructive.eo
package optics

import scala.annotation.{publicInBinary, tailrec}
import scala.compiletime.{erasedValue, error, summonFrom, summonInline}

import cats.{Applicative, FlatMap, Functor}

import accessor.ReverseAccessor
import compose.{AssociativeFunctor, Composer, Morph, ReadCompose}
import data.{Affine, Conditional, MultiFocus, PSVec}
import forgetful.ForgetfulFunctor

/** The composition table behind [[Optic.andThen]]: picks the result's class from the operands'
  * static types, then writes that class out at the call site.
  *
  * Two optics meet at two seams: the outer's focus `A` is the inner's source, and what the inner
  * builds is the `B` the outer writes back. A pair that can write needs both, a read-only pair the
  * first, a build-only pair the second.
  */
@publicInBinary
private[optics] object Compose:

  /** Any optic, for a parameter whose class an `inline match` finds. */
  private type AnyOptic = Optic[?, ?, ?, ?, ?]

  // The classes a row names. Their arguments do not matter there: the seam says the types meet.
  private type AnIso = BijectionIso[?, ?, ?, ?]
  private type ATear = MendTearPrism[?, ?, ?, ?]
  private type ATraversal = Traversal[?, ?, ?, ?]
  private type AModify = Modify[?, ?, ?, ?]

  // Capabilities of the concrete single-focus classes only: a module's optic may have the same ones.
  private type OneFocus = SingleFocus[?, ?, ?, ?, ?, ?]
  private type Total = OneFocus & CanGet[?, ?]
  private type Built = OneFocus & CanReverseGet[?, ?]
  private type Known = Total | Built | Optional[?, ?, ?, ?]

  /** One focus at most, read by the optic's own `get` / `getOption`. */
  private type AtMostOne = CanGet[?, ?] | CanGetOption[?, ?]
  private type AGetter = Getter[?, ?]
  private type APick = PickFold[?, ?]
  private type ReadOnly = AGetter | APick | ForgetFold[?, ?, ?]
  private type BuildOnly = Review[?, ?] | Unfold[?, ?, ?]

  // The seams the pair meets at. A given search decides, not a row: in generic code an inline match
  // may take two abstract types for equal.
  sealed trait Seam[A, B, IS, IT]
  sealed trait Reads[A, B, IS, IT] extends Seam[A, B, IS, IT]
  sealed trait Builds[A, B, IS, IT] extends Seam[A, B, IS, IT]

  /** The inner never writes. */
  sealed trait OneWay[A, B, IS, IT] extends Reads[A, B, IS, IT]

  /** The inner builds a `B`, or a rejection. */
  sealed trait Refusable[E, A, B, IS, IT] extends Reads[A, B, IS, IT]
  final class Both[A, B, IS, IT] extends Reads[A, B, IS, IT], Builds[A, B, IS, IT]

  sealed trait LowPrioritySeam:
    given reads: [A, B, IT] => Reads[A, B, A, IT] = new Reads {}
    given builds: [A, B, IS] => Builds[A, B, IS, B] = new Builds {}

  sealed trait MidPrioritySeam extends LowPrioritySeam:
    given oneWay: [A, B] => OneWay[A, B, A, Unit] = new OneWay {}
    given refusable: [E, A, B] => Refusable[E, A, B, A, Conditional[E, B]] = new Refusable {}

  object Seam extends MidPrioritySeam:
    given both: [A, B] => Both[A, B, A, B] = new Both

  transparent inline def apply[S, T, A, B, F[_, _], IS, IT, C, D, G[_, _]](
      outer: Optic[S, T, A, B, F],
      inner: Optic[IS, IT, C, D, G],
  ): AnyOptic =
    at[S, T, A, B, F, IS, IT, C, D, G](outer, inner)(summonInline[Seam[A, B, IS, IT]])

  // The rows look at types only and the bodies bind the operands. In a chain scalac 3.9 lifts what
  // a row binds out of the inlined code, then crashes if it names a `private` member of another
  // class: optics kept in a companion, say (ClientCompositionSpec). A body's result type stops the
  // lifting.
  private transparent inline def at[S, T, A, B, F[_, _], IS, IT, C, D, G[_, _]](
      outer: AnyOptic,
      inner: AnyOptic,
  )(seam: Seam[A, B, IS, IT]): AnyOptic =
    inline erasedValue[(seam.type, outer.type, inner.type)] match
      case _: (Builds[?, ?, ?, ?], BuildOnly, ?) => building[T, B, D](outer, inner)
      case _: ((Reads[?, ?, ?, ?], ReadOnly, ?) | (Reads[?, ?, ?, ?], ?, ReadOnly)) =>
        reading[S, A, C, F, G](outer, inner)

      case _: (Both[?, ?, ?, ?], ?, ?) =>
        inline erasedValue[(outer.type, inner.type)] match
          // one focus
          case _: (AnIso, AnIso) => iso[S, T, A, B, C, D](outer, inner)
          case _: (SplitCombineLens[?, ?, ?, ?, xo], SplitCombineLens[?, ?, ?, ?, xi]) =>
            split[S, T, A, B, C, D, xo, xi](outer, inner)
          case _: (Total, Total)                    => lens[S, T, A, B, C, D](outer, inner)
          case _: ((ATear, Built) | (Built, ATear)) => tear[S, T, A, B, C, D](outer, inner)
          case _: (Built, Built)                    => pick[S, T, A, B, C, D](outer, inner)
          case _: (Known, Known)                    => optional[S, T, A, B, C, D](outer, inner)

          // many foci
          case _: ((ATraversal | OneFocus, ATraversal) | (ATraversal, CanFold[?, ?])) =>
            traversal[S, T, A, B, C, D, F, G](outer, inner)

          // write-only
          case _: ((AModify, CanModifyP[?, ?, ?, ?]) | (?, AModify)) =>
            modify[S, T, A, B, C, D](outer, inner)

          // classes not known here: through the carriers
          case _: (?, Optic[?, ?, ?, ?, F]) => associated[S, T, A, B, C, D, F](outer, inner)
          case _: (?, BuildOnly)            => building[T, B, D](outer, inner)
          case _                            =>
            morphed[S, T, A, B, C, D, F, G](outer, inner)(summonInline[Morph[F, G]])

      case _: (Builds[?, ?, ?, ?], ?, BuildOnly) => building[T, B, D](outer, inner)

      // an inner that may refuse the write
      case _: (Refusable[e, ?, ?, ?, ?], OneFocus, ?) =>
        fallible[S, T, A, B, C, D, e](outer, inner)
      case _: (Refusable[e, ?, ?, ?, ?], ATraversal, ?) =>
        fallibleTraversal[S, T, A, B, C, D, G, e](outer, inner)

      // a prism that writes back its own source, where only evidence says that `B` is `A`
      case _: (Reads[?, ?, ?, ?], Known, PickMendPrism[?, ?, ?]) =>
        byEvidence[S, T, A, B, F, C, D, G](outer, inner)(summonInline[A =:= B])
      case _: (OneWay[?, ?, ?, ?], ?, ?) => reads[S, A, C, F, G](outer, inner)

      case _ => error("These optics do not compose: they read or build different types.")

  private transparent inline def building[T, B, D](
      outer: AnyOptic,
      inner: AnyOptic,
  ): AnyOptic =
    inline erasedValue[inner.type] match
      case _: Unfold[?, ?, g] =>
        inline erasedValue[outer.type] match
          case _: Unfold[?, ?, `g`] => layers[T, B, D, g](outer, inner)
          case _                    => whole[T, B, D, g](outer, inner)
      case _ =>
        inline erasedValue[outer.type] match
          case _: Unfold[?, ?, f] => parts[T, B, D, f](outer, inner)
          case _                  => review[T, B, D](outer, inner)

  private transparent inline def reading[S, A, C, F[_, _], G[_, _]](
      outer: AnyOptic,
      inner: AnyOptic,
  ): AnyOptic =
    inline erasedValue[(outer.type, inner.type)] match
      case _: (ForgetFold[?, f, ?] & Optic[?, ?, ?, ?, G], ForgetFold[?, ?, ?]) =>
        folds[S, A, C, F, G, f](outer, inner)
      case _: ((AGetter, CanGet[?, ?]) | (CanGet[?, ?], AGetter)) =>
        getter[S, A, C](outer, inner)
      case _: ((AGetter | APick, AtMostOne) | (AtMostOne, AGetter | APick)) =>
        affine[S, A, C](outer, inner)
      case _: (ATraversal, AGetter | APick) => list[S, A, C](outer, inner)
      case _                                => reads[S, A, C, F, G](outer, inner)

  // ---- What the bodies do with an operand, by its class --------------------------------------

  private inline def get[S, A](o: AnyOptic)(s: S): A =
    inline o match
      case x: CanGet[S, A] => x.get(s)

  /** The read of an optic with one focus at most. */
  private inline def peek[S, A](o: AnyOptic)(s: S): Option[A] =
    inline o match
      case x: SingleFocus[S, ?, A, ?, ?, ?] => x.peek(s)
      case x: CanGet[S, A]                  => new Some(x.get(s))
      case x: CanGetOption[S, A]            => x.getOption(s)

  /** The inner's focus at the outer's. */
  private inline def peekBoth[S, A, C](o: AnyOptic, i: AnyOptic)(s: S): Option[C] =
    peek[S, A](o)(s) match
      case Some(a) => peek[A, C](i)(a)
      case None    => None

  /** `s`'s focus, if any, in front of `rest`. */
  private inline def prepend[S, A](o: AnyOptic)(s: S, rest: List[A]): List[A] =
    inline o match
      case x: CanGet[S, A] => x.get(s) :: rest
      case _               =>
        peek[S, A](o)(s) match
          case Some(a) => a :: rest
          case None    => rest

  /** One read: the miss's `T`, or the focus. */
  private inline def fold[S, T, A, R](o: AnyOptic)(s: S)(
      inline miss: T => R
  )(inline hit: A => R): R =
    inline o match
      case x: SingleFocus[S, T, A, ?, ?, ?] => x.foldHit[R](s)(miss)((_, a) => hit(a))

  /** The write of a lens or an iso. */
  private inline def put[S, T, B](o: AnyOptic)(s: S, b: B): T =
    inline o match
      case x: PLens[S, T, ?, B] => x.enplace(s, b)
      case _                    => build[T, B](o)(b)

  private inline def rewrite[S, T, A, B](o: AnyOptic)(s: S)(inline f: A => B): T =
    inline o match
      case x: SingleFocus[S, T, A, B, ?, ?] => x.writeAt(s)(f)

  private inline def modifier[S, T, A, B](o: AnyOptic)(f: A => B): S => T =
    inline o match
      case x: CanModifyP[S, T, A, B] => x.modify(f)
      case x: Traversal[S, T, A, B]  => x.modify(f)
      case x: Optic[S, T, A, B, f]   => Optic.modify(x)(using summonInline[ForgetfulFunctor[f]])(f)

  /** The write of an optic that keeps nothing. */
  private inline def build[T, B](o: AnyOptic)(b: B): T =
    inline o match
      case x: CanReverseGet[T, B]  => x.reverseGet(b)
      case x: Optic[?, T, ?, B, f] => Optic.reverseGet(x)(using summonInline[ReverseAccessor[f]])(b)

  private inline def embed[T, B, F[_]](o: AnyOptic): F[B] => T =
    inline o match
      case x: Unfold[T, B, F] => x.embed

  /** `o` at the types its row matched. */
  private inline def typed[S, T, A, B, F[_, _]](o: AnyOptic): Optic[S, T, A, B, F] =
    summonInline[o.type <:< Optic[S, T, A, B, F]](o)

  /** [[typed]] for a read, which uses neither `T` nor `B`. */
  private inline def readTyped[S, A, F[_, _]](o: AnyOptic): Optic[S, ?, A, ?, F] =
    summonInline[o.type <:< Optic[S, ?, A, ?, F]](o)

  // ---- Build-only ----------------------------------------------------------------------------

  private inline def review[T, B, D](outer: AnyOptic, inner: AnyOptic): Review[T, D] =
    holding(outer, inner)((o, i) => Review((d: D) => build[T, B](o)(build[B, D](i)(d))))

  private inline def whole[T, B, D, G[_]](outer: AnyOptic, inner: AnyOptic): Unfold[T, D, G] =
    holding(outer, inner)((o, i) => Unfold((gd: G[D]) => build[T, B](o)(embed[B, D, G](i)(gd))))

  private inline def parts[T, B, D, F[_]](outer: AnyOptic, inner: AnyOptic): Unfold[T, D, F] =
    val F = summonInline[Functor[F]]
    holding(outer, inner)((o, i) =>
      Unfold((fd: F[D]) => embed[T, B, F](o)(F.map(fd)(d => build[B, D](i)(d))))
    )

  private inline def layers[T, B, D, F[_]](outer: AnyOptic, inner: AnyOptic): Unfold[T, D, F] =
    val F = summonInline[Applicative[F]]
    holding(outer, inner): (o, i) =>
      Unfold(fuse(embed[T, B, F](o), fuse(F.pure[B], embed[B, D, F](i))))

  // ---- Read-only -----------------------------------------------------------------------------

  private inline def getter[S, A, C](outer: AnyOptic, inner: AnyOptic): Getter[S, C] =
    holding(outer, inner)((o, i) => Getter((s: S) => get[A, C](i)(get[S, A](o)(s))))

  private inline def affine[S, A, C](outer: AnyOptic, inner: AnyOptic): PickFold[S, C] =
    holding(outer, inner)((o, i) => new PickFold((s: S) => peekBoth[S, A, C](o, i)(s)))

  private inline def list[S, A, C](outer: AnyOptic, inner: AnyOptic): ForgetFold[S, List, C] =
    inline outer match
      case o: Traversal[S, ?, A, ?] =>
        holding(o, inner): (t, i) =>
          new ForgetFold[S, List, C]((s: S) =>
            val foci = t.to(s).foci
            @tailrec def go(n: Int, acc: List[C]): List[C] =
              if n < 0 then acc else go(n - 1, prepend[A, C](i)(foci(n), acc))
            go(foci.length - 1, Nil)
          )

  /** Folds over one container: its `flatMap` when there is one, else the foci of both. */
  private transparent inline def folds[S, A, C, F[_, _], G[_, _], H[_]](
      outer: AnyOptic,
      inner: AnyOptic,
  ): AnyOptic =
    summonFrom {
      case fm: FlatMap[H] => flatMapped[S, A, C, H](outer, inner)(fm)
      case _              => reads[S, A, C, F, G](outer, inner)
    }

  private inline def flatMapped[S, A, C, H[_]](outer: AnyOptic, inner: AnyOptic)(
      fm: FlatMap[H]
  ): ForgetFold[S, H, C] =
    inline outer match
      case o: ForgetFold[S, H, A] =>
        inline inner match
          case i: ForgetFold[A, H, C] => o.flatMapped(i)(using fm)

  private transparent inline def reads[S, A, C, F[_, _], G[_, _]](
      outer: AnyOptic,
      inner: AnyOptic,
  ): AnyOptic =
    readsBy[S, A, C, F, G](outer, inner)(summonInline[ReadCompose[F, G]])

  private transparent inline def readsBy[S, A, C, F[_, _], G[_, _]](
      outer: AnyOptic,
      inner: AnyOptic,
  )(rc: ReadCompose[F, G]): AnyOptic =
    rc.compose(readTyped[S, A, F](outer), readTyped[A, C, G](inner))

  // ---- One focus -----------------------------------------------------------------------------

  private inline def iso[S, T, A, B, C, D](
      outer: AnyOptic,
      inner: AnyOptic,
  ): BijectionIso[S, T, C, D] =
    inline outer match
      case o: BijectionIso[S, T, A, B] =>
        inline inner match
          case i: BijectionIso[A, B, C, D] =>
            new BijectionIso(read = fuse(i.read, o.read), build = fuse(o.build, i.build))

  private inline def lens[S, T, A, B, C, D](
      outer: AnyOptic,
      inner: AnyOptic,
  ): GetReplaceLens[S, T, C, D] =
    holding(outer, inner): (o, i) =>
      // outside the class: a lambda in the `extends` clause captures the enclosing instance
      val read = (s: S) => Compose.get[A, C](i)(Compose.get[S, A](o)(s))
      val write = (s: S, d: D) => put[S, T, B](o)(s, put[A, B, D](i)(Compose.get[S, A](o)(s), d))
      final class Composed extends GetReplaceLens[S, T, C, D](read, write):
        override def get(s: S): C = Compose.get[A, C](i)(Compose.get[S, A](o)(s))
        override def modifyAt(s: S, f: C => D): T =
          put[S, T, B](o)(s, rewrite[A, B, C, D](i)(Compose.get[S, A](o)(s))(f))
      new Composed

  private inline def split[S, T, A, B, C, D, XO, XI](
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

  private inline def optional[S, T, A, B, C, D](
      outer: AnyOptic,
      inner: AnyOptic,
  ): Optional[S, T, C, D] =
    inline inner match
      case i: SingleFocus[A, B, C, D, ?, ?] =>
        inline outer match
          case o: SingleFocus[S, T, A, B, ?, ?] => o.via(i)

  private inline def tear[S, T, A, B, C, D](
      outer: AnyOptic,
      inner: AnyOptic,
  ): MendTearPrism[S, T, C, D] =
    holding(outer, inner): (o, i) =>
      new MendTearPrism[S, T, C, D](
        tear = s =>
          fold[S, T, A, Either[T, C]](o)(s)(Left(_))(a =>
            fold[A, B, C, Either[T, C]](i)(a)(b => Left(build[T, B](o)(b)))(Right(_))
          ),
        mend = d => build[T, B](o)(build[B, D](i)(d)),
      )

  /** An `Option`-shaped prism; behind an iso whose `S` and `T` differ, a [[MendTearPrism]]. */
  private transparent inline def pick[S, T, A, B, C, D](
      outer: AnyOptic,
      inner: AnyOptic,
  ): AnyOptic =
    summonFrom {
      case ev: (T =:= S) => pickSame[S, T, A, B, C, D](outer, inner)(ev)
      case _             => tear[S, T, A, B, C, D](outer, inner)
    }

  /** A [[PickMendPrism]] also typed by its `T`, which is `S`. */
  private type PickTo[S, C, D, T] = PickMendPrism[S, C, D] &
    SingleFocus[S, T, C, D, Either, Applicative]

  private inline def pickSame[S, T, A, B, C, D](
      outer: AnyOptic,
      inner: AnyOptic,
  )(ev: T =:= S): PickTo[S, C, D, T] =
    holding(outer, inner): (o, i) =>
      ev.flip
        .liftCo[[X] =>> PickTo[S, C, D, X]](
          new PickMendPrism[S, C, D](
            pick = s => peekBoth[S, A, C](o, i)(s),
            mend = d => ev(build[T, B](o)(build[B, D](i)(d))),
          )
        )

  /** The table again, once the outer is known to write an `A`. */
  private transparent inline def byEvidence[S, T, A, B, F[_, _], C, D, G[_, _]](
      outer: AnyOptic,
      inner: AnyOptic,
  )(ev: A =:= B): AnyOptic =
    at[S, T, A, A, F, A, A, C, D, G](rewritten[S, T, A, B](outer)(ev.flip), inner)(Seam.both[A, A])

  private transparent inline def rewritten[S, T, A, B](o: AnyOptic)(ev: B =:= A): AnyOptic =
    inline o match
      case x: BijectionIso[S, T, A, B]  => ev.liftCo[[X] =>> BijectionIso[S, T, A, X]](x)
      case x: PLens[S, T, A, B]         => ev.liftCo[[X] =>> PLens[S, T, A, X]](x)
      case x: MendTearPrism[S, T, A, B] => ev.liftCo[[X] =>> MendTearPrism[S, T, A, X]](x)
      case x: Optional[S, T, A, B]      => ev.liftCo[[X] =>> Optional[S, T, A, X]](x)
      case x: PickMendPrism[S, A, B]    => ev.liftCo[[X] =>> PickMendPrism[S, A, X]](x)

  // ---- Many foci, and write-only -------------------------------------------------------------

  private inline def traversal[S, T, A, B, C, D, F[_, _], G[_, _]](
      outer: AnyOptic,
      inner: AnyOptic,
  ): Traversal[S, T, C, D] =
    Traversal.composed(lifted[S, T, A, B, F](outer), lifted[A, B, C, D, G](inner))

  /** `o` on the traversal's carrier. */
  private inline def lifted[S, T, A, B, F[_, _]](
      o: AnyOptic
  ): Optic[S, T, A, B, MultiFocus[PSVec]] =
    inline o match
      case x: Traversal[S, T, A, B] => x
      case _ => summonInline[Composer[F, MultiFocus[PSVec]]].to(typed[S, T, A, B, F](o))

  private inline def modify[S, T, A, B, C, D](
      outer: AnyOptic,
      inner: AnyOptic,
  ): Modify[S, T, C, D] =
    holding(outer, inner)((o, i) =>
      Modify(f => modifier[S, T, A, B](o)(modifier[A, B, C, D](i)(f)))
    )

  // ---- A fallible inner ----------------------------------------------------------------------

  private inline def fallible[S, T, A, B, C, D, E](
      outer: AnyOptic,
      inner: AnyOptic,
  ): Optional[S, Conditional[E, T], C, D] =
    inline outer match
      case o: SingleFocus[S, T, A, B, ?, ?] => o.via[C, D, E](asOptional(inner))

  /** A fallible operand of any class as an [[Optional]]. */
  private inline def asOptional[A, B, C, D](o: AnyOptic): Optional[A, B, C, D] =
    inline o match
      case x: Optional[A, B, C, D]      => x
      case x: MendTearPrism[A, B, C, D] => Optional.ofPrism(x)
      case x: Optic[A, B, C, D, Affine] => Optional.ofAffine(x)

  private inline def fallibleTraversal[S, T, A, B, C, D, G[_, _], E](
      outer: AnyOptic,
      inner: AnyOptic,
  ): Traversal[S, Conditional[E, T], C, D] =
    inline outer match
      case o: Traversal[S, T, A, B] =>
        Traversal.composed(o.conditional[E], lifted[A, Conditional[E, B], C, D, G](inner))

  // ---- Through the carriers ------------------------------------------------------------------

  private[optics] inline def associated[S, T, A, B, C, D, F[_, _]](
      outer: AnyOptic,
      inner: AnyOptic,
  ): Optic[S, T, C, D, F] =
    inline outer match
      case o: Optic[S, T, A, B, F] =>
        inline inner match
          case i: Optic[A, B, C, D, F] =>
            associate(o, i)(summonInline[AssociativeFunctor[F, o.X, i.X]])

  private transparent inline def morphed[S, T, A, B, C, D, F[_, _], G[_, _]](
      outer: AnyOptic,
      inner: AnyOptic,
  )(m: Morph[F, G]): AnyOptic =
    associated[S, T, A, B, C, D, m.Out](
      m.morphSelf(typed[S, T, A, B, F](outer)),
      m.morphO(typed[A, B, C, D, G](inner)),
    )
