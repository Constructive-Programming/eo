package dev.constructive.eo
package avro
package laws

import scala.collection.immutable.ArraySeq

import _root_.dev.constructive.eo.data.Affine
import _root_.dev.constructive.eo.laws.{ConditionalTraversalLaws, ConditionalWriteLaws}
import _root_.dev.constructive.eo.laws.discipline.{ConditionalTraversalTests, ConditionalWriteTests}

/** Unit 9: witness that the avro optics are lawful fallible optics. The record face of
  * [[AvroPrism]] (an [[AvroRecordPrism]], reached via `.record`) and the byte face are
  * `Affine`-carried and their writes return `Conditional[AvroFailure, _]`, so the honest discipline
  * ruleset is `ConditionalWriteTests`, in both `ConditionalMode`s: on a full-cover Avro fixture,
  * and on a drilled union branch read through a codec that refuses (an odd reading neither decodes
  * nor encodes) on both faces; the byte traversal runs `ConditionalTraversalTests`. On top of them
  * this spec RE-ADDS the two reverseGet round-trip laws for the root full-cover prism (still honest
  * there), ADDS drilled-seam coverage through the generic extension (the sibling-preserving path
  * the old Either carrier got wrong), and keeps ScalaCheck property coverage of the member write
  * surface.
  *
  * Mirrors `dev.constructive.eo.circe.JsonFieldsPrismLawsSpec` block-for-block — same shape, same
  * scenario count — with two Avro-forced deviations:
  *
  *   1. '''The full-cover discipline fixture is the IDENTITY full-cover prism
  *      `codecPrism[Pair].record` (focus = `Pair`), not against
  *      `codecPrism[Pair].fields(_.a, _.b).record` (focus = NamedTuple).''' The write laws compare
  *      sources with universal `==`. For `IndexedRecord`, `GenericData.Record.equals` is
  *      schema-instance-sensitive: two records are equal only when their schemas are the same
  *      instance AND their fields compare structurally. A `.fields(...)` cover encodes `a` through
  *      the NamedTuple's codec — the resulting record carries kindlings' synthesised `NamedTuple`
  *      schema, which is NOT the same instance as the `Pair` schema even when the field set is
  *      identical. Concrete numbers from the smoke test we ran before writing this file
  *      (Pair{a:Int, b:String} vs PairFocus NamedTuple, both with kindlings-default config):
  *
  * {{{
  *      Pair record schema fullName:    "Pair"
  *      NamedTuple schema fullName:     "NamedTuple"
  *      Rebuilt schema fullName:        "NamedTuple"
  *      rebuilt == record:              false      // Schema mismatch
  *      GenericData.compare:            0          // Values match positionally
  * }}}
  *
  * The `==`-based law fails on the schema check, even though the values are structurally equal. The
  * shared structural [[Eq]] given (`given Eq[IndexedRecord]` from the package object) routes
  * through `GenericData.compare` and would pass; but the laws don't take a cats `Eq[S]` — they use
  * `==` directly (mirroring Monocle). So we shift the discipline ruleset to a fixture where the
  * focus IS the source: `codecPrism[Pair].record` with focus = `Pair`. `reverseGet` re-encodes
  * `Pair` through the same codec under the same schema, and the law holds. Partial-cover behaviour
  * is still witnessed by [[AvroFieldsPrismSpec]]'s forAll properties + the `forAll` block here
  * (which uses `Eq[IndexedRecord]` for comparison).
  *
  * The smoke test that produced those numbers lives in the conversation history; the fact that it
  * produced `rebuilt == record: false` was the criterion to move the discipline ruleset off
  * `.fields(_.a, _.b)`.
  *
  *   2. '''The `.union[Long]` Prism is structurally NOT a Prism for the discipline-laws purpose.'''
  *      `partialRoundTripOneWay` requires `reverseGet(getOption(s).get) == s` — but a union prism's
  *      `reverseGet(longValue)` produces an empty / null-filled parent record (since the union
  *      branch lives several path-steps deep and the prism layer's reverseGet has no parent
  *      context). Concrete: `unionPrism.reverseGet(99L)` produces a `Transaction` record with all
  *      slots null, which throws `NullPointerException` on apache-avro's `Record.equals`. We
  *      witness the union prism's partial round-trip on the `Some` branch via forAll instead.
  *
  * The byte face's source is an `Array[Byte]`, whose `==` is reference equality, so its laws run on
  * the optic seen through [[AvroPrismLawsSpec.contentEquality]] (sources as `ArraySeq[Byte]`).
  *
  * forAll properties separately exercise the member write surface.
  */
