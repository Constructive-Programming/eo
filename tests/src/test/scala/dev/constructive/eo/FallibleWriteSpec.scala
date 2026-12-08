package dev.constructive.eo

import cats.data.NonEmptyChain
import cats.syntax.all.*

import data.{Affine, Rejection, Written}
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

  "the generic Optic andThen (Affine assoc) agrees" >> {
    type Bi[S, A] = Optic[S, Written[String, S], A, Written[String, A], Affine]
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
