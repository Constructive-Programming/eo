# One-pass edits (`eo-edit`)

`eo-edit` is a compile-time copy builder: several paths of one value rewritten
in one go, with one construction per rebuilt product node. It is not an optic —
nothing is decoupled or reusable — so it ships as its own opt-in module.

```scala
libraryDependencies += "dev.constructive" %%% "eo-edit" % "@VERSION@"
```

## The basics

A `lens` describes a focus; `eo-edit` instead rewrites *several paths* of one
value in one go, with one construction per rebuilt product node and no
intermediate copies. It is not an optic — nothing is decoupled or reusable —
and it is opt-in through its own import:

```scala mdoc:silent
import dev.constructive.eo.edit.*
import dev.constructive.eo.docs.{Address, Owner, Painting, Person, Phone, Shape, Tally, Zip}
```

```scala mdoc
val dana = Person("Dana", Address("Main", Zip(12345, "x")))

val moved = dana.edit: root =>
  root.name := "Dana2"
  root.address.zip.code := 7890
```

`moved` is built by one `new Person(...)`, one `new Address(...)` and one
`new Zip(...)`. Values are evaluated once each, in the order written; fields
not mentioned are read from `dana`; and the block itself compiles away — no
closure is allocated, so the whole update is the same single construction you
would write by hand.

## Sums — `pick[Case]`

```scala mdoc
val painting = Painting(Shape.Circle(1.0), "study")

val framed = painting.edit: root =>
  root.shape.pick[Shape.Circle].r := 2.0
  root.title ~> (t => t.toUpperCase)
```

`pick` is a *partial* step: when the value is a `Circle` the radius is
rewritten, and every other case passes through unchanged. Several picks on one
sum become one `match`; an intermediate sealed trait is entered by picking it,
then picking again inside it.

## Functions — `~>`

```scala mdoc
val lowered = dana.edit: root =>
  root.name ~> (n => n.toLowerCase)
```

Scala has no definable infix `:` (it parses as a type ascription), so the modify
form is `~>`. Overloading `:=` with a function was rejected: it would give every
right-hand side an `A | (A => A)` expected type, which breaks type inference
inside ordinary expressions — a `fold(0)((sum, i) => …)` on the right stops
inferring `sum` and `i`.

## Containers — `each`

```scala mdoc
val owner = Owner(List(Phone(true, "111"), Phone(false, "222")))

val renumbered = owner.edit: root =>
  root.phones.each.number ~> (n => n + "!")

val local = owner.edit: root =>
  root.phones.each.number := "000"
```

`each` focuses one element at a time: `root.phones.each` is a `Phone`, so the
path can continue into the element (`root.people.each.name := "Peter"`,
`root.people.each.name ~> ("Hi " + _)`) and `root.phones.each ~> (p => …)` maps
whole elements. It needs a `cats.Functor[F]` for the container (so every
`Traverse` qualifies); `each` nests (`root.rows.each.each ~> (_ + 1)`).

## Conditional updates — `when`

`when(predicate)` guards the rest of the path: the assignment applies only when the
value at that point satisfies the predicate.

```scala mdoc
val guarded = dana.edit: root =>
  root.name.when(_.startsWith("D")) := "Zed"

val unguarded = dana.edit: root =>
  root.name.when(_.startsWith("A")) := "Zed"
```

The predicate sees the **original** value (the name before the assignment), and a
false predicate leaves that path exactly as it was. Chained `when`s require every
predicate, and `when` guards only its own path — other assignments in the block
still apply.

Two separate assignments may not guard the same prefix with different `when`s (or
guard it in one and edit it unconditionally in another): the guards would have to
be conjoined, silently changing both. Put the `when` after the differing field —
`root.address.street.when(p) := x` — so each guard covers only its own path; the
compiler rejects the ambiguous form. A guard on a field still rebuilds the
enclosing product (the field keeps its value when the predicate misses); put the
`when` on the product itself (`root.address.when(p).street := x`) to skip that
rebuild entirely on a miss.

The value or function of a guarded assignment is still evaluated once, in written
order; only its application is guarded.

