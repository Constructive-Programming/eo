package dev.constructive.eo
package optics

import scala.annotation.{nowarn, targetName}
import scala.compiletime.{summonFrom, summonInline}

import cats.arrow.Profunctor
import cats.syntax.functor.*
import cats.{Functor, Monoid}

import accessor.*
import forgetful.*
import compose.*
import data.Conditional

/** Existential encoding of a profunctor optic — the single trait behind every optic family in `eo`.
  * The optic is a pair of functions `(S => F[X, A], F[X, B] => T)` over a carrier `F[_, _]` and an
  * existential `X` that threads the leftover information needed to rebuild `T`. Each family picks a
  * different carrier (`Tuple2` for Lens, `Either` for Prism, `Affine` for Optional, …). Operations
  * live in the companion as capability-gated extensions; each extension's `(using …)` clause names
  * the typeclass on `F` that unlocks it.
  *
  * '''Usage frame: construct via optic, consume via capability.''' Concrete optic types (`Lens`,
  * `Prism`, `Getter`, …) belong where optics are built and composed; a signature that *uses* an
  * optic should leave the subject generic and demand the weakest capability trait it needs
  * ([[CanGet]], `CanGetOption`, `CanModify`, `CanFold`, …):
  *
  * {{{
  * def validateId[T](idCarrier: T)(using CanGetOption[T, Id]): Boolean
  * }}}
  *
  * Keep ONE optic given per `(S, A)` pair in scope — capabilities are keyed by their type
  * parameters only, so two same-typed foci need newtypes or explicit `(using myLens)` passing.
  *
  * @tparam S
  *   source type being observed / modified
  * @tparam T
  *   result type after modification (often `= S`)
  * @tparam A
  *   focus read out of `S`
  * @tparam B
  *   focus written back to produce `T` (often `= A`)
  * @tparam F
  *   two-argument carrier; capabilities scale with the typeclasses `F` admits.
  *
  * '''Serializable.''' Every optic is `java.io.Serializable` (its fields are functions, which Scala
  * compiles as serializable lambdas), so an optic captured by a closure can be shipped to another
  * JVM — e.g. inside a Spark `Dataset.map` (`eo-spark`'s eager bridge).
  *
  * @see
  *   [[Lens]], [[Prism]], [[Iso]], [[Optional]], [[Modify]], [[Traversal]], [[Getter]], [[Fold]]
  */
