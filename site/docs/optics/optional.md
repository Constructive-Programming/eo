# Optional

The `Affine` carrier holds a focus that may or may not be present — a
0-or-1 focus. Two families use it: `Optional` (read and write) and the
read-only [AffineFold](affine-fold.md).

An `Optional[S, A]` focuses a conditionally-present field — an
`Option[A]` field, a predicate-gated access, a refinement-style
narrowing.

```scala mdoc:silent
import dev.constructive.eo.optics.Optional

case class Contact(flag: Option[String])

val presentFlag = Optional[Contact, Contact, String, String](
  getOrModify = c => c.flag.toRight(c),
  reverseGet  = { case (c, s) => c.copy(flag = Some(s)) },
)
```

```scala mdoc
presentFlag.modify(_.toUpperCase)(Contact(Some("hello")))
presentFlag.modify(_.toUpperCase)(Contact(None))
```

Composition with a Lens is automatic: `lens.andThen(optional)`
summons `Composer[Tuple2, Affine]` under the hood and morphs
the Lens into the Affine carrier. No explicit `.morph` required
on your end.

## A miss is not an error

For a total optic the miss branch is a
silent pass-through: `.modify` / `.replace` return the source
unchanged, `.getOption` returns `None` — no failure value is
allocated or surfaced. When a miss must be *observable*, use the
fallible tier (the fallible-source row of the
[taxonomy](README.md#family-taxonomy)): an optic whose writes return
`Conditional[E, S]`, where a strict miss, a focus that does not read
and a refused rebuild are each a `Rejection` — see
[Writes that can fail](conditional.md#fallible-optics). The
[circe optics](../integrations/circe.md) and the
[jsoniter optics](../integrations/jsoniter.md) are built on it (their
writes return `Conditional[JsonFailure, Json]` and
`Conditional[JsoniterFailure, Array[Byte]]`), and so are the
[Avro optics](../integrations/avro.md) (`Conditional[AvroFailure,
Array[Byte]]` on the byte optic, `Conditional[AvroFailure,
IndexedRecord]` behind `.record`).
