package dev.constructive.eo
package generics

import scala.quoted.Quotes

/** The base of eo's Hearth-backed macro implementations: Hearth's macro commons plus the names
  * every one of them uses (`Id` for `construct[Id]`, Hearth's `fp` instances), so an implementation
  * states only `import quotes.reflect.*` and its own logic.
  */
abstract private[eo] class HearthMacro(q: Quotes) extends _root_.hearth.MacroCommonsScala3(using q):
  export _root_.hearth.fp.Id
  export _root_.hearth.fp.instances.{*, given}

  import quotes.reflect.*

  /** The fields a value of the case class `tpe` is rebuilt from ([[ConstructorFields]]), or a
    * compile error prefixed by `macroName`.
    */
  protected def constructorFields(tpe: TypeRepr, macroName: => String): List[Symbol] =
    ConstructorFields.of(using quotes)(tpe.typeSymbol) { param =>
      report.errorAndAbort(
        s"$macroName: parameter '$param' of ${tpe.typeSymbol.name} is not a `val`, so a copy of a"
          + " value cannot carry it over. Declare it as a `val`."
      )
    }
