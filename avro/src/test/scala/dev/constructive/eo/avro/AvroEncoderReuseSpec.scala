package dev.constructive.eo
package avro

import java.io.ByteArrayOutputStream
import org.apache.avro.generic.GenericDatumWriter
import org.apache.avro.io.EncoderFactory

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

  private def freshEncode(datum: GenericRecord): Array[Byte] =
    val out = new ByteArrayOutputStream()
    val enc = EncoderFactory.get().binaryEncoder(out, null)
    new GenericDatumWriter[GenericRecord](schema).write(datum, enc)
    enc.flush()
    out.toByteArray

  private def afterFailedWrite(
      encode: GenericRecord => Either[AvroFailure, Array[Byte]]
  ) = forAll { (poison: Long, n: Long, s: String) =>
    val failed = encode(record(poison, null)).isLeft
    val good = record(n, s)
    failed && encode(good).map(_.toSeq) == Right(freshEncode(good).toSeq)
  }

  "a failed write never leaks its buffered bytes into the next write on the thread" >> {
    "encodeRecord" >> afterFailedWrite(AvroCodec.encodeRecord(_, schema))
    "encodeValue" >> afterFailedWrite(AvroCodec.encodeValue(_))
  }

end AvroEncoderReuseSpec
