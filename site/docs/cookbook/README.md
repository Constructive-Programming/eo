# Cookbook

Optics are probably the most powerful unused tool in our arsenal —
this section is the working proof. Runnable patterns for the questions
that come up most often, one page for each of the three jobs optics do
best:

1. **[Navigating structures](navigating-structures.md)** — reach one
   branch of a sum, every node of a recursive tree, several fields
   at once, or a field inside bytes you never decode. One `.andThen`
   surface for all of it.
2. **[Decoupling and modularity](decoupling.md)** —
   replace a direct dependence on a data type with an optic: depend
   on the *relationship*, ask for the *weakest capability* you need,
   and let independent modules interoperate at the call site.
3. **[Effect threading](effect-threading.md)** — turn control flow
   into type definitions: the optic pins *where*, the effect type
   decides *what happens* — abort, accumulate, audit, defer.

A fourth page puts the recursion schemes to work:
**[Recursive codecs and validation](recursive-codecs.md)** — parse and
render a small language as one prism, get constructor prisms from a
`Basis`, and validate a whole tree reporting every failure.

The next pages apply them to streams and tables:

- **[Streaming with fs2](streaming-fs2.md)** — filter, rewrite and route
  the elements of an fs2 stream with optics and fs2's own combinators,
  no extra module.
- **[Spark tables](spark-nested-rewrite.md)** — normalize a field three
  structs deep, through an optional level, with eo-spark column optics,
  leaving every other column exactly as it is.

Two demos close the section: whole programs, with their own tests and
benchmarks, that put these recipes to work.

- **[Allocation-free data processing](grpc-filter.md)** — an fs2 filter
  that classifies and filters a gRPC stream of 64-field JSON messages
  straight off a socket, reading the few values it needs with
  eo-jsoniter instead of decoding each message.
- **[Smart-contract compilation](uplc-jvm.md)** — a compiler
  from Cardano's Plutus Core to JVM class files, built as a chain of
  lawful prisms and an iso, and checked against the reference
  evaluator on every program.

Coming from Monocle? **[Migrating from Monocle](migration-from-monocle.md)**
translates the familiar optics, call by call, and shows where eo
differs.

The framing follows Hansen — *We Need More Optics*
(<https://medium.com/swlh/we-need-more-optics-8ddf1d2d9468>) and
Penner — *Optics By Example*
(<https://leanpub.com/optics-by-example/>). These are worked
examples, not a tutorial — for the optic families themselves see the
[Optics reference](../optics/README.md). Every recipe cites its source.

If you arrive with a task rather than an optic in mind, start here:

| I want to…                                                  | Recipe |
|-------------------------------------------------------------|--------|
| edit one branch of a sum type, misses passing through       | [Visit contingent fields](navigating-structures.md#visit-contingent-fields) |
| apply one edit at every node of a recursive tree            | [Visit across whole trees](navigating-structures.md#visit-across-whole-trees) |
| parse and render a recursive format as one prism            | [A codec prism](recursive-codecs.md#a-codec-prism-parse-with-hylom-render-with-cata) |
| get a prism for each constructor of a recursive type        | [Constructor prisms from the basis](recursive-codecs.md#constructor-prisms-from-the-basis) |
| validate a whole tree and report every failure              | [`transformC`](recursive-codecs.md#validate-every-node-report-every-failure-transformc) |
| update only the matching elements of a collection           | [Visit through arbitrary structure](navigating-structures.md#visit-through-arbitrary-structure) |
| fold several fields into one number                         | [Isolate what you need](navigating-structures.md#isolate-what-you-need) |
| rewrite every slot of a fixed shape, or summarise a batch   | [Compute aggregations](navigating-structures.md#compute-aggregations) |
| update a grid coordinate or preserve device labels           | [Indexed: Grates and Glasses](../optics/multifocus.md#fixed-index-spaces-indexed) |
| change a field deep in JSON without decoding the payload    | [Edit JSON without decoding](navigating-structures.md#edit-json-without-decoding) |
| depend on a relationship instead of a data type             | [Require the optic, not the type](decoupling.md#require-the-optic-not-the-type) |
| ask for the weakest capability a function needs             | [Depend only on what's needed](decoupling.md#depend-only-on-what-s-needed) |
| edit Avro bytes on a hot path, no decode                    | [Serdes free pipes](decoupling.md#serdes-free-pipes) |
| move one field between wire formats (Avro ↔ JSON)           | [Inspectable cross-format bridges](decoupling.md#inspectable-cross-format-bridges) |
| law-test the optics my module publishes                     | [Re-usable laws for testing](decoupling.md#re-usable-laws-for-testing) |
| make an in-place update fallible                            | [Validate-in-place with `modifyF`](effect-threading.md#validate-in-place-with-modifyf) |
| swap abort / accumulate / audit without touching the optic  | [Structure orthogonal to effects](effect-threading.md#structure-orthogonal-to-effects) |
| batch N+1 lookups through one traversal                     | [Batch-load nested IDs](effect-threading.md#batch-load-nested-ids) |
| stamp an effect's result back into the entity               | [Persist-and-stamp decode free](effect-threading.md#persist-and-stamp-decode-free) |
| keep only one kind of element in an fs2 stream              | [Keep matches with a prism](streaming-fs2.md#keep-matches-with-a-prism) |
| rewrite a field of every stream element with an effect      | [Effectful modify in a stream](streaming-fs2.md#effectful-modify-in-a-stream) |
| send each kind of element to its own pipe                   | [Route by prism](streaming-fs2.md#route-by-prism) |
| run an existing pipe on one field of each element           | [Run a pipe on one field](streaming-fs2.md#run-a-pipe-on-one-field) |

## Further reading

- [Library Decisions](../decisions/README.md) — the theory behind the unified Optic
  trait and carriers; the
  [composition lattice](../decisions/composition.md#composition-lattice)
  diagram maps out every `Composer[F, G]` bridge.
- [Optics reference](../optics/README.md) — the full per-family tour,
  introduced by the
  [family taxonomy](../optics/README.md#family-taxonomy) diagram.
- [Generics](../integrations/generics.md) — macro-derived `lens[S](...)` and
  `prism[S, A]`.
- [Circe integration](../integrations/circe.md) — cursor-backed JSON optics;
  [failure flow](../integrations/circe.md#failure-flow) for how reads (`Ior`)
  and writes (`Conditional`) report what went wrong.
- [Avro integration](../integrations/avro.md) — cursor-backed Avro optics;
  [failure flow](../integrations/avro.md#failure-flow) for how schema-driven
  reads (`Ior`) and writes (`Conditional`) report what went wrong.
- Hansen — *We Need More Optics*, The Startup,
  <https://medium.com/swlh/we-need-more-optics-8ddf1d2d9468> — the
  article this section's three pages follow.
