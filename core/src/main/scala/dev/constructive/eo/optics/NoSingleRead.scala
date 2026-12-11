package dev.constructive.eo
package optics

/** Mixed into the module traversals that are `scala.Dynamic` (eo-circe's `JsonTraversal`, the
  * jsoniter and avro traversals). On a traversal, the fallible read `read` does not apply: its
  * `PartialAccessor` evidence is missing, and the compiler would then fall through to `Dynamic` and
  * report a missing `applyDynamic`. This member turns that call into an error that says why.
  */
private[eo] trait NoSingleRead[S]:

  /** Always a compile error: a traversal has many foci, so no single focus to read. */
  inline def read(s: S): Nothing =
    scala
      .compiletime
      .error(
        "read needs a fallible optic with at most one focus. A traversal has many foci: fold them " +
          "(foldMap, headOption), or narrow the path to one focus first (.at(i))."
      )
