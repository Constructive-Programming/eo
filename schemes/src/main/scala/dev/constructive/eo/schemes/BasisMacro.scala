package dev.constructive.eo
package schemes

import scala.quoted.*

import cats.{Applicative, Eval, Foldable, Traverse}

/** The macros behind [[Basis.traverse]] and [[Basis.derived]]. */
private[schemes] object BasisMacro:

  /** Stand-ins for a pattern functor's argument, to tell where it occurs in a field's type. */
  sealed trait Slot
  sealed trait Other

  def traverse[F[_]: Type](using Quotes): Expr[Traverse[F]] = Derive().traverse[F]

  def basis[F[_]: Type, S: Type](foldable: Expr[Foldable[F]])(using Quotes): Expr[Basis[F, S]] =
    Derive().basis[F, S](foldable)

final private class Derive(using val q: Quotes):
  import q.reflect.*

  private val any = TypeRepr.of[Any]

  private def sh(t: TypeRepr): String = t.show(using Printer.TypeReprShortCode)

  /** Where a pattern-functor field holds the argument `A`. */
  enum Kind:
    case Const
    case Rec

    /** `G[A]`, with `G`'s `Traverse` instance. */
    case Within(g: TypeRepr, traverse: Term)

  final case class Field(sym: Symbol, kind: Kind)

  /** One case of a sum (or the product itself). `term` is set for a singleton case. */
  final case class Case(sym: Symbol, term: Option[Symbol], tparams: Int, fields: List[Field]):
    def name: String = term.getOrElse(sym).name

    /** The type a pattern tests: the class with wildcard arguments. */
    def pattern: TypeRepr =
      if tparams == 0 then sym.typeRef
      else sym.typeRef.appliedTo(List.fill(tparams)(TypeBounds.empty))

    /** The case's type when its parent is applied to `args`. */
    def at(args: List[TypeRepr]): TypeRepr =
      if tparams == 0 then sym.typeRef else sym.typeRef.appliedTo(args)

  // ----- analysis ---------------------------------------------------------------------------

  private def argsOf(t: TypeRepr): List[TypeRepr] = t.dealias.simplified match
    case AppliedType(_, args) => args
    case _                    => Nil

  private def typeParams(cls: Symbol): Int =
    cls.primaryConstructor.paramSymss.headOption.filter(_.exists(_.isTypeParam)).fold(0)(_.size)

  /** The cases of `t`: a sealed type's leaves (nested sealed types flattened), or `t` itself when
    * it is a case class. Fields are left for the caller to classify.
    */
  private def rawCases(t: TypeRepr, role: String): List[(Symbol, Option[Symbol])] =
    val sym = t.dealias.simplified.typeSymbol
    def leaves(s: Symbol): List[(Symbol, Option[Symbol])] =
      if s.isTerm then List((s, Some(s)))
      else if s.flags.is(Flags.Module) then List((s, Some(s.companionModule)))
      else if s.flags.is(Flags.Case) then List((s, None))
      else if s.flags.is(Flags.Sealed) then s.children.flatMap(leaves)
      else
        report.errorAndAbort(
          s"cannot derive: ${s.fullName} in $role ${sh(t)} is neither a case nor sealed"
        )
    if sym.flags.is(Flags.Sealed) then sym.children.flatMap(leaves)
    else if sym.flags.is(Flags.Case) && !sym.flags.is(Flags.Module) then List((sym, None))
    else
      report.errorAndAbort(
        s"cannot derive: $role ${sh(t)} is neither a sealed type nor a case class"
      )

  private def caseFields(cls: Symbol, role: String): List[Symbol] =
    val clauses = cls.primaryConstructor.paramSymss.filterNot(_.exists(_.isTypeParam))
    if clauses.size > 1 then
      report.errorAndAbort(s"cannot derive: ${cls.name} in $role has more than one parameter list")
    cls.caseFields

  /** `t`'s cases, a class case taking `t`'s type parameters or none, with `fields` classified. */
  private def casesOf(t: TypeRepr, role: String)(fields: Case => List[Field]): List[Case] =
    rawCases(t, role).map {
      case (sym, term @ Some(_)) => Case(sym, term, 0, Nil)
      case (sym, None)           =>
        val n = typeParams(sym)
        if n != 0 && n != argsOf(t).size then
          report.errorAndAbort(
            s"cannot derive: case ${sym.name} of $role ${sh(t)} must take its type parameters or none"
          )
        val c = Case(sym, None, n, Nil)
        c.copy(fields = fields(c))
    }

  /** A pattern functor: its cases, each field classified by where `A` occurs in it, and `F[Any]`
    * (the type every derived function works on) with its arguments.
    */
  final case class Functor(cases: List[Case], anyArgs: List[TypeRepr], fAny: TypeRepr)

  private def functor[F[_]: Type]: Functor =
    val fOf = (t: TypeRepr) => TypeRepr.of[F].appliedTo(t).dealias.simplified
    val slotT = TypeRepr.of[BasisMacro.Slot]
    val otherT = TypeRepr.of[BasisMacro.Other]
    val slot = argsOf(fOf(slotT))
    val other = argsOf(fOf(otherT))
    val role = "pattern functor"
    val cases = casesOf(fOf(slotT), role) { c =>
      val sym = c.sym
      caseFields(sym, role).map { f =>
        val a = c.at(slot).memberType(f)
        val b = c.at(other).memberType(f)
        val kind =
          if a =:= slotT then Kind.Rec
          else if a =:= b then Kind.Const
          else
            a.dealias match
              case AppliedType(g, List(x)) if x =:= slotT && b =:= g.appliedTo(otherT) =>
                Implicits.search(TypeRepr.of[Traverse].appliedTo(g)) match
                  case ok: ImplicitSearchSuccess => Kind.Within(g, ok.tree)
                  case _                         =>
                    report.errorAndAbort(
                      s"cannot derive: field ${f.name} of ${sym.name} is ${sh(g)}[A], but no Traverse[${sh(g)}] is in scope"
                    )
              case _ =>
                report.errorAndAbort(
                  s"cannot derive: field ${f.name} of ${sym.name} has type ${sh(a).replace(sh(slotT), "A")}; a field must be A, G[A] with a Traverse[G], or not mention A"
                )
        Field(f, kind)
      }
    }
    Functor(cases, argsOf(fOf(any)), TypeRepr.of[F[Any]])

  // ----- tree helpers ------------------------------------------------------------------------

  private def cast(t: Term, to: TypeRepr): Term =
    if t.tpe <:< to then t else TypeApply(Select.unique(t, "asInstanceOf"), List(Inferred(to)))

  private def call(fn: Term, args: Term*): Term =
    Select.unique(fn, "apply").appliedToArgs(args.toList)

  /** `scrut match { case x: C => body(C, x) ... }`, `x` cast to `C` at `args`. */
  private def dispatch(
      owner: Symbol,
      scrut: Term,
      cases: List[Case],
      args: List[TypeRepr],
      result: TypeRepr,
  )(body: (Case, Term) => Term): Term =
    Match(
      scrut,
      cases.map { c =>
        c.term match
          case Some(t) => CaseDef(Ref(t), None, cast(body(c, Ref(t)), result))
          case None    =>
            val b = Symbol.newBind(owner, "x", Flags.EmptyFlags, c.pattern)
            CaseDef(
              Bind(b, TypedOrTest(Wildcard(), Inferred(c.pattern))),
              None,
              cast(body(c, cast(Ref(b), c.at(args))), result),
            )
      },
    )

  /** A new `c` at `args`, from one term per field. */
  private def make(c: Case, args: List[TypeRepr], values: List[Term]): Term =
    c.term match
      case Some(t) => Ref(t)
      case None    =>
        val exact = c.at(args)
        val ctor = Select(New(Inferred(c.sym.typeRef)), c.sym.primaryConstructor)
        val typed = if c.tparams == 0 then ctor else ctor.appliedToTypes(args)
        typed.appliedToArgs(
          values.zip(c.fields).map((v, f) => cast(v, exact.memberType(f.sym)))
        )

  private def get(x: Term, f: Field): Term = Select(x, f.sym)

  private val ops = Ref(Symbol.requiredModule("dev.constructive.eo.schemes.DerivedOps"))

  /** `DerivedOps.<name>(args)`: an operation on a container field through its `Traverse`. */
  private def op(name: String, args: Term*): Term =
    Select.unique(ops, name).appliedToArgs(args.toList)

  /** `Eval.defer(rest)`. */
  private def defer(rest: Term): Term =
    Select
      .unique(Ref(Symbol.requiredModule("cats.Eval")), "defer")
      .appliedToType(any)
      .appliedTo(rest)

  /** A lambda owned by `owner`, its body built from the method symbol and the parameters. */
  private def lambda(owner: Symbol, params: List[TypeRepr], result: TypeRepr)(
      body: (Symbol, List[Term]) => Term
  ): Term =
    val mt = MethodType(List.tabulate(params.size)(i => s"a$i"))(_ => params, _ => result)
    Lambda(owner, mt, (meth, ps) => body(meth, ps.map(_.asInstanceOf[Term])).changeOwner(meth))

  // ----- Traverse ----------------------------------------------------------------------------

  def traverse[F[_]: Type]: Expr[Traverse[F]] =
    val Functor(cases, anyArgs, fAny) = functor[F]
    val owner = Symbol.spliceOwner
    def slots(c: Case) = c.fields.filter(_.kind != Kind.Const)

    val map = lambda(owner, List(fAny, TypeRepr.of[Any => Any]), fAny) { (m, ps) =>
      val fa = ps(0)
      val f = ps(1)
      dispatch(m, fa, cases, anyArgs, fAny) { (c, x) =>
        if slots(c).isEmpty then fa
        else
          make(
            c,
            anyArgs,
            c.fields.map { fld =>
              fld.kind match
                case Kind.Const        => get(x, fld)
                case Kind.Rec          => call(f, get(x, fld))
                case Kind.Within(_, t) => op("map", t, get(x, fld), f)
            },
          )
      }
    }

    val traverse = lambda(
      owner,
      List(fAny, TypeRepr.of[Any => Any], TypeRepr.of[Applicative[DerivedOps.Ap]]),
      any,
    ) { (m, ps) =>
      val fa = ps(0)
      val f = ps(1)
      val g = ps(2)
      dispatch(m, fa, cases, anyArgs, any) { (c, x) =>
        val effects = slots(c).map { fld =>
          fld.kind match
            case Kind.Within(_, t) => op("traverse", t, get(x, fld), f, g)
            case _                 => call(f, get(x, fld))
        }
        effects.size match
          case 0           => Select.unique(g, "pure").appliedToType(any).appliedTo(fa)
          case n if n > 22 =>
            report.errorAndAbort(s"cannot derive: case ${c.name} has more than 22 recursive fields")
          case n =>
            val rebuild = lambda(m, List.fill(n)(any), any) { (_, params) =>
              val it = params.iterator
              make(
                c,
                anyArgs,
                c.fields.map(fld => if fld.kind == Kind.Const then get(x, fld) else it.next()),
              )
            }
            val method = n match
              case 1 => "map"
              case 2 => "map2"
              case _ => s"map$n"
            Select
              .unique(g, method)
              .appliedToTypes(List.fill(n + 1)(any))
              .appliedToArgs(effects)
              .appliedTo(rebuild)
      }
    }

    val foldLeft = lambda(owner, List(fAny, any, TypeRepr.of[(Any, Any) => Any]), any) { (m, ps) =>
      val fa = ps(0)
      val b = ps(1)
      val f = ps(2)

      dispatch(m, fa, cases, anyArgs, any) { (c, x) =>
        slots(c).foldLeft(b) { (acc, fld) =>
          fld.kind match
            case Kind.Within(_, t) => op("foldLeft", t, get(x, fld), acc, f)
            case _                 => call(f, acc, get(x, fld))
        }
      }
    }

    val evalAny = TypeRepr.of[Eval[Any]]
    val foldRight =
      lambda(owner, List(fAny, evalAny, TypeRepr.of[(Any, Eval[Any]) => Eval[Any]]), evalAny) {
        (m, ps) =>
          val fa = ps(0)
          val lb = ps(1)
          val f = ps(2)

          dispatch(m, fa, cases, anyArgs, evalAny) { (c, x) =>
            // Every step but the last gets the rest of the fold deferred, so an `f` that never
            // forces its second argument stops the fold there (cats' `foldRight` laziness law).
            slots(c).foldRight(lb) { (fld, rest) =>
              val later = if rest eq lb then rest else defer(rest)
              fld.kind match
                case Kind.Within(_, t) => op("foldRight", t, get(x, fld), later, f)
                case _                 => call(f, get(x, fld), later)
            }
          }
      }

    '{
      new DerivedTraverse[F](
        ${ map.asExprOf[(F[Any], Any => Any) => F[Any]] },
        ${ traverse.asExprOf[(F[Any], Any => Any, Applicative[DerivedOps.Ap]) => Any] },
        ${ foldLeft.asExprOf[(F[Any], Any, (Any, Any) => Any) => Any] },
        ${ foldRight.asExprOf[(F[Any], Eval[Any], (Any, Eval[Any]) => Eval[Any]) => Eval[Any]] },
      )
    }

  // ----- Basis -------------------------------------------------------------------------------

  def basis[F[_]: Type, S: Type](foldable: Expr[Foldable[F]]): Expr[Basis[F, S]] =
    val s = TypeRepr.of[S]
    val sArgs = argsOf(s)
    val Functor(fCases, anyArgs, fAny) = functor[F]
    val role = "recursive type"
    val sCases = casesOf(s, role)(c => caseFields(c.sym, role).map(Field(_, Kind.Const)))

    /** Each case of `S` with its case in `F`: `Add` pairs with `AddF`, or with `Add`. */
    val pairs = sCases.map { sc =>
      val fc = fCases
        .find(_.name == sc.name + "F")
        .orElse(fCases.find(_.name == sc.name))
        .getOrElse(
          report.errorAndAbort(
            s"cannot derive: ${sh(s)}'s case ${sc.name} has no case ${sc.name}F (or ${sc.name}) in ${sh(TypeRepr.of[F])}"
          )
        )
      if sc.term.isDefined != fc.term.isDefined || sc.fields.size != fc.fields.size then
        report.errorAndAbort(
          s"cannot derive: ${sc.name} and ${fc.name} differ in shape (${sc.fields.size} fields vs ${fc.fields.size})"
        )
      sc.fields.zip(fc.fields).foreach { (sf, ff) =>
        val actual = sc.at(sArgs).memberType(sf.sym)
        val expected = ff.kind match
          case Kind.Rec          => s
          case Kind.Within(g, _) => g.appliedTo(s)
          case Kind.Const        => fc.at(anyArgs).memberType(ff.sym)
        if !(actual =:= expected) then
          report.errorAndAbort(
            s"cannot derive: field ${sc.name}.${sf.sym.name}: ${sh(actual)} does not match ${fc.name}.${ff.sym.name}, which needs ${sh(expected)}"
          )
      }
      (sc, fc)
    }
    fCases.filterNot(fc => pairs.exists(_._2 == fc)).foreach { fc =>
      report.errorAndAbort(
        s"cannot derive: ${sh(TypeRepr.of[F])}'s case ${fc.name} has no case in ${sh(s)}"
      )
    }

    val owner = Symbol.spliceOwner

    /** One layer from `S`'s case, each recursive field passed through `rec` / `within`. */
    def projectBody(m: Symbol, sv: Term, rec: Term => Term, within: (Term, Term) => Term): Term =
      dispatch(m, sv, pairs.map(_._1), sArgs, fAny) { (sc, x) =>
        val fc = pairs.find(_._1 == sc).get._2
        make(
          fc,
          anyArgs,
          sc.fields.zip(fc.fields).map { (sf, ff) =>
            ff.kind match
              case Kind.Const        => get(x, sf)
              case Kind.Rec          => rec(get(x, sf))
              case Kind.Within(_, t) => within(t, get(x, sf))
          },
        )
      }

    /** One node from `F[Any]`'s case, each recursive field passed through `rec` / `within`. */
    def embedBody(m: Symbol, fv: Term, rec: Term => Term, within: (Term, Term) => Term): Term =
      dispatch(m, fv, fCases, anyArgs, s) { (fc, y) =>
        val sc = pairs.find(_._2 == fc).get._1
        make(
          sc,
          sArgs,
          fc.fields.map { ff =>
            ff.kind match
              case Kind.Const        => get(y, ff)
              case Kind.Rec          => rec(get(y, ff))
              case Kind.Within(_, t) => within(t, get(y, ff))
          },
        )
      }

    /** `body` with `f` (when `mapped`) applied to each recursive field: plain or through `G`. */
    def walk(mapped: Boolean, in: TypeRepr, out: TypeRepr, f: TypeRepr)(
        body: (Symbol, Term, Term => Term, (Term, Term) => Term) => Term
    ): Term =
      lambda(owner, if mapped then List(in, f) else List(in), out) { (m, ps) =>
        val g = ps.lift(1)
        body(m, ps(0), v => g.fold(v)(call(_, v)), (t, v) => g.fold(v)(op("map", t, v, _)))
      }

    val toS = TypeRepr.of[Function1].appliedTo(List(any, s))
    val project = walk(false, s, fAny, any)(projectBody)
    val embed = walk(false, fAny, s, any)(embedBody)
    val projectMap = walk(true, s, fAny, TypeRepr.of[Any => Any])(projectBody)
    val embedMap = walk(true, fAny, s, toS)(embedBody)

    '{
      new DerivedBasis[F, S](
        ${ project.asExprOf[S => F[Any]] },
        ${ embed.asExprOf[F[Any] => S] },
        ${ projectMap.asExprOf[(S, Any => Any) => F[Any]] },
        ${ embedMap.asExprOf[(F[Any], Any => S) => S] },
      )(using $foldable)
    }
