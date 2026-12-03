package dev.constructive.eo
package schemes
package laws

import cats.Functor

/** The two round trips a [[Basis]] must satisfy — splitting a node into its layer and gluing it
  * back changes nothing, either way round — and its fused `projectMap` / `embedMap` agreeing with
  * `project` then `map` / `map` then `embed`. Compared with `==`.
  */
trait BasisLaws[F[_], S](using val B: Basis[F, S], val F: Functor[F]):

  /** `embed(project(s)) == s`. */
  def embedProject(s: S): Boolean = B.embed.embed(B.project.read(s)) == s

  /** `project(embed(fs)) == fs`. */
  def projectEmbed(fs: F[S]): Boolean = B.project.read(B.embed.embed(fs)) == fs

  /** `projectMap(s, f) == F.map(project(s))(f)`, for one sample function. */
  def projectMapIsMap[A](s: S, f: S => A): Boolean =
    B.projectMap(s, f) == F.map(B.project.read(s))(f)

  /** `embedMap(fa, f) == embed(F.map(fa)(f))`, for one sample function. */
  def embedMapIsMap[A](fa: F[A], f: A => S): Boolean =
    B.embedMap(fa, f) == B.embed.embed(F.map(fa)(f))
