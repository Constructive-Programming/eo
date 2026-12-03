package dev.constructive.eo

/** Recursion schemes as composable optics: `Schemes.cata` (fold), `Schemes.ana` (unfold),
  * `Schemes.hylo` (refold) and the rest over a pattern functor with a `Basis`, plus
  * `Schemes.untyped` over any type with a `Plated` instance — stack-safe, expressed as eo optics so
  * they compose with the rest of the library.
  */
package object schemes
