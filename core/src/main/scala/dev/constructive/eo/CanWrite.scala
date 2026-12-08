package dev.constructive.eo

import data.Written

/** Capability: the `A` focus inside an `S` can be rewritten by a write that may be refused — the
  * consuming surface of a fallible optic ([[optics.BiOptional]]). Derived from [[CanModifyP]], so
  * any fallible optic in scope provides it.
  */
type CanWrite[S, E, A] = CanModifyP[S, Written[E, S], A, Written[E, A]]

extension [S](s: S)

  /** Rewrite the `A` focus inside `s` via the [[CanWrite]] instance in scope: the new `S`, or why
    * the write was refused. `f` may itself refuse by returning a rejection.
    */
  inline def write[A, E](f: A => Written[E, A])(using cw: CanWrite[S, E, A]): Written[E, S] =
    cw.modify(f)(s)
