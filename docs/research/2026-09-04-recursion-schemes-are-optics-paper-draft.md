---
date: 2026-09-04
topic: recursion-schemes-are-optics-paper-draft
status: DRAFT v0.1 — full manuscript skeleton with verified claims; proofs, laws-as-discipline,
  and the combinator section (three-seams spike) still to be written before submission
origin: docs/brainstorms/2026-06-12-existential-x-is-the-decoration.md ("the paper-worthy claim")
implementation: feat/typed-recursion-schemes (cats-eo-schemes; core carriers, laws, engine)
---

# Recursion Schemes Are Optics, Indexed by Their Existential Leftover

*Authors: the cats-eo authors.* **Draft v0.1 — not for citation.**

## Abstract

A profunctor optic is commonly presented as a pair `(to, from)` over an abstract
carrier, with an existential type packing whatever `from` needs to rebuild the
output from the modified focus. We observe that for the recursion-scheme family this
existential is not an encoding artifact: **it is the recursion index** — the choice of
what the scheme retains. The catamorphism retains nothing (`X = Nothing`, the forgetful
resolution); the paramorphism retains the original subterms (one layer of the store
comonad); the histomorphism retains the course of values (the cofree comonad);
duality holds on the build side (anamorphism, apomorphism with the prism residual,
futumorphism with the free monad). Reading the index this way reorganizes the zoo:
the (co)free (co)monads are the *universal* indices, fusion is the *forgetful* resolution
of the index (a hylomorphism is `ana.cross(cata)` with the intermediate type discarded,
pinned by an instrumented deforestation witness), and metamorphisms — which cannot fuse,
honestly, because fold and unfold range over different functors — resolve their neck
either wholesale or, under Gibbons' streaming condition, fragment by fragment. The
reading is constructive: we implement twenty pure recursion schemes and a monadic family
as *one* optic family in Scala 3 — one trait, one stack-safe engine, algebras that
pattern-match named constructors — with the store-comonad rung promoting the
paramorphism to a lawful, composable lens whose put-back is supplied coherently, in the
discipline of Johnson–Rosebrugh–Wood's update algebras.

## 1. Introduction

Recursion schemes have a zoo problem. Since Meijer, Fokkinga and Paterson catalogued the
bananas [MFP91], libraries have grown the family one *unrelated function* at a time:
`cata` here, `hylo` there, each with its own driver, its own laws document, and no
algebra connecting the members. Optics have the opposite reputation: one trait
subsumes every family, and composition is the product. This paper runs the zoo
through the optic algebra and reports what comes out: **the schemes are not merely
*implementable* as optics — their differences *are* differences of the optic's
existential leftover.**

Concretely, in the existential (also called *concrete*) encoding of optics
[BoisseauGibbons18], an optic is

$$\mathsf{Optic}[S,T,A,B,F] \;=\; \exists X.\; \big(\mathsf{to}: S \to F[X,A],\;\;
\mathsf{from}: F[X,B] \to T\big)$$

over a two-parameter carrier $F$ chosen per family — pairs for lenses, `Either` for
prisms, and so on. $X$ carries the *complement*: what `to` must retain for `from` to
rebuild. Johnson, Rosebrugh and Wood showed that for lenses this complement is the
substance of the theory — a view update strategy is lawful exactly when it preserves a
constant complement [JRW10], generalizing Bancilhon–Spyratos to categories with finite
products. Our claim is the recursion-scheme instance of the same fact.

**Contributions.**

1. **The index table** (§3): each recursion scheme's existential, read as the recursion
   index it retains; the (co)free (co)monads as the *universal* indices; auxiliary rungs
   (`zygo`/`mutu`, `cozygo`/`comutu`) between trivial and universal.
2. **Fusion as forgetfulness** (§4): `hylo = ana.cross(cata)` with $X = \mathsf{Nothing}$
   — fusion is choosing the forgetful resolution; a counting-`Basis` instrument makes
   deforestation *observable* (zero peels, zero glues) rather than asserted. The
   fold→unfold direction (`meta`) cannot fuse, and we say exactly why; the Gibbons
   streaming condition is the conditional escape, transliterated and verified
   (§4.3).
3. **The writable rung** (§5): the paramorphism's index is the store-comonad
   complement; get–put holds definitionally, put–get holds under an
   algebra-coherence condition, and the coherent put is therefore a *parameter* —
   `paraLens` — in the JRW complement discipline rather than an unconditional lens.
4. **The build seam** (§6): apo's per-slot residual worn as a composable optic (a
   *scatter*) on the `Affine` carrier's graft channel, with O(1) graft-by-reference
   pinned by `eq`.
