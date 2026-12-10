# Recursive codecs and validation

**The task:** a small calculator language written as S-expressions, `(+ 1 (* 2 3))`. Parse the
text into a tree, render a tree back to text, edit one branch of a parsed term without writing
the parser twice, and check every number in a term against a limit, reporting **every** number
that breaks it rather than stopping at the first.

All of this comes from three parts that eo already ships:

- a **codec prism**: a fallible parse (`Schemes.hyloM`) paired with a total render
  (`Schemes.cata`);
- **constructor prisms for free** from the `Basis` behind the schemes (`basis.iso`);
- a **fallible bottom-up rewrite** that collects every refusal (`Plated.transformC`).

The examples use one recursive type, `Term`, with its pattern functor `TermF` and the `Basis`
between them. Their definitions are in the [last section](#the-type-and-its-pattern-functor).

```scala mdoc:invisible:reset-object
import scala.annotation.tailrec
import cats.{Applicative, Eval, Traverse}
import dev.constructive.eo.data.Conditional
import dev.constructive.eo.generics.{lens, prism}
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
  given Traverse[TermF] with
    def traverse[G[_], A, B](fa: TermF[A])(f: A => G[B])(using G: Applicative[G]): G[TermF[B]] =
      fa match
        case n @ NumF(_) => G.pure(n)
        case AddF(l, r)  => G.map2(f(l), f(r))(AddF(_, _))
        case MulF(l, r)  => G.map2(f(l), f(r))(MulF(_, _))
    def foldLeft[A, B](fa: TermF[A], b: B)(f: (B, A) => B): B =
      fa match
        case NumF(_)    => b
        case AddF(l, r) => f(f(b, l), r)
        case MulF(l, r) => f(f(b, l), r)
    def foldRight[A, B](fa: TermF[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      fa match
        case NumF(_)    => lb
        case AddF(l, r) => f(l, f(r, lb))
        case MulF(l, r) => f(l, f(r, lb))

  given basis: Basis[TermF, Term] = Basis(
    project = {
      case Term.Num(n)    => NumF(n)
      case Term.Add(l, r) => AddF(l, r)
      case Term.Mul(l, r) => MulF(l, r)
    },
    embed = {
      case NumF(n)    => Term.Num(n)
      case AddF(l, r) => Term.Add(l, r)
      case MulF(l, r) => Term.Mul(l, r)
    },
  )

import TermF.{AddF, MulF, NumF}
```

## A codec prism: parse with `hyloM`, render with `cata`

### Render with `cata`

Rendering is a fold, so it is `Schemes.cata`: each layer becomes text once its children have.
It returns a `Getter[Term, String]`.

```scala mdoc:silent
val render = Schemes.cata[TermF, Term, String](Unfold.algebra {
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
pair lawful (see [The prism](#the-prism)).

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

### The prism

The two halves make one prism from text to terms: a parse that may miss, and a render that
always succeeds.

```scala mdoc:silent
val codec = Prism.optional[String, Term](parse.get(_).toOption, render.get)
```

```scala mdoc
codec.getOption("(* 6 7)")
codec.reverseGet(Term.Add(Term.Num(1), Term.Num(2)))
```

`codec` keeps the reason a parse failed out of the prism (a miss is a miss); call `parse.get`
when you want the message. Both schemes are stack-safe, so no nesting depth overflows the
stack. This small parser cuts a new substring at every level, so its cost grows with the square
of the depth; a production parser would pass an offset into the text instead.

**Laws.** A prism needs `getOption(reverseGet(t)) == Some(t)`, and that holds here: the parser
reads back exactly what the renderer writes. It also needs `reverseGet(a) == s` whenever
`getOption(s) == Some(a)`. That holds only because the parser rejects every other spelling of a
term: accept `( + 1 2 )` too and the second law fails. To check your own codec, run eo-laws'
`PrismTests` with a generator of canonical text.

## Constructor prisms from the basis

`basis.iso` is the `Basis` as one optic, the iso `Term ≅ TermF[Term]`. Compose it with a prism
on one case of the pattern functor and you get a prism on that constructor of `Term`, with no
code of your own:

```scala mdoc:silent
val add = TermF.basis.iso.andThen(prism[TermF[Term], AddF[Term]])
val left = lens[AddF[Term]](_.l)
```

```scala mdoc
add.getOption(Term.Add(Term.Num(1), Term.Num(2)))
add.getOption(Term.Num(7))
```

These compose with the codec like any other optic. Here is an edit to the left operand of a
top-level addition, made through the text. The parse runs once, the render once, and text that is
not an addition passes through unchanged:

```scala mdoc
val leftOfSum = codec.andThen(add).andThen(left)

leftOfSum.replace(Term.Num(9))("(+ 1 (* 2 3))")
leftOfSum.replace(Term.Num(9))("(* 1 2)")
leftOfSum.getOption("(+ (* 4 5) 6)").map(render.get)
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

In the [family taxonomy](../optics/README.md#family-taxonomy), `codec` is a prism: a fallible
read with a total build. A codec whose render can also refuse is a `ConditionalPrism` (see
[Fallible optics](../optics/conditional.md#fallible-optics)). `basis.iso` fills the multiple-focus,
total-source cell: its read half is the `project` fold and its build half the `embed` unfold.
`transformC` is the recursive form of the *fallible each* cell, `Traversal#conditional`'s
all-or-nothing write applied at every depth.

## The type and its pattern functor

The recursion schemes need the tree's **pattern functor**: the same type with each recursive
position replaced by a type parameter. A `Basis` says how one node splits into one layer and
back; [Recursion schemes](../optics/schemes.md#pattern-functors-and-basis) covers it in full.

```scala mdoc:compile-only
import scala.annotation.tailrec
import cats.{Applicative, Eval, Traverse}
import dev.constructive.eo.data.Conditional
import dev.constructive.eo.generics.{lens, prism}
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
  given Traverse[TermF] with
    def traverse[G[_], A, B](fa: TermF[A])(f: A => G[B])(using G: Applicative[G]): G[TermF[B]] =
      fa match
        case n @ NumF(_) => G.pure(n)
        case AddF(l, r)  => G.map2(f(l), f(r))(AddF(_, _))
        case MulF(l, r)  => G.map2(f(l), f(r))(MulF(_, _))
    def foldLeft[A, B](fa: TermF[A], b: B)(f: (B, A) => B): B =
      fa match
        case NumF(_)    => b
        case AddF(l, r) => f(f(b, l), r)
        case MulF(l, r) => f(f(b, l), r)
    def foldRight[A, B](fa: TermF[A], lb: Eval[B])(f: (A, Eval[B]) => Eval[B]): Eval[B] =
      fa match
        case NumF(_)    => lb
        case AddF(l, r) => f(l, f(r, lb))
        case MulF(l, r) => f(l, f(r, lb))

  given basis: Basis[TermF, Term] = Basis(
    project = {
      case Term.Num(n)    => NumF(n)
      case Term.Add(l, r) => AddF(l, r)
      case Term.Mul(l, r) => MulF(l, r)
    },
    embed = {
      case NumF(n)    => Term.Num(n)
      case AddF(l, r) => Term.Add(l, r)
      case MulF(l, r) => Term.Mul(l, r)
    },
  )

import TermF.{AddF, MulF, NumF}
```
