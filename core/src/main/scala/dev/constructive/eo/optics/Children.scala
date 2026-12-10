package dev.constructive.eo
package optics

import scala.annotation.tailrec
import scala.collection.mutable.ListBuffer
import scala.reflect.ClassTag

import cats.Traverse
import dev.constructive.eo.data.{ObjArrBuilder, PSVec}

/** The hidden representation of [[Children]]. Kept in its own object so the opaque type's
  * underlying type never refers back to the opaque type itself (which the compiler rejects as a
  * cyclic reference when the definition is loaded from a downstream module).
  */
private[eo] object ChildrenRepr:

  type Repr[S] =
    scala.collection.Seq[S] | Array[Any] | PSVec[S] | Option[S] | Single[S] | Concat[S] |
      Flatten[S] | TraverseOf[S]

  final class Single[S](val value: S)
  final class Concat[S](val left: Repr[S], val right: Repr[S])

  /** A container's per-element parts, handed to the callback one by one: one pass over the
    * container per read, and no collection of the parts.
    */
  final class Flatten[S](val parts: (Repr[S] => Unit) => Unit)

  /** A `Traverse` container's elements, handed to the callback one by one: one fold per read. */
  final class TraverseOf[S](val elements: (S => Unit) => Unit)

/** The immediate children of a [[Plated]] node, as a reusable, non-strict view.
  *
  * The public surface is deliberately small — `iterator`, `knownSize`, `toList`, `toArray`,
  * `toAnyArray`, `size`, `isEmpty`, `foreach` — and the representation is hidden. The common shapes
  * (`List`, another `Seq`, `Array`, `PSVec`, `Option`) are stored as themselves, so `toList` shares
  * a node's own `List[S]` field instead of copying it: exactly the hand-written
  * `case Many(args) => args`. Only `Single` / `Concat` / `Flatten` / `TraverseOf` allocate a
  * wrapper, and reading one walks its parts once (`toAnyArray` fills one array, with no array per
  * part).
  *
  * The derived `Plated` instances and the hand-written carriers construct values through the
  * factories; patterns are never matched outside this file.
  */
opaque type Children[S] = ChildrenRepr.Repr[S]

/** Factories for [[Children]] (`empty`, `single`, `fromList`, `fromSeq`, `fromArray`, `fromOption`,
  * `fromTraverse`, `concat`, the `flatten*` combinators, …) and its read surface as extension
  * methods (`iterator`, `toList`, `toArray`, `size`, …).
  */
