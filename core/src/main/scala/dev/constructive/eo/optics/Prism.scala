package dev.constructive.eo
package optics

import cats.{Applicative, Functor}

import data.{Affine, Conditional}

/** A fallible prism: a partial read and a context-free build that can refuse — the shape of a codec
  * whose decode and encode may both fail. `getOption` reads; `reverseGet(a)` builds a source from
  * `a` alone, or is a rejection. The carrier is still `Either`: a failing rebuild lives in the
  * result type `Conditional[E, S]`, never in the carrier. Because the focus side is also
  * `Conditional`, it chains through the ordinary fused prism / optional compositions with other
  * fallible optics.
  *
  * No round trip is assumed: `getOption(reverseGet(a))` need not be `Some(a)`.
  *
  * '''Writing where the focus does not read.''' `replace` is a partial put: it writes only where
  * the focus reads. To overwrite the place a prism looks at, whatever is there, build first and
  * write with the optic that addresses it: `path.replace(codec.reverseGet(a))(s)` — a refused build
  * is a rejected focus, which `path` returns as is.
  */
type ConditionalPrism[S, E, A] = MendTearPrism[S, Conditional[E, S], A, Conditional[E, A]]

/** Constructors for `Prism` — the partial single-focus optic, backed by `Either`. "A `Prism[S, A]`"
  * is prose shorthand for `Optic[S, S, A, A, Either]`: there is deliberately NO `type Prism[S, A]`
  * alias to ascribe (`Prism` is only this constructor object) — TWO concrete classes back the
  * family ([[MendTearPrism]], and [[PickMendPrism]] from [[optional]] / [[pOptional]]), so an alias
  * could only name the generic `Optic`, and ascribing that would knock code off the hot, fused
  * paths (the fused compose overloads and capability mixins live on the concrete classes; contrast
  * [[Iso]], whose single concrete class does get an alias). Leave `val`s un-ascribed and let
  * consuming signatures demand a capability (`CanGetOption[S, A]`, `CanReverseGet[S, A]`, …)
  * instead. A prism encodes a branch of a sum type: `getOption(s)` succeeds when `s` matches,
  * `reverseGet(a)` lifts back. The `eo-generics` module's `prism[S, A]` macro derives prisms on
  * enums / sealed traits / union types.
  *
  * '''Miss semantics (normative).''' A write through a missed prism is a silent identity
  * pass-through: `modify(f)(s)` and `replace(b)(s)` return `s` unchanged (`f` is never invoked),
  * and `foldMap` folds zero foci (returns `Monoid.empty`). No error, no signal. When hit-ness
  * matters, probe with `.getOption` first.
  */
object Prism:

  /** Construct a fallible prism ([[ConditionalPrism]]): `getOrModify` reads (`Left` = what a write
    * returns when there is no focus: the source itself, or a rejection saying why it did not read)
    * and `build` makes a source from a focus alone, possibly refusing. A focus that is already a
    * rejection is never built: it is returned as is ([[data.Conditional.rebuildWith]]).
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * // a port number in a string: reading can fail, and so can building
    * val port = Prism.conditional[String, String, Int](
    *   s => s.toIntOption.toRight(Conditional.reject(s"not a number: $s")),
    *   n => if n < 0 || n > 65535 then Conditional.reject(s"out of range: $n") else n.toString,
    * )
    *   }}}
    */
  def conditional[S, E, A](
      getOrModify: S => Either[Conditional[E, S], A],
      build: A => Conditional[E, S],
  ): ConditionalPrism[S, E, A] =
    new MendTearPrism(getOrModify, b => Conditional.rebuildWith(b)(build))

  /** Monomorphic constructor (`S = T`, `A = B`). `getOrModify` returns `Right(a)` on match and
    * `Left(s)` on miss.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * enum Shape:
    *   case Circle(r: Double)
    *   case Square(s: Double)
    *
    * val circleP = Prism[Shape, Shape.Circle](
    *   { case c: Shape.Circle => Right(c); case other => Left(other) },
    *   identity,
    * )
    *   }}}
    */
  def apply[S, A](
      getOrModify: S => Either[S, A],
      reverseGet: A => S,
  ) =
    pPrism(getOrModify, reverseGet)

  /** Polymorphic constructor — allows the miss branch to produce a different `T`. For
    * refinement-style conversions; most code wants [[apply]].
    *
    * @group Constructors
    */
  def pPrism[S, T, A, B](
      getOrModify: S => Either[T, A],
      reverseGet: B => T,
  ) =
    MendTearPrism(getOrModify, reverseGet)

  /** `Option`-shaped constructor — returns a [[PickMendPrism]] whose fused extensions avoid the
    * intermediate `Either` the generic constructor must build. Prefer when the projection is
    * already `S => Option[A]`.
    *
    * @group Constructors
    */
  def optional[S, A](getOption: S => Option[A], reverseGet: A => S) =
    PickMendPrism[S, A, A](getOption, reverseGet)

  /** Polymorphic counterpart to [[optional]] — type change on write.
    *
    * @group Constructors
    */
  def pOptional[S, A, B](getOption: S => Option[A], reverseGet: B => S) =
    PickMendPrism[S, A, B](getOption, reverseGet)

