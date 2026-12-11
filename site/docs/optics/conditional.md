# Conditional

Some writes can be refused: an encoder rejects a value, a path is
missing from the document, a validation fails. eo puts the failure in
the optic's result types, not in a new carrier. A carrier wraps the
focus, never the rebuilt source, so a failing rebuild can only live in
`T`.

That result type is `Conditional[E, T]`: the written `T` itself, or a
`Rejection` carrying one or more failures `E`. This page describes the
type first, then the optics that return it.

```scala
opaque type Conditional[+E, +T] >: T = Rejection[E] | T

final class Rejection[+E](val failures: NonEmptyChain[E])
```

## A success is the value itself

The lower bound `>: T` makes every `T` a `Conditional[E, T]`. A
successful write returns its value as is: nothing is wrapped or
boxed, and only a refusal allocates (the `Rejection` and its
chain). The same bound makes a plain `A => A` a valid
`A => Conditional[E, A]`, so a write function that never refuses
needs no change.

Success and failure are told apart by one type test, so a
`Rejection` must never be a legitimate value of `T`.

## Making one

| Expression | Result |
|------------|--------|
| any `t: T` | `t`, a success |
| `Conditional.reject(e)` | a rejection with one failure |
| `Conditional.rejectAll(es)` | a rejection with the failures of a `NonEmptyChain[E]` |
| `Conditional.fromEither(either)` | `Right(t)` → `t`; `Left(es)` → a rejection with `es` |

```scala mdoc:silent
import dev.constructive.eo.data.Conditional

def quantity(n: Int): Conditional[String, Int] =
  if n > 0 then n else Conditional.reject(s"quantity must be positive: $n")

def price(cents: Long): Conditional[String, Long] =
  if cents >= 0 then cents else Conditional.reject(s"negative price: $cents")
```

## Reading one

The operations are extensions in `Conditional`'s companion, so
they need no import beyond the type:

| Operation | Returns |
|-----------|---------|
| `fold(onRejected, onOk)` | `onRejected(failures)` or `onOk(t)`, after one type test |
| `isRejected` | `true` for a rejection |
| `toEither` | `Left(failures)` or `Right(t)` |
| `toOption` | `None` or `Some(t)` |
| `getOrElse(default)` | `t`, or `default` on a rejection |
| `map(f)` | `f(t)`; a rejection passes through |

```scala mdoc
quantity(3).map(_ * 2)
quantity(0).fold(failures => failures.toChain.toList.mkString("; "), n => s"ok: $n")
quantity(0).toEither
quantity(0).getOrElse(1)
```

## Combining

`Conditional[E, _]` has an accumulating `Applicative`, given in its
companion: `map2`, `mapN` and `ap` keep the failures of *every*
rejected side, like cats' `Validated`.

```scala mdoc
import cats.syntax.all.*

(quantity(2), price(450L)).mapN((q, p) => q * p)
(quantity(0), price(-1L)).mapN((q, p) => q * p)
```

