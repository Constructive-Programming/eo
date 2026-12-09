# Getter

A `Getter[S, A]` is a pure projection — read-only. Carrier:
`Direct` with `T = Unit`.

```scala mdoc:silent
import dev.constructive.eo.optics.Getter

case class Person(name: String, age: Int)
val nameLen = Getter[Person, Int](_.name.length)
```

```scala mdoc
nameLen.get(Person("Alice", 30))
```

Getter → Getter composes via the ordinary `.andThen` (the fused
`Getter.andThen`): `g1.andThen(g2).get(s)` reads
`g2.get(g1.get(s))`.

```scala mdoc
val initial = Getter[Person, String](_.name).andThen(Getter[String, Char](_.head))
initial.get(Person("Alice", 30))
```
