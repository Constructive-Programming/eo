package dev.constructive.eo

import scala.annotation.{compileTimeOnly, unused}

/** Opt-in copy-builder syntax: several path assignments in one block, rebuilt with ONE constructor
  * call per product node.
  *
  * {{{
  * import dev.constructive.eo.edit.*
  *
  * alice.edit: root =>
  *   root.name := "Alice2"
  *   root.address.zip.code := "7890"
  *   root.shape.pick[Circle].radius := 3.0
  *   root.tags.each.name := "Peter"
  *   root.tags.each.name ~> ("Hi " + _)
  *   root.tags.each ~> (t => t.copy(name = t.name.toUpperCase))
  *   root.name.when(_.isEmpty) := "anonymous"
  *   root.address.street ~> (s => s.toLowerCase)
  * }}}
  *
  * The block is compile-time only: the macro reads each `path := value` / `path ~> f` statement,
  * drops the assignment calls (and the path expressions), and emits a single nested construction.
  * Values and functions are evaluated once each, in written order; untouched fields are read from
  * the source.
  *
  * A block needs an anchor because Scala typechecks the argument BEFORE the macro runs: a bare
  * `name := "Alice2"` has no `name` in scope. The anchor (`root`) is the source value itself, so
  * `:=` only needs the field's type — `root.name := 42` is a type error, not a silent write.
  *
  * This is a copy builder, not an optic: it does not decouple the description of an update from the
  * value being updated. For a reusable focus, derive a `Lens` / `Traversal` instead.
  */
package object edit:

  /** Replaces the value at a path inside [[edit]]: `root.name := "Alice2"`. The macro drops the
    * call, so anything that survives to the back end is a misuse.
    */
  extension [A](value: A)

    @compileTimeOnly(
      "`:=` is only meaningful inside `edit { root => ... }`; use `root.field := value` there, "
        + "or `replace` / `copy` elsewhere."
    )
    def :=(assigned: A): Unit = ()

  /** Rewrites the value at a path with a function of the current value:
    * `root.address.street ~> (s => s.toLowerCase)`.
    *
    * Scala has no definable infix `:` (it parses as a type ascription), and overloading `:=` with a
    * function would give every right-hand side an `A | (A => A)` expected type — which breaks type
    * inference inside ordinary expressions — so the modify form has its own operator.
    */
  extension [A](value: A)

    @compileTimeOnly(
      "`~>` is only meaningful inside `edit { root => ... }`; use `root.field ~> (x => ...)` there."
    )
    def ~>(f: A => A): Unit = ()

  /** Applies the rest of the path only when the current value satisfies `predicate`:
    * `root.name.when(_.startsWith("A")) := "Bob"` leaves the name untouched otherwise.
    * `root.items.each.when(_.nonEmpty) := …` updates only matching elements (the others pass
    * through) — the filtering traversal. Chained `when`s require every predicate.
    */
  extension [S](value: S)

    @compileTimeOnly(
      "`when` is only meaningful inside `edit { root => ... }`, as "
        + "`root.field.when(predicate) := value`."
    )
    def when(@unused predicate: S => Boolean): S = value

  /** Descends into one case of a sum: `root.shape.pick[Circle].radius := 3.0` rewrites the radius
    * when the shape is a `Circle` and leaves every other case untouched. `A` must be a direct case
    * of the sum at that path (enum, sealed hierarchy, or union type).
    */
  extension [S](value: S)

    @compileTimeOnly(
      "`pick` is only meaningful inside `edit { root => ... }`, as "
        + "`root.field.pick[Case].field := value`."
    )
    def pick[A <: S]: A = value.asInstanceOf[A]

  /** Element focus of a container: `root.items.each` is the `A` of `F[A]`, so further path steps
    * apply to every element (`root.items.each.name := "Peter"`,
    * `root.items.each.name ~> ("Hi " + _)`) and `root.items.each ~> (a => ...)` maps whole
    * elements. The container is rebuilt with `cats.Functor[F]` (required at the call site,
    * re-summoned by the macro).
    */
  extension [F[_], A](container: F[A])(using @unused functor: cats.Functor[F])

    @compileTimeOnly(
      "`each` is only meaningful inside `edit { root => ... }`, as "
        + "`root.field.each.name := value` or `root.field.each ~> (a => ...)`."
    )
    def each: A = null.asInstanceOf[A]

  /** Rewrite several paths of `source` in one pass: `source.edit: root => root.a := x; ...`
    *
    * Every assignment must be a standalone statement of the block and its left-hand side must be a
    * path from the lambda parameter (`root.a.b`, `root.sum.pick[Case].field`,
    * `root.list.each.name`). Intermediate fields must be case classes; a sum is entered with
    * `pick`, a container is mapped with `each` and any steps after it apply per element. Duplicate
    * paths and a field assigned both as a whole and field by field are compile errors.
    */
  extension [S](source: S)

    inline def edit(inline body: S => Unit): S =
      ${ EditMacro.editImpl[S]('source, 'body) }
