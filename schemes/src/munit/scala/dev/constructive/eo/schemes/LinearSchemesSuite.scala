package dev.constructive.eo
package schemes

import scala.collection.mutable.ArrayBuffer

import cats.Traverse

import optics.{Fold, Unfold}
import samples.{Line, LineF}
import samples.BinF.{LeafF, NodeF}
import samples.LineF.{EndF, StepF, StopF}
import Schemes.*

/** The fused schemes over a linear pattern functor (`LineF`: at most one child per case, the child
  * before a constant) against the runtime ones. Past the on-stack limit they run on
  * `HeapStack.linear`, which takes no stack from the thread's cache.
  */
class LinearSchemesSuite extends munit.FunSuite:

  private val plain: Basis[LineF, Line] = Basis(LineF.basis.project.read, LineF.basis.embed.embed)

  // an even seed ends in `End`, an odd one in `Stop`; 200 001 is 100 000 levels deep
  private val Seeds = List(-1, 0, 3, 1022, 1023, 1024, 1025, 200000, 200001)

  inline def grow = Fold.coalgebra[Int, LineF, Int](n =>
    if n <= 0 then if n == 0 then EndF(5) else StopF else StepF(n - 2, n)
  )

  inline def weigh = Unfold.algebra[Int, Int, LineF] {
    case EndF(n)     => n
    case StepF(r, t) => r * 31 + t
    case StopF       => -1
  }

  // held in a `val`: the algebra runs on each rebuilt layer
  private val weighLong = Unfold.algebra[Long, Long, LineF] {
    case EndF(n)     => n.toLong
    case StepF(r, t) => r * 3000000019L + t
    case StopF       => Long.MinValue
  }

  inline def weighDouble = Unfold.algebra[Double, Double, LineF] {
    case EndF(n)     => n * 0.5
    case StepF(r, t) => r * 0.75 + t
    case StopF       => 0.1
  }

  test("hylo with Int, Long and Double results, ana and cata: as the runtime ones give") {
    val built = ana[LineF, Int, Line](grow)
    val builtRun = ana[LineF, Int, Line](grow)(using Traverse[LineF], plain)
    for n <- Seeds do
      assertEquals(hylo(grow, weigh).get(n), hyloRun(grow, weigh).get(n))
      assertEquals(hylo(grow, weighLong).get(n), hyloRun(grow, weighLong).get(n))
      assertEquals(hylo(grow, weighDouble).get(n), hyloRun(grow, weighDouble).get(n))
      // a deep line's `equals` recurses: compared through a fold instead
      val (line, lineRun) = (built.reverseGet(n), builtRun.reverseGet(n))
      assertEquals(cata(weighLong).get(line), cataRun(weighLong).get(lineRun))
      assertEquals(cata(weigh).get(line), cata(weigh)(using Traverse[LineF], plain).get(line))
      assertEquals(cata(weighLong).get(line), hyloRun(grow, weighLong).get(n))
  }

  private def stepOf(n: Int): LineF[Int] = if n % 3 == 0 then StepF(n - 1, -n) else StepF(n - 1, n)

  test("a coalgebra in place with local definitions, a match and a helper call: as the runtime") {
    inline def grown = Fold.coalgebra[Int, LineF, Int] { n =>
      val half = n / 2
      n % 4 match
        case _ if n <= 0 => if n == 0 then EndF(half) else StopF
        case 1           => StepF(n - 1, half)
        case _           => stepOf(n)
    }
    for n <- List(-1, 0, 7, 1500, 100000) do
      assertEquals(hylo(grown, weigh).get(n), hyloRun(grown, weigh).get(n))
      assertEquals(hylo(grown, weighLong).get(n), hyloRun(grown, weighLong).get(n))
      val line = ana[LineF, Int, Line](grown).reverseGet(n)
      assertEquals(cata(weighLong).get(line), hyloRun(grown, weighLong).get(n))
  }

  test("the coalgebra and algebra are called in the runtime's order: every seed, then every fold") {
    def logged(fused: Boolean): List[String] =
      val log = ArrayBuffer.empty[String]
      val down = Fold.coalgebra[Int, LineF, Int] { n =>
        log += s"seed $n"
        if n <= 0 then EndF(0) else StepF(n - 1, n)
      }
      val up = Unfold.algebra[Int, Int, LineF] {
        case EndF(n)     => log += "end"; n
        case StepF(r, t) => log += s"step $t"; r + t
        case StopF       => 0
      }
      val _ = if fused then hylo(down, up).get(2000) else hyloRun(down, up).get(2000)
      log.toList
    assertEquals(logged(fused = true), logged(fused = false))
  }

  private def busy = HeapStack.plain.get().busy || HeapStack.raw.get().busy

  test("past the on-stack limit a chain takes no stack from the thread; two children still do") {
    val chain = hylo[LineF, Int, Boolean](
      Fold.coalgebra(n => if n <= 0 then EndF(0) else StepF(n - 1, n)),
      Unfold.algebra {
        case EndF(_)     => busy
        case StepF(r, _) => r
        case StopF       => false
      },
    )
    val tree = hylo[samples.BinF, Int, Boolean](
      Fold.coalgebra(n => if n <= 0 then LeafF(0) else NodeF(-1, n - 1)),
      Unfold.algebra {
        case LeafF(n)    => n == 0 && busy
        case NodeF(l, r) => l || r
      },
    )
    assert(!chain.get(2000))
    assert(tree.get(2000))
  }

  test("a deep chain inside another's algebra") {
    val inner = hylo(grow, weigh)
    val outer = hylo[LineF, Int, Int](
      Fold.coalgebra(n => if n <= 0 then EndF(0) else StepF(n - 1, n)),
      Unfold.algebra {
        case EndF(_)     => inner.get(4000)
        case StepF(r, t) => r + t
        case StopF       => 0
      },
    )
    assertEquals(outer.get(2000), hyloRun(grow, weigh).get(4000) + (1 to 2000).sum)
  }
