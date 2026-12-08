package dev.constructive.eo

/** Kyo integration: a `TypeMap` service lens (`service`), `Env.focus` / `Layer.focus`, focus
  * operations on `Var` (`Var.getFocus`, `Var.updateFocus`, …), prisms on `Maybe` and `Result`, and
  * `Record.iso[T]` / `Record.lens[F]("name")` between case classes or named tuples and kyo
  * `Record`s. The `schema` sub-package covers kyo-schema, an '''Optional''' dependency.
  */
package object kyo
