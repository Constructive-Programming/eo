# circe integration

The `eo-circe` module adds two path-walking optics for
editing [circe](https://circe.github.io/circe/) JSON without
paying the cost of a full decode / re-encode round-trip.

Coming from circe-optics, monocle-circe, or raw cursors, the
vocabulary maps directly: `codecPrism[Person].address.street` is
the counterpart of `JsonPath.root.address.street.string` and of an
`hcursor.downField("address").downField("street")` chain. The
differences: paths are compile-time checked against the case-class
schema, every step carries a typed `Encoder` / `Decoder` rather
than a stringly key, and writes rebuild in a single walk and
[report every refusal](#when-a-write-is-refused) instead of
dropping it. There is deliberately no dynamic
string-path API — for shapes unknown at compile time, stay on
cursors or reach for `Plated[Json]` (below).

```scala
libraryDependencies += "dev.constructive" %%% "eo-circe" % "@VERSION@"
```

Platforms: JVM, Scala.js, Scala Native.

## Why this exists

The classical Scala JSON-edit pattern is:

```scala
json.as[Person]                       // decode
    .map(p => p.copy(name = p.name.toUpperCase))
    .map(_.asJson)                    // re-encode
```

That decodes every field of `Person`, allocates a fresh
instance, and re-encodes every field — even if only one
leaf is changing. For wide records the work is mostly wasted.

`JsonPrism` / `JsonTraversal` walk a flat path directly through
circe's `JsonObject` / array representation, modifying only
the focused leaf and rebuilding the parents on the way up.
The
[`OrderCirceBench`](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/src/main/scala/dev/constructive/eo/bench/OrderCirceBench.scala)
suite shows the payoff is a *scaling* one, not a constant factor: a
deep scalar edit is **flat in document size** (~0.8 µs whether the record
carries 8 or 512 line items), while `decode → modify → re-encode` scales with
the whole payload — so the gap grows from ~3× on a tiny record to ~190× on a
large one. For a write that touches *every* element of an array, though, both
sides are O(elements) and the cursor walk has no edge (it is ~1.1–1.2× slower,
though it allocates ~35 % less) — reach for the traversal there for composition and diagnostics, not
raw throughput. See the [benchmarks page](../benchmarks/integrations.md)
for the full tables.

## JsonPrism

```scala mdoc:silent
import dev.constructive.eo.circe.codecPrism
import io.circe.Codec
import io.circe.syntax.*
import hearth.kindlings.circederivation.KindlingsCodecAsObject

// The root ADTs — hosted at package level with kindlings-derived
// codecs (their heavy derivations run in compiled sources, and the
// smaller fence-local derivations below run under the raised mdoc
// derivation budget):
//
//   case class Address(street: String, zip: Int)
//   object Address:
//     given Codec.AsObject[Address] = KindlingsCodecAsObject.derived
//
//   case class Person(name: String, age: Int, address: Address)  // ditto
import dev.constructive.eo.docs.circedocs.{Address, Person}
```

Construct a Prism to the root type, then drill into fields.
The `.address.street` sugar is macro-powered — it compiles to
`.field(_.address).field(_.street)`.

```scala mdoc
val alice   = Person("Alice", 30, Address("Main St", 12345))
val json    = alice.asJson
val streetP = codecPrism[Person].address.street

streetP.modify(_.toUpperCase)(json).map(_.noSpacesSortKeys)
```

`modify` returns `Conditional[JsonFailure, Json]`: on success that is
the rewritten `Json` itself (no wrapper, no allocation), and when
the write is refused it is a `Rejection` carrying every reason —
see [When a write is refused](#when-a-write-is-refused). `.map`,
`.fold`, `.toEither`, `.toOption` and `.getOrElse` read it.

One law-level caveat: a *drilled* prism like `streetP` is an
Optional, not a lawful Prism. The focus lives inside a document,
so rebuilding needs the siblings — they are kept on the `Affine`
seam captured during the walk, which is why `modify` / `place`
preserve them. Only the root `codecPrism[S]` is a lawful
full-cover Prism, and `reverseGet` is a genuine build *only*
there — never use it as the write path on a drilled prism (it
would fabricate a document from the focus alone, dropping every
sibling).

Other operations:

```scala mdoc
streetP.get(json)
streetP.getOptionUnsafe(json)
streetP.place("Broadway")(json).map(_.noSpacesSortKeys)
streetP.transform(_.mapString(_.reverse))(json).map(_.noSpacesSortKeys)
```

By default a missing path refuses the write (`ConditionalMode.Strict`); a
lenient prism leaves the Json unchanged instead — see
[Strict and lenient misses](#strict-and-lenient-misses):

```scala mdoc
import io.circe.Json
import dev.constructive.eo.data.ConditionalMode

val stump = Json.obj("name" -> Json.fromString("Alice"))
streetP.modify(_.toUpperCase)(stump)
streetP.withConditionalMode(ConditionalMode.Lenient).modify(_.toUpperCase)(stump).map(_.noSpacesSortKeys)
```

## Array indexing

`.at(i)` drills into the `i`-th element of a JSON array:

```scala mdoc:silent
// Same hosting pattern — kindlings-derived Codec.AsObject on both:
//
//   case class Order(name: String)
//   case class Basket(owner: String, items: Vector[Order])
import dev.constructive.eo.docs.circedocs.{Basket, Order}
```

```scala mdoc
val basket     = Basket("Alice", Vector(Order("X"), Order("Y"), Order("Z")))
val basketJson = basket.asJson
val secondName = codecPrism[Basket].items.at(1).name

secondName.modify(_.toUpperCase)(basketJson).map(_.noSpacesSortKeys)
```

Out-of-range / negative / non-array positions are misses: an
`IndexOutOfRange` / `NotAnArray` rejection when strict, the Json
unchanged when lenient.

## JsonTraversal (`.each`)

`.each` splits the path at the current array focus and returns
a `JsonTraversal` that walks every element. Further `.field` /
`.at` / selectable-sugar calls on the traversal extend the
per-element suffix:

```scala mdoc
val everyName = codecPrism[Basket].items.each.name

everyName.modify(_.toUpperCase)(basketJson).map(_.noSpacesSortKeys)
everyName.getAll(basketJson)
everyName.getAllUnsafe(basketJson)
```

An empty array leaves the Json unchanged. Writes are
**all-or-nothing**: if any element's write is refused, the result
is one `Rejection` carrying every element's failure, and no
partially rewritten document is ever returned. A missing prefix is
a miss like any other (strict: refused; lenient: unchanged), and so
is an element whose focus is missing or does not decode — under
`ConditionalMode.Lenient` that element is skipped and keeps its Json.
`JsonTraversal` is an `Optic` on the `MultiFocus[PSVec]` carrier,
so the generic `.all` / `.foldMap` / `.modify` work on it too.

## Multi-field focus — `.fields(_.a, _.b)`

`.fields(selector1, selector2, ...)` focuses a bundle of named
case-class fields as a Scala 3 `NamedTuple`. Selectors arrive in
selector-order; the NamedTuple type reflects that. Arity must be
≥ 2 — use `.field(_.x)` for a single-field focus.

The focused NamedTuple needs a `Codec.AsObject` of its own, and
neither circe's generic derivation nor this module provides one —
you bring it. The kindlings derivation used throughout this page
(`import hearth.kindlings.circederivation.KindlingsCodecAsObject`,
already in scope from the first fence) does the job, given the
dependency:

```scala
libraryDependencies += "com.kubuszok" %%% "kindlings-circe-derivation" % "0.4.0"
```

A hand-written codec works just as well. Miss it and the `.fields`
macro aborts at compile time, naming the import and dependency in
its hint:

```scala
type NameAge = NamedTuple.NamedTuple[("name", "age"), (String, Int)]
given Codec.AsObject[NameAge] = KindlingsCodecAsObject.derived
```

```scala mdoc:silent
// Compiled in site/src (see samples.scala) rather than expanded here: mdoc
// fences never receive the project's -Xmacro-settings, so this NamedTuple
// derivation ran on kindlings' 5s default and intermittently timed out on a
// cold JVM. The code above is what you would write.
import dev.constructive.eo.docs.NameAgeCodec.given
```

```scala mdoc
val nameAge = codecPrism[Person].fields(_.name, _.age)

nameAge
  .modify(nt => (name = nt.name.toUpperCase, age = nt.age + 1))(json)
  .map(_.noSpacesSortKeys)
```

Full-cover selection — spanning every field of `Person` — still
returns a `JsonFieldsPrism`, **not** an `Iso`. JSON decode can
always fail (the input may not even be a JSON object) so totality
isn't witnessable, and an Iso would misleadingly advertise a
guarantee we cannot provide.

```scala mdoc:silent
type Full = NamedTuple.NamedTuple[("name", "age", "address"), (String, Int, Address)]
given Codec.AsObject[Full] = KindlingsCodecAsObject.derived
```

```scala mdoc
val fullL = codecPrism[Person].fields(_.name, _.age, _.address)
// `fullL` is a JsonFieldsPrism, not a JsonIso — the return type is
// unchanged when coverage is complete.
```

Per-element multi-field focus via `.each.fields` focuses a
NamedTuple on every element of an array:

```scala mdoc:silent
case class Item(name: String, price: Double, qty: Int)
object Item:
  given Codec.AsObject[Item] = KindlingsCodecAsObject.derived

case class MultiBasket(owner: String, items: Vector[Item])
object MultiBasket:
  given Codec.AsObject[MultiBasket] = KindlingsCodecAsObject.derived

type NamePrice = NamedTuple.NamedTuple[("name", "price"), (String, Double)]
given Codec.AsObject[NamePrice] = KindlingsCodecAsObject.derived
```

```scala mdoc
val mbJson = MultiBasket(
  "Alice",
  Vector(Item("x", 1.0, 1), Item("y", 2.0, 2)),
).asJson

codecPrism[MultiBasket]
  .items
  .each
  .fields(_.name, _.price)
  .modify(nt => (name = nt.name.toUpperCase, price = nt.price * 2))(mbJson)
  .map(_.noSpacesSortKeys)
```

## When a write is refused

Every write — `modify` / `transform` / `place` / `transfer` on
`JsonPrism` and `JsonTraversal`, and the generic `.modify` /
`.replace` through the `Optic` supertype — returns
`Conditional[JsonFailure, Json]`. A refusal is a `Rejection` whose
`failures` is a `NonEmptyChain[JsonFailure]`; it is returned for:

- a **miss** under `ConditionalMode.Strict`: the walk's reason
  (`PathMissing`, `NotAnObject`, `NotAnArray`, `IndexOutOfRange`). A
  `.fields` focus reports every missing field — on `transform` and
  `create` too, which never write a `null` for one (under `Lenient`
  they leave the document, or the element, as it is).
- a **focus that does not decode** (`DecodeFailed`), in either
  mode: the focus is there, so it is a read failure, not a miss —
  see [Place and create](#place-and-create).
- a **refusal from your function**: `modify` takes
  `A => Conditional[JsonFailure, A]`, so a plain `A => A` works and
  `Conditional.reject(failure)` refuses that focus.
- a `String` input that does not parse (`ParseFailed`), in either
  mode.

```scala mdoc
import dev.constructive.eo.circe.{JsonFailure, PathStep}
import dev.constructive.eo.data.Conditional

val stumpJson = Json.obj("name" -> Json.fromString("Alice"))
streetP.modify(_.toUpperCase)(stumpJson)

// The caller's function can refuse a focus, too.
val noEmptyStreet: String => Conditional[JsonFailure, String] = s =>
  if s.isEmpty then Conditional.reject(JsonFailure.PathMissing(PathStep.Field("street"))) else s
streetP.modify(noEmptyStreet)(streetP.place("")(json).getOrElse(json))
```

Each `JsonFailure` case carries the `PathStep` at which the walk
refused, plus (for `DecodeFailed`) the underlying circe
`DecodingFailure`:

```scala mdoc
val miss: JsonFailure = JsonFailure.PathMissing(PathStep.Field("street"))
miss.message
```

A traversal collects one failure per refused element, in element
order, and refuses the whole write:

```scala mdoc
val brokenArr = Json.arr(
  Order("x").asJson,
  Json.fromString("oops"), // not an Order
  Order("z").asJson,
)
val brokenBasket =
  Json.obj("owner" -> Json.fromString("Alice"), "items" -> brokenArr)

codecPrism[Basket].items.each.name.modify(_.toUpperCase)(brokenBasket)
```

### Strict and lenient misses

`ConditionalMode` picks what a write that finds no focus returns:

| Mode | A miss returns | Pick it when |
|------|----------------|--------------|
| `ConditionalMode.Strict` (default) | a `Rejection` with the walk's reason | a missing field is a bug you want to hear about |
| `ConditionalMode.Lenient` | the input Json, unchanged | the field is optional and "no focus, no edit" is the intent |

The mode is fixed when the root prism is built —
`codecPrism[S]` is strict, `codecPrism[S](ConditionalMode.Lenient)` (or
`JsonPrism[S](mode)`) picks it explicitly — and every optic derived
from it (`.field`, `.at`, `.each`, `.fields`, `.raw`) keeps it.
`.withConditionalMode(mode)` re-targets an existing optic. A hit costs the
same in both modes, and a lenient miss allocates no rejection.

```scala mdoc
val lenientNames = codecPrism[Basket](ConditionalMode.Lenient).items.each.name
lenientNames.modify(_.toUpperCase)(brokenBasket).map(_.noSpacesSortKeys)
```

Under `Lenient`, the element that is not an `Order` keeps its Json
and the others are rewritten — the traversal's "no focus, no edit".
A refusal from your function is still a refusal in either mode.

### Place and create

A `JsonPrism[A]` is two optics fused: a path into the document
(`.raw`, an Optional onto the `Json` there) and the codec for `A`.
The whole-focus writes differ in which of the two they use:

| Write | Old focus | A focus that does not decode |
|-------|-----------|------------------------------|
| `place(a)` / `replace(a)` | decoded (`modify(_ => a)`) | refused with `DecodeFailed`, in either mode |
| `create(a)` | not read | overwritten |

`place` is a partial put: it writes where the focus reads. `create`
encodes `a` and writes it at the path, whatever is there — it is
`raw.replace(encode(a))`, and it pays for no decode. A missing path
follows the mode for both.

```scala mdoc
val corruptStreet = streetP.raw.replace(Json.fromInt(1))(json).getOrElse(json)

streetP.place("Broadway")(corruptStreet)
streetP.withConditionalMode(ConditionalMode.Lenient).modify(_.toUpperCase)(corruptStreet)
streetP.create("Broadway")(corruptStreet).map(_.noSpacesSortKeys)
```

### Reads keep their `Ior`

Reads are unchanged: `get` returns `Ior[Chain[JsonFailure], A]`
(`Ior.Left(chain)` when nothing can be read) and `getAll` returns
`Ior[Chain[JsonFailure], Vector[A]]`, where `Ior.Both` lists the
elements that did not decode next to the ones that did.
`getOptionUnsafe` / `getAllUnsafe` are the silent reads, and the
generic `getOption` / `foldMap` work through the `Optic` supertype.
So does `read`, the [fallible read](../optics/conditional.md#reading-the-reason-read)
every fallible optic has: one `Conditional[JsonFailure, Option[A]]`,
the focus or the rejection a write would return.

```scala mdoc
codecPrism[Basket].items.each.name.getAll(brokenBasket)
streetP.get(stumpJson)
streetP.read(stumpJson)
```

### Failure flow

```mermaid
flowchart TD
  input["Json | String input"] --> parsed{parses?}
  parsed -- "no (String only)" --> parseFail["ParseFailed"]
  parseFail --> rejected(["Rejection"])
  parsed -- yes --> walk{walk + decode}
  walk -- "field on non-object" --> notObj["NotAnObject"]
  walk -- "field absent" --> pathMissing["PathMissing"]
  walk -- "at on non-array" --> notArr["NotAnArray"]
  walk -- "index out of range" --> idxOOR["IndexOutOfRange"]
  walk -- "decoder refused" --> decodeFail["DecodeFailed"]
  notObj --> mode{ConditionalMode}
  pathMissing --> mode
  notArr --> mode
  idxOOR --> mode
  decodeFail --> mode
  mode -- Strict --> rejected
  mode -- Lenient --> unchanged(["input Json"])
  walk -- "focus found" --> f{"your function"}
  f -- "Conditional.reject(e)" --> rejected
  f -- "new focus" --> written(["rewritten Json"])
```

For a traversal the walk runs per element; any element that ends
in a rejection makes the whole write one `Rejection` with every
element's failures.

## String input — parse on the fly

Every edit and read method on `JsonPrism` / `JsonTraversal`
accepts `Json | String` as the source. When you hand in a
`String`, the library parses it first and reports a parse error as
a `ParseFailed` failure — in the write's `Rejection`, or in the
read's `Ior.Left`.

```scala mdoc:silent
val incoming: String =
  """{"name":"Alice","age":30,"address":{"street":"Main St","zip":12345}}"""

val upperName = codecPrism[Person].field(_.name).modify(_.toUpperCase)
```

```scala mdoc
// Happy path: parsed, modified.
upperName(incoming).map(_.noSpacesSortKeys)

// Parse failure: a Rejection with JsonFailure.ParseFailed(_).
upperName("not json at all").isRejected
```

The parse cost is zero when the input is already a `Json`; it's one
`io.circe.parser.parse` invocation when it's a `String`. An
unparseable `String` is refused under both `ConditionalMode`s: there is no
input Json to pass through. (`getOptionUnsafe` / `getAllUnsafe` read
it as `Json.Null`, which no focus matches.)

## Migrating from the `Ior` writes and `*Unsafe` (2.0)

2.0 removes the `Ior`-bearing write tier and the silent `*Unsafe`
writes. Reads are unchanged.

| Before (1.x) | After (2.0) |
|--------------|-------------|
| `modify(f): (Json \| String) => Ior[Chain[JsonFailure], Json]` | `modify(f): (Json \| String) => Conditional[JsonFailure, Json]` (also `transform`, `place`, `transfer`) |
| `Ior.Right(json)` | `json` itself |
| `Ior.Both(chain, inputJson)` on a miss | strict: `Rejection(chain)`; lenient: the input Json. A focus that does not decode is `Rejection(DecodeFailed)` in both |
| `place(a)` on a focus that may not decode | `create(a)` (no decode; `place` is now `modify(_ => a)`) |
| `Ior.Both(chain, partialJson)` on a traversal | strict: `Rejection(every element's failures)`, no partial Json; lenient: the rewritten Json, unfocusable elements kept |
| `modifyUnsafe(f)` / `transformUnsafe` / `placeUnsafe` / `transferUnsafe` | `codecPrism[S](ConditionalMode.Lenient)…modify(f)` (or `.withConditionalMode(ConditionalMode.Lenient)`), then `.getOrElse(input)` |
| `Optic[Json, Json, A, A, Affine]` | `Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A], Affine]` |
| `lens.andThen(jsonPrism)` | `lens.andThen(jsonPrism)`, writing `Conditional[JsonFailure, S]` (`andThen` implies `lens.conditional[JsonFailure]`) |
| `CanModify[T, A]` evidence from a `JsonPrism` | `CanWrite[T, JsonFailure, A]` (`t.write[JsonFailure, A](f)`) |

## Recursive edits — `Plated[Json]`

Sometimes the edit isn't at a fixed path but *everywhere*: redact
every field named `ssn` at any depth, uppercase every string,
round every number. `Plated[Json]` makes `Json` a recursive
self-traversal — the immediate children of a node are an array's
elements or an object's field values — so the
[`Plated`](../cookbook/navigating-structures.md#visit-across-whole-trees) combinators walk the whole document:

```scala mdoc:silent
import dev.constructive.eo.circe.given
import dev.constructive.eo.optics.{Plated, Prism}
import io.circe.Json
```

```scala mdoc
val doc = Json.obj(
  "name" -> Json.fromString("alice"),
  "tags" -> Json.arr(Json.fromString("x"), Json.fromString("y")),
)

// Uppercase every string anywhere in the document, recursively.
Plated
  .transform[Json](j => j.asString.fold(j)(s => Json.fromString(s.toUpperCase)))(doc)
  .noSpacesSortKeys

// Every sub-node, self first.
Plated.universe(doc).length
```

Better still, `Plated.everywhere[Json]` turns that whole-tree walk into
a *composable optic*: build the focus once as an ordinary `Prism`, then
`.andThen` it onto `everywhere` and the `.modify` runs at every depth —
the same `.andThen` / `.modify` vocabulary the rest of this page uses
for a single path, now reaching the entire document:

```scala mdoc:silent
// A Prism focusing any Json string leaf.
val jsonString = Prism.optional[Json, String](_.asString, Json.fromString)

// One optic, every depth: uppercase every string in the tree.
val everyString = Plated.everywhere[Json].andThen(jsonString)
```

```scala mdoc
everyString.modify(_.toUpperCase)(doc).noSpacesSortKeys
```

`transform` / `rewrite` / `universe` / `everywhere` are all stack-safe
to any depth (`transform` / `everywhere` on a call-stack/heap-machine
hybrid, `universe` on a worklist, `rewrite` trampolined through
`cats.Eval` so even a long re-fire chain won't overflow), so a deep
document is safe. See the [cookbook Plated recipe](../cookbook/navigating-structures.md#visit-across-whole-trees) for the
data-type side of the same API.

## Working Json-first — migrating a Decoder-materialised model

Two usage modes — pick deliberately:

- **Layer on an existing model** (hot-path edits): keep decoding
  your case class where the whole record matters, and use a prism
  for the one or two fields on the hot path.
- **Replace the materialised model** (optics-as-evidence): the
  `Json` — or the wire `String`, parsed on the fly — *is* the data
  structure. `json.as[Whole]` never runs; do not go looking for a
  whole-document decode step — not needing one is the point. Hold
  the `Json` and read/write individual fields through
  `codecPrism`, and let the consuming code follow the standard
  doctrine —
  [consume via capability, construct via optic](../decisions/capabilities.md).

Signatures demand the weakest capability that covers what they do;
the prism *is* the evidence, so the `Json` holder slots into
functions that never name the optic or circe:

```scala mdoc:silent
import dev.constructive.eo.*

// Knows NOTHING about JSON, circe, or this library's optics —
// only that a String street can be rewritten inside a T, by a
// write that may be refused for a reason E. That generic T is what
// buys you: unit-testing the logic with a plain case class + a
// lens lifted by `.conditional[E]`, and re-using the same function for
// the materialised model, the Json, or any other T with the
// evidence.
def widenStreet[T, E](t: T)(using CanWrite[T, E, String]): Conditional[E, T] =
  t.write[E, String](_ => "Broadway")

// The prism given IS the capability evidence for T = Json
// (one optic given per (S, A) pair — the coherence rule applies):
given dev.constructive.eo.circe.JsonPrism[String] = streetP
```

```scala mdoc
widenStreet(json).map(_.noSpacesSortKeys)
json.write[JsonFailure, String](_.toUpperCase).map(_.noSpacesSortKeys)
```

The same consumer serves the mode-1 materialised model unchanged —
an [eo-generics lens](generics.md) on the case class, lifted with
`.conditional[E]`, is equally valid evidence, which is also the natural
way to unit-test it.

## When to reach for which

| Task                                                  | Use                       |
|-------------------------------------------------------|---------------------------|
| Edit one leaf deep in a JSON tree                     | `JsonPrism` via `.address.street` sugar |
| Edit element `i` of a JSON array                      | `codecPrism[…].items.at(i).…` |
| Edit every element of a JSON array                    | `codecPrism[…].items.each.…` + `modify` |
| Read every element's focus                            | `codecPrism[…].items.each.…` + `getAll` |
| Edit multiple fields atomically                       | `codecPrism[…].fields(_.a, _.b).modify(...)` |
| Find out why a write did nothing                      | `.modify(...)` on a strict prism (the default) — read the `Rejection`'s failures |
| Edit only where the field exists, silently            | `codecPrism[S](ConditionalMode.Lenient)…modify(...)` |
| Edit the whole root record (and you have a Codec)     | `codecPrism[Person].modify(f)` |
| Keep the wire Json as the model (no whole-document decode) | hold `Json` + `codecPrism`; consumers demand `CanGetOption` / `CanWrite` |

For the full failure-mode matrix (missing paths, non-array
focuses, empty collections, out-of-range indices), see the
behaviour
[suite](https://github.com/Constructive-Programming/eo/blob/main/circe/src/munit/scala/dev/constructive/eo/circe/JsonPrismSuite.scala).
