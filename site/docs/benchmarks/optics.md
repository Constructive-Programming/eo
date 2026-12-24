# Core performance

For a single operation the hand-written baseline is direct field access
(`order.id`) or a `copy` — sub-nanosecond, the floor any optic adds overhead
over. The question these tables answer is *how little* an optic costs over
that floor. `eo` is this library's method; `Monocle` is the same operation in
the other optics library, shown alongside as a reference point — the `Monocle ÷ eo` column,
where present, is the two libraries head to head. Every number in the tables is
JMH average time per operation in nanoseconds (ns/op, lower is better).

**Lens** (`Tuple2` carrier) — shallow `order.id` and a depth-3 `customer.address.street`:

| Operation | eo (ns/op) | Monocle (ns/op) | Monocle ÷ eo (×, above 1 = eo faster) |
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

| Operation | eo (ns/op) | Monocle (ns/op) |
|---|--:|--:|
| `getOption` Some | 1.01 | 1.15 |
| `getOption` None | 1.01 | 1.15 |
| `reverseGet`     | 2.77 | 2.94 |
| Right `getOption` (Right) | 2.67 | 2.82 |
| Right `getOption` (Left)  | 1.15 | 1.30 |
| Right `reverseGet`        | 2.64 | 2.93 |

**Iso** (`Direct` carrier) — `Address ↔ (String, String, String, String)`:

| Operation | eo (ns/op) | Monocle (ns/op) |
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

| Operation | eo (ns/op) | Monocle (ns/op) |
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

| Depth | Getter eo (ns/op) | Getter Monocle (ns/op) | Setter eo (ns/op) | Setter Monocle (ns/op) |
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

| Size | Fold eo (ns/op) | Fold Monocle (ns/op) | Traversal eo (ns/op) | Traversal Monocle (ns/op) | Traversal speedup (Monocle ÷ eo, ×) |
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
`MultiFocus[PSVec]`) maps the container directly (when these numbers were taken it
still collected the elements into a flat focus vector and rebuilt from it), where Monocle
wraps each element in `Applicative[Id]` — so EO tracks the hand-written `map` more closely and
Monocle trails, widening to ~4.8× by 512 line items (each element pays a `LineItem`
copy that dwarfs the carrier difference).
