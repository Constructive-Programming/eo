package dev.constructive.eo
package optics

import cats.instances.function.*
import cats.{Distributive, Functor}

import data.{ModifyF, ModifyFOptic}
import forgetful.ForgetfulFunctor

/** Constructor for `Modify` — write-only single-focus optic, backed by `ModifyF`. The caller
  * applies a function at the focus but cannot read it back; useful when observation would leak
  * information or when the focus is genuinely unreadable (e.g. inside a closure).
  *
  * '''This is Monocle's / Haskell lens's `Setter`, renamed.''' The mapping is `Setter.modify` ↦
  * `Modify.modify` and `Setter.set` ↦ `Modify.replace` — do not look for a `Setter` type here.
  *
  * [[Modify.apply]] returns a concrete [[Modify]], so a Modify composes with another Modify through
  * the ordinary `andThen` (see [[Optic.andThen]]) — `s1.andThen(s2).modify(f) ==
  * s1.modify(s2.modify(f))` — exactly as `Iso` / `Lens` / `Getter` compose via their own fused
  * subclasses, bypassing the generic `AssociativeFunctor[ModifyF]` round-trip.
  */
object Modify:

  /** Construct from `modify: (A => B) => S => T`.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * case class Config(values: Map[String, Int])
    * val bumpAll = Modify[Config, Config, Int, Int] { f => cfg =>
    *   cfg.copy(values = cfg.values.view.mapValues(f).toMap)
    * }
    * bumpAll.modify(_ + 1)(cfg)
    *   }}}
    */
  def apply[S, T, A, B](modify: (A => B) => S => T): Modify[S, T, A, B] =
    new Modify(modify)

  /** Write-only Modify over any `Functor[F]`: `modify = F.map` — the [[Traversal.each]] analog for
    * containers that are mappable but not foldable into view (`Function1[R, *]`, `Eval`, …).
    * Polymorphic in the focus (`map` is); `Modify` extends `CanModifyP` directly, so the result is
    * capability evidence as-is.
    *
    * @group Constructors
    */
  def functor[F[_], A, B](using F: Functor[F]): Modify[F[A], F[B], A, B] =
    Modify(f => fa => F.map(fa)(f))

  private[optics] inline def modifier[S, T, A, B, F[_, _]](o: Optic[S, T, A, B, F])(
      f: A => B
  )(using ForgetfulFunctor[F]): S => T =
    inline o match
      case x: CanModifyP[S, T, A, B] => x.modify(f)
      case x: Traversal[S, T, A, B]  => x.modify(f)
      case _                         => Optic.modify(o)(f)

/** Concrete Optic subclass for a write-only modifier. Stores the writer `modifyFn` directly (so the
  * hot path skips the `ModifyF` carrier round-trip the generic extension performs) and carries a
  * fused `andThen` for modify∘modify composition — the same shape as [[GetReplaceLens]] /
  * [[Getter]]. Returned by [[Modify.apply]] so hand-written modifiers pick up the fused path
  * automatically.
  */
final class Modify[S, T, A, B](val modifyFn: (A => B) => S => T)
    extends ModifyFOptic[S, T, A, B],
      Writes[S, T, A, B, Distributive]:

  def from(s: ModifyF[X, B]): T = modifyFn(s.modifier._2)(s.modifier._1)

  /** Fused `.modify` — applies the stored writer directly, bypassing the `ModifyF` carrier. */
  inline def modify(f: A => B): S => T = modifyFn(f)

  /** Fused `.replace` — constant-writer special case of [[modify]]. */
  override inline def replace(b: B): S => T = modifyFn(_ => b)

  /** Fused effectful modify: `Distributive[G]` turns the per-focus `A => G[B]` into one
    * `G[A => B]`, mapped once into the stored writer — no `ModifyF` carrier, no tuple, one `map`.
    * Makes the modifier its own `CanModifyF[…, Distributive]`.
    */
  def modifyF[G[_]](f: A => G[B])(using G: Distributive[G] & Functor[G]): S => G[T] =
    s => G.map(G.distribute[[x] =>> A => x, A, B](identity)(f))(g => modifyFn(g)(s))

/** A [[Modify]] from a pair with one. */
trait ModifyRules extends IntoModifyRules:

  inline given modify: [S, T, A, B, C, D, I <: CanModifyP[A, B, C, D]]
    => Composition[Modify[S, T, A, B], I, Modify[S, T, C, D]] =
    new Composition((o, i) => Modify(f => o.modify(i.modify(f))))

trait IntoModifyRules extends CarrierRules:

  inline given intoModify: [S, T, A, B, C, D, F[_, _], O <: Optic[S, T, A, B, F]]
    => ForgetfulFunctor[F] => Composition.Exact[O, Modify[A, B, C, D], Modify[S, T, C, D]] =
    new Composition.Exact((o, i) => Modify(f => Modify.modifier(o)(i.modify(f))))
