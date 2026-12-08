package dev.constructive.eo
package laws

import _root_.dev.constructive.eo.data.{Affine, MissMode, MultiFocus, PSVec, Written}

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
  *   - [[rejectionPropagates]] — a focus that is already a rejection (an inner write or the caller
  *     refused) is the result as is: the optic never writes it.
  *   - [[composeModify]] — two successful modifies equal one modify by the composed function.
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

  /** On a hit, replacing the focus with a rejection returns that rejection. */
  def rejectionPropagates(s: S, e: E): Boolean =
    !hit(s) || optic.replace(Written.reject(e))(s) == Written.reject(e)

  /** When both sides succeed, `modify(g) ∘ modify(f) == modify(f andThen g)`. */
  def composeModify(s: S, f: A => A, g: A => A): Boolean =
    val stepwise = optic.modify(f)(s).fold(es => Written.rejectAll(es), optic.modify(g))
    val fused = optic.modify(f.andThen(g))(s)
    stepwise.isRejected || fused.isRejected || stepwise == fused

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
