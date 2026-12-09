# cardinality

[cardinality](https://cardinality.constructive.dev/) is a sister project:
`scala-cardinality`, a type cardinality calculator for Scala. It counts how
many values a type can hold and how many implementations a signature allows,
inside your build (the `sbt-cardinality` plugin), so each change can be judged
by whether it shrank the state space or grew it.

The two projects make one argument from two sides. eo's capability style —
take `CanGet[S, A]` instead of a concrete optic — narrows what a signature
lets its body do; cardinality puts a number on that narrowing, and its recorded
baselines measure eo's own code.

cardinality shares eo's site pipeline: Laika with the Helium theme, the same
Cloudflare Pages deployment, and the same brand overlay.

- [Documentation](https://cardinality.constructive.dev/)
- [Source](https://github.com/Constructive-Programming/scala-cardinality)
