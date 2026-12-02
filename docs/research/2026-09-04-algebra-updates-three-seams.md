---
date: 2026-09-04
topic: algebra-updates-three-seams
status: complete — all three prototypes validated green on this branch, spike specs removed
  (validated, not kept); conclusions retained
verdict: BUILD all three, in order A (answer seam, zero risk, immediate LKV payoff) →
  C (index seam — the paper-grade subsumption: the zoo IS decoration composition) →
  B (layer seam — the missing control-flow axis, O(n) where prepro is O(n·depth))
papers: Lämmel–Kort–Visser, "Dealing with Large Bananas" (WGP 2000);
  Lämmel–Visser, "Typed Combinators for Generic Traversal" (PADL 2002);
  Lämmel, "The Sketch of a Polymorphic Symphony" (ENTCS 73, 2002);
  Johnson–Rosebrugh–Wood, "Algebras and Update Strategies" (JUCS 2010)
---

# Algebra updates: three ways through the strategy program

The review's finding #3: **the zoo is index-rich but combinator-poor**. The branch has 28
schemes over one engine — but every one of them takes a single *monolithic* algebra, so the
user-facing problem *Dealing with Large Bananas* was written to solve — "a generic fold,
patched per constructor, on a 2000-production grammar" — recurs. Three tracks were
prototyped and validated on this branch (all code below is the code that passed; spike
specs then removed per convention).

## The problem, concretely (because "I don't quite yet grok" deserves a worked example)

```scala
// A 12-constructor pattern functor — stand-in for the 50–2000-production grammars the
// strategy program targets (Java ASTs, COBOL, every real compiler IR):
enum ExprF[+R]:
  case Lit(n: Int); case Var(name: String)
  case Add(l: R, r: R); case Sub(l: R, r: R); case Mul(l: R, r: R); case Div(l: R, r: R)
  case Neg(e: R); case Let(name: String, value: R, body: R)
  case If(cond: R, thenB: R, elseB: R); case App(fn: R, arg: R)
  case Lam(name: String, body: R)

// v1 — a constant-propagation evaluator. You write all 12 cases:
val eval = Schemes.cata[ExprF, Expr, Value] { ... 12 cases ... }

// v2 — "eval, but Div short-circuits on zero-division".      → RE-EDIT all 12 cases.
// v3 — "eval, plus every Var lookup also counts a metric".  → RE-EDIT all 12 cases.
// v4 — "eval, but Let-bound variables consult a helper fold".→ RE-EDIT all 12 cases.
//
// On the 200th edit you have 200 near-copies of the same 12-case match. That wall is the
// LKV paper's entire motivation.
```

**What "we've done fairly well at composability" does and does not cover** (kryptt's
observation, confirmed): the scheme *outputs* compose magnificently — a `cata` is a
`Getter`, an `ana` a `Review`, `hylo` fuses, `paraLens` composes with core lenses on the
`Tuple2` path, and the carrier bridges (`Morph`/`Composer`/`cross`) are the best-in-class
answer to the N² composition problem. None of the strategy papers ever had that. What
does **not** compose is the scheme *input*: the algebra. `v2`/`v3`/`v4` above are updates
*on* a fold, and today the only way to express one is to re-write the whole fold. The
three tracks below are the three seams where that update can be installed — and they turn
out to be orthogonal, each with a verified prototype:

| track | seam | what the update touches | prototype verdict |
|---|---|---|---|
| **A** | the **answer seam** | which *algebra* answers a constructor | green (4/4): `updateOn` / `zipWith` |
| **B** | the **layer seam** | which *layer* the fold sees (rewrite-inside-fold) | green (5/5): `cataVia` |
| **C** | the **index seam** | *what each child's result is paired with* (the recursion index) | green (5/5): `gcata` + composition |

---

## Track A — updates at the answer seam (LV's typecase, as algebra combinators)

**Idea.** Keep the basic algebra; patch the constructors it should not handle. The seam
between "specific" and "generic" is a `PartialFunction` boundary — which is an optic
boundary in eo terms (a constructor `Prism`; `updateOn` is the answer-seam update strategy,
and the un-overridden constructors are literally the *complement* the update must preserve
— the JRW reading).

**Prototype (validated green):**

```scala
extension [F[_], A](basic: F[A] => A)
  /** Try the specific override; fall back to the basic algebra. */
  def updateOn(pf: PartialFunction[F[A], A]): F[A] => A =
    fa => pf.applyOrElse(fa, basic)

  /** Product of two INDEPENDENT algebras — the one-pass pair fold. */
  def zipWith[B](other: F[B] => B)(using F0: Functor[F]): F[(A, B)] => (A, B) =
    fab => (basic(F0.map(fab)(_._1)), other(F0.map(fab)(_._2)))
```

