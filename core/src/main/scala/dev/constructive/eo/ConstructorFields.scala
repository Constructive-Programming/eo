package dev.constructive.eo

import scala.quoted.Quotes

/** The fields a macro rebuilds a case class from. */
private[eo] object ConstructorFields:

  /** The fields of every parameter list of `cls`'s constructor, in order: `caseFields` has those of
    * the first list only (issue #228). A parameter of a later list that is not a `val` cannot be
    * read back from a value: `unreadable` reports it, given a message that names it. A context
    * bound is such a parameter, named by the compiler, so the message shows its type instead.
    */
  def of(using
      q: Quotes
  )(cls: q.reflect.Symbol)(
      unreadable: String => Nothing
  ): List[q.reflect.Symbol] =
    import q.reflect.*
    val later = cls.primaryConstructor.paramSymss.filterNot(_.exists(_.isTypeParam)).drop(1).flatten
    cls.caseFields ++ later.map { param =>
      val field = cls.fieldMember(param.name)
      if field.isNoSymbol || field.flags.is(Flags.PrivateLocal) then
        val (what, fix) =
          if param.name.startsWith("evidence$") then
            val bound = cls.typeRef.memberType(field).show(using Printer.TypeReprShortCode)
            (s"the context bound $bound", "Write it as a `(using val …)` parameter")
          else (s"parameter '${param.name}'", "Declare it as a `val`")
        unreadable(
          s"$what of ${cls.name} is not a `val`, so a copy of a value cannot carry it over. $fix."
        )
      else field
    }
