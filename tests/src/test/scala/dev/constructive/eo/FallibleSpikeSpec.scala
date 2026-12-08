package dev.constructive.eo

import cats.data.NonEmptyChain

import data.{Rejection, Written}
import optics.{BiOptional, Optional}

/** P0 spike for #117: fallible writes on the Affine carrier. */
class FallibleSpikeSpec extends Specification:

  case class Street(name: String)
  case class Address(street: Option[Street])
  case class Person(address: Address)

  // strict optional: a miss is a rejection
  val street: BiOptional[Address, Street, String] = Optional.fallible[Address, Street, String](
    a => a.street.toRight(Written.reject("no street")),
    (a, s) => if s.name.isEmpty then Written.reject("empty name") else a.copy(street = Some(s)),
  )

  val name: BiOptional[Street, String, String] = Optional.fallible[Street, String, String](
    s => Right(s.name),
    (s, n) => if n.length > 5 then Written.reject(s"too long: $n") else s.copy(name = n),
  )

  "fallible optional" >> {
    val hit = Address(Some(Street("elm")))
    val miss = Address(None)
    "plain A => A modify succeeds and is the value itself" >> {
      val r: Written[String, Address] = street.modify(s => Street(s.name.toUpperCase))(hit)
      r === Address(Some(Street("ELM")))
    }
    "strict miss reports" >> {
      street.replace(Street("oak"))(miss).toEither === Left(NonEmptyChain.one("no street"))
    }
    "refused build reports" >> {
      street.replace(Street(""))(hit).isRejected === true
    }
    "fused Optional andThen chains two fallible optics" >> {
      val chain = street.andThen(name)
      chain.replace("oak")(hit) === Address(Some(Street("oak")))
      chain.replace("toolong")(hit).toEither === Left(NonEmptyChain.one("too long: toolong"))
      chain.replace("oak")(miss).toEither === Left(NonEmptyChain.one("no street"))
      chain.getOption(hit) === Some("elm")
    }
    "a rejected focus is never written" >> {
      street.replace(Written.reject("upstream"))(hit) === (Written
        .reject("upstream"): Written[String, Address])
    }
    "generic Optic andThen (assoc) agrees" >> {
      val generic: optics.Optic[Address, Written[String, Address], String, Written[
        String,
        String
      ], data.Affine] =
        (street: optics.Optic[Address, Written[String, Address], Street, Written[
          String,
          Street
        ], data.Affine])
          .andThen(
            name: optics.Optic[Street, Written[String, Street], String, Written[
              String,
              String
            ], data.Affine]
          )
      generic.modify(_ + "!")(hit) === Address(Some(Street("elm!")))
      generic.modify(_ + "!!!!")(hit).isRejected === true
    }
    "applicative accumulates" >> {
      import cats.syntax.all.*
      val a: Written[String, Int] = Written.reject("a")
      val b: Written[String, Int] = Written.reject("b")
      (a, b).mapN(_ + _).toEither === Left(NonEmptyChain("a", "b"))
    }
    "Rejection equality" >> {
      new Rejection(NonEmptyChain.one(1)) === new Rejection(NonEmptyChain.one(1))
    }
  }

class FallibleSpikeComposeSpec extends Specification:
  import optics.Lens
  case class Box(label: String, n: Int)
  val label = Lens[Box, String](_.label, (b, l) => b.copy(label = l))

  val nonEmpty: BiOptional[String, String, String] = Optional.fallible[String, String, String](
    s => Right(s),
    (_, n) => if n.isEmpty then Written.reject("empty") else n,
  )

  "lens.failing composes with a fallible optional" >> {
    val chain = label.failing[String].andThen(nonEmpty)
    chain.replace("x")(Box("a", 1)) === Box("x", 1)
    chain.replace("")(Box("a", 1)).isRejected === true
    chain.getOption(Box("a", 1)) === Some("a")
  }
  "CanWrite infers E" >> {
    given BiOptional[String, String, String] = nonEmpty
    "abc".write[String, String](_ => "").isRejected === true
    "abc".write[String, String](_.reverse) === ("cba": Written[String, String])
  }
