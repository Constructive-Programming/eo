package dev.constructive.eo
package schemes

import scala.annotation.nowarn

import data.PSVec
import optics.{Fold, Getter, Plated, Unfold}
import samples.{Bin, BinF}
import samples.TypedFixtures.*

/** A `given Basis` adds no optic to implicit scope: its `project` / `embed` members are never found
  * by the capability derivations (`CanGet`, `CanFold`, `CanReverseGet`, …), so `s.get[A]` and
  * friends resolve exactly as without it. Also pins how the typed schemes overload with the
  * deprecated untyped forwarders left on `Schemes`.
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

  test("an Unfold.algebra made a given is reachable by CanFold, and its vestigial read throws") {
    given Unfold[Int, Int, BinF] = binSum
    intercept[UnsupportedOperationException](().foci[Unit])
  }

  test("the deprecated untyped forwarders still resolve, beside the typed overloads") {
    given Plated[Bin] = Basis.plated[BinF, Bin]
    val size = Unfold.algebra[Int, Int, PSVec](children => 1 + children.toList.sum)
    val (byPair, byPSVec, byInference, built, refold) = deprecatedCalls(size)
    assertEquals(byPair, 6)
    assertEquals(byPSVec, 5) // F = PSVec: the untyped overload is the more specific one
    assertEquals(byInference, 5)
    assertEquals(built, Bin.Node(Bin.Leaf(0), Bin.Leaf(0)))
    assertEquals(refold, 3)
    // three type arguments, or a pattern-functor algebra, pick the typed overload
    assertEquals(Schemes.cata[BinF, Bin, Int](binSum).get(tree), 6)
    assertEquals(Schemes.hylo(Fold.coalgebra[Int, BinF, Int](_ => BinF.LeafF(3)), binSum).get(0), 3)
  }

  @nowarn("cat=deprecation")
  private def deprecatedCalls(size: Unfold[Int, Int, PSVec])(using Plated[Bin]) =
    val leaves = Schemes.cata[Bin, Int]((b, children) =>
      b match
        case Bin.Leaf(n) => n
        case _           => children(0) + children(1)
    )
    val inferred: Getter[Bin, Int] = Schemes.cata(size)
    val coalg: Schemes.Coalg[Int, Bin] = n =>
      if n <= 0 then (PSVec.empty, _ => Bin.Leaf(0))
      else (PSVec.of(n - 1, n - 1), ks => Bin.Node(ks(0), ks(1)))
    (
      leaves.get(tree),
      Schemes.cata[Bin, Int](size).get(tree),
      inferred.get(tree),
      Schemes.ana(coalg).reverseGet(1),
      Schemes.hylo[Int, Int](_ => PSVec.empty, (n, _) => n).get(3),
    )
