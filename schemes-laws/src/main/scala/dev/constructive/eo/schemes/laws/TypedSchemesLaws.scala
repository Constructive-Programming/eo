package dev.constructive.eo
package schemes
package laws

import cats.{Id, Traverse}

import optics.{Fold, ForgetFold, Review, Unfold}
import TypedSchemes.*

/** Laws for [[TypedSchemes]] over one algebra and one coalgebra.
  *
  *   - '''hylo fusion''': `hylo(coalg, alg)` computes what `cata(alg)` computes on the tree
  *     `ana(coalg)` builds.
  *   - '''degeneration''': each richer scheme, given an algebra or coalgebra that ignores the extra
  *     it is offered, is the plain scheme — `para` ignoring the subtrees, `zygo` ignoring the
  *     helper fold, `histo` reading only the children's heads and `cataM[Id]` are `cata`; `apo`
  *     always `Right` and `futu` always `Pure` are `ana`; `elgot` always `Right` is `hylo`.
  *
  * Compared with `==`, so `S` and `A` need structural equality.
  */
trait TypedSchemesLaws[F[_], Seed, S, A](using val B: Basis[F, S], val F: Traverse[F]):

  /** The algebra under test. */
  def alg: Unfold[A, A, F]

  /** The coalgebra under test; it must terminate on every generated seed. */
  def coalg: ForgetFold[Seed, F, Seed]

  def hyloFusion(seed: Seed): Boolean =
    hylo(coalg, alg).get(seed) == cata(alg).get(ana(coalg).reverseGet(seed))

  def paraIgnoringSubtrees(s: S): Boolean =
    para(alg.andThen(Review[A, (S, A)](_._2))).get(s) == cata(alg).get(s)

  def zygoIgnoringAux(s: S): Boolean =
    zygo(alg, alg.andThen(Review[A, (A, A)](_._2))).get(s) == cata(alg).get(s)

  def histoReadingHeads(s: S): Boolean =
    histo(alg.andThen(Review[A, Attr[F, A]](_.head))).get(s) == cata(alg).get(s)

  def cataMOverId(s: S): Boolean =
    cataM[Id, F, S, A](alg).get(s) == cata(alg).get(s)

  def apoAlwaysRight(seed: Seed): Boolean =
    apo(eachChild(Right[S, Seed](_))).reverseGet(seed) == ana(coalg).reverseGet(seed)

  def futuAlwaysPure(seed: Seed): Boolean =
    futu(eachChild(Coattr.Pure[F, Seed](_))).reverseGet(seed) == ana(coalg).reverseGet(seed)

  def elgotAlwaysRight(seed: Seed): Boolean =
    elgot[F, Seed, A](a => Right(coalg.read(a)), alg).get(seed) == hylo(coalg, alg).get(seed)

  /** [[coalg]] with `f` applied to each child seed. */
  private def eachChild[C](f: Seed => C): ForgetFold[Seed, F, C] =
    Fold.coalgebra(a => F.map(coalg.read(a))(f))
