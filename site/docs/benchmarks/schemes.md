# Recursion schemes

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

(— = no monadic variant benched.) Reading the table: typed eo allocates exactly
what droste does on all three schemes — one layer per node, the floor for an
`F[A] => A` algebra (see [Recursion schemes](../optics/schemes.md)) — but takes ~1.3–1.5×
droste's time; the untyped form allocates ~40 % less than droste on `cata` yet is
slower everywhere, and on `ana` it costs ~2.1× droste's time and ~1.8× its bytes,
so prefer the typed form for builds. Plain recursion beats typed eo by ~3–7.5× (droste
by ~2–5×) and allocates nothing on `cata` / `hylo`: what the schemes buy is
composability (each is an optic) and stack safety on deep inputs — this tree is
only 12 deep, so it measures eo's on-stack fast path, not the heap fallback. The
`…M` schemes in `Id` / `Option` cost ~3–4.5× their pure twin's time at the same to
~30 % more allocation (less, on `hylo`); `Eval` adds ~2–6× the bytes.
