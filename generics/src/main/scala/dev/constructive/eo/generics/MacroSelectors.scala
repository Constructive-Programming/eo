package dev.constructive.eo.generics

import scala.annotation.tailrec
import scala.quoted.*

/** Quote-context selector-AST helpers shared between [[LensMacro]] and the `JsonPrismMacro` /
  * `AvroPrismMacro` cursor macros. All parse single-field selector lambdas (`_.fieldName`) and
  * validate non-duplicates; the per-macro divergence is just the error-message tag.
  */
object MacroSelectors:

  /** Wrapper-tolerant variant of [[extractSingleFieldName]] for the cursor macros' `.field(_.x)`
    * sugar: it strips `Inlined` / `Typed` around the lambda, around its `Select` body, AND around
    * the `Select`'s RECEIVER, which the strict form does not.
    *
    * '''Receiver-is-the-lambda-parameter is load-bearing (issue #95).''' This used to match
    * `Lambda(_, Select(_, name))` with ANY receiver, so a nested path `_.inner.y` —
    * `Select(Select(Ident(_), "inner"), "y")` — parsed as the single name `"y"` and every cursor
    * macro then resolved `y` on the PARENT. On a record that happens to carry a field of that name
    * (and an inner record always might) the result is a well-typed, perfectly lawful optic aimed at
    * the wrong field: silent corruption with no schema divergence involved, and the macros' own
    * "nested paths … chain them" abort unreachable for exactly the shape it was written for.
    * Rejecting the nested receiver here makes that abort fire.
    */
  def extractFieldName(using Quotes)(t: quotes.reflect.Term): Option[String] =
    import quotes.reflect.*
    @tailrec def unwrap(term: Term): Term =
      term match
        case Inlined(_, _, inner) => unwrap(inner)
        case Typed(inner, _)      => unwrap(inner)
        case other                => other
    unwrap(t) match
      case Lambda(_, body) =>
        unwrap(body) match
          case Select(receiver, name) =>
            unwrap(receiver) match
              case Ident(_) => Some(name)
              case _        => None
          case _ => None
      case _ => None

  /** Abort unless `name` is a case field of `A`.
    *
    * The other half of the cursor macros' selector rung (issue #95): a single-hop selector naming
    * something that is not a case field — `_.hashCode`, or a no-arg method on the case class — used
    * to be passed through as a LITERAL field name and become a runtime miss on the wire format. The
    * declaration index the resolvers ask for comes back `-1` for exactly those, and `-1` is also
    * the legitimate "this parent has no case fields" signal, so the two cannot be told apart
    * downstream. They are told apart here instead.
    *
    * Skipped when `A` has no case fields at all (a NamedTuple parent, say), which is the shape the
    * literal-name fallback exists for.
    */
  def requireCaseField[A: Type](using Quotes)(who: String, name: String): Unit =
    import quotes.reflect.*
    val known = TypeRepr.of[A].dealiasKeepOpaques.typeSymbol.caseFields.map(_.name)
    if known.nonEmpty && !known.contains(name) then
      report.errorAndAbort(
        s"$who: '$name' is not a case field of ${Type.show[A]}."
          + s" Known fields: ${known.mkString(", ")}."
      )

  /** The single element type of a Scala collection type `A` (via its `Iterable` base type), or
    * abort with a `who`-tagged error. Shared by the cursor macros' `.at` / `.each` sugar.
    */
  def iterableElementType[A: Type](
      who: String
  )(using q: Quotes): q.reflect.TypeRepr =
    import quotes.reflect.*
    val aTpe = TypeRepr.of[A]
    val iterSym = TypeRepr.of[Iterable[Any]].typeSymbol
    aTpe.baseType(iterSym) match
      case AppliedType(_, elem :: Nil) => elem.widen
      case _                           =>
        report.errorAndAbort(
          s"$who: expected a Scala collection (Vector / List / Seq / …) with a single element type; got ${Type
              .show[A]}."
        )

  /** Strips `Inlined` / `Typed` wrappers and peeks inside the lambda body for a single `Select`
    * whose receiver is exactly the lambda parameter (an `Ident`). Receiver-is-Ident is load-bearing
    * — nested paths like `_.a.b` parse as `Select(Select(Ident(_), "a"), "b")` and fall through to
    * `None` so each macro can produce its own "nested paths" message.
    */
  def extractSingleFieldName(using Quotes)(t: quotes.reflect.Term): Option[String] =
    extractFieldPath(t).collect { case name :: Nil => name }

  /** The selected names of a path `_.a.b.c`, outermost first; `None` when the body is anything but
    * selections from the lambda parameter.
    */
  private[generics] def extractFieldPath(using
      Quotes
  )(t: quotes.reflect.Term): Option[List[String]] =
    import quotes.reflect.*
    @tailrec def hops(body: Term, inner: List[String], root: String): Option[List[String]] =
      body match
        case Inlined(_, _, term) => hops(term, inner, root)
        case Typed(term, _)      => hops(term, inner, root)
        // `_.name.length`: a Java `()` method. Kept as a step, so the caller's error names it.
        case Apply(term, Nil)                => hops(term, inner, root)
        case Select(receiver, name)          => hops(receiver, name :: inner, root)
        case Ident(`root`) if inner.nonEmpty => Some(inner)
        case _                               => None
    t match
      case Inlined(_, _, inner)       => extractFieldPath(inner)
      case Typed(inner, _)            => extractFieldPath(inner)
      case Lambda(param :: Nil, body) => hops(body, Nil, param.name)
      case _                          => None

  /** Reject duplicate field names; aborts on the first duplicate. The `who` tag prefixes the
    * message.
    */
  def reportDuplicateSelectors(using
      Quotes
  )(
      who: String,
      resolved: List[(Int, String)],
  ): Unit =
    import quotes.reflect.*
    val byName: Map[String, List[Int]] = resolved.groupMap(_._2)(_._1)
    byName.find(_._2.sizeIs > 1).foreach {
      case (name, positions) =>
        val sorted = positions.sorted
        report.errorAndAbort(
          s"$who: duplicate field selector '$name' at positions"
            + s" ${sorted.mkString(", ")}. Each field may appear at most once."
        )
    }

  /** Resolve single-hop selectors to `(position, fieldName)`, aborting on a nested path or an
    * unknown field. Shared by the lens and `.fields` derivations; the `who` tag carries the
    * caller's error-message prefix.
    */
  def resolveSingleHopSelectors(using
      Quotes
  )(
      who: String,
      selectors: List[Expr[Any]],
      knownFields: List[String],
      typeShown: String,
  ): List[(Int, String)] =
    import quotes.reflect.*
    selectors.zipWithIndex.map { (sel, i) =>
      val name = extractSingleFieldName(sel.asTerm).getOrElse {
        report.errorAndAbort(
          s"$who: selector at position $i must be a single-field"
            + " accessor like `_.fieldName`. Nested paths (e.g. `_.a.b`) are not yet supported."
            + s" Got: ${sel.asTerm.show}"
        )
      }
      if !knownFields.contains(name) then
        report.errorAndAbort(
          s"$who: '$name' is not a field of $typeShown."
            + s" Known fields: ${knownFields.mkString(", ")}."
        )
      (i, name)
    }

  /** Validate a Dynamic-sugar literal field name against `A`'s case-class schema. Returns the field
    * name, its declaration index in `A`, and its widened TypeRepr; aborts with a `who`-tagged error
    * when the name isn't a compile-time literal or `A` has no such case field. Shared backbone of
    * the cursor macros' `selectDynamic` sugar — the caller owns the module-specific codec summon +
    * emit.
    */
  def caseFieldType[A: Type](using
      q: Quotes
  )(
      who: String,
      nameE: Expr[String],
  ): (String, Int, q.reflect.TypeRepr) =
    import quotes.reflect.*
    val name: String = nameE.value.getOrElse {
      report.errorAndAbort(s"$who: field name must be a compile-time string literal.")
    }
    val aTpe = TypeRepr.of[A].dealiasKeepOpaques
    val cases = aTpe.typeSymbol.caseFields
    val fieldSym = cases.find(_.name == name).getOrElse {
      val available =
        if cases.isEmpty then s"${Type.show[A]} has no case fields (is it a case class?)"
        else s"Available: ${cases.map(_.name).mkString(", ")}"
      report.errorAndAbort(
        s"$who: type ${Type.show[A]} has no case field named '$name'. $available"
      )
    }
    (name, cases.indexWhere(_.name == name), aTpe.memberType(fieldSym).widen)

  /** Build the tuple type carrying `ts` — `scala.TupleN[T1, …, Tn]` up to arity 22, a `*:` cons
    * chain above it.
    *
    * '''Why the spelling matters (issue #96).''' `T1 *: T2 *: EmptyTuple` and `(T1, T2)` are `=:=`,
    * so for type-checking either will do. They are NOT interchangeable for a downstream macro that
    * has to '''construct''' a value of the type: hearth's `SyntheticNamedTupleConstructor` (behind
    * kindlings' `NamedTuple` derivation rules, and hence behind `AvroCodec.derived` for a `.fields`
    * focus) emits `new <primaryConstructor>(args…)` for arity &lt; 23 — which for the cons spelling
    * is `new *:(a, b)`, and `*:` declares no value parameters. Every derivation over a
    * macro-synthesised NamedTuple then died with `wrong number of arguments at inlining … (): (T1,
    * T2), expected: 0, found: 2`. Emitting what a human would have written keeps them working, and
    * costs nothing: user-written givens over the `TupleN` spelling still match either way.
    *
    * Above arity 22 there is no `TupleN` to reach for — `(A, …, A)` with 23 components already
    * '''is''' the cons chain — so the fallback is forced. hearth ≥ 0.4.2 handles exactly that range
    * through `Tuple.fromArray`; on hearth &lt; 0.4.2 the hazard survives there for consumers.
    *
    * '''Both branches are load-bearing, permanently.''' hearth 0.4.2's fix is scoped to arity ≥ 23:
    * its `case n if n < 23` arm still emits the primary-constructor call, so a cons chain below 23
    * fails exactly as it did on 0.4.0. Collapsing this to a uniform cons fold would therefore
    * re-break every `.fields` call of arity 2..22. `NamedTupleSpellingSpec` pins both directions.
    */
  def tupleTypeOf(using
      q: Quotes
  )(ts: List[q.reflect.TypeRepr]): q.reflect.TypeRepr =
    import quotes.reflect.*
    if ts.isEmpty then TypeRepr.of[EmptyTuple]
    else if ts.sizeIs <= 22 then
      Symbol.requiredClass(s"scala.Tuple${ts.size}").typeRef.appliedTo(ts)
    else
      ts.foldRight(TypeRepr.of[EmptyTuple]) { (t, acc) =>
        TypeRepr.of[*:].appliedTo(List(t, acc))
      }

  /** Validate a `.fields(_.a, _.b, …)` varargs selector list against `A`'s case-class schema and
    * synthesise the SELECTOR-order NamedTuple type: arity ≥ 2, single-hop selectors only, known
    * fields, no duplicates. Returns the selected names (selector order), their declaration indices
    * in `A` (declaration order lookup — the field-schema-naming resolution of issue #35), and the
    * `NamedTuple[names, values]` TypeRepr. Shared backbone of `AvroPrismMacro.fieldsCommon` /
    * `JsonPrismMacro.fieldsCommon` — the caller owns the module-specific codec summon + emit.
    */
  def fieldsSelectorNT[A: Type](using
      q: Quotes
  )(
      who: String,
      selectorsE: Expr[Seq[A => Any]],
  ): (List[String], List[Int], q.reflect.TypeRepr) =
    import quotes.reflect.*

    val selectors: List[Expr[A => Any]] =
      selectorsE match
        case Varargs(es) => es.toList
        case other       =>
          report.errorAndAbort(
            s"$who[${Type.show[A]}]: could not destructure varargs selector"
              + s" list. Got: ${other.asTerm.show}"
          )

    if selectors.sizeIs < 2 then
      report.errorAndAbort(
        s"$who[${Type.show[A]}]: requires at least two field selectors"
          + " (for one selector, use .field(_.x) instead)."
      )

    val aTpe = TypeRepr.of[A].dealiasKeepOpaques
    val caseFields = aTpe.typeSymbol.caseFields

    if caseFields.isEmpty then
      report.errorAndAbort(
        s"$who[${Type.show[A]}]: parent focus ${Type.show[A]} has no case fields;"
          + " .fields requires a case class."
      )

    val knownFields: List[String] = caseFields.map(_.name)

    val resolved: List[(Int, String)] =
      resolveSingleHopSelectors(
        s"$who[${Type.show[A]}]",
        selectors,
        knownFields,
        Type.show[A],
      )

    reportDuplicateSelectors(s"$who[${Type.show[A]}]", resolved)

    val selectedNames: List[String] = resolved.map(_._2)

    // NamedTuple type in SELECTOR order (singleton-String names + field-types tuple).
    val selectorSyms: List[Symbol] = selectedNames.map { name =>
      caseFields.find(_.name == name).getOrElse {
        report.errorAndAbort(
          s"$who[${Type.show[A]}]: internal error — field '$name' not found on"
            + s" ${Type.show[A]}."
        )
      }
    }
    val selectorTypes: List[TypeRepr] = selectorSyms.map(sym => aTpe.memberType(sym))

    // TupleN spelling on both halves — see `tupleTypeOf` (issue #96).
    val namesTpe: TypeRepr =
      tupleTypeOf(selectedNames.map(n => ConstantType(StringConstant(n)): TypeRepr))
    val valuesTpe: TypeRepr = tupleTypeOf(selectorTypes)
    val ntTpe: TypeRepr =
      TypeRepr.of[scala.NamedTuple.NamedTuple].appliedTo(List(namesTpe, valuesTpe))

    (selectedNames, selectedNames.map(knownFields.indexOf), ntTpe)
