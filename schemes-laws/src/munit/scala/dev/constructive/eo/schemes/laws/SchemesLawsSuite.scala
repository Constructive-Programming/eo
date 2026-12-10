package dev.constructive.eo
package schemes
package laws

import cats.Eq
import cats.laws.discipline.TraverseTests
import org.scalacheck.{Arbitrary, Gen}

import optics.{ForgetFold, Unfold}
import samples.{Bin, BinF, Poly, PolyF, Rose, RoseF, Tm, TmF}
import samples.TypedFixtures.{*, given}
import schemes.laws.discipline.{BasisTests, SchemesTests}

/** The [[BasisLaws]] and [[SchemesLaws]] on the binary and rose tree fixtures. munit, so it runs on
  * every platform.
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
