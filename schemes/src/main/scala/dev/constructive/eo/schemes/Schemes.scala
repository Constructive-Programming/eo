package dev.constructive.eo
package schemes

import cats.{Id, Monad, Traverse}

import optics.{ForgetFold, Getter, Review, Unfold}
import Engine.{layered, refold, Alg, Step, Walk}

/** A fold result decorating one layer of already-decorated children — what [[Schemes.histo]]'s
  * algebra sees for each child: its result (`head`) and its whole decorated history (`tail`).
  */
final case class Attr[F[_], A](head: A, tail: F[Attr[F, A]])

/** A seed, or a layer of further steps — what [[Schemes.futu]]'s coalgebra returns for each child:
  * `Pure(seed)` to keep unfolding there, `Roll(layer)` to emit a whole layer at once.
  */
enum Coattr[F[_], A]:
  case Pure(a: A)
  case Roll(layer: F[Coattr[F, A]])

/** Recursion schemes as composable optics.
  *
  * The schemes run over a pattern functor `F` with a [[Basis]]: algebras are `Unfold[A, B, F]`
  * (`F[B] => A`, from `Unfold.algebra`), so they match `F`'s constructors by name; coalgebras are
  * `ForgetFold[A, F, B]` (`A => F[B]`, from `Fold.coalgebra`), or plain functions for the effectful
  * ones. Folds return a `Getter`, builds a `Review`, so they compose with the rest of the optic
  * algebra and satisfy the capability traits (`CanGet`, `CanReverseGet`).
  *
  * Every scheme is stack-safe at any depth. The pure ones recurse on the stack while shallow and
  * hand a subtree past 512 levels to a heap engine; the effectful ones (`…M`) recurse through
  * `M.flatMap` while shallow, hand a deeper or wider subtree to a heap engine driven by
  * `M.tailRecM`, and stop at the first failure of a short-circuiting `M`. In `Id` they are the pure
  * schemes.
  *
  * [[untyped]] holds the schemes over `Plated[S]` with `PSVec` children, no pattern functor needed.
  */
