package dev.constructive.eo.zio

/** zio-schema integration. [[dev.constructive.eo.zio.schema.EoAccessorBuilder]] plugs into
  * zio-schema's own `AccessorBuilder` (a Lens per field, a Prism per case, a Traversal per
  * collection); [[dev.constructive.eo.zio.schema.DynamicValues]] holds optics over the untyped
  * `DynamicValue` tree (constructor prisms, `field` / `at` / `key` / `variant` / `each` navigation,
  * `Plated`); `schema.dynamicPrism` and `codec.prism` connect typed values to `DynamicValue` and to
  * encoded bytes. zio-schema is an '''Optional''' dependency of `eo-zio`.
  */
package object schema
