package dev.constructive.eo

import data.{Affine, Conditional, ConditionalMode, MultiFocus, PSVec}
import optics.{
  ConditionalOptional,
  ConditionalPrism,
  Iso,
  Lens,
  Optic,
  Optional,
  PLens,
  Prism,
  Traversal
}

/** Fallible-write fixtures shared by the munit law suite and the specs2 negative-fixture spec.
  *
  * The lawful ones focus the head of a list of non-negative quantities (the suite generates sources
  * accordingly); a write of a negative value is refused. The `N*` fixtures are deliberately
  * unlawful, each failing one law of `ConditionalWriteLaws` / `ConditionalTraversalLaws` — see
  * `UnlawfulFixturesSpec`.
  */
object ConditionalFixtures:

  /** A fallible single-focus optic on a list of quantities, as the laws see it. */
  type ConditionalList =
    Optic[List[Int], Conditional[String, List[Int]], Int, Conditional[String, Int], Affine]

  /** A fallible multi-focus optic on a grid of quantities, as the laws see it. */
  type ConditionalGrid =
    Optic[
      List[List[Int]],
      Conditional[String, List[List[Int]]],
      Int,
      Conditional[String, Int],
      MultiFocus[
        PSVec
      ]
    ]

  private def refuseNegative(l: List[Int], h: Int): Conditional[String, List[Int]] =
    if h < 0 then Conditional.reject(s"negative: $h") else h :: l.tail

  /** Head of a list; a `Strict` miss (empty list) is a rejection, a `Lenient` one the list. */
  def head(mode: ConditionalMode): ConditionalOptional[List[Int], String, Int] =
    Optional.conditional[List[Int], String, Int](
      l =>
        l.headOption
          .toRight(if mode == ConditionalMode.Strict then Conditional.reject("empty") else l),
      refuseNegative,
    )

  /** Head of a list where a negative head is corrupt data. Three read outcomes, all on the plain
    * `Affine` carrier: no head (`mode` decides), a head that does not read (a rejection in either
    * mode) and a hit. A write of a negative value is refused.
    */
  def checkedHead(mode: ConditionalMode): ConditionalOptional[List[Int], String, Int] =
    Optional.conditional[List[Int], String, Int](
      {
        case Nil =>
          Left(if mode == ConditionalMode.Strict then Conditional.reject("empty") else Nil)
        case h :: _ if h < 0 => Left(Conditional.reject(s"corrupt: $h"))
        case h :: _          => Right(h)
      },
      refuseNegative,
    )

  /** The sources whose head does not read under [[checkedHead]]: the laws' `readFails`. */
  def corruptHead(l: List[Int]): Boolean = l.headOption.exists(_ < 0)

  /** Every inner list's [[checkedHead]], all-or-nothing: an outer `Traversal.conditional` composed
    * with the fallible optic, so an element can be missing or unreadable.
    */
  def eachCheckedHead(mode: ConditionalMode): ConditionalGrid =
    Traversal.each[List, List[Int]].conditional[String].andThen(checkedHead(mode))

  /** What [[eachCheckedHead]]'s elements refuse on their own, in element order: a negative head's
    * read failure, and an empty row's miss when strict. For `elementRefusals`.
    */
  def checkedHeadRefusals(mode: ConditionalMode)(grid: List[List[Int]]): List[String] =
    grid.flatMap {
      case Nil             => if mode == ConditionalMode.Strict then List("empty") else Nil
      case h :: _ if h < 0 => List(s"corrupt: $h")
      case _               => Nil
    }

  /** A port number in a string, as a fallible prism: reading fails on anything that is not a port,
    * and building refuses a number out of range. Every miss is a read failure.
    */
  val port: ConditionalPrism[String, String, Int] =
    Prism.conditional[String, String, Int](
      s => s.toIntOption.filter(validPort).toRight(Conditional.reject(s"not a port: $s")),
      n => if validPort(n) then n.toString else Conditional.reject(s"out of range: $n"),
    )

  private def validPort(n: Int): Boolean = n >= 0 && n <= 65535

  /** A total head-of-pair Optional lifted with `.conditional`: never refuses, lenient on a miss. */
  val liftedHead: ConditionalOptional[List[Int], String, Int] =
    Optional[List[Int], List[Int], Int, Int](
      l => l.headOption.toRight(l),
      { case (l, h) => h :: l.tail },
    ).conditional[String]

  /** A Prism lifted with `.conditional` (via `Composer[Either, Affine]`): never refuses, lenient on
    * a `Left`.
    */
  val liftedRight: ConditionalOptional[Either[String, Int], String, Int] =
    Prism[Either[String, Int], Int](
      {
        case Right(i) => Right(i)
        case l        => Left(l)
      },
      Right(_),
    ).conditional[String]

  /** An Iso lifted with `.conditional` (via the Tuple2 fallback composer): always a hit, never
    * refuses.
    */
  val liftedSwap: ConditionalOptional[(Int, String), String, (String, Int)] =
    Iso[(Int, String), (Int, String), (String, Int), (String, Int)](_.swap, _.swap)
      .conditional[String]

  /** A fused fallible chain: the total `listLens`, lifted, then the fallible [[head]]. */
  def composedHead(mode: ConditionalMode): ConditionalOptional[(String, List[Int]), String, Int] =
    listLens.conditional[String].andThen(head(mode))

  /** [[composedHead]] through the `andThen` overload that implies `.conditional[String]`. */
  def impliedHead(mode: ConditionalMode): ConditionalOptional[(String, List[Int]), String, Int] =
    listLens.andThen(head(mode))

  /** The `Right` side through an `Option`-shaped prism ([[optics.PickMendPrism]]), then the
    * fallible [[head]]: the `andThen` overload that implies `.conditional[String]` on a pick prism.
    */
  def impliedPickHead(
      mode: ConditionalMode
  ): ConditionalOptional[Either[String, List[Int]], String, Int] =
    Prism.optional[Either[String, List[Int]], List[Int]](_.toOption, Right(_)).andThen(head(mode))

  /** [[eachCheckedHead]] through the `andThen` overload that implies `.conditional[String]`. */
  def eachCheckedHeadImplied(mode: ConditionalMode): ConditionalGrid =
    Traversal.each[List, List[Int]].andThen(checkedHead(mode))

  /** Every element, all-or-nothing. */
  val eachFailing
      : Traversal[List[Int], Conditional[String, List[Int]], Int, Conditional[String, Int]] =
    Traversal.each[List, Int].conditional[String]

  /** The list inside a pair, as the total outer of a fallible chain. */
  val listLens: PLens[(String, List[Int]), (String, List[Int]), List[Int], List[Int]] =
    Lens[(String, List[Int]), List[Int]](_._2, (p, l) => (p._1, l))

  // ---- Negative fixtures --------------------------------------------------------------------

  /** N1: a refused write silently keeps the old focus instead of reporting — its result depends on
    * the focus it replaces.
    */
  val n1SilentPassThrough: ConditionalOptional[List[Int], String, Int] =
    Optional.conditional[List[Int], String, Int](
      l => l.headOption.toRight(Conditional.reject("empty")),
      (l, h) => if h < 0 then l else h :: l.tail,
    )

  /** N2: a multi-focus write that keeps the refused foci and writes the rest. */
  val n2PartialTraversal
      : Optic[List[Int], Conditional[String, List[Int]], Int, Conditional[String, Int], MultiFocus[
        PSVec
      ]] =
    new Traversal[List[Int], Conditional[String, List[Int]], Int, Conditional[String, Int]]:
      type X = List[Int]
      def to(l: List[Int]): MultiFocus[PSVec][X, Int] = MultiFocus(l, PSVec.from(l))
      def from(xb: MultiFocus[PSVec][X, Conditional[String, Int]]): Conditional[String, List[Int]] =
        xb.context.zip(xb.foci.toList).map((old, w) => w.fold(_ => old, identity))

  /** N3: refuses every write. */
  val n3RejectsEverything: ConditionalOptional[List[Int], String, Int] =
    Optional.conditional[List[Int], String, Int](
      l => l.headOption.toRight(Conditional.reject("empty")),
      (_, _) => Conditional.reject("refused"),
    )

  /** N4: declared `Strict` but passes a miss through — [[head]] in `Lenient` mode. */
  val n4StrictPassesThrough: ConditionalOptional[List[Int], String, Int] = head(
    ConditionalMode.Lenient
  )

  /** N5: declared `Lenient` but rejects a miss — [[head]] in `Strict` mode. */
  val n5LenientRejects: ConditionalOptional[List[Int], String, Int] = head(ConditionalMode.Strict)

  /** N5, second shape: declared `Lenient` but invents a document on a miss. */
  val n5LenientInvents: ConditionalOptional[List[Int], String, Int] =
    Optional.conditional[List[Int], String, Int](l => l.headOption.toRight(List(0)), refuseNegative)

  /** N6: ignores a refusal — when the function refuses, it returns the source unchanged. */
  val n6IgnoresRefusal: ConditionalOptional[List[Int], String, Int] =
    Optional[List[Int], Conditional[String, List[Int]], Int, Conditional[String, Int]](
      l => l.headOption.toRight(Conditional.reject("empty")),
      { case (l, b) => b.fold(_ => l, h => h :: l.tail) },
    )

  /** N7: the read reports one failure on a miss, the write another. */
  val n7MissDisagrees: ConditionalList =
    new ConditionalList:
      type X = (Conditional[String, List[Int]], List[Int])
      def to(l: List[Int]): Affine[X, Int] = l match
        case h :: _ => new Affine.Hit[X, Int](l, h)
        case Nil    => new Affine.Miss[X](Conditional.reject("empty"))
      def from(xb: Affine[X, Conditional[String, Int]]): Conditional[String, List[Int]] = xb match
        case _: Affine.Miss[X]                          => Conditional.reject("missing")
        case h: Affine.Hit[X, Conditional[String, Int]] =>
          Conditional.rebuildWith(h.b)(a => refuseNegative(h.snd, a))

  /** N8: the verdict depends on the focus being replaced — a write may not lower the head. */
  val n8NoDecrease: ConditionalOptional[List[Int], String, Int] =
    Optional.conditional[List[Int], String, Int](
      l => l.headOption.toRight(Conditional.reject("empty")),
      (l, h) => if h < l.head then Conditional.reject(s"decrease: $h") else h :: l.tail,
    )

  /** N9: a fused modify that skips the write's validation (a negative head is written), so modify
    * and place disagree. A module-style override of the laws' `write`, not an optic.
    */
  def n9ModifySkipsValidation(f: Int => Conditional[String, Int])(
      l: List[Int]
  ): Conditional[String, List[Int]] =
    l match
      case h :: t => Conditional.rebuildWith(f(h))(_ :: t)
      case Nil    => Conditional.reject("empty")

  /** N10: a write that inserts instead of replacing — the focus is prepended, the old one kept. */
  val n10Inserts: ConditionalOptional[List[Int], String, Int] =
    Optional.conditional[List[Int], String, Int](
      l => l.headOption.toRight(Conditional.reject("empty")),
      (l, h) => if h < 0 then Conditional.reject(s"negative: $h") else h :: l,
    )

  /** N11: the circe bug — a `Lenient` fused modify that passes an unreadable (corrupt) head through
    * unchanged instead of refusing it. A module-style override of the laws' `write` over
    * [[checkedHead]], not an optic.
    */
  def n11LenientPassesUnreadable(f: Int => Conditional[String, Int])(
      l: List[Int]
  ): Conditional[String, List[Int]] =
    l match
      case h :: _ if h >= 0 => Conditional.rebuildWith(f(h))(refuseNegative(l, _))
      case _                => l

  /** N12: a whole-focus write that overwrites a head it cannot read, where the modify refuses it —
    * a `place` that is not a partial put. A module-style override of the laws' `place`.
    */
  def n12PlaceOverwritesUnreadable(a: Int)(l: List[Int]): Conditional[String, List[Int]] =
    if l.isEmpty then Conditional.reject("empty") else refuseNegative(l, a)

  /** N13: an all-or-nothing traversal over every row's head that skips an unreadable (negative)
    * head: the row is kept as it is instead of refusing the write with its read failure.
    */
  val n13SkipsUnreadableElements: ConditionalGrid =
    new Traversal[
      List[List[Int]],
      Conditional[String, List[List[Int]]],
      Int,
      Conditional[String, Int]
    ]:
      type X = List[List[Int]]
      def to(g: List[List[Int]]): MultiFocus[PSVec][X, Int] =
        MultiFocus(g, PSVec.from(g.collect { case h :: _ if h >= 0 => h }))
      def from(
          xb: MultiFocus[PSVec][X, Conditional[String, Int]]
      ): Conditional[String, List[List[Int]]] =
        val foci = xb.foci.toList.iterator
        xb.context.map {
          case h :: t if h >= 0 => foci.next().getOrElse(h) :: t
          case row              => row
        }
