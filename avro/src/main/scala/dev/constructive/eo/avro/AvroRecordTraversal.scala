package dev.constructive.eo.avro

import scala.annotation.tailrec
import scala.jdk.CollectionConverters.*

import cats.data.{Chain, Ior, NonEmptyChain}
import dev.constructive.eo.data.{Conditional, ConditionalMode}
import java.util.{ArrayList, List as JList}
import org.apache.avro.generic.{GenericData, IndexedRecord}

/** The `org.apache.avro.generic.IndexedRecord`-carried face of an [[AvroTraversal]] — reachable
  * ONLY through [[AvroTraversal.record]], never constructed directly. Walks the record from the
  * root down to some array, then applies the focus update to every element of that array.
  *
  * Mirrors `dev.constructive.eo.circe.JsonTraversal`: a traversal is "a prism applied per-element
  * after a prefix walk". The write surface (via `AvroOpticOps`) — `modify` / `transform` / `place`
  * / `transfer` / `create` over `IndexedRecord | Array[Byte] | String` — returns
  * `Conditional[AvroFailure, IndexedRecord]`, and writes are '''all-or-nothing''': every element's
  * refusal is collected into one [[dev.constructive.eo.data.Rejection]] (in element order) and no
  * partially rewritten record is ever returned. What counts as a refusal follows the
  * [[conditionalMode]] (inherited from the traversal it came from): under `ConditionalMode.Strict`
  * a missing prefix and an element whose focus is missing are refusals; under
  * `ConditionalMode.Lenient` they are skipped (the prefix miss returns the input, the element is
  * kept as it is). An element whose focus is there but does not decode refuses `modify` / `place`
  * in either mode; `create` overwrites it. Reads stay `Ior`-bearing ([[getAll]]).
  *
  * Drilling (`.field` / `.at` / `.fields` / Dynamic selection) lives on [[AvroTraversal]] alone —
  * drill there, then flip with `.record` at the end. One drilling mechanism, two carriers.
  *
  * '''Laws & preconditions.''' A `Rejection` is never a legitimate record or focus: success and
  * refusal are told apart by one type test.
  */
final class AvroRecordTraversal[A] private[avro] (parent: AvroTraversal[A])
    extends AvroOpticOps[A](parent.focus, parent.conditionalMode, parent.rootSchemaCached):

  private val prefix: Array[PathStep] = parent.prefix

  /** This face with another [[dev.constructive.eo.data.ConditionalMode]]; same paths and codec. */
  def withConditionalMode(mode: ConditionalMode): AvroRecordTraversal[A] =
    parent.withConditionalMode(mode).record

  // ---- Read surface (multi-focus specific) --------------------------

  /** Decode the focus of every element of the focused array. Parse / prefix-walk failures return
    * `Ior.Left`; per-element failures accumulate into the chain while surviving elements land in
    * the Vector (`Ior.Both`).
    */
  def getAll(input: IndexedRecord | Array[Byte] | String): Ior[Chain[AvroFailure], Vector[A]] =
    AvroCodec.parseInputIor(input, rootSchema).flatMap(getAllIor)

  /** Walk the prefix; success projects the terminal `java.util.List` plus the parents collected
    * during the walk. A non-array terminal is `NotAnArray`.
    */
  private def walkPrefix(
      record: IndexedRecord
  ): Either[AvroFailure, (JList[?], Vector[Any])] =
    AvroWalk.walkPath(record, prefix).flatMap {
      case (lst: JList[?], parents) => Right((lst, parents))
      case _                        => Left(AvroFailure.NotAnArray(AvroWalk.terminalOf(prefix)))
    }

  // ---- Fused writes (AvroOpticOps hooks) ------------------------------

  override protected def writeRecord(
      record: IndexedRecord,
      f: A => Written[A],
  ): Written[IndexedRecord] =
    mapElements(record)(focus.write(_, f, conditionalMode))

  override protected def transformRecord(
      record: IndexedRecord,
      f: IndexedRecord => IndexedRecord,
  ): Written[IndexedRecord] =
    mapElements(record)(focus.transform(_, f, conditionalMode))

  override protected def createRecord(record: IndexedRecord, a: A): Written[IndexedRecord] =
    mapElements(record)(focus.create(_, a, conditionalMode))

  /** Walk the prefix, rewrite every element all-or-nothing, rebuild the prefix. An element that is
    * not a record has no focus: a miss, settled per the mode (a lenient one keeps the element).
    * Every refusal is collected; the rebuilt list is used only when there is none.
    */
  private def mapElements(record: IndexedRecord)(
      elemUpdate: IndexedRecord => Written[IndexedRecord]
  ): Written[IndexedRecord] =
    walkPrefix(record) match
      case Left(failure)              => AvroFocus.settle(record, failure, conditionalMode)
      case Right((origList, parents)) =>
        val notARecord = AvroFailure.NotARecord(AvroWalk.terminalOf(prefix))
        val fresh = freshArrayLike(origList)
        @tailrec def loop(i: Int, failures: Chain[AvroFailure]): Chain[AvroFailure] =
          if i == origList.size then failures
          else
            origList.get(i) match
              case rec: IndexedRecord =>
                val written = elemUpdate(rec)
                if written.isRejected then
                  loop(i + 1, failures ++ written.fold(_.toChain, _ => Chain.empty))
                else
                  fresh.add(written.getOrElse(rec))
                  loop(i + 1, failures)
              case elem if conditionalMode == ConditionalMode.Lenient =>
                fresh.add(elem)
                loop(i + 1, failures)
              case _ => loop(i + 1, failures :+ notARecord)
        NonEmptyChain.fromChain(loop(0, Chain.empty)) match
          case Some(es) => Conditional.rejectAll(es)
          case None     => AvroWalk.rebuildRecord(parents, prefix, fresh)

  private def getAllIor(record: IndexedRecord): Ior[Chain[AvroFailure], Vector[A]] =
    // A failed element drops out; its failures join the chain in element order.
    val notARecord = Chain.one(AvroFailure.NotARecord(AvroWalk.terminalOf(prefix)))
    val none: Ior[Chain[AvroFailure], Vector[A]] = Ior.Right(Vector.empty)
    Ior.fromEither(walkPrefix(record)).leftMap(Chain.one).flatMap { (list, _) =>
      list.asScala.foldLeft(none) { (acc, elem) =>
        elem match
          case rec: IndexedRecord =>
            focus
              .readIor(rec)
              .fold(acc.addLeft(_), a => acc.map(_ :+ a), (es, a) => acc.addLeft(es).map(_ :+ a))
          case _ => acc.addLeft(notARecord)
      }
    }

  // ---- Array allocation ---------------------------------------------

  /** Allocate an empty array container sized like `orig`, preserving the original list's runtime
    * shape: a [[GenericData.Array]] under the original schema if available, otherwise a plain
    * `ArrayList`. Counterpart to circe's `Json.fromValues(...)` — the Avro side has to choose
    * between the schema-aware container (which round-trips through apache-avro's writer) and the
    * plain `java.util.List` (which doesn't but can't be created from a schema we don't have).
    *
    * Kept private to the traversal — `AvroWalk.rebuildStep` already handles single-Index splicing
    * with the same allocation choice; the traversal replaces the WHOLE list at once so it does the
    * allocation directly here.
    */
  private def freshArrayLike(orig: JList[?]): JList[Any] =
    orig match
      case ga: GenericData.Array[?] => new GenericData.Array[Any](orig.size, ga.getSchema)
      case _                        => new ArrayList[Any](orig.size)

end AvroRecordTraversal
