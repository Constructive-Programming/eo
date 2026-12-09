# Coverage

Statement and branch coverage per package, from the cross-module scoverage
**aggregate** (`sbt coverageAll`). `BC/SC` is the branch-coverage ÷
statement-coverage ratio — a value well below 1 flags a package whose
conditionals are under-exercised relative to its straight-line code, even when
its statement coverage looks healthy. Packages with no branch statements show
`—`.

<!-- BEGIN GENERATED: coverage -->

| Package | Statements | Stmt&nbsp;% | Branches | Branch&nbsp;% | BC/SC |
|---|--:|--:|--:|--:|--:|
| `dev.constructive.eo` | 47/50 | 94.0% | 2/2 | 100.0% | 1.06 |
| `dev.constructive.eo.accessor` | 8/8 | 100.0% | — | — | — |
| `dev.constructive.eo.avro` | 2607/2891 | 90.2% | 555/665 | 83.5% | 0.93 |
| `dev.constructive.eo.avro.circe` | 254/266 | 95.5% | 47/51 | 92.2% | 0.97 |
| `dev.constructive.eo.avro.jsoniter` | 404/431 | 93.7% | 91/103 | 88.3% | 0.94 |
| `dev.constructive.eo.avro.vulcan` | 334/414 | 80.7% | 85/115 | 73.9% | 0.92 |
| `dev.constructive.eo.chimney` | 81/95 | 85.3% | 8/13 | 61.5% | 0.72 |
| `dev.constructive.eo.circe` | 643/804 | 80.0% | 136/181 | 75.1% | 0.94 |
| `dev.constructive.eo.compose` | 123/144 | 85.4% | 11/14 | 78.6% | 0.92 |
| `dev.constructive.eo.data` | 1066/1159 | 92.0% | 186/199 | 93.5% | 1.02 |
| `dev.constructive.eo.forgetful` | 26/26 | 100.0% | — | — | — |
| `dev.constructive.eo.generics` | 965/1106 | 87.3% | 203/243 | 83.5% | 0.96 |
| `dev.constructive.eo.iron` | 28/28 | 100.0% | 6/6 | 100.0% | 1.00 |
| `dev.constructive.eo.jsoniter` | 909/919 | 98.9% | 228/230 | 99.1% | 1.00 |
| `dev.constructive.eo.kyo` | 233/270 | 86.3% | 39/50 | 78.0% | 0.90 |
| `dev.constructive.eo.kyo.schema` | 194/238 | 81.5% | 52/75 | 69.3% | 0.85 |
| `dev.constructive.eo.laws` | 212/212 | 100.0% | 6/6 | 100.0% | 1.00 |
| `dev.constructive.eo.laws.data` | 29/29 | 100.0% | — | — | — |
| `dev.constructive.eo.laws.data.discipline` | 21/21 | 100.0% | — | — | — |
| `dev.constructive.eo.laws.discipline` | 268/268 | 100.0% | 3/3 | 100.0% | 1.00 |
| `dev.constructive.eo.laws.discipline.internal` | 42/44 | 95.5% | 1/2 | 50.0% | 0.52 |
| `dev.constructive.eo.laws.eo` | 95/95 | 100.0% | — | — | — |
| `dev.constructive.eo.laws.eo.discipline` | 141/147 | 95.9% | — | — | — |
| `dev.constructive.eo.laws.typeclass` | 52/52 | 100.0% | — | — | — |
| `dev.constructive.eo.laws.typeclass.discipline` | 58/58 | 100.0% | — | — | — |
| `dev.constructive.eo.optics` | 1029/1175 | 87.6% | 144/171 | 84.2% | 0.96 |
| `dev.constructive.eo.schemes` | 634/663 | 95.6% | 123/134 | 91.8% | 0.96 |
| `dev.constructive.eo.schemes.laws` | 112/112 | 100.0% | — | — | — |
| `dev.constructive.eo.schemes.laws.discipline` | 61/61 | 100.0% | — | — | — |
| `dev.constructive.eo.spark` | 838/915 | 91.6% | 83/105 | 79.0% | 0.86 |
| `dev.constructive.eo.zio` | 102/106 | 96.2% | 3/4 | 75.0% | 0.78 |
| `dev.constructive.eo.zio.json` | 162/183 | 88.5% | 45/61 | 73.8% | 0.83 |
| `dev.constructive.eo.zio.prelude` | 23/37 | 62.2% | 7/12 | 58.3% | 0.94 |
| `dev.constructive.eo.zio.schema` | 175/224 | 78.1% | 39/63 | 61.9% | 0.79 |

<!-- END GENERATED: coverage -->