object Schemes:

  // ----- folds ------------------------------------------------------------------------------

  /** Fold: `alg` sees each node's layer with the children already folded. */
  def cata[F[_]: Traverse, S, A](alg: Unfold[A, A, F])(using Basis[F, S]): Getter[S, A] =
    fold[F, S, A, A]((_, l) => alg.embed(l), identity)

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

  /** [[cata]] with an effectful algebra. A failing `M` (`None`, `Left`) ends the fold: no further
    * node is visited.
    */
  def cataM[M[_]: Monad, F[_]: Traverse, S, A](alg: Unfold[M[A], A, F])(using
      Basis[F, S]
  ): Getter[S, M[A]] =
    foldM[M, F, S, A, A]((_, l) => alg.embed(l), identity)

  /** [[para]] with an effectful algebra; stops like [[cataM]]. */
  def paraM[M[_], F[_]: Traverse, S, A](alg: Unfold[M[A], (S, A), F])(using
      M: Monad[M],
      B: Basis[F, S],
  ): Getter[S, M[A]] =
    foldM[M, F, S, (S, A), A]((s, l) => M.map(alg.embed(l))((s, _)), _._2)

  /** [[histo]] with an effectful algebra; stops like [[cataM]]. */
  def histoM[M[_], F[_]: Traverse, S, A](alg: Unfold[M[A], Attr[F, A], F])(using
      B: Basis[F, S],
      M: Monad[M],
  ): Getter[S, M[A]] =
    foldM[M, F, S, Attr[F, A], A]((_, l) => M.map(alg.embed(l))(Attr(_, l)), _.head)

  // ----- builds and refolds -----------------------------------------------------------------

  /** Unfold a seed and fold it in one pass, building no `S`. */
  def hylo[F[_]: Traverse, A, B](coalg: ForgetFold[A, F, A], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(refoldPure(Walk[Id, F, A, B](Step.Layer(coalg.read), embedding(alg)), through(alg)))

  /** [[hylo]] whose unfold may stop early: `Left(b)` is that subtree's result. */
  def elgot[F[_]: Traverse, A, B](coalg: A => Either[B, F[A]], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(refoldPure(Walk[Id, F, A, B](Step.Early(coalg), embedding(alg)), through(alg)))

  /** Build an `S` from a seed. */
  def ana[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, A])(using Basis[F, S]): Review[S, A] =
    Review(build[F, A, S](Step.Layer(coalg.read)))

  /** Build an `S` where a coalgebra step may emit several layers at once ([[Coattr]]). */
  def futu[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, Coattr[F, A]])(using
      Basis[F, S]
  ): Review[S, A] =
    val run = build[F, Coattr[F, A], S](Step.Layer(rolled(coalg.read, identity)))
    Review(a => run(Coattr.Pure(a)))

  /** Build an `S` where a child may be a finished `S` (`Left`), grafted as is, or a seed (`Right`).
    */
  def apo[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, Either[S, A]])(using
      Basis[F, S]
  ): Review[S, A] =
    Review(build[F, Either[S, A], S](Step.Early(_.map(coalg.read))).compose(Right(_)))

  /** [[hylo]] with an effectful coalgebra and algebra; stops at the first failing `M`. */
  def hyloM[M[_]: Monad, F[_]: Traverse, A, B](
      coalg: A => M[F[A]],
      alg: Unfold[M[B], B, F]
  ): Getter[A, M[B]] =
    Getter(refoldM(Walk(Step.LayerM(coalg), Alg.InM((_, l) => alg.embed(l))), throughId(alg)))

  /** [[elgot]] with an effectful coalgebra and algebra; stops at the first failing `M`. */
  def elgotM[M[_]: Monad, F[_]: Traverse, A, B](
      coalg: A => M[Either[B, F[A]]],
      alg: Unfold[M[B], B, F],
  ): Getter[A, M[B]] =
    Getter(
      refoldM(Walk[M, F, A, B](Step.EarlyM(coalg), Alg.InM((_, l) => alg.embed(l))), throughId(alg))
    )

  /** [[ana]] with an effectful coalgebra; stops at the first failing `M`. */
  def anaM[M[_]: Monad, F[_]: Traverse, A, S](coalg: A => M[F[A]])(using
      Basis[F, S]
  ): Review[M[S], A] =
    Review(refoldM(Walk[M, F, A, S](Step.LayerM(coalg), embedAlg), embedMap))

  /** [[futu]] with an effectful coalgebra; stops at the first failing `M`. */
  def futuM[M[_]: Monad, F[_]: Traverse, A, S](coalg: A => M[F[Coattr[F, A]]])(using
      Basis[F, S]
  ): Review[M[S], A] =
    val run =
      refoldM(
        Walk[M, F, Coattr[F, A], S](Step.LayerM(rolled(coalg, Monad[M].pure)), embedAlg),
        embedMap
      )
    Review(a => run(Coattr.Pure(a)))

  /** [[apo]] with an effectful coalgebra; stops at the first failing `M`. */
  def apoM[M[_], F[_]: Traverse, A, S](coalg: A => M[F[Either[S, A]]])(using
      M: Monad[M],
      B: Basis[F, S],
  ): Review[M[S], A] =
    val step: Either[S, A] => M[Either[S, F[Either[S, A]]]] = {
      case Right(a) => M.map(coalg(a))(Right(_))
      case Left(s)  => M.pure(Left(s))
    }
    Review(
      refoldM(Walk[M, F, Either[S, A], S](Step.EarlyM(step), embedAlg), embedMap).compose(Right(_))
    )

  // ----- the schemes' shapes on the engines -------------------------------------------------

  /** A fold over `S`'s layers, each read through `projectMap`, finished by `out`. */
  private def fold[F[_]: Traverse, S, R, A](combine: (S, F[R]) => R, out: R => A)(using
      B: Basis[F, S]
  ): Getter[S, A] =
    val body: (S, S => R) => R = (s, rec) => combine(s, B.projectMap(s, rec))
    Getter(
      layered(body, Walk[Id, F, S, R](Step.Layer(B.project.read), Alg.Pure(combine))).andThen(out)
    )

  /** [[fold]] with an effectful `combine`. In `Id` it is [[fold]] itself, which reads each node
    * through `projectMap` — one layer per node, where the effectful engine must read a layer and
    * then refill it with the results `M` hands back.
    */
  private def foldM[M[_], F[_]: Traverse, S, R, A](
      combine: (S, F[R]) => M[R],
      out: R => A,
  )(using M: Monad[M], B: Basis[F, S]): Getter[S, M[A]] =
    if Engine.isId(M) then fold[F, S, R, A](combine.asInstanceOf[(S, F[R]) => R], out).asInstanceOf
    else
      val run = refold(Walk[M, F, S, R](Step.Layer(B.project.read), Alg.InM(combine)))
      Getter(s => M.map(run(s))(out))

  /** A pure refold: `walk` reads a seed and folds a layer of results, and `mapAlg(l, rec)` is the
    * fold of `l` with each child folded through `rec` — fused, where it can be.
    */
  private def refoldPure[F[_], N, R](walk: Walk[Id, F, N, R], mapAlg: (F[N], N => R) => R): N => R =
    def early(f: N => Either[R, F[N]]): (N, N => R) => R = (n, rec) =>
      f(n) match
        case Left(r)  => r
        case Right(l) => mapAlg(l, rec)
    val body: (N, N => R) => R = walk.step match
      case Step.Layer(f)  => (n, rec) => mapAlg(f(n), rec)
      case Step.LayerM(f) => (n, rec) => mapAlg(f(n), rec)
      case Step.Early(f)  => early(f)
      case Step.EarlyM(f) => early(f)
    layered(body, walk)

  /** An effectful refold on the effectful engine — in `Id`, the pure scheme: [[refoldPure]] with
    * `mapAlg`, which fuses what the effectful engine must do in two steps.
    */
  private def refoldM[M[_], F[_], N, R](
      walk: Walk[M, F, N, R],
      mapAlg: => (F[N], N => R) => R,
  ): N => M[R] =
    if !Engine.isId(walk.M) then refold(walk)
    else refoldPure(walk.asInstanceOf[Walk[Id, F, N, R]], mapAlg).asInstanceOf[N => M[R]]

  /** A build: [[refoldPure]] into `S`, each node made by `embedMap`. */
  private def build[F[_]: Traverse, N, S](step: Step[Id, F, N, S])(using B: Basis[F, S]): N => S =
    refoldPure(Walk[Id, F, N, S](step, embedAlg), embedMap)

  private def embedding[F[_], N, B](alg: Unfold[B, B, F]): Alg[Id, F, N, B] =
    Alg.Pure((_, l) => alg.embed(l))

  /** `alg` of a layer with each child folded through `rec`. */
  private def through[F[_], N, B](alg: Unfold[B, B, F])(using F: Traverse[F]): (F[N], N => B) => B =
    (l, rec) => alg.embed(F.map(l)(rec))

  /** [[through]] for an algebra in `M`, used only where `M` is `Id`. */
  private def throughId[M[_], F[_]: Traverse, N, B](alg: Unfold[M[B], B, F]): (F[N], N => B) => B =
    through(alg.asInstanceOf[Unfold[B, B, F]])

  private def embedMap[F[_]: Traverse, N, S](using B: Basis[F, S]): (F[N], N => S) => S =
    B.embedMap(_, _)

  /** A [[Coattr]]'s layer: `Roll`'s as is (`wrap`ped), `Pure`'s from `coalg`. */
  private def rolled[F[_], A, X](coalg: A => X, wrap: F[Coattr[F, A]] => X): Coattr[F, A] => X = {
    case Coattr.Pure(a)     => coalg(a)
    case Coattr.Roll(layer) => wrap(layer)
  }

  private def embedAlg[M[_], F[_], N, S](using B: Basis[F, S]): Alg[M, F, N, S] =
    Alg.Pure((_, l) => B.embed.embed(l))

  /** Recursion schemes over any `Plated[S]`, with no pattern functor: [[UntypedSchemes]]. */
  val untyped = UntypedSchemes
