package dev.constructive.eo.jsoniter

import cats.Eq

/** Why a write through an eo-jsoniter optic was refused: the failures in the
  * [[dev.constructive.eo.data.Rejection]] a write returns.
  *
  * Every case carries `path`: the steps of the optic's path up to and including the one at which it
  * failed (`Nil` is the document itself). [[message]] renders it as a JSONPath.
  *
  * Equality is structural, a `cause` included: two causes are equal when they are of the same class
  * and carry the same message, so the same refusal compares equal however often it is produced.
  */
enum JsoniterFailure:

  /** A field, or an array index, that is not there. Under `ConditionalMode.Strict` only. */
  case PathMissing(path: List[PathStep])

  /** A field step on a value that is not an object, or an index / wildcard step on one that is not
    * an array. Under `ConditionalMode.Strict` only.
    */
  case WrongShape(path: List[PathStep])

  /** Bytes that are not JSON where the path had to read. Under `ConditionalMode.Strict` only. */
  case Malformed(path: List[PathStep])

  /** The focus is there, but the codec refused to decode it. In either mode: the focus is present,
    * so this is not a miss.
    */
  case DecodeFailed(path: List[PathStep], cause: Throwable)

  /** The codec refused to encode the value being written. In either mode. */
  case EncodeRefused(path: List[PathStep], cause: Throwable)

  /** Human-readable diagnostic; `toString` keeps the structural form. */
  def message: String = this match
    case PathMissing(p)      => s"path missing at ${JsoniterFailure.render(p)}"
    case WrongShape(p)       => s"wrong shape at ${JsoniterFailure.render(p)}"
    case Malformed(p)        => s"malformed JSON at ${JsoniterFailure.render(p)}"
    case DecodeFailed(p, c)  => s"decode failed at ${JsoniterFailure.render(p)}: ${c.getMessage}"
    case EncodeRefused(p, c) => s"encode refused at ${JsoniterFailure.render(p)}: ${c.getMessage}"

  override def equals(other: Any): Boolean = (this, other) match
    case (PathMissing(p), PathMissing(q))           => p == q
    case (WrongShape(p), WrongShape(q))             => p == q
    case (Malformed(p), Malformed(q))               => p == q
    case (DecodeFailed(p, c), DecodeFailed(q, d))   => p == q && JsoniterFailure.same(c, d)
    case (EncodeRefused(p, c), EncodeRefused(q, d)) => p == q && JsoniterFailure.same(c, d)
    case _                                          => false

  override def hashCode: Int = (ordinal, path).##

  /** The path of the step at which the optic failed. */
  def path: List[PathStep]

object JsoniterFailure:

  /** Structural, as [[equals]]: lets `Eq[NonEmptyChain[JsoniterFailure]]` and cats' `===` resolve,
    * as for eo-circe's `JsonFailure` and eo-avro's `AvroFailure`.
    */
  given Eq[JsoniterFailure] = Eq.fromUniversalEquals

  /** Causes compare by class and message: a codec throws a fresh exception per call. */
  private def same(c: Throwable, d: Throwable): Boolean =
    c.getClass == d.getClass && c.getMessage == d.getMessage

  /** `$.a[0][*]`. */
  private[jsoniter] def render(path: List[PathStep]): String =
    path
      .map {
        case PathStep.Field(n) => s".$n"
        case PathStep.Index(i) => s"[$i]"
        case PathStep.Wildcard => "[*]"
      }
      .mkString("$", "", "")

  /** The failure a `detail` scan's miss reports: `span` is `Span(-code, step)` on `steps`. */
  private[jsoniter] def ofMiss(span: JsonPathScanner.Span, steps: List[PathStep]): JsoniterFailure =
    val at = steps.take(span.step + 1)
    span.code match
      case JsonPathScanner.Absent     => PathMissing(at)
      case JsonPathScanner.WrongShape => WrongShape(at)
      case _                          => Malformed(at)
