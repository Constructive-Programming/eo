package dev.constructive.eo
package schemes

import scala.annotation.tailrec
import scala.language.implicitConversions

import cats.Monad
import cats.data.{Kleisli, StateT}
import org.specs2.mutable.Specification

import optics.{Fold, Plated, Unfold}
import generics.plate
import schemes.samples.{Bin, BinF, Expr, Rose, RoseF}
import schemes.samples.TypedFixtures.{binSpine, binSum, spine}
import SchemeFixtures.*

/** Probes the engines' on-stack MECHANISM, not just their values: the other suites pin values at
  * depths past every limit, which would pass even if an engine ran every node on its heap machine.
  * Each probe wraps a scheme's algebra or coalgebra and records `Thread.getStackTrace.length` on
  * every call. Recursing on the JVM stack nests a few frames per tree level, so the spread (max
  * minus min) over a linear chain grows with its depth; a heap machine calls back from one loop at
  * a roughly constant depth, so past an engine's limit the spread stops growing. Relative
  * assertions only: an absolute frame count is JVM-fragile.
  *
  * The last example is not a probe: it runs the effectful engine under `StateT` / `Kleisli` over a
  * strict `F` — monads whose `flatMap` defers its continuation into `F`'s frames — on a thread with
  * a 1 MB stack, where a walk that nested one frame block per deferred step would overflow.
  *
  * JVM-only (`.jvm`): Scala.js and Scala Native stub `Thread.getStackTrace` out (an empty trace),
  * so the probes cannot observe frame nesting there.
  */
