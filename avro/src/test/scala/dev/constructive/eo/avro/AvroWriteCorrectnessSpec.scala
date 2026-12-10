package dev.constructive.eo
package avro

import java.io.ByteArrayOutputStream
import java.util.Arrays
import org.apache.avro.generic.GenericDatumWriter
import org.apache.avro.io.EncoderFactory

import data.Affine

/** Outer wrapper for the compose-through-a-lens regression — top-level so the hand-built
  * [[dev.constructive.eo.optics.Lens]] `.copy` works without an outer accessor.
  */
final private case class Box(rec: IndexedRecord)

/** Write-side correctness of the byte faces — born from the 2026-07-04 category-theory / wire
  * format expert review. Every example here started RED against the reviewed code:
  *
  *   - `.fields` byte writes encoded the NamedTuple under the PARENT schema through avro's
  *     positional `GenericDatumWriter`: partial covers silently no-opped (writer indexed past the
  *     NT arity → swallowed exception → pass-through) and reordered same-typed full covers silently
  *     SWAPPED field values. Fixed by the by-name overlay (decode parent slice → overlay NT fields
  *     by name, mirroring the record face's `writeFields` → re-encode parent).
  *   - `.record.replace` (the generic Either-carrier extension) routed through
  *     `from(Right(a)) = reverseGet(a)`, reconstructing the focus STANDALONE — a drilled prism
  *     returned an empty null-filled record. Fixed by the sibling-preserving member `replace`.
  *   - negative-count (byte-sized) array block framing made traversal writes silently pass through
  *     while reads succeeded. Fixed by re-framing: the write rebuilds the array region canonically
  *     (single positive-count block) with the focus splices applied.
  *   - an adversarial `Long.MinValue` block count negated to itself and produced a confident empty
  *     element walk on corrupt bytes. Fixed by rejecting it as `BinaryParseFailed`.
  *
  * Plus the Optional-law property block for the byte prism (hand-rolled: the discipline
  * `OptionalTests` compare `S` with `==`, which is reference equality on `Array[Byte]`), and the
  * schema-discipline pins: the byte walk trusts the prism's reader schema absolutely, so payloads
  * written under a DIFFERENT schema do not read (or, for same-typed reorders, read the wrong field)
  * — the documented exact-writer-schema requirement.
  *
  * '''2026-12 fallible writes (#117).''' Writes return `Conditional[AvroFailure, _]`: a refused
  * encode is an `EncodeRefused` rejection (audit class C, closed), and a multi-focus write is all
  * or nothing.
  */
