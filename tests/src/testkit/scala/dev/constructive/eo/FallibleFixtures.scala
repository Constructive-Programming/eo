package dev.constructive.eo

import data.{Affine, BiAffine, MissMode, MultiFocus, PSVec, Written}
import optics.{BiOptional, Iso, Lens, Optic, Optional, PLens, Prism, Traversal}

/** Fallible-write fixtures shared by the munit law suite and the specs2 negative-fixture spec.
  *
  * The lawful ones focus the head of a list of non-negative quantities (the suite generates sources
  * accordingly); a write of a negative value is refused. The `N*` fixtures are deliberately
  * unlawful, each failing one law of `FallibleWriteLaws` / `FallibleTraversalLaws` — see
  * `UnlawfulFixturesSpec`.
  */
object FallibleFixtures:

  /** A fallible single-focus optic on a list of quantities, as the laws see it. */
  type FallibleList =
    Optic[List[Int], Written[String, List[Int]], Int, Written[String, Int], BiAffine]

  private def refuseNegative(l: List[Int], h: Int): Written[String, List[Int]] =
    if h < 0 then Written.reject(s"negative: $h") else h :: l.tail

  /** Head of a list; a `Strict` miss (empty list) is a rejection, a `Lenient` one the list. */
  def head(mode: MissMode): BiOptional[List[Int], Int, String] =
    Optional.fallible[List[Int], Int, String](
      l =>
        l.headOption
          .toRight(if mode == MissMode.Strict then Written.reject("empty") else l),
      refuseNegative,
    )

  /** Head of a list where a negative head is corrupt data: a three-way read (missing, unreadable,
    * readable) built with [[BiOptional.apply]]. A write of a negative value is refused; a `replace`
    * overwrites a corrupt head.
    */
  def checkedHead(mode: MissMode): BiOptional[List[Int], Int, String] =
    checkedHeadWith(mode, refuseNegative)

  private def checkedHeadWith(
      mode: MissMode,
      write: (List[Int], Int) => Written[String, List[Int]],
  ): BiOptional[List[Int], Int, String] =
    BiOptional[List[Int], Int, String](
      {
        case Nil =>
          BiOptional.miss(if mode == MissMode.Strict then Written.reject("empty") else Nil)
        case l @ (h :: _) if h < 0 => BiOptional.unreadable(l, s"corrupt: $h")
        case l @ (h :: _)          => BiOptional.hit(l, h)
      },
      write,
    )

  /** Every inner list's [[checkedHead]], all-or-nothing: an outer `Traversal.failing` composed with
    * the fallible optic, so an element can be missing or unreadable.
    */
  def eachCheckedHead(
      mode: MissMode
  ): Optic[List[List[Int]], Written[String, List[List[Int]]], Int, Written[String, Int], MultiFocus[
    PSVec
  ]] =
    Traversal.each[List, List[Int]].failing[String].andThen(checkedHead(mode))

  /** What [[eachCheckedHead]]'s elements refuse on their own, in element order: a negative head's
    * read failure, and an empty row's miss when strict. For `elementRefusals`.
    */
  def checkedHeadRefusals(mode: MissMode)(grid: List[List[Int]]): List[String] =
    grid.flatMap {
      case Nil             => if mode == MissMode.Strict then List("empty") else Nil
      case h :: _ if h < 0 => List(s"corrupt: $h")
      case _               => Nil
    }

  /** A total head-of-pair Optional lifted with `.failing`: never refuses, lenient on a miss. */
  val liftedHead: BiOptional[List[Int], Int, String] =
    Optional[List[Int], List[Int], Int, Int](
      l => l.headOption.toRight(l),
      { case (l, h) => h :: l.tail },
    ).failing[String]

  /** A Prism lifted with `.failing` (via `Composer[Either, Affine]`): never refuses, lenient on a
    * `Left`.
    */
  val liftedRight: BiOptional[Either[String, Int], Int, String] =
    Prism[Either[String, Int], Int](
      {
        case Right(i) => Right(i)
        case l        => Left(l)
      },
      Right(_),
    ).failing[String]

  /** An Iso lifted with `.failing` (via the Tuple2 fallback composer): always a hit, never refuses.
    */
  val liftedSwap: BiOptional[(Int, String), (String, Int), String] =
    Iso[(Int, String), (Int, String), (String, Int), (String, Int)](_.swap, _.swap).failing[String]

  /** A fused fallible chain: the total `listLens`, lifted, then the fallible [[head]]. */
  def composedHead(mode: MissMode): BiOptional[(String, List[Int]), Int, String] =
    listLens.failing[String].andThen(head(mode))

  /** Every element, all-or-nothing. */
  val eachFailing: Traversal[List[Int], Written[String, List[Int]], Int, Written[String, Int]] =
    Traversal.each[List, Int].failing[String]

  /** The list inside a pair, as the total outer of a fallible chain. */
  val listLens: PLens[(String, List[Int]), (String, List[Int]), List[Int], List[Int]] =
    Lens[(String, List[Int]), List[Int]](_._2, (p, l) => (p._1, l))

  // ---- Negative fixtures --------------------------------------------------------------------

  /** N1: a refused write silently keeps the old focus instead of reporting — its result depends on
    * the focus it replaces.
    */
  val n1SilentPassThrough: BiOptional[List[Int], Int, String] =
    Optional.fallible[List[Int], Int, String](
      l => l.headOption.toRight(Written.reject("empty")),
      (l, h) => if h < 0 then l else h :: l.tail,
    )

  /** N2: a multi-focus write that keeps the refused foci and writes the rest. */
  val n2PartialTraversal
      : Optic[List[Int], Written[String, List[Int]], Int, Written[String, Int], MultiFocus[PSVec]] =
    new Traversal[List[Int], Written[String, List[Int]], Int, Written[String, Int]]:
      type X = List[Int]
      def to(l: List[Int]): MultiFocus[PSVec][X, Int] = MultiFocus(l, PSVec.from(l))
      def from(xb: MultiFocus[PSVec][X, Written[String, Int]]): Written[String, List[Int]] =
        xb.context.zip(xb.foci.toList).map((old, w) => w.fold(_ => old, identity))

  /** N3: refuses every write. */
  val n3RejectsEverything: BiOptional[List[Int], Int, String] =
    Optional.fallible[List[Int], Int, String](
      l => l.headOption.toRight(Written.reject("empty")),
      (_, _) => Written.reject("refused"),
    )

  /** N4: declared `Strict` but passes a miss through — [[head]] in `Lenient` mode. */
  val n4StrictPassesThrough: BiOptional[List[Int], Int, String] = head(MissMode.Lenient)

  /** N5: declared `Lenient` but rejects a miss — [[head]] in `Strict` mode. */
  val n5LenientRejects: BiOptional[List[Int], Int, String] = head(MissMode.Strict)

  /** N5, second shape: declared `Lenient` but invents a document on a miss. */
  val n5LenientInvents: BiOptional[List[Int], Int, String] =
    Optional.fallible[List[Int], Int, String](l => l.headOption.toRight(List(0)), refuseNegative)

  /** N6: ignores a refusal — when the function refuses, it returns the source unchanged. */
  val n6IgnoresRefusal: FallibleList =
    Optional[List[Int], Written[String, List[Int]], Int, Written[String, Int]](
      l => l.headOption.toRight(Written.reject("empty")),
      { case (l, b) => b.fold(_ => l, h => h :: l.tail) },
    ).morph[BiAffine]

  /** N7: the read reports one failure on a miss, the write another. */
  val n7MissDisagrees: FallibleList =
    new FallibleList:
      type X = (Written[String, List[Int]], List[Int])
      def to(l: List[Int]): BiAffine[X, Int] = l match
        case h :: _ => new BiAffine.Hit[X, Int](l, h)
        case Nil    => new BiAffine.Miss[X](Written.reject("empty"))
      def from(xb: BiAffine[X, Written[String, Int]]): Written[String, List[Int]] = xb match
        case h: BiAffine.Hit[X, Written[String, Int]] =>
          Written.rebuildWith(h.b)(a => refuseNegative(h.snd, a))
        case _ => Written.reject("missing")

  /** N8: the verdict depends on the focus being replaced — a write may not lower the head. */
  val n8NoDecrease: BiOptional[List[Int], Int, String] =
    Optional.fallible[List[Int], Int, String](
      l => l.headOption.toRight(Written.reject("empty")),
      (l, h) => if h < l.head then Written.reject(s"decrease: $h") else h :: l.tail,
    )

  /** N9: a fused modify that skips the write's validation (a negative head is written), so modify
    * and place disagree. A module-style override of the laws' `write`, not an optic.
    */
  def n9ModifySkipsValidation(f: Int => Written[String, Int])(
      l: List[Int]
  ): Written[String, List[Int]] =
    l match
      case h :: t => Written.rebuildWith(f(h))(_ :: t)
      case Nil    => Written.reject("empty")

  /** N10: a write that inserts instead of replacing — the focus is prepended, the old one kept. */
  val n10Inserts: BiOptional[List[Int], Int, String] =
    Optional.fallible[List[Int], Int, String](
      l => l.headOption.toRight(Written.reject("empty")),
      (l, h) => if h < 0 then Written.reject(s"negative: $h") else h :: l,
    )

  /** N11: the circe bug — a `Lenient` fused modify that passes an unreadable (corrupt) head through
    * unchanged instead of refusing it. A module-style override of the laws' `write` over
    * [[checkedHead]], not an optic.
    */
  def n11LenientPassesUnreadable(f: Int => Written[String, Int])(
      l: List[Int]
  ): Written[String, List[Int]] =
    l match
      case h :: _ if h >= 0 => Written.rebuildWith(f(h))(refuseNegative(l, _))
      case _                => l

  /** N12: a whole-focus write that refuses an unreadable focus with its read failure — it reads the
    * old focus instead of overwriting it.
    */
  val n12PlaceRefusesUnreadable: BiOptional[List[Int], Int, String] =
    checkedHeadWith(
      MissMode.Strict,
      (l, h) => if l.head < 0 then Written.reject(s"corrupt: ${l.head}") else refuseNegative(l, h),
    )

  /** N13: an all-or-nothing traversal over every row's head that skips an unreadable (negative)
    * head: the row is kept as it is instead of refusing the write with its read failure.
    */
  val n13SkipsUnreadableElements
      : Optic[List[List[Int]], Written[String, List[List[Int]]], Int, Written[
        String,
        Int,
      ], MultiFocus[PSVec]] =
    new Traversal[List[List[Int]], Written[String, List[List[Int]]], Int, Written[String, Int]]:
      type X = List[List[Int]]
      def to(g: List[List[Int]]): MultiFocus[PSVec][X, Int] =
        MultiFocus(g, PSVec.from(g.collect { case h :: _ if h >= 0 => h }))
      def from(xb: MultiFocus[PSVec][X, Written[String, Int]]): Written[String, List[List[Int]]] =
        val foci = xb.foci.toList.iterator
        xb.context.map {
          case h :: t if h >= 0 => foci.next().getOrElse(h) :: t
          case row              => row
        }
