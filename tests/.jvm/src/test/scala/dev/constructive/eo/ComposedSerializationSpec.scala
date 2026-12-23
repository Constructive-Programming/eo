package dev.constructive.eo

import optics.{GetReplaceLens, Getter, Lens, Optional}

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
      "lens" -> host.lens,
      "splitLens" -> host.splitLens,
      "optional" -> host.optional,
      "optionalLens" -> host.optionalLens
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

  def getter = Getter[(Int, String), Int](_._1).andThen(Getter[Int, Int](_ + 1))
  def lens = outer.andThen(first)
  def splitLens = Lens.first[(Int, String), Int].andThen(Lens.first[Int, String])
  def optional = positive.andThen(positive)
  def optionalLens = positivePair.andThen(first)
