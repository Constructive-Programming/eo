package dev.constructive.eo
package laws

import _root_.dev.constructive.eo.data.{
  Affine,
  Conditional,
  ConditionalMode,
  MultiFocus,
  PSVec,
  Rejection
}

import optics.{ConditionalOptional, Optic, PLens}

/** Law equations for a fallible single-focus optic — any `Affine`-carried optic whose writes return
  * `Conditional[E, S]`: the new source or a rejection (a [[optics.ConditionalOptional]], or a
  * module optic such as eo-circe's `JsonPrism`) — together with the `ConditionalMode` it declares.
  *
  * '''No round trip is assumed.''' Both directions of a fallible optic may fail and may lose
  * information: a codec need not satisfy `decode(encode(a)) == a`, and decoding then re-encoding
  * need not give the source back. So no law compares a value read back with the value written; the
  * write laws compare written sources only (quotient-lens style: lawful up to the canonical form
  * the first write produces).
  *
  *   - [[modifyIsReadThenPlace]] — on a hit, `modify(g)` is `place(g(a))` on the focus `a` read, or
  *     `g`'s rejection: no hidden work or different encoding on the modify path.
  *   - [[placePlace]] — the last write wins: after a successful `place(a)` whose result still
  *     reads, `place(b)` gives what `place(b)` gives on the original source. A verdict cannot
  *     depend on the value replaced. A codec may write what it cannot read back; `place` is then no
  *     longer defined on that source (it is a partial put), and the law says nothing there.
  *   - [[canonicalAfterWrite]] — after one successful write, re-writing what reads back is a no-op.
  *   - [[readValueAccepted]] — a value the optic read can be written back, so an optic cannot
  *     refuse every write.
  *   - [[refusalPropagates]] — when the caller's function refuses, the write refuses with exactly
  *     that failure.
  *   - [[strictMissReports]] / [[lenientMissPassesThrough]] — a `Strict` optic refuses a write that
  *     finds no focus; a `Lenient` one returns the source unchanged.
  *   - [[getOrFailConsistent]] — the read and the write agree on a miss.
  *   - [[readMatchesWrite]] — the fallible read `optic.read(s)` reports what a write would do:
  *     `Some` exactly where the focus reads, otherwise the write's own rejection, or `None` where
  *     the write passes the source through.
  *   - [[readFailureRefuses]] — a focus that is there but does not read ([[readFails]]) refuses
  *     every write with the read's failure, in either mode: `ConditionalMode` governs absence only,
  *     so corrupt data never passes through silently, and `place` is a partial put (it writes only
  *     where the focus reads).
  *
  * A read has three outcomes, all on the `Affine` carrier: a hit, a miss that passes the source
  * through, and a miss that is a rejection. The carrier cannot say whether a rejected miss is an
  * absent focus (`Strict`) or one that does not read, so a fixture with unreadable sources says
  * which they are through [[readFails]].
  *
  * The laws read through [[read]] and write through [[write]] and [[place]], which default to the
  * carrier seam (`getOption` / `modify` / `replace`). A module with its own fused reads and writes
  * overrides them, so the laws check what callers call; [[getOrFailConsistent]] still reads the
  * carrier's `to`, so it then also checks the two reads agree.
  *
  * Equality is `==` on `S` and on `Conditional` (a `Rejection` compares its failures).
  */