class AvroPrismLawsSpec extends Specification with Discipline with ScalaCheck:

  import AvroSpecFixtures.{NameAge, Person, Transaction, personRecord, transactionRecord}
  import AvroPrismLawsSpec.*
  import AvroPrismLawsSpec.given

  // ---- discipline ConditionalWriteLaws --------------------------------
  //
  // The record face is `Affine`-carried (an Optional, not a Prism): a drilled focus lives inside a
  // record, so rebuilding needs the siblings, which a Prism's reverseGet can't see. Its writes can
  // be refused, so the honest discipline ruleset is `ConditionalWriteTests`, once per
  // `ConditionalMode`: on the full-cover identity prism `codecPrism[Pair].record` (focus = Pair):
  // `modify(identity)` re-encodes through the same codec under the same schema, so universal `==`
  // holds (see class doc for the smoke-test numbers on why `.fields(_.a, _.b)` does NOT survive
  // `==`); and on a drilled union branch read through [[AvroPrismLawsSpec.Even]], whose sources
  // hold hits, absent branches (`None`) and readings that do not decode, on both faces.
  //
  // Migrating Prism→Optional drops the two reverseGet round-trip laws — but those were only ever
  // honest for the ROOT full-cover prism anyway, and we RE-ADD them explicitly below (root
  // reverseGet round-trips) PLUS gain new drilled-seam coverage (the drilled generic extension,
  // which the old Either carrier got structurally wrong). Net: more laws, not fewer.

  val pairRecordPrism: AvroRecordPrism[Pair] = codecPrism[Pair].record

  for m <- ConditionalMode.values do
    checkAll(
      s"AvroRecordPrism — codecPrism[Pair].record (full cover, ConditionalWrite, $m)",
      new ConditionalWriteTests[IndexedRecord, Pair, AvroFailure]:
        val laws = recordLaws(codecPrism[Pair](m).record, m)
      .fallibleWrite,
    )
    checkAll(
      s"AvroRecordPrism — Meter.reading.union[Long] through a refusing codec (ConditionalWrite, $m)",
      new ConditionalWriteTests[IndexedRecord, Long, AvroFailure]:
        val laws = recordLaws(readingPrism(m).record, m)
      .fallibleWrite(using arbMeterRecord),
    )
    checkAll(
      s"AvroPrism bytes — Meter.reading.union[Long] through a refusing codec (ConditionalWrite, $m)",
      new ConditionalWriteTests[Bytes, Long, AvroFailure]:
        val laws = bytesLaws(readingPrism(m), m)
      .fallibleWrite(using arbMeterBytes),
    )
    checkAll(
      s"AvroTraversal bytes — codecPrism[Basket].items.each.name (ConditionalTraversal, $m)",
      new ConditionalTraversalTests[Bytes, String, AvroFailure]:
        val laws = new ConditionalTraversalLaws[Bytes, String, AvroFailure]:
          val traversal = contentEquality(codecPrism[AvroSpecFixtures.Basket](m).items.each.name)
      .fallibleTraversal(using arbBasketBytes),
    )

  // Retain the two Prism round-trip laws the discipline migration drops — still honest for the
  // ROOT full-cover prism, whose `reverseGet` re-encodes the whole record. `reverseGet` remains a
  // member exactly so these hold; proving them keeps the root's Prism-strength coverage.
  "root full-cover reverseGet round-trips (getOption∘reverseGet and reverseGet∘getOption)" >> forAll {
    (p: Pair) =>
      val record = summon[AvroCodec[Pair]].encode(p).accepted.asInstanceOf[IndexedRecord]
      // getOption ∘ reverseGet == id
      val otherWay = pairRecordPrism.get(pairRecordPrism.reverseGet(p).accepted) match
        case Ior.Right(read) => read == p
        case _               => false
      // reverseGet ∘ getOption == id (structurally, on the record)
      val oneWay = pairRecordPrism.get(record) match
        case Ior.Right(read) => recordsEqual(pairRecordPrism.reverseGet(read).accepted, record)
        case _               => false
      otherWay && oneWay
  }

  // The regression that would have caught the sibling-drop FIRST — the shared [[SeamLaws]] run on
  // a DRILLED optic through the generic `.modify` / `.replace` seam, read back through
  // [[AvroPrismLawsSpec.settled]]. The old `Either` carrier's `from(Right) = reverseGet` fails
  // `seam modify identity` / `seam replace overwrite` here (drops `age`); the full-cover laws above
  // could never reach it. Uses the
  // structural record Eq because `IndexedRecord` `==` is schema-instance-sensitive, and a
  // Person-record Arbitrary so the `.field(_.name)` walk actually Hits (a Pair record would Miss
  // and the law would pass vacuously).
  private val arbPersonRecord: Arbitrary[IndexedRecord] =
    Arbitrary(arbPerson.arbitrary.map(personRecord))

  checkAll(
    "AvroRecordPrism drilled seam — codecPrism[Person].field(_.name).record",
    new SeamTests[IndexedRecord, String]:
      val laws: SeamLaws[IndexedRecord, String] = new SeamLaws[IndexedRecord, String]:
        val optic = settled(codecPrism[Person](ConditionalMode.Lenient).field(_.name).record)
        val eqv = recordsEqual
    .seam(using arbPersonRecord, summon[Arbitrary[String]], summon[Cogen[String]]),
  )

  // Tier 1 — an INDEX-drilled seam (AvroWalk.addListSlots' `i == idx` splice arm), companion of
  // the Field-drilled seam above. `arbBasket` always builds a 3-element `items` list, so `.at(1)`
  // Hits on every generated sample (no vacuous-pass risk).
  private val arbBasketRecord: Arbitrary[IndexedRecord] =
    Arbitrary(arbBasket.arbitrary.map(b => AvroSpecFixtures.basketRecord(b): IndexedRecord))

  checkAll(
    "AvroRecordPrism drilled seam (Index) — codecPrism[Basket].field(_.items).at(1).record",
    new SeamTests[IndexedRecord, AvroSpecFixtures.Order]:
      val laws: SeamLaws[IndexedRecord, AvroSpecFixtures.Order] =
        new SeamLaws[IndexedRecord, AvroSpecFixtures.Order]:
          val optic = settled(
            codecPrism[AvroSpecFixtures.Basket](ConditionalMode.Lenient).field(_.items).at(1).record
          )
          val eqv = recordsEqual
    .seam(using
      arbBasketRecord,
      summon[Arbitrary[AvroSpecFixtures.Order]],
      summon[Cogen[AvroSpecFixtures.Order]],
    ),
  )

  // ---- forAll properties on the member write surface ---------------
  //
  // 2026-04-29 consolidation: 11 forAll blocks across 3 should{}'s → 3 composite forAll
  // properties (one per surface).

  // covers: AvroFieldsPrism modify(identity) on valid Person writes the record back,
  //   modify(f) on valid record writes the updated fields,
  //   get(valid record) decodes to a NameAge whose name/age match the Person,
  //   place-then-getOption round-trips the focus,
  //   two-step modify on disjoint fields == composed single .fields modify
  "AvroFieldsPrism .fields member-write forAll: modify-id / modify / get / round-trip / compose" >> forAll {
    (p: Person, suffix: String, newName: String, newAge: Int) =>
      val record = personRecord(p)
      val L = codecPrism[Person].fields(_.name, _.age).record
      val f: NameAge => NameAge = nt => (name = nt.name + suffix, age = nt.age)

      val modIdOk =
        L.modify(identity[NameAge])(record).toEither.toOption.exists(recordsEqual(_, record))

      val expectedMod = personRecord(p.copy(name = p.name + suffix))
      val modOk = L.modify(f)(record).toEither.toOption.exists(recordsEqual(_, expectedMod))

      val getOk = L.get(record) match
        case Ior.Right(nt) => nt.name == p.name && nt.age == p.age
        case _             => false

      val nt: NameAge = (name = newName, age = newAge): NameAge
      val roundTripOk = L.place(nt)(record).toEither.toOption.flatMap(L.getOption) match
        case Some(read) => read.name == newName && read.age == newAge
        case None       => false

      val nameL = codecPrism[Person].field(_.name).record
      val ageL = codecPrism[Person].field(_.age).record
      val stepByStep =
        nameL
          .modify((s: String) => s.toUpperCase)(record)
          .toEither
          .flatMap(r => ageL.modify((i: Int) => i + 1)(r).toEither)
      val both =
        L.modify((nt: NameAge) => (name = nt.name.toUpperCase, age = nt.age + 1): NameAge)(record)
      val composeOk = (stepByStep, both.toEither) match
        case (Right(a), Right(b)) => recordsEqual(a, b)
        case _                    => false

      modIdOk && modOk && getOk && roundTripOk && composeOk
  }

  // covers: AvroPrism .union[Long] get-then-place on the Some(long) branch round-trips the long,
  //   .union[Long] modify(identity) on the Some(long) branch is record-equivalent to the input,
  //   .union[Long] compose-modify on the Some(long) branch: (g ∘ f) ≡ g.after(f) on the hit branch
  //
  // Discipline `PrismTests` is unsound on `.union[Long]` for the reverseGet-loses-parent reason
  // documented in the class doc — these three laws are the meaningful ones on the Some branch.
  "AvroPrism .union[Long] on Option[Long] forAll: get / modify-id / compose-modify on Some" >> forAll {
    (id: String, n: Long) =>
      val record = transactionRecord(Transaction(id, Some(n)))
      val U = codecPrism[Transaction].field(_.amount).union[Long].record

      val getOk = U.get(record) match
        case Ior.Right(read) => read == n
        case _               => false

      val modIdOk =
        U.modify(identity[Long])(record).toEither.toOption.exists(recordsEqual(_, record))

      val f: Long => Long = _ + 1L
      val g: Long => Long = _ * 2L
      val twoStep = U.modify(f)(record).toEither.flatMap(r => U.modify(g)(r).toEither)
      val composed = U.modify(f.andThen(g))(record)
      val composeOk = (twoStep, composed.toEither) match
        case (Right(a), Right(b)) => recordsEqual(a, b)
        case _                    => false

      getOk && modIdOk && composeOk
  }

  // covers: AvroTraversal's record face (`.record`) modify(identity) on a valid Basket record
  //   writes the record back,
  //   compose-modify: T.modify(f).andThen(T.modify(g)) == T.modify(g.compose(f)),
  //   replaceIdempotent: T.replace(a).andThen(T.replace(a)) == T.replace(a)
  //
  // The record-carried face exercised here (`AvroRecordTraversal`, via `.record`) isn't an Optic at
  // all (source is a flat IndexedRecord; the multi-focus shape lives entirely inside the surface),
  // so the discipline `ConditionalTraversalTests` run on the byte traversal above; the two
  // universal Traversal laws + the replace-idempotence behaviour are witnessed here by hand.
  "AvroTraversal record-face forAll: modify-id / compose-modify / replace-idempotent" >> forAll {
    (b: AvroSpecFixtures.Basket, suffix: String, name: String) =>
      val record = AvroSpecFixtures.basketRecord(b)
      val T = codecPrism[AvroSpecFixtures.Basket].items.each.name.record

      val modIdOk =
        T.modify(identity[String])(record).toEither.toOption.exists(recordsEqual(_, record))

      val f: String => String = _.toUpperCase
      val g: String => String = _ + suffix
      val twoStep = T.modify(f)(record).toEither.flatMap(r => T.modify(g)(r).toEither)
      val composed = T.modify(f.andThen(g))(record)
      val composeOk = (twoStep, composed.toEither) match
        case (Right(a), Right(c)) => recordsEqual(a, c)
        case _                    => false

      val once = T.modify(_ => name)(record).toEither
      val twice = once.flatMap(r => T.modify(_ => name)(r).toEither)
      val idemOk = (once, twice) match
        case (Right(a), Right(c)) => recordsEqual(a, c)
        case _                    => false

      modIdOk && composeOk && idemOk
  }

  // ---- Helpers -----------------------------------------------------

  /** Compare two records via apache-avro's structural compare. Uses the lhs's schema as the
    * comparison schema so two records under different schema instances but identical declared
    * shapes compare equal positionally.
    */
  private def recordsEqual(a: IndexedRecord, b: IndexedRecord): Boolean =
    a.getSchema == b.getSchema &&
      GenericData.get().compare(a, b, a.getSchema) == 0

