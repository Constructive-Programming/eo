package dev.constructive.eo
package schemes

import cats.Traverse

import optics.Unfold
import samples.{Tm, TmF}
import samples.TmF.*

/** What the laws suites cannot show about [[Basis.derived]] and [[Basis.traverse]]: the schemes run
  * on a derived basis, `Basis#prism` focuses one case, and a pattern functor that does not mirror
  * its type is a compile error naming the field.
  */
class DerivedBasisSuite extends munit.FunSuite:

  private val call = Tm.Call("f", List(Tm.Num(1), Tm.Neg(Tm.Num(2))))
  private val maybe = Tm.Maybe(Some(Tm.Zero))
  private val term = Tm.Add(call, maybe)

  test("cata over a derived basis visits List and Option children") {
    val sum = Schemes.cata[TmF, Tm, Int](Unfold.algebra {
      case NumF(n)      => n
      case NegF(t)      => -t
      case AddF(l, r)   => l + r
      case CallF(_, as) => as.sum
      case MaybeF(t)    => t.getOrElse(0)
      case ZeroF        => 0
    })
    assertEquals(sum.get(term), -1)
  }

  test("map leaves a case without children as it is") {
    val num: TmF[Int] = NumF(7)
    assert(Traverse[TmF].map(num)(_ + 1).asInstanceOf[AnyRef] eq num.asInstanceOf[AnyRef])
  }

  test("prism focuses one case of the layer and rebuilds through embed") {
    val add = TmF.basis.prism[AddF[Tm]]
    assertEquals[Option[TmF[Tm]], Option[TmF[Tm]]](add.getOption(term), Some(AddF(call, maybe)))
    assertEquals(add.getOption(Tm.Zero), None)
    assertEquals(add.reverseGet(AddF(Tm.Num(1), Tm.Num(2))), Tm.Add(Tm.Num(1), Tm.Num(2)))
    assertEquals[Option[TmF[Tm]], Option[TmF[Tm]]](
      TmF.basis.prism[NumF].getOption(Tm.Num(3)),
      Some(NumF(3)),
    )
  }

  test("sealed traits with case objects, and a single case class, derive too") {
    val js = Js.Arr(Vector(Js.Null, Js.Obj(List(Js.Null), "t")))
    val jsBasis = summon[Basis[JsF, Js]]
    assertEquals(jsBasis.embed.embed(jsBasis.project.read(js)), js)
    val count = Schemes.cata[JsF, Js, Int](Unfold.algebra {
      case JsF.NullF       => 1
      case JsF.ArrF(items) => items.sum
      case JsF.ObjF(fs, _) => fs.sum
    })
    assertEquals(count.get(js), 2)
    val chain = Chain(Some(Chain(None, 2)), 1)
    assertEquals(
      Schemes.cata[ChainF, Chain, Int](Unfold.algebra(c => c.n + c.next.getOrElse(0))).get(chain),
      3
    )
  }

  test("a case of the type with no case in the functor is a compile error") {
    val errors = compileErrors("Basis.derived[MissingF, Missing]")
    assert(errors.contains("Missing's case B has no case BF (or B)"), errors)
  }

  test("a field whose type does not line up is a compile error naming it") {
    val errors = compileErrors("Basis.derived[MismatchF, Mismatch]")
    assert(errors.contains("field B.n: Int does not match BF.n"), errors)
  }

  test("a field holding A in an unsupported shape is a compile error") {
    assert(compileErrors("Basis.traverse[FnF]").contains("a field must be A, G[A]"))
    assert(compileErrors("Basis.traverse[SetF]").contains("no Traverse["))
  }

enum Missing:
  case A(n: Int)
  case B(m: Missing)

enum MissingF[+X]:
  case AF(n: Int) extends MissingF[Nothing]

object MissingF:
  given Traverse[MissingF] = Basis.traverse

enum Mismatch:
  case B(m: Mismatch, n: Int)

enum MismatchF[+X]:
  case BF(m: X, n: String)

object MismatchF:
  given Traverse[MismatchF] = Basis.traverse

final case class FnF[A](f: Int => A)
final case class SetF[A](s: Set[A])

sealed trait Js

object Js:
  case object Null extends Js
  final case class Arr(items: Vector[Js]) extends Js
  final case class Obj(fields: List[Js], tag: String) extends Js

sealed trait JsF[+A]

object JsF:
  case object NullF extends JsF[Nothing]
  final case class ArrF[A](items: Vector[A]) extends JsF[A]
  final case class ObjF[A](fields: List[A], tag: String) extends JsF[A]

  given Traverse[JsF] = Basis.traverse
  given Basis[JsF, Js] = Basis.derived

final case class Chain(next: Option[Chain], n: Int)

final case class ChainF[A](next: Option[A], n: Int)

object ChainF:
  given Traverse[ChainF] = Basis.traverse
  given Basis[ChainF, Chain] = Basis.derived
