package dev.constructive.eo
package bench

import fixture.*

/** Cross-carrier `.andThen` composition cost — EO's signature feature (plan 009, Phase 2).
  *
  * Two axes, on the shared [[fixture.Nested]] chain:
  *   - **build** — constructing a depth-N composed optic from its hops (`a.andThen(b).andThen…`).
  *     The result is returned so JMH consumes it; this isolates the per-`andThen` allocation +
  *     `Composer` dispatch cost.
  *   - **reuse** — `.modify` through a pre-built depth-N optic (the steady-state cost once the
  *     optic is a constant).
  *
  * Two carrier shapes:
  *   - **same-carrier** `Lens.andThen(Lens)` (`Tuple2`), depths 3 and 6.
  *   - **cross-carrier** `Lens…andThen(Optional)` — the `Tuple2` Lens chain is lifted into the
  *     `Affine` carrier by an automatic `Morph[Tuple2, Affine]`, no explicit `.morph` at the call
  *     site. This is the composition EO does that a fixed-carrier optic library can't.
  */
class CompositionBench extends JmhDefaults:

  import NestedOptics.{d3, d6, eoFlag, eoN1, eoN2, eoN3, eoN4, eoN5, eoN6, leaf}

  // Leaf Lens on Nested0.value (NestedOptics ships a Getter / Modify for it,
  // but composition needs a full Lens).
  private val leafValue =
    EoLens[Nested0, Int](_.value, (n, v) => n.copy(value = v))

  // Pre-built composed optics for the reuse axis.
  private val lens3 = eoN3.andThen(eoN2).andThen(eoN1).andThen(leafValue)

  private val lens6 =
    eoN6.andThen(eoN5).andThen(eoN4).andThen(eoN3).andThen(eoN2).andThen(eoN1).andThen(leafValue)

  private val opt3 = eoN3.andThen(eoN2).andThen(eoN1).andThen(eoFlag)

  // ---- same-carrier Lens.andThen(Lens) (Tuple2) ---------------------

  @Benchmark def buildLens3: Any =
    eoN3.andThen(eoN2).andThen(eoN1).andThen(leafValue)

  @Benchmark def buildLens6: Any =
    eoN6.andThen(eoN5).andThen(eoN4).andThen(eoN3).andThen(eoN2).andThen(eoN1).andThen(leafValue)

  @Benchmark def reuseLens3: Nested3 = lens3.modify(_ + 1)(d3)
  @Benchmark def reuseLens6: Nested6 = lens6.modify(_ + 1)(d6)

  // Split-combine lenses, the class the `lens` macro derives, and the same chain typed as plain
  // `Optic`s.
  import SplitChain.*

  @Benchmark def splitGet5: Int = split5.get(pairs5)
  @Benchmark def splitModify5: P5 = split5.modify(_ + 1)(pairs5)
  @Benchmark def plainGet5: Int = plain5.get(pairs5)
  @Benchmark def plainModify5: P5 = plain5.modify(_ + 1)(pairs5)
  @Benchmark def buildSplit5: Any = f5.andThen(f4).andThen(f3).andThen(f2).andThen(f1)
  @Benchmark def reuseLensGet6: Int = lens6.get(d6)

  // ---- cross-carrier Lens…andThen(Optional) (Tuple2 → Affine) -------

  @Benchmark def buildLensOptional3: Any =
    eoN3.andThen(eoN2).andThen(eoN1).andThen(eoFlag)

  @Benchmark def reuseLensOptional3: Nested3 = opt3.modify(_.toUpperCase)(d3)

  // ---- depth-1 reference + uncomposed leaf floor --------------------

  private val lens1 = eoN1.andThen(leafValue)

  @Benchmark def buildLens1: Any = eoN1.andThen(leafValue)
  @Benchmark def reuseLens1: Nested1 = lens1.modify(_ + 1)(Nested.Default1)

  // Uncomposed leaf Lens — the floor (no `.andThen` at all).
  @Benchmark def reuseLeaf: Nested0 = leafValue.modify(_ + 1)(leaf)

  // ---- untyped-tree kit shape: field (Optional) ∘ scalar (PickMendPrism) ----
  // `kitFused` is the concrete Optional ∘ PickMendPrism overload; `kitGeneric` the Morph route the
  // kits took before it existed; `kitHand` the hand-written match.
  import KitTree.*
  private val kitFused = name.andThen(str)

  private val kitGeneric =
    (name: optics.Optic[V, V, V, V, data.Affine])
      .andThen(str: optics.Optic[V, V, String, String, Either])

  @Benchmark def kitFusedRead: Option[String] = kitFused.getOption(doc)
  @Benchmark def kitGenericRead: Option[String] = kitGeneric.getOption(doc)
  @Benchmark def kitFusedModify: V = kitFused.modify(_.toUpperCase)(doc)
  @Benchmark def kitGenericModify: V = kitGeneric.modify(_.toUpperCase)(doc)
  @Benchmark def kitHandModify: V = handShout(doc)

  // ---- total lens ∘ fallible module prism (eo-circe's JsonPrism) ----
  // `condPrism` is the prism's own fused `modify`, the floor; `condPrismCarrier` the same prism
  // written through its `to` / `from`, the path any composition takes; `condHand` the hand-written
  // lens around `condPrism`; `condImplied` the `andThen` overload that implies `.conditional`;
  // `condLifted` the explicit `.conditional[E].andThen` (the generic same-carrier `Optic.andThen`).
  import ConditionalEnvelope.*
  private val streetLifted = body.conditional[circe.JsonFailure].andThen(street)
  private val streetImplied = body.andThen(street)
  private val streetCarrier: StreetOptic = street

  @Benchmark def condPrism: data.Conditional[circe.JsonFailure, io.circe.Json] =
    street.modify(_.toUpperCase)(envelope.body)

  @Benchmark def condPrismCarrier: data.Conditional[circe.JsonFailure, io.circe.Json] =
    streetCarrier.modify(_.toUpperCase)(envelope.body)

  @Benchmark def condHand: data.Conditional[circe.JsonFailure, Envelope] =
    data.Conditional.rebuildWith(street.modify(_.toUpperCase)(envelope.body))(envelope.copy(_))

  @Benchmark def condImplied: data.Conditional[circe.JsonFailure, Envelope] =
    streetImplied.modify(_.toUpperCase)(envelope)

  @Benchmark def condLifted: data.Conditional[circe.JsonFailure, Envelope] =
    streetLifted.modify(_.toUpperCase)(envelope)

  // The same pair on a core ConditionalOptional inner (`Optional.conditional`): the overload's
  // fused kernel calls the inner's `modifyAt` directly, the lift goes through the lens's carrier.
  private val valueImplied = eoN1.andThen(nonNegative)
  private val valueLifted = eoN1.conditional[String].andThen(nonNegative)

  @Benchmark def condOptHand: data.Conditional[String, Nested1] =
    data.Conditional.rebuildWith(nonNegative.modify(_ + 1)(Nested.Default1.n))(Nested1(_))

  @Benchmark def condOptImplied: data.Conditional[String, Nested1] =
    valueImplied.modify(_ + 1)(Nested.Default1)

  @Benchmark def condOptLifted: data.Conditional[String, Nested1] =
    valueLifted.modify(_ + 1)(Nested.Default1)

