package dev.constructive.eo
package schemes

import cats.Traverse

import optics.{Fold, Unfold}

/** Types declared inside a class instance, as mdoc's wrapper and any spec class declare them: the
  * derived `Basis` / `Traverse` must reach their cases through the instance, not as if they were
  * static. (The derivation once crashed the compiler here: "does not have an outer accessor".)
  */
class NestedTypes:

  object Scope:

    enum Tree:
      case Leaf(n: Int)
      case Node(l: Tree, r: Tree)
      case Empty

    enum TreeF[+A]:
      case LeafF(n: Int) extends TreeF[Nothing]
      case NodeF(l: A, r: A)
      case EmptyF extends TreeF[Nothing]

    object TreeF:
      given Traverse[TreeF] = Basis.traverse
      given basis: Basis[TreeF, Tree] = Basis.derived

    sealed trait Shape

    object Shape:
      final case class Box(inner: List[Shape]) extends Shape
      case object Dot extends Shape

    sealed trait ShapeF[+A]

    object ShapeF:
      final case class BoxF[+A](inner: List[A]) extends ShapeF[A]
      case object DotF extends ShapeF[Nothing]
      given Traverse[ShapeF] = Basis.traverse
      given basis: Basis[ShapeF, Shape] = Basis.derived

    enum Expr[N]:
      case Lit(n: N)
      case Add(l: Expr[N], r: Expr[N])

    enum ExprF[N, +A]:
      case LitF[N](n: N) extends ExprF[N, Nothing]
      case AddF(l: A, r: A)

    object ExprF:
      given [N]: Traverse[[x] =>> ExprF[N, x]] = Basis.traverse
      given basis[N]: Basis[[x] =>> ExprF[N, x], Expr[N]] = Basis.derived

class NestedBasisSuite extends munit.FunSuite:

  private val types = NestedTypes()
  import types.Scope.*
  import types.Scope.TreeF.{EmptyF, LeafF, NodeF}

  test("a basis derived inside a class instance folds and builds") {
    val sum = Schemes.cata[TreeF, Tree, Int](Unfold.algebra {
      case LeafF(n)    => n
      case NodeF(l, r) => l + r
      case EmptyF      => 0
    })
    val grow = Schemes.ana[TreeF, Int, Tree](
      Fold.coalgebra(d =>
        if d < 0 then EmptyF else if d == 0 then LeafF(1) else NodeF(d - 1, d - 1)
      )
    )
    assertEquals(sum.get(grow.reverseGet(3)), 8)
    assertEquals(grow.reverseGet(-1), Tree.Empty)
  }

  test("a sealed trait with a case object, nested in a class instance") {
    val count = Schemes.cata[ShapeF, Shape, Int](Unfold.algebra {
      case ShapeF.BoxF(is) => 1 + is.sum
      case ShapeF.DotF     => 1
    })
    assertEquals(count.get(Shape.Box(List(Shape.Dot, Shape.Box(Nil)))), 3)
  }

  test("a functor with more type parameters, nested in a class instance") {
    val sum = Schemes.cata[[x] =>> ExprF[Int, x], Expr[Int], Int](Unfold.algebra {
      case ExprF.LitF(n)    => n
      case ExprF.AddF(l, r) => l + r
    })
    assertEquals(sum.get(Expr.Add(Expr.Lit(1), Expr.Lit(2))), 3)
  }

  test("two instances keep their own cases") {
    val other = NestedTypes()
    val leaf = other.Scope.Tree.Leaf(5)
    assertEquals(other.Scope.TreeF.basis.project.read(leaf), other.Scope.TreeF.LeafF(5))
  }
