package dev.constructive.eo
package optics

import cats.Representable

import data.GlassF

/** An [[Optic]] whose focus is a total tabulation over a fixed index type `I`: a Glass. Reads
  * address one coordinate ([[at]]); writes supply a value for every coordinate ([[modify]],
  * [[replace]]). Composition with another `Indexed` ([[andThen]]) takes the PRODUCT index `(I, J)`
  * and reaches every nested coordinate, rather than a shared-index diagonal.
  *
  * The carrier is [[dev.constructive.eo.data.GlassF]]`[I] = (context: X, values: I => A)`: `to`
  * splits a source into a residual context `X` and a tabulation, and `from` rebuilds the target
  * from a context and new values. Constructors implement only `to` / `from`; nothing else stores
  * state. [[Indexed.Grate]] / [[Indexed.PGrate]] are the context-free (`X = Unit`) specialisations,
  * and [[Indexed.representable]] builds one from a cats `Representable`.
  *
  * A lawful glass is an isomorphism `S <-> (X, I => A)`: `from(to(s))` recovers the source, and
  * `to(from(bundle))` recovers the context and supplied tabulation pointwise — including bundles
  * not obtained from `to`. Polymorphic glasses require the corresponding target-side decomposition
  * to state the second law. Context equality, like function equality, is observational; it need not
  * be Scala `==`.
  *
  * Implementations and tabulations must be pure. Composition derives inner contexts lazily at each
  * outer index, with no enumeration, coordinate comparison, sampling, or memoization. An empty
  * index is therefore valid. The laws are obligations on constructors, not enforced by this trait's
  * types.
  *
  * Current limits: there is no `AssociativeFunctor[GlassF[I]]` (same-index composition would read
  * only the diagonal), no `Composer` bridge between `GlassF` and the other carriers, and no `zip` /
  * `collect`. Composition does not normalise `Unit` contexts: composing two Grates gives a context
  * of `(Unit, I => Unit)`, not `Unit`, so the result is not an [[Indexed.Grate]].
  *
  * @tparam I
  *   the fixed index type; `at`, `modify`, `replace` and the composed grid all address it.
  *
  * @groupname ops Coordinate-addressable operations
  */
trait Indexed[S, T, A, B, I] extends Optic[S, T, A, B, GlassF[I]]:
  outer =>

  /** Read one coordinate. This is not a single-coordinate setter: arbitrary indexes do not come
    * with a notion of coordinate equality.
    *
    * @group ops
    */
  def at(i: I): S => A = s => to(s).values(i)

  /** Rewrite every coordinate with its own index visible to the function, preserving the context
    * returned by this source's `to`.
    *
    * @group ops
    */
  def modify(f: (I, A) => B): S => T = s =>
    val bundle = to(s)
    from((context = bundle.context, values = (i: I) => f(i, bundle.values(i))))

  /** Broadcast to the whole index space, including every coordinate of a composed grid.
    *
    * @group ops
    */
  def replace(value: B): S => T = s =>
    val bundle = to(s)
    from((context = bundle.context, values = (_: I) => value))

  /** Full-grid composition. Index and context reassociation, rather than literal type equality,
    * relate the two groupings of a three-level composition. Unit axes are not normalized away.
    *
    * Round-trip proof for lawful monomorphic components: write `outer.to(s) = (x, a)` and
    * `inner.to(a(i)) = (y(i), c(i))`. Applying `from` to this bundle gives
    * `outer.from((x, i => inner.from((y(i), c(i))))) = outer.from((x, a)) = s`. Conversely, for ANY
    * `(x, y)` and grid `w`, `from` uses rows `b(i) = inner.from((y(i), j => w(i,j)))`. The outer
    * law recovers `(x, b)`; the inner law recovers `(y(i), j => w(i, j))` at every `i`, so the
    * composite recovers `((x, y), w)`. No context obtained from an earlier grid is cached. Both
    * three-level groupings reconstruct as
    * `outer.from((x, i => middle.from((y(i), j => inner.from((z(i,j), k => w(i,j,k)))))))`; their
    * `to` operations recover the same contexts and focus after reassociation. The same argument
    * applies to paired source/target algebras for polymorphic composition.
    */
  def andThen[C, D, J](
      inner: Indexed[A, B, C, D, J]
  ): Indexed.Aux[S, T, C, D, (I, J), (outer.X, I => inner.X)] =
    new Indexed[S, T, C, D, (I, J)]:
      type X = (outer.X, I => inner.X)

      def to(s: S): GlassF[(I, J)][X, C] =
        val bundle = outer.to(s)
        val rows: I => GlassF[J][inner.X, C] = i => inner.to(bundle.values(i))
        (
          context = (bundle.context, (i: I) => rows(i).context),
          values = (ij: (I, J)) => rows(ij._1).values(ij._2)
        )

      def from(xd: GlassF[(I, J)][X, D]): T =
        val context = xd.context
        val grid = xd.values
        outer.from(
          (
            context = context._1,
            values = (i: I) =>
              inner.from(
                (
                  context = context._2(i),
                  values = (j: J) => grid((i, j))
                )
              )
          )
        )

