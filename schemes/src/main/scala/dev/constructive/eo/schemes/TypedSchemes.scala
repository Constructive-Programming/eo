package dev.constructive.eo
package schemes

import cats.{Functor, Monad, Traverse}

import data.PSVec
import optics.{Fold, ForgetFold, Getter, Review, Unfold}

import Basis.refill

/** A fold result decorating one layer of already-decorated children — what [[TypedSchemes.histo]]'s
  * algebra sees for each child: its result (`head`) and its whole decorated history (`tail`).
  */
final case class Attr[F[_], A](head: A, tail: F[Attr[F, A]])

/** A seed, or a layer of further steps — what [[TypedSchemes.futu]]'s coalgebra returns for each
  * child: `Pure(seed)` to keep unfolding there, `Roll(layer)` to emit a whole layer at once.
  */
enum Coattr[F[_], A]:
  case Pure(a: A)
  case Roll(layer: F[Coattr[F, A]])

/** Recursion schemes over a pattern functor `F` with a [[Basis]] — the typed counterpart of
  * [[Schemes]]. Algebras are `Unfold[A, B, F]` (`F[B] => A`, from `Unfold.algebra`), so they match
  * `F`'s constructors by name; coalgebras are `ForgetFold[A, F, B]` (`A => F[B]`, from
  * `Fold.coalgebra`). Folds return a `Getter`, builds a `Review`.
  *
  * Every scheme is stack-safe at any depth: past 512 levels a subtree runs on [[Schemes.ana]]'s
  * heap-backed engine.
  */
