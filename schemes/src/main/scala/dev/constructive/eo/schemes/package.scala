package dev.constructive.eo

/** Recursion schemes as composable optics: `Schemes.cata` (fold), `Schemes.ana` (unfold),
  * `Schemes.hylo` (refold) and the rest over a pattern functor with a `Basis` — for recursive types
  * you own, fused at the call site over a derived basis — plus `Schemes.untyped` for types that
  * only have a `Plated` instance. All stack-safe, expressed as eo optics so they compose with the
  * rest of the library.
  */
package object schemes
