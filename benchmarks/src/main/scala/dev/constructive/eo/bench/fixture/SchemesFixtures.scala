package dev.constructive.eo
package bench
package fixture

import cats.{Applicative, Eval, Foldable, Functor, Monad, Traverse}
import higherkindness.droste.data.Fix
import higherkindness.droste.{Algebra, Coalgebra}

import data.PSVec
import optics.{Fold, ForgetFold, Getter, Review, Unfold}
import schemes.{Attr, Basis, Coattr, Schemes, Trampolined}

/** Pattern functor for the native [[Bin]] tree (`Leaf(Int)` / `Node(Bin, Bin)`).
  *
  * droste requires this pattern-functor + `Fix` encoding to express recursion schemes; eo works on
  * the native `Bin` directly through its `Plated` instance, and the hand-wired baseline recurses on
  * `Bin` straight. The three encodings are what `SchemesBench` contrasts on the *same* fold
  * (leaf-sum) and the *same* build (a perfect binary tree of `2^depth` leaves). eo's typed schemes
  * (`Schemes`) use it too, through a `Basis[BinF, Bin]`.
  */
enum BinF[+A]:
  case LeafF(value: Int)
  case NodeF(left: A, right: A)

object BinF:

  /** One instance for droste (which needs its `Functor` half) and eo's typed schemes (which need
    * `Traverse`). `map` rebuilds every layer, leaves included, for both.
    */
  given binTraverse: Traverse[BinF] with

    override def map[A, B](fa: BinF[A])(f: A => B): BinF[B] =
      fa match
        case BinF.LeafF(v)    => BinF.LeafF(v)
        case BinF.NodeF(l, r) => BinF.NodeF(f(l), f(r))

    def traverse[G[_], A, B](fa: BinF[A])(f: A => G[B])(using G: Applicative[G]): G[BinF[B]] =
      fa match
        case BinF.LeafF(v)    => G.pure(BinF.LeafF(v))
        case BinF.NodeF(l, r) => G.map2(f(l), f(r))(BinF.NodeF(_, _))

    // The effectful schemes' heap engine folds each layer to list its children: no `List` there.
    def foldLeft[A, B](fa: BinF[A], b: B)(f: (B, A) => B): B = foldKids(fa, b, f)

    def foldRight[A, B](fa: BinF[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      Foldable[List].foldRight(foldKids[A, List[A]](fa, Nil, (t, a) => a :: t).reverse, lb)(f)

    private def foldKids[A, B](fa: BinF[A], b: B, f: (B, A) => B): B =
      fa match
        case BinF.NodeF(l, r) => f(f(b, l), r)
        case BinF.LeafF(_)    => b

  /** Overrides `projectMap` / `embedMap` with the fused forms, so a fold builds one `BinF` per node
    * and a build one `Bin`.
    */
  given Basis[BinF, Bin] with

    val project = Fold.coalgebra[Bin, BinF, Bin](projectMap(_, identity))
    val embed = Unfold.algebra[Bin, Bin, BinF](embedMap(_, identity))

    override def projectMap[A](s: Bin, f: Bin => A)(using Functor[BinF]): BinF[A] =
      s match
        case Bin.Leaf(v)    => BinF.LeafF(v)
        case Bin.Node(l, r) => BinF.NodeF(f(l), f(r))

    override def embedMap[A](fa: BinF[A], f: A => Bin)(using Functor[BinF]): Bin =
      fa match
        case BinF.LeafF(v)    => Bin.Leaf(v)
        case BinF.NodeF(l, r) => Bin.Node(f(l), f(r))

/** [[BinF]] again, its `Traverse` and `Basis` derived by `Basis.traverse` / `Basis.derived`: the
  * `eoDerived*` rows against `eoTyped*` price the derivation against the hand-written fused basis.
  */
enum BinD[+A]:
  case Leaf(value: Int) extends BinD[Nothing]
  case Node(left: A, right: A)

object BinD:
  given Traverse[BinD] = Basis.traverse
  given Basis[BinD, Bin] = Basis.derived

/** `cata` / `ana` / `hylo` called where `F` is a type parameter, as in a library generic over the
  * pattern functor: the macro cannot read `F`'s cases there, so each call runs the runtime scheme.
  * Over a derived basis that is the basis' own fold / build loops; over any other, the engine.
  */
object Generic:

  def cata[F[_]: Traverse, S, A](alg: Unfold[A, A, F])(using Basis[F, S]): Getter[S, A] =
    Schemes.cata(alg)

  def ana[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, A])(using Basis[F, S]): Review[S, A] =
    Schemes.ana(coalg)

  def hylo[F[_]: Traverse, A, B](coalg: ForgetFold[A, F, A], alg: Unfold[B, B, F]): Getter[A, B] =
    Schemes.hylo(coalg, alg)

object SchemesFixtures:

  // ----- droste algebra / coalgebra (over BinF, on Fix[BinF]) ----------------

  val drosteSum: Algebra[BinF, Int] = Algebra {
    case BinF.LeafF(v)    => v
    case BinF.NodeF(l, r) => l + r
  }

  /** Build a perfect binary tree: depth `d` ⇒ `2^d` `Leaf(1)`s. */
  val drosteBuild: Coalgebra[BinF, Int] = Coalgebra { d =>
    if d <= 0 then BinF.LeafF(1) else BinF.NodeF(d - 1, d - 1)
  }

  // ----- eo algebra / coalgebra (over native Bin via Plated) -----------------

  val eoSum: (Bin, PSVec[Int]) => Int = (node, kids) =>
    node match
      case Bin.Leaf(v)    => v
      case Bin.Node(_, _) => kids(0) + kids(1)

  /** Seed expansion shared by eo's hylo/ana: depth `d` ⇒ two child seeds `(d-1, d-1)`; leaf at
    * `d <= 0`. `PSVec.of` builds the 2-vector directly (no `List` intermediate).
    */
  val eoExpand: Int => PSVec[Int] = d => if d <= 0 then PSVec.empty[Int] else PSVec.of(d - 1, d - 1)

  /** Fused hylo algebra — folds to `Int` directly, never building a `Bin`. */
  val eoHyloAlg: (Int, PSVec[Int]) => Int = (d, rs) => if d <= 0 then 1 else rs(0) + rs(1)

  /** ana coalgebra (bundled) — each seed's child seeds + how to assemble a native `Bin`; seed `d`
    * grows `Node(d - 1, right(d))`.
    */
  def untypedGrow(right: Int => Int): Schemes.untyped.Coalg[Int, Bin] = d =>
    if d <= 0 then (PSVec.empty[Int], (_: PSVec[Bin]) => Bin.Leaf(1))
    else (PSVec.of(d - 1, right(d)), (ks: PSVec[Bin]) => Bin.Node(ks(0), ks(1)))

  val eoAnaCoalg: Schemes.untyped.Coalg[Int, Bin] = untypedGrow(_ - 1)

  // ----- eo typed (over BinF via Basis[BinF, Bin]) ---------------------------

  /** The leaf sum written in place: a scheme given it is fused with no layer built. */
  inline def derivedSumInPlace: Unfold[Int, Int, BinD] = Unfold.algebra {
    case BinD.Leaf(v)    => v
    case BinD.Node(l, r) => l + r
  }

  /** The same sum as a value: a scheme given it calls it on each built layer. */
  val derivedSum: Unfold[Int, Int, BinD] = derivedSumInPlace

  val derivedParaSum: Unfold[Int, (Bin, Int), BinD] = Unfold.algebra {
    case BinD.Leaf(v)              => v
    case BinD.Node((_, l), (_, r)) => l + r
  }

  inline def derivedBuildInPlace: ForgetFold[Int, BinD, Int] =
    Fold.coalgebra(d => if d <= 0 then BinD.Leaf(1) else BinD.Node(d - 1, d - 1))

  val derivedBuild: ForgetFold[Int, BinD, Int] = derivedBuildInPlace

  // the droste algebra / coalgebra above, as eo optics
  val typedSum: Unfold[Int, Int, BinF] = Unfold.algebra(drosteSum.run)
  val typedBuild: ForgetFold[Int, BinF, Int] = Fold.coalgebra(drosteBuild.run)

  /** The leaf sum over a layer of `X`s, reading each child's result with `f`. */
  def sumOf[X](f: X => Int): Unfold[Int, X, BinF] = Unfold.algebra {
    case BinF.LeafF(v)    => v
    case BinF.NodeF(l, r) => f(l) + f(r)
  }

  /** [[drosteBuild]] with each child seed wrapped by `f`. */
  def buildOf[X](f: Int => X)(d: Int): BinF[X] =
    if d <= 0 then BinF.LeafF(1) else BinF.NodeF(f(d - 1), f(d - 1))

  /** [[drosteBuild]] stopping at the leaves with their sum, for `elgot`. */
  def elgotStep(d: Int): Either[Int, BinF[Int]] =
    if d <= 0 then Left(1) else Right(BinF.NodeF(d - 1, d - 1))

  /** Every effectful scheme on the cata / hylo / ana workloads, in `M`. */
  final class SchemesM[M[_]](using M: Monad[M], T: Trampolined[M]):

    private def sumM[X](f: X => Int) =
      val sum = sumOf(f)
      Unfold.algebra[M[Int], X, BinF](l => M.pure(sum.embed(l)))

    val cata = Schemes.cataM(sumM[Int](identity))
    val para = Schemes.paraM(sumM[(Bin, Int)](_._2))
    val histo = Schemes.histoM(sumM[Attr[BinF, Int]](_.head))
    val hylo = Schemes.hyloM((d: Int) => M.pure(drosteBuild.run(d)), sumM[Int](identity))
    val elgot = Schemes.elgotM((d: Int) => M.pure(elgotStep(d)), sumM[Int](identity))
    val ana = Schemes.anaM[M, BinF, Int, Bin](d => M.pure(drosteBuild.run(d)))
    val apo = Schemes.apoM[M, BinF, Int, Bin](d => M.pure(buildOf(Right(_))(d)))
    val futu = Schemes.futuM[M, BinF, Int, Bin](d => M.pure(buildOf(Coattr.Pure(_))(d)))

  // ----- hand-wired recursion (the baseline you'd write without either lib) --

  def handSum(b: Bin): Int =
    b match
      case Bin.Leaf(v)    => v
      case Bin.Node(l, r) => handSum(l) + handSum(r)

  def handBuild(d: Int): Bin =
    if d <= 0 then Bin.Leaf(1) else Bin.Node(handBuild(d - 1), handBuild(d - 1))

  def handHylo(d: Int): Int =
    if d <= 0 then 1 else handHylo(d - 1) + handHylo(d - 1)

  // ----- prebuilt trees for the cata benches (built once, not measured) ------

  def balancedBin(d: Int): Bin = handBuild(d)

  def balancedFix(d: Int): Fix[BinF] =
    if d <= 0 then Fix(BinF.LeafF(1))
    else Fix(BinF.NodeF(balancedFix(d - 1), balancedFix(d - 1)))
