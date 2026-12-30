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
tree to its leaf sum, `ana` builds it, `hylo` builds and folds in one pass with no tree. Each cell
is the JMH average time per call in microseconds (µs/op), then the bytes allocated per call
(`-prof gc`) in kilobytes (1 KB = 1 000 bytes; `0 B` is exactly none); two forks:

Balanced (depth 12):

| Scheme | fused | fused, `val` algebra | generic `F` | hand-written basis | untyped | hand |
|---|--:|--:|--:|--:|--:|--:|
| `cata` | 19.3 µs, 0 B | 25.2 µs, 0 B | 49.9 µs, 165 KB | 55.9 µs, 165 KB | 57.5 µs, 99 KB | 18.1 µs, 0 B |
| `ana` | 26.5 µs, 164 KB | 40.0 µs, 262 KB | 37.0 µs, 328 KB | 55.6 µs, 328 KB | 83.3 µs, 459 KB | 26.5 µs, 164 KB |
| `hylo` | 19.0 µs, 0 B | 42.6 µs, 98 KB | 67.4 µs, 263 KB | — | 85.0 µs, 296 KB | 17.8 µs, 0 B |

Spine (depth 4 096):

| Scheme | fused | fused, `val` algebra | generic `F` | hand-written basis | untyped | hand |
|---|--:|--:|--:|--:|--:|--:|
| `cata` | 54.6 µs, 49 KB | 68.6 µs, 57 KB | 90.8 µs, 277 KB | 120.9 µs, 477 KB | 89.1 µs, 293 KB | 12.2 µs, 0 B |
| `ana` | 84.6 µs, 412 KB | 88.3 µs, 440 KB | 109.5 µs, 440 KB | 144.3 µs, 641 KB | 112.5 µs, 682 KB | 19.5 µs, 164 KB |
| `hylo` | 71.2 µs, 248 KB | 95.3 µs, 277 KB | 130.5 µs, 438 KB | — | 134.1 µs, 742 KB | 8.8 µs, 0 B |

The spine's times varied by about ±20% between runs on a loaded machine. Its bytes repeat, except
in two cells where the JIT removes more in some forks: `cata` over a hand-written basis (363 KB in
one fork of five) and untyped `hylo`.

Reading the tables:

- **Shallow inputs.** Fused with the algebra written in place, `cata` and `hylo` run within
  10% of plain recursion and allocate nothing; `ana` allocates exactly the tree hand-written code
  builds. An algebra in a `val` costs a layer per node; the generic-`F` path, the derived basis'
  own loops, still beats the generic engine over a hand-written basis. Untyped is three to five
  times slower than fused: pick it when a type has only a `Plated`, not for speed.
- **Deep inputs.** Past 512 levels every eo path hands the subtree to a heap machine, so on the
  spine almost the whole tree runs there: four to fifteen times plain recursion, which is the
  price of not overflowing the stack (plain recursion here is 4 096 frames deep; much deeper, it
  throws `StackOverflowError` where eo does not). The typed heap engine keeps no object per open
  node and writes each child's result over the child's slot. Each thread keeps the engine's
  primitive arrays from run to run; its two reference arrays are replaced after a deep run, at the
  size that run needed, because writing new objects into arrays the garbage collector has promoted
  costs more than allocating them. That is all a fused `cata` allocates: 49 KB
  here. A fused scheme gets its own copy of the engine's walk, inlined at the call site, so its calls stay monomorphic and an `Int`, `Long`
  or `Double` result is never boxed; it folds each node with the algebra matched in place again
  (`ana`: makes the node from the coalgebra's layer), building no layer of results. Fused `cata`
  is the fastest deep path, well ahead of untyped. The other paths share one walk, with the
  derived basis pushing a node's children straight from its fields.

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

| Scheme | pure, ns/op (B/op) | `Id`, ns/op (B/op) | `Option`, ns/op (B/op) | `Eval`, ns/op (B/op) |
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
