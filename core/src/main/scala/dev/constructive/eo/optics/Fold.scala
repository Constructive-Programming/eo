package dev.constructive.eo
package optics

import scala.annotation.tailrec

import cats.instances.option.given
import cats.{FlatMap, Foldable, Monoid}

import compose.ReadCompose
import data.Forget

/** Constructors for `Fold` — read-only multi-focus optic, backed by `Forget[F]` (`Forget[F][X, A] =
  * F[A]`). `T = Unit` rules out the write path; `.foldMap` is the consumption surface.
  * `Fold.select(p)` narrows to a one-element `Option` stream. The build-only dual on the same
  * carrier — assemble a `T` *from* an `F`-layer — is [[Unfold]].
  *
  * Both constructors return the concrete [[ForgetFold]] subclass so a hand-written Fold picks up
  * its eager, carrier-free `foldMap` member (see [[ForgetFold.foldMap]]).
  */
object Fold:

  /** Fold over any `Foldable[F]`.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    *  import scala.annotation.publicInBinary
    *
    * import cats.instances.list.given
    *  val listFold = Fold[List, Int]
    *  listFold.foldMap(identity[Int])(List(1, 2, 3))   // 6
    *   }}}
    */
  def apply[F[_], A](using Foldable[F]): ForgetFold[F[A], F, A] =
    new ForgetFold[F[A], F, A](identity)

  /** Filtering Fold — backed by `Forget[Option]`. @group Constructors */
  def select[A](p: A => Boolean): ForgetFold[A, Option, A] =
    new ForgetFold[A, Option, A](a => Option(a).filter(p))

  /** A recursion-scheme coalgebra `S => F[A]` as a Fold — the read-side dual of [[Unfold.algebra]].
    * A pattern functor `F` needs only `Foldable`. @group Constructors
    */
  def coalgebra[S, F[_]: Foldable, A](coalg: S => F[A]): ForgetFold[S, F, A] =
    new ForgetFold[S, F, A](coalg)

/** Concrete `Optic` subclass for [[Fold]], storing the source projection `to` and the underlying
  * `Foldable[F]` directly. This lets the terminal [[foldMap]] fold the focus eagerly through the
  * captured `Foldable[F]`, skipping both the per-call `ForgetfulFold[Forget[F]]` summon and the
  * intermediate `S => M` closure the generic `Optic.foldMap` extension builds — the same
  * specialisation `GetReplaceLens` / `Modify` / `MultiFocusSingleton` apply to their hot paths.
  *
  * Returned by every `Fold.*` constructor so hand-written folds pick up the fast path
  * automatically. A *composed* Fold (the result of `.andThen`) surfaces as the erased
  * `Optic[…, Forget[F]]` and keeps the generic extension — the same trade-off [[GetReplaceLens]]
  * accepts.
  */
final class ForgetFold[S, F[_], A](
    val read: S => F[A]
)(using FF: Foldable[F])
    extends Optic[S, Unit, A, Unit, Forget[F]],
      CanFold[S, A]:
  type X = Nothing
  def to(s: S): Forget[F][X, A] = Forget(read(s))
  def from(u: Forget[F][X, Unit]): Unit = ()

  /** Eager `foldMap` — folds `s` straight through the captured `Foldable[F]`, returning `M` with no
    * intermediate `S => M` closure and no `ForgetfulFold` summon. Wins over the [[Optic.foldMap]]
    * extension by member precedence whenever the receiver is statically a `ForgetFold`; the call
    * shape (`fold.foldMap(f)(s)`) is identical, so this is a transparent drop-in.
    */
  def foldMap[M](f: A => M)(s: S)(using Monoid[M]): M =
    FF.foldMap(read(s))(f)

/** A [[ForgetFold]] from a pair with one read-only side: over the outer's own container, or in a
  * `List`; then every other read of such a pair, through [[compose.ReadCompose]].
  */
trait FoldShape extends ReadShape:

  given foldFold: [S, A, C, F[_]: {FlatMap as FM, Foldable}]
    => Composition[ForgetFold[S, F, A], ForgetFold[A, F, C], ForgetFold[S, F, C]] =
    new Composition((o, i) => new ForgetFold(s => FM.flatMap(o.read(s))(i.read)))

  inline given eachRead
      : [S, T, A, B, C, I <: AtMostOne[A, C]] => Getter.OneReads[Traversal[S, T, A, B], I]
        => Composition.Exact[Traversal[S, T, A, B], I, ForgetFold[S, List, C]] =
    new Composition.Exact((o, i) =>
      new ForgetFold[S, List, C](s =>
        val foci = o.to(s).foci
        @tailrec def go(n: Int, acc: List[C]): List[C] =
          if n < 0 then acc else go(n - 1, i.prepend(foci(n), acc))
        go(foci.length - 1, Nil)
      )
    )

trait ReadShape extends IsoShape:

  given read: [S, A, C, F[_, _], G[_, _], O <: Optic[S, ?, A, ?, F], I <: Optic[A, ?, C, ?, G]]
    => (Getter.OneReads[O, I]) => (rc: ReadCompose[F, G]) => Composition.Exact[O, I, rc.Out[S, C]] =
    new Composition.Exact((o, i) => rc.compose(o, i))
