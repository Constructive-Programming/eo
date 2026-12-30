package client

import dev.constructive.eo.Specification
import dev.constructive.eo.data.Direct
import dev.constructive.eo.optics.*

/** Composition as code outside `dev.constructive.eo` writes it: only the public API is in reach,
  * and the type ascriptions below are part of the test.
  */
class ClientCompositionSpec extends Specification:
  import ClientCompositionSpec.*

  private val source = Person(Address(Street("ab"), Some("z1")))

  // covers: composed optics keep their concrete class, over private operands too
  "Composed optics have the concrete type of their pair" >> {
    val street: GetReplaceLens[Person, Person, Street, Street] = addressL.andThen(streetL)
    val name: Lens[Person, String] = addressL.andThen(streetL).andThen(nameL)
    val chars: Lens[Person, List[Char]] = name.andThen(charsI)
    val zip: Optional[Person, Person, String, String] = addressL.andThen(zipL).andThen(someP)
    val zipChars: Optional[Person, Person, List[Char], List[Char]] = zip.andThen(charsI)
    val nested: PickMendPrism[Option[Option[String]], String, String] =
      Prism.optional[Option[Option[String]], Option[String]](identity, Some(_)).andThen(someP)

    (street.get(source) === Street("ab"))
      .and(name.modify(_.toUpperCase)(source).address.street === Street("AB"))
      .and(chars.get(source) === List('a', 'b'))
      .and(zip.replace("q")(source).address.zip === Some("q"))
      .and(zipChars.modify(_.reverse)(source).address.zip === Some("1z"))
      .and(nested.getOption(Some(Some("x"))) === Some("x"))
  }

  // covers: generic code composes, with `A` and `B` the same type or equal by evidence only
  "Code generic in the optics' types composes" >> {
    def lenses[S, A, B](a: Lens[S, A], b: Lens[A, B]): Lens[S, B] = a.andThen(b)

    type Opt[S, A] = Optional[S, S, A, A]
    type Pick[S, A] = PickMendPrism[S, A, A]
    type Tear[S, A] = MendTearPrism[S, S, A, A]

    def lens[S, A, B, C](o: PLens[S, S, A, B], p: Pick[A, C])(using A =:= B): Opt[S, C] =
      o.andThen(p)
    def iso[S, A, B, C](o: BijectionIso[S, S, A, B], p: Pick[A, C])(using A =:= B): Pick[S, C] =
      o.andThen(p)
    def tear[S, A, B, C](o: MendTearPrism[S, S, A, B], p: Pick[A, C])(using A =:= B): Tear[S, C] =
      o.andThen(p)
    def optional[S, A, B, C](o: Optional[S, S, A, B], p: Pick[A, C])(using A =:= B): Opt[S, C] =
      o.andThen(p)

    val present = Option("a")

    def pick[S, A, B, C](o: PickMendPrism[S, A, B], p: Pick[A, C])(using A =:= B): Pick[S, C] =
      o.andThen(p)

    val same: Iso[Option[String], Option[String]] = Iso(identity, identity)
    val whole = new Tear[Option[String], Option[String]](Right(_), identity)
    val wholeO: Opt[Option[String], Option[String]] = Optional(Right(_), _._2)
    val nonEmpty = Prism.optional[Option[String], Option[String]](o => o.map(Some(_)), identity)

    (lenses(addressL, streetL).get(source) === Street("ab"))
      .and(lens(zipL, someP).replace("q")(source.address).zip === Some("q"))
      .and(optional(wholeO, someP).modify(_ + "!")(present) === Some("a!"))
      .and(iso(same, someP).modify(_ + "!")(present) === Some("a!"))
      .and(tear(whole, someP).modify(_ + "!")(present) === Some("a!"))
      .and(pick(nonEmpty, someP).modify(_ + "!")(present) === Some("a!"))
      .and(pick(nonEmpty, someP).getOption(None) === None)
  }

  // covers: optics declared beside an opaque type, whose name their types carry
  "Optics over an opaque type compose with the ones outside its scope" >> {
    val digits: Lens[Address, Int] =
      streetL.andThen(nameL).andThen(Tagged.tagI).andThen(Tagged.sizeL)
    val zip: Optional[Address, Address, Int, Int] =
      zipL.andThen(someP).andThen(Tagged.tagI).andThen(Tagged.sizeL)
    val stated: Optic[String, String, Int, Int, Tuple2] = Tagged.generic.andThen(Tagged.sizeL)

    (digits.get(source.address) === 2)
      .and(zip.replace(3)(source.address).zip === Some("xxx"))
      .and(stated.replace(1)("ab") === "x")
  }

  // covers: operands typed as `SingleFocus` compose with concrete ones through the carriers
  "A SingleFocus-typed operand composes with a concrete one" >> {
    def inner(i: SingleFocus[Address, Address, Street, Street, Tuple2, ?]) =
      (addressL.andThen(i), Iso[Address, Address, Address, Address](identity, identity).andThen(i))
    def outer(o: SingleFocus[Person, Person, Address, Address, Tuple2, ?]) = o.andThen(zipL)
    def under(i: SingleFocus[String, String, List[Char], List[Char], Direct, ?]) = someP.andThen(i)

    (inner(streetL)._1.get(source) === Street("ab"))
      .and(inner(streetL)._2.replace(Street("c"))(source.address).street === Street("c"))
      .and(outer(addressL).replace(None)(source).address.zip === None)
      .and(under(charsI).modify(_.reverse)(Some("ab")) === Some("ba"))
  }

  // covers: a client's subclass of a concrete lens keeps its overrides; its own `Optic` composes
  //   through the carrier, on either side
  "A client's own optics compose" >> {
    val write = (a: Address, s: Street) => a.copy(street = s)
    val counted = new CountedLens[Address, Street](_.street, write)
    val own = new OwnOptic[Address, Street](_.street, write)
    val upper = (s: Street) => Street(s.name.toUpperCase)

    (addressL.andThen(counted).andThen(nameL).get(source) === "ab")
      .and(counted.reads === 1)
      .and(addressL.andThen(own).modify(upper)(source).address.street === Street("AB"))
      .and(own.andThen(nameL).modify(_ + "!")(source.address).street === Street("ab!"))
  }

  // covers: a rule in the companion of a client's optic wins over the carrier's
  "A client's own rule decides what its optics compose into" >> {
    val street = new OwnOptic[Address, Street](_.street, (a, s) => a.copy(street = s))
    val name = new OwnOptic[Street, String](_.name, (_, n) => Street(n))
    val both: OwnOptic[Address, String] = street.andThen(name)

    (both.to(source.address)._2 === "ab")
      .and(both.replace("c")(source.address).street === Street("c"))
      .and(street.andThen(nameL).get(source.address) === "ab")
  }

