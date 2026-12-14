package dev.constructive.eo

import cats.data.NonEmptyChain
import cats.syntax.all.*

import data.{Affine, Conditional, ConditionalMode, Rejection}
import optics.ConditionalOptional

/** Behaviour of fallible writes (#117) beyond what `ConditionalWriteLaws` states: chains of two
  * fallible optics through the fused and the generic `andThen`, the accumulating `Applicative`,
  * all-or-nothing traversal writes, and `CanWrite` inference.
  */
class ConditionalWriteSpec extends Specification:

  case class Street(name: String)
  case class Address(street: Option[Street])

  val street: ConditionalOptional[Address, String, Street] =
    Optional.conditional[Address, String, Street](
      a => a.street.toRight(Conditional.reject("no street")),
      (a, s) =>
        if s.name.isEmpty then Conditional.reject("empty name") else a.copy(street = Some(s)),
    )

  val name: ConditionalOptional[Street, String, String] =
    Optional.conditional[Street, String, String](
      s => Right(s.name),
      (s, n) => if n.length > 5 then Conditional.reject(s"too long: $n") else s.copy(name = n),
    )

  val hit = Address(Some(Street("elm")))
  val miss = Address(None)

  "a plain A => A modify succeeds and is the value itself" >> {
    val r: Conditional[String, Address] = street.modify(s => Street(s.name.toUpperCase))(hit)
    r === Address(Some(Street("ELM")))
  }

  "the fused Optional andThen chains two fallible optics" >> {
    val chain = street.andThen(name)
    chain.replace("oak")(hit) === Address(Some(Street("oak")))
    chain.replace("toolong")(hit).toEither === Left(NonEmptyChain.one("too long: toolong"))
    chain.replace("oak")(miss).toEither === Left(NonEmptyChain.one("no street"))
    chain.getOption(hit) === Some("elm")
  }

  type Bi[S, A] = Optic[S, Conditional[String, S], A, Conditional[String, A], Affine]

  "the generic Optic andThen (Affine assoc) agrees" >> {
    val generic: Bi[Address, String] =
      (street: Bi[Address, Street]).andThen(name: Bi[Street, String])
    generic.modify(_ + "!")(hit) === Address(Some(Street("elm!")))
    generic.modify(_ + "!!!!")(hit).isRejected === true
  }

  "the Applicative accumulates every rejection" >> {
    val a: Conditional[String, Int] = Conditional.reject("a")
    val b: Conditional[String, Int] = Conditional.reject("b")
    (a, b).mapN(_ + _).toEither === Left(NonEmptyChain("a", "b"))
  }

  "null is not a value of T: every success branch refuses it with IllegalArgumentException" >> {
    val n: Conditional[String, String | Null] = null
    val one: Conditional[String, Int] = 1
    def refused(run: => Any) =
      scala.util.Try(run).failed.toOption must beSome(
        beLike[Throwable] {
          case e: IllegalArgumentException =>
            e.getMessage must contain("Conditional prohibits null")
        }
      )
    (n.isRejected must beFalse)
      .and(refused(n.fold(_ => "rejected", v => s"ok:$v")))
      .and(refused(n.toEither))
      .and(refused(Conditional.toOption(n)))
      .and(refused(n.getOrElse("else")))
      .and(refused(n.map(_ == null)))
      .and(refused(Conditional.rebuildWith(n)(v => s"built:$v")))
      .and(refused((n, one).mapN((v, i) => s"$v$i")))
      .and(refused((one, n).mapN((i, v) => s"$i$v")))
  }

  "Rejection equality compares failures" >> {
    new Rejection(NonEmptyChain.one(1)) === new Rejection(NonEmptyChain.one(1))
  }

  "Traversal.conditional is all-or-nothing" >> {
    val each = Traversal.each[List, Int].conditional[String]
    val refuseOdd = (n: Int) => if n % 2 != 0 then Conditional.reject(s"odd: $n") else n * 10
    each.modify(refuseOdd)(List(2, 4)) === List(20, 40)
    each.modify(refuseOdd)(List(1, 2, 3)).toEither === Left(NonEmptyChain("odd: 1", "odd: 3"))
    each.foldMap(List(_))(List(1, 2)) === List(1, 2)
  }

  "CanWrite infers E" >> {
    val nonEmpty: ConditionalOptional[String, String, String] =
      Optional.conditional[String, String, String](
        s => Right(s),
        (_, n) => if n.isEmpty then Conditional.reject("empty") else n,
      )
    given ConditionalOptional[String, String, String] = nonEmpty
    "abc".write[String, String](_ => "").isRejected === true
    "abc".write[String, String](_.reverse) === ("cba": Conditional[String, String])
  }

  // ---- Fallible build, and the three read outcomes through a chain -----------------------------

  import ConditionalFixtures.{checkedHead, eachCheckedHead, port}

  def no[T](e: String): Conditional[String, T] = Conditional.reject(e)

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
    val field = Lens[Server, String](_.port, (s, p) => s.copy(port = p)).conditional[String]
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
    val firstRow = Optional.conditional[Grid, String, List[Int]](
      {
        case Nil                    => Left(no("no row"))
        case r :: _ if r.length > 3 => Left(no("row too long"))
        case r :: _                 => Right(r)
      },
      (g, r) => r :: g.tail,
    )
    val inner = checkedHead(ConditionalMode.Strict)
    val fused = firstRow.andThen(inner)
    val generic = (firstRow: Bi[Grid, List[Int]]).andThen(inner: Bi[List[Int], Int])
    // (source, modify(_ + 1), replace(5))
    val table: List[(Grid, Conditional[String, Grid], Conditional[String, Grid])] = List(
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

  // ---- A total outer ∘ a fallible inner: `.conditional[E]` implied by `andThen` ---------------

  // Each overload-built composite agrees with the explicit lift on every read and write, through
  // its fused kernels (`modify`, `getOption`) and its carrier (`to` / `from`, as a generic Optic).
  private def agrees[S](sources: List[S], lifted: Bi[S, Int])(
      implied: ConditionalOptional[S, String, Int]*
  ) =
    val writes = List[Int => Conditional[String, Int]](_ + 1, _ => 7, _ => -1, _ => no("refused"))
    def one(o: ConditionalOptional[S, String, Int], s: S) =
      (o.getOption(s) === lifted.getOption(s)) :: writes.flatMap { f =>
        val expected = lifted.modify(f)(s)
        List(o.modify(f)(s) === expected, (o: Bi[S, Int]).modify(f)(s) === expected)
      }
    (for o <- implied.toList; s <- sources; r <- one(o, s) yield r).reduce(_ and _)

  import ConditionalFixtures.listLens

  val lists = List(Nil, List(-1, 2), List(3, 4))
  val ports = List("8080", "65535", "junk")
  val rightL = Prism[Either[String, List[Int]], List[Int]](_.left.map(Left(_)), Right(_))
  def pickRight[L, R] = Prism.optional[Either[L, R], R](_.toOption, Right(_))
  val rightPick = pickRight[String, List[Int]]
  val reversedL = Iso[List[Int], List[Int], List[Int], List[Int]](_.reverse, _.reverse)

  val firstRow = Optional[List[List[Int]], List[List[Int]], List[Int], List[Int]](
    g => g.headOption.toRight(g),
    (g, r) => r :: g.drop(1),
  )

  "a total outer andThen a ConditionalOptional or Affine-carrier fallible optic" >> {
    ConditionalMode
      .values
      .toList
      .map { m =>
        val inner = checkedHead(m)
        val generic: Bi[List[Int], Int] = inner
        val pairs = lists.map(("x", _))
        val eithers = Left("l") :: lists.map(Right(_))
        val grids = Nil :: lists.map(List(_))
        agrees(pairs, listLens.conditional[String].andThen(inner))(
          listLens.andThen(inner),
          listLens.andThen(generic),
        ).and(
          agrees(eithers, rightL.conditional[String].andThen(inner))(
            rightL.andThen(inner),
            rightL.andThen(generic),
          )
        ).and(
          agrees(eithers, rightPick.conditional[String].andThen(inner))(
            rightPick.andThen(inner),
            rightPick.andThen(generic),
          )
        ).and(
          agrees(lists, reversedL.conditional[String].andThen(inner))(
            reversedL.andThen(inner),
            reversedL.andThen(generic),
          )
        ).and(
          agrees(grids, firstRow.conditional[String].andThen(inner))(
            firstRow.andThen(inner),
            firstRow.andThen(generic),
          )
        )
      }
      .reduce(_ and _)
  }

  "a total outer andThen a ConditionalPrism" >> {
    val second = Lens[(Int, String), String](_._2, (p, s) => (p._1, s))
    val right = Prism[Either[Int, String], String](_.left.map(Left(_)), Right(_))
    val rightPick = pickRight[Int, String]
    val reversed = Iso[String, String, String, String](_.reverse, _.reverse)
    val first = Optional[List[String], List[String], String, String](
      l => l.headOption.toRight(l),
      (l, x) => x :: l.drop(1),
    )
    agrees(ports.map((1, _)), second.conditional[String].andThen(port))(second.andThen(port))
      .and(
        agrees(Left(1) :: ports.map(Right(_)), right.conditional[String].andThen(port))(
          right.andThen(port)
        )
      )
      .and(
        agrees(Left(1) :: ports.map(Right(_)), rightPick.conditional[String].andThen(port))(
          rightPick.andThen(port)
        )
      )
      .and(agrees(ports, reversed.conditional[String].andThen(port))(reversed.andThen(port)))
      .and(
        agrees(Nil :: ports.map(List(_)), first.conditional[String].andThen(port))(
          first.andThen(port)
        )
      )
  }

  "a traversal andThen a fallible inner is the all-or-nothing traversal" >> {
    val writes = List[Int => Conditional[String, Int]](_ + 1, _ => -1)
    val grids = List(Nil, List(List(1), List(2)), List(List(1), Nil), List(List(-1), List(2)))
    val rows = List(List("80", "81"), List("80", "junk"), List("80", "65535"))
    val each = Traversal.each[List, List[Int]]
    val eachPort = Traversal.each[List, String].andThen(port)
    val liftedPort = Traversal.each[List, String].conditional[String].andThen(port)
    val heads = for m <- ConditionalMode.values.toList; g <- grids; f <- writes
    yield each.andThen(checkedHead(m)).modify(f)(g) === eachCheckedHead(m).modify(f)(g)
    val portRows = for r <- rows; f <- writes
    yield eachPort.modify(f)(r) === liftedPort.modify(f)(r)
    (heads ++ portRows).reduce(_ and _)
  }

  // ---- The fallible read: `optic.read` and `CanRead` -------------------------------------------

  "read gives the three outcomes flat: Some, the rejection, None for a lenient miss" >> {
    val strict = checkedHead(ConditionalMode.Strict)
    val lenient = checkedHead(ConditionalMode.Lenient)
    (strict.read(List(3, 4)) === Some(3))
      .and(strict.read(Nil) === no("empty"))
      .and(strict.read(List(-1)) === no("corrupt: -1"))
      .and(lenient.read(Nil) === None)
      .and(lenient.read(List(-1)) === no("corrupt: -1"))
  }

  "read on a fallible prism" >> {
    (port.read("8080") === Some(8080)).and(port.read("junk") === no("not a port: junk"))
  }

  "read through a chain names the optic that did not read, fused and generic" >> {
    val fused = street.andThen(name)
    val generic = (street: Bi[Address, Street]).andThen(name: Bi[Street, String])
    (fused.read(hit) === Some("elm"))
      .and(fused.read(miss) === no("no street"))
      .and(generic.read(hit) === Some("elm"))
      .and(generic.read(miss) === no("no street"))
  }

  "CanRead: the subject-first read and a capability-taking signature" >> {
    given ConditionalOptional[Address, String, Street] = street
    def streetName[S](s: S)(using CanRead[S, String, Street]): Either[List[String], String] =
      s.read[String, Street].toEither.left.map(_.toChain.toList).map(_.fold("-")(_.name))
    (hit.read[String, Street] === Some(Street("elm")))
      .and(miss.read[String, Street] === no("no street"))
      .and(streetName(hit) === Right("elm"))
      .and(streetName(miss) === Left(List("no street")))
  }

  "read on a traversal, and a missing CanRead, are compile errors that say why" >> {
    import scala.compiletime.testing.typeCheckErrors
    val onTraversal = typeCheckErrors("""
        import dev.constructive.eo.optics.Traversal
        Traversal.each[List, Int].conditional[String].read(List(1))
      """).map(_.message)
    val noGiven = typeCheckErrors("""
        import dev.constructive.eo.*
        "x".read[String, Int]
      """).map(_.message)
    (onTraversal.exists(_.contains("A Traversal or Fold has many foci")) must beTrue)
      .and(noGiven.exists(_.contains("No CanRead[String, String, Int]")) must beTrue)
  }
