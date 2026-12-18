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

/** A log: a recursive type whose pattern functor [[LogF]] has a derived `Traverse` and basis, so
  * `cata` and `ana` fuse too. Linear, with a constant beside the child (`Entry`).
  */
enum Log:
  case Entry(level: Int, next: Log)
  case Mark(next: Log)
  case End

enum LogF[+A]:
  case EntryF(level: Int, next: A)
  case MarkF(next: A)
  case EndF

object LogF:
  given Traverse[LogF] = Basis.traverse
  given Basis[LogF, Log] = Basis.derived

/** Fused schemes over a chain of `events` events. Past 512 events the rest of the chain runs on a
  * linear walk.
  *
  *   - `hylo*` / `hand` over [[Ev]] (only a derived `Traverse`): `hand` is the same walk by hand,
  *     the layers unfolded onto an array, then folded back innermost first.
  *   - `log*` over [[Log]], its pattern functor [[LogF]] derived (`Traverse` and basis): `hylo`,
  *     `cata` of a prebuilt log and `ana` building one, each against the plain loop you would write
  *     by hand (`*Hand`): no layers, the fold innermost first.
  */
class SchemesChainBench extends JmhDefaults:

  @Param(Array("500", "20000"))
  var events: Int = 500

  private var log: Log = Log.End

  @Setup(Level.Trial)
  def setup(): Unit =
    log = logAnaHand
    require(logCata == logHyloHand && logHylo == logHyloHand && logCataHand == logHyloHand)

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

  // ----- a derived pattern functor: cata, ana and hylo over `Log` ---------------------------------

  // the seed's case: 0 ends, a multiple of 4 marks, any other an entry at level n % 7
  inline def logSeeds = Fold.coalgebra[Int, LogF, Int](n =>
    if n == 0 then LogF.EndF
    else if n % 4 == 0 then LogF.MarkF(n - 1)
    else LogF.EntryF(n % 7, n - 1)
  )

  inline def logFold = Unfold.algebra[Long, Long, LogF] {
    case LogF.EndF         => 0L
    case LogF.MarkF(r)     => logStep(-1, r)
    case LogF.EntryF(l, r) => logStep(l, r)
  }

  // a mark is level -1
  private def logStep(level: Int, r: Long): Long = if level < 0 then r + 1 else r * 31 + level

  private val logHyloOpt = Schemes.hylo[LogF, Int, Long](logSeeds, logFold)
  private val logCataOpt = Schemes.cata[LogF, Log, Long](logFold)
  private val logAnaOpt = Schemes.ana[LogF, Int, Log](logSeeds)

  @Benchmark def logHylo: Long = logHyloOpt.get(events)
  @Benchmark def logCata: Long = logCataOpt.get(log)
  @Benchmark def logAna: Log = logAnaOpt.reverseGet(events)

  // seed k is known from k alone, so the hand loops go innermost first with no stack
  @Benchmark def logHyloHand: Long =
    @scala.annotation.tailrec
    def go(k: Int, r: Long): Long =
      if k > events then r else go(k + 1, logStep(if k % 4 == 0 then -1 else k % 7, r))
    go(1, 0L)

  @Benchmark def logAnaHand: Log =
    @scala.annotation.tailrec
    def go(k: Int, s: Log): Log =
      if k > events then s else go(k + 1, if k % 4 == 0 then Log.Mark(s) else Log.Entry(k % 7, s))
    go(1, Log.End)

  // a log read top-down: its levels onto an array, then folded innermost first
  @Benchmark def logCataHand: Long =
    @scala.annotation.tailrec
    def down(l: Log, levels: Array[Int], k: Int): Long =
      val ls = if k == levels.length then java.util.Arrays.copyOf(levels, k * 2) else levels
      l match
        case Log.End         => up(levels, k, 0L)
        case Log.Mark(n)     => ls(k) = -1; down(n, ls, k + 1)
        case Log.Entry(v, n) => ls(k) = v; down(n, ls, k + 1)
    @scala.annotation.tailrec
    def up(levels: Array[Int], k: Int, r: Long): Long =
      if k == 0 then r else up(levels, k - 1, logStep(levels(k - 1), r))
    down(log, new Array[Int](64), 0)
