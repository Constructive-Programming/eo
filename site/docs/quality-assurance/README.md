# Quality Assurance

`eo` is mostly a *type-level* library: a large part of its correctness is
discharged by the compiler before any test runs. The quality signals it tracks
reflect that, in roughly increasing cost-to-fool order:

1. **Types as tests** — the [composition matrix](composition-matrix.md) pins, at
   compile time, exactly which optic families compose with which (and at what
   strength), and which combinations are deliberately rejected. A regression
   that loosened or broke the lattice fails to compile.
2. **Fixed-index footprint** — `Indexed` uses dedicated full-grid
   composition, not the classical carrier seams. Its pinned
   [footprint](composition-matrix.md#the-indexed-footprint) is separate.
3. **Discipline law suites** — `eo-laws` defines the optic and typeclass
   laws; `eo-tests` and the integration modules run them against concrete
   instances.
4. **Statement / branch [coverage](coverage.md)** (scoverage) — the project's
   primary runtime-quality signal. The 2026-12-04 aggregate is 90.4 % of
   statements and 83.9 % of branches. What stays uncovered is mostly pure
   type-level machinery with no runtime footprint, or code reachable only
   once a downstream carrier instance is added.
5. **[Mutation testing](mutation-testing.md)** (stryker4s) — the strongest and
   most expensive signal, and the one that historically did *not* pay its way
   here. It was reintroduced once the `schemes` module grew real runtime
   machinery (the `ArrayBuffer`-stack fold machine, the effectful M-drivers, `PSVec`)
   and the opaque-carrier compose work added runtime dispatch to `core`.

The numbers on the [composition matrix](composition-matrix.md), [coverage](coverage.md) and
[mutation testing](mutation-testing.md) pages are regenerated from the live reports by
[`site/tools/gen-qa-report.py`](https://github.com/Constructive-Programming/eo/blob/main/site/tools/gen-qa-report.py);
see [Regenerating these numbers](#regenerating-these-numbers).

## Regenerating these numbers

```sh
# Statement / branch coverage (cross-module aggregate):
SBT_OPTS="-Xmx6g" sbt coverageAll
#   → target/scala-3.9.0/scoverage-report/  (HTML + scoverage.xml)

# Mutation testing across the runtime-logic modules:
SBT_OPTS="-Xmx6g" sbt mutationAll
#   → <module>/target/stryker4s-report/<ts>/  (index.html + report.json)

# Rewrite the generated tables from those reports + CompositionMatrixSpec:
python3 site/tools/gen-qa-report.py            # in place
python3 site/tools/gen-qa-report.py --check     # CI: non-zero if stale
```

Both aliases relax the always-on `-Werror` (`tlFatalWarnings`) first, since
instrumented sources can surface `-Wunused` warnings; the larger heap is
because the `set` reapply re-evaluates the Laika docs settings. Mutation runs
use `project <m>; stryker`; the module-scoped `<m>/stryker` form works too
(upstream fixed it in 0.20.4 — before that it resolved `loadedTestFrameworks`
from the aggregating root project and marked every mutant `NoCoverage`) — see
[`project/plugins.sbt`](https://github.com/Constructive-Programming/eo/blob/main/project/plugins.sbt).

The [`quality.yml`](https://github.com/Constructive-Programming/eo/blob/main/.github/workflows/quality.yml)
workflow runs all three on every release tag (and on demand via
`workflow_dispatch`), uploading the HTML reports and the regenerated tables as
build artifacts.
