package dev.constructive.eo
package edit

import dev.constructive.eo.edit.samples.*

/** Behavioural specs for `edit`'s structure paths: `pick` (sums), the modify form, `each`
  * (containers), and foldable reads.
  */
class EditStructureSuite extends munit.FunSuite:

  private val alice = Customer("Alice", 30, PostalAddress("Main", ZipCode("12345")))

  // ---------- pick: descend into one case of a sum ----------

  test("pick rewrites the matching case and leaves the others untouched") {
    val circle = Canvas(Shape.Circle(1.0), "c")
    assertEquals(
      circle.edit(r => r.shape.pick[Shape.Circle].radius := 3.0),
      Canvas(Shape.Circle(3.0), "c"),
    )
    val square = Canvas(Shape.Square(2.0), "c")
    assertEquals(square.edit(r => r.shape.pick[Shape.Circle].radius := 3.0), square)
  }

  test("two picks on the same sum update each case") {
    val out = Canvas(Shape.Circle(1.0), "c").edit: r =>
      r.shape.pick[Shape.Circle].radius := 3.0
      r.shape.pick[Shape.Square].side := 4.0
    assertEquals(out.shape, Shape.Circle(3.0))

    val sq = Canvas(Shape.Square(2.0), "c").edit: r =>
      r.shape.pick[Shape.Circle].radius := 3.0
      r.shape.pick[Shape.Square].side := 4.0
    assertEquals(sq.shape, Shape.Square(4.0))

    val tri = Canvas(Shape.Triangle(5.0, 6.0), "c").edit: r =>
      r.shape.pick[Shape.Circle].radius := 3.0
      r.shape.pick[Shape.Square].side := 4.0
    assertEquals(tri.shape, Shape.Triangle(5.0, 6.0))
  }

  test("pick composes with the modify form") {
    val out = Canvas(Shape.Circle(1.5), "c").edit: r =>
      r.shape.pick[Shape.Circle].radius ~> (x => x * 2)
    assertEquals(out.shape, Shape.Circle(3.0))
  }

  test("pick can replace the whole case") {
    val out = Canvas(Shape.Circle(1.0), "c").edit: r =>
      r.shape.pick[Shape.Circle] := Shape.Circle(9.0)
    assertEquals(out.shape, Shape.Circle(9.0))
    val sq = Canvas(Shape.Square(2.0), "c").edit: r =>
      r.shape.pick[Shape.Circle] := Shape.Circle(9.0)
    assertEquals(sq.shape, Shape.Square(2.0))
  }

  test("pick works on an untagged union") {
    val beacon = Beacon("b", Ping(1))
    assertEquals(beacon.edit(r => r.payload.pick[Ping].seq := 2), Beacon("b", Ping(2)))
    assertEquals(beacon.edit(r => r.payload.pick[Pong].label := "x"), beacon)
  }

  test("pick at a nested path") {
    val panel = Panel(Canvas(Shape.Circle(1.0), "c"), "p")
    assertEquals(
      panel.edit(r => r.canvas.shape.pick[Shape.Circle].radius := 2.0),
      Panel(Canvas(Shape.Circle(2.0), "c"), "p"),
    )
  }

  test("nested pick through an intermediate sealed trait") {
    assertEquals(
      Garage(Sedan(4)).edit(r => r.vehicle.pick[Car].pick[Sedan].doors := 2),
      Garage(Sedan(2)),
    )
  }

  // ---------- modify: apply a function to the current value ----------

  test("modify form applies a function to the current value") {
    assertEquals(
      alice.edit(r => r.name ~> (s => s.toUpperCase)),
      Customer("ALICE", 30, alice.address),
    )
    assertEquals(
      alice.edit(r => r.address.street ~> (s => s.toLowerCase)),
      Customer("Alice", 30, PostalAddress("main", alice.address.zip)),
    )
  }

  test("modify and value forms mix in one block") {
    val out = alice.edit: r =>
      r.name := "Bob"
      r.age ~> (a => a + 1)
    assertEquals(out, Customer("Bob", 31, alice.address))
  }

  // ---------- each: map a cats Functor container ----------

  test("each maps a List, a Vector and an Option") {
    assertEquals(
      Tags(List("a", "b"), 2).edit(r => r.items.each ~> (s => s.toUpperCase)),
      Tags(List("A", "B"), 2),
    )
    assertEquals(
      Bag(Vector("x", "y"), Some("n")).edit(r => r.items.each ~> (s => s + "!")),
      Bag(Vector("x!", "y!"), Some("n")),
    )
    assertEquals(
      Bag(Vector.empty, Some("n")).edit(r => r.note.each ~> (s => s.toUpperCase)),
      Bag(Vector.empty, Some("N")),
    )
  }

  test("each mixes with other assignments in one block") {
    val out = Tags(List("a"), 1).edit: r =>
      r.items.each ~> (s => s.toUpperCase)
      r.count := 2
    assertEquals(out, Tags(List("A"), 2))
  }

  // ---------- steps after `each` apply per element ----------

  test("each then a field assigns every element's field") {
    val roster = Roster(List(Person2("a", 1), Person2("b", 2)), "t")
    assertEquals(
      roster.edit(r => r.people.each.name := "Peter"),
      Roster(List(Person2("Peter", 1), Person2("Peter", 2)), "t"),
    )
  }

  test("each then a field modifies every element's field") {
    val roster = Roster(List(Person2("a", 1)), "t")
    assertEquals(
      roster.edit(r => r.people.each.name ~> ("Hi " + _)),
      Roster(List(Person2("Hi a", 1)), "t"),
    )
  }

  test("two element paths merge into one map") {
    val roster = Roster(List(Person2("a", 1), Person2("b", 2)), "t")
    val out = roster.edit: r =>
      r.people.each.name := "Z"
      r.people.each.age ~> (_ + 10)
    assertEquals(out, Roster(List(Person2("Z", 11), Person2("Z", 12)), "t"))
  }

  test("each then pick applies per element") {
    val shapes = Shapes(List(Shape.Circle(1.0), Shape.Square(2.0)), "l")
    assertEquals(
      shapes.edit(r => r.shapes.each.pick[Shape.Circle].radius := 9.0),
      Shapes(List(Shape.Circle(9.0), Shape.Square(2.0)), "l"),
    )
  }

  test("nested each maps every level") {
    val m = Matrix(List(List(1, 2), List(3)))
    assertEquals(m.edit(r => r.rows.each.each ~> (_ + 1)), Matrix(List(List(2, 3), List(4))))
  }

  // ---------- when: conditional updates ----------

  test("when guards a value assignment") {
    assertEquals(
      alice.edit(r => r.name.when(_.startsWith("A")) := "Zed").name,
      "Zed",
    )
    assertEquals(
      alice.copy(name = "Bob").edit(r => r.name.when(_.startsWith("A")) := "Zed").name,
      "Bob",
    )
  }

  test("when guards a modify") {
    assertEquals(alice.edit(r => r.age.when(_ >= 18) ~> (_ + 1)).age, 31)
    assertEquals(alice.copy(age = 10).edit(r => r.age.when(_ >= 18) ~> (_ + 1)).age, 10)
  }

  test("chained when requires every predicate") {
    assertEquals(
      alice.edit(r => r.name.when(_.nonEmpty).when(_.startsWith("A")) := "Zed").name,
      "Zed",
    )
    assertEquals(
      alice
        .copy(name = "Bob")
        .edit(r => r.name.when(_.nonEmpty).when(_.startsWith("A")) := "Zed")
        .name,
      "Bob",
    )
  }

  test("when on a container guards the whole traversal") {
    assertEquals(
      Tags(List("a"), 1).edit(r => r.items.when(_.nonEmpty).each ~> (_.toUpperCase)),
      Tags(List("A"), 1),
    )
    assertEquals(
      Tags(Nil, 1).edit(r => r.items.when(_.nonEmpty).each ~> (_.toUpperCase)),
      Tags(Nil, 1),
    )
  }

  test("each.when is the filtering traversal") {
    val out = Tags(List("apple", "banana", "avocado"), 0).edit: r =>
      r.items.each.when(_.startsWith("a")) := "fruit"
    assertEquals(out.items, List("fruit", "banana", "fruit"))
  }

  test("when guards one path without touching the others") {
    val out = alice.edit: r =>
      r.name.when(_.startsWith("A")) := "Zed"
      r.age := 40
    assertEquals(out, Customer("Zed", 40, alice.address))
  }

  test("when on an intermediate product guards its fields") {
    assertEquals(
      alice.edit(r => r.address.when(_.street.nonEmpty).street := "Broadway"),
      Customer("Alice", 30, PostalAddress("Broadway", alice.address.zip)),
    )
    val empty = alice.copy(address = PostalAddress("", alice.address.zip))
    assertEquals(
      empty.edit(r => r.address.when(_.street.nonEmpty).street := "Main").address.street,
      "",
    )
  }

  // ---------- binders: nested products and containers under pick / each ----------

  test("a nested product under each stays in the map scope") {
    val out = Directory(List(alice)).edit(r => r.people.each.address.street := "Broadway")
    assertEquals(out.people.head.address.street, "Broadway")
    assertEquals(out.people.head.address.zip, alice.address.zip)
  }

  test("a nested product under a picked case stays in the match scope") {
    val at = Spot(Located.At(Coords(1, 2)))
    assertEquals(
      at.edit(r => r.where.pick[Located.At].coords.x := 5),
      Spot(Located.At(Coords(5, 2))),
    )
    val nowhere = Spot(Located.Nowhere)
    assertEquals(nowhere.edit(r => r.where.pick[Located.At].coords.x := 5), nowhere)
  }

  test("a container under a picked case maps in the match scope") {
    assertEquals(
      Cart(Basket.Full(List(1, 2))).edit(r => r.basket.pick[Basket.Full].items.each ~> (_ + 1)),
      Cart(Basket.Full(List(2, 3))),
    )
    assertEquals(
      Cart(Basket.Empty).edit(r => r.basket.pick[Basket.Full].items.each ~> (_ + 1)),
      Cart(Basket.Empty),
    )
  }

  test("pick a parameterless enum case") {
    assertEquals(
      Light(Color.Red).edit(r => r.color.pick[Color.Red.type] := Color.Red),
      Light(Color.Red),
    )
    assertEquals(
      Light(Color.Blue).edit(r => r.color.pick[Color.Red.type] := Color.Red),
      Light(Color.Blue),
    )
  }

  // ---------- when: evaluation and rebuild behaviour ----------

  test("a false guard on a product returns it untouched") {
    Rebuilds.addresses = 0
    val out = alice.edit(r => r.address.when(_ => false).street := "X")
    assertEquals(Rebuilds.addresses, 0)
    assert(out.address eq alice.address)
  }

  test("a guarded value is evaluated once even when the guard misses") {
    var evals = 0
    val out = alice.edit: r =>
      r.name.when(_.startsWith("Z")) := { evals += 1; "Zed" }
    assertEquals(evals, 1)
    assertEquals(out.name, "Alice")
  }

  test("a guarded modify function is not applied on a miss") {
    var calls = 0
    val out = alice
      .copy(age = 10)
      .edit: r =>
        r.age.when(_ >= 18) ~> (a => { calls += 1; a + 1 })
    assertEquals(calls, 0)
    assertEquals(out.age, 10)
  }

  test("values and functions are evaluated once, in written order") {
    val log = scala.collection.mutable.ArrayBuffer.empty[String]
    def note(s: String): String = { log += s; s }
    val out = alice.edit: r =>
      r.name := note("name")
      r.address.street ~> (s => note("street-fn") + s)
    assertEquals(log.toList, List("name", "street-fn"))
    assertEquals(out.name, "name")
    assertEquals(out.address.street, "street-fnMain")
  }

  test("guards on sibling fields are independent") {
    val out = alice.edit: r =>
      r.address.street.when(_.isEmpty) := "Main"
      r.address.zip.when(_.code.nonEmpty) := ZipCode("000")
    assertEquals(out.address, PostalAddress("Main", ZipCode("000")))
  }

  test("multiple whens in one invocation are independent") {
    val hit = alice.edit: r =>
      r.name.when(_.startsWith("A")) := "Zed"
      r.address.street.when(_.nonEmpty) := "Broadway"
    assertEquals(hit, Customer("Zed", 30, PostalAddress("Broadway", ZipCode("12345"))))

    val miss = alice
      .copy(name = "Bob")
      .edit: r =>
        r.name.when(_.startsWith("A")) := "Zed"
        r.address.street.when(_.nonEmpty) := "Broadway"
    assertEquals(miss, Customer("Bob", 30, PostalAddress("Broadway", ZipCode("12345"))))
  }

  // ---------- foldable reads are ordinary expressions ----------

  test("foldable reads see the source on the right-hand side") {
    val out = Inventory(List(1, 2, 3), 0).edit: r =>
      r.total := r.items.fold(0)((sum, i) => sum + i)
    assertEquals(out.total, 6)
  }

  test("cats Foldable syntax works on the anchored value") {
    val out = Inventory(List(1, 2, 3), 0).edit: r =>
      r.total := cats.Foldable[List].foldMap(r.items)(identity)
    assertEquals(out.total, 6)
  }

  // ---------- compile-time diagnostics ----------

  test("an assignment both with and without when is a compile error") {
    val errors = compileErrors(
      """alice.edit(r => { r.name := "x"; r.name.when(_.nonEmpty) := "y" })"""
    )
    assert(errors.contains("both with and without"), errors)
  }

  test("two assignments cannot guard the same prefix") {
    val errors = compileErrors(
      """alice.edit(r => { r.address.when(_.street.isEmpty).street := "Main"; r.address.when(_.street.nonEmpty).zip := ZipCode("1") })"""
    )
    assert(errors.contains("guarded by a `when` in one assignment"), errors)
  }

  test("a guarded and an unguarded assignment under one prefix is a compile error") {
    val errors = compileErrors(
      """alice.edit(r => { r.address.when(_.street.isEmpty).street := "Main"; r.address.zip := ZipCode("1") })"""
    )
    assert(errors.contains("guarded by a `when` in one assignment"), errors)
  }

  test("assigning a sum as a whole and by case is a compile error") {
    val errors = compileErrors(
      """Canvas(Shape.Circle(1.0), "c").edit(r => { r.shape := Shape.Square(2.0); r.shape.pick[Shape.Circle].radius := 3.0 })"""
    )
    assert(errors.nonEmpty, errors)
  }

  test("assigning a container as a whole and element-wise is a compile error") {
    val errors = compileErrors(
      """Tags(List("a"), 1).edit(r => { r.items := List("b"); r.items.each ~> (s => s) })"""
    )
    assert(errors.nonEmpty, errors)
  }

  test("pick on a non-sum is a compile error") {
    val errors = compileErrors("""alice.edit(r => r.address.pick[PostalAddress].street := "x")""")
    assert(errors.contains("not a sum type"), errors)
  }

  test("pick on an indirect case is a compile error") {
    val errors = compileErrors("""Garage(Sedan(4)).edit(r => r.vehicle.pick[Sedan].doors := 2)""")
    assert(errors.contains("is not a direct case of"), errors)
  }

  test("each on a non-container is a compile error") {
    val errors = compileErrors("""alice.edit(r => r.name.each ~> (s => s))""")
    assert(errors.nonEmpty, errors)
  }

  test("each needs a function, not a value") {
    val errors = compileErrors("""Tags(List("a"), 1).edit(r => r.items.each ~> "x")""")
    assert(errors.nonEmpty, errors)
  }

  test("a duplicate picked path is a compile error") {
    val errors = compileErrors(
      """Canvas(Shape.Circle(1.0), "c").edit(r => { r.shape.pick[Shape.Circle].radius := 1.0; r.shape.pick[Shape.Circle].radius := 2.0 })"""
    )
    assert(errors.contains("more than once"), errors)
  }