class SchemesStackSpec extends Specification:

  private given Plated[Expr] = plate[Expr]

  /** Records the min / max JVM stack depth seen across calls of the functions it wraps. */
  final private class Probe:
    var maxD = 0
    var minD = Int.MaxValue
    def spread: Int = maxD - minD

    def wrap[A, B](f: A => B): A => B = a =>
      tick()
      f(a)

    def wrap2[A, B, C](f: (A, B) => C): (A, B) => C = (a, b) =>
      tick()
      f(a, b)

    private def tick(): Unit =
      val d = Thread.currentThread().getStackTrace.length
      if d > maxD then maxD = d
      if d < minD then minD = d

  private def spread(run: Probe => Any): Int =
    val probe = Probe()
    val _ = run(probe)
    probe.spread

  // ----- UntypedSchemes: on stack below OnStackLimit (512) ---------------------------------

  "untyped hylo recurses on the JVM call stack below OnStackLimit" >> {
    val probe = Probe()
    ((Schemes.untyped.hylo(probe.wrap(spineExpand), spineDepth).get(50) == 50) &&
      (probe.spread >= 30)) must beTrue
  }

  "untyped ana recurses on the JVM call stack below OnStackLimit" >> {
    val probe = Probe()
    val built: Expr = Schemes.untyped.ana(probe.wrap(negCoalg)).reverseGet(50)
    ((built != null) && (probe.spread >= 30)) must beTrue
  }

  "untyped cata recurses on the JVM call stack below OnStackLimit" >> {
    val probe = Probe()
    @tailrec def negSpine50(e: Expr, i: Int): Expr =
      if i < 50 then negSpine50(Expr.Neg(e), i + 1) else e
    val e = negSpine50(Expr.Lit(0.0), 0)
    ((Schemes.untyped.cata(probe.wrap2(negDepth)).get(e) == 50) && (probe.spread >= 30)) must beTrue
  }

  // ----- Engine.layered (the pure schemes): on stack below 512 levels, heap past them -------

  private def sum(p: Probe) = Unfold.algebra[Int, Int, BinF](p.wrap(binSum.embed))
  private def grow(p: Probe) = Fold.coalgebra[Int, BinF, Int](p.wrap(binSpine.read))

  "typed cata / hylo / ana recurse on the JVM call stack below the limit" >> {
    (spread(p => Schemes.cata(sum(p)).get(spine(50))) must be_>=(30))
      .and(spread(p => Schemes.hylo(binSpine, sum(p)).get(50)) must be_>=(30))
      .and(spread(p => Schemes.ana[BinF, Int, Bin](grow(p)).reverseGet(50)) must be_>=(30))
  }

  "typed cata / hylo / ana nest no deeper past the limit: the heap engine takes the subtree" >> {
    def cata(d: Int) = spread(p => Schemes.cata(sum(p)).get(spine(d)))
    def hylo(d: Int) = spread(p => Schemes.hylo(binSpine, sum(p)).get(d))
    def ana(d: Int) = spread(p => Schemes.ana[BinF, Int, Bin](grow(p)).reverseGet(d))
    (cata(3000) must be_<=(cata(600) + 10))
      .and(cata(600) must be_>=(500))
      .and(hylo(3000) must be_<=(hylo(600) + 10))
      .and(ana(3000) must be_<=(ana(600) + 10))
  }

  // ----- Engine.refold (the …M schemes): on stack within the 256 budget, heap past it ---------

  private def sumM(p: Probe) =
    Unfold.algebra[Option[Int], Int, BinF](p.wrap(l => Some(binSum.embed(l))))

  private def growM(p: Probe): Int => Option[BinF[Int]] = p.wrap(n => Some(binSpine.read(n)))

  "typed cataM / hyloM / anaM [Option] recurse on the JVM call stack within the budget" >> {
    (spread(p => Schemes.cataM(sumM(p)).get(spine(30))) must be_>=(30))
      .and(spread(p => Schemes.hyloM(growM(p), sumM(p)).get(30)) must be_>=(30))
      .and(
        spread(p => Schemes.anaM[Option, BinF, Int, Bin](growM(p)).reverseGet(30)) must be_>=(30)
      )
  }

  "typed cataM / hyloM / anaM [Option] nest no deeper past the budget" >> {
    // a right spine spends two of the 256 per level (one level, one earlier sibling)
    def cataM(d: Int) = spread(p => Schemes.cataM(sumM(p)).get(spine(d)))
    def hyloM(d: Int) = spread(p => Schemes.hyloM(growM(p), sumM(p)).get(d))
    def anaM(d: Int) =
      spread(p => Schemes.anaM[Option, BinF, Int, Bin](growM(p)).reverseGet(d))
    (cataM(3000) must be_<=(cataM(300) + 10))
      .and(cataM(300) must be_>=(250))
      .and(hyloM(3000) must be_<=(hyloM(300) + 10))
      .and(anaM(3000) must be_<=(anaM(300) + 10))
  }

  // ----- Engine.refold under a monad that defers `flatMap` without trampolining -------------

  /** Runs `body` on a thread with a 1 MB stack: a nesting overflow comes back as a `Left`. */
  private def onSmallStack[A](body: => A): Either[Throwable, A] =
    var out: Either[Throwable, A] = Left(new IllegalStateException("not run"))
    val run: Runnable = () =>
      out =
        try Right(body)
        catch case e: Throwable => Left(e)
    val t = new Thread(null, run, "schemes-1mb", 1L << 20)
    t.start()
    t.join()
    out

  private type StOr[A] = StateT[Either[String, *], Unit, A]
  private type KlOr[A] = Kleisli[Either[String, *], Unit, A]

  /** The issue's shape: `F = List`, a tree `depth` levels deep whose inner nodes fan out to `width`
    * children.
    */
  private def countFanM[M[_]](width: Int, depth: Int)(using M: Monad[M]): M[Int] =
    Schemes
      .hyloM[M, List, Int, Int](
        level => M.pure(if level < depth then List.fill(width)(level + 1) else Nil),
        Unfold.algebra[M[Int], Int, List](kids => M.pure(1 + kids.sum)),
      )
      .get(0)

  private def countRoseM[M[_]](using M: Monad[M]): Rose => M[Int] =
    Schemes.cataM(Unfold.algebra[M[Int], Int, RoseF](l => M.pure(1 + l.children.sum))).get

  private def countBinM[M[_]](using M: Monad[M]): Bin => M[Int] =
    Schemes.cataM(Unfold.algebra[M[Int], Int, BinF](l => M.pure(binSum.embed(l)))).get

  /** A rose tree two levels deep: `width` children, each with `width` leaf children. */
  private def fan(width: Int): Rose =
    Rose(
      0,
      List.tabulate(width)(i => Rose(i + 1, List.tabulate(width)(j => Rose(i * width + j, Nil)))),
    )

  "…M schemes are stack-safe under StateT[Either] / Kleisli[Either] on a 1 MB thread" >> {
    val width = 100
    val fanNodes = 1 + width + width * width
    val chain = 255
    val chainSum = chain * (chain + 1) / 2
    (onSmallStack(countFanM[StOr](width, 2).runA(())) must beRight(Right(fanNodes)))
      .and(onSmallStack(countFanM[KlOr](width, 2).run(())) must beRight(Right(fanNodes)))
      .and(onSmallStack(countRoseM[StOr](fan(width)).runA(())) must beRight(Right(fanNodes)))
      .and(onSmallStack(countRoseM[KlOr](fan(width)).run(())) must beRight(Right(fanNodes)))
      .and(onSmallStack(countFanM[StOr](1, chain).runA(())) must beRight(Right(chain + 1)))
      .and(onSmallStack(countFanM[KlOr](1, chain).run(())) must beRight(Right(chain + 1)))
      .and(onSmallStack(countBinM[StOr](spine(chain)).runA(())) must beRight(Right(chainSum)))
      .and(onSmallStack(countBinM[KlOr](spine(chain)).run(())) must beRight(Right(chainSum)))
  }
