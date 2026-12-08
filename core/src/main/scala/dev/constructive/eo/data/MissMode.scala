package dev.constructive.eo
package data

/** What a fallible optic ([[optics.BiOptional]]) does when its focus is absent from the source.
  *
  * Both modes keep the ordinary miss arm (`Affine.Miss` or `BiAffine.Miss`) and differ only in the
  * value it passes through: the source itself, or a [[Rejection]] saying why the focus was not
  * found. A hit costs the same in either mode. The mode governs ABSENCE only: a focus that is there
  * but does not read ([[BiAffine.Unreadable]]) refuses a `modify` with its read failure in both
  * modes.
  */
enum MissMode:

  /** A miss is a rejection carrying the reason: a write that finds no focus is refused, so
    * `.modify` on a missing path reports it instead of returning the input.
    */
  case Strict

  /** A miss passes the source through unchanged: a write that finds no focus is a no-op, as for a
    * total `Optional`.
    */
  case Lenient
