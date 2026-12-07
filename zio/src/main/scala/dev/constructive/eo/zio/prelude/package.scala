package dev.constructive.eo.zio

/** zio-prelude integration: [[dev.constructive.eo.zio.prelude.Validations]] focuses a
  * `ZValidation`, with `success` (an `Optional` on the success value, keeping the log) and
  * `eachFailure` (a traversal over the errors that may change their type). zio-prelude is an
  * '''Optional''' dependency of `eo-zio`.
  */
package object prelude
