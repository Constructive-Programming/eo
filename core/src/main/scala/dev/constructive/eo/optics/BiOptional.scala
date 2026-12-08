package dev.constructive.eo
package optics

import cats.{Applicative, Functor, Monoid}

import data.{Affine, BiAffine, Snd, Written}

/** A fallible single-focus optic over the [[data.BiAffine]] carrier: a [[FallibleOptional]] whose
  * results are `Written[E, _]`. Three read states — missing (a miss, settled by the optic's
  * [[data.MissMode]]), unreadable (the focus is there but does not read: `modify` refuses with the
  * read failure in either mode, a whole-focus `replace` overwrites it) and readable (a hit).
  * Because the focus side is also `Written`, an inner fallible optic's result type is the outer's
  * write type, so two fallible optics chain through the fused [[FallibleOptional.andThen]].
  */
type BiOptional[S, A, E] = FallibleOptional[S, Written[E, S], A, Written[E, A]]

/** Constructors for [[BiOptional]]. */
object BiOptional:

  /** What a [[BiOptional.apply]] read returns: a [[data.BiAffine]] whose rebuild context is the
    * source itself. Build one with [[hit]], [[miss]] or [[unreadable]].
    */
  type Read[S, A, E] = BiAffine[(Written[E, S], S), A]

  /** What a [[BiOptional.apply]] write is: the new source, or a refusal. */
  type Write[S, A, E] = (S, A) => Written[E, S]

  /** The focus `a` read from `s`. */
  def hit[S, A, E](s: S, a: A): Read[S, A, E] = new BiAffine.Hit[(Written[E, S], S), A](s, a)

  /** No focus: `passThrough` is what every write returns — the source when lenient, a rejection
    * when strict.
    */
  def miss[S, E](passThrough: Written[E, S]): Read[S, Nothing, E] =
    new BiAffine.Miss[(Written[E, S], S)](passThrough)

  /** The focus is addressed in `s` but does not read: a `modify` refuses with `failure`, a
    * `replace` still writes.
    */
  def unreadable[S, E](s: S, failure: E): Read[S, Nothing, E] =
    new BiAffine.Unreadable[(Written[E, S], S)](s, Written.reject(failure))

  /** A fallible optic from a three-way `read` and a `write` that may refuse. A focus that is
    * already a rejection is never written: it is returned as is ([[data.Written.rebuildWith]]).
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * // the head of a list of quantities: a negative head is corrupt data, a negative write refused
    * val head = BiOptional[List[Int], Int, String](
    *   {
    *     case Nil              => BiOptional.miss(Written.reject("empty"))
    *     case l @ (h :: _) if h < 0 => BiOptional.unreadable(l, s"corrupt: $h")
    *     case l @ (h :: _)     => BiOptional.hit(l, h)
    *   },
    *   (l, h) => if h < 0 then Written.reject(s"negative: $h") else h :: l.tail,
    * )
    *   }}}
    */
  def apply[S, A, E](
      read: S => Read[S, A, E],
      write: Write[S, A, E],
  ): BiOptional[S, A, E] =
    new FallibleOptional.Seam[S, Written[E, S], A, Written[E, A], S](
      read,
      (s, b) => Written.rebuildWith(b)(a => write(s, a)),
    )

/** Implementations of [[FallibleOptional]]. */
private[optics] object FallibleOptional:

  /** An optic given by its carrier read and its rebuild; `modify` / `replace` tear once through
    * them (the base class's kernels).
    */
  class Seam[S, T, A, B, M0](
      keep: S => BiAffine[(T, M0), A],
      restore: (M0, B) => T,
  ) extends FallibleOptional[S, T, A, B]:
    type M = M0
    def to(s: S): BiAffine[X, A] = keep(s)
    def rebuild(m: M0, b: B): T = restore(m, b)

  /** Any Affine-carrier optic seen as a fallible one ([[SingleFocus.failing]],
    * [[Optional.failing]]): reads unchanged (never unreadable), a miss passes `o`'s own `T` through
    * (`o.from` of the miss, now a `Written[E, T]`), and the write refuses a focus that is already a
    * rejection. The intermediate is `o`'s hit context. `modify` / `replace` read `o` directly, so
    * they allocate what `o` does; `to` re-wraps `o`'s carrier value in a [[data.BiAffine]] one.
    */
  def lift[S, T, A, B, E](o: Optic[S, T, A, B, Affine]) =
    type K = (Written[E, T], Snd[o.X])
    def restore(m: Snd[o.X], b: Written[E, B]): Written[E, T] =
      Written.rebuildWith(b)(v => o.from(new Affine.Hit[o.X, B](m, v)))
    new Fused[S, Written[E, T], A, Written[E, B], Snd[o.X]](
      write = (s, f) =>
        o.to(s) match
          case m: Affine.Miss[o.X]   => o.from(m)
          case h: Affine.Hit[o.X, A] => restore(h.snd, f(h.b)),
      put = (s, b) =>
        o.to(s) match
          case h: Affine.Hit[o.X, A] => restore(h.snd, b)
          case m: Affine.Miss[o.X]   => o.from(m),
      restore = restore,
      keep = s =>
        o.to(s) match
          case h: Affine.Hit[o.X, A] => new BiAffine.Hit[K, A](h.snd, h.b)
          case m: Affine.Miss[o.X]   => new BiAffine.Miss[K](o.from(m)),
    )

  /** A fused composition: every operation supplied by [[FallibleOptional.andThen]], each tearing
    * the source once.
    */
  final class Fused[S, T, A, B, M0](
      write: (S, A => B) => T,
      put: (S, B) => T,
      restore: (M0, B) => T,
      keep: S => BiAffine[(T, M0), A],
  ) extends Seam[S, T, A, B, M0](keep, restore):
    override def modifyAt(s: S, f: A => B): T = write(s, f)
    override def placeAt(s: S, b: B): T = put(s, b)

