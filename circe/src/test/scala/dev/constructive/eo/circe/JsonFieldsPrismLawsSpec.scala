package dev.constructive.eo.circe

import cats.data.Ior
import dev.constructive.eo.data.{BiAffine, MissMode, Written}
import dev.constructive.eo.forgetful.ForgetfulFunctor
import dev.constructive.eo.laws.discipline.{FallibleWriteTests, SeamTests, TargetingTests}
import dev.constructive.eo.laws.{CarrierSeamLaws, FallibleWriteLaws, TargetingLaws}
import dev.constructive.eo.optics.Optic
import hearth.kindlings.circederivation.KindlingsCodecAsObject
import io.circe.syntax.*
import io.circe.{Codec, Json}
import org.scalacheck.Prop.forAll
import org.scalacheck.{Arbitrary, Cogen, Gen}
import org.specs2.ScalaCheck
import org.specs2.mutable.Specification
import org.typelevel.discipline.specs2.mutable.Discipline

/** Unit 6: witness that [[JsonPrism]] is a lawful fallible optic (`BiAffine`-carried, writes
  * `Written[JsonFailure, Json]`), plus ScalaCheck property coverage of the member write surface.
  *
  * The discipline `FallibleWriteTests` RuleSet runs against the generic `Optic` supertype on a
  * full-cover fixture, in both `MissMode`s. Beyond it, the root reverseGet round-trips (still
  * honest for the full-cover prism) and the drilled-seam laws (the sibling-preserving
  * generic-extension path the old `Either` carrier got wrong) are witnessed explicitly on a lenient
  * prism read back through [[JsonFieldsPrismLawsSpec.settled]].
  */
