package dev.constructive.eo.circe

import cats.data.Ior
import dev.constructive.eo.data.{Conditional, ConditionalMode}
import dev.constructive.eo.laws.ConditionalTraversalLaws
import dev.constructive.eo.laws.discipline.{ConditionalTraversalTests, ConditionalWriteTests}
import io.circe.Json
import io.circe.syntax.*
import org.scalacheck.Prop.forAll
import org.scalacheck.{Arbitrary, Cogen, Gen}

/** Behaviour spec for [[JsonPrism]] — the cursor-backed fallible optic from `Json` to a native
  * type, with field-drilling sugar — plus the fallible-write laws on circe optics, in both
  * [[ConditionalMode]]s. Runs on every platform.
  *
  * '''2026-04-25 consolidation.''' Each property below subsumes a matched pair of hand-written
  * scenarios.
  *
  * '''2026-12 fallible writes (#117).''' The pairs are now strict ↔ lenient instead of default-Ior
  * ↔ `*Unsafe`: on a hit both modes write the same document; on a miss strict refuses with the
  * walk's reason and lenient returns the input.
  */
class JsonPrismSuite extends munit.DisciplineSuite:

  import JsonSpecFixtures.*
  import JsonPrismFixtures.{*, given}

  private def reject(f: JsonFailure): Conditional[JsonFailure, Json] = Conditional.reject(f)

  // ---- Laws: ConditionalWrite on prisms (both modes), ConditionalTraversal -----------------------

  locally {
    // Person documents, plus documents the `name` / `fields` prisms miss (missing key, wrong
    // shape, undecodable), so both the hit and the miss laws bite.
    given Arbitrary[Json] = Arbitrary(
      Gen.oneOf(
        Arbitrary.arbitrary[Person].map(_.asJson),
        Arbitrary.arbitrary[Person].map(_.asJson),
        Gen.const(Json.obj("age" -> Json.fromInt(3))),
        Gen.const(Json.fromString("not a person")),
        Gen.const(Json.obj("name" -> Json.fromInt(1), "age" -> Json.fromInt(2))),
      )
    )

    given Arbitrary[NameAge] = Arbitrary(
      Arbitrary.arbitrary[Person].map(p => (name = p.name, age = p.age): NameAge)
    )
    given Cogen[NameAge] = Cogen[(String, Int)].contramap(nt => (nt.name, nt.age))

    for m <- ConditionalMode.values do
      checkAll(
        s"ConditionalWrite — codecPrism[Person].field(_.name) ($m)",
        new ConditionalWriteTests[Json, JsonFailure, String]:
          val laws = fallibleLaws(codecPrism[Person](m).field(_.name), m)
        .fallibleWrite,
      )
      checkAll(
        s"ConditionalWrite — codecPrism[Person].fields(_.name, _.age) ($m)",
        new ConditionalWriteTests[Json, JsonFailure, NameAge]:
          val laws = fallibleLaws(codecPrism[Person](m).fields(_.name, _.age), m)
        .fallibleWrite,
      )
  }

  locally {
    given Arbitrary[Json] = Arbitrary(boxJson)
    for m <- ConditionalMode.values do
      checkAll(
        s"ConditionalWrite — lossy codec, codecPrism[Box].field(_.ten) ($m)",
        new ConditionalWriteTests[Json, JsonFailure, Ten]:
          val laws = fallibleLaws(codecPrism[Box](m).field(_.ten), m)
        .fallibleWrite,
      )
      checkAll(
        s"ConditionalWrite — asymmetric codec, codecPrism[Box].field(_.pos) ($m)",
        new ConditionalWriteTests[Json, JsonFailure, Pos]:
          val laws = fallibleLaws(codecPrism[Box](m).field(_.pos), m)
        .fallibleWrite,
      )
  }

  locally {
    // Items are mostly orders, sometimes one without a name (a miss) or with a name that does not
    // decode (a read failure: every write refuses it, in both modes).
    val item: Gen[Json] = Gen.frequency(
      8 -> Gen.alphaStr.map(s => Order(s.take(6)).asJson),
      1 -> Gen.const(Json.obj()),
      1 -> Gen.const(Json.obj("name" -> Json.fromInt(1))),
    )
    given Arbitrary[Json] = Arbitrary(
      Gen
        .listOf(item)
        .map(is => Basket("o", Vector.empty).asJson.mapObject(_.add("items", Json.fromValues(is))))
    )
    for m <- ConditionalMode.values do
      val each = codecPrism[Basket](m).items.each.name
      // The oracle for the elements' own refusals reads each element with the element prism: a
      // name that does not decode in either mode, a missing one when strict.
      val nameP = codecPrism[Order](m).name
      // Twice: through the fused member write callers run, and through the carrier seam
      // (`to` / `from`) that capability consumers and compositions run.
      for member <- List(true, false) do
        checkAll(
          s"ConditionalTraversal — codecPrism[Basket].items.each.name ($m, " +
            (if member then "member write)" else "carrier seam)"),
          new ConditionalTraversalTests[Json, JsonFailure, String]:
            val laws = new ConditionalTraversalLaws[Json, JsonFailure, String]:
              val traversal = each
              override def write(f: String => Conditional[JsonFailure, String])(s: Json) =
                if member then each.modify(f)(s) else super.write(f)(s)
              override def elementRefusals(s: Json) = Some(
                s.hcursor
                  .downField("items")
                  .values
                  .toList
                  .flatten
                  .flatMap(elem =>
                    nameP.get(elem).left.toList.flatMap(_.toList).filter { f =>
                      m == ConditionalMode.Strict || f.isInstanceOf[JsonFailure.DecodeFailed]
                    }
                  )
              )
          .fallibleTraversal,
        )
  }

  // ---- Root-level codecPrism[S] -------------------------------------

  // covers: codecPrism[S] modify round-trips on the happy path (strict ↔ lenient agree),
  //   a decode failure (a focus that does not read) is a DecodeFailed rejection for modify AND
  //   place in BOTH modes, create overwrites it in both, decode failure surfaces Ior.Left on get
  property(
    "codecPrism[S]: modify happy round-trip + read failure refuses (both modes), create writes"
  )(
    forAll { (p: Person) =>
      val json = p.asJson
      val f = (q: Person) => q.copy(name = q.name.toUpperCase)
      val expected = f(p).asJson
      val happyOk = codecPrism[Person].modify(f)(json) == expected &&
        codecPrism[Person](ConditionalMode.Lenient).modify(f)(json) == expected

      val notAPerson = Json.fromString("not a person")
      def decodeFailed(w: Conditional[JsonFailure, Json]) =
        w.toEither.left.toOption.map(_.toChain.toList) match
          case Some(List(_: JsonFailure.DecodeFailed)) => true
          case _                                       => false
      val refusedOk = ConditionalMode.values.forall { m =>
        val prism = codecPrism[Person](m)
        decodeFailed(prism.modify(identity[Person])(notAPerson)) &&
        decodeFailed(prism.place(p)(notAPerson))
      }
      val createOk =
        ConditionalMode.values.forall(m => codecPrism[Person](m).create(p)(notAPerson) == json)
      val getBad = codecPrism[Person].get(notAPerson).isLeft

      happyOk && refusedOk && createOk && getBad
    }
  )

  // covers: the lenient decode-failure bug (#117) — a focus that is there but does not decode
  //   (`"pos": "neg"`) is a read failure, not a missing focus: modify and place refuse with
  //   DecodeFailed in BOTH modes (modify used to pass the document through silently under
  //   Lenient), create overwrites it and equals raw.replace of the encoding, and a navigation
  //   miss still follows the mode — for create too
  test("a focus that does not decode: modify and place refuse in both modes, create overwrites") {
    val corrupt = Json.obj("ten" -> Json.fromInt(10), "pos" -> Json.fromString("neg"))
    val fixed: Conditional[JsonFailure, Json] =
      Json.obj("ten" -> Json.fromInt(10), "pos" -> Json.fromInt(3))
    for m <- ConditionalMode.values do
      val pos = codecPrism[Box](m).field(_.pos)
      for refused <- List(pos.modify(p => Pos(p.v + 1))(corrupt), pos.place(Pos(3))(corrupt)) do
        refused.toEither.left.map(_.toChain.toList) match
          case Left(List(_: JsonFailure.DecodeFailed)) => ()
          case other => fail(s"$m: expected DecodeFailed, got $other")
      assertEquals(pos.place(Pos(3))(corrupt), pos.replace(Pos(3))(corrupt))
      assertEquals(pos.create(Pos(3))(corrupt), fixed)
      assertEquals(pos.raw.replace(Json.fromInt(3))(corrupt), fixed)
      assertEquals(pos.getOptionUnsafe(corrupt), None)
    val missing = Json.obj("ten" -> Json.fromInt(10))
    val lenient = codecPrism[Box](ConditionalMode.Lenient).field(_.pos)
    assertEquals(lenient.modify(identity)(missing), missing)
    assertEquals(lenient.create(Pos(3))(missing), missing)
    assert(codecPrism[Box].field(_.pos).create(Pos(3))(missing).isRejected)
  }

  // ---- One-level drill (.field) -------------------------------------

  // covers: field(_.name) modify / transform on happy input, modify leaves every other field
  //   byte-identical (age + address), get returns Ior.Right(decoded focus), getOptionUnsafe
  //   returns Some(decoded focus); a refusal from f is the result as is;
  //   field(_.name) on a missing-path Json: get returns Ior.Left(chain-of-one PathMissing),
  //   getOptionUnsafe returns None, strict modify is the PathMissing rejection, lenient modify
  //   returns the input unchanged
  property(
    "field(_.name): modify/transform/get + sibling preservation + refusal + missing-path modes"
  )(forAll { (p: Person) =>
    val nameL = codecPrism[Person].field(_.name)
    val json = p.asJson
    val mFn: String => String = _ + "-x"
    val tFn: Json => Json = _.mapString(_.reverse)

    val out = nameL.modify(mFn)(json)
    val correctModify = out == p.copy(name = p.name + "-x").asJson
    val correctTransform = nameL.transform(tFn)(json) == p.copy(name = p.name.reverse).asJson
    val getOk = nameL.get(json) == Ior.Right(p.name)
    val unsafeGetOk = nameL.getOptionUnsafe(json) == Some(p.name)

    val siblingsOk = out.toOption.exists { o =>
      o.hcursor.downField("age").as[Int] == Right(p.age) &&
      o.hcursor.downField("address").as[Address] == Right(p.address)
    }

    val veto = JsonFailure.PathMissing(PathStep.Field("veto"))
    val refusedOk = nameL.modify(_ => Conditional.reject(veto))(json) == reject(veto)

    // ---- Missing-path branch ----
    val missing = Json.obj("age" -> Json.fromInt(30))
    val pm = JsonFailure.PathMissing(PathStep.Field("name"))
    val missGetOk = nameL.get(missing) == Ior.Left(cats.data.Chain.one(pm))
    val missModOk = nameL.modify(_.toUpperCase)(missing) == reject(pm)
    val lenientMissOk =
      nameL.withConditionalMode(ConditionalMode.Lenient).modify(_.toUpperCase)(missing) == missing

    correctModify && correctTransform && getOk && unsafeGetOk && siblingsOk && refusedOk &&
    missGetOk && missModOk && lenientMissOk && nameL.getOptionUnsafe(missing) == None
  })

  // ---- Two-level drill ---------------------------------------------

  // covers: nested drill (.field(_.address).field(_.street)) modify without touching siblings,
  //   getOptionUnsafe through nested drill returns Some(decoded leaf),
  //   strict missing-path drill is the PathMissing(address) rejection, lenient returns the input
  property("field(_.address).field(_.street): nested drill happy + missing-path modes")(
    forAll { (p: Person) =>
      val streetL = codecPrism[Person].field(_.address).field(_.street)
      val json = p.asJson
      val expected =
        p.copy(address = p.address.copy(street = p.address.street.toUpperCase)).asJson
      val happyOk = streetL.modify(_.toUpperCase)(json) == expected
      val getOk = streetL.getOptionUnsafe(json) == Some(p.address.street)

      val stump = Json.obj("name" -> Json.fromString("Alice"))
      val strictMissOk = streetL.modify(_.toUpperCase)(stump) ==
        reject(JsonFailure.PathMissing(PathStep.Field("address")))
      val lenientMissOk =
        streetL.withConditionalMode(ConditionalMode.Lenient).modify(_.toUpperCase)(stump) == stump

      happyOk && getOk && strictMissOk && lenientMissOk
    }
  )

  test("at(i) on Vector focus: index modify + sibling preservation + mode inherited") {
    val orders = Vector(Order("A"), Order("B"), Order("C"))
    val json = orders.asJson
    val outAt1 = codecPrism[Vector[Order]].at(1).name.modify(_.toUpperCase)(json)
    assertEquals(outAt1, Vector(Order("A"), Order("B".toUpperCase), Order("C")).asJson)
    val outAt2 = codecPrism[Vector[Order]].at(2).name.modify(_ + "-x")(json)
    assertEquals(outAt2, Vector(Order("A"), Order("B"), Order("C-x")).asJson)
    val basket = Basket(owner = "Alice", items = Vector(Order("X"), Order("Y")))
    val outNested = codecPrism[Basket].items.at(0).name.modify(_.toUpperCase)(basket.asJson)
    assertEquals(
      outNested,
      basket.copy(items = Vector(Order("X".toUpperCase), Order("Y"))).asJson,
    )
    assertEquals(codecPrism[Basket].items.at(1).getOptionUnsafe(basket.asJson), Some(Order("Y")))
    // The mode chosen at the root reaches every derived optic.
    val lenientAt = codecPrism[Basket](ConditionalMode.Lenient).items.at(5).name
    assertEquals(lenientAt.conditionalMode, ConditionalMode.Lenient)
    assertEquals(lenientAt.modify(_.toUpperCase)(basket.asJson), basket.asJson)
  }

  // ---- .each surface ----
  // covers: .each modify applies to every element, transform applies to each raw Json leaf,
  //   getAllUnsafe collects every focus, modify on empty array no-op, modify on missing prefix
  //   is a strict rejection and a lenient pass-through, top-level Vector modify applies to every
  //   element of a root-level array
  test(".each surface: modify / transform / getAll / empty / missing prefix / root array") {
    val basket3way = Basket(owner = "Alice", items = Vector(Order("x"), Order("y"), Order("z")))
    assertEquals(
      codecPrism[Basket].items.each.name.modify(_.toUpperCase)(basket3way.asJson),
      basket3way.copy(items = Vector(Order("X"), Order("Y"), Order("Z"))).asJson,
    )
    val basket2 = Basket(owner = "Alice", items = Vector(Order("ab"), Order("cd")))
    assertEquals(
      codecPrism[Basket].items.each.name.transform(_.mapString(_.reverse))(basket2.asJson),
      basket2.copy(items = Vector(Order("ba"), Order("dc"))).asJson,
    )
    assertEquals(
      codecPrism[Basket].items.each.name.getAllUnsafe(basket2.asJson),
      Vector("ab", "cd"),
    )
    val emptyB = Basket(owner = "Alice", items = Vector.empty)
    assertEquals(
      codecPrism[Basket].items.each.name.modify(_.toUpperCase)(emptyB.asJson),
      emptyB.asJson,
    )
    val stump = Json.obj("owner" -> Json.fromString("Alice"))
    assertEquals(
      codecPrism[Basket].items.each.name.modify(_.toUpperCase)(stump),
      reject(JsonFailure.PathMissing(PathStep.Field("items"))),
    )
    assertEquals(
      codecPrism[Basket](ConditionalMode.Lenient).items.each.name.modify(_.toUpperCase)(stump),
      stump,
    )
    val rootArr = Vector(Order("a"), Order("b"))
    assertEquals(
      codecPrism[Vector[Order]].each.name.modify(_.toUpperCase)(rootArr.asJson),
      Vector(Order("A"), Order("B")).asJson,
    )
  }

  // ---- Place / transfer ---------------------------------------------

  // covers: place overwrites the focused field, transfer lifts a C => A into a focus-replacer;
  //   selectDynamic sugar `codecPrism[Person].address.street` behaves identically to
  //   .field(_.address).field(_.street) (parity on modify / getOptionUnsafe / place),
  //   single-level selectDynamic sugar `codecPrism[Person].name` matches .field(_.name)
  property("place / transfer drilled JsonPrism + selectDynamic sugar parity")(forAll {
    (p: Person) =>
      val streetL = codecPrism[Person].field(_.address).field(_.street)
      val json = p.asJson
      val broadway = p.copy(address = p.address.copy(street = "Broadway")).asJson

      val placeOk = streetL.place("Broadway")(json) == broadway
      val upcase: String => String = _.toUpperCase
      val transferOk = streetL.transfer(upcase)(json)("main ave") ==
        p.copy(address = p.address.copy(street = "MAIN AVE")).asJson

      val sugared = codecPrism[Person].address.street
      val parityModify = sugared.modify(upcase)(json) == streetL.modify(upcase)(json)
      val singleSugar =
        codecPrism[Person].name.modify(upcase)(json) == p.copy(name = p.name.toUpperCase).asJson
      val sugarGet = sugared.getOptionUnsafe(json) == Some(p.address.street)
      val sugarPlace = sugared.place("Broadway")(json) == broadway

      placeOk && transferOk && parityModify && singleSugar && sugarGet && sugarPlace
  })

  // ---- Multi-field focus (.fields) ---------------------------------

  // covers: .fields(_.name, _.age) modify round-trips two focused fields atomically,
  //   non-focused fields (address) preserved byte-identical,
  //   get returns NamedTuple in selector order, getOptionUnsafe returns Some(NT),
  //   place overwrites all selected fields atomically;
  //   missing-one-field get returns Ior.Left(chain-of-one PathMissing),
  //   missing-both-fields get returns Ior.Left(chain-of-two PathMissings) and the strict modify
  //   rejects with both, the lenient modify returns the input — atomicity preserved;
  //   selector-order != declaration-order — NT slots in selector order;
  //   full-cover stays a JsonFieldsPrism, never collapses to a JsonIso (D1 invariant)
  property(
    ".fields(_.name, _.age): modify+place + missing PathMissing + selector-order + full-cover D1"
  )(forAll { (p: Person) =>
    val nameAgeL = codecPrism[Person].fields(_.name, _.age)
    val json = p.asJson
    val newP = p.copy(name = p.name + "-x", age = p.age + 1)

    val out = nameAgeL.modify(nt => (name = nt.name + "-x", age = nt.age + 1))(json)
    val modifyOk = out == newP.asJson
    val addrPreserved =
      out.toOption.exists(_.hcursor.downField("address").as[Address] == Right(p.address))

    val getOk = nameAgeL.get(json).toOption.exists(nt => nt.name == p.name && nt.age == p.age)
    val unsafeGetOk =
      nameAgeL.getOptionUnsafe(json).exists(nt => nt.name == p.name && nt.age == p.age)

    val newNt: NameAge = (name = "Carol", age = 55)
    val placeOk = nameAgeL.place(newNt)(json) == p.copy(name = "Carol", age = 55).asJson

    // ---- Failure paths (constants — not parametric) ----
    val ageMissing = JsonFailure.PathMissing(PathStep.Field("age"))
    val nameMissing = JsonFailure.PathMissing(PathStep.Field("name"))
    val missingAge = Json.obj("name" -> Json.fromString("Alice"))
    val missingOneOk = nameAgeL.get(missingAge) == Ior.Left(cats.data.Chain.one(ageMissing))

    val missingBoth = Json.obj("address" -> Address("Main St", 12345).asJson)
    val missingBothOk =
      nameAgeL.get(missingBoth) == Ior.Left(cats.data.Chain(nameMissing, ageMissing)) &&
        nameAgeL.modify(nt => nt)(missingBoth).toEither.left.map(_.toChain.toList) ==
        Left(List(nameMissing, ageMissing))

    val atomicityOk = nameAgeL.modify(nt => nt)(missingAge) == reject(ageMissing) &&
      nameAgeL
        .withConditionalMode(ConditionalMode.Lenient)
        .modify(nt => nt)(missingAge) == missingAge

    // ---- selector order != declaration order ----
    val ageNameL = codecPrism[Person].fields(_.age, _.name)
    val selOrderGetOk =
      ageNameL.get(json).toOption.exists(nt => nt.age == p.age && nt.name == p.name)
    val selOrderModOk =
      ageNameL.modify(nt => (age = nt.age + 100, name = nt.name))(json) ==
        p.copy(age = p.age + 100).asJson

    // ---- full-cover D1 invariant ----
    val fullL = codecPrism[Person].fields(_.name, _.age, _.address)
    val fullOut =
      fullL.modify(nt => (name = nt.name.toUpperCase, age = nt.age, address = nt.address))(json)
    val fullCoverOk = fullOut == p.copy(name = p.name.toUpperCase).asJson

    modifyOk && addrPreserved && getOk && unsafeGetOk && placeOk &&
    missingOneOk && missingBothOk && atomicityOk &&
    selOrderGetOk && selOrderModOk && fullCoverOk
  })

  // covers: `.fields` transform / create on an object missing one selected field follow the
  //   mode like modify (no `Json.Null` inserted): Strict refuses with the missing field, Lenient
  //   returns the input — also per element under `.each.fields`
  test(".fields transform / create: a missing selected field follows the mode, no null inserted") {
    val missingAge = Json.obj("name" -> Json.fromString("Ann"))
    val ageMissing = reject(JsonFailure.PathMissing(PathStep.Field("age")))
    val strict = codecPrism[Person].fields(_.name, _.age)
    val lenient = strict.withConditionalMode(ConditionalMode.Lenient)
    val nt: NameAge = (name = "Bob", age = 7)
    assertEquals(strict.transform(identity)(missingAge), ageMissing)
    assertEquals(strict.create(nt)(missingAge), ageMissing)
    assertEquals(
      lenient.transform(identity)(missingAge),
      missingAge: Conditional[JsonFailure, Json]
    )
    assertEquals(lenient.create(nt)(missingAge), missingAge: Conditional[JsonFailure, Json])

    val people = Json.arr(missingAge, Json.obj("name" -> "Cy".asJson, "age" -> 2.asJson))
    val each = codecPrism[Vector[Person]](ConditionalMode.Lenient).each.fields(_.name, _.age)
    assertEquals(each.transform(identity)(people), people: Conditional[JsonFailure, Json])
    assertEquals(
      each.create(nt)(people),
      Json.arr(missingAge, Json.obj("name" -> "Bob".asJson, "age" -> 7.asJson)): Conditional[
        JsonFailure,
        Json
      ],
    )
    val strictEach = each.withConditionalMode(ConditionalMode.Strict)
    assertEquals(strictEach.transform(identity)(people), ageMissing)
    assertEquals(strictEach.create(nt)(people), ageMissing)
  }

  // covers: a type-alias parent — `.field`, selectDynamic and `.fields` resolve and write like the
  //   case class, on a document whose keys are NOT in declaration order.
  test("an alias parent: .field, selectDynamic and .fields behave like the case class") {
    val doc = Json.obj(
      "address" -> Address("elm", 1).asJson,
      "age" -> Json.fromInt(36),
      "name" -> Json.fromString("ada"),
    )
    assertEquals(codecPrism[PersonAlias].field(_.age).getOption(doc), Some(36))
    assertEquals(codecPrism[PersonAlias].age.getOption(doc), Some(36))
    assertEquals(
      codecPrism[PersonAlias].fields(_.name, _.age).getOption(doc),
      Some((name = "ada", age = 36): NameAge),
    )
    assertEquals(
      codecPrism[PersonAlias].field(_.age).replace(37)(doc),
      codecPrism[Person].field(_.age).replace(37)(doc),
    )
    assertEquals(
      codecPrism[PersonAlias].fields(_.name, _.age).replace((name = "bo", age = 1): NameAge)(doc),
      codecPrism[Person].fields(_.name, _.age).replace((name = "bo", age = 1): NameAge)(doc),
    )
  }
