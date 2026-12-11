package dev.constructive.eo.circe

import scala.compiletime.testing.typeCheckErrors

import org.specs2.mutable.Specification

/** `read` is the single-focus fallible read. A `JsonTraversal` is `Dynamic`, so without its
  * `NoSingleRead` guard a `read` call would be reported as a missing `applyDynamic`.
  */
class ReadOnTraversalSpec extends Specification:

  "read on a JsonTraversal is a compile error that says why" >> {
    val msgs = typeCheckErrors("""
        import dev.constructive.eo.circe.codecPrism
        import io.circe.Json
        codecPrism[Vector[Int]].each.read(Json.Null)
      """).map(_.message)
    msgs.exists(_.contains("A traversal has many foci")) must beTrue
  }

  "read on one element of the same path compiles" >> {
    typeCheckErrors("""
        import dev.constructive.eo.circe.codecPrism
        import io.circe.Json
        codecPrism[Vector[Int]].at(0).read(Json.Null)
      """) must beEmpty
  }