/** Concrete Optic subclass storing `tear` (`getOrModify`) and `mend` (`reverseGet`) directly. The
  * fused-`andThen` overloads pattern-match once and skip the generic `AssociativeFunctor[Either]`
  * round-trip. All `Prism.*` constructors return this type.
  */
final class MendTearPrism[S, T, A, B](
    val tear: S => Either[T, A],
    val mend: B => T,
) extends SingleFocus[S, T, A, B, Either, Applicative],
      CanGetOption[S, A],
      CanReverseGet[T, B]:
  type X = T

  /** `.conditional[E]` implied (see [[SingleFocus]]): the fused `andThen(Optional)` below, on this
    * prism writing `Conditional[E, T]` — same `tear`, a rejected focus is returned as is.
    */
  private[optics] def fallibleThen[C, D, E](inner: Optional[A, Conditional[E, B], C, D]) =
    new MendTearPrism(tear, Optional.refusing[E, B, T](mend)).andThen(inner)

  def to(s: S): Either[T, A] = tear(s)

  def from(e: Either[T, B]): T =
    e match
      case Right(b) => mend(b)
      case Left(t)  => t

  inline def modify(f: A => B): S => T =
    s =>
      tear(s) match
        case Right(a) => mend(f(a))
        case Left(t)  => t

  /** Fused effectful modify: a hit maps `mend` over the effect, a miss is `pure` of the untouched
    * `T`.
    */
  def modifyF[G[_]](f: A => G[B])(using G: Applicative[G] & Functor[G]): S => G[T] =
    s =>
      tear(s) match
        case Right(a) => G.map(f(a))(mend)
        case Left(t)  => G.pure(t)

  override inline def replace(b: B): S => T =
    s =>
      tear(s) match
        case Right(_) => mend(b)
        case Left(t)  => t

  inline def getOption(s: S): Option[A] = tear(s).toOption
  inline def reverseGet(b: B): T = mend(b)

  /** Pre-compose the tear's source: read from an `S1` that `f` turns into this prism's `S`. One
    * half of the contravariant (input-side) mapping pair — `T` and `A` stay fixed (map those by
    * composing an outer / inner iso instead). Returns the concrete `MendTearPrism` — unlike
    * `Optic.outerProfunctor` / `innerProfunctor`, whose `dimap` erases to an anonymous `Optic` and
    * drops the fused-compose / capability surface. Sibling: [[mendFrom]].
    */
  def tearFrom[S1](f: S1 => S): MendTearPrism[S1, T, A, B] =
    new MendTearPrism(f.andThen(tear), mend)

  /** Pre-compose the mend's focus: write back a `B1` that `g` turns into this prism's `B`. The
    * other half of the input-side mapping pair — see [[tearFrom]].
    */
  def mendFrom[B1](g: B1 => B): MendTearPrism[S, T, A, B1] =
    new MendTearPrism(tear, g.andThen(mend))

  /** One outer `tear`: how every fused composition with this prism outside starts. `inline`, with
    * `inline` branches, so each call site expands to the match.
    */
  private[optics] inline def onTear[R](s: S)(inline miss: T => R)(inline hit: A => R): R =
    tear(s) match
      case Right(a) => hit(a)
      case Left(t)  => miss(t)

  /** [[onTear]] as a fused composite's `modify`: a hit runs the inner's own `modifyAt` and writes
    * the result back through `mend`, a miss passes the outer's leftover through.
    */
  private[optics] inline def modifyThrough[C, D](
      inline innerModifyAt: (A, C => D) => B
  ): (S, C => D) => T =
    (s, f) => onTear(s)(identity)(a => mend(innerModifyAt(a, f)))

  /** [[onTear]] as a fused composite's carrier read: a miss keeps the outer's leftover. */
  private[optics] inline def toTear[M, C](s: S)(
      inline hit: A => Affine[(T, M), C]
  ): Affine[(T, M), C] =
    onTear[Affine[(T, M), C]](s)(new Affine.Miss(_))(hit)

  /** [[onTear]] for the composite's read: a miss re-uses the outer's own `Left`, allocating none.
    */
  private[optics] inline def readTear[C](s: S)(inline hit: A => Either[T, C]): Either[T, C] =
    tear(s) match
      case l @ Left(_) => l.widenRight[C]
      case Right(a)    => hit(a)

  /** Shared kernel for `MendTearPrism` ∘ Either-carrier composition. Outer-miss short-circuits;
    * outer-hit threads through `innerTear` (read) and `innerMend` (write). `inline` so the call
    * site allocates the same single `MendTearPrism` a hand-fused compose would.
    */
  private inline def fuseToMendTear[C, D](
      innerTear: A => Either[T, C],
      innerMend: D => B,
  ): MendTearPrism[S, T, C, D] =
    new MendTearPrism(
      tear = s => readTear(s)(innerTear),
      mend = d => mend(innerMend(d)),
    )

  // The fused `andThen` matrix: one overload per inner optic, each a carrier-specific kernel.
  // Measured against the generic `AssociativeFunctor` / `Morph` route (AndThenBench, see the 2.0
  // CHANGELOG): never more B/op per call, and only they keep a chain in concrete classes — the
  // generic route allocates per level (lens∘lens depth 6: 528 vs 120 B/op).
  /** Fused `Prism.andThen(Prism)` — composed tear + `mend = outer.mend ∘ inner.mend`, no nested
    * Either wrappers. Picked when both sides are statically `MendTearPrism`. `inline`, and over the
    * two prisms' functions rather than the prisms, for the reasons given on [[Getter.andThen]].
    */
  inline def andThen[C, D](inner: MendTearPrism[A, B, C, D]): MendTearPrism[S, T, C, D] =
    val outerTear = tear
    val outerMend = mend
    val innerTear = inner.tear
    val innerMend = inner.mend
    new MendTearPrism(
      tear = s =>
        outerTear(s) match
          case l @ Left(_) => l.widenRight[C]
          case Right(a)    => Optional.liftMiss(innerTear(a))(outerMend),
      mend = d => outerMend(innerMend(d)),
    )

  /** Fused `Prism.andThen(Iso)` — collapses the iso into the prism. Skips
    * `Composer[Direct, Either]`.
    */
  def andThen[C, D](inner: BijectionIso[A, B, C, D]): MendTearPrism[S, T, C, D] =
    fuseToMendTear(
      innerTear = a => Right(inner.get(a)),
      innerMend = d => inner.reverseGet(d),
    )

  /** Fused `MendTearPrism.andThen(PickMendPrism)` — outer mono in focus; produces the more general
    * `MendTearPrism` shape (PickMendPrism's `T = S` invariant doesn't survive composition).
    */
  def andThen[C, D](inner: PickMendPrism[A, C, D])(using ev: A =:= B): MendTearPrism[S, T, C, D] =
    fuseToMendTear(
      innerTear = a => Optional.pickOr(inner.pick(a))(mend(ev(a))),
      innerMend = d => ev(inner.mend(d)),
    )

  /** Fused `Prism.andThen(Lens)` — prism may miss, lens focuses on hit. Result is `Optional`. */
  def andThen[C, D](inner: PLens[A, B, C, D]): Optional[S, T, C, D] =
    Optional.composed(
      read = s => tear(s).map(inner.get),
      write = modifyThrough(inner.modifyAt),
      keep = s => toTear(s)(a => new Affine.Hit(a, inner.get(a))),
      restore = (a, d) => mend(inner.enplace(a, d)),
    )

  /** Fused `Prism.andThen(Optional)` — nested partial focuses. */
  def andThen[C, D](inner: Optional[A, B, C, D]): Optional[S, T, C, D] =
    Optional.composed(
      read = s => readTear(s)(a => Optional.liftMiss(inner.getOrModify(a))(mend)),
      write = modifyThrough(inner.modifyAt),
      keep = s => toTear(s)(Optional.liftThrough(inner, _)(mend)),
      restore = (mi, d) => mend(inner.rebuild(mi, d)),
    )