trait ConditionalWriteLaws[S, E, A]:
  /** The optic under test, as its bare `Optic` supertype: reads and misses go through its seam. */
  def optic: Optic[S, Conditional[E, S], A, Conditional[E, A], Affine]

  /** The miss handling the optic declares. */
  def mode: ConditionalMode

  /** The optic's modify; defaults to the carrier seam. */
  def write(f: A => Conditional[E, A])(s: S): Conditional[E, S] = optic.modify(f)(s)

  /** The optic's whole-focus write; defaults to the carrier seam's `replace`. */
  def place(a: A)(s: S): Conditional[E, S] = optic.replace(a)(s)

  /** The optic's read; defaults to the carrier seam's `getOption`. */
  def read(s: S): Option[A] = optic.getOption(s)

  /** Whether `s` holds a focus that does not read (corrupt data, a value the codec cannot decode),
    * as opposed to no focus. `false` (the default) for an optic with no such sources.
    */
  def readFails(s: S): Boolean = false

  /** On a hit `a`: `write(g)(s) == place(g(a))(s)`, or `g(a)`'s rejection when `g` refuses (`g`
    * maps by `f`, refusing where `refuse` is defined).
    */
  def modifyIsReadThenPlace(s: S, f: A => A, refuse: A => Option[E]): Boolean =
    val g: A => Conditional[E, A] = a => refuse(a).fold[Conditional[E, A]](f(a))(Conditional.reject)
    read(s).forall(a => write(g)(s) == g(a).fold(Conditional.rejectAll, place(_)(s)))

  /** When `place(a)(s)` succeeds with a `t` whose focus reads, `place(b)(t) == place(b)(s)`. */
  def placePlace(s: S, a: A, b: A): Boolean =
    place(a)(s).fold(_ => true, t => read(t).isEmpty || place(b)(t) == place(b)(s))

  /** When `place(a)(s)` succeeds with `t` and `t` reads back `a2`, `place(a2)(t) == t`. */
  def canonicalAfterWrite(s: S, a: A): Boolean =
    place(a)(s).fold(_ => true, t => read(t).forall(a2 => place(a2)(t) == t))

  /** On a hit `a`, `place(a)(s)` is not refused. */
  def readValueAccepted(s: S): Boolean =
    read(s).forall(a => !place(a)(s).isRejected)

  /** On a hit, `write(_ => reject(e))(s) == reject(e)`. */
  def refusalPropagates(s: S, e: E): Boolean =
    read(s).isEmpty || write(_ => Conditional.reject(e))(s) == Conditional.reject(e)

  /** `Strict`: a write that finds no focus is refused. */
  def strictMissReports(s: S, f: A => A): Boolean =
    mode != ConditionalMode.Strict || read(s).isDefined || write(f)(s).isRejected

  /** `Lenient`: a write that finds no focus returns the source unchanged. */
  def lenientMissPassesThrough(s: S, f: A => A): Boolean =
    mode != ConditionalMode.Lenient || read(s).isDefined || readFails(s) || write(f)(
      s
    ) == s

  /** Where the focus does not read, `write(f)(s)` is a rejection whatever the mode, and
    * `place(a)(s)` is that same rejection.
    */
  def readFailureRefuses(s: S, f: A => A, a: A): Boolean =
    !readFails(s) || {
      val refused = write(f)(s)
      refused.isRejected && place(a)(s) == refused
    }

  /** The read side (`getOrFail`): the focus, or the miss's pass-through value. On a miss that value
    * is what `write` returns: a rejection when `Strict` or when the focus does not read, the source
    * otherwise. On a hit `getOption` reads the same focus, and the source is not one whose focus
    * does not read.
    */
  def getOrFailConsistent(s: S, f: A => A): Boolean =
    optic
      .to(s)
      .fold(
        // The write ignores `f` on a miss and is a rejection (Strict, or a focus that does not
        // read) or `s` itself (Lenient). Where the miss carries a rejection, that is the failure
        // the read reports, and the write must report the same one. A composed optic's miss
        // carries its carrier's leftover (a pair), not its `T`, so only the written value is
        // checked there.
        miss =>
          val written = write(f)(s)
          val sameFailure = (miss: Any) match
            case reported: Rejection[?] => written == reported
            case _                      => true
          sameFailure && written == write(a => a)(s) && (
            if mode == ConditionalMode.Strict || readFails(s) then
              (written: Any).isInstanceOf[Rejection[?]]
            else written == s
          )
        ,
        (_, a) => read(s).contains(a) && !readFails(s),
      )

  /** The fallible read (`optic.read`, what callers of `CanRead` get) agrees with [[read]] on a hit
    * and with the write on a miss: a rejection is the very failure every write refuses with, and
    * `None` means the write passes the source through unchanged.
    */
  def readMatchesWrite(s: S, f: A => A): Boolean =
    val written = write(f)(s)
    optic
      .read(s)
      .fold(
        failures => read(s).isEmpty && written == new Rejection(failures),
        {
          case Some(a) => read(s).contains(a)
          case None    => read(s).isEmpty && written == s
        },
      )

