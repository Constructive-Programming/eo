package dev.constructive.eo.circe

/** One step on a [[JsonPrism]]'s flat navigation path — a field name or an array index.
  *
  * The path walker dispatches on the case to decide which of circe's representations to pierce:
  * `JsonObject` for named fields, or the underlying `Vector[Json]` for array indices.
  *
  * Public so users can read `PathStep` values off [[JsonFailure]] instances exposed by
  * [[JsonPrism]] / [[JsonTraversal]] reads and write rejections.
  */
enum PathStep:

  /** Descend into the named object field. */
  case Field(name: String)

  /** Descend into the array element at zero-based index `i`. */
  case Index(i: Int)

private[circe] object PathSteps:

  /** `path` with `step` appended, in a fresh array. Not `path :+ step`: on an array that summons a
    * `ClassTag` and copies reflectively, which nearly doubled the cost of building an optic.
    */
  def appended(path: Array[PathStep], step: PathStep): Array[PathStep] =
    val out = new Array[PathStep](path.length + 1)
    System.arraycopy(path, 0, out, 0, path.length)
    out(path.length) = step
    out
