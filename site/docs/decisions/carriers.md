# Carriers

A carrier `F[_, _]` answers: "what shape does the *middle* of
this optic have?"

| Carrier         | Shape                                          | Family                 |
|-----------------|------------------------------------------------|------------------------|
| `Direct`        | `A` — identity; no leftover (forgetful functor) | `Iso`, `Getter`, `Review` |
| `Tuple2`        | `(X, A)` — both halves always present          | `Lens`                 |
| `Either`        | `Either[X, A]` — branch present or absent      | `Prism`, `ConditionalPrism` |
| `Affine`        | `Either[Fst[X], (Snd[X], A)]`                  | `Optional`, `ConditionalOptional`, `AffineFold` |
| `MultiFocus[F]` | `(X, F[A])` — leftover and container focus vector | container traversal and aggregation; `PSVec` backs `Traversal.each` and `two` / `three` / `four` — see [MultiFocus](../optics/multifocus.md) |
| `GlassF[I]` | `(context: X, values: I => A)` — leftover and fixed-index tabulation | [Indexed](../optics/multifocus.md#fixed-index-spaces-indexed); `Indexed.Grate` and `Indexed.PGrate` specialize `X = Unit` for monomorphic and polymorphic optics respectively |
| `Forget[F]`     | `F[A]` — an `F`-layer with no leftover         | `Fold` (read-only, `F: Foldable`), `Unfold` (build-only, `embed: F[B] => T`) |
| `ModifyF`       | `(Fst[X], Snd[X] => A)`                        | `Modify`               |

There is no carrier for failure. A carrier wraps the focus, never
the rebuilt source, so a write that can refuse returns
`Conditional[E, S]` as its `T` on the `Either`, `Affine` and
`MultiFocus` carriers above — see
[Fallible optics](../optics/conditional.md#fallible-optics).

What a carrier supports is *exactly* what its typeclass
instances provide. Each carrier's companion ships these, so none
needs an import:

| Carrier         | Instances |
|-----------------|-----------|
| `Direct`        | `Accessor`, `ReverseAccessor`, `ForgetfulApplicative`, `ForgetfulFold`, `ForgetfulTraverse[_, Invariant]`, `AssociativeFunctor` |
| `Tuple2`        | `Accessor`, `ForgetfulFunctor`, `ForgetfulFold`, `ForgetfulTraverse[_, Functor]`, `AssociativeFunctor` |
| `Either`        | `PartialAccessor`, `ReverseAccessor`, `ForgetfulFunctor`, `ForgetfulFold`, `ForgetfulTraverse[_, Applicative]`, `AssociativeFunctor` |
| `Affine`        | `PartialAccessor`, `ForgetfulFunctor`, `ForgetfulFold`, `ForgetfulTraverse[_, Applicative]`, `AssociativeFunctor` |
| `MultiFocus[F]` | `ForgetfulFunctor` (`F: Functor`), `ForgetfulFold` (`F: Foldable`), `ForgetfulTraverse[_, Applicative]` (`F: Traverse`), `AssociativeFunctor` (`F = PSVec` only) |
| `GlassF[I]`     | `ForgetfulFunctor`; composition is `Indexed`'s own product-index `andThen` |
| `Forget[F]`     | `ForgetfulFunctor` (`F: Functor`), `ForgetfulApplicative` (`F: Applicative`), `ForgetfulFold` (`F: Foldable`), `ForgetfulTraverse[_, Applicative]` (`F: Traverse`), `AssociativeFunctor` (`F: Monad`, or `F: FlatMap: Comonad`) |
| `ModifyF`       | `ForgetfulFunctor`, `ForgetfulTraverse[_, Distributive]`, `AssociativeFunctor` |

Each instance unlocks a fixed set of extension methods on
`Optic[S, T, A, B, F]`:

| Typeclass                            | Unlocks on `Optic[…, F]`                 |
|--------------------------------------|------------------------------------------|
| `Accessor[F]`                        | `.get(s)`, `.readOnly` (the `Getter` view) |
| `PartialAccessor[F]`                 | `.getOption(s)`                           |
| `ReverseAccessor[F]`                 | `.reverseGet(b)`, `.writeOnly` (the `Review` view), `.andThen(review)`, `.andThen(unfold)` |
| `Accessor[F]` and `ReverseAccessor[F]` | `.reverse`, `.cross(other)` (build, then read what was built) |
| `ForgetfulFunctor[F]`                | `.modify(f)`, `.replace(b)`, `.andThen(modify)`; with evidence `T => F[X, B]` (a `T` that can be read back as the carrier) also `.place(b)`, `.transfer(f)`, `.transform(f)` |
| `ForgetfulApplicative[F]`            | `.put(f)`, plus everything `ForgetfulFunctor` unlocks (it extends it) |
| `ForgetfulTraverse[F, C]`            | `.modifyF[G](f)` for any `G` with `C[G]` — `Invariant` (`Direct`), `Functor` (`Tuple2`), `Applicative` (`Either`, `Affine`, `MultiFocus`, `Forget`), `Distributive` (`ModifyF`) |
| `ForgetfulFold[F]`                   | `.foldMap[M](f)`, `.all(s)`, `.headOption(s)`, `.length(s)`, `.exists(p)(s)` |
| `AssociativeFunctor[F, X, Y]`        | `.andThen(other)` under the same `F`      |
| `Composer[F, G]`                     | `.morph[G]`, and the cross-carrier `.andThen` bridge `F → G` |
| `Morph[F, G]`                        | picks the morph direction for a cross-carrier `.andThen` (`F → G`, `G → F`, or both into `Affine`) |
| `ReadCompose[F, G]`                  | `.andThen(inner)` into a read-only inner (`T = Unit`): the result is the read-only family the two reads join to (`Getter`, `AffineFold` or `Fold`) |

The concrete classes add fused members on top (`Optional`'s
`modifyAt`, `.conditional[E]` on the single-focus optics and
`Traversal`), and `.andThen` between two of them needs none of these
instances: it [writes the composition out](composition.md#what-andthen-writes)
at the call site; this table is what any
`Optic` with the carrier gets.

One optic trait, one instance per operation per carrier. Adding
a new carrier means supplying the typeclass instances the
operations it wants to support need — not rewriting `Optic` or
the existing families.

One **standalone** type remains: eo-avro's `AvroRecordTraversal`,
the `IndexedRecord` face of an `AvroTraversal` reached through
`.record`. It is not an `Optic`: it exposes the `Conditional`
write surface of `AvroOpticOps`, and [extending as little as you
need](extending.md) is cheaper than fabricating trait members it
would not use. Drill on `AvroTraversal`, which is an `Optic`, and
flip with `.record` at the end. eo-circe's `JsonTraversal` sat
outside the trait the same way until 2.0, when fallible writes
made it an `Optic[…, MultiFocus[PSVec]]`. (`Review` once sat
outside too, on the grounds that "a pure builder has no `to`" —
but with source `Unit` its read side is exactly as vestigial as
`Getter`'s write side, so it was folded in as a full `Optic`.
`Unfold` joined on the many rung with source `Nothing`, so it has
no read side at all.)
