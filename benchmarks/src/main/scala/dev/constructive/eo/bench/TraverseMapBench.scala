package dev.constructive.eo
package bench

import scala.compiletime.uninitialized

import data.PSVec
import optics.Traversal as EoTraversal

/** `.modify` through the `Traverse` adapters behind `Traversal.first` / `second` / `both` and
  * `Traversal.each[PSVec]`. `TraverseTraversal.from` rebuilds through `Traverse[T].map`, which cats
  * defaults to `traverse` at `Id` unless the instance overrides it. `hand*` is the code you'd write
  * without optics.
  */
class BitraverseModifyBench extends JmhDefaults:

  var pair: (Int, Int) = (1, 2)
  val inc: Int => Int = _ + 1

  val eoFirst = EoTraversal.first[Tuple2, Int, Int, Int]
  val eoSecond = EoTraversal.second[Tuple2, Int, Int, Int]
  val eoBoth = EoTraversal.both[Tuple2, Int, Int]

  @Benchmark def eoFirstModify: (Int, Int) = eoFirst.modify(inc)(pair)
  @Benchmark def handFirstModify: (Int, Int) = (inc(pair._1), pair._2)
  @Benchmark def eoSecondModify: (Int, Int) = eoSecond.modify(inc)(pair)
  @Benchmark def handSecondModify: (Int, Int) = (pair._1, inc(pair._2))
  @Benchmark def eoBothModify: (Int, Int) = eoBoth.modify(inc)(pair)
  @Benchmark def handBothModify: (Int, Int) = (inc(pair._1), inc(pair._2))

class PSVecEachModifyBench extends JmhDefaults:

  @Param(Array("8", "64", "512"))
  var size: Int = uninitialized

  var vec: PSVec[Int] = uninitialized
  val inc: Int => Int = _ + 1
  val eoEach = EoTraversal.each[PSVec, Int]

  @Setup(Level.Iteration)
  def init(): Unit = vec = PSVec.from(0 until size)

  @Benchmark def eoEachModify: PSVec[Int] = eoEach.modify(inc)(vec)
  @Benchmark def handMap: PSVec[Int] = PSVec.pSVecFunctor.map(vec)(inc)
