# eo

An **existential optics** library for Scala 3, built on
[cats](https://typelevel.org/cats/).

One `Optic[S, T, A, B, F]` trait, parameterised over a carrier
`F[_, _]`, unifies every optic family. Composition crosses
families through `Composer[F, G]` bridges rather than N² hand-
written `.andThen` overloads.

## Stacking Benefits

What an optic buys you depends on the scale you're working at — and
it compounds.

*At the value level*: a pinpointed operation, cleanly specified.
Name the part you care about and act on it in one line — no `.copy`
chains, no cursor plumbing, no depth tax.

*At the format level*: the same one line, regardless of encoding.
Lens / Prism / Traversal read identically against in-memory trees,
circe `Json` ([eo-circe](integrations/circe.md)), Avro on the wire
([eo-avro](integrations/avro.md)), and raw JSON bytes
([eo-jsoniter](integrations/jsoniter.md)) — where the byte-level
edit is *flat* in document size and decode-modify-encode is
on-demand.

*At the architecture level*: the optic becomes a contract. A module
demands `CanModify[T, Instant]` — proof that doesn't anchor `T` —
and the caller supplies the optic relevant to their particular
context. Truly modular, de-coupled code: optics passed along as
proof of capability contracts across modules
([Capabilities](decisions/capabilities.md)).

The whole ladder runs at hand-written speed — fused hot paths match
or beat what's currently done on large systems, and capability calls
dispatch into the same fused methods ([Benchmarks](benchmarks/README.md)).

Current version: @VERSION@.

## Ergonomics

```scala mdoc:silent
import dev.constructive.eo.*
import dev.constructive.eo.generics.lens
import dev.constructive.eo.docs.{Address, Person, Zip}

val personName    = lens[Person](_.name)
val personAddress = lens[Person](_.address)
val addressStreet = lens[Address](_.street)

val street = personAddress.andThen(addressStreet)
```

```scala mdoc
val alice = Person("Alice", Address("Main St", Zip(12345, "6789")))

street.get(alice)
street.replace("Broadway")(alice)
```

No `.copy` chains, no setter lambdas, no `GenLens` boilerplate. The
`lens` macro works on plain case classes, Scala 3 enums, and union
types alike.

And the part that scales beyond one call site: a function can demand
the *capability* instead of the type. `shout` below knows nothing
about `Person` or `Address` — it asks for proof that a `String` can
be rewritten inside `T`, and any optic with that power is the proof:

```scala mdoc
def shout[T](using CanModify[T, String]): T => T =
  _.modify[String](_.toUpperCase)

shout(using personName)(alice)
shout(using street)(alice)

locally {
  given CanModify[Person, String] = street
  alice.modify[String](_.toUpperCase)
  alice.replace[String]("Broadway")
}
```

One generic function, two different paths — a plain lens or a
composed one, handed over as the proof. The optic passed at the call
site is the entire coupling surface; that contract style is the
library's core habit: [Capabilities](decisions/capabilities.md).

## Further Reading

- [Getting started](getting-started.md) — install + the 60-second
  tour expanded.
- [Library Decisions](decisions/README.md) — why the library is shaped
  the way it is: the [existential encoding](decisions/encoding.md),
  [carriers](decisions/carriers.md), how
  [composition](decisions/composition.md) crosses family boundaries,
  [capabilities](decisions/capabilities.md) (`CanGet` / `CanModify` /
  `CanFold` & co as `using` evidence), and
  [extending eo](decisions/extending.md) with a custom optic tuned for
  your domain's hot path.
- [Optics reference](optics/README.md) — one page per family, with
  runnable examples and the compiler-pinned 11-family
  [composition matrix](optics/README.md#composition-matrix). Also there:
  [fallible writes and builds](optics/fallible.md) and their result
  type [Conditional](optics/conditional.md),
  [MultiFocus](optics/multifocus.md) (container traversal and
  aggregation), [Indexed: Grates and Glasses](optics/indexed.md)
  (fixed-index tabulations) and
  [recursion schemes](optics/schemes.md).
- [Generics](integrations/generics.md) — the `lens[S](_.field)`, `prism[S, A]`, and `plate[S]`
  macros, backed by Hearth — `plate` covers container-wrapped children and,
  over a union type (`plate[Stm | Expr | Var]`), a *Multiplate* for mutually
  recursive families.
- [Circe integration](integrations/circe.md) — `JsonPrism` / `JsonTraversal`,
  cursor-backed navigation into circe `Json` with no full decode.
- [Avro integration](integrations/avro.md) — `AvroPrism` / `AvroTraversal`,
  cursor-backed navigation into Apache Avro `IndexedRecord` with no
  full decode; binary + JSON wire-format input dual.
- [Jsoniter integration](integrations/jsoniter.md) — `JsoniterPrism` /
  `JsoniterTraversal`, byte-cursor navigation directly into
  `Array[Byte]` JSON via jsoniter-scala codecs. Read at
  ~31 ns/op (~105× eo-circe, which parses first), write via splice at
  ~80 ns/op (~90×), on the smallest benched document.
- [Iron integration](integrations/iron.md) — `IronPrism`: every
  runtime-checked Iron refinement `A :| C` as a lawful Prism, for
  plain constraints, `RefinedType` newtypes, and whole containers.
- [chimney integration](integrations/chimney.md) — chimney's derived
  conversions as optics: convert with a `Transformer` / `Iso` /
  `Codec`, then keep going into the target's fields; a fold into
  chimney's result keeps its errors; `.patch` runs chimney at an optic's focus,
  and `.transformFocus` / `.transformImage` build optics written with,
  or returning, another type.
- [Cookbook](cookbook/README.md) — common patterns: option fields,
  composed Lens/Optional, multi-focus modify, JSON path edits, and
  `Plated` + `everywhere` — one optic applied at every depth of a
  tree, AST, or JSON document.
- [Migrating from Monocle](migration-from-monocle.md) — a
  translation table + where EO diverges.
- [References](references/README.md) — the consultancy behind eo, the
  sister projects (cardinality, Fixed), the assumptions and limits, and
  the bibliography.