trait Optic[S, T, A, B, F[_, _]] extends Serializable:
  self =>

  /** Existential leftover carried alongside the focus — the type-level witness the carrier uses to
    * rebuild `T`. Concrete at construction (`Lens.apply` sets `X = S`, `Prism.apply` sets `X = S`,
    * …) and abstract when the optic is bound to `Optic[…, F]` without refinement.
    */
  type X

  /** Push the source `S` into the carrier, extracting the focus `A` and packing the leftover `X`.
    * Paired with [[from]] to reconstruct `T`.
    */
  def to(s: S): F[X, A]

  /** Close the carrier: given a modified focus `B` (and the leftover `X` already inside the `F`),
    * reassemble the result `T`.
    */
  def from(b: F[X, B]): T

  /** Compose with another optic under the shared carrier `F`. Requires `AssociativeFunctor[F]`.
    * Cross-carrier composition (Lens → Optional, Lens → Traversal, …) goes through the
    * `Morph`-summoning overload of this same method.
    *
    * @example
    *   {{{
    * case class Address(street: String)
    * case class Person(address: Address)
    *
    * val streetLens = lens[Person](_.address).andThen(lens[Address](_.street))
    *   }}}
    *
    * A carrier with an [[compose.AssociativeFunctor.Inlined]] instance gets bodies of its own at
    * every call site. `summonFrom` keeps the instance's precise type, without which its `inline`
    * members do not expand. The operands are bound first, so the composed optic does not capture
    * the class it is built in.
    */
  @nowarn("id=E197")
  inline def andThen[C, D](o: Optic[A, B, C, D, F]): Optic[S, T, C, D, F] =
    val outer: Optic[S, T, A, B, F] { type X = self.X } = self
    val next: Optic[A, B, C, D, F] { type X = o.X } = o
    summonFrom {
      case af: AssociativeFunctor.Inlined[F, self.X, o.X] =>
        new Optic[S, T, C, D, F]:
          type X = af.Z
          // `X` is `af.Z`; inlined through the `Morph` overload, the compiler no longer sees it.
          def to(s: S): F[X, C] = af.joinTo(outer.to(s))(next.to(_)).asInstanceOf[F[X, C]]
          def from(xd: F[X, D]): T =
            af.joinFrom(xd.asInstanceOf[F[af.Z, D]])(next.from(_), outer.from(_))
      case _ =>
        val af = summonInline[AssociativeFunctor[F, self.X, o.X]]
        new Optic:
          type X = af.Z
          def to(s: S): F[X, C] = af.composeTo(s, outer, next)
          def from(xd: F[X, D]): T = af.composeFrom(xd, next, outer)
    }

  /** ANY outer ∘ read-only inner — the inner is honestly one-way (`T = Unit`: a Getter, AffineFold,
    * or Fold), so only the two READ sides matter and the composite collapses to the read-only join
    * of their strengths via [[compose.ReadCompose]] (`Getter` / `PickFold` / `ForgetFold`).
    *
    * A trait *member* (not an extension in the companion) deliberately: once a receiver is
    * statically one of the fused concrete classes, its `andThen` member overloads enter resolution
    * and Scala 3 never falls back to extension methods when they all fail — the collapse must be in
    * the member overload set to be reachable without an expected-type ascription.
    *
    * Only the inner's `T` is pinned to `Unit`; its `B` stays free (`IB`) even though read-only
    * inners always have `B = Unit`. That keeps this overload strictly LESS specific than the
    * same-carrier `andThen` above (which accepts every argument this one does whenever `B = Unit`
    * at the receiver), so a same-carrier read-only ∘ read-only call resolves unambiguously to the
    * `AssociativeFunctor` path and this one fires exactly on the cross-seam cells the generic
    * member cannot type.
    */
  def andThen[C, IB, G[_, _]](inner: Optic[A, Unit, C, IB, G])(using
      rc: ReadCompose[F, G]
  ): rc.Out[S, C] =
    rc.compose(self, inner)

  /** Build-then-observe across the *build-output ⇄ read-input* seam, **preserving structure**, on a
    * **shared carrier** `F`. Flip `self` (it must be reversible — `Accessor[F]` *and*
    * `ReverseAccessor[F]`, i.e. an `Iso` or `Review` over `Direct`) so it reads `T` from `B`, then
    * `andThen` `that` under the same carrier. The result is the full `Optic[B, A, C, D, F]`, *not*
    * a collapsed getter: its read capability follows the carrier (`.get` for `Direct`), and
    * `self`'s read focus `A` survives as the composite's write-back focus.
    *
    * This is exactly `self.reverse.andThen(that)`. The motivating case is `ana.cross(cata)`: a
    * `Review` (the unfold) crossed with a getter on the built `S` (the fold) — a (materializing)
    * hylomorphism whose `.get` reads the folded value. When `that` sits on a *different* carrier (a
    * Prism, a `Fold`, …), the cross-carrier `cross` overload below is selected instead.
    *
    * Seam: `that`'s source is `self`'s `T` and its back-type is `self`'s `S`.
    *
    * @group Operations
    */
  inline def cross[C, D](
      o: Optic[T, S, C, D, F]
  )(using Accessor[F], ReverseAccessor[F]): Optic[B, A, C, D, F] =
    self.reverse.andThen(o)

