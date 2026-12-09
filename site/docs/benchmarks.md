# Benchmarks

JMH numbers from [`benchmarks/`](https://github.com/Constructive-Programming/eo/tree/main/benchmarks),
in six groups:

1. **[Optic micro-benchmarks](#optic-micro-benchmarks)** — per-call overhead over
   hand-written field access, with [Monocle](https://www.optics.dev/Monocle/)
   alongside as the other optics library on the operations both implement.
2. **[Capability dispatch](#capability-dispatch)** — what consuming an optic
   through a capability (`CanGet`, …) costs over calling the optic directly.
3. **[Integration: edit without decoding](#integration-edit-without-decoding)** —
   one realistic `Order` document edited through circe / avro / jsoniter,
   measured against the decode-modify-encode you'd write by hand (and Monocle,
   which pays the same round-trip).
4. **[PowerSeries composition](#powerseries-traversal-with-downstream-composition)** —
   composed multi-focus traversal chains, measured against the hand-written
   `copy` + `map` and the equivalent Monocle composition.
5. **[Plated recursion](#plated-recursion-read-universe-write-transform-vs-a-hand-visitor-and-monocle)** —
   `universe` / `transform` / `transformM` against a hand-written visitor and
   Monocle's `Plated`.
6. **[Recursion schemes](#recursion-schemes)** —
   `cata` / `ana` / `hylo` (and the other schemes) against droste and plain
   recursion.

## How these were measured

All figures are **average time per operation in nanoseconds (ns/op); lower is
better.** Absolute numbers vary by hardware — the *ratios* are the durable
signal.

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

The [blockchain smart contract compilation demo](cookbook/uplc-jvm.md) has its own JMH suite — the Scalus CEK
machine against the class files the demo compiles — reported on its page, not
here.

For the trend over time, the nightly sweep pipeline records every full run:
the **[benchmark history chart](https://constructive-programming.github.io/eo/bench/index.html)** plots B/op and ns/op per benchmark
across sweeps, and the latest full table is generated into
[`BENCHMARKS.md`](https://github.com/Constructive-Programming/eo/blob/main/BENCHMARKS.md).

## Optic micro-benchmarks

For a single operation the hand-written baseline is direct field access
(`order.id`) or a `copy` — sub-nanosecond, the floor any optic adds overhead
over. The honest question these tables answer is *how little* an optic costs over
that floor. `eo` is this library's method; `Monocle` is the same operation in
the other optics library, shown alongside as a reference point — the `ratio` column,
where present, is the two libraries head to head.

**Lens** (`Tuple2` carrier) — shallow `order.id` and a depth-3 `customer.address.street`:

| Operation | eo | Monocle | ratio |
|---|--:|--:|--:|
| `get` (`id`)          |  1.15 |  1.30 | 1.13× |
| `replace` (`id`)      |  4.71 |  4.75 | 1.01× |
| `modify` (`id`)       |  5.17 |  5.24 | 1.01× |
| `modify` (deep `street`) | 35.36 | 30.93 | 0.87× |

The cost over hand-written field access is essentially nil. `GetReplaceLens`
stores `get` / `enplace` as plain fields and specialises its fused `modify`, so
the hot path is a two-function composition — no `(X, A)` tuple allocation — and
`get` lands within a few tenths of a ns of a bare `order.id`. Monocle sits in the
same place. **Monocle is faster on the depth-3 `street` modify** (~1.15×): both
rebuild the same three records through a fused composed optic (EO's `inline`
`GetReplaceLens.andThen`, Monocle's composed `Lens`), and EO's per-hop
`get`/`enplace` closure pair carries a touch more indirection than Monocle's
purpose-built `case class Lens` — a small constant that first shows at depth 3.

**Prism** (`Either` carrier) — `Option[Int]` plus an `Either[String, Int]`
Right-prism:

| Operation | eo | Monocle |
|---|--:|--:|
| `getOption` Some | 1.01 | 1.15 |
| `getOption` None | 1.01 | 1.15 |
| `reverseGet`     | 2.77 | 2.94 |
| Right `getOption` (Right) | 2.67 | 2.82 |
| Right `getOption` (Left)  | 1.15 | 1.30 |
| Right `reverseGet`        | 2.64 | 2.93 |

**Iso** (`Direct` carrier) — `Address ↔ (String, String, String, String)`:

| Operation | eo | Monocle |
|---|--:|--:|
| `get`        | 4.58 | 4.68 |
| `reverseGet` | 3.98 | 4.11 |

`BijectionIso` stores both directions as plain fields — same shape and
direct-call hot path as Monocle's `case class Iso`. (`Direct` is now an `opaque
type`; the `wrap` / `unwrap` at the carrier boundary are `transparent inline`
identities, so the hot path is unchanged.)

**Optional** (`Affine` carrier) — leaf `Option[String]`, composed through a
`Nested0..6` Lens chain via cross-carrier `.andThen` (the `Morph[Tuple2, Affine]`
auto-lifts each hop):

| Operation | eo | Monocle |
|---|--:|--:|
| `modify_0` (Some)  | 29.07 | 23.62 |
| `modify_0` (None)  |  1.15 |  1.01 |
| `replace_0`        |  6.00 |  5.92 |
| `modify_3`         | 45.12 | 68.56 |
| `modify_6`         | 79.49 | 114.49 |
| `loyaltyId` (Some) | 21.26 | 18.28 |
| `loyaltyId` (None) |  1.15 |  1.16 |

At composition depth the per-hop cost stays low: `modify_3` and `modify_6` track
the work of a hand-written nested `copy` with an `Option` match at the leaf, since
the fused `andThen` composers are `inline` — each compose site splices distinct
lambdas, so a deep chain doesn't reuse one shared `andThen$$anonfun$` bytecode and
trip C2's recursive-inline cap (before that, `modify_6` was ~1.6× slower). Monocle
lands a little behind here (`modify_3` ~1.5×, `modify_6` ~1.4×). **Monocle is
faster at the single-hit leaf** (`modify_0` / `loyaltyId` Some) — its
`Option`-specialised internals shave the per-hit cost EO's generic `Affine` leaf
carries to stay uniform across families. The `loyaltyId` rows are the canonical
`customer.loyaltyId: Option[String]` focus (in memory — Avro omits it as a union),
Some and None branches.

**Getter / Modify** (`Direct` / `ModifyF`) — depth-0/3/6 over `Nested`. Both
families compose through the fused **`inline` `andThen`** on their concrete
subclasses (`Getter` / `Modify`), so every row builds a *composed*
optic on both sides and dispatches through it once — apples-to-apples with
Monocle's composed `Getter`/`Setter`.

| Depth | Getter eo | Getter Monocle | Setter eo | Setter Monocle |
|---|--:|--:|--:|--:|
| `_0` |  1.01 |  0.58 |  3.18 |  3.20 |
| `_3` |  5.01 |  8.39 | 12.61 | 28.92 |
| `_6` | 10.76 | 22.30 | 25.94 | 54.76 |

At composition depth both families stay close to the hand-written baseline — a
depth-N chain of `.get` calls, or a nested `copy` for the modifier. The lever is
`inline` on the same-carrier `andThen`: each compose site splices a *distinct*
lambda, so a depth-N chain becomes distinct synthetic methods per level. A plain
`def` reuses one shared `andThen$$anonfun$` bytecode across the chain, which C2
reads as recursion and caps (`MaxRecursiveInlineLevel`), leaving the deep tail as
virtual `Function1.apply`; splicing distinct lambdas sidesteps that cap with no
JVM flag. Modify (benchmarked as `SetterBench`; Monocle's family is still `Setter`) additionally sheds its per-hop `ModifyF` allocation (the fused
`Modify` writes through `modifyFn` directly: depth-6 800→120 B/op). Monocle
gets the same un-capped inlining from a fresh anonymous class per compose, and
trails here (~1.7–2.3× at `_3`/`_6`). **Monocle is faster at the scalar leaf**
(`_0`, `order.id`) by a few tenths of a ns — the sub-nanosecond floor where its
specialised case classes shave the last field load and EO's generic carrier does
not.

**Fold / Traversal** — Fold `foldMap(identity)` over `List[Int]`; Traversal
`each.modify` over the canonical `Order.lines` (bump each line's `qty`), sweeping
size:

| Size | Fold eo | Fold Monocle | Traversal eo | Traversal Monocle | Traversal speedup |
|---|--:|--:|--:|--:|--:|
| 8   |    20.7 |    21.3 |   119.8 |    341.1 | 2.8× |
| 64  |   293.8 |   281.6 |   917.8 |  2 289.7 | 2.5× |
| 512 | 3 770.1 | 3 634.0 | 7 874.8 | 37 929.5 | 4.8× |

The hand-written reference is a bare `foldLeft` for the fold and an `xs.map` +
`copy` for the traversal. **Fold is on par with Monocle** (0.97–1.04× across sizes)
— both collapse to the *same* `cats.Foldable[List].foldMap`, one `Monoid.combine`
per element, exactly what a hand-written `foldMap` does. EO's `Fold.apply` returns a
concrete `ForgetFold` whose eager `foldMap` member folds straight through the
captured `Foldable[F]` — the same stored-method shape as Monocle's
`Fold.fromFoldable`. Before that specialisation EO routed every fold through the
generic `Optic.foldMap` extension, and paid for it: ~5× at size 8 (`109 → 21` ns),
~2.9× at 64, ~1.8× at 512. That overhead was a per-*call* constant (the
`ForgetfulFold[Forget[F]]` summon, an intermediate `S => M` closure, and a
box/unbox), **not** per-element — which is why it dominated small folds and faded
into the asymptote on large ones. It was also invisible to `-prof gc` (the two were
always allocation-identical at 14 080 B/op @512; escape analysis elides the
closure, so the cost was cycles, not bytes — only CI's low-noise timing resolves
it). The traversal is where the carriers genuinely diverge: EO's `each` (carrier
`MultiFocus[PSVec]`) collects element references into a flat focus vector and
rebuilds via `Functor[PSVec].map`, where Monocle wraps each element in
`Applicative[Id]` — so EO tracks the hand-written `map` more closely and
Monocle trails, widening to ~4.8× by 512 line items (each element pays a `LineItem`
copy that dwarfs the carrier difference).

## Capability dispatch

`CapsBench` backs the [capabilities](decisions/capabilities.md) doctrine — "consume via capability,
construct via optic" — with four variants per operation on the canonical `Order`:

- `*Direct` — receiver typed as the concrete class (`GetReplaceLens`, `ForgetFold`): the
  fused member, today's baseline.
- `*Cap` — receiver typed as the capability trait (`CanGet`, `CanModify`, `CanFold`):
  interface dispatch into the **same final method**, since the concrete classes implement
  the capabilities directly. This is what a consuming signature pays when handed a concrete
  optic.
- `*DerivedHeld` — the capability derived once from a generic `Optic[…, F]` given and
  reused: the wrapper's per-call cost with the summon amortised.
- `*DerivedPerCall` — the given re-summoned inside the measured call (a fresh SAM every
  invocation): what a generic method's use-site pays when its optic given is bound only at
  the generic type. This is the honest worst case — the held variants structurally cannot
  falsify "the ergonomics are free", so this one exists to try.

Operations: `get` (shallow `order.id` + depth-3 `street`), `modify` (same two), and
`foldMap` over an 8-element list.

| Operation | Direct | Cap | DerivedHeld | DerivedPerCall |
|---|--:|--:|--:|--:|
| `get` (`id`)              |  0.81 |  0.90 |  1.77 |  1.15 |
| `get` (deep `street`)     |  1.06 |  1.19 |     — |     — |
| `modify` (`id`)           |  5.49 |  5.36 |  5.61 |  5.42 |
| `modify` (deep `street`)  | 27.47 | 28.80 |     — |     — |
| `foldMap` (8 ints)        | 20.45 | 20.14 | 21.37 | 19.12 |

(Error half-widths ≤ ±0.71 ns on every row.)

The doctrine holds: **capability-typed calls are free where it matters.** The `Cap` column —
what a consuming signature pays when handed a concrete optic — sits within ~0.1 ns of direct
on the scalar reads and inside the error bars on `modify` / `foldMap`; the only visible gap is
~1.3 ns (~5 %) on the depth-3 modify. The derived-wrapper route costs at most ~1 ns of fixed
overhead on the cheapest op (`get`: 0.81 → 1.77 held) and disappears entirely once the op does
real work (`modify` and `foldMap` land within noise across all four variants). The per-call
summon — a fresh SAM per invocation — is *cheaper* than the held wrapper on `get`
(1.15 vs 1.77): the freshly-allocated wrapper is escape-analysis-elided at its monomorphic
use, while the held one is a real field load and double dispatch. So the honest worst case,
re-deriving the capability on every call of a generic method, costs ~0.35 ns over direct.

## Integration: edit without decoding

The three integration benches share **one realistic `Order` document** — deep
(`customer.address.street`, depth 3), wide (≥5 fields per level), and arrayed
(`lines`) — so the JSON/Avro backends are directly comparable. Baselines per
metric: `eo` (this library's optic), `naive` (`decode → copy → re-encode`), `monocle` (decode → Monocle
optic → encode), and backend-specific honest comparators (circe's `hcursor` /
`direct` AST edits; jsoniter's hand-rolled partial-scan `native`).

**The thesis, in one line:** a pinpoint read/edit through eo is *flat in
document size*, while decode-modify-encode is *linear* — so the advantage is
small on tiny payloads and enormous on large ones. The exception is whole-array
work, where every approach must visit every element.

### circe — `JsonPrism` / `JsonTraversal` over `Json`

Scalar deep edit, `customer.address.street`:

| size | eo | hcursor | direct | naive | monocle | eo vs naive |
|--:|--:|--:|--:|--:|--:|--:|
| 8   | 1 358 | 1 369 | 1 256 |   3 347 |   3 582 |  2.5× |
| 64  | 1 317 | 1 357 | 1 235 |  21 584 |  22 447 |   16× |
| 512 | 1 318 | 1 397 | 1 275 | 243 972 | 259 473 |  185× |

The edit is **flat** (~1.3 µs and 2 720 B/op at any size); `naive` / `monocle`
scale with the whole payload (17 KB/op at 8 line items, 908 KB/op at 512).
`direct` `JsonObject` surgery is the fastest hand form (what `JsonPrism`
mirrors); `hcursor` is competitive. There is one `eo` column: since 2.0 every
write returns `Conditional[JsonFailure, Json]`, and a hit costs the same in
`ConditionalMode.Strict` and `ConditionalMode.Lenient` — the mode only decides what a miss
returns. A write that does not land is cheap: a lenient miss allocates 72 B/op,
a strict miss 104 B/op, and a focus that does not decode refuses in ~50 ns
(232 B/op) without rebuilding anything.

Array write-traversal, `lines[*].name`:

| size | eo | hcursor | direct | naive | monocle |
|--:|--:|--:|--:|--:|--:|
| 8   |   4 869 |   5 141 |   4 722 |   3 586 |   4 095 |
| 64  |  37 218 |  38 112 |  33 874 |  25 124 |  28 566 |
| 512 | 301 760 | 296 217 | 287 325 | 260 230 | 357 921 |

These two tables were re-measured on 2026-12-08, on a different machine from
the rest of this page (2 forks × 5 iterations; the error is up to ±10% on the
array rows): compare within a table, not with the Avro and jsoniter numbers
below.

Honest result: a whole-array rewrite is O(elements) for everyone, so the cursor
walk has no *structural* edge — but EO's `JsonTraversal` now lands right on the
hand-written cursor / AST forms (`eo` ≈ `hcursor` ≈ `direct`), after the
per-element path stopped re-allocating its walk state (`JsonWalk` uses flat
index loops, not per-element `Array→Vector`/`zip`/`foldRight`). It trails
`naive` by 1.2–1.5× — a bulk decode-map-encode is the most cache-friendly way
to rewrite *every* element — and allocates about a third less (620 KB/op
against 965 KB/op at 512) — so reach for JSON traversals for composition, diagnostics, and
pinpoint edits, not raw whole-array throughput. (Avro below is the opposite,
because its per-element decode is so costly.)

### avro — `AvroPrism` / `AvroTraversal` over `IndexedRecord`

Scalar `customer.address.street` (`loyaltyId` is omitted — kindlings encodes
`Option` as a union, navigated via `.union[Branch]`):

| size | eo read | naive read | eo modify | naive modify | read speedup | modify speedup |
|--:|--:|--:|--:|--:|--:|--:|
| 8   | 31.8 |    418 | 105 |    753 |  13× | 7.2× |
| 64  | 31.5 |  2 869 | 105 |  5 129 |  91× |  49× |
| 512 | 31.7 | 22 060 | 107 | 39 645 | 696× | 369× |

The flat-vs-linear story at its extreme: a field read is **~32 ns (88 B/op)
regardless of record size**, against 69 781 B/op for the decode at 512 — a ~700×
time gap by 512 line items. The modify is flat too (~105 ns, 344 B/op). Array
write `lines[*].name`:

| size | eo | naive | monocle | eo speedup |
|--:|--:|--:|--:|--:|
| 8   |    571 |    860 |  1 087 | 1.5× |
| 64  |  4 813 |  6 485 |  7 894 | 1.3× |
| 512 | 36 035 | 51 940 | 77 610 | 1.4× |

EO is ~1.3–1.5× faster than the hand-written decode-modify-encode *even on a
full-array write*, and allocates ~25 % less (169 659 vs 226 292 B/op at 512) —
walking to the array and rebuilding only the touched parents beats decoding every
line item, though by a modest margin. (`monocle` here is that same round-trip,
since Monocle has no `IndexedRecord` carrier.)

### jsoniter — `JsoniterPrism` / `JsoniterTraversal` over `Array[Byte]`

`native` is a hand-rolled `JsonReader` that walks to the focus and `skip()`s
every sibling — the optimum a jsoniter expert writes, which eo automates.

| metric | size | eo | native | naive | monocle | eo vs naive |
|---|--:|--:|--:|--:|--:|--:|
| `street` read   |   8 |   164 |    781 |   1 462 |   1 452 |  8.9× |
| `street` read   |  64 |   164 |  4 202 |   9 472 |   9 374 |   58× |
| `street` read   | 512 |   165 | 33 241 |  75 083 |  75 487 |  454× |
| `street` modify | 512 | 2 856 |     — | 130 018 | 130 097 |   46× |
| `lines[*].price` fold | 512 | 73 603 | 61 533 | 79 673 | 357 541 | 1.1× |

The byte-walk read is **flat at ~164 ns and 128 B/op** (the full decode allocates
193 216 B/op at 512); even the hand-rolled `native` scan scales (it tokenises
everything it passes), so eo beats it ~4.8× at size 8 and ~200× at 512. The
`modify` splice is O(bytes), so it grows (236 ns at size 8, 2 856 ns at 512) but
stays ~10× (size 8) to ~46× (512) under a re-encode. The **fold** must touch every
element, so eo lands ~1.2× behind `native` and only ~1.1× under `naive`.

**eo-jsoniter vs eo-circe** (the `JsoniterBench` cross-EO comparison, on the
canonical `Order` swept over size 8/64/512, CI): eo-circe parses the whole
document each call (`circeParse` then drill), so it is O(size); the eo-jsoniter
byte-walk is flat. One-shot scalar read (`$.id`): jsoniter ~31 ns at *every* size
vs circe 3 265 → 167 446 ns, a gap that grows from **~105× (size 8) to ~5 400×
(512)** as the parse cost climbs. `.replace`/`.modify $.id`: jsoniter 79 → 2 662
ns (O(bytes) splice) vs circe ~7 200 → ~339 000 ns, **~90–165×**. The array
`lines[*].price` fold narrows to **~4×** — both must visit every element. (A
deliberately-absent `$.customer.absent` miss costs eo-jsoniter a flat ~148 ns and
0 B/op; there is no honest circe peer, since a typed codec can't drill an absent
field.)
The
[design spike](https://github.com/Constructive-Programming/eo/blob/main/docs/research/2026-04-29-eo-jsoniter-spike.md)
covers the carrier choice and splice mechanics.

## PowerSeries traversal with downstream composition

Three composed-traversal chains. `naive` is the hand-written `copy` + `map`
equivalent — the baseline that matters. `monocle` is the *same* composition built
with Monocle (`Lens.andThen(Traversal.fromTraverse).andThen(Lens)`,
`Traversal.andThen(Prism)`, nested traversals) — these compositions are first-class
there too, so it's a fair peer. `Traversal.each` (carrier `MultiFocus[PSVec]`) is
EO's vehicle for all three; a `@Setup` guard asserts the three paths agree.

| Chain (bench) | N | eo | naive | monocle | eo ÷ naive |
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

Under the hood the carrier pairs an existential leftover with a flat `PSVec`
focus vector (`Array[AnyRef]` + an `(offset, length)` window), and two internal
singleton markers (`MultiFocusSingleton` for always-hit Lens morphs,
`MultiFocusPSMaybeHit` for maybe-miss Prism/Optional morphs) let the hot path
write directly into pre-sized builders instead of allocating a per-element
wrapper. The full mechanics and the −59 %…−67 % optimisation history are in the
[composition notes](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/README.md#composition-notes).

## Plated recursion — read (`universe`) + write (`transform`) vs a hand visitor (and Monocle)

`PlatedBench` measures eo's `Plated` against the hand-written recursion
("visitor") you'd write without optics — the baseline that matters — with
Monocle's `monocle.function.Plated` alongside for reference, over three
subjects: a normal-depth `Expr` tree, a degenerate deep `Bin` spine, and a
normal-depth circe `Json` tree (via the universal `Plated[Json]`). The `Plated`
carrier is PSVec-native, so neither path converts to a `List` and back.

| Op | Subject | eo | monocle | visitor | eo ÷ visitor | eo ÷ visitor B/op |
|---|---|--:|--:|--:|--:|--:|
| `universe` | `Expr` balanced | 90 983 | 3 312 592 | 56 421 | 1.6× | 1.50× |
| | `Json` balanced | 210 402 | 3 464 986 | 102 422 | 2.1× | 2.00× |
| | `Bin` deep spine | 97 515 | **SO** | 61 774 | 1.6× | 1.83× |
| `transform` | `Expr` balanced | 96 187 | 180 809 | 76 523 | 1.3× | 1.00× |
| | `Bin` deep spine | 156 868 | **SO** | 46 337 | 3.4× | 2.78× |
| `everywhere ∘ Var.name` | `Expr` balanced | 122 133 | — | 76 523 | 1.6× | 1.36× |
| `transformM` (`Either`) | `Expr` balanced | 183 033 | 198 421 | 90 272 | 2.0× | 1.26× |
| | `Bin` deep spine | 182 648 | — | 66 439 | 2.7× | 2.70× |

(ns/op at n=4096, run of 2026-12-04 — 3-fork on the shared runner, so absolute
numbers run higher than a quiet desktop; the ratios are the signal and sub-~1.5×
time differences aren't meaningful — a few of these points carry ±13–17 % error
bars; B/op is the steadier signal. **SO** = `StackOverflowError`; — = not
benched: Monocle's `transformM` recurses on the call stack like its `transform`,
and `everywhere` is an eo optic with no Monocle twin.)

Four results:

- **`universe` stays within ~2× of the hand-written visitor.** Reading children
  straight off the PSVec carrier (no `List` round-trip, explicit worklist, result
  built forwards in a `ListBuffer`) runs at ~1.6× the visitor's time on `Expr` and
  on the deep spine and ~2.1× on `Json` — across all three sizes, 1.6–2.4× — and
  allocates 1.5× (`Expr`), 1.8× (spine) and 2.0× (`Json`) the visitor's bytes: the
  worklist and one children array per internal node. Monocle is ~16–36× slower at
  n=4096 and allocates ~16× more, its lazy-`#:::` append going quadratic, and it is
  *not stack-safe*: both `universe` and `transform` `StackOverflowError` on the
  degenerate spine at depth ≳2048. EO clears the spine at every size here and at
  100k in the stack-safety test, so the deep rows compare EO against the visitor
  only.
- **`transform` matches the hand-written visitor's allocation and is stack-safe.**
  It is a **hybrid**: a direct call-stack recursion while shallow, handing any
  subtree past a depth bound to the heap-stack machine so a degenerate spine
  still can't overflow. (`rewrite` keeps its own `cats.Eval` trampoline — it stays
  stack-safe on *both* the descent and a long re-fire chain, which a synchronous
  machine would put back on the call stack.) The recursive path is
  `f(mapChildren(node, rec))`, and a `generics.plate[S]` instance generates
  `mapChildren` as one pattern match that rebuilds the node straight from the
  rewritten children — the visitor's own shape — so it allocates exactly what the
  visitor does (1.00× B/op on `Expr` at every size, and on the spine at n=64 and
  512) and runs at ~1.3–1.5× its time on `Expr`, ~1.6–1.9× on the shallow spine.
  The deep spine past the depth bound takes the heap machine (one children array
  and one frame per node): 2.8× B/op, 3.4× time at n=4096. Monocle's `transform`
  is ~1.3–1.9× slower than eo's on `Expr` and allocates ~1.5–2.1× more.
- **The same rewrite as an optic, `everywhere ∘ (Var prism ∘ name lens)`,** costs
  ~1.6–2.0× the visitor's time and ~1.36× its bytes — the price of the composed
  prism and lens on every node over a single hand-written match.
- **`transformM` carries the effect for ~2× the visitor's time.** On `Expr` it runs
  ~2.0–2.2× the visitor (all-`Right` `Either`, so this is the effect plumbing's own
  cost) at 1.26–1.57× its bytes; Monocle's `transformM` is within ~15 % of eo's
  time but allocates ~1.3–1.5× more. The deep spine runs 2.7–3.4× the visitor's
  time, 1.8–2.9× its bytes.

The residual time gap on the recursive path is dispatch, not allocation: the
child function and `mapChildren` are interface calls where the visitor calls
itself directly. The rest is the heap stack the deep fallback uses, so it
never overflows; the recursive visitor shares Monocle's call-stack ceiling and
survives the spine here only because `n` is bounded.

## Recursion schemes

`SchemesBench` runs the same three workloads four ways over a perfect binary tree of
4 096 leaves (depth 12, 8 191 nodes): `cata` folds a prebuilt tree to its leaf sum,
`ana` builds the tree from a seed, and `hylo` builds and folds in one fused pass (no
intermediate tree). **eo (untyped)** runs the schemes straight over the native `Bin`
(`Schemes.untyped`, children via `Plated[Bin]`); **eo (typed)** runs them over the
pattern functor `BinF` through a `Basis[BinF, Bin]` (`Schemes`);
[droste](https://github.com/higherkindness/droste) is the `Fix[BinF]` encoding
(`scheme.cata` / `ana` / `hylo`); **hand** is plain recursion on `Bin`, the baseline
you'd write without either library.

| Scheme | | eo (untyped) | eo (typed) | droste | hand |
|---|---|--:|--:|--:|--:|
| `cata` | ns/op | 62 293 | 58 073 | 40 866 | 12 967 |
| | B/op | 99 288 | 164 848 | 164 824 | 0 |
| `hylo` | ns/op | 91 822 | 77 381 | 52 517 | 10 269 |
| | B/op | 295 849 | 328 665 | 328 640 | 0 |
| `ana` | ns/op | 95 896 | 60 625 | 45 148 | 20 782 |
| | B/op | 589 713 | 327 656 | 327 632 | 163 816 |

The rest of the typed schemes, pure and through `SchemesM` in `Id`, `Option` and
`Eval` (forced) — ns/op, B/op in parentheses; `para` / `zygo` / `mutu` / `histo`
fold the `cata` tree, `elgot` runs from the `hylo` seed, `apo` / `futu` build the
`ana` tree:

| Scheme | pure | `Id` | `Option` | `Eval` |
|---|--:|--:|--:|--:|
| `cata`  |  58 073 (164 848) | 251 989 (165 978) | 256 639 (165 994) | 358 230 (625 011) |
| `para`  |  77 257 (361 433) | 294 787 (428 082) | 296 002 (428 098) | 500 583 (2 001 100) |
| `histo` |  78 149 (361 433) | 284 368 (460 842) | 283 999 (460 858) | 494 132 (2 099 380) |
| `zygo`  | 107 449 (526 257) | — | — | — |
| `mutu`  |  89 739 (362 441) | — | — | — |
| `hylo`  |  77 381 (328 665) | 292 306 (165 978) | 298 718 (165 994) | 465 945 (1 083 579) |
| `elgot` |  58 444 (208 512) | 255 248 (231 498) | 257 169 (231 514) | 409 206 (919 723) |
| `ana`   |  60 625 (327 656) | 253 684 (328 786) | 258 487 (328 802) | 351 784 (820 450) |
| `apo`   |  97 027 (458 713) | 290 272 (590 898) | 284 524 (590 914) | 499 368 (2 131 012) |
| `futu`  |  96 940 (458 713) | 272 004 (459 842) | 268 719 (459 858) | 371 299 (951 507) |

(— = no monadic variant benched.) The honest reading: typed eo allocates exactly
what droste does on all three schemes — one layer per node, the floor for an
`F[A] => A` algebra (see [Recursion schemes](optics/schemes.md)) — but takes ~1.3–1.5×
droste's time; the untyped form allocates ~40 % less than droste on `cata` yet is
slower everywhere, and on `ana` it costs ~2.1× droste's time and ~1.8× its bytes,
so prefer the typed form for builds. Plain recursion beats typed eo by ~3–7.5× (droste
by ~2–5×) and allocates nothing on `cata` / `hylo`: what the schemes buy is
composability (each is an optic) and stack safety on deep inputs — this tree is
only 12 deep, so it measures eo's on-stack fast path, not the heap fallback. The
`…M` schemes in `Id` / `Option` cost ~3–4.5× their pure twin's time at the same to
~30 % more allocation (less, on `hylo`); `Eval` adds ~2–6× the bytes.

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