There is no `Monad`: `flatMap` would run the second step only after
the first succeeded, and so would drop that step's failures. This
is the same choice cats makes for `Validated`, and it is what lets a
fallible traversal report every refused focus at once
([below](#joining-a-chain)).

## Fallible optics

A fallible optic is an ordinary `Optional` whose `T` and `B` are
`Conditional[E, _]`:

```scala
type ConditionalOptional[S, E, A] = Optional[S, Conditional[E, S], A, Conditional[E, A]]
```

The carrier stays `Affine`, and both of its arms already fit:

- a **hit** rebuilds through `rebuild(m, b)`, which may return a
  `Rejection`. A focus `b` that is already a rejection (the caller's
  function or an inner optic refused) is returned unchanged.
- a **miss** passes its `T` through. What that `T` is depends on why
  the read missed, as the table below shows.

The hit rule is `Conditional.rebuildWith`, and every fallible optic
in eo goes through it:

```scala
Conditional.rebuildWith(b)(ok)  // b is a rejection: b; otherwise ok(b)
```

`Optional.conditional` and `Prism.conditional` apply it for you, so
a hand-written write function only returns its own `T` or a
`Conditional.reject`.

A read has three outcomes, all on the plain `Affine` carrier:

| Read | Carrier value | Every write returns |
|------|---------------|---------------------|
| the focus | `Hit` | the rebuilt source, or the rebuild's rejection |
| no focus, lenient | `Miss(s)` | the source, unchanged |
| no focus (strict), or a focus that does not read | `Miss(rejection)` | that rejection |

`ConditionalMode.Strict` and `ConditionalMode.Lenient` name the two
policies for absence. A focus that is there but does not read
(corrupt data, a value the codec cannot decode) is a rejection in
*either* mode, so a lenient optic never passes corrupt data through;
a hit costs the same in both. The eo-circe optics take the mode at
construction (`codecPrism[S](ConditionalMode.Lenient)`,
`.withConditionalMode(mode)`); a hand-written `Optional.conditional`
chooses per miss, by what its read returns on the left.

### Joining a chain

Because an inner fallible optic's `T` is exactly the outer's `B`,
two fallible optics chain through the ordinary fused `andThen`. A
total optic joins a chain with `.conditional[E]`, which keeps its
reads and lets its write pass a rejection through. `andThen` from a
total `Iso`, `Lens`, `Prism`, `Optional` or `Traversal` into a
fallible optic implies it, so the lift is never written out there:

```scala mdoc:silent
import dev.constructive.eo.optics.{Lens, Optional}

case class Shelf(stock: Int)

val stockL = Lens[Shelf, Int](_.stock, (s, n) => s.copy(stock = n))
val nonNegative = Optional.conditional[Int, String, Int](
  n => Right(n),
  (_, n) => if n < 0 then Conditional.reject(s"negative stock: $n") else n,
)

val shelfStock = stockL.andThen(nonNegative) // = stockL.conditional[String].andThen(nonNegative)
```

```scala mdoc
shelfStock.modify(_ - 3)(Shelf(5))
shelfStock.modify(_ - 9)(Shelf(5))
```

The fallible optic may be a `ConditionalOptional`, a
`ConditionalPrism` or a module optic such as eo-circe's `JsonPrism`;
the composite is a fallible `Optional`. Write `.conditional[E]`
yourself where the total optic is the inner one
(`jsonPrism.andThen(lens.conditional[E])`), or where an optic must be
given as `CanWrite` evidence.

A traversal's `.conditional[E]` is all-or-nothing: if any focus is
refused, the write is one `Rejection` carrying every refusal, and no
partially written source is built. `traversal.andThen(fallible)` is
that traversal.

### Builds that can fail

A rebuild that needs no context is a *build*: a prism's
`reverseGet`. `Prism.conditional` makes a prism whose read is partial
and whose build can refuse, the shape of a codec whose decode and
encode may both fail:

```scala mdoc:silent
import dev.constructive.eo.optics.Prism

val port = Prism.conditional[String, String, Int](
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

### Replace is a partial put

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

## Reading the reason: `read`

`getOption` says only whether the focus is there. `read` also says
why it is not: it returns one `Conditional[E, Option[A]]` for the
three outcomes of the table above.

| The read | `read(s)` |
|----------|-----------|
| finds the focus | `Some(a)` |
| no focus (strict), or a focus that does not read | the rejection every write would return |
| no focus, lenient | `None` |

```scala mdoc:silent
// No `port` key: a lenient miss. A `port` that is not a port: a rejection.
val portSetting = Optional.conditional[Map[String, String], String, Int](
  m =>
    m.get("port") match
      case None    => Left(m)
      case Some(p) => port.getOption(p).toRight(Conditional.reject(s"not a port: $p")),
  (m, n) => m.updated("port", n.toString),
)
```

```scala mdoc
portSetting.read(Map("port" -> "8080"))
portSetting.read(Map("port" -> "junk"))
portSetting.read(Map.empty)
```

`read` works on every fallible optic whose carrier can miss: a
`ConditionalOptional`, a `ConditionalPrism`, a chain of them, and the
single-focus module optics (eo-circe's `JsonPrism`, eo-jsoniter's
`JsoniterPrism`, eo-avro's `AvroPrism`). It reads only: no write
runs, and a hit allocates only the `Some`.

## Consuming: `CanWrite` and `CanRead`

`CanWrite[S, E, A]` is the capability a fallible optic provides: an
alias of `CanModifyP[S, Conditional[E, S], A, Conditional[E, A]]`.
A method that edits through any fallible optic takes it as
evidence and calls `s.write[E, A](f)`; see
[Capabilities](../decisions/capabilities.md#writes-that-can-fail-canwrite).
`CanRead[S, E, A]` is its read twin: a method that reads through any
fallible optic takes it and calls `s.read[E, A]`, which is `read`
above.

## Where it appears

| Where | Type |
|-------|------|
| [Optional](optional.md) | `ConditionalOptional[S, E, A]`, built by `Optional.conditional` |
| [Prism](prism.md) | `ConditionalPrism[S, E, A]`, built by `Prism.conditional`: a partial read and a build that can refuse |
| `.conditional[E]` on `Iso`, `Lens`, `Prism`, `Optional` and [Traversal](traversal.md) | a total optic that keeps its reads and passes a rejection through on write |
| [Plated](modify.md) | `transformC` / `transformAllC`: a bottom-up rewrite whose every step may refuse; sibling refusals accumulate |
| [eo-circe](../integrations/circe.md) | `JsonPrism` / `JsonTraversal` writes return `JsonFocus.Conditional = Conditional[JsonFailure, Json]` |
| eo-laws | `ConditionalWriteLaws` and `ConditionalTraversalLaws`, run by `ConditionalWriteTests` (rule sets `ConditionalWrite` and `ConditionalTraversal`) |
