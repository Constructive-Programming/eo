package dev.constructive.eo
package schemes
package laws

/** The two round trips a [[Basis]] must satisfy: splitting a node into its layer and gluing it back
  * changes nothing, either way round. Compared with `==`.
  */
trait BasisLaws[F[_], S](using val B: Basis[F, S]):

  /** `embed(project(s)) == s`. */
  def embedProject(s: S): Boolean = B.embed.embed(B.project.read(s)) == s

  /** `project(embed(fs)) == fs`. */
  def projectEmbed(fs: F[S]): Boolean = B.project.read(B.embed.embed(fs)) == fs
