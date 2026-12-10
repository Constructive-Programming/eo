package dev.constructive.eo
package bench

import fixture.*
import fixture.PlatedTrees.eoBin // given Plated[Bin]
import data.PSVec
import optics.{Fold, ForgetFold, Unfold}
import schemes.Schemes

/** Every path a `cata`, `ana` or `hylo` call can take in eo, on two tree shapes, against the plain
  * recursion you would write by hand. The paths, fastest first:
  *
  *   - **`fused`** — the algebra / coalgebra written in place over a derived basis: the macro
  *     writes one recursive method and matches the algebra's cases at compile time, so no layer is
  *     built.
  *   - **`fusedValue`** — the same, with the algebra / coalgebra in a `val`: still one recursive
  *     method, but each node builds a layer and calls the algebra on it.
  *   - **`generic`** — the scheme called where `F` is a type parameter ([[fixture.Generic]]): the
  *     macro falls back to the runtime scheme, which over a derived basis runs the basis' own fold
  *     / build loops (`hylo` has no basis: it runs the engine).
  *   - **`handBasis`** — a hand-written `Basis` (`BinF`, with fused `projectMap` / `embedMap`): the
  *     scheme runs on the generic engine.
  *   - **`untyped`** — `Schemes.untyped` over `Plated[Bin]`, no pattern functor: children as a
  *     `PSVec`, on the untyped engine. The path for types that only have a `Plated`.
  *   - **`hand`** — plain recursion on `Bin`.
  *
  * `shape = balanced` is a perfect tree of 4 096 leaves (depth 12): every path stays on the stack.
  * `shape = spine` is a left spine 4 096 levels deep (8 193 nodes, about as many as the balanced
  * tree's 8 191): past 512 levels every eo path hands its subtree to a heap engine, so the rows
  * price that hand-off. The seed `d` grows `Node(d - 1, right)`, `right` = `d - 1` (balanced) or
  * `0` (a leaf: spine); `cata` folds the tree the same seed builds.
  */
class SchemesTiersBench extends JmhDefaults:
  import SchemesFixtures.*

  @Param(Array("balanced", "spine"))
  var shape: String = "balanced"

  private var spine = false
  private var depth = 0
  private var tree: Bin = Bin.Leaf(1)

  @Setup(Level.Trial)
  def setup(): Unit =
    spine = shape == "spine"
    depth = if spine then 4096 else 12
    tree = handBuild(depth)

  private def right(d: Int): Int = if spine then 0 else d - 1

  inline def grow: ForgetFold[Int, BinD, Int] =
    Fold.coalgebra(d => if d <= 0 then BinD.Leaf(1) else BinD.Node(d - 1, right(d)))

  private val growValue = grow

  private val growHandBasis =
    Fold.coalgebra[Int, BinF, Int](d =>
      if d <= 0 then BinF.LeafF(1) else BinF.NodeF(d - 1, right(d))
    )

  private val growUntyped = untypedGrow(right)

  private val expandUntyped: Int => PSVec[Int] = d =>
    if d <= 0 then PSVec.empty[Int] else PSVec.of(d - 1, right(d))

  private def handBuild(d: Int): Bin =
    if d <= 0 then Bin.Leaf(1) else Bin.Node(handBuild(d - 1), handBuild(right(d)))

  private def handRefold(d: Int): Int =
    if d <= 0 then 1 else handRefold(d - 1) + handRefold(right(d))

  // ----- cata: fold the tree to its leaf sum ---------------------------------

  private val cataFusedOpt = Schemes.cata[BinD, Bin, Int](derivedSumInPlace)
  private val cataFusedValueOpt = Schemes.cata[BinD, Bin, Int](derivedSum)
  private val cataGenericOpt = Generic.cata[BinD, Bin, Int](derivedSum)
  private val cataHandBasisOpt = Schemes.cata[BinF, Bin, Int](typedSum)
  private val cataUntypedOpt = Schemes.untyped.cata(eoSum)

  @Benchmark def cataFused: Int = cataFusedOpt.get(tree)
  @Benchmark def cataFusedValue: Int = cataFusedValueOpt.get(tree)
  @Benchmark def cataGeneric: Int = cataGenericOpt.get(tree)
  @Benchmark def cataHandBasis: Int = cataHandBasisOpt.get(tree)
  @Benchmark def cataUntyped: Int = cataUntypedOpt.get(tree)
  @Benchmark def cataHand: Int = handSum(tree)

  // ----- ana: build the tree from the seed -----------------------------------

  private val anaFusedOpt = Schemes.ana[BinD, Int, Bin](grow)
  private val anaFusedValueOpt = Schemes.ana[BinD, Int, Bin](growValue)
  private val anaGenericOpt = Generic.ana[BinD, Int, Bin](growValue)
  private val anaHandBasisOpt = Schemes.ana[BinF, Int, Bin](growHandBasis)
  private val anaUntypedOpt = Schemes.untyped.ana(growUntyped)

  @Benchmark def anaFused: Bin = anaFusedOpt.reverseGet(depth)
  @Benchmark def anaFusedValue: Bin = anaFusedValueOpt.reverseGet(depth)
  @Benchmark def anaGeneric: Bin = anaGenericOpt.reverseGet(depth)
  @Benchmark def anaHandBasis: Bin = anaHandBasisOpt.reverseGet(depth)
  @Benchmark def anaUntyped: Bin = anaUntypedOpt.reverseGet(depth)
  @Benchmark def anaHand: Bin = handBuild(depth)

  // ----- hylo: build and fold in one pass, no tree ---------------------------

  private val hyloFusedOpt = Schemes.hylo[BinD, Int, Int](grow, derivedSumInPlace)
  private val hyloFusedValueOpt = Schemes.hylo[BinD, Int, Int](growValue, derivedSum)
  private val hyloGenericOpt = Generic.hylo[BinD, Int, Int](growValue, derivedSum)
  private val hyloUntypedOpt = Schemes.untyped.hylo(expandUntyped, eoHyloAlg)

  @Benchmark def hyloFused: Int = hyloFusedOpt.get(depth)
  @Benchmark def hyloFusedValue: Int = hyloFusedValueOpt.get(depth)
  @Benchmark def hyloGeneric: Int = hyloGenericOpt.get(depth)
  @Benchmark def hyloUntyped: Int = hyloUntypedOpt.get(depth)
  @Benchmark def hyloHand: Int = handRefold(depth)