/** Constructors and type aliases for [[Indexed]]: [[Indexed.apply]] (a user-written `to` / `from`
  * algebra), [[Indexed.representable]] / [[Indexed.representableP]] (tabulation through a cats
  * `Representable`), [[Indexed.iso]] and [[Indexed.unit]] (one `Unit` coordinate), and the
  * [[Indexed.Aux]], [[Indexed.PGrate]] and [[Indexed.Grate]] aliases.
  */
object Indexed:

  type Aux[S, T, A, B, I, X0] = Indexed[S, T, A, B, I] { type X = X0 }

  /** The context-free specialization — the classical Grate shape (`X = Unit`), with the full-grid
    * index. [[Indexed!.andThen]] keeps its product context even when both inputs have `Unit`
    * context; there is no coercion that erases it.
    */
  type PGrate[S, T, A, B, I] = Aux[S, T, A, B, I, Unit]

  /** Monomorphic context-free specialization. */
  type Grate[S, A, I] = PGrate[S, S, A, A, I]

  /** User-written `to` / `from` algebra. The caller is responsible for the laws stated on
    * [[Indexed]].
    */
  def apply[S, T, A, B, I, X0](decompose: S => (X0, I => A))(
      assemble: (X0, I => B) => T
  ): Aux[S, T, A, B, I, X0] =
    new Indexed[S, T, A, B, I]:
      type X = X0
      def to(s: S): GlassF[I][X0, A] =
        val (x, k) = decompose(s)
        (context = x, values = k)
      def from(xa: GlassF[I][X0, B]): T = assemble(xa.context, xa.values)

  /** A cats `Representable` supplies precisely the two inverse tabulation operations needed here.
    * Passed explicitly so its path-dependent `Representation` is retained without another given.
    */
  def representableP[F[_], A, B](r: Representable[F]): PGrate[F[A], F[B], A, B, r.Representation] =
    apply[F[A], F[B], A, B, r.Representation, Unit](fa => ((), r.index(fa)))((_, values) =>
      r.tabulate(values),
    )

  /** Monomorphic tabulation, retaining the supplied instance's index type. */
  def representable[F[_], A](r: Representable[F]): Grate[F[A], A, r.Representation] =
    representableP[F, A, A](r)

  /** An Iso has one coordinate, not a broadcast over an arbitrary (possibly empty) index. The
    * functions must be inverse in the monomorphic case, or have matching target-side inverses in
    * the polymorphic case.
    */
  def iso[S, T, A, B](forward: S => A)(backward: B => T): PGrate[S, T, A, B, Unit] =
    apply[S, T, A, B, Unit, Unit](s => ((), _ => forward(s)))((_, values) => backward(values(())))

  /** Identity algebra on a single `Unit` coordinate, including type-changing writes. */
  def unit[A, B]: PGrate[A, B, A, B, Unit] = iso[A, B, A, B](identity)(identity)
