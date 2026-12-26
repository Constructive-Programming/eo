package dev.constructive.eo
package edit

import dev.constructive.eo.edit.samples.*
import dev.constructive.eo.generics.lens
import dev.constructive.eo.optics.Optic

/** Behavioural specs for the opt-in `edit { root => … }` copy builder. */
class EditSuite extends munit.FunSuite:

  private val alice = Customer("Alice", 30, PostalAddress("Main", ZipCode("12345")))

  test("nested assignments rebuild once, preserving untouched fields") {
    val out = alice.edit: root =>
      root.name := "Alice2"
      root.address.zip.code := "7890"
    assertEquals(out, Customer("Alice2", 30, PostalAddress("Main", ZipCode("7890"))))
  }

  test("a whole subtree can be assigned, and siblings of it are preserved") {
    val out = alice.edit: root =>
      root.address := PostalAddress("Second", ZipCode("999"))
    assertEquals(out, Customer("Alice", 30, PostalAddress("Second", ZipCode("999"))))
  }

  test("values read the source through the anchor") {
    val out = alice.edit: root =>
      root.age := root.age + 1
    assertEquals(out.age, 31)
  }

  test("values can read the source on the right-hand side") {
    val out = alice.edit: root =>
      root.name := "Hello " + root.name
      root.address.street := root.name + " St"
    assertEquals(out.name, "Hello Alice")
    assertEquals(out.address.street, "Alice St")
  }

  test("every value sees the original source, not an earlier assignment") {
    val out = alice.edit: root =>
      root.name := "A"
      root.age := root.name.length
    assertEquals(out.name, "A")
    assertEquals(out.age, 5)
  }

  test("a bare select from the anchor works on the right-hand side") {
    val out = alice.edit: root =>
      root.name := root.name
      root.age := root.age
      root.address.zip.code := root.address.zip.code
    assertEquals(out, alice)
  }

  test("abstract-typed field of a generic case class") {
    def keep[A](b: Boxed[A]): Boxed[A] = b.edit: root =>
      root.value := root.value
    assertEquals(keep(Boxed(1, "t")), Boxed(1, "t"))
  }

  test("an inline helper can abstract over a concrete subtype") {
    inline def rename[S <: Customer](s: S): S = s.edit: root =>
      root.name := root.name + "!"
    assertEquals(rename(alice).name, "Alice!")
  }

  test("tuple") {
    assertEquals((1, "a").edit(root => root._1 := 2), (2, "a"))
  }

  test("values are evaluated once each, in written order") {
    val log = scala.collection.mutable.ListBuffer.empty[String]
    val out = alice.edit: root =>
      root.name := { log += "first"; "A" }
      root.age := { log += "second"; 1 }
    assertEquals(log.toList, List("first", "second"))
    assertEquals((out.name, out.age), ("A", 1))
  }

  test("a local val in the block is visible to the values") {
    val out = alice.edit: root =>
      val suffix = "!"
      root.name := root.name + suffix
    assertEquals(out.name, "Alice!")
  }

  test("generic case class") {
    val out = Boxed(1, "t").edit(root => root.value := 2)
    assertEquals(out, Boxed(2, "t"))
  }

  test("enum case") {
    val out = Shape.Circle(1.0).edit(root => root.radius := 2.0)
    assertEquals(out, Shape.Circle(2.0))
  }

  test("a field the call site cannot access is carried over") {
    val s = Session.example
    assertEquals(
      s.edit(root => root.table.name := "x"),
      s.copy(table = s.table.copy(name = "x")),
    )
  }

  test("without a generated accessor, an inaccessible field is an edit error") {
    assertEquals(Ledger.renamed(Ledger("a", 3), "b"), Ledger("b", 3))
    val errors = compileErrors("""Ledger("a", 3).edit(r => r.name := "b")""")
    assert(errors.contains("cannot carry over field 'rows'"), errors)
    assert(!errors.contains("__eo$"), errors)
  }

  test("a private or protected field is carried over in its class and companion only") {
    assertEquals(Vault("a", 3).renamed("b"), Vault("b", 3))
    assertEquals(Vault.renamed(Vault("a", 3), "b"), Vault("b", 3))
    assertEquals(Guarded.renamed(Guarded("a", 3), "b"), Guarded("b", 3))
    val errors = compileErrors("""Vault("a", 3).edit(r => r.name := "b")""") +
      compileErrors("""Guarded("a", 3).edit(r => r.name := "b")""")
    assertEquals("cannot carry over field 'key'".r.findAllIn(errors).size, 2, errors)
  }

  test("one construction per update") {
    Rebuilds.count = 0
    val c = Counted("A", PostalAddress("s", ZipCode("z")))
    Rebuilds.count = 0
    val out = c.edit: root =>
      root.name := "B"
      root.address.street := "t"
    assertEquals(Rebuilds.count, 1)
    assertEquals(out.name, "B")
    assertEquals(out.address, PostalAddress("t", ZipCode("z")))
  }

  test("coexists with the capability `modify` when an optic is in scope") {
    given Optic[Customer, Customer, String, String, Tuple2] = lens[Customer](_.name)
    val block = alice.edit: root =>
      root.age := 1
    val capability = alice.modify((s: String) => s.toUpperCase)
    assertEquals(block.age, 1)
    assertEquals(capability.name, "ALICE")
  }

  test("two fields under one parent rebuild that parent once") {
    Rebuilds.addresses = 0
    val c = Customer("A", 1, PostalAddress("s", ZipCode("z")))
    Rebuilds.addresses = 0
    val out = c.edit: root =>
      root.address.street := "t"
      root.address.zip.code := "q"
    assertEquals(Rebuilds.addresses, 1)
    assertEquals(out.address.street, "t")
    assertEquals(out.address.zip.code, "q")
  }

  test("duplicate assignment is a compile error") {
    val errors = compileErrors("""alice.edit(r => { r.name := "x"; r.name := "y" })""")
    assert(errors.contains("more than once"), errors)
  }

  test("a field assigned both whole and field by field is a compile error") {
    val errors = compileErrors(
      """alice.edit(r => { r.address := PostalAddress("a", ZipCode("b")); r.address.street := "c" })"""
    )
    assert(errors.contains("assigned as a whole and also field by field"), errors)
  }

  test("descending into a non-case-class is a compile error") {
    val errors = compileErrors(
      """NestedWrapper(NotACaseClass(1)).edit(r => r.inner.count := 2)"""
    )
    assert(errors.contains("not a case class"), errors)
  }

  test("an assignment must be rooted at the lambda parameter") {
    val errors = compileErrors(
      """alice.edit(r => { val p = r.address; p.street := "x" })"""
    )
    assert(errors.contains("path from the lambda parameter"), errors)
  }

  test("a nested assignment is a compile error") {
    val errors = compileErrors("""alice.edit(r => { println(r.name := "x") })""")
    assert(errors.contains("standalone statement"), errors)
  }

  test("a block without assignments is a compile error") {
    val errors = compileErrors("""alice.edit(r => ())""")
    assert(errors.contains("has no `root.path := value`"), errors)
  }
