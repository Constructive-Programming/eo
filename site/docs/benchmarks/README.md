# Benchmarks

JMH numbers from [`benchmarks/`](https://github.com/Constructive-Programming/eo/tree/main/benchmarks),
in six groups:

1. **[Core performance](optics.md)** — per-call overhead over
   hand-written field access, with [Monocle](https://www.optics.dev/Monocle/)
   alongside as the other optics library on the operations both implement.
2. **[Capability dispatch](capability-dispatch.md)** — what consuming an optic
   through a capability (`CanGet`, …) costs over calling the optic directly.
3. **[Zero-copy codecs](integrations.md)** —
   one realistic `Order` document edited through circe / avro / jsoniter,
   measured against the decode-modify-encode you'd write by hand (and Monocle,
   which pays the same round-trip).
4. **[Traversal](powerseries.md)** —
   composed multi-focus traversal chains, measured against the hand-written
   `copy` + `map` and the equivalent Monocle composition.
5. **[Plated recursion](plated.md)** —
   `universe` / `transform` / `transformM` against a hand-written visitor and
   Monocle's `Plated`.
6. **[Recursion schemes](schemes.md)** —
   `cata` / `ana` / `hylo` (and the other schemes) against droste and plain
   recursion.

## How these were measured

Times are **JMH average time per operation, lower is better**, in nanoseconds
(ns/op) unless a table says otherwise (the recursion-schemes tiers are in µs).
Allocation is bytes allocated per operation, measured with `-prof gc` (B/op).
Absolute numbers vary by hardware — the *ratios* are the durable signal.

Every table comes from the reproducible **`benchmarks.yml` CI workflow** (always
the same environment — ubuntu-22.04 / temurin@25, `-f 3 -wi 3 -i 5`, error
half-widths ≤ ~5 %, mostly ≤ 2 %), and anyone with Actions access can re-run it.
The figures are gathered across **several runs** of that workflow, though — each
table is refreshed when its bench changes, so a table is internally consistent
(one run) but two tables may come from different run instances. Since each run is
a fresh shared VM, treat *cross-table* absolute comparisons loosely; within a
table, and for the ratios everywhere, the signal holds. The integration,
PowerSeries, Plated and recursion-schemes tables come from the **2026-12-04** runs
(with `-prof gc`, so those sections also quote allocation in B/op — the steadier
of the two signals on a shared runner).

> **JMH caveat.** A shared CI runner still isn't a tuned, quiet desktop, so read
> these as reproducible *directional* data — the shape and the ratios — not
> sub-nanosecond truth. See [Reproducing](#reproducing) and
> [`benchmarks/README.md`](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/README.md).

The [smart-contract compilation demo](../cookbook/uplc-jvm.md) has its own JMH suite — the Scalus CEK
machine against the class files the demo compiles — reported on its page, not
here.

For the trend over time, the nightly sweep pipeline records every full run:
the **[benchmark history chart](https://constructive-programming.github.io/eo/bench/index.html)** plots B/op and ns/op per benchmark
across sweeps, and the latest full table is generated into
[`BENCHMARKS.md`](https://github.com/Constructive-Programming/eo/blob/main/BENCHMARKS.md).

## Reproducing

The integration tables are produced by the **Benchmarks** CI workflow
(`.github/workflows/benchmarks.yml`, manual `workflow_dispatch`) — it uploads a
`jmh-results.json` artifact and renders a summary table to the run page.

Locally, the `bench` / `benchQuick` sbt aliases bake in the standard config
(append a JMH filter to scope):

```sh
sbt bench                          # -f 3 -wi 3 -i 5, whole suite
sbt "bench .*OrderAvroBench.*"     # one class
sbt benchQuick                     # -f 1 -wi 2 -i 3, fast + noisy
```

GC and stack profilers help when a number is surprising:

```sh
sbt "bench -prof gc .*LensBench.*"
sbt "bench -prof stack .*PowerSeries.*"
```
