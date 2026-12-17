# One-pass edits (`eo-edit`)

`eo-edit` is a compile-time copy builder: several paths of one value rewritten
in one go, with one construction per rebuilt product node. It is not an optic —
nothing is decoupled or reusable — so it ships as its own opt-in module.

```scala
libraryDependencies += "dev.constructive" %%% "eo-edit" % "@VERSION@"
```

`eo-edit` depends only on `cats-core` and Hearth at compile/runtime — **not on
`eo` (the optics core)**. `eo` and `eo-generics` appear only in its test scope, so
you can use the copy builder next to a project that already uses optics, or on its
own.

> **Trade-off — ergonomics vs. generality.** `edit` buys its syntax by giving up what an
> optic is for. The source must be a concrete case class and every focus a named
> field path, so **both are pinned at the call site**: there is no reusable value
> describing the update, nothing to compose or pass around, and no way to use it
> where only the focus is known (`CanModify`). It is a convenience for "several
> fields of this record, now", not a generalisation of the optic abstraction. Reach
> Choose [multi-field lenses](generics.md#multi-field-lens-lens-s-_-a-_-b) when looking for that
> extra freedom.

## The basics

A `lens` describes a focus; `eo-edit` instead rewrites *several paths* of one
value in one go, with one construction per rebuilt product node and no
intermediate copies. It is not an optic — nothing is decoupled or reusable —
and it is opt-in through its own import:

```scala mdoc:silent
import dev.constructive.eo.edit.*
import dev.constructive.eo.docs.{
  Address,
  Car,
  Coords,
  Crate,
  CrateHolder,
  Drawing,
  Garage,
  Light,
  LightColor,
  Owner,
  Painting,
  Person,
  Phone,
  Sedan,
  Shape,
  Shape2,
  Tally,
  Team,
  Vehicle,
  Zip,
}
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

## Quick reference

| Form | Meaning | Argument |
|---|---|---|
| `root.a := v` | replace the focus | `v: A` |
| `root.a ~> f` | modify with a function of the current value | `f: A => A` |
| `root.sum.pick[C]` | descend into one direct case (partial) | enum, sealed trait, union |
| `root.a.when(p)` | apply the rest of the path only when `p` holds | `p: A => Boolean` |
| `root.items.each` | focus each element | `cats.Functor[F]` |
| `src.edit: root => …` | rebuild once, one construction per node | inline macro |

Values, functions and predicates are evaluated once each, in written order.

## Sums — `pick[Case]`

```scala mdoc
val painting = Painting(Shape.Circle(1.0), "study")

val framed = painting.edit: root =>
  root.shape.pick[Shape.Circle].r := 2.0
  root.shape.pick[Shape.Square].s := 3.0
  root.title ~> (t => t.toUpperCase)

val tiled = Painting(Shape.Square(2.0), "floor").edit: root =>
  root.shape.pick[Shape.Circle].r := 2.0
  root.shape.pick[Shape.Square].s := 3.0
```

`pick` is a *partial* step: when the value is a `Circle` the radius is
rewritten, and every other case passes through unchanged. Both picks can sit in
one block: `framed` is still a `Circle` (radius 2.0) because the `Square` pick
passes over it, and `tiled` is a `Square` (side 3.0) for the symmetric reason.
Several picks on one sum become one `match`; an intermediate sealed trait is
entered by picking it, then picking again inside it.

Nested structure under a case — a product payload, a container payload, an
intermediate sealed trait, a parameterless case:

```scala mdoc
val drawing = Drawing(Shape2.Circle(Coords(1, 2), 3.0))

val shifted = drawing.edit: root =>
  root.shape.pick[Shape2.Circle].c.x := 5

val crate = CrateHolder(Crate.Full(List(1, 2)))

val restocked = crate.edit: root =>
  root.crate.pick[Crate.Full].items.each ~> (_ + 1)

val garage = Garage(Sedan(4))

val compact = garage.edit: root =>
  root.vehicle.pick[Car].pick[Sedan].doors := 2

val blue = Light(LightColor.Blue)

val stillBlue = blue.edit: root =>
  root.color.pick[LightColor.Red.type] := LightColor.Red
```

A case object has no fields, so it is picked with `~>` or a whole-case assignment
(`pick[LightColor.Red.type]`); it matches by equality, not by a type test.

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

A path after `each` descends into the element, so `each.address.street` works:

```scala mdoc
val team = Team(List(Person("Ada", Address("Main", Zip(1, "x")))))

val relocated = team.edit: root =>
  root.members.each.address.street := "Broadway"
```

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
still apply. Several `when`s in one invocation are independent:

```scala mdoc
val polished = dana.edit: root =>
  root.name.when(_.startsWith("D")) := "Zed"
  root.address.street.when(_.nonEmpty) ~> (s => s.toLowerCase)
```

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

## What the macro emits

Names below are illustrative (`__eo$source`, `__eo$value0`, …); the shapes are
what the macro generates.

```scala
// dana.edit: root => root.name := "Dana2"; root.address.zip.code := 7890
val __eo$source = dana
val __eo$value0 = "Dana2"
val __eo$value1 = 7890
new Person(
  name = __eo$value0,
  address = new Address(
    street = __eo$source.address.street,
    zip = new Zip(code = __eo$value1, extension = __eo$source.address.zip.extension),
  ),
)
```

Values and functions are lifted to `val`s in written order. A container is
rebuilt with its `Functor`:

```scala
// owner.edit: root => root.phones.each.number := "000"
owner.phones.map(p => Phone(p.isMobile, "000"))
```

A guard becomes an `if` on the original value; a pick becomes a `match` (a type
test, or equality for a case object):

```scala
// dana.edit: root => root.name.when(_.startsWith("A")) := "Zed"
new Person(
  name = if (dana.name.startsWith("A")) "Zed" else dana.name,
  address = dana.address,
)

// painting.edit: root => root.shape.pick[Shape.Circle].r := 2.0
painting.shape match
  case c: Shape.Circle => Shape.Circle(2.0)
  case other          => other
```

The constructor is used, never `copy`, so enum cases without `copy` work too.

## Benchmarks

`CopyBuilderBench` (in `benchmarks/`) compares each form with the hand-written
equivalent, measured with JMH's `-prof gc` (allocation per call):

| Row | `edit` (B/op) | Hand-written (B/op) |
|---|---|---|
| two-hop product path | 72 | 72 (`copy` chain) |
| two flat fields | 32 | 32 |
| three flat fields | 32 | 32 |
| `pick` | 48 | 48 (`match` + `copy`) |
| `each` | 168 | 168 (`map` + `copy`) |
| `when` | 48 | 48 (`if` + `copy`) |

The copy builder costs what the hand-written code costs: no closure, no focus /
complement NamedTuple, one construction per rebuilt node. ns/op is within noise
of the hand-written rows; the multi-field `lens[S](_.a, _.b)` alternative pays
the same allocation at steady state but still builds its NamedTuple foci.

## Why the anchor is there

A macro argument is typechecked **before** the macro runs, so a bare
`name := "Dana2"` cannot work: `name` has to resolve to something first.
`root` is that something — the source value itself — which also means `:=` is
typed against the field, not against `Any`:

```scala mdoc:fail
dana.edit: root =>
  root.name := 42
```

## Rules

- An assignment is a standalone statement whose left-hand side is a path from
  the anchor (`root.a.b`, `root.sum.pick[Case].field`, `root.list.each.name`).
- A field may be assigned as a whole (`root.address := …`) or field by field,
  never both; no path may be assigned twice.
- Intermediate fields must be case classes (the builder descends through the
  primary constructor). Assign a non-product field as a whole instead.
- `pick[Case]` takes a direct case of the sum (enum, sealed hierarchy, union);
  chain picks for an intermediate sealed trait.
- `each` needs a `cats.Functor[F]` in scope at the call site.
- Two separate assignments may not guard the same prefix (see `when`).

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

