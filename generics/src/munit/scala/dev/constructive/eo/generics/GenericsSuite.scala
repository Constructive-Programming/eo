package dev.constructive.eo
package generics

import scala.language.implicitConversions

import cats.data.Chain
import dev.constructive.eo.generics.samples.{
  Beacon,
  Box,
  Box2,
  CompanionLens,
  Employee,
  Expr,
  Info,
  LTree,
  Lang,
  Noted,
  NotedBox,
  NotedTree,
  Person,
  PersonAlias,
  Ping,
  Place,
  PlateArr,
  PlateBind,
  PlateBinding,
  PlateCall,
  PlateChain,
  PlateLeaf,
  PlateMany,
  PlateMaybe,
  PlateNested,
  PlateOpt,
  PlatePair,
  PlateSel,
  PlateT,
  Pong,
  Resident,
  Rose,
  RoseAlias,
  Shape,
  Stm,
  Tree,
  Typ,
  Var,
  Zip
}
import dev.constructive.eo.laws.PlatedLaws
import dev.constructive.eo.laws.discipline.PlatedTests
import dev.constructive.eo.optics.Optic.*
import org.scalacheck.Prop.forAll

/** Behavioural specs for macro-derived Lens and Prism.
  *
  * '''2026-04-25 consolidation.''' 50 → 13 named blocks, organised as one composite block per macro
  * shape. Each block exercises every law for that shape in a single Result. Discipline-equivalent
  * law coverage preserved per the consolidation contract.
  */
