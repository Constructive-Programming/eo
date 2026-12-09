# Carriers

A carrier `F[_, _]` answers: "what shape does the *middle* of
this optic have?"

| Carrier         | Shape                                          | Family                 |
|-----------------|------------------------------------------------|------------------------|
| `Direct`        | `A` — identity; no leftover (forgetful functor) | `Iso`, `Getter`, `Review` |
| `Tuple2`        | `(X, A)` — both halves always present          | `Lens`                 |
| `Either`        | `Either[X, A]` — branch present or absent      | `Prism`                |
| `Affine`        | `Either[Fst[X], (Snd[X], A)]`                  | `Optional`, `AffineFold` |
| `MultiFocus[F]` | `(X, F[A])` — leftover and container focus vector | container traversal and aggregation; `PSVec` backs `Traversal.each` and `two` / `three` / `four` — see [MultiFocus](../optics/multifocus.md) |
| `GlassF[I]` | `(context: X, values: I => A)` — leftover and fixed-index tabulation | [Indexed](../optics/indexed.md); `Indexed.Grate` and `Indexed.PGrate` specialize `X = Unit` for monomorphic and polymorphic optics respectively |
| `Forget[F]`     | `F[A]` — an `F`-layer with no leftover         | `Fold` (read-only, `F: Foldable`), `Unfold` (build-only, `embed: F[B] => T`) |
| `ModifyF`       | `(Fst[X], Snd[X] => A)`                        | `Modify`               |

What a carrier supports is *exactly* what its typeclass
instances provide:

| Typeclass                            | Unlocks on `Optic[…, F]`                 |
|--------------------------------------|------------------------------------------|
| `Accessor[F]`                        | `.get(s)`                                 |
| `ReverseAccessor[F]`                 | `.reverseGet(b)`                          |
| `ForgetfulFunctor[F]`                | `.modify(f)`, `.replace(b)`               |
| `ForgetfulApplicative[F]`            | `.put(f)`                                 |
| `ForgetfulTraverse[F, C]`            | `.modifyF[G]` for any `G` with `C[G]`     |
| `ForgetfulFold[F]`                   | `.foldMap[M](f)`, `.all(s)`               |
| `AssociativeFunctor[F, X, Y]`        | `.andThen(other)` under the same `F`      |
| `Composer[F, G]`                     | cross-carrier `.andThen` bridge `F → G`   |
| `Morph[F, G]`                        | picks the morph direction for `.andThen`  |

One optic trait, one instance per operation per carrier. Adding
a new carrier means supplying the typeclass instances the
operations it wants to support need — not rewriting `Optic` or
the existing families.

One **standalone** type — the circe-specific `JsonTraversal` —
deliberately sits *outside* the Optic trait: it has no need for
`AssociativeFunctor`, and [extending as little as you
need](extending.md) is cheaper than fabricating trait members
you won't use. (`Review` once sat outside too, on the grounds that
"a pure builder has no `to`" — but with source `Unit` the read side
is exactly as vestigial as `Getter`'s write side, so it was folded
in as a full `Optic`; `Unfold` followed the same pattern on the
many rung.)
