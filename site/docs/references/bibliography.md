# Bibliography

The sources behind eo's design, grouped by the part of the library they
inform. Each entry says what eo takes from it.

## Optics

- Marco Perone,
  [Existential optics](https://www.tweag.io/blog/2022-05-05-existential-optics/)
  (Tweag blog, 2022) — the key reference for eo's encoding: each optic as a
  data type with an existentially quantified residual, generalised across
  families by swapping the type constructor that pairs the residual with the
  focus. eo's carrier `F[X, A]` is that constructor.
- Mitchell Riley, [Categories of Optics](https://arxiv.org/abs/1809.00738)
  (arXiv, 2018) — an optic as a pair of maps through a hidden residual. eo's
  `Optic[S, T, A, B, F]`, with its existential `X`, is this presentation (see
  [Existential vs. profunctor encoding](../decisions/encoding.md)).
- Matthew Pickering, Jeremy Gibbons & Nicolas Wu,
  [Profunctor Optics: Modular Data Accessors](https://arxiv.org/abs/1703.10857)
  (The Art, Science, and Engineering of Programming 1(2), 2017) — the
  profunctor encoding eo compares itself against.
- Guillaume Boisseau & Jeremy Gibbons,
  [What You Needa Know about Yoneda: Profunctor Optics and the Yoneda Lemma](https://doi.org/10.1145/3236779)
  (ICFP 2018, PACMPL 2, article 84) — how the concrete and the profunctor
  representations of an optic correspond.
- Guillaume Boisseau,
  [Understanding Profunctor Optics: a representation theorem](https://arxiv.org/abs/2001.11816)
  (MSc thesis, University of Oxford; arXiv 2020) — the same correspondence,
  derived for whole families of optics.
- Bryce Clarke, Derek Elkins, Jeremy Gibbons, Fosco Loregian, Bartosz
  Milewski, Emily Pillmore & Mario Román,
  [Profunctor Optics: a Categorical Update](https://arxiv.org/abs/2001.07488)
  (Compositionality 6, 2024) — mixed optics, and the families eo's
  [Indexed](../optics/multifocus.md#fixed-index-spaces-indexed) (grates and glasses) and
  [MultiFocus](../optics/multifocus.md) (kaleidoscopes and algebraic lenses)
  draw on.
- Mario Román, [Profunctor optics and traversals](https://arxiv.org/abs/2001.08045)
  (MSc thesis; arXiv 2020) — the traversal as an optic, derived from its
  concrete form.
- Bartosz Milewski,
  [Profunctor Optics: The Categorical View](https://bartoszmilewski.com/2017/07/07/profunctor-optics-the-categorical-view/)
  (2017, blog) — the accessible exposition.
- Twan van Laarhoven,
  [CPS based functional references](https://www.twanvl.nl/blog/haskell/cps-functional-references)
  (2009, blog) — the functor-polymorphic lens behind Haskell's `lens`.

## Optics libraries

- [Monocle](https://www.optics.dev/Monocle/) — the Scala prior art the
  family vocabulary descends from, and the baseline of the
  [benchmarks](../benchmarks/README.md) and the
  [migration guide](../cookbook/migration-from-monocle.md).
- [lens](https://hackage.haskell.org/package/lens) and
  [optics](https://hackage.haskell.org/package/optics) (Haskell) — the
  reference implementations of indexed, reversed and grate optics.

## Generic traversal

- Neil Mitchell & Colin Runciman,
  [Uniform Boilerplate and List Processing](https://doi.org/10.1145/1291201.1291208)
  (Haskell Workshop 2007) — Uniplate: the `children` / `transform` /
  `universe` vocabulary of `Plated`.
- Russell O'Connor,
  [Functor is to Lens as Applicative is to Biplate: Introducing Multiplate](https://arxiv.org/abs/1103.2841)
  (arXiv, 2011) — traversals over mutually recursive families, which
  `plate[A | B]` derives.

## Recursion schemes

- Erik Meijer, Maarten Fokkinga & Ross Paterson,
  [Functional Programming with Bananas, Lenses, Envelopes and Barbed Wire](https://doi.org/10.1007/3540543961_7)
  (FPCA 1991) — catamorphisms, anamorphisms and hylomorphisms.
- Tarmo Uustalu & Varmo Vene,
  [Primitive (Co)Recursion and Course-of-Value (Co)Iteration, Categorically](https://doi.org/10.3233/INF-1999-10102)
  (Informatica 10(1), 1999) — paramorphisms, apomorphisms, histomorphisms
  and futumorphisms.
- Ralf Hinze, Nicolas Wu & Jeremy Gibbons,
  [Unifying Structured Recursion Schemes](https://doi.org/10.1145/2500365.2500578)
  (ICFP 2013) — the schemes as one family.
- Jiří Adámek, Stefan Milius & Jiří Velebil,
  [Elgot Algebras](https://doi.org/10.2168/LMCS-2(5:4)2006) (Logical Methods
  in Computer Science 2(5:4), 2006) — `Schemes.elgot`, and the split between
  a read that can stop early and a rebuild that can fail behind
  [fallible writes](../optics/conditional.md#fallible-optics).
- [droste](https://github.com/higherkindness/droste) — the Scala
  recursion-schemes library the [schemes benchmarks](../benchmarks/schemes.md)
  compare against.

## Abstraction and failure

- John C. Mitchell & Gordon D. Plotkin,
  [Abstract Types Have Existential Type](https://doi.org/10.1145/44501.45065)
  (TOPLAS 10(3), 1988) — the existential witness behind every carrier's `X`.
- [cats `Validated`](https://typelevel.org/cats/datatypes/validated.html) —
  the accumulating `Applicative` that [`Conditional`](../optics/conditional.md)
  follows, and the reason it has no `Monad`.

## Libraries eo builds on

- [cats](https://typelevel.org/cats/) — the typeclass foundation every
  carrier instance plugs into.
- [discipline](https://github.com/typelevel/discipline) — the rule-set
  harness behind eo-laws.
- [Hearth](https://github.com/MateuszKubuszok/hearth) — the macro-commons
  library that powers eo-generics.
- [kindlings](https://github.com/MateuszKubuszok/kindlings) — the
  Hearth-powered codec derivation behind eo-circe and eo-avro.

## Practice

- Rodolfo Hansen,
  [We Need More Optics](https://medium.com/swlh/we-need-more-optics-8ddf1d2d9468)
  (The Startup) — the case for optics in everyday code, cited by the
  [cookbook](../cookbook/README.md).

## Repository evidence

- [Research notes](https://github.com/Constructive-Programming/eo/tree/main/docs/research)
  — the investigations behind the design decisions, including the
  [exception audit](https://github.com/Constructive-Programming/eo/blob/main/docs/research/2026-09-22-exception-audit.md).
- [Plans](https://github.com/Constructive-Programming/eo/tree/main/docs/plans)
  — the implementation plans, phase by phase.
- [`CompositionMatrixSpec`](https://github.com/Constructive-Programming/eo/blob/main/tests/src/test/scala/dev/constructive/eo/CompositionMatrixSpec.scala)
  — every cell of the composition matrix, checked at compile time.
- [Quality assurance](../quality-assurance/README.md) — coverage and mutation
  results, per module.
- [CHANGELOG](https://github.com/Constructive-Programming/eo/blob/main/CHANGELOG.md)
  — every release's changes, with migrations.