object ClientCompositionSpec:
  final case class Street(name: String)
  final case class Address(street: Street, zip: Option[String])
  final case class Person(address: Address)

  private val addressL = Lens[Person, Address](_.address, (p, a) => p.copy(address = a))
  private val streetL = Lens[Address, Street](_.street, (a, s) => a.copy(street = s))
  private val nameL = Lens[Street, String](_.name, (_, n) => Street(n))
  private val zipL = Lens[Address, Option[String]](_.zip, (a, z) => a.copy(zip = z))
  private val someP = Prism.optional[Option[String], String](identity, Some(_))
  private val charsI = Iso[String, String, List[Char], List[Char]](_.toList, _.mkString)

  object Tagged:
    opaque type Tag = String
    val tagI: Iso[String, Tag] = Iso(identity, identity)
    val generic: Optic[String, String, Tag, Tag, Tuple2] = Lens[String, Tag](identity, (_, t) => t)
    val sizeL: Lens[Tag, Int] = Lens(_.length, (_, n) => "x" * n)

  final class CountedLens[S, A](read: S => A, write: (S, A) => S)
      extends GetReplaceLens[S, S, A, A](read, write):
    var reads = 0

    override def get(s: S): A =
      reads += 1
      super.get(s)

  final class OwnOptic[S, A](val read: S => A, val write: (S, A) => S)
      extends Optic[S, S, A, A, Tuple2]:
    type X = S
    def to(s: S): (S, A) = (s, read(s))
    def from(pair: (S, A)): S = write(pair._1, pair._2)

  object OwnOptic:

    given composed: [S, A, C]
      => Composition[OwnOptic[S, A], OwnOptic[A, C], OwnOptic[S, C]] =
      new Composition((o, i) =>
        new OwnOptic(s => i.read(o.read(s)), (s, c) => o.write(s, i.write(o.read(s), c)))
      )
