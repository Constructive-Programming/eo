package dev.constructive.eo.schemes

import cats.Eval
import cats.data.{EitherT, IdT, IorT, Kleisli, OptionT, StateT, WriterT}

/** Evidence that `M`'s deferred `flatMap` continuations run on a trampoline instead of inside their
  * caller's frames, so a chain of them does not consume JVM stack. The `…M` schemes keep their
  * on-stack walk for such an `M`; without this evidence a monad that defers `flatMap` into a strict
  * `F`'s frames (`StateT[Either, S, *]`, `Kleisli[Option, R, *]`) would nest one frame block per
  * step, so the walk hands itself to the heap engine instead ([[Engine.OnStackDeferLimit]]).
  *
  * `Eval` and the cats monad transformers over a trampolined `F` are trampolined. The default
  * instance says "not known to be", which is always safe; declare your own if your monad is.
  */
trait Trampolined[M[_]]:

  /** Whether a deferred `M.flatMap` continuation is trampolined. */
  def trampolined: Boolean

object Trampolined extends TrampolinedLowPriority:

  private def of[M[_]](t: Boolean): Trampolined[M] =
    new Trampolined[M]:
      val trampolined = t

  given Trampolined[Eval] = of(true)

  given [F[_], S](using f: Trampolined[F]): Trampolined[StateT[F, S, *]] = of(f.trampolined)

  given [F[_], R](using f: Trampolined[F]): Trampolined[Kleisli[F, R, *]] = of(f.trampolined)

  given [F[_], E](using f: Trampolined[F]): Trampolined[EitherT[F, E, *]] = of(f.trampolined)

  given [F[_]](using f: Trampolined[F]): Trampolined[OptionT[F, *]] = of(f.trampolined)

  given [F[_], L](using f: Trampolined[F]): Trampolined[WriterT[F, L, *]] = of(f.trampolined)

  given [F[_], L](using f: Trampolined[F]): Trampolined[IorT[F, L, *]] = of(f.trampolined)

  given [F[_]](using f: Trampolined[F]): Trampolined[IdT[F, *]] = of(f.trampolined)

/** The default: an `M` not known to trampoline. Safe, because the on-stack walk hands itself to the
  * heap engine once its deferred continuations would nest.
  */
trait TrampolinedLowPriority:

  given [M[_]]: Trampolined[M] =
    new Trampolined[M]:
      val trampolined = false
