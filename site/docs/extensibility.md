# Extensibility

How you build a custom optic tuned for your domain's hot path,
keep full integration with the rest of the Optic universe, and
don't re-invent typeclass plumbing.

## The lever

eo's central trait is:

```scala
trait Optic[S, T, A, B, F[_, _]] extends Serializable:
  type X
  def to(s: S): F[X, A]
  def from(b: F[X, B]): T
```

Every built-in family — Lens, Prism, Iso, Optional, Modify,
Traversal, Fold — is a concrete subclass that differs only in
which carrier `F[_, _]` it picks. The operations (`.get`,
`.modify`, `.modifyF`, `.foldMap`, `.andThen`, …) are
extensions on `Optic` that dispatch through carrier-specific
typeclasses (`Accessor[F]`, `ForgetfulFunctor[F]`,
`ForgetfulTraverse[F, Applicative]`, `AssociativeFunctor[F, X,
Y]`, …).

That's the extension point. When you ship an optic tuned for
your domain, you don't rewrite the operations — you pick which
existing carrier to reuse and which inline methods to shadow
for the hot path. Everything else plugs in automatically.

## Four axes of extension

From cheapest to heaviest:

| Axis | What you write | What you get | Typical cost |
|------|----------------|--------------|--------------|
| 1. **New concrete subclass on an existing carrier** | `class MyOptic[...] extends Optic[S, T, A, B, F]` — your own `type X`, `to`, `from` | Every generic extension the carrier already supports (`.get` / `.modify` / `.modifyF` / `.foldMap`), plus `.andThen` with every optic family that shares `F` — and, via cross-carrier `Morph`, with every family whose carrier has a `Composer[F, G]` bridge | Minutes. Zero runtime overhead versus the built-in subclasses — same typeclass dispatch |
| 2. **Shadow generic extensions with fused class-level methods** | `inline def modify(f: A => B): S => T = …` on the concrete subclass | Callers who bind to the concrete type get the fused code; callers who bind to the generic `Optic` trait still route through the carrier. Both paths type-check — pick which one you need | Per hot-path method. Lets you skip the carrier round-trip without losing the trait contract |
| 3. **New `Composer[F, G]` bridge** | A `given Composer[F, G]` that expresses an `Optic[…, F]` as an `Optic[…, G]` | `.andThen` between any optic in `F` and any optic in `G`, in either direction, via the stock `Morph` instances | Hours. You pick the direction of expression; `Morph` picks the direction of composition |
| 4. **New carrier + full typeclass instance set** | A new `F[_, _]` plus `AssociativeFunctor[F, X, Y]` and whichever `Forgetful*` typeclasses the operations you want require | A new carrier that's a first-class citizen alongside `Tuple2` / `Either` / `Affine` / `MultiFocus[F]` | Days. Only when the existing carriers genuinely can't express your shape |

Axis 1 + 2 together is the sweet spot for most domain optics —
you use what already works, and you override only the methods
where you've measured a specific cost.

## Worked example: JsonPrism

`eo-circe` ships a `JsonPrism[A]` that edits a leaf inside
circe's `Json` without decoding the enclosing record. It's a
case study for axes 1 and 2 at their most productive.

### The problem

The classical "edit one leaf in a JSON document" pattern is:

```scala
json.as[Person]                                 // decode everything
    .map(p => p.copy(name = p.name.toUpperCase))
    .map(_.asJson)                              // re-encode everything
```

For a forty-field record where you want to upper-case one
string, thirty-nine fields get decoded and re-encoded for no
reason. A cursor-based edit could touch only the leaf — but
circe's `HCursor.set.top` forces a conversion of its internal
`LinkedHashMap`-backed `JsonObject` to a `MapAndVector`
representation per hop, which on the narrow-record benchmark
accounted for ~27% of runtime before the optimisation.

The fix is a concrete Optic subclass that walks the JSON
directly via `Json.asObject` and `JsonObject.add`, bypassing
`HCursor` entirely.

### The design

```scala
final class JsonPrism[A] private[circe] (
    private[circe] val focus: JsonFocus[A]    // Leaf (flat path) or Fields (parent path + codecs)
) extends Optic[Json, Json, A, A, Affine],    // same carrier as Optional
      JsonOpticOps[A],                        // the public modify / transform / place surface
      Dynamic:                                // `.field` selector sugar
  type X = (Json, A => Json)                  // Miss: the source; Hit: a writer captured by `to`

  def to(json: Json): Affine[X, A] =
    focus.navigateForWrite(json) match
      case Left(_)            => new Affine.Miss[X](json)
      case Right((a, writer)) => new Affine.Hit[X, A](writer, a)

  def from(aff: Affine[X, A]): Json =
    aff match
      case m: Affine.Miss[X]   => m.fst          // miss: pass the source through
      case h: Affine.Hit[X, A] => h.snd(h.b)     // hit: splice the new focus into the source
```