```scala
// v2 ("leaves weigh x100") — the update equals the monolithic rewrite:
val patched = sumLeaves.updateOn { case BinF.LeafF(n) => n * 100 }
Schemes.cata(patched).get(tree) === Schemes.cata(monolithic).get(tree)   // green

// v3 ("the metric too") — two algebras, ONE pass, no re-edit:
val onePass = Schemes.cata[BinF, Bin, (Int, Int)](sumLeaves.zipWith(leafCount)).get(tree)
onePass === (Schemes.cata(sumLeaves).get(tree), Schemes.cata(leafCount).get(tree))  // green

// Laws pinned by the spike: identity (override-with-basic = basic) and precedence —
// staged updates are LAST-WINS: (basic.p1).p2 == basic.(p2 orElse p1). (green)
```

**Evaluation.** Zero engine change, zero new carriers, works with *every* existing scheme
today (`cata(alg.updateOn(pf))`, `zygo(aux)(alg.updateOn(pf))`, …). Cost: one
`applyOrElse` dispatch per node (the `PartialFunction` tax, same order as a hand-written
match). Limits: the algebras composed by `zipWith` must be *independent* (each blind to the
other's results) — mutual visibility is Track C's business. **This is the whole LKV "update
on the basic algebra" claim, deliverable in an afternoon**, and it is the answer to the
2000-production grammar at the level most users hit first.

---

## Track B — updates at the layer seam (the strategy inside the fold)

**Idea.** The other LKV move: rewrite the *input* per constructor before the generic fold
sees it — LV's type-preserving strategy — but **fused into the one walk** instead of a
separate `transform` pass. The engine's expand step is the seam: `foldLayered` takes
`expand: N => F[N]`, and the prototype is `expand = η ∘ project` — the *peel*, pre-composed
with a layer rewrite.

This generalizes `prepro` in two directions at once, and the spike pins both:

- **Non-natural η.** `prepro` requires `η : F ~> F` — natural, hence *parametrically blind*
  to the children. `cataVia` takes any total `η : F[S] => F[S]`, so the rewrite may
  pattern-match the children: `case BinF.BranchF(Bin.Leaf(1), r) => BinF.BranchF(Bin.Leaf(2), r)`
  — the constructor-targeted override the natural-transformation axis cannot express.
- **Once per layer, O(n).** `prepro` re-applies η through subtree hoists: a node at depth
  k sees η k times, at O(n·depth) with `Embed` required for the rebuilds. `cataVia` applies
  η exactly once per node, in O(n), needing **only `Project`**.

**Prototype (validated green):**

```scala
/** Fold under a layer rewrite: peel, rewrite the layer, descend into the rewritten layer's
  * children, fold. One walk; no intermediate tree; η may inspect the children. */
def cataVia[F[_], S, A](eta: F[S] => F[S])(alg: F[A] => A)(using
    F: Traverse[F], P: Project[F, S],
): S => A =
  Machines.foldLayered[F, S, A](s => eta(P.project(s)), (_, fr) => alg(fr))
```

```scala
// Fusion law — ONE walk equals the two-walk spelling (green):
cataVia(bumpLeftLeaf1)(sumLeaves)(tree)
  === Schemes.cata(sumLeaves).get(rewriteOnce(bumpLeftLeaf1)(tree))

// The three walks are genuinely DIFFERENT schemes on one asymmetric tree (green):
//   cataVia(swap)  = 2   (every node's layer swapped once, root included)
//   prepro(swap)   = -2  (root never swapped; depth-k nodes swapped k times)
//   cata(swap-free)= -4
cataVia(swap)(subAlg)(asym) === 2
Schemes.prepro(swapNat)(subAlg).get(asym) === -2
Schemes.cata(subAlg).get(asym) === -4

// Cost witness on a 41-deep spine (green): peels counted via an instrumented Project —
//   cataVia:  81 peels   (exactly one per node; 40 branches + 41 leaves; NO Embed)
//   prepro:   1721 peels (re-peels per ancestor — O(n·depth)) + one Embed per hoist node
```

**Evaluation.** Additive and cheap: the engine already accepts `expand` — `cataVia` is a
*factory*, not an engine change (the spike is 4 lines over `foldLayered`). It fills the one
parameterization axis the Symphony portfolio has uncovered (control-flow / input rewriting)
and composes with everything: `cataVia(η)(alg.updateOn(pf))` is "rewrite the layer, then
patch the answer". The build-side dual is the same move on the unfold (`η` post-`embed`).
Risks: laws for non-natural η are per-η (parametricity no longer gives free theorems), so
the fusion law + degeneration law (`η = id` ⇒ `cata`) must be the shipped discipline tests;
and the walk's semantics ("the fold sees the rewritten tree") must be loudly documented —
it is a *different fold*, which is exactly what a user asking for "v2 with a rewrite" wants.

---

## Track C — updates at the index seam (the zoo IS decoration composition)

**Idea.** The deepest of the three, and the one that speaks the branch's own thesis. Each
comonad-tower scheme differs from `cata` only in **what each child's result is paired
with** — the recursion index, worn per node. Make that pairing a value — a `Decoration` —
and the named schemes become *shipped decoration values* over one generic driver `gcata`.
Then decorations **compose**: the product of two decorations is a decoration, and
"zygo AND para in one walk" — inexpressible today except by hand — falls out.

**Prototype (validated green):**

```scala
/** One comonad-tower rung: how a node's decorated result R is built from the children's
  * decorated results, the node, and this node's algebra answer. */
trait Decoration[F[_], R, A]:
  def decorate(node: Any, layer: F[R], ans: A): R
  def result(r: R): A

/** The generic decorated fold — the combinator the named schemes desugar to. */
def gcata[F[_], S, R, A](deco: Decoration[F, R, A])(alg: F[R] => A)(using
    F: Traverse[F], P: Project[F, S],
): S => A =
  val fold: S => R =
    Machines.foldLayered[F, S, R](P.project, (n, fr) => deco.decorate(n, fr, alg(fr)))
  s => deco.result(fold(s))

// The four shipped decorations — each EQUALS its native scheme (all four green):
def cataDeco[F[_], A]: Decoration[F, A, A]            // decorate = ignore everything
def zygoDeco[F[_]: Functor, B, A](aux: F[B] => B)      // R = (B, A): run aux over children's B-halves
  : Decoration[F, (B, A), A]
def paraDeco[F[_], S, A]: Decoration[F, (S, A), A]     // R = (S, A): pair the node (store complement)
def histoDeco[F[_], A]: Decoration[F, Attr[F, A], A]  // R = Attr: wrap the layer (cofree complement)
```

**The subsumption table (all green — each native equals `gcata` of its decoration):**

| scheme | decoration | `R` (= per-node existential `X`) |
|---|---|---|
| `cata(alg)` | `cataDeco` | `A` |
| `zygo(aux)(alg)` | `zygoDeco(aux)` | `(B, A)` |
| `para(alg)` | `paraDeco` | `(S, A)` — **and the spike's version is *simpler* than shipped `Para`**: no re-projection; the engine's node argument already carries the subterm |
| `histo(alg)` | `histoDeco` | `Attr[F, A]` — literally `Attr.decorate` + `Attr.forget` |

**The composition payoff (green):** `zygoParaDeco` — children arrive as `(auxResult, subterm,
result)` triples — and a fold that needs **both** the auxiliary counts *and* the original
subterms runs in one walk and equals a hand-written reference:

```scala
def zygoParaDeco[F[_]: Functor, S, B, A](aux: F[B] => B): Decoration[F, (B, S, A), A] =
  new Decoration[F, (B, S, A), A]:
    def decorate(node: Any, layer: F[(B, S, A)], ans: A): (B, S, A) =
      (aux(summon[Functor[F]].map(layer)(_._1)), node.asInstanceOf[S], ans)
    def result(r: (B, S, A)): A = r._3

// "count branches whose left child is a Leaf (para) + compare per-child leaf counts (zygo)"
// — one walk, one algebra, both decorations in scope. Verified against a hand reference.
```

**Evaluation.** Cost: the tuple-`R` route is **as cheap as native `zygo`** (which is itself
`R = (B, A)` on the same engine) — this is *not* the old generic-optic dispatch route whose
B/op made the team cut it; there is no per-node `Step`, just a wider result tuple. The
deeper design prize: **composing decorations is composing the recursion indices** — the
composed `X` is the product of the components' `X`s — the same algebra as
`Affine.assoc` threading composed existentials (the carrier's shipped composition row,
shared with `Optional`). The natives
should stay (they are the fast paths and the discoverable API), with `gcata(deco) ==
native` as shipped discipline laws — the spike's tests *are* those laws. Risks: it is an
API-surface redesign (a new public type + driver), `mutu`-style *mutually visible*
decoration halves need the pair-algebra shape (`F[(A, B)] => A` seeing both), and the
`node: Any` in the spike's `Decoration` is a prototype shortcut — the real signature wants
`decorate(node: S, ...)` with `S` a type parameter of the decoration.

---

## Synthesis and recommendation

The three tracks are **orthogonal seams**, they compose with each other, and together they
*are* the LKV/LV program:

- **A** (answer seam): `basic.updateOn(specific)` — the "update on the basic algebra",
  plus `zipWith` for independent reuse. LKV's core claim, zero risk, ship now.
- **B** (layer seam): `cataVia(η)` — the strategy *inside* the fold; fills the Symphony's
  uncovered control-flow axis; strictly generalizes `prepro` (non-natural η, O(n), no
  `Embed`) as a 4-line factory.
- **C** (index seam): `gcata(deco)` — the zoo subsumed under one combinator, decorations
  composable; this is the *paper-grade* move ("composing decorated schemes = composing
  their `X`s"), and the spike proves the four-natives equivalence plus the composed
  `zygo ∧ para` capability.

**Recommended order: A → C → B.** A is an afternoon and pays the LKV debt immediately. C is
the structural unification the paper draft wants as its "one combinator" section — and its
equivalence laws become the discipline tests for the natives it subsumes. B is additive and
can land whenever; its design is settled by the spike (factory over the existing engine,
two laws as the shipped discipline).

**What none of the three fixes** (so it does not get lost): mutual recursion — a 2000-
production grammar is *usually* a mutually-recursive system; the three tracks make each
single-recursive type's folds combinator-friendly, but the multi-sorted `Basis` (review
finding #4) remains the separate, research-grade follow-up.
