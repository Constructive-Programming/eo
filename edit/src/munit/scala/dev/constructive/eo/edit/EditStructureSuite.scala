package dev.constructive.eo
package edit

import dev.constructive.eo.edit.samples.*
import dev.constructive.eo.edit.updates.*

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
