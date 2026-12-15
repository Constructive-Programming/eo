# Avro integration

The `eo-avro` module adds two cursor-backed optics for
editing [Apache Avro](https://avro.apache.org/) records without
paying the cost of a full decode / re-encode round-trip.

```scala
libraryDependencies += "dev.constructive" %% "eo-avro" % "@VERSION@"
```

Platforms: JVM only.

**Optional dependencies.** Three sub-packages need a library that
`eo-avro` does not bring in. Add it yourself when you use that
sub-package:

| Sub-package | Bridge | Add |
|---|---|---|
| `dev.constructive.eo.avro.circe` | Avro ↔ circe `Json` ([`AvroJson`](#circe-bridge-avrojson), cursor faces) | `"io.circe" %% "circe-core" % "0.14.17"`, plus `"dev.constructive" %% "eo-circe" % "@VERSION@"` for the cursor faces |
| `dev.constructive.eo.avro.jsoniter` | Avro ↔ JSON bytes (`AvroJsoniter`, cursor faces) | `"com.github.plokhotnyuk.jsoniter-scala" %% "jsoniter-scala-core" % "2.43.0"`, plus `"dev.constructive" %% "eo-jsoniter" % "@VERSION@"` for the cursor faces |
| `dev.constructive.eo.avro.vulcan` | `vulcan.Codec` ↔ `AvroCodec` ([`AvroVulcan`, `asVulcan`](#vulcan-codecs-avrovulcan)) | `"com.github.fd4s" %% "vulcan" % "1.14.1"` |

The versions are the ones eo builds against.

## Why this exists

Avro lives in streaming pipelines: Kafka topics, S3 sinks, Schema
Registry-backed services. Payloads arrive on the wire as
`Array[Byte]` (binary) or `String` (Avro JSON), each one carrying
its own schema. The classical Scala edit pattern is:

```scala
codec.decode(bytes).map { p =>
  p.copy(name = p.name.toUpperCase)
}.map(codec.encode)
```

That decodes every field of `Person`, allocates a fresh
instance, and re-encodes every field — even when only one
leaf is changing. For wide records the work is mostly wasted,
and the whole pipeline budget is spent on serialisation rather
than on whatever business logic the consumer actually wants to
run.

`AvroPrism` is a byte-carried optic
(`Optic[Array[Byte], Array[Byte], A, A, Affine]`): it locates the
focused field's byte span in the binary payload, decodes only that
slice on read, and splices the re-encoded focus back in place on
write — no record materialised. When you hold a parsed
[`IndexedRecord`](https://avro.apache.org/docs/current/api/java/org/apache/avro/generic/IndexedRecord.html)
instead, `.record` flips the same drilled optic to a record-carried
face (`AvroRecordPrism` / `AvroRecordTraversal`) that walks the record,
modifying only the focused leaf and rebuilding the parents on the
way up. The
[`OrderAvroBench`](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/src/main/scala/dev/constructive/eo/bench/OrderAvroBench.scala)
suite documents the speedup against the kindlings-avro-derivation
codec round-trip — see the [benchmarks page](../benchmarks/integrations.md) for the
full table.

The codec backend is
[kindlings-avro-derivation](https://github.com/MateuszKubuszok/kindlings-avro-derivation)
0.4.0; eo-avro pins apache-avro 1.12.2. eo-avro wraps the
kindlings `AvroEncoder[A]` / `AvroDecoder[A]` / `AvroSchemaFor[A]`
triplet in a single [`AvroCodec[A]`](https://github.com/Constructive-Programming/eo/blob/main/avro/src/main/scala/dev/constructive/eo/avro/AvroCodec.scala)
typeclass so user code summons one thing per type.

## AvroPrism

```scala mdoc:silent
import dev.constructive.eo.avro.{AvroCodec, codecPrism}

// The ADTs — hosted at package level with their kindlings-derived
// codec triplets (heavy derivation macros run in compiled sources,
// not mdoc fences):
//
//   case class Address(street: String, zip: Int)
//   object Address:
//     given AvroEncoder[Address] = AvroEncoder.derived
//     given AvroDecoder[Address] = AvroDecoder.derived
//     given AvroSchemaFor[Address] = AvroSchemaFor.derived
//
//   case class Person(name: String, age: Int, address: Address)  // ditto
import dev.constructive.eo.docs.avrodocs.{Address, Person}
```

Construct a Prism to the root type, then drill into fields.
The `.address.street` sugar is macro-powered — it compiles to
`.field(_.address).field(_.street)`. The input at hand below is a
parsed `GenericRecord`, so the examples flip to the record-carried
face with `.record` (bytes input needs no flip — the prism itself
is the byte optic):

```scala mdoc
import org.apache.avro.generic.GenericRecord

val alice   = Person("Alice", 30, Address("Main St", 12345))
val record  = summon[AvroCodec[Person]].encode(alice).asInstanceOf[GenericRecord]
val streetP = codecPrism[Person].address.street

streetP.record.modify(_.toUpperCase)(record)
  .map(_.asInstanceOf[GenericRecord].get("address"))
```

On the record face `modify` returns
`Conditional[AvroFailure, IndexedRecord]`: on success that is the
rewritten record itself (no wrapper, no allocation), and when the
write is refused it is a `Rejection` carrying every reason — see
[When a write is refused](#when-a-write-is-refused). `.map`,
`.fold`, `.toEither`, `.toOption` and `.getOrElse` read it, the
same surface as `JsonPrism`'s writes. `AvroRecordPrism` is itself an
`Optic[IndexedRecord, Conditional[AvroFailure, IndexedRecord], A,
Conditional[AvroFailure, A], Affine]`, so `.getOption` and
`.replace` (and capability-driven composition) work on it directly.

A write whose NEW value the codec refuses to encode is refused too,
with `AvroFailure.EncodeRefused(step, cause)` at the focus — never a
silent no-op, on every face.

Other operations:

```scala mdoc
streetP.record.getOption(record)
streetP.record.place("Broadway")(record)
  .map(_.asInstanceOf[GenericRecord].get("address"))
// transform hands over the raw record at a record focus
codecPrism[Person].address.record.transform(any => any)(record).map(_.getSchema.getName)
```

By default a missing path refuses the write (`ConditionalMode.Strict`);
a lenient prism passes the record through unchanged instead — see
[Strict and lenient misses](#strict-and-lenient-misses):

```scala mdoc
import org.apache.avro.generic.GenericData
import dev.constructive.eo.data.ConditionalMode

// A stump record carrying only `name` and `age` — the `address`
// slot is null at the schema-allocated position.
val stumpSchema = summon[AvroCodec[Person]].schema
val stump = new GenericData.Record(stumpSchema)
stump.put(stumpSchema.getField("name").pos, "Alice")
stump.put(stumpSchema.getField("age").pos, 30)
// `address` left null — the walker hits `NotARecord` at that step.

streetP.record.modify(_.toUpperCase)(stump)
streetP.withConditionalMode(ConditionalMode.Lenient).record.modify(_.toUpperCase)(stump)
  .toOption.exists(_ eq stump)
```

## Field navigation reads the CODEC — `.fieldNamed` is the escape hatch

`.field(_.x)` — and equally `.fields(...)`, the dynamic sugar and
the `.each.field` traversal siblings, which all share one resolver —
maps the case-class field `x` to whatever schema field the codec
actually emitted for it. Resolution happens once, at prism
construction, off the cached schema, at zero per-operation cost, by
three rungs:

0. **By differential probe of the codec.** The parent codec is
   encoded twice — a baseline instance of the parent case class and
   one that differs in exactly the field being resolved — and the two
   records are diffed. The slot that moved **and holds that field's
   own value** is the field's column. That is measurement rather than
   inference, so it reaches the shapes the two rungs below cannot: a
   field list that renames beyond recognition *and* reorders, two
   same-physical-type columns renamed and reversed, and a schema
   column that bears a case field's name while holding something else
   (a derived public id, a stale legacy column). It runs first
   because it is ground truth; the two rungs below are what answers
   when it abstains.

   Sentinels are synthesised for the standard Scala/Avro type space —
   primitives, `String`, `Array[Byte]`, `ByteBuffer`, `BigDecimal`,
   `UUID`, `java.time` values, options, collections, maps, `Either`,
   nested case classes and enums. When a field's type has none (an
   opaque or refined type, a recursive ADT) or the codec refuses the
   sentinel (a validating encoder), the probe abstains and the next
   two rungs answer exactly as they always did. The verdict is cached
   per codec and case field, so a `def`-shaped optic pays one lookup,
   not two encodes. `.fields(...)` uses the weaker "exactly one slot
   moved" verdict, because it holds no per-field codec to compare a
   slot against.

1. **By name, all-or-nothing.** If every case field of the parent
   maps to a distinct schema field — exactly, or uniquely up to
   `_` / `-` / `.` and case — the codec has named the whole
   correspondence, so `x`'s answer is read off that map. Partial or
   colliding coverage is treated as no signal and the rung abstains
   for every field: one lucky match on a schema whose other columns
   are legacy is how a working call site gets re-aimed at the wrong
   column.
2. **By declaration position** — the i-th case field is the i-th
   schema field. This is where a name transform lands (a kindlings
   snake-case or custom `transformFieldNames` config, a vulcan
   per-field override map), because a transform removes the literal
   Scala name by construction.

The positional rung is right exactly when the codec's schema is
**positionally 1:1** with the case class. Kindlings-derived codecs
are, by construction. A hand-written or `vulcan.Codec` field list
need not be — a computed/derived column, a dropped field or a
reordered list all break it — and before the name rung existed
every `.field(_.x)` from the divergence onward read and wrote the
**wrong slot**, silently, on both faces.

What nothing above can see is a field the codec **never writes**: no
slot holds its value, so the probe finds no column and abstains, and
position keeps its old answer (which may be a derived column that
merely moves with the field, or a sibling). There is no column to aim
at, and `.fieldNamed[B]("schema_name")` — which bypasses resolution
entirely and is itself checked against the schema — cannot invent one
either. Use the hatch for a column whose name you know, and the codec
for everything else.

Behaviour change in this release: a hand-written codec that
*permutes* the Scala names (writes case field `a` into a schema field
literally named `b`, and vice versa) used to resolve correctly by
position, then wrongly by name in the previous release, and now
resolves correctly again — the probe reads the slot the value
actually lands in. That shape is the one place the name rung made
things worse than 0.15.1, and the probe is what retires it.

Map keys are data, not schema-named fields — they keep their
literal key.

## Array indexing

`.at(i)` drills into the `i`-th element of an Avro `array<T>`:

```scala mdoc:silent
// Same hosting pattern — derived codec triplets on both:
//
//   case class Order(name: String)
//   case class Basket(owner: String, items: List[Order])
import dev.constructive.eo.docs.avrodocs.{Basket, Order}
```

```scala mdoc
val basket = Basket("Alice", List(Order("X"), Order("Y"), Order("Z")))
val basketRec =
  summon[AvroCodec[Basket]].encode(basket).asInstanceOf[GenericRecord]
val secondName = codecPrism[Basket].items.at(1).name

secondName.record.getOption(basketRec)
secondName.record.modify(_.toUpperCase)(basketRec)
  .map(_.asInstanceOf[GenericRecord].get("items").toString)
```

Out-of-range / negative / non-array positions are misses
(`IndexOutOfRange` / `NotAnArray` / `PathMissing`): a strict prism
refuses the write with the walk's reason, a lenient one passes the
record through unchanged.

## AvroTraversal (`.each`)

`.each` splits the path at the current array focus and returns
an `AvroTraversal` that walks every element. Further `.field` /
`.at` / `.union[Branch]` / `.fields(...)` / selectable-sugar
calls on the traversal extend the per-element suffix — the same
drill surface as the prism, applied per element (e.g.
`entries.each.union[Cash]` narrows every element to its `Cash`
branch, folding the ones that are `Cash` and leaving the rest).
Like the prism, the traversal is byte-carried
by default — `.foldMap` / `.modify` operate on `Array[Byte]`
directly, splicing every element's focus in one pass — and `.record`
flips to the record-carried face:

```scala mdoc
val everyName = codecPrism[Basket].items.each.name

everyName.record.modify(_.toUpperCase)(basketRec)
  .map(_.asInstanceOf[GenericRecord].get("items").toString)
everyName.record.getAll(basketRec)
```

A traversal write is all-or-nothing. An empty array writes the
record unchanged; a prefix that does not reach the array is a miss
(refused under `Strict`, passed through under `Lenient`); and when
any element refuses, the whole write is one `Rejection` listing
every element's failures, in element order — no partially written
record comes back. Under `Lenient`, an element that has no focus
(a union element on another branch, say) keeps its value and the
others are rewritten; an element whose focus is there but does not
decode, or whose new value does not encode, still refuses the
write. Payloads whose arrays use
the byte-sized (negative-count) block framing are readable as-is
and RE-FRAMED on write: the array region is rebuilt as one
canonical positive-count block with the splices applied.

## Multi-field focus — `.fields(_.a, _.b)`

`.fields(selector1, selector2, ...)` focuses a bundle of named
case-class fields as a Scala 3 `NamedTuple`. Selectors arrive in
selector-order; the NamedTuple type reflects that. Arity must be
≥ 2 — use `.field(_.x)` for a single-field focus.

```scala mdoc:silent
// Hosted alongside the ADTs (top-level givens, imported explicitly):
//
//   type NameAge = NamedTuple.NamedTuple[("name", "age"), (String, Int)]
//   given AvroEncoder[NameAge] = AvroEncoder.derived   // + Decoder + SchemaFor
import dev.constructive.eo.docs.avrodocs.given
```

Naming the NamedTuple codec like that is **optional** — with no
given in scope the macro's summon auto-derives one through
kindlings. Declaring it is still worth it when several `.fields`
covers share a shape (one derivation instead of one per call
site), or when the selection reaches a `union`-shaped slot: a
kindlings-derived NamedTuple codec re-derives every *named* type
inside the selection under the Scala package namespace, which an
enclosing union will refuse. Name the codec (or drill with
`.field`) in that case.

**The 22-selector ceiling is gone.** Up to 22 selectors the
NamedTuple's value tuple is spelled `TupleN` and the derivation
backend builds it with that tuple's constructor; at 23 or more there
is no `TupleN` spelling left — the value tuple *is* a `*:` cons
chain — and kindlings ≥ 0.3.2 / hearth ≥ 0.4.2 build that through
`Tuple.fromArray`. (Earlier pins could not, which is why this page
documented a 22-selector ceiling until the 0.4.2 / 0.3.2 bump.)

That does **not** mean "no ceiling". Two limits remain, and the
second one will bite you long before the first:

*The hard limit is 254 selectors.* `.fields` selects from a case
class, and the JVM caps a parameter list at 254 slots, so a
255-field case class does not compile at all — `Platform
restriction: a parameter list's length cannot exceed 254`, raised
on the case class itself, before `.fields` is ever reached. 254 is
therefore permanent, not a backend detail.

*The practical limit is your compiler's stack.* The derivation
recurses per field, so the reachable arity is set by `-Xss` on the
compile thread. Measured on the same probe, varying only `-Xss`:

| `-Xss`  | where it comes from            | derived (selectors) | overflowed (selectors) |
|---------|--------------------------------|---------|------------|
| `1m`    | JVM default                     | 32      | 36         |
| `2m`    | —                               | 66      | 100        |
| `4m`    | sbt's own launcher default      | 150     | 254        |
| `8m`    | this repo's `.jvmopts`          | 254     | — (hard limit reached) |

This repo sets `-Xss8m`, which is why its own suites reach 254 —
but **the published artifact cannot carry a `-Xss` for you**. On a
default 1 MB compile thread a wide `.fields` starts overflowing
between 32 and 36 selectors, barely past the old ceiling. If you
hit a `StackOverflowError` while widening a cover, raise `-Xss` in
*your* build before concluding the cover is too wide.

Compile *time* is the third cost: the derivation grows
superlinearly in arity, so a wide cover may also want a higher
`-Xmacro-settings:avroDerivation.timeout` — note the **unit
suffix**, e.g. `=30s`. kindlings parses that value with a regex
that requires `ms`/`s`/`m`; a bare `=30` does not match and is
silently discarded, leaving the 5 s default in force.

```scala mdoc
val nameAge = codecPrism[Person].fields(_.name, _.age)

nameAge
  .record
  .modify(nt => (name = nt.name.toUpperCase, age = nt.age + 1))(record)
  .map(_.asInstanceOf[GenericRecord].get("name"))
```

Full-cover selection — spanning every field of `Person` — still
returns an `AvroPrism` (fields-focused), **not** an `Iso`. Avro decode can
always fail (the input may not even be record-shaped, the codec
may refuse a field, the union branch may not match) so totality
isn't witnessable, and an Iso would misleadingly advertise a
guarantee we cannot provide.

Per-element multi-field focus via `.each.fields` focuses a
NamedTuple on every element of an array — same shape as
`JsonTraversal`'s `.each.fields`, just over the Avro carrier.

## Union branches — `.union[Branch]`

Avro's schema-driven `union<...>` types — including the standard
`Option[A]` encoding as `union<null, A>` and sealed-trait sums —
demand a per-branch resolution step. eo-avro spells this as
`.union[Branch]`:

```scala mdoc:silent
// Hosted with a derived codec triplet, like the ADTs above:
//
//   case class Transaction(id: String, amount: Option[Long])
import dev.constructive.eo.docs.avrodocs.Transaction
```

```scala mdoc
val txRec = summon[AvroCodec[Transaction]]
  .encode(Transaction("t-1", Some(42L))).asInstanceOf[GenericRecord]

val amountP = codecPrism[Transaction].field(_.amount).union[Long]

amountP.record.modify(_ + 1L)(txRec)
  .map(_.asInstanceOf[GenericRecord].get("amount"))
```

`.union[Branch]` works against `Option[A]` (`union<null, A>`),
sealed-trait sums (`union<RecordA, RecordB, ...>`), Scala 3 enums,
and Scala 3 untagged unions `A | B | C` (`Branch` must be one of the
members). Kindlings derives the same `union<...>` schema for an
untagged-union field as for a sealed trait, so the branch resolves at
runtime off `AvroCodec[Branch].schema.getFullName` the same way. When
the runtime value sits on a different branch than the requested one,
the walker surfaces `AvroFailure.UnionResolutionFailed` carrying the
schema-declared alternatives so the caller can route on the mismatch.

## When a write is refused

Every write — `modify` / `transform` / `place` / `transfer` /
`create` on `AvroPrism`, `AvroTraversal` and their `.record` faces,
and the generic `.modify` / `.replace` through the `Optic`
supertype — returns `Conditional[AvroFailure, T]` (`T` is the input
type: `Array[Byte]` for the byte optics, `IndexedRecord` behind
`.record`). A refusal is a `Rejection` whose `failures` is a
`NonEmptyChain[AvroFailure]`; it is returned for:

- a **miss** under `ConditionalMode.Strict`: the walk's reason
  (`PathMissing`, `NotARecord`, `NotAnArray`, `IndexOutOfRange`,
  `UnionResolutionFailed`). A `.fields` focus reports every missing
  field.
- a **focus that does not decode** (`DecodeFailed`), in either
  mode: the focus is there, so it is a read failure, not a miss —
  see [Place and create](#place-and-create).
- a **new value the codec refuses to encode** (`EncodeRefused`), in
  either mode.
- a **refusal from your function**: `modify` takes
  `A => Conditional[AvroFailure, A]`, so a plain `A => A` works and
  `Conditional.reject(failure)` refuses that focus.
- an input that does not parse (`BinaryParseFailed` for bytes,
  `JsonParseFailed` for an Avro JSON `String`), and a byte path the
  splice walk cannot address (`UnsupportedSpanStep`), in either
  mode: there is no input to pass through.

```scala mdoc
import dev.constructive.eo.avro.{AvroFailure, PathStep}
import dev.constructive.eo.data.Conditional

streetP.record.modify(_.toUpperCase)(stump)

// The caller's function can refuse a focus, too.
val noEmptyStreet: String => Conditional[AvroFailure, String] = s =>
  if s.isEmpty then Conditional.reject(AvroFailure.PathMissing(PathStep.Field("street"))) else s
streetP.record.modify(noEmptyStreet)(streetP.record.place("")(record).getOrElse(record))
```

A rejection is never a legitimate focus: an optic never hands one
to your function, and a value that is a `Rejection` is never
written.

### The encode SPI

`AvroCodec[A].encode` returns `Conditional[Throwable, Any]`: the
Avro datum, or why the codec refuses the value. Nothing throws
across it. A codec whose encode can fail (a vulcan codec, a
refinement, a hand-written one) rejects; an optic writing through
it turns the rejection into `EncodeRefused` at the focus, and the
standalone `AvroCodec.encodeValue` into `EncodeFailed`.

```scala mdoc
import org.apache.avro.Schema

// A codec that refuses empty strings.
val nonEmpty: AvroCodec[String] = new AvroCodec[String]:
  val schema: Schema = Schema.create(Schema.Type.STRING)
  def encode(a: String): Conditional[Throwable, Any] =
    if a.isEmpty then Conditional.reject(new IllegalArgumentException("empty")) else a
  def decodeEither(any: Any): Either[Throwable, String] = Right(String.valueOf(any))

AvroCodec.encodeValue("")(using nonEmpty).left.map(_.message)
```

### Strict and lenient misses

`ConditionalMode` picks what a write that finds no focus returns:

| Mode | A miss returns | Pick it when |
|------|----------------|--------------|
| `ConditionalMode.Strict` (default) | a `Rejection` with the walk's reason | a missing field is a bug you want to hear about |
| `ConditionalMode.Lenient` | the input, unchanged | the field is optional and "no focus, no edit" is the intent |

The mode governs absence only. A focus that is there but does not
decode, a new value that does not encode, and an input that does
not parse refuse in both modes.

The mode is fixed when the root prism is built — `codecPrism[S]` is
strict, `codecPrism[S](ConditionalMode.Lenient)` picks it explicitly
— and every optic derived from it (`.field`, `.at`, `.each`,
`.fields`, `.union`, `.record`, the `.json` face) keeps it.
`.withConditionalMode(mode)` re-targets an existing optic. A hit
costs the same in both modes, and a lenient miss allocates no
rejection.

```scala mdoc
codecPrism[Person](ConditionalMode.Lenient).address.street.record
  .modify(_.toUpperCase)(stump).toOption.exists(_ eq stump)
```

### Place and create

An `AvroPrism[A]` is two things fused: a path into the record and
the codec for `A`. The whole-focus writes differ in which of the
two they use:

| Write | Old focus | A focus that does not decode |
|-------|-----------|------------------------------|
| `place(a)` / `replace(a)` | decoded (`modify(_ => a)`) | refused with `DecodeFailed`, in either mode |
| `create(a)` | not read | overwritten |

`place` is a partial put: it writes where the focus reads.
`create` encodes `a` and writes it at the focus's address, whatever
is there, and pays for no decode. A missing path follows the mode
for both, and a refused encode is `EncodeRefused` for both.

```scala mdoc
streetP.record.create("Broadway")(record)
  .map(_.asInstanceOf[GenericRecord].get("address"))
```

### Reads keep their `Ior`

Reads are unchanged: `.record.get` returns
`Ior[Chain[AvroFailure], A]` (`Ior.Left(chain)` when nothing can be
read) and `.record.getAll` returns
`Ior[Chain[AvroFailure], Vector[A]]`, where `Ior.Both` lists the
elements that did not decode next to the ones that did. The
generic `getOption` / `foldMap` work through the `Optic` supertype,
and so does `read`, the [fallible read](../optics/conditional.md#reading-the-reason-read):
one `Conditional[AvroFailure, Option[A]]`, the focus or the rejection
a write would return.

```scala mdoc
streetP.record.get(stump)
streetP.record.read(stump)
```

### Failure flow

```mermaid
flowchart TD
  input["IndexedRecord | Array[Byte] | String"] --> parsed{parses?}
  parsed -- "no (Array[Byte])" --> binFail["BinaryParseFailed"]
  parsed -- "no (String)" --> jsonFail["JsonParseFailed"]
  binFail --> rejected(["Rejection"])
  jsonFail --> rejected
  parsed -- yes --> walk{walk}
  walk -- "field on non-record" --> notRec["NotARecord"]
  walk -- "field absent" --> pathMissing["PathMissing"]
  walk -- "at on non-array" --> notArr["NotAnArray"]
  walk -- "index out of range" --> idxOOR["IndexOutOfRange"]
  walk -- "branch mismatch" --> unionFail["UnionResolutionFailed"]
  notRec --> mode{ConditionalMode}
  pathMissing --> mode
  notArr --> mode
  idxOOR --> mode
  unionFail --> mode
  mode -- Strict --> rejected
  mode -- Lenient --> unchanged(["the input, unchanged"])
  walk -- "focus found" --> decode{decodes?}
  decode -- no --> decodeFail["DecodeFailed"]
  decodeFail --> rejected
  decode -- yes --> f{"your function"}
  f -- "Conditional.reject(e)" --> rejected
  f -- "new focus" --> enc{encodes?}
  enc -- no --> encFail["EncodeRefused"]
  encFail --> rejected
  enc -- yes --> written(["rewritten input"])
```

For a traversal the walk runs per element; any element that ends
in a rejection makes the whole write one `Rejection` with every
element's failures.

## Failure model

The `AvroFailure` cases cover every refusal point on a walk and on
the wire. The walk cases carry the `PathStep` at which the walker
refused, plus case-specific context. The first five mirror `JsonFailure`
case-for-case; the schema-driven and wire-format cases are
Avro-only.

```scala mdoc:silent
import dev.constructive.eo.avro.PathStep
```

**`PathMissing`** — named field absent from its parent record.
Mirrors `JsonFailure.PathMissing`:

```scala mdoc
val pm: AvroFailure = AvroFailure.PathMissing(PathStep.Field("street"))
pm.message
```

**`NotARecord`** — parent wasn't a record at the walk position
(so the walker couldn't look up a field by name). Avro's
schema-driven analogue of `JsonFailure.NotAnObject`:

```scala mdoc
val nr: AvroFailure = AvroFailure.NotARecord(PathStep.Field("address"))
nr.message
```

**`NotAnArray`** — parent wasn't an array at the walk position
(so the walker couldn't index). Mirrors `JsonFailure.NotAnArray`:

```scala mdoc
val na: AvroFailure = AvroFailure.NotAnArray(PathStep.Index(2))
na.message
```

**`IndexOutOfRange`** — index outside `[0, size)`. The actual
array length rides along on the failure case so callers can
route on it:

```scala mdoc
val oor: AvroFailure = AvroFailure.IndexOutOfRange(PathStep.Index(7), 3)
oor.message
```

**`DecodeFailed`** — the kindlings codec refused at the focused
leaf. The wrapped `Throwable` is whatever the underlying decoder
threw — typically an `AvroRuntimeException`, `AvroTypeException`,
or `ClassCastException` when the runtime payload doesn't line up
with the schema:

```scala mdoc
val cause = new RuntimeException("missing record field 'name'")
val df: AvroFailure = AvroFailure.DecodeFailed(PathStep.Field("name"), cause)
df.message
```

**`BinaryParseFailed`** — input `Array[Byte]` didn't parse as
Avro binary under the supplied reader schema. Surfaced only by
the dual-input overloads; when the caller passes a parsed
`IndexedRecord` directly this case cannot fire:

```scala mdoc
val binCause = new RuntimeException("EOF before record complete")
val bpf: AvroFailure = AvroFailure.BinaryParseFailed(binCause)
bpf.message
```

**`JsonParseFailed`** — input `String` didn't parse as Avro JSON
wire format under the supplied reader schema. Surfaced only by
the triple-input overloads; record / bytes input cannot trigger
this case. Distinct from circe's general-purpose JSON parser —
this is apache-avro's `JsonDecoder`, which expects the
schema-aware Avro JSON encoding (with branch-tagged unions
etc.):

```scala mdoc
val jsonCause = new RuntimeException("Expected int. Got VALUE_STRING")
val jpf: AvroFailure = AvroFailure.JsonParseFailed(jsonCause)
jpf.message
```

**`UnionResolutionFailed`** — walker reached a `union<...>` value
but none of the candidate branches matched the runtime type. The
schema-declared alternatives ride along so the caller can route
on the mismatch. Schema-driven; no JSON analogue:

```scala mdoc
val urf: AvroFailure = AvroFailure.UnionResolutionFailed(
  branches = List("null", "long"),
  step    = PathStep.UnionBranch("long"),
)
urf.message
```

**`BadEnumSymbol`** — walker reached an enum value whose runtime
symbol isn't a member of the schema's declared symbol set.
Schema-driven; no JSON analogue. Reserved for the enum-aware
walker hooks:

```scala mdoc
val bes: AvroFailure = AvroFailure.BadEnumSymbol(
  symbol = "MAGENTA",
  valid  = List("RED", "GREEN", "BLUE"),
  step   = PathStep.Field("color"),
)
bes.message
```

**`EncodeRefused`** — the codec refused to encode the new value at
the focus (its `encode` returned a rejection). The write is refused
in either mode; `EncodeFailed` is the same refusal for a standalone
value with no path (`AvroCodec.encodeValue`):

```scala mdoc
val er: AvroFailure =
  AvroFailure.EncodeRefused(PathStep.Field("name"), new IllegalArgumentException("empty"))
er.message
```

Two failures are equal when they are the same case with equal
fields; a `Throwable` cause compares by class and message.

Pattern-match on the case to route to per-cause log / metric
streams; the structured `PathStep` is the same shape across
every case so a single `step` accessor in user code is enough
for "which cursor position refused":

```scala mdoc
def route(chain: cats.data.Chain[AvroFailure]): List[String] =
  chain.toList.map {
    case AvroFailure.PathMissing(step)            => s"miss:    $step"
    case AvroFailure.NotARecord(step)             => s"shape:   $step (not record)"
    case AvroFailure.NotAnArray(step)             => s"shape:   $step (not array)"
    case AvroFailure.IndexOutOfRange(step, n)     => s"bounds:  $step (size=$n)"
    case AvroFailure.DecodeFailed(step, c)        => s"decode:  $step: ${c.getMessage}"
    case AvroFailure.BinaryParseFailed(c)         => s"bytes:   ${c.getMessage}"
    case AvroFailure.JsonParseFailed(c)           => s"json:    ${c.getMessage}"
    case AvroFailure.UnionResolutionFailed(bs, s) => s"union:   $s (branches: ${bs.mkString(",")})"
    case AvroFailure.BadEnumSymbol(sym, valid, s) => s"enum:    $s '$sym' valid=${valid.mkString(",")}"
    case AvroFailure.UnsupportedSpanStep(step)    => s"span:    $step (no byte span)"
    case AvroFailure.NotConfluentFramed(reason)   => s"framing: $reason"
    case AvroFailure.SchemaResolutionFailed(id, c) => s"resolve: id $id: ${c.getMessage}"
    case AvroFailure.SchemaMismatch(id, w, r)      => s"drift:   id $id (writer=$w reader=$r)"
    case AvroFailure.EncodeFailed(c)               => s"encode:  ${c.getMessage}"
    case AvroFailure.EncodeRefused(s, c)           => s"encode:  $s: ${c.getMessage}"
    case AvroFailure.ResolveFailed(c)              => s"resolve: ${c.getMessage}"
  }
```

## Bytes / String / record input — parse on the fly

For plain binary payloads the prism itself is the whole story:
`.modify` / `.replace` / `.getOption` take `Array[Byte]`, and a
write gives `Conditional[AvroFailure, Array[Byte]]` back,
splice-style. When your input is a `String`
(Avro JSON wire format) or an already-parsed `IndexedRecord` — the
record face steps in: every edit and read method behind `.record`
(on prisms and traversals alike) accepts
`IndexedRecord | Array[Byte] | String` as the source. Bytes parse
through apache-avro's `BinaryDecoder` under the reader schema
cached on the prism; strings go through apache-avro's
`JsonDecoder`. A parse failure refuses the write like every other
failure.

The triple-input shape serves streaming pipelines:
Kafka consumers receive `Array[Byte]`, REST handlers receive
`String`, and intermediate stages pass parsed `IndexedRecord`
forward — one optic surface, three call sites.

```scala mdoc:silent
import java.io.ByteArrayOutputStream
import org.apache.avro.io.EncoderFactory
import org.apache.avro.generic.GenericDatumWriter

def toBinary(rec: GenericRecord): Array[Byte] =
  val out = new ByteArrayOutputStream()
  val encoder = EncoderFactory.get().binaryEncoder(out, null)
  val writer = new GenericDatumWriter[GenericRecord](rec.getSchema)
  writer.write(rec, encoder)
  encoder.flush()
  out.toByteArray

val incomingBytes: Array[Byte] = toBinary(record)
val upperName = codecPrism[Person].field(_.name).record.modify(_.toUpperCase)
```

```scala mdoc
// Happy path: parsed, modified.
upperName(incomingBytes).map(
  _.asInstanceOf[GenericRecord].get("name").toString
)

// Bad bytes: a Rejection with AvroFailure.BinaryParseFailed(_).
upperName(Array(0.toByte)).isRejected
```

```scala mdoc
// Same prism, Avro JSON string input.
val incomingJson: String = """{"name":"Alice","age":30,"address":{"street":"Main St","zip":12345}}"""
upperName(incomingJson).map(
  _.asInstanceOf[GenericRecord].get("name").toString
)
```

Handing in an `IndexedRecord` directly still works unchanged —
the widened `(IndexedRecord | Array[Byte] | String) => _`
signature is a supertype of the parsed-input shape, and the
parse cost is zero when the input is already a record.

Unparseable bytes / JSON strings are refused with
`BinaryParseFailed` / `JsonParseFailed` under both
`ConditionalMode`s — there is no input to pass through, and no
empty record is ever fabricated.

## Schema discipline — the byte walk trusts the reader schema absolutely

The byte-carried optics perform **no writer/reader schema
resolution**: `locate` consumes bytes purely by the prism's cached
reader schema. Three consequences to respect in a pipeline:

- a payload written under a **structurally different** schema
  Misses — reads are `None`, writes pass the input through
  unchanged, silently;
- a **same-typed field reorder** between writer and reader is
  undetectable from the bytes: the walk reads the *wrong field*
  with full confidence (this is why the requirement is absolute,
  not "usually fine");
- Confluent-framed payloads must be de-framed before the walk —
  the 5-byte header parses as plausible varints. Compose
  `ConfluentWire.confluent` (below) in front rather than
  hand-stripping.

Mixed-schema topics therefore need a resolving decode per payload
(the record face with the correct writer schema), not the byte
walk. The laws also hold **up to canonical re-encoding** of the
focused slice: `.modify` re-encodes the focus, so spec-legal but
non-canonical encodings (byte-sized array blocks, non-minimal
varints) come back canonicalised — byte-for-byte identity is
guaranteed only for payloads from conformant writers.

## Confluent-framed payloads — the header is its own Prism

The Confluent strip + writer-resolve + fingerprint-gate is
**decode-agnostic** and lives *before* the normal optic: it hands
you the header-stripped, writer-resolved, fingerprint-gated body
bytes, and you decode them however you own it — kindlings
(`codecPrism[A]`), vulcan `Codec.fromBinary`, a generic-record →
JSON walk, anything. Two shapes, same core:

`ConfluentWire.confluent` is a composable eo **Prism**
`Array[Byte]` (framed) ↔ `Array[Byte]` (body). Drop it in front of
any byte optic with `.andThen`:

```scala
import dev.constructive.eo.avro.ConfluentWire

// Your registry client / cache, resolved to a synchronous lookup that
// returns Left when the id is unknown or the lookup fails.
val schemaById: ConfluentWire.SchemaById = id => registryCache.get(id).toRight(UnknownId(id))

// A client that throws instead: SchemaById.catching turns its exceptions into Left.
val fromClient: ConfluentWire.SchemaById = ConfluentWire.SchemaById.catching(client.getById)

val cf = ConfluentWire.confluent(schemaById, readerSchema, frameId = readerSchemaId)

cf.andThen(codecPrism[Person].field(_.name)).getOption(framedBytes) // Option[String]
cf.getOption(framedBytes)  // Option[Array[Byte]] — the resolved body, decode it yourself
```

`getOption` runs strip + resolve + gate and classifies by Avro
parsing-canonical-form fingerprint
(`SchemaNormalization.parsingFingerprint64`, computed once at
construction for the reader): on a **writer == reader** fingerprint
the body is byte-identical under both schemas and passes through;
on a **mismatch** it is `None` (no silent misread). `reverseGet`
re-frames via `attach` under `frameId` — only touched by
`modify` / `replace`; a read-only pipeline never calls it.

When you want the *reason* rather than `None`, the one-shot
primitive returns it:

```scala
ConfluentWire.resolve(framedBytes, schemaById, readerSchema)
// Either[AvroFailure, Array[Byte]] — Right(body), or
// NotConfluentFramed / SchemaResolutionFailed / SchemaMismatch(writerFp, readerFp)
```

`SchemaById` is `Int => Either[Throwable, Schema]`: a lookup that
fails returns `Left`, which every `ConfluentWire` entry point reports
as `SchemaResolutionFailed(id, cause)`. Nothing throws through it, and
only successful lookups are cached. `SchemaById.catching(lookup)`
adapts a registry client that throws.

`confluent` / `resolve` **gate** — they refuse (`SchemaMismatch`)
when the writer and reader schemas differ. When you'd rather
**translate** the drift than refuse, use the resolving reader
below. The hook is synchronous by design — eo ships no registry
client and wraps no effect, so the caller owns the cache.

## The no-hassle resolving reader — `ConfluentWire.reader`

For a Kafka consumer, the one-call form drops straight into an
fs2 `Stream.evalMap`. It strips the header, looks the **read
schema** up by id (the schema the bytes were written under —
effectfully), and *resolves* it into your type via Avro's
`ResolvingDecoder` (reorder / default / promotion / aliases) rather
than gating:

```scala
import cats.MonadThrow
import org.apache.avro.Schema
import dev.constructive.eo.avro.ConfluentWire

// Your registry client, resolved to an effectful lookup (id → read schema).
val schemaById: Int => F[Schema] = id => registry.fetch(id)

val read: Array[Byte] => F[Person] = ConfluentWire.reader[F, Person](schemaById)

// in a pipeline:
stream.evalMap(read)   // Stream[F, Array[Byte]] => Stream[F, Person]
```

Naming is optic-centric: **`readSchema`** is the schema the bytes are
read in (apache-avro's *writer* schema), **`writeSchema`** the shape
they resolve into / are written under (apache-avro's *reader* schema).

- Effectful lookup `Int => F[Schema]` (`MonadThrow[F]`, cats-core —
  no cats-effect dependency). A framed payload has its read schema
  looked up and is resolve-decoded into `A` (the write schema =
  the codec's own schema).
- **Strict on the frame**: an unframed payload raises
  `NotConfluentFramed` — no silent fallback to a direct decode, which
  could accidentally succeed on corrupt bytes. On a topic with mixed
  framed / unframed producers, catch that failure and decode directly
  (`AvroCodec.decodeValue[A]`) — the fallback is yours to opt into.
- Failures are **raised in `F`**: `AvroFailureException(
  NotConfluentFramed | ResolveFailed | DecodeFailed | …)`, whose
  `getCause` is the apache-avro exception the failure wraps; a
  `schemaById` failure propagates as `F`'s own error. Dead-letter by
  catching in `F`.
- **No case class?** `ConfluentWire.recordReader[F](schemaById,
  writeSchema): Array[Byte] => F[IndexedRecord]` resolves to a generic
  record under a caller-supplied write schema.

For a single-schema topic or a producer, the pure per-read-schema
optic is `ConfluentWire.resolving[A](readSchema, frameId)` — an
`Affine` `Prism` (`to` resolve-decodes, `from` re-encodes + re-frames),
`Either[AvroFailure, Array[Byte]]` on the write side.

## Migrating between schema versions — `AvroBridge`

When two *versions* of a model coexist on the wire — `PersonV1` and a
later `PersonV2` that added a field — `AvroBridge.between[A, B]` is an
optic that reads the old bytes, lets you migrate, and writes the new
bytes:

```scala
val bridge = AvroBridge.between[PersonV1, PersonV2]

bridge.getOption(v1Bytes)                              // Option[PersonV1]
bridge.modify(v1 => PersonV2(v1.name, age = 0))(v1Bytes)
//   : AvroBridge.BridgedBytes                         // = Either[AvroFailure, Array[Byte]]
```

Its carrier is `Affine` and its type is

```scala
Optic[Array[Byte],    // writer bytes (version A)
      BridgedBytes,   // = Either[AvroFailure, Array[Byte]] — reader bytes (version B), or the failure
      A, B,           // writerFocus A, readerFocus B
      Affine]
```

`to` decodes the source under the **writer** codec's schema (a
**`Miss`** — `getOption` `None` — when the bytes don't decode as `A`);
the `A ⇒ B` migration is the function you hand to `.modify`; `from`
re-encodes the `B` under the **reader** codec's schema. The write can
itself fail (the `B` doesn't encode), and eo has no carrier whose `from`
is fallible — so that outcome lives in `T = BridgedBytes =
Either[AvroFailure, Array[Byte]]` (a single `AvroFailure`:
`EncodeFailed` / `BinaryParseFailed` / `DecodeFailed`), simulating a
fallible build without a new carrier.

It's **directed** — read = writer version, write = reader version — and
`bridge.reverse` swaps the codecs to give the `B ⇒ A` bridge
(`AvroBridge[B, A]`). A fully symmetric encoding would be a
`BijectionIso` `Optic[BridgedBytes, BridgedBytes, A, B, Direct]`, but we
favour the directedness and don't implement it.

Each side decodes / encodes under its **own exact schema**, so this is
an *explicit, user-driven* migration between two versions — distinct
from Avro's automatic writer→reader compatibility resolution.

## Schema sourcing — always the codec's

`codecPrism[S]` reads the wire schema off the in-scope
`AvroCodec[S]` (which kindlings derives from the case-class
shape). There is **no explicit-schema overload**: a reader
schema allowed to diverge from its codec is a footgun — the
byte walk would read fields by a schema the bytes weren't
written under, misreading silently on structural drift.

For the streaming case where the schema arrives at runtime
(an `.avsc` file, a Schema Registry lookup), carry it *on the
codec* — provide a `given AvroCodec[S]` whose `schema` is the
loaded one — so the read and the schema can't drift apart. For
Confluent-framed, writer-vs-reader drift is handled explicitly
by `ConfluentWire.confluent` / `.resolve` (above), not by
swapping in a bare schema.

## vulcan codecs — `AvroVulcan`

Every typed entry point above is keyed on eo's `AvroCodec[A]`. A
codebase whose codecs are [vulcan](https://fd4s.github.io/vulcan/)
bridges them once instead of hand-writing an adapter per use site:

```scala
import dev.constructive.eo.avro.vulcan.given
// every in-scope vulcan.Codec[A] now serves as AvroCodec[A]:
val countL = codecPrism[ClickInfo].field(_.count)
```

The bridge comes in two shapes. `AvroVulcan.codec(schema)` is
total — the schema is already in hand, nothing is resolved. The
given-backed `AvroVulcan.codec[A]` resolves the schema from the
codec and can fail, so it returns
`Either[Exception, AvroCodec[A]]`; the opt-in given is the one
site with no failure channel (a summon must produce a codec), so
a schema that will not resolve fails eagerly at the given site.
Encode errors are rejections: the vulcan `AvroError` comes back as
a `Rejection` carrying its `throwable`, and an optic writing through
the codec refuses the write with `EncodeRefused`. Decode errors
surface as `Left` like every other `AvroCodec`. Nothing throws.

The other direction is explicit: `codec.asVulcan` turns an eo
`AvroCodec[A]` into a `vulcan.Codec[A]`, for vulcan records,
fs2-kafka serdes or state stores fed by eo codecs. Avro's null
leaves as `null`, and a refused encode or failed decode becomes a
`Left(AvroError)` carrying every failure's message (vulcan's
`AvroError` takes no cause). It is not a given: next to the
bridge given, a reverse given would turn every summon into a
round trip through both bridges.

```scala
import dev.constructive.eo.avro.vulcan.asVulcan
val vc: vulcan.Codec[Option[Int]] = AvroCodec.derived[Option[Int]].asVulcan
```

### The whole-record builder — `AvroVulcan.recordBuilder`

Building a fresh `GenericData.Record` from a typed value on a
hot path used to be a choice between two costs: the full
`codec[A].encode` — vulcan's per-field composition, per level,
measured at ~384–468 B/field on wide records — or a hand-built
`.put(pos, value)` builder, fast but one hand-maintained line
per leaf (issue #95). `recordBuilder[A]` derives the hand-built
shape at compile time:

```scala
val clickBuilder = AvroVulcan.recordBuilder[ClickInfo]
// Exception | WholeRecordBuilder[ClickInfo] — construction is
// total. A case field no schema column answers for, two case
// fields claiming one column, or an arm that disagrees with its
// schema field's shape comes back as the Exception half,
// naming the field and the record, before any record is built.

given AvroCodec[ClickInfo] =
  clickBuilder.fold(e => throw e, _.asAvroCodec)
```

`toRecord(a)` returns `Conditional[Throwable, GenericData.Record]`:
the record, or the first refusal of a codec-leaf arm (a field whose
own vulcan codec rejects its value). It is pure positional puts.
Every case field's schema
slot is resolved by NAME at construction — all-or-nothing, the
same doctrine the drill-down optics resolve with — so the hot
path never touches a hash lookup. Per field, classified from
the case class at expansion:

- Boolean / Int / Long / Float / Double / String — the value
  itself is the Avro datum;
- a nested case class — a sub-record level built by the same
  rule against the field's own record schema (self-recursive
  case classes resolve through the runtime level chain, so
  they terminate);
- `Option[X]` — `None` puts null exactly as vulcan's own
  `OptionCodec`; `Some(v)` recurses;
- everything else — enums, bytes, logical types, collections,
  sums, value classes — the field type's own `vulcan.Codec`,
  summoned at the derivation site; a missing leaf codec is a
  compile error pointing at the field.

The recursion is the point. A positional builder over held
per-field leaf codecs strips only the OUTERMOST shell of
vulcan's composition and keeps paying it inside every nested
`subCodec.encode` — measured on the issue's real ClickInfo as a
7.5x time / 16.9x allocation regression against the hand-built
builder, because most of its ~50 leaf fields live in five
nested sub-records. The derived builder expands every nested
case class the same way a hand-built one would, so its
allocation is hand-built-equal — `benchmarks`'
`ClickRecordBench` measures all the arms side by side, and
B/op is the gate.

Two documented differences from `codec[A].encode`. A
schema-only column (a computed/derived field your case class
does not hold) keeps its in-record default instead of being
computed — identical to what a hand-built `.put` builder does,
and round-trip-safe through the codec's own decode; a REQUIRED
schema-only column then fails when the record is serialised, which
is the same contract the hand-built builder has. And the builder requires
every case field to name a schema column (exact, or uniquely up
to `_`/`-`/`.`/case): a codec that renames or drops a case
field has no silent positional fallback here by design — keep
the hand-built builder (or the codec) for that type.

vulcan is an `Optional` dependency of `eo-avro` — add it to
your own build to use this sub-package; avro-only users never
load it.

## circe bridge — `AvroJson`

`dev.constructive.eo.avro.circe.AvroJson` is the structural
Avro ↔ circe bridge: it moves between an Avro generic runtime
value and a circe `Json` document with **no case class in the
middle**. `AvroJson.record(schema)` is a lawful
`Prism[Json, IndexedRecord]` per schema — `getOption` is the
strict schema-guided parse (misses on any shape the schema does
not pin), `reverseGet` the total structural walk back to `Json`.
Around it sits the codec diagonal family — `valuePrism` /
`bytesPrism` / `recordPrism` — tearing generic values / payload
bytes / records into a typed `A` and mending back out as `Json`.
The walk is defined by the wire shape, so logical types render
their **runtime** shape: a timestamp-millis `Instant` is a `long`
at runtime and renders as `Json.fromLong`, not the ISO-8601
string a circe `Encoder[Instant]` would emit.

Like vulcan above, circe is an `Optional` dependency of
`eo-avro` — add `circe-core` to your own build to use this
sub-package, and `eo-circe` as well for the
[cursor faces](#cursor-faces-json-and-avro). A failing `io.circe`
import at compile time means your build lacks that dependency, not
that the module is broken. The jsoniter twin needs
`jsoniter-scala-core` (and `eo-jsoniter` for its cursor faces) the
same way.

### Bodies that omit fields — `recordWithDefaults` / `withDefaults`

Operator-facing bodies are written with only the fields that carry
a value, so a field that declares an Avro default has to be
omissible. `record` cannot supply one: it is a lawful prism, and a
read that fills a default no longer reproduces its input on
re-render. Two entry points own that flexibility instead:

```scala mdoc
import dev.constructive.eo.avro.circe.AvroJson
import io.circe.Json
import org.apache.avro.Schema

val schema: Schema = new Schema.Parser().parse(
  """{"type":"record","name":"Amendment","fields":[
    |  {"name":"id","type":"string"},
    |  {"name":"priority","type":"int","default":0}]}""".stripMargin
)

val body = Json.obj("id" -> Json.fromString("a-1"))

AvroJson.record(schema).getOption(body)

val lenient = AvroJson.recordWithDefaults(schema)
lenient.getOption(body).map(lenient.reverseGet)

AvroJson.record(schema).getOption(AvroJson.withDefaults(body, schema)).isDefined
```

`recordWithDefaults` is the same walk with ONE extra rule for an
ABSENT field: apache-avro resolves the field's own default
(`GenericData.getDefaultValue` — the value `GenericRecordBuilder`
would put there), deep-copied so two parsed records never share one
mutable default. A field that is PRESENT is parsed exactly as
strictly, an absent field with no declared default is still a miss,
and an unknown key is still a miss. Defaults are resolved lazily,
per absent field, at parse time — a schema whose defaults are never
needed never pays for them, and a body that omits nothing costs the
same as the strict parse (`benchmarks`'
`AvroJsonDefaultsBench` measures both bridges side by side).

It is **not** a lawful prism, deliberately: `reverseGet ∘ getOption`
reproduces its input only for a document that spells out every
default-carrying field. `withDefaults` is the total `Json => Json`
form of the same fill — normalise the body, then stay on the lawful
`record`. The jsoniter twin
(`dev.constructive.eo.avro.jsoniter.AvroJsoniter`) ships the same
pair over JSON bytes.

### Omitted `Option[A]` fields — `absentAsNull`

Avro has no implied default: a `["null", A]` field (the usual
encoding of `Option[A]`) that declares no `"default": null` is
required, and `recordWithDefaults` refuses a body that omits it,
exactly as apache-avro's `GenericRecordBuilder` would. Producers
that write `Option[A]` fields often leave `None` out entirely, so
the lenient entry points take an opt-in `absentAsNull` flag: an
absent field whose schema is `Option[A]`-shaped (a union of exactly
two branches, one of them `null`, in either order) and declares no
default reads as `null`.

```scala mdoc
val optionalSchema: Schema = new Schema.Parser().parse(
  """{"type":"record","name":"Click","fields":[
    |  {"name":"id","type":"string"},
    |  {"name":"campaign","type":["null","string"]}]}""".stripMargin
)

val click = Json.obj("id" -> Json.fromString("c-1"))

AvroJson.recordWithDefaults(optionalSchema).getOption(click)

AvroJson.withDefaults(click, optionalSchema, absentAsNull = true)
```

A declared default still wins over `null`, a present field is
parsed as strictly as before, and a non-nullable field without a
default still misses. Any nullable field qualifies, not only
`Option[A]`'s `["null", A]`: a bare `null` type and wider unions
such as `["null", "string", "int"]` read as `null` too. The law
boundary does not change:
the omitted field renders back as an explicit `null`. The jsoniter
twin has the same overloads (`recordWithDefaults(schema,
absentAsNull)`, `withDefaults`, `jsonToRecordWithDefaults`).

### Cursor faces — `.json` and `.avro`

Both bridges also add a last hop to the cursor optics, so a drilled
path can change format at its end.

`.json` on a drilled `AvroPrism` (or `AvroTraversal`) reads Avro
bytes and writes the whole document as JSON: reads still give the
typed focus, and every write renders the edited record. With
`dev.constructive.eo.avro.circe.*` the output is a circe `Json`;
with `dev.constructive.eo.avro.jsoniter.*` it is JSON bytes. Writes
return `Conditional[AvroFailure, Json]` (or `…, Array[Byte]]`) and
follow the prism's mode: a strict miss is refused, a lenient one
renders the document unchanged.

```scala
import dev.constructive.eo.avro.codecPrism
import dev.constructive.eo.avro.circe.*

// Optic[Array[Byte], Conditional[AvroFailure, Json], String, Conditional[AvroFailure, String], Affine]
val nameJson = codecPrism[Person].name.json

nameJson.getOption(avroBytes)               // Option[String]
nameJson.modify(_.toUpperCase)(avroBytes)   // the whole record as Json, or the refusal
```

`.avro` goes the other way, on a drilled `JsonPrism` (circe) or
`JsoniterPrism`: the focused JSON subtree becomes Avro binary under
the focus's `AvroCodec` schema. A write splices the converted
subtree back and keeps its siblings. It follows the JSON prism's
mode for a missing path, and refuses in either mode when the focused
subtree is not a value of the focus's schema (`JsonParseFailed`) or
the Avro bytes written back do not parse (`BinaryParseFailed`); a
read of such a subtree misses. Failures are typed
`JsonFailure | AvroFailure` (circe) or `JsoniterFailure | AvroFailure`
(jsoniter).

```scala
import dev.constructive.eo.jsoniter.JsoniterPrism
import dev.constructive.eo.avro.jsoniter.*

// Optic[Array[Byte], Conditional[JsoniterFailure | AvroFailure, Array[Byte]], Array[Byte], …, Affine]
val addressAvro = JsoniterPrism[Person].address.avro

addressAvro.getOption(jsonBytes)            // Some(Avro binary of the address)
addressAvro.replace(avroAddress)(jsonBytes) // JSON bytes with the address replaced, or the refusal
```

Both faces need the optional dependencies listed at the top of this
page.

## Surface summary

`AvroPrism[A]` and `AvroTraversal[A]` themselves are the byte
optics — `getOption` / `foldMap` read `Array[Byte]`, and `modify(f)`
/ `replace(a)` / `place(a)` / `create(a)` write it back as
`Conditional[AvroFailure, Array[Byte]]` (plus `sliceBytes` /
`graftBytes` on the prism for raw fragments). The record face lives
behind `.record`:

| Class                               | Record face (over `In`)                                                        | Inherited `Optic` (over `IndexedRecord`) |
|-------------------------------------|--------------------------------------------------------------------------------|------------------------------------------|
| `AvroPrism[A].record`               | `modify(f): In => Conditional[AvroFailure, IndexedRecord]`                     | `getOption`, `replace`, capabilities     |
| `AvroPrism[A].record`               | `transform(f)` / `place(a)` / `create(a)`: `In => Conditional[...]`            | —                                        |
| `AvroPrism[A].record`               | `transfer(f): In => C => Conditional[...]`                                     | —                                        |
| `AvroPrism[A].record`               | `get(in): Ior[Chain[AvroFailure], A]`                                          | `getOption(rec): Option[A]`              |
| `AvroPrism[A].fields(…).record`     | same                                                                           | same                                     |
| `AvroTraversal[A].record`           | `modify(f) / transform(f) / place(a) / transfer(f) / create(a)`, `getAll(in): Ior[...]` | —                               |
| `AvroTraversal[A].fields(…).record` | same                                                                           | —                                        |

`In` = `IndexedRecord | Array[Byte] | String`. `modify` takes
`A => Conditional[AvroFailure, A]`; a plain `A => A` conforms.

## Migrating from the `Ior` writes (2.0)

2.0 removes the `Ior`-bearing write tier and the silent byte
writes. Reads are unchanged.

| Before (1.x) | After (2.0) |
|--------------|-------------|
| `.record.modify(f): In => Ior[Chain[AvroFailure], IndexedRecord]` | `.record.modify(f): In => Conditional[AvroFailure, IndexedRecord]` (also `transform`, `place`, `transfer`) |
| `AvroPrism.modify(f): Array[Byte] => Array[Byte]`, silent on failure | `Array[Byte] => Conditional[AvroFailure, Array[Byte]]` |
| `Ior.Right(record)` | `record` itself |
| `Ior.Both(chain, inputRecord)` on a miss | strict: `Rejection(chain)`; lenient: the input. A focus that does not decode is `Rejection(DecodeFailed)` in both |
| `place(a)` on a focus that may not decode | `create(a)` (no decode; `place` is now `modify(_ => a)`) |
| `Ior.Both(chain, partialRecord)` on a traversal | strict: `Rejection(every element's failures)`, no partial record; lenient: the rewritten record, unfocusable elements kept |
| silent pass-through | `codecPrism[S](ConditionalMode.Lenient)…modify(f)` (or `.withConditionalMode(ConditionalMode.Lenient)`), then `.getOrElse(input)` |
| `AvroCodec.encode(a): Any` (total, may throw) | `encode(a): Conditional[Throwable, Any]` — reject instead of throwing |
| an encode that threw inside a write | `Rejection(EncodeRefused(step, cause))` |
| `WholeRecordBuilder.toRecord(a): GenericData.Record` | `toRecord(a): Conditional[Throwable, GenericData.Record]` |
| `SchemaById = Int => Schema` (may throw) | `Int => Either[Throwable, Schema]`; wrap a throwing lookup in `SchemaById.catching` |
| `.json` / `.avro` faces writing `Json` / bytes | writing `Conditional[…Failure, Json]` / `Conditional[…Failure, Array[Byte]]` |
| `CanModify[Array[Byte], A]` evidence from an `AvroPrism` | `CanWrite[Array[Byte], AvroFailure, A]` (`t.write[AvroFailure, A](f)`) |

## Migrating a codec-first model (optics-as-evidence)

There are two ways to use this module — pick deliberately:

1. **Layer on an existing codec**: keep decoding to your case class
   elsewhere; point a prism at the one or two hot-path fields.
2. **Replace the materialised model**: the wire `Array[Byte]` *is*
   the data structure. `codecPrism[Person]` uses the in-scope
   `AvroCodec[Person]` as **schema evidence only** — the root
   decode never runs on the byte path; only the drilled leaf's
   codec decodes its slice. Do **not** look for an avro4s-style
   whole-record mapping API here: the point is that no `Person` is
   ever materialised.

The consuming code then follows the standard doctrine —
[consume via capability, construct via optic](../decisions/capabilities.md).
Signatures demand the weakest capability that covers what they do;
the drilled prism *is* the evidence, so the raw payload slots into
functions that never name Avro, the optic, or the wire format:

```scala mdoc:silent
import dev.constructive.eo.*
import dev.constructive.eo.avro.AvroPrism

// Knows NOTHING about Avro, codecs, or Array[Byte] — only that a
// String street can be rewritten inside a T, by a write that may be
// refused for a reason E.
def upgradeStreet[T, E](t: T)(using CanWrite[T, E, String]): Conditional[E, T] =
  t.write[E, String](_.toUpperCase)

// The drilled prism IS the capability evidence for T = Array[Byte]
// (one optic given per (S, A) pair — the coherence rule applies):
given AvroPrism[String] = streetP
```

```scala mdoc
upgradeStreet(incomingBytes).map(_.length)   // T = Array[Byte]; no Person materialised
incomingBytes.write[AvroFailure, String](_.toUpperCase).map(streetP.getOption)
```

And the same consumer serves the mode-1 materialised model
unchanged — an [eo-generics lens](generics.md) on the case
class, lifted with `.conditional[E]`, is equally valid evidence,
which is also the natural way to unit-test it without Avro fixtures.

## Recursive edits — `Plated[IndexedRecord]`

For edits that recurse through every nested record rather than
sitting at a fixed path — redact a field in every sub-record,
rewrite a value at any depth — `Plated[IndexedRecord]` (from
`dev.constructive.eo.avro.given`) makes the record tree a recursive
self-traversal. The [`Plated`](../cookbook/navigating-structures.md#visit-across-whole-trees) combinators
(`transform`, `rewrite`, `children`, `universe`) then walk it,
stack-safely. The immediate children of a record are its
directly-record-valued fields; records nested inside array / map /
union fields are leftover skeleton in this version. This is the
Avro mirror of [`Plated[Json]`](circe.md).

`Plated.everywhere[IndexedRecord]` is the composable form: an ordinary
`Modify` you can `.andThen` a Lens / Prism onto so a single `.modify`
rewrites that focus at every depth — composing exactly as it does for
[`Plated[Json]`](circe.md). See the circe page and the
[cookbook recipe](../cookbook/navigating-structures.md#visit-across-whole-trees) for the runnable `everywhere.andThen(...)`
shape.

## When to reach for which

| Task                                                       | Use                                                |
|------------------------------------------------------------|----------------------------------------------------|
| Edit one leaf deep in an Avro record                       | `AvroPrism` via `.address.street` sugar            |
| Edit element `i` of an Avro array                          | `codecPrism[…].items.at(i).…`                      |
| Edit every element of an Avro array                        | `codecPrism[…].items.each.…` + `modify`            |
| Read every element's focus                                 | `codecPrism[…].items.each.…` + `getAll`            |
| Edit multiple fields atomically                            | `codecPrism[…].fields(_.a, _.b).modify(...)`       |
| Resolve an `Option[A]` / sealed-trait branch               | `codecPrism[…].field(_.amount).union[A]`           |
| Observe why a write was refused                            | `.modify(...)` — inspect the `Rejection`'s failures |
| Let a missing focus pass through instead                   | `codecPrism[S](ConditionalMode.Lenient)`           |
| Write a focus whatever is there (no decode)                | `.create(a)`                                       |
| Edit Kafka payloads in place (binary in, binary out)       | `AvroPrism.modify(...)` on `Array[Byte]`           |
| Parse + edit Avro JSON wire payloads                       | `.record.modify(...)` on `String`                  |
| Read a Confluent-framed topic into a typed `A`             | `ConfluentWire.reader[F, A](schemaById)`           |
| Compose a byte optic over Confluent-framed payloads        | `ConfluentWire.confluent(...).andThen(codecPrism[…]...)` |
| Migrate a payload between schema versions                  | `AvroBridge.between[A, B]` + `.modify`             |
| Hand-written codec with divergent schema field order       | `.field(_.x)` — the probe reads the codec; `.fieldNamed[B]("schema_name")` when it abstains |
| Slice / graft a field's raw encoding, decode-free          | `sliceBytes` / `graftBytes` (`ConfluentWire.graftGated` when framed) |
| Render an Avro record as circe `Json`                      | `AvroJson.record(schema)` — `eo.avro.circe`        |
| Parse a body that omits fields carrying an Avro default    | `AvroJson.recordWithDefaults(schema)` / `withDefaults` — `eo.avro.circe`, `eo.avro.jsoniter` |

For the Kafka end-to-end recipe (read bytes, modify, re-emit),
see the [Cookbook → Serdes free pipes](../cookbook/decoupling.md#serdes-free-pipes).
For the full failure-mode matrix and the per-case behaviour
specs, see
[`AvroPrismSpec`](https://github.com/Constructive-Programming/eo/blob/main/avro/src/test/scala/dev/constructive/eo/avro/AvroPrismSpec.scala)
and siblings in the `avro/src/test/scala/` tree.
