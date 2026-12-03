package dev.constructive.eo
package schemes

import cats.{Foldable, Functor, Traverse}

import data.PSVec
import optics.{Fold, ForgetFold, Plated, Unfold}

/** How a recursive type `S` splits into one layer of its pattern functor `F` and back. `F` is `S`
  * with each recursive position replaced by a type parameter:
  * {{{
  * enum Bin:      case Leaf(n: Int);  case Node(l: Bin, r: Bin)
  * enum BinF[+A]: case LeafF(n: Int); case NodeF(l: A, r: A)
  * }}}
  * Both members are optics: [[project]] is a `Fold` reading a node's layer (`S => F[S]`), [[embed]]
  * an `Unfold` building a node from a layer (`F[S] => S`) — the same shapes as the coalgebras and
  * algebras [[TypedSchemes]] takes. Build one with `Basis(project = …, embed = …)`.
  *
  * Laws (`eo-schemes-laws`' `BasisLaws`): `embed(project(s)) == s` and `project(embed(fs)) == fs`.
  */
trait Basis[F[_], S]:
  def project: ForgetFold[S, F, S]
  def embed: Unfold[S, S, F]

object Basis:

  /** A [[Basis]] from the two plain functions. */
  def apply[F[_]: Foldable, S](project: S => F[S], embed: F[S] => S): Basis[F, S] =
    val p = Fold.coalgebra(project)
    val e = Unfold.algebra(embed)
    new Basis[F, S]:
      val project: ForgetFold[S, F, S] = p
      val embed: Unfold[S, S, F] = e

  /** The `Plated[S]` a basis implies: the children are the recursive slots of `project(s)`, in
    * `Traverse` order. Unlocks core's `Plated.transform` / `rewrite` / `universe` and main's
    * untyped `Schemes.cata` for any type with a basis.
    */
  def plated[F[_], S](using B: Basis[F, S], F: Traverse[F]): Plated[S] =
    Plated.fromChildrenVec(
      s => PSVec.from(B.project.read(s)),
      (parent, kids) => B.embed.embed(refill(B.project.read(parent), kids)),
    )

  /** `fa` with its slots replaced, in order, by `kids` (same arity). */
  private[schemes] def refill[F[_], A, B](fa: F[A], kids: PSVec[B])(using F: Functor[F]): F[B] =
    var i = -1
    F.map(fa) { _ =>
      i += 1
      kids(i)
    }
