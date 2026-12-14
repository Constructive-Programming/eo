package dev.constructive.eo.avro

/** vulcan ↔ eo bridge: derive eo's `AvroCodec` from a `vulcan.Codec`, or back with `asVulcan`.
  * Entry points are [[dev.constructive.eo.avro.vulcan.AvroVulcan.codec]] (with an explicit schema,
  * or resolving it from the codec as an `Either`),
  * [[dev.constructive.eo.avro.vulcan.AvroVulcan.recordBuilder]] (a
  * [[dev.constructive.eo.avro.vulcan.WholeRecordBuilder]] for a record type), and the opt-in
  * `import dev.constructive.eo.avro.vulcan.given`, which lets every vulcan codec in scope serve as
  * an `AvroCodec`. vulcan is an '''Optional''' dependency of `eo-avro`.
  */
package object vulcan
