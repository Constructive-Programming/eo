package dev.constructive.eo

import dev.constructive.eo.data.Conditional

/** Byte-level JSON optics over jsoniter-scala: `JsoniterPrism` and `JsoniterTraversal` focus a
  * JSONPath '''directly in the encoded byte buffer''' — scanning for the span, decoding only the
  * focused slice, and splicing writes back — so reads and writes never materialise the full
  * document AST.
  *
  * The typed entry point is `JsoniterPrism[A]` — the root `Prism[Array[Byte], A]`:
  *
  * {{{
  *   val streetP: JsoniterPrism[String] =
  *     JsoniterPrism[Person].field(_.address).field(_.street)
  *   streetP.modify(_.toUpperCase)(personBytes)
  *   // → Array[Byte] with .address.street upper-cased —
  *   //   no Person ever materialised, only the String leaf decoded.
  * }}}
  *
  * A document that sits inside a larger buffer is read in place, without copying it out first:
  * `streetP.inPlace.getOption(JsonSlice(buffer, offset, length))` — or drill in place from the
  * start, `JsoniterPrism.inPlace[Person].address.street`. Nothing is copied, so the array must not
  * change while the slice is in use, and a slice keeps the whole array reachable (see `JsonSlice`).
  */
package object jsoniter:

  /** A write's result: the written value, or the refusal. For private signatures only: printed
    * types keep an alias's name, so public ones spell out `Conditional[JsoniterFailure, _]`.
    */
  private type Written[A] = Conditional[JsoniterFailure, A]
