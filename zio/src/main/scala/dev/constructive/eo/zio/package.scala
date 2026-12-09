package dev.constructive.eo

/** ZIO 2 integration: optics over ZIO data types and focus operations on ZIO references. `service`
  * / `serviceFocus` / `focusLayer` read a service (or a focus of one) out of the environment;
  * `getFocus` / `updateFocus` / `setFocus` (and friends) on `Ref`, `Ref.Synchronized`, `TRef` and
  * `TMap` act through a capability in scope, the STM ones as one transaction;
  * [[dev.constructive.eo.zio.Chunks]] builds traversals over `Chunk`. Sub-packages `schema`, `json`
  * and `prelude` cover zio-schema, zio-json and zio-prelude, each an '''Optional''' dependency.
  */
package object zio
