package dev.constructive.eo
package schemes

import cats.Traverse
import org.scalacheck.Arbitrary.arbitrary
import org.scalacheck.Gen
import org.scalacheck.Prop.forAll

import optics.{Fold, Getter, Unfold}
import samples.{Bin, BinF, Tm, TmF}
import samples.BinF.{LeafF, NodeF}
import samples.TmF.*
import samples.TypedFixtures.{*, given}
import Schemes.*

/** The fused schemes against the runtime ones. Every comparison runs the same algebra twice: once
  * over the derived basis (fused at the call site, or the derived basis' loops) and once over an
  * equal basis that was not derived, which the runtime engine runs. The algebras use every shape
  * fusion reads or leaves alone: guards, a wildcard reached by several cases, a binding of the
  * whole layer, a nested pattern, local definitions and lambdas in a case's body; the coalgebras
  * return layers through `if`s, matches and blocks, and through a helper call.
  */
class FusedSchemesSuite extends munit.ScalaCheckSuite:

  private val tmPlain: Basis[TmF, Tm] = Basis(TmF.basis.project.read, TmF.basis.embed.embed)
  private val binDerived = summon[Basis[BinF, Bin]]
  private val binPlain: Basis[BinF, Bin] = Basis(binDerived.project.read, binDerived.embed.embed)
  private val Deep = 100000

  inline def tmAlg = Unfold.algebra[Int, Int, TmF] {
    case NumF(n) if n > 0 => n
    case NumF(n)          => -n
    case NegF(t)          =>
      val x = -t
      List(x).map(_ * 2).head
    case l @ AddF(_, r)     => r + Traverse[TmF].foldLeft(l, 0)(_ + _)
    case CallF(name, as)    => name.length + as.sum
    case MaybeF(t)          => t.getOrElse(7)
    case AttemptF(Left(e))  => e.length
    case AttemptF(Right(r)) => r
    case TaggedF((k, t))    => k * t
    case _                  => 1
  }

  private def tagged(n: Int): TmF[Int] = TaggedF((n, n - 1))

  inline def tmGrow = Fold.coalgebra[Int, TmF, Int] { n =>
    if n <= 0 then ZeroF
    else
      n % 6 match
        case 0 => CallF("c", List(n / 2, n / 3))
        case 1 =>
          val k = n - 1
          AddF(k, k / 2)
        case 2 => MaybeF(Some(n - 1))
        case 3 => tagged(n)
        case 4 => BlockF(List(Some(n - 1), None))
        case _ => NegF(n - 1)
  }

  property("cata: fused with the algebra in place, as the runtime cata gives") {
    val fused = cata(tmAlg)
    val runtime = cata(tmAlg)(using Traverse[TmF], tmPlain)
    // a grown term reaches past the on-stack limit: the fused heap engine folds it in place
    val deep = ana[TmF, Int, Tm](tmGrow).reverseGet(2000)
    forAll(Gen.oneOf(arbitrary[Tm], Gen.const(deep)))((t: Tm) => fused.get(t) == runtime.get(t))
  }

  property("ana and hylo: fused with the coalgebra in place, as the runtime ones give") {
    val ana1 = ana[TmF, Int, Tm](tmGrow)
    val ana0 = ana[TmF, Int, Tm](tmGrow)(using Traverse[TmF], tmPlain)
    val hylo1 = hylo(tmGrow, tmAlg)
    val hylo0 = hyloRun(tmGrow, tmAlg)
    forAll(Gen.oneOf(Gen.choose(0, 60), Gen.const(2000))) { n =>
      ana1.reverseGet(n) == ana0.reverseGet(n) && hylo1.get(n) == hylo0.get(n)
    }
  }

  property("on a derived basis every other fold and build runs the basis' loops, as the engine") {
    val leftLeaves = Unfold.algebra[Int, (Bin, Int), BinF] {
      case NodeF((Bin.Leaf(_), a), (_, b)) => 1 + a + b
      case NodeF((_, a), (_, b))           => a + b
      case LeafF(_)                        => 0
    }
    val depth = Unfold.algebra[Int, Int, BinF] {
      case LeafF(_)    => 0
      case NodeF(l, r) => 1 + l.max(r)
    }
    val deeper = Unfold.algebra[Int, (Int, Int), BinF] {
      case LeafF(n)                => n
      case NodeF((dl, l), (dr, r)) => if dl >= dr then l else r
    }
    val histoSum = Unfold.algebra[Int, Attr[BinF, Int], BinF] {
      case LeafF(n)    => n
      case NodeF(l, r) => l.head + r.head
    }
    def folds(b: Basis[BinF, Bin]) =
      given Basis[BinF, Bin] = b
      (para(leftLeaves), zygo(depth, deeper), histo(histoSum))
    val (p1, z1, h1) = folds(binDerived)
    val (p0, z0, h0) = folds(binPlain)
    val apoGrow = Fold.coalgebra[Int, BinF, Either[Bin, Int]](n =>
      if n <= 0 then LeafF(n) else NodeF(Left(Bin.Leaf(n)), Right(n - 1))
    )
    val futuGrow = Fold.coalgebra[Int, BinF, Coattr[BinF, Int]](n =>
      if n <= 0 then LeafF(0)
      else NodeF(Coattr.Roll(LeafF(n)), Coattr.Pure(n - 1))
    )
    def builds(b: Basis[BinF, Bin]) =
      given Basis[BinF, Bin] = b
      (apo[BinF, Int, Bin](apoGrow), futu[BinF, Int, Bin](futuGrow))
    val (a1, f1) = builds(binDerived)
    val (a0, f0) = builds(binPlain)
    // the seeds and the deeper input reach past the on-stack limit, into the heap engine
    forAll(Gen.oneOf(arbitrary[Bin], Gen.const(spine(2000)))) { (b: Bin) =>
      p1.get(b) == p0.get(b) && z1.get(b) == z0.get(b) && h1.get(b) == h0.get(b)
    } && forAll(seeds)(n =>
      a1.reverseGet(n) == a0.reverseGet(n) && f1.reverseGet(n) == f0.reverseGet(n)
    )
  }

  test(s"fused cata, ana and hylo are stack-safe at depth $Deep") {
    val grow = Fold.coalgebra[Int, BinF, Int](n => if n <= 0 then LeafF(-n) else NodeF(-n, n - 1))
    val sum = Unfold.algebra[Int, Int, BinF] {
      case LeafF(n)    => n
      case NodeF(l, r) => l + r
    }
    val built = ana[BinF, Int, Bin](
      Fold.coalgebra(n => if n <= 0 then LeafF(-n) else NodeF(-n, n - 1))
    ).reverseGet(Deep)
    val total = (0 to Deep).sum
    assertEquals(
      cata[BinF, Bin, Int](Unfold.algebra {
        case LeafF(n)    => n
        case NodeF(l, r) => l + r
      }).get(built),
      total,
    )
    assertEquals(
      hylo[BinF, Int, Int](
        Fold.coalgebra(n => if n <= 0 then LeafF(-n) else NodeF(-n, n - 1)),
        Unfold.algebra {
          case LeafF(n)    => n
          case NodeF(l, r) => l + r
        },
      ).get(Deep),
      total,
    )
    assertEquals(hylo(grow, sum).get(Deep), total)
  }

  test("an algebra with no case for a layer fails as the runtime cata does: MatchError") {
    val partial =
      cata[BinF, Bin, Int](Unfold.algebra(l => (l: @unchecked) match { case LeafF(n) => n }))
    intercept[MatchError](partial.get(Bin.Node(Bin.Leaf(1), Bin.Leaf(2))))
  }

  test("a deep scheme inside another's algebra, or one that throws, leaves the next run right") {
    val inner = cata[BinF, Bin, Int](binSum)
    val deepSum = inner.get(spine(2000))
    // every leaf runs `inner` on the heap engine while the outer run holds the thread's stack
    val outer = cata[BinF, Bin, Int](Unfold.algebra {
      case LeafF(n)    => if n == 0 then inner.get(spine(2000)) else n
      case NodeF(l, r) => l + r
    })
    val failing = cata[BinF, Bin, Int](Unfold.algebra {
      case LeafF(n)    => if n == 0 then throw new IllegalStateException("leaf") else n
      case NodeF(l, r) => l + r
    })
    val input = spine(2000)
    val plain = inner.get(input)
    intercept[IllegalStateException](failing.get(input))
    assertEquals(inner.get(input), plain)
    assertEquals(outer.get(input), plain + deepSum) // the one 0 leaf replaced
  }

  private def generic[F[_]: Traverse, S](alg: Unfold[Int, Int, F])(using
      Basis[F, S]
  ): Getter[S, Int] =
    cata(alg)

  test("over an abstract functor the scheme is not fused, and runs") {
    assertEquals(generic[BinF, Bin](binSum).get(Bin.Node(Bin.Leaf(1), Bin.Leaf(2))), 3)
  }
