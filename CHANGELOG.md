# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- **`Traversal.modify` / `replace` rewrite their source directly** instead of collecting the foci
  into a vector and rebuilding from it. `each` maps its container, and a composition modifies
  through its outer optic with the inner's `modify` as the function, so a chain costs about what the
  hand-written nested `map`s cost. CI benchmarks, before → after (by hand), at 64 elements:
  each ∘ lens 789 → 369 ns and 3 008 → 1 896 B/op (396 ns, 1 848 B),
  lens ∘ each ∘ lens ∘ each ∘ lens 4.6 → 1.9 µs and 14 665 → 7 608 B/op (1.3 µs, 7 512 B); at 32
  elements each ∘ prism 345 → 180 ns and 1 360 → 672 B/op (74 ns, 416 B). The two-argument
  `Traversal.modifyAt(s, f)` is new, and the `CanModify` derived from a `Traversal` calls it, so
  capability consumers get the same path. `modifyF` and composed folds still use the carrier.
- **`each` over a `LazyList` is as lazy as the list's own `map`**: the function given to `modify`
  runs when an element is forced, not during `modify`.

## [2.2.0] - 2026-12-30

**Recompile against this release.** Binary-incompatible with 2.1.1 (MiMa-checked exclusions):
every optic's `andThen` overloads became one method. Upgrade all eo-* modules together: most
2.1.1 modules call a method that is gone. Source keeps compiling, except a subclass that overrides
`andThen`.

Reads and writes through composed optics are faster and allocate less. The benchmark figures below
are from the project's CI, each change against its base on one machine.

### Added

- **`lens[Person](_.address.street)`**: the `lens` macro takes a nested path. It reads straight
  down the path and rebuilds each level once, with no intermediate optics. Every step before the
  last must be a case class; past an `Option`, a collection or an enum, compose with `.andThen` as
  before.

### Changed

- **One `andThen` for every optic family (2.2.0).** The overloads of each class and the ones for
  other carriers are gone. `Optic.andThen` takes a `Composition[O, I, R]`, a given that says what the pair
  becomes; each result class keeps its own rules in its own file, and the compiler writes a rule's
  body out at the call site. They cover lens, prism, iso and `Optional`, `Traversal`, the read-only
  optics (so `lens.andThen(cata(…))` is a `Getter` that calls the lens and the fold directly), the
  build-only ones (`ana`, algebras), `Modify`, and fallible inners. The results keep their concrete
  types. An optic of your own can add a rule in its companion. Source-compatible, except that a subclass overriding `andThen`
  no longer compiles, but **binary-incompatible**: a client compiled against 2.0.x or 2.1.x must
  recompile, or it fails with `NoSuchMethodError`; `mima.sbt` lists the deliberate exclusions.

- **Read-only compositions read through the two optics, not their carriers.**
  `lens.andThen(affineFold)` and `getter.andThen(lens)` no longer build what only a write would
  need. A traversal or fold of many foci into a read-only inner, such as `each.andThen(getter)` or
  `fold.andThen(each)`, collects its foci once; it used to append lists, quadratically.

- **`getOption` on a composed `Optional` builds nothing a write would need.** On a chain of seven
  optics (`OptionalBench.eoGetOption_chain`): 21.8 → 13.3 ns and 112 → 16 B/op on a hit,
  35.5 → 13.0 ns and 192 → 0 B/op on a miss; `modify` 55.5 → 47.1 ns and 304 → 256 B/op.

- **Fused compositions are classes of their own, not closures in a shared one.**
  `Lens ∘ Lens` (hand-written and macro-derived) and every composition that lands
  in an `Optional` now override `get` / `modifyAt` directly. Before, each level of a chain called its read through one shared,
  megamorphic call site, and the closure layers of a composed `Optional` ran past
  C2's inline depth, so temporaries reached the heap.
  Modifying through a composed lens: 9.3 → 3.4 ns at depth 1 and 67.7 → 41.9 ns at
  depth 6, same B/op; `OptionalBench.eoModify_firstQty` 17.7 → 8.5 ns and
  160 → 104 B/op, what the hand-written version allocates. Building a composed
  lens costs more, once: 72 → 80 B at depth 1, 352 → 480 B at depth 6. Each
  `andThen` call site now compiles to a class. Recompile to get it.

- **`Getter.get`, `Iso.get` / `reverseGet` and `Review.reverseGet` are `inline`**,
  so each caller has a call site of its own. At composition depth 6: `Getter.get`
  18.2 → 4.3 ns and `Review.reverseGet` 17.9 → 10.1 ns, same B/op. `Iso`, and code that uses
  several different optics in a row, gain the same way. Recompile to get it.

- **`Prism ∘ Prism` no longer reads through `Option.flatMap` or an extra
  closure**, so a chain of prisms reads and writes faster and allocates less. Recompile to get it.

- **The generic `Optic.andThen` no longer runs every composition through one
  shared body.** This is the route for optics typed as a plain `Optic[…]`, module
  prisms and compositions across carriers. The `Tuple2`, `Either`, `Affine` and `Direct` carriers now compose in
  code written at the call site, so a chain of optics typed as plain `Optic`s is faster and
  allocates less.
  An `AssociativeFunctor` instance for another carrier gets the same by making its
  `composeTo` / `composeFrom` `inline`. Recompile to get it.

