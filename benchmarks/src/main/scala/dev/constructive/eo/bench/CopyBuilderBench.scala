package dev.constructive.eo
package bench

import fixture.*
import generics.lens
import edit.*

/** Prices the `edit` copy builder against hand-written `copy` and the derived optics that do the
  * same work: multi-field `lens[S](_.a, _.b, …)` for same-level fields, composed lenses for nested
  * paths.
  *
  * Nested group — all rows change `name.first` and `address.city` of the same value:
  *   - `editNested` — one `edit` block: one `new GCustomer`, one `new GName`, one `new GAddress`.
  *   - `copyNested` — the hand-written `copy` chain, the same three constructions (the floor).
  *   - `twoLenses` — two sequential composed-lens `replace`s: two `GCustomer` constructions.
  *   - `outerMultiLens` — the closest optic: a partial-cover two-selector `lens[GCustomer]` (`age`
  *     stays in the complement), whose `modify` reads the two subtrees into a NamedTuple, rebuilds
  *     them, and calls `reverseGet`.
  *
  * Flat group on `GItem(sku, quantity, price)` — same-level fields, so the multi-field lens is the
  * direct alternative:
  *   - `editTwoFields` / `editThreeFields` — one `edit` block.
  *   - `multiLensTwoFields` — `lens[GItem](_.quantity, _.price)` (partial cover: focus + complement
  *     NamedTuples, one `new GItem`).
  *   - `fullLensThreeFields` — `lens[GItem](_.sku, _.quantity, _.price)` (full cover: a
  *     `BijectionIso`, focus NamedTuple in and out, one `new GItem`).
  *   - `copyTwoFields` / `copyThreeFields` — the hand-written floor.
  *
  * B/op is the claim that matters: `edit` must match the hand-written `copy` (no closure, no
  * intermediate value). At steady state the multi-field lenses match it too — their focus /
  * complement NamedTuples are scalar-replaced — but they still build those tuples in the code,
  * which shows up in ns/op.
  */
class CopyBuilderBench extends JmhDefaults:

  private val customer: GCustomer =
    GCustomer(GName("Ada", "Lovelace"), 36, GAddress("Main", "London"))

  private val firstName = lens[GCustomer](_.name).andThen(lens[GName](_.first))
  private val city = lens[GCustomer](_.address).andThen(lens[GAddress](_.city))
  private val nameAddress = lens[GCustomer](_.name, _.address)

  @Benchmark def editNested: GCustomer =
    customer.edit: root =>
      root.name.first := "Grace"
      root.address.city := "Arlington"

  @Benchmark def copyNested: GCustomer =
    customer.copy(
      name = customer.name.copy(first = "Grace"),
      address = customer.address.copy(city = "Arlington"),
    )

  @Benchmark def twoLenses: GCustomer =
    city.replace("Arlington")(firstName.replace("Grace")(customer))

  @Benchmark def outerMultiLens: GCustomer =
    nameAddress.modify(t =>
      (name = t.name.copy(first = "Grace"), address = t.address.copy(city = "Arlington"))
    )(customer)

  // ---- Same-level fields: multi-field lens is the direct alternative ----

  private val item: GItem = GItem("sku-1", 2, 9.5)
  private val qtyPrice = lens[GItem](_.quantity, _.price)
  private val allFields = lens[GItem](_.sku, _.quantity, _.price)

  @Benchmark def editTwoFields: GItem =
    item.edit: root =>
      root.quantity := root.quantity + 1
      root.price := root.price * 2

  @Benchmark def multiLensTwoFields: GItem =
    qtyPrice.modify(t => (quantity = t.quantity + 1, price = t.price * 2))(item)

  @Benchmark def copyTwoFields: GItem =
    item.copy(quantity = item.quantity + 1, price = item.price * 2)

  @Benchmark def editThreeFields: GItem =
    item.edit: root =>
      root.sku := "sku-2"
      root.quantity := root.quantity + 1
      root.price := root.price * 2

  @Benchmark def fullLensThreeFields: GItem =
    allFields.modify(t => (sku = "sku-2", quantity = t.quantity + 1, price = t.price * 2))(item)

  @Benchmark def copyThreeFields: GItem =
    item.copy(sku = "sku-2", quantity = item.quantity + 1, price = item.price * 2)

  // ---- Guards: `when` vs a hand-written if --------------------------------

  private val guarded: GCustomer = customer.copy(name = customer.name.copy(first = "Ada"))

  @Benchmark def editWhen: GCustomer =
    guarded.edit: r =>
      r.name.first.when(_.startsWith("A")) := "Grace"

  @Benchmark def handWhen: GCustomer =
    if guarded.name.first.startsWith("A") then
      guarded.copy(name = guarded.name.copy(first = "Grace"))
    else guarded

  // ---- Sum descent: `pick` vs a hand-written match ------------------------

  private val canvas: GCanvas = GCanvas(GShape.Circle(1.0), "c")

  @Benchmark def editPick: GCanvas =
    canvas.edit: root =>
      root.shape.pick[GShape.Circle].r := 3.0

  @Benchmark def handPick: GCanvas =
    canvas.copy(shape = canvas.shape match
      case _: GShape.Circle => GShape.Circle(3.0)
      case other            => other)

  // ---- Container map: `each` vs a hand-written `map` ----------------------

  private val tags: GTags = GTags(List("a", "b"), 2)

  @Benchmark def editEach: GTags =
    tags.edit: root =>
      root.items.each ~> (s => s.toUpperCase)

  @Benchmark def handEach: GTags =
    tags.copy(items = tags.items.map(_.toUpperCase))
