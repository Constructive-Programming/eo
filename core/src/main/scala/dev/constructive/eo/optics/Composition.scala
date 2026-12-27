package dev.constructive.eo
package optics

import scala.annotation.implicitNotFound

/** How an `O` composes with an `I`, and into what: the rule behind [[Optic.andThen]].
  *
  * A rule is a given kept beside the class it produces, and its operands' types say when it
  * applies. The rules here are `inline`, so each call site gets a class or a lambda of its own. A
  * module, or a client, adds one by putting a given in the companion of its own optic.
  *
  * Several rules may fit a pair. Each `…Shape` trait holds the rules that produce one shape and
  * extends the trait that yields to it, so the order is, first to last: one side only builds, one
  * side only reads, one focus, many foci, write-only, and any two optics through their carriers.
  */
@implicitNotFound(
  "These optics do not compose: ${O} with ${I}. They read or build different types."
)
class Composition[-O, -I, +R](val join: (O, I) => R)

object Composition extends UnfoldShape:

  /** A rule that also asks for evidence about its operands. Invariant: the compiler then infers
    * each operand's own class, not the bound of its type parameter, and the `inline` members of
    * that class expand.
    */
  final class Exact[O, I, +R](join: (O, I) => R) extends Composition[O, I, R](join)

  /** `outer ∘ inner`, in a lambda of its own that holds the two functions. Rules pass the function
    * an optic stores, not the optic: in a chain that is one field less to load per level
    * (`GetterBench.eoGet_6`, `ReviewBench.eoReverseGet_6`).
    */
  private[optics] inline def fuse[A, B, C](outer: B => C, inner: A => B): A => C =
    val f = outer
    val g = inner
    a => f(g(a))