- **`eo-schemes`: a fused `cata`, `ana` or `hylo` over a chain has a walk of its own** (#221). A
  pattern functor with at most one child per case, such as an event stream, no longer goes through
  the general heap engine past 512 levels: no child slots, no frames, no stack taken from the
  thread. A `hylo` written in place over 20 000 events takes 100 µs, against 153 µs for a
  hand-written loop that builds its layers (`SchemesChainBench`). Recompile to get it.

### Fixed

- **`eo-schemes`: a deep run no longer regrows the heap engine's arrays because a leaf ran after
  the one before it.** At 512 levels each child of a node goes to the heap engine as a run of its
  own. In 2.1.1 a run of a single leaf replaced the `slots` / `held` arrays, just sized for the next
  deep run, with 16-entry ones, so the next deep run grew them again by doubling. A small run now
  clears what it wrote and keeps them. Fused `cata` on a deep spine allocates a third of what it
  did. The other typed schemes save the same bytes.

- **`lens`, `plate`, `Basis.derived` and `Basis.traverse` take a case with more than one parameter
  list** (#228), such as `case Node(kids: List[T])(using val info: Info)`. Every `val` of a later
  list is carried over from the source: a `lens` keeps it in its complement (and can focus it), so
  only a selector list that names it too is a full cover. A later parameter that is not a `val`
  cannot be read back, and is a compile error that names the class and the parameter.
- **`edit` compiles on a class with a field the call site cannot access** (#227). The fields an
  edit does not change are read by the case class's own `_1`, `_2`, … instead of by name, so a
  `private` or `private[lib]` field is carried over as `copy` carries it.
  Where a class has no generated `_N` (compiled by Scala 2, or declaring its own), an
  inaccessible field is an `edit:` error naming the class and the field.

- **A composed optic no longer captures the class it is built in** when the optics
  are fields of that class. `outer.andThen(inner)` kept a reference to the whole
  host, so the composed optic failed to serialize when the host was not
  `Serializable`. This held for every `inline` `andThen`: `Lens`, `Optional`,
  `Getter`, `Prism`, `Iso`, `Review`, `AffineFold`, `Modify` and `Unfold`.

- **An optic composed through the generic `andThen` serializes.** It kept its
  `AssociativeFunctor`, which was not `Serializable`, and could capture the class
  it was built in.

## [2.1.1] - 2026-12-17

Adds the opt-in `eo-edit` module and fixes the pure heap engine's deep-run allocation/retention
behaviour. Binary compatible with 2.1.0 (MiMa-checked): the release only adds members and a new
module.

### Added

- **`eo-edit`: `edit { root => … }`, a one-pass copy builder.** A new opt-in
  module (no dependency on `eo-generics`; compile-time only): opt in through
  `import dev.constructive.eo.edit.*`, and rewrite several paths of one
  value with a single construction:

  ```scala
  alice.edit: root =>
    root.name := "Alice2"
    root.address.zip.code := "7890"
  ```

  The anchor is the source value, so each `:=` is typed against the field
  (`root.name := 42` is a compile error) and a bare `name := …` is not needed —
  it could not work anyway, because a macro argument is typechecked before the
  macro runs. Values are evaluated once each, in written order; untouched fields
  are read from the source; and the block compiles away (no closure, no
  intermediate copies — one `new` per rebuilt node). Paths go beyond product
  fields: `root.shape.pick[Circle].radius := 3.0` rewrites one case of a sum
  (every other case passes through, and picks chain through an intermediate
  sealed trait); `root.name ~> (n => n.toLowerCase)` rewrites with a function
  (`~>`, not `:`, because Scala has no definable infix `:` and an `:=` overload
  would give every right-hand side a union expected type that breaks inference);
  `root.items.each ~> (i => i + 1)` maps a container with its `cats.Functor`,
  and steps after `each` apply per element (`root.people.each.name := "Peter"`,
  `root.people.each.name ~> ("Hi " + _)`; `each` nests);
  `root.name.when(_.startsWith("A")) := "Bob"` guards the rest of a path (chained
  `when`s AND, a false predicate leaves the path untouched; two separate
  assignments may not guard the same prefix — put the `when` after the differing
  field), and `each.when(p)` is the filtering traversal — matching elements are
  rewritten, the rest pass through (there is no `filter` step: the collection's
  own `filter` drops elements and is not a path). Parameterless enum cases are
  pickable too (`pick[Color.Red.type]`). Foldable / Traverse reads are ordinary expressions on the
  right-hand side — `root.items.fold(0)(_ + _)` natively, or
  `cats.Foldable[List].foldMap(root.items)(f)` through the typeclass; there is
  no fold write. Intermediate fields must be case classes; assigning a field
  both as a whole and field by field, or the same path twice, is a compile
  error. `:=` outside an `edit` block is a compile
  error (`@compileTimeOnly`), not a silent no-op. The source's static type must
  be a concrete case class (a type parameter, even with a case-class upper
  bound, is a compile error — the macro needs the constructor); a generic class
  such as `Boxed[A]` is fine, and so is an `inline def` expanded at a concrete
  call site. `CanModify` cannot substitute for that: it is a runtime,
  single-focus capability, while `edit` needs the constructor and every field
  path at compile time. This is a copy builder, not an optic: use `lens` for a
  reusable focus. It is named `edit`, not `modify`,
  because `CanModify.modify` already exists on every source type and a lambda of
  any result type adapts to `S => Unit`, so a second `modify` would capture the
  capability form.

### Changed

- **Dependency bump: kindlings `0.4.0` → `0.4.1`, hearth `0.4.5` → `0.4.6`.**
  kindlings 0.4.1 requires hearth 0.4.6 and is binary compatible with 0.4.0
  (MiMa-checked upstream); recompile only. eo's own codecs are unaffected: the
  avro behaviour changes in 0.4.1 (`@avroProp` values as plain `String`s,
  `@avroNamespace` applying deeply, `Enumeration` symbols ordered by id, null
  `Boolean` reading as `false`, decimals over precision rejected) touch
  annotations eo does not use, and the whole eo-avro suite passes unchanged.
  Generated decoders are flatter, which removes kindlings' "Method too large"
  ceiling on wide records. The kindlings macro-expansion timeout keys and
  namespaces are unchanged (`DerivationTimeout` re-checked against the 0.4.1
  classfiles).

### Fixed

- **`eo-schemes`: the pure heap engine no longer regrows all its arrays on every
  deep run, and no longer retains reference arrays in old generation.** A run
  past 16,384 nodes used to drop its arrays back to 16
  and regrow them on every call, leaving about 32 bytes of garbage per node; it
  now keeps its primitive frame/result arrays across runs (up to 262,144
  entries, about 3 MiB per thread, dropped past that or after 8 runs using
  under a quarter), while `slots`/`held` are fresh young arrays each run; this
  removes the per-run growth garbage without paying G1's post-write barrier on
  old reference arrays. On a linear hylo at 100,000 events: 8.98 MB → 5.83 MB
  allocated and 778 µs → 685 µs, against 4.78 MB and 1,783 µs when reference
  arrays were retained.

## [2.1.0] - 2026-12-17

Adds the `Trampolined[M]` evidence and makes the `…M` schemes stack-safe under monads that defer
`flatMap` (`StateT` / `Kleisli` over a strict `F`). Binary-incompatible with 2.0.3 (MiMa-checked
exclusions): the effectful schemes' descriptors gained the evidence parameter.

### Fixed

- **eo-schemes: the `…M` schemes no longer overflow the stack under a monad that defers `flatMap`
  without trampolining it (#216).** `StateT` / `Kleisli` / `ReaderT` over a strict `F` run each
  `flatMap` continuation inside `F`'s frames, so the on-stack walk nested a block of frames per
  step; its budget counted tree depth and width, not those deferred steps. A two-level 16×16 tree
  overflowed a 1 MB thread, and a 255-deep chain failed on a cold JVM. The walk now counts deferred
  continuations and hands the rest of the walk — the open nodes included — to the `M.tailRecM` heap
  engine once it would nest them, so the `…M` schemes are stack-safe whenever `M.tailRecM` is.
  The heap engine reuses its frames per depth and enters `M.tailRecM` once per 32 effectful steps,
  so the hand-off costs about 1.1–1.2× the on-stack path's time and allocation. `SchemesStackSpec`
  runs `StateT[Either]` and `Kleisli[Either]` on a 1 MB thread over a 100×100 tree and a 255-deep
  chain; `SchemesSuite` runs every `…M` scheme at depth 10^5 under both.

### Changed

- **eo-schemes: the `…M` schemes take a `Trampolined[M]` evidence parameter (2.1.0).**
  Source-compatible — the low-priority default instance says "not known to be trampolined", so
  every existing call site compiles unchanged — but **binary-incompatible**: the old
  `(alg, Monad, Traverse, Basis)` descriptors are gone, so a client compiled against 2.0.x must
  recompile; `mima.sbt` lists the eight deliberate exclusions. `Eval`, `State`, and the cats
  transformers over a trampolined `F` (`StateT`, `Kleisli`, `EitherT`, `OptionT`, `WriterT`, `IorT`,
  `IdT`) have instances and keep the original on-stack fast path: on `SchemesBench`'s 8,191-node
  tree the `Eval` rows stay at their pre-fix 625,121 / 1,083,642 / 820,513 B/op. A custom
  trampolined monad declares its own instance; the default ("not known to be trampolined") keeps
  every existing call site compiling and hands long walks to the heap engine (still correct, and
  now cheap).

## [2.0.3] - 2026-12-15

Fixes `AvroFailureException` dropping its cause. Binary compatible with 2.0.2 (MiMa-checked): the release only adds members.

### Fixed

- **avro: `AvroFailureException` keeps the wrapped `Throwable` as its cause (#213).** It passed
  only the failure's message to `RuntimeException`, so the apache-avro / codec exception behind
  `DecodeFailed`, `ResolveFailed`, `EncodeFailed` and the other cause-carrying cases was lost to
  whoever caught it in `F`. The new `AvroFailure.throwable` gives that cause, and the exception's
  `getCause` returns it. A cause whose `getMessage` is null now shows its class name in
  `AvroFailure.message` instead of `null`.

## [2.0.2] - 2026-12-14

Adds the eo → vulcan codec direction. Binary compatible with 2.0.1 (MiMa-checked): the release only adds members.

### Added

- **avro: `AvroCodec[A].asVulcan`, the eo → vulcan direction (#211).** An extension in
  `dev.constructive.eo.avro.vulcan` that turns an `AvroCodec[A]` into a `vulcan.Codec[A]`, for
  vulcan records, fs2-kafka serdes and state stores fed by eo codecs. Avro's null leaves as
  `null` (`AvroNull.toDatum`), and a refused encode or failed decode becomes a `Left(AvroError)`
  whose message joins every failure's message (vulcan's `AvroError` takes no cause). Explicit,
  not a given: a reverse given beside `vulcanAvroCodec` would route every summon through both
  bridges. The `AvroCodec.decodeEither` SPI now states that Avro's null may arrive as `null` or
  `AvroNull`.

## [2.0.1] - 2026-12-14

Upgrade every eo-* module together: `Conditional`'s `fold`, `getOrElse`, `rebuildWith` and `map2`
are `inline`, so a jar built against 2.0.0 keeps its own copy of the old success test. Binary
compatible with 2.0.0 (MiMa-checked). One behaviour change: `AvroCodec.encode` of an Avro null
(`None`) now returns `AvroCodec.AvroNull` instead of `null` (see Fixed).

### Added

- **avro: `AvroCodec.AvroNull`.** Avro's null as an encoded value (see Fixed), and
  `AvroNull.toDatum(v)`, which turns it back into apache-avro's `null` for code that hands an
  encode's value to apache-avro directly.
- **core: the fallible read.** `optic.read(s): Conditional[E, Option[A]]` on every fallible optic
  (miss type `Conditional[E, T]`) whose carrier can miss: `ConditionalOptional`,
  `ConditionalPrism`, their chains, and the single-focus eo-circe / eo-jsoniter / eo-avro optics.
  One flat result for the three outcomes: `Some(a)` on a hit, the `Rejection` a write would return
  when the read is refused (a strict miss, or a focus that does not decode), `None` for a lenient
  miss. It replaces nested-`Either` extraction from `getOrModify` and writes run only to learn why
  a focus is missing. The `CanRead[S, E, A]` capability, with `s.read[E, A]`, is its consuming
  surface, the read twin of `CanWrite`. eo-laws adds `ConditionalWriteLaws.readMatchesWrite`
  (rule "read matches write" in `ConditionalWriteTests`).
- **Clearer compile errors for reads that cannot apply.** `CanRead` and `PartialAccessor` carry an
  `@implicitNotFound` message: a missing `CanRead[S, E, A]` says which optic to put in scope, and
  `read` / `getOption` on a multi-focus optic says to fold instead. The `Dynamic` module
  traversals (eo-circe `JsonTraversal`, `JsoniterTraversal`, `JsoniterInPlaceTraversal`,
  `AvroTraversal`) reject `read` with the same advice instead of a missing `applyDynamic`.

### Fixed

- **avro: a failed binary write no longer corrupts the next one on the same thread.** The
  per-thread encoder that `AvroCodec.encodeRecord` / `encodeValue` and every eo-avro byte write
  share (#119) kept the bytes of a write that threw partway (a `null` in a non-null field, a value
  of the wrong runtime type) and emitted them in front of the next write's bytes: a valid record
  came back as `<stale prefix> ++ <record>`. Each write now flushes what an aborted write left in
  the encoder before resetting its output. Same allocation per write (568 B/op in
  `AvroEncodeRouteBench.eo_encodeValue`); binary compatible with 2.0.0.
- **avro: an encode or decode nested in another on the same thread no longer corrupts the outer
  one.** The same per-thread plumbing (#119) was shared by a write or read started while another
  was in progress on the thread — an `IndexedRecord.get` that encodes through eo-avro, or a
  logical-type `Conversion` that decodes through it — so the nested call reset the encoder or
  reconfigured the decoder under the outer one. A nested call now runs on its own encoder, or its
  own decoder and reader, and with apache-avro's fast reader off
  (`GenericData.setFastReaderEnabled(false)`) its own resolver too: there every reader of one schema
  pair on a thread shares avro's cached `ResolvingDecoder`. The outermost call keeps the cached
  plumbing, so the usual call allocates no more than before.
- **core: `Conditional` refuses `null` with a clear error.** A `null` success used to throw
  `MatchError(null)` from `fold`, `toEither`, `toOption`, `getOrElse`, `map`, `rebuildWith` and
  `map2`: the success branch is a type test on the value type, which erases to
  `isInstanceOf[Object]` and is false for `null`. `null` is not a valid `T` (the type cannot tell a
  `null` success from nothing without an unchecked cast), so every success branch now throws
  `IllegalArgumentException("Conditional prohibits null as a valid T: …")` instead. A Java API whose
  values may be `null` maps them to a value of its own at the boundary, as eo-avro now does. Binary
  compatible with 2.0.0.
- **avro: writing `None` works.** apache-avro's runtime value for Avro's null (an encoded `None`,
  a `null`-typed field) is JVM `null`, so a vulcan or kindlings codec for an `Option` returned a
  `null` success and every write of `None` threw: the byte face, the `.record` and `.json` faces,
  `AvroCodec.encodeValue`, `render`, and the circe and jsoniter `.avro` faces on a nullable focus
  (read and write). Avro's null is now the value `AvroCodec.AvroNull`: eo-avro's codecs return it,
  eo-avro reads a `null` from any other codec or from apache-avro's reader as `AvroNull`, and turns
  it back into `null` wherever the value leaves eo (the binary writer, the record it is spliced
  into, the JSON renderers, `decodeEither`). '''Behaviour change:''' code that hands
  `codec.encode(v)`'s value to apache-avro itself (`GenericRecordBuilder.set("n",
  codec.encode(None))`, `GenericDatumWriter.write`) now gets `AvroNull` there and fails with
  "Unknown datum type …AvroNull$"; convert it with `AvroCodec.AvroNull.toDatum`.
- **generics, schemes, avro, spark: macros on a type alias read the aliased case class.** The
  macros read a type's case fields from its symbol, and an alias's own symbol has none (`type Click
  = Message[Data, Meta]`). `lens[Alias](_.field)` failed to compile ("'field' is not a field of …
  Known fields: ."); `plate[Alias]` compiled but found no children, so `transform` / `universe` /
  `rewrite` never descended; `Basis.derived` on an alias failed to compile ("… has no case
  AliasF"), and `Schemes.cata` / `ana` over an alias fell back to the unfused runtime scheme;
  `SparkEncoders.derived[Alias]` built a struct with no columns; and `selectDynamic` on an alias
  parent in the format modules did not compile. `.field` / `.fields` on an alias parent compiled,
  but skipped the case-class resolution and used the literal Scala name, so a snake_case schema's
  field was not found. Every one of these now follows aliases first: an alias parent resolves its
  schema fields exactly as its case class does (probe, then all-or-nothing name match, then
  position), including that rule's limit, a partly-named schema whose case class has no probe
  falls back to position. Opaque types stay opaque. Binary compatible with 2.0.0.

## [2.0.0] - 2026-12-11

**Binary-breaking: recompile against this release.** 2.0.0 renames the artifacts (`cats-eo*` →
`eo*`; packages stay `dev.constructive.eo`), unifies the effectful modify (`modifyA` /
`CanModifyA` → `modifyF` / `CanModifyF[S, A, C]`), makes `Schemes.cata` / `ana` / `hylo` the
typed schemes over a pattern functor (the 1.x `Plated` ones are `Schemes.untyped.*`), moves
`PSVec`'s representation and `Plated`'s array entry points behind `private[eo]`, makes the
circe, jsoniter and avro writes fallible (`Conditional`, with `ConditionalMode.Strict` misses by
default), and removes the `Ior` write tier and the `*Unsafe` writes (all under Changed and
Removed, each with its migration). eo's `inline`
methods splice their bodies into YOUR bytecode, so a jar built against 1.x keeps calling the old
members and fails at runtime (`NoSuchMethodError` and friends) against 2.0.0, even where the
source still compiles unchanged. Rebuild everything that depends on eo. MiMa checks every 2.x
release against 2.0.0 on JVM, Scala.js and Scala Native.

### Added

- **core: fallible writes (#117).** `data.Conditional[E, T]` (the written `T` itself, or a
  `data.Rejection` carrying one or more failures; accumulating `Applicative`),
  `optics.ConditionalOptional[S, E, A]` (an `Optional` whose `T` / `B` are `Conditional`: still the `Affine`
  carrier, so fallible optics chain through the ordinary fused `andThen`), `Optional.conditional`,
  `.conditional[E]` on single-focus optics and `Optional` (a total optic joins a fallible chain),
  `Traversal#conditional[E]` (all-or-nothing: one rejection with every refusal, never a partial
  write), `data.ConditionalMode` (`Strict` / `Lenient`), and the `CanWrite[S, E, A]` capability with
  `s.write[E, A](f)`. eo-laws adds `ConditionalWriteLaws`, `ConditionalTraversalLaws` and
  `WriteComposeLaws` (with `discipline.ConditionalWriteTests` / `ConditionalTraversalTests` /
  `WriteComposeTests`). The laws assume no round trip — a codec need not satisfy
  `decode(encode(a)) == a` — so they compare written sources only: `modify` is read-then-`place`,
  the last `place` wins, a written source is canonical (re-writing what reads back is a no-op),
  plus refusal, miss-mode and read/write-agreement laws. A module whose fused writes differ from
  the carrier seam overrides the laws' `write` / `place`.
  `Prism.conditional` builds an `optics.ConditionalPrism[S, E, A]`: a partial read and a context-free build
  (`reverseGet`) that can refuse, the shape of a codec whose decode and encode may both fail. A
  read has three outcomes on the unchanged `Affine` / `Either` carriers: a hit, a miss that passes
  the source through, and a miss that is a rejection (a strict miss, or a focus that is there but
  does not read). `ConditionalWriteLaws.readFails` names the sources of the last kind and
  `readFailureRefuses` requires every write on them to refuse in either mode, so `replace` is a
  partial put; writing over a focus that does not read is build-then-write,
  `path.replace(codec.reverseGet(a))`. `ConditionalTraversalLaws` gains `unreadableElementsRefuse`
  and the same overridable `write` hook (default `traversal.modify`), so a module with its own
  fused traversal write checks it against the seam's reads. eo-circe's and eo-jsoniter's law
  suites supply `elementRefusals`, so `unreadableElementsRefuse` is not vacuous there.
- **core: `andThen` into a fallible optic implies `.conditional[E]` (#117).** Every single-focus
  optic (`Iso`, `Lens`, both prism classes, `Optional`) and `Traversal` gains `andThen` overloads
  whose inner writes `Conditional[E, _]` — a `ConditionalOptional`, a `ConditionalPrism`, or any
  `Affine`-carrier fallible optic such as eo-circe's `JsonPrism` — so `lens.andThen(jsonPrism)` is
  the fallible composite `lens.conditional[E].andThen(jsonPrism)` without writing the lift (it did
  not compile before). The single-focus composite is a fused `Optional`; the traversal one is the
  all-or-nothing `conditional[E].andThen(inner)`. On `CompositionBench` the implied and the explicit
  lift allocate the same (a lens around eo-circe's `streetPrism`: 2 800 B/op each; around a core
  `ConditionalOptional`: 40 B/op each, as the hand-written rebuild). `WriteComposeLaws` gains `impliedComposeReplace`; the QA composition matrix
  gains a `fallible` column.
- **eo-jsoniter: why a write was refused (#117).** `JsoniterFailure` (`PathMissing`, `WrongShape`,
  `Malformed`, `DecodeFailed`, `EncodeRefused`; each with the path up to the step where it
  happened, `message` renders it as JSONPath). Every root constructor takes a `ConditionalMode`
  (`JsoniterPrism.path[A]("$.a", mode)`, `fromPath(raw, mode)`, `JsoniterPrism[A](mode)`,
  `JsoniterPrism.inPlace[A](mode)`, the same on `JsoniterTraversal`; `Strict` by default), every
  derived optic keeps it, and `.withConditionalMode(mode)` re-targets one. `create(a)` on prisms and
  traversals (and their in-place faces) writes at the path without decoding the old focus.
  `JsonPathScanner.find` / `findAll` take `detail`: a detailed miss is `Span(-code, step)` (`Absent`
  / `WrongShape` / `Malformed`); without it a miss is the `Miss` sentinel, as before. The 1.3.0
  calls, `find(bytes, path)` and the ranged `find(bytes, from, until, path)`, and the same for
  `findAll`, compile unchanged. A malformed array element is one `Malformed`, not two.
- **eo-jsoniter: `JsoniterFailure` has a cats `Eq`** (`Eq.fromUniversalEquals`, as `JsonFailure`
  and `AvroFailure` have), so `Eq[NonEmptyChain[JsoniterFailure]]` and `===` resolve.

- **eo-avro: why a write was refused, and the mode for misses (#117).**
  `AvroFailure.EncodeRefused(step, cause)`: the codec refused to encode the new value at the focus.
  Every root prism takes a `ConditionalMode` (`codecPrism[S](mode)`, `AvroPrism.codecPrism[S](mode)`;
  `Strict` by default), every derived optic (`.field`, `.at`, `.each`, `.fields`, `.union`,
  `.record`, the `.json` faces) keeps it, and `.withConditionalMode(mode)` re-targets one.
  `create(a)` on `AvroPrism`, `AvroTraversal` and their `.record` faces writes the encoding of `a`
  at the focus's address without decoding the old focus. `ConfluentWire.SchemaById.catching`
  adapts a throwing registry lookup to the new `SchemaById`. eo-avro's laws now run
  `ConditionalWriteTests` / `ConditionalTraversalTests` in both modes, on the record, byte and
  traversal faces. The circe and jsoniter bridges share one implementation: `AvroJson` and
  `AvroJsoniter` both extend `JsonBridge[J]` (`valuePrism`, `bytesPrism`, `bytesToJson`, `render`),
  and the faces are typed by two aliases in `dev.constructive.eo.avro`: `AvroBytesOptic[T, A, F]`
  (a `.json` face) and `AvroFace[J, E]` (an `.avro` face).
- **eo-schemes: typed recursion schemes are `Schemes.*`.** Schemes over a pattern functor `F`
  with a `Basis[F, S]`: `cata`, `para`, `zygo`, `mutu`, `histo` (`Attr`), `ana`, `hylo`, `apo`,
  `futu` (`Coattr`), `elgot`, and the effectful `cataM` / `paraM` / `histoM` / `hyloM` / `anaM` /
  `apoM` / `futuM` / `elgotM`. Algebras are `Unfold.algebra`s and coalgebras `Fold.coalgebra`s;
  folds return a `Getter`, builds a `Review`. A `Basis[F, S]` (given in `F`'s companion, or
  `Basis(project = ..., embed = ...)`) holds both directions as optics, derives a `Plated[S]`
  (`Basis.plated`), and may override the fused `projectMap` / `embedMap`. Every scheme is
  stack-safe at any depth; the `…M` ones recurse through `M.flatMap` while shallow, hand deeper or wider subtrees to a heap walk driven by `M.tailRecM`, and
  stop at the first failure of a short-circuiting `M` (`Option`, `Either`): no further node is visited.
  The `M` an `…M` scheme returns can be run more than once (an `Eval` forced twice, a `State` run
  twice, an `IO` retried or run by two fibers): each run builds the walk's state afresh, at the
  cost of one `flatMap` per call (`SchemesBench.eoTypedCataMEval`: +112 B/op on 625 KB). On
  `SchemesBench`'s 8,191-node tree a typed `cata` allocates 164,848 B/op (droste: 164,824 — one
  layer per node, the floor for an `F[A] => A` algebra), `ana` 327,656 (droste: 327,632), `hylo`
  328,665 (droste: 328,640). eo-schemes-laws adds `BasisLaws` and `SchemesLaws` (the hylo law,
  the degeneration laws, every `…M` in `Id` equal to its pure twin), with `discipline.BasisTests`
  / `SchemesTests`. `BasisTests` checks `embedMap` with a function that is not the identity, so an
  `embedMap` that skips `f` fails it. `SchemesLaws` check the unfused engines (`F` is a type
  parameter there, so `cata` / `ana` / `hylo` do not fuse); check fused call sites against a basis
  that was not derived. (#182)
- **`Fold.coalgebra`** — a recursion-scheme coalgebra `S => F[A]` as a `Fold`, the read-side dual
  of `Unfold.algebra`. (#182)
- **Subject-first capability extensions.** Every capability trait ships `inline` extensions keyed
  by the target type — `s.get[A]`, `s.getOption[A]`, `b.reverseGet[T]`, `s.modify[A](f)`,
  `s.replace[A](a)`, `s.foldMap[A](f)`, `s.modifyF[A](f)`, `t.place[B](b)`, … plus `*P`
  polymorphic variants — so a method that takes unnamed `using` evidence (`CanGet[S, A]`, …) acts
  on its subject directly. (#152)
- **`laws.TargetingLaws` / `laws.ReadTargetingLaws`** (with `discipline.TargetingTests` /
  `ReadTargetingTests`) — the first EXTRINSIC law family: the optic is checked against a reference
  accessor supplied per carrier, so a resolution mechanism that lands on the wrong slot fails.
  Every other family is intrinsic and passes a mis-targeted optic, which is lawful onto the slot it
  did hit. (#174, #99)
- **eo-jsoniter `JsoniterCodec`.** `type JsoniterCodec[A] = JsonValueCodec[A]` plus an inline
  `JsoniterCodec.derived` (jsoniter-scala's `JsonCodecMaker.make`, default configuration): declaring
  the codecs a `JsoniterPrism` reads through takes one import next to the prism's own, instead of
  one from each of jsoniter-scala's `core` and `macros` packages —
  `given JsoniterCodec[Person] = JsoniterCodec.derived`. The same type as `JsonValueCodec`, so
  existing codecs keep working. jsoniter-scala-macros is an Optional dependency: the derivation
  expands at the call site, which needs it anyway.
- **eo-jsoniter `JsoniterPrism.path` / `JsoniterTraversal.path`.** A literal path checked at compile
  time: a malformed path (or a `[*]` in a prism path) is a compile error carrying the message
  `fromPath` would return as a `Left`, and the parsed steps are emitted as a literal, so nothing is
  parsed or can fail at runtime. `fromPath` stays the constructor for paths known only at runtime;
  a non-literal argument to `path` is a compile error pointing there. Replaces the
  `fromPath(...).fold(throw ..., identity)` wrapper every literal-path caller used to write.
- **eo-generics `plate[S]` reaches nested containers and holder records.** `Option[List[S]]`,
  `List[List[S]]`, and any composition of the supported containers now yield their `S` children,
  and a product record that is not itself an `S` is looked through: its `S` positions become
  children of the enclosing case and `mapChildren` rebuilds the record. `Plated.children` shares a
  product's single `List[S]` field instead of copying it: the public read is `Plated.childrenView`,
  an opaque `Children` view (identity for `List` / `Seq` / `Array` / `PSVec` / `Option`, wrappers
  only for `Single` / `Concat` / `Flatten` / `Traverse`). The
  `Plated` API changes this brought are under Changed and Removed. (#169, #170, #172)
- **build: MiMa checks the Scala.js and Scala Native artifacts** too (first shipped in 1.3.0), so
  every platform's binary surface is gated. (#164)
- **core: `Plated.transformC`** (and `.transformAllC` on a self-traversal optic): a fallible
  bottom-up rewrite, `f: S => Conditional[E, S]`, that reports every refusal. Siblings
  accumulate; a node whose children were refused is not rebuilt and `f` is not called on it.
  With an `f` that never refuses it is `transform`. `transformM` cannot do this: `Conditional`
  has no `Monad`, and `transformM` in `Either` stops at the first failure. Stack-safe like
  `transform`. `PlatedLaws` gains `transformCTotalConsistent` and
  `transformCFirstFailureIsTransformM` (its first failure is the one `transformM` stops at).
- **schemes: `Basis#iso`**, the basis as the iso `S ≅ F[S]` (`project` and `embed`). Composed
  with a prism on one case of the pattern functor it gives a constructor prism on `S`.
- **schemes: `Basis.derived` and `Basis.traverse`**, macros that write the `Basis[F, S]` and the
  `Traverse[F]` for a pattern functor you declare (`given Traverse[TermF] = Basis.traverse`,
  `given Basis[TermF, Term] = Basis.derived`). Cases pair by name (`Add` with `AddF`, or the
  same name); a field that is `S`, `G[S]` (any `G` with a `Traverse`) or neither must be `A`,
  `G[A]` or the same type in the functor, and anything else is a compile error naming the field.
  `G` may be any chain of type constructors that each have a `Traverse`, of any arity:
  `List[Option[A]]`, `Either[String, A]`, `(Int, A)`. A functor with more type parameters is
  derived at one of them (`given [N]: Basis[[x] =>> ExprF[N, x], Expr[N]] = Basis.derived`).
  The macros (built on Hearth) generate a class like a hand-written instance, with the fused
  `projectMap` / `embedMap`: the derived `cata` and `ana` match the hand-written fused basis in
  time and allocation (new `eoDerived*` rows in `SchemesBench`). The derived `Traverse` passes cats' `TraverseTests`, including `foldRight`'s laziness law. Both work for types declared inside a class instance (a spec class, mdoc's wrapper), reaching each case through the instance.
  A missing `Basis[F, S]` is reported with how to derive one, and points a 1.x call over a
  `Plated` (`Schemes.cata(alg)` with a `PSVec` algebra) to `Schemes.untyped`. `Basis.plated`'s
  `mapChildren` (what `Plated.transform` recurses through) projects a node once:
  `embed(projectMap(s, g))`.
- **schemes: `Basis#prism[C]`**, the prism from `S` onto one case `C` of its layer:
  `TermF.basis.prism[AddF[Term]]` is `basis.iso.andThen(prism[TermF[Term], AddF[Term]])` built
  in one step.
- **schemes: fused `cata` / `ana` / `hylo`, and direct loops on a derived basis.**
  `Schemes.cata`, `ana` and `hylo` are now `inline`: a macro (`FuseMacro`) writes each call as
  one recursive method over the input, the way the scheme would be written by hand, and hands a
  subtree deeper than 512 levels to the heap engine, so it stays stack-safe. An algebra written
  in place (`Schemes.cata(Unfold.algebra { case … })`) is matched at compile time against the node
  the fold has in hand (case-of-known-constructor), so no layer is built; a coalgebra written in
  place has each layer it returns made straight into the node (`ana`) or handed to the algebra
  (`hylo`). `cata` / `ana` fuse over a derived basis only; over a hand-written basis, or with an
  abstract `F`, they run the engine as before. The derived basis also gains its own recursive
  fold and build loops, which every other fold and build over it runs (`para`, `zygo`, `mutu`,
  `histo`, `apo`, `futu`). The new `SchemesTiersBench` prices every path a call can take (fused
  with the algebra in place, fused with it in a `val`, generic `F`, hand-written basis, untyped,
  plain recursion) on a balanced tree and on a spine 4 096 levels deep. Balanced, fused against
  plain recursion: `cata` 19 µs / 0 B vs 18 µs / 0 B (hand-written basis: 56 µs / 165 KB), `hylo`
  18 µs / 0 B vs 17 µs / 0 B, `ana` 28 µs / 164 KB vs 26 µs / 164 KB. On the spine every eo path
  runs mostly on its heap machine, four to fifteen times plain recursion. The pure heap engine is
  rewritten (`HeapStack.run`): no object per open node, no phase machine, and each child's result
  written over the child's slot. It is an `inline` walk with `open` / `close` inlined, after
  FArray's playbook: a fused scheme gets its own copy at the call site, so its calls stay
  monomorphic and an `Int`, `Long` or `Double` result is kept as raw bits on a primitive stack,
  never boxed; it folds each deep node with the algebra matched in place again (`ana`: makes the
  node from the coalgebra's layer). The heap engine reads children's results back in field order,
  so every path pushes a layer's children by its case, in field order, never through `F`'s own
  `Traverse`: a lawful hand-written `Traverse` may visit the fields in any order. Each thread reuses the engine's arrays from run to run (up to
  16 384 slots; a run started inside another's algebra takes fresh ones), and where every case's
  child count is known a frame keeps one mark, not two. The other paths share one copy; a derived basis pushes a
  node's children straight from its fields and rebuilds through its `projectMap` / `embedMap`. On
  the spine, fused `cata` went from 223 µs / 527 KB to 66 µs / 0 B (untyped: 120 µs), `hylo`
  from 226 µs / 583 KB to 93 µs / 199 KB, `ana` from 236 µs / 691 KB to 123 µs / 363 KB.
  `SchemesBench` gains
  `eoFusedCata`, `eoFusedHylo`, `eoFusedAna` and `eoDerivedPara`. The fused schemes need Hearth at
  compile time, which eo-schemes already brings in. The docs now set the two layers apart by the
  types they serve: typed `Schemes` for recursive types you own, `Schemes.untyped` for types that
  only have a `Plated` (third-party trees, Multiplate families). The members of `HeapStack` that
  the inlined walk touches are `@publicInBinary`, and eo-schemes / eo-schemes-laws compile with
  `-WunstableInlineAccessors`, so no compiler-named inline accessor enters the 2.x binary API. The
  fused call site tests for a derived basis with an inline type test, not a library method.
- **docs:** cookbook page *Recursive codecs and validation*: a parse / render prism from
  `hyloM` and `cata`, constructor prisms from `basis.prism`, and `transformC`.

### Changed

- **Docs site layout.** "Concepts" is now the **Library Decisions** section (encoding, carriers,
  composition, capabilities, "Extending eo" — the former Extensibility page). The **Optics
  reference** is a section with one page per family; fallible writes and builds, MultiFocus,
  Indexed and recursion schemes sit under it. Generics is the first page under Integrations. The
  old URLs redirect. The recursion-schemes page no longer calls the module exploratory, and states
  the typed / untyped split: navigation through a pattern functor (typed) or through `PSVec`
  (untyped).
- **BREAKING — eo-circe: fallible writes (#117).** `JsonPrism[A]` is now
  `Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A], Affine]` and `JsonTraversal[A]`
  an `Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A], MultiFocus[PSVec]]` (it was
  not an `Optic` before). `modify` / `transform` / `place` / `transfer` (`Json | String` input)
  return `Conditional[JsonFailure, Json]` — the new document itself, or a `Rejection` with every
  failure — and `modify` takes `A => Conditional[JsonFailure, A]` (a plain `A => A` still fits).
  Misses follow a `ConditionalMode` fixed at construction and kept by every derived optic: `codecPrism[S]`
  / `JsonPrism[S]` are `Strict` (a missing focus refuses the write with the walk's
  `JsonFailure`), `codecPrism[S](ConditionalMode.Lenient)` / `JsonPrism[S](mode)` / `.withConditionalMode(mode)`
  pass the input through. A focus that is there but does not decode refuses `modify` / `place` /
  `replace` with `DecodeFailed` in either mode. `place(a)` is a partial put (`modify(_ => a)`: it
  decodes the old focus); the new `create(a)` writes at the path without reading, so it also
  overwrites a focus that does not decode. A `.fields` focus follows the mode for its missing
  fields on every write: `transform` and `create` refuse (`Strict`, naming every missing field) or
  leave the object, or the element, as it is (`Lenient`), as `modify` does; they never write `null`
  for a missing selected field. Traversal writes are all-or-nothing: one rejection with every element's
  failures, never a partially rewritten document. Reads (`get` / `getAll`, `Ior`) are unchanged.
  Migration: `Ior.Right(json)` → `json`; match on `.fold(failures => …, json => …)` or
  `.toEither` instead of `Ior.Both` / `Ior.Left`; compose a total optic in front with
  `lens.conditional[JsonFailure].andThen(jsonPrism)`; consume with `CanWrite[T, JsonFailure, A]`
  instead of `CanModify[T, A]`. On `OrderCirceBench.eoStreet` a hit allocates as before; a
  `JsonTraversal` read through the generic optic (`foldMap`, `CanFold`) builds no per-element
  writer and no per-miss rejection (`eoSumPrices`, `eoSumPricesMiss`).
- **BREAKING — eo-jsoniter: fallible writes (#117).** `JsoniterPrism[A]` is now
  `Optic[Array[Byte], Conditional[JsoniterFailure, Array[Byte]], A, Conditional[JsoniterFailure, A], Affine]`,
  `JsoniterTraversal[A]` the same on `MultiFocus[PSVec]`, and their in-place faces the same over
  `JsonSlice`. `modify` / `replace` return the new bytes or a `Rejection`, and `reverseGet` returns
  `Conditional` (`EncodeRefused` when the codec throws). A miss used to pass the bytes through; it
  is now refused under the default `ConditionalMode.Strict` (`PathMissing` / `WrongShape` /
  `Malformed`), and passes them through under `Lenient`. A focus that is there but does not decode
  used to be a silent miss; it now refuses the write with `DecodeFailed` in either mode (`create`
  overwrites it). Traversal writes are all-or-nothing: an element that does not decode used to
  keep its bytes, and an encode that threw kept that element's old bytes while its siblings were
  written; now any refusal makes the whole write one `Rejection` with every refusal, in document
  order. Reads are unchanged. Migration: read a write's result with
  `.fold(failures => …, bytes => …)`, `.toEither` or `.getOrElse(input)`; build the optic with
  `ConditionalMode.Lenient` to keep the old pass-through on a miss; write template placeholders
  with `create` instead of `replace`; consume with `CanWrite[T, JsoniterFailure, A]` instead of
  `CanModify[T, A]`. On `JsoniterBench` a hit allocates as before (`jReplaceId` 936 B/op,
  `jModifyId` 968 B/op), and a read pays for no write's refusal: a prism's read miss allocates
  nothing in either mode (`jMissStrict`: a strict prism builds each miss rejection once and shares
  it), and a strict traversal read keeps only a raw span per missing element
  (`jSumAbsentStrict`), building the failures only when a write needs them.
- **BREAKING — eo-avro: fallible writes (#117).** `AvroPrism[A]` is now
  `Optic[Array[Byte], Conditional[AvroFailure, Array[Byte]], A, Conditional[AvroFailure, A], Affine]`,
  `AvroRecordPrism[A]` the same over `IndexedRecord`, and `AvroTraversal[A]` the same on its
  multi-focus carrier. Every write — `modify` / `transform` / `place` / `transfer` / `replace` on
  the byte optics, on the `.record` faces (`IndexedRecord | Array[Byte] | String` input) and on
  `AvroRecordTraversal` — returns `Conditional[AvroFailure, _]`: the written value itself, or a
  `Rejection` with every failure; `modify` takes `A => Conditional[AvroFailure, A]` (a plain
  `A => A` still fits). The byte optics used to pass the input through silently on any failure,
  the record faces to return `Ior`. A miss (`PathMissing`, `NotARecord`, `NotAnArray`,
  `IndexOutOfRange`, `UnionResolutionFailed`) is refused under the default `Strict` and passes the
  input through under `Lenient`; a focus that is there but does not decode (`DecodeFailed`), a new
  value the codec refuses (`EncodeRefused`), input that does not parse (`BinaryParseFailed` /
  `JsonParseFailed`) and a byte path the splice walk cannot address (`UnsupportedSpanStep`) refuse
  in either mode. `place(a)` is a partial put (`modify(_ => a)`); `create(a)` overwrites. Traversal
  writes are all-or-nothing: one rejection with every element's failures, never a partially
  written record. Reads (`.record.get` / `getAll`, `Ior`; `getOption` / `foldMap`) are unchanged.
  Migration: `Ior.Right(record)` → `record`; read a write with `.fold(failures => …, value => …)`,
  `.toEither` or `.getOrElse(input)`; build the optic with `ConditionalMode.Lenient` to keep the old
  pass-through on a miss; write over a focus that may not decode with `create`; consume with
  `CanWrite[T, AvroFailure, A]` instead of `CanModify[T, A]`.
- **BREAKING — eo-avro: `AvroRecordPrism.reverseGet` is fallible (#117).** It returns
  `Conditional[AvroFailure, IndexedRecord]` instead of `IndexedRecord`. A codec whose encoding is
  not a record is a `NotARecord` rejection, and a refused encode an `EncodeRefused` one; 1.3.0
  returned an empty `GenericData.Record(rootSchema)` with every field null. Migration: read the
  record with `.fold` / `.toEither` / `.toOption`; code that relied on the empty-record fallback
  builds that record itself.
- **BREAKING — eo-avro: `AvroCodec.encode` returns `Conditional[Throwable, Any]` (#117).** It was a
  total `Any`, and a codec that could not encode threw. Migration: a hand-written codec returns the
  datum unchanged on success and `Conditional.reject(throwable)` where it threw; a caller that
  needs the datum reads it with `.fold` / `.toEither`. `AvroCodec.derived` catches the kindlings
  encoder's exceptions into the rejection. A codec still written against the 1.x SPI,
  `def encode(a: A): Any`, keeps compiling with no warning: `Conditional[Throwable, Any]` is
  bounded below by `Any`, so the old signature is a legal override. Such a codec refuses by
  throwing, and every optic write (record and byte faces, `.fields`, traversals, `reverseGet`)
  turns that throw into an `EncodeRefused` rejection, the same as a returned
  `Conditional.reject(t)`. The standalone `AvroCodec.encodeValue` and the bridges' `bytesPrism` /
  `render` do not catch: through them a throwing codec still throws. Migrate by returning
  `Conditional.reject(t)` instead of throwing.
- **BREAKING — eo-avro: the vulcan bridge never throws (#117).** `AvroVulcan.codec` returns the
  vulcan `AvroError` as a rejection instead of throwing it, and `WholeRecordBuilder.toRecord`
  returns `Conditional[Throwable, GenericData.Record]` (the first refusing codec-leaf arm) instead
  of `GenericData.Record`. Migration: read `toRecord(a)` with `.fold` / `.toEither`.
- **BREAKING — eo-avro: `ConfluentWire.SchemaById` is `Int => Either[Throwable, Schema]` (P6,
  #117).** It was `Int => Schema`, and a lookup that threw escaped through every entry point. A
  `Left` is now reported as `SchemaResolutionFailed(id, cause)`, and only successful lookups are
  cached. Migration: return `Left` for an unknown id, or wrap a throwing client in
  `ConfluentWire.SchemaById.catching(lookup)`.
- **BREAKING — eo-avro: the bridge prisms and faces write `Conditional` (#117).** The circe and
  jsoniter diagonal prisms (`bytesPrism` / `recordPrism` / `pRecord`) and `render` return
  `Conditional[AvroFailure, Json]` (or `…, JsoniterBytes]`), the `.json` faces
  `Conditional[AvroFailure, _]`, and the `.avro` faces `Conditional[JsonFailure | AvroFailure, Json]`
  / `Conditional[JsoniterFailure | AvroFailure, JsoniterBytes]`. The `.avro` faces used to force a
  lenient path and keep the input when the Avro bytes written back did not parse; they now follow
  the JSON prism's mode and refuse with `JsonParseFailed` (a focused subtree that is not a value of
  the focus's schema) or `BinaryParseFailed` (bytes written back that do not parse). Migration: read
  the result with `.fold` / `.toEither` / `.getOrElse(input)`.
- **BREAKING — eo-avro: `AvroFailure` equality compares causes by class and message (#117).** The
  `Throwable`-carrying cases (`DecodeFailed`, `BinaryParseFailed`, `JsonParseFailed`,
  `EncodeFailed`, `EncodeRefused`, …) compared their causes by reference, so two refusals of the
  same input were never equal; `Eq[AvroFailure]` follows. Migration: none for callers that match on
  the case; code that relied on reference inequality compares `cause eq` explicitly.
- **eo-avro: write allocation (#117).** On `OrderAvroBench` (size 64) a hit allocates less
  (`eoModifyStreet` 344 → 328 B/op; `eoModifyNames` 20 800 → 11 824 B/op, the traversal now writes
  in one pass), a lenient miss 112 → 72 B/op and a strict miss 104 B/op; `eoModifyRejected` (the
  function refuses) costs 72 B/op. `AvroEncodeRouteBench.eo_encodeToAny` / `eo_encodeValue`
  allocate as before (312 / 568 B/op).
- **eo-laws: `ConditionalWriteLaws.optic`** is any `Optic[S, Conditional[E, S], A, Conditional[E, A], Affine]`
  (was `ConditionalOptional`), so module optics such as `JsonPrism` run the laws directly.
- **BREAKING — core: `Unfold` has no read side.** `Unfold[T, B, F]` is now
  `Optic[Nothing, T, Nothing, B, Forget[F]]`: read-side operations no longer type-check instead of
  degrading to `pure(())` (`Unfold.apply`) or throwing (`Unfold.algebra`). `Unfold.apply` no longer
  needs `Applicative[F]`. eo-laws drops `UnfoldLaws.vestigialSingleton` and
  `UnfoldTests.unfoldApplicative`; migration: register `.unfold`.
- **BREAKING — Maven coordinates renamed `cats-eo*` → `eo*`.** The project is now simply
  `eo`: `dev.constructive:eo`, `:eo-laws`, `:eo-generics`, `:eo-schemes`, `:eo-schemes-laws`,
  `:eo-circe`, `:eo-avro`, `:eo-jsoniter`, `:eo-iron`, `:eo-zio`, `:eo-chimney`, `:eo-spark`
  and `:eo-kyo` (packages stay `dev.constructive.eo`). (badf34b5)
- **BREAKING — one effectful modify.** `CanModifyF[S, A, C]` (polymorphic `CanModifyFP`) replaces
  `CanModifyF` / `CanModifyA`, and raw `Optic.modifyF` replaces `Optic.modifyA`. `C` is the effect
  constraint the carrier needs (`Functor` lens, `Invariant` iso, `Applicative` prism / optional /
  traversal, `Distributive` modify); the capability is contravariant in it, so
  `CanModifyF[S, A, Applicative]` accepts all of them. Migration: `CanModifyA[S, A]` →
  `CanModifyF[S, A, Applicative]`, `CanModifyF[S, A]` → `CanModifyF[S, A, Functor]`, `modifyA` →
  `modifyF`. `ForgetfulTraverse[F, -C]` is contravariant too (its duplicate `Tuple2` instance is
  gone), so Iso / Getter now get `modifyF`. (#167)
- **BREAKING — eo-schemes: the `Plated` schemes move to `Schemes.untyped`.** `Schemes.cata` /
  `ana` / `hylo` are now the typed schemes over a pattern functor; the 1.x `Plated` / `PSVec`
  ones are `Schemes.untyped.cata` / `ana` / `hylo` / `Coalg`, with no forwarders left at the old
  names. Migration: `Schemes.cata(alg)` with a `(S, PSVec[A]) => A` or `Unfold[A, A, PSVec]`
  algebra → `Schemes.untyped.cata(alg)`, likewise `ana`, `hylo` and `Schemes.Coalg` →
  `Schemes.untyped.Coalg`. (#182)
- **BREAKING — `CanGet` and `CanGetOption` extend `CanFold`** with a default `foldMap`; an
  implementation that defines its own must mark it `override`. (#167)
- **BREAKING (types only):** eo-generics' `prism[S, A]` returns `MendTearPrism[S, S, A, A]` and
  `Plated.everywhere` / `everywhereIn` return `Modify`, so they keep their fused compositions. (#167)
- **BREAKING — `Plated.fromChildren` is internal; hand-write a `Plated` over
  `Traversal.selfChildren`.** 1.3.0's public `fromChildren(children: S => List[S],
  rebuild: (S, List[S]) => S)` is now `private[eo]`, like the constructor `generics.plate[S]`
  emits: the traversal engine hands a rebuild arrays it owns and reuses, which is no contract for
  user code. Migration: derive with `generics.plate[S]`; to write one by hand, build the
  self-traversal and wrap it,
  `Traversal.selfChildren[S](s => PSVec.from(kids(s)), (s, vec) => rebuild(s, vec.toList)).asPlated`
  (or implement `Plated#plate` with it). The public read is `Plated.childrenView`, the opaque
  non-copying `Children` view. (#169, #170, #172)
- **BREAKING — internals made private before the 2.0 freeze.** `PSVec`'s representation, and
  `Plated`'s `childrenVec` / `childrenArray` / `rebuild` / `rebuildArray` / `fromChildrenVec` /
  `fromChildrenArray`, are `private[eo]` (for `rebuild` / `rebuildArray` use `mapChildren`, the
  one-level rewrite, or `transform` for the whole tree); `ComposedTraversal` and
  `TraverseTraversal` (the classes behind `Traversal.andThen` and `Traversal.each`) are
  `private[optics]`. The macro implementations are private to their modules: eo-generics'
  `LensMacro` and `PrismMacro` (`private[generics]`), eo-circe's `JsonPrismMacro`
  (`private[circe]`), eo-jsoniter's `JsoniterPrismMacro` (behind `.field` / `.at` / `.each` and
  the compile-time `path`; `private[jsoniter]`), eo-avro's `AvroPrismMacro` and
  `vulcan.RecordBuilderMacro` (`private[avro]`), and eo-spark's `SparkEncodersMacro` (behind
  `SparkEncoders.derived`; `private[spark]`). None was reachable through a documented API; the
  optics they build keep their public types (`Traversal`, `SimpleLens`, `MendTearPrism`,
  `Plated`).
- **`PSVec`'s representation is internal.** `PSVec.Empty` / `Single` / `Slice` and
  `unsafeShareableArray` are now `private[eo]`; the stable surface is the aggregate `PSVec` type
  plus `empty` / `singleton` / `of` / `unsafeWrap` / `from` and `length` / `apply` / `head` /
  `slice` / `iterator` / `toList` / `toAnyArray`. Mirrors `Children`: shapes are internal, the
  read surface is not.
- **core: the single-method capability traits are `@FunctionalInterface`** (`CanGet`,
  `CanGetOption`, `CanModify`, `CanPut`, `CanReverseGet`, `CanTransform`), and their generic
  `Optic` givens are eta-reduced. (#183)
- **core: `.modify` through `Traversal.each[PSVec]` no longer runs `traverse` at `Id`.**
  `PSVec.pSVecTraverse` overrides `map` with `pSVecFunctor`'s array map — the write path
  `TraverseTraversal.from` rebuilds through (the fix eo-zio's `Chunk` adapter already carries). (#183)
- **`PLens` and `type Lens[S, A] = PLens[S, S, A, A]`.** Both lens classes share the sealed
  `PLens`, which carries the fused `andThen` overloads: a lens ascribed as `Lens[S, A]` composes
  fused, and split-combine lenses (`SimpleLens`, eo-generics) gain every fused composition and
  `enplace`. The concrete single-focus optics share a `SingleFocus` trait, and every concrete writer
  (those plus `Modify`) names its write row through `Writes[S, T, A, B, C]`. A lens's `modify`
  forwards to the overridable two-argument `modifyAt(s, f)`, as `Optional`'s does; split-combine
  lenses implement it, and `modifyF`, with one split instead of a read and then a split. (#167)
- **More fused compositions:** `Optional.andThen(PickMendPrism)` (the kits'
  `field("x").andThen(str)`), `PickMendPrism.andThen(Optional)`, `Iso.andThen(PickMendPrism)`;
  iso / optional ∘ traversal; `Modify.andThen` with any modifiable inner, and single-focus ∘
  `Modify`. `Modify` implements `CanModifyF[…, Distributive]` directly (3.4 vs 13 ns, 40 vs
  224 B/op through the generic carrier). A lens chain stays in concrete classes instead of allocating per level (depth 6:
  120 vs 528 B/op). (#167)
- **laws:** the optic-level law traits extend `OpticUnderTest[S, A, F]`. `ModifyALaws` /
  `ModifyATests` keep their names although they now check `modifyF`. (#167)
- **avro: `.field(_.x)` now reads the CODEC — a differential probe ahead of the name/position
  rungs** (#100, #176). At construction the parent codec encodes two sentinels of the case class that
  differ in exactly the target field, and the slot that moved *and holds that field's value* is the
  column. So a field list that renames beyond recognition AND reorders, two same-physical-type
  columns renamed and reversed, and a column that bears a case field's name while holding a derived
  value (a public id, a stale legacy column) all resolve correctly with no declaration — and the
  permuting-rename regression the nominal rung introduced is retired. A field the codec never
  writes, a type with no synthesisable sentinel (an opaque/refined type, a recursive ADT) and a
  codec that rejects the sentinel all abstain to the previous name-then-position answer, so no
  working call site is re-aimed. `AvroProbe` / `AvroProbe.Slots` are the (public) sentinel
  synthesiser, extensible for opaque types; the verdict is cached per codec and case field, so the
  probe is construction-time only.
- **Dependency and toolchain refresh.** sbt 1.13.1, scalafmt 3.11.5,
  sbt-scalafix 0.14.10, sbt-scalajs 1.23.0, sbt-scala-native 0.5.13 (#179) and sbt-mdoc 2.10.0 (#180; declared
  explicitly so the latest mdoc is used regardless of sbt-typelevel's pin).
  Libraries: circe 0.14.17, jsoniter-scala 2.43.0, zio 2.1.27, zio-schema 1.9.2,
  zio-json 1.1.3, zio-prelude 1.0.0-RC49, chimney 2.1.1, hearth 0.4.5,
  kindlings 0.4.0, Apache Spark 4.3.0, Scalus 1.5.0, ASM 9.11.1 and fs2 3.16.0.
  Scala stays on 3.9.0, the latest long-term-release line. Already-current pins
  (cats 2.13.0, kyo 1.0.0-RC7, iron 3.4.1, vulcan 1.14.1, avro 1.12.2, the test
  stack) are unchanged.
- **UPLC demo: Scalus 1.5.0's stricter parser drops seven Plutus conformance cases.** This is
  accepted. Scalus 1.5.0 rejects a non-canonical `value` literal (unsorted, duplicate or zero
  entries, empty token maps) that Plutus' parser normalises, so the demo can no longer compare
  those seven programs.
  The suite compares 936 cases (943 under Scalus 1.3.0) and skips 55 parser-only tests and 8
  programs: the seven `value` cases and the one with a free variable. The 8 skips are pinned by
  name, so any new skip fails the suite and a Scalus bump cannot shrink what is compared
  unnoticed.
- **build: `cpdCheck` bans `// CPD-OFF` / `// CPD-ON`.** Suppression comments were fencing
  whole fused-overload families out of copy-paste detection. Every existing fence is removed, and
  `cpdCheck` now fails on any marker in a Scala source. Duplication touching changed lines must
  be extracted.
  A duplication is not gated when one of its occurrences is at most a restated signature plus one
  body line, or a single line of code: the language makes overrides and capability givens repeat
  the signature they implement; nor is one made only of an overload family's skeleton (closing
  brackets, one-line named arguments, call openings, and signatures whose same-line body is empty
  or one of those), as in the fused `andThen` matrix. A block of one-line methods with copied
  logic after their `=` is gated.
  First extractions: the JMH annotations every bench class repeated now live on `JmhDefaults`
  (an abstract class, since JMH reads annotations off superclasses but not interfaces) in a new
  unpublished `benchKit` module shared by all bench modules, and the avro specs import what they
  share through package preludes of `export`s. (55da3ac2)

### Removed

- **BREAKING — avro: the `*Unsafe` escape-hatch surface** escape-hatch surface (`modifyUnsafe`,
  `transformUnsafe`, `placeUnsafe`, `transferUnsafe`, `getOptionUnsafe`, `getAllUnsafe`,
  `sliceBytesUnsafe`, `graftBytesUnsafe`, plus `AvroCodec.parseInputUnsafe` and the stale
  `AvroOpticOps.replace` shadow) (#173, #101). `parseInputUnsafe` fabricated an empty
  `GenericData.Record(schema)` on parse failure so `*Unsafe` writes silently erased data; use the
  `.record` methods (`modify` / `place` / `transform` / `transfer` return `Conditional`, `get` /
  `getAll` return `Ior`), `sliceBytes` / `graftBytes` (`Either`), or `AvroRecordPrism`'s inherited
  `Optic` (`.getOption` / `.replace` on `IndexedRecord`) and byte-carried `AvroPrism` /
  `AvroTraversal`.
- **BREAKING — `Plated.fromChildrenMap`.** Derive with `generics.plate[S]`, or hand-write over
  `Traversal.selfChildren` (see Changed). (#169, #170, #172)
- **BREAKING — eo-circe: the `Ior` write tier and the `*Unsafe` writes (#117).** `modifyUnsafe`,
  `transformUnsafe`, `placeUnsafe` and `transferUnsafe` are gone, as are the `Ior`-returning
  `modify` / `transform` / `place` / `transfer`. Migration: for the old silent pass-through, build
  the optic with `ConditionalMode.Lenient` and read the result with `.getOrElse(input)`; for diagnostics,
  read the strict `Rejection`'s failures. `getOptionUnsafe` / `getAllUnsafe` (reads) stay.

- **BREAKING — eo-avro: the `Ior` write tier (#117).** The `Ior`-returning `modify` / `transform` /
  `place` / `transfer` on the `.record` faces and `AvroRecordTraversal`, and the silent
  pass-through of the byte optics' writes, are gone. Migration: for the old silent pass-through,
  build the optic with `ConditionalMode.Lenient` and read the result with `.getOrElse(input)`; for
  diagnostics, read the strict `Rejection`'s failures. Reads keep their `Ior`.

### Fixed

- **eo-generics `lens[P](_.a)` works as an inferred-type `val` in `P`'s companion.** The macro no
  longer forces the companion through Hearth's `CaseClass.caseFields` while the `val`'s type is
  still being inferred, which raised `CyclicReference: Recursive value … needs type`. (#171)
- **Performance regressions against 1.3.0.** Building an eo-circe optic appended path steps with
  `Array :+` (a `ClassTag` and a reflective copy): `OpticBuildBench.build` is back to 192 B /
  41 ns from 336 B / 84 ns. `plate[S]` routed every child typed `S` through a helper that C2 stopped
  inlining, slowing `Plated.transformM` on deep trees by up to 28%; it now calls the rewrite
  directly. `plate[S]` and the Spark encoder also build their arrays with indexed stores instead of
  `Array(xs*)`. On `PlatedBench` every `transform` / `transformM` row now matches or beats 1.3.0
  (`eoTransformMExpr` 19–31% faster). A derived `plate[S]` case with nested containers or holder
  records builds its children array in one pass again, folding each `Traverse` field once and
  allocating no array per part (`PlatedChildrenBench.eoUniverseNested` 1984 → 1208 B/op), and the
  derived plate's own traversal (`Plated#plate`) reads and rebuilds through the generated array
  code instead of `Children` wrappers and an iterator (`eoPlateModifyCall` 600 → 384 B/op,
  `eoPlateModifyNode` 144 → 104 B/op). (#193)
- **eo-avro: `.record.create` on a `.fields(...)` focus checks that every selected field is
  there**, as `modify` does: a record missing one is `PathMissing` under `Strict` and the
  untouched input under `Lenient`. It used to write the present fields and silently drop the
  missing one in either mode.
- **eo-avro: the byte (and `.json`) face of `.each.fields(...)` projects each element's selected
  fields by resolved schema name before decoding**, as the prism's `.fields` already did. A parent
  whose schema names differ from the NamedTuple codec's (a snake_case schema with an identity
  codec) refused every element with `DecodeFailed`.
- **eo-jsoniter: an array index too large for an `Int` is a path error.**
  `fromPath("$[99999999999]")` threw `NumberFormatException` and the compile-time `path` crashed
  its macro expansion; both now report `index out of range at position 2` (a `Left`, and a
  compile error with that message).
- The UPLC demo's Plutus conformance suite aggregates its ~1000 cases into one specs2 example.
  specs2 folds its execution `Action` chain recursively per fragment, and that many sibling
  fragments overflow the worker's stack. The example's title gives the tally (agree /
  parser-only / skipped), every failure is reported with its path and detail, and a case that
  throws fails alone.
- The sbt heap floor is raised to 8 GB (`.jvmopts`): at 4 GB the aggregate multi-platform
  compile/test sweep and the Scala Native linker run out of heap.

## [1.3.0] - 2026-11-11

### Added

- **Scala.js and Scala Native artifacts** (#162) for `cats-eo`, `cats-eo-laws`, `cats-eo-generics`,
  `cats-eo-schemes`, `cats-eo-schemes-laws`, `cats-eo-circe`, `cats-eo-jsoniter`, `cats-eo-iron`,
  `cats-eo-zio`, `cats-eo-chimney` and `cats-eo-kyo` (Scala.js 1.x, Scala Native 0.5). Depend on
  them with `%%%`; on the JVM `%%%` resolves exactly like `%%`, so existing builds are unchanged.
  `cats-eo-avro` and `cats-eo-spark` stay JVM-only (Apache Avro and Spark have no Scala.js / Scala
  Native build). `cats-eo-kyo` still needs a JDK 25 build.

### Changed

- **CI** builds and tests a JVM / Scala.js / Scala Native matrix (`rootJVM` / `rootJS` /
  `rootNative`). Native tests run the munit suites only: specs2 publishes no Scala Native artifact,
  so tests are now split by framework — `src/test` (specs2, JVM + JS), `src/munit` (every
  platform) and `src/testkit` (shared, framework-free fixtures). The remaining specs2 matrix is a
  known Native gap.

### Fixed

- `JsonSlice` no longer relies on JDK 9+ APIs (`Arrays.equals` over a range,
  `Objects.checkFromIndexSize`, absolute `ByteBuffer.get`) that Scala.js and Scala Native do not
  provide. Behaviour on the JVM is unchanged.
- The heap-stack machines in `Plated.transform` / `transformM` and the recursion schemes use an
  `ArrayBuffer` stack instead of `java.util.ArrayDeque`, whose Scala.js implementation returns
  `null` from `peek()` after growing.

## [1.2.0] - 2026-11-05

### Added

- **generics: Multiplate — `plate[S]` over containers and mutually recursive families** (#153).
  `plate[S]` now descends into `Option` / `List` / `Vector` / `ArraySeq` / `Seq` / `Array` fields
  and any `F[S]` with a `cats.Traverse[F]`, and derives one multi-sorted plate for a union of
  member sorts (`type Lang = Stm | Expr | Var | Typ`; `plate[Lang]`, O'Connor 2011 §5). Every
  slot — direct or container element — rebuilds at its declared member type: a sort-swapping
  write keeps the original instead of storing an ill-typed value. Container slots keep their
  collection type (a `List`-backed `Seq` stays a `List`).
- **core: `Plated.transformM`, `Plated.everywhereIn`, `Plated#mapChildren`** (#153).
  `transformM` is the effectful bottom-up rewrite (`lens`'s `transformM`, O'Connor's
  `mapFamilyM`) — recursive through `M.flatMap` while shallow and narrow, a `tailRecM`-driven heap
  machine past the depth / width budget, so it is stack-safe for any monad whose `tailRecM` is
  (every cats instance). `everywhereIn[S, T <: S]` is `everywhere` rooted at one member sort of
  a union plate. `mapChildren(s, g)` is the one-level rewrite (Uniplate's `descend`);
  `generics.plate` generates it as a single match, which `transform` now recurses through.
  Constructors `Plated.fromChildrenArray` / `fromChildrenMap` and member `rebuildArray` expose
  the array-native path the combinators use. Fused `Optional.andThen(SplitCombineLens)` for
  macro lenses.
- **laws: two new `Plated` laws** (#153) — the second CartesianStore coalgebra law
  (`plate.modify(g) ∘ plate.modify(f) == plate.modify(f andThen g)`, catching stale-parent
  rebuilds) and `mapChildren(g) == plate.modify(g)`; plus `transformM[Id] == transform`.
  `PlatedTests#sameSort` lets a multi-sorted plate restrict the generated replacements to
  same-sort ones.
- **spark: schema Multiplate** (#153) — `Schemas.Node = DataType | StructField` with
  `platedNode` (derived by `generics.plate`), `everyField` (every `StructField` at every depth),
  the `StructField` lenses `fieldName` / `fieldType` / `fieldNullable` / `fieldMetadata`, the
  `dataType` / `structField` prisms, and `metadata(name)` navigation. `cats-eo-spark` now depends
  on `cats-eo-generics`.
- **build: `cpdCheck`** — PMD copy-paste detection at 25 tokens, run in CI and the pre-commit
  hook next to scalafmt / scalafix. It fails on duplications touching lines changed since the
  merge base with `origin/main` (`CPD_BASE` overrides); `// CPD-OFF` / `// CPD-ON` fence a
  by-design repeat.

### Changed

- **core: `Plated` recursion is allocation-level with a hand-written visitor** (#153). On a
  `generics.plate` instance, `transform` allocates exactly what a hand-written recursive visitor
  does (1.00× B/op, ~1.3× its time; Monocle ~1.9×), `universe` is ~1.5× the visitor's allocation
  (was ~3.5×), and the schemes `cata` halves its allocation. `PlatedBench` gains `transformM`
  rows and `OptionalBench` a fused `Optional ∘ macro lens` row.

## [1.1.1] - 2026-11-04

### Added

- **avro: `absentAsNull` on the schema-defaulted JSON → record bridges.** New overloads
  `AvroJson.recordWithDefaults(schema, absentAsNull)` / `withDefaults(json, schema, absentAsNull)`
  and the jsoniter twins (`AvroJsoniter.recordWithDefaults`, `withDefaults`,
  `jsonToRecordWithDefaults`). With `absentAsNull = true`, an ABSENT nullable field (a `null`
  type, or a union with a `null` branch in any position — `Option[A]`'s `["null", A]` included)
  that declares no `default` reads as `null`, the way `Option[A]`-shaped producers routinely
  omit such a field. Avro itself has no implied `null` default, so the existing one-argument
  forms keep apache-avro's semantics; a declared default still wins, a present field is parsed
  as strictly as before, and a non-nullable field without a default still misses. Additive and
  binary-compatible with 1.1.0.
### Fixed

- **build: `tlBaseVersion` is `1.1`.** The 1.1.0 release left it at `1.0`, behind the latest
  tag, so sbt-typelevel refused to load the build on `main`.

## [1.1.0] - 2026-11-03

### Added

- **avro: schema defaults on the JSON → record bridges** (#156).
  `AvroJson.recordWithDefaults(schema)` (circe) and
  `AvroJsoniter.recordWithDefaults(schema)` (jsoniter) are the existing strict prisms with ONE
  extra rule for an ABSENT field: a field the schema declares a `default` for takes
  apache-avro's own resolved default (`GenericData.getDefaultValue`, deep-copied so two parsed
  records never alias one mutable default) — the semantics `GenericRecordBuilder` implements.
  A PRESENT field is parsed exactly as strictly, an absent field with no declared default is
  still a miss, and an unknown key is still a miss. Defaults are resolved lazily, per absent
  field, at parse time. `AvroJson.withDefaults(body, schema)` /
  `AvroJsoniter.withDefaults(body, schema)` are the total `Json → Json` / JSON-bytes → JSON-bytes
  forms of the same fill, for callers who normalise a body and stay on the lawful `record`.
  `record` itself is unchanged and stays strict: a read that fills a default cannot reproduce
  its input on re-render, so the lenient prism states its law boundary (`getOption ∘ reverseGet`
  and the miss contract hold unconditionally; `reverseGet ∘ getOption == identity` only for a
  document that spells out every default-carrying field) rather than quietly weakening the
  lawful one. Additive; `benchmarks/AvroJsonDefaultsBench` measures it — on a body that omits
  nothing the lenient read costs the same as the strict one (+1.3% ns / +0.9% B/op on circe, +0
  B/op bit-for-bit on jsoniter; local JMH run, `-prof gc`), and filling six defaults, one of them
  a nested record, costs ~145 ns / 635 B/op (circe) and ~157 ns / 640 B/op (jsoniter).

## [1.0.0] - 2026-10-25

**Binary-breaking: recompile against this release.** 1.0.0 changes public shapes that 0.18.x
call sites were compiled against: `Optional` is a sealed abstract class whose `getOrModify` /
`reverseGet` are methods (no longer constructor `val`s), `Optic.all` returns `List[A]`, and the
legacy MultiFocus Grate API is removed (all under Changed and Removed). eo's `inline` methods
splice their bodies into YOUR bytecode, so a jar built against 0.18.x keeps calling the old
members and fails at runtime (`NoSuchMethodError` and friends) against 1.0.0, even where the
source still compiles unchanged. Rebuild everything that depends on cats-eo. 1.0.0 is also built
with Scala 3.9.0, whose TASTy (28.9) older compilers cannot read: **downstream builds need Scala
3.9.x or later.**

**What 1.0.0 means: binary compatibility from here on.** MiMa now checks every published module
on every build, so each later 1.x release stays binary-compatible with 1.0.0; breaking changes
wait for 2.0. One exception: **`cats-eo-kyo` is experimental.** It builds on kyo `1.0.0-RC7`, a
release candidate, so it is still published but excluded from the MiMa check and may change in
any 1.x release; the exclusion lifts once kyo 1.0.0 final ships (see the
[Kyo integration](https://eo.constructive.dev/integrations/kyo.html) page). The 0.x releases made
no compatibility promise.

### Added

- **iron: new `cats-eo-iron` module** — [Iron](https://github.com/Iltotore/iron) refined types as
  optics. `IronPrism[A, C]` turns any runtime-checkable refinement (`RuntimeConstraint[A, C]`, which
  Iron derives from every `Constraint`) into the lawful Prism `A ⇀ A :| C`: `getOption` tests the
  constraint, `reverseGet` forgets it. `IronPrism.refined[T]` does the same for `RefinedType` /
  `RefinedSubtype` newtypes, and `IronPrism.all[F, A, C]` refines a whole `Foldable` container
  all-or-nothing, in place. All three build the stock `MendTearPrism`, so Lens → Optional and
  Traversal → filtering-Traversal composition come for free. The `.prism` extension (import
  `dev.constructive.eo.iron.prism`) builds the same Prism from a `RuntimeConstraint[A, C]` or an
  Iron `Constraint[A, C]` instance, and from a `RefinedType` / `RefinedSubtype` companion
  (`Age.prism` = `IronPrism.refined[Age]`). Additive.
- **`cats-eo-chimney`: chimney integration module.** chimney 2.1.0's derived conversions become
  eo optics, so a chain can convert and then keep navigating with eo-generics' lenses:
  `Chimney.getter` (`Transformer` → `Getter`), `Chimney.iso` (chimney `Iso` → eo `Iso`),
  `Chimney.prism` (`Codec[Domain, Dto]` → a prism from `Dto` to `Domain`), `Chimney.resultFold`
  (`PartialTransformer` → a core `ForgetFold[S, PartialResult, T]`, a fold into chimney's
  result that keeps its `partial.Result.Errors` through single-focus composition), and
  `Chimney.patching`
  (`Patcher[A, P]` → `Modify[A, A, Unit, P]`), each with a `.toX` extension for hand-configured
  chimney values. The other direction runs chimney at an eo focus: `optic.patch(p)`,
  `optic.transformFocus[C]` / `transformFocusPartial[C]` (a `Transformer[C, B]` /
  `PartialTransformer[C, B]` on the write side: an optic written with a `C` — works on derived
  monomorphic lenses; errors accumulate across a Traversal's foci), and on the result side `optic.transformImage[U]`
  / `transformImagePartial[U]` (a `Transformer[T, U]` / `PartialTransformer[T, U]` run on what
  the optic writes back, so every write returns a `U`).
  `ChimneyBench` compares every bridge against plain chimney and hand-written code; the results
  table is on the chimney integration page.
- **core: `optics.Indexed`** (trait and companion in `optics/Indexed.scala`), an `Optic` over
  `GlassF[I] = [X, A] =>> (context: X, values: I => A)`.
  The carrier remains in `data/Glass.scala`; no compatibility alias is provided.
  Constructors `representable(r)` / `representableP(r)`, `iso`, `unit`, and `apply` use the
  existing `to` / `from` algebra. Indexed `modify`, `at`, `replace`,
  and product-index `andThen` address the full nested grid rather than
  the legacy shared-index diagonal. `Indexed.Grate[S, A, I]` and
  `Indexed.PGrate[S, T, A, B, I]` are the monomorphic and polymorphic
  `X = Unit` aliases; general glasses retain residual context.
  Unit-context composition normalization and generic classical-family
  bridges remain open; no top-level Grate companion is provided.
- **jsoniter: read JSON in place from a slice of a byte array.** `JsonSlice(bytes, offset,
  length)` is a view (nothing copied; equal by content; fails fast with
  `IndexOutOfBoundsException` on a range outside the array); `bytes.jsonSlice(offset, length)` is
  the same as a method, and `JsonSlice(buf: ByteBuffer)` wraps a heap buffer's array without
  copying (a direct or read-only buffer is copied once), leaving the buffer's position alone.
  `JsoniterPrism.inPlace[A]` (the root), `JsoniterPrism#inPlace` and `JsoniterTraversal#inPlace`
  give `JsoniterInPlacePrism[A]` (`Optic[JsonSlice, JsonSlice, A, A, Affine]`) and
  `JsoniterInPlaceTraversal[A]`, scanning and decoding the slice where it lies via
  jsoniter-scala's `readFromSubArray`. They drill with the same macro-checked `field` / `at` /
  `each` / Dynamic surface as the whole-array optics (one shared `JsoniterPath` builder), so
  `.inPlace` can go anywhere in a chain, and `.raw` on an in-place prism focuses a `JsonSlice`
  VIEW of the focused bytes (the whole-array `.raw` still copies them), composing into further
  in-place optics with plain `andThen`. No copy is made: don't mutate the array while a slice is
  in use, and a slice keeps its whole array reachable (`toArray` to keep one). Writes never
  mutate the source: a write that splices returns a slice over a fresh array holding only the
  slice's bytes; a miss returns the input slice. The whole-array optics are unchanged, now the
  `(0, length)` case of the same ranged scan (`JsonPathScanner.find` / `findAll` gain
  `(bytes, from, until, path)` overloads).
- **demos/grpc-filter: messages are judged where they lie in the socket's chunks, and their
  details where they lie in the message.** `GrpcFrames.splitFrames` emits `Chunk.ArraySlice[Byte]`
  views (only a message straddling two reads is copied), `Wire.json` wraps one as
  `JsonSlice(chunk.toByteBuffer)`, `Wire.detail` is `JsoniterPrism.inPlace[Issue].field(_.detail).raw`
  with `DetailJson` an opaque `JsonSlice`, the leaf prisms are in place too, and `joinFrames`
  takes `Chunk[Byte]`.
- **laws: multi-shot `ForgetfulTraverse` laws and D2 `modifyA[List]` (#145).** Every
  `ForgetfulTraverse` / `modifyA` law used to run under a single-shot effect (`Id`, `Const`), so
  none could notice a carrier that shares state across an effect's continuations (the PSVec bug
  under Fixed). `ForgetfulTraverseLaws` gains sequential composition (`Nested[List, Option]`),
  parallel composition (`Tuple2K[List, Vector]`) and `traverseMultiShotAgreesWithFoci`
  (`traverse[List]` agrees with cats' `Traverse[List]` over the carrier's foci), in a new
  `forgetfulTraverseMultiShot` rule set (its parent, `forgetfulTraverse`, is unchanged).
  `ModifyAListLaws` / `ModifyAListTests` (D2) state `modifyA[List] ==` cats' cartesian traverse
  over the foci. Multi-shot results grow as `2^n` in the foci, so their generators draw at
  ScalaCheck size 8. Additive; downstream suites opt in by registering the new rule sets.
- **docs: [Streaming with fs2](https://eo.constructive.dev/cookbook/streaming-fs2.html) cookbook
  page (#142).** Why there is no `cats-eo-fs2` module: the pipes it would ship are one-liners
  over fs2's own combinators. Keeping prism matches (written against `CanGetOption`), effectful
  modify with `evalMap` + `modifyA` (and why `Stream` as the `Applicative` gives a cartesian
  product), routing on a prism's `Either` with `broadcastThrough`, and a `zoomPipe` that runs a
  `Pipe` on one field (correct only for one-to-one, in-order pipes). No published module depends
  on fs2.
- **demos: two worked programs built from eo optics, each with a cookbook page.**
  [Blockchain smart contract compilation](https://eo.constructive.dev/cookbook/uplc-jvm.html)
  (#132) compiles UPLC (Cardano Plutus Core) to JVM bytecode as a chain of lawful prisms and an
  iso, checked differentially against the Scalus CEK machine.
  [Allocation-free stream triage](https://eo.constructive.dev/cookbook/grpc-filter.html) (#133)
  filters a gRPC stream of JSON messages read as raw bytes with eo-jsoniter prisms, without
  decoding them. Demos are not published.

### Changed

- **`cats-eo-kyo` is experimental.** It is published as before, but outside the 1.x
  binary-compatibility promise while it builds on kyo `1.0.0-RC7` (see the lead paragraph).
- **Toolchain and dependencies (#122, #149).** Built with Scala 3.9.0 (was 3.8.4; downstream
  needs 3.9.x, see above), which kyo `1.0.0-RC7` requires. Runtime dependency bumps:
  jsoniter-scala `2.38.17` → `2.41.2`, kyo-prelude / kyo-schema `1.0.0-RC6` → `1.0.0-RC7`, zio
  `2.1.24` → `2.1.26`, zio-prelude `1.0.0-RC41` → `1.0.0-RC48`, vulcan (`Optional`) `1.13.0` →
  `1.14.1`, and scalacheck `1.19.0` → `1.20.0` in `cats-eo-laws`.

- **core: `Optional` tears its source once per write** (breaking). `Optional` is now a sealed
  abstract class with an existential intermediate `type M` (`X = (T, M)`): a hit keeps what the
  read computed, and the write rebuilds from it (`rebuild(m, b)`) instead of re-running the
  read. Every fused composition that lands in `Optional` — prism ∘ lens, `Optional ∘ Optional /
  Lens / Prism / Iso`, `Lens ∘ Prism / Optional`, `Iso ∘ Optional` — previously re-ran its
  outer `getOrModify` (a prism's `tear`, e.g. a decode) inside `reverseGet`, so every `modify` /
  `replace` read the source twice and a left-nested chain re-read once per level. `modify`,
  `replace` and the generic `to` / `from` route now tear once; reads (`getOrModify`,
  `getOption`, `foldMap`) build nothing a write would need. `Optional.apply(getOrModify,
  reverseGet)` keeps its meaning (`M = S`). Breaking: `new Optional(...)` no longer compiles —
  use `Optional.apply` — and `getOrModify` / `reverseGet` are methods, not constructor `val`s
  (calls are unchanged; binary-incompatible). `modify` / `replace` are now `inline`, forwarding to
  a new two-argument `modifyAt(s, f)`, so `optional.modify(f)(s)` allocates no closure (24 B less
  per `modify` in `OptionalBench`).
- **core: a fold stays in its container through a single-focus inner.** `ForgetFold[S, F, A]
  .andThen` a lens / iso / `Getter` now gives `ForgetFold[S, F, C]` when `F` has a cats `Functor`,
  and `.andThen` a prism / optional / `AffineFold` does too when `F` has a cats `FunctorFilter`
  (an inner miss is `F`'s empty). Before, every such composition collapsed to
  `ForgetFold[S, List, C]`, so a fold into `Option` or `Either[E, *]` lost its container (and an
  `Either` its `Left`). Source-breaking where a composed fold's type was written out as `List`;
  multi-focus inners and containers without the instances still give the `List` fold.
- **core: read-only compositions read through an optic's direct `get` / `getOption`.**
  `Getter` / `AffineFold` ∘ a lens (and the other `ReadCompose` collapses) used to read the
  lens through its carrier `to(s)`, building and discarding the `(complement, focus)` tuple a
  split-combine lens (eo-generics' `lens[S](_.field)`) splits into; every concrete total /
  partial class now reads directly.
- **core: fused prism ∘ derived lens.** `MendTearPrism` / `PickMendPrism` `.andThen` a
  `SplitCombineLens`, and `PickMendPrism.andThen(GetReplaceLens)`, compose into a concrete
  `Optional` instead of the generic `Morph` route.
- **chimney: `transformFocus` / `transformFocusPartial` return optics.** Like `transformImage`,
  they now build a new optic (`Optic[S, T, A, C]` / `Optic[S, partial.Result[T], A, C]`) written
  with a `C`, instead of running the transformer once as an `S => T`, so an edit made in one
  type is written in another (`pEach[List, RawPrice, Price].transformFocus[RawPrice]
  .modify(reprice)` reprices and retypes in one write). The partial one's write is a single pass: every written
  `C` maps to `B | Null` with the errors collected on the side, and the original optic rebuilds
  only when nothing failed (instead of `modifyA` with a per-element `partial.Result`
  applicative), so its write never sees a failed focus.
- **core: `Optic.all` lists every focus** (breaking). `optic.all(s)` now returns `List[A]`, every
  focus in traversal order: the raw-optic alias of `CanFold.foci`, i.e. `foldMap(List(_))(s)`
  (`Traversal.each[List, Int].all(List(1, 2, 3)) == List(1, 2, 3)`). Before, it was
  `traverse(to(s), List(_))`, which always returned the single whole carrier, `List(to(s))`:
  never the foci its doc promised. It now needs only a `ForgetfulFold` carrier instead of
  `ForgetfulTraverse[F, Applicative]`, so Iso / Getter (`Direct`) and folds / traversals over a
  merely `Foldable` container gain it; no carrier loses it. Breaking: the return type changes
  from `List[F[X, A]]` to `List[A]`. Laws: `ModifyAListLaws.allIsToRoundTrip` is replaced by
  E2 `FoldMapHomomorphismLaws.allIsFoci` (`all(s) == foldMap(List(_))(s)`), run by the
  `foldMapHomomorphism` rule set on every fold-capable carrier.

### Fixed

- **core: `PSVec`'s `Traverse` no longer shares one result array across `G`'s continuations
  (#145).** `PSVec.pSVecTraverse.traverse` seeded `G.pure(new Array[Any](n))` and wrote into
  that one array from every `G.map2` continuation. Any `Applicative` that resumes a continuation
  more than once (`List`, `Vector`, `LazyList`, `Chain`, an fs2 `Stream`, a product effect such as
  `Tuple2K`, a re-run `State` or `IO` value) handed every branch the same array, so the last
  writer won: `Traversal.each[List, Int].modifyA[List](a => List(a, -a))(List(1, 2, 3))` gave 8
  copies of `List(-1, -2, -3)`. Results still land in one pre-sized array, now allocated inside
  the first element's continuation (fresh per branch and per run) with a claim frontier: the
  first writer at an index writes in place, any later one copies the prefix into its own buffer.
  Single-shot effects cost the same as before; multi-shot effects pay one prefix copy per extra
  branch. Every `modifyA` over a PSVec-backed traversal (`Traversal.each`, `MultiFocus[PSVec]`)
  was affected. The new multi-shot laws under Added pin it.
- **core: `MultiFocus[List].collectList` preserves observed context.**
  It passes a singleton focus vector to reconstruction instead of an
  invented leftover. This is not a guarantee of a singleton reconstructed
  source: structure and miss branches can remain, and shape/count-coupled
  composites can reject cardinality mismatch.

### Removed

- **core: legacy Function1-based Grate API from MultiFocus** —
  `tuple`, `representable` / `representableAt`, `zip` / `zipWith`,
  the Function1 composition/broadcast machinery, and `RepresentativeIndex`.
  The earlier unreleased witness-index approach is superseded by
  Indexed. This is a source-breaking redesign, not a rename with
  equivalent diagonal semantics. List/PSVec container traversal and
  aggregation, including fixed-arity Traversal constructors, remain.

## [0.18.0] - 2026-09-29

### Fixed

- **`cats-eo-avro`: the binary write path stopped rebuilding its own plumbing on every
  call (#119)**: `writeDatum` — the single choke point behind `AvroCodec.encodeValue` /
  `encodeRecord`, the leaf-span splice writes, the `.fields` overlay and both bridge
  writes — allocated a fresh `ByteArrayOutputStream` (32-byte start, so a multi-KB
  payload reallocates and copies a dozen times on the way up), a fresh
  `GenericDatumWriter` and a fresh `BufferedBinaryEncoder` (with its 2 KB buffer) on
  EVERY call. The report measured the derived encode route at 1.4–1.7× a hand-written
  direct-`BinaryEncoder` writer and 9–18% more allocated; an attribution decomposition
  of the route (method and numbers in
  `docs/research/2026-09-29-issue-119-avro-encode-attribution.md`) splits the cost: the
  TIME gap is kindlings' generic-record tree plus `GenericDatumWriter` dispatch —
  inherent to going through the datum model, and only a kindlings-side streaming
  derivation (`A => Encoder => Unit`, the encode twin of #95's builder question) can
  close it — but most of the ALLOCATION gap was this per-call churn: 2,928 B/op of
  plumbing against a 392 B/op reused floor on a 245 B fixture record. The write side now
  mirrors what the read side has done for a while: one per-thread `DatumWriters` holds a
  reusable buffer, a `BufferedBinaryEncoder` re-bound in place via
  `EncoderFactory.binaryEncoder(out, reuse)`, and a schema-keyed writer map —
  `ThreadLocal` because `GenericDatumWriter` is mutable and not thread-safe, exactly the
  `DatumReaders` reasoning and the same no-eviction caveat. Wire bytes are unchanged (the
  module's exact-bytes specs pin them; old and new forms verified byte-identical), and
  results stay freshly copied — retained-array survival under 200 same-thread writes,
  recovery after an aborted mid-write, and 8-thread concurrent encode are pinned in
  `AvroWriteCorrectnessSpec`. Full eo route: 3,456 → 904 B/op on the fixture; `benchmarks`
  gains `AvroEncodeRouteBench`, keeping the four routes permanently comparable under
  `-prof gc`.

## [0.17.0] - 2026-09-23

**Binary-breaking: recompile against this release.** Two public signatures changed shape —
`cats-eo-jsoniter`'s string-path constructors now return `Either[String, …]`, and
`cats-eo-avro`'s `AvroVulcan.codec[A]` (the `using`-form) now returns
`Either[Exception, AvroCodec[A]]` — so jars built against 0.16.x fail at runtime against this
one. Both carry their migration under Changed.

### Added

- **`cats-eo-avro`: the derived whole-record builder — `AvroVulcan.recordBuilder` (#95)**:
  `A ⇒ GenericData.Record`, leaf by leaf, at hand-built cost with zero hand-maintained lines. The
  macro walks `A`'s case fields at expansion into a plain runtime `RecordShape` IR and emits ONE
  assembly call; construction resolves every case field's schema slot by NAME (all-or-nothing, the
  #105 doctrine via a new total `AvroWalk.recordSlots` rung) and validates every arm against the
  schema it writes into — so `toRecord` is pure positional puts. Per field: primitives put the value
  itself, nested case classes RECURSE into a sub-record level (the piece the positional builder the
  filer benchmarked and rejected lacked — theirs re-entered `Codec[Sub].encode`, keeping vulcan's
  per-sub-record composition, which measured 7.5x time / 16.9x allocation on the real nested
  ClickInfo), `None` puts null exactly as vulcan's `OptionCodec`, and everything else (enums, bytes,
  logical types, collections, sums, value classes) falls back to the field type's own
  `vulcan.Codec` — summoned at the derivation site, so a missing leaf codec is a compile error
  naming the field. Construction is TOTAL (`Exception | WholeRecordBuilder[A]`; `AvroWalk.recordSlots`
  returns the failure instead of throwing), self-recursive case classes terminate through the runtime
  level chain, and the one documented difference from `codec.encode` is schema-only columns
  (computed/derived fields keep their in-record default — the hand-built `.put` contract,
  round-trip-safe through the codec's decode). `WholeRecordBuilder.asAvroCodec` installs it as an
  `AvroCodec.encode` in one line (`given AvroCodec[ClickInfo] =
  clickBuilder.fold(e => throw e, _.asAvroCodec)`), keeping drilled `.field` reads and
  `codecPrism[...].record.reverseGet` on the same fast path. The bridge also gains the doctrine's
  shape overall: `AvroVulcan.codec` is two forms — `codec(schema)` (total; schema in hand) and
  `codec[A]: Either[Exception, AvroCodec[A]]` (resolves from the codec) — with no naked throws on
  any construction path; the opt-in given stays the one documented eager-failure site. Allocation
  gate: `benchmarks` `ClickRecordBench` (66-leaf nested ClickInfo) — derived 744 B/op vs hand-built
  768 vs the rejected positional 23,912 vs full codec 28,408.

### Changed

- **`cats-eo-jsoniter`: the string-path constructors now keep the failure in the type**
  (source- and binary-breaking). `JsoniterPrism.fromPath` and
  `JsoniterTraversal.fromPath` return `Either[String, …]` — a JSONPath is DATA (a config file,
  a CLI argument, a registry lookup), so an unparseable one is a value you handle rather than
  an exception you catch. The throwing `JsoniterPrism.fromPath` is **removed**, and with it
  `JsoniterTraversal.apply(path)`; a path-free root prism is still `JsoniterPrism[A]`. Migration:
  `JsoniterTraversal[A](path)` → `JsoniterTraversal.fromPath[A](path)`, then handle the `Left`
  (`JsoniterPrism.fromPath[A](path)` likewise).

- **`cats-eo-avro`: `AvroVulcan.codec` is two forms now** (source- and binary-breaking for the
  `using`-form). `codec(schema)` is total — the schema is in hand, nothing resolves, nothing can
  fail; `codec[A]` resolves the schema from the in-scope `vulcan.Codec` and returns
  `Either[Exception, AvroCodec[A]]` instead of throwing at construction, so the failure is a
  value at the call site like every other construction failure in this module. Migration:
  `AvroVulcan.codec[A]` → `AvroVulcan.codec[A].map(…)`, or hand it a schema you already hold via
  `codec(schema)`. Unchanged in shape: the opt-in `import dev.constructive.eo.avro.vulcan.given`,
  which still yields a total `AvroCodec[A]` and is now named as the one eager-failure site (a
  given must produce a value, so an unresolvable schema fails there).

- **`cats-eo-circe`'s fused JSON write walk no longer uses a control-flow exception.**
  `JsonWalk.modifyPath` takes `f: Json => WalkResult` (`JsonFailure | Json` — a union, not an
  `Either`, so no splice frame boxes anything) and short-circuits on the failure arm; the private
  `ControlThrowable` non-local exit (`MissSignal` / `miss`) is gone, and `JsonFocus` /
  `JsonTraversal` return their failures instead of raising them. No public behaviour change, and
  no allocation cost: measured on the depth-3 `OrderCirceBench.eoStreet` write shape, the hit
  path is unchanged at 1080 B/op and the miss path drops 80 → 40 B/op (the old design allocated a
  `MissSignal` Throwable). Full inventory and verdicts for the rest of the tree:
  `docs/research/2026-09-22-exception-audit.md`; the write-side silent pass-through that the same
  audit pins as intended behaviour is tracked as
  [#117](https://github.com/Constructive-Programming/eo/issues/117).

## [0.16.0] - 2026-09-18

### Added

- **`cats-eo-zio` grows the ZIO-ecosystem seams** (#92): the kyo-expansion playbook replayed
  across ZIO. `Chunks.each` / `at` / `eachNonEmpty` are the collection legs, built as
  constructors over PRIVATE `Traverse` adapters (the orphan given belongs to zio-interop-cats).
  Three `% Optional` sub-packages follow the avro/circe pattern — the caller adds the artifact,
  and this release names which: `dev.zio %% zio-schema % 1.7.5`, `dev.zio %% zio-json % 0.7.44`,
  `dev.zio %% zio-prelude % 1.0.0-RC41`. All three pin zio `2.1.19`–`2.1.21` transitively and the
  module's own direct `2.1.24` wins within the 2.1.x line, so adding one does not drag the runtime
  backwards. **`eo.zio.schema`** fills zio-schema's own `AccessorBuilder` extension point with
  `EoAccessorBuilder` (a Lens per record field, a Prism per enum case, a Traversal per
  collection, no macros on our side), adds `DynamicValues` — the untyped-tree kit over
  `DynamicValue` (constructor prisms, a generic `primitive(st)`, `field` / `at` / `key` /
  `variant` / `each` navigation, `Plated`) — plus `schema.dynamicPrism` typed ↔ untyped and
  `BinaryCodec.prism`, one byte face covering json / protobuf / avro / msgpack / thrift;
  **`eo.zio.json`** ports the circe playbook to `zio.json.ast.Json` (`JsonValues` prisms,
  navigation, `Plated`, a `text` String ↔ Json face, `JsonCodec.stringPrism`) and bridges
  zio-json's own typed paths through `JsonCursor.optional`; **`eo.zio.prelude`** adds
  `Validations.success` (an `Optional`, not a Prism — a prism-shaped write would drop the log)
  and `eachFailure`, an error-polymorphic traversal over the accumulated `NonEmptyChunk`.
  `TRef` / `TMap` focus ops return `USTM`, so focused updates across several transactional
  references compose into ONE atomic transaction — something the `Ref` ops structurally cannot
  express; the `TMap` ops are named `-At` because mixed-shape extension overloads break explicit
  `(using myLens)` calls. On the `Ref` side, **`Ref.Synchronized.updateFocusZIO`** adds the one op a
  plain `Ref` structurally cannot host — an EFFECTFUL focus rewrite — by routing `CanModifyA`
  through ZIO's own `updateZIO`, so the effect runs while the ref is held and the whole
  read-modify-write stays atomic. `CanModifyA` is the affine/many-focus face, so it covers a lens, a
  prism (a miss means the effect never runs) and a traversal (one effect per focus, sequenced left
  to right). The `Applicative[ZIO[R, E, *]]` is YOURS to supply — it lives in zio-interop-cats, and
  this module still declares no effect instances of its own.
- **Two core compositions the ZIO tree kits needed and the zoo could not name** (#92), both in
  `cats-eo` itself. **`MultiFocus.zipWith(fa, fb)(f)`** — and its `zip` pairing case — combines two
  containers POINTWISE, which is a Grate's reason for existing and the one operation
  `MultiFocus.representable` made possible but never exposed. A `Traversal` structurally cannot
  express it: it visits one focus at a time with no access to a second structure, and neither can
  `modify`. `Representable[F]` is exactly what makes it total — read both containers as index
  functions and tabulate their pointwise combination, so there is no shape to mismatch and every
  representation point exists in both; `zipWith(fa, fa)(f) == F.map(fa)(a => f(a, a))`. And the
  **fused `Prism.andThen(Traversal)` / `PickMend.andThen(Traversal)` overloads, with their
  `Traversal.andThen(Prism)` mirror** — the filtering composition, `traversal.andThen(shapePrism)`
  being "every element that is a Circle". A prism MISS contributes ZERO foci (its element is
  rebuilt untouched from the prism's leftover) and a hit contributes the inner traversal's. The
  generic `Morph`-routed extension already typechecked, but yielded an anonymous
  `Optic[…, MultiFocus[PSVec]]` — not nameable as a `Traversal` val, and without Traversal's fused
  `modify` / `replace` / streaming `foldMap`. That is why the untyped-tree kits had been
  hand-rolling `each` through `Traversal.selfChildren` with a `case other => other` arm
  re-encoding the prism's miss branch by hand.
- **`cats-eo-laws` gains a law family for navigation optics** (#92): `NavigationLaws[S, A]` plus the
  `NavigationTests[S, A]` discipline rule set (`"Navigation"`). Every untyped-tree kit ships the
  same `field(name)` / `at(i)` / `key(k)` / `variant(name)` shape and promises the same contract,
  which no existing suite states — so each kit re-asserted it by hand, and drift between them is
  exactly how a bug survives in one kit after being fixed in another. Two equations on top of
  `OptionalLaws` / `SeamLaws`. **put-get**: `OptionalLaws` deliberately omits it (Monocle parity),
  but for a KEYED navigation optic it is the law that pins WHICH occurrence a write targets — an
  optic that reads the first duplicate key and writes all of them satisfies it, one that reads the
  first and writes the LAST does not. **A write through a miss is the identity**: every kit
  documents "misses pass writes through untouched" and nothing checked it, so a carrier that
  INVENTS the missing node — appending an absent field, growing a sequence to reach an
  out-of-range index — went unnoticed, which is the real hazard for any kit tempted to make `field`
  an upsert. Run them on a DRILLED optic and with a generator that actually produces misses; with
  hits only the second law is vacuous. Equality is injected for the same reason `SeamLaws` injects
  it — some carriers' `S` has no lawful universal `==`, and some have one that is not even
  reflexive (zio-json's `Json.Obj` maps the left operand before comparing). Registered here by the
  kyo `StructureValues`, zio `DynamicValues` and zio `JsonValues` suites; published so downstream
  kits can register it too, which is the whole point of hosting it in `cats-eo-laws` rather than in
  one module's tests.
- **`atField` — At-style create/delete access, in all three untyped-tree kits** (#92):
  `StructureValues.atField` (kyo `Structure.Value`), `DynamicValues.atField` (zio-schema
  `DynamicValue`) and `JsonValues.atField` (zio-json `Json`). The focus is the `Option[…]` AT the
  name, so a write can create or delete: `Some(v)` updates the first occurrence and appends when
  absent, `None` removes every occurrence (every one, so a read after a delete cannot find a
  leftover twin). `field` structurally cannot do either — its focus is the value, so an absent
  field is a MISS and misses pass writes through. Partial only in "is this a record / object";
  within one it is total, presence living in the focus, so `getOption` yields `Some(None)` for a
  record lacking the field. **Lawful up to field ORDER, and no further** — this is stated rather
  than glossed. put-get, get-put and the miss contract hold unconditionally, but put-put does NOT:
  `replace(None)` destroys the field's position, so a following `Some(v)` appends where a direct
  `Some(v)` would have updated in place. Deletion cannot preserve a position that no longer exists,
  so it is inherent to At-style access over an ORDERED record — Monocle's `At` escapes it only
  because `Map` has no order. The kyo kit registers `NavigationTests` for `atField` and
  deliberately NOT `SeamTests`, whose `seamReplaceOverwrite` IS put-put and which the generator
  falsifies on sight — `Record((f, …), (k0, …))`, `None` then `Some(Integer(-510))`: same fields,
  different ORDER. The zio twins register `OptionalTests` / `SeamTests` / `NavigationTests` and
  pass all three, but only because their equalities ignore order (a `ListMap` compares as a `Map`,
  `Json.Obj.equals` normalises the left operand) — the BEHAVIOUR is identical there and only the
  visibility differs. If you re-encode a tree after a delete-then-insert, expect the key order to
  have moved.
- **Optic constructors from cats typeclasses, on the optic companions** (#91): three new bridges —
  `Traversal.first` / `second` / `both` (`Bitraverse` slot traversals over Either, Tuple2, Ior,
  Validated), `Modify.functor` (`Functor` — write-only, because `map` alone cannot read) and
  `Lens.representable(r)` (a lawful positional Lens at one representation point: tabulate to
  rebuild, siblings read back from the original — the one optic no whole-container bridge can
  produce). They join the bridges cats-eo already shipped and did not change here —
  `Traversal.each` (`Traverse`), `Fold[F, A]` (`Foldable`) and `MultiFocus.representable`
  (`Representable`) — so the companions now carry the set as one surface. New and old alike are
  CONSTRUCTORS, not givens: a cats container admits several lawful optics at once over the same
  `(F[A], A)` pair, so no single one can be canonical — clients declare their own given (bind a
  constructor, or write a direct SAM `Can*` instance). The `Comonad` ⇒ Getter and `Applicative` ⇒
  Review bridges are deliberately absent; the
  [Capabilities](https://eo.constructive.dev/capabilities.html) page
  (`site/docs/capabilities.md`) says why — they are left as exercises, and `Applicative` in
  particular belongs as a direct `CanReverseGet` given rather than a `Review` optic given.
- **`.fields(...)` no longer stops at 22 selectors** (#96): the macro-synthesised
  `NamedTuple` focus no longer has a *spelling* ceiling. Up to 22 selectors the value tuple is spelled
  `scala.TupleN` and hearth builds it with that tuple's constructor; at 23 and above the value
  tuple *is* a `*:` cons chain, and hearth 0.4.2 builds that through `Tuple.fromArray`. Before,
  hearth 0.4.0 called the cons chain's primary constructor — which takes no value parameters — so
  every 23+-selector `.fields` failed to compile with `wrong number of arguments at inlining …
  expected: 0, found: N`. Verified end-to-end (derive, encode, decode, positional read-back) at
  arity 23 and at arity 40 with mixed field types, since the `Tuple.fromArray` path boxes every
  element to `Object`. Both spellings remain load-bearing: hearth's sub-23 branch still cannot
  build a cons chain, so `MacroSelectors.tupleTypeOf` keeps emitting `TupleN` below 23
  permanently. **Two ceilings remain and are now documented rather than glossed:** 254 selectors
  is hard and permanent (`.fields` selects from a case class, and the JVM caps a parameter list at
  254 slots — a 255-field case class does not compile at all), and well below that the binding
  limit is the compiler thread's stack, since the derivation recurses per field. Measured on a
  full-cover probe, varying only `-Xss`: 1m (the JVM default) derives 32 and overflows at 36; 2m
  derives 66; 4m (sbt's launcher default) derives 150; 8m — this repo's `.jvmopts`, and the only
  reason its own suites reach 254 — derives 254. A downstream build inherits none of that, because
  the published artifact cannot carry an `-Xss`, so a wide `.fields` may need `-Xss` raised in the
  *consumer's* build.

### Changed

- **Behaviour change, `cats-eo-kyo`: `StructureValues.field` and `key` now write the FIRST match,
  not every match** (#92). Both read the first match and always did; the write used to update
  EVERY entry with that name (`fields.map((n, v) => if n == name then (n, b) else (n, v))`) and now
  updates only the one the read found (`indexWhere` + `updated`). Schema-produced records carry
  unique names, but `Value.Record` and `Value.MapEntries` are `Chunk`-backed, so duplicates are
  representable — and a whole-tree `platedValue` rewrite can even manufacture equal map keys. On
  such a value the old read-first/write-all pairing broke `modify(identity)`: writing back the
  value it had just read overwrote the twin as well, failing `OptionalLaws.modifyIdentity` and
  `SeamLaws.seamModifyIdentity`. This is a lawfulness fix, not a preference — a write-all optic is
  a Traversal, not an `Optional`, and these are `Optional`s. If you were relying on the old
  behaviour to fan a value out across duplicate names, reach for a traversal instead.
- **Dependency bump**: hearth `0.4.0` → `0.4.2` and kindlings-{avro,cats,circe}-derivation
  `0.3.0` → `0.3.2` — the releases that carry the NamedTuple arity fix above (hearth #313/#314,
  landed in 0.4.1). Transitively: apache-avro `1.12.1` → `1.12.2` (the explicit pin moves with it
  rather than silently downgrading the transitive), jackson-core/-databind `2.21.5` → `2.22.1`,
  jackson-annotations `2.21` → `2.22`, slf4j-api `2.0.17` → `2.0.18` (commons-lang3 stays at
  `3.18.0` — see the override removal below; commons-compress stays at `1.28.0`). No
  derived Avro schema text changed: record names, field names and field order are byte-identical
  across the bump (the 216-example avro suite, including every naming and union spec, passes
  unmodified).
- **Downstream consumers of `cats-eo-avro` move off a vulnerable jackson.** Resolving what the
  published POM actually declares, a consumer previously landed on **jackson-databind 2.20.0 — 5
  OSV advisories, 2 of them HIGH** (PolymorphicTypeValidator bypass via generic type parameters,
  array-subtype allowlist bypass, InetSocketAddress SSRF, per-property `@JsonIgnoreProperties`
  bypass, `@JsonIgnore` bypass on records). With avro 1.12.2 they now land on **2.22.1, which has
  none**. This was never covered by eo's `dependencyOverrides`: sbt's overrides are *build-local*
  and emit no `<dependencyManagement>`, and eo's published POMs carry none, so downstream always
  resolved jackson through avro's own parent BOM. eo's CI meanwhile compiled against the
  overridden version and `dependency-submission` reported it, which is why the exposure never
  raised an alert here.
- **The jackson / commons-lang3 `dependencyOverrides` are removed.** They protected no consumer
  (above) and had become a hazard: only two thirds of the BOM-managed jackson trio was ever
  overridden (`jackson-annotations` was not), so the next `jackson-bom` lift inside avro-parent
  would have moved annotations alone while core/databind stayed frozen. Measured, the jackson half
  is now a pure no-op — the avro compile classpath is jar-for-jar identical with and without it.
  Dropping the commons-lang3 override moves this build 3.20.0 → **3.18.0**, which is exactly what
  a consumer resolves (commons-lang3 arrives via `commons-compress 1.28.0`, whose POM declares
  3.18.0; avro-parent's 3.20.0 property manages only avro's own direct dependencies). 3.18.0 is
  the first release patched against CVE-2025-48924 and carries zero OSV advisories. The build now
  resolves avro's transitives exactly as consumers do, so `dependency-submission` reports the real
  consumer graph instead of a locally-sweetened one.
- **The kindlings macro-expansion timeout actually takes effect now.** The build spelled it
  `-Xmacro-settings:{circe,cats,avro}Derivation.timeout=30`, but kindlings parses that value with
  `^\s*(\d+)\s*(ms|millis|milliseconds|s|seconds?|m|minutes?)\s*$` and falls back to its 5 s
  default on no match — so a bare integer was silently discarded and every derivation had been
  running on 5 s, not 30 s. Verified by A/B: `=30` behaves byte-for-byte like passing no setting
  at all, while `=30s` raises the budget. All spellings gain the unit suffix (`=30s` build-wide,
  `=120s` for mdoc fences), which is what finally mitigates the recurring "derivation timed out"
  CI flake the setting was added for.
- **Behaviour change, avro**: a hand-written codec that PERMUTES the Scala names (writes case field
  `a` into a schema field literally named `b`, and vice versa) resolved correctly by position and
  now resolves by name, i.e. wrongly. No name transform can produce that shape — a transform is a
  function of the name alone — but a hand-written field list can. Use `.fieldNamed` there.
- **Recompile, do not re-jar**: the avro resolution signatures are `private[avro]`, but
  `transparent inline` bakes the accessor into CALLER bytecode, so downstream projects must
  recompile against this release rather than swapping the jar.

### Fixed

- **`.field(_.x)` no longer targets the wrong schema field when the codec's schema is not
  positionally 1:1 with the case class** (#95): resolution was `fields.get(declIdx).name` and
  nothing else — the field's NAME, its TYPE and the record's ARITY were never consulted. Sound for
  every kindlings-derived codec (1:1 by construction), unsound for a hand-written or `vulcan.Codec`
  field list, which can add a computed column, drop one, or reorder. On those, `.field(_.b)` against
  a schema `{a, computed, b, c}` read and wrote `computed`, producing **valid Avro bytes with wrong
  content** — and no law could see it, because a mis-targeted optic is a perfectly lawful `Optional`
  onto the wrong field. The same resolver backs `.fields`, `selectDynamic`, `.each.field` and
  `.each.fields`, so all six sites were affected. Resolution now tries a NAME rung first, and only
  when the codec has named the WHOLE case-field list onto distinct schema fields (total and
  injective, exact or up to `_`/`-`/`.` and case); otherwise it abstains and declaration position
  decides exactly as before — which is what keeps every name-transform codec (issue #35's
  population) resolving correctly. Still construction-time only: zero per-operation cost.
- **`.fieldNamed("typo")` is refused at construction instead of silently missing at runtime**
  (#95): the explicit-schema-name escape hatch appended the literal with no schema lookup at all,
  although the schema was in hand, so a typo — or the Scala field name passed where the schema name
  was meant — read `None` and wrote the payload back unchanged while reporting success. That is the
  same failure class the hatch exists to avoid, and it is what every "navigate by explicit schema
  name with `.fieldNamed`" error message points at. Map parents are carved out: `.fieldNamed` is
  also how a map KEY is addressed, and an absent key is data. Feature-detecting a RECORD field is
  still available via `codec.schema.getField(name)`.
- **A nested selector `.field(_.a.b)` is now a compile error** (#95): the selector parser shared by
  every cursor macro matched `Lambda(_, Select(_, name))` with ANY receiver, so `_.inner.y` parsed
  as the bare name `y` and the macro resolved it on the PARENT. Where the parent carries a field of
  that name — and a record holding a nested record often does — the result was a well-typed,
  perfectly lawful optic aimed at the wrong field: silent corruption on a 1:1, derived codec, with
  no schema divergence involved, and the macros' own "nested paths … chain them" abort unreachable
  for exactly the shape it was written for. A single-hop selector naming something that is not a
  case field of the parent (a no-arg `def`) is now a compile error too, instead of a literal field
  name that misses at runtime — that half is the new `MacroSelectors.requireCaseField`, which the
  resolvers need because the declaration index comes back `-1` both for "not a case field" and for
  the legitimate "this parent has no case fields at all", so the two can only be told apart at the
  selector. `AvroPrism` / `AvroTraversal`, `JsonPrism` / `JsonTraversal`
  (eo-circe) and `JsoniterPrism` / `JsoniterTraversal` (eo-jsoniter) all share the parser, so all
  six surfaces are covered.
- **Schema-field name resolution is linear in the record's field count, not quadratic** (#103): the
  nominal rung above called a per-case-field lookup that, on an exact-name MISS, linear-scanned
  every schema field with no early exit — it has to see a second match to call a name ambiguous. So
  a drilled hop cost `arity x fields.size x nameLength`, and it was charged to exactly the codecs
  the rung exists for, since a name transform (`withSnakeCaseFieldNames`, a custom
  `transformFieldNames`, a `vulcan.Codec` rename map) guarantees the miss; an identity-named codec
  answers from Avro's own name hash and never scanned. Measured on a 66-field snake_cased record:
  **486 us -> 8.8 us per resolution**, with the n -> 2n cost ratio falling from 3.97 (quadratic) to
  2.2 (linear). Resolution now builds one normalised-name index per record schema in a single pass
  and caches it under the schema's REFERENCE identity behind weak keys, so a k-hop chain into one
  record builds it once and a `def`-shaped optic — which re-resolves per operation — stops paying
  per operation. The doctrine is untouched: `NominalResolutionParitySpec` diffs every verdict of the
  new rung against the frozen pre-index implementation over 151,515 synthetic
  (schema x case-name-list) pairs plus every fixture behind the #95 suites, and the diff is empty.
  The exact-name fast path is unchanged and still allocation-free — an identity-named codec
  neither builds nor consults an index, and its per-resolution allocation is byte-identical before
  and after (24 / 64 / 152 / 280 B at n=2 / 12 / 33 / 66, all of it the `out` array). The index is
  resolved ONCE per resolution and threaded through the case fields, not re-fetched per field:
  per-field it would be a `ConcurrentHashMap` probe and a throwaway lookup key each, which is the
  same multiplier this issue removes, merely one level down. Two costs are traded for the time,
  both on the transformed path only and both measured with
  `com.sun.management.ThreadMXBean.getThreadAllocatedBytes`: the normalised key is a materialised
  `String`, so a resolution that misses the exact-name hash now allocates **~104 B per case field**
  where the pairwise cursor walk it replaces allocated nothing (24 -> 256 B at n=2, 280 ->
  7,168 B at n=66 per resolution); and building the index makes the FIRST resolution against a 1-2
  field record **slower** (n=1 ~+250 ns, n=2 ~+100 ns, once per schema), with the crossover at n=3
  and a 1.5x / 4.6x / 24x cold win at n=4 / 12 / 66.
- **The cached name index is handed out as an unmodifiable view** (#103): `private[avro]` is a
  Scala-only fence and the cached index is a process-wide singleton per schema, so returning the
  live `HashMap` meant one in-module `put` could silently corrupt field resolution for that schema
  for the life of the JVM. The wrapper, not the backing map, is what the cache stores, so the wrap
  costs one allocation per schema rather than one per lookup and repeated lookups still hand back
  the same instance.
- **`.fields(...)` compiles without a user-written `AvroCodec[NamedTuple[...]]` in scope** (#97):
  the macro spelled BOTH halves of the synthesised `NamedTuple` as a `*:` cons chain. That is
  `=:=` the `TupleN` spelling, so it type-checked — but hearth builds a sub-23 arity NamedTuple
  by calling the value tuple's primary constructor, and `*:` declares no value parameters, so
  any third-party derivation that had to BUILD the tuple (kindlings' decoder rule, reached
  through `AvroCodec.derived`) died at expansion with `wrong number of arguments at inlining`.
  It only ever worked because a hand-written given short-circuited the derivation.
  `LensMacro.namedTupleTypeOf` carried the identical pattern for the macro-lens focus and
  complement; both now route through the shared `MacroSelectors.tupleTypeOf`. The spellings are
  the same type, so existing user-written givens keep matching.

### Known limitations

Three codec shapes are still resolved to the wrong schema field, unchanged from 0.15.1 and pinned
as executable examples in `ResolutionResidualSpec`: a field list that both renames beyond
recognition and reorders; a schema column that bears a case field's name but holds a different
value (a derived public id, a stale legacy column); and two columns whose names normalise alike.
`.fieldNamed("schema_name")` reaches all of them.

## [0.15.1] - 2026-08-20

### Fixed

- **Bytes-face `.fields(...)` reads project the selected fields** — `AvroPrism.scan` handed the
  WHOLE parent datum to the NamedTuple codec for a Fields focus, so any divergence between the NT
  codec's schema and the parent layout (a codec name transform per issue #35, a schema-only extra
  field, a reordered selection) made the grouped byte-face read decode garbage or Miss outright.
  Fields focuses now route through `AvroBinaryCursor.decodeFieldsProjection`: decode the parent
  slice, project the selected fields by RESOLVED schema name via the record face's atomic
  `readFields`, then decode the projection — the read mirror of `encodeFieldsOverlay`. The record
  face and the bytes-face write were already correct; regression-pinned in `AvroFieldNamingSpec`.

## [0.15.0] - 2026-08-07

### Added

- **`Record.iso[T]` + `Record.lens[F]("name")` — kyo Records as optics** (#89): a quoted-macro
  `BijectionIso` between a kyo `Record` and a Scala 3 NamedTuple OR case class, with no arity
  ceiling (TupleXXL-backed above 22 fields), and per-field `GetReplaceLens`es via kyo's
  `Fields.Have` evidence. Requires kyo `1.0.0-RC6` (string-keyed Records).
- **`eo.kyo.schema` — optional kyo-schema bridge** (#89): kyo-schema is an `Optional`
  dependency (avro/circe pattern — add it yourself). Three seams: the **Focus bridge** maps
  kyo-schema's mode lattice onto eo carriers (`Focus.Id` → Lens, `Maybe` → Optional, `Chunk` →
  Traversal); the **codec byte faces** `Schema[A].prism[C]` / `stringPrism[C]` are Prisms
  between encoded payloads and `A` under any kyo codec (json, msgpack, protobuf, …); and
  **`StructureValues`** ports the circe module's playbook to the untyped `Structure.Value`
  tree — one constructor prism per case, sibling-preserving `field` / `at` / `key` navigation,
  an `each` traversal, `Plated[Value]` whole-document rewrites, `variant(name)` sum navigation
  (matches both the declared `VariantCase` spelling and the wrapper-record encoding RC6
  actually emits — getkyo/kyo#1860), and `Schema[A].valuePrism`, the typed ↔ untyped face.

### Changed

- **`cats-eo-kyo` now requires JDK 25** (#89): kyo `1.0.0-RC5+` ships Java-25-only bytecode.
  The module drops out of the root aggregate on older JVMs; the rest of eo keeps its JDK 17
  floor. CI tests on 17, 21, and 25 (25 is the primary lane).
- **`resultOptic` rebuilt on `Result.foldError`** (#89): the success prism for `Result[E, A]`
  folds failures AND panics into the miss arm directly — no `Maybe` → `Option` hop.

### Fixed

- **Docs-site kindlings derivation timeouts** (#90): mdoc's fence compiler never receives
  `-Xmacro-settings` from sbt properties; the budget now routes through mdoc's own
  `--scalac-options` channel, and heavy declared derivations live in compiled sample sources.
  The docs build drops from minutes (flaky) to ~30s (reliable).

## [0.14.0] - 2026-07-29

### Added

- **`AvroJsoniter` — structural Avro ↔ JSON-bytes bridge, no circe** (#85): the AST-free
  sibling of `AvroJson` in `eo.avro.jsoniter`. Same structural walk and rendering conventions,
  rendered straight to UTF-8 JSON bytes through jsoniter-scala's `JsonWriter` — no JSON AST or
  typed value on the render path. Mirrors the full prism family (`valuePrism` / `bytesPrism` /
  `recordPrism` / `record`) plus a strict schema-directed streaming parse for the reverse
  direction.
- **`.json` / `.avro` cursor faces on both bridges** (#85, #86): drill with the ordinary
  `AvroPrism` cursor sugar and flip the document into JSON at the end (`.json` — whole-doc
  reads/writes land in `JsoniterBytes` or `io.circe.Json`), or drill a JSON document with the
  `JsoniterPrism` / `JsonPrism` sugar and convert the **focus** to Avro binary (`.avro`).
  `AvroJsoniter.render[A]` / `AvroJson.render[A]` are the focus-as-standalone-JSON read
  terminals. New dependency-free seams underneath: `JsoniterPrism.raw` and `JsonPrism.raw`
  re-focus any drilled prism on its raw encoded slice.
- **`cats-eo-zio` + `cats-eo-kyo` DI integration modules** (#84): environment slot lenses
  (`ZEnvironment` / `TypeMap`), layer projection through `CanGet` (`focusLayer` /
  `Layer.focus`), `Ref` / `Var` focus ops as one atomic `CanModify` pass, and opt-in capability
  givens so `Exit` / `Maybe` / `Result` subjects satisfy generic capability demands. The ZIO
  slot lens measures cheaper than hand-written access on every gc-profiled row.

### Changed

- `cats-eo-avro` now takes `cats-eo-circe` and `cats-eo-jsoniter` as `Optional` dependencies
  (the faces name `JsonPrism` / `JsoniterPrism`); `cats-eo-jsoniter`'s avro back-reference is
  gone in every scope. `AvroBytes` is hoisted to the `eo.avro` package object and used across
  the bridges.

## [0.13.0] - 2026-07-23

### Added

- **Fused `Traversal` composition**: same-carrier `Traversal.andThen(Traversal)` and the
  `Traversal.andThen(Lens)` overloads (plus their Lens-family duals) now return the concrete
  `Traversal` class via the named `ComposedTraversal` / `TraverseTraversal` classes, so a
  composed chain keeps the fused inline `modify` / `replace` members and per-site monomorphic
  `to` / `from` dispatch.
- **Streaming leaf folds**: `Traversal.foldMap` is an overridable member the leaf constructors
  (`pEach`, `selfChildren`) override with folds that never build the focus vector; member twins
  `headOption` / `length` / `exists` ride the same path. Composed folds deliberately keep the
  materialize-then-fold walk — streamed variants measured worse in every regime that matters.
- **`PSVec.from` universal constructors**: one `from` for `IterableOnce` (PSVec identity
  pass-through, `ArraySeq.ofRef` zero-copy alias, structural `List` fast path), an `Array`
  overload (one `Array.copyAs` defensive copy), and a `Foldable` overload; replaces
  `fromIterable`. `PSVec` now extends `IterableOnce` (`iterator` / `knownSize`).

### Changed

- **BREAKING vs 0.12.x**: `Affine` is covariant in its focus and `Affine.Miss` drops its phantom
  `B` type parameter entirely (`Miss[A] <: Affine[A, Nothing]`) — retyping a miss across a focus
  change is now a compiler-verified upcast and the `widenB` cast helper is deleted.
  `PSVec.fromIterable` is removed (use `from`), `toAnyRefArray` is renamed `toAnyArray`, and the
  internal erased storage currency is `Array[Any]` end-to-end.

### Fixed

- **POMs always carry `<scm>`** (#72): `scmInfo` is pinned explicitly instead of derived from
  the CI environment, so every published artifact keeps the section Scaladex needs regardless
  of where it is built.

### Performance

- **circe path writes allocate less than 0.12** (`-prof gc`, size=8): fused walk + rebuild in
  `JsonWalk` deletes the parents vector entirely (`eoStreet` 2 968 → 2 720 B/op,
  `eoNames` 11 216 → 10 944), on top of removing its casts and the walk/rebuild correlation
  invariant.
- **`mfAssocPSVec.composeTo` now inlines**: the 432-byte monolith sat past C2's 325-byte
  hot-inline ceiling on every release since the kernel landed; split into a 123-byte dispatcher
  plus per-branch bodies, all under the ceiling.
- **Small-container traversal modify**: `TraversalBench.eoModify` size=8 688 → 608 B/op via the
  `PSVec.from` List fast path; jsoniter depth-3 reads 152 → 128 B/op via the single-outer
  zero-copy composition branch.

## [0.12.0] - 2026-07-21

### Fixed

- **avro union resolution for enum / fixed / bytes leaves**: `AvroWalk`'s union-branch
  resolution only knew records and unwrapped primitives, so a `union` alternative holding a
  `GenericEnumSymbol`, `GenericFixed`, or generic-decoded `bytes` (`ByteBuffer`) ALWAYS failed
  with `UnionResolutionFailed` even when the branch matched. Named leaves now resolve by their
  schema's full name; `ByteBuffer` resolves the `"bytes"` branch.
- **`AvroFailure.BadEnumSymbol` is now reachable**: union-branch resolution validates the
  runtime enum symbol against the schema's declared set (`EnumSymbol` doesn't validate at
  construction), refusing corrupt hand-built payloads with the symbol + declared set instead of
  passing the leaf downstream. Previously the case was never constructed anywhere.

### Changed

- **BREAKING (binary) vs 0.11.x**: core `Traversal` constructors and
  `Optional.readOnly` / `selectReadOnly` return types narrowed from `Optic[...]` to the concrete
  `Traversal` class / `PickFold` — the same narrowing move 0.11 made for the jsoniter cursors.
  Source-breaking: the `type AffineFold` alias is removed.
- **`Traversal.two` / `three` / `four` are macro-generated `inline def`s**: one
  `TraversalArityMacro` generator replaces the three hand-written tabulations. Expansion happens
  per call site (monomorphic `to`/`from`, literal selector/reverse lambdas beta-reduced in);
  the methods can no longer be eta-expanded.
- `AvroCodec.decodeResolvedRecord` / `decodeResolvedValue` gained a
  `threadLocalStorage: Boolean = true` parameter (binary-breaking descriptor change);
  `ConfluentWire`'s private line-for-line copies of the same decode are gone.

### Removed

Repo-wide over-engineering audit — dead or speculative surface with zero call sites, all cuts
grep-verified and the one perf-relevant cut B/op-verified:

- core: `Affine.apply` (legacy Either constructor), the `.affine` extension, and
  `Affine.ofLeft` / `ofRight` — construct `Affine.Miss` / `Affine.Hit` directly.
- circe: the `JsonFieldsPrism` / `JsonFieldsTraversal` compatibility aliases (they were
  `JsonPrism` / `JsonTraversal` since the JsonFocus unification).
- circe + avro: the dead `OnMissingField.Lenient` walk policy (no main-code caller); walks are
  strict, full stop.
- avro: unreachable `AvroFocus.navigateRaw` / `decodeFrom` seam.
- generics: delegate-only macro entry hops (`LensMacro.deriveMulti`, `PrismMacro.derive`,
  `PlateMacro.derive`) — the package-object inline defs splice the `*Impl` methods directly.
- jsoniter: `fromSteps` factories privatized (no external callers).
- schemes: the dedicated `unfoldFold` engine trio — `hylo` routes through the one `Coalg`
  engine; measured B/op-identical on `SchemesBench.eoHylo` (the per-node tuple + closure is
  escape-analysis-elided).

### Added

- **Cookbook — "Re-use an optic across representations"**: `Optic.outerProfunctor` /
  `innerProfunctor` documented as the re-aiming seam (UTC ↔ wall-clock foci via inner `dimap`,
  domain record ↔ wire tuple via outer `dimap`), with the fused-overload erasure caveat.
- **`generics.MacroSelectors.fieldsSelectorNT` / `caseFieldType`**: the shared validation +
  SELECTOR-order NamedTuple synthesis backbone behind the avro / circe `.fields` macros and all
  three modules' Dynamic sugar (~130 duplicated lines collapsed into the module each already
  depended on).
- **`sbt unusedCode` wired into quality.yml**: xuwei-k's `WarnUnusedCode` scan (unused PUBLIC
  classes/objects/methods) now runs as a non-gating report on every release tag.

### Infrastructure

- MiMa setup and the per-minor breaking-change history moved into `mima.sbt`.
- The generated per-push `clean.yml` artifact-deletion job is disabled
  (`githubWorkflowIncludeClean := false`) — report workflows set explicit `retention-days`.
- Three dead test files deleted; QA report generator de-duplicated (identity module map,
  hand-rolled tally → `collections.Counter`).

## [0.11.0] - 2026-07-20

### Added

- **jsoniter typed cursors** (#79, #80):
  - **`JsoniterPrism[A]`** — root `Prism[Array[Byte], A]`: whole-document decode via the codec,
    `reverseGet` via `writeToArray`. String paths move to `JsoniterPrism.fromPath[A]("$...")`.
  - **Compile-time field drilling**: `.field(_.x)` / `.at(i)` / `.each` and Dynamic sugar
    (`JsoniterPrism[Person].address.street`), checked against the case-class schema; drilled
    cursors are identical to their JSONPath twins. jsoniter now depends on `cats-eo-generics`.
  - **Capability seam**: a `JsoniterPrism` given serves derived `CanGetOption` / `CanModify`
    evidence for `T = Array[Byte]`.
  - **Docs**: optics-as-evidence migration recipe (JsonCodecMaker model → byte holder +
    leaf-codec prisms), capability-consumption examples, layer-on-codec vs replace-the-model
    guidance.

### Changed

- **BREAKING (binary) vs 0.10.x**: `JsoniterPrism` / `JsoniterTraversal` factory return types
  narrowed from `Optic[...]` to the new concrete classes (hence 0.11).

## [0.10.0] - 2026-07-16

### Removed

- **Public-surface pruning in `cats-eo-avro` — duplicate ways to do the same thing** (0.10, with
  the binary-compat bump already paid by this release):
  - `ConfluentWire.resolvingRecord` — unused; for a known writer schema, compose `strip` +
    `AvroCodec.decodeResolvedRecord` (its per-message twin `recordReader` remains).
  - `AvroCodec#decodeUnsafe` — unused throw-on-failure convenience; use
    `decodeEither(x).fold(throw _, identity)`.
  - The `AvroFieldsPrism` / `AvroFieldsTraversal` compatibility type aliases — they were
    `= AvroPrism[A]` / `= AvroTraversal[A]`; use the real names.

### Changed

- **Decode-path allocation reuse in `AvroCodec` (perf, decode output unchanged).** The binary
  decode helpers now reuse a per-thread `GenericDatumReader` per distinct `(writer, reader)`
  schema pair and a per-thread `BinaryDecoder` (decoding straight from the byte array), instead of
  allocating both per call — the top allocators on per-record consume paths like
  `ConfluentWire.recordReader`. Records are still fresh datums (no `Utf8`/bytes aliasing).
  `AvroCodec`'s decode helpers keep their existing signatures; the opt-out is set at optic
  construction — `threadLocalStorage = false`, a new defaulted parameter on the `ConfluentWire`
  decode constructors (`resolving`, `resolvingBytes`, `reader`, `recordReader`), captured as a
  field of the built optic / reader.
- **Single binary read/write path in `cats-eo-avro`.** Every binary Avro decode now funnels
  through one internal engine on the byte cursor — `AvroBinaryCursor`'s typed `DatumReaders[D]`
  caches (`records` / `leaves`, so no unchecked datum narrowing anywhere) — and every binary
  encode through its `writeDatum`: the `AvroCodec` root-payload helpers, the prism/traversal slice
  decodes, and `AvroJson`'s circe-bridge parses — which previously each carried their own
  reader/decoder incantation with ad-hoc reuse policies. The slice and circe paths inherit the
  per-thread reader/decoder reuse, and `AvroJson` no longer holds a single `GenericDatumReader` in
  a closure shared across every thread using the optic. `AvroCodec` carries no reuse machinery or
  internal seams — its helpers are plain failure-wrapped adapters over the cursor.

## [0.9.0] - 2026-07-14

### Added

- **Produce-side gated / resolving graft — `ConfluentWire.graftGated` / `graftResolving`** (#75,
  #76). The write twins of the consume-side gate/translate surface: splice a stored,
  Confluent-framed fragment into an outgoing encode at a prism focus, with the frame strip +
  registry resolve + parsing-canonical-form fingerprint gate + union-branch-index synthesis +
  per-writer-id cache all contained inside the combinator. The caller composes the prism from
  plain Scala types (`codecPrism[Conversion].field(_.clickInfo).union[ClickInfo]`) and supplies the
  registry hook — no frame math or `AvroFailure` juggling leaks into caller code. `graftGated`
  refuses drift with distinct causes to meter (`SchemaMismatch` permanent-structural vs
  `SchemaResolutionFailed` transient); `graftResolving` absorbs compatible drift by resolve-decoding
  writer → focus schema and re-encoding, so a compatible-but-not-identical fragment grafts as
  correct bytes rather than the silent garbage a raw byte splice would produce. Lookup failures are
  never cached.

### Changed

- **BREAKING: `AvroPrism.graftBytes` and `AvroPrism.sliceBytes` now return `Either[AvroFailure, …]`**
  instead of `Ior[Chain[AvroFailure], …]`. Both locate a single span and yield exactly one failure
  — never a `Both`, and the `Chain` was always length 1 — so the `Ior` / `Chain` wrapper was
  ceremony. Call sites that pattern-matched `Ior.Right` / `Ior.Left` move to `Right` / `Left`. The
  `IndexedRecord`-carried `.record` face keeps its genuinely-accumulating `Ior` diagnostic surface
  unchanged.

## [0.8.2] - 2026-07-13

### Added

- **`eo.avro.vulcan.AvroVulcan` — bridge a `vulcan.Codec[A]` into an `AvroCodec[A]`** (#73). A new
  sub-package of `cats-eo-avro` on the `AvroJson`/circe pattern: vulcan is an `Optional`
  dependency (the API surface *names* `vulcan.Codec`, so callers already depend on vulcan
  directly), and `import dev.constructive.eo.avro.vulcan.given` makes every in-scope vulcan codec
  usable wherever eo demands `AvroCodec[A]` evidence — `codecPrism`, `AvroPrism.field` /
  `widenPath*`, `AvroTraversal`, the `AvroJson` diagonals. Error mapping: the schema resolves once
  at construction and fails fast if invalid; encode errors throw (eo's `encode` is total — an
  encode failure under a matching schema is a codec-definition bug); decode errors surface as
  `Left` via vulcan's own `AvroError.throwable`. Kills both downstream patterns from #73: the
  per-bench hand-rolled adapter and the throw-stub codecs fabricated for navigation-only prisms.

## [0.8.1] - 2026-07-11

### Added

- **`MendTearPrism.tearFrom` / `mendFrom` (core).** The input-side mapping pair on the concrete
  prism: `tearFrom(f: S1 => S)` pre-composes the tear's source, `mendFrom(g: B1 => B)` pre-composes
  the mend's focus; `T` and `A` stay fixed. Unlike `Optic.outerProfunctor` / `innerProfunctor`,
  whose `dimap` erases to an anonymous `Optic`, both return the concrete `MendTearPrism` and so
  keep the fused-compose overloads and capability surface.
- **`AvroJson.valuePrism[A]` — the fundamental codec diagonal.** A
  `MendTearPrism[Any, Json, A, Any]`: the tear runs the codec's decode on an Avro generic runtime
  value, and a decode miss surrenders the *structural Json view* of the value (never the raw
  input), so a payload that is valid Avro but not a valid `A` still lands somewhere inspectable;
  the mend renders any generic value back as `Json`. Every other diagonal is this prism with its
  inputs pre-composed via `tearFrom` / `mendFrom`:
  - `pPrism[A]: MendTearPrism[Array[Byte], Json, A, IndexedRecord]` — tear payload bytes into a
    typed `A`, mend a generic record out as `Json`;
  - `bytesPrism[A]: MendTearPrism[Array[Byte], Json, A, A]` — typed both ways, so
    `modify(f: A => A): Array[Byte] => Json` works in one hop; plus a `bytesPrism[A](writer)`
    overload that Avro-resolves a drifted (compatible) writer schema before the decode;
  - `recordPrism[A]: MendTearPrism[IndexedRecord, Json, A, A]` — for streams already resolved to
    generic records (e.g. `ConfluentWire.recordReader` output);
  - `pRecord(schema): MendTearPrism[Array[Byte], Json, IndexedRecord, IndexedRecord]` — untyped
    and codec-free (a trivial per-schema `AvroCodec[IndexedRecord]` reuses the typed family);
    effectively `bytesToJson` upgraded to a writable prism.

### Removed

- **`AvroJson.codecPrism[A]: Prism[Json, A]`** — superseded by the `valuePrism` family the same
  day it shipped. The `Json`-sourced typed parse it provided is the one diagonal the family cannot
  express lawfully (a poly miss needs a *total* `S => T`, and `Json` renders into nothing totally),
  and its two halves survive: the strict schema-guided parse via `AvroJson.record(schema)` +
  `AvroCodec`, the render via `valuePrism`'s mend. Binary-breaking, shipped in a patch release
  deliberately: 0.8.0 was cut earlier the same day and MiMa remains disabled build-wide.

## [0.8.0] - 2026-07-11

### Added

- **`ConfluentWire.resolvingBytes` — the framed → framed drift-translating diagonal.**
  The Confluent surface had every corner except one: a `Array[Byte] => Either[AvroFailure,
  Array[Byte]]` that does per-message writer-schema resolution (like `recordReader` / `confluent`)
  AND *translates* writer→reader drift (like `resolvingRecord` — Avro's `ResolvingDecoder`, never
  the `resolve` fingerprint gate), handing back reader-layout framed bytes rather than a typed `A`
  or an `F[A]`. Per payload: strip the header, look the writer schema up by id, resolve-decode the
  body writer→reader, re-encode under `readerSchema` and re-frame under `frameId`. Because the
  output is reader-layout, it is stable across writer-schema evolution within a reader generation —
  the property the gating `resolve` (which refuses drift with `SchemaMismatch`) cannot give. A
  factory in the `confluent` mould (compute once at construction, cheap per call): the returned
  function closes over a `ConcurrentHashMap` keyed by writer id, so `schemaById` is consulted once
  per distinct writer id and every later payload under a seen id reuses the cached bridge. Failures
  are `Left` per the existing taxonomy — `NotConfluentFramed` (bad/`null` frame),
  `SchemaResolutionFailed` (the hook threw), `ResolveFailed` / `EncodeFailed`.
- **`eo.avro.circe.AvroJson` — structural Avro ↔ circe bridge, a lawful `Prism`.** A new
  sub-package of `cats-eo-avro` bridging Avro's generic value model and `io.circe.Json` with no
  typed case class in the middle. `AvroJson.record(schema): Prism[Json, IndexedRecord]` is the
  bidirectional entry point — and `AvroJson.codecPrism[A]: Prism[Json, A]` its typed counterpart
  (schema off the `AvroCodec`, no `IndexedRecord` at the call site; decode failure is the same
  prism miss): `reverseGet` is the total structural walk (record → object in
  schema-declaration order, map → object, list → array, `Utf8`/`CharSequence` → string, int/long →
  `fromLong`, double/float → `fromDoubleOrNull`/`fromFloatOrNull`, enum → string,
  `ByteBuffer`/`GenericFixed` → array of signed byte ints, resolved `null` branch → `Json.Null`);
  `getOption` is the strict schema-guided inverse (exact field cover — no extras, no defaults;
  `toInt`/`toLong` integrality and range; enum symbols and fixed lengths checked; unions
  first-branch-that-parses, `Json.Null` only ever matching a `null` branch), so the two prism
  round-trip laws hold (property-pinned). Also `avroToJson(record): Json` directly and the
  `bytesToJson(schema): Getter[Array[Byte], Json]` read optic (parse-to-record fused with the walk
  via `Getter.andThen`). Logical types and encoder-specific string-transforms are explicit
  non-goals (the bridge sees only the runtime value). circe rides on `cats-eo-avro` as an
  `Optional` dependency: it never reaches downstream classpaths transitively, and any caller of
  this sub-package already depends on circe directly — its API surface *names* `io.circe.Json`.

### Changed

- **`ConfluentWire.reader` / `recordReader` are strict on the frame.** A payload that does not
  parse as a Confluent frame now raises `AvroFailureException(NotConfluentFramed)` in `F` instead
  of silently falling back to a direct decode under the codec's schema — the fallback could
  accidentally succeed on corrupt bytes and yield garbage. Consumers of topics with mixed framed /
  unframed producers opt into their own fallback by catching that failure and decoding directly
  (`AvroCodec.decodeValue[A]` / `AvroCodec.decodeRecord`). Behavioural break for anyone relying on
  the auto-detect; correctness over convenience.

### Fixed

- **`ConfluentWire.strip(null)` is a defined failure, not an NPE.** A `null` payload (a Kafka
  tombstone or a mis-produced record) previously dereferenced `bytes.length` and threw
  `NullPointerException` out of the header strip; it now returns
  `Left(AvroFailure.NotConfluentFramed(...))` like any other malformed frame, so a downstream
  consumer rejects it diagnosably. `strip`'s parameter widens to `Array[Byte] | Null` (source- and
  binary-compatible under the module's `-Yexplicit-nulls`).

## [0.7.0] - 2026-07-09

### Added

- **Capability traits at `dev.constructive.eo`** — `CanGet`, `CanGetOption`,
  `CanReverseGet`, `CanModifyP`/`CanModify`, `CanFold`, `CanPutP`/`CanPut`,
  `CanModifyFP`/`CanModifyF`, `CanModifyAP`/`CanModifyA`, `CanPlace`,
  `CanTransform`: the carrier-free consuming surface of an optic, usable as
  `using` evidence (`def adjustTimes[T](using cm: CanModify[T, Instant])`).
  Concrete optic classes implement their capabilities directly (hot path);
  a derived given per companion serves optics bound at the generic
  `Optic[…, F]` type. `CanFold.foci` is the carrier-free counterpart of the
  `all` extension. See the new [Capabilities](https://eo.constructive.dev/capabilities.html)
  page and `CapsBench` (capability call ≈ direct call on CI).
- **Fused `SplitCombineLens.andThen(SplitCombineLens)`** — macro-derived lens
  chains (`lens[Person](_.address).andThen(lens[Address](_.street))`) now
  compose into a concrete class, keeping the fused read/write paths and the
  capability mixins instead of falling back to an anonymous `Optic`.

### Changed

- **Binary-breaking (recompile required):** stored-function `val`s whose names
  collide with capability kernels became private constructor params + methods:
  `Getter.get`, `GetReplaceLens.get`, `SplitCombineLens.get`,
  `BijectionIso.get`/`reverseGet`, `Review.reverseGet`;
  `GetReplaceLens.replace` went niladic → unary. Source-compatible via
  auto-eta (`xs.map(g.get)` still compiles), but jars compiled against
  ≤ 0.6.x fail at runtime against 0.7.0 core — the `inline` fused `andThen`s
  spliced the old accessors into caller bytecode. Recompile downstream.

### Added

- **`Getter`s now compose with `Getter`s via `andThen`.** `g1.andThen(g2)` reads
  `s => g2.get(g1.get(s))` and yields a `Getter`, matching how `Iso` / `Lens`
  compose through their fused subclasses. `Getter.apply` now returns a concrete
  `DirectGetter` carrying the fused `andThen` (previously a bare anonymous `Optic`
  with no `andThen`, forcing callers to hand-nest `get` calls). As part of this,
  a `Getter`'s back-focus slot is now `Unit` (`Optic[S, Unit, A, Unit, Direct]`,
  was `Optic[S, Unit, A, A, Direct]`) — making the read-only-ness explicit in the
  type and lining the inner `T` up with the outer `B` for composition. Pre-1.0,
  no published baseline, so no MiMa break; external code that ascribed the full
  `Optic[S, Unit, A, A, Direct]` type updates the final type argument to `Unit`.

- **`Plated` — recursive self-traversal + recursion combinators.** A new
  `optics.Plated[S]` (the cats-eo analogue of Haskell `lens`'s `Plated`) whose
  `plate` is a `Traversal[S, S]` over the immediate same-typed children of a
  recursive ADT, plus stack-safe combinators `transform` (bottom-up rewrite),
  `rewrite` (Option-rule fixpoint), `children`, and `universe`. The headline is
  `Plated.everywhere` — `transform` in *composable optic* form: a `Setter` whose
  `modify` is the recursive `transform`, so `everywhere.andThen(prism).andThen(lens).modify(f)`
  applies `f` at the focus *at every depth* (e.g. uppercase every variable in an
  expression tree). It reuses the existing `SetterF` carrier and `Morph`/`Composer`
  bridges — no new carrier — so it composes with any inner optic (Lens / Prism /
  Optional / …) as the outer of `.andThen`. All are stack-safe on deep trees —
  `transform` recurses on the call stack while shallow and falls back to a
  heap-stack machine past a depth bound, `universe` / `children` use a worklist,
  `rewrite` a `cats.Eval` trampoline.
  Build one with `Plated.fromChildren`, derive it with `generics.plate[S]`
  (focuses every exact-`S`-typed field across all cases; enums, sealed
  hierarchies, recursive case classes), or call the combinators directly on any
  self-traversal optic via the `.transformAll` / `.universeOf` extensions. New
  `Traversal.selfChildren` constructor builds the underlying `MultiFocus[PSVec]`
  self-traversal from an explicit children view. The carrier is PSVec-native end
  to end — `fromChildrenVec` / `generics.plate[S]` speak the `MultiFocus[PSVec]`
  focus vector directly, with a `List`-shaped `fromChildren` kept as a
  hand-writing convenience — so neither path pays a `List ↔ PSVec` round-trip.
  `universe` reads children straight off the carrier (no `List` per node) and
  `transform` is hybrid — a direct call-stack recursion while shallow, a
  heap-stack machine past a depth bound (via `childrenVec` / `rebuild`, no
  `to`/`from` tuple per node; leaves applied in place) instead of an `Eval`
  trampoline; both stay stack-safe (deep + 100k trees) while running
  within ~2–3× of a hand-written recursive visitor and ahead of Monocle's
  `Plated` (which is not stack-safe). See the
  [benchmarks](https://github.com/Constructive-Programming/eo/blob/main/site/docs/benchmarks.md).
- **Universal `Plated` instances for the JSON and Avro carriers.**
  `dev.constructive.eo.circe.platedJson` makes `io.circe.Json` a recursive
  self-traversal (children = an array's elements / an object's field values), so
  `transform` / `rewrite` / `universe` walk a whole document — redact every
  field at any depth, rewrite every string, rename keys throughout — no decode.
  `dev.constructive.eo.avro.platedAvro` is the Avro mirror over `IndexedRecord`
  (children = directly-record-valued fields; records nested inside array / map /
  union fields are leftover skeleton in this version).

### Changed

- **Optic composition is `inline` at the fused composers — deep chains no longer
  hit the JIT's recursive-inline cap.** The same-carrier fused `andThen` on
  `DirectGetter` / `GetReplaceLens` / `BijectionIso` / `SetterOptic` /
  `MendTearPrism` / `PickMendPrism` / `Optional` is now `inline`. A plain `def`
  compiled the composer's `s => inner.get(get(s))` lambda once, so a depth-N
  runtime chain reused that single bytecode and HotSpot's C2 treated the cascade
  as recursion — capping inlining at `MaxRecursiveInlineLevel` and leaving the deep
  tail as virtual `Function1.apply`. `inline` splices a *distinct* lambda per
  compose site (distinct synthetic methods per level), so the chain inlines fully
  with no JVM flag — the effect Monocle gets from a fresh anonymous class per
  compose. CI (`-f 3 -wi 3 -i 5`) at depth 6: Getter 27.2→11.8 ns, Setter 44→26 ns,
  Optional `modify` 139→94 ns — EO now **1.3–2.3× faster** than the equivalent
  Monocle composition (was 1.3–2.8× slower). Terminal mixed-carrier overloads
  (`Lens→Optional` etc.) fire once per chain and stay plain `def`. Behaviour
  identical; pre-1.0, no MiMa baseline.

- **circe JSON array-write traversal now matches hand-written AST surgery.**
  `JsonWalk.walkPath` / `rebuildPath` (the per-element backbone of `JsonTraversal`
  writes) converted the immutable `path: Array[PathStep]` to a `Vector` /
  `IndexedSeq` and ran an `Either`-monad `foldLeftM` / `zip` + `foldRight` on every
  call — i.e. once per array element. Rewritten as manual index loops
  (behaviour-identical). `OrderCirceBench` `lines[*].name` write (CI, `-f 3 -wi 3
  -i 5`) at 512 elements: 868→655 KB/op allocation (−25%, now 1.07× the hand-rolled
  `direct` `JsonObject` surgery, was 1.42×) and 277→249 µs (now on par with the
  `direct` / `hcursor` hand forms and faster than decode→Monocle→encode). Helps
  every JSON optic op, not just traversals.

- **`Setter` composition is now allocation-free per hop (fused `andThen`).**
  `Setter.apply` returns a concrete `SetterOptic` that stores its writer directly
  and overloads `andThen(SetterOptic)` to compose writers outright
  (`s1.andThen(s2).modify(f) == s1.modify(s2.modify(f))`), building the chain once
  at compose time — the same fused-subclass shape as `Lens` / `Iso` / `Getter`.
  Previously two `Setter`s composed only through the generic
  `AssociativeFunctor[SetterF]`, which allocated a fresh `SetterF` per hop at
  *modify* time. `SetterBench` (CI, `-f 3 -wi 3 -i 5`) allocation goes from ~2.8×
  Monocle at depth to parity: depth-3 368→168 B/op, depth-6 800→288 B/op (==
  Monocle). The fused composer is also `inline` (see the composition entry above),
  which removes the dispatch overhead too — net, Setter composition is now *faster*
  than Monocle at depth (depth-6 26 vs 60 ns). Cross-carrier composition
  (`lens.andThen(setter)` via
  `Morph[Tuple2, SetterF]`) still routes through `assocSetterF`. Pre-1.0, no MiMa
  baseline; `Setter.apply`'s return type widened from `Optic[…, SetterF]` to the
  subtype `SetterOptic[…]` (source-compatible).

- **Carrier typeclass methods take named parameters (were point-free / curried).**
  `Accessor.get`, `ReverseAccessor.reverseGet`, `ForgetfulFold.foldMap`, and
  `ForgetfulTraverse.traverse` were declared with zero value parameters, returning
  a curried `Function1` / `PolyFunction` chain (e.g. `foldMap[X,A,M]: (A => M) =>
  F[X,A] => M`). They now take their arguments directly (`foldMap[X,A,M](f, fa)`),
  matching the already-flat `ForgetfulFunctor.map` and simplifying the dispatch
  the JIT sees. Behaviour-identical and allocation-neutral (the intermediate
  closures were already eliminated by `inline` + escape analysis); source-breaking
  only for code that *implements* a custom carrier or calls these SPI methods
  directly — update the overrides/calls to the named-parameter arity. Pre-1.0, no
  MiMa baseline.

- **`Direct` is now an `opaque type`, not a transparent alias.** `Direct[X, A]`
  was `type Direct[X, A] = A`, which the compiler dealiased to `A` during implicit
  search — so `object Direct`'s givens (`Accessor[Direct]`, `AssociativeFunctor
  [Direct, …]`, …) were *not* in the implicit scope of a bare `A`, and same-carrier
  composition (`iso.andThen(iso)` via the generic path, `getter.andThen(getter)`)
  couldn't summon them. `opaque type Direct[X, A] = A` makes `Direct` a distinct
  type whose companion *is* in scope, so those givens resolve with no import and
  the generic `andThen` works for `Direct`-carrier optics. It still erases to `A`
  (zero runtime cost); `Direct.apply` (wrap) / `.value` (unwrap) are
  `transparent inline` identities that compile away entirely, and exist only so
  construction sites outside `object Direct` satisfy the type.
  `Forget[F]` is decoupled from `Direct` (now `[X, A] =>> F[A]` directly, the same
  type it always was) so the Fold/Forget machinery is unaffected. No behaviour
  change; pre-1.0, no MiMa baseline.

- **Identity carrier renamed `Forgetful` → `Direct`.** The carrier behind `Iso`
  and `Getter` (`type Direct[X, A] = A`) now reads as what it does — direct
  function application, no leftover — rather than naming the category-theory
  mechanism. The `Forgetful*` typeclasses (`ForgetfulFunctor`, `ForgetfulFold`,
  `ForgetfulTraverse`, `ForgetfulApplicative`) keep their names, and the
  scaladoc still notes `Direct` *is* the forgetful functor. Mechanical rename
  for any external code: `Optic[…, Forgetful]` → `Optic[…, Direct]`,
  `import …data.Forgetful.given` → `…data.Direct.given`. Pre-1.0 / no published
  baseline (`tlMimaPreviousVersions` is empty), so no MiMa break.

### Added

- **`getOption` for `Either`-carrier optics.** Previously `getOption` was
  defined only for the `Affine` carrier (`Optional` / `AffineFold`). A `Prism`
  surfaced as the bare `Optic[S, T, A, B, Either]` — e.g. a derived
  `generics.prism`, whose static type is the base `Optic`, not the concrete
  `Prism` subclass — had no `getOption`. An `Either`-carrier overload now fills
  that gap (`@targetName`-disambiguated; the concrete `Prism`'s own member still
  wins at its static type), so a read on a derived prism reads through the same
  `getOption` call as everything else.

### Changed

- **Internal carrier unification — `AlgLens[F]` + `Kaleidoscope` collapse
  into `MultiFocus[F]`.** The two pre-0.1.0 carriers had identical
  `(X, F[A])` value shapes and only differed in their encoding (parameter
  vs path-dependent F; cats-`Functor` vs project-local `Reflector`).
  `MultiFocus[F][X, A] = (X, F[A])` is now the single home for
  classifier-shaped optics + aggregation universals. The
  `Reflector[F]` typeclass is deleted. The K3 `collectViaReflect` law is
  replaced by a carrier-wide `collectViaMap` (Functor-broadcast); the
  `Reflector[List]` cartesian-singleton story survives at the call site as
  the `MultiFocus[List].collectList` extension. Pre-0.1.0 — no published
  artifact to break, but the rename is mechanical for any external code
  on the spike branch (`AlgLens[F]` → `MultiFocus[F]`, `Kaleidoscope` →
  `MultiFocus[F]`, `kal.collect[F, B](agg)` → `mf.collectMap[B](agg)` or
  `mf.collectList(agg)`).

## [0.1.0] - 2026-04-25

### Added

- First public release.
- Full discipline-checked law coverage for every public optic (Iso,
  Lens, Prism, Optional, AffineFold, Getter, Setter, Fold, Traversal,
  Grate, AlgLens[F], Kaleidoscope) and every shipped carrier (Affine,
  SetterF, Vect / PSVec, PowerSeries, FixedTraversal[N], AlgLens[F],
  Grate, Kaleidoscope).
- mdoc-verified docs site with optic-family taxonomy, composition
  lattice, and Ior failure-flow Mermaid diagrams.
- Benchmarks vs. Monocle for Lens / Prism / Iso / Traversal / Fold /
  Getter / Optional / Setter; EO-only benches for PowerSeries / Grate /
  AlgLens / Kaleidoscope.
- circe integration — `JsonPrism` / `JsonTraversal` / `JsonFieldsPrism`
  / `JsonFieldsTraversal` with **observable-by-default** failure
  surface (`Ior` — see plan 005 in `docs/plans/`).
- Avro integration (`cats-eo-avro`) — `AvroPrism` / `AvroTraversal` /
  `AvroFieldsPrism` / `AvroFieldsTraversal` with the same Ior surface,
  plus `.union[Branch]` for schema unions (Option, sealed traits,
  Scala 3 enums) and a triple-input shape
  (`IndexedRecord | Array[Byte] | String`) covering parsed records,
  binary wire payloads, and Avro JSON wire format. Codec backend is
  [kindlings-avro-derivation](https://github.com/MateuszKubuszok/kindlings)
  (auto-derived `AvroEncoder` / `AvroDecoder` / `AvroSchemaFor`,
  combined into one project-internal `AvroCodec[A]`). Hot-path walks
  beat the kindlings-codec round-trip baseline by 3-7&times; on the
  shipped JMH benches.
- `lens` / `prism` Scala 3 macros via [Hearth](https://github.com/MateuszKubuszok/hearth):
  multi-field NamedTuple focus and full-cover Iso upgrade.
- Sonatype Central Portal publishing via `sbt-typelevel-ci-release`.

### Changed

- Pre-`1.0`, the public surface is refined as we learn from real
  users. Each non-bugfix release will list breaking changes here.
  `0.1.0` is the first publish, so there is no prior surface to break.

### Fixed

- N/A for the first release.

### Known issues

- circe walk-and-rebuild duplication (~1200 LoC) — flagged in
  [`docs/research/2026-04-23-code-quality-review.md`](docs/research/2026-04-23-code-quality-review.md)
  §F1 as a `0.1.1` refactor target. The user-facing surface should not
  change; the cleanup is internal.

### Composition coverage

The full composition matrix scoreboard is **96 N / 90 M / 39 U / 0 ?**
across 225 cells (196 Optic&times;Optic + 28 standalone borders + 1
JsonTraversal&times;Review corner). See:

- The "Composition limits" subsection in
  [`site/docs/optics.md`](site/docs/optics.md) — manual-idiom (M) and
  unsupported-by-design (U) pairs are documented inline next to each
  optic family.
- The resolution scoreboard in
  [`docs/research/2026-04-23-composition-gap-analysis.md`](docs/research/2026-04-23-composition-gap-analysis.md)
  &sect;7 (and the per-cell ledger in &sect;1.1 / &sect;3 / &sect;4).

[Unreleased]: https://github.com/Constructive-Programming/eo/compare/v2.1.0...HEAD
[2.1.0]: https://github.com/Constructive-Programming/eo/compare/v2.0.3...v2.1.0
[2.0.3]: https://github.com/Constructive-Programming/eo/compare/v2.0.2...v2.0.3
[2.0.2]: https://github.com/Constructive-Programming/eo/compare/v2.0.1...v2.0.2
[2.0.1]: https://github.com/Constructive-Programming/eo/compare/v2.0.0...v2.0.1
[2.0.0]: https://github.com/Constructive-Programming/eo/compare/v1.3.0...v2.0.0
[1.3.0]: https://github.com/Constructive-Programming/eo/compare/v1.2.1...v1.3.0
[1.2.0]: https://github.com/Constructive-Programming/eo/compare/v1.1.1...v1.2.0
[1.1.1]: https://github.com/Constructive-Programming/eo/compare/v1.1.0...v1.1.1
[1.1.0]: https://github.com/Constructive-Programming/eo/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/Constructive-Programming/eo/compare/v0.18.0...v1.0.0
[0.18.0]: https://github.com/Constructive-Programming/eo/compare/v0.17.0...v0.18.0
[0.17.0]: https://github.com/Constructive-Programming/eo/compare/v0.16.0...v0.17.0
[0.16.0]: https://github.com/Constructive-Programming/eo/compare/v0.15.1...v0.16.0
[0.1.0]: https://github.com/Constructive-Programming/eo/releases/tag/v0.1.0
