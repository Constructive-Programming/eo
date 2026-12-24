package dev.constructive.eo
package schemes

import cats.Traverse

import optics.{Fold, Unfold}
import samples.{Poly, PolyF, Tm, TmF}
import samples.TmF.*

/** What the laws suites cannot show about [[Basis.derived]] and [[Basis.traverse]]: the schemes run
  * on a derived basis, `Basis#prism` focuses one case, and a pattern functor that does not mirror
  * its type is a compile error naming the field.
  */
class DerivedBasisSuite extends munit.FunSuite:

  private val call = Tm.Call("f", List(Tm.Num(1), Tm.Neg(Tm.Num(2))))
  private val maybe = Tm.Maybe(Some(Tm.Zero))
  private val term = Tm.Add(call, maybe)

  private val sum = Schemes.cata[TmF, Tm, Int](Unfold.algebra {
    case NumF(n)           => n
    case NegF(t)           => -t
    case AddF(l, r)        => l + r
    case CallF(_, as)      => as.sum
    case MaybeF(t)         => t.getOrElse(0)
    case BlockF(ss)        => ss.flatten.sum
    case AttemptF(r)       => r.getOrElse(100)
    case TaggedF((tag, t)) => tag * t
    case ZeroF             => 0
  })

  test("cata over a derived basis visits List and Option children") {
    assertEquals(sum.get(term), -1)
  }

  test("children nested in containers, and in containers of two arguments, are visited") {
    val block = Tm.Block(List(Some(Tm.Num(1)), None, Some(Tm.Attempt(Right(Tm.Num(2))))))
    assertEquals(sum.get(block), 3)
    assertEquals(sum.get(Tm.Attempt(Left("no"))), 100)
    assertEquals(sum.get(Tm.Tagged((3, Tm.Neg(Tm.Num(2))))), -6)
  }

  test("a functor with a type parameter of its own derives, through `[x] =>> PolyF[N, x]`") {
    val labels = Schemes.cata[[x] =>> PolyF[String, x], Poly[String], String](Unfold.algebra {
      case PolyF.LitF(s)    => s
      case PolyF.AddF(l, r) => l + r
      case PolyF.SeqF(xs)   => xs.mkString("[", ",", "]")
    })
    assertEquals(
      labels.get(Poly.Add(Poly.Lit("a"), Poly.Seq(Vector(Poly.Lit("b"), Poly.Lit("c"))))),
      "a[b,c]"
    )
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

  test("a type alias of a case class derives its basis and folds like the class") {
    // ChainF's companion holds the Basis for Chain; ChainAlias is the same type, so the alias's own
    // derivation is checked through compileErrors (a second given would be ambiguous).
    assertEquals(compileErrors("Basis.derived[ChainF, ChainAlias]"), "")
    val chain: ChainAlias = Chain(Some(Chain(None, 2)), 1)
    assertEquals(
      Schemes
        .cata[ChainF, ChainAlias, Int](Unfold.algebra(c => c.n + c.next.getOrElse(0)))
        .get(chain),
      3
    )
  }

  test("a layer carries the parameters of a later list over (issue #228)") {
    val doc = Doc.Sect(List(Doc.Text("a"), Doc.Text("b")))(using Label("top"))
    val upper = Schemes.cata[DocF, Doc, Doc](Unfold.algebra {
      case DocF.TextF(s)        => Doc.Text(s.toUpperCase)
      case s @ DocF.SectF(docs) => Doc.Sect(docs)(using s.label)
    })
    DocF.basis.embed.embed(DocF.basis.project.read(doc)) match
      case s: Doc.Sect => assertEquals(s.label, Label("top"))
      case other       => fail(s"unexpected $other")
    upper.get(doc) match
      case s @ Doc.Sect(docs) =>
        assertEquals((docs, s.label), (List(Doc.Text("A"), Doc.Text("B")), Label("top")))
      case other => fail(s"unexpected $other")
    val built = Schemes.ana[DocF, Int, Doc](Fold.coalgebra { n =>
      if n == 0 then DocF.TextF("z") else DocF.SectF(List(n - 1))(using Label(s"$n"))
    })
    built.reverseGet(2) match
      case s @ Doc.Sect(List(t @ Doc.Sect(List(Doc.Text("z"))))) =>
        assertEquals((s.label, t.label), (Label("2"), Label("1")))
      case other => fail(s"unexpected $other")
    Traverse[DocF].map(DocF.SectF(List(1, 2))(using Label("top")))(_ + 1) match
      case s @ DocF.SectF(ns) => assertEquals((ns, s.label), (List(2, 3), Label("top")))
      case other              => fail(s"unexpected $other")
  }

  test("a fused scheme builds no layer of a case with a later list (issue #228)") {
    given Label = Label("x")
    val alg = Schemes.cata[TallyF, Tally, Int](Unfold.algebra {
      case TallyF.End(n)    => n
      case TallyF.Two(l, r) => l + r
    })
    val build = Schemes.ana[TallyF, Int, Tally](Fold.coalgebra { n =>
      if n == 0 then TallyF.End(1) else TallyF.Two(n - 1, n - 1)
    })
    val both = Schemes.hylo[TallyF, Int, Int](
      Fold.coalgebra(n => if n == 0 then TallyF.End(1) else TallyF.Two(n - 1, n - 1)),
      Unfold.algebra {
        case TallyF.End(n)    => n
        case TallyF.Two(l, r) => l + r
      },
    )
    val before = TallyF.built
    val tree = build.reverseGet(4)
    assertEquals((alg.get(tree), both.get(4)), (16, 16))
    assertEquals(TallyF.built - before, 0)
    // the counter does count: a layer read through the basis is built
    val _ = TallyF.basis.project.read(tree)
    assertEquals(TallyF.built - before, 1)
  }

  test("a later parameter that is not a val is a compile error naming it") {
    val errors = compileErrors("Basis.traverse[HiddenF]")
    assert(errors.contains("parameter 'tag' of HiddenF is not a `val`"), errors)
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
    assert(compileErrors("Basis.traverse[BothF]").contains("a field must be A"))
  }

final case class Label(name: String)

enum Doc:
  case Text(s: String)
  case Sect(docs: List[Doc])(using val label: Label)

enum DocF[+X]:
  case TextF(s: String) extends DocF[Nothing]
  case SectF(docs: List[X])(using val label: Label)

object DocF:
  given Traverse[DocF] = Basis.traverse
  given basis: Basis[DocF, Doc] = Basis.derived

enum Tally:
  case End(n: Int)
  case Two(l: Tally, r: Tally)(using val label: Label)

/** A functor that counts the layers built of it. */
sealed trait TallyF[+X]

object TallyF:
  var built: Int = 0

  final case class End(n: Int) extends TallyF[Nothing]:
    built += 1

  final case class Two[+X](l: X, r: X)(using val label: Label) extends TallyF[X]:
    built += 1

  given Traverse[TallyF] = Basis.traverse
  given basis: Basis[TallyF, Tally] = Basis.derived

final case class HiddenF[A](a: A)(tag: String):
  def shown: String = tag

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
final case class BothF[A](p: (A, A))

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

type ChainAlias = Chain

final case class ChainF[A](next: Option[A], n: Int)

object ChainF:
  given Traverse[ChainF] = Basis.traverse
  given Basis[ChainF, Chain] = Basis.derived
