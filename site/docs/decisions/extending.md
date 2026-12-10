# Extending eo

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
    private[circe] val focus: JsonFocus[A],   // Leaf (flat path) or Fields (parent path + codecs)
    final val conditionalMode: ConditionalMode,             // Strict: a miss is a Rejection; Lenient: pass-through
) extends JsonOpticOps[A, Affine]:            // the public modify / transform / place surface
  // JsonOpticOps[A, F] extends Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A], F]
  // and Dynamic (the `.field` selector sugar).
  type X = (Conditional[JsonFailure, Json], A => Json)  // miss pass-through, sibling-preserving writer
```

Look at what's picked here and what's not.

- **Carrier.** `Affine` — the same one `Optional` uses. No new
  carrier, no new typeclass instances. A drilled focus lives inside
  a document, so the hit arm keeps a writer that splices a new focus
  back among its siblings.
- **Fallible writes in `T` and `B`.** A write returns
  `Conditional[JsonFailure, Json]`: the new document, or a `Rejection`.
  A strict miss is an `Affine.Miss` whose pass-through *is* the
  rejection; a focus that is already a rejection is returned by
  `from` unwritten (`Conditional.rebuildWith`). See
  [Writes that can fail](../optics/conditional.md#fallible-optics).
- **Composition.** JsonPrism composes with every other optic
  family through the existing `Affine` composers. A Lens chain over
  native Scala values joins it with `.andThen` (which implies
  `.conditional[JsonFailure]`); the cross-carrier machinery handles the rest, without
  a single line of new `Composer` code in `eo-circe`.
- **Storage.** A `JsonFocus[A]` — either a `Leaf` (a flat
  `Array[PathStep]` root-to-leaf path) or a `Fields` (a parent
  path plus per-field codecs). The path is a cheap flat
  representation that copies-and-extends on each `.field(_.x)`
  step, stored once at construction; no closure allocation
  per call.

The full code is
[`circe/src/main/scala/dev/constructive/eo/circe/JsonPrism.scala`](https://github.com/Constructive-Programming/eo/blob/main/circe/src/main/scala/dev/constructive/eo/circe/JsonPrism.scala).

### The fused hot path

The concrete class supplies three per-`Json` hooks that walk the
path directly, and `JsonOpticOps[A]` wires them into the public
surface:

```scala
// Hooks the optic supplies (JsonPrism's class body):
protected def writeJson(json: Json, f: A => Conditional[JsonFailure, A]): Conditional[JsonFailure, Json]
// …transformJson / placeJson likewise.

// Public surface JsonOpticOps derives from those hooks:
def modify(f: A => Conditional[JsonFailure, A]): (Json | String) => Conditional[JsonFailure, Json]
```

`writeJson` is one recursive walk: descend the path, decode the
leaf, apply `f`, re-encode, and splice back up via
`JsonObject.add` / `Vector.updated` on the way out of each frame.

Zero `HCursor` allocation. Zero carrier materialisation. One
`JsonObject.add` per path step on the way up, and nothing extra on
success: the `Conditional` result is the `Json` itself.

### Two bindings, both correct

A JsonPrism caller binds in one of two ways:

**Concrete binding** — you get the fused code:

```scala
val streetP: JsonPrism[String] =
  codecPrism[Person].address.street

streetP.modify(_.toUpperCase)(json)
//       ^— dispatches to JsonPrism.writeJson: the fused path.
```

**Trait binding** — you get the generic carrier path:

```scala
val streetP: Optic[Json, Conditional[JsonFailure, Json], String, Conditional[JsonFailure, String], Affine] =
  codecPrism[Person].address.street

streetP.modify(_.toUpperCase)(json)
//       ^— dispatches to the generic Optic.modify extension,
//          which runs to / ForgetfulFunctor[Affine].map / from
//          and returns Json => Conditional[JsonFailure, Json].
```

Both type-check, and both keep the address's other fields.
Both return the same `Conditional[JsonFailure, Json]`: concrete
binding runs the fused write, trait binding the generic extension
through the carrier. You pick concrete binding when
you care about the hot-path cost or the diagnostic surface;
otherwise the generic extension is there unchanged.

The concrete class's methods don't *replace* the trait surface —
they sit *alongside* it. That's why JsonPrism still composes with
every non-JSON optic through the generic `.andThen`: the trait's
abstract `to` / `from` keep satisfying the `Affine`-carrier
contract that cross-carrier composition relies on.

## Worked example: JsonTraversal

`JsonTraversal` — the multi-focus edit under `.each` — is the same
recipe on the multi-focus carrier.

### The chosen shape

```scala
final class JsonTraversal[A] private[circe] (
    private[circe] val prefix: Array[PathStep],   // root → array, walked once
    private[circe] val focus:  JsonFocus[A],       // per-element (Leaf or Fields)
    final val conditionalMode: ConditionalMode,
) extends JsonOpticOps[A, MultiFocus[PSVec]]:      // same write surface as JsonPrism
```

Its `to` walks the prefix once and runs each element's focus seam;
its `from` is **all-or-nothing**: every element's refusal is
collected into one `Rejection`, and no partially rewritten document
is built. The `JsonOpticOps` members take a fused path that maps
the array inside a single walk instead of materialising the focus
vector — the same split as `JsonPrism`, with the generic `.all` /
`.foldMap` / `.modify` available through the `Optic` supertype.

The handoff from JsonPrism to JsonTraversal happens at `.each`,
which is a plain method, not an `Optic.andThen`: the prism's path
becomes the traversal's prefix.

So the library-design principle is: **extend as little as you
need**. Both optics go through axis 1+2 — an existing carrier, a
concrete subclass — and add only a fused member surface on top.

## Measurable outcome

The win over the decode / re-encode baseline is a *scaling* one, not a fixed
factor. The
[`OrderCirceBench`](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/src/main/scala/dev/constructive/eo/bench/OrderCirceBench.scala)
suite measures a deep scalar edit as flat in document size, so the gap over the
naive baseline grows from ~3× on a small record to ~190× on a large one;
[`OrderAvroBench`](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/src/main/scala/dev/constructive/eo/bench/OrderAvroBench.scala)
pushes the same read to ~6 800× because Avro's per-field decode is so much
costlier. For array-wide *writes* the cursor walk has no structural edge over
naive on JSON (both are O(elements)), though on Avro the costly per-element
decode still hands EO a ~9× win. See the
[Benchmarks](../benchmarks/README.md) page for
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

- It's a one-off utility; write a function instead.
- The hot path isn't measured. Profile first, or you'll
  over-specialise.
- Your optic's shape doesn't match any existing carrier. That
  points to axis 4 (new carrier), which is heavier than
  JsonPrism's story — make sure axis 1 + 2 don't cover it
  first.

## See also

- [Carriers](carriers.md) — what a carrier is and which
  typeclasses unlock which operations.
- [Circe integration](../integrations/circe.md) — how to *use* the
  JsonPrism / JsonTraversal optics described here as a design
  case study.
- [Benchmarks](../benchmarks/README.md) — measured numbers for both
  JsonPrism and JsonTraversal against the naive decode /
  re-encode baseline.
