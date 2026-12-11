package dev.constructive.eo

import cats.{Functor, Representable}

import optics.{AffineFold, PickFold}
import ConditionalFixtures.*
import data.{Affine, Conditional, ConditionalMode, ModifyF, MultiFocus, PSVec}
import laws.{
  AffineFoldLaws,
  ConditionalTraversalLaws,
  ConditionalWriteLaws,
  LensLaws,
  OptionalLaws,
  TargetingLaws,
}
import laws.data.ModifyFLaws

/** Negative fixtures: deliberately UNLAWFUL instances asserted to FAIL specific laws.
  *
  * Discipline registrations can only witness that lawful instances pass; they can never witness
  * that a law *discriminates*. A law-weakening mutation (a guard short-circuited to `false`, an
  * `&&` flipped to `||`) leaves every lawful instance passing, so the whole borrowed suite is blind
  * to it — mutation testing surfaced exactly three such survivors in `eo-laws`. Each fixture below
  * is minimally unlawful: it violates precisely the clause the mutant weakens, so the law method
  * must return `false` here, and any weakening of that clause flips the result to `true` and fails
  * this spec.
  *
  * See site/docs/quality-assurance/mutation-testing.md for the full story.
  *
  * The last fixture is a *semantic* one rather than a mutation-killing one: it pins the rebuild
  * shape of a broken Indexed algebra (sample ONE written focus at a lead index, rebuild every
  * position from it), so the pointwise-tabulation property is known to discriminate that shape
  * rather than merely to pass.
  *
  * The final block is the #99 control, and it inverts the pattern: the fixtures there are LAWFUL
  * and asserted to PASS their intrinsic law family, because the defect they carry — a resolution
  * mechanism aimed at the wrong slot — is invisible to every intrinsic law. `TargetingLaws`, which
  * compares the optic against an extrinsic reference accessor, must reject them.
  */
