package dev.constructive.eo
package edit

/** Top-level fixtures for the `eo-edit` suites. Kept at package level because the macro emits
  * `new T(...)` calls that carry no outer accessor.
  */
package object samples:

  final case class ZipCode(code: String)

  object Rebuilds:
    var count: Int = 0
    var addresses: Int = 0

  final case class PostalAddress(street: String, zip: ZipCode):
    Rebuilds.addresses += 1

  final case class Customer(name: String, age: Int, address: PostalAddress)
  final case class Boxed[A](value: A, tag: String)

  /** Fields the suites cannot read (issue #227). */
  final case class Table[A](
      name: A,
      private[samples] val index: Map[String, A],
      private val at: Int
  )

  final case class Session(table: Table[String], step: Int)

  object Session:
    val example: Session = Session(Table("t", Map("a" -> "b"), 7), 1)

  /** Declares its own `_2`, so a field has no generated accessor to be read by (issue #227). */
  final case class Ledger(name: String, private[samples] val rows: Int):
    def _2: String = "own"

  object Ledger:
    /** Inside `samples`, where `rows` is accessible. */
    def renamed(l: Ledger, name: String): Ledger = l.edit(_.name := name)

  /** As [[Ledger]], with a plain `private` field: readable in the class and its companion only. */
  final case class Vault(name: String, private val key: Int):
    def _2: String = "own"
    def renamed(name: String): Vault = this.edit(_.name := name)

  object Vault:
    def renamed(v: Vault, name: String): Vault = v.edit(_.name := name)

  /** As [[Vault]], with a `protected` field. */
  case class Guarded(name: String, protected val key: Int):
    def _2: String = "own"

  object Guarded:
    def renamed(g: Guarded, name: String): Guarded = g.edit(_.name := name)

  final case class Counted(name: String, address: PostalAddress):
    Rebuilds.count += 1

  enum Shape:
    case Circle(radius: Double)
    case Square(side: Double)
    case Triangle(base: Double, height: Double)

  final case class Ping(seq: Int)
  final case class Pong(label: String)
  final case class Beacon(id: String, payload: Ping | Pong)

  class NotACaseClass(val count: Int)
  final case class NestedWrapper(inner: NotACaseClass)

  final case class Canvas(shape: Shape, label: String)
  final case class Tags(items: List[String], count: Int)

  final case class Directory(people: List[Customer])

  final case class Coords(x: Int, y: Int)

  enum Located:
    case At(coords: Coords)
    case Nowhere

  final case class Spot(where: Located)

  enum Basket:
    case Full(items: List[Int])
    case Empty

  final case class Cart(basket: Basket)

  enum Color:
    case Red, Blue

  final case class Light(color: Color)

  final case class Person2(name: String, age: Int)
  final case class Roster(people: List[Person2], title: String)
  final case class Shapes(shapes: List[Shape], label: String)
  final case class Matrix(rows: List[List[Int]])
  final case class Bag(items: Vector[String], note: Option[String])
  final case class Inventory(items: List[Int], total: Int)
  final case class Panel(canvas: Canvas, label: String)

  sealed trait Vehicle
  sealed trait Car extends Vehicle
  final case class Sedan(doors: Int) extends Car
  final case class Garage(vehicle: Vehicle)
