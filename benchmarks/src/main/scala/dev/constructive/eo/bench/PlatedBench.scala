package dev.constructive.eo
package bench

import scala.compiletime.uninitialized

import dev.constructive.eo.circe.platedJson // EO Plated[Json]
import io.circe.Json
import monocle.function.Plated as MPlated

import fixture.PlatedTrees
import fixture.PlatedTrees.given
import optics.Plated as EoPlated

/** `Plated` recursion — the read side (`universe`, enumerate every sub-term) and the write side
  * (`transform`, bottom-up rebuild) — measured three ways:
  *
  *   - `eo*` — eo `Plated.universe` / `Plated.transform` (PSVec-native carrier, stack-safe via an
  *     explicit post-order stack machine / worklist on the heap).
  *   - `m*` — Monocle `monocle.function.Plated.universe` / `.transform` over a hand-written
  *     `Plated` instance.
  *   - `visitor*` — the hand-rolled recursive collector / rebuild you'd write without optics. The
  *     visitors allocate no per-node closures (the JSON one is a `Json.Folder`, not `fold` with
  *     capturing lambdas): C2 escape analysis would elide a run-dependent share of those, making
  *     B/op bimodal across JVMs on identical code (see `PlatedTrees.visitJson`).
  *
  * Subjects (all sized by `n`, so a row reads across at equal node counts):
  *
  *   - `*Expr` — a balanced `App` tree (normal depth ~log n) — the cookbook expression-tree shape.
  *   - `*Deep` — a left-leaning `Bin` spine of depth `n` (the degenerate deep tree; this is where
  *     the trampolined recursion earns its keep).
  *   - `*Json` — a balanced `io.circe.Json` array tree (normal depth) via the universal
  *     `Plated[Json]`.
  *
  * `universe*` methods return the sub-term count, forcing the full enumeration (Monocle's
  * `universe` is a lazy `LazyList`, so `.size` materialises it). `transform*` methods rebuild every
  * node.
  *
  * '''No `*Deep` for Monocle.''' Monocle's `universe` / `transform` are not stack-safe: on the
  * degenerate spine they `StackOverflowError` at depth ≳ 2048 (and, where `universe` does survive —
  * depth 1024 — it runs ~700× slower than EO, its lazy-`#:::` append going quadratic). So the deep
  * subject compares EO against the hand visitor only. EO's heap-stack machine clears the spine at
  * every size here and at 100k in the stack-safety test; the recursive visitor shares Monocle's
  * call-stack ceiling and only survives because `n` is bounded.
  */