class UnlawfulFixturesSpec extends Specification:

  "AffineFoldLaws.missIsEmpty rejects a Miss/foldMap-inconsistent instance" >> {
    // covers: laws/AffineFoldLaws.scala missIsEmpty guard (ConditionalExpression → false).
    // Stateful `to`: the law's getOption sees a Miss, its foldMap then sees a Hit — an
    // impure, unlawful optic (purity is an implicit law). Unmutated law: Miss branch
    // compares foldMap(identity) = 7 with Monoid[Int].empty = 0 → false. Weakened guard
    // skips the Miss branch entirely → vacuously true → this expectation fails.
    val brokenAf: PickFold[Int, Int] =
      var calls = 0
      AffineFold[Int, Int] { _ =>
        calls += 1
        if calls == 1 then None else Some(7)
      }
    val laws = new AffineFoldLaws[Int, Int]:
      def af = brokenAf
    laws.missIsEmpty(0, identity) must beFalse
  }

  "ModifyFLaws.functorIdentity rejects a continuation-corrupting functor" >> {
    // covers: laws/data/ModifyFLaws.scala functorIdentity (&& → ||).
    // This functor preserves the source (first conjunct TRUE) but discards the mapped
    // continuation (second conjunct FALSE): && → false, || → true. `null.asInstanceOf[C]`
    // unboxes to 0 for C = Int, and the fixture's fn returns 7 ≠ 0.
    given broken: ForgetfulFunctor[ModifyF] with
      def map[X, B, C](fa: ModifyF[X, B], f: B => C): ModifyF[X, C] =
        ModifyF((fa.modifier._1, _ => null.asInstanceOf[C]))
    val laws = new ModifyFLaws[(Int, String), Int] {}
    laws.functorIdentity(1, _ => 7, "x") must beFalse
  }

  "ModifyFLaws.functorComposition rejects a first-call-corrupting functor" >> {
    // covers: laws/data/ModifyFLaws.scala functorComposition (&& → ||).
    // Corrupts only the FIRST map call — the inner map of the law's two-step lhs — so
    // lhs's continuation diverges from rhs's while both sources stay equal: first
    // conjunct TRUE, second FALSE. lhs._2(x) = g(null→0 + 1) = 2; rhs._2(x) =
    // g(f(fn("abc"))) = 3 + 1 + 1 = 5.
    given broken: ForgetfulFunctor[ModifyF] with
      var calls = 0
      def map[X, B, C](fa: ModifyF[X, B], f: B => C): ModifyF[X, C] =
        calls += 1
        if calls == 1 then ModifyF((fa.modifier._1, _ => null.asInstanceOf[C]))
        else ModifyF((fa.modifier._1, x => f(fa.modifier._2(x))))
    val laws = new ModifyFLaws[(Int, String), Int] {}
    laws.functorComposition(1, _.length, _ + 1, _ + 1, "abc") must beFalse
  }

  "Indexed round-trip probe rejects a lead-sampling rebuild" >> {
    // A deliberately broken algebra collapses both positions to its lead.
    // This negative control ensures the full-grid identity probe detects that collapse.
    case class Dup[A](a: A, b: A)
    given dupFunctor: Functor[Dup] with
      def map[A, B](fa: Dup[A])(f: A => B): Dup[B] = Dup(f(fa.a), f(fa.b))
    given dupRepresentable: Representable.Aux[Dup, Boolean] = new Representable[Dup]:
      type Representation = Boolean
      def F: Functor[Dup] = dupFunctor
      def index[A](fa: Dup[A]): Boolean => A = if _ then fa.a else fa.b
      def tabulate[A](f: Boolean => A): Dup[A] = Dup(f(true), f(false))

    val leadSampling = optics
      .Indexed
      .apply[Dup[Int], Dup[Int], Int, Int, Boolean, Unit](fa => ((), dupRepresentable.index(fa)))(
        (_, values) => Dup(values(true), values(true))
      )
    val lawful = optics.Indexed.representable[Dup, Int](dupRepresentable)
    val source = Dup(1, 2)
    (leadSampling.from(leadSampling.to(source)) == source) must beFalse
    (lawful.from(lawful.to(source)) == source) must beTrue
    (leadSampling.modify((_, n) => n * 10)(source) == dupFunctor.map(source)(_ * 10)) must beFalse
    (lawful.modify((_, n) => n * 10)(source) == dupFunctor.map(source)(_ * 10)) must beTrue
  }

  // ---- #99: LAWFUL but MIS-TARGETED optics --------------------------------
  //
  // The discriminator for TargetingLaws. An optic whose resolution landed on the wrong slot is a
  // perfect optic ONTO THAT SLOT: every intrinsic law family (get-put, put-get, put-put, modify
  // identity / fusion, the seam round-trips) holds, so `LensTests` / `OptionalTests` cannot see
  // the defect. Only the comparison against an extrinsic reference — what the carrier's own
  // accessor says the focus is — can. Both fixtures below must keep the "lawful" half TRUE: if an
  // intrinsic law ever starts rejecting them the control has stopped proving the gap.

  "TargetingLaws rejects a lawful mis-targeted Lens that LensLaws accepts" >> {
    // Reads and writes `y`; the carrier's own accessor says the focus is `x`. Lawful as a lens
    // onto `y`, wrong as a lens onto `x`.
    final case class Pt(x: Int, y: Int)
    val misAimed: Optic[Pt, Pt, Int, Int, Tuple2] = Lens[Pt, Int](_.y, (p, a) => p.copy(y = a))
    val intrinsic = new LensLaws[Pt, Int]:
      val lens = misAimed
    val targeting = new TargetingLaws[Pt, Int, Tuple2]:
      val optic = misAimed
      def read(s: Pt) = Some(optic.get(s))
      val refGet = (s: Pt) => Some(s.x)
      val refReplace = (s: Pt, a: Int) => s.copy(x = a)
      val eqv = (a: Pt, b: Pt) => a == b

    val sample = Pt(1, 2)
    val lawful =
      intrinsic.getReplace(sample) &&
        intrinsic.replaceGet(sample, 9) &&
        intrinsic.replaceIdempotent(sample, 9) &&
        intrinsic.modifyIdentity(sample) &&
        intrinsic.composeModify(sample, _ + 1, _ * 2) &&
        intrinsic.consistentReplaceModify(sample, 9)

    lawful must beTrue
    targeting.readTargets(sample) must beFalse
    targeting.writeTargets(sample, 9) must beFalse
    targeting.modifyTargets(sample, _ + 1) must beFalse
  }

  "TargetingLaws rejects a lawful mis-targeted Optional that OptionalLaws accepts" >> {
    // The partial-focus shape of the same defect: hits on `b`, the reference says `a`.
    final case class Box(a: Int, b: Int)
    val misAimed: Optic[Box, Box, Int, Int, Affine] =
      Optional[Box, Box, Int, Int](
        getOrModify = s => Right(s.b),
        reverseGet = { case (s, v) => s.copy(b = v) },
      )
    val intrinsic = new OptionalLaws[Box, Int]:
      val optional = misAimed
    val targeting = new TargetingLaws[Box, Int, Affine]:
      val optic = misAimed
      def read(s: Box) = optic.getOption(s)
      val refGet = (s: Box) => Some(s.a)
      val refReplace = (s: Box, a: Int) => s.copy(a = a)
      val eqv = (a: Box, b: Box) => a == b

    val sample = Box(1, 2)
    val lawful =
      intrinsic.modifyIdentity(sample) &&
        intrinsic.composeModify(sample, _ + 1, _ * 2) &&
        intrinsic.consistentGetOptionModifyId(sample) &&
        intrinsic.getOption(sample) == Some(2)

    lawful must beTrue
    (targeting.readTargets(sample) must beFalse)
      .and(targeting.writeTargets(sample, 7) must beFalse)
      .and(targeting.modifyTargets(sample, _ * 2) must beFalse)
  }

  // ---- #117: fallible writes, N1–N13 ----------------------------------------------------------
  //
  // Each fixture breaks one clause of ConditionalWriteLaws / ConditionalTraversalLaws and must fail it,
  // while the lawful `head` fixture passes the same law on the same input.

  private def fallibleLaws(o: ConditionalList, m: ConditionalMode) =
    new ConditionalWriteLaws[List[Int], String, Int]:
      val optic = o
      val mode = m

  /** `law` fails on `bad` and holds for the lawful [[head]] in the same mode. */
  private def failsWhereHeadHolds(
      bad: ConditionalList,
      m: ConditionalMode = ConditionalMode.Strict,
  )(law: ConditionalWriteLaws[List[Int], String, Int] => Boolean) =
    (law(fallibleLaws(bad, m)) must beFalse).and(law(fallibleLaws(head(m), m)) must beTrue)

  "ConditionalWriteLaws.placePlace rejects a refused write that silently keeps the focus (N1)" >> {
    // place(5) then place(-1) keeps 5; place(-1) on the original keeps 1.
    failsWhereHeadHolds(n1SilentPassThrough)(_.placePlace(List(1), 5, -1))
  }

  "ConditionalTraversalLaws.allOrNothing rejects a partial multi-focus write (N2)" >> {
    type Each =
      Optic[List[Int], Conditional[String, List[Int]], Int, Conditional[String, Int], MultiFocus[
        PSVec
      ]]
    def laws(t: Each) =
      new ConditionalTraversalLaws[List[Int], String, Int]:
        val traversal = t
    val refuseOdd = (a: Int) => Option.when(a % 2 != 0)(s"odd: $a")
    (laws(n2PartialTraversal).allOrNothing(List(1, 2, 3), _ * 10, refuseOdd) must beFalse)
      .and(laws(eachFailing).allOrNothing(List(1, 2, 3), _ * 10, refuseOdd) must beTrue)
  }

  "ConditionalWriteLaws.readValueAccepted rejects an optic that refuses every write (N3)" >> {
    failsWhereHeadHolds(n3RejectsEverything)(_.readValueAccepted(List(1)))
  }

  "ConditionalWriteLaws.strictMissReports rejects a Strict optic passing a miss through (N4)" >> {
    failsWhereHeadHolds(n4StrictPassesThrough)(_.strictMissReports(Nil, identity))
  }

  "ConditionalWriteLaws.lenientMissPassesThrough rejects a Lenient optic rejecting or inventing (N5)" >> {
    val law =
      (_: ConditionalWriteLaws[List[Int], String, Int]).lenientMissPassesThrough(Nil, identity)
    failsWhereHeadHolds(n5LenientRejects, ConditionalMode.Lenient)(law)
      .and(failsWhereHeadHolds(n5LenientInvents, ConditionalMode.Lenient)(law))
  }

  "ConditionalWriteLaws.refusalPropagates rejects a write that ignores a refusal (N6)" >> {
    failsWhereHeadHolds(n6IgnoresRefusal)(_.refusalPropagates(List(1), "e"))
  }

  "ConditionalWriteLaws.getOrFailConsistent rejects a write that disagrees with the read on a miss (N7)" >> {
    failsWhereHeadHolds(n7MissDisagrees)(_.getOrFailConsistent(Nil, identity))
  }

  "ConditionalWriteLaws.placePlace rejects a verdict that depends on the replaced focus (N8)" >> {
    // place(5) then place(3) is refused (a decrease); place(3) on the original succeeds.
    failsWhereHeadHolds(n8NoDecrease)(_.placePlace(List(1), 5, 3))
  }

  "ConditionalWriteLaws.modifyIsReadThenPlace rejects a modify that skips the write's checks (N9)" >> {
    val skips = new ConditionalWriteLaws[List[Int], String, Int]:
      val optic = head(ConditionalMode.Strict)
      val mode = ConditionalMode.Strict
      override def write(f: Int => Conditional[String, Int])(s: List[Int]) =
        n9ModifySkipsValidation(f)(s)
    (skips.modifyIsReadThenPlace(List(1), _ => -1, _ => None) must beFalse)
      .and(
        fallibleLaws(head(ConditionalMode.Strict), ConditionalMode.Strict)
          .modifyIsReadThenPlace(List(1), _ => -1, _ => None) must beTrue
      )
  }

  "ConditionalWriteLaws.placePlace and canonicalAfterWrite reject a write that inserts (N10)" >> {
    failsWhereHeadHolds(n10Inserts)(_.placePlace(List(1), 5, 6))
      .and(failsWhereHeadHolds(n10Inserts)(_.canonicalAfterWrite(List(1), 5)))
  }

  /** The lawful [[checkedHead]] laws: a negative head does not read. */
  private class CheckedLaws(val mode: ConditionalMode)
      extends ConditionalWriteLaws[List[Int], String, Int]:
    val optic: ConditionalList = checkedHead(mode)
    override def readFails(s: List[Int]): Boolean = corruptHead(s)

  "ConditionalWriteLaws.readFailureRefuses / readMatchesWrite reject a Lenient modify passing corrupt data (N11)" >> {
    val passes = new CheckedLaws(ConditionalMode.Lenient):
      override def write(f: Int => Conditional[String, Int])(s: List[Int]) =
        n11LenientPassesUnreadable(f)(s)
    val lawful = new CheckedLaws(ConditionalMode.Lenient)
    (passes.readFailureRefuses(List(-1), identity, 5) must beFalse)
      .and(passes.getOrFailConsistent(List(-1), identity) must beFalse)
      .and(lawful.readFailureRefuses(List(-1), identity, 5) must beTrue)
      .and(lawful.getOrFailConsistent(List(-1), identity) must beTrue)
      // `read` reports the rejection the lawful write refuses with; this write passes through.
      .and(passes.readMatchesWrite(List(-1), identity) must beFalse)
      .and(lawful.readMatchesWrite(List(-1), identity) must beTrue)
  }

  "ConditionalWriteLaws.readFailureRefuses rejects a place that overwrites what it cannot read (N12)" >> {
    val overwrites = new CheckedLaws(ConditionalMode.Strict):
      override def place(a: Int)(s: List[Int]) = n12PlaceOverwritesUnreadable(a)(s)
    (overwrites.readFailureRefuses(List(-1), identity, 5) must beFalse)
      .and(
        new CheckedLaws(ConditionalMode.Strict)
          .readFailureRefuses(List(-1), identity, 5) must beTrue
      )
  }

  "ConditionalWriteLaws.getOrFailConsistent rejects a hit on a focus declared unreadable" >> {
    // `head` reads a negative head as a hit; the fixture says such a head does not read.
    val readsCorrupt = new ConditionalWriteLaws[List[Int], String, Int]:
      val optic: ConditionalList = head(ConditionalMode.Strict)
      val mode = ConditionalMode.Strict
      override def readFails(s: List[Int]) = corruptHead(s)
    readsCorrupt.getOrFailConsistent(List(-1), identity) must beFalse
  }

  "ConditionalTraversalLaws.unreadableElementsRefuse rejects a traversal skipping an unreadable element (N13)" >> {
    def laws(t: ConditionalGrid) =
      new ConditionalTraversalLaws[List[List[Int]], String, Int]:
        val traversal = t
        override def elementRefusals(g: List[List[Int]]) =
          Some(checkedHeadRefusals(ConditionalMode.Lenient)(g))
    val grid = List(List(-1, 2), List(3))
    (laws(n13SkipsUnreadableElements).unreadableElementsRefuse(grid, _ + 1) must beFalse)
      .and(
        laws(eachCheckedHead(ConditionalMode.Lenient))
          .unreadableElementsRefuse(grid, _ + 1) must beTrue
      )
  }