end AvroPrismLawsSpec

object AvroPrismLawsSpec:

  // ---- Law plumbing -------------------------------------------------

  /** A byte payload compared by content: the byte face's laws run on its sources as `ArraySeq`. */
  type Bytes = ArraySeq[Byte]

  /** A byte-face optic over [[Bytes]]: reads see the array, what a write returns is wrapped back.
    */
  def contentEquality[A, F[_, _]](
      o: Optic[
        Array[Byte],
        Conditional[AvroFailure, Array[Byte]],
        A,
        Conditional[AvroFailure, A],
        F
      ]
  ): Optic[Bytes, Conditional[AvroFailure, Bytes], A, Conditional[AvroFailure, A], F] =
    Optic
      .outerProfunctor[A, Conditional[AvroFailure, A], F]
      .dimap(o)((b: Bytes) => b.unsafeArray.asInstanceOf[Array[Byte]])(
        _.map(ArraySeq.unsafeWrapArray)
      )

  /** Whether a miss refuses whatever the mode — the focus is there but does not read. */
  private def unreadable[T](miss: Conditional[AvroFailure, T]): Boolean =
    miss.refusals.exists(AvroFocus.refuses(_, ConditionalMode.Lenient))

  /** [[ConditionalWriteLaws]] for a record face, through its own fused writes. */
  def recordLaws[A](
      p: AvroRecordPrism[A],
      m: ConditionalMode
  ): ConditionalWriteLaws[IndexedRecord, A, AvroFailure] =
    new ConditionalWriteLaws[IndexedRecord, A, AvroFailure]:
      val optic = p
      val mode = m
      override def write(f: A => Conditional[AvroFailure, A])(s: IndexedRecord) = p.modify(f)(s)
      override def place(a: A)(s: IndexedRecord) = p.place(a)(s)
      override def readFails(s: IndexedRecord) = p.to(s).fold(unreadable, (_, _) => false)

  /** [[ConditionalWriteLaws]] for a byte face, through the carrier seam. */
  def bytesLaws[A](
      p: AvroPrism[A],
      m: ConditionalMode
  ): ConditionalWriteLaws[Bytes, A, AvroFailure] =
    new ConditionalWriteLaws[Bytes, A, AvroFailure]:
      val optic = contentEquality(p)
      val mode = m
      override def readFails(s: Bytes) = optic.to(s).fold(unreadable, (_, _) => false)

  /** A record prism read back as a total `Optic[IndexedRecord, IndexedRecord, A, A, Affine]` for
    * the `T = S` seam laws: a write that lands is its record, and a rejection becomes [[Refused]],
    * which no generated source equals — so any refusal fails those laws.
    */
  def settled[A](p: AvroRecordPrism[A]): Optic[IndexedRecord, IndexedRecord, A, A, Affine] =
    settled(p, Refused)

  /** [[settled]] over any source: a rejection becomes `refused`, a value no source may equal. */
  def settled[S, A](
      p: Optic[S, Conditional[AvroFailure, S], A, Conditional[AvroFailure, A], Affine],
      refused: S,
  ): Optic[S, S, A, A, Affine] =
    new Optic[S, S, A, A, Affine]:
      type X = p.X
      def to(s: S): Affine[X, A] = p.to(s)
      def from(x: Affine[X, A]): S = p.from(x).getOrElse(refused)

  private val Refused: IndexedRecord = new GenericData.Record(
    Schema.createRecord("Refused", null, "eo.avro.test", false, new ArrayList[Schema.Field]())
  )

  given Arbitrary[AvroFailure] = Arbitrary(
    Gen.alphaStr.map(s => AvroFailure.PathMissing(PathStep.Field(s.take(5))))
  )

  // ---- A drilled union branch read through a refusing codec ----------

  case class Meter(id: String, reading: Option[Long])

  object Meter:
    given AvroEncoder[Meter] = AvroEncoder.derived
    given AvroDecoder[Meter] = AvroDecoder.derived
    given AvroSchemaFor[Meter] = AvroSchemaFor.derived

  /** A `long` codec for even numbers only: an odd value neither decodes nor encodes. */
  val Even: AvroCodec[Long] = new AvroCodec[Long]:
    val schema: Schema = Schema.create(Schema.Type.LONG)
    def encode(n: Long): Conditional[Throwable, Any] =
      if n % 2 == 0 then java.lang.Long.valueOf(n)
      else Conditional.reject(new IllegalArgumentException("odd"))
    def decodeEither(any: Any): Either[Throwable, Long] = any match
      case n: java.lang.Long if n % 2 == 0 => Right(n.longValue)
      case _                               => Left(new IllegalArgumentException("odd"))

  /** `Meter.reading`'s long branch, read and written through [[Even]]. */
  def readingPrism(m: ConditionalMode): AvroPrism[Long] =
    given AvroCodec[Long] = Even
    codecPrism[Meter](m).field(_.reading).union[Long]

  private val meterGen: Gen[Meter] = for
    id <- Gen.alphaStr.map(_.take(6))
    reading <- Gen.frequency(
      1 -> Gen.const(None),
      3 -> Gen.choose(-500L, 500L).map(n => Some(n * 2)),
      1 -> Gen.choose(-500L, 500L).map(n => Some(n * 2 + 1)),
    )
  yield Meter(id, reading)

  private def meterRecord(meter: Meter): IndexedRecord =
    summon[AvroCodec[Meter]].encode(meter).accepted.asInstanceOf[IndexedRecord]

  /** Meters with an even reading (a hit), an odd one (does not read) or none (an absent branch). */
  val arbMeterRecord: Arbitrary[IndexedRecord] = Arbitrary(meterGen.map(meterRecord))

  /** [[arbMeterRecord]]'s payloads, sometimes cut short (bytes that do not parse). */
  val arbMeterBytes: Arbitrary[Bytes] = Arbitrary(
    for
      bytes <- meterGen.map(m => AvroCodec.encodeValue(m).toOption.get)
      cut <- Gen.frequency(5 -> Gen.const(0), 1 -> Gen.const(1))
    yield ArraySeq.unsafeWrapArray(bytes.dropRight(cut))
  )

  val arbBasketBytes: Arbitrary[Bytes] = Arbitrary(
    arbBasket
      .arbitrary
      .map(b => ArraySeq.unsafeWrapArray(AvroCodec.encodeValue(b).toOption.get))
  )

  // ---- Full-cover identity fixture for the discipline Prism laws ----
  //
  // A 2-field case class. PrismTests runs against `codecPrism[Pair].record`
  // — the IDENTITY prism whose focus IS Pair — so `reverseGet`
  // re-encodes through the same codec under the same Pair schema and
  // universal `==` works (see class doc for the smoke-test numbers
  // showing why `.fields(_.a, _.b)` does NOT survive `==`).

  case class Pair(a: Int, b: String)

  object Pair:

    given AvroEncoder[Pair] = AvroEncoder.derived
    given AvroDecoder[Pair] = AvroDecoder.derived
    given AvroSchemaFor[Pair] = AvroSchemaFor.derived

  // ---- Arbitrary instances for the laws --------------------------

  given arbPair: Arbitrary[Pair] = Arbitrary {
    for
      a <- Arbitrary.arbitrary[Int]
      b <- Gen.alphaNumStr
    yield Pair(a, b)
  }

  /** Arbitrary[IndexedRecord] for the discipline PrismTests source side. Sourced from `Pair` so the
    * full-cover identity prism can round-trip cleanly.
    */
  given arbIndexedRecord: Arbitrary[IndexedRecord] = Arbitrary(
    arbPair
      .arbitrary
      .map(p => summon[AvroCodec[Pair]].encode(p).accepted.asInstanceOf[IndexedRecord])
  )

  given cogenPair: Cogen[Pair] = Cogen[(Int, String)].contramap(p => (p.a, p.b))

  // ---- Arbitrary instances for the forAll properties --------------
  //
  // Person / Basket / Order arbitraries are local to this spec (mirror the equivalent block in
  // JsonFieldsPrismLawsSpec / AvroFieldsPrismSpec).

  given arbPerson: Arbitrary[AvroSpecFixtures.Person] = Arbitrary(
    for
      n <- Gen.alphaStr.map(_.take(10)).suchThat(_.nonEmpty)
      a <- Gen.choose(0, 120)
    yield AvroSpecFixtures.Person(n, a)
  )

  given arbOrder: Arbitrary[AvroSpecFixtures.Order] = Arbitrary(
    for
      n <- Gen.alphaStr.map(_.take(10)).suchThat(_.nonEmpty)
      p <- Gen.choose(0.0, 1000.0)
      q <- Gen.choose(0, 100)
    yield AvroSpecFixtures.Order(n, p, q)
  )

  given cogenOrder: Cogen[AvroSpecFixtures.Order] =
    Cogen[(String, Double, Int)].contramap(o => (o.name, o.price, o.qty))

  given arbBasket: Arbitrary[AvroSpecFixtures.Basket] = Arbitrary(
    for
      owner <- Gen.alphaStr.map(_.take(10)).suchThat(_.nonEmpty)
      items <- Gen.listOfN(3, arbOrder.arbitrary)
    yield AvroSpecFixtures.Basket(owner, items)
  )

end AvroPrismLawsSpec
