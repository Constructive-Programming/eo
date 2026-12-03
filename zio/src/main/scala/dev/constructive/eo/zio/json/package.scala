package dev.constructive.eo.zio

/** zio-json integration. [[dev.constructive.eo.zio.json.JsonValues]] holds optics over the
  * `zio.json.ast.Json` tree (constructor prisms, `field` / `at` / `each` navigation, `Plated`, and
  * the `text` String ↔ Json prism); `cursor.optional` turns a zio-json `JsonCursor` into an
  * `Optional`, and `codec.stringPrism` a `JsonCodec` into a String prism. zio-json is an
  * '''Optional''' dependency of `eo-zio`.
  */
package object json