object TypedSchemes:

  /** Fold: `alg` sees each node's layer with the children already folded. */
  def cata[F[_]: Traverse, S, A](alg: Unfold[A, A, F])(using B: Basis[F, S]): Getter[S, A] =
    hylo(B.project, alg)

  /** Fold whose algebra also sees each child's original subtree. */
  def para[F[_]: Traverse, S, A](alg: Unfold[A, (S, A), F])(using Basis[F, S]): Getter[S, A] =
    fold[F, S, (S, A), A]((s, l) => (s, alg.embed(l)), _._2)

  /** Fold with a helper fold `aux` running alongside; `alg` sees both results per child. */
  def zygo[F[_], S, A, B](aux: Unfold[B, B, F], alg: Unfold[A, (B, A), F])(using
      F: Traverse[F],
      Bs: Basis[F, S],
  ): Getter[S, A] =
    fold[F, S, (B, A), A]((_, l) => (aux.embed(F.map(l)(_._1)), alg.embed(l)), _._2)

  /** Two folds that each see both results per child; returns the first. */
  def mutu[F[_]: Traverse, S, A, B](f: Unfold[A, (A, B), F], g: Unfold[B, (A, B), F])(using
      Basis[F, S]
  ): Getter[S, A] =
    fold[F, S, (A, B), A]((_, l) => (f.embed(l), g.embed(l)), _._1)

  /** Fold whose algebra sees every child's whole history of results ([[Attr]]). */
  def histo[F[_]: Traverse, S, A](alg: Unfold[A, Attr[F, A], F])(using Basis[F, S]): Getter[S, A] =
    fold[F, S, Attr[F, A], A]((_, l) => Attr(alg.embed(l), l), _.head)

  /** [[cata]] with an effectful algebra; a failing `M` (`None`, `Left`) skips every ancestor. */
  def cataM[M[_]: Monad, F[_]: Traverse, S, A](alg: Unfold[M[A], A, F])(using
      Basis[F, S]
  ): Getter[S, M[A]] =
    cata(Unfold.algebra[M[A], M[A], F](bind(_)(alg.embed)))

  /** [[para]] with an effectful algebra. */
  def paraM[M[_]: Monad, F[_]: Traverse, S, A](alg: Unfold[M[A], (S, A), F])(using
      Basis[F, S]
  ): Getter[S, M[A]] =
    para(Unfold.algebra[M[A], (S, M[A]), F] { l =>
      bind(Traverse[F].map(l)((s, ma) => Monad[M].map(ma)((s, _))))(alg.embed)
    })

  /** [[histo]] with an effectful algebra. */
  def histoM[M[_]: Monad, F[_]: Traverse, S, A](alg: Unfold[M[A], Attr[F, A], F])(using
      Basis[F, S]
  ): Getter[S, M[A]] =
    val decorate: F[Attr[F, A]] => M[Attr[F, A]] = l => Monad[M].map(alg.embed(l))(Attr(_, l))
    fold[F, S, M[Attr[F, A]], M[A]]((_, l) => bind(l)(decorate), Monad[M].map(_)(_.head))

  /** Unfold a seed and fold it in one pass, building no `S`. */
  def hylo[F[_]: Traverse, A, B](coalg: ForgetFold[A, F, A], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(layered[F, A, B](coalg.read)((_, l) => alg.embed(l)))

  /** Build an `S` from a seed. */
  def ana[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, A])(using Basis[F, S]): Review[S, A] =
    Review(hylo(coalg, embedOf[F, S]).get)

  /** Build an `S` where a coalgebra step may emit several layers at once ([[Coattr]]). */
  def futu[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, Coattr[F, A]])(using
      Basis[F, S]
  ): Review[S, A] =
    val step = Fold.coalgebra[Coattr[F, A], F, Coattr[F, A]] {
      case Coattr.Pure(a)     => coalg.read(a)
      case Coattr.Roll(layer) => layer
    }
    val run = hylo(step, embedOf[F, S])
    Review(a => run.get(Coattr.Pure(a)))

  /** [[hylo]] whose unfold may stop early: `Left(b)` is that subtree's result. */
  def elgot[F[_]: Traverse, A, B](coalg: A => Either[B, F[A]], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(
      Schemes
        .ana[A, B] { a =>
          coalg(a) match
            case Left(b)  => (PSVec.empty, _ => b)
            case Right(l) => node(l, alg.embed)
        }
        .reverseGet
    )

  /** Build an `S` where a child may be a finished `S` (`Left`), grafted as is, or a seed (`Right`).
    */
  def apo[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, Either[S, A]])(using
      Basis[F, S]
  ): Review[S, A] =
    val run = elgot[F, Either[S, A], S](_.map(coalg.read), embedOf[F, S])
    Review(a => run.get(Right(a)))

  /** A fold over `S`'s layers, finished by `out`. */
  private def fold[F[_]: Traverse, S, R, A](combine: (S, F[R]) => R, out: R => A)(using
      B: Basis[F, S]
  ): Getter[S, A] =
    Getter(layered(B.project.read)(combine).andThen(out))

  private def embedOf[F[_], S](using B: Basis[F, S]): Unfold[S, S, F] = B.embed

  /** `l`'s effects in order, then `k` on the results. */
  private def bind[M[_]: Monad, F[_]: Traverse, A, B](l: F[M[A]])(k: F[A] => M[B]): M[B] =
    Monad[M].flatMap(Traverse[F].sequence(l))(k)

  /** One layer as a [[Schemes.Coalg]] step: its children, and `k` on their results put back. */
  private def node[F[_]: Traverse, N, R](l: F[N], k: F[R] => R): (PSVec[N], PSVec[R] => R) =
    (PSVec.from(l), kids => k(refill(l, kids)))

  /** The engine of every scheme but [[elgot]] / [[apo]]: an `F`-shaped `expand` and a per-node
    * `combine`. Recurses through `F.map` while shallow — no allocation beyond the two layers per
    * node — and hands a subtree past 512 levels to [[Schemes.ana]]'s stack-safe engine.
    */
  private def layered[F[_]: Traverse, N, R](expand: N => F[N])(combine: (N, F[R]) => R): N => R =
    val deep = Schemes.ana[N, R](n => node(expand(n), combine(n, _))).reverseGet
    n => new Layered(expand, combine, deep).apply(n)

  final private val OnStackLimit = 512

  /** One run of [[layered]]'s on-stack path; `depth` is per run, so a scheme is thread-safe. */
  final private class Layered[F[_], N, R](
      expand: N => F[N],
      combine: (N, F[R]) => R,
      deep: N => R,
  )(using F: Functor[F])
      extends (N => R):
    private var depth = 0

    def apply(n: N): R =
      if depth == OnStackLimit then deep(n)
      else
        depth += 1
        val r = combine(n, F.map(expand(n))(this))
        depth -= 1
        r
