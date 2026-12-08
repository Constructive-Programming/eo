package dev.constructive.eo.circe

import io.circe.syntax.*

/** Behaviour spec for the `Json | String` union-input overloads on every public JSON optic.
  *
  * '''2026-04-25 consolidation.''' 12 → 4 named blocks. One block per class (JsonPrism /
  * JsonFieldsPrism / JsonTraversal) collapses 6 / 2 / 3 sub-specs into composite tests covering
  * happy-path, the `ParseFailed` rejection (in either `ConditionalMode`), and the silent reads'
  * fallbacks. The Json-input pass-through test stays separate.
  */
class StringInputSpec extends JsonSpecBase:

  import JsonSpecFixtures.{Address, Person}
  import StringInputSpec.*
  import StringInputSpec.given

  // covers: JsonPrism String-input — happy parse + modify, .get round-trips, .place,
  //   bad-string is a ParseFailed rejection (strict and lenient alike),
  //   getOptionUnsafe on bad string returns None;
  //   JsonFieldsPrism String-input — happy multi-field parse + modify,
  //   bad-string is a ParseFailed rejection on the multi-field surface;
  //   Json input still routes through the widened signatures (parity with String input)
  "JsonPrism + JsonFieldsPrism String-input: parse+modify, ParseFailed on bad input, Json pass-through" >> {
    def parseFailed(w: Conditional[JsonFailure, Json]) =
      w.toEither.left.toOption.map(_.toChain.toList) match
        case Some(List(_: JsonFailure.ParseFailed)) => true
        case _                                      => false

    val str = """{"name":"Alice","age":30,"address":{"street":"Main St","zip":12345}}"""
    val expectedUpper = Person("ALICE", 30, Address("Main St", 12345)).asJson

    val modOk =
      codecPrism[Person].field(_.name).modify(_.toUpperCase)(str) === expectedUpper
    val getOk = codecPrism[Person].field(_.name).get(str) === Ior.Right("Alice")
    val placeOk = codecPrism[Person].field(_.name).place("Bob")(str) ===
      Person("Bob", 30, Address("Main St", 12345)).asJson
    val badOk =
      parseFailed(codecPrism[Person].field(_.name).modify(_.toUpperCase)("not json at all"))
    val lenientBadOk = parseFailed(
      codecPrism[Person](ConditionalMode.Lenient)
        .field(_.name)
        .modify(_.toUpperCase)("still not json")
    )
    val unsafeNoneOk = codecPrism[Person].field(_.name).getOptionUnsafe("not json") === None

    val p = codecPrism[Person].fields(_.name, _.age)
    val fieldsOk = p.modify(nt => (name = nt.name.toUpperCase, age = nt.age + 1))(str) ===
      Person("ALICE", 31, Address("Main St", 12345)).asJson
    val fieldsBadOk = parseFailed(p.modify(identity)("{ malformed"))

    val passThruJson = Person("Alice", 30, Address("Main St", 12345)).asJson
    val passThruOk = codecPrism[Person].field(_.name).modify(_.toUpperCase)(passThruJson) ===
      Person("ALICE", 30, Address("Main St", 12345)).asJson

    modOk
      .and(getOk)
      .and(placeOk)
      .and(badOk must beTrue)
      .and(lenientBadOk must beTrue)
      .and(unsafeNoneOk)
      .and(fieldsOk)
      .and(fieldsBadOk must beTrue)
      .and(passThruOk)
  }

  // covers: JsonTraversal String-input — happy parse + per-element modify (the uppercased
  //   basket), bad-string is a ParseFailed rejection, getAllUnsafe on bad string returns
  //   Vector.empty
  "JsonTraversal String-input: parse+modify + ParseFailed rejection + getAllUnsafe-empty on bad input" >> {
    val str = """{"items":[{"name":"a","qty":1},{"name":"b","qty":2}]}"""
    val expected = Basket(List(Item("A", 1), Item("B", 2))).asJson
    val modOk =
      codecPrism[Basket].items.each.name.modify(_.toUpperCase)(str) === expected

    val bad = codecPrism[Basket].items.each.name.modify(_.toUpperCase)("totally not json")
    val badIorOk = bad.toEither.left.toOption.map(_.head).collect {
      case _: JsonFailure.ParseFailed => "yes"
    } === Some("yes")

    val unsafeEmptyOk =
      codecPrism[Basket].items.each.name.getAllUnsafe("not json") === Vector.empty

    modOk.and(badIorOk).and(unsafeEmptyOk)
  }

object StringInputSpec:

  import hearth.kindlings.circederivation.KindlingsCodecAsObject
  import io.circe.Codec

  given Codec.AsObject[NamedTuple.NamedTuple[("name", "age"), (String, Int)]] =
    KindlingsCodecAsObject.derived

  final case class Item(name: String, qty: Int)

  object Item:
    given Codec.AsObject[Item] = KindlingsCodecAsObject.derived

  final case class Basket(items: List[Item])

  object Basket:
    given Codec.AsObject[Basket] = KindlingsCodecAsObject.derived
