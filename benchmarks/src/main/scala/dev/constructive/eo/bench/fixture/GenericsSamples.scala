package dev.constructive.eo
package bench
package fixture

/** Top-level sample ADTs for [[dev.constructive.eo.bench.GenericsBench]].
  *
  * The `generics` macros emit `new S(...)` setters that carry no outer accessor, so these types
  * must live at the top level (not nested inside the bench class) — the same constraint the
  * generics test suite documents.
  */
final case class GPerson(name: String, age: Int)

enum GShape:
  case Circle(r: Double)
  case Square(s: Double)

final case class GItem(sku: String, quantity: Int, price: Double)

/** Nested products for the copy-builder bench: a two-hop path (`name.first`, `address.city`) and an
  * untouched `age`.
  */
final case class GName(first: String, last: String)
final case class GAddress(street: String, city: String)
final case class GCustomer(name: GName, age: Int, address: GAddress)

/** Sum-field and container fixtures for the copy builder's `pick` / `each` rows. */
final case class GCanvas(shape: GShape, label: String)
final case class GTags(items: List[String], count: Int)
