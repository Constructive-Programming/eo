package dev.constructive.eo
package schemes
package samples

import cats.syntax.all.*
import cats.{Applicative, Eval, Traverse}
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

  /** Both derived: the macro's `Traverse` and its basis, with fused `projectMap` / `embedMap`;
    * [[RoseF]] keeps hand-written instances and the basis defaults.
    */
  given Traverse[BinF] = Basis.traverse
  given Basis[BinF, Bin] = Basis.derived

/** A binary tree whose pattern functor's hand-written `Traverse` is lawful but visits the right
  * child first: the fused schemes and the derived basis must read each child's result where they
  * pushed it, whatever order the `Traverse` visits in.
  */
enum Duo:
  case Tip(n: Int)
  case Fork(l: Duo, r: Duo)

enum DuoF[+A]:
  case TipF(n: Int) extends DuoF[Nothing]
  case ForkF(l: A, r: A)

object DuoF:

  given Traverse[DuoF] with

    def traverse[G[_], A, B](fa: DuoF[A])(f: A => G[B])(using G: Applicative[G]): G[DuoF[B]] =
      fa match
        case TipF(n)     => G.pure(TipF(n))
        case ForkF(l, r) => G.map2(f(r), f(l))((rb, lb) => ForkF(lb, rb))

    def foldLeft[A, B](fa: DuoF[A], b: B)(f: (B, A) => B): B = fa match
      case TipF(_)     => b
      case ForkF(l, r) => f(f(b, r), l)

    def foldRight[A, B](fa: DuoF[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      fa match
        case TipF(_)     => lb
        case ForkF(l, r) => f(r, Eval.defer(f(l, lb)))

  given basis: Basis[DuoF, Duo] = Basis.derived

/** A term language that exercises every field shape the derivation handles: a constant (`Num`), one
  * child (`Neg`), two (`Add`), children in a `List` and an `Option` beside a constant (`Call`,
  * `Maybe`), nested containers (`Block`: `List[Option[_]]`), containers of more than one argument
  * (`Attempt`: `Either[String, _]`, `Tagged`: `(Int, _)`), and a singleton (`Zero`).
  */
enum Tm:
  case Num(n: Int)
  case Neg(t: Tm)
  case Add(l: Tm, r: Tm)
  case Call(name: String, args: List[Tm])
  case Maybe(t: Option[Tm])
  case Block(stmts: List[Option[Tm]])
  case Attempt(r: Either[String, Tm])
  case Tagged(t: (Int, Tm))
  case Zero

enum TmF[+A]:
  case NumF(n: Int) extends TmF[Nothing]
  case NegF(t: A)
  case AddF(l: A, r: A)
  case CallF(name: String, args: List[A])
  case MaybeF(t: Option[A])
  case BlockF(stmts: List[Option[A]])
  case AttemptF(r: Either[String, A])
  case TaggedF(t: (Int, A))
  case ZeroF

object TmF:
  given Traverse[TmF] = Basis.traverse
  given basis: Basis[TmF, Tm] = Basis.derived

/** A chain, like an event stream: every case has at most one child, so a fused scheme over it hands
  * its input past the on-stack limit to the linear heap walk. The child comes first in `Step`,
  * before a constant.
  */
enum Line:
  case End(n: Int)
  case Step(next: Line, tag: Int)
  case Stop

enum LineF[+A]:
  case EndF(n: Int) extends LineF[Nothing]
  case StepF(next: A, tag: Int)
  case StopF

object LineF:
  given Traverse[LineF] = Basis.traverse
  given basis: Basis[LineF, Line] = Basis.derived

/** An event stream generic in its payload, closer to a parser's events than [[Line]]: still linear
  * (at most one child per case), with constants before and after the child (`Open`), the payload
  * type `N` beside it (`Value`), a case whose only field is its child (`Close`) and a leaf with a
  * constant (`Done`). Its `Traverse` and basis are derived at `[x] =>> EventsF[N, x]`.
  */
enum Events[N]:
  case Open(tag: String, next: Events[N], depth: Int)
  case Value(n: N, next: Events[N])
  case Close(next: Events[N])
  case Done(total: Long)

enum EventsF[N, +A]:
  case OpenF(tag: String, next: A, depth: Int)
  case ValueF(n: N, next: A)
  case CloseF(next: A)
  case DoneF[N](total: Long) extends EventsF[N, Nothing]

object EventsF:
  given [N]: Traverse[[x] =>> EventsF[N, x]] = Basis.traverse
  given [N]: Basis[[x] =>> EventsF[N, x], Events[N]] = Basis.derived

/** A tree generic in its leaves, so its pattern functor has a type parameter of its own beside the
  * children's: `Basis.derived[[x] =>> PolyF[N, x], Poly[N]]`. `LitF` takes only `N`, so the
  * derivation has to carry the parent's arguments over to each case.
  */
enum Poly[N]:
  case Lit(n: N)
  case Add(l: Poly[N], r: Poly[N])
  case Seq(items: Vector[Poly[N]])

enum PolyF[N, +A]:
  case LitF[N](n: N) extends PolyF[N, Nothing]
  case AddF(l: A, r: A)
  case SeqF(items: Vector[A])

object PolyF:
  given [N]: Traverse[[x] =>> PolyF[N, x]] = Basis.traverse
  given [N]: Basis[[x] =>> PolyF[N, x], Poly[N]] = Basis.derived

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

  /** An order-sensitive hash of a [[Tm]]: each node folds its children's results left to right. */
  val tmHash = Unfold.algebra[Int, Int, TmF](l => Traverse[TmF].foldLeft(l, 1)(31 * _ + _))

  /** The depth of a [[Tm]]: a node with no child is 1. */
  val tmDepth = Unfold.algebra[Int, Int, TmF](l => 1 + Traverse[TmF].foldLeft(l, 0)(_ max _))

  def tagged(n: Int): TmF[Int] = TmF.TaggedF((n, n - 1))

  /** Seed `n` grows a [[Tm]] `n + 1` levels deep: each case passes `n - 1` down one field, most of
    * them through a container, and holds only leaves elsewhere. It returns its layers through an
    * `if`, a match, a block and a helper call, which fusion reads.
    */
  inline def tmGrow = Fold.coalgebra[Int, TmF, Int] { n =>
    if n <= 0 then TmF.ZeroF
    else
      n % 7 match
        case 0 => TmF.CallF("c", List(n - 1, 0))
        case 1 =>
          val k = n - 1
          TmF.AddF(0, k)
        case 2 => TmF.MaybeF(Some(n - 1))
        case 3 => tagged(n)
        case 4 => TmF.BlockF(List(Some(n - 1), None))
        case 5 => TmF.AttemptF(Right(n - 1))
        case _ => TmF.NegF(n - 1)
  }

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

  private def genTm(size: Int): Gen[Tm] =
    val leaf = Gen.oneOf(Gen.choose(-100, 100).map(Tm.Num(_)), Gen.const(Tm.Zero))
    if size <= 1 then leaf
    else
      val sub = genTm(size / 2)
      Gen.frequency(
        1 -> leaf,
        1 -> sub.map(Tm.Neg(_)),
        2 -> Gen.zip(sub, sub).map(Tm.Add(_, _)),
        1 -> Gen
          .zip(Gen.alphaStr, Gen.choose(0, 3).flatMap(Gen.listOfN(_, sub)))
          .map(Tm.Call(_, _)),
        1 -> Gen.option(sub).map(Tm.Maybe(_)),
        1 -> Gen.choose(0, 3).flatMap(Gen.listOfN(_, Gen.option(sub))).map(Tm.Block(_)),
        1 -> Gen.either(Gen.alphaStr, sub).map(Tm.Attempt(_)),
        1 -> Gen.zip(Gen.choose(0, 9), sub).map(Tm.Tagged(_)),
      )

  /** One layer of [[Tm]] over any children, for the derived `Traverse[TmF]`'s laws. */
  def genTmF[A](a: Gen[A]): Gen[TmF[A]] = Gen.oneOf(
    Gen.choose(-100, 100).map(TmF.NumF(_)),
    a.map(TmF.NegF(_)),
    Gen.zip(a, a).map(TmF.AddF(_, _)),
    Gen.zip(Gen.alphaStr, Gen.choose(0, 3).flatMap(Gen.listOfN(_, a))).map(TmF.CallF(_, _)),
    Gen.option(a).map(TmF.MaybeF(_)),
    Gen.choose(0, 3).flatMap(Gen.listOfN(_, Gen.option(a))).map(TmF.BlockF(_)),
    Gen.either(Gen.alphaStr, a).map(TmF.AttemptF(_)),
    Gen.zip(Gen.choose(0, 9), a).map(TmF.TaggedF(_)),
    Gen.const(TmF.ZeroF),
  )

  given arbTm: Arbitrary[Tm] = Arbitrary(Gen.sized(s => genTm(s.max(1))))
  given arbTmF[A](using a: Arbitrary[A]): Arbitrary[TmF[A]] = Arbitrary(genTmF(a.arbitrary))

  private def genPoly(size: Int): Gen[Poly[Int]] =
    val lit = Gen.choose(-100, 100).map(Poly.Lit(_))
    if size <= 1 then lit
    else
      val sub = genPoly(size / 2)
      Gen.frequency(
        1 -> lit,
        2 -> Gen.zip(sub, sub).map(Poly.Add(_, _)),
        1 -> Gen.choose(0, 3).flatMap(Gen.containerOfN[Vector, Poly[Int]](_, sub)).map(Poly.Seq(_)),
      )

  given arbPoly: Arbitrary[Poly[Int]] = Arbitrary(Gen.sized(s => genPoly(s.max(1))))

  given arbPolyF[A](using a: Arbitrary[A]): Arbitrary[PolyF[Int, A]] = Arbitrary(
    Gen.oneOf(
      Gen.choose(-100, 100).map(PolyF.LitF(_)),
      Gen.zip(a.arbitrary, a.arbitrary).map(PolyF.AddF(_, _)),
      Gen.choose(0, 3).flatMap(Gen.containerOfN[Vector, A](_, a.arbitrary)).map(PolyF.SeqF(_)),
    )
  )

  given [A](using a: Arbitrary[A]): Arbitrary[DuoF[A]] = Arbitrary(
    Gen.oneOf(
      Gen.choose(-100, 100).map(DuoF.TipF(_)),
      Gen.zip(a.arbitrary, a.arbitrary).map(DuoF.ForkF(_, _)),
    )
  )

  given arbBin: Arbitrary[Bin] = Arbitrary(Gen.sized(s => genBin(s.max(1))))
  given arbRose: Arbitrary[Rose] = Arbitrary(Gen.sized(s => genRose(s.max(1))))

  given Arbitrary[BinF[Bin]] =
    Arbitrary(
      Gen.oneOf(Gen.choose(-100, 100).map(LeafF(_)), Gen.zip(genBin(8), genBin(8)).map(NodeF(_, _)))
    )

  given Arbitrary[RoseF[Rose]] =
    Arbitrary(Gen.zip(Gen.choose(-100, 100), Gen.listOfN(3, genRose(6))).map(RoseF(_, _)))
