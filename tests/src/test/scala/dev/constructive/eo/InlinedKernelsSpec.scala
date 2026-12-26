package dev.constructive.eo

import optics.{Iso, Lens, Optic, Prism}

/** The generic `Optic.andThen` runs a carrier's `inline` kernels; code compiled earlier runs its
  * `composeTo` / `composeFrom`. (`Affine`'s are the kernels, so there is nothing to compare.)
  */
class InlinedKernelsSpec extends Specification with ScalaCheck:

  // covers: AssociativeFunctor.Inlined — tupleAssocF, eitherAssocF, Direct.assoc
  "the kernels and composeTo / composeFrom agree" >> {
    val lens: Optic[(Int, String), (Int, String), Int, Int, Tuple2] =
      Lens(_._1, (s, a) => (a, s._2))
    val low: Optic[Int, Int, Int, Int, Tuple2] = Lens(_ & 0xff, (s, a) => (s & ~0xff) | (a & 0xff))
    val even: Optic[Int, Int, Int, Int, Either] =
      Prism(n => if n % 2 == 0 then Right(n / 2) else Left(n), _ * 2)
    val shift: Optic[Int, Int, Int, Int, data.Direct] = Iso(_ + 1, _ - 1)

    def agree[S, A, C, F[_, _]](outer: Optic[S, S, A, A, F], inner: Optic[A, A, C, C, F])(
        composed: Optic[S, S, C, C, F]
    )(using af: AssociativeFunctor[F, outer.X, inner.X])(s: S): Boolean =
      val read = af.composeTo(s, outer, inner)
      composed.to(s) == read &&
      af.composeFrom(read, inner, outer) == composed.from(composed.to(s))

    prop((s: (Int, String), n: Int) =>
      agree(lens, low)(lens.andThen(low))(s) &&
        agree(even, even)(even.andThen(even))(n) &&
        agree(shift, shift)(shift.andThen(shift))(n)
    )
  }
