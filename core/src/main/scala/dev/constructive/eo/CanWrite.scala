package dev.constructive.eo

import data.Conditional

/** Capability: the `A` focus inside an `S` can be rewritten by a write that may be refused — the
  * consuming surface of a fallible optic ([[optics.ConditionalOptional]]). Derived from
  * [[CanModifyP]], so any fallible optic in scope provides it.
  */
type CanWrite[S, E, A] = CanModifyP[S, Conditional[E, S], A, Conditional[E, A]]

extension [S](s: S)

  /** Rewrite the `A` focus inside `s` via the [[CanWrite]] instance in scope: the new `S`, or why
    * the write was refused. `f` may itself refuse by returning a rejection.
    */
  inline def write[E, A](f: A => Conditional[E, A])(using
      cw: CanWrite[S, E, A]
  ): Conditional[E, S] =
    cw.modify(f)(s)
