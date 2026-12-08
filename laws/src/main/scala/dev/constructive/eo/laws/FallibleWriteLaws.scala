package dev.constructive.eo
package laws

import _root_.dev.constructive.eo.data.{
  Affine,
  BiAffine,
  MissMode,
  MultiFocus,
  PSVec,
  Rejection,
  Written
}

import optics.{BiOptional, Optic, PLens}

/** Law equations for a fallible single-focus optic — any `BiAffine`-carried optic whose writes
  * return `Written[E, S]`: the new source or a rejection (a [[optics.BiOptional]], or a module
  * optic such as eo-circe's `JsonPrism`) — together with the `MissMode` it declares. Its read has
  * three states: missing, unreadable (the focus is there but does not read) and readable (a hit).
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
  *   - [[getOrFailConsistent]] — the read and the write agree on a miss and on an unreadable focus.
  *   - [[unreadableModifyRefuses]] — a `modify` refuses an unreadable focus, in either mode:
  *     `MissMode` governs absence only, so corrupt data never passes through silently.
  *   - [[unreadablePlaceOverwrites]] — a whole-focus write on an unreadable focus does not read the
  *     old focus: it never reports the read failure.
  *
  * [[placePlace]] and [[canonicalAfterWrite]] also cover unreadable sources when the generator
  * produces them (a codec that writes what it cannot read back, such as eo-circe's `Pos`).
  *
  * The laws write through [[write]] and [[place]], which default to the carrier seam (`modify`, and
  * `BiAffine.placed` for the whole-focus write). A module whose own fused writes differ from the
  * seam — eo-circe's `place` never decodes the old focus — overrides them, so the laws check what
  * callers call.
  *
  * Equality is `==` on `S` and on `Written` (a `Rejection` compares its failures).
  */
trait FallibleWriteLaws[S, A, E]:
  /** The optic under test, as its bare `Optic` supertype: reads and misses go through its seam. */
  def optic: Optic[S, Written[E, S], A, Written[E, A], BiAffine]

  /** The miss handling the optic declares. */
  def mode: MissMode

  /** The optic's modify; defaults to the carrier seam. */
  def write(f: A => Written[E, A])(s: S): Written[E, S] = optic.modify(f)(s)

  /** The optic's whole-focus write; defaults to the carrier seam (`BiAffine.placed`: a hit or an
    * unreadable focus is overwritten).
    */
  def place(a: A)(s: S): Written[E, S] =
    val o = optic
    o.from(o.to(s).placed[Written[E, A]](a))

  private def isMiss(s: S): Boolean = optic.to(s).isInstanceOf[BiAffine.Miss[?]]

  /** The read failure (the optic's pass-through value), when the focus is unreadable. */
  private def unreadable(s: S): Option[Any] = optic.to(s) match
    case u: BiAffine.Unreadable[?] => Some(u.fst)
    case _                         => None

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
    mode != MissMode.Strict || !isMiss(s) || write(f)(s).isRejected

  /** `Lenient`: a write that finds no focus returns the source unchanged. */
  def lenientMissPassesThrough(s: S, f: A => A): Boolean =
    mode != MissMode.Lenient || !isMiss(s) || write(f)(s) == s

  /** The read side (`getOrFail`): the focus, or the pass-through value. On a miss that value is
    * what `write` returns, a rejection when `Strict` and the source when `Lenient`; on an
    * unreadable focus it is the read failure, which `write` returns in either mode; on a hit
    * `getOption` reads the same focus.
    */
  def getOrFailConsistent(s: S, f: A => A): Boolean =
    optic.to(s) match
      case m: BiAffine.Miss[?] =>
        write(f)(s) == m.fst && (mode match
          case MissMode.Strict  => m.fst.isInstanceOf[Rejection[?]]
          case MissMode.Lenient => m.fst == s)
      case u: BiAffine.Unreadable[?] => write(f)(s) == u.fst && optic.getOption(s).isEmpty
      case h: BiAffine.Hit[?, A]     => optic.getOption(s).contains(h.b)

  /** On an unreadable focus, `write(f)(s)` is a rejection whatever the mode. */
  def unreadableModifyRefuses(s: S, f: A => A): Boolean =
    unreadable(s).forall(_ => write(f)(s).isRejected)

  /** On an unreadable focus with read failure `r`, `place(a)(s) != r`: the whole-focus write
    * overwrites without reading, so it succeeds or refuses `a` itself, like a `place` on a hit.
    */
  def unreadablePlaceOverwrites(s: S, a: A): Boolean =
    unreadable(s).forall(r => place(a)(s) != r)

/** Law equation for an all-or-nothing fallible traversal (`Traversal.failing`, eo-circe's
  * `JsonTraversal`): a write whose foci may be refused either rewrites every focus or is one
  * rejection carrying every refusal — never a partially written source. A source may also carry
  * refusals of its own (an unreadable element, a strict miss): those are what `modify(identity)`
  * refuses with, and every write refuses with them too. Like [[FallibleWriteLaws]] it assumes no
  * round trip: a successful write is checked for being canonical, not for reading back `f`'s
  * values.
  */
trait FallibleTraversalLaws[S, A, E]:
  /** The traversal under test. */
  def traversal: Optic[S, Written[E, S], A, Written[E, A], MultiFocus[PSVec]]

  /** Each focus is mapped by `f`, or refused with `refuse(a)` when that is defined. If neither a
    * focus nor the source refuses, the write succeeds with a `t` that rewriting its own foci leaves
    * unchanged; otherwise it is a rejection whose failures are exactly the source's own refusals
    * and the focus refusals — the latter in focus order. Precondition: the traversal's write
    * accepts every value `f` returns (a refusal comes from `refuse` or from the source).
    */
  def allOrNothing(s: S, f: A => A, refuse: A => Option[E]): Boolean =
    val g: A => Written[E, A] = a => refuse(a).fold[Written[E, A]](f(a))(Written.reject)
    val written = traversal.all(s).map(g)
    val refusals = written.flatMap(_.fold(_.toChain.toList, _ => Nil))
    val intrinsic = traversal.modify(identity[A])(s).fold(_.toChain.toList, _ => Nil)
    traversal
      .modify(g)(s)
      .fold(
        es => {
          val all = es.toChain.toList
          all.size == refusals.size + intrinsic.size &&
          all.diff(intrinsic) == refusals
        },
        t => refusals.isEmpty && intrinsic.isEmpty && traversal.modify(identity[A])(t) == t,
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
      traversal
        .modify(a => f(a): Written[E, A])(s)
        .fold(es => es.toChain.toList == expected, _ => expected.isEmpty)
    }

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
