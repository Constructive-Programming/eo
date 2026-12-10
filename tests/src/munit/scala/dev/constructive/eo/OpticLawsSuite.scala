package dev.constructive.eo

import cats.instances.list.given
import org.scalacheck.{Arbitrary, Cogen, Gen}

import data.{Affine, Conditional, ConditionalMode, Direct}
import laws.{
  ConditionalTraversalLaws,
  ConditionalWriteLaws,
  GetterLaws,
  IsoLaws,
  LensLaws,
  ModifyLaws,
  OptionalLaws,
  PrismLaws,
  ReadTargetingLaws,
  TargetingLaws,
  TraversalLaws,
  WriteComposeLaws,
}
import laws.discipline.{
  ConditionalTraversalTests,
  ConditionalWriteTests,
  GetterTests,
  IsoTests,
  LensTests,
  ModifyTests,
  OptionalTests,
  PrismTests,
  ReadTargetingTests,
  TargetingTests,
  TraversalTests,
  WriteComposeTests,
}
import optics.{Optic, Optional}
import ConditionalFixtures.*
import OpticFixtures.*

/** The base optic families against the discipline laws, on the hand-built optics of
  * [[OpticFixtures]]. munit, so it runs on every platform (the rest of the law matrix — carriers,
  * composition, fused paths — is specs2 and runs on JVM and Scala.js).
  */
