package dev.constructive.eo
package schemes

import scala.annotation.publicInBinary

import cats.{Id, Monad, Traverse}

import optics.{ForgetFold, Getter, Review, Unfold}
import Engine.{heap, layered, reader, refold, Alg, Step, Walk}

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
  * This is the layer for recursive types you own: declare the pattern functor, put `Basis.traverse`
  * and `Basis.derived` in its companion. Over a derived basis a scheme runs at hand-written speed:
  *
  *   - [[cata]], [[ana]] and [[hylo]] are fused at the call site into one recursive method; an
  *     algebra or coalgebra written in place is read by the macro too, so no layer is built (an
  *     algebra in a `val` is called on each built layer);
  *   - the other folds and builds ([[para]], [[zygo]], [[mutu]], [[histo]], [[apo]], [[futu]]), and
  *     `cata` / `ana` called where `F` is a type parameter (the macro cannot read its cases there),
  *     run the derived basis' own recursive loops;
  *   - over a hand-written basis, everything runs the generic engine.
  *
  * Every scheme is stack-safe at any depth. The pure ones recurse on the stack while shallow and
  * hand a subtree past 512 levels to a heap engine; the effectful ones (`…M`) recurse through
  * `M.flatMap` while shallow, hand the rest of the walk to a heap engine driven by `M.tailRecM`
  * when it would nest too deep, too wide, or too many deferred `flatMap` continuations, and stop at
  * the first failure of a short-circuiting `M`. So an `…M` scheme is stack-safe whenever
  * `M.tailRecM` is (every cats instance): a monad that defers `flatMap` without trampolining it
  * (`StateT` / `Kleisli` / `ReaderT` over a strict `F`) hands the walk over instead of nesting its
  * frames. The `…M` schemes take a [[Trampolined]] `M`: `Eval`, `State`, and the cats transformers
  * over a trampolined `F` keep the on-stack fast path, and a custom trampolined `M` declares its
  * own instance; without that evidence a long walk hands off to the heap engine (slower, still
  * safe). In `Id` an `…M` scheme gives its pure twin's result, slower: call the pure scheme there.
  *
  * [[untyped]] holds the schemes for types that only have a `Plated[S]` (third-party trees,
  * Multiplate families): no pattern functor, `PSVec` children, never fused.
  */