/** Companion for [[Optic]]. Hosts the profunctor instances and the capability-gated extension
  * catalogue — `.get`, `.modify`, `.replace`, `.foldMap`, `.all`, `.modifyF`, `.reverseGet`,
  * `.getOption`, `.put`, `.transform`, `.place`, `.transfer`, `.andThen` (carrier-morphing plus the
  * read-only / AffineFold / Modify / Review / Unfold collapses), `.readOnly`, `.cross`, `.morph`,
  * `.headOption`, `.length`, `.exists`. Adding a new carrier means supplying the typeclass
  * instances of the operations it should support.
  *
  * '''What composes.''' Of the 121 (outer family ∘ inner family) pairs across the 11 optic
  * families, 87 compose import-free and without a type ascription — same-carrier pairs via
  * [[compose.AssociativeFunctor]], cross-carrier pairs via a summoned [[compose.Morph]] (e.g. Lens
  * ∘ Prism auto-morphs to Optional), and read-side collapses via [[compose.ReadCompose]]. The
  * remaining 34 cells are void by design and do not compile: building through a non-invertible
  * optic, writing through a read-only one, reading through a write-only one (plus the mirror
  * cells). So an `.andThen` that fails to compile outside those cells is a typing problem at the
  * call site — most often an `Optic[…]` ascription that dropped the concrete class's fused
  * overloads, or a `Morph`-ambiguous chain needing the explicit [[Optic.morph]] form — never a
  * missing feature. `CompositionMatrixSpec` pins the full matrix.
  */