5. **One engine** (§7): twenty pure schemes and a monadic family over a single
   stack-safe machine, typed algebras (named-constructor pattern matching, no
   positional indexing), empirically stack-safe to $10^6$, allocation within ~1.1–2.2×
   of droste's *stack-unsafe* baselines (hylo at parity).

## 2. The encoding: carriers are complement resolutions

The `Optic` trait is the existential pair above; every capability is gated by a
typeclass on the carrier — `Accessor`/`ReverseAccessor` (`get`/`reverseGet`),
`ForgetfulFunctor` (`modify`), `ForgetfulFold` (`foldMap`), `ForgetfulTraverse`
(`modifyA`), `AssociativeFunctor` (same-carrier `andThen`), with `Morph`/`Composer`
bridging carriers. Read-only citizens zero out the write side with $B = \mathsf{Unit}$
(the terminal object); build-only duals do the same on the other axis. This is the
capability ladder; the recursion schemes plug into it, they do not extend it.

**The JRW connection.** A lens is an algebra of the update monad [JRW10]; equivalently,
a coalgebra of the store comonad [OConnor10, Riley18]. The complement $X$ is what the
update strategy must preserve — Bancilhon–Spyratos' constant complement [BS81] in
`Set`, Hegner's meet complement in the ordered setting, unified by JRW's monad
algebras. Our `Optic`'s $X$ is exactly this complement, made a first-class,
carrier-indexed witness. §5 exercises the discipline: a *writable* recursion scheme is
lawful only when its put preserves the complement its fold retains.

## 3. The thesis: the existential is the recursion index

Over a user-supplied pattern functor $F$ (with `Traverse[F]`) and a `Basis`
(`project : S → F[S]`, `embed : F[S] → S` — the droste-style hand-maintained
correspondence, coherence-checked by law), every scheme is an optic over the
`Direct` carrier whose $X$ is *what the scheme retains*:

| scheme | $X$ | index |
|---|---|---|
| `cata` | `Nothing` | the forgetful fold (node-blind) |
| `zygo` | `F[(B, A)]` | store comonad over an auxiliary carrier $B$ |
| `para` | `F[(S, A)]` | store comonad over subterms |
| `histo` | `Attr[F, A] = νX. A × F[X]` | the **cofree comonad** |
| `ana` | `S` | the materialising unfold |
| `apo` | `Either[S, A]` | the **prism residual** (graft) |
| `futu` | `Coattr[F, A] = μX. A + F[X]` | the **free monad** |
| `cozygo`/`comutu` | `Either[B, A]` / `Either[A, B]` | g-apo residuals |

The table is a tower, not a list: `para`/`histo` refine `cata`'s index upward;
`apo`/`futu` refine `ana`'s; `zygo`/`mutu` are the auxiliary rungs (para is zygo at
$B = S$); the build side dualizes exactly. Refining $X$ upward trades allocation for
capability — the single design axis the module's scaladoc, docs, and laws all speak.

Two consequences worth naming:

- **Deforestation is choosing the forgetful existential.** §4.
- **Composing decorated schemes is composing their $X$s.** The spike validated on this
  branch: all four comonad rungs are one driver `gcata(decoration)` (cata/zygo/para/histo
  ≡ `gcata` of their decorations, verified), and decorations compose — the composed
  index is the product of the components' indices. This is the same algebra
  `Affine.assoc` threads on the build seam (§6). *(Full treatment: the three-seams
  research note; here it becomes the "one combinator" section once promoted.)*

## 4. Fusion is the forgetful resolution

`ana` is build-only (`Review`-shaped, $X = S$); `cata` is read-only node-blind
(`Getter`-shaped, $X = \mathsf{Nothing}$). The build⇄read seam between them is
`ana.cross(cata)` — definitionally `ana.reverse.andThen(cata)`. Because *both citizens
keep their coalgebra/algebra alive*, the composite **fuses**: it equals the materialising
spelling and the fused `hylo`, and it builds no intermediate `S`.

**The witness.** With an instrumented `Basis` counting `project`/`embed` calls, the
fused refold's counters are *zero* (the composite threads `coalg`/`alg` directly),
while the materialising spelling counts one embed per node on build and one project
per node on fold. Deforestation is thereby a *behavioural* claim pinned by test, not a
benchmark.

**The matrix.** The two seams (build→read fused vs read→build not) × two indices
(trivial vs universal) give the quadrant: `hylo`/`chrono` (fused, trivial/universal)
and `meta`/`metaChrono` (metamorphisms); the diagonals are `dyna = ana.cross(histo)`
and `codyna = futu.cross(cata)`; `elgot`/`coelgot` are the short-circuit and
seed-reading refold variants; `prepro`/`postpro` are the natural-transformation axis
orthogonal to both towers (depth-$k$ η application, honestly $O(n·depth)$).

### 4.3 The honest non-fusion, and its conditional escape

