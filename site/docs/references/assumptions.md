# Assumptions and limits

eo's guarantees rest on a few assumptions. The library does not check that
your code obeys them; this page collects them, with where each one stops.

## The functions you supply are lawful

An optic is as lawful as the functions it is built from. A `Lens` whose `get`
and `replace` disagree, or a `Prism` whose `reverseGet` does not round-trip,
type-checks and breaks the laws. eo-laws ships a discipline rule set for every
family (`IsoTests`, `LensTests`, `PrismTests`, `OptionalTests`,
`TraversalTests`, `ConditionalWriteTests`, …): register them for your own
optics. A law that ScalaCheck checks on generated values is evidence, not a
proof.

## Equality is meaningful

The laws compare the values an optic returns. A type without a meaningful
equality cannot run them, and an integration whose equality is weaker says so
on its page: kyo's `atField`, for example, is lawful up to field order.

## Failures are values

A miss is the carrier's miss, and a refused write is a `Conditional`
rejection. eo throws in three places only: at a boundary that turns a
third-party throwing API into a failure value, in an argument check when an
optic is constructed, and in a guard for a state that cannot happen. It does
not catch an exception thrown by a function you pass in. The full inventory
is the
[exception audit](https://github.com/Constructive-Programming/eo/blob/main/docs/research/2026-09-22-exception-audit.md).

A `Rejection` is never a legitimate value of a fallible optic's `T`: success
and failure are told apart by one type test (see
[Conditional](../optics/conditional.md)). A fallible optic assumes no round
trip, so its laws compare written sources only.

## Composition is checked at compile time

Every cell of the
[composition matrix](../optics/README.md#composition-matrix) is pinned by
`CompositionMatrixSpec`: an inhabited cell compiles without imports or type
ascriptions, a void cell does not compile. That is a claim about types; the
runtime laws are checked separately. `Indexed` composes only through its own
`andThen`, and the pairs eo does not bridge are listed under
[Composition limits](../optics/README.md#composition-limits).

## One optic given per type pair

A capability (`CanGet[S, A]`, `CanModify[S, A]`, …) is keyed by its type
parameters only. Two optics with the same `S` and `A` in scope are ambiguous:
give the foci newtypes or pass the optic explicitly (see
[Capabilities](../decisions/capabilities.md)).

## Benchmarks are directional

The [benchmarks](../benchmarks/README.md) are JMH runs on one machine. Absolute
times move with the hardware; the ratios against the hand-written baseline
and the allocation per call (B/op) are the durable part. The
[benchmark history chart](https://constructive-programming.github.io/eo/bench/index.html) tracks them over time.

## Platforms and binary compatibility

The core modules and most integrations build for the JVM, Scala.js and Scala
Native; eo-avro and eo-spark are JVM-only, and eo-kyo needs JDK 25 to build.
On Scala Native only the munit suites run (specs2 has no Native build), so
the larger spec suites are checked on the JVM and Scala.js.

MiMa checks every 2.x release against 2.0.0 on all three platforms. eo's
`inline` methods are copied into your bytecode, so a build compiled against
one major version must be recompiled against the next.