object Schemes:

  // ----- folds ------------------------------------------------------------------------------

  /** Fold: `alg` sees each node's layer with the children already folded.
    *
    * Fused at the call site over a derived basis ([[Basis.derived]]): one recursive method, the way
    * the fold would be written by hand. With the algebra written in place
    * (`Schemes.cata(Unfold.algebra { case … })`), each case is matched at compile time against the
    * node it meets, so no layer is built.
    */
  inline def cata[F[_], S, A](inline alg: Unfold[A, A, F])(using
      T: Traverse[F],
      B: Basis[F, S],
  ): Getter[S, A] = ${ FuseMacro.cata[F, S, A]('alg, 'alg, 'alg, 'T, 'B) }

  /** [[cata]] where it is not fused. */
  @publicInBinary private[schemes] def cataRun[F[_]: Traverse, S, A](alg: Unfold[A, A, F])(using
      Basis[F, S]
  ): Getter[S, A] =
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
  def cataM[M[_], F[_], S, A](
      alg: Unfold[M[A], A, F]
  )(using
      M: Monad[M],
      T: Traverse[F],
      B: Basis[F, S],
      TP: Trampolined[M],
  ): Getter[S, M[A]] =
    foldM[M, F, S, A, A]((_, l) => alg.embed(l), identity)

  /** [[para]] with an effectful algebra; stops like [[cataM]]. */
  def paraM[M[_], F[_], S, A](
      alg: Unfold[M[A], (S, A), F]
  )(using
      M: Monad[M],
      T: Traverse[F],
      B: Basis[F, S],
      TP: Trampolined[M],
  ): Getter[S, M[A]] =
    foldM[M, F, S, (S, A), A]((s, l) => M.map(alg.embed(l))((s, _)), _._2)

  /** [[histo]] with an effectful algebra; stops like [[cataM]]. */
  def histoM[M[_], F[_], S, A](
      alg: Unfold[M[A], Attr[F, A], F]
  )(using
      B: Basis[F, S],
      M: Monad[M],
      T: Traverse[F],
      TP: Trampolined[M],
  ): Getter[S, M[A]] =
    foldM[M, F, S, Attr[F, A], A]((_, l) => M.map(alg.embed(l))(Attr(_, l)), _.head)

  // ----- builds and refolds -----------------------------------------------------------------

  /** Unfold a seed and fold it in one pass, building no `S`.
    *
    * Fused at the call site into one recursive method when `F`'s cases can be read. A coalgebra
    * written in place (`Fold.coalgebra(n => …)`) has each layer it returns met by the algebra
    * directly, and an algebra written in place is matched at compile time, so with both no layer is
    * built at all.
    */
  inline def hylo[F[_], A, B](inline coalg: ForgetFold[A, F, A], inline alg: Unfold[B, B, F])(using
      T: Traverse[F]
  ): Getter[A, B] = ${ FuseMacro.hylo[F, A, B]('coalg, 'coalg, 'coalg, 'alg, 'alg, 'alg, 'T) }

  /** [[hylo]] where it is not fused. */
  @publicInBinary private[schemes] def hyloRun[F[_]: Traverse, A, B](
      coalg: ForgetFold[A, F, A],
      alg: Unfold[B, B, F],
  ): Getter[A, B] =
    Getter(refoldWith(Step.Layer(coalg.read), alg))

  /** [[hylo]] whose unfold may stop early: `Left(b)` is that subtree's result. */
  def elgot[F[_]: Traverse, A, B](coalg: A => Either[B, F[A]], alg: Unfold[B, B, F]): Getter[A, B] =
    Getter(refoldWith(Step.Early(coalg), alg))

  /** Build an `S` from a seed.
    *
    * Fused at the call site over a derived basis, like [[cata]]: with the coalgebra written in
    * place, each layer it returns becomes the node directly.
    */
  inline def ana[F[_], A, S](inline coalg: ForgetFold[A, F, A])(using
      T: Traverse[F],
      B: Basis[F, S],
  ): Review[S, A] = ${ FuseMacro.ana[F, A, S]('coalg, 'coalg, 'coalg, 'T, 'B) }

  /** [[ana]] where it is not fused. */
  @publicInBinary private[schemes] def anaRun[F[_]: Traverse, A, S](coalg: ForgetFold[A, F, A])(
      using Basis[F, S]
  ): Review[S, A] =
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
  def hyloM[M[_], F[_], A, B](
      coalg: A => M[F[A]],
      alg: Unfold[M[B], B, F]
  )(using M: Monad[M], T: Traverse[F], TP: Trampolined[M]): Getter[A, M[B]] =
    Getter(refold(Walk(Step.LayerM(coalg), inM(alg))))

  /** [[elgot]] with an effectful coalgebra and algebra; stops at the first failing `M`. */
  def elgotM[M[_], F[_], A, B](
      coalg: A => M[Either[B, F[A]]],
      alg: Unfold[M[B], B, F],
  )(using M: Monad[M], T: Traverse[F], TP: Trampolined[M]): Getter[A, M[B]] =
    Getter(refold(Walk[M, F, A, B](Step.EarlyM(coalg), inM(alg))))

  /** [[ana]] with an effectful coalgebra; stops at the first failing `M`. */
  def anaM[M[_], F[_], A, S](
      coalg: A => M[F[A]]
  )(using M: Monad[M], T: Traverse[F], B: Basis[F, S], TP: Trampolined[M]): Review[M[S], A] =
    Review(refold(Walk[M, F, A, S](Step.LayerM(coalg), embedAlg)))

  /** [[futu]] with an effectful coalgebra; stops at the first failing `M`. */
  def futuM[M[_], F[_], A, S](
      coalg: A => M[F[Coattr[F, A]]]
  )(using M: Monad[M], T: Traverse[F], B: Basis[F, S], TP: Trampolined[M]): Review[M[S], A] =
    val run = refold(
      Walk[M, F, Coattr[F, A], S](Step.LayerM(rolled(coalg, M.pure)), embedAlg)
    )
    Review(a => run(Coattr.Pure(a)))

  /** [[apo]] with an effectful coalgebra; stops at the first failing `M`. */
  def apoM[M[_], F[_], A, S](
      coalg: A => M[F[Either[S, A]]]
  )(using M: Monad[M], T: Traverse[F], B: Basis[F, S], TP: Trampolined[M]): Review[M[S], A] =
    val step: Either[S, A] => M[Either[S, F[Either[S, A]]]] = {
      case Right(a) => M.map(coalg(a))(Right(_))
      case Left(s)  => M.pure(Left(s))
    }
    Review(refold(Walk[M, F, Either[S, A], S](Step.EarlyM(step), embedAlg)).compose(Right(_)))

  // ----- the schemes' shapes on the engines -------------------------------------------------

  /** A fold over `S`'s layers, each read through `projectMap`, finished by `out`. */
  private def fold[F[_]: Traverse, S, R, A](combine: (S, F[R]) => R, out: R => A)(using
      B: Basis[F, S]
  ): Getter[S, A] =
    val run = B match
      case d: DerivedBasis[F, S] @unchecked => d.foldWith(combine, heap(d.foldShape(combine)))
      case _                                =>
        val walk = Walk[Id, F, S, R](Step.Layer(B.project.read), Alg.Pure(combine))
        layered[F, S, R]((s, rec) => combine(s, B.projectMap(s, rec)), walk)
    Getter(run.andThen(out))

  /** [[fold]] with an effectful `combine`, on the effectful engine. */
  private def foldM[M[_], F[_]: Traverse, S, R, A](
      combine: (S, F[R]) => M[R],
      out: R => A,
  )(using M: Monad[M], B: Basis[F, S], T: Trampolined[M]): Getter[S, M[A]] =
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
      case Step.Layer(f)    => (n, rec) => mapAlg(f(n), rec)
      case Step.LayerM(f)   => (n, rec) => mapAlg(f(n), rec)
      case Step.Early(f)    => early(f)
      case Step.EarlyM(f)   => early(f)
      case Step.Stopping(f) =>
        (n, rec) =>
          f(n) match
            case s: Stop => s.value.asInstanceOf[R]
            case l       => mapAlg(l.asInstanceOf[F[N]], rec)
    layered(body, walk)

  /** A build: [[refoldPure]] into `S`, each node made by `embedMap`. */
  private def build[F[_]: Traverse, N, S](step: Step[Id, F, N, S])(using B: Basis[F, S]): N => S =
    B match
      case d: DerivedBasis[F, S] @unchecked =>
        val read = reader(step)
        d.buildWith(read, heap(d.buildShape(read)))
      case _ => refoldPure(Walk[Id, F, N, S](step, embedAlg), embedMap)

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

  /** [[apo]]'s build, from a coalgebra whose children may be finished. */
  private def apoWith[F[_]: Traverse, A, S](coalg: A => F[Either[S, A]])(using
      Basis[F, S]
  ): A => S =
    val step: Either[S, A] => Any = {
      case Right(a) => coalg(a)
      case Left(s)  => new Stop(s)
    }
    build[F, Either[S, A], S](Step.Stopping(step)).compose(Right(_))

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

  /** Recursion schemes for types that only have a `Plated[S]`, with no pattern functor:
    * [[UntypedSchemes]].
    */
  val untyped = UntypedSchemes
