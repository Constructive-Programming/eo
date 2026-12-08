package dev.constructive.eo
package laws

import _root_.dev.constructive.eo.data.{Affine, MissMode, MultiFocus, PSVec, Rejection, Written}

import optics.{BiOptional, Optic, PLens}

/** Law equations for a fallible single-focus optic — any `Affine`-carried optic whose writes return
  * `Written[E, S]`: the new source or a rejection (a [[optics.BiOptional]], or a module optic such
  * as eo-circe's `JsonPrism`) — together with the `MissMode` it declares.
  *
  *   - [[appliesOrReports]] — a write either reports a rejection or lands exactly: what it writes
  *     reads back. A write that silently keeps the old focus fails.
  *   - [[strictMissReports]] / [[lenientMissPassesThrough]] — a `Strict` optic refuses a write that
  *     finds no focus; a `Lenient` one returns the source unchanged.
  *   - [[identityAccepted]] — writing back the focus just read succeeds and gives back the source,
  *     so an optic cannot refuse every write.
  *   - [[refusalPropagates]] — when the caller's function refuses, the write refuses with exactly
  *     that failure: the optic never writes a refused value, and never adds or drops a failure.
  *   - [[getOrFailConsistent]] — the read and the write agree on a miss: the read's miss value (a
  *     rejection when `Strict`, the source when `Lenient`) is exactly what any write returns.
  *   - [[composeModify]] — once a first modify succeeds, a second one equals one modify by the
  *     composed function, rejection included: a write's verdict depends on the value written, never
  *     on the focus it replaces.
  *
  * Equality is `==` on `S` and on `Written` (a `Rejection` compares its failures).
  */
trait FallibleWriteLaws[S, A, E]:
  /** The optic under test, as its bare `Optic` supertype: the laws run the generic write seam. */
  def optic: Optic[S, Written[E, S], A, Written[E, A], Affine]

  /** The miss handling the optic declares. */
  def mode: MissMode

  private def hit(s: S): Boolean = optic.getOption(s).isDefined

  /** A write is refused, or what it wrote reads back: `getOption(t) == getOption(s).map(f)`. */
  def appliesOrReports(s: S, f: A => A): Boolean =
    optic.modify(f)(s).fold(_ => true, t => optic.getOption(t) == optic.getOption(s).map(f))

  /** `Strict`: a write that finds no focus is refused. */
  def strictMissReports(s: S, f: A => A): Boolean =
    mode != MissMode.Strict || hit(s) || optic.modify(f)(s).isRejected

  /** `Lenient`: a write that finds no focus returns the source unchanged. */
  def lenientMissPassesThrough(s: S, f: A => A): Boolean =
    mode != MissMode.Lenient || hit(s) || optic.modify(f)(s) == s

  /** On a hit, writing back what was read succeeds and returns the source. */
  def identityAccepted(s: S): Boolean =
    !hit(s) || optic.modify(identity[A])(s) == s

  /** On a hit, a function that refuses makes the write refuse with the same failure:
    * `modify(_ => reject(e))(s) == reject(e)`.
    */
  def refusalPropagates(s: S, e: E): Boolean =
    !hit(s) || optic.modify(_ => Written.reject(e))(s) == Written.reject(e)

  /** The read side of a fallible optic (`getOrFail`): the focus, or the miss's pass-through value.
    * On a miss that value is what every write returns, and it is a rejection when `Strict` and the
    * source when `Lenient`; on a hit `getOption` reads the same focus.
    */
  def getOrFailConsistent(s: S, f: A => A): Boolean =
    optic
      .to(s)
      .fold(
        miss =>
          optic.modify(f)(s) == miss && (mode match
            case MissMode.Strict  => (miss: Any).isInstanceOf[Rejection[?]]
            case MissMode.Lenient => miss == s),
        (_, a) => optic.getOption(s).contains(a),
      )

  /** When `modify(f)` succeeds with `t`, `modify(g)(t) == modify(f andThen g)(s)` — the same source
    * or the same rejection. When `modify(f)` is refused there is nothing to compare: the fused
    * write never sees `f`'s result on its own.
    */
  def composeModify(s: S, f: A => A, g: A => A): Boolean =
    optic.modify(f)(s).fold(_ => true, t => optic.modify(g)(t) == optic.modify(f.andThen(g))(s))

/** Law equation for an all-or-nothing fallible traversal (`Traversal.failing`): a write whose foci
  * may be refused either rewrites every focus or is one rejection carrying every refusal, in focus
  * order — never a partially written source.
  */
trait FallibleTraversalLaws[S, A, E]:
  /** The traversal under test. */
  def traversal: Optic[S, Written[E, S], A, Written[E, A], MultiFocus[PSVec]]

  /** Each focus is mapped by `f`, or refused with `refuse(a)` when that is defined. If no focus is
    * refused the result `t` has `all(t) == all(s).map(f)`; otherwise it is a rejection whose
    * failures are exactly the refusals, in focus order.
    */
  def allOrNothing(s: S, f: A => A, refuse: A => Option[E]): Boolean =
    val g: A => Written[E, A] = a => refuse(a).fold[Written[E, A]](f(a))(Written.reject)
    val written = traversal.all(s).map(g)
    val refusals = written.flatMap(_.fold(_.toChain.toList, _ => Nil))
    traversal
      .modify(g)(s)
      .fold(
        es => refusals.nonEmpty && es.toChain.toList == refusals,
        t => refusals.isEmpty && traversal.all(t) == written,
      )

/** Law equation for lifting a total lens into a fallible chain (`.failing`): composing the lifted
  * lens with a fallible optic writes through the inner optic at the lens's focus, then puts the
  * result back with the lens — or reports the inner optic's rejection.
  */
trait WriteComposeLaws[S, A, C, E]:
  /** The total outer lens. */
  def lens: PLens[S, S, A, A]

  /** The fallible inner optic. */
  def inner: BiOptional[A, C, E]

  /** `(lens.failing ∘ inner).replace(c)(s) == inner.replace(c)(lens.get(s)).map(lens.replace(_)(s))`.
    */
  def composeReplace(s: S, c: C): Boolean =
    lens.failing[E].andThen(inner).replace(c)(s) ==
      inner.replace(c)(lens.get(s)).map(lens.replace(_)(s))
