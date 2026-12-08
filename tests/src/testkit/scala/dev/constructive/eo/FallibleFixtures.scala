package dev.constructive.eo

import data.{MissMode, MultiFocus, PSVec, Written}
import optics.{BiOptional, Lens, Optic, Optional, PLens, Traversal}

/** Fallible-write fixtures shared by the munit law suite and the specs2 negative-fixture spec.
  *
  * The lawful ones focus the head of a list of non-negative quantities (the suite generates sources
  * accordingly); a write of a negative value is refused. The `N*` fixtures are deliberately
  * unlawful, each failing one law of `FallibleWriteLaws` / `FallibleTraversalLaws` — see
  * `UnlawfulFixturesSpec`.
  */
object FallibleFixtures:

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

  /** A total head-of-pair Optional lifted with `.failing`: never refuses, lenient on a miss. */
  val liftedHead: BiOptional[List[Int], Int, String] =
    Optional[List[Int], List[Int], Int, Int](
      l => l.headOption.toRight(l),
      { case (l, h) => h :: l.tail },
    ).failing[String]

  /** Every element, all-or-nothing. */
  val eachFailing: Traversal[List[Int], Written[String, List[Int]], Int, Written[String, Int]] =
    Traversal.each[List, Int].failing[String]

  /** The list inside a pair, as the total outer of a fallible chain. */
  val listLens: PLens[(String, List[Int]), (String, List[Int]), List[Int], List[Int]] =
    Lens[(String, List[Int]), List[Int]](_._2, (p, l) => (p._1, l))

  // ---- Negative fixtures --------------------------------------------------------------------

  /** N1: a refused write silently keeps the old focus instead of reporting. */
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

  /** N6: a rebuild that drops an incoming rejection and writes the source back anyway. */
  val n6DropsRejection: BiOptional[List[Int], Int, String] =
    Optional[List[Int], Written[String, List[Int]], Int, Written[String, Int]](
      l => l.headOption.toRight(Written.reject("empty")),
      { case (l, b) => b.fold(_ => l, h => h :: l.tail) },
    )
