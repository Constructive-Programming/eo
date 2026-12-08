package dev.constructive.eo
package bench

import fixture.*

import data.{Affine, Written}
import optics.{BiOptional, Optic, Optional}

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
  */
class OptionalBench extends JmhDefaults:

  import NestedOptics.{
    d3,
    d6,
    eoFlag,
    eoN1,
    eoN2,
    eoN3,
    eoN4,
    eoN5,
    eoN6,
    leaf,
    leafEmpty,
    mFlag,
    mOpt3,
    mOpt6,
  }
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

  // ---- Affine ∘ BiAffine through Morph: Composer[Affine, BiAffine] (affine2bi) --------------
  // An ordinary `Optional` (Affine carrier, `Written` result types) composed with a fallible
  // `BiOptional` by the generic cross-carrier `andThen`: the outer is raised into `BiAffine` once
  // at composition time, and every read / write goes through the raised optic.

  private val eoFlagWritten: Optic[Nested0, Written[String, Nested0], String, Written[
    String,
    String,
  ], Affine] =
    Optional[Nested0, Written[String, Nested0], String, Written[String, String]](
      getOrModify = n0 => n0.flag.toRight(n0),
      reverseGet = (pair: (Nested0, Written[String, String])) =>
        Written.rebuildWith(pair._2)(v => pair._1.copy(flag = Some(v))),
    )

  private val eoNonEmpty: BiOptional[String, String, String] =
    BiOptional[String, String, String](
      s => BiOptional.hit(s, s),
      (_, a) => if a.isEmpty then Written.reject("empty") else a,
    )

  private val eoRaised = eoFlagWritten.andThen(eoNonEmpty)

  @Benchmark def eoModify_raised: Written[String, Nested0] =
    eoRaised.modify(_.toUpperCase)(leaf)

  @Benchmark def eoModify_raised_empty: Written[String, Nested0] =
    eoRaised.modify(_.toUpperCase)(leafEmpty)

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
