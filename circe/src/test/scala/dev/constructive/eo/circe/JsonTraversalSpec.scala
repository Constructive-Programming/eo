package dev.constructive.eo.circe

import io.circe.syntax.*

/** Behaviour spec for [[JsonTraversal]] — the array-walking traversal, whose writes are
  * all-or-nothing `Conditional[JsonFailure, Json]` results.
  *
  * '''2026-04-25 consolidation.''' 19 → 6 named blocks (happy path, empty / missing prefix,
  * per-element failures, place / transfer).
  *
  * '''2026-12 fallible writes (#117).''' The `Ior`-bearing write tier and the `*Unsafe` writes are
  * gone: a strict traversal refuses the whole write with every element's failure, a lenient one
  * skips the elements it cannot focus. Reads (`getAll`) keep their `Ior`.
  */
class JsonTraversalSpec extends JsonSpecBase:

  import JsonSpecFixtures.{Basket, Order}

  private val names = codecPrism[Basket].items.each.name

  /** Build a basket whose items array holds `elems`, then run the per-element name traversal. */
  private def runItemsModify(mode: ConditionalMode, elems: Json*): Conditional[JsonFailure, Json] =
    names.withConditionalMode(mode).modify(_.toUpperCase)(JsonSpecFixtures.basketRoot(elems))

  /** The traversal seen as a plain `Optic`: `modify` then runs the carrier seam (`to` / `from`),
    * not the fused member.
    */
  private def seam(t: JsonTraversal[String]): dev.constructive.eo.optics.Optic[
    Json,
    Conditional[JsonFailure, Json],
    String,
    Conditional[JsonFailure, String],
    dev.constructive.eo.data.MultiFocus[dev.constructive.eo.data.PSVec],
  ] = t

  // covers: modify / transform rewrite every element on the happy path, getAll reads every
  //   element, getAll agrees with getAllUnsafe; the generic Optic seam (to / from) writes the same
  //   document as the fused member modify
  "JsonTraversal happy path: modify + transform + getAll, member ↔ Optic-seam parity" >> {
    val basket = Basket("Alice", Vector(Order("x"), Order("y"), Order("z")))
    val json = basket.asJson

    val expected = basket.copy(items = Vector(Order("X"), Order("Y"), Order("Z"))).asJson
    val correctM = names.modify(_.toUpperCase)(json) === expected
    val parityM = seam(names).modify(_.toUpperCase)(json) === expected

    val basketAB = Basket("Alice", Vector(Order("ab"), Order("cd")))
    val correctT = names.transform(_.mapString(_.reverse))(basketAB.asJson) ===
      basketAB.copy(items = Vector(Order("ba"), Order("dc"))).asJson

    val parityGA = names.getAll(json) === Ior.Right(names.getAllUnsafe(json))
    val correctGA = names.getAllUnsafe(json) === Vector("x", "y", "z")

    correctM.and(parityM).and(correctT).and(parityGA).and(correctGA)
  }

  // covers: empty array — modify returns the input (no elements);
  //   missing prefix — strict modify is a PathMissing(items) rejection, lenient returns the input,
  //   and the generic Optic seam (to / from) agrees in both modes;
  //   getAll surfaces Ior.Left;
  //   non-array prefix — strict modify is a NotAnArray(Field("items")) rejection,
  //   the step in NotAnArray names the last prefix step (terminalOf contract)
  "JsonTraversal empty / missing / non-array prefix: strict rejection, lenient pass-through" >> {
    val emptyJson = Basket("Alice", Vector.empty).asJson
    val emptyOk = names.modify(_.toUpperCase)(emptyJson) === emptyJson

    val stump = Json.obj("owner" -> Json.fromString("Alice"))
    val missing: Conditional[JsonFailure, Json] =
      Conditional.reject(JsonFailure.PathMissing(PathStep.Field("items")))
    val mOk = names.modify(_.toUpperCase)(stump) === missing
    val gaOk = names.getAll(stump).isLeft === true
    val lenient = names.withConditionalMode(ConditionalMode.Lenient)
    val lenientOk = lenient.modify(_.toUpperCase)(stump) === stump
    // the carrier seam misses the prefix the same way in both modes
    val seamOk = (seam(names).modify(_.toUpperCase)(stump) === missing)
      .and(seam(lenient).modify(_.toUpperCase)(stump) === stump)

    // covers: circe/JsonWalk.scala terminalOf must return the last step of the prefix
    // (not the empty sentinel Field("")) when the prefix is non-empty.
    val wrongShape =
      Json.obj("owner" -> Json.fromString("Alice"), "items" -> Json.fromString("oops"))
    val naOk = names.modify(_.toUpperCase)(wrongShape) ===
      Conditional.reject(JsonFailure.NotAnArray(PathStep.Field("items")))

    emptyOk.and(mOk).and(gaOk).and(lenientOk).and(seamOk).and(naOk)
  }

  // covers: one bad element — strict refuses the whole write with that element's failure (no
  //   partial document), lenient rewrites the good elements and keeps the bad one; an
  //   undecodable element refuses modify and place in either mode and is overwritten by create;
  //   getAll on the same input yields Ior.Both with the surviving Vector + chain-of-one;
  //   several bad elements (NotAnObject + PathMissing(name)) — the strict rejection carries both
  //   in element order; refusals from the caller's function are collected the same way in either
  //   mode
  "JsonTraversal per-element failures: all-or-nothing strict, skip lenient, refusals collected" >> {
    val malformed = Json.fromString("oops")
    val elems = Seq(Order("x").asJson, malformed, Order("z").asJson)
    val strictOk = runItemsModify(ConditionalMode.Strict, elems*) ===
      Conditional.reject(JsonFailure.NotAnObject(PathStep.Field("name")))
    val lenientOk = runItemsModify(ConditionalMode.Lenient, elems*) ===
      JsonSpecFixtures.basketRoot(Vector(Order("X").asJson, malformed, Order("Z").asJson))

    val root = JsonSpecFixtures.basketRoot(elems)
    val gaOk = names.getAll(root) match
      case Ior.Both(chain, vs) =>
        (vs === Vector("x", "z"))
          .and(chain === Chain.one(JsonFailure.NotAnObject(PathStep.Field("name"))))
      case other => ko(s"expected Ior.Both, got $other")

    val multi = runItemsModify(
      ConditionalMode.Strict,
      Json.fromString("oops"), // not an object
      Json.obj(), // object missing "name"
      Order("z").asJson, // succeeds
    )
    val multiOk = multi.toEither.left.map(_.toChain.toList) === Left(
      List(
        JsonFailure.NotAnObject(PathStep.Field("name")),
        JsonFailure.PathMissing(PathStep.Field("name")),
      )
    )

    val veto = JsonFailure.PathMissing(PathStep.Field("veto"))
    val refusing: String => Conditional[JsonFailure, String] =
      s => if s == "x" || s == "z" then Conditional.reject(veto) else s.toUpperCase
    val basket = Basket("Alice", Vector(Order("x"), Order("y"), Order("z"))).asJson
    val refusedOk = Seq(ConditionalMode.Strict, ConditionalMode.Lenient).map { mode =>
      names
        .withConditionalMode(mode)
        .modify(refusing)(basket)
        .toEither
        .left
        .map(_.toChain.toList) ===
        Left(List(veto, veto))
    }

    // An element whose name does not decode (`"name": 1`) is a read failure, not a missing focus:
    // modify and place refuse it in either mode, create overwrites it.
    val corrupt = Json.obj("name" -> Json.fromInt(1))
    val withCorrupt = JsonSpecFixtures.basketRoot(Seq(Order("x").asJson, corrupt))
    val unreadableOk = ConditionalMode.values.toSeq.map { mode =>
      val t = names.withConditionalMode(mode)
      val refused = List(t.modify(_.toUpperCase)(withCorrupt), t.place("w")(withCorrupt)).map(
        _.toEither.left.toOption.map(_.toChain.toList) must beLike {
          case Some(List(_: JsonFailure.DecodeFailed)) => ok
        }
      )
      refused
        .reduce(_ and _)
        .and(
          t.create("w")(withCorrupt) ===
            JsonSpecFixtures.basketRoot(Seq(Order("w").asJson, Order("w").asJson))
        )
    }

    strictOk
      .and(lenientOk)
      .and(gaOk)
      .and(multiOk)
      .and(refusedOk.reduce(_ and _))
      .and(unreadableOk.reduce(_ and _))
  }

  // covers: place overwrites every element's focused field with a constant, transfer lifts C => A
  //   into an element broadcaster, place on a missing prefix is a strict rejection
  "place / transfer + missing prefix" >> {
    val basket = Basket("Alice", Vector(Order("x"), Order("y")))
    val json = basket.asJson

    val placeOk =
      names.place("Z")(json) === basket.copy(items = Vector(Order("Z"), Order("Z"))).asJson

    val upcase: String => String = _.toUpperCase
    val transferOk = names.transfer(upcase)(json)("zzz") ===
      basket.copy(items = Vector(Order("ZZZ"), Order("ZZZ"))).asJson

    val stump = Json.obj("owner" -> Json.fromString("Alice"))
    val placeMissing = names.place("Z")(stump).isRejected === true

    placeOk.and(transferOk).and(placeMissing)
  }

// Order / Basket come from JsonSpecFixtures.