class JsonFieldsPrismLawsSpec extends Specification with Discipline with ScalaCheck:

  import JsonSpecFixtures.Person
  import JsonFieldsPrismLawsSpec.*
  import JsonFieldsPrismLawsSpec.given
  import JsonPrismFixtures.given_Arbitrary_JsonFailure

  // ---- discipline FallibleWriteLaws --------------------------------
  //
  // JsonPrism is `BiAffine`-carried (an Optional, not a Prism): a drilled focus lives inside a
  // document, so rebuilding needs the siblings, which a Prism's reverseGet can't see. Its writes
  // can be refused, so the honest discipline ruleset is `FallibleWriteTests`, run against a
  // full-cover fixture, through the prism's own fused writes — once per `MissMode`.
  //
  // Migrating Prism→Optional drops the two reverseGet round-trip laws — but those were only ever
  // honest for a full-cover / root prism, and we RE-ADD them explicitly below (root reverseGet
  // round-trips) PLUS gain new drilled-seam Optional coverage (the drilled generic extension,
  // which the old Either carrier got wrong: siblings dropped). Net: more laws, not fewer.
  for m <- MissMode.values do
    checkAll(
      s"JsonPrism — codecPrism[Pair].fields(_.a, _.b) (full cover, FallibleWrite, $m)",
      new FallibleWriteTests[Json, PairFocus, JsonFailure]:
        val laws: FallibleWriteLaws[Json, PairFocus, JsonFailure] =
          JsonPrismFixtures.fallibleLaws(codecPrism[Pair](m).fields(_.a, _.b), m)
      .fallibleWrite,
    )

  // Retain the two Prism round-trip laws the discipline migration drops — still honest for the
  // ROOT full-cover prism, whose `reverseGet` re-encodes the whole document.
  "root reverseGet round-trips (getOption∘reverseGet and reverseGet∘getOption)" >> forAll {
    (p: Pair) =>
      val json = p.asJson
      val root = codecPrism[Pair]
      val otherWay = root.get(root.reverseGet(p)) match
        case Ior.Right(read) => read == p
        case _               => false
      val oneWay = root.get(json) match
        case Ior.Right(read) => root.reverseGet(read) == json
        case _               => false
      otherWay && oneWay
  }

  // The regression that would have caught the sibling-drop FIRST — the shared [[SeamLaws]] run on
  // a DRILLED optic through the generic `.modify` / `.replace` seam. The old `Either` carrier's
  // `from(Right) = encoder` fails `seam modify identity` / `seam replace overwrite` here (drops
  // age + address); the full-cover-only laws above could never reach it. `Json` `==` is
  // structural, so plain equality works; a Person-JSON Arbitrary so `.field(_.name)` actually
  // Hits (a Pair JSON would Miss and the law would pass vacuously).
  private val arbPersonJson: Arbitrary[Json] = Arbitrary(arbPerson.arbitrary.map(_.asJson))

  /** The shared seam laws on a lenient prism drilled into a Person document. */
  private def drilledSeam[A](prism: JsonPrism[A])(using Arbitrary[A], Cogen[A]) =
    new SeamTests[Json, A]:
      val laws: CarrierSeamLaws[Json, A] = new CarrierSeamLaws[Json, A]:
        type F[X, B] = BiAffine[X, B]
        given carrier: ForgetfulFunctor[F] = BiAffine.map
        val optic = settled(prism)
        val eqv = (a: Json, b: Json) => a == b
    .seam(using arbPersonJson, summon[Arbitrary[A]], summon[Cogen[A]])

  checkAll(
    "JsonPrism drilled seam — codecPrism[Person].field(_.name)",
    drilledSeam(codecPrism[Person](MissMode.Lenient).field(_.name)),
  )

  // The multi-field drilled analogue: `.fields(_.name, _.age)` on a Person leaves `address` as the
  // untouched sibling, so the generic write seam must round-trip it. Circe `Json` `==` is
  // structural (unlike avro's schema-instance-sensitive `IndexedRecord`, which forces the avro
  // mirror onto a full-cover fixture — see `AvroPrismLawsSpec` class doc), so this NamedTuple-focus
  // `.fields` cover is clean for the universal-`==` `SeamLaws`. It witnesses sibling preservation
  // across a MULTI-focus rebuild, which the single-`.field` seam above cannot.
  checkAll(
    "JsonPrism drilled .fields seam — codecPrism[Person].fields(_.name, _.age) (sibling: address)",
    drilledSeam(codecPrism[Person](MissMode.Lenient).fields(_.name, _.age)),
  )

  // ---- discipline TargetingLaws: the EXTRINSIC reference -----------
  //
  // Everything above is intrinsic — it relates the prism to itself, so a `.field(_.name)` that
  // resolved to the WRONG key would still be a lawful Optional onto that key. The reference here
  // is circe's own whole-document decoder (`json.as[Person]`) and encoder, written without the
  // prism, so a resolution mistake is a disagreement about WHICH key the focus is and fails.
  checkAll(
    "JsonPrism targeting — codecPrism[Person].field(_.name) targets circe's own name",
    new TargetingTests[Json, String, BiAffine]:
      val laws: TargetingLaws[Json, String, BiAffine] = new TargetingLaws[Json, String, BiAffine]:
        val optic = settled(codecPrism[Person](MissMode.Lenient).field(_.name))
        def read(json: Json) = optic.getOption(json)
        val refGet = (json: Json) => json.as[Person].toOption.map(_.name)
        val refReplace = (json: Json, name: String) =>
          json.as[Person].toOption match
            case Some(p) => p.copy(name = name).asJson
            case None    => json
        val eqv = (a: Json, b: Json) => a == b
    .targeting(using arbPersonJson, summon[Arbitrary[String]], summon[Cogen[String]]),
  )

  // ---- forAll properties on the member write surface -------------
  //
  // 2026-04-29 consolidation: 5 forAll-property blocks → 1 composite forAll.

  // covers: modify(identity) on valid Person JSON returns the input,
  //   member modify(f) == the generic Optic-seam modify(f) on the happy path,
  //   get(valid json) decodes to a NameAge whose name/age match the Person,
  //   place-then-getOptionUnsafe round-trips the focus,
  //   two-step modify on disjoint fields == composed single .fields modify
  "JsonFieldsPrism member write surface forAll: modify-id / parity / get / round-trip / compose" >> forAll {
    (p: Person, suffix: String, newName: String, newAge: Int) =>
      val json = p.asJson
      val nameAge = codecPrism[Person].fields(_.name, _.age)
      val seam: Optic[Json, Written[JsonFailure, Json], NameAge, Written[
        JsonFailure,
        NameAge
      ], BiAffine] =
        nameAge
      val addSuffix: NameAge => NameAge = nt => (name = nt.name + suffix, age = nt.age)
      val written: NameAge = (name = newName, age = newAge)

      val modIdOk = nameAge.modify(identity[NameAge])(json) == json
      val parityOk = nameAge.modify(addSuffix)(json) == seam.modify(addSuffix)(json)
      val getOk = nameAge.get(json) == Ior.Right((name = p.name, age = p.age))
      val roundTripOk =
        nameAge.place(written)(json).toEither.toOption.flatMap(nameAge.getOptionUnsafe(_)) ==
          Some(written)

      val upperName = codecPrism[Person].field(_.name).modify((s: String) => s.toUpperCase)
      val incAge = codecPrism[Person].field(_.age).modify((i: Int) => i + 1)
      val composeOk = upperName(json).toEither.toOption.map(incAge) ==
        Some(
          nameAge
            .modify((nt: NameAge) => (name = nt.name.toUpperCase, age = nt.age + 1): NameAge)(json)
        )

      modIdOk && parityOk && getOk && roundTripOk && composeOk
  }

