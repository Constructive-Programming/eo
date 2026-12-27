package dev.constructive.eo
package bench

import fixture.*
import optics.{AffineFold, Fold, Getter, Traversal}
import schemes.Schemes

/** Reads through a composition with a read-only side: each pair of optics in the table lands in a
  * `Getter`, an `AffineFold` or a `Fold`, and should read like the code written by hand. The
  * `hand*` rows are that code.
  *
  * `lensCata` reads through a recursion scheme: a lens onto a tree, then its fused `cata`.
  */
class ReadComposeBench extends JmhDefaults:
  import NestedOptics.{d3, eoFlag, eoN1, eoN2, eoGetValue}
  import SchemesFixtures.*

  final case class Boxed(tree: Bin)

  private val leaves: List[Nested0] = List.tabulate(64)(i => d3.n.n.n.copy(value = i))
  private val boxed = Boxed(Bin.Node(Bin.Node(Bin.Leaf(1), Bin.Leaf(2)), Bin.Leaf(3)))

  private val getterLens =
    Getter[Nested3, Nested2](_.n).andThen(eoN2).andThen(eoN1).andThen(eoGetValue)

  private val affine =
    AffineFold[Nested3, Nested2](n => Some(n.n)).andThen(eoN2).andThen(eoN1).andThen(eoFlag)

  private val foldLens = Fold[List, Nested0].andThen(eoGetValue)
  private val eachGetter = Traversal.each[List, Nested0].andThen(eoGetValue)

  private val eachAffine =
    Traversal.each[List, Nested0].andThen(AffineFold[Nested0, String](_.flag))

  private val foldEach =
    Fold[Option, List[Nested0]].andThen(Traversal.each[List, Nested0]).andThen(eoGetValue)

  private val lensCata =
    EoLens[Boxed, Bin](_.tree, (_, t) => Boxed(t))
      .andThen(Schemes.cata[BinD, Bin, Int](derivedSumInPlace))

  @Benchmark def eoGetterLens: Int = getterLens.get(d3)
  @Benchmark def handGetterLens: Int = d3.n.n.n.value
  @Benchmark def eoAffine: Option[String] = affine.getOption(d3)
  @Benchmark def handAffine: Option[String] = d3.n.n.n.flag
  @Benchmark def eoFoldLens: Int = foldLens.foldMap(identity[Int])(leaves)
  @Benchmark def eoEachGetter: Int = eachGetter.foldMap(identity[Int])(leaves)
  @Benchmark def eoEachAffine: Int = eachAffine.foldMap(_.length)(leaves)
  @Benchmark def eoFoldEach: Int = foldEach.foldMap(identity[Int])(Some(leaves))
  @Benchmark def handEachGetter: Int = leaves.foldLeft(0)(_ + _.value)
  @Benchmark def eoLensCata: Int = lensCata.get(boxed)
  @Benchmark def handLensCata: Int = handSum(boxed.tree)
