package dev.constructive.eo
package generics

import scala.quoted.*

import dev.constructive.eo.optics.{BijectionIso, Lens, Optic, SimpleLens}

/** Compile-time derivation of a `Lens` (or `Iso` on full coverage) from one or more case-class
  * accessors.
  *
  * {{{
  * case class Person(age: Int, name: String)
  *
  * val ageL = lens[Person](_.age)                // SimpleLens, complement = remaining fields NT
  * val asTuple = lens[Person](_.name, _.age)     // BijectionIso (full cover)
  * }}}
  *
  *   - Single-selector, partial cover → `SimpleLens[S, A, XA]` with `XA` the structural complement
  *     (gives `transform` / `place` / `transfer` for free).
  *   - Multi-selector, partial cover → `SimpleLens` with NamedTuple focus (SELECTOR order) and
  *     NamedTuple complement (DECLARATION order among non-focused fields).
  *   - Full cover at any arity → `BijectionIso[S, S, NT, NT]`.
  *   - One nested path (`_.address.street`) → `GetReplaceLens[S, S, A, A]`: one direct read, and
  *     one rebuild of every level on the way.
  *
  * Constructor synthesis routes through Hearth's `CaseClass.parse[S]` + `construct[Id]`, so
  * parameterised / recursive types and Scala 3 enum cases (which lack `.copy`) work uniformly via
  * `new S(...)`.
  */
private[generics] object LensMacro:

  /** Quoted-macro implementation behind the package-level `lens[S](…)` entry (spliced directly by
    * `PartiallyAppliedLens.apply`) — instantiates the Hearth-backed derivation against the
    * call-site `Quotes`.
    */
  def deriveMultiImpl[S: Type](
      selectorsExpr: Expr[Seq[S => Any]]
  )(using q: Quotes): Expr[Optic[S, S, ?, ?, ?]] =
    new HearthLensMacro(q).deriveMulti[S](selectorsExpr)

/** Hearth-backed Lens macro implementation. Brings the high-level `CaseClass` / `Type` views into
  * scope.
  */
