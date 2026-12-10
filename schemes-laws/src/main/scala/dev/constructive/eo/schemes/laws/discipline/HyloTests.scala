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
      "projectMap(s, f) == map(project(s))(f)" ->
        forAll((s: S) => laws.projectMapIsMap(s, (c: S) => (c, c.hashCode))),
      "embedMap(fs, f) == embed(map(fs)(f))" ->
        forAll((fs: F[S], s0: S) => laws.embedMapIsMap(fs, (_: S) => s0)),
    )

/** Discipline `RuleSet` for [[SchemesLaws]]. Seeds deeper than 512 also exercise the schemes'
  * heap-backed path. Like [[SchemesLaws]], it checks the unfused engines, not the code a fused
  * `cata` / `ana` / `hylo` writes at a call site.
  */
abstract class SchemesTests[F[_], Seed, S, A] extends Laws:
  def laws: SchemesLaws[F, Seed, S, A]

  def schemes(using Arbitrary[Seed], Arbitrary[S]): RuleSet =
    new SimpleRuleSet(
      "Schemes",
      "hylo(coalg, alg) == cata(alg) of ana(coalg)" -> forAll((n: Seed) => laws.hyloFusion(n)),
      "para ignoring subtrees == cata" -> forAll((s: S) => laws.paraIgnoringSubtrees(s)),
      "zygo ignoring aux == cata" -> forAll((s: S) => laws.zygoIgnoringAux(s)),
      "histo reading heads == cata" -> forAll((s: S) => laws.histoReadingHeads(s)),
      "apo always Right == ana" -> forAll((n: Seed) => laws.apoAlwaysRight(n)),
      "futu always Pure == ana" -> forAll((n: Seed) => laws.futuAlwaysPure(n)),
      "elgot always Right == hylo" -> forAll((n: Seed) => laws.elgotAlwaysRight(n)),
      "cataM / paraM / histoM [Id] == the pure folds" ->
        forAll((s: S) => laws.cataMOverId(s) && laws.paraMOverId(s) && laws.histoMOverId(s)),
      "hyloM / elgotM [Id] == hylo" ->
        forAll((n: Seed) => laws.hyloMOverId(n) && laws.elgotMOverId(n)),
      "anaM / apoM / futuM [Id] == ana" ->
        forAll((n: Seed) => laws.anaMOverId(n) && laws.apoMOverId(n) && laws.futuMOverId(n)),
    )
