package dev.constructive.eo

import cats.instances.list.given
import cats.instances.option.given

import optics.{
  AffineFold,
  BijectionIso,
  Fold,
  GetReplaceLens,
  Getter,
  Lens,
  MendTearPrism,
  Modify,
  Optic,
  Optional,
  PickMendPrism,
  Review,
  Traversal,
  Unfold
}

/** `Optic` is `Serializable`, and a composed one must stay so wherever it is built.
  *
  * JVM-only (`.jvm`): Scala.js and Scala Native have no Java serialization.
  */
class ComposedSerializationSpec extends Specification:

  // covers: the classes `andThen` writes at a compose site keep `Optic`'s `Serializable` promise —
  // built inside a host that is not serializable, they must not capture it
  "Composed optics serialize, and do not capture the enclosing instance" >> {
    val host = new ComposeHost
    List(
      "getter" -> host.getter,
      "getterField" -> host.getterField,
      "iso" -> host.iso,
      "review" -> host.review,
      "reviewIso" -> host.reviewIso,
      "reviewUnfold" -> host.reviewUnfold,
      "unfold" -> host.unfold,
      "unfoldReview" -> host.unfoldReview,
      "unfoldIso" -> host.unfoldIso,
      "affineFold" -> host.affineFold,
      "modify" -> host.modify,
      "tearPrism" -> host.tearPrism,
      "pickPrism" -> host.pickPrism,
      "lens" -> host.lens,
      "splitLens" -> host.splitLens,
      "optional" -> host.optional,
      "optionalLens" -> host.optionalLens,
      "getterLens" -> host.getterLens,
      "affineLens" -> host.affineLens,
      "foldFold" -> host.foldFold,
      "eachGetter" -> host.eachGetter,
      "eachLens" -> host.eachLens,
      "prismEach" -> host.prismEach,
      "lensModify" -> host.lensModify,
      "fallible" -> host.fallible,
      "genericLens" -> host.genericLens,
      "genericPrism" -> host.genericPrism,
      "genericOptional" -> host.genericOptional,
      "genericIso" -> host.genericIso,
    )
      .filter((_, o) => scala.util.Try(roundTrip(o)).isFailure)
      .map(_._1) === Nil
  }

  private def roundTrip[O <: Serializable](o: O): O =
    val bytes = new java.io.ByteArrayOutputStream
    new java.io.ObjectOutputStream(bytes).writeObject(o)
    new java.io.ObjectInputStream(new java.io.ByteArrayInputStream(bytes.toByteArray))
      .readObject()
      .asInstanceOf[O]

/** Composes inside a class that is not `Serializable`, for the capture check above. */
final private class ComposeHost:

  private val first =
    new GetReplaceLens[(Int, String), (Int, String), Int, Int](_._1, (s, a) => (a, s._2))

  private val outer =
    new GetReplaceLens[((Int, String), Int), ((Int, String), Int), (Int, String), (Int, String)](
      _._1,
      (s, a) => (a, s._2),
    )

  private val positive = optionalFrom(1)

  private val positivePair: Optional[(Int, String), (Int, String), (Int, String), (Int, String)] =
    Optional(p => if p._1 > 0 then Right(p) else Left(p), (_, p) => p)

  private val length = Getter[Int, Int](_ + 1)
  private val shift = new BijectionIso[Int, Int, Int, Int](_ + 1, _ - 1)
  private val build = Review[Int, Int](_ + 1)
  private val total = Unfold[Int, Int, Option](_.getOrElse(0))
  private val some = AffineFold[Int, Int](Option(_))
  private val write = Modify[Int, Int, Int, Int](f => f)
  private val tear = new MendTearPrism[Int, Int, Int, Int](Right(_), identity)
  private val pick = new PickMendPrism[Int, Int, Int](Option(_), identity)

  def getterField = length.andThen(length)
  def iso = shift.andThen(shift)
  def review = build.andThen(build)
  def reviewIso = build.andThen(shift)
  def reviewUnfold = build.andThen(total)
  def unfold = total.andThen(total)
  def unfoldReview = total.andThen(build)
  def unfoldIso = total.andThen(shift)
  def affineFold = some.andThen(some)
  def modify = write.andThen(write)
  def tearPrism = tear.andThen(tear)
  def pickPrism = pick.andThen(pick)
  def getter = Getter[(Int, String), Int](_._1).andThen(Getter[Int, Int](_ + 1))
  def lens = outer.andThen(first)
  def splitLens = Lens.first[(Int, String), Int].andThen(Lens.first[Int, String])
  def optional = positive.andThen(positive)
  def optionalLens = positivePair.andThen(first)

  private val refusing = Optional.conditional[Int, String, Int](Right(_), (_, n) => n)
  private val list = Fold[List, List[Int]]
  private val each = Traversal.each[List, (Int, String)]
  private val whole = new PickMendPrism[List[Int], List[Int], List[Int]](Option(_), identity)

  def getterLens = Getter[((Int, String), Int), (Int, String)](_._1).andThen(first)
  def affineLens = AffineFold[((Int, String), Int), (Int, String)](p => Some(p._1)).andThen(first)
  def foldFold = list.andThen(Fold[List, Int])
  def eachGetter = each.andThen(Getter[(Int, String), Int](_._1))
  def eachLens = each.andThen(first)
  def prismEach = whole.andThen(Traversal.each[List, Int])
  def lensModify = first.andThen(write)
  def fallible = first.andThen(refusing)

  private type Plain[A, F[_, _]] = Optic[A, A, A, A, F]

  private val plainLens: Plain[Int, Tuple2] = Lens[Int, Int](identity, (_, a) => a)
  private val plainPrism: Plain[Int, Either] = tear
  private val plainOptional: Plain[Int, data.Affine] = positive
  private val plainIso: Plain[Int, data.Direct] = shift

  def genericLens = plainLens.andThen(plainLens)
  def genericPrism = plainPrism.andThen(plainPrism)
  def genericOptional = plainOptional.andThen(plainOptional)
  def genericIso = plainIso.andThen(plainIso)
