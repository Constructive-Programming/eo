package dev.constructive.eo

import scala.quoted.Quotes

/** The fields a macro rebuilds a case class from. */
private[eo] object ConstructorFields:

  /** The fields of every parameter list of `cls`'s constructor, in order: `caseFields` has those of
    * the first list only (issue #228). A parameter of a later list that is not a `val` cannot be
    * read back from a value: `unreadable` reports it by name.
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
      if field.isNoSymbol || field.flags.is(Flags.PrivateLocal) then unreadable(param.name)
      else field
    }
