package dev.constructive.eo
package schemes

import cats.data.Writer
import cats.{Eval, Id, Monad, Traverse}

import optics.{Fold, Plated, Unfold}
import samples.{Bin, BinF, Rose, RoseF}
import samples.BinF.{LeafF, NodeF}
import samples.TypedFixtures.{*, given}
import Schemes.*

/** Each scheme on small trees against the answer worked by hand, then every scheme at depth 10^5
  * (stack safety, the `…M` ones in `Id`, `Option`, `Either`, `Eval` and `Writer`), `apo`'s graft by
  * reference, and the `…M` schemes' early exit. munit, so it runs on every platform.
  */
class SchemesSuite extends munit.ScalaCheckSuite:

  private val tree = Bin.Node(Bin.Node(Bin.Leaf(1), Bin.Leaf(2)), Bin.Leaf(3))
  private val Deep = 100000
  private val deepSum = (0 to Deep).sum
  private val BinT = Traverse[BinF]

  private type Or[A] = Either[String, A]

  /** A strict `M` whose `flatMap` wraps each result in a new value. */
  private type Logged[A] = Writer[Int, A]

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
      .cata[Bin, Int]((b, children) =>
        b match
          case Bin.Leaf(n) => n
          case _           => children(0) + children(1)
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

  /** Every `…M` scheme in `M`, each made and run by its own thunk: three folds of `deep`, then five
    * builds of a `seed`-deep spine. Declares the schemes' `Id` proofs, one per `M`-wrapped type,
    * and forwards them (they are givens in scope here), so `M = Id` runs the pure schemes; `T` is
    * the layers' `Traverse`, a probe's in [[layersListed]].
    */
  private def everyM[M[_]](deep: Bin, seed: Int)(using
      M: Monad[M],
      T: Traverse[BinF],
      ev: IsId[M, Int] = null,
      evBin: IsId[M, Bin] = null,
      evLayer: IsId[M, BinF[Int]] = null,
      evEarly: IsId[M, Either[Int, BinF[Int]]] = null,
      evApo: IsId[M, BinF[Either[Bin, Int]]] = null,
      evFutu: IsId[M, BinF[Coattr[BinF, Int]]] = null,
  ): List[() => M[Int]] =
    val step = (n: Int) => M.pure(spineDepth.read(n))
    val depthM = Unfold.algebra[M[Int], Int, BinF](l => M.pure(depth.embed(l)))
    def built(b: M[Bin]) = M.map(b)(cata(depth).get)
    List(
      () => cataM(Unfold.algebra[M[Int], Int, BinF](l => M.pure(binSum.embed(l)))).get(deep),
      () =>
        paraM(
          Unfold.algebra[M[Int], (Bin, Int), BinF](l => M.pure(binSum.embed(BinT.map(l)(_._2))))
        ).get(deep),
      () =>
        histoM(
          Unfold.algebra[M[Int], Attr[BinF, Int], BinF](l =>
            M.pure(binSum.embed(BinT.map(l)(_.head)))
          )
        ).get(deep),
      () => hyloM(step, depthM).get(seed),
      () => elgotM[M, BinF, Int, Int](n => M.map(step(n))(Right(_)), depthM).get(seed),
      () => built(anaM[M, BinF, Int, Bin](step).reverseGet(seed)),
      () =>
        built(apoM[M, BinF, Int, Bin](n => M.map(step(n))(BinT.map(_)(Right(_)))).reverseGet(seed)),
      () =>
        built(
          futuM[M, BinF, Int, Bin](n => M.map(step(n))(BinT.map(_)(Coattr.Pure(_))))
            .reverseGet(seed)
        ),
    )

  /** `BinF`'s `Traverse`, counting the layers whose children it lists (`foldLeft`): the effectful
    * engine lists every node's, the pure schemes none.
    */
  final private class Listing extends Traverse[BinF]:
    var listed = 0

    def traverse[G[_]: cats.Applicative, A, B](fa: BinF[A])(f: A => G[B]): G[BinF[B]] =
      BinT.traverse(fa)(f)

    override def map[A, B](fa: BinF[A])(f: A => B): BinF[B] = BinT.map(fa)(f)

    def foldLeft[A, B](fa: BinF[A], b: B)(f: (B, A) => B): B =
      listed += 1
      BinT.foldLeft(fa, b)(f)

    def foldRight[A, B](fa: BinF[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      BinT.foldRight(fa, lb)(f)

  /** How many layers each of `runs` lists, through a [[Listing]]: 0 is the pure engine. */
  private def layersListed(runs: Traverse[BinF] ?=> List[() => Any]): List[Int] =
    val probe = Listing()
    runs(using probe).map { run =>
      probe.listed = 0
      val _ = run()
      probe.listed
    }

  test("…M schemes run the pure engine in Id, directly or through forwarded proofs, else not") {
    // called directly in `Id`: the compiler finds the proofs
    assertEquals(
      layersListed(
        List(
          () => cataM[Id, BinF, Bin, Int](binSum).get(tree),
          () => hyloM[Id, BinF, Int, Int](spineDepth.read, depth).get(3),
        )
      ),
      List(0, 0),
    )
    // a caller generic in `M` that forwards them (`everyM`): pure in `Id`, not in `Option`
    assertEquals(layersListed(everyM[Id](tree, 3)), List.fill(8)(0))
    assert(layersListed(everyM[Option](tree, 3)).forall(_ > 0))
    // a caller generic in `M` that does not forward them: the effectful engine, even in `Id`
    assert(layersListed(forgets[Id](tree, 3)).forall(_ > 0))
  }

  /** [[everyM]] from a caller generic in `M` that does not forward the `Id` proofs. */
  private def forgets[M[_]: Monad](deep: Bin, seed: Int)(using Traverse[BinF]) =
    everyM[M](deep, seed)

  test(s"stack safety at depth $Deep: every …M scheme in Id, Option, Either, Eval and Writer") {
    val expected = List.fill(3)(deepSum) ++ List.fill(5)(Deep)
    assertEquals(everyM[Id](spine(Deep), Deep).map(_()), expected)
    assertEquals(forgets[Id](spine(Deep), Deep).map(_()), expected) // the effectful engine in `Id`
    assertEquals(everyM[Option](spine(Deep), Deep).map(_()), expected.map(Some(_)))
    assertEquals(everyM[Or](spine(Deep), Deep).map(_()), expected.map(Right(_)))
    assertEquals(everyM[Eval](spine(Deep), Deep).map(_()).map(_.value), expected)
    assertEquals(everyM[Logged](spine(Deep), Deep).map(_()).map(_.value), expected)
  }

  // `everyM` forwards the `Id` proofs, so `Id` runs the pure schemes: the effectful engine is checked
  // against them in `Id` without the proofs (`forgets`), `Option`, `Either`, `Eval` and `Writer`
  property(
    "every …M scheme on the effectful engine is its pure twin, past the limit too"
  ) {
    org.scalacheck.Prop.forAll(arbBin.arbitrary, seeds) { (tree, seed) =>
      val expected = List.fill(3)(cata(binSum).get(tree)) ++ List.fill(5)(seed)
      forgets[Id](tree, seed).map(_()) == expected &&
      everyM[Option](tree, seed).map(_()) == expected.map(Some(_)) &&
      everyM[Or](tree, seed).map(_()) == expected.map(Right(_)) &&
      everyM[Eval](tree, seed).map(_()).map(_.value) == expected &&
      everyM[Logged](tree, seed).map(_()).map(_.value) == expected
    }
  }

  test("Writer: each step and fold of a …M scheme is logged once, past the on-stack limit too") {
    val step = (n: Int) => Writer(1, spineDepth.read(n))
    val alg = Unfold.algebra[Logged[Int], Int, BinF](l => Writer(1, depth.embed(l)))
    assertEquals(hyloM(step, alg).get(Deep).run, (2 * (2 * Deep + 1), Deep))
    assertEquals(anaM[Logged, BinF, Int, Bin](step).reverseGet(Deep).written, 2 * Deep + 1)
  }

  /** A left spine `d` nodes deep: every node's first child is the deep one. */
  private def leftSpine(d: Int): Bin =
    (1 to d).foldLeft(Bin.Leaf(0): Bin)((t, i) => Bin.Node(t, Bin.Leaf(i)))

  /** The on-stack path's other shapes — a left spine and a [[Deep]]-wide node — folded and built,
    * every value made by `M.map(M.unit)`, which `Eval` defers until it is forced.
    */
  private def otherShapes[M[_]](using M: Monad[M]): List[M[Int]] =
    def later[X](x: => X): M[X] = M.map(M.unit)(_ => x)
    val wide = Rose(0, List.tabulate(Deep)(Rose(_, Nil)))
    val roseM = Unfold.algebra[M[Int], Int, RoseF](l => later(roseSum.embed(l)))
    val leftStep = (n: Int) => later(if n <= 0 then LeafF(0) else NodeF(n - 1, -1))
    val wideStep = (n: Int) => later(RoseF(n.max(0), if n < 0 then List.range(0, Deep) else Nil))
    List(
      cataM(Unfold.algebra[M[Int], Int, BinF](l => later(binSum.embed(l)))).get(leftSpine(Deep)),
      cataM(roseM).get(wide),
      hyloM(leftStep, Unfold.algebra[M[Int], Int, BinF](l => later(depth.embed(l)))).get(Deep),
      hyloM(wideStep, roseM).get(-1),
      M.map(anaM[M, RoseF, Int, Rose](wideStep).reverseGet(-1))(cata(roseSum).get),
    )

  test(
    s"stack safety in Id, Option, Either, forced Eval and Writer: a left spine, a $Deep-wide node"
  ) {
    val wideSum = (0 until Deep).sum
    val expected = List(deepSum, wideSum, Deep, wideSum, wideSum)
    assertEquals(otherShapes[Id], expected)
    assertEquals(otherShapes[Option], expected.map(Some(_)))
    assertEquals(otherShapes[Or], expected.map(Right(_)))
    assertEquals(otherShapes[Eval].map(_.value), expected)
    assertEquals(otherShapes[Logged].map(_.value), expected)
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
    // a Basis passed explicitly lands in its own clause, not the proofs' (last)
    assertEquals(visits(cataM(failAt[Int])(using summon[Basis[BinF, Bin]]).get(spine(Deep))), 4)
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
