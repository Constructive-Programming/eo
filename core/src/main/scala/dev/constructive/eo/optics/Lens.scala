package dev.constructive.eo
package optics

import cats.Functor

/** Monomorphic `Lens` — an alias for [[PLens]], the sealed base of both concrete lens classes
  * ([[GetReplaceLens]], [[SplitCombineLens]] / [[SimpleLens]]), not for the generic
  * `Optic[S, S, A, A, Tuple2]`. Ascribing `val ageL: Lens[Person, Int] = …` keeps the fused `get` /
  * `modify` / `replace` / `modifyF` members, the fused [[Optic.andThen]] and the capability mixins
  * statically visible.
  */
type Lens[S, A] = PLens[S, S, A, A]

/** Constructors for `Lens` — the always-present single-focus optic, backed by `Tuple2`. Every
  * constructor returns a concrete subclass of [[PLens]] ([[GetReplaceLens]] here, [[SimpleLens]]
  * from [[first]] / [[second]] and the `eo-generics` macro). Consuming signatures should still
  * demand a capability (`CanGet[S, A]`, `CanModify[S, A]`, …) rather than a concrete optic type. A
  * lens reads a field via `get(s)` and rewrites it via `modify` / `replace`. The `eo-generics`
  * module's `lens[S](_.field)` macro derives both.
  */
object Lens:
  import Function.uncurried

  /** Polymorphic constructor — allows `S` and `T` to differ.
    *
    * @group Constructors
    */
  def pLens[S, T, A, B](get: S => A, enplace: (S, B) => T) =
    GetReplaceLens(get, enplace)

  /** Monomorphic constructor (`S = T`, `A = B`).
    *
    * @group Constructors
    *
    * @example
    *   {{{
    * case class Person(name: String, age: Int)
    * val ageL = Lens[Person, Int](_.age, (p, a) => p.copy(age = a))
    *   }}}
    */
  def apply[S, A](get: S => A, enplace: (S, A) => S) =
    pLens[S, S, A, A](get, enplace)

  /** `Representable[F]` (`F[A] ≅ Representation => A`) as a lawful Lens into ONE position: `get =
    * index(fa)(r)`, and the write rebuilds via `tabulate` with every other position read back from
    * the original — siblings survive, all three Lens laws hold. A Lens into a function's value at a
    * point, or position `r` of any tabulated shape — the one optic no whole-container bridge
    * ([[Traversal.each]], [[Modify.functor]], [[Indexed.representable]]) can produce.
    *
    * Lawful provided `==` is meaningful on `Representation` (it keys the rebuild).
    *
    * @group Constructors
    */
  def representable[F[_], A](using
      R: cats.Representable[F]
  )(r: R.Representation): GetReplaceLens[F[A], F[A], A, A] =
    Lens[F[A], A](
      fa => R.index(fa)(r),
      (fa, a) => R.tabulate(x => if x == r then a else R.index(fa)(x)),
    )

  /** Curried variant — accepts `replace: A => S => S` instead of `(S, A) => S`.
    *
    * @group Constructors
    */
  def curried[S, A](get: S => A, replace: A => S => S) =
    pLens[S, S, A, A](get, (s, a) => replace(a)(s))

  /** Polymorphic counterpart to [[curried]].
    *
    * @group Constructors
    */
  def pCurried[S, T, A, B](get: S => A, replace: B => S => T) =
    pLens(get, uncurried(replace))

  /** Lens focusing the first element of a `Tuple2`. Returns a [[SimpleLens]] so `place` /
    * `transfer` / `transform` land without extra evidence (`S = T`, `A = B`).
    *
    * @group Constructors
    */
  def first[A, B] =
    SimpleLens[(A, B), A, B](
      _._1,
      _.swap,
      (b, a) => (a, b),
    )

  /** Lens focusing the second element of a `Tuple2`.
    *
    * @group Constructors
    */
  def second[A, B] =
    SimpleLens[(A, B), B, A](
      _._2,
      identity,
      (a, b) => (a, b),
    )

/** The shared core of both concrete lens classes: a total read `get` plus the write `enplace`, from
  * which every capability a lens has is one fused line — `get` (and `foldMap`, which [[CanGet]]
  * derives from it), `modify` / `replace` and the `Functor`-gated `modifyF`. The two classes differ
  * only in what they store and in their carrier view (`to` / `from`): [[GetReplaceLens]] keeps the
  * whole source as the leftover, [[SplitCombineLens]] the complement its splitter returns.
  */
sealed abstract class PLens[S, T, A, B](read: S => A, val enplace: (S, B) => T)
    extends Total[S, T, A, B, Tuple2, Functor]:
  def get(s: S): A = read(s)

  type Kept = S

  private[optics] inline def foldHit[R](s: S)(inline miss: T => R)(inline hit: (S, A) => R): R =
    hit(s, get(s))

  private[optics] inline def close(s: S, b: B): T = enplace(s, b)
  private[optics] inline def put(s: S, b: B): T = enplace(s, b)
  private[optics] inline def writeAt(s: S)(inline f: A => B): T = modifyAt(s, f)

  override inline def replace(b: B): S => T = s => enplace(s, b)

  /** One read, then the write: the kernel behind [[modify]], taking the source directly so a
    * `modify(f)(s)` call site allocates no `S => T` closure. [[SplitCombineLens]] overrides it to
    * split once instead of reading the focus and then splitting.
    */
  def modifyAt(s: S, f: A => B): T = enplace(s, f(get(s)))

  /** `inline`, like `Optional.modify`: `lens.modify(f)(s)` reduces to `modifyAt(s, f)`. */
  inline def modify(f: A => B): S => T = s => modifyAt(s, f)

  /** Fused effectful modify — reads the focus and maps the write straight over the effect, no
    * `(X, A)` carrier tuple and no `ForgetfulTraverse` hop. Makes the lens its own
    * `CanModifyF[…, Functor]`, so a capability call dispatches here rather than through the derived
    * wrapper. [[SplitCombineLens]] overrides it to split once.
    */
  def modifyF[G[_]](f: A => G[B])(using G: Functor[G] & Functor[G]): S => G[T] =
    s => G.map(f(get(s)))(b => enplace(s, b))

