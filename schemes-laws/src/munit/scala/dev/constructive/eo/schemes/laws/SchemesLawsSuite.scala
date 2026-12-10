package dev.constructive.eo
package schemes
package laws

import cats.laws.discipline.TraverseTests
import cats.{Eq, Functor, Traverse}
import org.scalacheck.{Arbitrary, Gen, Test}

import optics.{ForgetFold, Unfold}
import samples.{Bin, BinF, DuoF, Poly, PolyF, Rose, RoseF, Tm, TmF}
import samples.TypedFixtures.{*, given}
import schemes.laws.discipline.{BasisTests, SchemesTests}

/** The [[BasisLaws]] and [[SchemesLaws]] on the binary, rose tree and term fixtures. munit, so it
  * runs on every platform.
  */
class SchemesLawsSuite extends munit.DisciplineSuite:

  checkAll(
    "Basis[BinF, Bin]",
    new BasisTests[BinF, Bin]:
      val laws = new BasisLaws[BinF, Bin] {}
    .basis,
  )

  checkAll(
    "Basis[TmF, Tm] (derived: constants, List / Option children, a singleton)",
    new BasisTests[TmF, Tm]:
      val laws = new BasisLaws[TmF, Tm] {}
    .basis,
  )

  given [A]: Eq[TmF[A]] = Eq.fromUniversalEquals

  checkAll(
    "Traverse[TmF] (derived)",
    TraverseTests[TmF].traverse[Int, Int, Int, Int, Option, Option],
  )

  checkAll(
    "Basis[PolyF[Int, *], Poly[Int]] (derived: the functor has a type parameter of its own)",
    new BasisTests[[x] =>> PolyF[Int, x], Poly[Int]]:
      val laws = new BasisLaws[[x] =>> PolyF[Int, x], Poly[Int]] {}
    .basis,
  )

  given [A]: Eq[PolyF[Int, A]] = Eq.fromUniversalEquals

  checkAll(
    "Traverse[PolyF[Int, *]] (derived)",
    TraverseTests[[x] =>> PolyF[Int, x]].traverse[Int, Int, Int, Int, Option, Option],
  )

  given [A]: Eq[DuoF[A]] = Eq.fromUniversalEquals

  checkAll(
    "Traverse[DuoF] (hand-written, the right child first)",
    TraverseTests[DuoF].traverse[Int, Int, Int, Int, Option, Option],
  )

  checkAll(
    "Basis[RoseF, Rose]",
    new BasisTests[RoseF, Rose]:
      val laws = new BasisLaws[RoseF, Rose] {}
    .basis,
  )

  checkAll(
    "Schemes over BinF (leaf sum, spine seeds straddling the on-stack limit)",
    new SchemesTests[BinF, Int, Bin, Int]:
      val laws = new SchemesLaws[BinF, Int, Bin, Int]:
        val alg: Unfold[Int, Int, BinF] = binSum
        val coalg: ForgetFold[Int, BinF, Int] = binSpine
    .schemes(using Arbitrary(seeds), arbBin),
  )

  checkAll(
    "Schemes over RoseF (label sum, up to three children per node)",
    new SchemesTests[RoseF, Int, Rose, Int]:
      val laws = new SchemesLaws[RoseF, Int, Rose, Int]:
        val alg: Unfold[Int, Int, RoseF] = roseSum
        val coalg: ForgetFold[Int, RoseF, Int] = roseGrow
    .schemes(using Arbitrary(Gen.choose(0, 10)), arbRose),
  )

  checkAll(
    "Schemes over TmF (derived: children in containers, seeds straddling the on-stack limit)",
    new SchemesTests[TmF, Int, Tm, Int]:
      val laws = new SchemesLaws[TmF, Int, Tm, Int]:
        val alg: Unfold[Int, Int, TmF] = tmHash
        val coalg: ForgetFold[Int, TmF, Int] = tmGrow
    .schemes(using Arbitrary(seeds), arbTm),
  )

  test("the embedMap law fails a basis whose embedMap does not apply f") {
    val b = summon[Basis[BinF, Bin]]
    val skipping = new Basis[BinF, Bin]:
      val project = b.project
      val embed = b.embed
      override def embedMap[A](fa: BinF[A], f: A => Bin)(using Functor[BinF]): Bin =
        embed.embed(fa.asInstanceOf[BinF[Bin]])
    val rules = new BasisTests[BinF, Bin]:
      val laws = new BasisLaws[BinF, Bin](using skipping, Traverse[BinF]) {}
    val (_, law) = rules.basis.props.find(_._1.startsWith("embedMap")).get
    assert(!Test.check(Test.Parameters.default, law).passed)
  }
