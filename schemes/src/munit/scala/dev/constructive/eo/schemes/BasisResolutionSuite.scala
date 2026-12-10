package dev.constructive.eo
package schemes

import optics.{Fold, Getter}
import samples.{Bin, BinF}
import samples.TypedFixtures.*

/** A `given Basis` adds no optic to implicit scope: its `project` / `embed` members are never found
  * by the capability derivations (`CanGet`, `CanFold`, `CanReverseGet`, …), so `s.get[A]` and
  * friends resolve exactly as without it.
  */
class BasisResolutionSuite extends munit.FunSuite:

  private val tree = Bin.Node(Bin.Node(Bin.Leaf(1), Bin.Leaf(2)), Bin.Leaf(3))

  test("a Getter given beside the Basis drives the capability extensions") {
    given Getter[Bin, Int] = Schemes.cata(binSum)
    assertEquals(tree.get[Int], 6)
    assertEquals(tree.foci[Int], List(6))
  }

  test("type arguments are inferred from the algebra and the one Basis in scope") {
    assertEquals(Schemes.cata(binSum).get(tree), 6)
  }

  test("the Basis members are not capability evidence") {
    assert(compileErrors("summon[CanFold[Bin, Bin]]").nonEmpty)
    assert(compileErrors("summon[CanGet[Bin, BinF[Bin]]]").nonEmpty)
    assert(compileErrors("summon[CanReverseGet[Bin, BinF[Bin]]]").nonEmpty)
    assert(compileErrors("summon[CanFold[Unit, Unit]]").nonEmpty)
  }

  test("a missing Basis names the derivation, and Schemes.untyped for a type with only a Plated") {
    // a 1.x call: a Plated type folded by a PSVec algebra
    val errors = compileErrors(
      "Schemes.cata[data.PSVec, Bin, Int](optics.Unfold.algebra[Int, Int, data.PSVec](_ => 0))"
    )
    assert(errors.contains("No Basis[") && errors.contains("Schemes.untyped.cata"), errors)
  }

  test("explicit type arguments select the scheme's own parameters") {
    assertEquals(Schemes.cata[BinF, Bin, Int](binSum).get(tree), 6)
    assertEquals(Schemes.hylo(Fold.coalgebra[Int, BinF, Int](_ => BinF.LeafF(3)), binSum).get(0), 3)
  }