/** The fallible single-focus optic over [[data.BiAffine]] — [[Optional]]'s shape with a third read
  * state. Every operation tears the source ONCE: [[modify]] rebuilds a hit and returns a miss's or
  * an unreadable focus's pass-through value (the read failure, so a `modify` never passes corrupt
  * data through silently); `replace` rebuilds a hit or an unreadable focus from the context the
  * read kept ([[M]]), without reading the old focus.
  *
  * Write semantics per read state:
  *
  * | read       | `modify(f)`             | `replace(b)`            |
  * |:-----------|:------------------------|:------------------------|
  * | miss       | the miss's pass-through | the miss's pass-through |
  * | unreadable | the read failure        | rebuilt with `b`        |
  * | hit        | rebuilt with `f(a)`     | rebuilt with `b`        |
  *
  * Usually seen as [[BiOptional]]; built with [[BiOptional.apply]], `Optional.fallible`, or lifted
  * from a total / partial optic with `.failing`.
  */
sealed abstract class FallibleOptional[S, T, A, B]
    extends SingleFocus[S, T, A, B, BiAffine, Applicative],
      CanGetOption[S, A]:

  /** What a hit or an unreadable focus keeps for the write. */
  type M
  type X = (T, M)

  /** The carrier read: a hit or an unreadable focus keeps its intermediate beside it. */
  def to(s: S): BiAffine[X, A]

  /** Write `b` back from what the read kept — never re-reads `S`. */
  def rebuild(m: M, b: B): T

  /** One tear, then rebuild a hit; a miss or unreadable focus returns its pass-through value. */
  def modifyAt(s: S, f: A => B): T = to(s).foldHit(identity, (m, a) => rebuild(m, f(a)))

  /** One tear, then rebuild a hit or an unreadable focus with `b`; a miss passes through. */
  def placeAt(s: S, b: B): T = to(s).foldAddress(identity, rebuild(_, b))

  inline def modify(f: A => B): S => T = s => modifyAt(s, f)

  override inline def replace(b: B): S => T = s => placeAt(s, b)

  /** Effectful modify: a hit maps the rebuild over the effect, otherwise the pass-through is
    * `pure`.
    */
  def modifyF[G[_]](f: A => G[B])(using G: Applicative[G] & Functor[G]): S => G[T] =
    s => to(s).foldHit(G.pure, (m, a) => G.map(f(a))(rebuild(m, _)))

  final def from(a: BiAffine[X, B]): T = a.foldHit(identity, rebuild)

  /** `Some` on a hit; `None` on a miss or an unreadable focus. */
  def getOption(s: S): Option[A] = to(s).foldHit(_ => None, (_, a) => Some(a))

  override def foldMap[F](f: A => F)(s: S)(using F: Monoid[F]): F =
    to(s).foldHit(_ => F.empty, (_, a) => f(a))

  /** Fused `andThen` of two fallible optics: one outer read, the inner read on its hit.
    *
    *   - outer miss → miss; outer unreadable → unreadable, whose `replace` refuses with the outer
    *     read failure (there is no inner source to write into);
    *   - outer hit, inner miss → miss, the inner pass-through written back through the outer;
    *   - outer hit, inner unreadable → unreadable, whose `replace` writes through both;
    *   - outer hit, inner hit → hit.
    *
    * The composite keeps `(outer.M, inner.M)` on a hit or inner-unreadable read, and the outer
    * `Unreadable` itself (already allocated) as the tag of an outer-unreadable one.
    */
  def andThen[C, D](inner: FallibleOptional[A, B, C, D]): FallibleOptional[S, T, C, D] =
    type M2 = BiAffine.Unreadable[X] | (M, inner.M)
    new FallibleOptional.Fused[S, T, C, D, M2](
      keep = s =>
        to(s) match
          case m: BiAffine.Miss[X]       => new BiAffine.Miss[(T, M2)](m.fst)
          case u: BiAffine.Unreadable[X] => new BiAffine.Unreadable[(T, M2)](u, u.fst)
          case h: BiAffine.Hit[X, A]     =>
            inner.to(h.b) match
              case im: BiAffine.Miss[inner.X] => new BiAffine.Miss[(T, M2)](rebuild(h.snd, im.fst))
              case iu: BiAffine.Unreadable[inner.X] =>
                new BiAffine.Unreadable[(T, M2)]((h.snd, iu.snd), rebuild(h.snd, iu.fst))
              case ih: BiAffine.Hit[inner.X, C] =>
                new BiAffine.Hit[(T, M2), C]((h.snd, ih.snd), ih.b),
      restore = (m, d) =>
        m match
          case u: BiAffine.Unreadable[X @unchecked] => u.fst
          case p: (M, inner.M) @unchecked           => rebuild(p._1, inner.rebuild(p._2, d)),
      write = (s, f) => modifyAt(s, a => inner.modifyAt(a, f)),
      put = (s, d) => modifyAt(s, a => inner.placeAt(a, d)),
    )