There is no `filter` step. `root.items.filter(…)` is the container's own `filter`:
it builds a new collection (dropping elements) and is not a path step, so `edit`
rejects it. The filtering traversal is `each.when`:

```scala mdoc
val mobiles = owner.edit: root =>
  root.phones.each.when(_.isMobile).number := "000"
```

Every element goes through the map; matching ones are rewritten and the rest pass
through unchanged.

## Reads — folds and traversals

The right-hand side is an ordinary expression evaluated against the anchored
source, so the whole cats `Foldable` / `Traverse` surface is available on it:
natively where the collection has the method, or through the typeclass
(`cats.Foldable[List].foldMap(…)`). `cats.syntax.*` works too, except where an
eo capability extension of the same name (such as `foldMap`) shadows it.

```scala mdoc
val tally = Tally(List(1, 2, 3), 0)

val summed = tally.edit: root =>
  root.total := root.items.fold(0)((sum, i) => sum + i)

val viaCats = tally.edit: root =>
  root.total := cats.Foldable[List].foldMap(root.items)(identity)
```

There is no fold *write*: a fold produces a value, it does not replace the
container. Use it on the right-hand side of the field that should receive it.

## Why the anchor is there

A macro argument is typechecked **before** the macro runs, so a bare
`name := "Dana2"` cannot work: `name` has to resolve to something first.
`root` is that something — the source value itself — which also means `:=` is
typed against the field, not against `Any`:

```scala mdoc:fail
dana.edit: root =>
  root.name := 42
```

## What it accepts

- Each assignment is a standalone statement whose left-hand side is a path from
  the anchor: `root.a.b := value`, `root.a ~> f`, `root.a.when(p) := value`,
  `root.sum.pick[Case].field`, `root.list.each.name`.
- `:=` replaces a focus; `~>` rewrites it with a function of its current value.
- Intermediate fields must be case classes — the builder descends through the
  primary constructor. Assign a non-product field as a whole instead.
- `pick[Case]` enters one direct case of a sum (enum, sealed hierarchy, or
  union type); chain picks for an intermediate sealed trait.
- `each` focuses a `cats.Functor` container element-wise; steps after it
  (fields, `pick`, `when`, another `each`) apply per element, and `each ~> f` maps
  whole elements.
- `when(predicate)` applies the rest of its path only when the current value
  matches; chained `when`s are ANDed, and a path cannot be assigned both with and
  without `when`.
- A field may be assigned as a whole (`root.address := …`) or field by field,
  never both; no path may be assigned twice.

## Limits

- The source's **static type must be a concrete case class** (or enum case /
  tuple). An abstract type parameter fails even with a case-class upper bound —
  `def f[S <: Customer](s: S) = s.edit(r => r.name := "x")` aborts because the
  macro cannot see `S`'s constructor. A generic *class* is fine (`Boxed[A]`
  works; only `A` itself stays opaque), and an `inline def` helper expanded at a
  concrete call site works: `inline def rename[S <: Customer](s: S): S =
  s.edit(r => r.name := "x")`.
- `CanModify` does not help when the source type is unknown: it is a runtime,
  single-focus capability over an optic, while `edit` needs the constructor and
  every field path at compile time. Use `s.modify(f)` when the source type is
  unknown and the focus is known; use `edit` when the structure is known.
- The function of a `~>` is applied during the rebuild, so side effects inside
  it run after the block's other statements; the function value itself is
  evaluated in written order.
- `each` requires a `cats.Functor[F]` instance in scope at the call site.
- The ADT must be **top-level** (or in a package object): the generated
  `new T(...)` has no outer accessor, so an instance-nested case class or enum
  fails to compile ("missing outer accessor"). Move it out of the enclosing
  class/object.

When every path is a direct field of `S`, a multi-field `lens[S](_.a, _.b)`
updates them in one construction too — but it builds a focus / complement
NamedTuple, and it cannot reach nested paths. `edit` has no focus value to build
at all: `CopyBuilderBench` measures the same B/op at steady state (the
NamedTuples are scalar-replaced) and parity-or-better ns/op.

`edit` is deliberately not named `modify`: `CanModify.modify` already exists on
every source type, and a lambda of any result type adapts to `S => Unit`, so a
second `modify` overload would capture the capability form.

