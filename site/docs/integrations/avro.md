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
| `dev.constructive.eo.avro.vulcan` | `vulcan.Codec` → `AvroCodec` ([`AvroVulcan`](#vulcan-codecs-avrovulcan)) | `"com.github.fd4s" %% "vulcan" % "1.14.1"` |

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
`Ior[Chain[AvroFailure], IndexedRecord]` — failures are surfaced
rather than silently swallowed, mirroring `JsonPrism`'s default
surface. For an already-parsed `IndexedRecord`, `AvroRecordPrism`
also extends `Optic[IndexedRecord, IndexedRecord, A, A, Affine]`,
so `.getOption` and `.replace` (and capability-driven composition)
work directly on the record without `Ior` wrapping.

That split also covers a write whose NEW value cannot be encoded.
`Optic.from` is total by type, so there is nowhere to put the failure:
the `Optic` seam (`replace`) leaves the record unchanged and reports
success, while the Ior surface (`modify` / `place`) carries it as
`AvroFailure.DecodeFailed` — the encode runs through the same
decoder/encoder seam, so the case name is the seam's, not the codec's.
If a write must not silently no-op, use the Ior surface and inspect
the chain.

Other operations:

```scala mdoc
streetP.record.getOption(record)
streetP.record.place("Broadway")(record)
  .map(_.asInstanceOf[GenericRecord].get("address"))
streetP.record.transform(any => any)(record).map(_.getSchema.getName)
```

Missing paths surface as `Ior.Both(chain, inputRecord)` — the
original record is preserved alongside the failure chain:

```scala mdoc
import org.apache.avro.generic.GenericData

// A stump record carrying only `name` and `age` — the `address`
// slot is null at the schema-allocated position.
val stumpSchema = summon[AvroCodec[Person]].schema
val stump = new GenericData.Record(stumpSchema)
stump.put(stumpSchema.getField("name").pos, "Alice")
stump.put(stumpSchema.getField("age").pos, 30)
// `address` left null — the walker hits `NotARecord` at that step.

streetP.record.modify(_.toUpperCase)(stump).left.map(_.toList)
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

Out-of-range / negative / non-array positions surface as
`Ior.Both(chain, inputRecord)` on the default surface — the
walker accumulates `IndexOutOfRange` / `NotAnArray` /
`PathMissing` and threads the original record back through.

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
flips to the record-carried Ior surface:

```scala mdoc
val everyName = codecPrism[Basket].items.each.name

everyName.record.modify(_.toUpperCase)(basketRec)
  .map(_.asInstanceOf[GenericRecord].get("items").toString)
everyName.record.getAll(basketRec)
```

On the record face's Ior surface, empty arrays return `Ior.Right`,
prefix-walk failures land in `Ior.Left` (nothing to iterate), and
per-element skips accumulate one `AvroFailure` per refused element
into `Ior.Both(chain, partialRecord)`. Payloads whose arrays use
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

| `-Xss`  | where it comes from            | derived | overflowed |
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

## Reading diagnostics from the default Ior surface

The default `modify` / `transform` / `place` / `transfer` / `get`
methods on the record-carried faces — `.record` on a drilled
`AvroPrism` or `AvroTraversal` (`AvroRecordPrism` /
`AvroRecordTraversal`) — all return
`Ior[Chain[AvroFailure], IndexedRecord]` (or `, A]` /
`, Vector[A]]` for the reads). Three observable shapes:

- `Ior.Right(record)` — clean success.
- `Ior.Both(chain, record)` — partial success. The `record`
  reflects every update that did succeed; the `chain` lists
  every skip.
- `Ior.Left(chain)` — no result producible. Typical for `get`
  misses, parse failures, and traversal-prefix misses where
  there's nothing to iterate.

### Failure flow

The diagram below traces the path an
`IndexedRecord | Array[Byte] | String` input takes through a
default-surface read/modify, showing which `AvroFailure` case
lands in the chain at each refusal point and which `Ior` shape
the caller observes.

```mermaid
flowchart TD
  input["IndexedRecord | Array[Byte] | String"] --> parsed{parses?}
  parsed -- "no (Array[Byte])" --> binFail["BinaryParseFailed"]
  parsed -- "no (String)" --> jsonFail["JsonParseFailed"]
  binFail --> iorLeft(["Ior.Left(chain)"])
  jsonFail --> iorLeft
  parsed -- yes --> walk{prefix walk}
  walk -- "field on non-record" --> notRec["NotARecord"]
  walk -- "field absent" --> pathMissing["PathMissing"]
  walk -- "at on non-array" --> notArr["NotAnArray"]
  walk -- "index out of range" --> idxOOR["IndexOutOfRange"]
  walk -- "branch mismatch" --> unionFail["UnionResolutionFailed"]
  walk -- "bad enum symbol" --> enumFail["BadEnumSymbol"]
  walk -- "decoder refused" --> decodeFail["DecodeFailed"]
  walk -- "clean path" --> travStep{traversal?}
  notRec --> opShape1{operation}
  pathMissing --> opShape1
  notArr --> opShape1
  idxOOR --> opShape1
  unionFail --> opShape1
  enumFail --> opShape1
  decodeFail --> opShape1
  opShape1 -- "get / prefix-miss traversal" --> iorLeft
  opShape1 -- "modify / place / transform" --> iorBoth(["Ior.Both(chain, inputRecord)"])
  travStep -- "no (single focus)" --> iorRight(["Ior.Right(record)"])
  travStep -- "yes" --> perElt{per-element walk}
  perElt -- "every element OK" --> iorRight
  perElt -- "some elements skip" --> iorBothPartial(["Ior.Both(chain, partialRecord)"])
  perElt -- "empty array" --> iorRight
