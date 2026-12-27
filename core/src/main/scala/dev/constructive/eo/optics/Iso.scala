package dev.constructive.eo
package optics

import scala.annotation.publicInBinary

import cats.{Functor, Invariant}

import data.Direct

/** Monomorphic `Iso` — an alias for the CONCRETE [[BijectionIso]], not for the generic
  * `Optic[S, S, A, A, Direct]`. Because it names the concrete class, ascribing
  * `val nameI: Iso[Person, (String, Int)] = …` keeps code on the hot, fused paths — its `andThen`
  * and capability mixins stay statically visible. [[Lens]] aliases its sealed base [[PLens]] the
  * same way; `Prism` has two unrelated concrete classes and stays prose shorthand.
  */
type Iso[S, A] = BijectionIso[S, S, A, A]

/** Constructor for `Iso` — a bijective single-focus optic, backed by `Direct`. The [[Iso]] type
  * alias above names the concrete [[BijectionIso]] for the monomorphic case, so ascribing it is
  * safe; [[Iso.apply]] returns that class with its capability mixins. Consuming signatures should
  * still demand a capability (`CanGet[S, A]`, `CanReverseGet[S, A]`, …) rather than name `Iso`. An
  * iso encodes a data-shape bijection. `Direct[X, A] = A` carries no leftover, so every Iso
  * operation reduces to plain function application.
  */
object Iso:

  /** Construct an Iso from forward `get: S => A` and reverse `reverseGet: B => T`. Polymorphic; use
    * `S = T = A = B` for the monomorphic case.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * case class Person(age: Int, name: String)
    * val pairIso = Iso[(Int, String), (Int, String), Person, Person](
    *   t => Person(t._1, t._2),
    *   p => (p.age, p.name),
    * )
    *   }}}
    */
  def apply[S, T, A, B](f: S => A, g: B => T) =
    BijectionIso[S, T, A, B](f, g)

/** Concrete Optic subclass for an isomorphism. Stores `get` / `reverseGet` directly so the hot path
  * skips the `Accessor[Direct]` / `ReverseAccessor[Direct]` typeclass dispatches the generic
  * extensions would perform — same storage shape as Monocle's `Iso`. Both are `inline`, for the
  * reason given on [[Getter]]: each caller gets a call site of its own. Returned by [[Iso.apply]]
  * so hand-written isos pick up the fused path automatically.
  */
final class BijectionIso[S, T, A, B](
    @publicInBinary private[optics] val read: S => A,
    @publicInBinary private[optics] val build: B => T,
) extends Total[S, T, A, B, Direct, Invariant],
      Picks[S, T, A, B, Direct, Invariant]:
  type X = Nothing

  private[optics] inline def foldHit[R](s: S)(inline miss: T => R)(inline hit: (Unit, A) => R): R =
    hit((), read(s))

  type Kept = Unit
  private[optics] inline def close(u: Unit, b: B): T = build(b)
  private[optics] inline def put(s: S, b: B): T = build(b)
  private[optics] inline def writeAt(s: S)(inline f: A => B): T = build(f(read(s)))

  inline def get(s: S): A = read(s)
  inline def reverseGet(b: B): T = build(b)
  def to(s: S): Direct[X, A] = Direct(read(s))
  def from(d: Direct[X, B]): T = build(d.value)

  inline def modify(f: A => B): S => T =
    s => reverseGet(f(get(s)))

  /** Fused effectful modify: read, then map `reverseGet` over the effect. */
  def modifyF[G[_]](f: A => G[B])(using G: Invariant[G] & Functor[G]): S => G[T] =
    s => G.map(f(read(s)))(build)

  override inline def replace(b: B): S => T =
    val t = reverseGet(b)
    _ => t

/** A [[BijectionIso]] from two. */
trait IsoRules extends SplitLensRules:

  inline given iso: [S, T, A, B, C, D]
    => Composition[BijectionIso[S, T, A, B], BijectionIso[A, B, C, D], BijectionIso[S, T, C, D]] =
    new Composition((o, i) =>
      // the functions, not the isos: a chain would load a field more at each level
      val outerRead = o.read
      val innerRead = i.read
      val innerBuild = i.build
      val outerBuild = o.build
      new BijectionIso(s => innerRead(outerRead(s)), d => outerBuild(innerBuild(d)))
    )
