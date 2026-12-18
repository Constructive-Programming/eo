package dev.constructive.eo
package schemes

import scala.collection.mutable.ArrayBuffer

import cats.Traverse

import optics.{Fold, Unfold}
import samples.{Events, EventsF, Line, LineF}
import samples.BinF.{LeafF, NodeF}
import samples.EventsF.{CloseF, DoneF, OpenF, ValueF}
import samples.LineF.{EndF, StepF, StopF}
import Schemes.*

/** The fused schemes over linear pattern functors against the runtime ones: `LineF` (the child
  * before a constant) and `EventsF[String, _]` (generic in its payload, constants on both sides of
  * the child), both with a derived `Traverse` and basis. Past the on-stack limit they run on a
  * linear walk (`HeapStack.linear` for `cata`, the generated `walk` for `ana` / `hylo`), which
  * takes no stack from the thread's cache. The derived basis' own loops (`para`, `zygo`, `histo`,
  * `apo`, `futu`) run on the same deep chains, against a basis that was not derived.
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

  // a derived functor generic in its payload

  type EvF[x] = EventsF[String, x]

  private val evDerived = summon[Basis[EvF, Events[String]]]

  private val evPlain: Basis[EvF, Events[String]] =
    Basis(evDerived.project.read, evDerived.embed.embed)

  private val EventSeeds = List(0, 1, 5, 600, 100000)

  inline def emit = Fold.coalgebra[Int, EvF, Int] { n =>
    if n <= 0 then DoneF(n.toLong - 1)
    else
      n % 4 match
        case 0 => OpenF("o" + n % 10, n - 1, n)
        case 1 => ValueF((n % 100).toString, n - 1)
        case 2 => CloseF(n - 1)
        case _ => ValueF("v", n - 1)
  }

  inline def tally = Unfold.algebra[Long, Long, EvF] {
    case OpenF(tag, r, d) => r * 31 + tag.length * d
    case ValueF(v, r)     => r * 17 + v.length
    case CloseF(r)        => r - 3
    case DoneF(t)         => t
  }

  private val tallyValue = tally

  private def busy = HeapStack.plain.get().busy || HeapStack.raw.get().busy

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

  // ----- the derived functor generic in its payload ----------------------------------------------

  test("a derived functor generic in its payload: fused hylo, ana and cata as the runtime ones") {
    val built = ana[EvF, Int, Events[String]](emit)
    val builtRun = ana[EvF, Int, Events[String]](emit)(using Traverse[EvF], evPlain)
    for n <- EventSeeds do
      val expected = hyloRun(emit, tally).get(n)
      assertEquals(hylo(emit, tally).get(n), expected)
      assertEquals(hylo(emit, tallyValue).get(n), expected)
      val (events, eventsRun) = (built.reverseGet(n), builtRun.reverseGet(n))
      assertEquals(cataRun(tally)(using Traverse[EvF], evPlain).get(eventsRun), expected)
      assertEquals(cata(tally).get(events), expected)
      assertEquals(cata(tallyValue).get(events), expected)
  }

  test("a derived functor generic in its payload runs the linear walk, not the runtime scheme") {
    val probe = hylo[EvF, Int, Boolean](
      emit,
      Unfold.algebra {
        case DoneF(_)       => busy
        case OpenF(_, r, _) => r
        case ValueF(_, r)   => r
        case CloseF(r)      => r
      },
    )
    val events = ana[EvF, Int, Events[String]](emit).reverseGet(2000)
    val folded = cata[EvF, Events[String], Boolean](Unfold.algebra {
      case DoneF(_)       => busy
      case OpenF(_, r, _) => r
      case ValueF(_, r)   => r
      case CloseF(r)      => r
    })
    assert(!probe.get(2000))
    assert(!folded.get(events))
  }

  test("the derived basis' own folds and builds on a deep chain, as over a basis not derived") {
    val closes = Unfold.algebra[Long, (Events[String], Long), EvF] {
      case CloseF((Events.Close(_), r)) => r + 2
      case CloseF((_, r))               => r + 1
      case OpenF(_, (_, r), d)          => r + d
      case ValueF(v, (_, r))            => r + v.length
      case DoneF(t)                     => t
    }
    val depth = Unfold.algebra[Long, Long, EvF] {
      case DoneF(_)       => 0
      case OpenF(_, r, _) => r + 1
      case ValueF(_, r)   => r + 1
      case CloseF(r)      => r + 1
    }
    val weighed = Unfold.algebra[Long, (Long, Long), EvF] {
      case OpenF(_, (d, r), k) => r + d * k
      case ValueF(_, (d, r))   => r + d
      case CloseF((d, r))      => r - d
      case DoneF(t)            => t
    }
    val histories = Unfold.algebra[Long, Attr[EvF, Long], EvF] {
      case CloseF(a)      => a.head + 1
      case OpenF(_, a, d) => a.head * 3 + d
      case ValueF(v, a)   => a.head + v.length
      case DoneF(t)       => t
    }
    val apoGrow = Fold.coalgebra[Int, EvF, Either[Events[String], Int]](n =>
      if n <= 0 then DoneF(0)
      else if n == 1 then CloseF(Left(Events.Done(7L)))
      else ValueF("a", Right(n - 1))
    )
    val futuGrow = Fold.coalgebra[Int, EvF, Coattr[EvF, Int]](n =>
      if n <= 1 then DoneF(n.toLong)
      else OpenF("f", Coattr.Roll(CloseF(Coattr.Pure(n - 2))), n)
    )
    def schemes(b: Basis[EvF, Events[String]]) =
      given Basis[EvF, Events[String]] = b
      (
        List(para(closes), zygo(depth, weighed), histo(histories)),
        List(apo[EvF, Int, Events[String]](apoGrow), futu[EvF, Int, Events[String]](futuGrow)),
      )
    val ((folds1, builds1), (folds0, builds0)) = (schemes(evDerived), schemes(evPlain))
    // a deep chain's `equals` recurses: built chains compared through a fold
    val measure = cataRun(tally)(using Traverse[EvF], evPlain)
    for n <- EventSeeds do
      val events = ana[EvF, Int, Events[String]](emit).reverseGet(n)
      folds1.zip(folds0).foreach((f1, f0) => assertEquals(f1.get(events), f0.get(events)))
      builds1.zip(builds0).foreach { (b1, b0) =>
        assertEquals(measure.get(b1.reverseGet(n)), measure.get(b0.reverseGet(n)))
      }
  }
