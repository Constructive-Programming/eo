---
date: 2026-09-04
topic: streaming-metamorphisms-in-eo
status: complete — spike code removed (validated, not kept); conclusions retained
verdict: BUILD (as the third engine) — `stream`/`fstream` are Or-shaped like `foldLayeredOr`;
  the flush is an apomorphism (graft the remainder); the streaming condition is a per-pair law
paper: Gibbons, "Metamorphisms: streaming representation-changers", SCP 72(1), 2006
  (https://doi.org/10.1016/j.scico.2006.01.006)
---

# Streaming metamorphisms, in eo terms — shown in code

The review of `feat/typed-recursion-schemes` claimed `Meta`'s "cannot fuse, neck materialised"
honesty has a known escape hatch — the Gibbons streaming condition — and that "the `Elgot`
shape already half-supports it". This spike makes that concrete: the theorems transliterated
into eo vocabulary, all of it **verified green** on this branch (schemes test scope, then
removed per the spike convention; every code block below is the code that passed).

## What the paper says

A metamorphism is an unfold after a fold (`meta`: `cata(alg).meta(ana(coalg))` — fold the
`F`-recursive `S` to a neck `A`, then unfold a `G`-recursive `T`). Unlike a hylomorphism
(fold after unfold) it gets **no automatic fusion**: the two halves range over different
functors, so the neck is materialised. But *part* of the unfold can run *before* the whole
fold is done, under a condition on the (producer, consumer) pair.

State-transformer presentation — a state `C`, a **consumer** `g : C => A => C` (one step of
input, one step of state) and a **producer** `f : C => Option[(B, C)]` (emit one output
element and a residual state):

> **Definition 1 (streaming condition).** For all states `c`, inputs `a`:
> `f c = Some((b, c'))  =>  f (g c a) = Some((b, g c' a))`
>
> "If the producer fires from `c` at all, it fires with the *same* first output from the
> one-more-input state `g c a`, and the residual states correspond."

> **Theorem 2 (streaming).** If the condition holds, then on finite inputs
> `stream f g c x = unfoldr f (foldl g c x)` — the interleaved process and the fold-then-unfold
> metamorphism agree.

> **Theorem 6 (flushing).** `fstream f g h c x = apol f h (foldl g c x)` — after streaming,
> flushing the residual state with `h` recovers the metamorphism even when the producer
> alone leaves the queue "unwrung".

The `apol` in Theorem 6 is the *apomorphism* — and eo already ships that vocabulary:
**`unfoldr f = apo` whose graft never fires** is exactly the shipped degeneration
(all-`Right` `apo` = `ana`). The flush of a streaming metamorphism is an apo on the
residual state; a flush that can graft a whole finished subtree is `Apo`'s O(1) `Left`.

## The eo mapping

| paper | eo |
|---|---|
| `unfoldr f` | `Schemes.ana` — the emitter coalgebra `C => LstF[C]` |
| `apol f h` | `Schemes.apo` — `h` supplies the `Left` (graft) when the producer is wrung dry |
| `foldl g c x` | the consumer loop (state-transformer fold — the same shape `foldLayeredOr`'s expand gives) |
| the neck `A` of `meta` | the state `C`, resolved **fragment-by-fragment** instead of wholesale |
| (new) `stream` driver | the third engine: an **emission** channel where `foldLayeredOr` has a **graft** channel |

That last row is the design point: `Machines.foldLayeredOr`'s `Left` arm means "stop, this
slot is finished". A streaming machine is the dual sibling — a channel meaning "emit this
fragment, *keep going* with the residual state". `Elgot`'s short-circuit is the termination
flavour; streaming is the emission flavour. Same Or-shape, opposite inertia.

## The verified code

Sample: a cons-list ADT and pattern functor (the paper's machinery).

```scala
enum Lst:
  case Nl
  case Cn(head: Int, tail: Lst)

enum LstF[+A]:
  case NilF
  case ConsF(head: Int, tail: A)

// Traverse[LstF] folds ONLY the recursive slot (the head is data), Basis[LstF, Lst] the
// obvious two equations — exactly the samples/PatternFunctors.scala shape.
```

The two halves and the drivers:

```scala
import optics.Optic.* // reverseGet

def snoc(q: Lst, a: Int): Lst = q match
  case Lst.Nl      => Lst.Cn(a, Lst.Nl)
  case Lst.Cn(h, t) => Lst.Cn(h, snoc(t, a))

def unCons(q: Lst): Option[(Int, Lst)] = q match
  case Lst.Nl      => None
  case Lst.Cn(h, t) => Some((h, t))

// The consumer: one step of input, one step of state.
final private def foldlL(g: (Lst, Int) => Lst)(c: Lst)(x: Lst): Lst = x match
  case Lst.Nl       => c
  case Lst.Cn(a, t) => foldlL(g)(g(c, a))(t)

// `unfoldr f` IS `ana` — the emitter coalgebra on the state.
def unfoldL(f: Lst => Option[(Int, Lst)])(c: Lst): Lst =
  val coalg: Lst => LstF[Lst] = f(_) match
    case Some((b, c2)) => LstF.ConsF(b, c2)
    case None          => LstF.NilF
  Schemes.ana[LstF, Lst, Lst](coalg).reverseGet(c)

// The interleaved process — returns the RESIDUAL state plus the emitted prefix
// (the residual is what the flushing process needs).
def streamSt(f: Lst => Option[(Int, Lst)])(g: (Lst, Int) => Lst)(c0: Lst)(x: Lst): (Lst, List[Int]) =
  @tailrec def loop(x: Lst, c: Lst, out: List[Int]): (Lst, List[Int]) =
    x match
      case Lst.Nl => (c, out)          // input exhausted — NO flush (Theorem 2's shape)
      case Lst.Cn(a, t) =>
        @tailrec def emit(c: Lst, out: List[Int]): (Lst, List[Int]) = f(c) match
          case Some((b, c2)) => emit(c2, b :: out)
          case None          => (c, out)
        val (c2, out2) = emit(g(c, a), out)
        loop(t, c2, out2)
  val (residual, out) = loop(x, c0, Nil)
  (residual, out.reverse)

// The flushing process: stream, then flush the RESIDUAL with `h` (Theorem 6).
def fstream(f: Lst => Option[(Int, Lst)])(g: (Lst, Int) => Lst)
           (h: Lst => Option[(Int, Lst)])(c0: Lst)(x: Lst): List[Int] =
  val (residual, streamed) = streamSt(f)(g)(c0)(x)
  streamed ++ fromLst(unfoldL(h)(residual))  // the flush — an ana/apo on the residual
```

Two pairs were checked — the paper's minimal copy pair (`f = unCons`), and a pair that
forces a flush (`f2` fires only on queues of size >= 2, so streaming leaves one element
wrung in the queue):

```scala
val g: (Lst, Int) => Lst = snoc
val f2: Lst => Option[(Int, Lst)] = q => if sizeL(q) >= 2 then unCons(q) else None
```

**Definition 1** checked exhaustively over all queues up to length 4 over a two-element
alphabet: both pairs satisfy the condition.

## The results (all asserted, all green)

1. **Theorem 2** — `stream unCons snoc` == the materializing metamorphism
   `ana(unfoldL-unCons).reverseGet(foldl snoc)` == identity copy. The interleaved process
   needs *no* wholesale neck.

2. **Incrementality witness** — with counters instrumented into `g` and `f`: the streaming
   process emits its **first output after consuming exactly 1 input**; the materializing
   spelling emits its first output only after **all 8 inputs are consumed** (fold runs to
   completion before the unfold starts). Same answer, structurally different execution.

3. **Theorem 6** — with the size>=2 producer, the *unflushed* stream drops the tail
   (emits `n-1` of `n` elements — the producer cannot fire on the final one-place queue),
   and the flushing stream recovers **exactly** the metamorphism's answer. The flush is
   the `apol f h` — in eo spelling, an `ana` on the residual that a lazier variant would
   write as an `apo` grafting a whole finished remainder by reference.

## Why this matters for the branch's thesis

`meta`'s existential is `X = A` — the neck materialises, *because fold and unfold range
over different functors*. The streaming condition is precisely the law under which that
existential can be resolved **incrementally** — a fragment at a time, each fragment
determined by a partial state. In the index language of the paper draft:
streaming replaces `X = A` (the whole answer) with `X = (emitted fragments, residual C)` —
a *dynamic* resolution of the same neck, lawful exactly when Definition 1 holds. That is
the same shape of move as hylo's `X = Nothing` — choosing a cheaper existential — but
*conditional* rather than definitional, which is why it ships as a theorem + a checked
per-pair law, not a constructor.

## Next steps if built

- Add `streamMeta`/`fStreamMeta` as the third engine beside `foldLayered`/`foldLayeredOr`
  (Or-shaped: the `Left` channel is *emission*, not graft).
- The streaming condition is a per-pair law: ship a law check (the exhaustive small-state
  checker above, `forAll`-ified) so a user can verify their `(producer, consumer)` pair
  before relying on incremental behaviour.
- The `meta`/`metaChrono` citizens keep their honest "cannot fuse" docs; the streaming
  variants are additive, `cataM`-style — and the infinite-input case (which the strict
  `Lst` spike could not demo but the `LazyList` driver would) is the headline use case:
  representation conversion of *infinite* data.
