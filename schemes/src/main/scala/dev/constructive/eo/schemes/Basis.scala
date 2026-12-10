package dev.constructive.eo
package schemes

import scala.annotation.implicitNotFound
import scala.reflect.TypeTest

import cats.{Foldable, Functor, Traverse}

import data.PSVec
import optics.{Children, Fold, ForgetFold, Iso, MendTearPrism, Plated, Prism, Unfold}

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
@implicitNotFound(
  "No Basis[${F}, ${S}] in scope: declare one in the pattern functor's companion " +
    "(`given Basis[${F}, ${S}] = Basis.derived`). A type that has only a Plated[${S}] (the 1.x " +
    "schemes) runs Schemes.untyped.cata / ana / hylo instead."
)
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

  /** The prism from `S` onto one case `C` of its layer: `TermF.basis.prism[AddF[Term]]` is
    * `Term ⇀ AddF[Term]`, the same optic as `iso.andThen(prism[TermF[Term], AddF[Term]])` built in
    * one step. A hit is the projected layer itself; a miss returns `s` unchanged.
    */
  def prism[C <: F[S]](using C: TypeTest[F[S], C]): MendTearPrism[S, S, C, C] =
    Prism[S, C](
      s =>
        val fs = project.read(s)
        fs match
          case C(c) => Right(c)
          case _    => Left(s)
      ,
      embed.embed(_),
    )

/** Constructors for [[Basis]]: [[Basis.apply]] builds one from `project` / `embed` functions,
  * [[Basis.derived]] and [[Basis.traverse]] write a basis and its functor's `Traverse` for you, and
  * [[Basis.plated]] derives the `Plated[S]` a basis implies.
  */
object Basis:

  /** The `Basis[F, S]` between a recursive type and the pattern functor you declared for it,
    * written by a macro:
    * {{{
    * enum Term:      case Num(n: Int);  case Add(l: Term, r: Term)
    * enum TermF[+A]: case NumF(n: Int); case AddF(l: A, r: A)
    *
    * object TermF:
    *   given Traverse[TermF] = Basis.traverse
    *   given basis: Basis[TermF, Term] = Basis.derived
    * }}}
    * Each case of `S` pairs with the case of `F` named the same plus `F` (`Add` with `AddF`), or
    * named the same. Paired cases have the same fields in the same order: where `S` has an `S`, `F`
    * has `A`; where `S` builds on `S` with type constructors that each have a `Traverse`
    * (`List[S]`, `List[Option[S]]`, `Either[String, S]`, `(Int, S)`), `F` has the same type with
    * `A` for `S`; every other field has the same type in both. A mismatch is a compile error naming
    * the field. A functor with more type parameters is derived at one of them:
    * `given [N]: Basis[[x] =>> ExprF[N, x], Expr[N]] = Basis.derived`.
    *
    * The macro writes a class like a hand-written instance: `projectMap` and `embedMap` come fused,
    * so a fold builds one layer per node and a build one node, with no function object in between.
    * It also carries its own recursive fold and build loops, which every fold and build of
    * [[Schemes]] over it runs, and [[Schemes.cata]] / [[Schemes.ana]] fuse at the call site only
    * over a derived basis. Needs `F`'s `Foldable` (the derived `Traverse` serves).
    */
  inline def derived[F[_], S](using F: Foldable[F]): Basis[F, S] = ${ BasisMacro.basis[F, S]('F) }

  /** The `Traverse[F]` of a pattern functor, written by a macro. A field of type `A` is a child; a
    * field that builds on `A` with type constructors (`List[Option[A]]`, `Either[E, A]`) holds
    * children through their `Traverse` instances, composed, and any other field is carried over
    * unchanged; a case with no children is returned as is by `map`. Children are visited in field
    * order.
    */
  inline def traverse[F[_]]: Traverse[F] = ${ BasisMacro.traverse[F] }

  /** A [[Basis]] from the two plain functions. */
  def apply[F[_]: Foldable, S](project: S => F[S], embed: F[S] => S): Basis[F, S] =
    val p = Fold.coalgebra(project)
    val e = Unfold.algebra(embed)
    new Basis[F, S]:
      val project: ForgetFold[S, F, S] = p
      val embed: Unfold[S, S, F] = e

  /** The `Plated[S]` a basis implies: the children are the recursive slots of `project(s)`, in
    * `Traverse` order. Unlocks core's `Plated.transform` / `rewrite` / `universe` and
    * `Schemes.untyped` for any type with a basis. `mapChildren`, what `Plated.transform` recurses
    * through, projects a node once: `embed(projectMap(s, g))`.
    */
  def plated[F[_], S](using B: Basis[F, S], F: Traverse[F]): Plated[S] =
    /** `parent` with its children replaced by `next()`'s results, in `Traverse` order as they were
      * listed: not by `embedMap`, whose order on a derived basis is its fields'.
      */
    def rebuilt(parent: S, next: () => Any): S =
      B.embed.embed(F.map(B.project.read(parent))(_ => next().asInstanceOf[S]))
    Plated.fromChildren[S](
      s => Children.fromTraverse(B.project.read(s)),
      (parent, kids) => rebuilt(parent, kids.iterator.next),
      (s, g) => B.embed.embed(B.projectMap(s, g)),
      (parent, kids) => rebuilt(parent, kids.iterator.next),
      s => PSVec.from(B.project.read(s)).unsafeShareableArray,
    )