Look at what's picked here and what's not.

- **Carrier.** `Affine` — the same one `Optional` uses. No new
  carrier, no new typeclass instances. Every capability
  `Affine` already ships — `ForgetfulFunctor`, `ForgetfulFold`,
  `ForgetfulTraverse`, `AssociativeFunctor` — applies verbatim.
- **Why not `Either`.** A drilled focus lives *inside* a
  document, so rebuilding it needs the siblings. A Prism's
  `from` sees only the new focus, so it could encode the leaf
  standalone but never put it back in its record. Carrying the
  source on the `Affine` seam fixes that at the carrier level:
  `.modify` / `.replace` keep the siblings whether called on the
  concrete class, on the value upcast to `Optic[…, Affine]`, or
  through `.andThen`.
- **Composition.** JsonPrism composes with the other optic
  families through the existing cross-carrier `Morph`
  instances: a Lens or Prism before it lifts into `Affine`
  through the stock `Composer[Tuple2, Affine]` /
  `Composer[Either, Affine]`, and `Affine` itself lifts into
  `MultiFocus` for traversals. `eo-circe` contains no
  `Composer` code of its own.
- **Storage.** A `JsonFocus[A]` — either a `Leaf` (a flat
  `Array[PathStep]` root-to-leaf path) or a `Fields` (a parent
  path plus per-field codecs). The path is a cheap flat
  representation that copies-and-extends on each `.field(_.x)`
  step, stored once at construction; no closure allocation
  per call.
- **Existential `X`.** `(Json, A => Json)`. A miss stores the
  source `Json`, so `from` returns the input unchanged. A hit
  stores a writer built by the same walk that read the focus:
  `to` walks the path and decodes once, and the writer re-walks
  the same immutable document only if `from` is reached with a
  new focus. Nothing per hop is kept on the heap.

