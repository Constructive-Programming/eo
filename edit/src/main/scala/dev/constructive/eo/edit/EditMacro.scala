package dev.constructive.eo
package edit

import scala.annotation.tailrec
import scala.collection.mutable.ListBuffer
import scala.quoted.*

/** Compile-time implementation of the `edit { root => … }` copy builder — see
  * [[dev.constructive.eo.edit]].
  */

private[edit] object EditMacro:

  def editImpl[S: Type](source: Expr[S], body: Expr[S => Unit])(using Quotes): Expr[S] =
    new HearthEditMacro(quotes).derive[S](source, body)

final private class HearthEditMacro(q: Quotes) extends _root_.hearth.MacroCommonsScala3(using q):
  import _root_.hearth.fp.Id
  import _root_.hearth.fp.instances.*
  import quotes.reflect.*

  /** One step of a path: a product field, a sum case, or the element focus of a container. */
  private enum Step:
    case Field(name: String)
    case Pick(caseTpe: TypeRepr)
    case When(pred: Term)
    case Each(functor: TypeRepr, elem: TypeRepr, instance: Term)

  /** One node of the update tree. `Branch` is a product, `Pick` a sum, the rest a focus. */
  private enum Entry:
    case Leaf(value: Term)
    case Modify(f: Term)
    case Branch(children: Map[String, Entry])
    case Pick(cases: List[(TypeRepr, Entry)])
    case Guard(pred: Term, inner: Entry)
    case Each(inner: Entry, functor: TypeRepr, elem: TypeRepr, instance: Term)

  /** A member of this module's syntax (the `package object edit`): matched by name and owner, so
    * the DSL lives at the package import (`dev.constructive.eo.edit.*`) with no extra path.
    */
  private def isSyntax(sym: Symbol, name: String): Boolean =
    sym.exists && sym.name.toString == name &&
      sym.owner.fullName.startsWith("dev.constructive.eo.edit")

  def derive[S: Type](source: Expr[S], body: Expr[S => Unit]): Expr[S] =
    val sTpe = TypeRepr.of[S].dealiasKeepOpaques
    val (param, rhs) = lambdaOf(body.asTerm)
    // Definitions lifted from the lambda are owned by its anonymous function until the block is
    // re-owned below; generated `val`s and case binds start there too so the intermediate block is
    // well-formed under `-Xcheck-macros`.
    val lambdaOwner = param.owner
    val (stats, last) = blockOf(rhs)
    val statements: List[Tree] =
      stats ++ (last match
        case Literal(UnitConstant()) => Nil
        case other                   => List(other))

    // Walk the block in written order: an assignment becomes a `val` holding its value or function
    // (so it is evaluated exactly once, where it was written); everything else is kept verbatim.
    val emitted = ListBuffer.empty[Tree]
    var tree: Option[Entry] = None

    /** Lift each `when` predicate to a `val`, so it is evaluated once, where written. */
    def lifted(steps: List[Step]): List[Step] =
      steps.map {
        case Step.When(pred) =>
          val sym = freshVal(lambdaOwner, pred.tpe.widen, "__eo$when")
          emitted += ValDef(sym, Some(pred.changeOwner(sym)))
          Step.When(Ref(sym))
        case other => other
      }

    statements.foreach {
      case t: Term =>
        asAssignment(t) match
          case Some(Assignment.Value(receiver, value)) =>
            val steps = lifted(pathOf(receiver, param))
            val sym = freshVal(lambdaOwner, value.tpe.widen, "__eo$value")
            // A function literal's `$anonfun` must be owned by the `val` holding it
            // (`ValDef.apply` checks that under `-Xcheck-macros`).
            emitted += ValDef(sym, Some(value.changeOwner(sym)))
            tree = Some(insert(tree, steps, Entry.Leaf(Ref(sym)), Nil))
          case Some(Assignment.Modify(receiver, f)) =>
            val steps = lifted(pathOf(receiver, param))
            val sym = freshVal(lambdaOwner, f.tpe.widen, "__eo$value")
            emitted += ValDef(sym, Some(f.changeOwner(sym)))
            tree = Some(insert(tree, steps, Entry.Modify(Ref(sym)), Nil))
          case None =>
            if containsAssignment(t) then
              report.errorAndAbort(
                "edit: every `:=` / `~>` must be a standalone statement of the block; nested"
                  + " assignments are not supported."
              )
            emitted += t
      case other => emitted += other
    }

    val rootEntry = tree.getOrElse {
      report.errorAndAbort(
        s"edit: the block for ${Type.prettyPrint[S]} has no `root.path := value` or"
          + " `root.path ~> f` assignment."
      )
    }

    val sourceSym = freshVal(Symbol.spliceOwner, sTpe, "__eo$source")
    // `Enum.matchOn` builds its case bodies with its own owner; re-own the whole rebuilt tree to
    // the lambda before `Block.apply` checks that every definition in it shares one owner.
    val rebuilt =
      rebuild(lambdaOwner, rootEntry, sTpe, Ref(sourceSym), Nil).changeOwner(lambdaOwner)

    val rewritten = emitted.toList.map { t =>
      new RootReplacer(param, sourceSym)
        .transformTree(t)(Symbol.spliceOwner)
        .asInstanceOf[Statement]
    }

    // `Block.apply` checks owners under `-Xcheck-macros`, so re-own the lifted definitions in one
    // step (the lambda's own definitions are still owned by `$anonfun`) before adding the
    // source/root bindings, which are created under the splice owner directly.
    val owned = Block(rewritten, rebuilt).changeOwner(Symbol.spliceOwner)
    val ownedSource = source.asTerm.changeOwner(Symbol.spliceOwner)
    val Block(ownedStats, ownedExpr) = owned: @unchecked
    Block(ValDef(sourceSym, Some(ownedSource)) :: ownedStats, ownedExpr).asExprOf[S]

  /** `root => body` → `(rootSymbol, body)`. */
  private def lambdaOf(term: Term): (Symbol, Term) =
    strip(term) match
      case Lambda(List(param), rhs) => (param.symbol, rhs)
      case other                    =>
        report.errorAndAbort(
          s"edit: expected a function literal `root => ...`, got: ${other.show}"
        )

  private def blockOf(term: Term): (List[Statement], Term) =
    strip(term) match
      case Block(stats, expr) => (stats, expr)
      case other              => (Nil, other)

  @tailrec private def strip(term: Term): Term =
    term match
      case Inlined(_, _, inner) => strip(inner)
      case Typed(inner, _)      => strip(inner)
      case other                => other

  private enum Assignment:
    case Value(receiver: Term, value: Term)
    case Modify(receiver: Term, f: Term)

  /** Match a syntax `:=` / `~>` call. Tolerant of where the typer puts the type application and of
    * a one- or two-parameter-list spelling.
    */
  private def asAssignment(term: Term): Option[Assignment] =
    val (sym, argss) = callParts(term)
    def pair: Option[(Term, Term)] = argss match
      case List(List(receiver), List(argument)) => Some((receiver, argument))
      case List(List(receiver, argument))       => Some((receiver, argument))
      case _                                    => None
    if isSyntax(sym, ":=") then pair.map((receiver, value) => Assignment.Value(receiver, value))
    else if isSyntax(sym, "~>") then pair.map((receiver, f) => Assignment.Modify(receiver, f))
    else None

  @tailrec private def callParts(
      term: Term,
      acc: List[List[Term]] = Nil,
  ): (Symbol, List[List[Term]]) =
    term match
      case Inlined(_, _, inner) => callParts(inner, acc)
      case Typed(inner, _)      => callParts(inner, acc)
      case Apply(fn, args)      => callParts(fn, args :: acc)
      case TypeApply(fn, _)     => callParts(fn, acc)
      case other                => (other.symbol, acc)

  /** `each` call → `(container, F, A, functorInstance)`. `F` / `A` come from the call's type
    * arguments (so a type-lambda `F` survives), and the instance is the `using` argument the call
    * already supplied — the rebuild does not summon `Functor[F]` a second time.
    */
  @tailrec private def eachParts(
      term: Term,
      acc: List[List[Term]] = Nil,
  ): Option[(Term, TypeRepr, TypeRepr, Term)] =
    term match
      case Inlined(_, _, inner) => eachParts(inner, acc)
      case Typed(inner, _)      => eachParts(inner, acc)
      case Apply(fn, args)      => eachParts(fn, args :: acc)
      case TypeApply(fn, targs) if isSyntax(fn.symbol, "each") && targs.length == 2 =>
        acc.flatten match
          case List(container, instance) =>
            Some((container, targs(0).tpe, targs(1).tpe, instance))
          case _ => None
      case _ => None

  /** `root.a.b`, `root.sum.pick[Case].field` → steps; anything not rooted at the lambda parameter
    * is a compile error (a path through a local `val` cannot be read off the tree).
    */
  private def pathOf(term: Term, root: Symbol): List[Step] =
    @tailrec def loop(t: Term, acc: List[Step]): List[Step] =
      strip(t) match
        case Select(qual, name)             => loop(qual, Step.Field(name) :: acc)
        case id: Ident if id.symbol == root => acc
        case other                          =>
          val (sym, argss) = callParts(other)
          if isSyntax(sym, "pick") then
            argss match
              case List(List(qual)) =>
                loop(qual, Step.Pick(other.tpe.dealiasKeepOpaques) :: acc)
              case _ =>
                report.errorAndAbort("edit: internal error — unexpected `pick` call shape.")
          else if isSyntax(sym, "when") then
            argss match
              case List(List(qual), List(pred)) => loop(qual, Step.When(pred) :: acc)
              case List(List(qual, pred))       => loop(qual, Step.When(pred) :: acc)
              case _                            =>
                report.errorAndAbort("edit: internal error — unexpected `when` call shape.")
          else if isSyntax(sym, "each") then
            eachParts(other) match
              case Some((container, functor, elem, instance)) =>
                loop(container, Step.Each(functor, elem, instance) :: acc)
              case None =>
                report.errorAndAbort("edit: internal error — unexpected `each` call shape.")
          else
            report.errorAndAbort(
              "edit: an assignment's left-hand side must be a path from the lambda parameter,"
                + s" e.g. `root.name := value`; got: ${other.show}"
            )
    loop(term, Nil)

  private def containsAssignment(term: Term): Boolean =
    var found = false
    val traverser = new TreeTraverser:
      override def traverseTree(tree: Tree)(owner: Symbol): Unit =
        if !found then
          tree match
            case t: Term if asAssignment(t).isDefined => found = true
            case _                                    => super.traverseTree(tree)(owner)
    traverser.traverseTree(term)(Symbol.spliceOwner)
    found

  private def insert(
      node: Option[Entry],
      steps: List[Step],
      terminal: Entry,
      prefix: List[String],
  ): Entry =
    // Two assignments may not guard the same prefix: their predicates would be conjoined.
    node match
      case Some(Entry.Guard(_, _)) if steps.nonEmpty => guardedConflict(prefix)
      case _                                         => ()
    steps match
      case Nil =>
        node match
          case Some(_) =>
            report.errorAndAbort(
              s"edit: '${pathText(prefix)}' is assigned more than once, or both as a whole and"
                + " field by field."
            )
          case None => terminal
      case Step.Field(name) :: rest =>
        val children = node match
          case None                   => Map.empty[String, Entry]
          case Some(Entry.Branch(cs)) => cs
          case Some(Entry.Pick(_))    =>
            kindConflict(prefix, "is a sum; use `.pick[Case]` before a field")
          case Some(_) => overlap(prefix, "field by field")
        Entry.Branch(
          children.updated(name, insert(children.get(name), rest, terminal, prefix :+ name))
        )
      case Step.Pick(caseTpe) :: rest =>
        val cases = node match
          case None                  => Nil
          case Some(Entry.Pick(cs))  => cs
          case Some(Entry.Branch(_)) =>
            kindConflict(prefix, "is a product; only a sum can be `.pick`ed")
          case Some(_) => overlap(prefix, "by case")
        val existing = cases.find { case (t, _) => t =:= caseTpe }.map(_._2)
        val merged = cases.filterNot { case (t, _) => t =:= caseTpe } :+
          (caseTpe -> insert(existing, rest, terminal, prefix :+ caseTpe.show))
        Entry.Pick(merged)
      case Step.When(pred) :: rest =>
        node match
          case None    => ()
          case Some(_) =>
            report.errorAndAbort(
              s"edit: '${pathText(prefix)}' is assigned both with and without `when`."
            )
        Entry.Guard(pred, insert(None, rest, terminal, prefix :+ "when"))
      case Step.Each(functor, elem, instance) :: rest =>
        val inner: Option[Entry] = node match
          case None                                  => None
          case Some(Entry.Each(existing, f0, e0, _)) =>
            if f0 =:= functor && e0 =:= elem then Some(existing)
            else
              report.errorAndAbort(
                s"edit: '${pathText(prefix)}' is traversed with a different container type."
              )
          case Some(_) => overlap(prefix, "element-wise")
        Entry.Each(insert(inner, rest, terminal, prefix :+ "each"), functor, elem, instance)

  /** Two assignments may not guard the same prefix with different `when`s (or one guard it and the
    * other edit it unconditionally): the guards would have to be conjoined, silently changing both.
    */
  /** The same path (or a whole value and a path into it) assigned more than once. */
  private def overlap(prefix: List[String], how: String): Nothing =
    report.errorAndAbort(s"edit: '${pathText(prefix)}' is assigned as a whole and also $how.")

  /** A path step that does not fit the node's kind (field on a sum, pick on a product, …). */
  private def kindConflict(prefix: List[String], message: String): Nothing =
    report.errorAndAbort(s"edit: '${pathText(prefix)}' $message.")

  private def guardedConflict(prefix: List[String]): Nothing =
    report.errorAndAbort(
      s"edit: '${pathText(prefix)}' is guarded by a `when` in one assignment and edited in"
        + " another. Put the `when` after the differing field, or chain the predicates on one path."
    )

  private def pathText(prefix: List[String]): String =
    if prefix.isEmpty then "root" else prefix.mkString(".")

  /** Emit the constructor / match / map for one node. A nested rebuild that needs a value more than
    * once reads it directly from `source` — no binding is hoisted into the outer block, so a
    * rebuild inside a `pick` case or an `each` lambda stays inside its binder's scope.
    */
  private def rebuild(
      owner: Symbol,
      node: Entry,
      tpe: TypeRepr,
      source: Term,
      prefix: List[String],
  ): Term =
    node match
      case Entry.Leaf(value) => value
      case Entry.Modify(f)   => Apply(Select.unique(f, "apply"), List(source))
      case Entry.Each(inner, functor, elem, instance) =>
        eachTerm(owner, elem, source, inner, instance, prefix)
      case Entry.Branch(children) =>
        rebuildProduct(owner, tpe.dealiasKeepOpaques, source, children, prefix)
      case Entry.Pick(cases) =>
        rebuildPick(owner, tpe.dealiasKeepOpaques, source, cases, prefix)
      case Entry.Guard(pred, inner) =>
        If(
          Apply(Select.unique(pred, "apply"), List(source)),
          rebuild(owner, inner, tpe, source, prefix),
          source,
        )

  private def rebuildProduct(
      owner: Symbol,
      tpe: TypeRepr,
      source: Term,
      children: Map[String, Entry],
      prefix: List[String],
  ): Term =
    tpe.asType match
      case '[t] =>
        CaseClass.parse[t].toEither match
          case Left(reason) =>
            val where =
              if prefix.isEmpty then s"the source type ${tpe.show}"
              else s"'${prefix.mkString(".")}' of type ${tpe.show}"
            report.errorAndAbort(
              s"edit: cannot descend into $where: not a case class. Assign that field as a whole"
                + s" instead. ($reason)"
            )
          case Right(cc) =>
            val fieldSyms = tpe.typeSymbol.caseFields
            val fieldTypes: Map[String, TypeRepr] =
              fieldSyms.map(sym => sym.name -> tpe.memberType(sym)).toMap
            // A selected member need not be a constructor field (`root.toString`); without this
            // check the update would be silently dropped by `construct`'s parameter walk.
            children.keys.foreach { name =>
              if !fieldTypes.contains(name) then
                report.errorAndAbort(
                  s"edit: internal error — '${(prefix :+ name).mkString(".")}' is not a field of"
                    + s" ${tpe.show}."
                )
            }
            val constructed = cc.construct[Id] { (param: Parameter) =>
              val fieldTpe = fieldTypes.getOrElse(
                param.name,
                report.errorAndAbort(
                  s"edit: internal error — no type for parameter '${param.name}' of"
                    + s" ${tpe.show}."
                ),
              )
              children.get(param.name) match
                case Some(child) =>
                  val current = Select.unique(source, param.name)
                  fieldExpr(
                    fieldTpe,
                    rebuild(owner, child, fieldTpe, current, prefix :+ param.name),
                  )
                case None =>
                  val index = fieldSyms.indexWhere(_.name == param.name)
                  val field = untouched(tpe, index, param.name)
                  if field == param.name && !accessible(fieldSyms(index)) then
                    report.errorAndAbort(
                      s"edit: cannot carry over field '${param.name}' of ${tpe.show}: it is not"
                        + s" accessible here, and ${tpe.show} has no generated _${index + 1} to"
                        + " read it by (a case class compiled by Scala 2, or one that declares"
                        + " its own). Rebuild this level with copy instead."
                    )
                  fieldExpr(fieldTpe, Select.unique(source, field))
            }
            constructed match
              case Some(expr) => expr.asTerm
              case None       =>
                report.errorAndAbort(
                  s"edit: cannot call the primary constructor of ${tpe.show}."
                )

  /** The member an untouched field is read by: the case class's own `_1`, `_2`, …, which is public
    * even where the field is not, so an edit compiles wherever `copy` does (issue #227). A case
    * class compiled by Scala 2 has none, and one may declare a `_1` of its own: there, the name.
    */
  private def untouched(tpe: TypeRepr, index: Int, name: String): String =
    val accessor = s"_${index + 1}"
    if tpe.typeSymbol.methodMember(accessor).exists(_.flags.is(Flags.Synthetic)) then accessor
    else name

  /** Whether the call site may read `field` by name: `private` reaches the class and its companion,
    * `private[q]` / `protected[q]` everything inside `q`. Plain `protected` reaches no further than
    * `private` here: a subclass may read it only through a prefix of its own type, and the source
    * is of the field's class. Only consulted where no `_N` exists.
    */
  private def accessible(field: Symbol): Boolean =
    val scopes = field.privateWithin match
      case Some(q) => Set(q.typeSymbol)
      case None if field.flags.is(Flags.Private) || field.flags.is(Flags.Protected) =>
        Set(field.owner, field.owner.companionModule.moduleClass)
      case None => Set.empty[Symbol]
    @tailrec def within(s: Symbol): Boolean =
      !s.isNoSymbol && (scopes.contains(s) || within(s.maybeOwner))
    scopes.isEmpty || within(Symbol.spliceOwner)

  private def rebuildPick(
      owner: Symbol,
      tpe: TypeRepr,
      source: Term,
      cases: List[(TypeRepr, Entry)],
      prefix: List[String],
  ): Term =
    tpe.asType match
      case '[s] =>
        Enum.parse[s].toEither match
          case Left(reason) =>
            report.errorAndAbort(
              s"edit: cannot pick a case of '${pathText(prefix)}' (${tpe.show}): not a sum"
                + s" type. ($reason)"
            )
          case Right(enumView) =>
            val known: List[TypeRepr] = enumView.directChildren.values.toList.map { child =>
              import child.Underlying
              TypeRepr.of[child.Underlying]
            }
            cases.foreach {
              case (caseTpe, _) =>
                // A parameterless case is picked as its singleton type; compare its widened form.
                if !known.exists(k => k =:= caseTpe || k =:= caseTpe.widen) then
                  report.errorAndAbort(
                    s"edit: ${caseTpe.show} is not a direct case of ${tpe.show}. Known cases:"
                      + s" ${known.map(_.show).mkString(", ")}."
                  )
            }
            // `matchOn` picks the right pattern per variant (type test, or equality for a
            // parameterless enum case), which a hand-built `Typed` match cannot do for singletons.
            val matched: Option[Expr[s]] =
              enumView.matchOn[Id, s](source.asExprOf[s]) { m =>
                import m.{Underlying, value}
                val variant = TypeRepr.of[Underlying]
                cases.find((ct, _) => ct =:= variant || ct.widen =:= variant) match
                  case Some((_, entry)) =>
                    rebuild(owner, entry, variant, value.asTerm, prefix :+ variant.show)
                      .asExprOf[s]
                  case None => source.asExprOf[s]
              }
            matched match
              case Some(expr) => expr.asTerm
              case None       =>
                report.errorAndAbort(s"edit: cannot rebuild '${pathText(prefix)}': no cases.")

  /** `Functor[F].map(source)(e => rebuild(e))` — the container is rebuilt element-wise; `inner` is
    * the entry for one element (a field branch, a pick, a focus, or a nested `each`). `instance` is
    * the `Functor[F]` the `each` call already resolved.
    */
  private def eachTerm(
      owner: Symbol,
      elem: TypeRepr,
      source: Term,
      inner: Entry,
      instance: Term,
      prefix: List[String],
  ): Term =
    val mapFn =
      TypeApply(Select.unique(instance, "map"), List(Inferred(elem), Inferred(elem)))
    val fn = Lambda(
      owner,
      MethodType(List("__eo$element"))(
        (_: MethodType) => List(elem),
        (_: MethodType) => elem,
      ),
      // `Enum.matchOn` inside the element rebuild creates bindings with its own owner; re-own the
      // body to the lambda method before `Lambda.apply` checks it.
      (meth, params) =>
        rebuild(meth, inner, elem, params.head.asInstanceOf[Term], prefix).changeOwner(meth),
    )
    Apply(Apply(mapFn, List(source)), List(fn))

  private def fieldExpr(tpe: TypeRepr, term: Term): Expr_?? =
    tpe.asType match
      case '[f] => Existential[Expr, f](term.asExprOf[f]): Expr_??

  private def freshVal(owner: Symbol, tpe: TypeRepr, prefix: String): Symbol =
    Symbol.newVal(
      owner,
      Symbol.freshName(prefix),
      tpe,
      Flags.Synthetic,
      Symbol.noSymbol,
    )

  /** Rewrites references to the lambda parameter with the emitted `root` binding. */
  final private class RootReplacer(from: Symbol, to: Symbol) extends TreeMap:

    override def transformTerm(tree: Term)(owner: Symbol): Term =
      tree match
        case t: Ident if t.symbol == from => Ref(to)
        case _                            => super.transformTerm(tree)(owner)
