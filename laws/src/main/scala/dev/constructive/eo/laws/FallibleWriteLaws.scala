package dev.constructive.eo
package laws

import _root_.dev.constructive.eo.data.{Affine, MissMode, MultiFocus, PSVec, Rejection, Written}

import optics.{BiOptional, Optic, PLens}

/** Law equations for a fallible single-focus optic — any `Affine`-carried optic whose writes return
  * `Written[E, S]`: the new source or a rejection (a [[optics.BiOptional]], or a module optic such
  * as eo-circe's `JsonPrism`) — together with the `MissMode` it declares.
  *
  * '''No round trip is assumed.''' Both directions of a fallible optic may fail and may lose
  * information: a codec need not satisfy `decode(encode(a)) == a`, and decoding then re-encoding
  * need not give the source back. So no law compares a value read back with the value written; the
  * write laws compare written sources only (quotient-lens style: lawful up to the canonical form
  * the first write produces).
  *
  *   - [[modifyIsReadThenPlace]] — on a hit, `modify(g)` is `place(g(a))` on the focus `a` read, or
  *     `g`'s rejection: no hidden work or different encoding on the modify path.
  *   - [[placePlace]] — the last write wins: after a successful `place(a)`, `place(b)` gives what
  *     `place(b)` gives on the original source. A verdict cannot depend on the value replaced.
  *   - [[canonicalAfterWrite]] — after one successful write, re-writing what reads back is a no-op.
  *   - [[readValueAccepted]] — a value the optic read can be written back, so an optic cannot
  *     refuse every write.
  *   - [[refusalPropagates]] — when the caller's function refuses, the write refuses with exactly
  *     that failure.
  *   - [[strictMissReports]] / [[lenientMissPassesThrough]] — a `Strict` optic refuses a write that
  *     finds no focus; a `Lenient` one returns the source unchanged.
  *   - [[getOrFailConsistent]] — the read and the write agree on a miss.
  *
  * The laws write through [[write]] and [[place]], which default to the carrier seam (`modify` /
  * `replace`). A module whose own fused writes differ from the seam — eo-circe's `place` never
  * decodes the old focus — overrides them, so the laws check what callers call.
  *
  * Equality is `==` on `S` and on `Written` (a `Rejection` compares its failures).
  */
trait FallibleWriteLaws[S, A, E]:
  /** The optic under test, as its bare `Optic` supertype: reads and misses go through its seam. */
  def optic: Optic[S, Written[E, S], A, Written[E, A], Affine]

  /** The miss handling the optic declares. */
  def mode: MissMode

  /** The optic's modify; defaults to the carrier seam. */
  def write(f: A => Written[E, A])(s: S): Written[E, S] = optic.modify(f)(s)

  /** The optic's whole-focus write; defaults to the carrier seam's `replace`. */
  def place(a: A)(s: S): Written[E, S] = optic.replace(a)(s)

  /** On a hit `a`: `write(g)(s) == place(g(a))(s)`, or `g(a)`'s rejection when `g` refuses (`g`
    * maps by `f`, refusing where `refuse` is defined).
    */
  def modifyIsReadThenPlace(s: S, f: A => A, refuse: A => Option[E]): Boolean =
    val g: A => Written[E, A] = a => refuse(a).fold[Written[E, A]](f(a))(Written.reject)
    optic.getOption(s).forall(a => write(g)(s) == g(a).fold(Written.rejectAll, place(_)(s)))

  /** When `place(a)(s)` succeeds with `t`, `place(b)(t) == place(b)(s)`. */
  def placePlace(s: S, a: A, b: A): Boolean =
    place(a)(s).fold(_ => true, t => place(b)(t) == place(b)(s))

  /** When `place(a)(s)` succeeds with `t` and `t` reads back `a2`, `place(a2)(t) == t`. */
  def canonicalAfterWrite(s: S, a: A): Boolean =
    place(a)(s).fold(_ => true, t => optic.getOption(t).forall(a2 => place(a2)(t) == t))

  /** On a hit `a`, `place(a)(s)` is not refused. */
  def readValueAccepted(s: S): Boolean =
    optic.getOption(s).forall(a => !place(a)(s).isRejected)

  /** On a hit, `write(_ => reject(e))(s) == reject(e)`. */
  def refusalPropagates(s: S, e: E): Boolean =
    optic.getOption(s).isEmpty || write(_ => Written.reject(e))(s) == Written.reject(e)

  /** `Strict`: a write that finds no focus is refused. */
  def strictMissReports(s: S, f: A => A): Boolean =
    mode != MissMode.Strict || optic.getOption(s).isDefined || write(f)(s).isRejected

  /** `Lenient`: a write that finds no focus returns the source unchanged. */
  def lenientMissPassesThrough(s: S, f: A => A): Boolean =
    mode != MissMode.Lenient || optic.getOption(s).isDefined || write(f)(s) == s

  /** The read side (`getOrFail`): the focus, or the miss's pass-through value. On a miss that value
    * is what `write` returns, a rejection when `Strict` and the source when `Lenient`; on a hit
    * `getOption` reads the same focus.
    */
  def getOrFailConsistent(s: S, f: A => A): Boolean =
    optic
      .to(s)
      .fold(
        miss =>
          write(f)(s) == miss && (mode match
            case MissMode.Strict  => (miss: Any).isInstanceOf[Rejection[?]]
            case MissMode.Lenient => miss == s),
        (_, a) => optic.getOption(s).contains(a),
      )

/** Law equation for an all-or-nothing fallible traversal (`Traversal.failing`): a write whose foci
  * may be refused either rewrites every focus or is one rejection carrying every refusal, in focus
  * order — never a partially written source. Like [[FallibleWriteLaws]] it assumes no round trip: a
  * successful write is checked for being canonical, not for reading back `f`'s values.
  */
trait FallibleTraversalLaws[S, A, E]:
  /** The traversal under test. */
  def traversal: Optic[S, Written[E, S], A, Written[E, A], MultiFocus[PSVec]]

  /** Each focus is mapped by `f`, or refused with `refuse(a)` when that is defined. If no focus is
    * refused the write succeeds with a `t` that rewriting its own foci leaves unchanged; otherwise
    * it is a rejection whose failures are exactly the refusals, in focus order.
    */
  def allOrNothing(s: S, f: A => A, refuse: A => Option[E]): Boolean =
    val g: A => Written[E, A] = a => refuse(a).fold[Written[E, A]](f(a))(Written.reject)
    val written = traversal.all(s).map(g)
    val refusals = written.flatMap(_.fold(_.toChain.toList, _ => Nil))
    traversal
      .modify(g)(s)
      .fold(
        es => refusals.nonEmpty && es.toChain.toList == refusals,
        t => refusals.isEmpty && traversal.modify(identity[A])(t) == t,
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