object Optic:

  /** The identity optic — `S` is its own focus and modification has no effect. Carrier is
    * [[data.Direct]] (no leftover). Returns the concrete [[BijectionIso]] (not an anonymous
    * `Optic`) so `id.andThen(x)` picks up the fused compose members like any other Iso.
    *
    * @group Constructors
    */
  def id[A]: BijectionIso[A, A, A, A] =
    Iso[A, A, A, A](identity, identity)

  /** Profunctor over `(S, T)` — `dimap` on the outer parameter pair: pre-compose the source side
    * (`lmap`, an `R => S`) and post-compose the result side (`rmap`, a `T => U`) of a fixed-focus
    * optic. This is how one published optic is re-used across subsystems that hold the *same*
    * structure in different shapes — e.g. an optic over a domain record re-aimed at the wire tuple
    * that record serialises to, without re-deriving anything. See the cookbook's "Re-use an optic
    * across representations" recipe.
    *
    * The `dimap` result is an anonymous `Optic`: the generic capability surface (`.modify`,
    * `.foldMap`, …) still applies, but concrete-class fused overloads are erased — when a concrete
    * optic ships its own input-side mapping (e.g. `Prism.tearFrom` / `mendFrom`), prefer that.
    *
    * @group Instances
    */
  given outerProfunctor[A, B, F[_, _]]: Profunctor[[S, T] =>> Optic[S, T, A, B, F]] with

    def dimap[S, T, R, U](
        o: Optic[S, T, A, B, F]
    )(f: R => S)(g: T => U): Optic[R, U, A, B, F] =
      new Optic[R, U, A, B, F]:
        type X = o.X
        def to(r: R): F[X, A] = o.to(f(r))
        def from(fxb: F[X, B]): U = g(o.from(fxb))

  /** Profunctor over `(B, A)` — `dimap` on the inner focus pair: map what the optic *yields* (an
    * `A => C` on the read side) and what it *accepts back* (a `D => B` on the write side), keeping
    * the source fixed. This re-aims a published optic at a subsystem that thinks in a different
    * focus representation — dates in UTC vs a wall-clock `LocalDateTime`, UTF-8 vs UTF-16 text,
    * big- vs little-endian words. Requires a `ForgetfulFunctor[F]` so the carrier can map its focus
    * in place. Same erasure caveat as [[outerProfunctor]]; cookbook recipe: "Re-use an optic across
    * representations".
    *
    * @group Instances
    */
  given innerProfunctor[S, T, F[_, _]](using
      F: ForgetfulFunctor[F]
  ): Profunctor[[B, A] =>> Optic[S, T, A, B, F]] with

    def dimap[B, A, D, C](
        o: Optic[S, T, A, B, F]
    )(f: D => B)(g: A => C): Optic[S, T, C, D, F] =
      new Optic[S, T, C, D, F]:
        type X = o.X
        def to(s: S): F[X, C] = F.map(o.to(s), g)
        def from(xd: F[X, D]): T = o.from(F.map(xd, f))

  /** Cross-carrier `.andThen` — picks the direction via a summoned [[compose.Morph]] when the two
    * optics' carriers differ. With one exception (`forget2multifocus` / `multifocus2forget`), eo
    * ships no bidirectional Composer pairs, so at most one Morph applies per carrier pair. That one
    * pair can make a `Forget[F]` ⇄ `MultiFocus[F]` chain ambiguous; it's resolved via the explicit
    * `Composer[..].to(o)` form (see `multifocus2forget`).
    *
    * @example
    *   {{{
    * lens[Person](_.phones)
    *   .andThen(Traversal.each[ArraySeq, Phone])
    *   .andThen(lens[Phone](_.isMobile))
    *   }}}
    */
  extension [S, T, A, B, F[_, _]](self: Optic[S, T, A, B, F])

    @targetName("andThenMorphed")
    inline def andThen[G[_, _], C, D](o: Optic[A, B, C, D, G])(using
        m: Morph[F, G]
    ): Optic[S, T, C, D, m.Out] =
      m.morphSelf(self).andThen(m.morphO(o))

    /** Re-express this optic over a different carrier `G` via the summoned `Composer[F, G]`.
      * Ordinary code composes cross-carrier through [[andThen]] above (which morphs implicitly);
      * the explicit form serves law / behaviour specs and the rare `Morph`-ambiguous chain.
      */
    def morph[G[_, _]](using cf: Composer[F, G]): Optic[S, T, A, B, G] =
      cf.to(self)

  /** Total read — extract the focus, available when the carrier always hits (`Accessor[F]`:
    * `Tuple2` for Lens, `Direct` for Iso / Getter). [[readOnly]] wraps the same read as a concrete
    * [[Getter]], the one-way view of a writable optic.
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _]](
      self: Optic[S, T, A, B, F]
  )(using accessor: Accessor[F])
    inline def get(s: S): A = accessor.get(self.to(s))

    inline def readOnly: Getter[S, A] =
      Getter(get)

  /** Partial read — `Some(focus)` on hit, `None` on miss. Available when the carrier may miss
    * (`PartialAccessor[F]`: `Either` for Prism, `Affine` for Optional / AffineFold).
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _]](
      self: Optic[S, T, A, B, F]
  )(using A: PartialAccessor[F]) inline def getOption(s: S): Option[A] = A.getOption(self.to(s))

  /** Fallible read — the focus, or why it is not there. Available on a fallible optic (its miss
    * type is a `Conditional[E, T]`: [[ConditionalOptional]], [[ConditionalPrism]], a module optic
    * such as eo-circe's `JsonPrism`) whose carrier may miss (`PartialAccessor[F]`). One flat result
    * for the three outcomes: `Some(a)` on a hit, the [[data.Rejection]] when the read is refused (a
    * strict miss, or a focus that does not decode), `None` when a lenient miss passes the source
    * through. A hit allocates only the `Some`; a refusal returns the miss's own rejection.
    *
    * @group Operations
    */
  extension [S, E, T, A, B, F[_, _]](
      self: Optic[S, Conditional[E, T], A, B, F]
  )(using pa: PartialAccessor[F])

    def read(s: S): Conditional[E, Option[A]] =
      self match
        case o: Optional[S, Conditional[E, T], A, B] @unchecked      => readEither(o.getOrModify(s))
        case p: MendTearPrism[S, Conditional[E, T], A, B] @unchecked => readEither(p.tear(s))
        case _                                                       =>
          val fa = self.to(s)
          pa.getOption(fa) match
            case hit: Some[A] => hit
            // A miss holds no focus, so the same value is a miss of any focus type.
            case None =>
              Conditional.rebuildWith(self.from(fa.asInstanceOf[F[self.X, B]]))(_ => None)

  /** `read` from a read that already split hit from miss (`getOrModify` / `tear`). */
  private inline def readEither[E, T, A](
      e: Either[Conditional[E, T], A]
  ): Conditional[E, Option[A]] =
    e match
      case Right(a) => Some(a)
      case Left(t)  => Conditional.rebuildWith(t)(_ => None)

  /** Build the "no context" reverse — takes a fresh `B` and produces the corresponding `T`.
    * Available when the carrier has a `ReverseAccessor[F]` instance (today: `Either` and `Direct`).
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _]](
      self: Optic[S, T, A, B, F]
  )(using ra: ReverseAccessor[F])
    inline def reverseGet(b: B): T = self.from(ra.reverseGet(b))

    /** ANY reversible outer ∘ build-only inner — only the two BUILD sides matter, so the composite
      * collapses to a [[Review]] (`reverseGet ∘ reverseGet`), the build-direction mirror of the
      * read-only `andThen` collapse.
      */
    inline def andThen[D](o: Review[B, D]): Review[T, D] =
      Review(d => reverseGet(o.reverseGet(d)))

    /** ANY reversible outer ∘ build-only-many inner — the inner [[Unfold]] assembles the focus `B`
      * from a layer `F[D]`, and this optic's build half re-homes it to `T`, so the composite is an
      * `Unfold[T, D, F]` (`reverseGet ∘ embed`). The many-rung mirror of the `andThen(Review)`
      * overload above; fires for Iso / Prism outers (`Review` outers resolve to the fused
      * [[Review.andThen]] member first).
      */
    inline def andThen[G[_], D](o: Unfold[B, D, G]): Unfold[T, D, G] =
      o.into(b => reverseGet(b))

    /** The build half alone as a concrete [[Review]] — the write-direction dual of [[readOnly]]. */
    inline def writeOnly: Review[T, B] =
      Review(reverseGet)

  /** Flip the direction of an optic — only defined when the carrier admits both `Accessor[F]` and
    * `ReverseAccessor[F]` (i.e. iso-shaped carriers).
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _]](
      self: Optic[S, T, A, B, F]
  )(using A: Accessor[F], RA: ReverseAccessor[F])

    def reverse: Optic[B, A, T, S, F] =
      new Optic[B, A, T, S, F]:
        type X = self.X
        def to(b: B): F[X, T] = RA.reverseGet(self.from(RA.reverseGet(b)))
        def from(fs: F[X, S]): A = A.get(self.to(A.get(fs)))

    @targetName("crossMorphed")
    inline def cross[G[_, _], C, D](o: Optic[T, S, C, D, G])(using
        m: Morph[F, G]
    ): Optic[B, A, C, D, m.Out] =
      m.morphSelf(reverse).andThen(m.morphO(o))

  /** Modify (`A => B`) or replace (by constant `B`) the focus in-place. Available for every carrier
    * with a `ForgetfulFunctor[F]` instance — i.e. every current optic family.
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _]](
      self: Optic[S, T, A, B, F]
  )(using FF: ForgetfulFunctor[F])

    inline def modify(f: A => B): S => T =
      s => self.from(FF.map(self.to(s), f))

    inline def replace(b: B): S => T =
      s => self.from(FF.map(self.to(s), _ => b))

    /** ANY writable outer ∘ write-only inner — the inner cannot be read, so the composite is
      * write-only too: a [[Modify]] running `modify(o.modify(f))`.
      */
    inline def andThen[C, D](o: Modify[A, B, C, D]): Modify[S, T, C, D] =
      Modify(f => modify(o.modify(f)))

  /** Overwrite a `T`-shaped value at the focus — available when the carrier can witness `T => F[X,
    * B]` (e.g. `Direct`, where `F[X, B] = B`). [[transfer]] lifts a `C => B` into this same shape
    * with an extra `C` argument.
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _]](
      o: Optic[S, T, A, B, F]
  )(using FF: ForgetfulFunctor[F], ev: T => F[o.X, B])

    inline def place(b: B): T => T =
      t => o.from(FF.map(ev(t), _ => b))

    inline def transfer[C](f: C => B): T => C => T =
      t => c => place(f(c))(t)

  /** Generalised [[place]]: transform a `D` at the focus via `D => B` rather than replacing
    * unconditionally.
    *
    * @group Operations
    */
  extension [S, T, A, B, D, F[_, _]](
      o: Optic[S, T, A, B, F]
  )(using FF: ForgetfulFunctor[F], ev: T => F[o.X, D])

    inline def transform(f: D => B): T => T =
      t => o.from(FF.map(ev(t), f))

  /** Construct a `T` directly from an `A`, running `f: A => B` at the focus — available for
    * carriers with a `ForgetfulApplicative[F]` instance (today: `Direct`).
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _]](
      o: Optic[S, T, A, B, F]
  )(using FF: ForgetfulApplicative[F])

    inline def put(f: A => B): A => T =
      a => o.from(FF.pure[o.X, B](f(a)))

  /** Effectful modify — generalises [[modify]] to `A => G[B]`. The carrier's single
    * `ForgetfulTraverse[F, C]` instance fixes the gate `C` (`Functor` for a Lens, `Invariant` for
    * an Iso, `Applicative` for a Prism / Optional / Traversal, `Distributive` for a Modify), and
    * `G` must satisfy it; `Functor[G]` is needed for the write-back `map`. The gate is
    * contravariant, so an `Applicative` effect serves every carrier.
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _], C[_[_]]](
      o: Optic[S, T, A, B, F]
  )(using FT: ForgetfulTraverse[F, C])

    inline def modifyF[G[_]](f: A => G[B])(using G: C[G] & Functor[G]): S => G[T] =
      s => FT.traverse(o.to(s), f)(using G).map(o.from)

  /** `foldMap` over the focus — the primary consumption path for [[Fold]] and any other carrier
    * with a `ForgetfulFold[F]` instance. Combines every focus through `Monoid[M]`.
    *
    * @group Operations
    */
  extension [S, T, A, B, F[_, _]](
      o: Optic[S, T, A, B, F]
  )(using FF: ForgetfulFold[F])

    inline def foldMap[M: Monoid](f: A => M): S => M =
      s => FF.foldMap(f, o.to(s))

    /** Every focus, in traversal order — the raw-optic alias of `CanFold.foci`, i.e.
      * `foldMap(List(_))(s)`. Exactly one element for a Lens / Iso / Getter, at most one for a
      * Prism / Optional (empty on a miss), every visited focus for a Traversal or Fold, so
      * `Traversal.each[List, Int].all(xs) == xs`.
      *
      * @group Operations
      */
    inline def all(s: S): List[A] =
      FF.foldMap[o.X, A, List[A]](List(_), o.to(s))

    /** First focus visible through the optic, if any. Available on any carrier admitting
      * `ForgetfulFold[F]` — `Forget[F]` (Fold), `MultiFocus[F]` (Traversal), `Affine` (Optional /
      * AffineFold), `Either` (Prism), `Tuple2` (Lens). For 0-or-1-focus carriers this is the same
      * Option you'd get from `.getOption`; for multi-focus carriers it picks the first focus the
      * underlying `Foldable` enumerates.
      *
      * Implemented via `foldMap` under a custom "first-`Some`" `Monoid[Option[A]]` — the same shape
      * Monocle's `Fold.headOption` uses. The custom monoid short-circuits via `_.orElse(_)`, so on
      * a `Foldable[F]` whose `foldMap` is itself short-circuit-aware (e.g. `LazyList`) the walk
      * stops at the first focus.
      *
      * @group Operations
      */
    def headOption(s: S): Option[A] =
      o.foldMap[Option[A]](a => Some(a))(using
        Monoid.instance[Option[A]](None, (l, r) => l.orElse(r))
      )(s)

    /** Number of foci visible through the optic. O(n) in the focus count via `Foldable.foldMap`
      * under `Monoid[Int]`. Distinct from `Foldable.size` only in that it routes through the
      * carrier's `ForgetfulFold[F]` — same end result, available wherever `foldMap` is.
      *
      * @group Operations
      */
    def length(s: S): Int =
      o.foldMap[Int](_ => 1)(using Monoid[Int])(s)

    /** True iff at least one focus satisfies `p`. Short-circuits on the first hit when the
      * carrier's `ForgetfulFold[F]` is short-circuit-aware. The default `Monoid[Boolean]` cats
      * exposes is conjunction (`&&`); we instantiate a disjunction monoid inline so a single match
      * can win without consulting the rest.
      *
      * @group Operations
      */
    def exists(p: A => Boolean)(s: S): Boolean =
      o.foldMap[Boolean](p)(using Monoid.instance[Boolean](false, _ || _))(s)