object JsonFieldsPrismLawsSpec:

  /** A circe prism read back as a total `Optic[Json, Json, A, A, BiAffine]` for the `T = S` law
    * suites (seam, targeting): same carrier and reads, and a write that lands is its document while
    * a rejection becomes `Json.Null`, which no generated source equals — so any refusal (an
    * unreadable focus included) fails those laws.
    */
  def settled[A](p: JsonPrism[A]): Optic[Json, Json, A, A, BiAffine] =
    new Optic[Json, Json, A, A, BiAffine]:
      type X = p.X
      def to(s: Json): BiAffine[X, A] = p.to(s)
      def from(x: BiAffine[X, A]): Json = p.from(x).getOrElse(Json.Null)

  // `Address` / `Person` come from `JsonSpecFixtures`; `Pair` and the
  // NamedTuple aliases stay here.
  import JsonSpecFixtures.{Address, Person}

  type NameAge = NamedTuple.NamedTuple[("name", "age"), (String, Int)]
  given Codec.AsObject[NameAge] = KindlingsCodecAsObject.derived

  // ---- Full-cover fixture for the discipline Prism laws ----------
  //
  // A 2-field case class where selecting (a, b) covers everything, so
  // `reverseGet(nt)` reproduces a full-context Json.

  case class Pair(a: Int, b: String)

  object Pair:
    given Codec.AsObject[Pair] = KindlingsCodecAsObject.derived

  type PairFocus = NamedTuple.NamedTuple[("a", "b"), (Int, String)]
  given Codec.AsObject[PairFocus] = KindlingsCodecAsObject.derived

  // ---- Arbitrary + Cogen instances for the laws ------------------

  given arbAddress: Arbitrary[Address] = Arbitrary {
    for
      street <- Gen.alphaNumStr.suchThat(_.nonEmpty)
      zip <- Arbitrary.arbitrary[Int]
    yield Address(street, zip)
  }

  given arbPerson: Arbitrary[Person] = Arbitrary {
    for
      name <- Gen.alphaNumStr.suchThat(_.nonEmpty)
      age <- Gen.choose(0, 150)
      addr <- arbAddress.arbitrary
    yield Person(name, age, addr)
  }

  /** Pair arbitrary, lifted to Json — the PrismTests source side for the full-cover fixture. */
  given arbPair: Arbitrary[Pair] = Arbitrary {
    for
      a <- Arbitrary.arbitrary[Int]
      b <- Gen.alphaNumStr
    yield Pair(a, b)
  }

  /** Arbitrary[Json] for the discipline PrismTests — sourced from Pair so the full-cover focus can
    * round-trip cleanly. The forAll property block below uses `Arbitrary[Person]` directly so
    * there's no Json-vs-Person ambiguity.
    */
  given arbJson: Arbitrary[Json] = Arbitrary(arbPair.arbitrary.map(_.asJson))

  /** PairFocus arbitrary — the A side of the full-cover laws. */
  given arbPairFocus: Arbitrary[PairFocus] = Arbitrary {
    arbPair.arbitrary.map(p => (a = p.a, b = p.b): PairFocus)
  }

  given cogenPairFocus: Cogen[PairFocus] =
    Cogen[(Int, String)].contramap(nt => (nt.a, nt.b))

  /** NameAge arbitrary for the forAll properties below. */
  given arbNameAge: Arbitrary[NameAge] = Arbitrary {
    for
      name <- Gen.alphaNumStr.suchThat(_.nonEmpty)
      age <- Gen.choose(0, 150)
    yield (name = name, age = age): NameAge
  }

  given cogenNameAge: Cogen[NameAge] =
    Cogen[(String, Int)].contramap(nt => (nt.name, nt.age))
