package dev.constructive.eo.schemes.laws

/** Discipline `RuleSet` bundles for the recursion-scheme laws in
  * [[dev.constructive.eo.schemes.laws]]: [[dev.constructive.eo.schemes.laws.discipline.HyloTests]]
  * (untyped hylo fusion), [[dev.constructive.eo.schemes.laws.discipline.BasisTests]] (`Basis` round
  * trips) and [[dev.constructive.eo.schemes.laws.discipline.SchemesTests]] (typed hylo fusion and
  * the degeneration laws). Each is an abstract class wired by overriding its `laws` member, then
  * `checkAll`-ed with your own generators.
  */
package object discipline
