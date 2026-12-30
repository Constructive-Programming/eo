package dev.constructive.eo
package schemes

import cats.Traverse
import org.scalacheck.Arbitrary.arbitrary
import org.scalacheck.Gen
import org.scalacheck.Prop.forAll

import optics.{Fold, ForgetFold, Getter, Unfold}
import samples.{Bin, BinF, Duo, DuoF, Tm, TmF}
import samples.BinF.{LeafF, NodeF}
import samples.DuoF.{ForkF, TipF}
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

  inline def tmLong = Unfold.algebra[Long, Long, TmF] {
    case NumF(n)         => n * 3000000000L
    case NegF(t)         => -t
    case AddF(l, r)      => l - r
    case CallF(name, as) => name.length + as.sum
    case MaybeF(t)       => t.getOrElse(5L)
    case BlockF(ss)      => ss.flatten.sum + Int.MaxValue
    case AttemptF(r)     => r.fold(_.length.toLong, identity)
    case TaggedF((k, t)) => k * 4000000000L + t
    case ZeroF           => 1L
  }

  inline def tmDouble = Unfold.algebra[Double, Double, TmF] {
    case NumF(n)         => n * 0.25
    case NegF(t)         => 0.125 - t
    case AddF(l, r)      => l * 0.5 + r
    case CallF(_, as)    => as.sum / 3
    case MaybeF(t)       => t.fold(0.3)(_ + 0.7)
    case BlockF(ss)      => ss.flatten.sum - 0.2
    case AttemptF(r)     => r.fold(_.length * 1.5, _ * 1.01)
    case TaggedF((k, t)) => k * 0.001 + t
    case ZeroF           => 0.5
  }

  /** 2001 levels deep, past the on-stack limit: the fused heap engine folds it. */
  private lazy val deepTm = ana[TmF, Int, Tm](tmGrow).reverseGet(2000)

  test("the grown term is as deep as its seed: past the on-stack limit, through containers") {
    assertEquals(cata(tmDepth).get(deepTm), 2001)
    assert(cata(tmLong).get(deepTm).abs > Int.MaxValue)
  }

  /** The fused `cata` and `hylo` (`cata1`, `hylo1`) against the runtime ones. */
  private def agree[R](cata1: Getter[Tm, R], cata0: Getter[Tm, R])(
      hylo1: Getter[Int, R],
      hylo0: Getter[Int, R],
  ) =
    forAll(Gen.oneOf(arbitrary[Tm], Gen.const(deepTm)))((t: Tm) => cata1.get(t) == cata0.get(t)) &&
      forAll(Gen.oneOf(Gen.choose(0, 60), Gen.const(2000)))(n => hylo1.get(n) == hylo0.get(n))

  property("cata and hylo: fused with the algebra in place, as the runtime ones give") {
    agree(cata(tmAlg), cata(tmAlg)(using Traverse[TmF], tmPlain))(
      hylo(tmGrow, tmAlg),
      hyloRun(tmGrow, tmAlg),
    )
  }

  property("Long and Double results, unboxed on the fused heap engine, as the runtime gives") {
    agree(cata(tmLong), cata(tmLong)(using Traverse[TmF], tmPlain))(
      hylo(tmGrow, tmLong),
      hyloRun(tmGrow, tmLong),
    ) && agree(cata(tmDouble), cata(tmDouble)(using Traverse[TmF], tmPlain))(
      hylo(tmGrow, tmDouble),
      hyloRun(tmGrow, tmDouble),
    )
  }

  property("ana: fused with the coalgebra in place, as the runtime ana gives") {
    val ana1 = ana[TmF, Int, Tm](tmGrow)
    val ana0 = ana[TmF, Int, Tm](tmGrow)(using Traverse[TmF], tmPlain)
    forAll(Gen.oneOf(Gen.choose(0, 60), Gen.const(2000)))(n =>
      ana1.reverseGet(n) == ana0.reverseGet(n)
    )
  }

  test("each child's result is read where it was pushed, whatever order the Traverse visits in") {
    val duoPlain: Basis[DuoF, Duo] = Basis(DuoF.basis.project.read, DuoF.basis.embed.embed)
    val grow = Fold.coalgebra[Int, DuoF, Int](n => if n <= 0 then TipF(n) else ForkF(n - 1, -n))
    val diff = Unfold.algebra[Int, Int, DuoF] {
      case TipF(n)     => n
      case ForkF(l, r) => l - r
    }
    val apoGrow = Fold.coalgebra[Int, DuoF, Either[Duo, Int]](n =>
      if n <= 0 then TipF(n) else ForkF(Right(n - 1), Left(Duo.Tip(n)))
    )
    val futuGrow = Fold.coalgebra[Int, DuoF, Coattr[DuoF, Int]](n =>
      if n <= 0 then TipF(n) else ForkF(Coattr.Pure(n - 1), Coattr.Roll(TipF(n)))
    )
    def builds(b: Basis[DuoF, Duo]) =
      given Basis[DuoF, Duo] = b
      List(ana[DuoF, Int, Duo](grow), apo[DuoF, Int, Duo](apoGrow), futu[DuoF, Int, Duo](futuGrow))
    val (derived, plain) = (builds(DuoF.basis), builds(duoPlain))
    // 600 levels: the node at the on-stack limit, and those below it, go to the heap engine
    for n <- List(3, 600) do
      assertEquals(hylo(grow, diff).get(n), hyloRun(grow, diff).get(n))
      derived.zip(plain).foreach((d, p) => assertEquals(d.reverseGet(n), p.reverseGet(n)))
  }

  /** `para`, `zygo` and `histo` over `inputs`, `apo` and `futu` from `seeds`: the derived basis'
    * loops (`derived`) as the engine gives over a basis that was not derived (`plain`).
    */
  private def loopsAgree[F[_]: Traverse, S](derived: Basis[F, S], plain: Basis[F, S])(
      paraAlg: Unfold[Int, (S, Int), F],
      aux: Unfold[Int, Int, F],
      zygoAlg: Unfold[Int, (Int, Int), F],
      histoAlg: Unfold[Int, Attr[F, Int], F],
      apoGrow: ForgetFold[Int, F, Either[S, Int]],
      futuGrow: ForgetFold[Int, F, Coattr[F, Int]],
  )(inputs: Gen[S], seeds: Gen[Int]) =
    def schemes(b: Basis[F, S]) =
      given Basis[F, S] = b
      (
        List(para(paraAlg), zygo(aux, zygoAlg), histo(histoAlg)),
        List(apo[F, Int, S](apoGrow), futu[F, Int, S](futuGrow)),
      )
    val ((folds1, builds1), (folds0, builds0)) = (schemes(derived), schemes(plain))
    forAll(inputs)(s => folds1.zip(folds0).forall((f1, f0) => f1.get(s) == f0.get(s))) &&
    forAll(seeds)(n =>
      builds1.zip(builds0).forall((b1, b0) => b1.reverseGet(n) == b0.reverseGet(n))
    )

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
    val apoGrow = Fold.coalgebra[Int, BinF, Either[Bin, Int]](n =>
      if n <= 0 then LeafF(n) else NodeF(Left(Bin.Leaf(n)), Right(n - 1))
    )
    val futuGrow = Fold.coalgebra[Int, BinF, Coattr[BinF, Int]](n =>
      if n <= 0 then LeafF(0)
      else NodeF(Coattr.Roll(LeafF(n)), Coattr.Pure(n - 1))
    )
    // the seeds and the deeper input reach past the on-stack limit, into the heap engine
    loopsAgree(binDerived, binPlain)(leftLeaves, depth, deeper, histoSum, apoGrow, futuGrow)(
      Gen.oneOf(arbitrary[Bin], Gen.const(spine(2000))),
      seeds,
    )
  }

  property("the derived basis' loops through container fields, as the engine gives") {
    val T = Traverse[TmF]
    val zeros = Unfold.algebra[Int, (Tm, Int), TmF](l =>
      T.foldLeft(l, 1) {
        case (acc, (Tm.Zero, r)) => acc + r + 1
        case (acc, (_, r))       => acc + r
      }
    )
    val weighed = Unfold.algebra[Int, (Int, Int), TmF](l =>
      T.foldLeft(l, 1)((acc, dr) => 31 * acc + dr._1 * dr._2)
    )
    val histories = Unfold.algebra[Int, Attr[TmF, Int], TmF](l =>
      T.foldLeft(l, 1)((acc, a) => 31 * acc + a.head + T.size(a.tail).toInt)
    )
    val apoGrow = Fold.coalgebra[Int, TmF, Either[Tm, Int]](n =>
      if n <= 0 then ZeroF
      else
        n % 3 match
          case 0 => CallF("c", List(Right(n - 1), Left(Tm.Num(n))))
          case 1 => BlockF(List(Some(Left(Tm.Zero)), Some(Right(n - 1))))
          case _ => AttemptF(Right(Right(n - 1)))
    )
    val futuGrow = Fold.coalgebra[Int, TmF, Coattr[TmF, Int]](n =>
      if n <= 0 then ZeroF
      else if n % 2 == 0 then MaybeF(Some(Coattr.Pure(n - 1)))
      else CallF("f", List(Coattr.Roll(NegF(Coattr.Pure(n - 1))), Coattr.Roll(ZeroF)))
    )
    loopsAgree(TmF.basis, tmPlain)(zeros, tmDepth, weighed, histories, apoGrow, futuGrow)(
      Gen.oneOf(arbitrary[Tm], Gen.const(deepTm)),
      seeds,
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
    assert(!HeapStack.raw.get().busy) // the failed run handed its stack back to the thread
    assertEquals(inner.get(input), plain)
    assertEquals(outer.get(input), plain + deepSum) // the one 0 leaf replaced
  }

  test("a thread keeps a deep run's primitive arrays until 8 runs in a row use under a quarter") {
    val sum = cata[BinF, Bin, Int](binSum)
    val st = HeapStack.raw.get()
    val _ = sum.get(spine(40000))
    assert(st.marks.length > (1 << 14))
    // each spine also hands a leaf to the heap engine at depth 512: a run that does not count
    (1 to 7).foreach(_ => sum.get(spine(1000)))
    assert(st.marks.length > (1 << 14))
    val _ = sum.get(spine(1000))
    assertEquals(st.marks.length, 32)
    assertEquals(st.held.length, 16)
  }

  test("a run of a leaf keeps the arrays a deep run left for the next one, and leaves them empty") {
    val sum = cata[BinF, Bin, Int](binSum)
    val st = HeapStack.raw.get()
    val _ = sum.get(spine(4096))
    val (slots, held) = (st.slots, st.held)
    assert(held.length >= 4096 - 512)
    val _ = sum.get(spine(513)) // only leaf-sized subtrees reach the heap engine
    assert((st.slots eq slots) && (st.held eq held))
    assert(slots.forall(_ == null) && held.forall(_ == null))
  }

  private def generic[F[_]: Traverse, S](alg: Unfold[Int, Int, F])(using
      Basis[F, S]
  ): Getter[S, Int] =
    cata(alg)

  test("over an abstract functor the scheme is not fused, and runs") {
    assertEquals(generic[BinF, Bin](binSum).get(Bin.Node(Bin.Leaf(1), Bin.Leaf(2))), 3)
  }
