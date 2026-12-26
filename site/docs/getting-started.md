# Getting started

eo turns deep, awkward read/modify code into a readable one-liner *and* runs at hand-written speed — matching or beating Monocle on the single-optic hot paths ([benchmarks](benchmarks/README.md)).

Two ways in, depending on where your data lives. This page works on
**in-memory values** — case classes and collections. If your data
arrives *encoded* — circe `Json`, Avro records, raw JSON bytes —
start from the integrations ([circe](integrations/circe.md),
[Avro](integrations/avro.md), [jsoniter](integrations/jsoniter.md)):
the same optic surface applies there, with no decode/re-encode
round trip, and the habits below carry over unchanged. For values
that must satisfy a constraint, the [Iron](integrations/iron.md)
integration turns each Iron refinement into a prism.

## Install

Add the module(s) you need to your `build.sbt`:

```scala
libraryDependencies ++= Seq(
  "dev.constructive" %%% "eo"          % "@VERSION@",
  "dev.constructive" %%% "eo-generics" % "@VERSION@",  // optional: macro-derived optics
  "dev.constructive" %%% "eo-circe"    % "@VERSION@",  // optional: JSON optics
  "dev.constructive" %%% "eo-laws"     % "@VERSION@" % Test,
)
```

Requires Scala 3.9.x on JDK 17, 21, or 25 (`eo-kyo` needs JDK 25).

The core, laws, generics, schemes, schemes-laws, circe, jsoniter, iron, zio, chimney and kyo modules also ship for Scala.js and
Scala Native; `%%%` selects the platform artifact (on the JVM it equals `%%`). The avro and spark
modules are JVM-only — keep `%%` for them.

## Define

```scala mdoc:silent
import dev.constructive.eo.*
import dev.constructive.eo.generics.lens
import dev.constructive.eo.docs.{Address, Person, Zip}
```

A Lens focuses a single field of a product:

```scala mdoc
val nameL = lens[Person](_.name)

val alice = Person("ms. alice liddell, esq.", Address("main st.", Zip(12345, "6789")))

nameL.get(alice)
```

A rewrite goes through the same lens. The rule is a
`String => String` — a text-utilities function that has never heard
of `Person`: split into words, strip symbols other than `'.'`,
shout the short words, title-case the rest:

```scala mdoc
def emphasize(s: String): String =
  s.split(" ")
    .map(_.filter(c => c.isLetterOrDigit || c == '.'))
    .map(w => if w.length < 4 then w.toUpperCase else w.capitalize)
    .mkString(" ")

nameL.modify(emphasize)(alice)
```

Compose two lenses with `.andThen` — the result is another Lens
into the composite path:

```scala mdoc
val streetL =
  lens[Person](_.address)
    .andThen(lens[Address](_.street))

streetL.get(alice)
streetL.replace("Broadway")(alice)
streetL.modify(emphasize)(alice)
```

No `.copy` chains; the `lens` macro generates the setter for you. When the
whole path runs through case classes, `lens[Person](_.address.street)` is the
same lens in one step.

## Call

`nameL.modify(emphasize)(alice)` works, but the line couples three
decisions: the rule (`emphasize`), the shape (`Person`), and the
field (`name`). Move the rule behind a **capability** and the shape
and field become the caller's business:

```scala mdoc
def emphasized[T](using CanModify[T, String]): T => T =
  _.modify[String](emphasize)
```

The signature is the contract: "give me proof a String can be
rewritten inside `T`, and I'll return the rewrite." Notice that the
`using` parameter doesn't even need a name — the subject-first
`.modify[String]` extension summons `CanModify[T, String]` directly on
the value. Any optic that can modify — a lens, a composed path, a prism
into one branch — is that proof, including the composed `streetL`, which
stays a concrete lens through `.andThen`:

```scala mdoc
emphasized(using nameL)(alice)
emphasized(using streetL)(alice)
```

When the optic is in scope as a `given`, `.modify[A]` and `.replace[A]`
work straight on the domain value too:

```scala mdoc
locally {
  given CanModify[Person, String] = streetL
  alice.modify[String](emphasize)
  alice.replace[String]("Broadway")
}
```

(An optic known only at the generic `Optic[…, F]` type — a
cross-carrier composition, a `Traversal` — is bound as a `given`
instead, and the capability derives from it on the spot; see
[Capabilities](decisions/capabilities.md).)

This is the library's core habit: use capabilities to write truly
modular, de-coupled code by passing optics along as proof of
capability contracts across modules. Deep dive:
[Capabilities](decisions/capabilities.md).

## Learn More

- If you want to understand what a *carrier* is and why one trait
  backs every optic family, read [Library Decisions](decisions/README.md).
- If the capability contract above is the part that hooked you,
  [Capabilities](decisions/capabilities.md) has the full matrix and the
  coherence rules.
- If you want the per-family tour with the kind of optic you'd
  reach for in each situation, read [Optics reference](optics/README.md).
- If you'd rather start from a task — "edit one branch",
  "batch-load nested IDs" — the [Cookbook](cookbook/README.md) opens with
  a task index that maps straight to runnable recipes.
- If you're coming from Monocle, jump to
  [Migrating from Monocle](cookbook/migration-from-monocle.md).

## Contribute

For contributors working on the library itself:

```sh
sbt compile                                          # full build
sbt test                                             # whole root aggregate, all 3 platforms
sbt "~compile"                                       # watch compile
sbt docs/mdoc                                        # compile site's code fences
sbt docs/tlSitePreview                               # preview the site locally
scalafmt && scalafmt --check                         # format + verify
SBT_OPTS="-Xmx6g" sbt coverageAll                    # coverage report, every module
```

Benchmarks live outside the root aggregator — see
[`benchmarks/README.md`](https://github.com/Constructive-Programming/eo/blob/main/benchmarks/README.md)
for run instructions.
