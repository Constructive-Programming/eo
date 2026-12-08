package dev.constructive.eo
package laws
package discipline

import org.scalacheck.*
import org.scalacheck.Prop.forAll

/** Discipline `RuleSet` for [[FallibleWriteLaws]] — register it for each `MissMode` the optic
  * supports, on a generator that produces both hits and misses (and, for `appliesOrReports` to
  * bite, functions whose results the optic refuses).
  */
abstract class FallibleWriteTests[S, A, E] extends org.typelevel.discipline.Laws:
  /** Laws under test. */
  def laws: FallibleWriteLaws[S, A, E]

  /** The "FallibleWrite" rule set. */
  def fallibleWrite(using Arbitrary[S], Arbitrary[A], Cogen[A], Arbitrary[E]): RuleSet =
    new SimpleRuleSet(
      "FallibleWrite",
      "applies or reports" -> forAll((s: S, f: A => A) => laws.appliesOrReports(s, f)),
      "strict miss reports" -> forAll((s: S, f: A => A) => laws.strictMissReports(s, f)),
      "lenient miss passes through" ->
        forAll((s: S, f: A => A) => laws.lenientMissPassesThrough(s, f)),
      "identity accepted" -> forAll((s: S) => laws.identityAccepted(s)),
      "rejection propagates" -> forAll((s: S, e: E) => laws.rejectionPropagates(s, e)),
      "getOrFail consistent" -> forAll((s: S, f: A => A) => laws.getOrFailConsistent(s, f)),
      "compose modify" -> forAll((s: S, f: A => A, g: A => A) => laws.composeModify(s, f, g)),
    )

/** Discipline `RuleSet` for [[FallibleTraversalLaws]]. */
abstract class FallibleTraversalTests[S, A, E] extends org.typelevel.discipline.Laws:
  /** Laws under test. */
  def laws: FallibleTraversalLaws[S, A, E]

  /** The "FallibleTraversal" rule set. */
  def fallibleTraversal(using Arbitrary[S], Arbitrary[A], Cogen[A], Arbitrary[E]): RuleSet =
    new SimpleRuleSet(
      "FallibleTraversal",
      "all or nothing" ->
        forAll((s: S, f: A => A, refuse: A => Option[E]) => laws.allOrNothing(s, f, refuse)),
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
