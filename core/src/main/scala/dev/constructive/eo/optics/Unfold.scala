package dev.constructive.eo
package optics

import cats.{Applicative, Functor}

import accessor.ReverseAccessor
import data.Forget

/** Build-only counterpart to [[Fold]] — the inhabitant of the build-only / many cell of the optic
  * lattice, exactly as [[Review]] is [[Getter]]'s build-only mirror on the total rung. `Fold` is
  * `Optic[S, Unit, A, Unit, Forget[F]]` (a real `to` reading `S => F[A]`, vestigial `from`);
  * `Unfold` is the across-both-axes dual `Optic[Nothing, T, Nothing, B, Forget[F]]` — no read side
  * at all, and a real `from` that *assembles* one `T` from a layer of parts `F[B]`:
  *
  * {{{
  *   embed :  F[B] => T        // many → one: the algebra of a recursion scheme
  * }}}
  *
  * This is the F-shape `embed` of a `Corecursive` instance (`Fold`'s `S => F[A]` being the
  * `project` half), and the aggregation arrow "build an `Order` from its line-items". `Plated`'s
  * `plate` bundles both halves inside one read-write traversal; `Unfold` exposes the embed half
  * standalone, so an algebra can be carried, composed, and consumed as an optic.
  *
  * '''No read side.''' Read-only optics zero out their write side for free (`from` discards into
  * `Unit`, the terminal object). The build-only dual cannot do the same with `Unit`: `to: Unit =>
  * F[Unit]` would have to produce an `F`-layer, which a pattern functor (`BinF`, `RoseF`, …) cannot
  * do without picking a constructor. So the source is `Nothing`, the initial object: `to` can never
  * be called, and read-side operations (`.modify`, `.foldMap`, …) do not type-check on any value.
  *
  * A `final class` storing `embed` directly — NOT an abstract member — per the composed-dispatch
  * findings on [[Getter]] / [[Review]]. `andThen` keeps build-only chains concrete.
  */
final class Unfold[T, B, F[_]] @scala.annotation.publicInBinary private (val embed: F[B] => T)
    extends Optic[Nothing, T, Nothing, B, Forget[F]]:
  type X = Nothing

  def to(s: Nothing): Forget[F][X, Nothing] = s
  def from(fb: Forget[F][X, B]): T = embed(fb.value)

/** Constructors for [[Unfold]] — build-only multi-focus optic, backed by `Forget[F]` (`Forget[F][X,
  * B] = F[B]`) with `S = A = Nothing` ruling out the read path; `.embed` is the consumption
  * surface.
  */
object Unfold:

  /** Construct from `embed: F[B] => T`, for any `F` — `List`, `Option`, or a pattern functor.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * val sum = Unfold((xs: List[Int]) => xs.sum)
    * sum.embed(List(1, 2, 3))   // 6
    *   }}}
    */
  def apply[T, B, F[_]](embed: F[B] => T): Unfold[T, B, F] =
    new Unfold(embed)

  /** [[apply]] under the recursion-scheme name: an algebra over a pattern functor.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * enum BinF[+A]:
    *   case LeafF(n: Int); case BranchF(l: A, r: A)
    *
    * val eval = Unfold.algebra[Int, Int, BinF] {
    *   case BinF.LeafF(n)      => n
    *   case BinF.BranchF(l, r) => l + r
    * }
    *   }}}
    */
  def algebra[T, B, F[_]](embed: F[B] => T): Unfold[T, B, F] =
    new Unfold(embed)

/** An [[Unfold]] from a pair: two layers, or one layer around or inside a build. */
trait UnfoldShape extends ReviewShape:

  inline given layers: [T, B, D, F[_]] => (F: Applicative[F])
    => Composition[Unfold[T, B, F], Unfold[B, D, F], Unfold[T, D, F]] =
    new Composition((o, i) => Unfold(fd => o.embed(F.pure(i.embed(fd)))))

  inline given parts: [T, B, D, F[_], G[_, _], I <: Optic[?, B, ?, D, G]]
    => (F: Functor[F], G: ReverseAccessor[G])
    => Composition.Exact[Unfold[T, B, F], I, Unfold[T, D, F]] =
    new Composition.Exact((o, i) =>
      val build = Review.builder(i)
      Unfold(fd => o.embed(F.map(fd)(build)))
    )

  inline given whole: [T, B, D, F[_, _], G[_], O <: Optic[?, T, ?, B, F]]
    => (F: ReverseAccessor[F]) => Composition.Exact[O, Unfold[B, D, G], Unfold[T, D, G]] =
    new Composition.Exact((o, i) => Unfold(Composition.fuse(Review.builder(o), i.embed)))
