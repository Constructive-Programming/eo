package dev.constructive.eo
package bench

import cats.Traverse

import optics.{Fold, Unfold}
import schemes.{Basis, Schemes}

/** A linear pattern functor, like an event stream: at most one child per case. */
enum Ev[+A]:
  case Event(next: A)
  case Done

object Ev:
  given Traverse[Ev] = Basis.traverse

/** A fused `hylo` over a chain of `events` events (an event stream: [[Ev]]). Past 512 events the
  * rest of the chain runs on the heap engine's linear walk. Against it, the same walk by hand: the
  * layers unfolded onto an array, then folded back innermost first.
  */
class SchemesChainBench extends JmhDefaults:

  @Param(Array("500", "20000"))
  var events: Int = 500

  private def step(n: Int): Ev[Int] = if n == 0 then Ev.Done else Ev.Event(n - 1)

  private val count = Unfold.algebra[Long, Long, Ev] {
    case Ev.Done     => 0L
    case Ev.Event(c) => c + 1
  }

  private val hyloFusedOpt = Schemes.hylo[Ev, Int, Long](
    Fold.coalgebra(n => if n == 0 then Ev.Done else Ev.Event(n - 1)),
    Unfold.algebra {
      case Ev.Done     => 0L
      case Ev.Event(c) => c + 1
    },
  )

  private val hyloFusedValueOpt = Schemes.hylo[Ev, Int, Long](Fold.coalgebra(step), count)

  @Benchmark def hyloFused: Long = hyloFusedOpt.get(events)
  @Benchmark def hyloFusedValue: Long = hyloFusedValueOpt.get(events)

  @Benchmark def hand: Long =
    @scala.annotation.tailrec
    def down(l: Ev[Int], held: Array[Ev[Int]], k: Int): Long = l match
      case e @ Ev.Event(n) =>
        val hs = if k == held.length then java.util.Arrays.copyOf(held, k * 2) else held
        hs(k) = e
        down(step(n), hs, k + 1)
      case Ev.Done => up(held, k, 0L)
    @scala.annotation.tailrec
    def up(held: Array[Ev[Int]], k: Int, r: Long): Long =
      if k == 0 then r
      else
        up(
          held,
          k - 1,
          held(k - 1) match
            case Ev.Event(_) => r + 1
            case Ev.Done     => r
        )
    down(step(events), new Array[Ev[Int]](64), 0)
