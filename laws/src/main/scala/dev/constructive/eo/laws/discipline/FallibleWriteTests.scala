package dev.constructive.eo
package laws
package discipline

import org.scalacheck.*
import org.scalacheck.Prop.forAll

/** Discipline `RuleSet` for [[FallibleWriteLaws]] — register it for each `MissMode` the optic
  * supports, on a generator that produces hits, misses and unreadable foci (and, for
  * `modifyIsReadThenPlace` to bite, functions whose results the optic refuses).
  */
abstract class FallibleWriteTests[S, A, E] extends org.typelevel.discipline.Laws:
  /** Laws under test. */
  def laws: FallibleWriteLaws[S, A, E]

  /** The "FallibleWrite" rule set. */
  def fallibleWrite(using Arbitrary[S], Arbitrary[A], Cogen[A], Arbitrary[E]): RuleSet =
    new SimpleRuleSet(
      "FallibleWrite",
      "modify is read then place" -> forAll(laws.modifyIsReadThenPlace),
      "place place" -> forAll((s: S, a: A, b: A) => laws.placePlace(s, a, b)),
      "canonical after write" -> forAll((s: S, a: A) => laws.canonicalAfterWrite(s, a)),
      "read value accepted" -> forAll((s: S) => laws.readValueAccepted(s)),
      "refusal propagates" -> forAll((s: S, e: E) => laws.refusalPropagates(s, e)),
      "strict miss reports" -> forAll((s: S, f: A => A) => laws.strictMissReports(s, f)),
      "lenient miss passes through" ->
        forAll((s: S, f: A => A) => laws.lenientMissPassesThrough(s, f)),
      "getOrFail consistent" -> forAll((s: S, f: A => A) => laws.getOrFailConsistent(s, f)),
      "unreadable modify refuses" ->
        forAll((s: S, f: A => A) => laws.unreadableModifyRefuses(s, f)),
      "unreadable place overwrites" ->
        forAll((s: S, a: A) => laws.unreadablePlaceOverwrites(s, a)),
    )

/** Discipline `RuleSet` for [[FallibleTraversalLaws]]. */
abstract class FallibleTraversalTests[S, A, E] extends org.typelevel.discipline.Laws:
  /** Laws under test. */
  def laws: FallibleTraversalLaws[S, A, E]

  /** The "FallibleTraversal" rule set. */
  def fallibleTraversal(using Arbitrary[S], Arbitrary[A], Cogen[A], Arbitrary[E]): RuleSet =
    new SimpleRuleSet(
      "FallibleTraversal",
      "all or nothing" -> forAll(laws.allOrNothing),
      "unreadable elements refuse" ->
        forAll((s: S, f: A => A) => laws.unreadableElementsRefuse(s, f)),
    )

/** Discipline `RuleSet` for [[WriteComposeLaws]]. */
abstract class WriteComposeTests[S, A, C, E] extends org.typelevel.discipline.Laws:
  /** Laws under test. */
  def laws: WriteComposeLaws[S, A, C, E]

  /** The "WriteCompose" rule set. */
  def writeCompose(using Arbitrary[S], Arbitrary[C]): RuleSet =
    new SimpleRuleSet(
      "WriteCompose",
      "lifted lens composes" -> forAll((s: S, c: C) => laws.composeReplace(s, c)),
    )
