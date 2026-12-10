# Recursion schemes

Two benchmark classes measure the schemes. `SchemesTiersBench` sets every path a `cata`, `ana`
or `hylo` call can take in eo side by side, on a shallow and a deep tree. `SchemesBench` sets eo
against [droste](https://github.com/higherkindness/droste) and runs the rest of the zoo.

## Which path a call takes

A typed scheme takes the fastest path its call site allows (see
[Fusion](../optics/schemes.md#fusion-cata-ana-and-hylo-at-the-call-site)):

| Path | When | What runs |
|---|---|---|
| **fused** | derived basis, algebra / coalgebra written in place | one recursive method at the call site, the algebra's cases matched at compile time: no layer built |
| **fused, `val` algebra** | derived basis, algebra / coalgebra in a `val` | the same method, each node building a layer and calling the algebra on it |
| **generic `F`** | the scheme called where `F` is a type parameter, over a derived basis | the runtime scheme: the derived basis' own fold / build loops (`hylo`, which has no basis: the generic engine) |
| **hand-written basis** | a `Basis` written by hand (fused `projectMap` / `embedMap`) | the generic engine |
| **untyped** | `Schemes.untyped` over a `Plated[S]` | the untyped engine, children in a `PSVec` |
| **hand** | — | plain recursion on the tree, no library |

The workload is the same seed for every row: `d` grows `Node(d - 1, right)`. On the **balanced**
shape `right` is `d - 1`, so depth 12 gives a perfect tree of 4 096 leaves (8 191 nodes); on the
**spine** shape it is a leaf, so depth 4 096 gives a left spine of 8 193 nodes. `cata` folds the
tree to its leaf sum, `ana` builds it, `hylo` builds and folds in one pass with no tree. Time and
bytes allocated per call (`-prof gc`), two forks:

Balanced (depth 12):

| Scheme | fused | fused, `val` algebra | generic `F` | hand-written basis | untyped | hand |
|---|--:|--:|--:|--:|--:|--:|
| `cata` | 19.1 µs, 0 B | 25.1 µs, 0 B | 43.2 µs, 165 KB | 55.9 µs, 165 KB | 58.9 µs, 99 KB | 17.8 µs, 0 B |
| `ana` | 27.5 µs, 164 KB | 40.7 µs, 262 KB | 39.0 µs, 328 KB | 56.9 µs, 328 KB | 83.2 µs, 459 KB | 25.8 µs, 164 KB |
| `hylo` | 18.2 µs, 0 B | 40.9 µs, 98 KB | 64.5 µs, 263 KB | — | 98.2 µs, 296 KB | 17.4 µs, 0 B |

Spine (depth 4 096):

| Scheme | fused | fused, `val` algebra | generic `F` | hand-written basis | untyped | hand |
|---|--:|--:|--:|--:|--:|--:|
| `cata` | 223.4 µs, 527 KB | 230.6 µs, 536 KB | 233.3 µs, 556 KB | 261.6 µs, 613 KB | 119.5 µs, 293 KB | 16.0 µs, 0 B |
| `ana` | 236.3 µs, 691 KB | 242.0 µs, 720 KB | 247.6 µs, 720 KB | 299.9 µs, 835 KB | 143.7 µs, 682 KB | 23.1 µs, 164 KB |
| `hylo` | 225.8 µs, 583 KB | 232.7 µs, 611 KB | 253.8 µs, 632 KB | — | 210.4 µs, 760 KB | 11.5 µs, 0 B |

Reading the tables:

- **Shallow inputs.** Fused with the algebra written in place, `cata` and `hylo` run within
  10% of plain recursion and allocate nothing; `ana` allocates exactly the tree hand-written code
  builds. An algebra in a `val` costs a layer per node; the generic-`F` path, the derived basis'
  own loops, still beats the generic engine over a hand-written basis. Untyped is three to five
  times slower than fused: pick it when a type has only a `Plated`, not for speed.
- **Deep inputs.** Past 512 levels every eo path hands the subtree to a heap machine, so on the
  spine almost the whole tree runs there and the paths converge: about 10–20 times plain
  recursion, which is the price of not overflowing the stack (plain recursion here is 4 096 frames
  deep; much deeper, it throws `StackOverflowError` where eo does not). The untyped heap machine
  folds in place and is nearly twice as fast as the typed one on `cata` and `ana`.

## Against droste

`SchemesBench` runs the balanced workload (4 096 leaves) on
[droste](https://github.com/higherkindness/droste)'s `Fix[BinF]` encoding beside eo's. **eo
fused** is the typed scheme over a derived basis with the algebra written in place; **eo
untyped** is `Schemes.untyped` over `Plated[Bin]`; **eo, hand-written basis** is the typed scheme
over `BinF` and its hand-written `Basis`, algebras in `val`s, so `cata` and `ana` run the generic
engine (`hylo`, which needs no basis, is fused there too, with the layer built); **hand** is plain
recursion. ns/op and B/op, two forks:

| Scheme | | eo fused | eo untyped | eo, hand-written basis | droste | hand |
|---|---|--:|--:|--:|--:|--:|
| `cata` | ns/op | 19 814 | 58 525 | 55 550 | 38 580 | 17 711 |
| | B/op | 0 | 99 288 | 164 848 | 164 824 | 0 |
| `hylo` | ns/op | 18 244 | 82 570 | 35 626 | 54 837 | 17 185 |
| | B/op | 0 | 295 849 | 98 284 | 328 640 | 0 |
| `ana` | ns/op | 26 078 | 89 425 | 55 809 | 40 230 | 31 789 |
| | B/op | 163 816 | 589 713 | 327 656 | 327 632 | 163 816 |

Fused eo takes about half droste's time on `cata`, a third on `hylo` and two thirds on `ana`, and
allocates nothing on `cata` / `hylo`, where droste allocates one layer per node. Over a hand-written basis, eo's engine allocates what
droste does and takes about 1.4 times its time on `cata` and `ana`. Untyped eo allocates 40%
less than droste on `cata` but is slower everywhere, and on `ana` costs about twice droste's
time and 1.8 times its bytes.

## The rest of the zoo

The other typed schemes over the hand-written `BinF` basis, pure and through `SchemesM` in `Id`,
`Option` and `Eval` (forced); ns/op, B/op in parentheses. `para` / `zygo` / `mutu` / `histo`
fold the `cata` tree, `elgot` runs from the `hylo` seed, `apo` / `futu` build the `ana` tree:

| Scheme | pure | `Id` | `Option` | `Eval` |
|---|--:|--:|--:|--:|
| `cata` | 55 550 (164 848) | 268 008 (165 978) | 263 254 (165 994) | 358 745 (625 011) |
| `para` | 80 000 (361 433) | 267 686 (362 562) | 270 969 (362 578) | 503 635 (2 001 100) |
| `histo` | 72 306 (361 433) | 290 035 (460 842) | 298 591 (460 858) | 518 288 (2 099 380) |
| `zygo` | 108 939 (526 257) | — | — | — |
| `mutu` | 86 152 (362 441) | — | — | — |
| `hylo` | 35 626 (98 284) | 291 202 (165 978) | 315 052 (165 994) | 461 539 (1 083 579) |
| `elgot` | 57 950 (208 512) | 263 966 (231 498) | 270 987 (231 514) | 410 714 (919 723) |
| `ana` | 55 809 (327 656) | 263 321 (328 786) | 256 721 (328 802) | 375 735 (820 451) |
| `apo` | 98 046 (458 713) | 279 060 (590 898) | 287 937 (590 914) | 522 143 (2 131 012) |
| `futu` | 92 287 (458 713) | 270 200 (459 842) | 271 316 (459 858) | 389 676 (951 507) |

(— = no monadic variant benched.) Over a derived basis these folds and builds run the basis' own
loops instead of the generic engine: `para` takes 58 633 ns/op there
(`eoDerivedPara`) against 80 000 over the hand-written basis. The `…M` schemes in
`Id` / `Option` cost three to five times their pure twin's time at the same to about 30% more
allocation (on `hylo`, whose pure form is fused, eight times the time and 70% more bytes);
`Eval` allocates two to seven times what `Id` does. Every pure scheme here
stays on its on-stack fast path: the tree is 12 deep (see the spine rows above for the heap
fallback).
