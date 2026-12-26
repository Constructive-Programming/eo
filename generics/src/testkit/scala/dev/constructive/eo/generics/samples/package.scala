package dev.constructive.eo
package generics

import org.scalacheck.{Arbitrary, Gen}

/** Top-level test fixtures used by [[dev.constructive.eo.generics.GenericsSuite]].
  *
  * The ADTs here are intentionally NOT defined inside the spec class. Hearth's
  * `CaseClass.construct` emits `new T(...)` rather than `s.copy(...)` (so it can handle Scala 3
  * enum cases that lack a `.copy`), but `new InnerClass(...)` from a macro splice loses its
  * outer-accessor wiring and crashes the back-end with "missing outer accessor in class
  * GenericsSuite". Hoisting these fixtures to a top-level package sidesteps that entirely.
  */
package object samples:

  // Plain product type for Lens tests.
  final case class Person(name: String, age: Int)

  object Person:

    given Arbitrary[Person] =
      Arbitrary(for
        n <- Gen.alphaNumStr
        a <- Gen.choose(-1000, 1000)
      yield Person(n, a))

  // Scala 3 enum (sum) with parameterised cases for Prism tests.
  enum Shape:
    case Circle(radius: Double)
    case Square(side: Double)
    case Triangle(base: Double, height: Double)

  object Shape:

    given Arbitrary[Shape] =
      Arbitrary(
        Gen.oneOf(
          Gen.posNum[Double].map(Circle(_)),
          Gen.posNum[Double].map(Square(_)),
          Gen.zip(Gen.posNum[Double], Gen.posNum[Double]).map((b, h) => Triangle(b, h)),
        )
      )

  // Recursive parameterised ADT used to exercise that the macros
  // cope with `Tree[N]`-shaped types -- both the `Branch` constructor
  // (whose field type is the recursive `Tree[N]`) and the `Tree[Int]`
  // -> `Leaf[Int]` Prism.
  enum Tree[+N]:
    case Leaf(value: N)
    case Branch(left: Tree[N], right: Tree[N])

  // A recursive ADT with >=3 fields on one branch, so multi-field
  // Lens derivation can be exercised on a recursive shape with
  // partial cover (2-of-3).
  enum LTree[+N]:
    case LLeaf(value: N)
    case LBranch(left: LTree[N], middle: N, right: LTree[N])

  // 4-field case class for the N-field (>= 3) Lens derivation. The
  // macro must synthesise an `XA = T1 *: T2 *: T3 *: EmptyTuple`
  // complement and round-trip it through `_.apply(i).asInstanceOf[t]`
  // at combine time.
  final case class Employee(
      id: Long,
      name: String,
      salary: Double,
      department: String,
  )

  object Employee:

    given Arbitrary[Employee] =
      Arbitrary(for
        i <- Gen.choose(1L, 1_000_000L)
        n <- Gen.alphaNumStr
        s <- Gen.choose(0.0, 500_000.0)
        d <- Gen.alphaStr
      yield Employee(i, n, s, d))

  // Scala 3 untagged union (OrType) of two case classes, plus a wrapper whose
  // field is that union. Exercises `prism[Ping | Pong, Ping]` on case-class
  // members (the spec's other union test uses primitives) and the
  // lens-into-union-field ∘ prism-into-branch composition, which must
  // upgrade the carrier to an Optional/Affine (issue #37).
  final case class Ping(seq: Int)
  final case class Pong(label: String)

  final case class Beacon(id: String, payload: Ping | Pong)

  // Non-case-class with a `count` accessor, for exercising the
  // `CaseClass.parse` rejection branch of the varargs macro.
  class NotACaseClass(val count: Int)

  // Case class exposing a derived non-primary-constructor member
  // `bogus`. A selector `_.bogus` type-checks fine (it's a plain
  // method on `Widget`), so the macro reaches its known-fields
  // check and produces the "not a field" diagnostic.
  final case class Widget(name: String, size: Int):
    def bogus: Int = size + 1

  // Wrapper around `NotACaseClass` so MacroErrorSpec can exercise
  // nested-path rejection: `_.inner.count` is a two-step selector.
  final case class NestedWrapper(inner: NotACaseClass)

  // Three levels of case classes, one of them generic, for nested selectors.
  final case class Zip(code: Int, area: String)
  final case class Place[Z](street: String, zip: Z)
  final case class Resident(name: String, place: Place[Zip], nickname: Option[Zip])

  object Resident:

    given Arbitrary[Zip] =
      Arbitrary(Gen.zip(Gen.choose(0, 99999), Gen.alphaStr).map(Zip(_, _)))

    given Arbitrary[Resident] =
      Arbitrary(for
        n <- Gen.alphaStr
        s <- Gen.alphaStr
        z <- Arbitrary.arbitrary[Zip]
        o <- Gen.option(Arbitrary.arbitrary[Zip])
      yield Resident(n, Place(s, z), o))

  // Container-children recursive ADT (Option + List + Vector) for `plate[Rose]`.
  final case class Rose(
      label: Int,
      lead: Option[Rose],
      children: List[Rose],
      extra: Vector[Rose],
  )

  // O'Connor's (2011, §1 / §5.1) mutually recursive statement/expression AST.
  final case class Var(name: String)

  enum Typ:
    case TInt, TFloat

  enum Stm:
    case SDecl(t: Typ, v: Var)
    case SAss(v: Var, e: Expr)
    case SBlock(ss: List[Stm])
    case SReturn(e: Expr)

  enum Expr:
    case EStm(s: Stm)
    case EAdd(e1: Expr, e2: Expr)
    case EVar(v: Var)
    case EInt(i: Int)

  type Lang = Stm | Expr | Var | Typ

  // Issues #169 / #170 / #172: children through nested containers and holder records.
  sealed trait PlateT
  final case class PlateLeaf(n: Int) extends PlateT
  final case class PlateMany(args: List[PlateT]) extends PlateT
  final case class PlateMaybe(arg: Option[PlateT]) extends PlateT
  final case class PlateOpt(args: Option[List[PlateT]]) extends PlateT
  final case class PlateNested(args: List[List[PlateT]]) extends PlateT
  final case class PlateSel(args: List[PlateT]) // a holder record, not a PlateT
  final case class PlateCall(sel: PlateSel) extends PlateT
  final case class PlatePair(head: PlateT, tail: List[PlateT]) extends PlateT

  /** Nested containers under an `Array` (compared by contents: the laws use `==`). */
  final case class PlateArr(rows: Array[List[PlateT]]) extends PlateT:

    override def equals(other: Any): Boolean = other match
      case PlateArr(o) => rows.length == o.length && rows.indices.forall(i => rows(i) == o(i))
      case _           => false

    override def hashCode: Int = rows.toList.hashCode

  /** Nested containers under a `Traverse` container. */
  final case class PlateChain(xs: cats.data.Chain[Option[PlateT]]) extends PlateT

  /** A holder record of several parts: a direct child, a nested `Vector[Option[_]]`, a non-child.
    */
  final case class PlateBinding(name: String, value: PlateT, alts: Vector[Option[PlateT]])
  final case class PlateBind(b: PlateBinding, body: PlateT) extends PlateT

  object PlateT:
    /** Every `PlateT` case, nested to a depth bounded by the generator size. */
    given Arbitrary[PlateT] = Arbitrary(Gen.sized(n => gen(math.min(n, 4))))

    private def gen(depth: Int): Gen[PlateT] =
      val leaf = Gen.choose(0, 9).map(PlateLeaf(_))
      if depth <= 0 then leaf
      else
        val sub = Gen.lzy(gen(depth - 1))
        val subs = Gen.choose(0, 3).flatMap(Gen.listOfN(_, sub))
        val opt = Gen.option(sub)
        Gen.oneOf(
          leaf,
          subs.map(PlateMany(_)),
          opt.map(PlateMaybe(_)),
          Gen.option(subs).map(PlateOpt(_)),
          Gen.choose(0, 2).flatMap(Gen.listOfN(_, subs)).map(PlateNested(_)),
          subs.map(xs => PlateCall(PlateSel(xs))),
          Gen.zip(sub, subs).map(PlatePair(_, _)),
          Gen.choose(0, 2).flatMap(Gen.listOfN(_, subs)).map(rs => PlateArr(rs.toArray)),
          Gen
            .choose(0, 3)
            .flatMap(Gen.listOfN(_, opt))
            .map(os => PlateChain(cats.data.Chain.fromSeq(os))),
          for
            v <- sub
            alts <- Gen.choose(0, 2).flatMap(Gen.listOfN(_, opt))
            body <- sub
          yield PlateBind(PlateBinding("x", v, alts.toVector), body),
        )

  // Issue #228: a parameter list after the first.
  final case class Info(note: String)
  final case class Noted(a: Int, b: Int)(using val info: Info)
  final case class NotedBox(noted: Noted, size: Int)(val tag: Info)

  final case class Opaque(a: Int, next: Option[Opaque])(info: Info):
    def note: String = info.note

  final case class Bounded[A: Ordering](a: A, b: Int):
    def max(that: A): A = Ordering[A].max(a, that)

  enum NotedTree:
    case Leaf(n: Int)
    case Node(kids: List[NotedTree])(using val info: Info)

  // Issue #171: an inferred-type `val` in the case class's own companion. Compiling this is the
  // regression test (the macro used to force the companion and fail with a CyclicReference).
  final case class CompanionLens(a: Int, b: String)

  object CompanionLens:
    val a = lens[CompanionLens](_.a)
    val ab = lens[CompanionLens](_.a, _.b)

  // A type alias of a case class, plain and applied: `lens[Alias](...)` must read the aliased
  // class's fields (the macro used to read the alias symbol's, which has none).
  final case class Box[A, B](first: A, second: B, third: Int)
  type PersonAlias = Person
  type Box2 = Box[Int, String]
  type RoseAlias = Rose