class GenericsSuite extends munit.DisciplineSuite:

  // ---------- Product-type Lens derivation ----------

  val ageL = lens[Person](_.age)
  val nameL = lens[Person](_.name)

  // covers: derived single-field Lens has the correct getter (forAll over Person),
  //   set-get law, get-set law, set-set law, modify matches replace ∘ get;
  //   .place overwrites focus, .transfer lifts a C => A, .transfer is curried place ∘ f
  property("derived single-field Lens (Person.age, Person.name): all laws + place/transfer") {
    forAll { (p: Person, a: Int, a1: Int, a2: Int, s: String, d: Double) =>
      val getOk = ageL.get(p) == p.age && nameL.get(p) == p.name
      val setGet = ageL.get(ageL.replace(a)(p)) == a && nameL.get(nameL.replace(s)(p)) == s
      val getSet = ageL.replace(ageL.get(p))(p) == p && nameL.replace(nameL.get(p))(p) == p
      val setSet = ageL.replace(a2)(ageL.replace(a1)(p)) == ageL.replace(a2)(p)
      val modify = ageL.modify(_ + 1)(p) == ageL.replace(ageL.get(p) + 1)(p)
      val placeOk = ageL.place(a)(p) == Person(p.name, a) &&
        nameL.place("Bob")(p) == Person("Bob", p.age)
      val transferToInt = ageL.transfer((x: Double) => x.toInt)(p)(d) == Person(p.name, d.toInt)
      val transferCurried = ageL.transfer((x: Int) => x + 1)(p)(a) == ageL.place(a + 1)(p)
      getOk && setGet && getSet && setSet && modify && placeOk && transferToInt && transferCurried
    }
  }

  // ---------- Nested selector ----------

  val residentStreet = lens[Resident](_.place.street)
  val residentCode = lens[Resident](_.place.zip.code)

  property("nested selector (Resident.place.zip.code): lens laws, same as the chain of lenses") {
    val chain = lens[Resident](_.place)
      .andThen(lens[Place[Zip]](_.zip))
      .andThen(lens[Zip](_.code))
    forAll { (r: Resident, a: Int, b: Int, street: String) =>
      val getOk = residentCode.get(r) == r.place.zip.code
      val setGet = residentCode.get(residentCode.replace(a)(r)) == a
      val getSet = residentCode.replace(residentCode.get(r))(r) == r
      val setSet =
        residentCode.replace(b)(residentCode.replace(a)(r)) == residentCode.replace(b)(r)
      val sameAsChain = residentCode.modify(_ + a)(r) == chain.modify(_ + a)(r)
      val twoHops =
        residentStreet.replace(street)(r) == r.copy(place = r.place.copy(street = street))
      getOk && setGet && getSet && setSet && sameAsChain && twoHops
    }
  }

  test("a nested selector shares the levels it does not rebuild") {
    val r = Resident("a", Place("s", Zip(1, "x")), None)
    assert(residentStreet.replace("t")(r).place.zip eq r.place.zip)
  }

  // ---------- N-field (>=3) Lens derivation ----------

  val empIdL = lens[Employee](_.id)
  val empNameL = lens[Employee](_.name)
  val empSalaryL = lens[Employee](_.salary)
  val empDepartmentL = lens[Employee](_.department)

  // covers: derived N-field Lens (4-field Employee) — get reads right field across head/middle/tail,
  //   set-get law per field, get-set law per field, replace preserves non-focused fields,
  //   modify applies on the focus (e.g. salary × 1.1);
  //   complement Tuple2 exposes non-focused fields by name (NamedTuple in declaration order)
  property(
    "N-field Lens (Employee 4 fields): all laws + non-focused-preserve + modify + complement-by-name"
  ) {
    forAll { (e: Employee, i: Long, n: String, s: Double, d: String) =>
      val getOk = empIdL.get(e) == e.id && empNameL.get(e) == e.name &&
        empSalaryL.get(e) == e.salary && empDepartmentL.get(e) == e.department
      val setGet = empIdL.get(empIdL.replace(i)(e)) == i &&
        empNameL.get(empNameL.replace(n)(e)) == n &&
        empSalaryL.get(empSalaryL.replace(s)(e)) == s &&
        empDepartmentL.get(empDepartmentL.replace(d)(e)) == d
      val getSet = empIdL.replace(empIdL.get(e))(e) == e &&
        empNameL.replace(empNameL.get(e))(e) == e &&
        empSalaryL.replace(empSalaryL.get(e))(e) == e &&
        empDepartmentL.replace(empDepartmentL.get(e))(e) == e
      val after = empNameL.replace(n)(e)
      val nonFocused = after.id == e.id && after.name == n && after.salary == e.salary &&
        after.department == e.department
      val modify = empSalaryL.modify(_ * 1.1)(e) == e.copy(salary = e.salary * 1.1)

      // Complement-by-name: Lens.to returns the (complement, focus) pair where the
      // complement is a NamedTuple over non-focused fields in declaration order.
      val (complement, focus) = empNameL.to(e)
      type Complement = scala.NamedTuple.NamedTuple[
        ("id", "salary", "department"),
        (Long, Double, String),
      ]
      val named = complement.asInstanceOf[Complement]
      val complementOk = focus == e.name && named.id == e.id && named.salary == e.salary &&
        named.department == e.department

      getOk && setGet && getSet && nonFocused && modify && complementOk
    }
  }

  // ---------- Sum-type Prism derivation ----------

  val circleP: dev.constructive.eo.optics.Optic[Shape, Shape, Shape.Circle, Shape.Circle, Either] =
    prism[Shape, Shape.Circle]

  // covers: derived Prism (Shape.Circle) — round-trip on matching variants,
  //   non-matching variants return Left (Square / Triangle hit the miss branch),
  //   reverseGet widens the variant to parent, reverseGet ∘ to == Right(input),
  //   partial-round-trip law on any Shape
  property("derived Prism (Shape.Circle): round-trip + non-match + widen + partial-round-trip") {
    forAll { (r: Double, s: Shape) =>
      val c: Shape.Circle = Shape.Circle(r)
      val rt = circleP.to(c) == Right(c)
      val sq: Shape = Shape.Square(2.0)
      val tr: Shape = Shape.Triangle(1.0, 2.0)
      val nonMatch = circleP.to(sq) == Left(sq) && circleP.to(tr) == Left(tr)
      val widen = circleP.reverseGet(c) == (c: Shape)
      val rgGet = circleP.to(circleP.reverseGet(c)) == Right(c)
      val partial = circleP.to(s) match
        case Right(cc) => circleP.reverseGet(cc) == s
        case Left(s2)  => s2 == s
      rt && nonMatch && widen && rgGet && partial
    }
  }

  // ---------- Scala 3 union-type Prism derivation ----------

  val intInUnionP: dev.constructive.eo.optics.Optic[Int | String, Int | String, Int, Int, Either] =
    prism[Int | String, Int]

  val stringInUnionP
      : dev.constructive.eo.optics.Optic[Int | String, Int | String, String, String, Either] =
    prism[Int | String, String]

  // covers: focuses Int alternative, focuses String alternative, round-trips on
  // each alternative, partial-round-trip law on each
  property(
    "derived Prism on Int | String union: focus int / focus string / round-trip / partial-round-trip"
  ) {
    val focusInt = forAll { (i: Int) =>
      val u: Int | String = i
      intInUnionP.to(u) == Right(i) && stringInUnionP.to(u) == Left(u)
    }
    val focusString = forAll { (s: String) =>
      val u: Int | String = s
      stringInUnionP.to(u) == Right(s) && intInUnionP.to(u) == Left(u)
    }
    val roundTrip = forAll { (i: Int, s: String) =>
      intInUnionP.reverseGet(i) == (i: Int | String) &&
      stringInUnionP.reverseGet(s) == (s: Int | String)
    }
    val partialInt = forAll { (i: Int) =>
      val u: Int | String = i
      intInUnionP.to(u) match
        case Right(j) => intInUnionP.reverseGet(j) == u
        case Left(_)  => false
    }
    val partialString = forAll { (s: String) =>
      val u: Int | String = s
      intInUnionP.to(u) match
        case Right(_) => false
        case Left(u2) => u2 == u
    }
    focusInt && focusString && roundTrip && partialInt && partialString
  }

  // ---------- Union Prism on case-class members + lens∘prism → Optional ----------

  val pingP: dev.constructive.eo.optics.Optic[Ping | Pong, Ping | Pong, Ping, Ping, Either] =
    prism[Ping | Pong, Ping]

  // lens into the union-typed field, then prism into one branch. The Lens is total, the Prism is
  // partial, so the composition lands on the partial (Affine) carrier — the carrier upgrade of
  // issue #37. The witness is at the use site below: `.getOption` is gated by `PartialAccessor[F]`,
  // so it only type-checks because the composed carrier is partial (a total Lens carrier has no
  // such instance).
  val beaconPing = lens[Beacon](_.payload).andThen(pingP)

  // covers: prism on case-class union members (focus Ping / miss on Pong / round-trip), and the
  // lens∘prism composition upgrading to a partial (Affine) carrier — Some on the Ping branch, None
  // on the Pong branch, and replace/modify rebuilding the Beacon (present branch writes, absent
  // branch untouched).
  property(
    "derived Prism on Ping | Pong (case-class members) + lens∘prism upgrades to a partial carrier"
  ) {
    val prismFocus = forAll { (n: Int, s: String) =>
      val up: Ping | Pong = Ping(n)
      val uq: Ping | Pong = Pong(s)
      pingP.to(up) == Right(Ping(n)) && pingP.to(uq) == Left(uq) &&
      pingP.reverseGet(Ping(n)) == (Ping(n): Ping | Pong)
    }

    val composedHit = forAll { (id: String, n: Int) =>
      beaconPing.getOption(Beacon(id, Ping(n))) == Some(Ping(n))
    }
    val composedMiss = forAll { (id: String, s: String) =>
      beaconPing.getOption(Beacon(id, Pong(s))) == None
    }
    val composedWrite = forAll { (id: String, n: Int, m: Int) =>
      // Present branch → write lands; absent branch → structure untouched.
      beaconPing.replace(Ping(m))(Beacon(id, Ping(n))) == Beacon(id, Ping(m)) &&
      beaconPing.replace(Ping(m))(Beacon(id, Pong("x"))) == Beacon(id, Pong("x"))
    }

    prismFocus && composedHit && composedMiss && composedWrite
  }

  // ---------- Recursive-type Lens / Prism derivation ----------

  val leafValueI = lens[Tree.Leaf[Int]](_.value)
  type LeafFocus = scala.NamedTuple.NamedTuple[Tuple1["value"], Tuple1[Int]]
  val branchLeftL = lens[Tree.Branch[Int]](_.left)
  val branchRightL = lens[Tree.Branch[Int]](_.right)
  val leafP = prism[Tree[Int], Tree.Leaf[Int]]
  val branchP = prism[Tree[Int], Tree.Branch[Int]]

  // covers: 1-field recursive leaf reads carried value, round-trips through
  // reverseGet, branch reads named subtree, can replace deeply nested subtree,
  // obeys set-set law, 1-field Iso get ∘ reverseGet = id (D2 witness)
  property(
    "derived Lens / Iso on recursive Tree[Int]: leaf read + branch read/replace + set-set + D2 witness"
  ) {
    val leafRead = forAll { (n: Int) =>
      val focus = leafValueI.get(Tree.Leaf(n)).asInstanceOf[LeafFocus]
      focus.value == n
    }
    val leafRoundTrip = forAll { (n: Int) =>
      val leaf: Tree.Leaf[Int] = Tree.Leaf(n)
      leafValueI.reverseGet(leafValueI.get(leaf)) == leaf
    }
    val branchRead = forAll { (n: Int, m: Int) =>
      val b: Tree.Branch[Int] = Tree.Branch(Tree.Leaf(n), Tree.Leaf(m))
      branchLeftL.get(b) == Tree.Leaf(n) && branchRightL.get(b) == Tree.Leaf(m)
    }
    val branchReplace = forAll { (n: Int, m: Int, k: Int) =>
      val b: Tree.Branch[Int] = Tree.Branch(Tree.Leaf(n), Tree.Leaf(m))
      val replacement: Tree[Int] = Tree.Branch(Tree.Leaf(k), Tree.Leaf(k))
      branchLeftL.replace(replacement)(b) == Tree.Branch(replacement, Tree.Leaf(m))
    }
    val branchSetSet = forAll { (n: Int, m: Int, k: Int) =>
      val b: Tree.Branch[Int] = Tree.Branch(Tree.Leaf(n), Tree.Leaf(m))
      val r1: Tree[Int] = Tree.Leaf(k)
      val r2: Tree[Int] = Tree.Leaf(k + 1)
      branchLeftL.replace(r2)(branchLeftL.replace(r1)(b)) == branchLeftL.replace(r2)(b)
    }
    val d2Inv = forAll { (n: Int) =>
      val focus = Tuple1(n).asInstanceOf[LeafFocus]
      val got = leafValueI.get(leafValueI.reverseGet(focus)).asInstanceOf[LeafFocus]
      got.value == n
    }
    leafRead && leafRoundTrip && branchRead && branchReplace && branchSetSet && d2Inv
  }

  // covers: derived Prism on a recursive ADT picks the matching variant,
  //   round-trips on its own variant
  property("derived Prism on Tree[Int]: pick variant + round-trip own variant") {
    val pick = forAll { (n: Int) =>
      val l: Tree[Int] = Tree.Leaf(n)
      val b: Tree[Int] = Tree.Branch(Tree.Leaf(n), Tree.Leaf(n))
      leafP.to(l) == Right(Tree.Leaf(n)) && leafP.to(b) == Left(b) &&
      branchP.to(b).isRight && branchP.to(l) == Left(l)
    }
    val rt = forAll { (n: Int) =>
      val leaf: Tree.Leaf[Int] = Tree.Leaf(n)
      leafP.to(leafP.reverseGet(leaf)) == Right(leaf)
    }
    pick && rt
  }

  // ---------- Multi-field Lens (partial cover) ----------

  type EmpSalaryIdFocus = scala.NamedTuple.NamedTuple[("salary", "id"), (Double, Long)]

  type EmpSalaryIdComplement =
    scala.NamedTuple.NamedTuple[("name", "department"), (String, String)]

  val salaryIdL = lens[Employee](_.salary, _.id)

  type EmpNameDeptIdFocus =
    scala.NamedTuple.NamedTuple[("name", "department", "id"), (String, String, Long)]

  val nameDeptIdL = lens[Employee](_.name, _.department, _.id)

  val lBranchRightLeftL = lens[LTree.LBranch[Int]](_.right, _.left)

  type LBranchFocus =
    scala.NamedTuple.NamedTuple[("right", "left"), (LTree[Int], LTree[Int])]

  // covers: multi-field Lens 2-of-4 (Employee.salary, .id, selector-rev) — get packs focus
  //   in selector order, set-get law, get-set law, replace preserves non-focused fields,
  //   set-set law, complement exposes non-focused fields by name (NamedTuple, decl-order);
  //   multi-field Lens 3-of-4 (Employee.name, .department, .id) — get reads in selector
  //   order, replace preserves non-focused salary;
  //   recursive parameterised ADT (LTree.LBranch[Int] with selectors right + left) —
  //   set-get law on a recursive focus type, middle field preserved through replace
  property(
    "multi-field Lens 2-of-4 / 3-of-4 / recursive LBranch[Int]: laws + complement + middle preserved"
  ) {
    val twoOfFour = forAll { (e: Employee, s: Double, i: Long, s1: Double, s2: Double) =>
      val getOrder = {
        val focus = salaryIdL.get(e).asInstanceOf[EmpSalaryIdFocus]
        focus.salary == e.salary && focus.id == e.id
      }
      val newFocus = (s, i).asInstanceOf[EmpSalaryIdFocus]
      val setGet = {
        val got = salaryIdL.get(salaryIdL.replace(newFocus)(e)).asInstanceOf[EmpSalaryIdFocus]
        got.salary == s && got.id == i
      }
      val getSet = salaryIdL.replace(salaryIdL.get(e))(e) == e
      val after = salaryIdL.replace(newFocus)(e)
      val nonFocused = after.name == e.name && after.department == e.department
      val f1 = (s1, 1L).asInstanceOf[EmpSalaryIdFocus]
      val f2 = (s2, 2L).asInstanceOf[EmpSalaryIdFocus]
      val setSet = salaryIdL.replace(f2)(salaryIdL.replace(f1)(e)) == salaryIdL.replace(f2)(e)
      val (comp, _) = salaryIdL.to(e)
      val named = comp.asInstanceOf[EmpSalaryIdComplement]
      val complement = named.name == e.name && named.department == e.department
      getOrder && setGet && getSet && nonFocused && setSet && complement
    }

    val threeOfFour = forAll { (e: Employee, n: String, d: String, i: Long) =>
      val focus = nameDeptIdL.get(e).asInstanceOf[EmpNameDeptIdFocus]
      val getOrder = focus.name == e.name && focus.department == e.department && focus.id == e.id
      val newFocus = (n, d, i).asInstanceOf[EmpNameDeptIdFocus]
      val after = nameDeptIdL.replace(newFocus)(e)
      val nonFocused =
        after.salary == e.salary && after.name == n && after.department == d && after.id == i
      getOrder && nonFocused
    }

    val recursive = forAll { (x: Int, y: Int, k: Int) =>
      val branch: LTree.LBranch[Int] =
        LTree.LBranch[Int](LTree.LLeaf(x), x + y, LTree.LLeaf(y))
      val newRight: LTree[Int] = LTree.LLeaf(999)
      val newLeft: LTree[Int] = LTree.LLeaf(-1)
      val newFocus = (newRight, newLeft).asInstanceOf[LBranchFocus]
      val got = lBranchRightLeftL
        .get(lBranchRightLeftL.replace(newFocus)(branch))
        .asInstanceOf[LBranchFocus]
      val setGet = got.right == newRight && got.left == newLeft

      val middleBranch: LTree.LBranch[Int] =
        LTree.LBranch[Int](LTree.LLeaf(x), k, LTree.LLeaf(y))
      val middleFocus =
        (LTree.LLeaf[Int](1): LTree[Int], LTree.LLeaf[Int](2): LTree[Int])
          .asInstanceOf[LBranchFocus]
      val middlePreserved =
        lBranchRightLeftL.replace(middleFocus)(middleBranch).middle == k

      setGet && middlePreserved
    }

    twoOfFour && threeOfFour && recursive
  }

  // ---------- Full-cover Iso derivation ----------

  type PersonAgeNameFocus = scala.NamedTuple.NamedTuple[("age", "name"), (Int, String)]
  val personAgeNameIso = lens[Person](_.age, _.name)
  type PersonNameAgeFocus = scala.NamedTuple.NamedTuple[("name", "age"), (String, Int)]
  val personNameAgeIso = lens[Person](_.name, _.age)

  type EmpAllFocus = scala.NamedTuple.NamedTuple[
    ("department", "id", "salary", "name"),
    (String, Long, Double, String),
  ]

  val empAllIso = lens[Employee](_.department, _.id, _.salary, _.name)

  // covers: full-cover Iso (Person 2-of-2 reversed) — reverseGet ∘ get = id, get ∘ reverseGet = id,
  //   modify on the reversed 2-of-2 NamedTuple,
  //   full-cover Iso (Person 2-of-2 declaration order) — reverseGet ∘ get = id,
  //   full-cover Iso (Employee 4-of-4 scrambled) — both Iso laws hold,
  //   reverseGet places fields in declaration order despite scrambled selector ordering,
  //   1-field Iso D2 witness — leafValueI.reverseGet ∘ leafValueI.get = id on Tree.Leaf,
  //   full-cover Iso composes with a downstream Lens via fused andThen (chained.get / chained.replace)
  property(
    "full-cover Iso (Person 2-of-2 + Employee 4-of-4 scrambled) + 1-field D2 + downstream-Lens fusion"
  ) {
    forAll { (p: Person, e: Employee, a: Int, s: String, n: Int, d: String, i: Long, sa: Double) =>
      val rgGet2Rev = personAgeNameIso.reverseGet(personAgeNameIso.get(p)) == p
      val focus2Rev = (a, s).asInstanceOf[PersonAgeNameFocus]
      val getRg2Rev = {
        val got = personAgeNameIso
          .get(personAgeNameIso.reverseGet(focus2Rev))
          .asInstanceOf[PersonAgeNameFocus]
        got.age == a && got.name == s
      }
      val mod2Rev = personAgeNameIso.reverseGet(
        (a, p.name).asInstanceOf[PersonAgeNameFocus]
      ) == Person(p.name, a)

      val rgGet2Decl = personNameAgeIso.reverseGet(personNameAgeIso.get(p)) == p

      val rgGet4 = empAllIso.reverseGet(empAllIso.get(e)) == e
      val focus4 = (d, i, sa, "x").asInstanceOf[EmpAllFocus]
      val getRg4 = {
        val got = empAllIso.get(empAllIso.reverseGet(focus4)).asInstanceOf[EmpAllFocus]
        got.department == d && got.id == i && got.salary == sa && got.name == "x"
      }
      val declOrder = empAllIso.reverseGet(focus4) == Employee(i, "x", sa, d)

      // 1-field Iso D2 witness — leafValueI round-trips on Tree.Leaf.
      val leaf: Tree.Leaf[Int] = Tree.Leaf(n)
      val d2 = leafValueI.reverseGet(leafValueI.get(leaf)) == leaf

      // Full-cover Iso composed with a downstream GetReplaceLens (fused andThen).
      import dev.constructive.eo.optics.{GetReplaceLens, Lens}
      val idInFocusL: GetReplaceLens[EmpAllFocus, EmpAllFocus, Long, Long] =
        Lens(
          (f: EmpAllFocus) => f.asInstanceOf[(String, Long, Double, String)]._2,
          (f: EmpAllFocus, i: Long) =>
            val t = f.asInstanceOf[(String, Long, Double, String)]
            (t._1, i, t._3, t._4).asInstanceOf[EmpAllFocus],
        )
      val chained = empAllIso.andThen(idInFocusL)
      val fusedOk = chained.get(e) == e.id && chained.replace(e.id + 1)(e) == e.copy(id = e.id + 1)

      rgGet2Rev && getRg2Rev && mod2Rev && rgGet2Decl &&
      rgGet4 && getRg4 && declOrder && d2 && fusedOk
    }
  }

  // ---------- Plated derivation ----------

  // covers: plate[S] expansion compiled in-module (so it runs under this module's
  //   `-Xcheck-macros`), across the recursive parameterised enum path (Tree[Int])
  //   and the product path (Person, no self-typed fields → empty children).
  property("derived plate[S]: recursive enum Tree[Int] + product Person") {
    import dev.constructive.eo.optics.Plated

    given Plated[Tree[Int]] = plate[Tree[Int]]
    val t: Tree[Int] = Tree.Branch(Tree.Leaf(1), Tree.Branch(Tree.Leaf(2), Tree.Leaf(3)))
    val bumpLeaf: Tree[Int] => Tree[Int] = {
      case Tree.Leaf(v) => Tree.Leaf(v + 1)
      case branch       => branch
    }
    val enumOk =
      Plated.universe(t).length == 5 &&
        Plated.children(t).length == 2 &&
        Plated.transform(identity[Tree[Int]])(t) == t &&
        Plated.transform(bumpLeaf)(t) ==
        Tree.Branch(Tree.Leaf(2), Tree.Branch(Tree.Leaf(3), Tree.Leaf(4)))

    given Plated[Person] = plate[Person]
    val productOk = Plated.children(Person("a", 1)).isEmpty

    // Container children (Option + List + Vector in one product)
    given Plated[Rose] = plate[Rose]
    val r = Rose(
      1,
      Some(Rose(2, None, Nil, Vector.empty)),
      List(Rose(3, None, Nil, Vector(Rose(4, None, Nil, Vector.empty)))),
      Vector(Rose(5, None, Nil, Vector.empty)),
    )
    val roseOk =
      Plated.children(r).map(_.label) == List(2, 3, 5) &&
        Plated.universe(r).map(_.label) == List(1, 2, 3, 4, 5) &&
        Plated.transform[Rose](n => n.copy(label = n.label * 10))(r).label == 10

    // Mutually recursive union Multiplate (O'Connor 2011 §5.1): Stm | Expr | Var | Typ
    given Plated[Lang] = plate[Lang]
    val prog: Stm = Stm.SBlock(
      List(
        Stm.SDecl(Typ.TInt, Var("x")),
        Stm.SAss(
          Var("x"),
          Expr.EAdd(Expr.EVar(Var("y")), Expr.EStm(Stm.SReturn(Expr.EVar(Var("z"))))),
        ),
      )
    )
    val renameStm =
      Plated
        .everywhereIn[Lang, Stm]
        .andThen(prism[Lang, Var])
        .andThen(lens[Var](_.name))
        .modify(v => (name = "_" + v.name))
    val renamed = renameStm(prog)
    val varsAfter = Plated.universe[Lang](renamed).collect { case Var(n) => n }
    val multiplateOk = varsAfter == List("_x", "_x", "_y", "_z")

    enumOk && productOk && roseOk && multiplateOk
  }

  // covers: issue #170 — nested containers compose, so Option[List[S]] and List[List[S]] reach
  //   their S children; issue #169 — a holder record's S positions become children of the
  //   enclosing case and mapChildren rebuilds through the holder.
  test("derived plate[S]: nested containers and holder records are reached") {
    import dev.constructive.eo.optics.Plated

    given Plated[PlateT] = plate[PlateT]
    val two = List[PlateT](PlateLeaf(1), PlateLeaf(2))

    assertEquals(Plated.children[PlateT](PlateMany(two)), two)
    assertEquals(
      Plated.children[PlateT](PlateMaybe(Some(PlateLeaf(1)))),
      List[PlateT](PlateLeaf(1))
    )
    assertEquals(Plated.children[PlateT](PlateOpt(Some(two))), two)
    assertEquals(Plated.children[PlateT](PlateNested(List(two))), two)
    assertEquals(Plated.children[PlateT](PlateCall(PlateSel(two))), two)

    val bump: PlateT => PlateT = {
      case PlateLeaf(n) => PlateLeaf(n + 10)
      case other        => other
    }
    assertEquals(
      Plated[PlateT].mapChildren(PlateCall(PlateSel(two)), bump),
      PlateCall(PlateSel(List[PlateT](PlateLeaf(11), PlateLeaf(12)))),
    )
    assertEquals(Plated.universe[PlateT](PlateOpt(Some(two))).length, 3)
  }

  // covers: the Plated laws on every nested-container and holder-record kind — read and rebuild
  //   must visit the same slots in the same order, through the carrier (`plate.modify`), the
  //   engine's arrays (`transformM` / `transformC`) and the generated `mapChildren`.
  private given platedPlateT: dev.constructive.eo.optics.Plated[PlateT] = plate[PlateT]

  checkAll(
    "Plated[PlateT] (macro-derived: nested Option / List / Array / Chain containers, holder records)",
    new PlatedTests[PlateT]:
      val laws = new PlatedLaws[PlateT] {}
    .plated,
  )

  // covers: a bottom-up transform rewrites the children reached through every nested kind and
  //   holder record, and rebuilds each container in its own shape.
  test("derived plate[S]: transform rewrites through nested containers and holder records") {
    import dev.constructive.eo.optics.Plated

    given Plated[PlateT] = plate[PlateT]
    val bump: PlateT => PlateT = {
      case PlateLeaf(n) => PlateLeaf(n + 10)
      case other        => other
    }
    def l(n: Int): PlateT = PlateLeaf(n)
    val cases: List[(PlateT, PlateT)] = List(
      PlateOpt(Some(List(l(1), l(2)))) -> PlateOpt(Some(List(l(11), l(12)))),
      PlateNested(List(List(l(1)), Nil, List(l(2), l(3)))) ->
        PlateNested(List(List(l(11)), Nil, List(l(12), l(13)))),
      PlateArr(Array(List(l(1)), List(PlateOpt(Some(List(l(2))))))) ->
        PlateArr(Array(List(l(11)), List(PlateOpt(Some(List(l(12))))))),
      PlateChain(Chain(Some(l(1)), None, Some(l(2)))) ->
        PlateChain(Chain(Some(l(11)), None, Some(l(12)))),
      PlateBind(PlateBinding("x", l(1), Vector(None, Some(l(2)))), l(3)) ->
        PlateBind(PlateBinding("x", l(11), Vector(None, Some(l(12)))), l(13)),
    )
    cases.foreach((in, out) => assertEquals(Plated.transform(bump)(in), out))
    assertEquals(
      Plated.children[PlateT](PlateBind(PlateBinding("x", l(1), Vector(None, Some(l(2)))), l(3))),
      List(l(1), l(2), l(3)),
    )
  }

  // covers: issue #172 — a single List[S] child position is handed back as the field itself, and
  //   one S plus one List[S] is `head :: tail`, not a rebuilt list.
  test("derived plate[S]: a List child is shared, not copied") {
    import dev.constructive.eo.optics.Plated

    given Plated[PlateT] = plate[PlateT]
    val two = List[PlateT](PlateLeaf(1), PlateLeaf(2))

    assert(Plated.children[PlateT](PlateMany(two)) eq two)
    val pairKids = Plated.children[PlateT](PlatePair(PlateLeaf(0), two))
    assertEquals(pairKids, PlateLeaf(0) :: two)
    assert(pairKids.tail eq two)
  }

  // covers: a derived view's `toAnyArray` keeps its "fresh, caller-mutable" contract: writing
  //   into one array leaves the view (and the next array) as they were.
  test("derived childrenView.toAnyArray is a fresh array on every call") {
    import dev.constructive.eo.optics.Plated

    given Plated[Tree[Int]] = plate[Tree[Int]]
    val view = Plated[Tree[Int]].childrenView(Tree.Branch(Tree.Leaf(1), Tree.Leaf(2)))
    val first = view.toAnyArray
    first(0) = Tree.Leaf(9)
    assertEquals(view.toList, List[Tree[Int]](Tree.Leaf(1), Tree.Leaf(2)))
    assert(view.toAnyArray ne first)
  }

  test("a nested selector carries a later list over at every level (issue #228)") {
    val box = NotedBox(Noted(1, 2)(using Info("in")), 3)(Info("out"))
    val changed = lens[NotedBox](_.noted.a).replace(9)(box)
    assertEquals(changed, NotedBox(Noted(9, 2)(using Info("in")), 3)(Info("out")))
    assertEquals((changed.noted.info, changed.tag), (Info("in"), Info("out")))
    // The path itself may run through later lists.
    val note = lens[NotedBox](_.noted.info.note)
    assertEquals(note.get(box), "in")
    assertEquals(note.replace("new")(box).noted.info, Info("new"))
    assertEquals(lens[NotedBox](_.tag.note).replace("new")(box).tag, Info("new"))
  }

  // Issue #228: what a case class holds in a parameter list after the first is not part of its
  // equality, so each check reads `info` itself.
  test("lens carries the parameters of a later list over, and can focus them") {
    val p = Noted(1, 2)(using Info("kept"))
    val a = lens[Noted](_.a).replace(9)(p)
    assertEquals((a, a.info), (Noted(9, 2)(using p.info), p.info))
    val both = lens[Noted](_.b, _.a).replace((b = 8, a = 7))(p)
    assertEquals((both, both.info), (Noted(7, 8)(using p.info), p.info))
    assertEquals(lens[Noted](_.info).replace(Info("new"))(p).info, Info("new"))
    val all = lens[Noted](_.info, _.b, _.a)
    assertEquals(all.reverseGet(all.get(p)).info, p.info)
  }

  test("plate carries the parameters of a later list over") {
    import dev.constructive.eo.optics.Plated
    import NotedTree.{Leaf, Node}
    given Plated[NotedTree] = plate[NotedTree]
    val tree = Node(List(Leaf(1), Node(List(Leaf(2)))(using Info("in"))))(using Info("out"))
    val out = Plated.transform[NotedTree] {
      case Leaf(n) => Leaf(n + 1)
      case t       => t
    }(tree)
    out match
      case top @ Node(List(Leaf(2), in @ Node(List(Leaf(3))))) =>
        assertEquals((top.info.note, in.info.note), ("out", "in"))
      case other => fail(s"unexpected $other")
  }

  test("a later parameter that is not a val is a compile error naming it") {
    val expected = "parameter 'info' of Opaque is not a `val`"
    assert(compileErrors("lens[samples.Opaque](_.a)").contains(expected))
    assert(compileErrors("plate[samples.Opaque]").contains(expected))
    val bound = compileErrors("lens[samples.Bounded[Int]](_.b)")
    assert(bound.contains("the context bound Ordering[A] of Bounded is not a `val`"), bound)
  }

  // covers: issue #171 — a lens as an inferred-type val in the case class's own companion.
  test("lens derived in the companion with an inferred val type") {
    assertEquals(CompanionLens.a.get(CompanionLens(1, "x")), 1)
    assertEquals(CompanionLens.ab.get(CompanionLens(1, "x")), (a = 1, b = "x"))
  }

  // covers: lens on a type alias (plain and applied) — single, multi and full-cover selectors
  //   compile and agree with the same lens spelled on the case class.
  test("lens on a type alias derives the aliased case class's lens") {
    val p = Person("ada", 36)
    val b: Box2 = Box(1, "x", 2)
    assertEquals(lens[PersonAlias](_.age).replace(37)(p), ageL.replace(37)(p))
    assertEquals(lens[PersonAlias](_.name, _.age).get(p), personNameAgeIso.get(p))
    assertEquals(lens[Box2](_.second).replace("y")(b), Box(1, "y", 2))
    assertEquals(lens[Box2](_.third, _.first).get(b), (third = 2, first = 1))
    assertEquals(
      lens[Box2](_.first, _.third).replace((first = 5, third = 6))(b),
      lens[Box[Int, String]](_.first, _.third).replace((first = 5, third = 6))(b),
    )
  }

  // covers: plate on a type alias reads, walks and rebuilds the aliased case class's children.
  test("plate on a type alias sees the aliased case class's children") {
    import dev.constructive.eo.optics.Plated
    given Plated[RoseAlias] = plate[RoseAlias]
    val r: RoseAlias = Rose(
      1,
      Some(Rose(2, None, Nil, Vector.empty)),
      List(Rose(3, None, Nil, Vector(Rose(4, None, Nil, Vector.empty)))),
      Vector(Rose(5, None, Nil, Vector.empty)),
    )
    assertEquals(Plated.children(r).map(_.label), List(2, 3, 5))
    assertEquals(Plated.universe(r).map(_.label), List(1, 2, 3, 4, 5))
    assertEquals(
      Plated
        .universe(Plated.transform[RoseAlias](n => n.copy(label = n.label * 10))(r))
        .map(_.label),
      List(10, 20, 30, 40, 50),
    )
  }
