# Plated recursion

`PlatedBench` measures eo's `Plated` against the hand-written recursion
("visitor") you'd write without optics — the baseline that matters — with
Monocle's `monocle.function.Plated` alongside for reference, over three
subjects: a normal-depth `Expr` tree, a degenerate deep `Bin` spine, and a
normal-depth circe `Json` tree (via the universal `Plated[Json]`). The `Plated`
carrier is PSVec-native, so neither path converts to a `List` and back.
Times are JMH average time per operation in nanoseconds (ns/op, lower is
better); the last column compares bytes allocated per operation, measured with
`-prof gc` (B/op).

| Op | Subject | eo (ns/op) | monocle (ns/op) | visitor (ns/op) | eo ÷ visitor, time (×) | eo ÷ visitor, B/op (×) |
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
