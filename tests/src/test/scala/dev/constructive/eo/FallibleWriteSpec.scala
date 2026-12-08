package dev.constructive.eo

import cats.data.NonEmptyChain
import cats.syntax.all.*

import data.{Affine, BiAffine, MissMode, Rejection, Written}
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

  type Bi[S, A] = Optic[S, Written[String, S], A, Written[String, A], BiAffine]

  "the generic Optic andThen (BiAffine assoc) agrees" >> {
    val generic: Bi[Address, String] =
      (street: Bi[Address, Street]).andThen(name: Bi[Street, String])
    generic.modify(_ + "!")(hit) === Address(Some(Street("elm!")))
    generic.modify(_ + "!!!!")(hit).isRejected === true
  }

  // Affine-carried optics with Written result types: never unreadable.
  type Af[S, A] = Optic[S, Written[String, S], A, Written[String, A], Affine]

  val streetA: Af[Address, Street] =
    Optional[Address, Written[String, Address], Street, Written[String, Street]](
      a => a.street.toRight(Written.reject("no street")),
      (a, s) => Written.rebuildWith(s)(v => a.copy(street = Some(v))),
    )

  val nameA: Af[Street, String] =
    Optional[Street, Written[String, Street], String, Written[String, String]](
      s => Right(s.name),
      (s, n) => Written.rebuildWith(n)(v => s.copy(name = v)),
    )

  "mixed carriers: an Affine optic is raised into BiAffine on either side of andThen" >> {
    val outerAffine: Bi[Address, String] = streetA.andThen(name: Bi[Street, String])
    val innerAffine: Bi[Address, String] = (street: Bi[Address, Street]).andThen(nameA)
    val raised: Bi[Address, Street] = streetA.morph[BiAffine]
    (outerAffine.modify(_ + "!")(hit) === Address(Some(Street("elm!"))))
      .and(
        outerAffine.modify(_ + "!!!!")(hit).toEither === Left(
          NonEmptyChain.one("too long: elm!!!!")
        )
      )
      .and(outerAffine.modify(_ + "!")(miss).toEither === Left(NonEmptyChain.one("no street")))
      .and(innerAffine.modify(_.toUpperCase)(hit) === Address(Some(Street("ELM"))))
      .and(innerAffine.getOption(miss) === None)
      .and(raised.replace(Street("oak"))(hit) === Address(Some(Street("oak"))))
      .and(raised.getOption(miss) === None)
  }

  // The composition table: outer = the first row of a grid (a row longer than 3 is unreadable),
  // inner = that row's checked head (a negative head is unreadable).
  val firstRow: BiOptional[List[List[Int]], List[Int], String] =
    BiOptional[List[List[Int]], List[Int], String](
      {
        case Nil                          => BiOptional.miss(Written.reject("no row"))
        case g @ (r :: _) if r.length > 3 => BiOptional.unreadable(g, "row too long")
        case g @ (r :: _)                 => BiOptional.hit(g, r)
      },
      (g, r) => r :: g.tail,
    )

  type Grid = List[List[Int]]
  def no(e: String): Written[String, Grid] = Written.reject(e)
  val long = List(List(1, 2, 3, 4))

  // (source, modify(_ + 1), replace(5))
  val table: List[(Grid, Written[String, Grid], Written[String, Grid])] = List(
    (Nil, no("no row"), no("no row")),
    (long, no("row too long"), no("row too long")),
    (List(Nil), no("empty"), no("empty")),
    (List(List(-1, 2)), no("corrupt: -1"), List(List(5, 2))),
    (List(List(1, 2)), List(List(2, 2)), List(List(5, 2))),
  )

  val strictHead: Bi[List[Int], Int] = FallibleFixtures.checkedHead(MissMode.Strict)
  def seamPlace(chain: Bi[Grid, Int], s: Grid) = chain.from(chain.to(s).placed(5))

  // `affine2bi.from` treats an `Unreadable` as unreachable, which rests on `BiAffine.assoc`
  // handing an outer optic's `from` only the `Unreadable` values that outer's own `to` produced.
  // The generic chain's outer records both sides to check it.
  "composition: miss, unreadable and hit on either side, fused and generic" >> {
    val produced, foreign = collection.mutable.ArrayBuffer.empty[AnyRef]
    val outer: Bi[Grid, List[Int]] = firstRow
    val spy = new Bi[Grid, List[Int]]:
      type X = outer.X
      def to(g: Grid): BiAffine[X, List[Int]] =
        val x = outer.to(g)
        x match
          case u: BiAffine.Unreadable[?] => produced += u
          case _                         => ()
        x
      def from(xb: BiAffine[X, Written[String, List[Int]]]): Written[String, Grid] =
        xb match
          case u: BiAffine.Unreadable[?] if !produced.exists(_ eq u) => foreign += u
          case _                                                     => ()
        outer.from(xb)
    val fused = firstRow.andThen(FallibleFixtures.checkedHead(MissMode.Strict))
    val generic = spy.andThen(strictHead)
    table
      .map { (s, modified, placed) =>
        (fused.modify(_ + 1)(s) === modified)
          .and(fused.replace(5)(s) === placed)
          .and(generic.modify(_ + 1)(s) === modified)
          .and(seamPlace(generic, s) === placed)
          .and(fused.getOption(s) === generic.getOption(s))
      }
      .reduce(_ and _)
      .and(produced.size === 3) // the long row, read by modify, the seam and getOption
      .and(foreign.isEmpty === true)
  }

  "a raised Affine outer composed with an unreadable inner never reaches the guard" >> {
    val rowA: Af[Grid, List[Int]] =
      Optional[Grid, Written[String, Grid], List[Int], Written[String, List[Int]]](
        g => g.headOption.toRight(Written.reject("no row")),
        (g, r) => Written.rebuildWith(r)(_ :: g.tail),
      )
    val chain = rowA.andThen(strictHead)
    table
      .filterNot(_._1 == long)
      .map((s, modified, placed) =>
        (chain.modify(_ + 1)(s) === modified).and(seamPlace(chain, s) === placed)
      )
      .reduce(_ and _)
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
