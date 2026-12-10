package dev.constructive.eo.demo.grpc

import dev.constructive.eo.data.{Affine, Conditional, ConditionalMode}
import dev.constructive.eo.jsoniter.{JsonSlice, JsoniterCodec, JsoniterFailure, JsoniterPrism}
import dev.constructive.eo.optics.Optic
import fs2.Chunk

/** A read-write optic whose focus may be missing: [[Model]]'s chains of a prism and lenses. */
type Focus[S, A] = Optic[S, S, A, A, Affine]

/** [[Focus]] on the wire: eo-jsoniter's prisms, whose writes return the new bytes or the
  * `Rejection` saying why they were refused (a focus that does not decode, a refused encode).
  */
type WireFocus[S, A] =
  Optic[S, Conditional[JsoniterFailure, S], A, Conditional[JsoniterFailure, A], Affine]

/** eo-jsoniter optics over a message as it arrives: JSON bytes. Each one scans the bytes for its
  * path and decodes only what it focuses, so no `Issue` is ever built.
  *
  * Classifying and filtering takes two steps. [[detail]] finds the message's `detail` (one scan,
  * past the 60 fields in front of it) and hands out that object's own bytes: a view of them, where
  * they lie in the message. The givens then read the few leaves the policy needs from those few
  * hundred bytes. Every optic here is in place (`JsoniterPrism.inPlace`): nothing is copied, from
  * the socket's read to the leaf.
  *
  * The paths are typed: `.field(_.impact)` is checked against the model when this file compiles, so
  * renaming a field breaks the build rather than the filter.
  *
  * Every optic here is `ConditionalMode.Lenient`: a leaf the message does not have (a severity on a
  * bug report) is an ordinary miss, read as `None`, and a write that misses it would pass the
  * message through rather than refuse it with a `Rejection` naming the path. (A read miss
  * allocates nothing in either mode.)
  */
object Wire:

  private val Lenient = ConditionalMode.Lenient

  /** A message's `detail` object: its own JSON, a view of it where it lies in the message (and the
    * message where it lies in the socket's read). A separate type, so the detail's optics can't be
    * pointed at a whole message. Like any slice it shares the read's array: judge it, don't keep it
    * ([[bytes]] copies it out).
    */
  opaque type DetailJson = JsonSlice

  // Typing a path needs a codec for every object on it; only the leaf's ever decodes anything.
  private given JsoniterCodec[Detail.Bug] = JsoniterCodec.derived
  private given JsoniterCodec[Detail.Incident] = JsoniterCodec.derived
  private given JsoniterCodec[Detail.Request] = JsoniterCodec.derived
  private given JsoniterCodec[Trace] = JsoniterCodec.derived
  private given JsoniterCodec[List[Frame]] = JsoniterCodec.derived
  private given JsoniterCodec[Frame] = JsoniterCodec.derived
  private given JsoniterCodec[Impact] = JsoniterCodec.derived
  private given JsoniterCodec[Service] = JsoniterCodec.derived
  private given JsoniterCodec[Customer] = JsoniterCodec.derived
  private given JsoniterCodec[Contract] = JsoniterCodec.derived

  /** A message as the optics read it: a view of its bytes where they lie, nothing copied (fs2's
    * `toByteBuffer` wraps an array slice's own array).
    */
  def json(message: Chunk.ArraySlice[Byte]): JsonSlice = JsonSlice(message.toByteBuffer)

  /** Message ⇀ its detail's bytes, as they lie in the message: nothing decoded, nothing copied. */
  val detail: WireFocus[JsonSlice, DetailJson] =
    JsoniterPrism.inPlace[Issue](Lenient).field(_.detail).raw

  /** Which kind of issue: the `"type"` field that names `Detail`'s case. */
  given kind: WireFocus[DetailJson, Kind] =
    // The one string path: `"type"` is the codec's tag, not a field of the model. A `Left` would be
    // a typo in this line, and every test reads this optic.
    JsoniterPrism
      .fromPath[Kind]("$.type", Lenient)
      .fold(e => throw IllegalArgumentException(e), _.inPlace)

  // Each case's leaves: the path from the case's own root, read off its own fields.
  given severity: WireFocus[DetailJson, Severity] =
    JsoniterPrism.inPlace[Detail.Incident](Lenient).field(_.severity)

  given tier: WireFocus[DetailJson, Tier] =
    JsoniterPrism.inPlace[Detail.Incident](Lenient).field(_.impact).field(_.service).field(_.tier)

  given module: WireFocus[DetailJson, Module] =
    JsoniterPrism.inPlace[Detail.Bug](Lenient).field(_.trace).field(_.frames).at(0).field(_.module)

  given plan: WireFocus[DetailJson, Plan] =
    JsoniterPrism
      .inPlace[Detail.Request](Lenient)
      .field(_.requester)
      .field(_.contract)
      .field(_.plan)

  given votes: WireFocus[DetailJson, Votes] =
    JsoniterPrism.inPlace[Detail.Request](Lenient).field(_.votes)

  /** A copy of the bytes, in an array of their own. */
  extension (detail: DetailJson) def bytes: Array[Byte] = detail.toArray
