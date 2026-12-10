package dev.constructive.eo
package bench

import cats.data.Chain

import generics.plate
import optics.Plated as EoPlated

/** The `Plated.children` / `mapChildren` shapes from issues #169 / #172: a product whose only child
  * position is a `List[S]` field, and one `S` plus a `List[S]` field. `eo*` is the derived plate;
  * `hand*` is the code you'd write without optics.
  */
enum ChildrenExpr:
  case Leaf(n: Int)
  case Many(args: List[ChildrenExpr])
  case Pair(head: ChildrenExpr, tail: List[ChildrenExpr])

object ChildrenExpr:
  given EoPlated[ChildrenExpr] = plate[ChildrenExpr]

/** The holder-record and nested-container children `plate[S]` reaches (#169 / #170), beside an
  * all-direct case: every non-direct case builds its children from per-field parts.
  */
enum NestedExpr:
  case Leaf(n: Int)
  case Node(l: NestedExpr, r: NestedExpr)
  case Call(sel: NestedSel, arg: NestedExpr)
  case Opt(args: Option[List[NestedExpr]])
  case Grid(rows: List[List[NestedExpr]])
  case Chained(xs: Chain[Option[NestedExpr]])

/** A holder record: not a `NestedExpr`, but its fields hold some. */
final case class NestedSel(target: NestedExpr, args: List[NestedExpr])

object NestedExpr:
  given EoPlated[NestedExpr] = plate[NestedExpr]

class PlatedChildrenBench extends JmhDefaults:

  private val two = List[ChildrenExpr](ChildrenExpr.Leaf(1), ChildrenExpr.Leaf(2))
  private val many: ChildrenExpr = ChildrenExpr.Many(two)
  private val pair: ChildrenExpr = ChildrenExpr.Pair(ChildrenExpr.Leaf(0), two)
  private val id: ChildrenExpr => ChildrenExpr = identity
  private val plate = summon[EoPlated[ChildrenExpr]]

  @Benchmark def eoChildrenMany: List[ChildrenExpr] = EoPlated.children(many)

  @Benchmark def handChildrenMany: List[ChildrenExpr] =
    many match
      case ChildrenExpr.Many(args) => args
      case _                       => Nil

  @Benchmark def eoChildrenPair: List[ChildrenExpr] = EoPlated.children(pair)

  @Benchmark def handChildrenPair: List[ChildrenExpr] =
    pair match
      case ChildrenExpr.Pair(head, tail) => head :: tail
      case _                             => Nil

  @Benchmark def eoMapChildrenMany: ChildrenExpr = plate.mapChildren(many, id)

  @Benchmark def handMapChildrenMany: ChildrenExpr =
    many match
      case ChildrenExpr.Many(args) => ChildrenExpr.Many(args.map(id))
      case other                   => other

  // ---- nested containers and holder records ----

  private val nested = summon[EoPlated[NestedExpr]]
  private val (l1, l2) = (NestedExpr.Leaf(1), NestedExpr.Leaf(2))
  private val ls = List[NestedExpr](l1, l2)
  private val node: NestedExpr = NestedExpr.Node(l1, l2)
  private val call: NestedExpr = NestedExpr.Call(NestedSel(l1, ls), l2)

  private val nestedTree: NestedExpr = NestedExpr.Node(
    NestedExpr.Node(call, NestedExpr.Grid(List(ls, ls))),
    NestedExpr.Node(NestedExpr.Opt(Some(ls)), NestedExpr.Chained(Chain(Some(l1), None, Some(l2)))),
  )

  private val bump: NestedExpr => NestedExpr = {
    case NestedExpr.Leaf(n) => NestedExpr.Leaf(n + 1)
    case other              => other
  }

  /** Every node's engine array: the mixed cases join their per-field parts. */
  @Benchmark def eoUniverseNested: Int = EoPlated.universe(nestedTree).size

  /** The derived plate's own traversal (its carrier read and rebuild), on a mixed case. */
  @Benchmark def eoPlateModifyCall: NestedExpr = nested.plate.modify(bump)(call)

  /** The derived plate's own traversal on an all-direct case. */
  @Benchmark def eoPlateModifyNode: NestedExpr = nested.plate.modify(bump)(node)
