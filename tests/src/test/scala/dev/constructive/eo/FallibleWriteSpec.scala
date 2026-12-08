package dev.constructive.eo

import cats.data.NonEmptyChain
import cats.syntax.all.*

import data.{Affine, MissMode, Rejection, Written}
import optics.BiOptional

/** Behaviour of fallible writes (#117) beyond what `FallibleWriteLaws` states: chains of two
  * fallible optics through the fused and the generic `andThen`, the accumulating `Applicative`,
  * all-or-nothing traversal writes, and `CanWrite` inference.
  */
class FallibleWriteSpec extends Specification:

  case class Street(name: String)
  case class Address(street: Option[Street])

  val street: BiOptional[Address, Street, String] = Optional.fallible[Address, Street, String](
    a => a.street.toRight(Written.reject("no street")),
    (a, s) => if s.name.isEmpty then Written.reject("empty name") else a.copy(street = Some(s)),
  )

  val name: BiOptional[Street, String, String] = Optional.fallible[Street, String, String](
    s => Right(s.name),
    (s, n) => if n.length > 5 then Written.reject(s"too long: $n") else s.copy(name = n),
  )

  val hit = Address(Some(Street("elm")))
  val miss = Address(None)

  "a plain A => A modify succeeds and is the value itself" >> {
    val r: Written[String, Address] = street.modify(s => Street(s.name.toUpperCase))(hit)
    r === Address(Some(Street("ELM")))
  }

  "the fused Optional andThen chains two fallible optics" >> {
    val chain = street.andThen(name)
    chain.replace("oak")(hit) === Address(Some(Street("oak")))
    chain.replace("toolong")(hit).toEither === Left(NonEmptyChain.one("too long: toolong"))
    chain.replace("oak")(miss).toEither === Left(NonEmptyChain.one("no street"))
    chain.getOption(hit) === Some("elm")
  }

  type Bi[S, A] = Optic[S, Written[String, S], A, Written[String, A], Affine]

  "the generic Optic andThen (Affine assoc) agrees" >> {
    val generic: Bi[Address, String] =
      (street: Bi[Address, Street]).andThen(name: Bi[Street, String])
    generic.modify(_ + "!")(hit) === Address(Some(Street("elm!")))
    generic.modify(_ + "!!!!")(hit).isRejected === true
  }

  "the Applicative accumulates every rejection" >> {
    val a: Written[String, Int] = Written.reject("a")
    val b: Written[String, Int] = Written.reject("b")
    (a, b).mapN(_ + _).toEither === Left(NonEmptyChain("a", "b"))
  }

  "Rejection equality compares failures" >> {
    new Rejection(NonEmptyChain.one(1)) === new Rejection(NonEmptyChain.one(1))
  }

  "Traversal.failing is all-or-nothing" >> {
    val each = Traversal.each[List, Int].failing[String]
    val refuseOdd = (n: Int) => if n % 2 != 0 then Written.reject(s"odd: $n") else n * 10
    each.modify(refuseOdd)(List(2, 4)) === List(20, 40)
    each.modify(refuseOdd)(List(1, 2, 3)).toEither === Left(NonEmptyChain("odd: 1", "odd: 3"))
    each.foldMap(List(_))(List(1, 2)) === List(1, 2)
  }

  "CanWrite infers E" >> {
    val nonEmpty: BiOptional[String, String, String] = Optional.fallible[String, String, String](
      s => Right(s),
      (_, n) => if n.isEmpty then Written.reject("empty") else n,
    )
    given BiOptional[String, String, String] = nonEmpty
    "abc".write[String, String](_ => "").isRejected === true
    "abc".write[String, String](_.reverse) === ("cba": Written[String, String])
  }

  // ---- Fallible build, and the three read outcomes through a chain -----------------------------

  import FallibleFixtures.{checkedHead, port}

  def no[T](e: String): Written[String, T] = Written.reject(e)

  "a fallible prism reads partially, builds or refuses, and its replace is a partial put" >> {
    (port.getOption("8080") === Some(8080))
      .and(port.getOption("junk") === None)
      .and(port.reverseGet(81) === "81")
      .and(port.reverseGet(-1) === no("out of range: -1"))
      .and(port.replace(81)("8080") === "81")
      .and(port.replace(81)("junk") === no("not a port: junk"))
      .and(port.modify(_ + 100000)("8080") === no("out of range: 108080"))
  }

  "create: build with the prism, write with the optic that addresses the focus" >> {
    case class Server(port: String)
    val field = Lens[Server, String](_.port, (s, p) => s.copy(port = p)).failing[String]
    val typed = field.andThen(port)
    val corrupt = Server("junk")
    // The partial put refuses what it cannot read; the build-then-write overwrites it.
    (typed.replace(81)(corrupt) === no("not a port: junk"))
      .and(typed.replace(81)(Server("80")) === Server("81"))
      .and(field.replace(port.reverseGet(81))(corrupt) === Server("81"))
      .and(field.replace(port.reverseGet(-1))(corrupt) === no("out of range: -1"))
  }

  "a chain refuses with the failure of whichever optic did not read, fused and generic" >> {
    type Grid = List[List[Int]]
    // outer: the first row (a row longer than 3 does not read); inner: its checked head.
    val firstRow = Optional.fallible[Grid, List[Int], String](
      {
        case Nil                    => Left(no("no row"))
        case r :: _ if r.length > 3 => Left(no("row too long"))
        case r :: _                 => Right(r)
      },
      (g, r) => r :: g.tail,
    )
    val inner = checkedHead(MissMode.Strict)
    val fused = firstRow.andThen(inner)
    val generic = (firstRow: Bi[Grid, List[Int]]).andThen(inner: Bi[List[Int], Int])
    // (source, modify(_ + 1), replace(5))
    val table: List[(Grid, Written[String, Grid], Written[String, Grid])] = List(
      (Nil, no("no row"), no("no row")),
      (List(List(1, 2, 3, 4)), no("row too long"), no("row too long")),
      (List(Nil), no("empty"), no("empty")),
      (List(List(-1, 2)), no("corrupt: -1"), no("corrupt: -1")),
      (List(List(1, 2)), List(List(2, 2)), List(List(5, 2))),
    )
    table
      .map { (s, modified, replaced) =>
        (fused.modify(_ + 1)(s) === modified)
          .and(fused.replace(5)(s) === replaced)
          .and(generic.modify(_ + 1)(s) === modified)
          .and(generic.replace(5)(s) === replaced)
          .and(fused.getOption(s) === generic.getOption(s))
      }
      .reduce(_ and _)
  }
