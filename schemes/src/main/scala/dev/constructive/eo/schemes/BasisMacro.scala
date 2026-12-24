package dev.constructive.eo
package schemes

import scala.annotation.publicInBinary
import scala.quoted.*

import cats.{Applicative, Eval, Foldable, Traverse}

/** The macros behind [[Basis.traverse]] and [[Basis.derived]]. */
@publicInBinary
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
  * the case's own type parameters. The output is a local class overriding the instance's methods
  * directly (see `instance`), so a derived call costs what a hand-written one does.
  */
private[schemes] class BasisMacro(q: Quotes) extends _root_.hearth.MacroCommonsScala3(using q):
  import quotes.reflect.*
  import _root_.hearth.fp.Id
  import _root_.hearth.fp.instances.given

  protected val any = TypeRepr.of[Any]
  protected val slotT = TypeRepr.of[BasisMacro.Slot]
  protected val otherT = TypeRepr.of[BasisMacro.Other]

  protected def sh(t: TypeRepr): String = t.show(using Printer.TypeReprShortCode)

  protected def fail(msg: String): Nothing = report.errorAndAbort(s"cannot derive: $msg")

  // ----- reading the types --------------------------------------------------------------------

  /** One case of a sum, or the product itself: its type, and its fields' names and types. */
  final case class Case(
      name: String,
      tpe: TypeRepr,
      singleton: Boolean,
      fields: List[(String, TypeRepr)],
  )

  /** `t`'s cases: the leaves of a sealed type or enum, or `t` itself when it is a case class. */
  protected def casesOf(t: TypeRepr, role: String): List[Case] =
    def children(e: Enum[?]): List[Case] =
      e.directChildren.toList.flatMap { (n, ch) =>
        import ch.Underlying as U
        leaves(n, TypeRepr.of[U])
      }
    def leaves(name: String, c: TypeRepr): List[Case] =
      c.asType match
        case '[c] =>
          if SingletonValue.parse[c].toOption.isDefined then List(Case(name, rebase(c), true, Nil))
          else if CaseClass.parse[c].toOption.isDefined then
            val r = rebase(c)
            List(Case(name, r, false, fieldsOf(r, role)))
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
              // Hearth's parse follows an alias; the name and fields must too (an alias's own
              // symbol has no case fields)
              val d = t.dealiasKeepOpaques
              List(Case(d.typeSymbol.name, d, false, fieldsOf(d, role)))
            else fail(s"$role ${sh(t)} is neither a sealed type nor a case class")

  /** `t` reached through its owners' paths instead of their `this`: a case's type as Hearth lists
    * it, `Leaf` in `Tree.this`, is valid only inside `Tree`'s body; the code a macro writes
    * elsewhere needs `Tree` as a path (`Scope.this.Tree.Leaf`), or the compiler cannot find the
    * instance a type nested in a class instance belongs to ("does not have an outer accessor").
    */
  private def rebase(t: TypeRepr): TypeRepr =
    def path(p: TypeRepr): TypeRepr = p match
      case th: ThisType =>
        val cls = th.tref.typeSymbol
        th.tref match
          case TypeRef(pre, _) if cls.flags.is(Flags.Module) && !cls.flags.is(Flags.Package) =>
            path(pre).select(cls.companionModule)
          case _ => p
      case _ => p
    t match
      case AppliedType(tc, args) => rebase(tc).appliedTo(args)
      case TypeRef(pre, _)       => path(pre).select(t.typeSymbol)
      case TermRef(pre, _)       => path(pre).select(t.termSymbol)
      case _                     => t

  /** The value of a singleton case: an enum case without parameters, or a case object. */
  private def singleton(c: Case): Term = c.tpe match
    case r: TermRef           => Ref.term(r)
    case tr @ TypeRef(pre, _) =>
      pre.select(tr.typeSymbol.companionModule) match
        case r: TermRef => Ref.term(r)
        case _          => fail(s"no value for ${sh(c.tpe)}")
    case _ => fail(s"no value for ${sh(c.tpe)}")

  protected def fieldsOf(c0: TypeRepr, role: String): List[(String, TypeRepr)] =
    val c = c0.dealiasKeepOpaques
    val cls = c.typeSymbol
    val fields = ConstructorFields.of(using quotes)(cls) { param =>
      fail(s"parameter $param of ${cls.name} in $role is not a val, so it cannot be read")
    }
    fields.map(f => f.name -> c.memberType(f))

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

  protected def functor[F[_]](using scala.quoted.Type[F]): Functor =
    val fOf = (t: TypeRepr) => TypeRepr.of[F].appliedTo(t).dealias.simplified
    val role = "pattern functor"
    val atOther = casesOf(fOf(otherT), role).map(c => c.name -> c).toMap
    val cases = casesOf(fOf(slotT), role).map { c =>
      val other = atOther(c.name)
      c -> c.fields.zip(other.fields).map { case ((name, a), (_, b)) => kind(c.name, name, a, b) }
    }
    Functor(cases, fOf)

  /** A field seen at `Slot` (`a`) and at `Other` (`b`): `A` itself, constant, or containers. */
  protected def kind(cse: String, field: String, a: TypeRepr, b: TypeRepr): Kind =
    if a =:= slotT then Kind.Rec
    else if a =:= b then Kind.Const
    else Kind.Via(shape(cse, field, a, b))

  protected def shape(cse: String, field: String, a: TypeRepr, b: TypeRepr): Shape =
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

  protected def cast(t: Term, to: TypeRepr): Term =
    if t.tpe <:< to then t else TypeApply(Select.unique(t, "asInstanceOf"), List(Inferred(to)))

  protected def call(fn: Term, args: Term*): Term =
    Select.unique(fn, "apply").appliedToArgs(args.toList)

  /** `depth + 1`. */
  protected def plus1(depth: Term): Term =
    Select.overloaded(depth, "+", Nil, List(Literal(IntConstant(1))))

  /** `depth == Engine.OnStackLimit`: where a fused loop hands its input to the heap engine. */
  protected def atLimit(depth: Term): Term =
    Select.overloaded(depth, "==", Nil, List(Literal(IntConstant(Engine.OnStackLimit))))

  protected val ops = Ref(Symbol.requiredModule("dev.constructive.eo.schemes.DerivedOps"))

  /** `DerivedOps.<name>(args)`: an operation on a container field through its `Traverse`. */
  protected def op(name: String, args: Term*): Term =
    Select.unique(ops, name).appliedToArgs(args.toList)

  /** `Eval.defer(rest)`. */
  protected def defer(rest: Term): Term =
    Select
      .unique(Ref(Symbol.requiredModule("cats.Eval")), "defer")
      .appliedToType(any)
      .appliedTo(rest)

  /** A lambda owned by `owner`, its body built from the method symbol and the parameters. The
    * definitions the body made at the splice owner (Hearth's match binds) move into the lambda.
    */
  protected def lambda(owner: Symbol, params: List[TypeRepr], result: TypeRepr)(
      body: (Symbol, List[Term]) => Term
  ): Term =
    val mt = MethodType(List.tabulate(params.size)(i => s"a$i"))(_ => params, _ => result)
    Lambda(
      owner,
      mt,
      (meth, ps) => body(meth, ps.map(_.asInstanceOf[Term])).changeOwner(meth),
    )

  /** `{ class $Derived extends parent { override def …; … }; new $Derived }`: each `(name, params,
    * body)` overrides the parent's method of that name, polymorphic or not, the way a hand-written
    * instance would, so a derived call costs what a hand-written one does. The body sees the
    * method's term parameters cast to `params` (types over `Any`); its result is cast back.
    */
  protected def instance(
      parent: TypeRepr,
      args: List[Term],
      defs: List[(String, List[TypeRepr], (Symbol, List[Term]) => Term)],
  ): Term =
    val pcls = parent.typeSymbol
    val trait_ = pcls.flags.is(Flags.Trait)
    def member(name: String) = pcls.methodMember(name).head
    def flags(name: String) =
      if member(name).flags.is(Flags.Protected) then Flags.Override | Flags.Protected
      else Flags.Override
    val cls = Symbol.newClass(
      Symbol.spliceOwner,
      "$Derived",
      _ => if trait_ then List(TypeRepr.of[Object], parent) else List(parent),
      c =>
        defs.map((n, _, _) =>
          Symbol.newMethod(c, n, parent.memberType(member(n)), flags(n), Symbol.noSymbol)
        ),
      None,
      Flags.Final,
      Symbol.noSymbol,
      Nil,
    )
    def result(t: TypeRepr, targs: List[TypeRepr]): TypeRepr = t match
      case pt: PolyType   => result(pt.appliedTo(targs), Nil)
      case mt: MethodType => result(mt.resType, targs)
      case r              => r
    val methods = defs.map { (n, params, body) =>
      val m = cls.declaredMethod(n).head
      DefDef(
        m,
        argss =>
          val targs = argss.flatten.collect { case t: TypeTree => t.tpe }
          val terms = argss.flatten.collect { case t: Term => t }
          val cast_ = terms.zipAll(params, terms.head, any).take(terms.size).map(cast)
          Some(cast(body(m, cast_), result(parent.memberType(member(n)), targs)).changeOwner(m))
      )
    }
    def init(t: TypeRepr, args: List[Term]) =
      val ctor = t.typeSymbol.primaryConstructor
      ctor
        .paramSymss
        .filterNot(_.exists(_.isTypeParam))
        .foldLeft(Select(New(Inferred(t)), ctor).appliedToTypes(t.typeArgs)) { (t, ps) =>
          if ps.isEmpty then t.appliedToNone else t.appliedToArgs(args)
        }
    val parents =
      if trait_ then List(init(TypeRepr.of[Object], Nil), Inferred(parent))
      else List(init(parent, args))
    val made =
      Typed(Apply(Select(New(TypeIdent(cls)), cls.primaryConstructor), Nil), Inferred(parent))
    Block(List(ClassDef(cls, parents, methods)), made)

  /** `scrut match { case x: C => body(C, x) … }` over `t`'s cases, or the body alone when `t` is a
    * single case class. Written here, not by Hearth's `matchOn`, so each pattern names its case by
    * the rebased type (see `rebase`).
    */
  protected def dispatch(scrut: Term, t: TypeRepr, cases: List[Case], result: TypeRepr)(
      body: (Case, Term) => Term
  ): Term =
    def erased(c: TypeRepr): TypeRepr = c match
      case AppliedType(tc, args) => tc.appliedTo(args.map(_ => TypeBounds.empty))
      case _                     => c
    val sum = t.asType match
      case '[a] => Enum.parse[a].toOption.isDefined
    if !sum then cast(body(cases.head, scrut), result)
    else
      val arms = cases.map { c =>
        if c.singleton then CaseDef(singleton(c), None, cast(body(c, singleton(c)), result))
        else
          val x = Symbol.newBind(Symbol.spliceOwner, "x", Flags.EmptyFlags, erased(c.tpe))
          val pattern = Bind(x, Typed(Wildcard(), Inferred(erased(c.tpe))))
          CaseDef(pattern, None, cast(body(c, cast(Ref(x), c.tpe)), result))
      }
      Match(scrut, arms)

  /** A new value of case `c`, from one term per field. */
  protected def make(c: Case, values: List[Term]): Term =
    c.tpe.asType match
      case '[t] =>
        if c.singleton then singleton(c)
        else
          // Every argument that calls something is evaluated into a `val` first. Passed straight
          // to the constructor, it would run between `new` and `<init>`: a node would be
          // allocated before the calls that build its children and held, uninitialised, across
          // them (pre-order allocation, and C2 emits ~40% more code for `ana`'s recursion).
          val bound = c.fields.zip(values).map {
            case ((n, tpe), v) =>
              val arg = cast(v, tpe)
              if simple(arg) then (n, None, arg)
              else
                val sym = Symbol.newVal(
                  Symbol.spliceOwner,
                  s"$$$n",
                  arg.tpe.widen,
                  Flags.EmptyFlags,
                  Symbol.noSymbol,
                )
                (n, Some(ValDef(sym, Some(arg.changeOwner(sym)))), Ref(sym))
          }
          val args = bound.map((n, _, a) => n -> a).toMap
          val made = CaseClass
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
          bound.flatMap(_._2) match
            case Nil  => made
            case defs => Block(defs, made)

  /** A read of a local or a field (possibly cast): safe to pass straight to a constructor. */
  protected def simple(t: Term): Boolean = t match
    case _: Ident | _: Literal                         => true
    case Select(q, _)                                  => simple(q)
    case TypeApply(Select(q, "asInstanceOf"), List(_)) => simple(q)
    case _                                             => false

  protected def get(x: Term, field: String): Term = Select.unique(x, field)

  /** Each child among `fields` (a value, its container's `Traverse`, its kind) pushed onto `st`, in
    * field order: the order every heap engine's `close` reads the children's results back in.
    */
  protected def pushes(st: Term, fields: List[(Term, Option[Term], Kind)]): Term =
    fields.collect {
      case (v, _, Kind.Rec)    => Select.unique(st, "push").appliedTo(v)
      case (v, t, Kind.Via(_)) => op("pushAll", t.get, v, st)
    } match
      case Nil => Literal(UnitConstant())
      case ps  => Block(ps.init, ps.last)

  /** [[pushes]] for the layer `fv`, of type `fT` (`F` at some type), matched by its case. Never
    * through `F`'s own `Traverse`, whose order a lawful instance is free to choose.
    */
  protected def pushLayer(fv: Term, fT: TypeRepr, sh: Setup, st: Term): Term =
    val kinds = sh.kinded.map((c, ks) => c.name -> ks).toMap
    dispatch(fv, fT, casesOf(fT, "pattern functor"), TypeRepr.of[Unit]) { (c, x) =>
      pushes(
        st,
        c.fields
          .zip(kinds(c.name))
          .map((f, k) => (get(x, f._1), sh.traverses.get((c.name, f._1)), k)),
      )
    }

  /** One `val` per container field holding its `Traverse` (composed for nested containers), so the
    * derived functions summon and compose nothing per call. Keyed by case and field name.
    */
  protected def hoist(
      cases: List[(Case, List[Kind])]
  ): (List[ValDef], Map[(String, String), Term]) =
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

  /** What both derivations start from: `F`'s classified cases, `F[Any]`, and the hoisted vals. */
  final case class Setup(
      kinded: List[(Case, List[Kind])],
      fOf: TypeRepr => TypeRepr,
      fAny: TypeRepr,
      vals: List[ValDef],
      traverses: Map[(String, String), Term],
  )

  protected def setup[F[_]](using scala.quoted.Type[F]): Setup =
    val Functor(kinded, fOf) = functor[F]
    val (vals, traverses) = hoist(kinded)
    Setup(kinded, fOf, fOf(any), vals, traverses)

  // ----- Traverse ----------------------------------------------------------------------------

  def traverse[F[_]](using scala.quoted.Type[F]): Expr[Traverse[F]] =
    val Setup(kinded, _, fAny, vals, traverses) = setup[F]
    val anyCases = casesOf(fAny, "pattern functor")
    val kinds = kinded.map((c, ks) => c.name -> ks).toMap
    def fields(c: Case) = c.fields.map(_._1).zip(kinds(c.name))
    def slots(c: Case) = fields(c).filter(_._2 != Kind.Const)
    def via(c: Case, field: String) = traverses((c.name, field))

    /** One term per field of `c` holding `A`: `rec` of a child, `inner` of a container's. */
    def each(c: Case, x: Term)(rec: Term => Term, inner: (Term, Term) => Term): List[Term] =
      slots(c).map((field, k) =>
        if k == Kind.Rec then rec(get(x, field)) else inner(via(c, field), get(x, field))
      )

    /** A new `c` from one value per field holding `A`; the constants are copied from `x`. */
    def fill(c: Case, x: Term, values: List[Term]): Term =
      val it = values.iterator
      make(c, fields(c).map((fld, k) => if k == Kind.Const then get(x, fld) else it.next()))

    val map = (_: Symbol, ps: List[Term]) =>
      dispatch(ps(0), fAny, anyCases, fAny) { (c, x) =>
        if slots(c).isEmpty then ps(0)
        else fill(c, x, each(c, x)(call(ps(1), _), op("map", _, _, ps(1))))
      }

    val traverse = (m: Symbol, ps: List[Term]) =>
      val List(fa, f, g) = ps.take(3): @unchecked
      dispatch(fa, fAny, anyCases, any) { (c, x) =>
        val effects = each(c, x)(call(f, _), op("traverse", _, _, f, g))
        effects.size match
          case 0           => Select.unique(g, "pure").appliedToType(any).appliedTo(fa)
          case n if n > 22 => fail(s"case ${c.name} has more than 22 fields holding A")
          case n           =>
            val rebuild = lambda(m, List.fill(n)(any), any)((_, params) => fill(c, x, params))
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

    val foldLeft = (_: Symbol, ps: List[Term]) =>
      val fa = ps(0)
      val b = ps(1)
      val f = ps(2)
      dispatch(fa, fAny, anyCases, any) { (c, x) =>
        slots(c).foldLeft(b) {
          case (acc, (field, Kind.Rec)) => call(f, acc, get(x, field))
          case (acc, (field, _))        => op("foldLeft", via(c, field), get(x, field), acc, f)
        }
      }

    val evalAny = TypeRepr.of[Eval[Any]]
    val foldRight = (_: Symbol, ps: List[Term]) =>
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

    val fn = TypeRepr.of[Any => Any]
    val built = instance(
      TypeRepr.of[Traverse].appliedTo(TypeRepr.of[F]),
      Nil,
      List(
        ("map", List(fAny, fn), map),
        ("traverse", List(fAny, fn, TypeRepr.of[Applicative[DerivedOps.Ap]]), traverse),
        ("foldLeft", List(fAny, any, TypeRepr.of[(Any, Any) => Any]), foldLeft),
        ("foldRight", List(fAny, evalAny, TypeRepr.of[(Any, Eval[Any]) => Eval[Any]]), foldRight),
      ),
    )
    Block(vals, built).asExprOf[Traverse[F]]

  /** Each case of `s` with its case in `F` (at `Any`) and that case's field kinds. */
  protected def paired(
      s: TypeRepr,
      kinded: List[(Case, List[Kind])],
      fOf: TypeRepr => TypeRepr,
  ): List[(Case, Case, List[Kind])] =
    val fAny = fOf(any)
    val sCases = casesOf(s, "recursive type")
    val anyCases = casesOf(fAny, "pattern functor").map(c => c.name -> c).toMap
    val atS = casesOf(fOf(s), "pattern functor").map(c => c.name -> c).toMap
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
    pairs

  // ----- Basis -------------------------------------------------------------------------------

  def basis[F[_], S](
      foldable: Expr[Foldable[F]]
  )(using scala.quoted.Type[F], Type[S]): Expr[Basis[F, S]] =
    val s = TypeRepr.of[S]
    val sh = setup[F]
    val Setup(kinded, fOf, fAny, vals, traverses) = sh
    val sCases = casesOf(s, "recursive type")
    val pairs = paired(s, kinded, fOf)

    /** `f` (when given) applied to each child: plain, or through the field's `Traverse`. */
    def walk(mapped: Boolean)(body: (Term, Term => Term, (Term, Term) => Term) => Term)(
        @annotation.unused m: Symbol,
        ps: List[Term],
    ): Term =
      val f = if mapped then Some(ps(1)) else None
      body(ps(0), v => f.fold(v)(call(_, v)), (t, v) => f.fold(v)(op("map", t, v, _)))

    /** `sv` matched by its case of `S`: `body(x, fc, fields)`, `fc` the paired case of `F` and each
      * field its value, the `Traverse` of its container (if any) and its kind.
      */
    def onCase(sv: Term, result: TypeRepr)(
        body: (Case, List[(Term, Option[Term], Kind)]) => Term
    ): Term =
      dispatch(sv, s, sCases, result) { (sc, x) =>
        val (_, fc, kinds) = pairs.find(_._1 == sc).get
        val fields = sc.fields.zip(fc.fields).zip(kinds).map {
          case (((sf, _), (ff, _)), k) => (get(x, sf), traverses.get((fc.name, ff)), k)
        }
        body(fc, fields)
      }

    def projectBody(sv: Term, rec: Term => Term, within: (Term, Term) => Term): Term =
      onCase(sv, fAny) { (fc, fields) =>
        make(
          fc,
          fields.map {
            case (v, _, Kind.Const) => v
            case (v, _, Kind.Rec)   => rec(v)
            case (v, t, _)          => within(t.get, v)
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

    /** A loop's body: at the depth limit `deep(in)`, else `body(in, f, rec, within)`, where `rec`
      * runs the loop on a child one level deeper and `within` on each child inside a container.
      */
    def loop(body: (Term, Term, Term => Term, (Term, Term) => Term) => Term)(
        m: Symbol,
        ps: List[Term],
    ): Term =
      val List(in, f, deep, depth) = ps: @unchecked
      def rec(c: Term) = Select(This(m.owner), m).appliedToArgs(List(c, f, deep, plus1(depth)))
      val within = (t: Term, v: Term) =>
        op("map", t, v, lambda(m, List(any), any)((_, c) => rec(c.head)))
      If(atLimit(depth), call(deep, in), body(in, f, rec, within))

    val foldAny =
      loop((sv, combine, rec, within) => call(combine, sv, projectBody(sv, rec, within)))

    val stopT = TypeRepr.of[Stop]
    val buildAny = loop { (n, step, rec, within) =>
      val sym = Symbol.newVal(Symbol.spliceOwner, "layer", any, Flags.EmptyFlags, Symbol.noSymbol)
      val l = Ref(sym)
      val stopped = TypeApply(Select.unique(l, "isInstanceOf"), List(Inferred(stopT)))
      Block(
        List(ValDef(sym, Some(call(step, n).changeOwner(sym)))),
        If(stopped, get(cast(l, stopT), "value"), cast(embedBody(cast(l, fAny), rec, within), any)),
      )
    }

    // The heap engine's read of a node, or of a layer: its children pushed in field order, as
    // `projectMap` / `embedMap` read their results back.
    val pushAny = (_: Symbol, ps: List[Term]) =>
      val List(sv, st) = ps: @unchecked
      onCase(sv, TypeRepr.of[Unit])((_, fields) => pushes(st, fields))
    val pushLayerAny = (_: Symbol, ps: List[Term]) => pushLayer(ps(0), fAny, sh, ps(1))

    val fn = TypeRepr.of[Any => Any]
    val loopParams = List(any, TypeRepr.of[(Any, Any) => Any], fn, TypeRepr.of[Int])
    val built = instance(
      TypeRepr.of[DerivedBasis].appliedTo(List(TypeRepr.of[F], s)),
      List(foldable.asTerm),
      List(
        ("projectAny", List(s), walk(false)(projectBody)),
        ("embedAny", List(fAny), walk(false)(embedBody)),
        ("projectMap", List(s, fn), walk(true)(projectBody)),
        ("embedMap", List(fAny, fn), walk(true)(embedBody)),
        ("foldAny", s :: loopParams.tail, foldAny),
        ("buildAny", any :: fn :: loopParams.drop(2), buildAny),
        ("pushAny", List(s, TypeRepr.of[HeapStack]), pushAny),
        ("pushLayerAny", List(fAny, TypeRepr.of[HeapStack]), pushLayerAny),
      ),
    )
    Block(vals, built).asExprOf[Basis[F, S]]
