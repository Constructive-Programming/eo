package dev.constructive.eo.kyo

/** kyo-schema integration: a kyo-schema `Focus` becomes a Lens, Optional or Traversal (`.lens`,
  * `.toOptional`, `.traversal`); `Schema.prism` / `Schema.stringPrism` are prisms onto encoded
  * bytes or text; [[dev.constructive.eo.kyo.schema.StructureValues]] holds optics over the untyped
  * `Structure.Value` tree (constructor prisms, `field` / `at` / `key` / `each` / `variant`
  * navigation, `Plated`, and `Schema.valuePrism` from typed values). kyo-schema is an
  * '''Optional''' dependency of `eo-kyo`.
  */
package object schema
