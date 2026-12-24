# Traversal

Three composed-traversal chains. `naive` is the hand-written `copy` + `map`
equivalent — the baseline that matters. `monocle` is the *same* composition built
with Monocle (`Lens.andThen(Traversal.fromTraverse).andThen(Lens)`,
`Traversal.andThen(Prism)`, nested traversals) — these compositions are first-class
there too, so it's a fair peer. `Traversal.each` (carrier `MultiFocus[PSVec]`) is
EO's vehicle for all three; a `@Setup` guard asserts the three paths agree.
Times are JMH average time per operation in nanoseconds (ns/op, lower is
better).

| Chain (bench) | N | eo (ns/op) | naive (ns/op) | monocle (ns/op) | eo ÷ naive (×, lower is better) |
|---|--:|--:|--:|--:|--:|
| `Lens → each → Lens` (`PowerSeriesBench`) | 4 | 119 | 28 | 200 | 4.3× |
| | 16 | 275 | 109 | 565 | 2.5× |
| | 64 | 867 | 424 | 2 118 | 2.0× |
| | 256 | 3 597 | 1 735 | 21 910 | 2.1× |
| | 1024 | 14 427 | 7 066 | 57 458 | 2.0× |
| | 4096 | 56 727 | 27 877 | 195 152 | 2.0× |
| 5-hop tree (`PowerSeriesNestedBench`) | 4 | 664 | 141 | 1 134 | 4.7× |
| | 16 | 1 469 | 394 | 2 373 | 3.7× |
| | 64 | 5 081 | 1 429 | 9 236 | 3.6× |
| | 256 | 19 962 | 6 007 | 92 723 | 3.3× |
| | 1024 | 77 118 | 23 877 | 237 993 | 3.2× |
| `each → Prism`, 50/50 hit (`PowerSeriesPrismBench`) | 8 | 125 | 26 | 298 | 4.8× |
| | 32 | 375 | 87 | 1 015 | 4.3× |
| | 128 | 1 432 | 338 | 4 142 | 4.2× |
| | 512 | 6 228 | 1 378 | 32 992 | 4.5× |
| | 2048 | 24 866 | 5 601 | 99 889 | 4.4× |

Both `eo` and the hand-written `naive` track **O(N)**. The test is per-element
cost (`ns ÷ element`, traversing `N` leaves — `4N` for the nested tree): once the
fixed per-op setup amortises past the smallest `N`, it flattens to a constant.

| Chain | eo `ns ÷ element` (N small → large) | naive `ns ÷ element` | log-log slope (eo / naive) |
|---|---|---|--:|
| `Lens → each → Lens` | 30 → 17 → 14 → 14 → 14 → 14 | 7.0 → 6.8 → 6.6 → 6.8 → 6.9 → 6.8 | 0.91 / 1.00 |
| 5-hop tree | 42 → 23 → 20 → 20 → 19 | 8.8 → 6.2 → 5.6 → 5.9 → 5.8 | 0.87 / 0.94 |
| `each → Prism` | 16 → 12 → 11 → 12 → 12 | 3.2 → 2.7 → 2.6 → 2.7 → 2.7 | 0.97 / 0.97 |

A least-squares fit on `log(time)` vs `log(N)` gives slopes of **0.87–1.00** for
every eo and naive series (a slope of 1 is exact linearity; the dip below 1 is the
small-`N` fixed cost, which makes the curve concave — i.e. it rules out
*super*-linear growth, not linearity). Error bars are ≤2.9% on all eo/naive
points, so the flattening is signal, not noise. The `eo ÷ naive` overhead settles
at ~2× on the dense Lens chain, ~3–3.5× on the nested tree and ~4–4.5× on the
sparse Prism (whose
miss branch carries inherent per-element plumbing). `monocle` is shown for
reference: eo runs ~1.6–6× faster than it across these sizes, but its scaling on
the shared runner is uneven (note the jump at 256) and not characterised here.

These series were taken while `modify` still went through the carrier. It now maps the
containers directly, which roughly halves the allocation: at 64 elements the nested tree takes
7 608 B/op against 7 512 for the naive code (14 569 before), and the dense Lens chain 1 896
against 1 848 (3 008 before). `modifyF` and composed folds still use the carrier described below.

Under the hood the carrier pairs an existential leftover with a flat `PSVec`
focus vector (`Array[AnyRef]` + an `(offset, length)` window), and two internal
singleton markers (`MultiFocusSingleton` for always-hit Lens morphs,
`MultiFocusPSMaybeHit` for maybe-miss Prism/Optional morphs) let the hot path
write directly into pre-sized builders instead of allocating a per-element
wrapper. The full mechanics and the −59 %…−67 % optimisation history are in the
[composition notes](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/README.md#composition-notes).