/** Concrete lens storing `get` and `enplace` directly; [[Optic.andThen]] bypasses the `Tuple2`
  * carrier entirely. Returned by every `Lens.*` constructor so hand-written lenses pick up the
  * fused hot path automatically.
  */
class GetReplaceLens[S, T, A, B](
    read: S => A,
    enplace: (S, B) => T,
) extends PLens[S, T, A, B](read, enplace):
  type X = S
  def to(s: S): (S, A) = (s, get(s))
  def from(pair: (S, B)): T = enplace(pair._1, pair._2)

/** Polymorphic split-combine lens — splitter `S => (XA, A)` + combiner `(XA, B) => T`, surfacing
  * the complement as `X = XA`; a write splits once and combines. Does not ship `place` / `transfer`
  * (would require a `T => (XA, B)` evidence that isn't recoverable when `T ≠ S`); callers route
  * through the generic [[Optic]] extensions when the evidence is available.
  */
class SplitCombineLens[S, T, A, B, XA](
    read: S => A,
    val split: S => (XA, A),
    val combine: (XA, B) => T,
) extends PLens[S, T, A, B](read, (s, b) => combine(split(s)._1, b)):
  type X = XA
  def to(s: S): (XA, A) = split(s)
  def from(pair: (XA, B)): T = combine(pair._1, pair._2)

  /** One split: the complement and the focus from the same read. */
  override def modifyAt(s: S, f: A => B): T =
    val p = split(s)
    combine(p._1, f(p._2))

  /** One split, then `combine` mapped over the effect. */
  override def modifyF[G[_]](f: A => G[B])(using G: Functor[G] & Functor[G]): S => G[T] =
    s =>
      val p = split(s)
      G.map(f(p._2))(combine(p._1, _))

/** Monomorphic split-combine lens (`S = T`, `A = B`). The matched source / target lets the `to`
  * splitter double as the `T => (X, A)` evidence the mutation extensions need, so `place` /
  * `transfer` land on the class body directly. Used by [[Lens.first]], [[Lens.second]], and the
  * `eo-generics` `lens[S](_.field)` macro.
  */
final class SimpleLens[S, A, XA](
    get: S => A,
    split: S => (XA, A),
    combine: (XA, A) => S,
) extends SplitCombineLens[S, S, A, A, XA](get, split, combine):

  /** Overwrite the focus in an already-built `S` — the class-level twin of the generic
    * `Optic.place` extension, with the `T => (X, A)` evidence supplied by `split`.
    */
  inline def place(a: A): S => S =
    s =>
      val (x, _) = to(s)
      combine(x, a)

  /** Lift a `C => A` into a focus overwrite — the class-level twin of the generic `Optic.transfer`
    * extension.
    */
  inline def transfer[C](f: C => A): S => C => S =
    s =>
      c =>
        val (x, _) = to(s)
        combine(x, f(c))

/** Companion for [[SimpleLens]]. Hands out a `transformEvidence` given so the generic
  * `Optic.transform` / `.place` / `.transfer` extensions pick up the same behaviour as the
  * class-level methods.
  */
object SimpleLens:

  /** `split` already has the shape `S => (X, A)` the generic mutation extensions require. */
  given transformEvidence[S, A, XA](using
      o: SimpleLens[S, A, XA]
  ): (S => (o.X, A)) = o.split

/** A [[SplitCombineLens]] from two: it keeps both leftovers. */
trait SplitLensShape extends LensShape:

  inline given splitLens: [S, T, A, B, C, D, XO, XI]
    => Composition[
      SplitCombineLens[S, T, A, B, XO],
      SplitCombineLens[A, B, C, D, XI],
      SplitCombineLens[S, T, C, D, (XO, XI)],
    ] =
    new Composition((o, i) =>
      val read = o.getThen(i)
      val split = (s: S) =>
        val (x, a) = o.split(s)
        val (y, c) = i.split(a)
        ((x, y), c)
      val combine = (x: (XO, XI), d: D) => o.combine(x._1, i.combine(x._2, d))
      final class Composed extends SplitCombineLens[S, T, C, D, (XO, XI)](read, split, combine):
        override def get(s: S): C = i.get(o.get(s))
        override def modifyAt(s: S, f: C => D): T =
          val p = o.split(s)
          o.combine(p._1, i.modifyAt(p._2, f))
      new Composed
    )

/** A [[GetReplaceLens]] from two lenses, or a lens and an iso. */
trait LensShape extends PickPrismShape:

  inline given lens: [S, T, A, B, C, D, O <: Total[S, T, A, B, ?, ?], I <: Total[A, B, C, D, ?, ?]]
    => Composition[O, I, GetReplaceLens[S, T, C, D]] =
    new Composition((o, i) =>
      // outside the class: a lambda in the `extends` clause captures the enclosing instance
      val read = o.getThen(i)
      val write = (s: S, d: D) => o.put(s, i.put(o.get(s), d))
      final class Composed extends GetReplaceLens[S, T, C, D](read, write):
        override def modifyAt(s: S, f: C => D): T = o.put(s, i.writeAt(o.get(s))(f))
        override def get(s: S): C = i.get(o.get(s))
      new Composed
    )
