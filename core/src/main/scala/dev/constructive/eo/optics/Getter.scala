package dev.constructive.eo
package optics

import scala.annotation.publicInBinary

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

/** Constructor for `Getter` — read-only single-focus optic, backed by `Direct` with `T = B = Unit`.
  * `.get(s)` is the only meaningful operation; the write path is vestigial.
  *
  * Both the leftover `T` *and* the back-focus `B` are `Unit`, which makes the read-only-ness
  * explicit in the type (there is no `B` to put back). [[Getter.apply]] returns a concrete
  * [[Getter]], so a Getter composes with another Getter through the ordinary `andThen` —
  * `g1.andThen(g2)` reads `s => g2.get(g1.get(s))` — exactly as `Iso` / `Lens` compose via their
  * own fused subclasses.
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

  /** The read of an optic, as a function: the one it stores, when it does. */
  private[optics] inline def reader[S, A](o: CanGet[S, A]): S => A =
    inline o match
      case x: Getter[S, A] => x.read
      case _               => s => o.get(s)

  /** One of the two only reads. */
  final class OneReads[O, I]

  sealed trait InnerReads:
    given inner: [O, I <: Optic[?, Unit, ?, Unit, ?]] => OneReads[O, I] = new OneReads

  object OneReads extends InnerReads:
    given outer: [O <: Optic[?, Unit, ?, Unit, ?], I] => OneReads[O, I] = new OneReads

/** A [[Getter]] from two reads that always hit, one of them read-only. */
trait GetterShape extends PickFoldShape:

  inline given getter: [S, A, C, O <: CanGet[S, A], I <: CanGet[A, C]] => Getter.OneReads[O, I]
    => Composition.Exact[O, I, Getter[S, C]] =
    new Composition.Exact((o, i) => Getter(Composition.fuse(Getter.reader(i), Getter.reader(o))))
