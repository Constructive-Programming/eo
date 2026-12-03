package dev.constructive.eo
package schemes
package samples

import cats.syntax.all.*
import cats.{Applicative, Eval, Functor, Traverse}
import org.scalacheck.{Arbitrary, Gen}

import optics.{Fold, Unfold}

/** A binary tree and its pattern functor — the typed-scheme fixtures. */
enum Bin:
  case Leaf(n: Int)
  case Node(l: Bin, r: Bin)

enum BinF[+A]:
  case LeafF(n: Int) extends BinF[Nothing]
  case NodeF(l: A, r: A)

object BinF:

  given Traverse[BinF] with

    def traverse[G[_], A, B](fa: BinF[A])(f: A => G[B])(using G: Applicative[G]): G[BinF[B]] =
      fa match
        case l @ LeafF(_) => G.pure(l)
        case NodeF(l, r)  => G.map2(f(l), f(r))(NodeF(_, _))

    override def map[A, B](fa: BinF[A])(f: A => B): BinF[B] =
      fa match
        case l @ LeafF(_) => l
        case NodeF(l, r)  => NodeF(f(l), f(r))

    def foldLeft[A, B](fa: BinF[A], b: B)(f: (B, A) => B): B =
      fa match
        case LeafF(_)    => b
        case NodeF(l, r) => f(f(b, l), r)

    def foldRight[A, B](fa: BinF[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      fa match
        case LeafF(_)    => lb
        case NodeF(l, r) => f(l, f(r, lb))

  /** Overrides `projectMap` / `embedMap` with the fused one-layer forms; [[RoseF]] keeps the
    * defaults.
    */
  given Basis[BinF, Bin] with

    val project = Fold.coalgebra[Bin, BinF, Bin] {
      case Bin.Leaf(n)    => LeafF(n)
      case Bin.Node(l, r) => NodeF(l, r)
    }

    val embed = Unfold.algebra[Bin, Bin, BinF] {
      case LeafF(n)    => Bin.Leaf(n)
      case NodeF(l, r) => Bin.Node(l, r)
    }

    override def projectMap[A](s: Bin, f: Bin => A)(using Functor[BinF]): BinF[A] =
      s match
        case Bin.Leaf(n)    => LeafF(n)
        case Bin.Node(l, r) => NodeF(f(l), f(r))

    override def embedMap[A](fa: BinF[A], f: A => Bin)(using Functor[BinF]): Bin =
      fa match
        case LeafF(n)    => Bin.Leaf(n)
        case NodeF(l, r) => Bin.Node(f(l), f(r))

/** A rose tree (any number of children) and its pattern functor. */
final case class Rose(label: Int, children: List[Rose])

final case class RoseF[+A](label: Int, children: List[A])

object RoseF:

  given Traverse[RoseF] with

    def traverse[G[_]: Applicative, A, B](fa: RoseF[A])(f: A => G[B]): G[RoseF[B]] =
      fa.children.traverse(f).map(RoseF(fa.label, _))

    def foldLeft[A, B](fa: RoseF[A], b: B)(f: (B, A) => B): B = fa.children.foldLeft(b)(f)

    def foldRight[A, B](fa: RoseF[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      fa.children.foldr(lb)(f)

  given Basis[RoseF, Rose] =
    Basis(project = r => RoseF(r.label, r.children), embed = f => Rose(f.label, f.children))

/** Algebras, coalgebras and generators over [[Bin]] and [[Rose]]. */
object TypedFixtures:
  import BinF.*

  /** Leaf sum. */
  val binSum = Unfold.algebra[Int, Int, BinF] {
    case LeafF(n)    => n
    case NodeF(l, r) => l + r
  }

  /** Seed `n` grows a right spine `n` nodes deep, every left child a `Leaf(0)`. */
  val binSpine = Fold.coalgebra[Int, BinF, Int](n => if n <= 0 then LeafF(1) else NodeF(0, n - 1))

  /** Label sum. */
  val roseSum = Unfold.algebra[Int, Int, RoseF](f => f.label + f.children.sum)

  /** Seed `n` grows a node labelled `n` with up to three smaller children. */
  val roseGrow =
    Fold.coalgebra[Int, RoseF, Int](n => RoseF(n, List.range(0, n.min(3)).map(n - 1 - _)))

  /** A right spine `d` nodes deep, built iteratively. */
  def spine(d: Int): Bin = (1 to d).foldLeft(Bin.Leaf(0): Bin)((t, i) => Bin.Node(Bin.Leaf(i), t))

  /** Seeds mostly shallow, some straddling the engine's 512-deep on-stack limit. */
  val seeds: Gen[Int] = Gen.frequency(3 -> Gen.choose(0, 48), 1 -> Gen.choose(480, 600))

  private def genBin(size: Int): Gen[Bin] =
    if size <= 1 then Gen.choose(-100, 100).map(Bin.Leaf(_))
    else
      Gen.frequency(
        1 -> Gen.choose(-100, 100).map(Bin.Leaf(_)),
        3 -> Gen
          .choose(1, size - 1)
          .flatMap(k => Gen.zip(genBin(k), genBin(size - k)))
          .map(Bin.Node(_, _)),
      )

  private def genRose(size: Int): Gen[Rose] =
    for
      label <- Gen.choose(-100, 100)
      n <- Gen.choose(0, (size - 1).min(4))
      children <- Gen.listOfN(n, genRose((size - 1) / (n.max(1))))
    yield Rose(label, children)

  given arbBin: Arbitrary[Bin] = Arbitrary(Gen.sized(s => genBin(s.max(1))))
  given arbRose: Arbitrary[Rose] = Arbitrary(Gen.sized(s => genRose(s.max(1))))

  given Arbitrary[BinF[Bin]] =
    Arbitrary(
      Gen.oneOf(Gen.choose(-100, 100).map(LeafF(_)), Gen.zip(genBin(8), genBin(8)).map(NodeF(_, _)))
    )

  given Arbitrary[RoseF[Rose]] =
    Arbitrary(Gen.zip(Gen.choose(-100, 100), Gen.listOfN(3, genRose(6))).map(RoseF(_, _)))
