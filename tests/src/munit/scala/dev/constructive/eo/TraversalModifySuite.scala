package dev.constructive.eo

import scala.collection.immutable.ArraySeq

import cats.instances.lazyList.given
import cats.instances.list.given
import cats.instances.option.given
import cats.instances.vector.given
import org.scalacheck.{Arbitrary, Cogen, Prop}

import compose.Composer
import data.{Conditional, MultiFocus, MultiFocusK, PSVec}
import optics.{GetReplaceLens, Iso, Lens, Optic, Optional, Prism, Traversal}

/** `Traversal.modify` rewrites its source directly, while `modifyF` and any generic consumer go
  * through the carrier's `to` / `from`. Both must give the same result, and visit the foci in the
  * same order.
  */
class TraversalModifySuite extends munit.ScalaCheckSuite:

  private val second = Lens[(Int, Int), Int](_._2, (s, a) => (s._1, a))
  private val split = Lens.second[Int, Int]
  private val negate = Iso[Int, Int, Int, Int](-_, -_)
  private val even = Prism[Int, Int](n => Either.cond(n % 2 == 0, n / 2, n), _ * 2)
  private val firstOf = Prism.optional[Either[Int, Int], Int](_.left.toOption, Left(_))

  private val positive =
    Optional[Int, Int, Int, Int](n => Either.cond(n > 0, n, n), { case (_, n) => n })

  private val list = Traversal.each[List, Int]

  /** `modify` against the generic extension, which only knows the carrier. */
  private def agrees[S: Arbitrary, T](name: String, t: Traversal[S, T, Int, Int]): Unit =
    val carrier: Optic[S, T, Int, Int, MultiFocus[PSVec]] = t
    property(s"$name: modify agrees with the carrier route"):
      Prop.forAll { (s: S, f: Int => Int) =>
        val direct, routed = List.newBuilder[Int]
        val viaDirect = t.modify { a => direct += a; f(a) }(s)
        val viaCarrier = carrier.modify { a => routed += a; f(a) }(s)
        assertEquals(viaDirect, viaCarrier)
        assertEquals(direct.result(), routed.result())
        assertEquals(t.replace(7)(s), carrier.replace(7)(s))
      }

  test("a given Traversal next to a given Lens leaves CanModify to the lens"):
    given GetReplaceLens[(Int, Int), (Int, Int), Int, Int] = second
    given both: Traversal[(Int, Int), (Int, Int), Int, Int] =
      Traversal.two[(Int, Int), (Int, Int), Int, Int](_._1, _._2, (_, _))
    assertEquals((1, 2).modify[Int](_ + 1), (1, 3))
    assertEquals(both.modify(_ + 1)((1, 2)), (2, 3))

  test("the CanModify derived from a Traversal takes the direct path"):
    given Traversal[LazyList[Int], LazyList[Int], Int, Int] = Traversal.each[LazyList, Int]
    // the carrier would force every element here
    assertEquals(LazyList.from(1).modify[Int](_ * 2).take(3).toList, List(2, 4, 6))

  agrees("List", list)
  agrees("Vector", Traversal.each[Vector, Int])
  agrees("Option", Traversal.each[Option, Int])
  agrees("ArraySeq", Traversal.each[ArraySeq, Int])
  agrees("fixed arity", Traversal.two[(Int, Int), (Int, Int), Int, Int](_._1, _._2, (_, _)))
  agrees("each ∘ lens", Traversal.each[List, (Int, Int)].andThen(second))
  agrees("each ∘ split lens", Traversal.each[List, (Int, Int)].andThen(split))
  agrees("each ∘ iso", list.andThen(negate))
  agrees("each ∘ prism", list.andThen(even))
  agrees("each ∘ optional prism", Traversal.each[ArraySeq, Either[Int, Int]].andThen(firstOf))
  agrees("each ∘ optional", list.andThen(positive))
  agrees("each ∘ each", Traversal.each[List, Vector[Int]].andThen(Traversal.each[Vector, Int]))
  agrees("lens ∘ each", Lens.second[Int, List[Int]].andThen(list))
  agrees(
    "prism ∘ each",
    Prism.optional[Option[List[Int]], List[Int]](identity, Some(_)).andThen(list)
  )
  agrees(
    "lens ∘ each ∘ optional ∘ prism",
    Lens.second[Int, List[Int]].andThen(list).andThen(positive).andThen(even),
  )

  // An inner lifted by a bridge eo did not write: it has nothing but `to` / `from`.
  agrees(
    "each ∘ foreign bridge",
    Traversal
      .each[List, (Int, Int)]
      .andThen(second)(using
        new Composer[Tuple2, MultiFocus[PSVec]]:
          def to[S, T, A, B](o: Optic[S, T, A, B, Tuple2]): Optic[S, T, A, B, MultiFocus[PSVec]] =
            val lifted = MultiFocusK.tuple2multifocusPSVec.to(o)
            new Optic[S, T, A, B, MultiFocus[PSVec]]:
              type X = lifted.X
              def to(s: S): MultiFocus[PSVec][X, A] = lifted.to(s)
              def from(b: MultiFocus[PSVec][X, B]): T = lifted.from(b)
      ),
  )

  test("a composed conditional traversal still writes all or nothing, keeping every refusal"):
    val checked =
      Traversal.each[List, List[Int]].conditional[String].andThen(list.conditional[String])
    def write(n: Int): Conditional[String, Int] =
      if n < 0 then Conditional.reject(s"negative $n") else n + 1
    assertEquals(
      checked.modify(write)(List(List(1), List(2, 3))).toEither,
      Right(List(List(2), List(3, 4)))
    )
    assertEquals(
      checked.modify(write)(List(List(1, -2), List(-3))).toEither.left.map(_.toChain.toList),
      Left(List("negative -2", "negative -3")),
    )

  test("ArraySeq of primitives keeps its elements when the focus type changes"):
    val shown = Traversal.pEach[ArraySeq, Int, String].modify(_.toString)(ArraySeq(1, 2, 3))
    assertEquals(shown.toList, List("1", "2", "3"))
