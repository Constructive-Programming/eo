package dev.constructive.eo
package schemes
package laws

import org.scalacheck.{Arbitrary, Gen}

import optics.{ForgetFold, Unfold}
import samples.{Bin, BinF, Rose, RoseF}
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
