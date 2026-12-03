package dev.constructive.eo
package schemes
package laws
package discipline

import org.scalacheck.Arbitrary
import org.scalacheck.Prop.forAll
import org.typelevel.discipline.Laws

/** Discipline `RuleSet` for [[HyloLaws]]. Reusable by downstream projects to check the hylo fusion
  * contract on their own coalgebra / algebra pairs. The seed generator should straddle the engines'
  * on-stack depth limit (512) so both the recursive fast path and the heap machine are exercised
  * under the equality.
  */
abstract class HyloTests[Seed, S, A] extends Laws:
  def laws: HyloLaws[Seed, S, A]

  def hylo(using Arbitrary[Seed]): RuleSet =
    new SimpleRuleSet(
      "Hylo",
      "hylo(expand, fused) == ana(coalg) cross cata(alg)" ->
        forAll((seed: Seed) => laws.hyloFusion(seed)),
    )

/** Discipline `RuleSet` for [[BasisLaws]]. */
abstract class BasisTests[F[_], S] extends Laws:
  def laws: BasisLaws[F, S]

  def basis(using Arbitrary[S], Arbitrary[F[S]]): RuleSet =
    new SimpleRuleSet(
      "Basis",
      "embed(project(s)) == s" -> forAll((s: S) => laws.embedProject(s)),
      "project(embed(fs)) == fs" -> forAll((fs: F[S]) => laws.projectEmbed(fs)),
    )

/** Discipline `RuleSet` for [[TypedSchemesLaws]]. Seeds deeper than 512 also exercise the schemes'
  * heap-backed path.
  */
abstract class TypedSchemesTests[F[_], Seed, S, A] extends Laws:
  def laws: TypedSchemesLaws[F, Seed, S, A]

  def typedSchemes(using Arbitrary[Seed], Arbitrary[S]): RuleSet =
    new SimpleRuleSet(
      "TypedSchemes",
      "hylo(coalg, alg) == cata(alg) of ana(coalg)" -> forAll((n: Seed) => laws.hyloFusion(n)),
      "para ignoring subtrees == cata" -> forAll((s: S) => laws.paraIgnoringSubtrees(s)),
      "zygo ignoring aux == cata" -> forAll((s: S) => laws.zygoIgnoringAux(s)),
      "histo reading heads == cata" -> forAll((s: S) => laws.histoReadingHeads(s)),
      "cataM[Id] == cata" -> forAll((s: S) => laws.cataMOverId(s)),
      "apo always Right == ana" -> forAll((n: Seed) => laws.apoAlwaysRight(n)),
      "futu always Pure == ana" -> forAll((n: Seed) => laws.futuAlwaysPure(n)),
      "elgot always Right == hylo" -> forAll((n: Seed) => laws.elgotAlwaysRight(n)),
    )
