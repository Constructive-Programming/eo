# Recursive codecs and validation

**The task:** a small calculator language written as S-expressions, `(+ 1 (* 2 3))`. Parse the
text into a tree, render a tree back to text, edit one branch of a parsed term without writing
the parser twice, and check every number in a term against a limit, reporting **every** number
that breaks it rather than stopping at the first.

All of this comes from three parts that eo already ships:

- a **codec**: a fallible parse (`Schemes.hyloM`) paired with a total render (`Schemes.cata`),
  as one `ConditionalOptional` that keeps the parse error;
- **constructor prisms for free** from the `Basis` behind the schemes (`basis.prism`);
- a **fallible bottom-up rewrite** that collects every refusal (`Plated.transformC`).

The examples use one recursive type, `Term`, with its pattern functor `TermF` and the `Basis`
between them. Their definitions are in the [last section](#the-type-and-its-pattern-functor).

```scala mdoc:invisible:reset-object
import scala.annotation.tailrec
import cats.Traverse
import dev.constructive.eo.*
import dev.constructive.eo.data.Conditional
import dev.constructive.eo.generics.lens
import dev.constructive.eo.optics.{ConditionalOptional, Getter, MendTearPrism, Optional, Plated, Review, Unfold}
import dev.constructive.eo.optics.Optic.*
import dev.constructive.eo.schemes.{Basis, Schemes}

enum Term:
  case Num(n: Int)
  case Add(l: Term, r: Term)
  case Mul(l: Term, r: Term)

enum TermF[+A]:
  case NumF(n: Int) extends TermF[Nothing]
  case AddF(l: A, r: A)
  case MulF(l: A, r: A)

object TermF:
  given Traverse[TermF] = Basis.traverse
  given basis: Basis[TermF, Term] = Basis.derived

import TermF.{AddF, MulF, NumF}
```

## A codec: parse with `hyloM`, render with `cata`

### Render with `cata`

Rendering is a fold, so it is `Schemes.cata`: each layer becomes text once its children have.
It returns a `Getter[Term, String]`. Bound as a `given`, it renders a term with the source-direct
extension `t.get[String]` (see
[Subject-first syntax](../decisions/capabilities.md#subject-first-syntax)).

```scala mdoc:silent
given render: Getter[Term, String] = Schemes.cata[TermF, Term, String](Unfold.algebra {
  case NumF(n)    => n.toString
  case AddF(l, r) => s"(+ $l $r)"
  case MulF(l, r) => s"(* $l $r)"
})
```

### Parse with `hyloM`

Parsing is an unfold from the text, and it can fail, so it is `Schemes.hyloM` in
`Either[String, *]`. The coalgebra reads one layer: a number, or an operator with the text of
its two arguments, which become the next seeds. The algebra builds the node from the parsed
children. Here it is the basis's own `embed`, lifted into `Either` by composing a `Review` in
front of it.

The parser accepts only the text `render` writes: single spaces, no leading zeros. That keeps the
pair lawful (see [The codec](#the-codec)).

```scala mdoc:silent
/** The first space outside any parentheses splits two arguments. */
def split(args: String): Either[String, (String, String)] =
  @tailrec def go(i: Int, depth: Int): Either[String, (String, String)] =
    if i >= args.length then Left(s"expected two arguments in '$args'")
    else
      args(i) match
        case '('               => go(i + 1, depth + 1)
        case ')'               => go(i + 1, depth - 1)
        case ' ' if depth == 0 => Right((args.substring(0, i), args.substring(i + 1)))
        case _                 => go(i + 1, depth)
  go(0, 0)

def layer(s: String): Either[String, TermF[String]] =
  s.toIntOption.filter(_.toString == s) match
    case Some(n) => Right(NumF(n))
    case None if s.startsWith("(") && s.endsWith(")") =>
      val body = s.substring(1, s.length - 1)
      body.splitAt(2) match
        case ("+ ", args) => split(args).map(AddF(_, _))
        case ("* ", args) => split(args).map(MulF(_, _))
        case _            => Left(s"unknown operator in '$s'")
    case None => Left(s"not a term: '$s'")

val parse = Schemes.hyloM[[x] =>> Either[String, x], TermF, String, Term](
  layer,
  Review[Either[String, Term], Term](Right(_)).andThen(TermF.basis.embed),
)
```

```scala mdoc
parse.get("(+ 1 (* 2 3))")
parse.get("(+ 1 (* 2 3)")
parse.get("(- 1 2)")
```

### The codec

The two halves make one optic from text to terms: a parse that may fail, and a render that
always succeeds. `Optional.conditional` builds it as a `ConditionalOptional[String, String, Term]`
(source, error, focus): a failed parse is not just a miss but a rejection carrying the parser's
message, so a write to text that does not parse is refused with the reason. As a `given`, the codec
is used through the text itself: `s.getOption[Term]`, `s.read[String, Term]` (error type, then
focus type), and `s.write[String, Term](f)`.

```scala mdoc:silent
given codec: ConditionalOptional[String, String, Term] = Optional.conditional[String, String, Term](
  s => parse.get(s).left.map(Conditional.reject),
  (_, t) => t.get[String],
)
```

```scala mdoc
"(* 6 7)".getOption[Term]
"(* 6 7)".write[String, Term](_ => Term.Add(Term.Num(1), Term.Num(2)))
"(* 6 7)".read[String, Term]
"(- 1 2)".read[String, Term]
"(+ 1 (* 2 3)".write[String, Term](_ => Term.Num(0)).toEither.left.map(_.toChain.toList)
```

A read that does not parse is `None` from `getOption`; `read` keeps the reason:
`Some(term)` on a hit, the rejection with the parser's message otherwise (a lenient miss would be
`None`, which this codec never returns). A write is a `Conditional[String, String]`: the rendered text, or
that same rejection. Both schemes are stack-safe, so no nesting depth overflows the stack. This
small parser cuts a new substring at every level, so its cost grows with the square of the depth;
a production parser would pass an offset into the text instead.

**Laws.** Render then parse gives the term back: the parser reads exactly what the renderer
writes. Parse then render gives the same text back only because the parser rejects every other
spelling of a term: accept `( + 1 2 )` too and a write through `codec` changes the spelling of
text it never meant to edit. To check your own codec, run eo-laws' `ConditionalWriteTests` with a
generator of canonical text.

## Constructor prisms from the basis

`basis.prism` focuses one case of the pattern functor: `TermF.basis.prism[AddF[Term]]` is a prism
`Term ⇀ AddF[Term]`, with no code of your own. A hit is the node's layer, a miss leaves the term
alone, and a build goes back through the basis's `embed`:

```scala mdoc:silent
given add: MendTearPrism[Term, Term, AddF[Term], AddF[Term]] = TermF.basis.prism[AddF[Term]]
val left = lens[AddF[Term]](_.l)
```

```scala mdoc
// Typed as Term: the given is found by the value's static type, and
// `Term.Num(7)` alone is a `Term.Num`.
val sum: Term = Term.Add(Term.Num(1), Term.Num(2))
val seven: Term = Term.Num(7)

sum.getOption[AddF[Term]]
seven.getOption[AddF[Term]]
```

These compose with the codec like any other optic. Here is an edit to the left operand of a
top-level addition, made through the text. The total part goes last, lifted with
`.conditional[String]` so it shares the codec's error type. The parse runs once, the render once,
text that is not an addition passes through unchanged, and text that does not parse is refused
with the parser's message. The composite stays a named optic: it focuses a `Term` in a `String`,
the pair the `codec` given already holds.

```scala mdoc
val leftOfSum = codec.andThen(add.andThen(left).conditional[String])

leftOfSum.replace(Term.Num(9))("(+ 1 (* 2 3))")
leftOfSum.replace(Term.Num(9))("(* 1 2)")
leftOfSum.getOption("(+ (* 4 5) 6)").map(_.get[String])
leftOfSum.replace(Term.Num(9))("(+ 1 2").toEither.left.map(_.toChain.toList)
```

## Validate every node, report every failure: `transformC`

The basis also gives a `Plated[Term]`, so core's whole-tree combinators apply. Say every number
must stay under 100. `Plated.transformM` in `Either` stops at the first number over the limit.
`Plated.transformC` takes a rewrite returning `Conditional[E, Term]` and keeps going, collecting
every refusal:

```scala mdoc:silent
given Plated[Term] = Basis.plated[TermF, Term]

val under100: Term => Conditional[String, Term] = {
  case Term.Num(n) if n >= 100 => Conditional.reject(s"$n is too large")
  case t                       => t
}

val term = parse.get("(+ (* 500 2) (+ 3 300))").toOption.get
```

```scala mdoc
Plated.transformC(under100)(term).toEither.left.map(_.toChain.toList)
Plated.transformM[[x] =>> Either[String, x], Term](under100(_).toEither.left.map(_.head))(term)
```

Siblings accumulate: `500` and `300` sit in different branches, and both are reported, in the
order a left-to-right walk meets them. The spine short-circuits: a node whose children were
refused is not rebuilt, and the rewrite is not called on it, because it has no rewritten
children to work on. So the failures are exactly those of the lowest refusing node on each branch.

The rewrite can also change the tree. This one folds every operation whose operands are numbers,
and refuses a result over the limit. A plain `Term => Term` is already a
`Term => Conditional[E, Term]`, so with a rewrite that never refuses, `transformC` is `transform`:

```scala mdoc:silent
val fold: Term => Conditional[String, Term] = {
  case Term.Add(Term.Num(a), Term.Num(b)) => under100(Term.Num(a + b))
  case Term.Mul(Term.Num(a), Term.Num(b)) => under100(Term.Num(a * b))
  case t                                  => under100(t)
}
```

```scala mdoc
Plated.transformC(fold)(parse.get("(+ (* 4 5) (+ 6 7))").toOption.get)
Plated.transformC(fold)(parse.get("(+ (* 40 5) (* 6 70))").toOption.get).toEither.left.map(_.toChain.toList)
```

`transformC` runs on any `Plated`. A `generics.plate[S]` derivation, `Plated[Json]` from
eo-circe and the Spark schema kit's `Plated[Schemas.Node]` all have it. It is stack-safe like
`transform`.

## Where these sit

In the [family taxonomy](../optics/README.md#family-taxonomy), `codec` is a fallible optional: a
read that can fail with a reason and a write that here never refuses (see
[Fallible optics](../optics/conditional.md#fallible-optics)). A codec whose render can also refuse
returns a rejection from that write; `Prism.conditional` builds the same shape as a
`ConditionalPrism` when the build needs no source text. `basis.prism` is the same optic as
`basis.iso.andThen(prism[TermF[Term], AddF[Term]])`, built in one step. `basis.iso`, the `Basis`
as the iso `Term ≅ TermF[Term]`, fills the multiple-focus, total-source cell: its read half is
the `project` fold and its build half the `embed` unfold.
`transformC` is the recursive form of the *fallible each* cell, `Traversal#conditional`'s
all-or-nothing write applied at every depth.

## The type and its pattern functor

The recursion schemes need the tree's **pattern functor**: the same type with each recursive
position replaced by a type parameter. You declare it; `Basis.traverse` and `Basis.derived` write
its `Traverse` and the `Basis` that says how one node splits into one layer and back.
[Recursion schemes](../optics/schemes.md#pattern-functors-and-basis) covers the rules and what
the derived code looks like.

```scala mdoc:compile-only
import scala.annotation.tailrec
import cats.Traverse
import dev.constructive.eo.data.Conditional
import dev.constructive.eo.generics.lens
import dev.constructive.eo.optics.{Plated, Prism, Review, Unfold}
import dev.constructive.eo.optics.Optic.*
import dev.constructive.eo.schemes.{Basis, Schemes}

enum Term:
  case Num(n: Int)
  case Add(l: Term, r: Term)
  case Mul(l: Term, r: Term)

enum TermF[+A]:
  case NumF(n: Int) extends TermF[Nothing]
  case AddF(l: A, r: A)
  case MulF(l: A, r: A)

object TermF:
  given Traverse[TermF] = Basis.traverse
  given basis: Basis[TermF, Term] = Basis.derived

import TermF.{AddF, MulF, NumF}
```
