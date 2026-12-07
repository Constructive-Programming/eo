package dev.constructive.eo

/** Spark 4 optics over symbolic `Column` expressions. [[dev.constructive.eo.spark.Col]] is a typed
  * `Column`; [[dev.constructive.eo.spark.ColumnOptics]] builds Lenses, Optionals, Modifys and
  * Getters on it (struct fields, map keys, array elements, casts, JSON), and
  * `ColumnOptics.path[S](_.a.b)` derives a path from a selector.
  * [[dev.constructive.eo.spark.DatasetOptics]] applies those optics to whole `Dataset`s
  * (`modifyAll`, `getAll`, `filterHits`, `joinOn`, …); [[dev.constructive.eo.spark.Schemas]],
  * [[dev.constructive.eo.spark.Rows]] and [[dev.constructive.eo.spark.Variants]] are session-free
  * optics over `DataType`, `Row` and `VariantVal` values;
  * [[dev.constructive.eo.spark.SparkEncoders]] derives encoders that run over Spark Connect.
  */
package object spark
