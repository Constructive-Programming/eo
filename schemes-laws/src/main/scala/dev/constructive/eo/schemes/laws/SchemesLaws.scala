package dev.constructive.eo
package schemes
package laws

import cats.{Id, Traverse}

import optics.{Fold, ForgetFold, Review, Unfold}
import Schemes.*

/** Laws for [[Schemes]] over one algebra and one coalgebra.
  *
  *   - '''hylo fusion''': `hylo(coalg, alg)` computes what `cata(alg)` computes on the tree
  *     `ana(coalg)` builds.
  *   - '''degeneration''': each richer scheme, given an algebra or coalgebra that ignores the extra
  *     it is offered, is the plain scheme — `para` ignoring the subtrees, `zygo` ignoring the
  *     helper fold, `histo` reading only the children's heads and `cataM[Id]` are `cata`; `apo`
  *     always `Right` and `futu` always `Pure` are `ana`; `elgot` always `Right` is `hylo`.
  *   - '''effects''': every `…M` scheme run in `Id` is its pure twin.
  *
  * Compared with `==`, so `S` and `A` need structural equality.
  *
  * These laws check the unfused engines. `cata`, `ana` and `hylo` are written here with `F` a type
  * parameter, so the macro cannot read `F`'s cases and they run `cataRun` / `anaRun` / `hyloRun`
  * (over a derived basis, its own loops) even where your call sites are fused. To check the fused
  * code your call sites get, compare each fused scheme at your concrete `F` with the same scheme
  * over a basis that was not derived (`Basis(b.project.read, b.embed.embed)`), which never fuses.
  */
trait SchemesLaws[F[_], Seed, S, A](using val B: Basis[F, S], val F: Traverse[F]):

  /** The algebra under test. */
  def alg: Unfold[A, A, F]

  /** The coalgebra under test; it must terminate on every generated seed. */
  def coalg: ForgetFold[Seed, F, Seed]

  def hyloFusion(seed: Seed): Boolean =
    hylo(coalg, alg).get(seed) == cata(alg).get(ana(coalg).reverseGet(seed))

  def paraIgnoringSubtrees(s: S): Boolean =
    para(paraAlg).get(s) == cata(alg).get(s)

  def zygoIgnoringAux(s: S): Boolean =
    zygo(alg, alg.andThen(Review[A, (A, A)](_._2))).get(s) == cata(alg).get(s)

  def histoReadingHeads(s: S): Boolean =
    histo(histoAlg).get(s) == cata(alg).get(s)

  def cataMOverId(s: S): Boolean =
    cataM[Id, F, S, A](alg).get(s) == cata(alg).get(s)

  def paraMOverId(s: S): Boolean =
    paraM[Id, F, S, A](paraAlg).get(s) == para(paraAlg).get(s)

  def histoMOverId(s: S): Boolean =
    histoM[Id, F, S, A](histoAlg).get(s) == histo(histoAlg).get(s)

  def hyloMOverId(seed: Seed): Boolean =
    hyloM[Id, F, Seed, A](coalg.read, alg).get(seed) == hylo(coalg, alg).get(seed)

  def elgotMOverId(seed: Seed): Boolean =
    elgotM[Id, F, Seed, A](a => Right(coalg.read(a)), alg).get(seed) == hylo(coalg, alg).get(seed)

  def anaMOverId(seed: Seed): Boolean =
    anaM[Id, F, Seed, S](coalg.read).reverseGet(seed) == built(seed)

  def apoMOverId(seed: Seed): Boolean =
    apoM[Id, F, Seed, S](eachChild(Right[S, Seed](_)).read).reverseGet(seed) == built(seed)

  def futuMOverId(seed: Seed): Boolean =
    futuM[Id, F, Seed, S](eachChild(Coattr.Pure[F, Seed](_)).read).reverseGet(seed) == built(seed)

  def apoAlwaysRight(seed: Seed): Boolean =
    apo(eachChild(Right[S, Seed](_))).reverseGet(seed) == built(seed)

  def futuAlwaysPure(seed: Seed): Boolean =
    futu(eachChild(Coattr.Pure[F, Seed](_))).reverseGet(seed) == built(seed)

  def elgotAlwaysRight(seed: Seed): Boolean =
    elgot[F, Seed, A](a => Right(coalg.read(a)), alg).get(seed) == hylo(coalg, alg).get(seed)

  private def paraAlg = alg.andThen(Review[A, (S, A)](_._2))
  private def histoAlg = alg.andThen(Review[A, Attr[F, A]](_.head))
  private def built(seed: Seed): S = ana(coalg).reverseGet(seed)

  /** [[coalg]] with `f` applied to each child seed. */
  private def eachChild[C](f: Seed => C): ForgetFold[Seed, F, C] =
    Fold.coalgebra(a => F.map(coalg.read(a))(f))
