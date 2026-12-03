package dev.constructive.eo
package schemes

import cats.Eval

import optics.{Fold, Plated, Unfold}
import samples.{Bin, BinF, Rose, RoseF}
import samples.BinF.{LeafF, NodeF}
import samples.TypedFixtures.*
import TypedSchemes.*

/** Each typed scheme on small trees against the answer worked by hand, then every scheme at depth
  * 10^5 (stack safety), `apo`'s graft by reference, and `cataM`'s short-circuit. munit, so it runs
  * on every platform.
  */
class TypedSchemesSuite extends munit.FunSuite:

  private val tree = Bin.Node(Bin.Node(Bin.Leaf(1), Bin.Leaf(2)), Bin.Leaf(3))
  private val Deep = 100000
  private val deepSum = (0 to Deep).sum

  private val depth = Unfold.algebra[Int, Int, BinF] {
    case LeafF(_)    => 0
    case NodeF(l, r) => 1 + (l.max(r))
  }

  /** One fold result per node of a right spine: its depth. */
  private val spineDepth =
    Fold.coalgebra[Int, BinF, Int](n => if n <= 0 then LeafF(0) else NodeF(-1, n - 1))

  test("folds: cata, para, zygo, mutu, histo") {
    assertEquals(cata(binSum).get(tree), 6)
    assertEquals(cata(roseSum).get(Rose(1, List(Rose(2, Nil), Rose(3, List(Rose(4, Nil)))))), 10)
    // para: count nodes whose left child is a leaf
    val leftLeaves = Unfold.algebra[Int, (Bin, Int), BinF] {
      case NodeF((Bin.Leaf(_), a), (_, b)) => 1 + a + b
      case NodeF((_, a), (_, b))           => a + b
      case LeafF(_)                        => 0
    }
    assertEquals(para(leftLeaves).get(tree), 1)
    // zygo: sum of the deeper side
    val deeper = Unfold.algebra[Int, (Int, Int), BinF] {
      case LeafF(n)                => n
      case NodeF((dl, l), (dr, r)) => if dl >= dr then l else r
    }
    assertEquals(zygo(depth, deeper).get(tree), 1)
    // mutu: is the leaf count even / odd
    val even = Unfold.algebra[Boolean, (Boolean, Boolean), BinF] {
      case LeafF(_)                  => false
      case NodeF((el, ol), (er, or)) => (el && er) || (ol && or)
    }
    val odd = Unfold.algebra[Boolean, (Boolean, Boolean), BinF] {
      case LeafF(_)                  => true
      case NodeF((el, ol), (er, or)) => (el && or) || (ol && er)
    }
    assertEquals(mutu(even, odd).get(tree), false)
    // histo: the right child's left grandchild result, else the node's own sum
    val grand = Unfold.algebra[Int, Attr[BinF, Int], BinF] {
      case LeafF(n)                                => n
      case NodeF(Attr(_, NodeF(Attr(g, _), _)), _) => g
      case NodeF(l, r)                             => l.head + r.head
    }
    assertEquals(histo(grand).get(tree), 1)
  }

  test("builds: ana, hylo, apo, futu, elgot") {
    val perfect =
      Fold.coalgebra[Int, BinF, Int](n => if n <= 0 then LeafF(1) else NodeF(n - 1, n - 1))
    assertEquals(ana[BinF, Int, Bin](perfect).reverseGet(1), Bin.Node(Bin.Leaf(1), Bin.Leaf(1)))
    assertEquals(hylo(perfect, binSum).get(3), 8)
    assertEquals(
      hylo(roseGrow, roseSum).get(3),
      cata(roseSum).get(ana[RoseF, Int, Rose](roseGrow).reverseGet(3))
    )
    val withGraft = Fold.coalgebra[Int, BinF, Either[Bin, Int]](n =>
      if n <= 0 then LeafF(0) else NodeF(Left(Bin.Leaf(n)), Right(n - 1))
    )
    assertEquals(
      apo[BinF, Int, Bin](withGraft).reverseGet(2),
      Bin.Node(Bin.Leaf(2), Bin.Node(Bin.Leaf(1), Bin.Leaf(0))),
    )
    val twoAtOnce = Fold.coalgebra[Int, BinF, Coattr[BinF, Int]](n =>
      if n <= 0 then LeafF(0) else NodeF(Coattr.Roll(LeafF(n)), Coattr.Pure(n - 1))
    )
    assertEquals(
      futu[BinF, Int, Bin](twoAtOnce).reverseGet(2),
      Bin.Node(Bin.Leaf(2), Bin.Node(Bin.Leaf(1), Bin.Leaf(0))),
    )
    val stopAt1 =
      elgot[BinF, Int, Int](n => if n <= 1 then Left(2) else Right(NodeF(n - 1, n - 1)), binSum)
    assertEquals(stopAt1.get(3), 8)
  }

  test("Basis.plated: the derived Plated drives the untyped schemes and core's combinators") {
    given Plated[Bin] = Basis.plated[BinF, Bin]
    val untyped = Schemes.cata[Bin, Int]((b, kids) =>
      b match
        case Bin.Leaf(n) => n
        case _           => kids(0) + kids(1)
    )
    assertEquals(untyped.get(tree), 6)
    assertEquals(Plated.universe(tree).size, 5)
    assertEquals(
      Plated.transform[Bin] { case Bin.Leaf(n) => Bin.Leaf(n * 10); case b => b }(tree),
      Bin.Node(Bin.Node(Bin.Leaf(10), Bin.Leaf(20)), Bin.Leaf(30))
    )
  }

  test(s"stack safety at depth $Deep: every fold") {
    val deep = spine(Deep)
    val pairSum = Unfold.algebra[Int, (Bin, Int), BinF] {
      case LeafF(n)              => n
      case NodeF((_, l), (_, r)) => l + r
    }
    val heads = Unfold.algebra[Int, Attr[BinF, Int], BinF] {
      case LeafF(n)    => n
      case NodeF(l, r) => l.head + r.head
    }
    val sumBesideDepth = Unfold.algebra[Int, (Int, Int), BinF] {
      case LeafF(n)              => n
      case NodeF((_, l), (_, r)) => l + r
    }
    assertEquals(cata(binSum).get(deep), deepSum)
    assertEquals(para(pairSum).get(deep), deepSum)
    assertEquals(zygo(depth, sumBesideDepth).get(deep), deepSum)
    assertEquals(histo(heads).get(deep), deepSum)
    assertEquals(
      cataM[Eval, BinF, Bin, Int](optics.Review[Eval[Int], Int](Eval.now).andThen(binSum))
        .get(deep)
        .value,
      deepSum
    )
  }

  test(s"stack safety at depth $Deep: every build") {
    val built = ana[BinF, Int, Bin](spineDepth).reverseGet(Deep)
    assertEquals(cata(depth).get(built), Deep)
    assertEquals(hylo(spineDepth, depth).get(Deep), Deep)
    val graftLeft = Fold.coalgebra[Int, BinF, Either[Bin, Int]](n =>
      if n <= 0 then LeafF(0) else NodeF(Left(Bin.Leaf(n)), Right(n - 1))
    )
    assertEquals(cata(binSum).get(apo[BinF, Int, Bin](graftLeft).reverseGet(Deep)), deepSum)
    val pureRight = Fold.coalgebra[Int, BinF, Coattr[BinF, Int]](n =>
      if n <= 0 then LeafF(0) else NodeF(Coattr.Roll(LeafF(n)), Coattr.Pure(n - 1))
    )
    assertEquals(cata(binSum).get(futu[BinF, Int, Bin](pureRight).reverseGet(Deep)), deepSum)
    assertEquals(
      elgot[BinF, Int, Int](n => if n <= 0 then Left(0) else Right(NodeF(-1, n - 1)), depth)
        .get(Deep),
      Deep
    )
  }

  test("apo grafts a finished subtree by reference") {
    val big = spine(Deep)
    val out = apo[BinF, Int, Bin](
      Fold.coalgebra(n =>
        if n <= 0 then NodeF(Left(big), Left(Bin.Leaf(0)))
        else NodeF(Right(n - 1), Left(Bin.Leaf(n)))
      )
    ).reverseGet(3)
    def leftmostNode(b: Bin, d: Int): Bin = b match
      case Bin.Node(l, _) if d > 0 => leftmostNode(l, d - 1)
      case _                       => b
    assert(leftmostNode(out, 4) eq big)
  }

  test("cataM[Option] stops at the first None: no ancestor's algebra runs") {
    var calls = 0
    val failAt7 = Unfold.algebra[Option[Int], Int, BinF] { l =>
      calls += 1
      l match
        case LeafF(7) => None
        case l        => Some(binSum.embed(l))
    }
    assertEquals(cataM(failAt7).get(spine(Deep)), None)
    // the spine's leaves (Deep + 1) and the nodes below Leaf(7)'s parent (6) run; nothing above
    assertEquals(calls, Deep + 1 + 6)
  }
