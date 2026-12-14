package dev.constructive.eo
package avro

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import org.apache.avro.generic.GenericDatumWriter
import org.apache.avro.io.EncoderFactory
import org.apache.avro.{Conversion, LogicalType, LogicalTypes}

/** Encode-path reuse in [[AvroBinaryCursor.writeDatum]] — the per-thread `BinaryEncoder` the module
  * rebinds on every write (issue #119). A write that throws partway leaves bytes in the encoder's
  * buffer; the next write on the same thread must not emit them. Each property first runs a write
  * that fails after a `long` is buffered (a `null` in a later `string` field), then checks that the
  * next write on the same thread equals a fresh, independent encoding.
  */
class AvroEncoderReuseSpec extends Specification with ScalaCheck:

  private val schema: Schema = new Schema.Parser().parse(
    """{"type":"record","name":"Reuse","namespace":"eo.encoder.reuse.test",
      | "fields":[{"name":"n","type":"long"},{"name":"s","type":"string"}]}""".stripMargin
  )

  private def record(n: Long, s: String | Null): GenericRecord =
    val r = new GenericData.Record(schema)
    r.put("n", n)
    r.put("s", s)
    r

  /** Passes the record through: `encodeValue` then writes whatever the test hands it. */
  private given AvroCodec[GenericRecord] = new AvroCodec[GenericRecord]:
    def schema: Schema = AvroEncoderReuseSpec.this.schema
    def encode(a: GenericRecord): Conditional[Throwable, Any] = a
    def decodeEither(any: Any): Either[Throwable, GenericRecord] = Left(
      new UnsupportedOperationException
    )

  /** A fresh, independent encoding: its own stream, encoder and writer, under `data`'s model. */
  private def freshEncode(
      datum: GenericRecord,
      under: Schema = schema,
      data: GenericData = GenericData.get(),
  ): Array[Byte] =
    val out = new ByteArrayOutputStream()
    val enc = EncoderFactory.get().binaryEncoder(out, null)
    new GenericDatumWriter[GenericRecord](under, data).write(datum, enc)
    enc.flush()
    out.toByteArray

  private def afterFailedWrite(
      encode: GenericRecord => Either[AvroFailure, Array[Byte]]
  ) = forAll { (poison: Long, n: Long, s: String) =>
    val failed = encode(record(poison, null)).isLeft
    val good = record(n, s)
    failed && encode(good).map(_.toSeq) == Right(freshEncode(good).toSeq)
  }

  private val envelopeSchema: Schema = new Schema.Parser().parse(
    """{"type":"record","name":"Envelope","namespace":"eo.encoder.reuse.test",
      | "fields":[{"name":"id","type":"long"},{"name":"payload","type":"bytes"}]}""".stripMargin
  )

  /** An `Envelope` whose `payload` is encoded by the module itself, on the same thread, while the
    * outer write is in progress: apache-avro reads it through `get(1)` mid-write.
    */
  final private class ReentrantEnvelope(id: Long, inner: GenericRecord) extends IndexedRecord:
    def getSchema: Schema = envelopeSchema
    def put(i: Int, v: Any): Unit = throw new UnsupportedOperationException

    def get(i: Int): AnyRef =
      if i == 0 then java.lang.Long.valueOf(id)
      else java.nio.ByteBuffer.wrap(AvroCodec.encodeRecord(inner, schema).toOption.get)

  "a write nested in another write on the same thread leaves the outer one intact" >> forAll {
    (id: Long, n: Long, s: String) =>
      val inner = record(n, s)
      val expected = new GenericData.Record(envelopeSchema)
      expected.put("id", id)
      expected.put("payload", java.nio.ByteBuffer.wrap(freshEncode(inner)))
      AvroCodec.encodeRecord(ReentrantEnvelope(id, inner), envelopeSchema).map(_.toSeq) ==
        Right(freshEncode(expected, envelopeSchema).toSeq)
  }

  // A nested READ: a logical-type conversion that decodes through the module while apache-avro
  // reads the outer record (registered for this spec's own logical type only).
  private val nestedType = "eo-nested-decode-test"
  decodesThrough(nestedType, schema)

  /** Registers logical type `name` with a conversion that decodes its bytes under `into`. */
  private def decodesThrough(name: String, into: => Schema): Unit =
    LogicalTypes.register(name, (_: Schema) => new LogicalType(name))
    GenericData
      .get()
      .addLogicalTypeConversion(new Conversion[IndexedRecord]:
        def getConvertedType: Class[IndexedRecord] = classOf[IndexedRecord]
        def getLogicalTypeName: String = name
        override def fromBytes(b: ByteBuffer, s: Schema, t: LogicalType): IndexedRecord =
          val bytes = new Array[Byte](b.remaining)
          b.duplicate.get(bytes)
          AvroCodec.decodeRecord(bytes, into).toOption.get)

  private val nestedEnvelopeSchema: Schema = new Schema.Parser().parse(
    s"""{"type":"record","name":"NestedEnvelope","namespace":"eo.encoder.reuse.test",
      | "fields":[{"name":"id","type":"long"},
      |           {"name":"payload","type":{"type":"bytes","logicalType":"$nestedType"}},
      |           {"name":"tail","type":"long"}]}""".stripMargin
  )

  "a read nested in another read on the same thread leaves the outer one intact" >> forAll {
    (id: Long, n: Long, s: String, tail: Long) =>
      val raw = new GenericData.Record(nestedEnvelopeSchema)
      raw.put("id", id)
      raw.put("payload", ByteBuffer.wrap(freshEncode(record(n, s))))
      raw.put("tail", tail)
      // a GenericData without the conversion: the raw payload bytes go out as they are
      val bytes = freshEncode(raw, nestedEnvelopeSchema, new GenericData())
      AvroCodec.decodeRecord(bytes, nestedEnvelopeSchema) match
        case Right(r: GenericRecord) =>
          r.get("id") == id && r.get("tail") == tail &&
          recordsEqual(r.get("payload").asInstanceOf[IndexedRecord], record(n, s))
        case _ => false
  }

  // A read nested under the SAME schema instance, with apache-avro's fast reader off: there every
  // `GenericDatumReader` of one (writer, reader) pair on a thread shares one `ResolvingDecoder`
  // from avro's static per-thread cache, so the nested read must not use that one.
  private val selfType = "eo-nested-self-decode-test"
  decodesThrough(selfType, nodeSchema)

  private lazy val nodeSchema: Schema = new Schema.Parser().parse(
    s"""{"type":"record","name":"Node","namespace":"eo.encoder.reuse.test",
      | "fields":[{"name":"id","type":"long"},
      |           {"name":"child","type":["null",{"type":"bytes","logicalType":"$selfType"}]},
      |           {"name":"tail","type":"long"}]}""".stripMargin
  )

  private def node(id: Long, child: Array[Byte] | Null, tail: Long): Array[Byte] =
    val r = new GenericData.Record(nodeSchema)
    r.put("id", id)
    r.put("child", if child == null then null else ByteBuffer.wrap(child))
    r.put("tail", tail)
    freshEncode(r, nodeSchema, new GenericData())

  "a read nested under the same schema, with avro's fast reader off, leaves the outer one intact" >> {
    val data = GenericData.get()
    val fast = data.isFastReaderEnabled
    data.setFastReaderEnabled(false): Unit
    try
      AvroCodec.decodeRecord(node(1, node(2, null, 3), 4), nodeSchema) must beRight(
        beLike[IndexedRecord] {
          case r: GenericRecord =>
            val child = r.get("child").asInstanceOf[GenericRecord]
            (r.get("id") === 1L)
              .and(r.get("tail") === 4L)
              .and(child.get("id") === 2L)
              .and(child.get("tail") === 3L)
        }
      )
    finally data.setFastReaderEnabled(fast): Unit
  }

  "a failed write never leaks its buffered bytes into the next write on the thread" >> {
    "encodeRecord" >> afterFailedWrite(AvroCodec.encodeRecord(_, schema))
    "encodeValue" >> afterFailedWrite(AvroCodec.encodeValue(_))
  }

end AvroEncoderReuseSpec
