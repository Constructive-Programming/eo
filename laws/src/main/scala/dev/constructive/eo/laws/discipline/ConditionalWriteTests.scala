package dev.constructive.eo
package laws
package discipline

import org.scalacheck.*
import org.scalacheck.Prop.forAll

/** Discipline `RuleSet` for [[ConditionalWriteLaws]] — register it for each `ConditionalMode` the
  * optic supports, on a generator that produces hits, misses and — when the laws' `readFails` says
  * the optic has them — foci that do not read (and, for `modifyIsReadThenPlace` to bite, functions
  * whose results the optic refuses).
  */
abstract class ConditionalWriteTests[S, E, A] extends org.typelevel.discipline.Laws:
  /** Laws under test. */
  def laws: ConditionalWriteLaws[S, E, A]

  /** The "ConditionalWrite" rule set. */
  def fallibleWrite(using Arbitrary[S], Arbitrary[A], Cogen[A], Arbitrary[E]): RuleSet =
    new SimpleRuleSet(
      "ConditionalWrite",
      "modify is read then place" -> forAll(laws.modifyIsReadThenPlace),
      "place place" -> forAll((s: S, a: A, b: A) => laws.placePlace(s, a, b)),
      "canonical after write" -> forAll((s: S, a: A) => laws.canonicalAfterWrite(s, a)),
      "read value accepted" -> forAll((s: S) => laws.readValueAccepted(s)),
      "refusal propagates" -> forAll((s: S, e: E) => laws.refusalPropagates(s, e)),
      "strict miss reports" -> forAll((s: S, f: A => A) => laws.strictMissReports(s, f)),
      "lenient miss passes through" ->
        forAll((s: S, f: A => A) => laws.lenientMissPassesThrough(s, f)),
      "getOrFail consistent" -> forAll((s: S, f: A => A) => laws.getOrFailConsistent(s, f)),
      "read failure refuses" -> forAll(laws.readFailureRefuses),
      "read matches write" -> forAll((s: S, f: A => A) => laws.readMatchesWrite(s, f)),
    )

/** Discipline `RuleSet` for [[ConditionalTraversalLaws]]. */
abstract class ConditionalTraversalTests[S, E, A] extends org.typelevel.discipline.Laws:
  /** Laws under test. */
  def laws: ConditionalTraversalLaws[S, E, A]

  /** The "ConditionalTraversal" rule set. */
  def fallibleTraversal(using Arbitrary[S], Arbitrary[A], Cogen[A], Arbitrary[E]): RuleSet =
    new SimpleRuleSet(
      "ConditionalTraversal",
      "all or nothing" -> forAll(laws.allOrNothing),
      "unreadable elements refuse" ->
        forAll((s: S, f: A => A) => laws.unreadableElementsRefuse(s, f)),
    )

/** Discipline `RuleSet` for [[WriteComposeLaws]]. */
abstract class WriteComposeTests[S, E, A, C] extends org.typelevel.discipline.Laws:
  /** Laws under test. */
  def laws: WriteComposeLaws[S, E, A, C]

  /** The "WriteCompose" rule set. */
  def writeCompose(using Arbitrary[S], Arbitrary[C]): RuleSet =
    new SimpleRuleSet(
      "WriteCompose",
      "lifted lens composes" -> forAll((s: S, c: C) => laws.composeReplace(s, c)),
      "implied lift composes" -> forAll((s: S, c: C) => laws.impliedComposeReplace(s, c)),
    )
