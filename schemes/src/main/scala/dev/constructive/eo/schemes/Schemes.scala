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
  * schemes: each `…M` scheme takes a defaulted proof ([[IsId]]) `ev` for its result (and the
  * refolds and builds `evStep` for their coalgebra's layer), which the compiler finds when `M` is
  * statically `Id`; code generic in `M` forwards them by declaring the same defaulted `using`
  * parameters. Without the proofs a scheme runs on the effectful engine: the same result, slower.
  *
  * [[untyped]] holds the schemes over `Plated[S]` with `PSVec` children, no pattern functor needed.
  */
object Schemes:

  /** A proof that `M[A]` is `A` — `M` is cats' `Id` — or `null`. Each `…M` scheme takes one per
    * `M`-wrapped type it handles, defaulted to `null`: the compiler supplies it when `M` is
    * statically `Id`, and the scheme then runs its pure twin.
    */
  type IsId[M[_], A] = (M[A] =:= A) | Null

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
      ev: IsId[M, A] = null
  )(using Basis[F, S]): Getter[S, M[A]] =
    foldIn(cata[F, S, A])(alg, ev)(foldM[M, F, S, A, A]((_, l) => alg.embed(l), identity))

  /** [[para]] with an effectful algebra; stops like [[cataM]]. */
  def paraM[M[_], F[_]: Traverse, S, A](alg: Unfold[M[A], (S, A), F])(using
      ev: IsId[M, A] = null
  )(using M: Monad[M], B: Basis[F, S]): Getter[S, M[A]] =
    foldIn(para[F, S, A])(alg, ev)(
      foldM[M, F, S, (S, A), A]((s, l) => M.map(alg.embed(l))((s, _)), _._2)
    )

  /** [[histo]] with an effectful algebra; stops like [[cataM]]. */
  def histoM[M[_], F[_]: Traverse, S, A](alg: Unfold[M[A], Attr[F, A], F])(using
      ev: IsId[M, A] = null
  )(using B: Basis[F, S], M: Monad[M]): Getter[S, M[A]] =
    foldIn(histo[F, S, A])(alg, ev)(
      foldM[M, F, S, Attr[F, A], A]((_, l) => M.map(alg.embed(l))(Attr(_, l)), _.head)
    )

  // ----- builds and refolds -----------------------------------------------------------------

  /** Unfold a seed and fold it in one pass, building no `S`. */
  def hylo[F[_]: Traverse, A, B](coalg: ForgetFold[A, F, A], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(refoldWith(Step.Layer(coalg.read), alg))

  /** [[hylo]] whose unfold may stop early: `Left(b)` is that subtree's result. */
  def elgot[F[_]: Traverse, A, B](coalg: A => Either[B, F[A]], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(refoldWith(Step.Early(coalg), alg))

  /** Build an `S` from a seed. */
  def ana[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, A])(using Basis[F, S]): Review[S, A] =
    Review(build[F, A, S](Step.Layer(coalg.read)))

  /** Build an `S` where a coalgebra step may emit several layers at once ([[Coattr]]). */
  def futu[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, Coattr[F, A]])(using
      Basis[F, S]
  ): Review[S, A] =
    Review(futuWith(coalg.read))

  /** Build an `S` where a child may be a finished `S` (`Left`), grafted as is, or a seed (`Right`).
    */
  def apo[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, Either[S, A]])(using
      Basis[F, S]
  ): Review[S, A] =
    Review(apoWith(coalg.read))

  /** [[hylo]] with an effectful coalgebra and algebra; stops at the first failing `M`. */
  def hyloM[M[_]: Monad, F[_]: Traverse, A, B](coalg: A => M[F[A]], alg: Unfold[M[B], B, F])(using
      ev: IsId[M, B] = null,
      evStep: IsId[M, F[A]] = null
  ): Getter[A, M[B]] =
    Getter(
      refoldIn(refold(Walk(Step.LayerM(coalg), inM(alg))))(
        coalg,
        ev,
        evStep
      )((c, e) => refoldWith(Step.Layer(c), unM(alg, e)))
    )

  /** [[elgot]] with an effectful coalgebra and algebra; stops at the first failing `M`. */
  def elgotM[M[_]: Monad, F[_]: Traverse, A, B](
      coalg: A => M[Either[B, F[A]]],
      alg: Unfold[M[B], B, F],
  )(using
      ev: IsId[M, B] = null,
      evStep: IsId[M, Either[B, F[A]]] = null
  ): Getter[A, M[B]] =
    Getter(
      refoldIn(refold(Walk[M, F, A, B](Step.EarlyM(coalg), inM(alg))))(
        coalg,
        ev,
        evStep,
      )((c, e) => refoldWith(Step.Early(c), unM(alg, e)))
    )

  /** [[ana]] with an effectful coalgebra; stops at the first failing `M`. */
  def anaM[M[_]: Monad, F[_]: Traverse, A, S](coalg: A => M[F[A]])(using
      ev: IsId[M, S] = null,
      evStep: IsId[M, F[A]] = null
  )(using Basis[F, S]): Review[M[S], A] =
    Review(
      refoldIn(refold(Walk[M, F, A, S](Step.LayerM(coalg), embedAlg)))(coalg, ev, evStep)((c, _) =>
        build[F, A, S](Step.Layer(c))
      )
    )

  /** [[futu]] with an effectful coalgebra; stops at the first failing `M`. */
  def futuM[M[_]: Monad, F[_]: Traverse, A, S](coalg: A => M[F[Coattr[F, A]]])(using
      ev: IsId[M, S] = null,
      evStep: IsId[M, F[Coattr[F, A]]] = null
  )(using B: Basis[F, S]): Review[M[S], A] =
    Review(refoldIn(futuEffectful(coalg))(coalg, ev, evStep)((c, _) => futuWith(c)))

  /** [[apo]] with an effectful coalgebra; stops at the first failing `M`. */
  def apoM[M[_], F[_]: Traverse, A, S](
      coalg: A => M[F[Either[S, A]]],
  )(using
      ev: IsId[M, S] = null,
      evStep: IsId[M, F[Either[S, A]]] = null
  )(using M: Monad[M], B: Basis[F, S]): Review[M[S], A] =
    Review(refoldIn(apoEffectful(coalg))(coalg, ev, evStep)((c, _) => apoWith(c)))

  // ----- the schemes' shapes on the engines -------------------------------------------------

  /** A fold over `S`'s layers, each read through `projectMap`, finished by `out`. */
  private def fold[F[_]: Traverse, S, R, A](combine: (S, F[R]) => R, out: R => A)(using
      B: Basis[F, S]
  ): Getter[S, A] =
    val body: (S, S => R) => R = (s, rec) => combine(s, B.projectMap(s, rec))
    Getter(
      layered(body, Walk[Id, F, S, R](Step.Layer(B.project.read), Alg.Pure(combine))).andThen(out)
    )

  /** [[fold]] with an effectful `combine`, on the effectful engine. */
  private def foldM[M[_], F[_]: Traverse, S, R, A](
      combine: (S, F[R]) => M[R],
      out: R => A,
  )(using M: Monad[M], B: Basis[F, S]): Getter[S, M[A]] =
    val run = refold(Walk[M, F, S, R](Step.Layer(B.project.read), Alg.InM(combine)))
    Getter(s => M.map(run(s))(out))

  /** An effectful fold: with `ev` (`M` is `Id`), the `pure` scheme on `alg` itself — no cast, the
    * proof rewrites the types — and `effectful` without it.
    */
  private def foldIn[M[_], F[_], S, A, X](pure: Unfold[A, X, F] => Getter[S, A])(
      alg: Unfold[M[A], X, F],
      ev: IsId[M, A],
  )(effectful: => Getter[S, M[A]]): Getter[S, M[A]] =
    ev match
      case e: (M[A] =:= A) => e.flip.substituteCo[[x] =>> Getter[S, x]](pure(unM(alg, e)))
      case null            => effectful

  /** An effectful refold or build: with both proofs (`M` is `Id`), `pure` on the coalgebra itself,
    * and `effectful` without them.
    */
  private def refoldIn[M[_], N, L, R](effectful: => N => M[R])(
      coalg: N => M[L],
      ev: IsId[M, R],
      evStep: IsId[M, L],
  )(pure: (N => L, M[R] =:= R) => N => R): N => M[R] =
    evStep match
      case s: (M[L] =:= L) =>
        ev match
          case e: (M[R] =:= R) =>
            e.flip.substituteCo[[x] =>> N => x](pure(s.substituteCo[[x] =>> N => x](coalg), e))
          case null => effectful
      case null => effectful

  /** `alg` out of `M`, by the proof that `M[B]` is `B`. */
  private def unM[M[_], F[_], B, X](alg: Unfold[M[B], X, F], e: M[B] =:= B): Unfold[B, X, F] =
    e.substituteCo[[x] =>> Unfold[x, X, F]](alg)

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

  /** A build: [[refoldPure]] into `S`, each node made by `embedMap`. */
  private def build[F[_]: Traverse, N, S](step: Step[Id, F, N, S])(using B: Basis[F, S]): N => S =
    refoldPure(Walk[Id, F, N, S](step, embedAlg), embedMap)

  /** [[hylo]] / [[elgot]]: [[refoldPure]] reading each seed by `step`, folding by `alg`. */
  private def refoldWith[F[_]: Traverse, A, B](
      step: Step[Id, F, A, B],
      alg: Unfold[B, B, F]
  ): A => B =
    refoldPure(Walk[Id, F, A, B](step, Alg.Pure((_, l) => alg.embed(l))), through(alg))

  /** [[futu]]'s build, from a coalgebra of [[Coattr]] layers. */
  private def futuWith[F[_]: Traverse, A, S](coalg: A => F[Coattr[F, A]])(using
      Basis[F, S]
  ): A => S =
    build[F, Coattr[F, A], S](Step.Layer(rolled(coalg, identity))).compose(Coattr.Pure(_))

  /** [[futuM]]'s refold on the effectful engine. */
  private def futuEffectful[M[_], F[_]: Traverse, A, S](coalg: A => M[F[Coattr[F, A]]])(using
      M: Monad[M],
      B: Basis[F, S],
  ): A => M[S] =
    refold(Walk[M, F, Coattr[F, A], S](Step.LayerM(rolled(coalg, M.pure)), embedAlg))
      .compose(Coattr.Pure(_))

  /** [[apoM]]'s refold on the effectful engine. */
  private def apoEffectful[M[_], F[_]: Traverse, A, S](coalg: A => M[F[Either[S, A]]])(using
      B: Basis[F, S],
      M: Monad[M],
  ): A => M[S] =
    val step: Either[S, A] => M[Either[S, F[Either[S, A]]]] = {
      case Right(a) => M.map(coalg(a))(Right(_))
      case Left(s)  => M.pure(Left(s))
    }
    refold(Walk[M, F, Either[S, A], S](Step.EarlyM(step), embedAlg)).compose(Right(_))

  /** [[apo]]'s build, from a coalgebra whose children may be finished. */
  private def apoWith[F[_]: Traverse, A, S](coalg: A => F[Either[S, A]])(using
      Basis[F, S]
  ): A => S =
    build[F, Either[S, A], S](Step.Early(_.map(coalg))).compose(Right(_))

  /** `alg`, a fold in `M`, for the effectful engine. */
  private def inM[M[_], F[_], N, B](alg: Unfold[M[B], B, F]): Alg[M, F, N, B] =
    Alg.InM((_, l) => alg.embed(l))

  /** `alg` of a layer with each child folded through `rec`. */
  private def through[F[_], N, B](alg: Unfold[B, B, F])(using F: Traverse[F]): (F[N], N => B) => B =
    (l, rec) => alg.embed(F.map(l)(rec))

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
