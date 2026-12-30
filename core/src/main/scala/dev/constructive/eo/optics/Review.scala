package dev.constructive.eo
package optics

import scala.annotation.publicInBinary

import accessor.ReverseAccessor
import data.Direct

/** Reverse-only counterpart to [[Getter]] — wraps `reverseGet: A => S` and is the exact **mirror of
  * [[Getter]]**. `Getter` is `Optic[S, Unit, A, Unit, Direct]` (a real `to` reading `S => A`,
  * vestigial `from`); `Review` is the dual `Optic[Unit, S, Unit, A, Direct]` — a vestigial `to`
  * (reads `Unit`) and a real `from` that *builds* `S` from the focus `A`.
  *
  * It therefore IS an [[Optic]] — with source `Unit` the `to` is exactly as vestigial as `Getter`'s
  * `from`, so "pure Review has no `to`" is no reason to sit outside the trait. A Review composes
  * with another Review through the fused `andThen` just as `Getter`s do, and slots into the
  * `Direct`-carrier optic surface.
  *
  * A `final class` storing `reverseGet` directly — NOT an abstract class with an abstract member —
  * for the same composed-dispatch reason documented on [[Getter]]; `reverseGet` is `inline` for the
  * reason given there too.
  *
  * To get the build direction out of an `Iso` or `Prism`, wrap its reverse directly —
  * `Review(iso.reverseGet)` / `Review(prism.mend)` — rather than via a bespoke factory: an
  * `Iso`/`Prism` already *is* a build direction, so cross-optic `from*` constructors would be
  * redundant (eo has no `Prism.fromIso` etc. for the same reason).
  *
  * Review builds from ONE focus; its many-rung sibling is [[Unfold]] (assemble a `T` from an
  * `F`-layer of parts), reachable by composition with an [[Unfold]].
  */
final class Review[T, B](@publicInBinary private[optics] val build: B => T)
    extends Optic[Unit, T, Unit, B, Direct],
      CanReverseGet[T, B]:
  type X = Nothing

  inline def reverseGet(b: B): T = build(b)

  def to(u: Unit): Direct[X, Unit] = Direct(u)
  def from(d: Direct[X, B]): T = build(d.value)

/** Constructors for [[Review]]. */
object Review:

  /** Construct from `reverseGet: A => S`.
    *
    * @group Constructors
    */
  def apply[S, A](reverseGet: A => S): Review[S, A] = new Review(reverseGet)

  /** The build side of an optic, as a function: the one it stores, when it does. */
  private[optics] inline def builder[T, B, F[_, _]](o: Optic[?, T, ?, B, F])(using
      F: ReverseAccessor[F]
  ): B => T =
    inline o match
      case x: Review[T, B]            => x.build
      case x: Built[?, T, ?, B, ?, ?] => x.build
      case _                          => b => o.from(F.reverseGet(b))

  /** One of the two only builds. */
  final class OneBuilds[O, I]

  sealed trait InnerBuilds:
    given inner: [O, I <: Review[?, ?]] => OneBuilds[O, I] = new OneBuilds

  object OneBuilds extends InnerBuilds:
    given outer: [O <: Review[?, ?], I] => OneBuilds[O, I] = new OneBuilds

/** A [[Review]] from two builds, one of them a [[Review]]. */
trait ReviewShape extends GetterShape:

  inline given review: [T, B, D, F[_, _], G[_, _], O <: Optic[?, T, ?, B, F], I <: Optic[
    ?,
    B,
    ?,
    D,
    G,
  ]] => (Review.OneBuilds[O, I], ReverseAccessor[F], ReverseAccessor[G])
    => Composition.Exact[O, I, Review[T, D]] =
    new Composition.Exact((o, i) => Review(Composition.fuse(Review.builder(o), Review.builder(i))))
