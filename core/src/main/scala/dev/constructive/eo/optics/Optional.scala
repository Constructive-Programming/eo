package dev.constructive.eo
package optics

import scala.annotation.{nowarn, publicInBinary}

import cats.{Applicative, Functor, Monoid}

import data.{Affine, Conditional, Snd}

/** A fallible single-focus optic: an [[Optional]] whose writes can be refused. The carrier is still
  * [[data.Affine]]: a strict miss is a `Miss` whose pass-through is a [[data.Rejection]], and a
  * refused write is a `rebuild` returning one. Because the focus side is also `Conditional`, an
  * inner fallible optic's result type is the outer's write type, so two fallible optics chain
  * through the ordinary fused `Optional` compositions.
  */
type ConditionalOptional[S, E, A] = Optional[S, Conditional[E, S], A, Conditional[E, A]]

/** Constructor for `Optional` — the conditionally-present single-focus optic, backed by `Affine`.
  * "An `Optional[S, A]`" is prose shorthand for `Optic[S, S, A, A, Affine]` — there is NO
  * two-parameter alias to ascribe; the concrete [[Optional]] class below always takes all four
  * parameters (`Optional[S, S, A, A]` for the monomorphic case). Ascribing the concrete class is
  * fine — that keeps code on the hot, fused paths; what would knock it off is ascribing the generic
  * `Optic[…]`, which drops the fused compose overloads and capability mixins for generic dispatch.
  * [[Optional.apply]] returns that concrete class, so leave `val`s un-ascribed (or name the
  * four-parameter class) and let consuming signatures demand a capability (`CanGetOption[S, A]`,
  * `CanModify[S, A]`, …) instead. An optional encodes a field that may or may not be there.
  * Composes freely with `Lens` via cross-carrier `.andThen` (auto-morphs through
  * `Composer[Tuple2, Affine]`).
  *
  * '''Miss semantics (normative).''' A write through a missed optional is a silent identity
  * pass-through: `modify(f)(s)` and `replace(b)(s)` return `s` unchanged (`f` is never invoked),
  * and `foldMap` folds zero foci (returns `Monoid.empty`). No error, no signal. When hit-ness
  * matters, probe with `.getOption` first.
  */
