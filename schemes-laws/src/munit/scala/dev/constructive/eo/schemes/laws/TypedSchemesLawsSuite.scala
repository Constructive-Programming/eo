package dev.constructive.eo
package schemes
package laws

import org.scalacheck.{Arbitrary, Gen}

import optics.{ForgetFold, Unfold}
import samples.{Bin, BinF, Rose, RoseF}
import samples.TypedFixtures.{*, given}
import schemes.laws.discipline.{BasisTests, TypedSchemesTests}

/** The [[BasisLaws]] and [[TypedSchemesLaws]] on the binary and rose tree fixtures. munit, so it
  * runs on every platform.
  */
class TypedSchemesLawsSuite extends munit.DisciplineSuite:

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
    "TypedSchemes over BinF (leaf sum, spine seeds straddling the on-stack limit)",
    new TypedSchemesTests[BinF, Int, Bin, Int]:
      val laws = new TypedSchemesLaws[BinF, Int, Bin, Int]:
        val alg: Unfold[Int, Int, BinF] = binSum
        val coalg: ForgetFold[Int, BinF, Int] = binSpine
    .typedSchemes(using Arbitrary(seeds), arbBin),
  )

  checkAll(
    "TypedSchemes over RoseF (label sum, up to three children per node)",
    new TypedSchemesTests[RoseF, Int, Rose, Int]:
      val laws = new TypedSchemesLaws[RoseF, Int, Rose, Int]:
        val alg: Unfold[Int, Int, RoseF] = roseSum
        val coalg: ForgetFold[Int, RoseF, Int] = roseGrow
    .typedSchemes(using Arbitrary(Gen.choose(0, 10)), arbRose),
  )