class OpticLawsSuite extends munit.DisciplineSuite:

  // ----- Iso: tuple swap (Int, String) <-> (String, Int) ----------

  checkAll(
    "Iso[(Int,String), (String,Int)] — tuple swap",
    new IsoTests[(Int, String), (String, Int)]:
      val laws = new IsoLaws[(Int, String), (String, Int)]:
        val iso = swapIso
    .iso,
  )

  // ----- Lens: first / second on a pair --------------------------

  checkAll(
    "Lens[(Int,String), Int] — first projection",
    new LensTests[(Int, String), Int]:
      val laws = new LensLaws[(Int, String), Int]:
        val lens = firstLens
    .lens,
  )

  checkAll(
    "Lens[(Int,String), String] — second projection",
    new LensTests[(Int, String), String]:
      val laws = new LensLaws[(Int, String), String]:
        val lens = secondLens
    .lens,
  )

  // ----- Prism: even Int, isomorphic to its half (domain restricted to ±10000) ----

  locally {
    given Arbitrary[Int] = Arbitrary(Gen.choose(-10000, 10000))
    checkAll(
      "Prism[Int, Int] — even values (Int domain restricted to ±10000)",
      new PrismTests[Int, Int]:
        val laws = new PrismLaws[Int, Int]:
          val prism = evenPrism
      .prism,
    )
  }

  // ----- Optional: head of a non-empty pair (Int, List[Int]) -----

  checkAll(
    "Optional[(Int,List[Int]), Int] — head of non-empty pair",
    new OptionalTests[(Int, List[Int]), Int]:
      val laws = new OptionalLaws[(Int, List[Int]), Int]:
        val optional = headOptional
    .optional,
  )

  // ----- Modify: maps `f` over both sides of a pair --------------

  checkAll(
    "Modify[(Int,Int), Int] — both pair components",
    new ModifyTests[(Int, Int), Int]:
      val laws = new ModifyLaws[(Int, Int), Int]:
        val modify = pairModify
    .modify,
  )

  // ----- Traversal.each on List[Int] ------------------------------

  checkAll(
    "Traversal.each[List, Int]",
    new TraversalTests[List, Int]:
      val laws = new TraversalLaws[List, Int]:
        val traversal = listTraversal
    .traversal,
  )

  // ----- Getter: first projection ---------------------------------

  checkAll(
    "Getter[(Int,String), Int] — first projection",
    new GetterTests[(Int, String), Int]:
      val laws = new GetterLaws[(Int, String), Int]:
        val getter = firstGetter
        val reference = (p: (Int, String)) => p._1
    .getter,
  )

  // ----- Targeting: agreement with the carrier's own accessor --------
  //
  // Every suite above is INTRINSIC: it relates the optic to itself, so a resolution mechanism
  // aimed at the wrong slot passes it (a mis-targeted optic is a perfectly lawful optic onto the
  // slot it did hit). These register the EXTRINSIC reference — the carrier's own projection and
  // pair rebuild, written without the optic — so a disagreement about WHICH slot the focus is
  // fails loudly.

  checkAll(
    "Targeting — Lens[(Int,String), Int] first projection",
    new TargetingTests[(Int, String), Int, Tuple2]:
      val laws = new TargetingLaws[(Int, String), Int, Tuple2]:
        val optic = firstLens
        def read(s: (Int, String)) = Some(optic.get(s))
        val refGet = (s: (Int, String)) => Some(s._1)
        val refReplace = (s: (Int, String), a: Int) => (a, s._2)
        val eqv = (a: (Int, String), b: (Int, String)) => a == b
    .targeting,
  )

  checkAll(
    "Targeting — Optional[(Int,List[Int]), Int] head of non-empty pair",
    new TargetingTests[(Int, List[Int]), Int, Affine]:
      val laws = new TargetingLaws[(Int, List[Int]), Int, Affine]:
        val optic = headOptional
        def read(s: (Int, List[Int])) = optic.getOption(s)
        val refGet = (s: (Int, List[Int])) => Some(s._1)
        val refReplace = (s: (Int, List[Int]), a: Int) => (a, s._2)
        val eqv = (a: (Int, List[Int]), b: (Int, List[Int])) => a == b
    .targeting,
  )

  checkAll(
    "ReadTargeting — Getter[(Int,String), Int] first projection",
    new ReadTargetingTests[(Int, String), Int]:
      val laws = new ReadTargetingLaws[(Int, String), Int, Direct]:
        val optic = firstGetter
        def read(s: (Int, String)) = Some(optic.get(s))
        val refGet = (s: (Int, String)) => Some(s._1)
    .readTargeting,
  )

  // ----- Fallible writes: lists of non-negative quantities, a negative write is refused -----

  locally {
    given Arbitrary[List[Int]] = Arbitrary(Gen.listOf(Gen.choose(0, 100)))

    // Each fixture through its carrier seam (`to` / `from`, the bare Optic) and, when it is an
    // `Optional`, through the members callers call (`getOption`, `modify` / `replace`, which run a
    // fused composite's own kernels).
    def fallible[S: Arbitrary, A: Arbitrary: Cogen](
        name: String,
        o: Optic[S, Conditional[String, S], A, Conditional[String, A], Affine],
        m: ConditionalMode,
        unreadable: S => Boolean = (_: S) => false,
    ): Unit =
      class Seam extends ConditionalWriteLaws[S, String, A]:
        val optic = o
        val mode = m
        override def readFails(s: S) = unreadable(s)
      def register(route: String, l: ConditionalWriteLaws[S, String, A]): Unit =
        checkAll(
          s"ConditionalWrite — $name ($m, $route)",
          new ConditionalWriteTests[S, String, A]:
            val laws = l
          .fallibleWrite,
        )
      register("carrier", new Seam)
      o match
        case opt: Optional[S, Conditional[String, S], A, Conditional[String, A]] @unchecked =>
          register(
            "members",
            new Seam:
              override def read(s: S) = opt.getOption(s)
              override def write(f: A => Conditional[String, A])(s: S) = opt.modify(f)(s)
              override def place(a: A)(s: S) = opt.replace(a)(s),
          )
        case _ => ()

    fallible("Optional.conditional head", head(ConditionalMode.Strict), ConditionalMode.Strict)
    fallible("Optional.conditional head", head(ConditionalMode.Lenient), ConditionalMode.Lenient)
    fallible("Optional.conditional head", liftedHead, ConditionalMode.Lenient)
    fallible("Prism.conditional right", liftedRight, ConditionalMode.Lenient)
    fallible("Iso.conditional swap", liftedSwap, ConditionalMode.Lenient)
    for m <- ConditionalMode.values do fallible("lens.conditional andThen head", composedHead(m), m)
    for m <- ConditionalMode.values do fallible("lens andThen head (implied)", impliedHead(m), m)
    // The prism's own miss (a `Left`) passes the source through in either mode, so the strict
    // composite is strict only on `Right`s.
    locally {
      val quantities = Gen.listOf(Gen.choose(0, 100))
      locally {
        given Arbitrary[Either[String, List[Int]]] =
          Arbitrary(Gen.either(Gen.alphaStr, quantities))
        fallible(
          "pick prism andThen head (implied)",
          impliedPickHead(ConditionalMode.Lenient),
          ConditionalMode.Lenient
        )
      }
      given Arbitrary[Either[String, List[Int]]] = Arbitrary(quantities.map(Right(_)))
      fallible(
        "pick prism andThen head (implied)",
        impliedPickHead(ConditionalMode.Strict),
        ConditionalMode.Strict
      )
    }

    checkAll(
      "ConditionalTraversal — Traversal.each[List, Int].conditional",
      new ConditionalTraversalTests[List[Int], String, Int]:
        val laws = new ConditionalTraversalLaws[List[Int], String, Int]:
          val traversal = eachFailing
      .fallibleTraversal,
    )

    // Three read outcomes: lists of any quantities, a negative head being corrupt (does not read).
    locally {
      given signed: Arbitrary[List[Int]] = Arbitrary(Gen.listOf(Gen.choose(-20, 100)))
      for m <- ConditionalMode.values do
        fallible("Optional.conditional checked head", checkedHead(m), m, corruptHead)

      given grids: Arbitrary[List[List[Int]]] =
        Arbitrary(Gen.listOf(Gen.listOf(Gen.choose(-20, 100))))
      // allOrNothing's `f` must map to values the write accepts (checked head refuses negatives):
      // the rule set builds `f` from this generator.
      given accepted: Arbitrary[Int] = Arbitrary(Gen.choose(0, 100))
      // The explicit `.conditional` lift and the `andThen` overload that implies it.
      for
        (name, grid) <- List(
          "each.conditional andThen checked head" -> eachCheckedHead,
          "each andThen checked head (implied)" -> eachCheckedHeadImplied,
        )
        m <- ConditionalMode.values
      do
        checkAll(
          s"ConditionalTraversal — $name ($m)",
          new ConditionalTraversalTests[List[List[Int]], String, Int]:
            val laws = new ConditionalTraversalLaws[List[List[Int]], String, Int]:
              val traversal = grid(m)
              override def elementRefusals(g: List[List[Int]]) = Some(checkedHeadRefusals(m)(g))
          .fallibleTraversal,
        )
    }

    // A fallible prism (partial read, refusing build): every miss is a read failure.
    locally {
      given Arbitrary[String] =
        Arbitrary(Gen.oneOf(Gen.choose(0, 70000).map(_.toString), Gen.alphaNumStr))
      fallible(
        "Prism.conditional port",
        port.morph[Affine],
        ConditionalMode.Strict,
        port.getOption(_).isEmpty,
      )
    }

    for m <- ConditionalMode.values do
      checkAll(
        s"WriteCompose — lens.conditional andThen head ($m)",
        new WriteComposeTests[(String, List[Int]), String, List[Int], Int]:
          val laws = new WriteComposeLaws[(String, List[Int]), String, List[Int], Int]:
            val lens = listLens
            val inner = head(m)
        .writeCompose,
      )
  }
