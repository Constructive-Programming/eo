# AffineFold

An `AffineFold[S, A]` is the read-only 0-or-1 focus shape: a
partial projection with no write-back path. The shape is
`Optic[S, Unit, A, Unit, Affine]` — both `T` and the back-focus
`B` are pinned to `Unit`, which statically rules out `.modify` /
`.replace` and leaves `.getOption`, `.foldMap`, and `.modifyF`
(effectful read) as the surface. There is deliberately no
`AffineFold[S, A]` type alias (one existed and was removed):
constructors return the concrete `PickFold[S, A]` — whose fused
`andThen` keeps composed read-only chains concrete — and ascribing
an alias to the generic `Optic` would erase exactly that. Ascribe
`PickFold` when you hold a constructed one; spell the full `Optic`
shape only for composed results, or leave `val`s un-ascribed.

Use this when the source has no natural write-back
(`headOption` on a List, predicate-gated filters), or as an
API-boundary declaration that callers cannot write through the
returned optic.

```scala mdoc:silent
import dev.constructive.eo.optics.{AffineFold, PickFold}

case class Adult(age: Int)
val adultAge: PickFold[Adult, Int] =
  AffineFold(p => Option.when(p.age >= 18)(p.age))
```

```scala mdoc
adultAge.getOption(Adult(20))
adultAge.getOption(Adult(15))
```

`AffineFold.select(p)` is the filtering variant:

```scala mdoc:silent
val evenAF = AffineFold.select[Int](_ % 2 == 0)
```

```scala mdoc
evenAF.getOption(4)
evenAF.getOption(3)
```

Narrow an existing `Optional` or `Prism` to its read-only
projection with `AffineFold(optic.getOption)` — `.getOption` is
defined on both the Affine and Either carriers, so this holds the
matcher while discarding the write / build path. (There is no
bespoke `fromOptional` / `fromPrism` factory: the conversion is a
one-liner, and eo provides no `Getter.fromLens` /
`Fold.fromTraversal` for the same reason.)

**Composition note.** `lens.andThen(affineFold)` composes
directly — the read-only-inner `andThen` overload routes it
through `ReadCompose`, landing an `AffineFold` (see the
[composition matrix](README.md#composition-matrix)). The same holds with
the AffineFold on the outside: `affineFold.andThen(lens)` →
AffineFold.