object Children:

  /** A shared zero-length array: there is nothing for a caller to mutate. */
  private val EmptyArray: Array[Any] = new Array[Any](0)

  // ---- factories -----------------------------------------------------------------------------

  def empty[S]: Children[S] = Nil

  def single[S](value: S): Children[S] = new ChildrenRepr.Single(value)

  /** A node's own `List[S]` field — `toList` returns it as is. */
  def fromList[S](xs: List[S]): Children[S] = xs

  /** A `Vector` / `ArraySeq` / `Seq` field — `toList` materialises it. */
  def fromSeq[S](xs: scala.collection.Seq[S]): Children[S] = xs

  /** A node's own `Array[S]` field — iterated as is; `toList` / `toAnyArray` copy. Takes an erased
    * array so the engine's `Array[Any]` rebuild path needs no reified `Array[S]` cast.
    */
  def fromArray[S](xs: Array[?]): Children[S] = xs.asInstanceOf[Array[Any]]

  /** A `PSVec` (the carrier's own focus vector) — `toList` materialises it. */
  def fromPSVec[S](xs: PSVec[S]): Children[S] = xs

  def fromOption[S](xs: Option[S]): Children[S] = xs

  def fromTraverse[F[_], A](fa: F[A])(using F: Traverse[F]): Children[A] =
    new ChildrenRepr.TraverseOf[A](k => F.foldLeft(fa, ())((_, a) => k(a)))

  /** Both sides in order. A side that is empty by its known size is dropped (no wrapper); any other
    * side is kept as is, since reading an empty part costs nothing.
    */
  def concat[S](left: Children[S], right: Children[S]): Children[S] =
    if knownSizeOf(left) == 0 then right
    else if knownSizeOf(right) == 0 then left
    else new ChildrenRepr.Concat(left, right)

  def flattenSeq[A, S](xs: scala.collection.Seq[A])(f: A => Children[S]): Children[S] =
    new ChildrenRepr.Flatten[S](k => xs.foreach(a => k(f(a))))

  def flattenArray[A, S](xs: Array[A])(f: A => Children[S]): Children[S] =
    flattenSeq(scala.collection.immutable.ArraySeq.unsafeWrapArray(xs))(f)

  def flattenTraverse[F[_], A, S](fa: F[A])(f: A => Children[S])(using
      F: Traverse[F]
  ): Children[S] =
    new ChildrenRepr.Flatten[S](k => F.foldLeft(fa, ())((_, a) => k(f(a))))

  // ---- public read surface -------------------------------------------------------------------

  extension [S](c: Children[S])
    /** A fresh iterator over the children, in order. */
    def iterator: Iterator[S] = iteratorOf(c)

    /** The size when it is cheap, `-1` otherwise (the `IterableOnce` contract). */
    def knownSize: Int = knownSizeOf(c)

    /** The children as a `List`; shares a node's own `List[S]` field. */
    def toList: List[S] = toListOf(c)

    def toArray[B >: S: ClassTag]: Array[B] = toListOf(c).toArray

    /** A **fresh, caller-mutable** `Array[Any]` — the cata engine's currency. */
    def toAnyArray: Array[Any] = toAnyArrayOf(c)

    def size: Int =
      val n = knownSizeOf(c)
      if n >= 0 then n else iteratorOf(c).length

    def isEmpty: Boolean = isEmptyOf(c)

    def foreach[U](f: S => U): Unit = foreachOf(c, x => { val _ = f(x.asInstanceOf[S]) })

  // ---- implementation ------------------------------------------------------------------------

  /** Hands every child of `c` to `k`, in order: one pass over every part, nothing collected. */
  private def foreachOf[S](c: ChildrenRepr.Repr[S], k: Any => Unit): Unit = c match
    case xs: scala.collection.Seq[?] => xs.foreach(k)
    case xs: Array[?]                => xs.foreach(k)
    case xs: PSVec[?]                =>
      @tailrec def loop(i: Int): Unit =
        if i < xs.length then
          k(xs(i))
          loop(i + 1)
      loop(0)
    case xs: Option[?]             => xs.foreach(k)
    case s: ChildrenRepr.Single[?] => k(s.value)
    case c: ChildrenRepr.Concat[?] =>
      foreachOf(c.left, k)
      foreachOf(c.right, k)
    case f: ChildrenRepr.Flatten[?]    => f.parts(part => foreachOf(part, k))
    case t: ChildrenRepr.TraverseOf[?] => t.elements(k)

  /** The children of a `Flatten` / `TraverseOf`, collected by one walk. */
  private def collect[S](c: ChildrenRepr.Repr[S]): List[S] =
    val buf = ListBuffer.empty[S]
    foreachOf(c, x => buf += x.asInstanceOf[S])
    buf.toList

  private def iteratorOf[S](c: ChildrenRepr.Repr[S]): Iterator[S] = c match
    case xs: scala.collection.Seq[?] => xs.iterator.asInstanceOf[Iterator[S]]
    case xs: Array[?]  => new scala.collection.ArrayOps(xs).iterator.asInstanceOf[Iterator[S]]
    case xs: PSVec[?]  => xs.iterator.asInstanceOf[Iterator[S]]
    case xs: Option[?] => xs.iterator.asInstanceOf[Iterator[S]]
    case s: ChildrenRepr.Single[?] => Iterator.single(s.value.asInstanceOf[S])
    case c: ChildrenRepr.Concat[?] =>
      iteratorOf(c.left).asInstanceOf[Iterator[S]] ++ iteratorOf(c.right).asInstanceOf[Iterator[S]]
    case _ => collect(c).iterator

  /** The size when it is known without walking (`0` for an empty `List`), `-1` otherwise. */
  private def knownSizeOf[S](c: ChildrenRepr.Repr[S]): Int = c match
    case xs: List[?]                 => if xs.isEmpty then 0 else -1
    case xs: scala.collection.Seq[?] => xs.knownSize
    case xs: Array[?]                => xs.length
    case xs: PSVec[?]                => xs.length
    case xs: Option[?]               => if xs.isEmpty then 0 else 1
    case _: ChildrenRepr.Single[?]   => 1
    case c: ChildrenRepr.Concat[?]   =>
      val l = knownSizeOf(c.left)
      val r = knownSizeOf(c.right)
      if l >= 0 && r >= 0 then l + r else -1
    case _ => -1

  /** [[knownSizeOf]], walking `List`s: a capacity for [[toAnyArrayOf]]'s one array. */
  private def sizeHintOf[S](c: ChildrenRepr.Repr[S]): Int = c match
    case xs: List[?]               => xs.length
    case c: ChildrenRepr.Concat[?] =>
      val l = sizeHintOf(c.left)
      val r = sizeHintOf(c.right)
      if l >= 0 && r >= 0 then l + r else -1
    case _ => knownSizeOf(c)

  private def isEmptyOf[S](c: ChildrenRepr.Repr[S]): Boolean =
    val n = knownSizeOf(c)
    if n >= 0 then n == 0
    else
      c match
        case _: List[?] => false
        case _          => !iteratorOf(c).hasNext

  private def toListOf[S](c: ChildrenRepr.Repr[S]): List[S] = c match
    case xs: List[?]               => xs.asInstanceOf[List[S]]
    case s: ChildrenRepr.Single[?] => List(s.value.asInstanceOf[S])
    case c: ChildrenRepr.Concat[?] =>
      toListOf(c.left).asInstanceOf[List[S]] ::: toListOf(c.right)
    case _: (ChildrenRepr.Flatten[?] | ChildrenRepr.TraverseOf[?]) => collect(c)
    case _                                                         => iteratorOf(c).toList

  private def toAnyArrayOf[S](c: ChildrenRepr.Repr[S]): Array[Any] = c match
    case xs: List[?]                 => if xs.isEmpty then EmptyArray else xs.toArray[Any]
    case xs: scala.collection.Seq[?] => if xs.isEmpty then EmptyArray else xs.toArray[Any]
    case xs: Array[?]  => if xs.length == 0 then EmptyArray else Array.copyAs[Any](xs, xs.length)
    case xs: PSVec[?]  => xs.toAnyArray
    case xs: Option[?] =>
      xs match
        case Some(x) => Array[Any](x)
        case None    => EmptyArray
    case s: ChildrenRepr.Single[?] => Array[Any](s.value.asInstanceOf[S])
    case _                         =>
      // Concat / Flatten / TraverseOf: every part written into one builder, sized up front
      // when the parts' sizes are known (then no trimming copy either).
      val n = sizeHintOf(c)
      val buf = new ObjArrBuilder(if n > 0 then n else 8)
      foreachOf(c, buf.append)
      if buf.size == 0 then EmptyArray else buf.freezeArr
