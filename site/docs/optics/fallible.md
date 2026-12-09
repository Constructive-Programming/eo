# Fallible writes and builds

Some writes can be refused: an encoder rejects a value, a path is
missing from the document, a validation fails. eo puts the failure
in the optic's result types, not in a new carrier: a carrier wraps
the focus, never the rebuilt source, so a failing rebuild can only
live in `T`. A fallible
optic is an ordinary `Optional` whose `T` and `B` are
`Conditional[E, _]`:

```scala
type ConditionalOptional[S, A, E] = Optional[S, Conditional[E, S], A, Conditional[E, A]]
```

`Conditional[E, T]` is either the written `T` itself or a `Rejection`
carrying one or more failures `E`. A successful write returns its
value unboxed (`T` is a subtype of `Conditional[E, T]`), so a plain
`A => A` is a valid write function and only a refusal allocates.
[Conditional](conditional.md) is the reference for the type itself.

The carrier stays `Affine`, and both of its arms already fit:

- a **miss** passes its `T` through. A *lenient* miss passes the
  source through, as any `Optional` does; a *strict* miss passes a
  `Rejection` saying why the focus was not found. `ConditionalMode.Strict`
  / `ConditionalMode.Lenient` name the two choices.
- a **hit** rebuilds through `rebuild(m, b)`, which may return a
  `Rejection`. A focus `b` that is already a rejection (the caller's
  function or an inner optic refused) is returned unchanged
  (`Conditional.rebuildWith`).

Because an inner fallible optic's `T` is exactly the outer's `B`,
two fallible optics chain through the ordinary fused `andThen`. A
total optic joins a chain with `.conditional[E]`, which keeps its reads
and lets its write pass a rejection through. `andThen` from a total
`Iso`, `Lens`, `Prism`, `Optional` or `Traversal` into a fallible
optic implies it, so the lift is never written out there:

```scala mdoc:silent
import dev.constructive.eo.data.Conditional
import dev.constructive.eo.optics.{Lens, Optional}

case class Shelf(stock: Int)

val stockL = Lens[Shelf, Int](_.stock, (s, n) => s.copy(stock = n))
val nonNegative = Optional.conditional[Int, Int, String](
  n => Right(n),
  (_, n) => if n < 0 then Conditional.reject(s"negative stock: $n") else n,
)

val shelfStock = stockL.andThen(nonNegative) // = stockL.conditional[String].andThen(nonNegative)
```

```scala mdoc
shelfStock.modify(_ - 3)(Shelf(5))
shelfStock.modify(_ - 9)(Shelf(5))
```

The fallible optic may be a `ConditionalOptional`, a `ConditionalPrism`
or a module optic such as eo-circe's `JsonPrism`; the composite is a
fallible `Optional`. Write `.conditional[E]` yourself where the
total optic is the inner one (`jsonPrism.andThen(lens.conditional[E])`),
or where an optic must be given as `CanWrite` evidence.

A traversal's `.conditional[E]` is all-or-nothing: if any focus is
refused, the write is one `Rejection` carrying every refusal, and
no partially written source is built. `traversal.andThen(fallible)`
is that traversal.

A read therefore has three outcomes, all on the plain `Affine`
carrier:

| Read | Carrier value | Every write returns |
|------|---------------|---------------------|
| the focus | `Hit` | the rebuilt source, or the rebuild's rejection |
| no focus, lenient | `Miss(s)` | the source, unchanged |
| no focus (strict), or a focus that does not read | `Miss(rejection)` | that rejection |

A focus that is there but does not read (corrupt data, a value the
codec cannot decode) is a rejection in *either* mode: `ConditionalMode`
governs absence only, so a lenient optic never passes corrupt data
through.

## Builds that can fail

A rebuild that needs no context is a *build*: a prism's
`reverseGet`. `Prism.conditional` makes a prism whose read is partial
and whose build can refuse — the shape of a codec whose decode and
encode may both fail:

```scala mdoc:silent
import dev.constructive.eo.optics.Prism

val port = Prism.conditional[String, Int, String](
  s => s.toIntOption.filter(n => n >= 0 && n <= 65535).toRight(Conditional.reject(s"not a port: $s")),
  n => if n >= 0 && n <= 65535 then n.toString else Conditional.reject(s"out of range: $n"),
)
```

```scala mdoc
port.getOption("8080")
port.reverseGet(70000)
```

No round trip is assumed: a fallible optic's two directions need
not invert each other, so the laws (`ConditionalWriteLaws`) compare
written sources only, never a value read back with the value
written.

## Replace is a partial put

`replace` (and `modify`) write only where the focus reads. On a
source whose focus does not read they return the read's rejection:

```scala mdoc:silent
case class Server(port: String)

val portField = Lens[Server, String](_.port, (s, p) => s.copy(port = p)).conditional[String]
val serverPort = portField.andThen(port)
```

```scala mdoc
serverPort.replace(81)(Server("80"))
serverPort.replace(81)(Server("junk"))
```

To write over whatever is there, build first, then write with the
optic that addresses the focus. A refused build is a rejected
focus, which the outer optic returns as is:

```scala mdoc
portField.replace(port.reverseGet(81))(Server("junk"))
portField.replace(port.reverseGet(-1))(Server("junk"))
```

This is the same split as an Elgot algebra in the recursion
schemes (`Schemes.elgotM`): the read is a coalgebra that can stop
early with the final answer (a miss, which may be a failure), and
the rebuild is an algebra whose result can fail. A stopped read
keeps no address to write to; the address belongs to the optic one
step out.