object Optional:

  /** Construct an Optional from `getOrModify` (`Right(a)` on hit, `Left(t)` on miss) and
    * `reverseGet: (S, B) => T`.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * case class Person(age: Int, name: String)
    * val adultAge = Optional[Person, Person, Int, Int](
    *   getOrModify = p => Either.cond(p.age >= 18, p.age, p),
    *   reverseGet  = { case (p, a) => p.copy(age = a) },
    * )
    *   }}}
    */
  def apply[S, T, A, B](
      getOrModify: S => Either[T, A],
      reverseGet: ((S, B)) => T,
  ): Optional[S, T, A, B] =
    new Optional.FromFunctions[S, T, A, B](getOrModify, (s, b) => reverseGet((s, b)))

  /** Construct a fallible Optional ([[ConditionalOptional]]): `getOrModify` reads (`Left` = the
    * miss's pass-through, the source itself when lenient or a rejection when strict) and `write`
    * builds, possibly refusing. A focus that is already a rejection is never written: it is
    * returned as is ([[data.Conditional.rebuildWith]]).
    *
    * @group Constructors
    */
  def conditional[S, E, A](
      getOrModify: S => Either[Conditional[E, S], A],
      write: (S, A) => Conditional[E, S],
  ): ConditionalOptional[S, E, A] =
    new Optional.FromFunctions[S, Conditional[E, S], A, Conditional[E, A]](
      getOrModify,
      (s, b) => Conditional.rebuildWith(b)(a => write(s, a)),
    )

  /** Any Affine-carrier optic seen as a fallible one ([[SingleFocus.conditional]],
    * [[Optional.conditional]]): reads unchanged, a miss passes its `T` through (now a
    * `Conditional[E, T]`), and the write refuses a focus that is already a rejection. `to` re-uses
    * `o`'s carrier value as is — Affine's leftover is `(T, M)` for every shipped Affine optic and
    * `T <: Conditional[E, T]` erases to the same object — so the lift allocates nothing on the
    * read.
    */
  final private[optics] class Lifted[S, T, A, B, E](o: Optic[S, T, A, B, Affine])
      extends Optional[S, Conditional[E, T], A, Conditional[E, B]]:
    type M = Any

    def to(s: S): Affine[X, A] = o.to(s).asInstanceOf[Affine[X, A]]

    def getOrModify(s: S): Either[Conditional[E, T], A] =
      to(s) match
        case h: Affine.Hit[X, A] => Right(h.b)
        case m: Affine.Miss[X]   => Left(m.fst)

    def rebuild(m: Any, b: Conditional[E, B]): Conditional[E, T] =
      Conditional.rebuildWith(b)(v => o.from(new Affine.Hit[o.X, B](m.asInstanceOf[Snd[o.X]], v)))

  /** Any `Affine`-carrier optic (a module prism such as eo-circe's `JsonPrism`) as an [[Optional]],
    * so the fused `andThen(Optional)` overloads serve it: every operation is one `o.to`, a hit
    * writes back through `o.from`, and a miss hands `o.from` its own `Miss` for the pass-through.
    * Only the carrier read `to` re-wraps `o`'s result; `getOrModify` and `modifyAt` build nothing
    * beyond what `o` builds.
    */
  final private[optics] class OfAffine[S, T, A, B](val o: Optic[S, T, A, B, Affine])
      extends Optional[S, T, A, B]:
    type M = Snd[o.X]

    /** One `o.to`: a miss hands `o.from` its own `Miss`, a hit its intermediate and focus. */
    private inline def read[R](s: S)(inline miss: T => R)(inline hit: (M, A) => R): R =
      o.to(s) match
        case h: Affine.Hit[o.X, A] => hit(h.snd, h.b)
        case m: Affine.Miss[o.X]   => miss(o.from(m))

    def getOrModify(s: S): Either[T, A] = read(s)(Left(_))((_, a) => Right(a))
    def to(s: S): Affine[X, A] = read(s)(new Affine.Miss[X](_))(new Affine.Hit[X, A](_, _))
    def rebuild(m: M, b: B): T = o.from(new Affine.Hit[o.X, B](m, b))
    override def modifyAt(s: S, f: A => B): T = read(s)(identity)((m, a) => rebuild(m, f(a)))

  /** A total optic's write-back `back`, refusing a focus that is already a rejection: the write of
    * the fallible lift each `fallibleThen` builds (`Conditional.rebuildWith`).
    */
  private[optics] def refusing[E, B, T](back: B => T): Conditional[E, B] => Conditional[E, T] =
    Conditional.rebuildWith(_)(back)

  /** A prism as an [[Optional]] reading through its `tear` and writing through `mend`, so a fused
    * `andThen(Optional)` overload serves it with no carrier on its read or write path.
    */
  private[optics] def ofPrism[S, T, A, B](p: MendTearPrism[S, T, A, B]): Optional[S, T, A, B] =
    composed(
      read = p.tear,
      write = (s, f) => p.modify(f)(s),
      keep = s => tearTo(p.tear(s))(identity, ()),
      restore = (_, b) => p.mend(b),
    )

  /** Read-only Optional — `T = Unit` rules out `.modify` / `.replace`. Delegates to
    * [[AffineFold.apply]]; see [[PickFold]] for the specialised `X = (Unit, Unit)` shape and its
    * per-hit allocation savings.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * case class Person(age: Int)
    * val adultAge = Optional.readOnly(p => Option.when(p.age >= 18)(p.age))
    *   }}}
    */
  def readOnly[S, A](matches: S => Option[A]): PickFold[S, A] =
    AffineFold(matches)

  /** Filtering read-only Optional — mirror of [[Fold.select]] over a single focus.
    *
    * @group Constructors
    */
  def selectReadOnly[A](p: A => Boolean): PickFold[A, A] =
    AffineFold.select(p)

  /** [[Optional.apply]]'s optic: the user's `getOrModify` and `reverseGet`, with `M = S`. */
  final private[optics] class FromFunctions[S, T, A, B](
      read: S => Either[T, A],
      write: (S, B) => T,
  ) extends Optional[S, T, A, B]:
    type M = S

    def getOrModify(s: S): Either[T, A] = read(s)

    def to(s: S): Affine[X, A] =
      read(s) match
        case Right(a) => new Affine.Hit[X, A](s, a)
        case Left(t)  => new Affine.Miss[X](t)

    def rebuild(m: S, b: B): T = write(m, b)

    override def reverseGet(s: S, b: B): T = write(s, b)

    override def modifyAt(s: S, f: A => B): T =
      read(s) match
        case Right(a) => write(s, f(a))
        case Left(t)  => t

  /** A fused composition's optic: each operation supplied by the composing overload, every one of
    * them tearing the source once (`modify` as the two-argument [[Optional.modifyAt]] kernel).
    */
  final private[optics] class Fused[S, T, A, B, M0](
      read: S => Either[T, A],
      write: (S, A => B) => T,
      keep: S => Affine[(T, M0), A],
      restore: (M0, B) => T,
  ) extends Optional[S, T, A, B]:
    type M = M0
    def getOrModify(s: S): Either[T, A] = read(s)
    def to(s: S): Affine[X, A] = keep(s)
    def rebuild(m: M0, b: B): T = restore(m, b)
    override def modifyAt(s: S, f: A => B): T = write(s, f)

  /** An inner read's miss leftover `b`, lifted into the outer's `T` by `back`; a hit passes
    * through. The read side of every fused composition whose inner may miss. `inline` with an
    * `inline` `back`, so each call site expands to the hand-written match.
    */
  private[optics] inline def liftMiss[B, T, C](e: Either[B, C])(inline back: B => T): Either[T, C] =
    e match
      case Left(b)      => Left(back(b))
      case r @ Right(_) => r.widenLeft[T]

  /** An inner Optional's carrier read at `a`: a miss's leftover lifted into the outer's `T` by
    * `back`, a hit's intermediate kept as `keep(m)` — the `to` of every fused composition with an
    * inner Optional.
    */
  private[optics] inline def liftTo[A, B, C, D, T, M](inner: Optional[A, B, C, D], a: A)(
      inline back: B => T,
      inline keep: inner.M => M,
  ): Affine[(T, M), C] =
    inner.to(a) match
      case mi: Affine.Miss[inner.X]   => new Affine.Miss(back(mi.fst))
      case hi: Affine.Hit[inner.X, C] => new Affine.Hit(keep(hi.snd), hi.b)

  /** [[liftTo]] keeping the inner's own intermediate: the `to` of a fused composition whose outer
    * needs nothing back from its own read (an iso, a prism).
    */
  private[optics] inline def liftThrough[A, B, C, D, T](inner: Optional[A, B, C, D], a: A)(
      inline back: B => T
  ): Affine[(T, inner.M), C] =
    liftTo(inner, a)(back, identity)

  /** An inner `tear`'s result as the composite's carrier read: a miss's leftover lifted by `back`,
    * a hit kept beside `keep`. `inline`, like [[liftTo]].
    */
  private[optics] inline def tearTo[B, C, T, M](e: Either[B, C])(
      inline back: B => T,
      inline keep: M,
  ): Affine[(T, M), C] =
    e match
      case Left(b)  => new Affine.Miss(back(b))
      case Right(c) => new Affine.Hit(keep, c)

  /** An inner `pick`'s result as the composite's read: a miss writes `miss` back. */
  private[optics] inline def pickOr[C, T](o: Option[C])(inline miss: T): Either[T, C] =
    o match
      case Some(c) => Right(c)
      case None    => Left(miss)

  /** An inner `pick`'s result as the composite's carrier read: a miss writes `miss` back, a hit is
    * kept beside `keep`.
    */
  private[optics] inline def pickTo[C, T, M](
      o: Option[C]
  )(inline miss: T, inline keep: M): Affine[(T, M), C] =
    o match
      case Some(c) => new Affine.Hit(keep, c)
      case None    => new Affine.Miss(miss)

  /** A fused composition from its four operations as closures (see `Fused`). No code here calls it
    * any more: the `andThen(Optional)` calls inlined by code compiled against 2.0 / 2.1 do.
    */
  private[optics] def fused[S, T, A, B, M0](
      getOrModify: S => Either[T, A],
      modify: (S, A => B) => T,
      to: S => Affine[(T, M0), A],
      rebuild: (M0, B) => T,
  ): Optional[S, T, A, B] =
    new Fused(getOrModify, modify, to, rebuild)

  /** What [[composed]] extends: an [[Optional]] with its intermediate fixed. Public only for the
    * subclasses `andThen(Optional)` writes at its call sites.
    */
  abstract class Composed[S, T, A, B, M0] @publicInBinary private[optics] ()
      extends Optional[S, T, A, B]:
    type M = M0

  /** Build a fused composition from its four single-tear operations, as a class of its own per
    * composing overload: each lambda is `inline`, so it becomes the method's body. Holding them as
    * closures instead cost every level two or three more frames of C2's `MaxInlineLevel` (15); past
    * it the constructors stop inlining and the read's temporaries (`Right`, the closures) reach the
    * heap (`OptionalBench.eoModify_firstQty`: 160 B/op against 104 by hand).
    */
  @nowarn("id=E197") // one class per composing overload is the point
  private[optics] inline def composed[S, T, A, B, M0](
      inline read: S => Either[T, A],
      inline write: (S, A => B) => T,
      inline keep: S => Affine[(T, M0), A],
      inline restore: (M0, B) => T,
  ): Optional[S, T, A, B] =
    new Composed[S, T, A, B, M0]:
      def getOrModify(s: S): Either[T, A] = read(s)
      def to(s: S): Affine[X, A] = keep(s)
      def rebuild(m: M0, b: B): T = restore(m, b)
      override def modifyAt(s: S, f: A => B): T = write(s, f)

