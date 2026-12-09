# Existential vs. profunctor encoding

The classical profunctor presentation quantifies *universally*
over a profunctor:

```scala
type Optic[S, T, A, B] = [P[_, _]] => Profunctor[P] ?=> P[A, B] => P[S, T]
```

Each optic is a polymorphic method. Every call site re-runs the
profunctor argument through the universal quantifier.

The **existential** presentation flips the quantifier: a carrier
`F[_, _]` and an existential witness `X` are *exposed* rather
than quantified over. The optic is then the following pair
of functions:

```scala
(S => F[X, A], F[X, B] => T)
```

Marco Perone's [Existential optics](https://www.tweag.io/blog/2022-05-05-existential-optics/)
(Tweag, 2022) sets out this encoding; Mitchell Riley's
[Categories of Optics](https://arxiv.org/abs/1809.00738) gives its theory.
See the [bibliography](../references/bibliography.md) for the other sources.

Written as a value — not a method. That one shift has three
consequences:

1. **Every optic is a `trait` instance.** No polymorphic
   method invocation at the call site, no inlining-visible
   typeclass dispatch through a forall.
2. **The carrier exposes capability.** Whether you can `get`
   depends on whether `F` has an `Accessor[F]` — not on an
   abstract ProfunctorThing. One capability typeclass per
   operation, one instance per carrier.
3. **Cross-family composition is a bridge problem, not a
   polymorphism problem.** Lens → Optional composition comes
   from a `Composer[Tuple2, Affine]` value, not from cleverness
   in the Optic trait itself.

Coming from the profunctor world, the reflexes to *unlearn*: do not
search for `Strong` / `Choice` / `Wander` constraints,
`P[A, B] => P[S, T]` lifts, or `Each` / `At` / `Ix` *typeclasses* —
none exist here. (`Each` / `Index` / `At` do exist by name, but as
plain constructor objects returning ordinary optics — nothing to
instance.) The capability typeclasses on the carrier replaced the profunctor
constraints (one per operation — see the table in
[Carriers](carriers.md)), and a
`Composer[F, G]` is an ordinary value you write once per carrier
pair, not framework plumbing. Supplying those instances is the
*whole* cost of adding a new optic kind;
[Extending eo](extending.md) walks through it end to end.

## Why the existential encoding suits an eager language

The profunctor encoding and the existential encoding describe the
same optics — the choice between them is really a choice about
*when binding happens*, and that lands very differently on a lazy
runtime than on an eager one.

In the profunctor form, an optic is a polymorphic function
`[P] => Profunctor[P] ?=> P[A, B] => P[S, T]`. The concrete
behaviour isn't chosen until a call site fixes `P` and threads its
`Profunctor` instance through the universal quantifier; a composed
optic is a tower of such forall-quantified functions, each
deferring its work behind that instance. This is a natural fit for
**Haskell**: GHC specialises polymorphic code aggressively
(`SPECIALIZE`, cross-module inlining, rewrite rules), and laziness
means the intermediate profunctor structure is never forced into
existence — the late binding is erased before it costs anything.

On an **eager JVM language like Scala** that erasure doesn't
happen. The forall-threaded instance becomes a real interface
dispatch, a deeply composed optic is a real chain of allocated
closures, and the call sites the JIT sees are megamorphic — so the
optimisations that matter on the JVM (monomorphic inlining, escape
analysis / scalar replacement of the intermediate `P[_, _]`
values, devirtualisation) are exactly the ones the encoding
defeats. You get back an opaque `S => T` that the compiler can't
see through.

The existential encoding moves the binding *earlier*. By exposing
the carrier `F` and witness `X` as a value
`(S => F[X, A], F[X, B] => T)` instead of quantifying over them,
each optic is a concrete `trait` instance with a known carrier,
and each family ships a concrete specialisation
([`GetReplaceLens`](https://eo.constructive.dev/api/dev/constructive/eo/optics/GetReplaceLens.html),
[`MendTearPrism`](https://eo.constructive.dev/api/dev/constructive/eo/optics/MendTearPrism.html),
[`BijectionIso`](https://eo.constructive.dev/api/dev/constructive/eo/optics/BijectionIso.html))
that stores `get` / `replace` / `reverseGet` as plain fields and
fuses its hot-path `modify`. The result is monomorphic call sites
the JIT inlines, intermediate carrier values escape analysis can
stack-allocate or remove, and no per-call re-instantiation through
a quantifier — the shape an eager runtime can actually optimise.
The [benchmarks](../benchmarks/README.md) bear this out: EO matches or beats
Monocle's hand-specialised classes on the single-optic hot paths,
without writing a bespoke method per family.

And the unification is the same win at the source level: `.modify`,
`.getOption`, `.reverseGet` are written *once* on `Optic` against a
capability typeclass (`ForgetfulFunctor[F]` for `.modify`), and any
family whose carrier supplies the instance gets the method — no
per-family surface to maintain.
