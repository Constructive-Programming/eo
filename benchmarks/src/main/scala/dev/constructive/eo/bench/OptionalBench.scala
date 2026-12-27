package dev.constructive.eo
package bench

import fixture.*

/** `Optional.modify` / `Optional.replace` on a `Nested0.flag: Option[String]` focus, at varying
  * composition depth, paired against Monocle's `Optional`.
  *
  * Three depths:
  *   - `_0`: leaf-only Optional, a bare Affine round-trip.
  *   - `_3`, `_6`: the leaf Optional preceded by a `Lens` chain through `Nested`.n.n…n. The Lens
  *     chain is `.morph`-ed into the `Affine` carrier and then `.andThen`-composed with the leaf
  *     `Optional`, mirroring exactly the shape of a Monocle composed `Optional`.
  *
  * Both None and Some branches are represented at depth 0 (via `eoModify_0_empty` /
  * `mModify_0_empty`). The deeper benches exercise the Some branch only — the fixture's depth-3 /
  * -6 records preserve the populated leaf.
  *
  * The `_chain` rows alternate prisms, lenses and the leaf Optional, so every step composes two
  * partial optics; they cover hit and miss.
  */
class OptionalBench extends JmhDefaults:

  import NestedOptics.*
  import DomainOptics.{eoLoyalty, mLoyalty, order, orderNoLoyalty}

  // ---- canonical focus: customer.loyaltyId (Option[String]) ---------
  // The advertised Optional focus, in memory (avro omits it — union, not a
  // transparent field). Some-branch on `order`, None-branch on `orderNoLoyalty`.

  @Benchmark def eoModify_loyalty: Order = eoLoyalty.modify(_.toUpperCase)(order)
  @Benchmark def mModify_loyalty: Order = mLoyalty.modify(_.toUpperCase)(order)

  @Benchmark def eoModify_loyalty_empty: Order = eoLoyalty.modify(_.toUpperCase)(orderNoLoyalty)
  @Benchmark def mModify_loyalty_empty: Order = mLoyalty.modify(_.toUpperCase)(orderNoLoyalty)

  @Benchmark def eoReplace_loyalty: Order = eoLoyalty.replace("LOYAL-999")(order)
  @Benchmark def mReplace_loyalty: Order = mLoyalty.replace("LOYAL-999")(order)

  // ---- Composed EO optionals — Lens chain composed directly with the
  //      leaf Optional via cross-carrier `.andThen`. The Monocle peer
  //      `mOpt3` / `mOpt6` lives on the shared NestedOptics fixture.

  private val eoOpt3 =
    eoN3.andThen(eoN2).andThen(eoN1).andThen(eoFlag)

  private val eoOpt6 =
    eoN6
      .andThen(eoN5)
      .andThen(eoN4)
      .andThen(eoN3)
      .andThen(eoN2)
      .andThen(eoN1)
      .andThen(eoFlag)

  // ---- Fused Optional ∘ macro lens (SplitCombineLens): order.lines.head.qty ----
  // The `Optional.andThen(SplitCombineLens)` overload, against Monocle's composed Optional and the
  // hand-written pattern match.

  @Benchmark def eoModify_firstQty: Order = DomainOptics.eoFirstQty.modify(_ + 1)(order)
  @Benchmark def mModify_firstQty: Order = DomainOptics.mFirstQty.modify(_ + 1)(order)
  @Benchmark def handModify_firstQty: Order = DomainOptics.handFirstQty(_ + 1)(order)

  // ---- PickMendPrism ∘ fallible Optional (`.conditional` implied): an untyped-tree kit's
  //      constructor prism, then a write that may be refused.

  private val somePick = optics.Prism.optional[Option[String], String](identity, Some(_))

  private val nonEmpty = optics
    .Optional
    .conditional[String, String, String](
      Right(_),
      (_, n) => if n.isEmpty then data.Conditional.reject("empty") else n,
    )

  private val pickThenFallible = somePick.andThen(nonEmpty)
  private val someName: Option[String] = Some("name")

  @Benchmark def eoModify_pickConditional: data.Conditional[String, Option[String]] =
    pickThenFallible.modify(_.toUpperCase)(someName)

  @Benchmark def eoGet_pickConditional: Option[String] = pickThenFallible.getOption(someName)

  // ---- Depth 0 (leaf) -----------------------------------------------

  @Benchmark def eoModify_0: Nested0 = eoFlag.modify(_.toUpperCase)(leaf)
  @Benchmark def mModify_0: Nested0 = mFlag.modify(_.toUpperCase)(leaf)

  @Benchmark def eoReplace_0: Nested0 = eoFlag.replace("world")(leaf)
  @Benchmark def mReplace_0: Nested0 = mFlag.replace("world")(leaf)

  @Benchmark def eoModify_0_empty: Nested0 = eoFlag.modify(_.toUpperCase)(leafEmpty)
  @Benchmark def mModify_0_empty: Nested0 = mFlag.modify(_.toUpperCase)(leafEmpty)

  // ---- Depth 3 ------------------------------------------------------

  @Benchmark def eoModify_3: Nested3 =
    eoOpt3.modify(_.toUpperCase)(d3)

  @Benchmark def mModify_3: Nested3 =
    mOpt3.modify(_.toUpperCase)(d3)

  // ---- Depth 6 ------------------------------------------------------

  @Benchmark def eoModify_6: Nested6 =
    eoOpt6.modify(_.toUpperCase)(d6)

  @Benchmark def mModify_6: Nested6 =
    mOpt6.modify(_.toUpperCase)(d6)

  // ---- Six compositions of partial optics ---------------------------

  private val eoChain =
    eoP6.andThen(eoN5).andThen(eoP4).andThen(eoN3).andThen(eoP2).andThen(eoN1).andThen(eoFlag)

  /** The same chain with every step typed as a plain `Optic`: the generic `andThen`. */
  private val eoGenericChain =
    generic(eoP6)
      .andThen(generic(eoN5))
      .andThen(generic(eoP4))
      .andThen(generic(eoN3))
      .andThen(generic(eoP2))
      .andThen(generic(eoN1))
      .andThen(generic(eoFlag))

  private val mChain =
    mP6.andThen(mN5).andThen(mP4).andThen(mN3).andThen(mP2).andThen(mN1).andThen(mFlag)

  private val d6Empty = Nested6(Nested5(Nested4(Nested3(Nested2(Nested1(leafEmpty))))))

  @Benchmark def eoGetOption_chain: Option[String] = eoChain.getOption(d6)
  @Benchmark def eoGenericGetOption_chain: Option[String] = eoGenericChain.getOption(d6)
  @Benchmark def mGetOption_chain: Option[String] = mChain.getOption(d6)

  @Benchmark def eoGetOptionMiss_chain: Option[String] = eoChain.getOption(d6Empty)
  @Benchmark def eoGenericGetOptionMiss_chain: Option[String] = eoGenericChain.getOption(d6Empty)
  @Benchmark def mGetOptionMiss_chain: Option[String] = mChain.getOption(d6Empty)

  @Benchmark def eoModify_chain: Nested6 = eoChain.modify(_.toUpperCase)(d6)
  @Benchmark def eoGenericModify_chain: Nested6 = eoGenericChain.modify(_.toUpperCase)(d6)
  @Benchmark def mModify_chain: Nested6 = mChain.modify(_.toUpperCase)(d6)

  private def generic[S, T, A, B, F[_, _]](
      o: optics.Optic[S, T, A, B, F]
  ): optics.Optic[S, T, A, B, F] = o
