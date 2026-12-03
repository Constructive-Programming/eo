package dev.constructive.eo
package schemes

import cats.{Eval, Id, Monad, Traverse}

import optics.{Fold, Plated, Unfold}
import samples.{Bin, BinF, Rose, RoseF}
import samples.BinF.{LeafF, NodeF}
import samples.TypedFixtures.*
import Schemes.*

/** Each scheme on small trees against the answer worked by hand, then every scheme at depth 10^5
  * (stack safety, the `…M` ones in `Id`, `Option` and `Eval`), `apo`'s graft by reference, and the
  * `…M` schemes' early exit. munit, so it runs on every platform.
  */
class SchemesSuite extends munit.FunSuite:

  private val tree = Bin.Node(Bin.Node(Bin.Leaf(1), Bin.Leaf(2)), Bin.Leaf(3))
  private val Deep = 100000
  private val deepSum = (0 to Deep).sum
  private val BinT = Traverse[BinF]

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
    val untyped = Schemes
      .untyped
      .cata[Bin, Int]((b, kids) =>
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

  /** Every `…M` scheme at depth [[Deep]] in `M`: three folds of `spine(Deep)`, then five builds. */
  private def everyM[M[_]](using M: Monad[M]): List[M[Int]] =
    val deep = spine(Deep)
    val step = (n: Int) => M.pure(spineDepth.read(n))
    val depthM = Unfold.algebra[M[Int], Int, BinF](l => M.pure(depth.embed(l)))
    def built(b: M[Bin]) = M.map(b)(cata(depth).get)
    List(
      cataM(Unfold.algebra[M[Int], Int, BinF](l => M.pure(binSum.embed(l)))).get(deep),
      paraM(Unfold.algebra[M[Int], (Bin, Int), BinF](l => M.pure(binSum.embed(BinT.map(l)(_._2)))))
        .get(deep),
      histoM(
        Unfold.algebra[M[Int], Attr[BinF, Int], BinF](l =>
          M.pure(binSum.embed(BinT.map(l)(_.head)))
        )
      )
        .get(deep),
      hyloM(step, depthM).get(Deep),
      elgotM[M, BinF, Int, Int](n => M.map(step(n))(Right(_)), depthM).get(Deep),
      built(anaM[M, BinF, Int, Bin](step).reverseGet(Deep)),
      built(apoM[M, BinF, Int, Bin](n => M.map(step(n))(BinT.map(_)(Right(_)))).reverseGet(Deep)),
      built(
        futuM[M, BinF, Int, Bin](n => M.map(step(n))(BinT.map(_)(Coattr.Pure(_)))).reverseGet(Deep)
      ),
    )

  test(s"stack safety at depth $Deep: every …M scheme in Id, Option and Eval") {
    val expected = List.fill(3)(deepSum) ++ List.fill(5)(Deep)
    assertEquals(everyM[Id], expected)
    assertEquals(everyM[Option], expected.map(Some(_)))
    assertEquals(everyM[Eval].map(_.value), expected)
  }

  /** Fails on `spine(Deep)`'s second leaf, `Leaf(Deep - 1)`. */
  private def failAt[X] = Unfold.algebra[Option[Int], X, BinF] {
    case LeafF(n) => Option.when(n != Deep - 1)(n)
    case _        => Some(0)
  }

  test("cataM / paraM / histoM [Option] visit no node after the first failure") {
    def visits(run: Basis[BinF, Bin] ?=> Option[Int]): Int =
      val b = BinF.given_Basis_BinF_Bin
      var n = 0
      given Basis[BinF, Bin] = Basis(
        s =>
          n += 1
          b.project.read(s)
        ,
        b.embed.embed,
      )
      assertEquals(run, None)
      n
    // the root, its leaf, its right child, and the failing leaf: 4 of the 2 * Deep + 1 nodes
    assertEquals(visits(cataM(failAt[Int]).get(spine(Deep))), 4)
    assertEquals(visits(paraM(failAt[(Bin, Int)]).get(spine(Deep))), 4)
    assertEquals(visits(histoM(failAt[Attr[BinF, Int]]).get(spine(Deep))), 4)
  }

  test("hyloM / elgotM / anaM / apoM / futuM [Option] take no step after the first failure") {
    def steps[X](f: Int => X)(run: (Int => Option[X]) => Option[Any]): Int =
      var n = 0
      val step = (seed: Int) =>
        n += 1
        Option.when(seed != Deep - 1)(f(seed))
      assertEquals(run(step), None)
      n
    val sumM = optics.Review[Option[Int], Int](Some(_)).andThen(binSum)
    val layer = binSpine.read
    // the root seed, its leaf seed 0, and the failing seed Deep - 1
    assertEquals(steps(layer)(hyloM(_, sumM).get(Deep)), 3)
    assertEquals(steps[Either[Int, BinF[Int]]](n => Right(layer(n)))(elgotM(_, sumM).get(Deep)), 3)
    assertEquals(steps(layer)(anaM[Option, BinF, Int, Bin](_).reverseGet(Deep)), 3)
    assertEquals(
      steps(n => BinT.map(layer(n))(Right[Bin, Int](_)))(
        apoM[Option, BinF, Int, Bin](_).reverseGet(Deep)
      ),
      3,
    )
    assertEquals(
      steps(n => BinT.map(layer(n))(Coattr.Pure[BinF, Int](_)))(
        futuM[Option, BinF, Int, Bin](_).reverseGet(Deep)
      ),
      3,
    )
  }
