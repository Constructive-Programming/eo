package dev.constructive.eo
package avro

/** Behaviour spec for the multi-field NamedTuple Prism ([[AvroPrism]] with a Fields focus) on the
  * Avro carrier: the partial-miss and failure surfaces. Its forAll properties (modify-identity,
  * place-then-get round-trip, the focused-modify ↔ chained-single-modify equivalence) live in
  * `AvroPrismLawsSpec` with the other member-write properties.
  */
class AvroFieldsPrismSpec extends Specification:

  import AvroSpecFixtures.*

  // ---- Atomic-read miss surface (D4) ------------------------------
  //
  // 2026-04-29 consolidation: 4 atomic-miss tests → 1 composite block.

  // covers: get on a record missing one of the selected fields surfaces Ior.Left(chain) with
  //   one PathMissing per missing field — never assembles a partial NamedTuple,
  //   modify on a partial-miss record refuses with the same PathMissing (Strict) or returns the
  //   ORIGINAL record (Lenient) — never a partially written record,
  //   getOption on a partial-miss record returns None
  "AvroFieldsPrism partial-miss surfaces (D4): get/modify/getOption" >> {
    val ageOnly = ageOnlyRecord(30)
    val L = codecPrism[Person].fields(_.name, _.age).record

    val getOk = L.get(ageOnly) match
      case Ior.Left(chain) =>
        (chain.length === 1L)
          .and(chain.headOption.get === AvroFailure.PathMissing(PathStep.Field("name")))
      case other =>
        unexpected("Ior.Left", other)

    val modifyOk =
      (L.modify(identity[NameAge])(ageOnly).refusals ===
        List(AvroFailure.PathMissing(PathStep.Field("name"))))
        .and(
          (L.withConditionalMode(ConditionalMode.Lenient)
            .modify(identity[NameAge])(ageOnly)
            .accepted eq ageOnly) === true
        )

    val optGetOk = L.getOption(ageOnly) === None

    getOk.and(modifyOk).and(optGetOk)
  }

  // covers: create's cover check — a record missing one selected field refuses with the same
  //   PathMissing modify reports (Strict) or comes back untouched (Lenient), never with the
  //   present fields written and the missing one dropped; a full cover writes every field
  "AvroFieldsPrism .record.create: a missing selected field settles per mode, a full cover writes" >> {
    val ageOnly = ageOnlyRecord(30)
    val L = codecPrism[Person].fields(_.name, _.age).record
    val bob: NameAge = (name = "Bob", age = 31)
    (L.create(bob)(ageOnly).refusals === List(AvroFailure.PathMissing(PathStep.Field("name"))))
      .and(
        (L.withConditionalMode(ConditionalMode.Lenient)
          .create(bob)(ageOnly)
          .accepted eq ageOnly) ===
          true
      )
      .and(nameAndAge(L.create(bob)(personRecord(Person("Alice", 30))).accepted) === ("Bob", 31))
  }

  // ---- .record.transform (AvroFocus.Fields.buildSubRecord) -----------------------------
  //
  // Unlike modify/get (which route through the ATOMIC readFields — any missing selected field
  // fails the whole read), transform projects the sub-record via buildSubRecord,
  // which is non-atomic: a missing selected field projects as `null` instead of failing.

  // covers: buildSubRecord's per-index projection loop — rewrite the projected NamedTuple
  //   sub-record directly (no codec decode/encode) and splice back; the untouched selected
  //   field (`age`) passes through the projection unchanged.
  //   NOTE (corrected, issue #96): an earlier note here blamed "a second differently-shaped
  //   .fields expansion in one file" for a macro hoisting bug ("reference to
  //   decode_String$macro$N outside the scope where it was defined"). That was a misreading —
  //   the number and shape of expansions per file is irrelevant. The real discriminator was
  //   given availability: this file brings `AvroCodec[NameAge]` into scope (`AvroSpecFixtures.given`), so the
  //   Person shape resolved, and any OTHER shape fell through to kindlings' auto-derivation,
  //   which could not construct the macro's `*:`-spelled NamedTuple. Fixed at the source in
  //   `MacroSelectors.tupleTypeOf`; `NamedTupleSpellingSpec` carries two differently-shaped
  //   given-free expansions in one file as the standing witness.
  "AvroFieldsPrism .record.transform: sub-record rewrite splices back, sibling survives" >> {
    val record = personRecord(Person("alice", 30))
    val L = codecPrism[Person].fields(_.name, _.age).record

    def upperName(sub: IndexedRecord): IndexedRecord =
      val fresh = new GenericData.Record(sub.getSchema)
      val namePos = sub.getSchema.getField("name").pos
      fresh.put(namePos, sub.get(namePos).toString.toUpperCase)
      val agePos = sub.getSchema.getField("age").pos
      fresh.put(agePos, sub.get(agePos))
      fresh

    val out = L.transform(upperName)(record).accepted
    nameAndAge(out) === ("ALICE", 30)
  }

  // covers: buildSubRecord's missing-field branch (`if parentField == null then null`) — unlike
  //   readFields (which misses on ANY missing selected field), transform's
  //   non-atomic projection succeeds even when a selected field is absent from the schema, and
  //   overlayFields silently drops the update for a field the parent schema doesn't have
  "AvroFieldsPrism .record.transform on a schema-drifted parent: missing field projects as null, present field still rewrites" >> {
    val ageOnly = ageOnlyRecord(30)
    val L = codecPrism[Person].fields(_.name, _.age).record

    val bumpAge: IndexedRecord => IndexedRecord = sub =>
      val fresh = new GenericData.Record(sub.getSchema)
      val namePos = sub.getSchema.getField("name").pos
      val agePos = sub.getSchema.getField("age").pos
      fresh.put(namePos, sub.get(namePos)) // null — "name" is absent from ageOnly's schema
      fresh.put(agePos, sub.get(agePos).asInstanceOf[Integer].intValue + 1)
      fresh

    L.transform(bumpAge)(ageOnly).accepted.get(0).asInstanceOf[Integer].intValue === 31
  }

  // ---- Helpers -----------------------------------------------------

  /** Build an `age`-only record (no `name` field) under a one-field schema. The walker reaches this
    * record as the parent of `.fields(_.name, _.age)` and surfaces `PathMissing(name)` for the
    * missing slot.
    */
  private def ageOnlyRecord(age: Int): GenericRecord =
    val rec = oneFieldRecord("Person", "age", Schema.Type.INT, Integer.valueOf(age))
    rec

end AvroFieldsPrismSpec
