package dev.constructive.eo
package bench

import higherkindness.droste.data.Fix
import higherkindness.droste.scheme

import fixture.*
import fixture.PlatedTrees.eoBin // given Plated[Bin]
import fixture.SchemesFixtures.given
import schemes.{Schemes, TypedSchemes}

/** Recursion schemes — `cata` / `ana` / `hylo` — three ways, on the same workload:
  *
  *   - **eo** — schemes as optics over the *native* `Bin` (`cata` driven by `Plated[Bin]`, `ana` a
  *     `Review`, fused `hylo` a `Getter`), all on one stack-safe heap machine.
  *   - **eoTyped** — the same schemes over the pattern functor `BinF` (`TypedSchemes`, through a
  *     `Basis[BinF, Bin]`): algebras match `BinF`'s constructors instead of indexing a `PSVec`.
  *   - **droste** — the pattern-functor + `Fix[BinF]` encoding (`scheme.cata/ana/hylo`).
  *   - **hand** — plain recursion on `Bin`, the baseline you'd write without either library.
  *
  * Workload is a perfect binary tree of `2^Depth` `Leaf(1)`s (Depth = 12 ⇒ 4096 leaves, 8191
  * nodes). `cata` folds a prebuilt tree to its leaf-sum; `ana` builds the tree from a seed; `hylo`
  * builds-and-folds in one pass (eo/droste fuse — no intermediate tree; hand is just recursion).
  *
  * JMH caveats apply (see the repo's bench docs): trustworthy comparison needs a quiet box, and the
  * heap-allocation (`-prof gc`, B/op) signal is steadier than ns/op here.
  */
class SchemesBench extends JmhDefaults:
  import SchemesFixtures.*

  final val Depth = 12 // 2^12 = 4096 leaves, 8191 nodes

  // Prebuilt trees for the cata benches (construction not measured).
  val eoTree: Bin = balancedBin(Depth)
  val fixTree: Fix[BinF] = balancedFix(Depth)

  // Prebuilt scheme optics / functions (construction not measured).
  val eoCataG = Schemes.cata(eoSum) // DirectGetter[Bin, Int]
  val eoHyloG = Schemes.hylo(eoExpand, eoHyloAlg) // DirectGetter[Int, Int]
  val eoAnaR = Schemes.ana(eoAnaCoalg) // Review[Bin, Int]

  val eoTypedCataG = TypedSchemes.cata(typedSum)
  val eoTypedHyloG = TypedSchemes.hylo(typedBuild, typedSum)
  val eoTypedAnaR = TypedSchemes.ana[BinF, Int, Bin](typedBuild)

  val drosteCataF: Fix[BinF] => Int = scheme.cata(drosteSum)
  val drosteHyloF: Int => Int = scheme.hylo(drosteSum, drosteBuild)
  val drosteAnaF: Int => Fix[BinF] = scheme.ana(drosteBuild)

  // ----- cata: fold a prebuilt tree to its leaf-sum --------------------------
  @Benchmark def eoCata: Int = eoCataG.get(eoTree)
  @Benchmark def eoTypedCata: Int = eoTypedCataG.get(eoTree)
  @Benchmark def drosteCata: Int = drosteCataF(fixTree)
  @Benchmark def handCata: Int = handSum(eoTree)

  // ----- hylo: build + fold from a seed, fused (no intermediate tree) --------
  @Benchmark def eoHylo: Int = eoHyloG.get(Depth)
  @Benchmark def eoTypedHylo: Int = eoTypedHyloG.get(Depth)
  @Benchmark def drosteHylo: Int = drosteHyloF(Depth)
  @Benchmark def handHylo: Int = SchemesFixtures.handHylo(Depth)

  // ----- ana: build the tree from a seed (materializing) ---------------------
  @Benchmark def eoAna: Bin = eoAnaR.reverseGet(Depth)
  @Benchmark def eoTypedAna: Bin = eoTypedAnaR.reverseGet(Depth)
  @Benchmark def drosteAna: Fix[BinF] = drosteAnaF(Depth)
  @Benchmark def handAna: Bin = handBuild(Depth)