```

- Parse-step failures (`BinaryParseFailed`, `JsonParseFailed`)
  surface as `Ior.Left` regardless of operation — there's no
  record to thread back.
- Prefix-walk failures (the `NotARecord` / `PathMissing` /
  `NotAnArray` / `IndexOutOfRange` / `UnionResolutionFailed` /
  `BadEnumSymbol` / `DecodeFailed` branches) surface as
  `Ior.Left` on read operations and `Ior.Both(chain, inputRecord)`
  on modify operations — the unchanged input record rides along
  so the caller can keep walking.
- Per-element traversal skips (the `.each` path) accumulate one
  `AvroFailure` per refused element and land in `Ior.Both`
  together with the partially-updated record.

## Failure model

Eleven `AvroFailure` cases cover every refusal point on a walk.
Each carries the `PathStep` at which the walker refused, plus
case-specific context. The first five mirror `JsonFailure`
case-for-case; the schema-driven and wire-format cases are
Avro-only.

```scala mdoc:silent
import dev.constructive.eo.avro.{AvroFailure, PathStep}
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
    case AvroFailure.ResolveFailed(c)              => s"resolve: ${c.getMessage}"
  }
```

## Bytes / String / record input — parse on the fly

For plain binary payloads the prism itself is the whole story:
`.modify` / `.replace` / `.getOption` take `Array[Byte]` and give
`Array[Byte]` back, splice-style, with silent pass-through on any
failure. When you want DIAGNOSTICS — or your input is a `String`
(Avro JSON wire format) or an already-parsed `IndexedRecord` — the
record face steps in: every edit and read method behind `.record`
(on prisms and traversals alike) accepts
`IndexedRecord | Array[Byte] | String` as the source. Bytes parse
through apache-avro's `BinaryDecoder` under the reader schema
cached on the prism; strings go through apache-avro's
`JsonDecoder`. Parse failures surface through the same
`AvroFailure` accumulator as every other failure mode.

The triple-input shape is the streaming-pipeline diagnostic tier:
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
// Happy path: parsed, modified, Ior.Right.
upperName(incomingBytes).map(
  _.asInstanceOf[GenericRecord].get("name").toString
)

// Bad bytes: Ior.Left(Chain(AvroFailure.BinaryParseFailed(_))).
upperName(Array(0.toByte))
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

Unparseable bytes / JSON strings surface as
`Ior.Left(Chain(AvroFailure.BinaryParseFailed(_)))` /
`Ior.Left(Chain(AvroFailure.JsonParseFailed(_)))` — no empty
record is ever fabricated.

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

// Your registry client / cache, resolved to a synchronous lookup.
val schemaById: ConfluentWire.SchemaById = id => registryCache(id)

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
  NotConfluentFramed | ResolveFailed | DecodeFailed | …)`; a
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
Encode errors throw (eo's `encode` is total — an encode failure
under a matching schema is a codec-definition bug); decode
errors surface as `Left` like every other `AvroCodec`.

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

