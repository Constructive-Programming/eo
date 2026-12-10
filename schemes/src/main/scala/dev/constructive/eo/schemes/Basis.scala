package dev.constructive.eo
package schemes

import cats.{Foldable, Functor, Traverse}

import data.PSVec
import optics.{Fold, ForgetFold, Iso, Plated, Unfold}

/** How a recursive type `S` splits into one layer of its pattern functor `F` and back. `F` is `S`
  * with each recursive position replaced by a type parameter:
  * {{{
  * enum Bin:      case Leaf(n: Int);  case Node(l: Bin, r: Bin)
  * enum BinF[+A]: case LeafF(n: Int); case NodeF(l: A, r: A)
  * }}}
  * Both members are optics: [[project]] is a `Fold` reading a node's layer (`S => F[S]`), [[embed]]
  * an `Unfold` building a node from a layer (`F[S] => S`) — the same shapes as the coalgebras and
  * algebras [[Schemes]] takes. Build one with `Basis(project = …, embed = …)`, and put the given in
  * `F`'s companion: a scheme then finds it from the algebra's type alone.
  *
  * Laws (`eo-schemes-laws`' `BasisLaws`): `embed(project(s)) == s`, `project(embed(fs)) == fs`,
  * `projectMap(s, f) == F.map(project(s))(f)` and `embedMap(fa, f) == embed(F.map(fa)(f))`.
  */
trait Basis[F[_], S]:
  def project: ForgetFold[S, F, S]
  def embed: Unfold[S, S, F]

  /** `s`'s layer with `f` applied to each child — what every fold builds per node. The default
    * projects, then maps: two layers. Override it to build the one mapped layer straight from `s`
    * (`case Node(l, r) => NodeF(f(l), f(r))`), which halves a fold's allocation.
    */
  def projectMap[A](s: S, f: S => A)(using F: Functor[F]): F[A] = F.map(project.read(s))(f)

  /** The node built from `fa` with `f` applied to each child — what every build makes per node. The
    * default maps, then embeds: a layer and a node. Override it to build the node straight from
    * `fa` (`case NodeF(l, r) => Node(f(l), f(r))`), which saves a build its mapped layer.
    */
  def embedMap[A](fa: F[A], f: A => S)(using F: Functor[F]): S = embed.embed(F.map(fa)(f))

  /** The basis as one optic: the iso `S ≅ F[S]` that [[project]] (the read half) and [[embed]] (the
    * build half) form, lawful by `BasisLaws`' round trips. Composing it with a prism on one of
    * `F`'s cases gives a constructor prism on `S` for free:
    * `basis.iso.andThen(prism[TreeF[Tree], NodeF[Tree]])` is `Tree ⇀ NodeF[Tree]`.
    *
    * A method, not a parent type: a `Basis` given that were itself an `Iso` would be found by the
    * capability extensions (`s.get[F[S]]`) wherever the basis is in scope.
    */
  def iso: Iso[S, F[S]] = Iso[S, S, F[S], F[S]](project.read(_), embed.embed(_))

/** Constructors for [[Basis]]: [[Basis.apply]] builds one from `project` / `embed` functions, and
  * [[Basis.plated]] derives the `Plated[S]` a basis implies.
  */
object Basis:

  /** A [[Basis]] from the two plain functions. */
  def apply[F[_]: Foldable, S](project: S => F[S], embed: F[S] => S): Basis[F, S] =
    val p = Fold.coalgebra(project)
    val e = Unfold.algebra(embed)
    new Basis[F, S]:
      val project: ForgetFold[S, F, S] = p
      val embed: Unfold[S, S, F] = e

  /** The `Plated[S]` a basis implies: the children are the recursive slots of `project(s)`, in
    * `Traverse` order. Unlocks core's `Plated.transform` / `rewrite` / `universe` and
    * `Schemes.untyped` for any type with a basis.
    */
  def plated[F[_], S](using B: Basis[F, S], F: Traverse[F]): Plated[S] =
    Plated.fromChildrenVec(
      s => PSVec.from(B.project.read(s)),
      (parent, children) => B.embed.embed(refill(B.project.read(parent), children)),
    )

  /** `fa` with its slots replaced, in order, by `children` (same arity). */
  private[schemes] def refill[F[_], A, B](fa: F[A], children: PSVec[B])(using F: Functor[F]): F[B] =
    var i = -1
    F.map(fa) { _ =>
      i += 1
      children(i)
    }