class PlatedBench extends JmhDefaults:

  @Param(Array("64", "512", "4096"))
  var n: Int = uninitialized

  var expr: Expr = uninitialized
  var deep: Bin = uninitialized
  var json: Json = uninitialized

  // Per-node rewrites that force a rebuild (touch a leaf, keep the spine shape).
  val shoutExpr: Expr => Expr = {
    case Expr.Var(name) => Expr.Var(name.toUpperCase)
    case other          => other
  }

  val bumpLeaf: Bin => Bin = {
    case Bin.Leaf(v) => Bin.Leaf(v + 1)
    case node        => node
  }

  @Setup(Level.Iteration)
  def init(): Unit =
    expr = PlatedTrees.balancedExpr(n)
    deep = PlatedTrees.deepBin(n)
    json = PlatedTrees.balancedJson(n)

  // ===== universe (read) =====

  // ----- normal-depth Expr tree -----
  @Benchmark def eoUniverseExpr: Int = EoPlated.universe(expr).size
  @Benchmark def mUniverseExpr: Int = MPlated.universe(expr).size
  @Benchmark def visitorUniverseExpr: Int = PlatedTrees.visitExpr(expr).size

  // ----- degenerate deep Bin spine (Monocle omitted — it StackOverflows here) -----
  @Benchmark def eoUniverseDeep: Int = EoPlated.universe(deep).size
  @Benchmark def visitorUniverseDeep: Int = PlatedTrees.visitBin(deep).size

  // ----- normal-depth JSON tree -----
  @Benchmark def eoUniverseJson: Int = EoPlated.universe(json).size
  @Benchmark def mUniverseJson: Int = MPlated.universe(json).size
  @Benchmark def visitorUniverseJson: Int = PlatedTrees.visitJson(json).size

  // ===== transform (write) =====

  @Benchmark def eoTransformExpr: Expr = EoPlated.transform(shoutExpr)(expr)
  @Benchmark def mTransformExpr: Expr = MPlated.transform(shoutExpr)(expr)

  // The same rewrite as an optic: everywhere ∘ (Var prism ∘ name lens). `Generic` ascribes the
  // pieces to `Optic[…, F]`, the route `everywhere` took before it returned the concrete `Modify`.
  private val varName =
    dev
      .constructive
      .eo
      .generics
      .prism[Expr, Expr.Var]
      .andThen(dev.constructive.eo.optics.Lens[Expr.Var, String](_.name, (_, n) => Expr.Var(n)))

  private val everyVarName = EoPlated.everywhere[Expr].andThen(varName)

  private val everyVarNameGeneric =
    (EoPlated.everywhere[Expr]: optics.Optic[Expr, Expr, Expr, Expr, data.ModifyF])
      .andThen(varName: optics.Optic[Expr, Expr, String, String, data.Affine])

  @Benchmark def eoEverywhereVarName: Expr = everyVarName.modify(_.toUpperCase)(expr)
  @Benchmark def eoEverywhereVarNameGeneric: Expr = everyVarNameGeneric.modify(_.toUpperCase)(expr)
  @Benchmark def visitorTransformExpr: Expr = PlatedTrees.visitTransformExpr(shoutExpr)(expr)

  @Benchmark def eoTransformDeep: Bin = EoPlated.transform(bumpLeaf)(deep)
  @Benchmark def visitorTransformDeep: Bin = PlatedTrees.visitTransformBin(bumpLeaf)(deep)

  // ===== transformM (effectful write, all-Right Either: the effect plumbing's own cost) =====
  //
  // Monocle's `transformM` recurses on the call stack, so — as for `universe` / `transform` — the
  // deep spine compares EO against the hand visitor only.

  val shoutExprM: Expr => Either[String, Expr] = e => Right(shoutExpr(e))
  val bumpLeafM: Bin => Either[String, Bin] = b => Right(bumpLeaf(b))

  @Benchmark def eoTransformMExpr: Either[String, Expr] =
    EoPlated.transformM[Either[String, *], Expr](shoutExprM)(expr)

  @Benchmark def mTransformMExpr: Either[String, Expr] =
    MPlated.transformM[Expr, Either[String, *]](shoutExprM)(expr)

  @Benchmark def visitorTransformMExpr: Either[String, Expr] =
    PlatedTrees.visitTransformMExpr(shoutExprM)(expr)

  @Benchmark def eoTransformMDeep: Either[String, Bin] =
    EoPlated.transformM[Either[String, *], Bin](bumpLeafM)(deep)

  @Benchmark def visitorTransformMDeep: Either[String, Bin] =
    PlatedTrees.visitTransformMBin(bumpLeafM)(deep)

  // ===== transformC (fallible write, nothing refused: the accumulation plumbing's own cost) =====
  //
  // Same rewrites as `transform`: a plain `S => S` is an `S => Conditional[E, S]`, so these rows
  // read against `eoTransform*` (the floor) and `eoTransformM*` (the `Either` alternative).

  @Benchmark def eoTransformCExpr: data.Conditional[String, Expr] =
    EoPlated.transformC[Expr, String](shoutExpr)(expr)

  @Benchmark def eoTransformCDeep: data.Conditional[String, Bin] =
    EoPlated.transformC[Bin, String](bumpLeaf)(deep)
