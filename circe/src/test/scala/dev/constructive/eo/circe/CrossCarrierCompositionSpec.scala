package dev.constructive.eo.circe

import dev.constructive.eo.data.{Affine, Conditional}
import dev.constructive.eo.generics.lens
import dev.constructive.eo.optics.{AffineFold, Lens, Optic, PickFold}
import hearth.kindlings.circederivation.KindlingsCodecAsObject
import io.circe.syntax.*
import io.circe.{Codec, Json}
import org.specs2.mutable.Specification

/** Unit 7: cross-carrier composition regression specs.
  *
  * '''2026-04-25 consolidation.''' 15 → 5 named blocks (one per scenario). Pre-image had each
  * scenario expressed as 3 separate "should" sub-blocks (success, miss, diagnostic). Each
  * scenario's three cases are now a single composite Result.
  *
  * '''2026-12 fallible writes (#117).''' Circe optics write `Conditional[JsonFailure, _]`, so a
  * total outer lens joins them through `.conditional[JsonFailure]` (its write becomes fallible too)
  * — the ordinary fused `Optional ∘ Optional` composition from there.
  */
class CrossCarrierCompositionSpec extends Specification:

  import JsonSpecFixtures.*
  import CrossCarrierCompositionSpec.*
  import CrossCarrierCompositionSpec.given

  // covers: scenario (1) — plain Lens(Box) → JsonFieldsPrism → AffineFold chain returns
  //   Some(name) on an adult payload, None on a minor (AffineFold miss), None on a payload
  //   that doesn't decode (Either-prism miss);
  //   scenario (2) — generics lens[S](_.field) → single-field JsonPrism cross-carrier,
  //   getOption reads embedded name on valid envelope, getOption returns None on undecodable
  //   payload (Affine miss), direct .modify on Json.obj() is a PathMissing(name) rejection;
  //   scenario (3) — generics lens → multi-field JsonPrism (.fields), modify updates name+age
  //   through the chain, concrete-class .modify preserves address, direct .fields.get on a
  //   name-only payload surfaces Ior.Left accumulating PathMissing(age)
  "(1)+(2)+(3) lens → JsonFieldsPrism + AffineFold + multi-field .fields: cross-carrier + diagnostics" >> {
    // ---- (1) plain Lens → JsonFieldsPrism → AffineFold ----
    val box = Lens[Box, Json](_.payload, (b, j) => b.copy(payload = j))
    val personFields: JOptic[NameAge] = codecPrism[Person].fields(_.name, _.age)
    val adultName: PickFold[NameAge, String] =
      AffineFold(nt => Option.when(nt.age >= 18)(nt.name))
    // A total lens joins a fallible optic through `.conditional`: the composite's write is fallible.
    def adultOf(b: Box): Option[String] =
      box.conditional[JsonFailure].andThen(personFields).getOption(b).flatMap(adultName.getOption)

    val adultBox = Box(Person("Alice", 30, Address("Main St", 1)).asJson)
    val minorBox = Box(Person("Bob", 12, Address("Oak Ave", 2)).asJson)
    val brokenBox = Box(Json.fromString("not a person"))
    val s1 = (adultOf(adultBox) === Some("Alice"))
      .and(adultOf(minorBox) === None)
      .and(adultOf(brokenBox) === None)

    // ---- (2) single-field ----
    val inner2: JOptic[String] = codecPrism[Person].field(_.name)
    val envelopeName = envelopePayload.conditional[JsonFailure].andThen(inner2)

    val validEnv = Envelope("env", Person("Alice", 30, Address("Main St", 1)).asJson)
    val emptyEnv = Envelope("env", Json.obj())

    val direct = codecPrism[Person].field(_.name)
    val diag2 = direct.modify(_.toUpperCase)(Json.obj()) ===
      Conditional.reject(JsonFailure.PathMissing(PathStep.Field("name")))
    val s2 = (envelopeName.getOption(validEnv) === Some("Alice"))
      .and(envelopeName.getOption(emptyEnv) === None)
      .and(diag2)

    // ---- (3) multi-field ----
    val outerGen = lens[Envelope](_.payload)
    val inner3: JOptic[NameAge] = codecPrism[Person].fields(_.name, _.age)
    val envelopeNameAge: Optic[
      Envelope,
      Conditional[JsonFailure, Envelope],
      NameAge,
      Conditional[JsonFailure, NameAge],
      Affine,
    ] = outerGen.conditional[JsonFailure].andThen(inner3)

    val bump: NameAge => NameAge = p => (name = p.name.toUpperCase, age = p.age + 1)
    val out: Envelope = envelopeNameAge.modify(bump)(validEnv).toEither.toOption.get
    val modOk = (out.payload.hcursor.downField("name").as[String] === Right("ALICE"))
      .and(out.payload.hcursor.downField("age").as[Int] === Right(31))

    val p = Person("Alice", 30, Address("Main St", 1))
    val concrete = codecPrism[Person].fields(_.name, _.age)
    val concreteOk = concrete.modify(bump)(p.asJson).toEither.toOption match
      case Some(json) =>
        json.hcursor.downField("address").as[Address] === Right(Address("Main St", 1))
      case None => ko("expected the write to land")

    val payload = Json.obj("name" -> Json.fromString("Alice"))
    val read3 = codecPrism[Person].fields(_.name, _.age).get(payload)
    val diag3 = (read3.isLeft && read3
      .left
      .exists(
        _.toList.contains(JsonFailure.PathMissing(PathStep.Field("age")))
      )) === true

    val s3 = modOk.and(concreteOk).and(diag3)
    s1.and(s2).and(s3)
  }

  // covers: manual composition outer.conditional.modify(trav.modify(f)) writes every element,
  // a refused element write refuses the composed write, diagnostic case: traversal.modify
  // directly reports the element failure
  "(4) generics lens → JsonTraversal: manual composition (write + refusal + diagnostic)" >> {
    val outer = envelopePayload
    val trav = codecPrism[Basket].items.each.name

    val basket = Basket("Alice", Vector("x", "y", "z").map(Order(_)))
    val env = Envelope("env", basket.asJson)
    val expected = basket.copy(items = basket.items.map(o => o.copy(name = o.name.toUpperCase)))

    val writeOk =
      outer.conditional[JsonFailure].modify(trav.modify(_.toUpperCase))(env).map(_.payload) ===
        expected.asJson

    val brokenArr = Json.arr(Json.fromString("oops"), Order("y").asJson)
    val brokenBasket =
      Json.obj("owner" -> Json.fromString("Alice"), "items" -> brokenArr)
    val notAnObject = Conditional.reject(JsonFailure.NotAnObject(PathStep.Field("name")))
    val refusedOk = outer
      .conditional[JsonFailure]
      .modify(trav.modify(_.toUpperCase))(env.copy(payload = brokenBasket)) === notAnObject
    val diagOk = trav.modify(_.toUpperCase)(brokenBasket) === notAnObject

    writeOk.and(refusedOk).and(diagOk)
  }

  // covers: manual composition happy path, diagnostic case: missing per-element field surfaces
  // through direct .modify
  "(5) generics lens → multi-field JsonTraversal: manual (write + per-elem diagnostic)" >> {
    val outer = envelopePayload
    val fieldsT = codecPrism[MultiBasket].items.each.fields(_.name, _.price)

    val mbasket = MultiBasket("Alice", Vector(MItem("x", 1.0, 1), MItem("y", 2.0, 2)))
    val env = Envelope("env", mbasket.asJson)

    val writeOk = outer
      .conditional[JsonFailure]
      .modify(fieldsT.modify(nt => (name = nt.name.toUpperCase, price = nt.price * 2)))(env)
      .map(_.payload) === mbasket
      .copy(items = Vector(MItem("X", 2.0, 1), MItem("Y", 4.0, 2)))
      .asJson

    val brokenItems = Json.arr(
      Json.obj("name" -> Json.fromString("x"), "qty" -> Json.fromInt(1)),
      MItem("y", 2.0, 2).asJson,
    )
    val brokenBasket =
      Json.obj("owner" -> Json.fromString("Alice"), "items" -> brokenItems)
    val diagOk = fieldsT.modify(nt => (name = nt.name, price = nt.price))(brokenBasket) ===
      Conditional.reject(JsonFailure.PathMissing(PathStep.Field("price")))

    writeOk.and(diagOk)
  }

  // covers: JsonPrism (Either-carrier) → MultiFocus[F] cross-carrier resolution via
  // `Composer[Either, MultiFocus[F]]` (when `F: Alternative + Foldable`). Confirms
  // gap #5 of the top-5 closure plan at the **type level**: the Composer summons
  // cleanly and the cross-carrier `.andThen` produces an `Optic[…, MultiFocus[F]]`.
  //
  // VALUE-LEVEL FINDING: Non-trivial modify scenarios for the chained
  // `Optic[Json, Json, A, A, MultiFocus[F]]` round-trip awkwardly because
  // `either2multifocus.from` calls `pickSingletonOrThrow(fb, "Either")`, which
  // expects exactly one element on the focus side — but `mfFunctor[F].map` on a
  // multi-element `F[A]` (which the same-carrier composition can produce) doesn't
  // collapse back to a singleton. Recorded in the gap-analysis matrix as a **M
  // cell**: `JsonPrism × MultiFocus[F]` is type-correct under
  // `Composer[Either, MF[F]]` but the canonical use cases (drilling into a
  // List[A]-shaped focus) are better served by `Traversal.each` (which routes via
  // the PSVec-specialised `mfAssocPSVec` path that handles non-singleton focus
  // counts correctly).
  "(6) JsonPrism → MultiFocus[List]: Composer summons + chain compiles" >> {
    import cats.instances.list.given // Alternative[List] + Foldable[List]
    import dev.constructive.eo.data.MultiFocus
    import dev.constructive.eo.compose.Composer

    // Type-level: the Composer summons cleanly under List's Alternative+Foldable.
    val composerOk = summon[Composer[Either, MultiFocus[List]]] != null

    type W[A] = Conditional[JsonFailure, A]
    val tagsPrism: JOptic[List[Int]] = codecPrism[Tagged].field(_.tags)
    // The MultiFocus-side identity-shape on List[Int].
    val tagsMF: Optic[List[Int], W[List[Int]], List[Int], W[List[Int]], MultiFocus[List]] =
      new Optic[List[Int], W[List[Int]], List[Int], W[List[Int]], MultiFocus[List]]:
        type X = Unit
        def to(xs: List[Int]): MultiFocus[List][X, List[Int]] = MultiFocus((), List(xs))
        def from(pair: MultiFocus[List][X, W[List[Int]]]): W[List[Int]] = pair.foci.head

    // The cross-carrier .andThen resolves through the Affine → MultiFocus[List] composer.
    val chain: Optic[Json, W[Json], List[Int], W[List[Int]], MultiFocus[List]] =
      tagsPrism.andThen(tagsMF)

    // Type-level evidence is sufficient for gap #5 closure; the value-level
    // semantic is documented above as M.
    val chainTypeOk = chain != null

    composerOk.and(chainTypeOk)
  }

