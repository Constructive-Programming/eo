package dev.constructive.eo.demo.uplc

import scala.jdk.CollectionConverters.*

import dev.constructive.eo.demo.uplc.Oracle.Verdict
import java.nio.charset.StandardCharsets.UTF_8
import java.nio.file.{Files, Path, Paths}
import org.specs2.mutable.Specification
import scala.util.Try
import scalus.uplc.Program

/** The Plutus conformance suite (vendored, see `plutus-conformance/SOURCE.md`) as a differential
  * test: each program is flat-encoded, translated to a class file, run, and compared with what the
  * Scalus CEK machine computes for the same flat bytes.
  *
  * The `.expected` files are used for one thing only: to check the comparison is not vacuous. A
  * case the suite expects to succeed must succeed on both sides, and one it expects to fail must
  * fail on both — so a broken harness cannot pass by having both evaluators fail everything.
  *
  * All ~1000 cases run inside ONE example. specs2 folds its execution `Action` chain recursively
  * per fragment, and that many sibling fragments overflow the worker's stack (observed: a
  * `StackOverflowError` in `ExecuteActions.runActionToFuture`); aggregating the results removes the
  * depth while keeping every case reported: every failure with its path and detail, and the tally
  * of agreeing, parser-only and skipped cases. A skip that is not pinned fails like a disagreement.
  */
class ConformanceSpec extends Specification:

  private val root: Path =
    Paths.get(getClass.getResource("/plutus-conformance/uplc/evaluation").toURI)

  private val cases: List[Path] =
    Files.walk(root).iterator.asScala.filter(_.toString.endsWith(".uplc")).toList.sortBy(_.toString)

  private def read(p: Path): String = new String(Files.readAllBytes(p), UTF_8).trim

  /** How one case ended. Only `Agree` compared the two evaluators; a `Skipped` case must be pinned
    * in [[expectedSkips]].
    */
  private enum Outcome:
    case Agree
    case ParserTest
    case Skipped(reason: String)
    case Failed(detail: String)

  /** Cases skipped for any reason other than being a parser test, by name. A case that is skipped
    * and NOT listed here fails the example: a Scalus upgrade whose parser or flat encoder rejects a
    * new category of programs must not quietly shrink what is compared.
    *
    *   - `term/var/var` has a free variable, which has no flat encoding.
    *   - The `value` cases write a non-canonical `value` literal (unsorted, duplicate or zero
    *     entries, empty token maps). Plutus' parser normalises it; Scalus 1.5.0's parser rejects it
    *     (1.3.0 parsed all seven).
    */
  private val expectedSkips: Set[String] = Set(
    "term/var/var",
    "builtin/constant/value/duplicate-keys/duplicate-keys",
    "builtin/constant/value/empty-tokens/empty-tokens",
    "builtin/constant/value/max-key-length-1/max-key-length-1",
    "builtin/constant/value/max-key-length-2/max-key-length-2",
    "builtin/constant/value/unordered/unordered",
    "builtin/constant/value/zero-asset/zero-asset",
    "builtin/semantics/valueContains/ccy-missing/ccy-missing"
  )

  private def check(file: Path): Outcome =
    val expected = read(Paths.get(file.toString + ".expected"))
    if expected == "parse error" then Outcome.ParserTest
    else
      Program.parseUplc(read(file)) match
        case Left(e) => Outcome.Skipped(s"Scalus cannot parse it: ${e.linesIterator.nextOption()}")
        case Right(program) =>
          CborScript.of(program) match
            case Left(e)       => Outcome.Skipped(e)
            case Right(script) =>
              val expectFailure = expected == "evaluation failure"
              Oracle.compare(script) match
                case Verdict.Disagree(detail)                => Outcome.Failed(detail)
                case Verdict.BothSucceed(t) if expectFailure =>
                  Outcome.Failed(
                    s"both evaluators succeeded with ${t.show}, the suite expects failure"
                  )
                case Verdict.BothFail(jvm, cek) if !expectFailure =>
                  Outcome.Failed(
                    s"both evaluators failed (JVM: $jvm; CEK: $cek), the suite expects $expected"
                  )
                case _ => Outcome.Agree

  /** Every case's outcome, by name. A case that throws fails alone instead of hiding the rest. */
  private val outcomes: List[(String, Outcome)] =
    cases.map: file =>
      val name = root.relativize(file).toString.stripSuffix(".uplc")
      name -> Try(check(file)).fold(e => Outcome.Failed(s"threw $e"), identity)

  /** In the example's title, so the test output shows how many cases were really compared. */
  private val tally: String =
    def count(p: Outcome => Boolean) = outcomes.count((_, o) => p(o))
    val agree = count(_ == Outcome.Agree)
    val parserOnly = count(_ == Outcome.ParserTest)
    val skipped = count(_.isInstanceOf[Outcome.Skipped])
    s"${cases.size} UPLC files: $agree agree, $parserOnly parser-only, $skipped skipped"

  s"Plutus conformance ($tally): the JVM class agrees with the CEK machine" >> {
    val failures = outcomes.collect { case (name, Outcome.Failed(why)) => s"$name: $why" }
    val newSkips = outcomes.collect {
      case (name, Outcome.Skipped(why)) if !expectedSkips(name) => s"$name: $why"
    }
    if failures.nonEmpty then failure(s"${failures.size} cases failed:\n${failures.mkString("\n")}")
    else if newSkips.nonEmpty then
      failure(
        s"${newSkips.size} skips are not pinned in expectedSkips:\n${newSkips.mkString("\n")}"
      )
    else success
  }