The full code is
[`circe/src/main/scala/dev/constructive/eo/circe/JsonPrism.scala`](https://github.com/Constructive-Programming/eo/blob/main/circe/src/main/scala/dev/constructive/eo/circe/JsonPrism.scala).

### The fused hot path

The concrete class supplies six per-`Json` hooks — three
Ior-bearing and three silent — that walk the path directly, and
`JsonOpticOps[A]` wires them into the public surface:

```scala
// Hooks the carrier supplies (JsonPrism's class body):
protected def modifyImpl(json: Json, f: A => A): Json                          // silent hot path
protected def modifyIor (json: Json, f: A => A): Ior[Chain[JsonFailure], Json] // failure-accumulating
// …transformImpl / placeImpl and their *Ior counterparts likewise.

// Public surface JsonOpticOps derives from those hooks:
def modify(f: A => A):       (Json | String) => Ior[Chain[JsonFailure], Json]  // observable default
def modifyUnsafe(f: A => A): (Json | String) => Json                           // silent escape hatch
```

`modifyImpl` is one recursive walk: each frame steps into a
`JsonObject` field or a `Vector[Json]` element, the last frame
decodes the leaf, applies `f` and re-encodes it, and each frame
splices the result back as the recursion returns, via
`JsonObject.add` / `Vector.updated` (both keep circe's internal
`LinkedHashMap` representation). The containers live on the call
stack, so nothing per hop is allocated beyond the rebuilt nodes. A
decode failure at the leaf aborts the walk and the input passes
through untouched.

Zero `HCursor` allocation. Zero carrier `Affine`
materialisation. One `JsonObject.add` per path step on the way
up.

### Two tiers, both correct

A JsonPrism caller binds in one of two ways:

**Concrete binding** — you get the fused code:

```scala
val streetP: JsonPrism[String] =
  codecPrism[Person].address.street

streetP.modifyUnsafe(_.toUpperCase)(json)
//       ^— dispatches to JsonPrism.modifyImpl: the fused walk,
//          passing the input through on any failure.
```

The default equivalent — `streetP.modify(_.toUpperCase)(json)` —
returns `Ior[Chain[JsonFailure], Json]` and reports each failed
step instead of dropping it.

**Trait binding** — you get the generic carrier path:

```scala
val streetP: Optic[Json, Json, String, String, Affine] =
  codecPrism[Person].address.street

streetP.modify(_.toUpperCase)(json)
//       ^— dispatches to the generic Optic.modify extension,
//          which runs to / ForgetfulFunctor[Affine].map / from
//          and returns Json => Json.
```

Both type-check, and both keep the address's other fields.
Concrete binding picks up the Ior-bearing default or the
`*Unsafe` escape hatch; trait binding keeps the generic
extension's `Json => Json` shape. You pick concrete binding when
you care about the hot-path cost or the diagnostic surface;
otherwise the generic extension is there unchanged.

The concrete class's methods don't *replace* the trait surface —
they sit *alongside* it. That's why JsonPrism still composes with
every non-JSON optic through the generic `.andThen`: the trait's
abstract `to` / `from` keep satisfying the `Affine`-carrier
contract that cross-carrier composition relies on.

## Worked example: JsonTraversal

Some domain optics don't need the full Optic trait integration.
`JsonTraversal` — the multi-focus edit under `.each` — is one
of them.

### Why not `MultiFocus[PSVec]`

eo's generic multi-focus carrier is `MultiFocus[PSVec]`. You
could express `codecPrism[Basket].items.each.name` as a
`MultiFocus[PSVec]`-carrier optic — but that carrier pays per-element
bookkeeping to support arbitrary downstream composition, and
for the JSON-array case you know the structure: a flat array
under a known prefix, with a fixed per-element suffix.

### The chosen shape

```scala
final class JsonTraversal[A] private[circe] (
    private[circe] val prefix: Array[PathStep],   // root → array, walked once
    private[circe] val focus:  JsonFocus[A],       // per-element (Leaf or Fields)
) extends JsonOpticOps[A],                          // same Ior + *Unsafe surface as JsonPrism
      Dynamic:                                      // NOT Optic
```

`JsonTraversal` does **not** extend `Optic`. It reuses the same
`JsonOpticOps` surface as `JsonPrism` — the Ior-bearing
`modify` / `transform` / `place` plus their `*Unsafe` escapes, and a
multi-focus `getAll` read — over its own path walker that traverses
the prefix once, maps the array, and unwinds. For a traversal whose
only integration surface is "call me from a JsonPrism via `.each`" and
whose exit point is a normal `Json`, stepping outside the Optic *trait*
is the correct call: you pay zero overhead for the trait contract you
weren't going to use, while still sharing the failure-aware call
surface.

This is axis 4 — a new domain-specific carrier — but the
"carrier" here is JSON-specific and doesn't need to integrate
with `AssociativeFunctor` or `Morph` because the use site is
closed. The handoff from JsonPrism to JsonTraversal happens at
`.each`, which is a plain method, not an `Optic.andThen`.

So the library-design principle is: **extend as little as you
need**. The JsonPrism path goes through axis 1+2 for full
Optic integration. The JsonTraversal path goes off-piste
because nothing downstream of it needs the integration.

## Measurable outcome

The win over the decode / re-encode baseline is a *scaling* one, not a fixed
factor. The
[`OrderCirceBench`](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/src/main/scala/dev/constructive/eo/bench/OrderCirceBench.scala)
suite measures a deep scalar edit as flat in document size, so the gap over the
naive baseline grows from ~3× on a small record to ~190× on a large one;
[`OrderAvroBench`](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/src/main/scala/dev/constructive/eo/bench/OrderAvroBench.scala)
pushes the same read to ~700× because a field read skips Avro's
whole-record decode. For array-wide *writes* the cursor walk has no structural edge over
naive on JSON (both are O(elements)), though on Avro skipping the per-element
decode still hands EO a ~1.3–1.5× win. See the
[Benchmarks](benchmarks.md) page for
the full tables.

## When to reach for this pattern

**Yes**, if all four of these are true:

- You have a measurable hot path where the generic carrier
  round-trip is a real cost.
- Your domain has a representation you can walk cheaper than
  the carrier does. (JSON's `JsonObject`, a binary format's
  `ByteBuffer`, a typed record walked via reflection ahead of
  time, etc.)
- You want callers to stay inside the Optic universe — be
  able to `.andThen` your optic with a Lens, a Prism, a
  traversal — without bridge code.
- The performance delta justifies the code you're about to
  write.

**No**, or **not yet**:

- It's a one-off utility. Just write a function.
- The hot path isn't measured. Profile first, or you'll
  over-specialise.
- Your optic's shape doesn't match any existing carrier. That
  points to axis 4 (new carrier), which is heavier than
  JsonPrism's story — make sure axis 1 + 2 don't cover it
  first.

## See also

- [Concepts](concepts.md) — what a carrier is and which
  typeclasses unlock which operations.
- [Circe integration](integrations/circe.md) — how to *use* the
  JsonPrism / JsonTraversal optics described here as a design
  case study.
- [Benchmarks](benchmarks.md) — measured numbers for both
  JsonPrism and JsonTraversal against the naive decode /
  re-encode baseline.