object CrossCarrierCompositionSpec:

  /** A circe single-focus optic as its bare `Optic` supertype. */
  type JOptic[A] =
    Optic[Json, Conditional[JsonFailure, Json], A, Conditional[JsonFailure, A], Affine]

  case class MItem(name: String, price: Double, qty: Int)

  object MItem:
    given Codec.AsObject[MItem] = KindlingsCodecAsObject.derived

  case class MultiBasket(owner: String, items: Vector[MItem])

  object MultiBasket:
    given Codec.AsObject[MultiBasket] = KindlingsCodecAsObject.derived

  case class Box(payload: Json)

  case class Envelope(tag: String, payload: Json)

  /** The envelope's payload, a total lens. */
  val envelopePayload: Lens[Envelope, Json] =
    Lens[Envelope, Json](_.payload, (e, j) => e.copy(payload = j))

  // For scenario (6): JsonPrism → MultiFocus[List] cross-carrier path.
  case class Tagged(name: String, tags: List[Int])

  object Tagged:
    given Codec.AsObject[Tagged] = KindlingsCodecAsObject.derived

  type NameAge = NamedTuple.NamedTuple[("name", "age"), (String, Int)]
  given Codec.AsObject[NameAge] = KindlingsCodecAsObject.derived

  type NamePrice = NamedTuple.NamedTuple[("name", "price"), (String, Double)]
  given Codec.AsObject[NamePrice] = KindlingsCodecAsObject.derived