final private class HearthLensMacro(q: Quotes) extends HearthMacro(q):

  import quotes.reflect.*

  /** Recover selector exprs, validate arity / cover / duplicates, dispatch:
    *   - 1 selector of two or more hops → [[deriveNested]] (`GetReplaceLens`).
    *   - 1 selector + partial cover → [[deriveSingle]] (`SimpleLens`).
    *   - N ≥ 2 selectors + partial cover → [[buildMultiLens]] (NT focus + complement).
    *   - full cover at any arity → [[buildMultiIso]] (`BijectionIso`).
    */
  def deriveMulti[S](
      selectorsExpr: Expr[Seq[S => Any]]
  )(using Type[S]): Expr[Optic[S, S, ?, ?, ?]] =
    val selectors: List[Expr[S => Any]] =
      selectorsExpr match
        case Varargs(es) => es.toList
        case other       =>
          // Fallback path if `Varargs.unapply` ever returns None on an inline varargs param.
          report.errorAndAbort(
            s"lens[${Type.prettyPrint[S]}]: could not destructure varargs selector"
              + s" list. Got: ${other.asTerm.show}"
          )

    if selectors.isEmpty then
      report.errorAndAbort(
        s"lens[${Type.prettyPrint[S]}]: requires at least one field selector."
      )

    selectors.map(sel => MacroSelectors.extractFieldPath(using quotes)(sel.asTerm)) match
      case Some(path @ (_ :: _ :: _)) :: Nil => deriveNested[S](path)
      case _                                 => deriveFlat[S](selectors)

  /** `_.a.b.c`: reads straight down the path, and a write calls each level's constructor once,
    * innermost first. Every step before the last must itself be a case class.
    */
  private def deriveNested[S: Type](path: List[String]): Expr[Optic[S, S, ?, ?, ?]] =
    val who = s"lens[${Type.prettyPrint[S]}](_.${path.mkString(".")})"

    def fieldType(parent: TypeRepr, name: String): TypeRepr =
      val tpe = parent.dealiasKeepOpaques
      val fields =
        if tpe.typeSymbol.flags.is(Flags.Case) then constructorFields(tpe, who) else Nil
      fields.find(_.name == name) match
        case Some(field)            => parent.memberType(field).widen
        case None if fields.isEmpty =>
          report.errorAndAbort(
            s"$who: cannot select '$name', because ${parent.show} is not a case class."
              + " Reach a field behind an Option, a collection or an enum with `.andThen` instead."
          )
        case None =>
          report.errorAndAbort(
            s"$who: '$name' is not a field of ${parent.show}."
              + s" Known fields: ${fields.map(_.name).mkString(", ")}."
          )

    def rebuild[P: Type](parent: Term, names: List[String], focus: Expr_??): Expr_?? =
      names match
        case Nil           => focus
        case field :: rest =>
          CaseClass.parse[P].toEither match
            case Left(reason) => report.errorAndAbort(s"$who: $reason")
            case Right(cc)    =>
              Existential[Expr, P](constructOrAbort[P](cc) { (param: Parameter) =>
                val read = Select.unique(parent, param.name)
                fieldType(TypeRepr.of[P], param.name).asType match
                  case '[t] =>
                    if param.name == field then rebuild[t](read, rest, focus)
                    else Existential[Expr, t](read.asExprOf[t])
              })

    path.foldLeft(TypeRepr.of[S])(fieldType).asType match
      case '[a] =>
        '{
          Lens[S, a](
            (s: S) => ${ path.foldLeft('{ s }.asTerm)(Select.unique(_, _)).asExprOf[a] },
            (s: S, b: a) =>
              ${ rebuild[S]('{ s }.asTerm, path, Existential[Expr, a]('{ b })).value.asExprOf[S] },
          )
        }

  /** Single-step selectors: one field, several, or all of them. */
  private def deriveFlat[S: Type](selectors: List[Expr[S => Any]]): Expr[Optic[S, S, ?, ?, ?]] =
    CaseClass.parse[S].toEither match
      case Left(reason) =>
        report.errorAndAbort(s"lens[${Type.prettyPrint[S]}]: $reason")
      case Right(cc) =>
        // `quotes.reflect`'s `caseFields` reads the class symbol directly; Hearth's
        // `cc.caseFields` enumerates members through `Type.companionObject`, which forces the
        // companion while a `val` in that companion is still having its type inferred (issue #171).
        val knownFields: List[String] = fieldsOf[S].map(_.name)

        // Resolve every selector to a field name (position threaded through for error messages).
        val resolved: List[(Int, String)] =
          MacroSelectors.resolveSingleHopSelectors(
            s"lens[${Type.prettyPrint[S]}]",
            selectors,
            knownFields,
            Type.prettyPrint[S],
          )

        // Duplicate selectors → compile error.
        MacroSelectors.reportDuplicateSelectors(s"lens[${Type.prettyPrint[S]}]", resolved)

        val selectedNames: List[String] = resolved.map(_._2)
        val fullCover: Boolean = selectedNames.toSet == knownFields.toSet

        // Full cover at any arity (including N = 1 on a 1-field case class) → BijectionIso.
        if fullCover then buildMultiIso[S](cc, selectedNames)
        else if selectors.sizeIs == 1 then deriveSingle[S](cc, selectors.head, selectedNames.head)
        else buildMultiLens[S](cc, selectedNames)

  /** Single-selector, partial-cover — emits `SimpleLens[S, A, XA]` with `XA` the NT complement.
    * Rebuilds the selector via `Select.unique` rather than `asExprOf[S => A]` (varargs erases the
    * return type to `Any`).
    */
  private def deriveSingle[S: Type](
      cc: CaseClass[S],
      selector: Expr[S => Any],
      fieldName: String,
  ): Expr[Optic[S, S, ?, ?, ?]] =
    val sTpe = TypeRepr.of[S].dealiasKeepOpaques
    val allFieldSyms = fieldsOf[S]
    val focusSym = allFieldSyms.find(_.name == fieldName).getOrElse {
      report.errorAndAbort(
        s"lens[${Type.prettyPrint[S]}]: internal error -- field '$fieldName' not"
          + s" found on ${Type.prettyPrint[S]}."
      )
    }
    val otherFieldSyms = allFieldSyms.filter(_.name != fieldName)
    val aTpe = sTpe.memberType(focusSym)

    aTpe.asType match
      case '[a] =>
        // Reconstitute the selector at static return type `a`.
        val typedSelector: Expr[S => a] =
          '{ (s: S) => ${ Select.unique('{ s }.asTerm, fieldName).asExprOf[a] } }
        buildLens[S, a](cc, fieldName, typedSelector, sTpe, otherFieldSyms)

  /** Build `SimpleLens[S, A, XA]` with `XA = NamedTuple[Names, Values]` over the non-focused fields
    * in declaration order (singleton-String names, original field types). NamedTuple is an opaque
    * alias over its `Values` tuple, so runtime layout is identical to a plain tuple but downstream
    * users get `x.fieldName` ergonomics. `combine` threads through Hearth's `CaseClass.construct`.
    */
  private def buildLens[S: Type, A: Type](
      cc: CaseClass[S],
      fieldName: String,
      selector: Expr[S => A],
      sTpe: TypeRepr,
      otherSyms: List[Symbol],
  ): Expr[SimpleLens[S, A, ?]] =
    val otherTypes: List[TypeRepr] =
      otherSyms.map(sym => sTpe.memberType(sym))

    // xa = NamedTuple[otherNames, otherTypes] (the complement carrier).
    val xaTpe: TypeRepr = namedTupleTypeOf(otherSyms.map(_.name), otherTypes)

    xaTpe.asType match
      case '[xa] =>
        val split: Expr[S => (xa, A)] =
          '{ (s: S) =>
            val x: xa = ${
              // Fully qualified to avoid shadowing by Hearth's own `Expr`. The narrowing to `xa`
              // is sound — the opaque relation `Values <: NamedTuple[Names, Values]` carries it.
              scala
                .quoted
                .Expr
                .ofTupleFromSeq(tupleFieldReads('{ s }.asTerm, otherSyms))
                .asExprOf[xa]
            }
            (x, $selector(s))
          }

        // `a` flows through the splice; -Wunused false-positive silenced via `-Wconf` in build.sbt.
        val combine: Expr[(xa, A) => S] =
          '{ (x: xa, a: A) =>
            ${
              val xTerm = '{ x }.asTerm
              constructOrAbort[S](cc) { (param: Parameter) =>
                if param.name == fieldName then Existential[Expr, A]('{ a }): Expr_??
                else
                  val idx = otherSyms.indexWhere(_.name == param.name)
                  if idx < 0 then
                    report.errorAndAbort(
                      s"lens[${Type.prettyPrint[S]}]: internal error -- "
                        + s"unexpected parameter '${param.name}'."
                    )
                  indexedRead[xa](xTerm.asExprOf[xa], idx, otherTypes(idx))
              }
            }
          }

        '{ SimpleLens[S, A, xa]($selector, $split, $combine) }

  /** Multi-selector, partial-cover — emits `SimpleLens[S, Focus, Complement]` where
    * `Focus = NamedTuple[selectorNames, selectorTypes]` (SELECTOR order) and
    * `Complement = NamedTuple[otherNames, otherTypes]` (DECLARATION order among non-focused).
    * `combine` threads through Hearth's `cc.construct[Id]`, routing each declaration-order
    * parameter to focus or complement.
    */
  private def buildMultiLens[S: Type](
      cc: CaseClass[S],
      selectedNames: List[String],
  ): Expr[Optic[S, S, ?, ?, ?]] =
    val (sTpe, allFieldSyms, selectorSyms, selectorTypes) = multiPrelude[S](selectedNames)

    // Declaration-order complement metadata, restricted to non-selected fields.
    val selectedSet: Set[String] = selectedNames.toSet
    val otherSyms: List[Symbol] = allFieldSyms.filterNot(sym => selectedSet.contains(sym.name))
    val otherTypes: List[TypeRepr] = otherSyms.map(sym => sTpe.memberType(sym))

    val focusTpe = namedTupleTypeOf(selectedNames, selectorTypes)
    val complementTpe = namedTupleTypeOf(otherSyms.map(_.name), otherTypes)

    (focusTpe.asType, complementTpe.asType) match
      case ('[focus], '[complement]) =>
        // get: S => focus — selected fields in SELECTOR order packed into a NamedTuple.
        val get: Expr[S => focus] =
          '{ (s: S) =>
            ${
              scala
                .quoted
                .Expr
                .ofTupleFromSeq(tupleFieldReads('{ s }.asTerm, selectorSyms))
                .asExprOf[focus]
            }
          }

        // split: S => (complement, focus) — complement in declaration order, focus in selector order.
        val split: Expr[S => (complement, focus)] =
          '{ (s: S) =>
            val x: complement = ${
              scala
                .quoted
                .Expr
                .ofTupleFromSeq(tupleFieldReads('{ s }.asTerm, otherSyms))
                .asExprOf[complement]
            }
            val a: focus = ${
              scala
                .quoted
                .Expr
                .ofTupleFromSeq(tupleFieldReads('{ s }.asTerm, selectorSyms))
                .asExprOf[focus]
            }
            (x, a)
          }

        // `combine: (complement, focus) => S` — threads the primary constructor
        // through `cc.construct[Id]`, routing each declaration-order parameter to
        // its home (focus / complement) and emitting the matching indexed read.
        //
        // -Wunused false-positives across splices silenced via file-level -Wconf.
        val combine: Expr[(complement, focus) => S] =
          '{ (x: complement, a: focus) =>
            ${
              val xTerm = '{ x }.asTerm
              val aTerm = '{ a }.asTerm
              constructOrAbort[S](cc) { (param: Parameter) =>
                val focusIdx = selectedNames.indexOf(param.name)
                if focusIdx >= 0 then
                  indexedRead[focus](aTerm.asExprOf[focus], focusIdx, selectorTypes(focusIdx))
                else
                  val complementIdx = otherSyms.indexWhere(_.name == param.name)
                  if complementIdx < 0 then
                    report.errorAndAbort(
                      s"lens[${Type.prettyPrint[S]}]: internal error -- "
                        + s"unexpected parameter '${param.name}'."
                    )
                  indexedRead[complement](
                    xTerm.asExprOf[complement],
                    complementIdx,
                    otherTypes(complementIdx),
                  )
              }
            }
          }

        '{ SimpleLens[S, focus, complement]($get, $split, $combine) }

  /** Full-cover codegen — emits `BijectionIso[S, S, Focus, Focus]` when the selector set covers
    * every case field. `get` packs selected fields in SELECTOR order; `reverseGet` threads Hearth's
    * `cc.construct[Id]` through the primary constructor.
    */
  private def buildMultiIso[S: Type](
      cc: CaseClass[S],
      selectedNames: List[String],
  ): Expr[Optic[S, S, ?, ?, ?]] =
    val (_, _, selectorSyms, selectorTypes) = multiPrelude[S](selectedNames)

    val focusTpe: TypeRepr = namedTupleTypeOf(selectedNames, selectorTypes)

    focusTpe.asType match
      case '[focus] =>
        // get: S => focus — selected fields packed in SELECTOR order.
        val get: Expr[S => focus] =
          '{ (s: S) =>
            ${
              scala
                .quoted
                .Expr
                .ofTupleFromSeq(tupleFieldReads('{ s }.asTerm, selectorSyms))
                .asExprOf[focus]
            }
          }

        // reverseGet: focus => S — `cc.construct[Id]` looks up each declaration-order parameter in
        // the selector-order focus tuple.
        val reverseGet: Expr[focus => S] =
          '{ (a: focus) =>
            ${
              val aTerm = '{ a }.asTerm
              constructOrAbort[S](cc) { (param: Parameter) =>
                val focusIdx = selectedNames.indexOf(param.name)
                if focusIdx < 0 then
                  report.errorAndAbort(
                    s"lens[${Type.prettyPrint[S]}]: internal error -- "
                      + s"unexpected parameter '${param.name}' absent from full-cover focus."
                  )
                indexedRead[focus](aTerm.asExprOf[focus], focusIdx, selectorTypes(focusIdx))
              }
            }
          }

        '{ BijectionIso[S, S, focus, focus]($get, $reverseGet) }

  /** Build `NamedTuple[Names, Values]` `TypeRepr` from a list of (name, type) pairs.
    *
    * Both halves go through [[MacroSelectors.tupleTypeOf]], so they come out spelled `TupleN` (not
    * as a `*:` cons chain) up to arity 22 — the spelling a third-party derivation asked for a codec
    * over the focus or the complement can actually CONSTRUCT. See issue #96 and `tupleTypeOf`'s
    * scaladoc for the hearth mechanics.
    */
  private def namedTupleTypeOf(names: List[String], tpes: List[TypeRepr]): TypeRepr =
    val namesTpe =
      MacroSelectors.tupleTypeOf(using quotes)(
        names.map(n => ConstantType(StringConstant(n)): TypeRepr)
      )
    val valuesTpe = MacroSelectors.tupleTypeOf(using quotes)(tpes)
    TypeRepr.of[scala.NamedTuple.NamedTuple].appliedTo(List(namesTpe, valuesTpe))

  /** Shared prelude for [[buildMultiLens]] / [[buildMultiIso]] — `(sTpe, allFieldSyms,
    * selectorSyms, selectorTypes)`.
    */
  private def multiPrelude[S: Type](
      selectedNames: List[String]
  ): (TypeRepr, List[Symbol], List[Symbol], List[TypeRepr]) =
    val sTpe = TypeRepr.of[S].dealiasKeepOpaques
    val allFieldSyms: List[Symbol] = fieldsOf[S]
    val syms: List[Symbol] = selectedNames.map { name =>
      allFieldSyms.find(_.name == name).getOrElse {
        report.errorAndAbort(
          s"lens[${Type.prettyPrint[S]}]: internal error -- field '$name' not"
            + s" found on ${Type.prettyPrint[S]}."
        )
      }
    }
    (sTpe, allFieldSyms, syms, syms.map(sym => sTpe.memberType(sym)))

  /** Every constructor field of `S`, a type alias seen as the class it names. */
  private def fieldsOf[S: Type]: List[Symbol] =
    constructorFields(TypeRepr.of[S].dealiasKeepOpaques, s"lens[${Type.prettyPrint[S]}]")

  /** Read each `Select.unique(sourceTerm, sym.name)`. */
  private def tupleFieldReads(sourceTerm: Term, fieldSyms: List[Symbol]): List[Expr[Any]] =
    fieldSyms.map(sym => Select.unique(sourceTerm, sym.name).asExpr)

  /** Thread the primary constructor through Hearth's `cc.construct[Id]`, routing each
    * declaration-order parameter via `route`; aborts when Hearth cannot call the constructor.
    */
  private def constructOrAbort[S: Type](cc: CaseClass[S])(route: Parameter => Expr_??): Expr[S] =
    val constructed: Id[Option[Expr[S]]] = cc.construct[Id](route)
    constructed.getOrElse {
      report.errorAndAbort(
        s"lens[${Type.prettyPrint[S]}]: failed to call the primary"
          + s" constructor of ${Type.prettyPrint[S]}."
      )
    }

  /** Wrap a [[tupleIndexAccessor]] read of slot `idx` (declared type `tpe`) as the existential
    * `Expr_??` that `cc.construct` expects.
    */
  private def indexedRead[Carrier: Type](
      carrier: Expr[Carrier],
      idx: Int,
      tpe: TypeRepr,
  )(using Quotes): Expr_?? =
    tpe.asType match
      case '[t] =>
        Existential[Expr, t](tupleIndexAccessor[Carrier, t](carrier, idx)): Expr_??

  /** `NamedTuple → Tuple → apply(i) → t` indexed read. NamedTuple's runtime IS the values tuple via
    * opaque subtyping; the cast is erased. `(using Quotes)` keeps the splice's `Quotes` in scope
    * rather than the class-level one.
    */
  private def tupleIndexAccessor[Carrier: Type, T: Type](
      carrier: Expr[Carrier],
      idx: Int,
  )(using Quotes): Expr[T] =
    val idxExpr = scala.quoted.Expr(idx)
    '{ $carrier.asInstanceOf[Tuple].apply($idxExpr).asInstanceOf[T] }