/** Five nested pairs, focused on the innermost first element. */
object SplitChain:
  type P1 = (Int, String)
  type P2 = (P1, String)
  type P3 = (P2, String)
  type P4 = (P3, String)
  type P5 = (P4, String)

  val f1 = EoLens.first[Int, String]
  val f2 = EoLens.first[P1, String]
  val f3 = EoLens.first[P2, String]
  val f4 = EoLens.first[P3, String]
  val f5 = EoLens.first[P4, String]
  val split5 = f5.andThen(f4).andThen(f3).andThen(f2).andThen(f1)

  private type Plain[S, A] = optics.Optic[S, S, A, A, Tuple2]

  val plain5 = (f5: Plain[P5, P4])
    .andThen(f4: Plain[P4, P3])
    .andThen(f3: Plain[P3, P2])
    .andThen(f2: Plain[P2, P1])
    .andThen(f1: Plain[P1, Int])

  val pairs5: P5 = ((((1, "a"), "b"), "c"), "d") -> "e"

/** A minimal untyped tree, shaped like the zio-json / kyo / spark-variant kits' values. */
object KitTree:

  enum V:
    case Obj(fields: Map[String, V])
    case Str(s: String)

  val doc: V = V.Obj(Map("name" -> V.Str("ada"), "role" -> V.Str("eng")))

  val name = dev
    .constructive
    .eo
    .optics
    .Optional[V, V, V, V](
      {
        case v @ V.Obj(fs) => fs.get("name").toRight(v)
        case v             => Left(v)
      },
      {
        case (V.Obj(fs), x) => V.Obj(fs.updated("name", x))
        case (v, _)         => v
      },
    )

  val str = dev
    .constructive
    .eo
    .optics
    .Prism
    .optional[V, String](
      {
        case V.Str(s) => Some(s)
        case _        => None
      },
      V.Str(_),
    )

  def handShout(v: V): V = v match
    case V.Obj(fs) =>
      fs.get("name") match
        case Some(V.Str(s)) => V.Obj(fs.updated("name", V.Str(s.toUpperCase)))
        case _              => v
    case _ => v

/** A document inside a record: the total outer of a fallible chain. */
object ConditionalEnvelope:
  import io.circe.syntax.*
  import DomainCirce.given

  final case class Envelope(body: io.circe.Json)

  val body = EoLens[Envelope, io.circe.Json](_.body, (_, j) => Envelope(j))
  val street = DomainCirce.streetPrism

  type StreetOptic = optics.Optic[
    io.circe.Json,
    data.Conditional[circe.JsonFailure, io.circe.Json],
    String,
    data.Conditional[circe.JsonFailure, String],
    data.Affine,
  ]

  val envelope: Envelope = Envelope(Domain.mkOrder(8).asJson)

  /** `Nested0.value`, refusing a negative write. */
  val nonNegative = optics
    .Optional
    .conditional[Nested0, String, Int](
      n => Right(n.value),
      (n, v) => if v < 0 then data.Conditional.reject(s"negative: $v") else n.copy(value = v),
    )
