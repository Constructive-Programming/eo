package dev.constructive.eo
package schemes

import scala.annotation.publicInBinary
import scala.collection.mutable
import scala.quoted.*
import scala.quoted.Type as QType
import scala.util.control.NoStackTrace

import optics.{Getter, Review}

/** The macros behind [[Schemes.cata]], [[Schemes.ana]] and [[Schemes.hylo]]: each writes the scheme
  * as one recursive method at the call site, the way it would be written by hand.
  */
@publicInBinary
private[schemes] object FuseMacro:

  /** Thrown, unreported, where `BasisMacro` would fail a derivation: the scheme is then not fused.
    */
  private object CannotFuse extends Exception with NoStackTrace

  /** Each takes the scheme's algebra or coalgebra several times (see [[FuseMacro]]): `cata` its
    * algebra three times, then its `Traverse` and basis; `ana` its coalgebra three times, then its
    * `Traverse` and basis; `hylo` its coalgebra three times, its algebra three times, then its
    * `Traverse`.
    */
  def cata[F[_]: Type, S: Type, A: Type](in: Expr[Any]*)(using Quotes): Expr[Getter[S, A]] =
    new FuseMacro(quotes).cata[F, S, A](in)

  def ana[F[_]: Type, A: Type, S: Type](in: Expr[Any]*)(using Quotes): Expr[Review[S, A]] =
    new FuseMacro(quotes).ana[F, A, S](in)

  def hylo[F[_]: Type, A: Type, B: Type](in: Expr[Any]*)(using Quotes): Expr[Getter[A, B]] =
    new FuseMacro(quotes).hylo[F, A, B](in)

/** Fusion, on top of the derivation's reading of the types.
  *
  * A scheme becomes `def go(in, depth)`: the input's cases matched (`cata`) or the coalgebra's body
  * walked to the layers it returns (`ana`, `hylo`), each child run by `go` one level deeper, and at
  * `Engine.OnStackLimit` levels the input handed to the heap engine, which is stack-safe at any
  * depth. The heap engine is the inline walk `HeapStack.run`, at this call site: a node's children
  * pushed (by the derived basis' `pushChildren`, or from the coalgebra's layer), and the node
  * folded by the algebra matched in place again, its children's results read off the engine's stack
  * — no layer of results is built (`ana` makes each node from the coalgebra's layer there). Where
  * `F` is linear (no container field, at most one child per case) it is a walk down the chain onto
  * an array, then back up, its one child's result in a local: `HeapStack.linear` for `cata`, which
  * holds each input node, and for `ana` / `hylo` a method `walk` written here, its step the
  * coalgebra's body, holding for each node only what the fold reads of its layer. A scheme over a
  * basis needs a derived one (a `DerivedBasis`, tested at the call site), whose cases pair by name
  * as they do here; any other basis runs the runtime version.
  *
  * An algebra written in place (`Unfold.algebra { case … }`) is matched against the layer `go`
  * knows it is building, so the layer is never built (case-of-known-constructor): a case's binders
  * become the children's results. A case that cannot be read that way (a nested pattern, a type
  * test, a case reached for a second constructor), or an algebra not written in place, is called on
  * the built layer instead. A coalgebra written in place has each layer it returns replaced by the
  * node or the result; any other layer it returns is matched by its case.
  *
  * The scheme's algebra and coalgebra arrive more than once: one copy runs as a value, the others
  * are taken apart — one for `go`, and one more for the heap engine (an algebra's `close`, a
  * coalgebra's step in `walk`). Inlining copies each use of an inline parameter with fresh symbols,
  * so no two copies define the same symbol.
  */
