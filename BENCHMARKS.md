# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `3bc308785360fe4762874c487fb54a5a7bfac469` · date: `2026-12-28` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.1 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.7 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.1 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 9.8 ± 0.0 | 7.6 ± 0.6 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 17.1 ± 0.1 | 20.1 ± 1.2 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 122.2 ± 0.9 | — | 720.0 | — |
| `ModifyCountry` | `-` | 273.5 ± 2.5 | — | 928.0 | — |
| `ModifyPartner` | `-` | 328.2 ± 5.2 | — | 984.0 | — |
| `ReadCountry` | `-` | 149.9 ± 2.2 | — | 520.0 | — |
| `ReadPartner` | `-` | 171.3 ± 3.6 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 246.2 ± 2.8 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,451.3 ± 36.6 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,587.4 ± 55.3 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,763.1 ± 29.4 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,442.9 ± 11.6 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,504.9 ± 7.8 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 872.0 ± 23.7 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 622.5 ± 6.3 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 311.6 ± 3.8 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 350.5 ± 2.6 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,271.0 ± 27.5 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,196.7 ± 14.7 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 4.4 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 54.9 ± 0.6 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 509.1 ± 17.2 | — | 568.0 | — |
| `handwritten_stream` | `-` | 168.7 ± 6.8 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 724.7 ± 9.0 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,681.8 ± 52.4 | — | 4,696.0 | — |
| `ClickToJson` | `-` | 1,850.1 ± 12.2 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 786.5 ± 18.0 | — | 2,040.0 | — |
| `WideToJson` | `-` | 500.8 ± 17.6 | — | 1,338.7 | — |
| `naiveClickToAvro` | `-` | 1,344.6 ± 8.9 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,098.4 ± 33.5 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 1,027.9 ± 7.9 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,583.6 ± 13.3 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 298.1 ± 8.1 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 264.2 ± 4.7 | — | 690.7 | — |
| `circeStrictFull` | `-` | 303.3 ± 3.9 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.0 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 669.1 ± 11.1 | — | 2,488.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,196.2 ± 20.7 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 258.3 ± 6.2 | — | 704.0 | — |
| `jsoniterStrictFull` | `-` | 1,184.5 ± 12.6 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 578.8 ± 10.3 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 603.2 ± 11.2 | — | 984.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 161.4 ± 1.2 | — | 832.0 | — |
| `decode_native` | `-` | 14.7 ± 0.1 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 158.0 ± 1.4 | — | 832.0 | — |
| `encode_bridged` | `-` | 203.3 ± 1.8 | — | 1,224.0 | — |
| `encode_native` | `-` | 11.0 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 203.9 ± 1.8 | — | 1,234.7 | — |
| `fieldGet_bridged` | `-` | 86.4 ± 0.9 | — | 437.3 | — |
| `fieldGet_native` | `-` | 88.2 ± 1.9 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 312.1 ± 3.2 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 135.2 ± 0.7 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 15.9 ± 0.1 | — | 72.0 | — |
| `FirstModify` | `-` | 8.5 ± 0.2 | — | 24.0 | — |
| `SecondModify` | `-` | 8.8 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.8 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 19.6 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 20.8 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 19.6 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 19.4 ± 0.2 | — | 0.0 | — |
| `getCap` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 5.6 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.8 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 26.7 ± 0.1 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 6.0 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 5.8 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 5.7 ± 0.1 | — | 40.0 | — |
| `modifyFCap` | `-` | 9.5 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.9 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 12.3 ± 0.2 | — | 56.0 | — |
| `modifyFDirect` | `-` | 9.3 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 99.6 ± 0.5 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 101.8 ± 1.2 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 99.5 ± 1.8 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 101.4 ± 0.7 | — | 472.0 | — |
| `modifyFExt` | `-` | 12.3 ± 0.1 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 7.2 ± 0.0 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 35.1 ± 0.3 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 23.6 ± 0.2 | — | 128.0 | — |
| `CodecModifyMiss` | `-` | 30.8 ± 0.3 | — | 184.0 | — |
| `GetterRead` | `-` | 10.2 ± 0.3 | — | 48.0 | — |
| `Patch` | `-` | 7.6 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.8 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 26.9 ± 0.3 | — | 160.0 | — |
| `TransformFocus` | `-` | 1,027.2 ± 33.0 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,252.8 ± 7.5 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 1,252.9 ± 44.9 | — | 7,317.3 | — |
| `TransformFocusWrite` | `-` | 9.1 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 19.0 ± 0.3 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 19.0 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 34.5 ± 0.8 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 24.3 ± 0.1 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 13.3 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 6.9 ± 0.2 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.1 ± 0.2 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 26.5 ± 0.3 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 997.1 ± 7.9 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 1,080.6 ± 8.5 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,719.4 ± 28.0 | — | 10,578.7 | — |
| `chimneyTransformFocusWrite` | `-` | 6.7 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 26.1 ± 0.2 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 16.0 ± 0.2 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 23.8 ± 0.2 | — | 144.0 | — |
| `handCodecModify` | `-` | 13.5 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 7.1 ± 0.1 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 2.6 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 553.9 ± 6.5 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 730.0 ± 11.8 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 492.7 ± 4.3 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 7.2 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 17.7 ± 0.2 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 9.1 ± 0.2 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.8 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 465.1 ± 6.3 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 466.1 ± 5.4 | — | 744.0 | — |
| `encode_hand` | `-` | 129.5 ± 0.7 | — | 768.0 | — |
| `encode_positional` | `-` | 4,943.3 ± 44.0 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 5,921.6 ± 67.4 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 11.9 ± 0.1 | — | 80.0 | — |
| `buildLens3` | `-` | 36.9 ± 0.3 | — | 240.0 | — |
| `buildLens6` | `-` | 73.2 ± 0.6 | — | 480.0 | — |
| `buildLensOptional3` | `-` | 28.3 ± 0.3 | — | 184.0 | — |
| `condHand` | `-` | 903.8 ± 26.9 | — | 2,736.0 | — |
| `condImplied` | `-` | 949.6 ± 13.1 | — | 2,800.0 | — |
| `condLifted` | `-` | 943.8 ± 12.5 | — | 2,872.0 | — |
| `condOptHand` | `-` | 6.2 ± 0.1 | — | 40.0 | — |
| `condOptImplied` | `-` | 7.5 ± 0.2 | — | 40.0 | — |
| `condOptLifted` | `-` | 8.0 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 888.9 ± 21.1 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 919.6 ± 26.8 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 21.0 ± 1.9 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.3 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 25.5 ± 0.3 | — | 112.0 | — |
| `kitGenericRead` | `-` | 3.6 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.7 ± 0.1 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.8 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 6.5 ± 0.0 | — | 40.0 | — |
| `reuseLens3` | `-` | 22.0 ± 0.2 | — | 72.0 | — |
| `reuseLens6` | `-` | 59.8 ± 0.6 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 34.1 ± 0.2 | — | 136.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 10.2 ± 0.1 | — | 72.0 | — |
| `copyThreeFields` | `-` | 4.5 ± 0.0 | — | 32.0 | — |
| `copyTwoFields` | `-` | 4.4 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 30.2 ± 0.2 | — | 168.0 | — |
| `editNested` | `-` | 10.9 ± 0.1 | — | 72.0 | — |
| `editPick` | `-` | 6.7 ± 0.1 | — | 48.0 | — |
| `editThreeFields` | `-` | 4.6 ± 0.5 | — | 32.0 | — |
| `editTwoFields` | `-` | 4.5 ± 0.1 | — | 32.0 | — |
| `editWhen` | `-` | 8.2 ± 0.1 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 4.8 ± 0.1 | — | 32.0 | — |
| `handEach` | `-` | 29.9 ± 0.6 | — | 168.0 | — |
| `handPick` | `-` | 6.5 ± 0.1 | — | 48.0 | — |
| `handWhen` | `-` | 6.7 ± 0.1 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 4.8 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 10.3 ± 0.1 | — | 72.0 | — |
| `twoLenses` | `-` | 35.2 ± 0.7 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,418.6 ± 26.5 | 1,436.8 ± 8.3 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 156.9 ± 0.9 | 154.6 ± 1.1 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 19.7 ± 0.2 | 19.3 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,619.6 ± 35.6 | 2,650.9 ± 36.0 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 221.5 ± 0.8 | 225.0 ± 1.7 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 30.1 ± 0.4 | 30.4 ± 0.3 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `chainNestedGet` | `-` | 6.6 ± 0.0 | — | 0.0 | — |
| `chainNestedModify` | `-` | 19.0 ± 0.2 | — | 104.0 | — |
| `genLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 4.1 ± 0.0 | — | 24.0 | — |
| `genNestedGet` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `genNestedModify` | `-` | 19.5 ± 0.2 | — | 104.0 | — |
| `genPairLensModify` | `-` | 4.8 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 3.5 ± 0.1 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 3.7 ± 0.1 | — | 24.0 | — |
| `rawNestedGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `rawNestedModify` | `-` | 15.3 ± 0.2 | — | 104.0 | — |
| `rawPairLensModify` | `-` | 4.4 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 2.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 3.4 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.8 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 3.8 ± 0.0 | 6.7 ± 0.8 | 0.0 | 0.0 |
| `Get_6` | `-` | 7.4 ± 0.0 | 19.7 ± 1.4 | 0.0 | 0.0 |
| `Get_mixed` | `-` | 2.3 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.8 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 332,684.6 ± 3,808.8 | — | 1,300,674.3 | — |
| `Eval` | `size=small` | 5,852.5 ± 132.9 | — | 24,136.0 | — |
| `StateTEither` | `size=large` | 414,639.2 ± 5,605.6 | — | 2,005,143.6 | — |
| `StateTEither` | `size=small` | 8,104.0 ± 410.2 | — | 38,258.7 | — |
| `StateTEitherPerCall` | `size=large` | 411,974.0 ± 4,111.1 | — | 2,005,383.7 | — |
| `StateTEitherPerCall` | `size=small` | 8,098.8 ± 502.3 | — | 38,373.4 | — |
| `StateTEitherTEval` | `size=large` | 768,961.5 ± 12,973.3 | — | 3,329,475.9 | — |
| `StateTEitherTEval` | `size=small` | 14,547.1 ± 93.0 | — | 66,872.1 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 758,513.2 ± 12,852.3 | — | 3,330,265.8 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 14,654.0 ± 197.3 | — | 67,128.1 | — |
| `handWritten` | `size=large` | 141,025.4 ± 1,831.0 | — | 712,299.7 | — |
| `handWritten` | `size=small` | 2,775.3 ± 211.7 | — | 14,341.4 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 4.7 ± 0.1 | 4.8 ± 0.0 | 32.0 | 32.0 |
| `Get_6` | `-` | 6.2 ± 0.0 | 19.8 ± 0.4 | 0.0 | 0.0 |
| `ReverseGet` | `-` | 4.6 ± 0.1 | 4.7 ± 0.1 | 32.0 | 32.0 |
| `ReverseGet_6` | `-` | 14.0 ± 0.2 | 23.7 ± 0.9 | 96.0 | 96.0 |
| `ReverseGet_mixed` | `-` | 6.8 ± 0.1 | 8.6 ± 0.1 | 48.0 | 48.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 330,632.9 ± 4,060.1 | — | 1,066,718.4 | — |
| `cModifyId` | `size=64` | 42,639.4 ± 418.9 | — | 136,291.1 | — |
| `cModifyId` | `size=8` | 7,178.7 ± 71.5 | — | 20,696.1 | — |
| `cReadId` | `size=512` | 174,761.9 ± 1,594.0 | — | 797,969.7 | — |
| `cReadId` | `size=64` | 22,279.1 ± 198.1 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,431.6 ± 50.4 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 171,803.7 ± 2,090.9 | — | 797,968.9 | — |
| `cReadStreet` | `size=64` | 22,174.1 ± 200.9 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,454.5 ± 39.1 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 325,570.9 ± 2,906.8 | — | 1,066,669.9 | — |
| `cReplaceId` | `size=64` | 42,277.5 ± 354.6 | — | 136,235.0 | — |
| `cReplaceId` | `size=8` | 7,223.8 ± 73.4 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 287,402.9 ± 2,249.6 | — | 1,234,617.7 | — |
| `cSumPrices` | `size=64` | 37,616.9 ± 343.0 | — | 162,164.5 | — |
| `cSumPrices` | `size=8` | 5,880.7 ± 74.5 | — | 23,696.1 | — |
| `jMiss` | `size=512` | 168.1 ± 2.1 | — | 0.0 | — |
| `jMiss` | `size=64` | 173.2 ± 1.9 | — | 0.0 | — |
| `jMiss` | `size=8` | 165.8 ± 2.9 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 169.8 ± 2.0 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 168.0 ± 3.3 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 171.0 ± 4.7 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 170.3 ± 2.7 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 166.6 ± 6.8 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 165.7 ± 4.1 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 164.5 ± 2.5 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 169.0 ± 5.3 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 170.0 ± 3.7 | — | 0.0 | — |
| `jModifyId` | `size=512` | 6,095.2 ± 37.5 | — | 41,921.7 | — |
| `jModifyId` | `size=64` | 778.7 ± 3.9 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 155.5 ± 1.1 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 45.3 ± 3.0 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 44.8 ± 2.2 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 43.5 ± 0.4 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 111,666.3 ± 579.5 | — | 132,137.0 | — |
| `jModifyPrices` | `size=64` | 13,991.4 ± 130.8 | — | 16,648.4 | — |
| `jModifyPrices` | `size=8` | 1,882.0 ± 18.9 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 34.1 ± 4.6 | — | 48.0 | — |
| `jReadId` | `size=64` | 34.1 ± 4.6 | — | 48.0 | — |
| `jReadId` | `size=8` | 34.1 ± 4.8 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 170.4 ± 1.0 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 171.5 ± 1.3 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 171.3 ± 1.5 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 6,053.5 ± 108.3 | — | 41,889.7 | — |
| `jReplaceId` | `size=64` | 762.2 ± 16.8 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 153.6 ± 1.0 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 76,663.7 ± 2,547.6 | — | 24,654.1 | — |
| `jSumAbsentStrict` | `size=64` | 9,807.5 ± 253.9 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,355.8 ± 45.4 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 82,023.0 ± 800.9 | — | 51,328.3 | — |
| `jSumPrices` | `size=64` | 10,294.0 ± 58.0 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,333.7 ± 10.7 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 97.6 ± 0.3 | — | 320.0 | — |
| `MapDrillModify` | `-` | 36.2 ± 0.1 | — | 216.0 | — |
| `MapGet` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 81.2 ± 3.8 | — | 216.0 | — |
| `handEnvUse` | `-` | 96.7 ± 0.4 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 36.0 ± 0.2 | — | 216.0 | — |
| `handMapGet` | `-` | 1.7 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 77.0 ± 3.9 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 5.6 ± 0.0 | 5.7 ± 0.1 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 26.6 ± 0.2 | 29.5 ± 0.3 | 152.0 | 176.0 |
| `Replace` | `-` | 5.5 ± 0.0 | 5.3 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 17,129.7 ± 1,338.2 | — | 43,036.4 | — |
| `Fold_powerEach` | `size=256` | 3,026.1 ± 20.6 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 327.0 ± 2.1 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 63.5 ± 0.6 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 60,542.6 ± 1,806.0 | — | 331,110.2 | — |
| `Modify_multiFocus` | `size=256` | 13,522.7 ± 99.0 | — | 76,144.9 | — |
| `Modify_multiFocus` | `size=32` | 1,645.0 ± 24.9 | — | 8,616.0 | — |
| `Modify_multiFocus` | `size=4` | 234.1 ± 4.9 | — | 1,336.0 | — |
| `Modify_powerEach` | `size=1024` | 31,439.5 ± 2,140.8 | — | 115,176.1 | — |
| `Modify_powerEach` | `size=256` | 7,259.5 ± 122.5 | — | 26,080.5 | — |
| `Modify_powerEach` | `size=32` | 866.4 ± 15.1 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 148.1 ± 3.2 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 10,816.5 ± 177.2 | — | 65,578.8 | — |
| `naive_listMap` | `size=256` | 2,665.9 ± 26.9 | — | 16,424.2 | — |
| `naive_listMap` | `size=32` | 330.8 ± 2.4 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 47.0 ± 0.4 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 5,469.9 ± 305.3 | — | 16,129.4 | — |
| `naive_sumQty` | `size=256` | 667.3 ± 6.6 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 60.7 ± 0.4 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 6.5 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 33.1 ± 3.2 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 137.3 ± 1.8 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 13.4 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 36.4 ± 0.5 | — | 248.0 | — |
| `naive_constSum` | `-` | 2.4 ± 0.1 | — | 16.0 | — |
| `naive_listSum` | `-` | 26.5 ± 0.7 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 12.9 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 24.5 ± 0.2 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 228.4 ± 2.1 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 35.9 ± 0.3 | — | 192.0 | — |
| `buildAndUse` | `-` | 930.0 ± 17.4 | — | 2,888.0 | — |
| `reuseUse` | `-` | 891.8 ± 27.8 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GenericGetOptionMiss_chain` | `-` | 45.1 ± 2.0 | — | 258.7 | — |
| `GenericGetOption_chain` | `-` | 49.3 ± 0.3 | — | 288.0 | — |
| `GenericModify_chain` | `-` | 86.2 ± 1.7 | — | 490.7 | — |
| `GetOptionMiss_chain` | `-` | 36.0 ± 0.4 | 38.5 ± 0.9 | 192.0 | 96.0 |
| `GetOption_chain` | `-` | 22.3 ± 0.2 | 39.4 ± 0.2 | 112.0 | 96.0 |
| `Get_pickConditional` | `-` | 3.1 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 16.7 ± 0.1 | 20.1 ± 0.5 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.6 ± 0.1 | 0.0 | 0.0 |
| `Modify_3` | `-` | 33.7 ± 0.3 | 58.0 ± 1.3 | 136.0 | 304.0 |
| `Modify_6` | `-` | 73.2 ± 1.6 | 92.6 ± 1.1 | 184.0 | 496.0 |
| `Modify_chain` | `-` | 59.7 ± 0.8 | 118.1 ± 2.0 | 320.0 | 488.0 |
| `Modify_firstQty` | `-` | 16.4 ± 0.1 | 16.3 ± 0.1 | 104.0 | 104.0 |
| `Modify_loyalty` | `-` | 15.2 ± 0.5 | 18.3 ± 0.2 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 15.0 ± 0.1 | — | 64.0 | — |
| `Replace_0` | `-` | 5.8 ± 0.0 | 5.6 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 12.0 ± 0.1 | 12.0 ± 0.2 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 14.1 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 14.3 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 14.3 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 14.3 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 36,110.9 ± 759.9 | — | 92,495.1 | — |
| `ModifyNames` | `size=64` | 3,282.1 ± 68.0 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 470.1 ± 5.5 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 31.0 ± 1.4 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 30.2 ± 0.3 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 30.1 ± 0.3 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 105.9 ± 0.8 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 106.1 ± 1.4 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 107.8 ± 1.9 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.1 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.1 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.1 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 31.1 ± 1.2 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 30.4 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 30.5 ± 0.1 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 92,169.2 ± 1,689.0 | — | 382,775.6 | — |
| `monocleModifyNames` | `size=64` | 9,241.7 ± 666.4 | — | 39,848.3 | — |
| `monocleModifyNames` | `size=8` | 1,254.0 ± 23.7 | — | 5,410.7 | — |
| `monocleModifyStreet` | `size=512` | 48,690.3 ± 338.0 | — | 169,080.7 | — |
| `monocleModifyStreet` | `size=64` | 5,453.9 ± 631.9 | — | 20,888.2 | — |
| `monocleModifyStreet` | `size=8` | 794.9 ± 9.5 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 29,814.7 ± 238.6 | — | 69,787.5 | — |
| `monocleReadStreet` | `size=64` | 3,821.1 ± 42.7 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 406.2 ± 3.2 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 59,934.3 ± 1,859.0 | — | 226,296.2 | — |
| `naiveModifyNames` | `size=64` | 7,653.2 ± 75.9 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 962.4 ± 6.0 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 48,666.6 ± 326.5 | — | 169,058.2 | — |
| `naiveModifyStreet` | `size=64` | 6,280.6 ± 70.7 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 806.0 ± 9.0 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 30,108.8 ± 239.0 | — | 69,787.3 | — |
| `naiveReadStreet` | `size=64` | 3,817.0 ± 30.2 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 405.4 ± 5.4 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 209,249.0 ± 4,295.9 | — | 626,424.8 | — |
| `Names` | `size=64` | 25,911.0 ± 974.9 | — | 78,764.8 | — |
| `Names` | `size=8` | 3,517.1 ± 103.5 | — | 10,712.1 | — |
| `Street` | `size=512` | 928.0 ± 18.2 | — | 2,697.3 | — |
| `Street` | `size=64` | 897.2 ± 17.1 | — | 2,720.2 | — |
| `Street` | `size=8` | 875.6 ± 11.9 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 865.0 ± 13.6 | — | 2,673.2 | — |
| `StreetCreate` | `size=64` | 864.8 ± 23.3 | — | 2,656.2 | — |
| `StreetCreate` | `size=8` | 870.7 ± 9.3 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 78.2 ± 0.5 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 77.6 ± 0.8 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 74.3 ± 1.0 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 28.6 ± 1.4 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 29.2 ± 2.6 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 29.2 ± 0.5 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 882.3 ± 37.1 | — | 2,689.2 | — |
| `StreetPlace` | `size=64` | 861.1 ± 21.5 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 849.7 ± 16.3 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 25.3 ± 0.5 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 25.5 ± 0.2 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 25.6 ± 0.3 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 30.0 ± 0.2 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 30.1 ± 0.7 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 29.8 ± 0.2 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 43.7 ± 0.3 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 44.5 ± 2.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 43.5 ± 0.5 | — | 232.0 | — |
| `SumPrices` | `size=512` | 8,344.3 ± 114.3 | — | 34,948.4 | — |
| `SumPrices` | `size=64` | 944.2 ± 12.3 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 120.0 ± 0.9 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,539.4 ± 138.2 | — | 20,616.2 | — |
| `SumPricesMiss` | `size=64` | 690.2 ± 6.8 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 94.9 ± 1.2 | — | 448.0 | — |
| `directNames` | `size=512` | 199,212.4 ± 5,661.6 | — | 614,075.0 | — |
| `directNames` | `size=64` | 25,434.5 ± 860.8 | — | 76,664.6 | — |
| `directNames` | `size=8` | 3,376.8 ± 41.2 | — | 10,688.1 | — |
| `directStreet` | `size=512` | 892.5 ± 5.4 | — | 2,729.2 | — |
| `directStreet` | `size=64` | 903.4 ± 25.7 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 884.4 ± 9.5 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 192,314.4 ± 10,430.7 | — | 605,999.9 | — |
| `hcursorNames` | `size=64` | 25,413.6 ± 423.4 | — | 77,325.1 | — |
| `hcursorNames` | `size=8` | 3,475.9 ± 71.6 | — | 10,832.1 | — |
| `hcursorStreet` | `size=512` | 955.5 ± 6.5 | — | 3,025.3 | — |
| `hcursorStreet` | `size=64` | 939.0 ± 14.4 | — | 3,037.5 | — |
| `hcursorStreet` | `size=8` | 948.0 ± 26.1 | — | 3,037.4 | — |
| `monocleNames` | `size=512` | 207,670.0 ± 1,348.9 | — | 1,122,881.5 | — |
| `monocleNames` | `size=64` | 23,570.0 ± 183.6 | — | 131,723.5 | — |
| `monocleNames` | `size=8` | 3,707.1 ± 35.1 | — | 19,338.8 | — |
| `monocleStreet` | `size=512` | 159,284.5 ± 1,900.2 | — | 902,976.0 | — |
| `monocleStreet` | `size=64` | 19,773.6 ± 213.5 | — | 112,753.0 | — |
| `monocleStreet` | `size=8` | 3,155.5 ± 33.0 | — | 16,920.1 | — |
| `naiveNames` | `size=512` | 173,695.6 ± 1,709.6 | — | 963,300.6 | — |
| `naiveNames` | `size=64` | 21,365.2 ± 176.6 | — | 119,780.0 | — |
| `naiveNames` | `size=8` | 3,335.0 ± 39.3 | — | 17,685.5 | — |
| `naiveStreet` | `size=512` | 161,637.6 ± 1,968.5 | — | 909,130.5 | — |
| `naiveStreet` | `size=64` | 19,787.7 ± 194.8 | — | 112,761.0 | — |
| `naiveStreet` | `size=8` | 3,167.4 ± 74.0 | — | 16,917.5 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 6,176.0 ± 116.9 | — | 42,029.5 | — |
| `ModifyStreet` | `size=64` | 893.5 ± 5.4 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 280.0 ± 3.5 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 172.7 ± 3.1 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 173.6 ± 4.7 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 175.3 ± 1.7 | — | 128.0 | — |
| `SumPrices` | `size=512` | 81,285.5 ± 505.0 | — | 51,378.7 | — |
| `SumPrices` | `size=64` | 10,384.1 ± 136.1 | — | 6,537.2 | — |
| `SumPrices` | `size=8` | 1,376.9 ± 18.8 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 137,195.8 ± 1,262.3 | — | 333,486.4 | — |
| `monocleModifyStreet` | `size=64` | 16,217.1 ± 196.0 | — | 30,081.6 | — |
| `monocleModifyStreet` | `size=8` | 2,621.0 ± 37.4 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 73,903.6 ± 686.3 | — | 193,215.3 | — |
| `monocleReadStreet` | `size=64` | 9,230.8 ± 102.5 | — | 24,704.9 | — |
| `monocleReadStreet` | `size=8` | 1,400.4 ± 20.0 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 342,728.7 ± 4,538.1 | — | 1,178,373.3 | — |
| `monocleSumPrices` | `size=64` | 13,241.2 ± 92.0 | — | 45,833.4 | — |
| `monocleSumPrices` | `size=8` | 2,082.5 ± 18.7 | — | 6,488.0 | — |
| `naiveModifyStreet` | `size=512` | 136,972.0 ± 1,191.3 | — | 333,443.6 | — |
| `naiveModifyStreet` | `size=64` | 16,127.6 ± 112.2 | — | 30,057.6 | — |
| `naiveModifyStreet` | `size=8` | 2,589.5 ± 32.3 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 74,227.7 ± 1,174.6 | — | 193,215.5 | — |
| `naiveReadStreet` | `size=64` | 9,174.4 ± 136.0 | — | 24,704.9 | — |
| `naiveReadStreet` | `size=8` | 1,415.6 ± 25.6 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 79,239.9 ± 619.0 | — | 230,107.9 | — |
| `naiveSumPrices` | `size=64` | 10,124.8 ± 222.6 | — | 29,337.0 | — |
| `naiveSumPrices` | `size=8` | 1,487.8 ± 13.5 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 39,793.5 ± 232.0 | — | 795.8 | — |
| `nativeReadStreet` | `size=64` | 5,386.7 ± 157.4 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 934.6 ± 10.5 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 60,655.0 ± 1,371.3 | — | 147,835.9 | — |
| `nativeSumPrices` | `size=64` | 7,318.2 ± 60.0 | — | 18,720.8 | — |
| `nativeSumPrices` | `size=8` | 1,152.1 ± 29.1 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,690.8 ± 17.4 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 250.2 ± 3.1 | — | 568.0 | — |
| `EachModify` | `size=8` | 40.1 ± 0.3 | — | 120.0 | — |
| `handMap` | `size=512` | 1,858.6 ± 18.2 | — | 8,248.0 | — |
| `handMap` | `size=64` | 171.4 ± 1.4 | — | 296.0 | — |
| `handMap` | `size=8` | 22.2 ± 0.2 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 99,596.3 ± 1,383.7 | — | 491,608.0 | — |
| `EverywhereVarName` | `n=512` | 12,316.7 ± 67.3 | — | 61,449.3 | — |
| `EverywhereVarName` | `n=64` | 1,535.2 ± 9.3 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 109,209.3 ± 672.3 | — | 524,414.8 | — |
| `EverywhereVarNameGeneric` | `n=512` | 15,831.9 ± 123.5 | — | 73,761.6 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,708.0 ± 5.3 | — | 8,224.0 | — |
| `TransformCDeep` | `n=4096` | 101,083.9 ± 1,020.0 | — | 409,793.6 | — |
| `TransformCDeep` | `n=512` | 10,072.0 ± 69.6 | — | 32,785.0 | — |
| `TransformCDeep` | `n=64` | 942.0 ± 7.6 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 98,923.6 ± 684.9 | — | 458,776.0 | — |
| `TransformCExpr` | `n=512` | 12,301.4 ± 163.7 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,512.9 ± 11.2 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 100,529.7 ± 1,790.0 | — | 397,633.2 | — |
| `TransformDeep` | `n=512` | 6,634.5 ± 53.9 | — | 20,520.7 | — |
| `TransformDeep` | `n=64` | 684.3 ± 4.4 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 81,681.9 ± 1,651.1 | 153,703.6 ± 1,188.9 | 360,507.4 | 753,727.9 |
| `TransformExpr` | `n=512` | 10,068.1 ± 134.9 | 14,019.4 ± 131.3 | 45,057.0 | 69,585.5 |
| `TransformExpr` | `n=64` | 1,275.9 ± 47.0 | 2,345.2 ± 16.4 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 159,601.3 ± 3,148.6 | — | 801,172.2 | — |
| `TransformMDeep` | `n=512` | 17,574.1 ± 99.9 | — | 84,209.8 | — |
| `TransformMDeep` | `n=64` | 1,592.0 ± 12.2 | — | 7,224.0 | — |
| `TransformMExpr` | `n=4096` | 128,925.9 ± 746.6 | 179,275.2 ± 1,088.7 | 638,453.8 | 837,970.5 |
| `TransformMExpr` | `n=512` | 17,856.4 ± 111.5 | 19,446.7 ± 2,280.1 | 89,735.2 | 90,626.0 |
| `TransformMExpr` | `n=64` | 1,983.5 ± 32.6 | 2,612.4 ± 290.5 | 9,736.0 | 12,136.1 |
| `UniverseDeep` | `n=4096` | 90,825.1 ± 651.8 | — | 360,690.1 | — |
| `UniverseDeep` | `n=512` | 11,269.0 ± 68.7 | — | 45,185.2 | — |
| `UniverseDeep` | `n=64` | 1,573.0 ± 27.0 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 79,558.2 ± 653.1 | 5,199,750.4 ± 276,428.0 | 295,033.9 | 4,689,454.6 |
| `UniverseExpr` | `n=512` | 10,528.8 ± 63.0 | 356,990.1 ± 3,438.1 | 36,929.1 | 475,028.4 |
| `UniverseExpr` | `n=64` | 1,204.4 ± 6.7 | 31,470.4 ± 191.6 | 4,640.0 | 45,424.6 |
| `UniverseJson` | `n=4096` | 182,980.6 ± 1,910.2 | 5,340,984.3 ± 199,374.5 | 393,389.2 | 6,491,420.9 |
| `UniverseJson` | `n=512` | 22,598.1 ± 262.5 | 392,000.0 ± 2,978.3 | 49,194.3 | 699,936.2 |
| `UniverseJson` | `n=64` | 2,472.9 ± 20.6 | 35,767.4 ± 300.9 | 6,152.0 | 73,208.7 |
| `visitorTransformDeep` | `n=4096` | 44,944.6 ± 338.8 | — | 163,888.7 | — |
| `visitorTransformDeep` | `n=512` | 4,844.6 ± 115.4 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 535.0 ± 2.3 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 68,330.6 ± 325.2 | — | 360,473.7 | — |
| `visitorTransformExpr` | `n=512` | 7,986.2 ± 61.6 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 1,040.4 ± 5.1 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 72,868.4 ± 15,492.9 | — | 338,698.4 | — |
| `visitorTransformMDeep` | `n=512` | 6,071.8 ± 60.9 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 665.2 ± 2.2 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 81,321.1 ± 599.1 | — | 447,859.2 | — |
| `visitorTransformMExpr` | `n=512` | 9,302.6 ± 216.3 | — | 50,489.0 | — |
| `visitorTransformMExpr` | `n=64` | 1,244.9 ± 11.3 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 61,484.4 ± 346.6 | — | 196,708.8 | — |
| `visitorUniverseDeep` | `n=512` | 7,474.2 ± 46.7 | — | 24,632.8 | — |
| `visitorUniverseDeep` | `n=64` | 768.7 ± 3.2 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 54,289.2 ± 1,030.2 | — | 196,655.5 | — |
| `visitorUniverseExpr` | `n=512` | 6,622.1 ± 31.7 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 785.9 ± 14.8 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 87,832.5 ± 846.5 | — | 196,695.9 | — |
| `visitorUniverseJson` | `n=512` | 9,480.1 ± 547.1 | — | 24,601.0 | — |
| `visitorUniverseJson` | `n=64` | 1,275.9 ± 30.5 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 11.5 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 72.0 ± 0.6 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 16.6 ± 0.2 | — | 104.0 | — |
| `UniverseNested` | `-` | 324.2 ± 4.2 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 10.2 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,178.9 ± 199.2 | — | 41,413.7 | — |
| `Modify_powerEach` | `size=16` | 211.8 ± 2.6 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,848.0 ± 21.0 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 102.0 ± 0.8 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 49,525.4 ± 1,413.1 | — | 164,368.6 | — |
| `Modify_powerEach` | `size=64` | 747.6 ± 6.0 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 57,383.5 ± 1,220.1 | — | 279,431.0 | — |
| `monocle_powerEach` | `size=16` | 655.3 ± 4.0 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 20,475.0 ± 227.8 | — | 107,331.2 | — |
| `monocle_powerEach` | `size=4` | 180.7 ± 1.1 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 195,518.0 ± 4,100.6 | — | 967,870.4 | — |
| `monocle_powerEach` | `size=64` | 2,378.0 ± 12.1 | — | 14,520.1 | — |
| `naive_powerEach` | `size=1024` | 5,971.7 ± 69.8 | — | 28,730.8 | — |
| `naive_powerEach` | `size=16` | 94.2 ± 1.8 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,384.5 ± 7.3 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 28.2 ± 0.3 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 23,271.7 ± 202.5 | — | 114,781.9 | — |
| `naive_powerEach` | `size=64` | 353.2 ± 2.6 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 59,429.9 ± 1,135.3 | — | 210,550.9 | — |
| `Modify_nested` | `size=16` | 1,268.4 ± 24.8 | — | 4,792.0 | — |
| `Modify_nested` | `size=256` | 16,546.1 ± 1,229.6 | — | 53,730.4 | — |
| `Modify_nested` | `size=4` | 622.4 ± 5.0 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 4,322.1 ± 28.1 | — | 14,747.2 | — |
| `monocle_nested` | `size=1024` | 236,864.2 ± 3,944.1 | — | 1,118,831.2 | — |
| `monocle_nested` | `size=16` | 2,794.1 ± 59.3 | — | 15,776.1 | — |
| `monocle_nested` | `size=256` | 85,692.8 ± 1,183.1 | — | 430,207.2 | — |
| `monocle_nested` | `size=4` | 1,154.3 ± 73.9 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 10,026.8 ± 328.9 | — | 58,913.1 | — |
| `naive_nested` | `size=1024` | 22,472.0 ± 264.7 | — | 115,072.9 | — |
| `naive_nested` | `size=16` | 393.0 ± 4.2 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,449.9 ± 71.9 | — | 29,019.4 | — |
| `naive_nested` | `size=4` | 140.2 ± 2.4 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,378.4 ± 15.4 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,292.2 ± 13.1 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 22,359.9 ± 398.7 | — | 104,682.2 | — |
| `Modify_sparse` | `size=32` | 333.7 ± 2.5 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,560.0 ± 29.6 | — | 24,785.5 | — |
| `Modify_sparse` | `size=8` | 108.3 ± 1.3 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 4,617.3 ± 45.1 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 104,667.0 ± 1,420.7 | — | 523,146.3 | — |
| `monocle_sparse` | `size=32` | 1,206.6 ± 24.6 | — | 7,032.0 | — |
| `monocle_sparse` | `size=512` | 32,566.5 ± 172.1 | — | 166,685.1 | — |
| `monocle_sparse` | `size=8` | 365.4 ± 5.3 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 353.5 ± 5.5 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 5,396.9 ± 50.3 | — | 24,612.6 | — |
| `naive_sparse` | `size=32` | 91.4 ± 1.0 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,311.3 ± 13.9 | — | 6,176.4 | — |
| `naive_sparse` | `size=8` | 23.5 ± 0.2 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOptionMiss_6` | `-` | 12.3 ± 0.1 | 27.2 ± 0.2 | 32.0 | 80.0 |
| `GetOptionPresent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_6` | `-` | 12.9 ± 0.1 | 26.2 ± 0.2 | 48.0 | 96.0 |
| `GetRightAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.7 ± 0.0 | 2.8 ± 0.0 | 16.0 | 16.0 |
| `Modify_6` | `-` | 27.0 ± 0.3 | 56.9 ± 0.9 | 152.0 | 264.0 |
| `ReverseGet` | `-` | 2.7 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet_6` | `-` | 13.8 ± 0.2 | 24.5 ± 1.2 | 96.0 | 96.0 |
| `RightReverseGet` | `-` | 2.7 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `TearGetOptionMiss_6` | `-` | 20.7 ± 0.1 | — | 96.0 | — |
| `TearGetOption_6` | `-` | 16.5 ± 0.1 | — | 48.0 | — |
| `TearModify_6` | `-` | 28.8 ± 0.5 | — | 152.0 | — |
| `TearReverseGet_6` | `-` | 13.9 ± 0.1 | — | 96.0 | — |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 11.2 ± 0.1 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 20.3 ± 0.1 | — | 120.0 | — |
| `ReverseGet_mixed` | `-` | 11.4 ± 0.1 | — | 72.0 | — |
| `naiveBuild_0` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 10.3 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 17.1 ± 0.2 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 87,568.8 ± 1,009.0 | — | 458,656.6 | — |
| `Cata` | `-` | 51,006.6 ± 428.2 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 47,882.1 ± 925.2 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 20,530.9 ± 170.4 | — | 0.1 | — |
| `DerivedPara` | `-` | 64,015.7 ± 462.5 | — | 361,408.5 | — |
| `FusedAna` | `-` | 31,907.2 ± 198.7 | — | 163,816.2 | — |
| `FusedCata` | `-` | 15,790.2 ± 116.0 | — | 0.1 | — |
| `FusedHylo` | `-` | 12,145.1 ± 52.4 | — | 0.1 | — |
| `Hylo` | `-` | 83,244.3 ± 485.5 | — | 295,848.6 | — |
| `TypedAna` | `-` | 61,193.6 ± 487.2 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 272,277.2 ± 2,968.9 | — | 820,521.9 | — |
| `TypedAnaMId` | `-` | 193,709.1 ± 1,806.9 | — | 328,785.4 | — |
| `TypedAnaMOption` | `-` | 194,642.5 ± 2,992.2 | — | 328,801.4 | — |
| `TypedApo` | `-` | 86,645.8 ± 480.4 | — | 458,712.6 | — |
| `TypedApoMEval` | `-` | 486,779.6 ± 6,021.1 | — | 2,128,355.5 | — |
| `TypedApoMId` | `-` | 217,102.2 ± 2,472.6 | — | 590,897.5 | — |
| `TypedApoMOption` | `-` | 219,698.8 ± 1,951.2 | — | 590,913.5 | — |
| `TypedCata` | `-` | 47,768.0 ± 708.6 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 265,640.0 ± 6,656.7 | — | 625,129.9 | — |
| `TypedCataMId` | `-` | 206,299.8 ± 1,718.2 | — | 165,977.5 | — |
| `TypedCataMOption` | `-` | 204,738.3 ± 2,311.5 | — | 166,009.4 | — |
| `TypedElgot` | `-` | 46,441.5 ± 239.7 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 305,283.3 ± 4,012.5 | — | 919,794.2 | — |
| `TypedElgotMId` | `-` | 208,910.8 ± 7,786.7 | — | 231,497.5 | — |
| `TypedElgotMOption` | `-` | 213,539.7 ± 1,633.7 | — | 231,513.5 | — |
| `TypedFutu` | `-` | 89,259.1 ± 1,322.3 | — | 458,712.6 | — |
| `TypedFutuMEval` | `-` | 288,783.9 ± 1,590.6 | — | 951,578.0 | — |
| `TypedFutuMId` | `-` | 207,095.6 ± 881.9 | — | 459,841.5 | — |
| `TypedFutuMOption` | `-` | 207,302.7 ± 1,469.8 | — | 459,857.5 | — |
| `TypedHisto` | `-` | 67,706.2 ± 305.9 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 430,212.8 ± 5,816.3 | — | 2,099,499.1 | — |
| `TypedHistoMId` | `-` | 223,079.2 ± 3,978.2 | — | 460,841.6 | — |
| `TypedHistoMOption` | `-` | 226,724.4 ± 3,685.7 | — | 460,873.6 | — |
| `TypedHylo` | `-` | 32,691.1 ± 416.0 | — | 98,280.2 | — |
| `TypedHyloMEval` | `-` | 342,532.1 ± 1,791.4 | — | 1,083,650.4 | — |
| `TypedHyloMId` | `-` | 235,573.5 ± 2,875.4 | — | 165,977.7 | — |
| `TypedHyloMOption` | `-` | 235,007.9 ± 2,722.5 | — | 165,993.7 | — |
| `TypedMutu` | `-` | 74,554.1 ± 648.4 | — | 362,440.5 | — |
| `TypedPara` | `-` | 68,374.2 ± 721.6 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 425,181.4 ± 3,236.5 | — | 2,001,219.0 | — |
| `TypedParaMId` | `-` | 213,722.7 ± 1,553.0 | — | 362,561.5 | — |
| `TypedParaMOption` | `-` | 217,804.0 ± 1,093.9 | — | 362,593.5 | — |
| `TypedZygo` | `-` | 92,864.9 ± 1,160.3 | — | 526,256.7 | — |
| `drosteAna` | `-` | 57,317.5 ± 891.5 | — | 327,632.4 | — |
| `drosteCata` | `-` | 36,481.8 ± 255.8 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 57,518.0 ± 328.2 | — | 328,640.4 | — |
| `handAna` | `-` | 31,228.4 ± 210.6 | — | 163,816.2 | — |
| `handCata` | `-` | 15,294.1 ± 151.2 | — | 0.1 | — |
| `handHylo` | `-` | 12,887.5 ± 479.8 | — | 0.1 | — |

## SchemesChainBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `hand` | `events=20000` | 153,330.7 ± 2,633.9 | — | 900,001.1 | — |
| `hand` | `events=500` | 3,192.6 ± 29.1 | — | 17,856.0 | — |
| `hyloFused` | `events=20000` | 100,001.0 ± 1,140.5 | — | 262,048.7 | — |
| `hyloFused` | `events=500` | 497.3 ± 2.4 | — | 0.0 | — |
| `hyloFusedValue` | `events=20000` | 182,672.6 ± 2,316.6 | — | 900,001.3 | — |
| `hyloFusedValue` | `events=500` | 3,906.3 ± 30.1 | — | 13,952.0 | — |
| `logAna` | `events=20000` | 174,959.2 ± 1,968.2 | — | 1,052,833.2 | — |
| `logAna` | `events=500` | 2,278.1 ± 10.2 | — | 11,000.0 | — |
| `logAnaHand` | `events=20000` | 66,266.2 ± 1,557.5 | — | 440,000.5 | — |
| `logAnaHand` | `events=500` | 1,657.5 ± 13.2 | — | 11,000.0 | — |
| `logCata` | `events=20000` | 128,871.2 ± 1,122.0 | — | 262,064.9 | — |
| `logCata` | `events=500` | 1,376.6 ± 8.6 | — | 0.0 | — |
| `logCataHand` | `events=20000` | 90,335.7 ± 1,731.7 | — | 262,048.6 | — |
| `logCataHand` | `events=500` | 1,532.3 ± 8.6 | — | 3,904.0 | — |
| `logHylo` | `events=20000` | 144,312.1 ± 1,768.5 | — | 612,833.0 | — |
| `logHylo` | `events=500` | 1,373.4 ± 55.5 | — | 0.0 | — |
| `logHyloHand` | `events=20000` | 29,127.8 ± 2,075.4 | — | 0.2 | — |
| `logHyloHand` | `events=500` | 662.6 ± 13.3 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 32,881.4 ± 378.6 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 107,036.9 ± 968.6 | — | 510,228.4 | — |
| `anaFusedValue` | `shape=balanced` | 48,372.4 ± 229.0 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 112,304.2 ± 591.4 | — | 538,883.3 | — |
| `anaGeneric` | `shape=balanced` | 58,985.8 ± 1,462.9 | — | 327,632.4 | — |
| `anaGeneric` | `shape=spine` | 137,533.2 ± 4,635.3 | — | 538,881.0 | — |
| `anaHand` | `shape=balanced` | 31,757.2 ± 342.3 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 38,729.8 ± 691.1 | — | 163,856.3 | — |
| `anaHandBasis` | `shape=balanced` | 61,627.1 ± 1,503.9 | — | 327,656.4 | — |
| `anaHandBasis` | `shape=spine` | 165,874.9 ± 897.4 | — | 739,625.2 | — |
| `anaUntyped` | `shape=balanced` | 86,209.4 ± 665.8 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 136,833.7 ± 1,292.7 | — | 669,985.0 | — |
| `cataFused` | `shape=balanced` | 15,868.2 ± 50.8 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 81,481.8 ± 692.7 | — | 147,673.4 | — |
| `cataFusedValue` | `shape=balanced` | 20,540.2 ± 131.2 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 94,729.6 ± 523.7 | — | 155,862.9 | — |
| `cataGeneric` | `shape=balanced` | 37,922.0 ± 202.9 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 118,918.9 ± 924.4 | — | 375,040.8 | — |
| `cataHand` | `shape=balanced` | 15,053.3 ± 204.9 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 23,940.0 ± 62.1 | — | 0.2 | — |
| `cataHandBasis` | `shape=balanced` | 47,419.3 ± 267.4 | — | 164,848.3 | — |
| `cataHandBasis` | `shape=spine` | 152,946.5 ± 2,613.1 | — | 575,795.7 | — |
| `cataUntyped` | `shape=balanced` | 50,583.8 ± 309.4 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 111,404.6 ± 900.6 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 15,712.6 ± 336.7 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 98,171.8 ± 3,932.5 | — | 346,368.7 | — |
| `hyloFusedValue` | `shape=balanced` | 35,661.7 ± 452.2 | — | 98,280.3 | — |
| `hyloFusedValue` | `shape=spine` | 112,671.7 ± 1,375.9 | — | 375,024.8 | — |
| `hyloGeneric` | `shape=balanced` | 54,673.4 ± 1,226.3 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 146,819.4 ± 1,295.1 | — | 536,841.0 | — |
| `hyloHand` | `shape=balanced` | 13,173.5 ± 130.0 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 19,288.9 ± 249.5 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 83,403.2 ± 488.8 | — | 295,848.6 | — |
| `hyloUntyped` | `shape=spine` | 155,985.1 ± 1,600.0 | — | 741,729.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 3.5 ± 0.0 | 3.5 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 12.4 ± 0.1 | 28.6 ± 0.2 | 72.0 | 168.0 |
| `Modify_6` | `-` | 22.4 ± 0.2 | 53.1 ± 0.9 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 5.4 ± 0.1 | 5.4 ± 0.1 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,216.2 ± 64.4 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 606.2 ± 3.9 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 58.3 ± 6.2 | — | 360.0 | — |
| `FoldPrices` | `size=512` | 2,232.9 ± 39.0 | 30,476.3 ± 367.3 | 12,312.4 | 162,564.8 |
| `FoldPrices` | `size=64` | 224.4 ± 2.2 | 2,532.2 ± 16.2 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 29.9 ± 0.1 | 389.7 ± 7.9 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 8,057.2 ± 59.6 | 33,167.8 ± 395.2 | 36,897.3 | 176,890.5 |
| `Modify` | `size=64` | 916.3 ± 9.1 | 2,315.8 ± 21.0 | 4,640.0 | 14,408.1 |
| `Modify` | `size=8` | 107.6 ± 1.6 | 344.8 ± 3.4 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 6.5 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 96.0 ± 0.7 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.1 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 83.8 ± 0.6 | — | 400.0 | — |
| `handDrillGet` | `-` | 17.8 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 103.7 ± 0.9 | — | 592.0 | — |
| `handServiceGet` | `-` | 17.8 ± 0.2 | — | 120.0 | — |
| `handServiceReplace` | `-` | 94.0 ± 0.5 | — | 520.0 | — |