/** The conditionally-present single-focus optic over the `Affine` carrier. Every operation tears
  * the source ONCE: [[getOrModify]] / [[getOption]] / [[foldMap]] read without building anything a
  * write would need, [[modify]] / `replace` tear once and rebuild from what they tore, and the
  * carrier pair [[to]] / [[from]] keeps what the read computed — the existential intermediate [[M]]
  * — so a generic write through `to` / `from` never tears `S` a second time either.
  *
  * The implementations are all private, and each keeps that rule — no write re-reads `S`:
  *
  *   - `FromFunctions`, built by [[Optional.apply]] (hand-written `getOrModify` + `reverseGet`) and
  *     [[Optional.conditional]] (the same, with a write that may refuse): `M = S`, the source is
  *     all the user's write needs.
  *   - `Composed`, built only by the private `Optional.composed`: the fused compositions
  *     (`prism.andThen(lens)`, `optional.andThen(optional)`, …), whose `M` is whatever the outer
  *     step already produced — a prism ∘ lens keeps the decoded domain value, so writing back
  *     re-uses it instead of decoding again, and a nested chain keeps a tuple of its levels'
  *     intermediates.
  *   - `Lifted`, built by `.conditional[E]`: any `Affine`-carrier optic seen as a fallible one,
  *     re-using that optic's own carrier value as `M`.
  *   - `OfAffine`: an `Affine`-carrier optic (a module prism) as the inner of a fallible `andThen`,
  *     with that optic's own intermediate as `M`.
  *
  * Fused `.andThen` overloads skip the generic `AssociativeFunctor[Affine]` round-trip whenever the
  * other side is a known concrete class.
  */
