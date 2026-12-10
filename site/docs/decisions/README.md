# Library Decisions

Why eo is shaped the way it is. Each page takes one decision behind
the library and says what it buys you.

eo unifies every optic family behind one trait:

```scala
trait Optic[S, T, A, B, F[_, _]]:
  type X
  def to:   S      => F[X, A]
  def from: F[X, B] => T
```

Every family — Lens, Prism, Iso, Optional, Modify, Getter, Fold,
Traversal — is a specialisation of this shape differing only in
the **carrier** `F[_, _]`. Composition crosses families by
morphing from one carrier to another, sometimes hand-rolling
`.andThen` overloads as a performance enhancement.

## The decisions

- [Existential vs. profunctor encoding](encoding.md)
  — why an optic is a value with an exposed carrier, and why
  that suits an eager language.
- [Carriers](carriers.md) — the shape in the middle of each optic, and
  the typeclasses that decide what each can do.
- [Composition](composition.md) — one `.andThen` within a carrier and
  across carriers, and the bridge graph behind it.
- [Capabilities](capabilities.md) — consume via capability, construct
  via optic: the `CanGet` / `CanModify` / … traits a signature asks for.
- [Extending eo](extending.md) — how to ship a custom optic family
  with only the instances it needs.

Writes and builds that can refuse are a family of their own: see
[Fallible optics](../optics/conditional.md#fallible-optics) in the optics
reference.
