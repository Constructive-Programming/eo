# Traversal

A `Traversal[S, A]` focuses every element of a container — zero or
more foci, read and write. Its carrier is `MultiFocus[PSVec]`, the
*PowerSeries* sub-shape of the [MultiFocus](multifocus.md) carrier;
that page covers the other sub-shapes (aggregation, algebraic lenses).

`Traversal.each` walks a whole container. `Traversal.two` / `three` /
`four` focus a fixed number of fields. Composed with a
[Prism](prism.md), a traversal filters: it visits only the elements
that match.

Map, fold, or traverse every element of a collection, and keep
composing past the traversal with `.andThen`. A traversal supports `.modify`
/ `.replace` (`Functor`), `.foldMap` / `.all` (`Foldable`), `.modifyF`
(`Traverse`), and downstream `.andThen` via `mfAssocPSVec`. Overhead
over a naive `copy`/`map` runs ~2–3.5× for dense chains and ~4.5× for the
Prism miss-branch shape, amortising down as the collection grows (the
[benchmarks](../benchmarks.md#powerseries-traversal-with-downstream-composition)
sweep sizes 4 / 16 / 64 / 256 / 1024 / 4096 for the dense chains and
8 / 32 / 128 / 512 / 2048 for the Prism miss-branch shape).

`Plated` — the recursive self-traversal behind `transform` / `universe`
/ `everywhere` — rides this same `MultiFocus[PSVec]` carrier via
`Traversal.selfChildren`; it's a typeclass over the carrier, not a new
family node. The pairing is the theorem O'Connor proved: this
children+rebuild coalgebra (the paper's `Biplate`) is isomorphic to the
applicative multi-focus traversal — EO's `.modifyF` over the carrier is
the other half of that isomorphism — and `plate[Lang]` generalises it to a
mutually recursive family (a *Multiplate*, see
[Generics → Multiplate families](../integrations/generics.md#multiplate-families)). See
[Generics → `plate[S]`](../integrations/generics.md), the
[Cookbook](../cookbook/navigating-structures.md#visit-across-whole-trees), and the [Modify page](modify.md) for
`everywhere`.

```scala mdoc:silent
import dev.constructive.eo.optics.{Lens, Traversal}

val listEach = Traversal.pEach[List, Int, Int]
```

```scala mdoc
listEach.modify(_ + 1)(List(1, 2, 3))
listEach.foldMap(identity[Int])(List(1, 2, 3))   // sum
```

`each` shines when the chain continues past the traversal — e.g.
"for every phone, toggle `isMobile`":

```scala mdoc:silent
case class Phone(isMobile: Boolean, number: String)
case class Owner(phones: List[Phone])

val ownerAllPhonesMobile =
  Lens[Owner, List[Phone]](_.phones, (o, ps) => o.copy(phones = ps))
    .andThen(Traversal.each[List, Phone])
    .andThen(Lens[Phone, Boolean](_.isMobile, (p, m) => p.copy(isMobile = m)))
```

```scala mdoc
ownerAllPhonesMobile.modify(!_)(Owner(List(
  Phone(isMobile = false, "555-0001"),
  Phone(isMobile = true,  "555-0002"),
)))
```
