# Modify

A `Modify[S, A]` can modify but not read — a write-only focus
for cases where the focus value isn't observable to the caller.
Carrier: `ModifyF`.

```scala mdoc:silent
import dev.constructive.eo.optics.{Lens, Modify}

case class ModifyConfig(values: Map[String, Int])
val bumpAll = Modify[ModifyConfig, ModifyConfig, Int, Int] { f => cfg =>
  cfg.copy(values = cfg.values.view.mapValues(f).toMap)
}
```

```scala mdoc
bumpAll.modify(_ + 1)(ModifyConfig(Map("a" -> 1, "b" -> 2)))
```

Both `lens.andThen(modify)` (a Lens to a focus, then a Modify that
writes into it) and `modify.andThen(modify)` work — `ModifyF` ships an
`AssociativeFunctor[ModifyF, Xo, Xi]` instance, so the standard
`Optic.andThen` resolution picks it up transparently.

```scala mdoc:silent
import dev.constructive.eo.compose.Composer
import dev.constructive.eo.data.ModifyF
import dev.constructive.eo.data.ModifyF.given

final case class Box(value: Int)
final case class Holder(box: Box, tag: String)

val outer = summon[Composer[Tuple2, ModifyF]].to(
  Lens[Holder, Box](_.box, (s, b) => s.copy(box = b))
)
val inner = summon[Composer[Tuple2, ModifyF]].to(
  Lens[Box, Int](_.value, (s, v) => s.copy(value = v))
)
val composed = outer.andThen(inner)
```

```scala mdoc
composed.modify(_ + 1)(Holder(Box(10), "tag"))
```

Modify is a write-side terminal: there is no `Composer[ModifyF, _]`
outbound, so to *escape* a ModifyF chain into a Forget / MultiFocus /
Lens you have to restructure with the Modify on the inside.

## `everywhere` — a Modify that reaches every depth

`Plated.everywhere[S]` is a `Modify` over a recursive type whose
`.modify` is the bottom-up recursive `transform` (see
[Generics → `plate[S]`](../integrations/generics.md)).
Because it's an ordinary Modify, the same `.andThen` you'd use to reach
*one* focus now applies that focus at **every** node of the tree — the
"specify once, run everywhere" payoff. Give the type a `Plated`
(by hand here; `plate[S]` from eo-generics derives it):

```scala mdoc:silent
import dev.constructive.eo.optics.{Children, Plated}

enum Tree:
  case Leaf(n: Int)
  case Branch(l: Tree, r: Tree)

given Plated[Tree] = Plated.fromChildren(
  {
    case Tree.Branch(l, r) => Children.fromList(List(l, r))
    case Tree.Leaf(_)      => Children.empty
  },
  (tree, kids) =>
    (tree, kids.toList) match
      case (Tree.Branch(_, _), l :: r :: Nil) => Tree.Branch(l, r)
      case (leaf, _)                          => leaf,
)

// A Modify that writes the Int in a Leaf; everywhere lifts it to all depths.
val leafN = Modify[Tree, Tree, Int, Int] { f =>
  {
    case Tree.Leaf(n) => Tree.Leaf(f(n))
    case other        => other
  }
}

val everyLeaf = Plated.everywhere[Tree].andThen(leafN)
```

```scala mdoc
everyLeaf.modify(_ + 1)(Tree.Branch(Tree.Leaf(1), Tree.Branch(Tree.Leaf(2), Tree.Leaf(3))))
```

`everywhere` composes outward with any inner optic that bridges into
`ModifyF` (Lens / Prism / Optional / Modify), and the `.modify` runs
bottom-up, stack-safe to any depth. When `S` is a multi-sorted union
plate (`type Lang = Stm | Expr | Var | Typ`), `Plated.everywhereIn[Lang, Stm]`
scopes the root to a specific member sort `Stm <: Lang` while walking
the full union tree underneath. For effectful bottom-up rewrites over any
lawful `Monad[M]` (`Option`, `Either`, `State`, `Eval`, …) use
`Plated.transformM`; for a rewrite that may refuse nodes and should report
every refusal, `Plated.transformC` (see
[Recursive codecs and validation](../cookbook/recursive-codecs.md)); for the read side (every sub-term as a list) use
`Plated.universe`; for the full worked Prism-composition recipe see the
[Cookbook](../cookbook/navigating-structures.md#visit-across-whole-trees),
and for the macro that derives the `Plated` see
[Generics → `plate[S]`](../integrations/generics.md).
