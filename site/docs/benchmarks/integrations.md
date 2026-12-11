# Zero-copy codecs

The three integration benches share **one realistic `Order` document** — deep
(`customer.address.street`, depth 3), wide (≥5 fields per level), and arrayed
(`lines`) — so the JSON/Avro backends are directly comparable. Baselines per
metric: `eo` (this library's optic), `naive` (`decode → copy → re-encode`), `monocle` (decode → Monocle
optic → encode), and backend-specific like-for-like comparators (circe's `hcursor` /
`direct` AST edits; jsoniter's hand-rolled partial-scan `native`).

Times in the tables are JMH average time per operation in nanoseconds (ns/op,
lower is better); allocation, quoted in the text, is bytes allocated per
operation, measured with `-prof gc` (B/op). `size` is the number of line items
in the `Order`. A `÷` column is a ratio of two times: above 1, eo is faster.

**The thesis, in one line:** a pinpoint read/edit through eo is *flat in
document size*, while decode-modify-encode is *linear* — so the advantage is
small on tiny payloads and enormous on large ones. The exception is whole-array
work, where every approach must visit every element.

## circe — `JsonPrism` / `JsonTraversal` over `Json`

Scalar deep edit, `customer.address.street`:

| size | eo (ns/op) | hcursor (ns/op) | direct (ns/op) | naive (ns/op) | monocle (ns/op) | naive ÷ eo (×) |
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

| size | eo (ns/op) | hcursor (ns/op) | direct (ns/op) | naive (ns/op) | monocle (ns/op) |
|--:|--:|--:|--:|--:|--:|
| 8   |   4 869 |   5 141 |   4 722 |   3 586 |   4 095 |
| 64  |  37 218 |  38 112 |  33 874 |  25 124 |  28 566 |
| 512 | 301 760 | 296 217 | 287 325 | 260 230 | 357 921 |

These two tables were re-measured on 2026-12-08, on a different machine from
the other benchmark tables (2 forks × 5 iterations; the error is up to ±10% on the
array rows): compare within a table, not with the Avro and jsoniter numbers
below.

Result: a whole-array rewrite is O(elements) for everyone, so the cursor
walk has no *structural* edge — but EO's `JsonTraversal` now lands right on the
hand-written cursor / AST forms (`eo` ≈ `hcursor` ≈ `direct`), after the
per-element path stopped re-allocating its walk state (`JsonWalk` uses flat
index loops, not per-element `Array→Vector`/`zip`/`foldRight`). It trails
`naive` by 1.2–1.5× — a bulk decode-map-encode is the most cache-friendly way
to rewrite *every* element — and allocates about a third less (620 KB/op
against 965 KB/op at 512) — so reach for JSON traversals for composition, diagnostics, and
pinpoint edits, not raw whole-array throughput. (Avro below is the opposite,
because its per-element decode is so costly.)

## avro — `AvroPrism` / `AvroTraversal` over `IndexedRecord`

Scalar `customer.address.street` (`loyaltyId` is omitted — kindlings encodes
`Option` as a union, navigated via `.union[Branch]`):

| size | eo read (ns/op) | naive read (ns/op) | eo modify (ns/op) | naive modify (ns/op) | read: naive ÷ eo (×) | modify: naive ÷ eo (×) |
|--:|--:|--:|--:|--:|--:|--:|
| 8   | 31.8 |    418 | 105 |    753 |  13× | 7.2× |
| 64  | 31.5 |  2 869 | 105 |  5 129 |  91× |  49× |
| 512 | 31.7 | 22 060 | 107 | 39 645 | 696× | 369× |

The flat-vs-linear story at its extreme: a field read is **~32 ns (88 B/op)
regardless of record size**, against 69 781 B/op for the decode at 512 — a ~700×
time gap by 512 line items. The modify is flat too (~105 ns, 344 B/op). Array
write `lines[*].name`:

| size | eo (ns/op) | naive (ns/op) | monocle (ns/op) | naive ÷ eo (×) |
|--:|--:|--:|--:|--:|
| 8   |    571 |    860 |  1 087 | 1.5× |
| 64  |  4 813 |  6 485 |  7 894 | 1.3× |
| 512 | 36 035 | 51 940 | 77 610 | 1.4× |

EO is ~1.3–1.5× faster than the hand-written decode-modify-encode *even on a
full-array write*, and allocates ~25 % less (169 659 vs 226 292 B/op at 512) —
walking to the array and rebuilding only the touched parents beats decoding every
line item, though by a modest margin. (`monocle` here is that same round-trip,
since Monocle has no `IndexedRecord` carrier.)

## jsoniter — `JsoniterPrism` / `JsoniterTraversal` over `Array[Byte]`

`native` is a hand-rolled `JsonReader` that walks to the focus and `skip()`s
every sibling — the optimum a jsoniter expert writes, which eo automates.

| metric | size | eo (ns/op) | native (ns/op) | naive (ns/op) | monocle (ns/op) | naive ÷ eo (×) |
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
0 B/op; there is no like-for-like circe peer, since a typed codec can't drill an absent
field.)
The
[design spike](https://github.com/Constructive-Programming/eo/blob/main/docs/research/2026-04-29-eo-jsoniter-spike.md)
covers the carrier choice and splice mechanics.
