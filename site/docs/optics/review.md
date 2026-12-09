# Review

A `Review[S, A]` is the build-only optic — it wraps an `A => S`
construction function. It is the exact **mirror of `Getter`**: where
`Getter` is `Optic[S, Unit, A, Unit, Direct]` (a real read `to`, vestigial
`from`), `Review` is `Optic[Unit, S, Unit, A, Direct]` — a vestigial `to`
and a real `from` that *builds* `S` from the focus `A`. So it is a full
`Optic` and composes through the fused `andThen`, just like `Getter`.

```scala mdoc:silent
import dev.constructive.eo.optics.Review

val someIntR = Review[Option[Int], Int](Some(_))
```

```scala mdoc
someIntR.reverseGet(42)
```

Compose two Reviews with `andThen` (build `String → Int → Option[Int]`):

```scala mdoc:silent
val lengthR = Review[Int, String](_.length)
val someLen = someIntR.andThen(lengthR)
```

```scala mdoc
someLen.reverseGet("hello")
```

There are no `fromIso` / `fromPrism` factories: an `Iso` or `Prism` already
carries its build direction, so wrap it directly — `Review(iso.reverseGet)`
or `Review(prism.mend)` — or compose instead: `iso.andThen(review)` and
`prism.andThen(review)` land a `Review` via the build-collapse. eo has no
`Prism.fromIso` (and the like) for the same reason — a cross-optic conversion
that merely re-exposes a sub-direction the source already has would be
redundant. (A general, non-bijective `Lens` can't reconstruct its source from
the focus alone, so there is deliberately no `Lens`→`Review` path; build a
`Review` with your own `A => S`.)

Review builds one `S` from one focus. For the many-focus build — assemble
one whole from an `F`-layer of parts — see [Unfold](unfold.md), Review's
mirror on the many rung.