/** Law equation for an all-or-nothing fallible traversal (`Traversal.conditional`, eo-circe's
  * `JsonTraversal`): a write whose foci may be refused either rewrites every focus or is one
  * rejection carrying every refusal — never a partially written source. A source may also carry
  * refusals of its own (an unreadable element, a strict miss): those are what `modify(identity)`
  * refuses with, and every write refuses with them too. Like [[ConditionalWriteLaws]] it assumes no
  * round trip: a successful write is checked for being canonical, not for reading back `f`'s
  * values.
  */
trait ConditionalTraversalLaws[S, E, A]:
  /** The traversal under test. */
  def traversal: Optic[S, Conditional[E, S], A, Conditional[E, A], MultiFocus[PSVec]]

  /** The write under test: `traversal.modify` by default. A module with its own fused write
    * overrides it, so the laws check what callers run against the carrier seam's reads.
    */
  def write(f: A => Conditional[E, A])(s: S): Conditional[E, S] = traversal.modify(f)(s)

  /** Each focus is mapped by `f`, or refused with `refuse(a)` when that is defined. If neither a
    * focus nor the source refuses, the write succeeds with a `t` that rewriting its own foci leaves
    * unchanged; otherwise it is a rejection whose failures are exactly the source's own refusals
    * and the focus refusals — the latter in focus order. Precondition: the traversal's write
    * accepts every value `f` returns (a refusal comes from `refuse` or from the source).
    */
  def allOrNothing(s: S, f: A => A, refuse: A => Option[E]): Boolean =
    val g: A => Conditional[E, A] = a => refuse(a).fold[Conditional[E, A]](f(a))(Conditional.reject)
    val written = traversal.all(s).map(g)
    val refusals = written.flatMap(_.fold(_.toChain.toList, _ => Nil))
    val intrinsic = write(identity[A])(s).fold(_.toChain.toList, _ => Nil)
    write(g)(s)
      .fold(
        es => {
          val all = es.toChain.toList
          all.size == refusals.size + intrinsic.size &&
          all.diff(intrinsic) == refusals
        },
        t => refusals.isEmpty && intrinsic.isEmpty && write(identity[A])(t) == t,
      )

  /** What the source's elements refuse on their own, in element order — an unreadable element's
    * read failure, a strict element miss — when the fixture can say (it knows the element optic);
    * `None` (the default) leaves [[unreadableElementsRefuse]] vacuous.
    */
  def elementRefusals(s: S): Option[List[E]] = None

  /** An element that refuses on its own (an unreadable one: there is no focus for `f` to map, and
    * its address is not written over by a `modify`) refuses the whole write with its own failure,
    * whatever `f` is: the rejection's failures are exactly the elements' own refusals, and the
    * write succeeds only when there are none. Precondition: as for [[allOrNothing]].
    */
  def unreadableElementsRefuse(s: S, f: A => A): Boolean =
    elementRefusals(s).forall { expected =>
      write(a => f(a): Conditional[E, A])(s)
        .fold(es => es.toChain.toList == expected, _ => expected.isEmpty)
    }

/** Law equation for lifting a total lens into a fallible chain (`.conditional`): composing the
  * lifted lens with a fallible optic writes through the inner optic at the lens's focus, then puts
  * the result back with the lens — or reports the inner optic's rejection.
  */
trait WriteComposeLaws[S, E, A, C]:
  /** The total outer lens. */
  def lens: PLens[S, S, A, A]

  /** The fallible inner optic. */
  def inner: ConditionalOptional[A, E, C]

  /** `(lens.conditional ∘ inner).replace(c)(s) == inner.replace(c)(lens.get(s)).map(lens.replace(_)(s))`.
    */
  def composeReplace(s: S, c: C): Boolean =
    lens.conditional[E].andThen(inner).replace(c)(s) ==
      inner.replace(c)(lens.get(s)).map(lens.replace(_)(s))

  /** The same equation through `lens.andThen(inner)`, whose overload implies `.conditional[E]`. */
  def impliedComposeReplace(s: S, c: C): Boolean =
    lens.andThen(inner).replace(c)(s) == inner.replace(c)(lens.get(s)).map(lens.replace(_)(s))
