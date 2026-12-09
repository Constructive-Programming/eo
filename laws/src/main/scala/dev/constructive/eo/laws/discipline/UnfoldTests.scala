package dev.constructive.eo
package laws
package discipline

import cats.Functor
import org.scalacheck.Prop.forAll
import org.scalacheck.{Arbitrary, Cogen}
import org.typelevel.discipline.Laws

/** Discipline `RuleSet` for [[UnfoldLaws]]: every unfold satisfies it (`Functor[F]` suffices —
  * pattern-functor algebras included).
  */
abstract class UnfoldTests[T, B, F[_]] extends Laws:
  /** Laws under test. */
  def laws: UnfoldLaws[T, B, F]

  /** The "Unfold" rule set — any `Functor[F]` carrier. */
  def unfold(using
      Arbitrary[F[B]],
      Arbitrary[F[Int]],
      Arbitrary[B],
      Cogen[T],
      Cogen[Int],
      Functor[F],
  ): RuleSet =
    new SimpleRuleSet(
      "Unfold",
      "embed consistent with reference" ->
        forAll((fb: F[B]) => laws.embedConsistent(fb)),
      "Review post-compose coherent (f ∘ embed)" ->
        forAll((f: T => Int, fb: F[B]) => laws.postComposeCoherent(f, fb)),
      "Review pre-compose coherent (embed ∘ map(g))" ->
        forAll((g: Int => B, fi: F[Int]) => laws.preComposeCoherent(g, fi)),
    )
