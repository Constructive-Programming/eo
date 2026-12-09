# Unfold

An `Unfold[T, B, F]` is the build-only **many** optic — the mirror of
[`Fold`](fold.md) exactly as `Review` mirrors `Getter`. It wraps the one
real map

```
embed :  F[B] => T        // many → one
```

"assemble one `T` from a layer of parts `F[B]`" — the **algebra** of a
recursion scheme, and the aggregation arrow ("build an order total from
its line items"). Carrier: `Forget[F]` with `S = A = Nothing`, the same
carrier as `Fold` with no read side at all.

```scala mdoc:silent
import dev.constructive.eo.optics.Unfold

val total = Unfold((xs: List[BigDecimal]) => xs.sum)
```

```scala mdoc
total.embed(List(BigDecimal(9.99), BigDecimal(5.00)))
```

The read side is not merely vestigial, it is absent: producing an
`F`-layer from nothing would need `pure`, which a **pattern functor**
(it admits `Functor` / `Traverse` but no `Applicative` — `pure` cannot
pick a constructor) does not have. With source `Nothing`, read-side
operations (`.modify`, `.foldMap`, …) simply do not type-check.
`Unfold.apply` and `Unfold.algebra` build the same thing; `algebra` is
the recursion-scheme name.

```scala mdoc:silent
import cats.Functor

enum ExprF[+A]:
  case NumF(n: Int)
  case AddF(l: A, r: A)

given Functor[ExprF] with
  def map[A, B](fa: ExprF[A])(f: A => B): ExprF[B] = fa match
    case ExprF.NumF(n)    => ExprF.NumF(n)
    case ExprF.AddF(l, r) => ExprF.AddF(f(l), f(r))

// the evaluation algebra of a recursion scheme, carried as an optic
val evalAlg = Unfold.algebra[Int, Int, ExprF] {
  case ExprF.NumF(n)    => n
  case ExprF.AddF(l, r) => l + r
}
```

```scala mdoc
evalAlg.embed(ExprF.AddF(2, 3))
```

Unfold composes along the build rung in both directions — and because
the seams thread plain values (never an `F`-layer), pattern-functor
algebras compose with no extra constraints:

```scala mdoc:silent
import dev.constructive.eo.optics.Review

// post-process the assembled whole: Review ∘ Unfold = Unfold
val render = Review[String, Int](n => s"= $n").andThen(evalAlg)

// pre-process each part: Unfold ∘ Review = Unfold (Functor[F] only)
val fromStrings = evalAlg.andThen(Review[Int, String](_.toInt))
```

```scala mdoc
render.embed(ExprF.AddF(20, 22))
fromStrings.embed(ExprF.AddF("2", "3"))
```

Iso and Prism build halves also compose in (`iso.andThen(unfold)`,
`unfold.andThen(prism)` — the prism *mends* each part); see the
[composition matrix](README.md#composition-matrix) for the full row and column.
An algebra assembled this way drops straight into the recursion-scheme
fold engine — `Schemes.cata` accepts a pure `Unfold[A, A, F]` over a
pattern functor (`Schemes.untyped.cata` one over `PSVec`); see
[Recursion schemes](schemes.md).