class AvroWriteCorrectnessSpec extends Specification with ScalaCheck:

  import AvroSpecFixtures.*

  /** Every `Cash` entry of a ledger; a `Card` entry is passed through. */
  private val cashT = codecPrism[Ledger](ConditionalMode.Lenient).field(_.entries).each.union[Cash]
  import hearth.kindlings.avroderivation.{AvroDecoder, AvroEncoder, AvroSchemaFor}

  type NameQty = NamedTuple.NamedTuple[("name", "qty"), (String, Int)]
  given AvroEncoder[NameQty] = AvroEncoder.derived
  given AvroDecoder[NameQty] = AvroDecoder.derived
  given AvroSchemaFor[NameQty] = AvroSchemaFor.derived

  type LastFirst = NamedTuple.NamedTuple[("last", "first"), (String, String)]
  given AvroEncoder[LastFirst] = AvroEncoder.derived
  given AvroDecoder[LastFirst] = AvroDecoder.derived
  given AvroSchemaFor[LastFirst] = AvroSchemaFor.derived

  type UserDomain = NamedTuple.NamedTuple[("user", "domain"), (String, String)]
  given AvroEncoder[UserDomain] = AvroEncoder.derived
  given AvroDecoder[UserDomain] = AvroDecoder.derived
  given AvroSchemaFor[UserDomain] = AvroSchemaFor.derived

  private def encodeVia[A](a: A)(using codec: AvroCodec[A]): Array[Byte] =
    toBinary(codec.encode(a).accepted.asInstanceOf[GenericRecord], codec.schema)

  // ---- F1: .fields byte-face writes ----------------------------------

  // covers: partial-cover .fields byte write actually writes (was: silent no-op via
  //   parent-schema positional encode → AIOOBE → pass-through)
  "byte-face .fields partial cover: modify writes the selected fields, siblings survive" >> {
    val order = Order("tea", 2.5, 3)
    val bytes = encodeVia(order)
    val L = codecPrism[Order].fields(_.name, _.qty)
    val out = L.modify(nt => (name = nt.name.toUpperCase, qty = nt.qty + 1))(bytes).accepted
    codecPrism[Order].getOption(out) === Some(Order("TEA", 2.5, 4))
  }

  // covers: reordered full-cover .fields byte write goes by NAME, not writer-schema position
  //   (was: same-typed fields silently SWAPPED)
  "byte-face .fields reordered full cover: values land on their NAMED fields" >> {
    val fn = FullName("John", "Doe")
    val bytes = encodeVia(fn)
    val L = codecPrism[FullName].fields(_.last, _.first)
    val out = L.replace((last = "Smith", first = "Jane"))(bytes).accepted
    codecPrism[FullName].getOption(out) === Some(FullName("Jane", "Smith"))
  }

  // covers: per-element .each.fields byte write (was: every element silently kept), on BOTH array
  //   framings — canonical goes through the splice path, blocked additionally through the reframe
  //   path, and the by-name field overlay has to survive either. Two examples that differed only
  //   in how the same basket was framed.
  "byte-face .each.fields: per-element multi-field write, canonical and blocked framing" >> {
    val basket = annBasket
    val bytes = toBinary(basketRecord(basket), basketSchema)
    val blocked = toBlockedBinary(basketRecord(basket), basketSchema)
    val T = codecPrism[Basket].items.each.fields(_.name, _.price)
    val doubled = T.modify(nt => (name = nt.name.toUpperCase, price = nt.price * 2))(bytes).accepted
    val bumped =
      T.modify(nt => (name = nt.name.toUpperCase, price = nt.price + 1.0))(blocked).accepted
    (codecPrism[Basket].getOption(doubled) === Some(
      Basket("ann", List(Order("TEA", 5.0, 1), Order("MATE", 8.0, 2)))
    )).and(
      codecPrism[Basket].getOption(bumped) === Some(
        Basket("ann", List(Order("TEA", 3.5, 1), Order("MATE", 5.0, 2)))
      )
    )
  }

  // ---- F3: ENCODE failure on the written value (audit class C) ---------
  //
  // docs/research/2026-09-22-exception-audit.md, class C: `Optic.from` was total by type, so a
  // write whose NEW value could not be encoded had nowhere to put the failure and passed the
  // record through. Closed by issue #117: the codec's refusal is an `EncodeRefused` rejection, on
  // every face and in either mode (ConditionalMode governs absence only), and a multi-focus write
  // with one refused element writes nothing.

  /** A String codec that decodes everything and refuses to encode `refused`. Shadows the derived
    * codec at the call sites below: the current focus decodes, the new value refuses to encode.
    */
  private def refusing(refused: String): AvroCodec[String] = new AvroCodec[String]:
    val schema: Schema = Schema.create(Schema.Type.STRING)
    def encode(a: String): Conditional[Throwable, Any] =
      if a == refused then Conditional.reject(new IllegalStateException("encode boom")) else a
    def decodeEither(any: Any): Either[Throwable, String] = Right(String.valueOf(any))

  /** A codec written against the 1.x SPI, `def encode(a: A): Any`: it still overrides
    * (`Conditional[Throwable, Any]` is bounded below by `Any`), and it refuses `refused` by
    * THROWING, as 1.x codecs did. The optics' one catch (`AvroFocus.encode`) turns the throw into
    * the same `EncodeRefused` a returned rejection gives.
    */
  private def throwing(refused: String): AvroCodec[String] = new AvroCodec[String]:
    val schema: Schema = Schema.create(Schema.Type.STRING)
    def encode(a: String): Any =
      if a == refused then throw new IllegalStateException("encode boom") else a
    def decodeEither(any: Any): Either[Throwable, String] = Right(String.valueOf(any))

  private def refusedAtName[T](written: Conditional[AvroFailure, T]) =
    written.refusals must beLike {
      case List(AvroFailure.EncodeRefused(PathStep.Field("name"), cause)) =>
        cause.getMessage === "encode boom"
    }

  // covers: the record face and the byte face both refuse with EncodeRefused at the focus step,
  //   in either mode, whether the codec returns its refusal or throws it (an unmigrated 1.x
  //   codec); the record still decodes (the refusal is the ENCODE, not a read miss)
  "an encoder that refuses the NEW value refuses the write with EncodeRefused (record + bytes)" >> {
    val rec = personRecord(Person("Alice", 30))
    val bytes = toBinary(rec, personSchema)
    org.specs2.execute.Result.foreach(List(refusing("Bob"), throwing("Bob"))) { codec =>
      given AvroCodec[String] = codec
      val decodes = codecPrism[Person].field(_.name).record.getOption(rec) === Some("Alice")
      decodes.and(inEveryMode { mode =>
        val nameL = codecPrism[Person](mode).field(_.name)
        refusedAtName(nameL.record.replace("Bob")(rec))
          .and(refusedAtName(nameL.record.place("Bob")(rec)))
          .and(refusedAtName(nameL.record.create("Bob")(rec)))
          .and(refusedAtName(nameL.replace("Bob")(bytes)))
          .and(refusedAtName(nameL.create("Bob")(bytes)))
      })
    }
  }

  // covers: apache-avro's binary writer refusing the codec's datum (AvroBinaryCursor.writeAt's
  //   catch): a String focus whose codec encodes an Integer refuses the byte write
  "a datum the binary writer refuses is EncodeRefused on the byte face" >> {
    given AvroCodec[String] = new AvroCodec[String]:
      val schema: Schema = Schema.create(Schema.Type.STRING)
      def encode(a: String): Conditional[Throwable, Any] = Integer.valueOf(a.length)
      def decodeEither(any: Any): Either[Throwable, String] = Right(String.valueOf(any))
    val bytes = toBinary(personRecord(Person("Alice", 30)), personSchema)
    codecPrism[Person].field(_.name).replace("Bob")(bytes).refusals must beLike {
      case List(AvroFailure.EncodeRefused(PathStep.Field("name"), _: ClassCastException)) => ok
    }
  }

  // covers: AvroCodec.derived's catch around kindlings' throwing encoder — the throw is the
  //   codec's rejection, never an exception
  "AvroCodec.derived turns a throwing kindlings encoder into a rejection" >> {
    val throwingEncoder: AvroEncoder[String] = new AvroEncoder[String]:
      def schema: Schema = Schema.create(Schema.Type.STRING)
      def encode(value: String): Any = throw new IllegalStateException("encode boom")
    AvroCodec
      .derived[String](using
        throwingEncoder,
        summon[AvroDecoder[String]],
        summon[AvroSchemaFor[String]]
      )
      .encode("x")
      .refusals
      .map(_.getMessage) ===
      List("encode boom")
  }

  // covers: all-or-nothing multi-focus writes — one refused element refuses the whole write on
  //   both traversal faces, and every refusal is collected (two refused elements, two failures)
  "a traversal write with refused elements writes nothing and reports every refusal" >> {
    given AvroCodec[String] = refusing("BAD")
    val basket = annBasket
    val rec = basketRecord(basket)
    val bytes = toBinary(rec, basketSchema)
    val namesT = codecPrism[Basket].items.each.name
    val one: String => String = n => if n == "tea" then "BAD" else n.toUpperCase
    refusedAtName(namesT.modify(one)(bytes))
      .and(refusedAtName(namesT.record.modify(one)(rec)))
      .and(namesT.modify(_ => "BAD")(bytes).refusals.size === 2)
      .and(namesT.record.modify(_ => "BAD")(rec).refusals.size === 2)
  }

  // ---- create: write at the address, whatever is there -----------------

  /** A String codec that decodes nothing: every focus is there but does not read. */
  private val undecodable: AvroCodec[String] = new AvroCodec[String]:
    val schema: Schema = Schema.create(Schema.Type.STRING)
    def encode(a: String): Conditional[Throwable, Any] = a
    def decodeEither(any: Any): Either[Throwable, String] =
      Left(new IllegalStateException("unreadable"))

  // covers: create writes on a hit on every face (prism bytes / record, traversal bytes / record
  //   — the record traversal's createRecord hook), and, never decoding, overwrites a focus that
  //   does not read, where place refuses with one DecodeFailed per focus
  "create writes every focus whatever is there, also over one that does not decode" >> {
    given AvroCodec[String] = undecodable
    val rec = personRecord(Person("Alice", 30))
    val bytes = toBinary(rec, personSchema)
    val basketRec = basketRecord(annBasket)
    val basketBytes = toBinary(basketRec, basketSchema)
    val nameL = codecPrism[Person].field(_.name)
    val namesT = codecPrism[Basket].items.each.name
    val renamed = Some(Basket("ann", annBasket.items.map(_.copy(name = "X"))))
    val basketCodec = summon[AvroCodec[Basket]]
    (nameAndAge(nameL.record.create("Bob")(rec).accepted) === ("Bob", 30))
      .and(nameL.record.place("Bob")(rec).refusals.refusedAs[AvroFailure.DecodeFailed])
      .and(
        codecPrism[Person].getOption(nameL.create("Bob")(bytes).accepted) === Some(
          Person("Bob", 30)
        )
      )
      .and(nameL.replace("Bob")(bytes).refusals.refusedAs[AvroFailure.DecodeFailed])
      .and(codecPrism[Basket].getOption(namesT.create("X")(basketBytes).accepted) === renamed)
      .and(namesT.replace("X")(basketBytes).refusals.size === 2)
      .and(
        basketCodec.decodeEither(namesT.record.create("X")(basketRec).accepted).toOption === renamed
      )
      .and(namesT.record.place("X")(basketRec).refusals.size === 2)
  }

  // covers: create still needs the path — a missing one is PathMissing under Strict and the
  //   untouched input under Lenient, on the prism and on the record traversal (missing prefix)
  "create on a missing path: Strict refuses with PathMissing, Lenient returns the input" >> {
    val ageOnly = oneFieldRecord("Person", "age", Schema.Type.INT, Integer.valueOf(30))
    val nameL = codecPrism[Person].field(_.name).record
    val namesT = codecPrism[Basket].items.each.name.record
    val stump = ownerOnlyBasket
    (nameL.create("Bob")(ageOnly).refusals === List(
      AvroFailure.PathMissing(PathStep.Field("name"))
    ))
      .and(namesT.create("X")(stump).refusals.refusedAs[AvroFailure.PathMissing])
      .and(
        (nameL
          .withConditionalMode(ConditionalMode.Lenient)
          .create("Bob")(ageOnly)
          .accepted eq ageOnly) === true
      )
      .and(
        (namesT
          .withConditionalMode(ConditionalMode.Lenient)
          .create("X")(stump)
          .accepted eq stump) === true
      )
  }

  // ---- F2: .record.replace ---------------------------------------------

  // covers: the record face's replace preserves siblings (was: generic extension routed through
  //   from(Right(a)) = reverseGet(a) → empty null-filled record)
  ".record.replace on a drilled prism replaces the focus and preserves siblings" >> {
    val rec = personRecord(Person("Alice", 30))
    val out = codecPrism[Person].field(_.name).record.replace("Bob")(rec).accepted
    nameAndAge(out) === ("Bob", 30)
  }

  // covers: the UPCAST-then-write footgun the Affine re-carrier eliminated — a drilled record
  //   prism, bound to the bare Optic[…, Affine] (which selects the GENERIC extension, not the
  //   shadowing member) and separately COMPOSED via lens.andThen, writes through from(Hit) and
  //   preserves the uncovered sibling. A ≥3-field record (Order: name, price, qty) so a
  //   single-field drill leaves a genuinely uncovered sibling; the old Either from(Right) dropped
  //   it. Both the plain composite carrier (Affine) and schema (Order) survive.
  "drilled record prism upcast/composed to Optic[…, Affine]: write preserves uncovered siblings" >> {
    val order = Order("tea", 2.5, 3)
    val rec = orderRecord(order)

    // Upcast forces the generic extension (the footgun path), not the concrete member.
    val nameL: Optic[
      IndexedRecord,
      Conditional[AvroFailure, IndexedRecord],
      String,
      Conditional[AvroFailure, String],
      Affine,
    ] = codecPrism[Order].field(_.name).record
    val viaUpcast = nameL.replace("MATE")(rec).accepted
    val upcastOk = (viaUpcast.getSchema.getName === "Order")
      .and(
        codecPrism[Order].getOption(
          toBinary(viaUpcast.asInstanceOf[GenericRecord], orderSchema)
        ) ===
          Some(Order("MATE", 2.5, 3))
      )

    // Compose through a lens: the composite's from threads the source so the inner rebuild keeps
    // price + qty.
    val box = Lens[Box, IndexedRecord](_.rec, (b, r) => b.copy(rec = r))
    val chain = box.andThen(codecPrism[Order].field(_.price).record)
    val outBox = chain.modify(_ + 10.0)(Box(rec)).accepted
    val composeOk =
      codecPrism[Order].getOption(toBinary(outBox.rec.asInstanceOf[GenericRecord], orderSchema)) ===
        Some(Order("tea", 12.5, 3))

    upcastOk.and(composeOk)
  }

  // ---- F6: negative-count (blocked) array framing ----------------------

  /** Encode via avro's blockingBinaryEncoder — the spec-legal framing that prefixes array blocks
    * with byte sizes (negative counts), as produced by avro-c / fastavro-with-block-size.
    */
  private def toBlockedBinary(record: IndexedRecord, schema: org.apache.avro.Schema): Array[Byte] =
    val out = new ByteArrayOutputStream()
    val encoder = new EncoderFactory().configureBlockSize(64).blockingBinaryEncoder(out, null)
    val writer = new GenericDatumWriter[IndexedRecord](schema)
    writer.write(record, encoder)
    encoder.flush()
    out.toByteArray

  // covers: traversal writes on byte-sized block framing re-frame the array region canonically
  //   and apply (was: reads succeeded, writes silently passed through)
  "negative-count array framing: traversal writes re-frame and apply" >> {
    val basket = annBasket
    val blocked = toBlockedBinary(basketRecord(basket), basketSchema)
    val canonical = toBinary(basketRecord(basket), basketSchema)
    // Framing witness: the fixture really is non-canonical, or this test proves nothing.
    val framingOk = Arrays.equals(blocked, canonical) === false

    val namesT = codecPrism[Basket].items.each.name
    val readOk = namesT.record.getAll(blocked) === Ior.Right(Vector("tea", "mate"))
    val out = namesT.modify(_.toUpperCase)(blocked).accepted
    val writeOk = codecPrism[Basket].getOption(out) === Some(
      Basket("ann", List(Order("TEA", 2.5, 1), Order("MATE", 4.0, 2)))
    )
    framingOk.and(readOk).and(writeOk)
  }

  // covers: a LENGTH-CHANGING per-element edit under blocked (byte-sized) array framing correctly
  //   re-frames the array region AND leaves a field declared AFTER the array decodable — the F6
  //   tests above only exercise SAME-length edits (upper-casing fixed-width strings / numeric
  //   bumps), which can't distinguish a correct reframe from one that mishandles the tail copy
  "negative-count array framing + LENGTH-CHANGING edit: trailing field still decodes correctly" >> {
    val basket = BasketWithTotal(
      "ann",
      List(Order("x", 1.0, 1), Order("y", 2.0, 2)),
      total = 42,
    )
    val blocked = toBlockedBinary(basketWithTotalRecord(basket), basketWithTotalSchema)

    // Length-changing: "x" (1 byte) -> "much-longer-name" (17 bytes) grows the element's encoding.
    val namesT = codecPrism[BasketWithTotal].items.each.name
    val out = namesT.modify(n => if n == "x" then "much-longer-name" else n)(blocked).accepted

    val totalOk = codecPrism[BasketWithTotal].field(_.total).getOption(out) === Some(42)
    val namesOk = namesT.record.getAll(out) === Ior.Right(Vector("much-longer-name", "y"))
    totalOk.and(namesOk)
  }

  /** A CANONICAL (positive-count) array framing that is nonetheless MULTI-BLOCK — spec-legal, and
    * the only shape that separates an in-place splice from a whole-region re-frame. Every other
    * fixture here is single-block, where a re-frame reproduces the input byte-for-byte and the two
    * write paths are indistinguishable. Collapsing two blocks into one costs a count byte, so the
    * re-frame is visible in the payload LENGTH while the decoded value is unchanged.
    */
  private def multiBlockBasket(owner: String, items: List[Order]): Array[Byte] =
    val out = new ByteArrayOutputStream()
    def put(bs: Array[Byte]): Unit = out.write(bs, 0, bs.length)
    def block(bs: List[Array[Byte]]): Unit =
      put(AvroBinaryCursor.zigZagLong(bs.length.toLong))
      bs.foreach(put)
    put(AvroBinaryCursor.writeDatum(owner, basketSchema.getField("owner").schema))
    val (head, last) = items
      .map(o =>
        AvroBinaryCursor.writeDatum(summon[AvroCodec[Order]].encode(o).accepted, orderSchema)
      )
      .splitAt(items.length - 1)
    block(head)
    block(last)
    put(AvroBinaryCursor.zigZagLong(0L))
    out.toByteArray

  // covers: AvroTraversal.scala:119 the no-op guard (`active.isEmpty || arity mismatch`),
  //   AvroTraversal.scala:125 the canonical-splice vs re-frame write split,
  //   AvroBinaryCursor.scala:143 the initial canonical flag threaded through the block walk
  //
  // These are BYTE-level assertions on purpose. Every write below decodes to the right value
  // under every mutation of the three guards above — the Optional-law property block at the foot
  // of this file quantifies over decoded values and cannot see any of it. What changes is the
  // FRAMING: a payload that arrives blocked and leaves canonical, or arrives multi-block and
  // leaves single-block, is a rewrite of bytes the caller never asked us to touch.
  "array FRAMING survives a write: a no-op touches no byte, a splice touches only the focus" >> {
    // (a) NOTHING is focused (every element is on the other union branch) under NON-canonical
    // framing. A lenient write must be the identity on the bytes, not a canonical re-frame.
    val cardsOnly = Ledger("ann", List(Card("4111"), Card("4222")))
    val blocked = toBlockedBinary(ledgerRecord(cardsOnly), ledgerSchema)
    val noFociOk =
      (Arrays.equals(blocked, toBinary(ledgerRecord(cardsOnly), ledgerSchema)) === false)
        .and(cashT.foldMap(List(_))(blocked) === Nil)
        .and(
          Arrays.equals(cashT.modify(c => Cash(c.amount + 1L))(blocked).accepted, blocked) === true
        )

    // (b) CANONICAL multi-block framing plus a length-preserving edit: the splice happens in
    // place and the block structure is left exactly as it arrived.
    val items = List(Order("tea", 2.5, 1), Order("mate", 4.0, 2), Order("cola", 1.0, 3))
    val multi = multiBlockBasket("ann", items)
    val framingOk =
      (Arrays.equals(multi, toBinary(basketRecord(Basket("ann", items)), basketSchema)) === false)
        .and(codecPrism[Basket].getOption(multi) === Some(Basket("ann", items)))

    val spliced = codecPrism[Basket].items.each.name.modify(_.toUpperCase)(multi).accepted
    val upper = multiBlockBasket("ann", items.map(o => o.copy(name = o.name.toUpperCase)))
    val spliceOk = (spliced.length === multi.length).and(Arrays.equals(spliced, upper) === true)

    noFociOk.and(framingOk).and(spliceOk)
  }

  // ---- Post-re-review combination axes (reframe × overlay × union) -----

  // covers: Fields focus UNDER a .union step — the union index re-synthesis (from branchOrdinal)
  //   and the by-name parent overlay interacting on both faces
  "byte-face .union[Branch].fields: index re-synthesis + overlay, siblings survive" >> {
    val dir = Directory("d-1", Email("alice", "example.com"))
    val bytes = toBinary(directoryRecord(dir), directorySchema)
    val L = codecPrism[Directory].field(_.contact).union[Email].fields(_.user, _.domain)
    val out = L.modify(nt => (user = nt.user.toUpperCase, domain = nt.domain))(bytes).accepted
    val byteOk = codecPrism[Directory].getOption(out) ===
      Some(Directory("d-1", Email("ALICE", "example.com")))
    // The record face over the same drilled path agrees.
    val recOk = codecPrism[Directory]
      .field(_.contact)
      .union[Email]
      .fields(_.user, _.domain)
      .record
      .get(out)
      .toOption
      .contains((user = "ALICE", domain = "example.com"))
    byteOk.and(recOk)
  }

  // covers: per-element .each.union[Branch] — narrows every element to one union alternative,
  //   folding the elements that ARE that branch and leaving the others untouched. ONE fixture and
  //   ONE optic across all three carriers, because the three used to be three examples that
  //   differed only in which carrier the same Ledger was handed to: blocked framing exercises the
  //   element-level branch-index re-synthesis in reframeArray, canonical framing exercises
  //   spliceAll's, and the record face the parsed walk. The union filter leaves elements without
  //   the focus, so the writes are LENIENT; a strict one refuses for the Card element.
  "the .each.union[Branch] per-element focus: blocked framing, canonical framing, record face" >> {
    val ledger = Ledger("ann", List(Cash(100L), Card("4111"), Cash(250L)))
    val rec = ledgerRecord(ledger)
    val blocked = toBlockedBinary(rec, ledgerSchema)
    val bytes = toBinary(rec, ledgerSchema)
    val recordOut = cashT
      .record
      .modify(c => Cash(c.amount + 5L))(rec)
      .toEither
      .toOption
      .flatMap(out =>
        codecPrism[Ledger].getOption(toBinary(out.asInstanceOf[GenericRecord], ledgerSchema))
      )
    val strictRefuses = codecPrism[Ledger]
      .field(_.entries)
      .each
      .union[Cash]
      .modify(c => Cash(c.amount + 1L))(bytes)
      .refusals must beLike { case List(AvroFailure.UnionResolutionFailed(_, _)) => ok }

    // Read: only the Cash-branch elements fold in, in order.
    (cashT.foldMap(List(_))(blocked) === List(Cash(100L), Cash(250L)))
      // Write, blocked: Cash elements bumped, the Card element rides through untouched.
      .and(
        codecPrism[Ledger].getOption(cashT.modify(c => Cash(c.amount + 1L))(blocked).accepted) ===
          Some(Ledger("ann", List(Cash(101L), Card("4111"), Cash(251L))))
      )
      .and(
        codecPrism[Ledger].getOption(cashT.modify(c => Cash(c.amount * 2))(bytes).accepted) ===
          Some(Ledger("ann", List(Cash(200L), Card("4111"), Cash(500L))))
      )
      .and(recordOut === Some(Ledger("ann", List(Cash(105L), Card("4111"), Cash(255L)))))
      .and(strictRefuses)
  }

  // covers: Long.MinValue block count (negates to itself) is a structured parse failure, not a
  //   confident empty element walk
  "array block count Long.MinValue surfaces BinaryParseFailed" >> {
    val out = new ByteArrayOutputStream()
    val enc = EncoderFactory.get().binaryEncoder(out, null)
    enc.writeString("ann") // Basket.owner
    enc.writeLong(Long.MinValue) // items block count — adversarial
    enc.writeLong(0L) // "byte size" long the negative arm consumes
    enc.writeLong(0L) // terminator-shaped garbage
    enc.flush()
    val bytes = out.toByteArray

    AvroBinaryCursor.locateElements(
      bytes,
      basketSchema,
      Array(PathStep.Field("items")),
      Array(PathStep.Field("name")),
    ) match
      case Left(f)  => f.isInstanceOf[AvroFailure.BinaryParseFailed] === true
      case Right(r) =>
        unexpected("BinaryParseFailed", r)
  }

  // ---- Optional laws for the byte prism (canonical fixtures) -----------

  private given Arbitrary[Person] = Arbitrary(
    for
      n <- Gen.alphaStr.map(_.take(10)).suchThat(_.nonEmpty)
      a <- Gen.choose(0, 120)
    yield Person(n, a)
  )

  // covers: get-put (modify identity), put-get, put-put on the byte-carried Optional, on
  //   canonical (kindlings-encoded) payloads — the quotient the class docs state. Hand-rolled:
  //   discipline's OptionalTests compare S with ==, which is reference equality on Array[Byte].
  "byte prism Optional laws on canonical payloads: get-put / put-get / put-put" >> forAll {
    (p: Person, x: Int, y: Int) =>
      val ageL = codecPrism[Person].field(_.age)
      val s = toBinary(personRecord(p), personSchema)

      val getPut = Arrays.equals(ageL.modify(identity[Int])(s).accepted, s)
      val putGet = ageL.getOption(ageL.replace(x)(s).accepted).contains(x)
      val putPut = Arrays.equals(
        ageL.replace(y)(ageL.replace(x)(s).accepted).accepted,
        ageL.replace(y)(s).accepted,
      )
      val composeModify = Arrays.equals(
        ageL.modify((_: Int) + y)(ageL.modify((_: Int) + x)(s).accepted).accepted,
        ageL.modify((v: Int) => v + x + y)(s).accepted,
      )
      getPut && putGet && putPut && composeModify
  }

  // ---- F4: schema discipline (documented limitation, pinned) -----------

  // covers: a payload written under a STRUCTURALLY different schema does not parse — reads are
  //   None and writes refuse in EITHER mode (corrupt-looking bytes are not an absent focus). The
  //   byte walk performs no writer/reader resolution; the exact-writer-schema requirement is
  //   documented on AvroPrism / AvroBinaryCursor.
  "schema drift, incompatible shape: byte walk does not read, writes refuse (documented)" >> {
    // Writer schema: (extra: long, name: string, age: int) — the walk under Person's schema
    // reads `extra`'s varint bytes as `name`'s string length and derails.
    val fields = new ArrayList[Schema.Field]()
    fields.add(
      new Schema.Field(
        "extra",
        org.apache.avro.Schema.create(org.apache.avro.Schema.Type.LONG),
        null,
        null,
      )
    )
    fields.add(
      new Schema.Field(
        "name",
        org.apache.avro.Schema.create(org.apache.avro.Schema.Type.STRING),
        null,
        null,
      )
    )
    val v1Schema =
      org.apache.avro.Schema.createRecord("PersonV1", null, "eo.avro.test", false, fields)
    val v1Bytes = toBinary(
      buildRecord(v1Schema)("extra" -> java.lang.Long.valueOf(Long.MaxValue), "name" -> "Alice"),
      v1Schema,
    )

    inEveryMode { mode =>
      val nameL = codecPrism[Person](mode).field(_.name)
      (nameL.getOption(v1Bytes) === None)
        .and(
          nameL.modify(_.toUpperCase)(v1Bytes).refusals.refusedAs[AvroFailure.BinaryParseFailed]
        )
    }
  }

  // covers: same-typed field REORDER between writer and reader is undetectable from the bytes —
  //   the walk reads the wrong field with full confidence. This pin exists to document WHY the
  //   exact-writer-schema requirement is absolute, not merely "mostly Misses".
  "schema drift, same-typed reorder: byte walk reads the WRONG field (why the rule is absolute)" >> {
    // Writer laid the record out as (last, first); the prism's reader schema says (first, last).
    val fields = new ArrayList[Schema.Field]()
    fields.add(
      new Schema.Field(
        "last",
        org.apache.avro.Schema.create(org.apache.avro.Schema.Type.STRING),
        null,
        null,
      )
    )
    fields.add(
      new Schema.Field(
        "first",
        org.apache.avro.Schema.create(org.apache.avro.Schema.Type.STRING),
        null,
        null,
      )
    )
    val reordered =
      org.apache.avro.Schema.createRecord("FullName", null, "eo.avro.test", false, fields)
    val bytes = toBinary(buildRecord(reordered)("last" -> "Doe", "first" -> "John"), reordered)

    codecPrism[FullName].field(_.first).getOption(bytes) === Some("Doe")
  }

  // ---- reused write plumbing (issue #119) -----------------------------

  // covers: writeDatum's per-thread reused ByteArrayOutputStream / BinaryEncoder /
  //   GenericDatumWriter is safe on the three axes reuse introduces:
  //   (a) RETENTION — a result array handed to the caller is never disturbed by later writes on
  //       the same thread (every result is copied out by toByteArray); note the byte-face optic
  //       contracts already promise freshly-returned arrays.
  //   (b) ABORTED WRITE — a datum/schema mismatch throws mid-encode (surfaced as Left); the
  //       dirty buffer it leaves behind must never leak into the next write's bytes.
  //   (c) THREAD ISOLATION — the plumbing is ThreadLocal, so concurrent writers interleave
  //       freely and every thread's bytes equal the single-writer golden bytes.
  "reused write plumbing: retention, aborted write, thread isolation (issue #119)" >> {
    val pc = summon[AvroCodec[Person]]
    val p = Person("Alice", 42)
    val q = Person("Bob", 404)

    def encode(x: Person): Array[Byte] =
      AvroCodec.encodeValue(x)(using pc).getOrElse(throw new RuntimeException("encode failed"))

    val goldenP = encode(p)
    val goldenQ = encode(q)
    val snapshotP = goldenP.clone()
    val snapshotQ = goldenQ.clone()

    // 200 interleaved writes on THIS thread must not disturb the two retained results.
    (1 to 200).foreach { n => encode(if n % 2 == 0 then p else q); () }
    val churnOk = Arrays.equals(goldenP, snapshotP) && Arrays.equals(goldenQ, snapshotQ)

    val aborted = AvroCodec.encodeRecord("definitely not a record", pc.schema)
    val cleanAfterAbort = Arrays.equals(goldenP, encode(p))

    val results = new java.util.concurrent.ConcurrentLinkedQueue[Boolean]()
    val writers = (1 to 8).toList.map { _ =>
      val t = new Thread(() =>
        (1 to 50).foreach { n =>
          val x = if n % 2 == 0 then p else q
          val golden = if n % 2 == 0 then goldenP else goldenQ
          results.add(Arrays.equals(golden, encode(x)))
        }
      )
      t.start()
      t
    }
    writers.foreach(_.join())

    (aborted.isLeft === true)
      .and(churnOk === true)
      .and(cleanAfterAbort === true)
      .and(results.size() === 400)
      .and(results.contains(false) === false)
  }

end AvroWriteCorrectnessSpec
