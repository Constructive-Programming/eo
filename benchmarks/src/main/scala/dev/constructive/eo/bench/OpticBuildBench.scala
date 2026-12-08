package dev.constructive.eo
package bench

import io.circe.Json
import io.circe.syntax.*

import data.Conditional

import fixture.*
import circe.{codecPrism, JsonFailure, JsonPrism}

/** Integration-optic construction / amortization (plan 009, Phase 2).
  *
  * Every other bench builds its optics once, outside the loop — correct for steady state, but it
  * hides the construction cost. This bench answers "is one-shot `codecPrism` use cheap?" for the
  * circe backend by contrasting three shapes on the same depth-3 focus:
  *
  *   - `build` — construct `codecPrism[Order].field(_.customer).field(_.address).field(_.street)`
  *     and return it (the `transparent inline` `.field` chain resolves at compile time; this row is
  *     the runtime path-array allocation).
  *   - `buildAndUse` — construct *and* `modify` once (the true one-shot cost).
  *   - `reuseUse` — `modify` through a pre-built prism (the amortized steady state).
  *
  * `reuseUse` ≪ `buildAndUse` means long-lived optics are worth caching; `buildAndUse` ≈ `reuseUse`
  * means construction is negligible and ad-hoc use is fine.
  */
class OpticBuildBench extends JmhDefaults:

  import DomainCirce.given

  private val json: Json = Domain.mkOrder(16).asJson

  // `build` / `buildAndUse` construct the prism inline (that's what they measure);
  // `reuseUse` runs through the shared pre-built `DomainCirce.streetPrism`.
  private val prebuilt: JsonPrism[String] = DomainCirce.streetPrism

  @Benchmark def build: Any =
    codecPrism[Order].field(_.customer).field(_.address).field(_.street)

  @Benchmark def buildAndUse: Conditional[JsonFailure, Json] =
    codecPrism[Order].field(_.customer).field(_.address).street.modify(_.toUpperCase)(json)

  @Benchmark def reuseUse: Conditional[JsonFailure, Json] =
    prebuilt.modify(_.toUpperCase)(json)
