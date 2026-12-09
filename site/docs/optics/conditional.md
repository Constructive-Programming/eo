# Conditional

`Conditional[E, T]` is the result of a write that can be refused:
the written `T` itself, or a `Rejection` carrying one or more
failures `E`. Every fallible optic returns it — see
[Fallible writes and builds](fallible.md) for how the optics use
it; this page is the reference for the type.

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
| `toIor` | `Ior.Left(failures)` or `Ior.Right(t)` |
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
is the same choice cats makes for `Validated`. A traversal's
`.conditional[E]` relies on it: one rejection carries every refused
focus.

## Writing a fallible optic

A fallible optic's write passes an incoming rejection through and
builds only from a success. `Conditional.rebuildWith` is that rule,
and every fallible optic in eo goes through it:

```scala
Conditional.rebuildWith(b)(ok)  // b is a rejection: b; otherwise ok(b)
```

`Optional.conditional` and `Prism.conditional` apply it for you,
so a hand-written write function only returns its own `T` or a
`Conditional.reject`.

## Strict and lenient misses

`ConditionalMode` decides what a write does when the optic finds no
focus:

| Mode | A write that finds no focus returns |
|------|-------------------------------------|
| `ConditionalMode.Strict` | a rejection saying why the focus was not found |
| `ConditionalMode.Lenient` | the source, unchanged |

A focus that is there but does not read (a value the codec cannot
decode) is refused in both modes. The mode only governs absence,
and a hit costs the same in either. The eo-circe optics take the
mode at construction (`codecPrism[S](ConditionalMode.Lenient)`,
`.withConditionalMode(mode)`); a hand-written `Optional.conditional`
chooses per miss, by what its read returns on the left.

## Consuming: `CanWrite`

`CanWrite[S, E, A]` is the capability a fallible optic provides: an
alias of `CanModifyP[S, Conditional[E, S], A, Conditional[E, A]]`.
A method that edits through any fallible optic takes it as
evidence and calls `s.write[A, E](f)`; see
[Capabilities](../decisions/capabilities.md#writes-that-can-fail-canwrite).

## Where it appears

| Where | Type |
|-------|------|
| [Optional](optional.md) | `ConditionalOptional[S, A, E] = Optional[S, Conditional[E, S], A, Conditional[E, A]]`, built by `Optional.conditional` |
| [Prism](prism.md) | `ConditionalPrism[S, A, E]`, built by `Prism.conditional`: a partial read and a build that can refuse |
| `.conditional[E]` on `Iso`, `Lens`, `Prism`, `Optional` and [Traversal](traversal.md) | a total optic that keeps its reads and passes a rejection through on write; their `andThen` into a fallible optic implies it (`lens.andThen(fallible)`) |
| [eo-circe](../integrations/circe.md) | `JsonPrism` / `JsonTraversal` writes return `JsonFocus.Conditional = Conditional[JsonFailure, Json]` |
| eo-laws | `ConditionalWriteLaws` and `ConditionalTraversalLaws`, run by `ConditionalWriteTests` (rule sets `ConditionalWrite` and `ConditionalTraversal`) |