sealed abstract class Optional[S, T, A, B]
    extends SingleFocus[S, T, A, B, Affine, Applicative],
      CanGetOption[S, A]:

  /** What a hit keeps for the write: the part of the read the rebuild needs. */
  type M
  type X = (T, M)

  /** The read: `Right(a)` on a hit, `Left(t)` (the pass-through `T`) on a miss. */
  def getOrModify(s: S): Either[T, A]

  /** The carrier read: a hit keeps its intermediate `m` beside the focus, for [[rebuild]]. */
  def to(s: S): Affine[X, A]

  /** Write `b` back from what a hit kept — never re-reads `S`. */
  def rebuild(m: M, b: B): T

  /** One tear, then rebuild: the write behind [[modify]] / `replace`, taking the source directly so
    * a `modify(f)(s)` call site allocates no `S => T` closure (`modify` is `inline`). Fused
    * compositions override it with a kernel that builds no carrier at all.
    */
  def modifyAt(s: S, f: A => B): T =
    to(s) match
      case h: Affine.Hit[X, A] => rebuild(h.snd, f(h.b))
      case m: Affine.Miss[X]   => m.fst

  /** `inline`, like `GetReplaceLens.modify`: `optional.modify(f)(s)` reduces to `modifyAt(s, f)`.
    */
  inline def modify(f: A => B): S => T = s => modifyAt(s, f)

  /** Fused effectful modify: one `to`, a hit maps the rebuild over the effect, a miss is `pure`. */
  def modifyF[G[_]](f: A => G[B])(using G: Applicative[G] & Functor[G]): S => G[T] =
    s =>
      to(s) match
        case h: Affine.Hit[X, A] => G.map(f(h.b))(b => rebuild(h.snd, b))
        case m: Affine.Miss[X]   => G.pure(m.fst)

  override inline def replace(b: B): S => T = s => modifyAt(s, _ => b)

  final def from(a: Affine[X, B]): T =
    a match
      case h: Affine.Hit[X, B] => rebuild(h.snd, h.b)
      case m: Affine.Miss[X]   => m.fst

  /** Write `b` back into `s`: one tear, then [[rebuild]]; a miss passes `s`'s `T` through.
    * [[Optional.apply]]'s optics call the user's `reverseGet` directly instead.
    */
  def reverseGet(s: S, b: B): T =
    to(s) match
      case h: Affine.Hit[X, A] => rebuild(h.snd, b)
      case m: Affine.Miss[X]   => m.fst

  def getOption(s: S): Option[A] = getOrModify(s).toOption

  /** This optional as a fallible one ([[ConditionalOptional]]-shaped): same reads, a write refuses
    * a focus that is already a rejection. Compose it with fallible optics through the ordinary
    * `andThen`.
    */
  def conditional[E]: Optional[S, Conditional[E, T], A, Conditional[E, B]] =
    new Optional.Lifted[S, T, A, B, E](this)

  /** One outer read: how every fused composition with this optic outside starts. `inline`, with
    * `inline` branches, so each call site expands to the match.
    */
  private[optics] inline def foldHit[R](s: S)(inline miss: T => R)(inline hit: (M, A) => R): R =
    to(s) match
      case m: Affine.Miss[X]   => miss(m.fst)
      case h: Affine.Hit[X, A] => hit(h.snd, h.b)

  /** `foldHit` for the composite's read: a miss is its `Left`. */
  private[optics] inline def readHit[C](s: S)(inline hit: (M, A) => Either[T, C]): Either[T, C] =
    foldHit[Either[T, C]](s)(Left(_))(hit)

  /** `foldHit` for the composite's carrier read: a miss stays a miss. */
  private[optics] inline def toHit[M2, C](s: S)(
      inline hit: (M, A) => Affine[(T, M2), C]
  ): Affine[(T, M2), C] =
    foldHit[Affine[(T, M2), C]](s)(new Affine.Miss[(T, M2)](_))(hit)

  override def foldMap[F](f: A => F)(s: S)(using F: Monoid[F]): F =
    getOrModify(s) match
      case Right(a) => f(a)
      case Left(_)  => F.empty

  // The fused `andThen` matrix: one overload per inner optic, each a carrier-specific kernel.
  // Measured against the generic `AssociativeFunctor` / `Morph` route (AndThenBench, see the 2.0
  // CHANGELOG): never more B/op per call, and only they keep a chain in concrete classes — the
  // generic route allocates per level (lens∘lens depth 6: 528 vs 120 B/op).
  /** Fused `Optional.andThen(Optional)` — two partial focuses compose into another. An inner miss
    * lifts the inner's leftover back through the outer's [[rebuild]] (the outer's own intermediate,
    * not a re-read). `inline` so a deep `optional.andThen(optional)…` chain splices distinct bodies
    * per level, under C2's recursive-inline cap (see [[Getter.andThen]]).
    */
  inline def andThen[C, D](inner: Optional[A, B, C, D]): Optional[S, T, C, D] =
    val outer = this
    val next = inner
    Optional.composed(
      read = s =>
        outer.readHit(s)((m, a) => Optional.liftMiss(next.getOrModify(a))(outer.rebuild(m, _))),
      write = (s, f) => outer.modifyAt(s, a => next.modifyAt(a, f)),
      keep = s => outer.toHit(s)((m, a) => Optional.liftTo(next, a)(outer.rebuild(m, _), (m, _))),
      restore = (m, d) => outer.rebuild(m._1, next.rebuild(m._2, d)),
    )

  /** Fused `Optional.andThen(Lens)` — always-present inner inside a partial outer. Stays partial;
    * the write keeps the outer's intermediate and the outer focus the lens writes into.
    */
  def andThen[C, D](inner: PLens[A, B, C, D]): Optional[S, T, C, D] =
    Optional.composed(
      read = s => getOrModify(s).map(inner.get),
      write = (s, f) => modifyAt(s, inner.modifyAt(_, f)),
      keep = s => toHit(s)((m, a) => new Affine.Hit((m, a), inner.get(a))),
      restore = (m, d) => rebuild(m._1, inner.enplace(m._2, d)),
    )

  /** Fused `Optional.andThen(Prism)` — outer Optional's hit fed into a Prism; an inner miss lifts
    * the prism's leftover through the outer's [[rebuild]].
    */
  def andThen[C, D](inner: MendTearPrism[A, B, C, D]): Optional[S, T, C, D] =
    Optional.composed(
      read = s => readHit(s)((m, a) => Optional.liftMiss(inner.tear(a))(rebuild(m, _))),
      write = (s, f) => modifyAt(s, inner.modify(f)),
      keep = s => toHit(s)((m, a) => Optional.tearTo(inner.tear(a))(rebuild(m, _), m)),
      restore = (m, d) => rebuild(m, inner.mend(d)),
    )

  /** Fused `Optional.andThen(PickMendPrism)` — the untyped-tree kits' shape (`field("x")` then a
    * scalar prism such as `str`). Like the `MendTearPrism` overload, but the inner reads through
    * its `Option`-shaped `pick`, so no inner `Either` is built; an inner miss writes the outer
    * focus back through the outer's [[rebuild]].
    */
  def andThen[C, D](inner: PickMendPrism[A, C, D])(using ev: A =:= B): Optional[S, T, C, D] =
    Optional.composed(
      read = s => readHit(s)((m, a) => Optional.pickOr(inner.pick(a))(rebuild(m, ev(a)))),
      write = (s, f) =>
        modifyAt(
          s,
          a =>
            inner.pick(a) match
              case Some(c) => ev(inner.mend(f(c)))
              case None    => ev(a),
        ),
      keep = s => toHit(s)((m, a) => Optional.pickTo(inner.pick(a))(rebuild(m, ev(a)), m)),
      restore = (m, d) => rebuild(m, ev(inner.mend(d))),
    )

  /** Fused `Optional.andThen(Iso)` — iso is transparent; threads through the Optional's shape. */
  def andThen[C, D](inner: BijectionIso[A, B, C, D]): Optional[S, T, C, D] =
    Optional.composed(
      read = s => getOrModify(s).map(inner.get),
      write = (s, f) => modifyAt(s, a => inner.reverseGet(f(inner.get(a)))),
      keep = s => toHit(s)((m, a) => new Affine.Hit(m, inner.get(a))),
      restore = (m, d) => rebuild(m, inner.reverseGet(d)),
    )

  /** `.conditional[E]` implied (see [[SingleFocus]]), fused: an inner refusal (or strict miss) is
    * returned as is, anything else is written back through this optional's `rebuild` — the result
    * of `conditional[E].andThen(inner)`, without the lift.
    */
  private[optics] def fallibleThen[C, D, E](inner: Optional[A, Conditional[E, B], C, D]) =
    Optional.composed(
      read = s =>
        foldHit[Either[Conditional[E, T], C]](s)(Left(_))((m, a) =>
          Optional.liftMiss(inner.getOrModify(a))(Conditional.rebuildWith(_)(rebuild(m, _)))
        ),
      write = (s, f) =>
        foldHit[Conditional[E, T]](s)(identity)((m, a) =>
          Conditional.rebuildWith(inner.modifyAt(a, f))(rebuild(m, _))
        ),
      keep = s =>
        foldHit[Affine[(Conditional[E, T], (M, inner.M)), C]](s)(new Affine.Miss(_))((m, a) =>
          Optional.liftTo(inner, a)(Conditional.rebuildWith(_)(rebuild(m, _)), (m, _))
        ),
      restore = (m, d) => Conditional.rebuildWith(inner.rebuild(m._2, d))(rebuild(m._1, _)),
    )