`toRecord` is pure positional puts. Every case field's schema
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
schema-only column then fails at write time, which is the same
contract the hand-built builder has. And the builder requires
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
with `dev.constructive.eo.avro.jsoniter.*` it is JSON bytes. A miss
renders the document unchanged.

```scala
import dev.constructive.eo.avro.codecPrism
import dev.constructive.eo.avro.circe.*

// Optic[Array[Byte], Json, String, String, Affine]
val nameJson = codecPrism[Person].name.json

nameJson.getOption(avroBytes)               // Option[String]
nameJson.modify(_.toUpperCase)(avroBytes)   // Json of the whole record
```

`.avro` goes the other way, on a drilled `JsonPrism` (circe) or
`JsoniterPrism`: the focused JSON subtree becomes Avro binary under
the focus's `AvroCodec` schema. A subtree the schema does not accept
is a miss; a write splices the converted subtree back and keeps its
siblings.

```scala
import dev.constructive.eo.jsoniter.JsoniterPrism
import dev.constructive.eo.avro.jsoniter.*

// Optic[Array[Byte], Array[Byte], Array[Byte], Array[Byte], Affine]
val addressAvro = JsoniterPrism[Person].address.avro

addressAvro.getOption(jsonBytes)            // Some(Avro binary of the address)
addressAvro.replace(avroAddress)(jsonBytes) // JSON bytes, address replaced
```

Both faces need the optional dependencies listed at the top of this
page.

## Surface summary

`AvroPrism[A]` and `AvroTraversal[A]` themselves are the byte
optics — `modify(f)` / `replace(a)` / `getOption` / `foldMap` take
and return `Array[Byte]`, silent pass-through on failure (plus
`sliceBytes` / `graftBytes` on the prism for raw fragments). The
Ior-bearing record surface lives behind `.record`:

| Class                               | Record face (Ior-bearing over `In`)                                       | Inherited `Optic` (over `IndexedRecord`) |
|-------------------------------------|---------------------------------------------------------------------------|------------------------------------------|
| `AvroPrism[A].record`               | `modify(f): In => Ior[Chain[AvroFailure], IndexedRecord]`                 | `getOption`, `replace`, capabilities     |
| `AvroPrism[A].record`               | `transform(f): In => Ior[...]`                                            | —                                        |
| `AvroPrism[A].record`               | `place(a): In => Ior[...]`                                                | —                                        |
| `AvroPrism[A].record`               | `transfer(f): In => C => Ior[...]`                                        | —                                        |
| `AvroPrism[A].record`               | `get(in): Ior[..., A]`                                                    | `getOption(rec): Option[A]`              |
| `AvroPrism[A].fields(…).record`     | same five                                                                 | same                                     |
| `AvroTraversal[A].record`           | `modify(f) / transform(f) / place(a) / transfer(f) / getAll(in): Ior[...]` | —                                       |
| `AvroTraversal[A].fields(…).record` | same five                                                                 | —                                        |

`In` = `IndexedRecord | Array[Byte] | String` on every Ior member.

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
// String street can be rewritten inside a T.
def upgradeStreet[T](t: T)(using CanModify[T, String]): T =
  t.modify[String](_.toUpperCase)

// The drilled prism IS the capability evidence for T = Array[Byte]
// (one optic given per (S, A) pair — the coherence rule applies):
given AvroPrism[String] = streetP
```

```scala mdoc
upgradeStreet(incomingBytes).length   // T = Array[Byte]; no Person materialised
streetP.record.get(incomingBytes.modify[String](_.toUpperCase))
```

And the same consumer serves the mode-1 materialised model
unchanged — an [eo-generics lens](generics.md) on the case
class is equally valid evidence, which is also the natural way to
unit-test it without Avro fixtures.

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
| Observe why a modify missed or failed                      | `.record.modify(...)` — inspect the `Ior` chain    |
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
