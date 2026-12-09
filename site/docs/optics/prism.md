# Prism

A `Prism[S, A]` focuses one branch of a sum type — `Some` over
`None`, or a specific case of an enum. Carrier: `Either`.

```scala mdoc:silent
import dev.constructive.eo.optics.Prism

enum Shape:
  case Circle(r: Double)
  case Square(s: Double)

val circleP = Prism[Shape, Shape.Circle](
  {
    case c: Shape.Circle => Right(c)
    case other           => Left(other)
  },
  identity,
)
```

```scala mdoc
circleP.to(Shape.Circle(1.0))
circleP.to(Shape.Square(2.0))

// modify acts only on the Circle branch; Squares pass through
// unchanged.
circleP.modify(c => Shape.Circle(c.r * 2))(Shape.Circle(1.0))
circleP.modify(c => Shape.Circle(c.r * 2))(Shape.Square(2.0))
```

For auto-derivation on enums / sealed traits / union types see
`prism[S, A]` in [Generics](../integrations/generics.md).

A runtime-checked refinement is a prism too: `A ⇀ A :| C` tests the
constraint on the way in and forgets it on the way out. The
[Iron integration](../integrations/iron.md) builds one for every Iron
constraint (`IronPrism[Int, Positive]`, `Age.prism`).

Composed with a traversal in either direction, a prism *filters*:
`traversal.andThen(prism)` visits only the elements that match, and
`prism.andThen(traversal)` walks the inner structure only when the
outer branch matches. Both return a concrete `Traversal`, so they stay
nameable and on the fused path. The load-bearing law is that a miss is
rebuilt untouched — never dropped, so length and order survive:

```scala mdoc:silent
import dev.constructive.eo.optics.Traversal
```

```scala mdoc
val circles = Traversal.each[List, Shape].andThen(circleP)

val mixed = List(Shape.Circle(1.0), Shape.Square(2.0), Shape.Circle(3.0))

circles.foldMap(_ => 1)(mixed) // two of the three elements match

circles.modify(c => Shape.Circle(c.r * 10))(mixed) // the Square is still there
```