final private class FuseMacro(q: Quotes) extends BasisMacro(q):
  import quotes.reflect.*

  override protected def fail(msg: String): Nothing = throw FuseMacro.CannotFuse

  /** `fuse`, or `fallback` where the types cannot be read. */
  private def attempt[T](fuse: => Expr[T], fallback: => Expr[T]): Expr[T] =
    try fuse
    catch case FuseMacro.CannotFuse => fallback

  private val intT = TypeRepr.of[Int]

  /** `val name: tpe = rhs` at the splice owner. */
  private def bind(name: String, rhs: Term, tpe: TypeRepr): (ValDef, Symbol) =
    val sym = Symbol.newVal(Symbol.spliceOwner, name, tpe, Flags.EmptyFlags, Symbol.noSymbol)
    (ValDef(sym, Some(rhs.changeOwner(sym))), sym)

  /** `def go(in: I, depth: Int): R = body(go, in, depth)`, and the function `in => go(in, 0)`. */
  private def recursive(in: TypeRepr, out: TypeRepr)(
      body: ((Term, Term) => Term, Term, Term) => Term
  ): (DefDef, Term) =
    val mt = MethodType(List("in", "depth"))(_ => List(in, intT), _ => out)
    val go = Symbol.newMethod(Symbol.spliceOwner, "go", mt, Flags.EmptyFlags, Symbol.noSymbol)
    def self(c: Term, depth: Term) = Ref(go).appliedToArgs(List(c, depth))
    val defn = DefDef(
      go,
      {
        case List(List(i: Term, d: Term)) => Some(cast(body(self, i, d), out).changeOwner(go))
        case _                            => None
      },
    )
    (
      defn,
      lambda(Symbol.spliceOwner, List(in), out)((_, ps) => self(ps.head, Literal(IntConstant(0))))
    )

  // ----- reading the algebras -----------------------------------------------------------------

  private def strip(t: Term): Term = t match
    case Inlined(_, Nil, e) => strip(e)
    case Typed(e, _)        => strip(e)
    case Block(Nil, e)      => strip(e)
    case _                  => t

  private val algebraSym = Symbol.requiredMethod("dev.constructive.eo.optics.Unfold.algebra")
  private val coalgebraSym = Symbol.requiredMethod("dev.constructive.eo.optics.Fold.coalgebra")

  /** The function written in place as `method`'s first argument: its parameter and body. */
  private def lambdaIn(t: Term, method: Symbol): Option[(Symbol, Term)] =
    def firstArgs(t: Term): Option[List[Term]] = strip(t) match
      case a @ Apply(fn, args) if a.symbol == method =>
        strip(fn) match
          case inner: Apply => firstArgs(inner)
          case _            => Some(args)
      case _ => None
    firstArgs(t).flatMap(_.headOption).map(strip).flatMap {
      case b: Block =>
        Lambda.unapply(b).collect { case (List(p), body) => (p.symbol, body) }
      case _ => None
    }

  /** An algebra written in place as a pattern match on its layer: its cases. */
  final case class Cases(cases: List[CaseDef])

  private def casesIn(alg: Term): Option[Cases] =
    lambdaIn(alg, algebraSym).flatMap { (p, body) =>
      strip(body) match
        case Match(sel, cases) if strip(sel).symbol == p && !cases.exists(uses(_, p)) =>
          Some(Cases(cases))
        case _ => None
    }

  private def uses(t: Tree, sym: Symbol): Boolean =
    new TreeAccumulator[Boolean]:
      def foldTree(found: Boolean, tree: Tree)(owner: Symbol): Boolean =
        found || (tree match
          case i: Ident if i.symbol == sym => true
          case _                           => foldOverTree(false, tree)(owner))
    .foldTree(false, t)(Symbol.spliceOwner)

  /** `t`, taken out of the user's function, with each reference to a key of `to` replaced by its
    * value; its definitions now belong to the splice owner, like everything the macro builds.
    */
  private def subst(t: Term, to: Map[Symbol, Symbol]): Term =
    new TreeMap:
      override def transformTerm(tree: Term)(owner: Symbol): Term = tree match
        case i: Ident if to.contains(i.symbol) => Ref(to(i.symbol))
        case _                                 => super.transformTerm(tree)(owner)
    .transformTerm(t)(Symbol.spliceOwner)
      .changeOwner(Symbol.spliceOwner)

  /** How a case's pattern meets a known constructor. */
  enum Hit:
    /** It cannot match: another constructor. */
    case Skip

    /** It is not read: the layer is built and the whole algebra called on it. */
    case Unread

    /** It matches, binding fields by position (`fields`) and the whole layer (`whole`). */
    case Binds(fields: List[(Symbol, Int)], whole: List[Symbol])

  /** The symbol a case of `F` is matched by: its class, or its value for a singleton. */
  private def symbolOf(c: Case): Symbol =
    if c.singleton then c.tpe.termSymbol else c.tpe.typeSymbol

  private def hit(p: Tree, fc: Case, known: Set[Symbol]): Hit = p match
    case Wildcard()     => Hit.Binds(Nil, Nil)
    case Bind(_, inner) =>
      hit(inner, fc, known) match
        case Hit.Binds(fs, ws) => Hit.Binds(fs, p.symbol :: ws)
        case other             => other
    case TypedOrTest(inner: Unapply, _) => hit(inner, fc, known)
    case Unapply(fun, Nil, pats)        =>
      val cls = fun.symbol.owner.companionClass
      if fc.singleton || cls != symbolOf(fc) then if known(cls) then Hit.Skip else Hit.Unread
      // a pattern has the first parameter list only, whose fields come first in `fc.fields`
      else if pats.size != cls.caseFields.size then Hit.Unread
      else
        val fields = pats.zipWithIndex.map {
          case (Wildcard(), _)              => Some(Nil)
          case (b @ Bind(_, Wildcard()), i) => Some(List(b.symbol -> i))
          case _                            => None
        }
        if fields.contains(None) then Hit.Unread else Hit.Binds(fields.flatten.flatten, Nil)
    case r: Ref =>
      if fc.singleton && r.symbol == symbolOf(fc) then Hit.Binds(Nil, Nil)
      else if known(r.symbol) then Hit.Skip
      else Hit.Unread
    case _ => Hit.Unread

  /** The algebra `alg` applied to the layer of case `fc` holding `values`: `cases` matched at
    * compile time where they can be (each case once), else the layer built and `alg` called.
    */
  private def fold(
      alg: Symbol,
      cases: Option[Cases],
      used: mutable.Set[Int],
      known: Set[Symbol],
  )(fc: Case, values: List[Symbol]): Term =
    def layer = make(fc, values.map(Ref(_)))
    def called = call(Select.unique(Ref(alg), "embed"), layer)
    cases
      .flatMap { c =>
        val hits = c.cases.zipWithIndex.map((cd, i) => (cd, i, hit(cd.pattern, fc, known)))
        val reached = hits.filter(_._3 != Hit.Skip)
        val upTo = reached.indexWhere(h => h._3.isInstanceOf[Hit.Binds] && h._1.guard.isEmpty)
        val chain = if upTo < 0 then reached else reached.take(upTo + 1)
        if chain.exists(h => h._3 == Hit.Unread || used(h._2)) then None
        else
          chain.foreach(h => used += h._2)
          val whole = chain.exists {
            case (_, _, Hit.Binds(_, ws)) => ws.nonEmpty
            case _                        => false
          }
          val (layerDefs, layerSym) =
            if whole then
              val (d, s) = bind("layer", layer, fc.tpe)
              (List(d), Some(s))
            else (Nil, None)
          val noMatch = '{ throw new MatchError(${ layer.asExpr }) }.asTerm
          val body = chain.foldRight(noMatch) {
            case ((cd, _, Hit.Binds(fs, ws)), rest) =>
              val to = fs.map((s, i) => s -> values(i)).toMap ++ ws.map(_ -> layerSym.get)
              val rhs = subst(cd.rhs, to)
              cd.guard.fold(rhs)(g => If(subst(g, to), rhs, rest))
            case (_, rest) => rest
          }
          Some(if layerDefs.isEmpty then body else Block(layerDefs, body))
      }
      .getOrElse(called)

  // ----- building a node from its fields ------------------------------------------------------

  /** One `val` per field of `target`, in order: a constant as it is, a child through `rec`, the
    * children in a container through its `Traverse` (`traverses`, keyed by `F`'s case and field
    * names `keys`). An input that calls something is evaluated into a `val` first, all of them
    * before any child runs.
    */
  private def fields(
      target: Case,
      kinds: List[Kind],
      keys: (String, List[String]),
      inputs: List[Term],
      in: TypeRepr,
      traverses: Map[(String, String), Term],
  )(rec: Term => Term): (List[ValDef], List[Symbol]) =
    val (inDefs, values) = evaluated(inputs, target)
    val made = target.fields.zip(kinds).zip(keys._2).zip(values).map {
      case ((((name, tpe), k), key), v) =>
        val rhs = k match
          case Kind.Const => v
          case Kind.Rec   => rec(v)
          case _          =>
            val each = lambda(Symbol.spliceOwner, List(any), any)((_, c) => rec(cast(c.head, in)))
            cast(op("map", traverses((keys._1, key)), v, each), tpe)
        bind(name, rhs, tpe)
    }
    (inDefs ++ made.map(_._1), made.map(_._2))

  /** `inputs`, one per field of `target`: each that calls something evaluated into a `val`. */
  private def evaluated(inputs: List[Term], target: Case): (List[ValDef], List[Term]) =
    val each = inputs.zip(target.fields).map { (v, f) =>
      if simple(v) then (None, v)
      else
        val (d, s) = bind(f._1 + "$in", v, v.tpe.widen)
        (Some(d), Ref(s))
    }
    (each.flatMap(_._1), each.map(_._2))

  /** What a node is made by: its case and its fields' inputs. */
  private type Node = (Case, List[Term]) => Term

  /** `e`, a coalgebra's result, with each layer it returns replaced by `node(case, field inputs)`:
    * through blocks, `if`s and matches, at constructor calls and singletons of `F`; any other
    * result is matched by its case (`dispatch`).
    */
  private def tails(e: Term, fA: TypeRepr, cases: List[Case], out: TypeRepr)(node: Node): Term =
    def ctor(c: Case, sym: Symbol) =
      !c.singleton && (
        (sym.isClassConstructor && sym.owner == c.tpe.typeSymbol) ||
          (sym.name == "apply" && sym.owner == c.tpe.typeSymbol.companionModule.moduleClass)
      )
    def args(e: Term): List[Term] = e match
      case Apply(fn, as) => args(fn) ++ as
      case _             => Nil
    def go(e: Term): Term = e match
      case Inlined(_, Nil, x) => go(x)
      case Inlined(_, bs, x)  => Block(bs, go(x))
      case Typed(x, _)        => go(x)
      case Block(stats, x)    => Block(stats, go(x))
      case If(c, a, b)        => If(c, go(a), go(b))
      case Match(sel, cds) => Match(sel, cds.map(cd => CaseDef(cd.pattern, cd.guard, go(cd.rhs))))
      case _ if e.tpe <:< TypeRepr.of[Nothing]                                               => e
      case _: Apply if cases.exists(c => ctor(c, e.symbol) && c.fields.size == args(e).size) =>
        node(cases.find(ctor(_, e.symbol)).get, args(e))
      case r: Ref if cases.exists(c => c.singleton && symbolOf(c) == r.symbol) =>
        node(cases.find(c => c.singleton && symbolOf(c) == r.symbol).get, Nil)
      case _ => cased(e, fA, cases, out)(node)
    go(e)

  /** `e` matched by its case, each `node(case, its fields)`. */
  private def cased(e: Term, tpe: TypeRepr, cases: List[Case], out: TypeRepr)(node: Node): Term =
    dispatch(e, tpe, cases, out)((c, x) => node(c, c.fields.map((n, _) => get(x, n))))

  /** `in`'s layer by the coalgebra: its body written in place with `in` for its parameter, or the
    * coalgebra called.
    */
  private def coalgebraAt(coalg: Symbol, copy: Term, in: Term): Term =
    lambdaIn(copy, coalgebraSym) match
      case Some((p, body)) => subst(body, Map(p -> in.symbol))
      case None            => call(Select.unique(Ref(coalg), "read"), in)

  // ----- the schemes --------------------------------------------------------------------------

  /** Where `go` hands an input past `Engine.OnStackLimit` levels: the inline walk `HeapStack.run`
    * (or, where `F` is linear, a walk down the chain and back: [[Chain]]), written at this call
    * site so its calls stay monomorphic and a primitive result unboxed. `open(n, st)` pushes the
    * node's children and returns what `close` needs; `close(n, held, node)` is the scheme's step
    * again, `node` making each node by `finish` from its children's results, read off the heap
    * engine's stack.
    */
  final case class Deep(
      open: (Term, Term) => Term,
      close: (Term, Term, Node) => Term,
      finish: (Case, List[Symbol]) => Term,
  )

  /** How a linear `F`'s heap walk reads a node. */
  enum Chain:
    /** `cata`: on `HeapStack.linear`, the input node held as it is; `child(held, none)` its one
      * child, or `none`.
      */
    case Held(child: (Term, Term) => Term)

    /** `ana` / `hylo`: on `walk`, `step(seed, node)` the coalgebra's body written in place (its
      * third copy), each layer it returns met by `node`.
      */
    case Stepped(step: (Term, Node) => Term)

  private val heap = Ref(Symbol.requiredModule("dev.constructive.eo.schemes.HeapStack"))

  /** `h`, of type `t`, matched by its case to its one child, or to `none`. */
  private def only(t: TypeRepr, cases: List[Case], kinds: Case => List[Kind])(
      h: Term,
      none: Term,
  ): Term =
    dispatch(cast(h, t), t, cases, any) { (c, x) =>
      c.fields
        .zip(kinds(c))
        .collectFirst { case ((f, _), Kind.Rec) => get(x, f) }
        .getOrElse(none)
    }

  /** The heap engine's step for a coalgebra bound to `coalg`: a node opened by its layer (built by
    * the coalgebra, its children pushed by its case, in the field order `close` reads them in), and
    * closed by that layer's case.
    */
  private def fromLayer(coalg: Symbol, sh: Setup, a: TypeRepr, out: TypeRepr)(
      finish: (Case, List[Symbol]) => Term
  ): Deep =
    val fA = sh.fOf(a)
    val open = (n: Term, st: Term) =>
      val (d, layer) = bind("layer", call(Select.unique(Ref(coalg), "read"), cast(n, a)), fA)
      Block(List(d, pushLayer(Ref(layer), fA, sh, st)), Ref(layer))
    val close = (_: Term, held: Term, node: Node) =>
      cased(cast(held, fA), fA, casesOf(fA, "pattern functor"), out)(node)
    Deep(open, close, finish)

  /** `go` for one scheme: `walk` reads the input to the layers it meets, each a case and its field
    * inputs; `target` names the case the node is made as, its fields' kinds and the case of `F`
    * keying its containers; `finish` makes the node from its fields' values. At
    * `Engine.OnStackLimit` levels the input goes to `deep`, the heap engine (through `chain` where
    * `F` is linear: see [[walked]]). `wrap` makes the optic from the function `in => go(in, 0)`.
    */
  private def scheme(in: TypeRepr, out: TypeRepr, deep: Deep, chain: Chain, setup: Setup)(
      walk: (Term, Node) => Term,
      target: Case => (Case, List[Kind], Case),
      finish: (Case, List[Symbol]) => Term,
  )(wrap: Term => Term): Term =
    def node(make: (Case, List[Symbol]) => Term, rec: Term => Term): Node = (c, inputs) =>
      val (tc, kinds, fc) = target(c)
      val keys = (fc.name, fc.fields.map(_._1))
      val (defs, values) = fields(tc, kinds, keys, inputs, in, setup.traverses)(rec)
      Block(defs, make(tc, values))
    val stack = TypeRepr.of[HeapStack]
    val next = (st: Term) =>
      (_: Term) => Select.unique(heap, "nextOf").appliedToType(out).appliedTo(st)
    // with no children in containers each case's child count is known: a counted run
    val counted = setup.kinded.forall(_._2.forall(k => k == Kind.Const || k == Kind.Rec))
    // and with at most one child per case, a chain: the linear walk
    val linear = counted && setup.kinded.forall(_._2.count(_ == Kind.Rec) <= 1)
    // a lambda at the splice owner, its body from its parameters
    def fn(params: TypeRepr*)(result: TypeRepr)(body: List[Term] => Term) =
      lambda(Symbol.spliceOwner, params.toList, result)((_, ps) => body(ps))
    // the fold of `held`, a node's layer (or what `close` reads of it), its child's result `r`
    val closed = (held: Term, r: Term) => deep.close(held, held, node(deep.finish, _ => r))
    val onChain = (child: (Term, Term) => Term) =>
      (x: Term) =>
        val o = fn(any)(any)(ps => ps(0))
        val ch = fn(any, TypeRepr.of[AnyRef])(any)(ps => child(ps(0), ps(1)))
        val c = fn(any, out)(out)(ps => closed(ps(0), ps(1)))
        Select.unique(heap, "linear").appliedToType(out).appliedTo(x).appliedToArgs(List(o, ch, c))
    val onHeap = (x: Term) =>
      val o = fn(any, stack)(any)(ps => deep.open(ps(0), ps(1)))
      val c = fn(any, any, stack)(out) { ps =>
        val made = node(deep.finish, next(ps(2)))
        val windowed: Node =
          if !counted then made
          else
            (c, inputs) =>
              val k = Literal(IntConstant(target(c)._2.count(_ == Kind.Rec)))
              val w = Select.unique(heap, "window").appliedToType(out).appliedToArgs(List(ps(2), k))
              Block(List(w), made(c, inputs))
        deep.close(ps(0), ps(1), windowed)
      }
      Select
        .unique(heap, "run")
        .appliedToType(out)
        .appliedToArgs(List(x, Literal(BooleanConstant(counted))))
        .appliedToArgs(List(o, c))
    // each built once: only the one taken may take its algebra / coalgebra copy apart
    val heapWalk: (List[Statement], Term => Term) = chain match
      case _ if !linear          => (Nil, onHeap)
      case Chain.Held(child)     => (Nil, onChain(child))
      case Chain.Stepped(stepIn) => walked(in, out, setup, stepIn)(closed)
    val (heapDefs, deeper) = heapWalk
    val (go, entry) = recursive(in, out) { (self, x, depth) =>
      If(atLimit(depth), deeper(x), walk(x, node(finish, self(_, plus1(depth)))))
    }
    Block(setup.vals ++ heapDefs :+ go, wrap(entry))

  /** A linear `F`'s heap walk for `ana` / `hylo`, written at this call site as one method, both
    * ways in one loop (as `HeapStack.run`: a separate loop back up runs once per call, so C2
    * compiles it as cold where it is called and inlines no algebra into it):
    *
    * {{{
    * def walk(n: A, held: Array[Any], k: Int, r: R, down: Boolean): R =
    *   if down then <step(n): each layer `c` stores what the fold reads of it at held(k), then
    *                 walk(c's child, held, k + 1, r, true), or walk(n, held, k + 1, r, false)>
    *   else if k == 0 then r
    *   else walk(n, held, k - 1, close(held(k - 1), r), false)
    * }}}
    *
    * The seed stays typed (an `Int` seed is never boxed) and no layer is built for the walk: a case
    * whose only field is its child holds one shared layer (a `val` beside `go`, its child null), a
    * singleton itself, and a case with constants a layer of its constants, its child null. The fold
    * reads its layer's constants, never its child: that is `r`. Returns the `val`s to define beside
    * `go` and the call that hands an input to `walk`.
    */
  private def walked(in: TypeRepr, out: TypeRepr, setup: Setup, step: (Term, Node) => Term)(
      close: (Term, Term) => Term
  ): (List[Statement], Term => Term) =
    val kinds = setup.kinded.map((c, ks) => c.name -> ks).toMap
    val arr = TypeRepr.of[Array[Any]]
    val params = List(in, arr, intT, out, TypeRepr.of[Boolean])
    val mt = MethodType(List("n", "held", "k", "r", "down"))(_ => params, _ => out)
    val walk = Symbol.newMethod(Symbol.spliceOwner, "walk", mt, Flags.EmptyFlags, Symbol.noSymbol)
    def self(args: Term*) = Ref(walk).appliedToArgs(args.toList)
    def int(i: Int) = Literal(IntConstant(i))
    def bool(b: Boolean) = Literal(BooleanConstant(b))
    def nothing(t: TypeRepr) = cast(Literal(NullConstant()), t)
    val shared = mutable.LinkedHashMap.empty[String, (ValDef, Symbol)]
    def body(n: Term, held: Term, k: Term, r: Term, down: Term): Term =
      val (grownDef, hs) = bind(
        "hs",
        '{
          val h = ${ held.asExprOf[Array[Any]] }
          val i = ${ k.asExprOf[Int] }
          if i == h.length then Array.copyOf(h, i * 2) else h
        }.asTerm,
        arr,
      )
      val next = Select.overloaded(k, "+", Nil, List(int(1)))
      val stepped: Node = (c, inputs) =>
        val (defs, values) = evaluated(inputs, c)
        val ks = kinds(c.name)
        val child = ks.indexOf(Kind.Rec)
        val hold =
          if c.singleton || ks.contains(Kind.Const) then
            make(
              c,
              values
                .zip(ks)
                .zip(c.fields)
                .map((vk, f) => if vk._2 == Kind.Const then vk._1 else nothing(f._2))
            )
          else
            val made = make(c, c.fields.map((_, t) => nothing(t)))
            Ref(shared.getOrElseUpdate(c.name, bind(c.name + "$held", made, c.tpe))._2)
        val store = Select.unique(Ref(hs), "update").appliedToArgs(List(k, hold))
        val tail =
          if child < 0 then self(n, Ref(hs), next, r, bool(false))
          else self(cast(values(child), in), Ref(hs), next, r, bool(true))
        Block(defs :+ store, tail)
      val prev = Select.overloaded(k, "-", Nil, List(int(1)))
      val (heldDef, h) = bind("h", Select.unique(held, "apply").appliedTo(prev), any)
      val up = Block(List(heldDef), self(n, held, prev, close(Ref(h), r), bool(false)))
      If(
        down,
        Block(List(grownDef), step(n, stepped)),
        If(Select.overloaded(k, "==", Nil, List(int(0))), r, up),
      )
    val defn = DefDef(
      walk,
      {
        case List(List(n: Term, held: Term, k: Term, r: Term, down: Term)) =>
          Some(cast(body(n, held, k, r, down), out).changeOwner(walk))
        case _ => None
      },
    )
    val enter = (x: Term) =>
      self(x, '{ new Array[Any](64) }.asTerm, int(0), nothing(out), bool(true))
    (shared.values.map(_._1).toList :+ defn, enter)

  /** `Schemes.<name>[types](args)(using gs)`. */
  private def schemes(name: String, types: List[TypeRepr], args: List[Term], gs: List[Term]) =
    Select
      .unique(Ref(Symbol.requiredModule("dev.constructive.eo.schemes.Schemes")), name)
      .appliedToTypes(types)
      .appliedToArgs(args)
      .appliedToArgs(gs)

  /** The scheme `run` (`Schemes.cataRun`, …, at `types`) fused: its values `ins` (algebra or
    * coalgebra) and `usings` (its `Traverse`, then any basis) each bound to a `val`, then
    * `fused(setup, ins, usings)` — over a basis, only where it is derived, `run` elsewhere. Where
    * the types cannot be read, `run` on the arguments as given.
    */
  private def fuse[F[_]: QType, R: QType](
      run: String,
      types: List[TypeRepr],
      ins: List[Term],
      usings: List[Term],
  )(fused: (Setup, List[Symbol], List[Term]) => Term): Expr[R] =
    attempt(
      {
        val all = ins ++ usings
        val (defs, syms) = all.zipWithIndex.map((v, i) => bind(s"in$i", v, v.tpe.widen)).unzip
        val (is, gs) = syms.map(Ref(_)).splitAt(ins.size)
        val body = fused(setup[F], syms.take(ins.size), gs)
        // a wildcard type test: no unchecked warning in the caller's build
        val checked = gs.drop(1).headOption.fold(body) { basis =>
          val derived = '{ ${ basis.asExpr }.isInstanceOf[DerivedBasis[?, ?]] }.asTerm
          If(derived, body, schemes(run, types, is, gs))
        }
        Block(defs, checked).asExprOf[R]
      },
      schemes(run, types, ins, usings).asExprOf[R],
    )

  /** `F`'s cases at `a`, by name. */
  private def byName(sh: Setup, a: TypeRepr): Map[String, Case] =
    casesOf(sh.fOf(a), "pattern functor").map(c => c.name -> c).toMap

  /** [[fold]] for an algebra bound to `alg`, written in place as `copy`. */
  private def algebra(alg: Symbol, copy: Term, sh: Setup): (Case, List[Symbol]) => Term =
    fold(alg, casesIn(copy), mutable.Set.empty, sh.kinded.map(k => symbolOf(k._1)).toSet)

  /** [[tails]] of the layer a coalgebra bound to `coalg`, written in place as `copy`, gives. */
  private def unfolded(coalg: Symbol, copy: Term, sh: Setup, a: TypeRepr, out: TypeRepr)(
      in: Term,
      node: Node,
  ): Term =
    val fA = sh.fOf(a)
    tails(coalgebraAt(coalg, copy, in), fA, casesOf(fA, "pattern functor"), out)(node)

  def cata[F[_]: QType, S: QType, A: QType](in: Seq[Expr[Any]]): Expr[Getter[S, A]] =
    val Seq(alg, copy, heapCopy, t, b) = in.map(_.asTerm): @unchecked
    val (sT, aT) = (TypeRepr.of[S], TypeRepr.of[A])
    fuse[F, Getter[S, A]]("cataRun", List(TypeRepr.of[F], sT, aT), List(alg), List(t, b)) {
      (sh, syms, gs) =>
        val atA = byName(sh, aT)
        val pairs = paired(sT, sh.kinded, sh.fOf)
        def target(sc: Case) =
          val (_, fc, kinds) = pairs.find(_._1 == sc).get
          (atA(fc.name), kinds, atA(fc.name))
        val read = (e: Term, node: Node) => cased(e, sT, pairs.map(_._1), aT)(node)
        // on the heap: the children pushed by the derived basis, the node folded in place
        val basis = cast(gs(1), TypeRepr.of[DerivedBasis].appliedTo(List(TypeRepr.of[F], sT)))
        val deep = Deep(
          (n, st) =>
            Block(List(Select.unique(basis, "pushChildren").appliedToArgs(List(n, st))), n),
          (n, _, node) => read(cast(n, sT), node),
          algebra(syms.head, heapCopy, sh),
        )
        // on a chain: the node itself held, its one child by its case
        val chain = Chain.Held(only(sT, pairs.map(_._1), sc => pairs.find(_._1 == sc).get._3))
        scheme(sT, aT, deep, chain, sh)(read, target, algebra(syms.head, copy, sh))(e =>
          '{ Getter[S, A](${ e.asExprOf[S => A] }) }.asTerm
        )
    }

  def ana[F[_]: QType, A: QType, S: QType](in: Seq[Expr[Any]]): Expr[Review[S, A]] =
    val Seq(coalg, copy, heapCopy, t, b) = in.map(_.asTerm): @unchecked
    val (aT, sT) = (TypeRepr.of[A], TypeRepr.of[S])
    val types = List(TypeRepr.of[F], aT, sT)
    fuse[F, Review[S, A]]("anaRun", types, List(coalg), List(t, b)) { (sh, syms, _) =>
      val pairs = paired(sT, sh.kinded, sh.fOf)
      def target(fc: Case) =
        val (sc, _, kinds) = pairs.find(_._2.name == fc.name).get
        (sc, kinds, fc)
      val build = (sc: Case, vs: List[Symbol]) => make(sc, vs.map(Ref(_)))
      // on the heap: the coalgebra's layer, its children pushed, then made into the node
      val deep = fromLayer(syms.head, sh, aT, sT)(build)
      val chain = Chain.Stepped(unfolded(syms.head, heapCopy, sh, aT, sT))
      scheme(aT, sT, deep, chain, sh)(
        unfolded(syms.head, copy, sh, aT, sT),
        target,
        build,
      )(e => '{ Review[S, A](${ e.asExprOf[A => S] }) }.asTerm)
    }

  def hylo[F[_]: QType, A: QType, B: QType](in: Seq[Expr[Any]]): Expr[Getter[A, B]] =
    val Seq(coalg, coalgCopy, coalgHeap, alg, algCopy, heapCopy, t) = in.map(_.asTerm): @unchecked
    val (aT, bT) = (TypeRepr.of[A], TypeRepr.of[B])
    val types = List(TypeRepr.of[F], aT, bT)
    fuse[F, Getter[A, B]]("hyloRun", types, List(coalg, alg), List(t)) { (sh, syms, _) =>
      val kinds = sh.kinded.map((c, ks) => c.name -> ks).toMap
      val atB = byName(sh, bT)
      // on the heap: the coalgebra's layer, its children pushed, then folded in place
      val deep = fromLayer(syms.head, sh, aT, bT)(algebra(syms.last, heapCopy, sh))
      val chain = Chain.Stepped(unfolded(syms.head, coalgHeap, sh, aT, bT))
      scheme(aT, bT, deep, chain, sh)(
        unfolded(syms.head, coalgCopy, sh, aT, bT),
        fc => (atB(fc.name), kinds(fc.name), fc),
        algebra(syms.last, algCopy, sh),
      )(e => '{ Getter[A, B](${ e.asExprOf[A => B] }) }.asTerm)
    }
