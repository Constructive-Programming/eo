package dev.constructive.eo

import scala.collection.immutable.ArraySeq

import cats.instances.arraySeq.given
import cats.instances.list.given
import cats.instances.vector.given

import data.PSVec
import optics.{
  AffineFold,
  BijectionIso,
  Fold,
  GetReplaceLens,
  Getter,
  MendTearPrism,
  PickMendPrism,
  SplitCombineLens,
  Traversal
}

/** Dedicated coverage for the pairs of concrete classes `Optic.andThen` writes a body for: one
  * block per outer class, each checking the result's class and its semantics for every inner.
  */
class FusedAndThenSpec extends Specification:

  // ---- Shared fixtures ---------------------------------------------

  case class Wrapper(inner: Inner)
  case class Inner(n: Int, tag: String)

  private val wrapperIso: BijectionIso[Wrapper, Wrapper, Inner, Inner] =
    new BijectionIso[Wrapper, Wrapper, Inner, Inner](_.inner, Wrapper(_))

  private val innerIso: BijectionIso[Inner, Inner, (Int, String), (Int, String)] =
    new BijectionIso[Inner, Inner, (Int, String), (Int, String)](
      i => (i.n, i.tag),
      t => Inner(t._1, t._2),
    )

  private val innerLens: GetReplaceLens[Inner, Inner, Int, Int] =
    new GetReplaceLens[Inner, Inner, Int, Int](_.n, (i, n2) => i.copy(n = n2))

  private val evenMtPrism: MendTearPrism[Int, Int, Int, Int] =
    new MendTearPrism[Int, Int, Int, Int](
      tear = n => if n % 2 == 0 then Right(n / 2) else Left(n),
      mend = _ * 2,
    )

  private val evenPmPrism: PickMendPrism[Int, Int, Int] =
    new PickMendPrism[Int, Int, Int](
      pick = n => if n % 2 == 0 then Some(n / 2) else None,
      mend = _ * 2,
    )

  private val adultOpt: Optional[Inner, Inner, Int, Int] =
    Optional[Inner, Inner, Int, Int](
      getOrModify = i => if i.n >= 18 then Right(i.n) else Left(i),
      reverseGet = (i, n2) => i.copy(n = n2),
    )

  private val adultInt = optionalFrom(18)

  private val idIso = new BijectionIso[Int, Int, Int, Int](identity, identity)

  private val idLens = new GetReplaceLens[Int, Int, Int, Int](identity, (_, n) => n)

  // covers: BijectionIso.andThen(BijectionIso) fuses two isos,
  // BijectionIso.andThen(GetReplaceLens) produces a GetReplaceLens,
  // BijectionIso.andThen(MendTearPrism) produces a MendTearPrism,
  // BijectionIso.andThen(Optional) produces an Optional
  "BijectionIso.andThen — 4 inner classes (Iso/Lens/Prism/Optional)" >> {
    val isoChain = wrapperIso.andThen(innerIso)
    val isoOk = (isoChain.get(Wrapper(Inner(5, "x"))) === ((5, "x")))
      .and(isoChain.reverseGet((10, "y")) === Wrapper(Inner(10, "y")))

    val lensChain: GetReplaceLens[Wrapper, Wrapper, Int, Int] = wrapperIso.andThen(innerLens)
    val lensOk = (lensChain.get(Wrapper(Inner(7, "t"))) === 7)
      .and(lensChain.enplace(Wrapper(Inner(7, "t")), 11) === Wrapper(Inner(11, "t")))

    val intIso: BijectionIso[Int, Int, Int, Int] =
      new BijectionIso[Int, Int, Int, Int](_ * 3, _ / 3)
    val prismChain: MendTearPrism[Int, Int, Int, Int] = intIso.andThen(evenMtPrism)
    val prismOk = (prismChain.tear(4) === Right(6))
      .and(prismChain.tear(3) === Left(3))
      .and(prismChain.mend(4) === intIso.reverseGet(evenMtPrism.mend(4)))

    val optChain: Optional[Wrapper, Wrapper, Int, Int] = wrapperIso.andThen(adultOpt)
    val optOk = (optChain.getOrModify(Wrapper(Inner(20, "a"))) === Right(20))
      .and(optChain.getOrModify(Wrapper(Inner(15, "m"))) === Left(Wrapper(Inner(15, "m"))))
      .and(optChain.reverseGet(Wrapper(Inner(20, "a")), 99) === Wrapper(Inner(99, "a")))

    isoOk.and(lensOk).and(prismOk).and(optOk)
  }

  // covers: MendTearPrism.andThen(MendTearPrism) fuses two prisms,
  // MendTearPrism.andThen(BijectionIso) produces a MendTearPrism,
  // MendTearPrism.andThen(PickMendPrism) fuses when A = B,
  // MendTearPrism.andThen(GetReplaceLens) produces an Optional,
  // MendTearPrism.andThen(Optional) produces an Optional
  "MendTearPrism.andThen — 5 inner classes (Prism/Iso/PMPrism/Lens/Optional)" >> {
    val mtChain: MendTearPrism[Int, Int, Int, Int] = evenMtPrism.andThen(evenMtPrism)
    val mtOk = (mtChain.tear(12) === Right(3))
      .and(mtChain.tear(10) === Left(10))
      .and(mtChain.tear(7) === Left(7))
      .and(mtChain.mend(4) === 16)

    val intIso: BijectionIso[Int, Int, Int, Int] =
      new BijectionIso[Int, Int, Int, Int](_ + 100, _ - 100)
    val isoChain: MendTearPrism[Int, Int, Int, Int] = evenMtPrism.andThen(intIso)
    val isoOk = (isoChain.tear(12) === Right(106))
      .and(isoChain.tear(7) === Left(7))
      .and(isoChain.mend(106) === 12)

    val pmChain: MendTearPrism[Int, Int, Int, Int] = evenMtPrism.andThen(evenPmPrism)
    val pmOk = (pmChain.tear(12) === Right(3))
      .and(pmChain.tear(10) === Left(10))
      .and(pmChain.tear(7) === Left(7))

    val nonNegInnerPrism: MendTearPrism[Inner, Inner, Inner, Inner] =
      new MendTearPrism[Inner, Inner, Inner, Inner](
        tear = i => if i.n >= 0 then Right(i) else Left(i),
        mend = identity,
      )
    val lensChain: Optional[Inner, Inner, Int, Int] = nonNegInnerPrism.andThen(innerLens)
    val lensOk = (lensChain.getOrModify(Inner(5, "x")) === Right(5))
      .and(lensChain.getOrModify(Inner(-3, "y")) === Left(Inner(-3, "y")))
      .and(lensChain.reverseGet(Inner(5, "x"), 99) === Inner(99, "x"))

    val optChain: Optional[Inner, Inner, Int, Int] = nonNegInnerPrism.andThen(adultOpt)
    val optOk = (optChain.getOrModify(Inner(20, "a")) === Right(20))
      .and(optChain.getOrModify(Inner(-5, "neg")) === Left(Inner(-5, "neg")))
      .and(optChain.getOrModify(Inner(15, "m")) === Left(Inner(15, "m")))

    mtOk.and(isoOk).and(pmOk).and(lensOk).and(optOk)
  }

  // covers: PickMendPrism.andThen(PickMendPrism) fuses two PMPrisms (pick + mend matrix),
  //   PickMendPrism.andThen(MendTearPrism) requires A = B and produces a MTPrism,
  //   PickMendPrism.andThen(BijectionIso) produces a PMPrism (pick / mend through iso);
  //   GetReplaceLens.andThen(GetReplaceLens) fuses two lenses (get / enplace / modify),
  //   GetReplaceLens.andThen(BijectionIso) produces a GRL,
  //   GetReplaceLens.andThen(MendTearPrism) produces an Optional (hit / miss),
  //   GetReplaceLens.andThen(PickMendPrism) produces an Optional (A = B requirement),
  //   GetReplaceLens.andThen(Optional) produces an Optional (hit / miss / reverseGet)
  "PickMendPrism + GetReplaceLens .andThen — 8 inner classes" >> {
    // ---- PickMendPrism group ----
    val pmChain: PickMendPrism[Int, Int, Int] = evenPmPrism.andThen(evenPmPrism)
    val pmOk = (pmChain.pick(16) === Some(4))
      .and(pmChain.pick(10) === None)
      .and(pmChain.pick(3) === None)
      .and(pmChain.mend(4) === 16)

    val pmMtChain: MendTearPrism[Int, Int, Int, Int] = evenPmPrism.andThen(evenMtPrism)
    val pmMtOk = (pmMtChain.tear(16) === Right(4))
      .and(pmMtChain.tear(10) === Left(10))
      .and(pmMtChain.tear(3) === Left(3))
      .and(pmMtChain.mend(4) === 16)

    val intIsoForPm: BijectionIso[Int, Int, Int, Int] =
      new BijectionIso[Int, Int, Int, Int](_ * 10, _ / 10)
    val pmIsoChain: PickMendPrism[Int, Int, Int] = evenPmPrism.andThen(intIsoForPm)
    val pmIsoOk = (pmIsoChain.pick(16) === Some(80))
      .and(pmIsoChain.pick(7) === None)
      .and(pmIsoChain.mend(80) === 16)

    // ---- GetReplaceLens group ----
    val outerLens: GetReplaceLens[Wrapper, Wrapper, Inner, Inner] =
      new GetReplaceLens[Wrapper, Wrapper, Inner, Inner](_.inner, (w, i) => w.copy(inner = i))

    val lensChain: GetReplaceLens[Wrapper, Wrapper, Int, Int] = outerLens.andThen(innerLens)
    val lensOk = (lensChain.get(Wrapper(Inner(7, "x"))) === 7)
      .and(lensChain.enplace(Wrapper(Inner(7, "x")), 11) === Wrapper(Inner(11, "x")))
      .and(lensChain.modify(_ + 1)(Wrapper(Inner(7, "x"))) === Wrapper(Inner(8, "x")))

    val isoChain: GetReplaceLens[Wrapper, Wrapper, (Int, String), (Int, String)] =
      outerLens.andThen(innerIso)
    val isoOk = (isoChain.get(Wrapper(Inner(5, "a"))) === ((5, "a")))
      .and(isoChain.enplace(Wrapper(Inner(5, "a")), (9, "z")) === Wrapper(Inner(9, "z")))

    val innerPrism: MendTearPrism[Inner, Inner, Int, Int] =
      new MendTearPrism[Inner, Inner, Int, Int](
        tear = i => if i.n >= 0 then Right(i.n) else Left(i),
        mend = n => Inner(n, "from-mend"),
      )
    val mtChain: Optional[Wrapper, Wrapper, Int, Int] = outerLens.andThen(innerPrism)
    val mtOk = (mtChain.getOrModify(Wrapper(Inner(5, "ok"))) === Right(5))
      .and(mtChain.getOrModify(Wrapper(Inner(-1, "neg"))) === Left(Wrapper(Inner(-1, "neg"))))

    val pmInnerLens: GetReplaceLens[Inner, Inner, Int, Int] = innerLens
    val pmGrlChain: Optional[Inner, Inner, Int, Int] = pmInnerLens.andThen(evenPmPrism)
    val pmGrlOk = (pmGrlChain.getOrModify(Inner(16, "x")) === Right(8))
      .and(pmGrlChain.getOrModify(Inner(7, "y")) === Left(Inner(7, "y")))

    val optChain: Optional[Wrapper, Wrapper, Int, Int] = outerLens.andThen(adultOpt)
    val optOk = (optChain.getOrModify(Wrapper(Inner(30, "a"))) === Right(30))
      .and(optChain.getOrModify(Wrapper(Inner(15, "m"))) === Left(Wrapper(Inner(15, "m"))))
      .and(optChain.reverseGet(Wrapper(Inner(30, "a")), 99) === Wrapper(Inner(99, "a")))

    pmOk
      .and(pmMtOk)
      .and(pmIsoOk)
      .and(lensOk)
      .and(isoOk)
      .and(mtOk)
      .and(pmGrlOk)
      .and(optOk)
  }

  // covers: Optional.andThen(PickMendPrism), BijectionIso.andThen(PickMendPrism) and
  //   PickMendPrism.andThen(Optional) — a hit, an inner miss and an outer miss, through the member
  //   kernels (`getOption` / `modify`) and the carrier (`to` / `from`, the generic Optic route)
  "Optional ∘ PickMend, Iso ∘ PickMend, PickMend ∘ Optional — hit / inner miss / outer miss" >> {
    // (source, getOption, modify(_ + 1)) per row; `generic` is the composite as a bare Optic.
    def rows[S](get: S => Option[Int], member: S => S, generic: S => S)(
        table: (S, Option[Int], S)*
    ) =
      table
        .map((s, read, modified) =>
          (get(s) === read).and(member(s) === modified).and(generic(s) === modified)
        )
        .reduce(_ and _)

    // adult (n >= 18), then even: Inner(20) hits 10; Inner(21) misses the inner; Inner(15) the outer.
    val optPm: Optional[Inner, Inner, Int, Int] = adultOpt.andThen(evenPmPrism)
    val optPmGeneric: Optic[Inner, Inner, Int, Int, data.Affine] = optPm
    val optPmOk = rows(optPm.getOption, optPm.modify(_ + 1), optPmGeneric.modify(_ + 1))(
      (Inner(20, "a"), Some(10), Inner(22, "a")),
      (Inner(21, "b"), None, Inner(21, "b")),
      (Inner(15, "c"), None, Inner(15, "c")),
    )

    val shift = new BijectionIso[Int, Int, Int, Int](_ + 100, _ - 100)
    val isoPm: PickMendPrism[Int, Int, Int] = shift.andThen(evenPmPrism)
    val isoPmGeneric: Optic[Int, Int, Int, Int, Either] = isoPm
    val isoPmOk = rows(isoPm.getOption, isoPm.modify(_ + 1), isoPmGeneric.modify(_ + 1))(
      (2, Some(51), 4),
      (1, None, 1),
    ).and(isoPm.reverseGet(51) === 2)

    // even, then at least 3: 8 hits 4; 4 misses the inner (2 < 3); 7 misses the outer.
    val atLeast3 = Optional[Int, Int, Int, Int](n => if n >= 3 then Right(n) else Left(n), _._2)
    val pmOpt: Optional[Int, Int, Int, Int] = evenPmPrism.andThen(atLeast3)
    val pmOptGeneric: Optic[Int, Int, Int, Int, data.Affine] = pmOpt
    val pmOptOk = rows(pmOpt.getOption, pmOpt.modify(_ + 1), pmOptGeneric.modify(_ + 1))(
      (8, Some(4), 10),
      (4, None, 4),
      (7, None, 7),
    )

    optPmOk.and(isoPmOk).and(pmOptOk)
  }

  // covers: the 5 Traversal-producing pairs (Traversal.andThen(Traversal /
  //   GetReplaceLens / SplitCombineLens), GetReplaceLens.andThen(Traversal),
  //   SplitCombineLens.andThen(Traversal)) — the `: Traversal[…]` ascriptions are the compile-time
  //   pin that the fused member fired (the generic member returns a bare `Optic`, which would not
  //   conform); AND the streaming-fold agreement: the overridden member foldMap / headOption /
  //   length / exists must agree with the materialized `to(s).foci` walk, under a NON-commutative
  //   monoid (String concat) so focus ORDER is pinned too. Exercised on bare `each` over List
  //   (fast path), ArraySeq (zero-copy path), Vector (generic collect path) and empty input;
  //   composed lens∘each∘lens; nested each∘each; and selfChildren.
  "Traversal fused .andThen returns the concrete class; streaming folds agree with to(s)" >> {
    case class Box(items: List[Inner])

    val itemsLens: GetReplaceLens[Box, Box, List[Inner], List[Inner]] =
      new GetReplaceLens(_.items, (b, ls) => b.copy(items = ls))

    def agree[S, A](t: Traversal[S, S, A, A], s: S)(f: A => String, p: A => Boolean) =
      // Independent reference: materialize the foci THROUGH the carrier and walk the List.
      val foci = t.to(s).foci.toList
      (t.foldMap(f)(s) === foci.map(f).mkString)
        .and(t.headOption(s) === foci.headOption)
        .and(t.length(s) === foci.length)
        .and(t.exists(p)(s) === foci.exists(p))

    val inners = List(Inner(1, "a"), Inner(2, "b"), Inner(3, "c"))
    val innerStr = (i: Inner) => s"${i.n}${i.tag}"

    // ---- bare each: List fast path (+ empty), ArraySeq zero-copy path, Vector generic path ----
    val eachL = Traversal.each[List, Inner]
    val eachOk = agree(eachL, inners)(innerStr, _.n == 2)
      .and(agree(eachL, List.empty[Inner])(innerStr, _ => true))
      .and(agree(Traversal.each[ArraySeq, Inner], ArraySeq.from(inners))(innerStr, _.n == 2))
      .and(agree(Traversal.each[Vector, Inner], inners.toVector)(innerStr, _.n == 2))

    // ---- GetReplaceLens ∘ Traversal, then ∘ GetReplaceLens: the composed-chain shape ----
    val lensThenEach: Traversal[Box, Box, Inner, Inner] = itemsLens.andThen(eachL)
    val chain: Traversal[Box, Box, Int, Int] = itemsLens.andThen(eachL).andThen(innerLens)
    val box = Box(inners)
    val chainOk = agree(lensThenEach, box)(innerStr, _.n == 2)
      .and(agree(chain, box)(_.toString, _ == 2))
      .and(chain.modify(_ + 10)(box) === Box(inners.map(i => i.copy(n = i.n + 10))))

    // ---- SplitCombineLens ∘ Traversal (macro-lens family, via Lens.first) ----
    val firstThenEach: Traversal[(List[Inner], String), (List[Inner], String), Inner, Inner] =
      Lens.first[List[Inner], String].andThen(eachL)
    val scOk = agree(firstThenEach, (inners, "ctx"))(innerStr, _.n == 2)

    // ---- Traversal ∘ Traversal: nested each ∘ each ----
    val nested: Traversal[List[List[Inner]], List[List[Inner]], Inner, Inner] =
      Traversal.each[List, List[Inner]].andThen(eachL)
    val nestedOk =
      agree(nested, List(inners.take(2), Nil, inners.drop(2)))(innerStr, _.n == 3)

    // ---- selfChildren (streaming children fold) ----
    val headTail: Traversal[List[Int], List[Int], List[Int], List[Int]] =
      Traversal.selfChildren[List[Int]](
        children = s => if s.isEmpty then PSVec.empty else PSVec.singleton(s.tail),
        rebuild = (s, vec) => if s.isEmpty then s else s.head :: vec.head,
      )
    val selfOk = agree(headTail, List(1, 2, 3))(_.mkString("-"), _.length == 2)
      .and(agree(headTail, Nil: List[Int])(_.mkString("-"), _ => true))

    eachOk.and(chainOk).and(scOk).and(nestedOk).and(selfOk)
  }

  // covers: MendTearPrism / PickMendPrism / Optional .andThen(SplitCombineLens) and PickMendPrism
  // .andThen(GetReplaceLens) land in the concrete Optional (hit read / hit write / miss
  // pass-through), and read-only collapses through a lens read its direct `get` — the lens below
  // fails loudly if its split ever runs on a read.
  "Prism ∘ lens fusions, and read collapses that skip the lens split" >> {
    val pairLens: SplitCombineLens[(Int, String), (Int, String), Int, Int, String] =
      Lens.first[Int, String]

    val tagNonNeg: Int => Either[Int, (Int, String)] =
      n => if n >= 0 then Right((n, "t")) else Left(n)

    val mt: Optional[Int, Int, Int, Int] =
      new MendTearPrism[Int, Int, (Int, String), (Int, String)](tagNonNeg, _._1).andThen(pairLens)

    val pm: Optional[Int, Int, Int, Int] =
      new PickMendPrism[Int, (Int, String), (Int, String)](
        n => Option.when(n >= 0)((n, "t")),
        _._1,
      ).andThen(pairLens)

    val pmGrl: Optional[Inner, Inner, Int, Int] =
      new PickMendPrism[Inner, Inner, Inner](i => Option.when(i.n >= 0)(i), identity)
        .andThen(innerLens)

    val opt: Optional[Int, Int, Int, Int] =
      Optional[Int, Int, (Int, String), (Int, String)](tagNonNeg, (_, p) => p._1).andThen(pairLens)
    val optGeneric: Optic[Int, Int, Int, Int, data.Affine] = opt

    val fusedOk = (mt.getOption(4) === Some(4))
      .and(opt.getOption(4) === Some(4))
      .and(opt.getOption(-3) === None)
      .and(opt.modify(_ + 1)(4) === 5)
      .and(opt.modify(_ + 1)(-3) === -3)
      .and(optGeneric.modify(_ + 1)(4) === 5)
      .and(optGeneric.modify(_ + 1)(-3) === -3)
      .and(mt.modify(_ + 1)(4) === 5)
      .and(mt.modify(_ + 1)(-3) === -3)
      .and(pm.getOption(-1) === None)
      .and(pm.modify(_ * 10)(2) === 20)
      .and(pmGrl.modify(_ + 1)(Inner(1, "a")) === Inner(2, "a"))
      .and(pmGrl.modify(_ + 1)(Inner(-1, "a")) === Inner(-1, "a"))

    val noSplit: SplitCombineLens[(Int, String), (Int, String), Int, Int, String] =
      new SplitCombineLens[(Int, String), (Int, String), Int, Int, String](
        _._1,
        _ => sys.error("a read-only composite must not split the lens"),
        (x, n) => (n, x),
      )
    val readOk = (Getter[Inner, (Int, String)](i => (i.n, i.tag))
      .andThen(noSplit)
      .get(
        Inner(3, "x")
      ) === 3).and(
      optics
        .AffineFold[Int, (Int, String)](n => Option.when(n > 0)((n, "y")))
        .andThen(noSplit)
        .getOption(5) === Some(5)
    )

    fusedOk.and(readOk)
  }

  // covers: a composed Lens / Optional overrides the members its base class derives, so
  // each override must agree with the carrier route (`to` / `from`), which still runs the lambdas
  "Composed optics' own bodies agree with the carrier route" >> {
    val hand = innerLens.andThen(new GetReplaceLens[Int, Int, Int, Int](_ + 1, (_, n) => n - 1))
    val split = Lens.first[(Int, String), Int].andThen(Lens.first[Int, String])
    val twoSplits = Lens.first[((Int, String), Int), Int].andThen(split)
    val nested = adultOpt.andThen(adultInt).andThen(adultInt)

    def agree[S, A, F[_, _]](o: Optic[S, S, A, A, F])(f: A => A)(using
        forgetful.ForgetfulFunctor[F]
    ): S => S = o.modify(f)

    val lensOk = (hand.get(Inner(3, "a")) === hand.to(Inner(3, "a"))._2)
      .and(hand.modify(_ * 2)(Inner(3, "a")) === agree(hand)(_ * 2)(Inner(3, "a")))
      .and(hand.replace(9)(Inner(3, "a")) === Inner(8, "a"))
    val s = (((3, "a"), 4), 5)
    val splitOk = (twoSplits.get(s) === 3)
      .and(twoSplits.get(s) === twoSplits.to(s)._2)
      .and(twoSplits.modify(_ + 1)(s) === agree(twoSplits)(_ + 1)(s))
      .and(twoSplits.replace(9)(s) === (((9, "a"), 4), 5))
    val optionalOk = List(Inner(30, "a"), Inner(3, "a"))
      .map(i => nested.modify(_ + 1)(i) === agree(nested)(_ + 1)(i))
      .reduce(_ and _)

    lensOk.and(splitOk).and(optionalOk)
  }

  // covers: `getOption` of a composition that lands in Optional has a body of its own, which
  // builds no leftover, so it must agree with `getOrModify` on a hit, an outer and an inner miss
  "Composed Optionals read alike through getOption and getOrModify" >> {
    val fallible = adultInt.conditional[String]
    val composed: List[Optional[Int, ?, Int, ?]] = List(
      idIso.andThen(adultInt),
      idLens.andThen(evenMtPrism),
      idLens.andThen(evenPmPrism),
      idLens.andThen(adultInt),
      evenMtPrism.andThen(idLens),
      evenMtPrism.andThen(adultInt),
      evenPmPrism.andThen(idLens),
      evenPmPrism.andThen(adultInt),
      adultInt.andThen(adultInt),
      adultInt.andThen(idLens),
      adultInt.andThen(idIso),
      adultInt.andThen(evenMtPrism),
      adultInt.andThen(evenPmPrism),
      idIso.andThen(fallible),
      idLens.andThen(fallible),
      evenMtPrism.andThen(fallible),
      evenPmPrism.andThen(fallible),
      adultInt.andThen(fallible),
    )
    val sources = List(3, 12, 25, 40)
    composed.map(o => sources.map(o.getOption)) ===
      composed.map(o => sources.map(o.getOrModify(_).toOption))
  }

  // covers: operands typed only as `SingleFocus` have no concrete class at the call site, so
  //   `andThen` composes them through their carriers, the same one or two different ones
  "SingleFocus-typed operands compose through their carriers" >> {
    type Pair = (Int, String)
    val outer: optics.SingleFocus[(Pair, Int), (Pair, Int), Pair, Pair, Tuple2, cats.Functor] =
      Lens.first[Pair, Int]
    val inner: optics.SingleFocus[Pair, Pair, Int, Int, Tuple2, cats.Functor] =
      Lens.first[Int, String]
    val prism = new MendTearPrism[Pair, Pair, Int, Int](p => Right(p._1), (_, "new"))
    val source = ((1, "a"), 2)
    (outer.andThen(inner).modify(_ + 1)(source) === ((2, "a"), 2))
      .and(outer.andThen(prism).modify(_ + 1)(source) === ((2, "new"), 2))
  }

  // covers: SplitCombineLens ∘ SplitCombineLens writes with ONE split per level
  "Composed split lenses split once per write" >> {
    var splits = 0
    def counted[A, B] = new SplitCombineLens[(A, B), (A, B), A, A, B](
      _._1,
      p => { splits += 1; p.swap },
      (x, a) => (a, x),
    )
    val out = counted[(Int, Int), Int].andThen(counted[Int, Int]).modify(_ + 1)(((1, 2), 3))
    (out === ((2, 2), 3)).and(splits === 2)
  }

  // covers: every fused composition that lands in Optional tears its source ONCE per write —
  // member `modify` / `replace` AND the generic carrier route (`to` / `from` via the `Optic`
  // extension) — including a nested Optional chain, which re-tore once per level before.
  "Fused Optionals tear the source once per write" >> {
    final class Counter:
      var n = 0
      def tick[X](x: X): X = { n += 1; x }

    def tearsPer(build: Counter => Optic[Int, Int, Int, Int, data.Affine])(
        run: Optic[Int, Int, Int, Int, data.Affine] => Int => Int
    ): Int =
      val c = new Counter
      val o = build(c)
      run(o)(4)
      c.n

    def mt(c: Counter): MendTearPrism[Int, Int, Int, Int] =
      new MendTearPrism[Int, Int, Int, Int](
        n => c.tick(if n >= 0 then Right(n) else Left(n)),
        identity
      )
    def pm(c: Counter): PickMendPrism[Int, Int, Int] =
      new PickMendPrism[Int, Int, Int](n => c.tick(Option.when(n >= 0)(n)), identity)
    def opt(c: Counter): Optional[Int, Int, Int, Int] =
      Optional[Int, Int, Int, Int](n => c.tick(if n >= 0 then Right(n) else Left(n)), (_, n) => n)
    val pairLens = Lens.first[Int, Unit]
    val intPair = new BijectionIso[Int, Int, (Int, Unit), (Int, Unit)]((_, ()), _._1)

    val builds: List[(String, Counter => Optic[Int, Int, Int, Int, data.Affine])] = List(
      "MendTear ∘ GetReplaceLens" -> (c => mt(c).andThen(idLens)),
      "MendTear ∘ SplitCombineLens" -> (c => mt(c).andThen(intPair).andThen(pairLens)),
      "MendTear ∘ Optional" -> (c => mt(c).andThen(opt(new Counter))),
      "PickMend ∘ GetReplaceLens" -> (c => pm(c).andThen(idLens)),
      "PickMend ∘ SplitCombineLens" -> (c => pm(c).andThen(intPair).andThen(pairLens)),
      "Optional ∘ Optional ∘ Optional" -> (c =>
        opt(c).andThen(opt(new Counter)).andThen(opt(new Counter))
      ),
      "Optional ∘ GetReplaceLens" -> (c => opt(c).andThen(idLens)),
      "Optional ∘ SplitCombineLens" -> (c => opt(c).andThen(intPair).andThen(pairLens)),
      "Optional ∘ Iso" -> (c => opt(c).andThen(idIso)),
      "Lens ∘ Optional" -> (c => idLens.andThen(opt(c))),
      "Iso ∘ Optional" -> (c => idIso.andThen(opt(c))),
      "Optional ∘ PickMend" -> (c => opt(c).andThen(pm(new Counter))),
      "PickMend ∘ Optional" -> (c => pm(c).andThen(opt(new Counter))),
      "Iso ∘ PickMend (∘ GetReplaceLens)" -> (c => idIso.andThen(pm(c)).andThen(idLens)),
    )

    val counts = builds.map { (name, b) =>
      val member = tearsPer(b)(o => o.asInstanceOf[Optional[Int, Int, Int, Int]].modify(_ + 1))
      val replace = tearsPer(b)(o => o.asInstanceOf[Optional[Int, Int, Int, Int]].replace(9))
      val generic = tearsPer(b)(o => o.modify(_ + 1))
      name -> (member, replace, generic)
    }
    counts must contain(allOf(counts.map((n, _) => n -> (1, 1, 1))*))
  }

  // covers: a read-only side reads what the two reads in a row do, keeps focus order, skips misses
  "Reads compose across the families" >> {
    val pairs = List(1 -> List(2, 3), 4 -> Nil, 5 -> List(6))
    val each = Traversal.each[List, (Int, List[Int])]
    val key = Getter[(Int, List[Int]), Int](_._1)
    val head = AffineFold[(Int, List[Int]), Int](_._2.headOption)
    val foci = Lens[(Int, List[Int]), List[Int]](_._2, (p, v) => p._1 -> v)
    val wrapped = Iso[List[(Int, List[Int])], List[(Int, List[Int])], Wrapped, Wrapped](
      Wrapped(_),
      _.pairs,
    )
    val unwrap = Getter[Wrapped, List[(Int, List[Int])]](_.pairs)

    (each.andThen(key).foldMap(List(_))(pairs) === List(1, 4, 5))
      .and(each.andThen(head).foldMap(List(_))(pairs) === List(2, 6))
      .and(each.andThen(foci).andThen(Fold[List, Int]).foldMap(List(_))(pairs) === List(2, 3, 6))
      .and(unwrap.andThen(each).andThen(key).foldMap(List(_))(Wrapped(pairs)) === List(1, 4, 5))
      .and(wrapped.andThen(unwrap).get(pairs) === pairs)
      .and(
        pairs.map(foci.andThen(AffineFold[List[Int], Int](_.lift(1))).getOption) ===
          List(Some(3), None, None)
      )
      .and(
        pairs.map(
          head.andThen(Prism.optional[Int, Int](n => Option.when(n > 2)(n), identity)).getOption
        ) === List(None, None, Some(6))
      )
      .and(each.andThen(key).foldMap(List(_))(Nil) === Nil)
  }

private[eo] case class Wrapped(pairs: List[(Int, List[Int])])

private[eo] def optionalFrom(min: Int): Optional[Int, Int, Int, Int] =
  Optional(n => if n >= min then Right(n) else Left(n), (_, n) => n)
