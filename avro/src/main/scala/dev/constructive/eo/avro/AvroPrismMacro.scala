package dev.constructive.eo.avro

import scala.quoted.*

import dev.constructive.eo.generics.MacroSelectors

/** Macros backing the drilling sugar on [[AvroPrism]] and [[AvroTraversal]] — `.field(_.x)`,
  * `selectDynamic`, `.at(i)`, `.union[Branch]`, `.each`, `.fields(...)`. Mirror of
  * `circe.JsonPrismMacro`, with two-given codec summoning (`AvroEncoder + AvroDecoder`) collapsed
  * to one [[AvroCodec]] wrapper. Uses `'{ this }` rather than `'this` (scalafix-parser limitation).
  */
private[avro] object AvroPrismMacro:

  /** Build a child `AvroPrism[B]` from a parent `AvroPrism[A]` via a compile-time selector
    * `(_.field)` plus an in-scope [[AvroCodec]]`[B]`.
    */
  def fieldImpl[A: Type, B: Type](
      parent: Expr[AvroPrism[A]],
      selector: Expr[A => B],
      codecB: Expr[AvroCodec[B]],
  )(using q: Quotes): Expr[AvroPrism[B]] =
    import quotes.reflect.*

    val name: String = MacroSelectors.extractFieldName(selector.asTerm).getOrElse {
      report.errorAndAbort(
        "AvroPrism.field: selector must be a single-field accessor like `_.fieldName`.\n"
          + "Nested paths are not yet supported inside a single call;\n"
          + "chain them: `.field(_.a).field(_.b)`.\n"
          + s"Got: ${selector.asTerm.show}"
      )
    }
    MacroSelectors.requireCaseField[A]("AvroPrism.field", name)
    val declIdx = declIndexOf[A](name)

    widenFieldCall[A, B, AvroPrism](parent, name, declIdx, codecB)

  /** Macro for `.at(i)`. Verifies `A <: Iterable`, extracts the element type, summons the codec,
    * emits `widenPathIndex`.
    */
  def atImpl[A: Type](
      parent: Expr[AvroPrism[A]],
      iE: Expr[Int],
  )(using q: Quotes): Expr[Any] =
    val elemTpe = MacroSelectors.iterableElementType[A]("AvroPrism.at")

    elemTpe.asType match
      case '[b] =>
        val codecB = summonCodec[b](
          s"AvroPrism.at: no given AvroCodec[${Type
              .show[b]}] in scope for the element type of ${Type.show[A]}."
        )
        '{ $parent.widenPathIndex[b]($iE)(using $codecB) }

  /** `.union[Branch]` — drill into one alternative of a union-shaped focus. Supported parent
    * shapes: `Option[T]` (user writes `.union[T]`), sealed traits, Scala 3 `enum`, and Scala 3
    * untagged unions `A | B | C` (`Branch` must be one of the members). Branch identifier resolves
    * at runtime off `AvroCodec[Branch].schema.getFullName` (robust against kindlings naming drift).
    */
  def unionImpl[A: Type, B: Type](
      parent: Expr[AvroPrism[A]]
  )(using q: Quotes): Expr[Any] =
    val codecB = validateUnionBranch[A, B]("AvroPrism")
    // Branch name resolved at runtime off the codec schema (robust against kindlings naming).
    '{
      val branchName: String = $codecB.schema.getFullName
      $parent.widenPathUnion[B](branchName)(using $codecB)
    }

  /** Traversal counterpart to [[unionImpl]] — narrows the per-element focus to one union branch by
    * appending a [[PathStep.UnionBranch]] to the suffix. Same validation as the prism path.
    */
  def unionTraversalImpl[A: Type, B: Type](
      parent: Expr[AvroTraversal[A]]
  )(using q: Quotes): Expr[Any] =
    val codecB = validateUnionBranch[A, B]("AvroTraversal")
    '{
      val branchName: String = $codecB.schema.getFullName
      $parent.widenSuffixUnion[B](branchName)(using $codecB)
    }

  /** Shared `.union[Branch]` validation for the prism and traversal paths. Confirms the parent
    * focus `A` is a union-shaped type (`Option[T]`, sealed trait, Scala 3 `enum`, or an untagged
    * union `A | B | C`) with `B` as a valid alternative, and summons `AvroCodec[B]`. `label` names
    * the caller in diagnostics (`"AvroPrism"` / `"AvroTraversal"`).
    */
  private def validateUnionBranch[A: Type, B: Type](
      label: String
  )(using q: Quotes): Expr[AvroCodec[B]] =
    import quotes.reflect.*

    val aTpe = TypeRepr.of[A].dealias
    val bTpe = TypeRepr.of[B].dealias

    // Flatten a (possibly nested) Scala 3 untagged union `A | B | C` into its leaf members.
    def unionMembers(t: TypeRepr): List[TypeRepr] =
      t.dealias match
        case OrType(l, r) => unionMembers(l) ++ unionMembers(r)
        case other        => List(other)

    // Option[T]: kindlings emits union<null, T>; the user writes .union[T].
    val optionElemTpe: Option[TypeRepr] =
      aTpe match
        case AppliedType(tycon, elem :: Nil) if tycon =:= TypeRepr.of[Option] =>
          Some(elem.dealias.widen)
        case _ => None

    aTpe match
      // Scala 3 untagged union `A | B | C`: verify Branch is one of the members. Kindlings derives
      // the same UNION<members...> schema as a sealed trait, so runtime resolution off the branch
      // codec's getFullName (below) is identical — only the compile-time shape check differs.
      case OrType(_, _) =>
        val members = unionMembers(aTpe)
        val matched = members.exists(t => bTpe =:= t || bTpe =:= t.widen)
        if !matched then
          val knownNames = members.map(_.show).mkString(" | ")
          report.errorAndAbort(
            s"$label.union[${Type.show[B]}]: ${Type.show[B]} is not a member of the union"
              + s" ${Type.show[A]}. Members: $knownNames."
          )

      case _ if optionElemTpe.isDefined =>
        val elem = optionElemTpe.get
        if !(bTpe =:= elem) then
          report.errorAndAbort(
            s"$label.union[${Type.show[B]}]: parent focus is Option[${elem.show}];"
              + s" the only valid branch is ${elem.show} (got ${Type.show[B]})."
          )

      case _ =>
        // Sealed trait / Scala 3 enum: verify Branch is among the direct children.
        val aSym = aTpe.typeSymbol
        val isSealed = aSym.flags.is(Flags.Sealed)
        val isEnum = aSym.flags.is(Flags.Enum)
        if !isSealed && !isEnum then
          report.errorAndAbort(
            s"$label.union[${Type.show[B]}]: parent focus ${Type.show[A]} is not a union-shaped"
              + " type. Expected: a sealed trait, a Scala 3 `enum`, an untagged union `A | B`, or"
              + " `Option[T]`."
          )

        val children: List[Symbol] = aSym.children
        if children.isEmpty then
          report.errorAndAbort(
            s"$label.union[${Type.show[B]}]: ${Type.show[A]} has no direct children;"
              + " cannot resolve a union alternative."
          )

        val childTypes: List[TypeRepr] = children.map(c => c.typeRef.dealias)
        val matched = childTypes.exists(t => bTpe =:= t || bTpe =:= t.widen)
        if !matched then
          val knownNames = children.map(_.name).mkString(", ")
          report.errorAndAbort(
            s"$label.union[${Type.show[B]}]: ${Type.show[B]} is not a known alternative"
              + s" of ${Type.show[A]}. Known alternatives: $knownNames."
          )

    summonCodec[B](
      s"$label.union[${Type.show[B]}]: no given AvroCodec[${Type.show[B]}] in scope."
        + s" Derive one via `given AvroCodec[${Type.show[B]}] = AvroCodec.derived` (which"
        + " auto-summons kindlings' AvroEncoder / AvroDecoder / AvroSchemaFor)."
    )

  /** `.each` — emits `toTraversal[B]` over `A`'s element type. */
  def eachImpl[A: Type](
      parent: Expr[AvroPrism[A]]
  )(using q: Quotes): Expr[Any] =
    val elemTpe = MacroSelectors.iterableElementType[A]("AvroPrism.each")

    elemTpe.asType match
      case '[b] =>
        val codecB = summonCodec[b](
          s"AvroPrism.each: no given AvroCodec[${Type
              .show[b]}] in scope for the element type of ${Type.show[A]}."
        )
        '{ $parent.toTraversal[b](using $codecB) }

  /** Traversal counterpart to [[fieldImpl]] — extends the suffix by a named field. */
  def fieldTraversalImpl[A: Type, B: Type](
      parent: Expr[AvroTraversal[A]],
      selector: Expr[A => B],
      codecB: Expr[AvroCodec[B]],
  )(using q: Quotes): Expr[AvroTraversal[B]] =
    import quotes.reflect.*

    val name: String = MacroSelectors.extractFieldName(selector.asTerm).getOrElse {
      report.errorAndAbort(
        "AvroTraversal.field: selector must be a single-field accessor like `_.fieldName`.\n"
          + "Nested paths are not yet supported inside a single call;\n"
          + "chain them: `.field(_.a).field(_.b)`.\n"
          + s"Got: ${selector.asTerm.show}"
      )
    }
    MacroSelectors.requireCaseField[A]("AvroTraversal.field", name)
    val declIdx = declIndexOf[A](name)

    widenFieldCall[A, B, AvroTraversal](parent, name, declIdx, codecB)

  /** Traversal counterpart to [[atImpl]] — extends the suffix by an array index. */
  def atTraversalImpl[A: Type](
      parent: Expr[AvroTraversal[A]],
      iE: Expr[Int],
  )(using q: Quotes): Expr[Any] =
    val elemTpe = MacroSelectors.iterableElementType[A]("AvroTraversal.at")

    elemTpe.asType match
      case '[b] =>
        val codecB = summonCodec[b](
          s"AvroTraversal.at: no given AvroCodec[${Type
              .show[b]}] in scope for the element type of ${Type.show[A]}."
        )
        '{ $parent.widenSuffixIndex[b]($iE)(using $codecB) }

  /** `.fields(_.a, _.b, ...)` on either optic — multi-field focus. Validates arity ≥ 2,
    * duplicate-ness, known fields, non-nested; synthesises an NT in SELECTOR order, summons
    * `AvroCodec[NT]`, emits [[AvroFieldDrill.toFields]]. Mirrors `JsonPrismMacro.fieldsImpl`;
    * validation + SELECTOR-order NamedTuple synthesis live in the shared
    * `MacroSelectors.fieldsSelectorNT` (eo-generics); this stub owns the module-specific parts: the
    * [[AvroCodec]] summon (vs circe's `Encoder` / `Decoder` pair, with the hint pointing at
    * `AvroCodec.derived`) and the decl-index array (schema field names resolve by position at
    * construction time — issue #35).
    */
  def fieldsCall[A: Type, S[_]: Type](
      who: String,
      selectorsE: Expr[Seq[A => Any]],
      parent: Expr[AvroFieldDrill[A, S]],
  )(using q: Quotes): Expr[Any] =
    val (selectedNames, declIdxs, ntTpe) = MacroSelectors.fieldsSelectorNT[A](who, selectorsE)
    ntTpe.asType match
      case '[nt] =>
        val codecNT = summonCodec[nt](
          s"$who[${Type.show[A]}]: no given AvroCodec[${Type.show[nt]}] in scope."
            + s" Derive one via `given AvroCodec[${Type.show[nt]}] = AvroCodec.derived` (which"
            + " auto-summons kindlings' AvroEncoder / AvroDecoder / AvroSchemaFor)."
        )
        val namesExpr: Expr[Array[String]] =
          '{ Array[String](${ Varargs(selectedNames.map(Expr(_))) }*) }
        val declIdxsExpr: Expr[Array[Int]] =
          '{ Array[Int](${ Varargs(declIdxs.map(Expr(_))) }*) }
        '{
          $parent.toFields[nt](
            $namesExpr,
            $declIdxsExpr,
            ${ Expr(caseNamesOf[A]) },
            ${ slotsOf[A] },
          )(using $codecNT)
        }

  // ---- Shared helpers ----------------------------------------------------------

  /** `selectDynamic` on either optic (`codecPrism[Person].name`): looks `name` up on `A`'s case
    * fields, summons `AvroCodec[B]`, emits [[AvroFieldDrill.widenField]]. Returns `Expr[Any]` so
    * `transparent inline` refines per call site.
    */
  def selectFieldCall[A: Type, S[_]: Type](
      who: String,
      parent: Expr[AvroFieldDrill[A, S]],
      nameE: Expr[String],
  )(using q: Quotes): Expr[Any] =
    val (name, declIdx, fieldTpe) = MacroSelectors.caseFieldType[A](who, nameE)
    fieldTpe.asType match
      case '[b] =>
        val codecB = summonCodec[b](
          s"$who: no given AvroCodec[${Type.show[b]}] in scope for field '$name' of ${Type.show[A]}."
        )
        widenFieldCall[A, b, S](parent, name, declIdx, codecB)

  /** The one [[AvroFieldDrill.widenField]] emission, for `.field` and `selectDynamic` on both. */
  private def widenFieldCall[A: Type, B: Type, S[_]: Type](
      parent: Expr[AvroFieldDrill[A, S]],
      name: String,
      declIdx: Int,
      codecB: Expr[AvroCodec[B]],
  )(using q: Quotes): Expr[S[B]] =
    '{
      $parent.widenField[B](
        ${ Expr(name) },
        ${ Expr(declIdx) },
        ${ Expr(caseNamesOf[A]) },
        ${ slotsOf[A] },
      )(using $codecB)
    }

  /** The parent's sentinel-synthesiser for the differential codec probe (issue #100), or `None`.
    *
    * `None` in two situations, both of them ordinary: the parent is not a case class (a NamedTuple
    * parent has no case fields, so there is nothing to perturb), and the parent's case-field types
    * have no [[AvroProbe]] chain — an opaque or refined field type, a recursive ADT, a type with no
    * `Mirror` — which makes `Slots`'s all-or-nothing derivation drop out of implicit scope. Either
    * way the probe abstains at the `widenField` / `toFields` call and resolution falls back to the
    * name-then-position rule, which is the invariant this machinery must never break.
    */
  private def slotsOf[A: Type](using q: Quotes): Expr[Option[AvroProbe.Slots[A]]] =
    if caseNamesOf[A].isEmpty then '{ None }
    else
      Expr.summon[AvroProbe.Slots[A]] match
        case Some(slots) => '{ Some($slots) }
        case None        => '{ None }

  /** Declaration index of case field `name` in `A` (`-1` when `A` isn't a case class / has no such
    * case field — a NamedTuple parent, say). Fed to the widen helpers so schema field names resolve
    * by position; `-1` makes them fall back to the literal name (issue #35).
    */
  private def declIndexOf[A: Type](name: String)(using q: Quotes): Int =
    import quotes.reflect.*
    TypeRepr.of[A].dealiasKeepOpaques.typeSymbol.caseFields.indexWhere(_.name == name)

  /** `A`'s case-field names in declaration order (`Nil` when `A` isn't a case class — a NamedTuple
    * parent, say). Emitted as a compile-time literal list beside the declaration index so
    * construction-time resolution can check whether the codec's schema names the WHOLE case-field
    * list before it trusts any one of them (issue #95). `Nil` abstains, leaving position in charge.
    */
  private def caseNamesOf[A: Type](using q: Quotes): List[String] =
    import quotes.reflect.*
    TypeRepr.of[A].dealiasKeepOpaques.typeSymbol.caseFields.map(_.name)

  /** Summon `AvroCodec[B]` with a caller-supplied error message. */
  private def summonCodec[B: Type](
      errorMsg: String
  )(using q: Quotes): Expr[AvroCodec[B]] =
    import quotes.reflect.*
    Expr.summon[AvroCodec[B]].getOrElse(report.errorAndAbort(errorMsg))

end AvroPrismMacro
