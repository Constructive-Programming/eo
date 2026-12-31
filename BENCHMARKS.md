# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `8c644a730c73139446d17f760499531cd53aa4cf` · date: `2026-12-31` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.1 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.6 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.1 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 9.7 ± 0.0 | 7.2 ± 0.0 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 16.8 ± 0.1 | 19.5 ± 1.6 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 121.2 ± 0.7 | — | 720.0 | — |
| `ModifyCountry` | `-` | 269.9 ± 3.1 | — | 928.0 | — |
| `ModifyPartner` | `-` | 333.8 ± 12.2 | — | 984.0 | — |
| `ReadCountry` | `-` | 148.1 ± 2.3 | — | 520.0 | — |
| `ReadPartner` | `-` | 169.6 ± 2.6 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 242.0 ± 2.5 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,391.7 ± 22.6 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,541.4 ± 28.9 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,674.2 ± 18.3 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,391.3 ± 14.8 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,473.4 ± 19.6 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 850.0 ± 22.5 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 605.0 ± 3.2 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 305.9 ± 1.8 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 333.6 ± 4.6 | — | 1,522.7 | — |
| `confluentRecordReaderFresh` | `-` | 1,234.9 ± 16.9 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,176.5 ± 15.8 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 4.4 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 53.7 ± 0.3 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 512.3 ± 4.2 | — | 568.0 | — |
| `handwritten_stream` | `-` | 165.2 ± 7.5 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 728.3 ± 17.9 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,628.6 ± 73.0 | — | 4,706.7 | — |
| `ClickToJson` | `-` | 1,819.0 ± 17.0 | — | 3,568.0 | — |
| `WideToAvro` | `-` | 753.9 ± 16.1 | — | 2,040.0 | — |
| `WideToJson` | `-` | 483.3 ± 16.6 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,319.8 ± 12.4 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,028.1 ± 17.7 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 1,022.0 ± 9.2 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,550.2 ± 10.4 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 285.3 ± 13.4 | — | 1,186.7 | — |
| `circeDefaultsSparse` | `-` | 258.7 ± 8.5 | — | 690.7 | — |
| `circeStrictFull` | `-` | 290.0 ± 2.2 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 2.9 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 650.0 ± 28.3 | — | 2,498.7 | — |
| `jsoniterDefaultsFull` | `-` | 1,162.8 ± 17.1 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 265.8 ± 12.9 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 1,205.4 ± 67.4 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 565.3 ± 5.4 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 593.3 ± 11.8 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 157.0 ± 0.8 | — | 832.0 | — |
| `decode_native` | `-` | 14.4 ± 0.1 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 154.0 ± 1.1 | — | 832.0 | — |
| `encode_bridged` | `-` | 195.6 ± 1.6 | — | 1,224.0 | — |
| `encode_native` | `-` | 10.8 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 198.3 ± 2.2 | — | 1,229.3 | — |
| `fieldGet_bridged` | `-` | 84.8 ± 0.5 | — | 432.0 | — |
| `fieldGet_native` | `-` | 85.8 ± 1.8 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 310.2 ± 5.5 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 137.8 ± 2.9 | — | 608.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 4.0 ± 0.0 | — | 24.0 | — |
| `FirstModify` | `-` | 4.1 ± 0.0 | — | 24.0 | — |
| `SecondModify` | `-` | 4.1 ± 0.0 | — | 24.0 | — |
| `handBothModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.5 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 19.3 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 20.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 19.3 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 19.1 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 5.4 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.0 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 26.1 ± 0.1 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.7 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 5.6 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 5.6 ± 0.1 | — | 40.0 | — |
| `modifyEachDirect` | `-` | 24.6 ± 0.1 | — | 64.0 | — |
| `modifyEachExt` | `-` | 19.6 ± 0.2 | — | 64.0 | — |
| `modifyFCap` | `-` | 9.1 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.5 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 12.0 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 9.0 ± 0.0 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 98.0 ± 0.4 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 99.5 ± 0.7 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 97.9 ± 0.4 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 100.6 ± 1.3 | — | 488.0 | — |
| `modifyFExt` | `-` | 12.0 ± 0.1 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 7.0 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 33.5 ± 0.2 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 23.3 ± 0.1 | — | 128.0 | — |
| `CodecModifyMiss` | `-` | 30.1 ± 0.4 | — | 184.0 | — |
| `GetterRead` | `-` | 3.9 ± 0.0 | — | 0.0 | — |
| `Patch` | `-` | 7.2 ± 0.0 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.2 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 25.6 ± 0.1 | — | 160.0 | — |
| `TransformFocus` | `-` | 977.6 ± 8.0 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,182.5 ± 7.4 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 1,167.5 ± 43.9 | — | 7,317.3 | — |
| `TransformFocusWrite` | `-` | 8.6 ± 0.0 | — | 48.0 | — |
| `TransformImage` | `-` | 18.2 ± 0.1 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 18.3 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 32.4 ± 0.3 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 23.9 ± 0.2 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 13.1 ± 0.0 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 6.6 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 12.7 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 25.3 ± 0.1 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 958.6 ± 5.2 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 1,053.7 ± 4.8 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,642.7 ± 8.6 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 6.6 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 25.7 ± 0.1 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.4 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 22.9 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 13.0 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.8 ± 0.1 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 6.6 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.3 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 511.0 ± 3.2 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 677.1 ± 2.3 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 457.8 ± 2.2 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 6.7 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 16.8 ± 0.1 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 8.4 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.8 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 436.1 ± 14.7 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 445.4 ± 13.3 | — | 744.0 | — |
| `encode_hand` | `-` | 124.9 ± 0.8 | — | 768.0 | — |
| `encode_positional` | `-` | 4,671.1 ± 38.0 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 5,599.9 ± 40.4 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 10.9 ± 0.0 | — | 80.0 | — |
| `buildLens3` | `-` | 34.9 ± 0.2 | — | 240.0 | — |
| `buildLens6` | `-` | 66.5 ± 0.2 | — | 480.0 | — |
| `buildLensOptional3` | `-` | 27.0 ± 0.1 | — | 184.0 | — |
| `buildSplit5` | `-` | 75.8 ± 0.4 | — | 544.0 | — |
| `condHand` | `-` | 863.1 ± 4.5 | — | 2,736.0 | — |
| `condImplied` | `-` | 917.7 ± 12.4 | — | 2,800.0 | — |
| `condLifted` | `-` | 933.1 ± 32.3 | — | 2,872.0 | — |
| `condOptHand` | `-` | 5.8 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 6.8 ± 0.0 | — | 40.0 | — |
| `condOptLifted` | `-` | 7.9 ± 0.0 | — | 40.0 | — |
| `condPrism` | `-` | 876.9 ± 15.7 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 911.0 ± 13.6 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 20.4 ± 0.1 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.3 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 25.1 ± 0.1 | — | 112.0 | — |
| `kitGenericRead` | `-` | 3.6 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.3 ± 0.1 | — | 112.0 | — |
| `plainGet5` | `-` | 6.8 ± 0.0 | — | 0.0 | — |
| `plainModify5` | `-` | 25.1 ± 0.2 | — | 144.0 | — |
| `reuseLeaf` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 6.1 ± 0.0 | — | 40.0 | — |
| `reuseLens3` | `-` | 21.7 ± 0.1 | — | 72.0 | — |
| `reuseLens6` | `-` | 58.9 ± 0.3 | — | 120.0 | — |
| `reuseLensGet6` | `-` | 17.2 ± 0.1 | — | 0.0 | — |
| `reuseLensOptional3` | `-` | 30.0 ± 0.2 | — | 136.0 | — |
| `splitGet5` | `-` | 5.8 ± 0.0 | — | 0.0 | — |
| `splitModify5` | `-` | 19.3 ± 0.1 | — | 120.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 9.8 ± 0.0 | — | 72.0 | — |
| `copyThreeFields` | `-` | 4.4 ± 0.0 | — | 32.0 | — |
| `copyTwoFields` | `-` | 4.3 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 30.0 ± 0.1 | — | 168.0 | — |
| `editNested` | `-` | 10.5 ± 0.0 | — | 72.0 | — |
| `editPick` | `-` | 6.6 ± 0.1 | — | 48.0 | — |
| `editThreeFields` | `-` | 4.4 ± 0.0 | — | 32.0 | — |
| `editTwoFields` | `-` | 4.3 ± 0.0 | — | 32.0 | — |
| `editWhen` | `-` | 8.1 ± 0.1 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 4.6 ± 0.0 | — | 32.0 | — |
| `handEach` | `-` | 29.7 ± 0.2 | — | 168.0 | — |
| `handPick` | `-` | 6.3 ± 0.0 | — | 48.0 | — |
| `handWhen` | `-` | 6.5 ± 0.0 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 4.6 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 9.8 ± 0.0 | — | 72.0 | — |
| `twoLenses` | `-` | 33.4 ± 0.2 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,386.6 ± 9.0 | 1,397.1 ± 14.5 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 150.7 ± 0.5 | 150.6 ± 0.9 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 19.1 ± 0.1 | 18.9 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,596.7 ± 49.5 | 2,580.4 ± 37.0 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 216.7 ± 1.7 | 215.8 ± 0.9 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 29.3 ± 0.1 | 29.3 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `chainNestedGet` | `-` | 6.4 ± 0.0 | — | 0.0 | — |
| `chainNestedModify` | `-` | 18.6 ± 0.1 | — | 104.0 | — |
| `genLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 4.0 ± 0.0 | — | 24.0 | — |
| `genNestedGet` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `genNestedModify` | `-` | 18.9 ± 0.1 | — | 104.0 | — |
| `genPairLensModify` | `-` | 4.5 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 3.4 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 3.3 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 3.4 ± 0.0 | — | 24.0 | — |
| `rawNestedGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `rawNestedModify` | `-` | 14.6 ± 0.1 | — | 104.0 | — |
| `rawPairLensModify` | `-` | 4.3 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 2.7 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 3.3 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.8 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 3.8 ± 0.0 | 7.0 ± 1.0 | 0.0 | 0.0 |
| `Get_6` | `-` | 7.3 ± 0.0 | 19.5 ± 1.6 | 0.0 | 0.0 |
| `Get_mixed` | `-` | 2.2 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.8 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 325,395.5 ± 5,185.5 | — | 1,318,994.3 | — |
| `Eval` | `size=small` | 5,737.1 ± 60.4 | — | 24,136.0 | — |
| `StateTEither` | `size=large` | 405,395.6 ± 3,330.7 | — | 2,005,142.1 | — |
| `StateTEither` | `size=small` | 7,942.1 ± 486.3 | — | 38,184.1 | — |
| `StateTEitherPerCall` | `size=large` | 408,419.0 ± 4,672.5 | — | 2,005,380.0 | — |
| `StateTEitherPerCall` | `size=small` | 7,474.3 ± 110.0 | — | 36,568.1 | — |
| `StateTEitherTEval` | `size=large` | 755,988.6 ± 7,196.0 | — | 3,330,015.3 | — |
| `StateTEitherTEval` | `size=small` | 14,306.9 ± 313.4 | — | 66,872.1 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 749,279.7 ± 5,952.4 | — | 3,350,178.0 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 14,167.2 ± 290.4 | — | 67,128.1 | — |
| `handWritten` | `size=large` | 138,048.1 ± 1,020.5 | — | 709,617.0 | — |
| `handWritten` | `size=small` | 2,452.7 ± 22.1 | — | 13,664.0 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 4.5 ± 0.0 | 4.6 ± 0.0 | 32.0 | 32.0 |
| `Get_6` | `-` | 6.0 ± 0.0 | 19.3 ± 0.8 | 0.0 | 0.0 |
| `ReverseGet` | `-` | 4.4 ± 0.0 | 4.5 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet_6` | `-` | 13.4 ± 0.0 | 23.5 ± 2.2 | 96.0 | 96.0 |
| `ReverseGet_mixed` | `-` | 6.5 ± 0.0 | 8.4 ± 0.0 | 48.0 | 48.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 322,294.2 ± 2,408.9 | — | 1,066,722.6 | — |
| `cModifyId` | `size=64` | 41,587.8 ± 543.3 | — | 136,291.1 | — |
| `cModifyId` | `size=8` | 7,071.9 ± 61.9 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 170,876.8 ± 1,063.9 | — | 797,968.6 | — |
| `cReadId` | `size=64` | 21,642.2 ± 218.5 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,378.1 ± 31.7 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 169,767.2 ± 1,937.3 | — | 797,968.3 | — |
| `cReadStreet` | `size=64` | 21,502.6 ± 207.9 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,398.3 ± 50.0 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 321,425.3 ± 3,669.8 | — | 1,066,669.2 | — |
| `cReplaceId` | `size=64` | 41,348.0 ± 372.8 | — | 136,242.9 | — |
| `cReplaceId` | `size=8` | 7,078.4 ± 41.5 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 300,310.4 ± 3,116.4 | — | 1,295,045.4 | — |
| `cSumPrices` | `size=64` | 36,814.6 ± 633.6 | — | 161,198.5 | — |
| `cSumPrices` | `size=8` | 5,670.5 ± 84.1 | — | 23,520.1 | — |
| `jMiss` | `size=512` | 163.7 ± 1.9 | — | 0.0 | — |
| `jMiss` | `size=64` | 166.9 ± 3.6 | — | 0.0 | — |
| `jMiss` | `size=8` | 166.8 ± 4.4 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 166.4 ± 2.6 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 168.0 ± 2.3 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 163.9 ± 1.9 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 166.8 ± 3.9 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 162.9 ± 4.0 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 166.0 ± 4.6 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 170.3 ± 1.4 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 166.6 ± 2.7 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 166.2 ± 4.5 | — | 0.0 | — |
| `jModifyId` | `size=512` | 5,863.9 ± 27.8 | — | 41,921.7 | — |
| `jModifyId` | `size=64` | 755.9 ± 4.4 | — | 5,320.0 | — |
| `jModifyId` | `size=8` | 150.0 ± 1.0 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 43.1 ± 0.3 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 45.2 ± 3.2 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 43.1 ± 0.3 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 110,715.0 ± 747.2 | — | 132,134.6 | — |
| `jModifyPrices` | `size=64` | 13,729.3 ± 95.1 | — | 16,664.4 | — |
| `jModifyPrices` | `size=8` | 1,854.4 ± 18.0 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 33.1 ± 4.5 | — | 48.0 | — |
| `jReadId` | `size=64` | 33.7 ± 4.7 | — | 48.0 | — |
| `jReadId` | `size=8` | 33.8 ± 4.9 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 168.3 ± 1.4 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 168.1 ± 0.9 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 170.4 ± 1.4 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 5,863.4 ± 23.1 | — | 41,889.7 | — |
| `jReplaceId` | `size=64` | 746.1 ± 5.5 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 149.9 ± 0.6 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 75,788.4 ± 2,435.7 | — | 24,654.5 | — |
| `jSumAbsentStrict` | `size=64` | 9,791.9 ± 297.7 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,340.2 ± 44.3 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 80,315.1 ± 1,609.4 | — | 51,329.1 | — |
| `jSumPrices` | `size=64` | 10,132.5 ± 112.6 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,325.6 ± 9.1 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 96.6 ± 0.4 | — | 320.0 | — |
| `MapDrillModify` | `-` | 34.7 ± 0.2 | — | 216.0 | — |
| `MapGet` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 79.4 ± 3.2 | — | 216.0 | — |
| `handEnvUse` | `-` | 94.5 ± 0.3 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 34.9 ± 0.2 | — | 216.0 | — |
| `handMapGet` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 75.6 ± 3.7 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 5.5 ± 0.0 | 5.5 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 26.1 ± 0.1 | 28.5 ± 0.2 | 152.0 | 176.0 |
| `Replace` | `-` | 5.4 ± 0.0 | 5.2 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 16,681.7 ± 1,367.9 | — | 43,036.3 | — |
| `Fold_powerEach` | `size=256` | 2,968.3 ± 24.4 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 320.5 ± 2.3 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 62.6 ± 0.3 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 59,017.5 ± 1,102.2 | — | 331,114.5 | — |
| `Modify_multiFocus` | `size=256` | 13,233.3 ± 70.6 | — | 76,128.9 | — |
| `Modify_multiFocus` | `size=32` | 1,617.0 ± 40.6 | — | 8,616.0 | — |
| `Modify_multiFocus` | `size=4` | 226.0 ± 5.1 | — | 1,336.0 | — |
| `Modify_powerEach` | `size=1024` | 14,688.0 ± 82.5 | — | 94,315.8 | — |
| `Modify_powerEach` | `size=256` | 3,307.0 ± 15.0 | — | 20,584.2 | — |
| `Modify_powerEach` | `size=32` | 422.6 ± 1.5 | — | 2,136.0 | — |
| `Modify_powerEach` | `size=4` | 58.0 ± 0.5 | — | 344.0 | — |
| `naive_listMap` | `size=1024` | 10,426.7 ± 39.4 | — | 65,578.7 | — |
| `naive_listMap` | `size=256` | 2,530.4 ± 10.3 | — | 16,424.2 | — |
| `naive_listMap` | `size=32` | 319.2 ± 1.1 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 45.7 ± 0.2 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 5,357.8 ± 262.8 | — | 16,129.4 | — |
| `naive_sumQty` | `size=256` | 656.3 ± 3.1 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 59.5 ± 0.2 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 6.3 ± 0.0 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 30.5 ± 3.1 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 131.0 ± 0.6 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 13.0 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 35.1 ± 0.2 | — | 248.0 | — |
| `naive_constSum` | `-` | 2.3 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 26.0 ± 0.3 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 12.6 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 24.0 ± 0.2 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 223.0 ± 0.8 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 35.3 ± 0.1 | — | 192.0 | — |
| `buildAndUse` | `-` | 915.1 ± 16.9 | — | 2,888.0 | — |
| `reuseUse` | `-` | 871.7 ± 23.1 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GenericGetOptionMiss_chain` | `-` | 44.8 ± 0.2 | — | 264.0 | — |
| `GenericGetOption_chain` | `-` | 48.0 ± 0.2 | — | 288.0 | — |
| `GenericModify_chain` | `-` | 85.7 ± 0.9 | — | 496.0 | — |
| `GetOptionMiss_chain` | `-` | 13.2 ± 0.1 | 37.8 ± 1.1 | 0.0 | 96.0 |
| `GetOption_chain` | `-` | 13.8 ± 0.1 | 37.5 ± 0.4 | 16.0 | 96.0 |
| `Get_pickConditional` | `-` | 3.1 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 16.5 ± 0.1 | 19.6 ± 0.1 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.1 | 0.0 | 0.0 |
| `Modify_3` | `-` | 30.0 ± 0.1 | 56.5 ± 0.3 | 136.0 | 304.0 |
| `Modify_6` | `-` | 60.6 ± 0.3 | 93.2 ± 2.0 | 184.0 | 496.0 |
| `Modify_chain` | `-` | 47.7 ± 0.4 | 135.3 ± 20.6 | 256.0 | 544.0 |
| `Modify_firstQty` | `-` | 16.0 ± 0.0 | 15.8 ± 0.1 | 104.0 | 104.0 |
| `Modify_loyalty` | `-` | 14.9 ± 0.5 | 17.8 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.5 ± 0.1 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 14.7 ± 0.1 | — | 64.0 | — |
| `Replace_0` | `-` | 5.6 ± 0.0 | 5.4 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 11.7 ± 0.1 | 11.6 ± 0.0 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 13.8 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 14.0 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 14.0 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 14.1 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 35,377.4 ± 564.6 | — | 92,494.6 | — |
| `ModifyNames` | `size=64` | 3,205.1 ± 73.1 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 450.5 ± 9.3 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 29.6 ± 0.1 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 29.7 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 29.7 ± 0.2 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 103.8 ± 0.9 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 105.5 ± 0.6 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 105.1 ± 0.4 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.1 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.0 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.1 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 29.8 ± 0.2 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 30.4 ± 1.0 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 30.5 ± 1.0 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 89,931.7 ± 474.3 | — | 382,777.0 | — |
| `monocleModifyNames` | `size=64` | 8,591.8 ± 614.9 | — | 39,840.3 | — |
| `monocleModifyNames` | `size=8` | 1,237.0 ± 16.8 | — | 5,405.3 | — |
| `monocleModifyStreet` | `size=512` | 47,908.3 ± 354.8 | — | 169,081.1 | — |
| `monocleModifyStreet` | `size=64` | 5,001.5 ± 39.8 | — | 20,880.2 | — |
| `monocleModifyStreet` | `size=8` | 771.2 ± 6.1 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 26,054.6 ± 4,624.9 | — | 69,784.9 | — |
| `monocleReadStreet` | `size=64` | 3,728.1 ± 37.4 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 389.3 ± 2.1 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 58,733.6 ± 349.1 | — | 226,295.6 | — |
| `naiveModifyNames` | `size=64` | 7,472.6 ± 35.0 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 949.6 ± 5.3 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 47,600.7 ± 333.1 | — | 169,057.7 | — |
| `naiveModifyStreet` | `size=64` | 6,155.5 ± 31.7 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 779.2 ± 10.6 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 28,824.1 ± 195.9 | — | 69,786.4 | — |
| `naiveReadStreet` | `size=64` | 3,710.3 ± 21.7 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 388.9 ± 3.6 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 204,332.4 ± 4,700.9 | — | 626,418.1 | — |
| `Names` | `size=64` | 25,668.6 ± 924.3 | — | 79,284.7 | — |
| `Names` | `size=8` | 3,468.0 ± 58.6 | — | 10,928.1 | — |
| `Street` | `size=512` | 878.0 ± 6.9 | — | 2,721.2 | — |
| `Street` | `size=64` | 875.2 ± 12.2 | — | 2,720.2 | — |
| `Street` | `size=8` | 863.4 ± 20.0 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 848.4 ± 12.4 | — | 2,673.2 | — |
| `StreetCreate` | `size=64` | 843.1 ± 13.2 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 839.5 ± 6.3 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 77.1 ± 0.6 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 75.9 ± 0.3 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 73.0 ± 0.4 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 28.1 ± 0.2 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 28.4 ± 0.5 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 28.4 ± 0.6 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 844.6 ± 5.7 | — | 2,689.2 | — |
| `StreetPlace` | `size=64` | 847.4 ± 22.1 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 825.8 ± 9.4 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 24.9 ± 0.1 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 24.9 ± 0.1 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 24.8 ± 0.1 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 29.2 ± 0.1 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 29.1 ± 0.2 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 29.1 ± 0.1 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 42.5 ± 0.3 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 42.5 ± 0.2 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 41.7 ± 0.2 | — | 232.0 | — |
| `SumPrices` | `size=512` | 8,088.1 ± 63.4 | — | 34,948.0 | — |
| `SumPrices` | `size=64` | 926.7 ± 13.9 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 117.2 ± 1.1 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,355.4 ± 34.3 | — | 20,615.9 | — |
| `SumPricesMiss` | `size=64` | 671.1 ± 4.2 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 92.8 ± 0.5 | — | 448.0 | — |
| `directNames` | `size=512` | 195,713.1 ± 19,216.3 | — | 609,965.4 | — |
| `directNames` | `size=64` | 25,294.9 ± 345.2 | — | 77,703.3 | — |
| `directNames` | `size=8` | 3,339.8 ± 90.1 | — | 10,688.1 | — |
| `directStreet` | `size=512` | 869.7 ± 8.0 | — | 2,729.2 | — |
| `directStreet` | `size=64` | 852.0 ± 11.3 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 868.8 ± 6.6 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 191,046.5 ± 4,690.7 | — | 614,207.7 | — |
| `hcursorNames` | `size=64` | 25,088.6 ± 468.1 | — | 77,324.8 | — |
| `hcursorNames` | `size=8` | 3,382.8 ± 111.7 | — | 10,760.1 | — |
| `hcursorStreet` | `size=512` | 929.7 ± 6.2 | — | 3,049.3 | — |
| `hcursorStreet` | `size=64` | 928.4 ± 18.4 | — | 3,037.5 | — |
| `hcursorStreet` | `size=8` | 958.4 ± 5.7 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 201,423.2 ± 991.3 | — | 1,122,878.3 | — |
| `monocleNames` | `size=64` | 22,546.6 ± 152.2 | — | 131,711.8 | — |
| `monocleNames` | `size=8` | 3,543.9 ± 22.0 | — | 19,338.8 | — |
| `monocleStreet` | `size=512` | 154,030.5 ± 985.4 | — | 906,042.8 | — |
| `monocleStreet` | `size=64` | 19,119.3 ± 100.9 | — | 112,768.9 | — |
| `monocleStreet` | `size=8` | 3,043.1 ± 17.1 | — | 16,920.1 | — |
| `naiveNames` | `size=512` | 166,327.9 ± 1,207.3 | — | 963,291.6 | — |
| `naiveNames` | `size=64` | 20,650.9 ± 139.6 | — | 119,779.8 | — |
| `naiveNames` | `size=8` | 3,188.9 ± 24.4 | — | 17,685.5 | — |
| `naiveStreet` | `size=512` | 153,580.2 ± 1,564.4 | — | 906,042.2 | — |
| `naiveStreet` | `size=64` | 19,262.3 ± 113.8 | — | 112,734.2 | — |
| `naiveStreet` | `size=8` | 3,057.2 ± 22.8 | — | 16,912.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 6,011.4 ± 41.2 | — | 42,029.4 | — |
| `ModifyStreet` | `size=64` | 869.2 ± 5.3 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 276.6 ± 5.1 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 170.7 ± 1.4 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 172.1 ± 1.5 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 171.3 ± 1.6 | — | 128.0 | — |
| `SumPrices` | `size=512` | 80,269.3 ± 1,066.5 | — | 51,378.5 | — |
| `SumPrices` | `size=64` | 10,099.0 ± 62.4 | — | 6,537.2 | — |
| `SumPrices` | `size=8` | 1,336.3 ± 6.6 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 133,567.1 ± 1,055.2 | — | 333,440.7 | — |
| `monocleModifyStreet` | `size=64` | 15,842.8 ± 120.2 | — | 30,081.6 | — |
| `monocleModifyStreet` | `size=8` | 2,549.2 ± 23.2 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 71,645.3 ± 610.3 | — | 193,213.3 | — |
| `monocleReadStreet` | `size=64` | 8,982.4 ± 95.4 | — | 24,704.9 | — |
| `monocleReadStreet` | `size=8` | 1,367.3 ± 8.8 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 333,144.9 ± 4,065.5 | — | 1,178,365.1 | — |
| `monocleSumPrices` | `size=64` | 12,907.7 ± 121.0 | — | 45,817.3 | — |
| `monocleSumPrices` | `size=8` | 2,004.5 ± 14.2 | — | 6,445.4 | — |
| `naiveModifyStreet` | `size=512` | 133,886.4 ± 757.0 | — | 333,441.0 | — |
| `naiveModifyStreet` | `size=64` | 15,826.5 ± 217.4 | — | 30,057.6 | — |
| `naiveModifyStreet` | `size=8` | 2,535.4 ± 23.6 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 71,802.6 ± 693.1 | — | 193,213.5 | — |
| `naiveReadStreet` | `size=64` | 8,925.0 ± 40.6 | — | 24,704.9 | — |
| `naiveReadStreet` | `size=8` | 1,367.0 ± 12.5 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 77,699.9 ± 484.3 | — | 230,106.5 | — |
| `naiveSumPrices` | `size=64` | 9,663.3 ± 77.6 | — | 29,337.0 | — |
| `naiveSumPrices` | `size=8` | 1,451.6 ± 12.3 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 38,816.7 ± 158.3 | — | 794.9 | — |
| `nativeReadStreet` | `size=64` | 5,217.9 ± 139.7 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 906.8 ± 3.5 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 57,856.7 ± 943.7 | — | 147,834.6 | — |
| `nativeSumPrices` | `size=64` | 7,128.6 ± 43.1 | — | 18,720.8 | — |
| `nativeSumPrices` | `size=8` | 1,102.9 ± 14.1 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 1,802.8 ± 6.7 | — | 8,248.0 | — |
| `EachModify` | `size=64` | 166.2 ± 1.0 | — | 296.0 | — |
| `EachModify` | `size=8` | 22.2 ± 0.2 | — | 72.0 | — |
| `handMap` | `size=512` | 1,817.2 ± 14.4 | — | 8,248.0 | — |
| `handMap` | `size=64` | 168.0 ± 1.1 | — | 296.0 | — |
| `handMap` | `size=8` | 21.7 ± 0.1 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 96,644.9 ± 648.4 | — | 491,606.7 | — |
| `EverywhereVarName` | `n=512` | 11,648.9 ± 64.3 | — | 61,449.2 | — |
| `EverywhereVarName` | `n=64` | 1,484.1 ± 6.3 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 105,611.9 ± 659.6 | — | 502,575.1 | — |
| `EverywhereVarNameGeneric` | `n=512` | 13,783.3 ± 84.4 | — | 56,017.4 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,645.8 ± 7.1 | — | 7,888.0 | — |
| `TransformCDeep` | `n=4096` | 98,519.6 ± 454.2 | — | 409,791.7 | — |
| `TransformCDeep` | `n=512` | 9,795.1 ± 41.9 | — | 32,785.0 | — |
| `TransformCDeep` | `n=64` | 913.1 ± 6.0 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 96,954.4 ± 431.0 | — | 458,774.6 | — |
| `TransformCExpr` | `n=512` | 12,018.9 ± 85.4 | — | 57,297.2 | — |
| `TransformCExpr` | `n=64` | 1,478.5 ± 5.8 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 97,736.3 ± 510.1 | — | 397,631.1 | — |
| `TransformDeep` | `n=512` | 6,485.7 ± 48.3 | — | 20,520.7 | — |
| `TransformDeep` | `n=64` | 663.7 ± 6.0 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 81,340.0 ± 721.3 | 149,377.1 ± 574.7 | 360,507.2 | 753,724.7 |
| `TransformExpr` | `n=512` | 9,971.1 ± 49.2 | 13,571.0 ± 74.6 | 45,057.0 | 69,585.4 |
| `TransformExpr` | `n=64` | 1,254.8 ± 2.9 | 2,306.5 ± 12.6 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 155,750.1 ± 880.4 | — | 801,169.3 | — |
| `TransformMDeep` | `n=512` | 17,222.0 ± 117.0 | — | 84,209.8 | — |
| `TransformMDeep` | `n=64` | 1,555.8 ± 10.2 | — | 7,186.7 | — |
| `TransformMExpr` | `n=4096` | 126,254.7 ± 690.9 | 177,255.9 ± 968.0 | 638,451.9 | 837,969.0 |
| `TransformMExpr` | `n=512` | 17,568.4 ± 136.2 | 18,964.9 ± 2,204.0 | 89,735.1 | 90,626.0 |
| `TransformMExpr` | `n=64` | 1,946.4 ± 37.3 | 2,373.9 ± 279.0 | 9,824.0 | 11,264.0 |
| `UniverseDeep` | `n=4096` | 88,640.8 ± 519.5 | — | 360,688.5 | — |
| `UniverseDeep` | `n=512` | 11,025.8 ± 59.7 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,530.8 ± 8.9 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 77,767.7 ± 675.9 | 4,930,228.5 ± 172,858.0 | 295,032.6 | 4,689,260.5 |
| `UniverseExpr` | `n=512` | 10,325.1 ± 48.2 | 351,033.7 ± 3,687.1 | 36,929.1 | 475,027.8 |
| `UniverseExpr` | `n=64` | 1,192.8 ± 12.7 | 30,727.0 ± 258.9 | 4,640.0 | 45,424.6 |
| `UniverseJson` | `n=4096` | 178,702.7 ± 1,107.5 | 5,251,112.7 ± 202,831.9 | 393,386.1 | 6,491,356.3 |
| `UniverseJson` | `n=512` | 21,995.7 ± 111.7 | 385,859.9 ± 2,142.4 | 49,194.2 | 699,935.6 |
| `UniverseJson` | `n=64` | 2,393.8 ± 11.1 | 34,978.3 ± 213.6 | 6,152.0 | 73,208.7 |
| `visitorTransformDeep` | `n=4096` | 44,064.8 ± 213.8 | — | 163,888.1 | — |
| `visitorTransformDeep` | `n=512` | 4,675.7 ± 22.1 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 523.8 ± 2.8 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 66,878.7 ± 294.9 | — | 360,472.7 | — |
| `visitorTransformExpr` | `n=512` | 7,863.6 ± 41.4 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 1,022.3 ± 6.4 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 52,229.7 ± 129.9 | — | 229,446.0 | — |
| `visitorTransformMDeep` | `n=512` | 5,943.3 ± 27.3 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 652.5 ± 4.1 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 80,114.9 ± 570.9 | — | 447,858.3 | — |
| `visitorTransformMExpr` | `n=512` | 9,159.5 ± 57.5 | — | 50,488.9 | — |
| `visitorTransformMExpr` | `n=64` | 1,226.5 ± 3.8 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 60,264.1 ± 254.2 | — | 196,707.9 | — |
| `visitorUniverseDeep` | `n=512` | 7,307.5 ± 23.7 | — | 24,632.8 | — |
| `visitorUniverseDeep` | `n=64` | 751.3 ± 4.9 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,742.5 ± 265.4 | — | 196,654.4 | — |
| `visitorUniverseExpr` | `n=512` | 6,485.1 ± 14.4 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 763.9 ± 4.4 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 84,977.9 ± 534.4 | — | 196,693.9 | — |
| `visitorUniverseJson` | `n=512` | 9,008.9 ± 48.5 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,217.5 ± 6.8 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 11.3 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 75.7 ± 4.3 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 15.9 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 320.8 ± 10.2 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 9.9 ± 0.0 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 9,377.8 ± 326.8 | — | 28,780.3 | — |
| `Modify_powerEach` | `size=16` | 119.0 ± 0.9 | — | 552.0 | — |
| `Modify_powerEach` | `size=256` | 1,330.4 ± 8.8 | — | 7,272.2 | — |
| `Modify_powerEach` | `size=4` | 41.9 ± 0.5 | — | 216.0 | — |
| `Modify_powerEach` | `size=4096` | 34,155.9 ± 3,640.9 | — | 114,845.9 | — |
| `Modify_powerEach` | `size=64` | 375.0 ± 1.5 | — | 1,896.0 | — |
| `monocle_powerEach` | `size=1024` | 55,053.2 ± 520.6 | — | 279,428.7 | — |
| `monocle_powerEach` | `size=16` | 631.1 ± 2.6 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 19,789.2 ± 122.9 | — | 107,339.0 | — |
| `monocle_powerEach` | `size=4` | 173.4 ± 0.8 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 190,294.5 ± 1,692.5 | — | 967,852.4 | — |
| `monocle_powerEach` | `size=64` | 2,306.0 ± 21.5 | — | 14,514.7 | — |
| `naive_powerEach` | `size=1024` | 5,817.5 ± 37.6 | — | 28,730.7 | — |
| `naive_powerEach` | `size=16` | 92.0 ± 0.3 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,359.5 ± 6.3 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 27.6 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 22,823.5 ± 150.7 | — | 114,780.1 | — |
| `naive_powerEach` | `size=64` | 348.6 ± 1.6 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 35,555.3 ± 378.8 | — | 115,189.3 | — |
| `Modify_nested` | `size=16` | 1,091.2 ± 110.1 | — | 2,232.0 | — |
| `Modify_nested` | `size=256` | 8,811.0 ± 175.2 | — | 29,117.3 | — |
| `Modify_nested` | `size=4` | 259.4 ± 2.3 | — | 888.0 | — |
| `Modify_nested` | `size=64` | 1,936.6 ± 11.1 | — | 7,608.2 | — |
| `monocle_nested` | `size=1024` | 227,830.3 ± 1,082.4 | — | 1,118,792.9 | — |
| `monocle_nested` | `size=16` | 2,845.6 ± 200.8 | — | 15,776.1 | — |
| `monocle_nested` | `size=256` | 83,358.3 ± 1,038.2 | — | 430,204.5 | — |
| `monocle_nested` | `size=4` | 1,099.5 ± 81.0 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 9,524.3 ± 110.7 | — | 58,886.3 | — |
| `naive_nested` | `size=1024` | 21,826.1 ± 210.1 | — | 115,069.6 | — |
| `naive_nested` | `size=16` | 374.8 ± 4.5 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,087.5 ± 116.9 | — | 29,019.1 | — |
| `naive_nested` | `size=4` | 133.3 ± 1.3 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,324.3 ± 8.0 | — | 7,512.1 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 572.0 ± 5.4 | — | 2,592.0 | — |
| `Modify_sparse` | `size=2048` | 10,407.2 ± 47.7 | — | 56,359.8 | — |
| `Modify_sparse` | `size=32` | 156.3 ± 0.7 | — | 672.0 | — |
| `Modify_sparse` | `size=512` | 2,600.0 ± 17.5 | — | 13,344.7 | — |
| `Modify_sparse` | `size=8` | 42.3 ± 0.4 | — | 192.0 | — |
| `monocle_sparse` | `size=128` | 4,443.7 ± 28.1 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 101,946.0 ± 1,891.7 | — | 523,137.2 | — |
| `monocle_sparse` | `size=32` | 1,168.3 ± 17.5 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 31,168.8 ± 406.7 | — | 166,683.4 | — |
| `monocle_sparse` | `size=8` | 352.2 ± 3.1 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 345.0 ± 5.2 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 5,260.5 ± 30.1 | — | 24,612.0 | — |
| `naive_sparse` | `size=32` | 89.8 ± 1.4 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,270.1 ± 9.2 | — | 6,176.4 | — |
| `naive_sparse` | `size=8` | 23.0 ± 0.1 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOptionMiss_6` | `-` | 12.0 ± 0.1 | 25.9 ± 0.2 | 32.0 | 80.0 |
| `GetOptionPresent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_6` | `-` | 12.7 ± 0.2 | 25.2 ± 0.2 | 48.0 | 96.0 |
| `GetRightAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.6 ± 0.0 | 2.7 ± 0.0 | 16.0 | 16.0 |
| `Modify_6` | `-` | 26.5 ± 0.1 | 54.8 ± 0.9 | 152.0 | 264.0 |
| `ReverseGet` | `-` | 2.6 ± 0.0 | 2.5 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet_6` | `-` | 13.3 ± 0.0 | 21.8 ± 1.0 | 96.0 | 96.0 |
| `RightReverseGet` | `-` | 2.6 ± 0.0 | 2.5 ± 0.0 | 16.0 | 16.0 |
| `TearGetOptionMiss_6` | `-` | 20.2 ± 0.1 | — | 96.0 | — |
| `TearGetOption_6` | `-` | 16.1 ± 0.1 | — | 48.0 | — |
| `TearModify_6` | `-` | 28.0 ± 0.2 | — | 152.0 | — |
| `TearReverseGet_6` | `-` | 13.3 ± 0.0 | — | 96.0 | — |

## ReadComposeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Affine` | `-` | 6.1 ± 0.0 | — | 16.0 | — |
| `EachAffine` | `-` | 720.7 ± 30.1 | — | 2,432.0 | — |
| `EachGetter` | `-` | 668.2 ± 3.4 | — | 2,576.0 | — |
| `FoldEach` | `-` | 1,864.9 ± 9.3 | — | 8,248.0 | — |
| `FoldLens` | `-` | 479.8 ± 2.1 | — | 2,304.0 | — |
| `GetterLens` | `-` | 4.6 ± 0.0 | — | 0.0 | — |
| `LensCata` | `-` | 6.5 ± 0.0 | — | 0.0 | — |
| `handAffine` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handEachGetter` | `-` | 136.3 ± 0.5 | — | 768.0 | — |
| `handGetterLens` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handLensCata` | `-` | 5.7 ± 0.0 | — | 0.0 | — |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 10.7 ± 0.0 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 19.7 ± 0.1 | — | 120.0 | — |
| `ReverseGet_mixed` | `-` | 10.8 ± 0.0 | — | 72.0 | — |
| `naiveBuild_0` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 9.9 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 16.5 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 85,113.6 ± 524.2 | — | 458,656.6 | — |
| `Cata` | `-` | 49,755.0 ± 496.5 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 46,831.2 ± 824.0 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 19,955.6 ± 119.0 | — | 0.1 | — |
| `DerivedPara` | `-` | 62,745.6 ± 546.8 | — | 361,408.4 | — |
| `FusedAna` | `-` | 31,266.6 ± 113.9 | — | 163,816.2 | — |
| `FusedCata` | `-` | 15,510.3 ± 147.4 | — | 0.1 | — |
| `FusedHylo` | `-` | 11,910.6 ± 60.1 | — | 0.1 | — |
| `Hylo` | `-` | 81,095.8 ± 673.4 | — | 295,848.6 | — |
| `TypedAna` | `-` | 59,588.6 ± 413.0 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 264,978.7 ± 2,203.1 | — | 820,521.9 | — |
| `TypedAnaMId` | `-` | 189,378.3 ± 1,200.5 | — | 328,785.3 | — |
| `TypedAnaMOption` | `-` | 193,974.6 ± 1,336.6 | — | 328,801.4 | — |
| `TypedApo` | `-` | 84,949.2 ± 1,361.9 | — | 458,712.6 | — |
| `TypedApoMEval` | `-` | 476,496.9 ± 5,008.9 | — | 2,131,083.4 | — |
| `TypedApoMId` | `-` | 212,583.4 ± 1,033.1 | — | 590,897.5 | — |
| `TypedApoMOption` | `-` | 215,322.9 ± 1,906.0 | — | 590,913.5 | — |
| `TypedCata` | `-` | 46,551.0 ± 192.6 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 263,561.0 ± 2,814.3 | — | 625,129.9 | — |
| `TypedCataMId` | `-` | 202,238.3 ± 6,191.6 | — | 165,977.4 | — |
| `TypedCataMOption` | `-` | 204,963.5 ± 3,114.5 | — | 166,009.4 | — |
| `TypedElgot` | `-` | 45,190.7 ± 238.3 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 295,320.6 ± 3,395.6 | — | 919,794.1 | — |
| `TypedElgotMId` | `-` | 199,185.8 ± 1,239.2 | — | 231,497.4 | — |
| `TypedElgotMOption` | `-` | 207,595.3 ± 2,062.2 | — | 231,513.5 | — |
| `TypedFutu` | `-` | 86,861.3 ± 652.7 | — | 458,712.6 | — |
| `TypedFutuMEval` | `-` | 278,928.6 ± 3,551.5 | — | 951,578.0 | — |
| `TypedFutuMId` | `-` | 199,756.8 ± 1,067.7 | — | 459,841.4 | — |
| `TypedFutuMOption` | `-` | 203,995.2 ± 1,872.7 | — | 459,857.4 | — |
| `TypedHisto` | `-` | 66,257.6 ± 258.8 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 418,272.5 ± 4,249.3 | — | 2,099,499.0 | — |
| `TypedHistoMId` | `-` | 219,730.1 ± 4,448.7 | — | 460,841.5 | — |
| `TypedHistoMOption` | `-` | 216,670.0 ± 2,215.4 | — | 460,873.5 | — |
| `TypedHylo` | `-` | 31,280.7 ± 147.2 | — | 98,280.2 | — |
| `TypedHyloMEval` | `-` | 336,628.3 ± 6,774.0 | — | 1,083,650.4 | — |
| `TypedHyloMId` | `-` | 226,532.0 ± 963.4 | — | 165,977.6 | — |
| `TypedHyloMOption` | `-` | 229,225.4 ± 2,090.5 | — | 165,993.6 | — |
| `TypedMutu` | `-` | 71,974.0 ± 526.8 | — | 362,440.5 | — |
| `TypedPara` | `-` | 65,853.8 ± 354.6 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 410,857.5 ± 1,469.5 | — | 2,001,218.9 | — |
| `TypedParaMId` | `-` | 208,374.0 ± 1,657.8 | — | 362,561.5 | — |
| `TypedParaMOption` | `-` | 212,029.7 ± 4,630.4 | — | 362,593.5 | — |
| `TypedZygo` | `-` | 89,822.0 ± 447.8 | — | 526,256.6 | — |
| `drosteAna` | `-` | 55,696.2 ± 294.9 | — | 327,632.4 | — |
| `drosteCata` | `-` | 35,654.9 ± 222.5 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 56,520.4 ± 232.0 | — | 328,640.4 | — |
| `handAna` | `-` | 32,539.4 ± 3,053.5 | — | 163,816.2 | — |
| `handCata` | `-` | 14,718.4 ± 164.5 | — | 0.1 | — |
| `handHylo` | `-` | 11,997.5 ± 20.1 | — | 0.1 | — |

## SchemesChainBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `hand` | `events=20000` | 147,614.2 ± 1,077.5 | — | 900,001.0 | — |
| `hand` | `events=500` | 3,085.1 ± 10.0 | — | 17,856.0 | — |
| `hyloFused` | `events=20000` | 96,507.4 ± 688.0 | — | 262,048.7 | — |
| `hyloFused` | `events=500` | 485.0 ± 2.4 | — | 0.0 | — |
| `hyloFusedValue` | `events=20000` | 178,079.4 ± 850.9 | — | 900,001.3 | — |
| `hyloFusedValue` | `events=500` | 3,784.4 ± 7.1 | — | 13,952.0 | — |
| `logAna` | `events=20000` | 170,074.6 ± 941.0 | — | 1,052,833.2 | — |
| `logAna` | `events=500` | 2,223.7 ± 8.0 | — | 11,000.0 | — |
| `logAnaHand` | `events=20000` | 63,810.6 ± 2,493.5 | — | 440,000.5 | — |
| `logAnaHand` | `events=500` | 1,575.2 ± 6.8 | — | 11,000.0 | — |
| `logCata` | `events=20000` | 125,177.3 ± 924.0 | — | 262,065.3 | — |
| `logCata` | `events=500` | 1,339.7 ± 8.4 | — | 0.0 | — |
| `logCataHand` | `events=20000` | 87,939.0 ± 1,796.4 | — | 262,048.6 | — |
| `logCataHand` | `events=500` | 1,483.5 ± 8.9 | — | 3,904.0 | — |
| `logHylo` | `events=20000` | 141,353.9 ± 4,192.1 | — | 612,833.0 | — |
| `logHylo` | `events=500` | 1,267.1 ± 6.8 | — | 0.0 | — |
| `logHyloHand` | `events=20000` | 26,639.7 ± 1,271.3 | — | 0.2 | — |
| `logHyloHand` | `events=500` | 636.8 ± 13.9 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 32,016.1 ± 95.9 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 92,765.5 ± 524.7 | — | 411,751.1 | — |
| `anaFusedValue` | `shape=balanced` | 47,285.9 ± 371.9 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 97,597.6 ± 591.7 | — | 440,406.1 | — |
| `anaGeneric` | `shape=balanced` | 56,779.0 ± 910.5 | — | 327,632.4 | — |
| `anaGeneric` | `shape=spine` | 115,851.7 ± 2,246.5 | — | 440,400.8 | — |
| `anaHand` | `shape=balanced` | 31,133.3 ± 115.5 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 37,799.4 ± 503.5 | — | 163,856.3 | — |
| `anaHandBasis` | `shape=balanced` | 61,371.6 ± 2,093.7 | — | 327,656.4 | — |
| `anaHandBasis` | `shape=spine` | 151,082.0 ± 1,329.0 | — | 641,145.1 | — |
| `anaUntyped` | `shape=balanced` | 86,025.6 ± 1,247.2 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 131,840.3 ± 541.8 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 15,394.7 ± 70.7 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 66,737.5 ± 1,054.2 | — | 49,194.7 | — |
| `cataFusedValue` | `shape=balanced` | 20,153.7 ± 109.5 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 78,703.5 ± 1,391.9 | — | 54,655.2 | — |
| `cataGeneric` | `shape=balanced` | 37,195.6 ± 208.9 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 104,244.8 ± 770.8 | — | 276,560.7 | — |
| `cataHand` | `shape=balanced` | 14,701.2 ± 241.1 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 23,367.0 ± 71.0 | — | 0.2 | — |
| `cataHandBasis` | `shape=balanced` | 46,566.3 ± 237.1 | — | 164,848.3 | — |
| `cataHandBasis` | `shape=spine` | 134,434.8 ± 1,024.2 | — | 477,315.6 | — |
| `cataUntyped` | `shape=balanced` | 49,762.5 ± 267.7 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 109,825.2 ± 790.3 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 15,609.9 ± 300.8 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 78,650.0 ± 5,871.7 | — | 247,888.6 | — |
| `hyloFusedValue` | `shape=balanced` | 34,503.5 ± 331.0 | — | 98,280.2 | — |
| `hyloFusedValue` | `shape=spine` | 99,552.4 ± 919.6 | — | 276,544.7 | — |
| `hyloGeneric` | `shape=balanced` | 54,307.5 ± 948.6 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 129,038.3 ± 739.2 | — | 438,360.9 | — |
| `hyloHand` | `shape=balanced` | 12,821.5 ± 97.6 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 18,743.0 ± 90.7 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 82,564.7 ± 1,307.3 | — | 295,848.6 | — |
| `hyloUntyped` | `shape=spine` | 152,610.0 ± 664.2 | — | 741,729.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 3.4 ± 0.0 | 3.4 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 12.8 ± 0.1 | 27.8 ± 0.1 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.1 ± 0.1 | 57.5 ± 8.1 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 5.3 ± 0.0 | 5.3 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,072.1 ± 55.4 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 591.4 ± 3.7 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 53.0 ± 0.2 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 2,173.5 ± 28.7 | 30,269.0 ± 671.3 | 12,312.3 | 162,564.8 |
| `FoldPrices` | `size=64` | 217.9 ± 1.0 | 2,472.7 ± 8.8 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 29.3 ± 0.2 | 379.1 ± 2.1 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 5,179.9 ± 102.2 | 32,933.8 ± 238.1 | 32,768.8 | 176,890.2 |
| `Modify` | `size=64` | 645.0 ± 7.8 | 2,255.4 ± 9.6 | 4,096.0 | 14,408.1 |
| `Modify` | `size=8` | 79.6 ± 0.3 | 353.3 ± 11.6 | 512.0 | 1,896.0 |
| `Modify_mixed` | `size=512` | 38,110.0 ± 191.8 | — | 196,150.1 | — |
| `Modify_mixed` | `size=64` | 4,428.9 ± 43.5 | — | 21,216.1 | — |
| `Modify_mixed` | `size=8` | 603.7 ± 6.1 | — | 2,680.0 | — |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 6.4 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 92.0 ± 0.2 | — | 472.0 | — |
| `ServiceGet` | `-` | 4.9 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 81.6 ± 0.4 | — | 400.0 | — |
| `handDrillGet` | `-` | 17.3 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 101.8 ± 0.3 | — | 592.0 | — |
| `handServiceGet` | `-` | 17.2 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 93.5 ± 1.9 | — | 520.0 | — |

