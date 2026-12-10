package dev.constructive.eo
package schemes

import scala.quoted.*

import cats.{Applicative, Eval, Foldable, Traverse}

/** The macros behind [[Basis.traverse]] and [[Basis.derived]]. */
private[schemes] object BasisMacro:

  /** Stand-ins for a pattern functor's argument, to tell where it occurs in a field's type. */
  sealed trait Slot
  sealed trait Other

  def traverse[F[_]: Type](using q: Quotes): Expr[Traverse[F]] = new BasisMacro(q).traverse[F]

  def basis[F[_]: Type, S: Type](foldable: Expr[Foldable[F]])(using q: Quotes): Expr[Basis[F, S]] =
    new BasisMacro(q).basis[F, S](foldable)

/** Hearth reads the types: a sum's cases (nested sealed types flattened), each case's type with the
  * parent's arguments carried over (`LitF[N]` for `ExprF[N, A]`), singletons, the pattern match
  * over the cases and the constructor calls. Field types come from `memberType`, which substitutes
  * the case's own type parameters; the derived functions are reflect `Lambda`s with explicit
  * owners.
  */
final private class BasisMacro(q: Quotes) extends _root_.hearth.MacroCommonsScala3(using q):
  import quotes.reflect.*
  import _root_.hearth.fp.Id
  import _root_.hearth.fp.instances.given

  private val any = TypeRepr.of[Any]
  private val slotT = TypeRepr.of[BasisMacro.Slot]
  private val otherT = TypeRepr.of[BasisMacro.Other]

  private def sh(t: TypeRepr): String = t.show(using Printer.TypeReprShortCode)

  private def fail(msg: String): Nothing = report.errorAndAbort(s"cannot derive: $msg")

  // ----- reading the types --------------------------------------------------------------------

  /** One case of a sum, or the product itself: its type, and its fields' names and types. */
  final case class Case(
      name: String,
      tpe: TypeRepr,
      singleton: Boolean,
      fields: List[(String, TypeRepr)],
  )

  /** `t`'s cases: the leaves of a sealed type or enum, or `t` itself when it is a case class. */
  private def casesOf(t: TypeRepr, role: String): List[Case] =
    def children(e: Enum[?]): List[Case] =
      e.directChildren.toList.flatMap { (n, ch) =>
        import ch.Underlying as U
        leaves(n, TypeRepr.of[U])
      }
    def leaves(name: String, c: TypeRepr): List[Case] =
      c.asType match
        case '[c] =>
          if SingletonValue.parse[c].toOption.isDefined then List(Case(name, c, true, Nil))
          else if CaseClass.parse[c].toOption.isDefined then
            List(Case(name, c, false, fieldsOf(c, role)))
          else
            Enum.parse[c].toOption match
              case Some(e) => children(e)
              case None    => fail(s"${sh(c)} in $role ${sh(t)} is neither a case nor sealed")
    t.asType match
      case '[a] =>
        Enum.parse[a].toOption match
          case Some(e) => children(e)
          case None    =>
            if CaseClass.parse[a].toOption.isDefined then
              List(Case(t.typeSymbol.name, t, false, fieldsOf(t, role)))
            else fail(s"$role ${sh(t)} is neither a sealed type nor a case class")

  private def fieldsOf(c: TypeRepr, role: String): List[(String, TypeRepr)] =
    val cls = c.typeSymbol
    if cls.primaryConstructor.paramSymss.count(!_.exists(_.isTypeParam)) > 1 then
      fail(s"${cls.name} in $role has more than one parameter list")
    cls.caseFields.map(f => f.name -> c.memberType(f))

  /** Where a pattern-functor field holds the argument `A`. */
  enum Kind:
    case Const
    case Rec

    /** `G[…A…]`: the children sit inside type constructors, each with a `Traverse`. */
    case Via(shape: Shape)

  /** A field type's layers down to `A`: `List[Option[A]]` is `List`, then `Option`. */
  final case class Shape(traverse: Term, inner: Option[Shape])

  /** `F`'s cases with their fields classified, and `F` applied to a type. */
  final case class Functor(cases: List[(Case, List[Kind])], fOf: TypeRepr => TypeRepr)

  private def functor[F[_]](using scala.quoted.Type[F]): Functor =
    val fOf = (t: TypeRepr) => TypeRepr.of[F].appliedTo(t).dealias.simplified
    val role = "pattern functor"
    val atOther = casesOf(fOf(otherT), role).map(c => c.name -> c).toMap
    val cases = casesOf(fOf(slotT), role).map { c =>
      val other = atOther(c.name)
      c -> c.fields.zip(other.fields).map { case ((name, a), (_, b)) => kind(c.name, name, a, b) }
    }
    Functor(cases, fOf)

  /** A field seen at `Slot` (`a`) and at `Other` (`b`): `A` itself, constant, or containers. */
  private def kind(cse: String, field: String, a: TypeRepr, b: TypeRepr): Kind =
    if a =:= slotT then Kind.Rec
    else if a =:= b then Kind.Const
    else Kind.Via(shape(cse, field, a, b))

  private def shape(cse: String, field: String, a: TypeRepr, b: TypeRepr): Shape =
    def shown = sh(a).replace(sh(slotT), "A")
    def unsupported =
      fail(
        s"field $field of $cse has type $shown; a field must be A, built from A by type " +
          "constructors that each have a Traverse (List[A], Either[E, A], List[Option[A]], …), " +
          "or not mention A"
      )
    (a.dealias, b.dealias) match
      case (AppliedType(tc, as), AppliedType(_, bs)) if as.size == bs.size =>
        as.indices.filterNot(i => as(i) =:= bs(i)).toList match
          case List(i) =>
            // the type constructor with every argument fixed but the one holding A
            val g =
              if as.size == 1 then tc
              else
                TypeLambda(
                  List("x"),
                  _ => List(TypeBounds.empty),
                  tl => tc.appliedTo(as.updated(i, tl.param(0))),
                )
            val traverse = Implicits.search(TypeRepr.of[Traverse].appliedTo(g)) match
              case ok: ImplicitSearchSuccess => ok.tree
              case _                         =>
                fail(s"field $field of $cse is $shown, but no Traverse[${sh(g)}] is in scope")
            val inner = if as(i) =:= slotT then None else Some(shape(cse, field, as(i), bs(i)))
            Shape(traverse, inner)
          case _ => unsupported
      case _ => unsupported

  // ----- tree helpers ------------------------------------------------------------------------

  private def cast(t: Term, to: TypeRepr): Term =
    if t.tpe <:< to then t else TypeApply(Select.unique(t, "asInstanceOf"), List(Inferred(to)))

  private def call(fn: Term, args: Term*): Term =
    Select.unique(fn, "apply").appliedToArgs(args.toList)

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

  /** A lambda owned by `owner`, its body built from the method symbol and the parameters. The
    * definitions the body made at the splice owner (Hearth's match binds) move into the lambda.
    */
  private def lambda(owner: Symbol, params: List[TypeRepr], result: TypeRepr)(
      body: (Symbol, List[Term]) => Term
  ): Term =
    val mt = MethodType(List.tabulate(params.size)(i => s"a$i"))(_ => params, _ => result)
    Lambda(
      owner,
      mt,
      (meth, ps) => body(meth, ps.map(_.asInstanceOf[Term])).changeOwner(meth),
    )

  /** `scrut match { case x: C => body(C, x) … }` over `t`'s cases (Hearth's `matchOn`, nested
    * sealed types matched again inside), or the body alone when `t` is a single case class.
    */
  private def dispatch(scrut: Term, t: TypeRepr, cases: List[Case], result: TypeRepr)(
      body: (Case, Term) => Term
  ): Term =
    def caseFor(c: TypeRepr) = cases.find(_.tpe =:= c)
    t.asType match
      case '[a] =>
        result.asType match
          case '[b] =>
            dispatchAs[a, b](scrut, cases, result, caseFor, body)

  private def dispatchAs[a: Type, b: Type](
      scrut: Term,
      cases: List[Case],
      result: TypeRepr,
      caseFor: TypeRepr => Option[Case],
      body: (Case, Term) => Term,
  ): Term =
    def on[x: Type](value: Expr[x], e: Enum[x]): Expr[b] =
      e.matchOn[Id, b](value) { matched =>
        import matched.{Underlying as C, value as v}
        caseFor(TypeRepr.of[C]) match
          case Some(c) => cast(body(c, v.asTerm), result).asExprOf[b]
          case None    =>
            Enum.parse[C].toOption match
              case Some(sub) => on[C](v, sub)
              case None      => fail(s"no case for ${sh(TypeRepr.of[C])}")
      }.getOrElse(fail(s"${sh(TypeRepr.of[x])} has no cases"))
    Enum.parse[a].toOption match
      case Some(e) => on[a](scrut.asExprOf[a], e).asTerm
      case None    => cast(body(cases.head, scrut), result)

  /** A new value of case `c`, from one term per field. */
  private def make(c: Case, values: List[Term]): Term =
    c.tpe.asType match
      case '[t] =>
        if c.singleton then SingletonValue.parse[t].toOption.get.singletonExpr.asTerm
        else
          val args = c.fields.zip(values).map { case ((n, tpe), v) => n -> cast(v, tpe) }.toMap
          CaseClass
            .parse[t]
            .toOption
            .get
            .construct[Id] { param =>
              val arg = args(param.name)
              arg.tpe.widen.asType match
                case '[p] => Existential[Expr, p](arg.asExprOf[p])
            }
            .getOrElse(fail(s"the constructor of ${sh(c.tpe)} is not accessible"))
            .asTerm

  private def get(x: Term, field: String): Term = Select.unique(x, field)

  /** One `val` per container field holding its `Traverse` (composed for nested containers), so the
    * derived functions summon and compose nothing per call. Keyed by case and field name.
    */
  private def hoist(cases: List[(Case, List[Kind])]): (List[ValDef], Map[(String, String), Term]) =
    def term(s: Shape): Term = s.inner.fold(s.traverse)(i => op("compose", s.traverse, term(i)))
    val defs = for
      (c, kinds) <- cases
      case ((field, _), Kind.Via(s)) <- c.fields.zip(kinds)
    yield
      val sym = Symbol.newVal(
        Symbol.spliceOwner,
        s"traverse$$${c.name}$$$field",
        TypeRepr.of[AnyRef],
        Flags.EmptyFlags,
        Symbol.noSymbol,
      )
      (c.name, field) -> ValDef(sym, Some(term(s).changeOwner(sym)))
    (defs.map(_._2), defs.map((k, d) => k -> Ref(d.symbol)).toMap)

  // ----- Traverse ----------------------------------------------------------------------------

  def traverse[F[_]](using scala.quoted.Type[F]): Expr[Traverse[F]] =
    val Functor(kinded, fOf) = functor[F]
    val fAny = fOf(any)
    val (vals, traverses) = hoist(kinded)
    val anyCases = casesOf(fAny, "pattern functor")
    val kinds = kinded.map((c, ks) => c.name -> ks).toMap
    val owner = Symbol.spliceOwner
    def fields(c: Case) = c.fields.map(_._1).zip(kinds(c.name))
    def slots(c: Case) = fields(c).filter(_._2 != Kind.Const)
    def via(c: Case, field: String) = traverses((c.name, field))

    val map = lambda(owner, List(fAny, TypeRepr.of[Any => Any]), fAny) { (_, ps) =>
      val fa = ps(0)
      val f = ps(1)
      dispatch(fa, fAny, anyCases, fAny) { (c, x) =>
        if slots(c).isEmpty then fa
        else
          make(
            c,
            fields(c).map {
              case (field, Kind.Const) => get(x, field)
              case (field, Kind.Rec)   => call(f, get(x, field))
              case (field, _)          => op("map", via(c, field), get(x, field), f)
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
      dispatch(fa, fAny, anyCases, any) { (c, x) =>
        val effects = slots(c).map {
          case (field, Kind.Rec) => call(f, get(x, field))
          case (field, _)        => op("traverse", via(c, field), get(x, field), f, g)
        }
        effects.size match
          case 0           => Select.unique(g, "pure").appliedToType(any).appliedTo(fa)
          case n if n > 22 => fail(s"case ${c.name} has more than 22 fields holding A")
          case n           =>
            val rebuild = lambda(m, List.fill(n)(any), any) { (_, params) =>
              val it = params.iterator
              make(c, fields(c).map((fld, k) => if k == Kind.Const then get(x, fld) else it.next()))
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

    val foldLeft = lambda(owner, List(fAny, any, TypeRepr.of[(Any, Any) => Any]), any) { (_, ps) =>
      val fa = ps(0)
      val b = ps(1)
      val f = ps(2)
      dispatch(fa, fAny, anyCases, any) { (c, x) =>
        slots(c).foldLeft(b) {
          case (acc, (field, Kind.Rec)) => call(f, acc, get(x, field))
          case (acc, (field, _))        => op("foldLeft", via(c, field), get(x, field), acc, f)
        }
      }
    }

    val evalAny = TypeRepr.of[Eval[Any]]
    val foldRight =
      lambda(owner, List(fAny, evalAny, TypeRepr.of[(Any, Eval[Any]) => Eval[Any]]), evalAny) {
        (_, ps) =>
          val fa = ps(0)
          val lb = ps(1)
          val f = ps(2)
          dispatch(fa, fAny, anyCases, evalAny) { (c, x) =>
            // Every step but the last gets the rest of the fold deferred, so an `f` that never
            // forces its second argument stops the fold there (cats' `foldRight` laziness law).
            slots(c).foldRight(lb) {
              case ((field, k), rest) =>
                val later = if rest eq lb then rest else defer(rest)
                k match
                  case Kind.Rec => call(f, get(x, field), later)
                  case _        => op("foldRight", via(c, field), get(x, field), later, f)
            }
          }
      }

    val built = '{
      new DerivedTraverse[F](
        ${ map.asExprOf[(F[Any], Any => Any) => F[Any]] },
        ${ traverse.asExprOf[(F[Any], Any => Any, Applicative[DerivedOps.Ap]) => Any] },
        ${ foldLeft.asExprOf[(F[Any], Any, (Any, Any) => Any) => Any] },
        ${ foldRight.asExprOf[(F[Any], Eval[Any], (Any, Eval[Any]) => Eval[Any]) => Eval[Any]] },
      )
    }
    Block(vals, built.asTerm).asExprOf[Traverse[F]]

  // ----- Basis -------------------------------------------------------------------------------

  def basis[F[_], S](
      foldable: Expr[Foldable[F]]
  )(using scala.quoted.Type[F], Type[S]): Expr[Basis[F, S]] =
    val s = TypeRepr.of[S]
    val Functor(kinded, fOf) = functor[F]
    val fAny = fOf(any)
    val (vals, traverses) = hoist(kinded)
    val sCases = casesOf(s, "recursive type")
    val anyCases = casesOf(fAny, "pattern functor").map(c => c.name -> c).toMap
    val atS = casesOf(fOf(s), "pattern functor").map(c => c.name -> c).toMap

    /** Each case of `S` with its case in `F` (at `Any`) and that case's field kinds. */
    val pairs = sCases.map { sc =>
      val (fc, kinds) = kinded
        .find(_._1.name == sc.name + "F")
        .orElse(kinded.find(_._1.name == sc.name))
        .getOrElse(
          fail(s"${sh(s)}'s case ${sc.name} has no case ${sc.name}F (or ${sc.name}) in ${sh(fAny)}")
        )
      if sc.singleton != fc.singleton || sc.fields.size != fc.fields.size then
        fail(
          s"${sc.name} and ${fc.name} differ in shape (${sc.fields.size} fields vs ${fc.fields.size})"
        )
      sc.fields.zip(atS(fc.name).fields).foreach {
        case ((sf, actual), (ff, expected)) =>
          if !(actual =:= expected) then
            fail(
              s"field ${sc.name}.$sf: ${sh(actual)} does not match ${fc.name}.$ff, which needs ${sh(expected)}"
            )
      }
      (sc, anyCases(fc.name), kinds)
    }
    kinded.filterNot((fc, _) => pairs.exists(_._2.name == fc.name)).foreach { (fc, _) =>
      fail(s"${sh(fAny)}'s case ${fc.name} has no case in ${sh(s)}")
    }
    val owner = Symbol.spliceOwner

    /** `f` (when `mapped`) applied to each child: plain, or through the field's `Traverse`. */
    def walk(mapped: Boolean, in: TypeRepr, out: TypeRepr, fn: TypeRepr)(
        body: (Term, Term => Term, (Term, Term) => Term) => Term
    ): Term =
      lambda(owner, if mapped then List(in, fn) else List(in), out) { (_, ps) =>
        val f = ps.lift(1)
        body(ps(0), v => f.fold(v)(call(_, v)), (t, v) => f.fold(v)(op("map", t, v, _)))
      }

    def projectBody(sv: Term, rec: Term => Term, within: (Term, Term) => Term): Term =
      dispatch(sv, s, sCases, fAny) { (sc, x) =>
        val (_, fc, kinds) = pairs.find(_._1 == sc).get
        make(
          fc,
          sc.fields.zip(fc.fields).zip(kinds).map {
            case (((sf, _), (ff, _)), k) =>
              k match
                case Kind.Const => get(x, sf)
                case Kind.Rec   => rec(get(x, sf))
                case _          => within(traverses((fc.name, ff)), get(x, sf))
          },
        )
      }

    def embedBody(fv: Term, rec: Term => Term, within: (Term, Term) => Term): Term =
      dispatch(fv, fAny, pairs.map(_._2), s) { (fc, y) =>
        val (sc, _, kinds) = pairs.find(_._2 == fc).get
        make(
          sc,
          fc.fields.zip(kinds).map {
            case ((ff, _), k) =>
              k match
                case Kind.Const => get(y, ff)
                case Kind.Rec   => rec(get(y, ff))
                case _          => within(traverses((fc.name, ff)), get(y, ff))
          },
        )
      }

    val toS = TypeRepr.of[Function1].appliedTo(List(any, s))
    val project = walk(false, s, fAny, any)(projectBody)
    val embed = walk(false, fAny, s, any)(embedBody)
    val projectMap = walk(true, s, fAny, TypeRepr.of[Any => Any])(projectBody)
    val embedMap = walk(true, fAny, s, toS)(embedBody)

    val built = '{
      new DerivedBasis[F, S](
        ${ project.asExprOf[S => F[Any]] },
        ${ embed.asExprOf[F[Any] => S] },
        ${ projectMap.asExprOf[(S, Any => Any) => F[Any]] },
        ${ embedMap.asExprOf[(F[Any], Any => S) => S] },
      )(using $foldable)
    }
    Block(vals, built.asTerm).asExprOf[Basis[F, S]]
