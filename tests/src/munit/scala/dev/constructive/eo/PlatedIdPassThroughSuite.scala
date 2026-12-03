package dev.constructive.eo

import scala.annotation.tailrec

import cats.{Id, Monad}

import generics.plate
import optics.Plated
import samples.Bin

/** `Plated.transformM`'s `Id` pass-through: a statically-`Id` call resolves the `=:=` evidence and
  * runs pure `transform` (through `mapChildren`); every other call — `Option`, `Either`, a caller
  * generic in `M` that does not forward the evidence — runs the effectful engine (through
  * `childrenArray`). munit, so it runs on every platform.
  */
class PlatedIdPassThroughSuite extends munit.FunSuite:
  import PlatedIdPassThroughSuite.*

  private val bump: Bin => Bin = {
    case Bin.Leaf(v) => Bin.Leaf(v + 1)
    case b           => b
  }

  private val small = Bin.Node(Bin.Node(Bin.Leaf(1), Bin.Leaf(2)), Bin.Leaf(3))
  private val expected = Plated.transform(bump)(small)(using base)

  /** Runs `body` with a fresh [[Probe]] as the innermost `Plated[Bin]`; returns the probe. */
  private def probed[A](body: Plated[Bin] ?=> A): (A, Probe) =
    val p = Probe()
    (body(using p), p)

  private def assertPure(p: Probe): Unit =
    assert(p.pure > 0 && p.generic == 0, s"expected the pure path, got $p")

  private def assertGeneric(p: Probe): Unit =
    assert(p.pure == 0 && p.generic > 0, s"expected the generic path, got $p")

  test("transformM[Id] takes the pure path") {
    val (r, p) = probed(Plated.transformM[Id, Bin](bump)(small))
    assertEquals(r, expected)
    assertPure(p)
  }

  test("transformM[Id] with explicit null evidence takes the generic path") {
    val (r, p) = probed(Plated.transformM[Id, Bin](bump)(small)(using Monad[Id], summon, null))
    assertEquals(r, expected)
    assertGeneric(p)
  }

  test("transformM[Option] and transformM[Either] take the generic path") {
    val (o, po) = probed(Plated.transformM[Option, Bin](b => Some(bump(b)))(small))
    assertEquals(o, Some(expected))
    assertGeneric(po)
    val (e, pe) = probed(Plated.transformM[Either[String, *], Bin](b => Right(bump(b)))(small))
    assertEquals(e, Right(expected))
    assertGeneric(pe)
  }

  test("a caller generic in M that does not forward the evidence takes the generic path") {
    val (r, p) = probed(noForward[Id](bump)(small))
    assertEquals(r, expected)
    assertGeneric(p)
  }

  test("a caller generic in M that forwards the evidence takes the pure path at Id") {
    val (r, p) = probed(forward[Id](bump)(small))
    assertEquals(r, expected)
    assertPure(p)
    val (o, po) = probed(forward[Option](b => Some(bump(b)))(small))
    assertEquals(o, Some(expected))
    assertGeneric(po)
  }

  test("both paths agree on a 100k-deep spine (stack safety)") {
    given Plated[Bin] = base
    val deep = spine(100000)
    val want = fingerprint(Plated.transform(bump)(deep))
    assertEquals(fingerprint(Plated.transformM[Id, Bin](bump)(deep)), want)
    assertEquals(
      fingerprint(Plated.transformM[Id, Bin](bump)(deep)(using Monad[Id], summon, null)),
      want,
    )
    assertEquals(
      Plated.transformM[Option, Bin](b => Some(bump(b)))(deep).map(fingerprint),
      Some(want),
    )
  }

object PlatedIdPassThroughSuite:

  val base: Plated[Bin] = plate[Bin]

  /** Counts which hook each path reaches: pure `transform` recurses through `mapChildren`, the
    * effectful engine reads `childrenArray` (whose default goes through `childrenView`).
    */
  final class Probe extends Plated[Bin]:
    var pure = 0
    var generic = 0
    val plate = base.plate

    override def childrenView(s: Bin) =
      generic += 1
      base.childrenView(s)

    override def mapChildren(parent: Bin, g: Bin => Bin): Bin =
      pure += 1
      base.mapChildren(parent, g)

    override def toString = s"Probe(pure = $pure, generic = $generic)"

  def noForward[M[_]: Monad](f: Bin => M[Bin])(s: Bin)(using Plated[Bin]): M[Bin] =
    Plated.transformM(f)(s)

  def forward[M[_]](f: Bin => M[Bin])(s: Bin)(using
      M: Monad[M],
      P: Plated[Bin],
      ev: (M[Bin] =:= Bin) | Null = null,
  ): M[Bin] =
    Plated.transformM(f)(s)(using M, P, ev)

  /** A left-leaning spine of `n` nodes. */
  def spine(n: Int): Bin =
    @tailrec def go(i: Int, acc: Bin): Bin =
      if i >= n then acc else go(i + 1, Bin.Node(acc, Bin.Leaf(i)))
    go(0, Bin.Leaf(-1))

  /** Stack-safe comparison key: every leaf value plus the node count, in pre-order (`Bin`'s own
    * `equals` recurses and would overflow at this depth).
    */
  def fingerprint(b: Bin): (Int, List[Int]) =
    val all = Plated.universe(b)(using base)
    (all.size, all.collect { case Bin.Leaf(v) => v })