/** Concrete Optic subclass for the `Option`-shaped Prism (`Prism.optional` / `Prism.pOptional`).
  * Stores `pick` and `mend` directly; the fused extensions pattern-match on `Option` so the hot
  * path never builds the intermediate `Either[S, A]` the generic `MendTearPrism` would.
  */
final class PickMendPrism[S, A, B](
    val pick: S => Option[A],
    val mend: B => S,
) extends SingleFocus[S, S, A, B, Either, Applicative],
      CanGetOption[S, A],
      CanReverseGet[S, B]:
  type X = S

  /** `.conditional[E]` implied (see [[SingleFocus]]): the fused `andThen(Optional)` below, writing
    * `Conditional[E, S]` — same `pick`, a rejected focus is returned as is.
    */
  private[optics] def fallibleThen[C, D, E](inner: Optional[A, Conditional[E, B], C, D]) =
    thenOptional[Conditional[E, B], Conditional[E, S], C, D](inner)(
      Conditional.rebuildWith(_)(mend)
    )

  /** One outer `pick`, the [[MendTearPrism.onTear]] twin: a miss gets the source back. `inline`,
    * with `inline` branches, so each call site expands to the match.
    */
  private[optics] inline def onPick[R](s: S)(inline miss: S => R)(inline hit: A => R): R =
    pick(s) match
      case Some(a) => hit(a)
      case None    => miss(s)

  /** [[onPick]] as a fused composite's carrier read: a miss keeps the source. */
  private[optics] inline def toPick[T2 >: S, M, C](s: S)(
      inline hit: A => Affine[(T2, M), C]
  ): Affine[(T2, M), C] =
    onPick[Affine[(T2, M), C]](s)(new Affine.Miss(_))(hit)

  def to(s: S): Either[S, A] = onPick[Either[S, A]](s)(Left(_))(Right(_))

  def from(e: Either[S, B]): S =
    e match
      case Right(b) => mend(b)
      case Left(s)  => s

  inline def modify(f: A => B): S => S = s => onPick(s)(identity)(a => mend(f(a)))

  /** Fused effectful modify: a hit maps `mend` over the effect, a miss is `pure(s)`. */
  def modifyF[G[_]](f: A => G[B])(using G: Applicative[G] & Functor[G]): S => G[S] =
    s => onPick(s)(G.pure)(a => G.map(f(a))(mend))

  override inline def replace(b: B): S => S = s => onPick(s)(identity)(_ => mend(b))

  inline def getOption(s: S): Option[A] = pick(s)
  inline def reverseGet(b: B): S = mend(b)

  // The fused `andThen` matrix: one overload per inner optic, each a carrier-specific kernel.
  // Measured against the generic `AssociativeFunctor` / `Morph` route (AndThenBench, see the 2.0
  // CHANGELOG): never more B/op per call, and only they keep a chain in concrete classes — the
  // generic route allocates per level (lens∘lens depth 6: 528 vs 120 B/op).
  /** Fused `PickMend.andThen(PickMend)` — outer mono in focus; preserves the Option-fast-path shape
    * rather than materialising an intermediate Either. `inline`, and over the two prisms' functions
    * rather than the prisms, for the reasons given on [[Getter.andThen]]. A `match`, not `flatMap`:
    * `Option.flatMap` is one body for the whole program, so its call to `innerPick` is megamorphic
    * and each level's `Some` stays on the heap.
    */
  inline def andThen[C, D](
      inner: PickMendPrism[A, C, D]
  )(using ev: A =:= B): PickMendPrism[S, C, D] =
    val outerPick = pick
    val outerMend = mend
    val innerPick = inner.pick
    val innerMend = inner.mend
    new PickMendPrism(
      pick = s =>
        outerPick(s) match
          case Some(a) => innerPick(a)
          case None    => None,
      mend = d => outerMend(ev(innerMend(d))),
    )

  /** Fused `PickMend.andThen(MendTear)` — outer mono in focus. Produces a `MendTearPrism`. */
  def andThen[C, D](inner: MendTearPrism[A, B, C, D])(using
      ev: A =:= B
  ): MendTearPrism[S, S, C, D] =
    new MendTearPrism(
      tear = s => onPick[Either[S, C]](s)(Left(_))(a => Optional.liftMiss(inner.tear(a))(mend)),
      mend = d => mend(inner.mend(d)),
    )

  /** Fused `PickMend.andThen(Iso)` — iso collapses into the PickMend's focus side. */
  def andThen[C, D](inner: BijectionIso[A, B, C, D]): PickMendPrism[S, C, D] =
    new PickMendPrism(
      pick = s => pick(s).map(inner.get),
      mend = d => mend(inner.reverseGet(d)),
    )

  /** Fused `PickMend.andThen(Optional)` — nested partial focuses with the `Option`-shaped outer
    * read; an inner miss lifts the inner's leftover through `mend`.
    */
  def andThen[C, D](inner: Optional[A, B, C, D]): Optional[S, S, C, D] =
    thenOptional[B, S, C, D](inner)(mend)

  /** The kernel of `andThen(Optional)` and [[fallibleThen]]: an outer miss passes `s` through, the
    * inner's result (its miss leftover, its write) goes back through `back`. `inline` with an
    * `inline` `back`, so each overload expands to its own matches.
    */
  private inline def thenOptional[B2, T2 >: S, C, D](inner: Optional[A, B2, C, D])(
      inline back: B2 => T2
  ): Optional[S, T2, C, D] =
    Optional.composed(
      read =
        s => onPick[Either[T2, C]](s)(Left(_))(a => Optional.liftMiss(inner.getOrModify(a))(back)),
      write = (s, f) => onPick[T2](s)(identity)(a => back(inner.modifyAt(a, f))),
      keep = s => toPick[T2, inner.M, C](s)(Optional.liftThrough(inner, _)(back)),
      restore = (mi, d) => back(inner.rebuild(mi, d)),
    )

  /** Fused `PickMend.andThen(Lens)` — the `MendTearPrism.andThen(inner: PLens)` twin: the write
    * rebuilds from the picked `A` rather than picking again.
    */
  def andThen[C, D](inner: PLens[A, B, C, D]): Optional[S, S, C, D] =
    Optional.composed(
      read = s => onPick[Either[S, C]](s)(Left(_))(a => Right(inner.get(a))),
      write = (s, f) => onPick(s)(identity)(a => mend(inner.modifyAt(a, f))),
      keep = s => toPick[S, A, C](s)(a => new Affine.Hit(a, inner.get(a))),
      restore = (a, d) => mend(inner.enplace(a, d)),
    )
