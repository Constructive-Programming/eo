package dev.constructive.eo
package bench

import higherkindness.droste.data.Fix
import higherkindness.droste.scheme

import fixture.*
import optics.{Fold, Unfold}
import fixture.PlatedTrees.eoBin // given Plated[Bin]
import cats.{Eval, Id}

import schemes.{Attr, Coattr, Schemes}

/** Recursion schemes — `cata` / `ana` / `hylo` and the rest of the zoo — on the same workload, eo
  * against droste and plain recursion:
  *
  *   - **eo** — `Schemes.untyped` over the native `Bin` through `Plated[Bin]`, no pattern functor.
  *   - **eoTyped** — the typed schemes over the pattern functor `BinF` and its hand-written fused
  *     `Basis[BinF, Bin]`, algebras in `val`s: `cata` / `ana` run the generic engine (fusion needs
  *     a derived basis), `hylo` (no basis) is fused. Also every other typed scheme on the same
  *     workloads — `para` / `zygo` / `mutu` / `histo` on the cata tree, `elgot` on the hylo seed,
  *     `apo` / `futu` on the ana seed — and every `…M` scheme in `Id`, `Option` and `Eval`
  *     (forced).
  *   - **eoDerived** — over `BinD`, whose `Traverse` and `Basis` the macros derive: `cata` / `ana`
  *     fused with the algebra in a `val`, `para` on the derived basis' own fold loop.
  *   - **eoFused** — over `BinD` with the algebra / coalgebra written in place: fused, no layer
  *     built.
  *   - **droste** — the pattern-functor + `Fix[BinF]` encoding (`scheme.cata/ana/hylo`).
  *   - **hand** — plain recursion on `Bin`, the baseline you'd write without either library.
  *
  * [[SchemesTiersBench]] sets every eo path side by side, on a balanced tree and a deep spine.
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
  val eoCataG = Schemes.untyped.cata(eoSum) // DirectGetter[Bin, Int]
  val eoHyloG = Schemes.untyped.hylo(eoExpand, eoHyloAlg) // DirectGetter[Int, Int]
  val eoAnaR = Schemes.untyped.ana(eoAnaCoalg) // Review[Bin, Int]

  val eoTypedCataG = Schemes.cata(typedSum)
  val eoTypedHyloG = Schemes.hylo(typedBuild, typedSum)
  val eoTypedAnaR = Schemes.ana[BinF, Int, Bin](typedBuild)
  val eoDerivedCataG = Schemes.cata(derivedSum)
  val eoDerivedAnaR = Schemes.ana[BinD, Int, Bin](derivedBuild)
  val eoDerivedParaG = Schemes.para(derivedParaSum)

  // the algebra / coalgebra written in place: fused with no layer built
  val eoFusedCataG = Schemes.cata[BinD, Bin, Int](derivedSumInPlace)
  val eoFusedAnaR = Schemes.ana[BinD, Int, Bin](derivedBuildInPlace)
  val eoFusedHyloG = Schemes.hylo[BinD, Int, Int](derivedBuildInPlace, derivedSumInPlace)

  val eoParaG = Schemes.para(sumOf[(Bin, Int)](_._2))
  val eoZygoG = Schemes.zygo(typedSum, sumOf[(Int, Int)](_._2))
  val eoMutuG = Schemes.mutu(sumOf[(Int, Int)](_._1), sumOf[(Int, Int)](_._2))
  val eoHistoG = Schemes.histo(sumOf[Attr[BinF, Int]](_.head))
  val eoElgotG = Schemes.elgot(elgotStep, typedSum)
  val eoApoR = Schemes.apo[BinF, Int, Bin](Fold.coalgebra(buildOf(Right(_))))
  val eoFutuR = Schemes.futu[BinF, Int, Bin](Fold.coalgebra(buildOf(Coattr.Pure(_))))
  val eoId = SchemesM[Id]
  val eoOption = SchemesM[Option]
  val eoEval = SchemesM[Eval]

  val drosteCataF: Fix[BinF] => Int = scheme.cata(drosteSum)
  val drosteHyloF: Int => Int = scheme.hylo(drosteSum, drosteBuild)
  val drosteAnaF: Int => Fix[BinF] = scheme.ana(drosteBuild)

  // ----- cata: fold a prebuilt tree to its leaf-sum --------------------------
  @Benchmark def eoCata: Int = eoCataG.get(eoTree)
  @Benchmark def eoTypedCata: Int = eoTypedCataG.get(eoTree)
  @Benchmark def eoDerivedCata: Int = eoDerivedCataG.get(eoTree)
  @Benchmark def eoFusedCata: Int = eoFusedCataG.get(eoTree)
  @Benchmark def drosteCata: Int = drosteCataF(fixTree)
  @Benchmark def handCata: Int = handSum(eoTree)
  @Benchmark def eoTypedPara: Int = eoParaG.get(eoTree)
  @Benchmark def eoDerivedPara: Int = eoDerivedParaG.get(eoTree)
  @Benchmark def eoTypedZygo: Int = eoZygoG.get(eoTree)
  @Benchmark def eoTypedMutu: Int = eoMutuG.get(eoTree)
  @Benchmark def eoTypedHisto: Int = eoHistoG.get(eoTree)
  @Benchmark def eoTypedCataMId: Int = eoId.cata.get(eoTree)
  @Benchmark def eoTypedCataMOption: Option[Int] = eoOption.cata.get(eoTree)
  @Benchmark def eoTypedCataMEval: Int = eoEval.cata.get(eoTree).value
  @Benchmark def eoTypedParaMId: Int = eoId.para.get(eoTree)
  @Benchmark def eoTypedParaMOption: Option[Int] = eoOption.para.get(eoTree)
  @Benchmark def eoTypedParaMEval: Int = eoEval.para.get(eoTree).value
  @Benchmark def eoTypedHistoMId: Int = eoId.histo.get(eoTree)
  @Benchmark def eoTypedHistoMOption: Option[Int] = eoOption.histo.get(eoTree)
  @Benchmark def eoTypedHistoMEval: Int = eoEval.histo.get(eoTree).value

  // ----- hylo: build + fold from a seed, fused (no intermediate tree) --------
  @Benchmark def eoHylo: Int = eoHyloG.get(Depth)
  @Benchmark def eoTypedHylo: Int = eoTypedHyloG.get(Depth)
  @Benchmark def eoFusedHylo: Int = eoFusedHyloG.get(Depth)
  @Benchmark def drosteHylo: Int = drosteHyloF(Depth)
  @Benchmark def handHylo: Int = SchemesFixtures.handHylo(Depth)
  @Benchmark def eoTypedElgot: Int = eoElgotG.get(Depth)
  @Benchmark def eoTypedHyloMId: Int = eoId.hylo.get(Depth)
  @Benchmark def eoTypedHyloMOption: Option[Int] = eoOption.hylo.get(Depth)
  @Benchmark def eoTypedHyloMEval: Int = eoEval.hylo.get(Depth).value
  @Benchmark def eoTypedElgotMId: Int = eoId.elgot.get(Depth)
  @Benchmark def eoTypedElgotMOption: Option[Int] = eoOption.elgot.get(Depth)
  @Benchmark def eoTypedElgotMEval: Int = eoEval.elgot.get(Depth).value

  // ----- ana: build the tree from a seed (materializing) ---------------------
  @Benchmark def eoAna: Bin = eoAnaR.reverseGet(Depth)
  @Benchmark def eoTypedAna: Bin = eoTypedAnaR.reverseGet(Depth)
  @Benchmark def eoDerivedAna: Bin = eoDerivedAnaR.reverseGet(Depth)
  @Benchmark def eoFusedAna: Bin = eoFusedAnaR.reverseGet(Depth)
  @Benchmark def drosteAna: Fix[BinF] = drosteAnaF(Depth)
  @Benchmark def handAna: Bin = handBuild(Depth)
  @Benchmark def eoTypedApo: Bin = eoApoR.reverseGet(Depth)
  @Benchmark def eoTypedFutu: Bin = eoFutuR.reverseGet(Depth)
  @Benchmark def eoTypedAnaMId: Bin = eoId.ana.reverseGet(Depth)
  @Benchmark def eoTypedAnaMOption: Option[Bin] = eoOption.ana.reverseGet(Depth)
  @Benchmark def eoTypedAnaMEval: Bin = eoEval.ana.reverseGet(Depth).value
  @Benchmark def eoTypedApoMId: Bin = eoId.apo.reverseGet(Depth)
  @Benchmark def eoTypedApoMOption: Option[Bin] = eoOption.apo.reverseGet(Depth)
  @Benchmark def eoTypedApoMEval: Bin = eoEval.apo.reverseGet(Depth).value
  @Benchmark def eoTypedFutuMId: Bin = eoId.futu.reverseGet(Depth)
  @Benchmark def eoTypedFutuMOption: Option[Bin] = eoOption.futu.reverseGet(Depth)
  @Benchmark def eoTypedFutuMEval: Bin = eoEval.futu.reverseGet(Depth).value