`meta = cata(alg).meta(ana(coalg))` **cannot fuse**: fold and unfold range over
*different* functors, so the neck $A$ materialises — $X = A$ is the honest index, not
an implementation weakness. Gibbons' streaming theorem [Gibbons] gives the conditional
escape: with the fold recast as a state-transformer `g : C → A → C` and the unfold as
a producer `f : C → Option[(B, C)]`, if

$$f(c) = \mathsf{Some}((b, c')) \implies f(g\,c\,a) = \mathsf{Some}((b, g\,c'\,a))$$

then the interleaved process equals the metamorphism on finite inputs, and the
*flushing* process equals it always: `fstream f g h = apol f h ∘ foldl g`. We
transliterated and verified all three on this branch (the flush is an apomorphism —
`unfoldr f` is apo whose graft never fires, the same degeneration the zoo already
documents; the unflushed size-$\ge 2$ producer provably drops the tail, the flushing
stream provably recovers it; incrementality instrumented: first output after one
consumed input vs. after all). In index language: streaming replaces the wholesale
neck $X = A$ with a *dynamic* fragmentary resolution $(\text{emitted}, C)$, lawful
exactly when the condition holds — the same move as hylo's forgetfulness, but
*conditional*, so it ships as a theorem with a checked per-pair law rather than a
constructor.

## 5. The writable rung: `paraLens` under the complement discipline

`para`'s index is one layer of the store comonad: each child arrives paired with its
original subterm. Re-embedding the retained subterms rebuilds the node, so
**get–put holds definitionally**. But put–get holds only under an algebra-coherence
condition: the fold result is not in general a recoverable component of $S$. Rather
than ship a conditionally-unlawful lens, `paraLens(alg)(enplace)` takes the coherent
put *from the caller*, and the three lens laws then hold for a coherent pair —
pinned at behavioural points, with `forAll` coherence checks the follow-up the review
asks for. This is JRW's discipline enforced at the API boundary: the update strategy
must preserve the complement (everything the algebra ignores); an arbitrary `put`
does not, and the type says so. The fully-automatic decorated read (each child paired
with its result, $X = F[(S,A)]$) stays read-only because the decoration cannot be
lawfully written.

Down this rung lie the *memoized refolds* (`histo`-as-lens: hold the course-of-value
memo, modify, re-fold incrementally — the Adapton-shaped [Adapton] incremental story
falling out of optic laws) and the JRW-favoured general settings (categories with
finite products, in particular ordered states — the branch's carriers are already
abstract enough to host them).

## 6. The build seam: the scatter

