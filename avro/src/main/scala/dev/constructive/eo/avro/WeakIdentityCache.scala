package dev.constructive.eo.avro

import scala.annotation.tailrec

import java.lang.ref.{ReferenceQueue, WeakReference}
import java.util.concurrent.ConcurrentHashMap

/** A weak, IDENTITY-keyed side table: one value per `(ref, tag)` for the life of `ref`. Backs
  * [[AvroWalk.normalisedNameIndex]] (one index per schema) and [[AvroProbe]]'s verdicts (one per
  * codec, case field and rule).
  *
  * Identity, because neither key is `equals`-shaped: a schema's `equals` is deep and it is mutable,
  * a codec has none. WEAK, so an entry dies with its key's referent: a caller that builds schemas
  * or codecs dynamically neither leaks them nor thrashes a bound. The value must hold no reference
  * back to `ref`, or the entry is never collectable.
  *
  * A lookup allocates one throwaway query key (no `WeakReference` registration on a hit). Cleared
  * keys are drained on a [[put]], which follows a miss: once per key for its lifetime.
  */
final private[avro] class WeakIdentityCache[V <: AnyRef]:

  import WeakIdentityCache.{Key, Query, Weak}

  private val entries = new ConcurrentHashMap[Key, V]()
  private val stale = new ReferenceQueue[AnyRef]()

  /** The value cached for `(ref, tag)`, or `null`. */
  def get(ref: AnyRef, tag: Int): V | Null = entries.get(new Query(ref, tag))

  /** Cache `value` for `(ref, tag)`, unless a racing writer got there first: the value kept. */
  def put(ref: AnyRef, tag: Int, value: V): V =
    @tailrec def purge(): Unit =
      val cleared = stale.poll()
      if cleared != null then
        entries.remove(cleared.asInstanceOf[Key]): Unit
        purge()
    purge()
    val raced = entries.putIfAbsent(new Weak(ref, tag, stale), value)
    if raced == null then value else raced

end WeakIdentityCache

private object WeakIdentityCache:

  /** Identity-hashing key face: a query key and a stored weak key must hash and compare alike. */
  sealed private trait Key:

    /** The key's referent, or `null` once a weak key's referent is collected. */
    def ref: AnyRef | Null

    def tag: Int

    def idHash: Int

    final override def hashCode(): Int = idHash

    final override def equals(other: Any): Boolean =
      other match
        case that: Key =>
          // Identity FIRST so a cleared weak key can still be removed by the purge — its referent
          // is gone, so the reference comparison below would refuse to match even itself.
          (this eq that) || {
            val mine = ref
            mine != null && (mine eq that.ref) && tag == that.tag
          }
        case _ => false

  end Key

  /** Throwaway lookup key — a plain object, so a hit costs no `WeakReference` registration. */
  final private class Query(val ref: AnyRef, val tag: Int) extends Key:
    val idHash: Int = System.identityHashCode(ref)

  /** The stored key: weak, so the entry dies with its referent. */
  final private class Weak(referent: AnyRef, val tag: Int, queue: ReferenceQueue[AnyRef])
      extends WeakReference[AnyRef](referent, queue),
        Key:
    val idHash: Int = System.identityHashCode(referent)
    def ref: AnyRef | Null = get()

end WeakIdentityCache
