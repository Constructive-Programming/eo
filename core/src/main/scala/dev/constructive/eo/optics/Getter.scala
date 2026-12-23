package dev.constructive.eo
package optics

import scala.annotation.{publicInBinary, targetName}

import compose.*
import data.Direct

/** Concrete Optic subclass for a read-only getter — the one-way view of an `S` whose focus `A` can
  * only be read. Both the leftover `T` and the back-focus `B` are `Unit`, making the read-only-ness
  * honest in the type (there is no `B` to put back, so `.modify` / `.replace` never exist).
  * Implements [[CanGet]] and [[CanFold]] directly, so a `Getter` can be passed wherever a consuming
  * signature demands `CanGet[S, A]`.
  *
  * Implementation notes: [[get]] is `inline`, so `getter.get(s)` calls `read` right there. A shared
  * `get` body would hold one `read.apply` site for every getter in the program; its type profile
  * goes megamorphic and the read stays a virtual call (`GetterBench.eoGet_mixed`: 5.5 ns through
  * the shared body, 1.8 ns inlined). The compiled `get` method remains for calls through
  * [[CanGet]]. The hot path skips the `Accessor[Direct]` dispatch the generic extension would
  * perform — the same shape as [[BijectionIso]] / [[GetReplaceLens]]. Returned by [[Getter.apply]]
  * so hand-written getters pick up the fused path automatically.
  */
final class Getter[S, A](@publicInBinary private[optics] val read: S => A)
    extends Optic[S, Unit, A, Unit, Direct],
      CanGet[S, A]:
  type X = Nothing

  def to(s: S): Direct[X, A] = Direct(read(s))
  def from(d: Direct[X, Unit]): Unit = ()

  inline def get(s: S): A = read(s)

  /** Fused `Getter.andThen(Getter)` — composes the reads; the vestigial `Unit` write path needs no
    * threading.
    *
    * `inline`, so every compose site gets a lambda body of its own. Two C2 limits make that matter
    * in a depth-N chain: with one shared body, C2 takes the cascade for recursion and stops at
    * `MaxRecursiveInlineLevel`, and the shared call site goes megamorphic, as in [[get]]. The
    * lambda holds the two read functions, not the two getters: fewer frames and loads per level,
    * and no reference to the class the getters live in.
    */
  inline def andThen[B](inner: Getter[A, B]): Getter[S, B] =
    val outer = read
    val next = inner.read
    new Getter[S, B](s => next(outer(s)))
  end andThen

  /** Read-only outer ∘ ANY inner — a `Getter` only reads, so the inner's write side is irrelevant
    * and the composite is the read-only join via [[compose.ReadCompose]] (`Getter` when the inner
    * reads totally, `PickFold` when partially, `ForgetFold` when it has many foci). This member
    * covers the writable inners (`getter ∘ lens / prism / optional / traversal`) that the trait's
    * read-only-inner overload cannot reach; the fused `andThen(Getter)` / `andThen(PickFold)`
    * members above stay as the more-specific fast paths.
    */
  @targetName("andThenReadAny")
  def andThen[C, IT, IB, FI[_, _]](inner: Optic[A, IT, C, IB, FI])(using
      rc: ReadCompose[Direct, FI]
  ): rc.Out[S, C] =
    rc.compose(this, inner)

  /** Override of the trait's read-only-inner overload, re-homed in this class so it shares an owner
    * with `andThenReadAny` above — otherwise a read-only inner is ambiguous between the two (the
    * trait one wins on signature specificity, the class one on owner derivation, and dotty calls
    * the split a tie). Same `ReadCompose` route either way.
    */
  override def andThen[C, IB, G[_, _]](inner: Optic[A, Unit, C, IB, G])(using
      rc: ReadCompose[Direct, G]
  ): rc.Out[S, C] =
    rc.compose(this, inner)

/** Constructor for `Getter` — read-only single-focus optic, backed by `Direct` with `T = B = Unit`.
  * `.get(s)` is the only meaningful operation; the write path is vestigial.
  *
  * Both the leftover `T` *and* the back-focus `B` are `Unit`, which makes the read-only-ness
  * explicit in the type (there is no `B` to put back). [[Getter.apply]] returns a concrete
  * [[Getter]], so a Getter composes with another Getter through the ordinary `andThen` (the fused
  * `Getter.andThen`) — `g1.andThen(g2)` reads `s => g2.get(g1.get(s))` — exactly as `Iso` / `Lens`
  * compose via their own fused subclasses.
  */
object Getter:

  /** Construct from `get: S => A`.
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * case class Person(name: String, age: Int)
    * val nameLength = Getter[Person, Int](_.name.length)
    *   }}}
    */
  def apply[S, A](get: S => A): Getter[S, A] =
    new Getter(get)