`apo`'s per-slot decision — graft a finished subtree (`Left`, O(1), by reference,
pinned by `eq`) or keep unfolding (`Right`) — is the `Optional` carrier (`Affine`)
re-read at the **build seam**, named by the `Graft` capability (`done` = the finished
arm, `step` = keep going). It is exposed as a composable optic: `apoScatter` with
$X = (S, \mathsf{Unit})$, constructing through `Graft[Affine]` and composing via
`Affine.assoc` and the `either2affine` bridge (a prism focusing the residual composes
straight into it) — the same composition row `Optional` already rides.
The graft channel the pure engine (`foldLayeredOr`) consumes *is* this optic's read.
The monadic family threads the same channel through `tailRecM`, with an honestly
documented linearity contract on the monad (a branching/replaying monad shares the
engine's mutable walk state — characterized, not yet type-gated; the gate is the
review's course-correct).

## 7. Implementation and evidence

One engine (`descend`/`bubble`, on-stack under depth 512, heap-`ArrayDeque` beyond,
`@tailrec` single-loop), one `Traverse[F]` obligation per user functor, algebras
pattern-match *named constructors* (compile-time arity, no positional indexing). The
`Project`/`Embed` correspondence is hand-maintained and law-checked (coherence
equations); the scheme laws are the degenerations (`histo` heads-only ≡ `cata`,
all-`Right` apo ≡ `ana`, …) plus the fusion law of §4. Stack-safety is *tested
empirically* to $10^6$ (folds, builds, refolds; wide-and-deep fans), never asserted.
Allocation (JMH, B/op): ~1.1–2.2× droste's basic (stack-unsafe) schemes — hylo at
parity — with the `Eval`-trampoline driver measured and rejected (~8–16×) along the
way. The M-family agrees with the pure engine at $M = \mathsf{Id}$ (pinned) and
short-circuits under `Option` (pinned).

## 8. Related work

The bananas catalogue is [MFP91]; (co)monad towers as the zoo's organizing principle
are Uustalu–Vene [UV98, UV08]; apomorphisms by that name are [VU98]. Lenses as
update-strategy algebras with a complement discipline: [BS81, Hegner04, JRW10]; as
store-coalgebras [OConnor10]; categories of optics [Riley18]; the encoding taxonomy
(concrete/profunctor/existential) [BoisseauGibbons18]. Metamorphisms and streaming:
[Gibbons]. The combinator/scalability program — basic algebras vs *updates on
algebras*, strategy override, typed traversal combinators, the polymorphism "symphony":
[LKV00, LV02, L02]; the branch's three-seams spike is our answer to it (§9).
`Plated`-style self-traversal descends from Kmett's lens [lens]; droste [droste] is
the typed-schemes baseline (stack-unsafe basics, non-optic); Monocle [Monocle] the
optics baseline (no schemes). Adapton for the incremental-memoization reading of §5
[Adapton].

## 9. Future work

The three seams validated on this branch — **A** answer-seam algebra updates
(`updateOn`/`zipWith`), **B** layer-seam strategies (`cataVia`: non-natural η, once
per layer, O(n), the `prepro` generalization), **C** index-seam decoration composition
(`gcata`, the zoo subsumed, decorations' products as decorations) — complete the
[LKV00/LV02] program inside the optic algebra and become this paper's combinator
section. Beyond them: the multi-sorted `Basis` (mutually recursive systems — the
50–2000-production grammars [LKV00] targets), the type-gated linearity contract for
the monadic family, streaming as the third engine (§4.3), and memoized refolds (§5).

## 10. What this draft still needs before submission

1. **Laws as discipline**: the degenerations, fusion law, `Basis` coherence, and
   `paraLens` conditional laws written as reusable law sets (`cats-eo-laws`), cited as
   the paper's law suite — currently behavioural specs.
2. **The proofs**: index-table refinements as (co)monad coalgebra maps; the fusion law
   from `cross`-definability; `gcata` equivalence proofs (the spike is tests, not
   proofs).
3. **The combinator section**: promote the three-seams results (§9) from research note
   to §7.5 with its own laws.
4. **Allocation table**: regenerate the JMH numbers against the final engine so the
   paper's B/op claims match the artifact.
5. **Names**: author list, artifact appendix (sbt reproducibility), and the
   JRW-generality experiments (ordered-state carriers) — either done or cut from
   claims.

## Bibliography

- [MFP91] E. Meijer, M. Fokkinga, R. Paterson. *Functional Programming with Bananas,
  Lenses, Envelopes and Barbed Wire.* AFCIP, LNCS 532, 1991.
- [BS81] F. Bancilhon, N. Spyratos. *Update semantics of relational views.* ACM TODS
  6(4), 1981.
- [Hegner04] S. Hegner. *An Order-Based Theory of Updates for Closed Database Views.*
  2004 (as cited by [JRW10]).
- [JRW10] M. Johnson, R. Rosebrugh, R. J. Wood. *Algebras and Update Strategies.*
  J. UCS 16(5):729–748, 2010. doi:10.3217/jucs-016-05-0729
- [OConnor10] R. O'Connor. *Lenses are the coalgebras for the costate comonad.* 2010.
- [Riley18] M. Riley. *Categories of Optics.* arXiv:1803.05347, 2018.
- [BoisseauGibbons18] G. Boisseau, J. Gibbons. *Profunctor Optics: A Categorical
  Update.* WADT 2018.
- [Gibbons] J. Gibbons. *Metamorphisms: streaming representation-changers.* Science of
  Computer Programming. doi:10.1016/j.scico.2006.01.006
- [UV08] T. Uustalu, V. Vene. *Comonadic notions of computation.* J. Funct. Program.
  18(1–2), 2008.
- [VU98] V. Vene, T. Uustalu. *Functional programming with apomorphisms (corecursion).*
  Proc. Estonian Acad. Sci. Phys. Math. 47(3), 1998.
- [LKV00] R. Lämmel, J. Kort, J. Visser. *Dealing with Large Bananas.* WGP 2000
  (UU-CS-2000-19).
- [LV02] R. Lämmel, J. Visser. *Typed Combinators for Generic Traversal.* PADL 2002,
  LNCS 2257, pp. 137–154. doi:10.1007/3-540-45587-6_10
- [L02] R. Lämmel. *The Sketch of a Polymorphic Symphony.* ENTCS 73, 2002.
  doi:10.1016/S1571-0661(04)80604-2
- [Adapton] M. A. Hammer, Y. P. Khoo, M. Hicks, J. S. Foster. *Adapton: Composable,
  Demand-driven Incremental Computation.* PLDI 2014.
- [droste] *droste: recursion schemes for Scala.* io.higherkindness/droste.
- [Monocle] *Monocle: optics library for Scala.* optics.dev.
- [lens] E. Kmett. *lens: Lenses, Folds and Traversals* (Haskell; `Plated`).
