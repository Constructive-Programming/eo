# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `4916c190436f19396bc2797cd8177b381ee8ae8b` · date: `2026-12-18` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.2 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 14.6 ± 0.2 | 10.0 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 29.0 ± 0.6 | 24.1 ± 0.4 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 162.3 ± 3.7 | — | 720.0 | — |
| `ModifyCountry` | `-` | 313.0 ± 13.2 | — | 928.0 | — |
| `ModifyPartner` | `-` | 396.1 ± 12.9 | — | 984.0 | — |
| `ReadCountry` | `-` | 179.6 ± 3.9 | — | 520.0 | — |
| `ReadPartner` | `-` | 216.9 ± 7.4 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 307.7 ± 3.9 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,600.0 ± 24.9 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,588.0 ± 21.3 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,871.6 ± 58.8 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,634.0 ± 23.9 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,658.5 ± 37.0 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 957.9 ± 13.2 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 604.0 ± 8.8 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 400.2 ± 3.5 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 431.7 ± 3.2 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,318.9 ± 12.6 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,276.6 ± 25.1 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 3.2 ± 0.2 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 57.3 ± 0.7 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 568.0 ± 40.7 | — | 568.0 | — |
| `handwritten_stream` | `-` | 159.7 ± 2.9 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 619.8 ± 7.4 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,937.8 ± 25.9 | — | 4,696.0 | — |
| `ClickToJson` | `-` | 2,076.1 ± 20.7 | — | 3,536.0 | — |
| `WideToAvro` | `-` | 880.7 ± 12.5 | — | 2,040.0 | — |
| `WideToJson` | `-` | 646.5 ± 41.5 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,340.1 ± 25.9 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,269.0 ± 15.6 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 936.2 ± 8.6 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,801.9 ± 31.6 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 365.9 ± 8.6 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 313.7 ± 25.6 | — | 752.0 | — |
| `circeStrictFull` | `-` | 367.9 ± 12.2 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.2 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 752.7 ± 39.9 | — | 2,626.7 | — |
| `jsoniterDefaultsFull` | `-` | 1,168.2 ± 14.0 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 324.3 ± 13.2 | — | 704.0 | — |
| `jsoniterStrictFull` | `-` | 1,187.4 ± 14.5 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 480.2 ± 15.9 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 697.2 ± 4.3 | — | 984.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 193.4 ± 2.7 | — | 832.0 | — |
| `decode_native` | `-` | 19.3 ± 0.3 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 187.1 ± 1.2 | — | 832.0 | — |
| `encode_bridged` | `-` | 249.8 ± 8.4 | — | 1,240.0 | — |
| `encode_native` | `-` | 13.0 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 249.0 ± 4.3 | — | 1,240.0 | — |
| `fieldGet_bridged` | `-` | 103.4 ± 0.7 | — | 432.0 | — |
| `fieldGet_native` | `-` | 104.2 ± 2.0 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 391.5 ± 5.1 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 167.8 ± 2.6 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.7 ± 0.2 | — | 72.0 | — |
| `FirstModify` | `-` | 9.7 ± 0.0 | — | 24.0 | — |
| `SecondModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.2 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 22.2 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.1 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 21.5 ± 0.0 | — | 0.0 | — |
| `getCap` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.6 ± 0.3 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 27.1 ± 0.3 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.1 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.1 ± 0.1 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.3 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.4 ± 0.2 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 14.8 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 8.4 ± 0.5 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 121.7 ± 6.0 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 124.8 ± 3.2 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 118.8 ± 2.6 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 121.9 ± 1.4 | — | 472.0 | — |
| `modifyFExt` | `-` | 14.9 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.3 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 29.7 ± 0.3 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 30.0 ± 0.2 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 24.3 ± 0.3 | — | 160.0 | — |
| `GetterRead` | `-` | 13.8 ± 0.1 | — | 48.0 | — |
| `Patch` | `-` | 6.4 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 15.7 ± 0.3 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 21.0 ± 0.3 | — | 160.0 | — |
| `TransformFocus` | `-` | 827.3 ± 8.4 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,127.7 ± 20.3 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 895.4 ± 10.2 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.4 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 22.7 ± 0.2 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 22.8 ± 0.1 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 36.4 ± 0.2 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.6 ± 0.4 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.6 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.4 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 14.0 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 19.2 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 834.9 ± 43.7 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 963.7 ± 12.4 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,345.6 ± 14.5 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 4.3 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.5 ± 0.3 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.4 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 18.7 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.2 ± 0.2 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.3 ± 0.1 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 414.3 ± 3.3 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 397.1 ± 4.3 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 270.6 ± 4.8 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.8 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 18.5 ± 0.1 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 5.7 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 533.7 ± 7.3 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 528.9 ± 10.0 | — | 744.0 | — |
| `encode_hand` | `-` | 140.5 ± 1.2 | — | 768.0 | — |
| `encode_positional` | `-` | 6,367.0 ± 31.7 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 7,778.9 ± 64.1 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 5.7 ± 0.3 | — | 72.0 | — |
| `buildLens3` | `-` | 21.4 ± 0.1 | — | 184.0 | — |
| `buildLens6` | `-` | 38.5 ± 0.2 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 25.7 ± 0.2 | — | 240.0 | — |
| `condHand` | `-` | 1,083.2 ± 13.3 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,106.8 ± 23.3 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,129.7 ± 8.9 | — | 2,872.0 | — |
| `condOptHand` | `-` | 4.6 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 8.5 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 9.6 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 1,041.9 ± 13.6 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,115.8 ± 43.3 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 22.8 ± 0.4 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.1 ± 0.2 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 17.9 ± 0.2 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.5 ± 0.2 | — | 40.0 | — |
| `reuseLens3` | `-` | 45.4 ± 0.4 | — | 72.0 | — |
| `reuseLens6` | `-` | 124.6 ± 1.0 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 45.0 ± 0.4 | — | 136.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 6.0 ± 0.2 | — | 72.0 | — |
| `copyThreeFields` | `-` | 2.7 ± 0.0 | — | 32.0 | — |
| `copyTwoFields` | `-` | 2.7 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 31.3 ± 0.4 | — | 168.0 | — |
| `editNested` | `-` | 8.1 ± 0.1 | — | 72.0 | — |
| `editPick` | `-` | 4.2 ± 0.1 | — | 48.0 | — |
| `editThreeFields` | `-` | 2.6 ± 0.1 | — | 32.0 | — |
| `editTwoFields` | `-` | 2.7 ± 0.0 | — | 32.0 | — |
| `editWhen` | `-` | 7.9 ± 0.1 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 4.0 ± 0.0 | — | 32.0 | — |
| `handEach` | `-` | 30.5 ± 0.2 | — | 168.0 | — |
| `handPick` | `-` | 4.1 ± 0.1 | — | 48.0 | — |
| `handWhen` | `-` | 4.5 ± 0.1 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 3.7 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 6.2 ± 0.1 | — | 72.0 | — |
| `twoLenses` | `-` | 35.3 ± 0.3 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,238.9 ± 10.7 | 1,231.8 ± 14.8 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 156.7 ± 1.1 | 157.0 ± 1.4 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 21.4 ± 0.0 | 20.9 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,141.9 ± 19.9 | 2,120.8 ± 31.8 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 156.1 ± 1.2 | 155.5 ± 1.4 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 25.6 ± 0.3 | 26.3 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `genPairLensModify` | `-` | 3.7 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 2.0 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 2.8 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 2.8 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.0 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 2.8 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 2.8 ± 0.1 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.2 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 16.3 ± 0.2 | 9.2 ± 0.6 | 0.0 | 0.0 |
| `Get_6` | `-` | 37.4 ± 0.2 | 24.7 ± 0.5 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 360,077.3 ± 6,392.5 | — | 1,263,479.9 | — |
| `Eval` | `size=small` | 6,409.1 ± 60.0 | — | 24,136.0 | — |
| `StateTEither` | `size=large` | 455,957.8 ± 4,065.0 | — | 2,005,148.7 | — |
| `StateTEither` | `size=small` | 8,303.0 ± 162.0 | — | 36,264.1 | — |
| `StateTEitherPerCall` | `size=large` | 457,509.3 ± 7,554.1 | — | 2,005,395.1 | — |
| `StateTEitherPerCall` | `size=small` | 8,249.2 ± 118.7 | — | 36,485.4 | — |
| `StateTEitherTEval` | `size=large` | 842,437.1 ± 17,516.2 | — | 3,328,958.2 | — |
| `StateTEitherTEval` | `size=small` | 16,791.7 ± 247.2 | — | 66,888.1 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 830,044.2 ± 9,939.2 | — | 3,329,220.6 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 17,035.9 ± 381.9 | — | 67,170.5 | — |
| `handWritten` | `size=large` | 141,154.8 ± 1,845.4 | — | 710,958.3 | — |
| `handWritten` | `size=small` | 2,545.3 ± 32.5 | — | 13,664.0 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.5 ± 0.0 | 3.6 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 3.1 ± 0.0 | 3.1 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 404,128.4 ± 5,865.0 | — | 1,066,765.4 | — |
| `cModifyId` | `size=64` | 51,377.3 ± 821.6 | — | 136,293.5 | — |
| `cModifyId` | `size=8` | 8,560.3 ± 54.4 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 209,665.6 ± 2,843.2 | — | 797,979.6 | — |
| `cReadId` | `size=64` | 25,904.8 ± 682.5 | — | 101,336.7 | — |
| `cReadId` | `size=8` | 4,025.9 ± 73.1 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 206,715.2 ± 2,091.8 | — | 797,978.8 | — |
| `cReadStreet` | `size=64` | 25,950.7 ± 692.9 | — | 101,336.7 | — |
| `cReadStreet` | `size=8` | 4,056.8 ± 52.8 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 404,805.1 ± 5,458.8 | — | 1,066,688.8 | — |
| `cReplaceId` | `size=64` | 51,124.0 ± 687.4 | — | 136,245.3 | — |
| `cReplaceId` | `size=8` | 8,540.0 ± 107.7 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 360,276.9 ± 4,600.4 | — | 1,295,056.9 | — |
| `cSumPrices` | `size=64` | 43,624.7 ± 571.1 | — | 161,977.9 | — |
| `cSumPrices` | `size=8` | 6,482.3 ± 69.0 | — | 23,696.1 | — |
| `jMiss` | `size=512` | 181.2 ± 8.4 | — | 0.1 | — |
| `jMiss` | `size=64` | 178.2 ± 2.2 | — | 0.0 | — |
| `jMiss` | `size=8` | 175.5 ± 5.0 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 179.9 ± 3.9 | — | 0.1 | — |
| `jMissStrict` | `size=64` | 179.2 ± 7.6 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 179.4 ± 11.3 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 186.8 ± 7.0 | — | 0.1 | — |
| `jModifyAbsentLenient` | `size=64` | 176.0 ± 1.6 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 175.7 ± 6.1 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 177.1 ± 3.7 | — | 0.1 | — |
| `jModifyAbsentStrict` | `size=64` | 181.2 ± 7.0 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 183.9 ± 10.9 | — | 0.0 | — |
| `jModifyId` | `size=512` | 3,809.5 ± 104.4 | — | 41,921.1 | — |
| `jModifyId` | `size=64` | 496.1 ± 4.0 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 112.6 ± 2.1 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 46.9 ± 0.3 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 46.4 ± 0.9 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 47.1 ± 0.6 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 120,098.1 ± 1,070.5 | — | 132,130.7 | — |
| `jModifyPrices` | `size=64` | 15,131.5 ± 533.3 | — | 16,680.4 | — |
| `jModifyPrices` | `size=8` | 1,978.3 ± 29.0 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 37.6 ± 0.7 | — | 48.0 | — |
| `jReadId` | `size=64` | 37.9 ± 1.0 | — | 48.0 | — |
| `jReadId` | `size=8` | 37.4 ± 0.6 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 198.1 ± 1.5 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 197.8 ± 6.2 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 199.0 ± 4.6 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 3,795.0 ± 143.2 | — | 41,881.1 | — |
| `jReplaceId` | `size=64` | 498.4 ± 16.7 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 109.6 ± 1.7 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 81,492.5 ± 4,098.5 | — | 24,652.6 | — |
| `jSumAbsentStrict` | `size=64` | 10,700.4 ± 520.2 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,430.5 ± 47.5 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 89,642.8 ± 673.2 | — | 51,323.0 | — |
| `jSumPrices` | `size=64` | 11,454.7 ± 559.6 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,475.9 ± 34.7 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 86.5 ± 0.8 | — | 320.0 | — |
| `MapDrillModify` | `-` | 40.8 ± 3.3 | — | 216.0 | — |
| `MapGet` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 63.8 ± 0.9 | — | 216.0 | — |
| `handEnvUse` | `-` | 84.8 ± 0.4 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 34.1 ± 0.7 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 62.7 ± 0.9 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.1 ± 0.0 | 4.7 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 26.8 ± 0.1 | 30.3 ± 1.2 | 152.0 | 176.0 |
| `Replace` | `-` | 3.4 ± 0.1 | 3.4 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 14,240.2 ± 549.9 | — | 43,035.7 | — |
| `Fold_powerEach` | `size=256` | 3,151.9 ± 50.1 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 376.8 ± 3.0 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 85.2 ± 0.7 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 52,389.9 ± 2,382.7 | — | 331,119.7 | — |
| `Modify_multiFocus` | `size=256` | 11,196.8 ± 93.2 | — | 76,128.8 | — |
| `Modify_multiFocus` | `size=32` | 1,352.4 ± 8.1 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 219.0 ± 4.9 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 34,619.3 ± 360.0 | — | 115,177.0 | — |
| `Modify_powerEach` | `size=256` | 8,212.1 ± 102.1 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 921.1 ± 125.9 | — | 3,168.0 | — |
| `Modify_powerEach` | `size=4` | 193.6 ± 4.4 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,346.0 ± 62.8 | — | 65,578.2 | — |
| `naive_listMap` | `size=256` | 2,060.7 ± 26.7 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 250.1 ± 2.4 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 32.8 ± 0.3 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,104.4 ± 60.0 | — | 16,129.1 | — |
| `naive_sumQty` | `size=256` | 725.6 ± 41.4 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 58.2 ± 0.4 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 8.2 ± 0.3 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 32.8 ± 0.4 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 123.4 ± 1.9 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 8.5 ± 0.0 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 30.5 ± 0.2 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.7 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 30.0 ± 0.9 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 7.7 ± 0.2 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 13.9 ± 0.5 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 156.4 ± 1.0 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.0 ± 0.2 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,131.2 ± 16.8 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,078.5 ± 29.3 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.6 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 20.0 ± 0.1 | 21.5 ± 0.2 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 45.2 ± 0.4 | 70.5 ± 0.5 | 136.0 | 304.0 |
| `Modify_6` | `-` | 111.1 ± 1.1 | 125.5 ± 4.7 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 34.8 ± 0.5 | 13.5 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 15.2 ± 0.3 | 16.2 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 18.2 ± 0.2 | — | 64.0 | — |
| `Replace_0` | `-` | 4.5 ± 0.0 | 3.7 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 7.5 ± 0.1 | 7.1 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 8.1 ± 0.3 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 16.4 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 16.5 ± 0.2 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 16.5 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 34,196.6 ± 6,872.5 | — | 92,483.3 | — |
| `ModifyNames` | `size=64` | 3,865.9 ± 147.1 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 545.8 ± 7.7 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 35.6 ± 0.4 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 35.5 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 35.5 ± 0.3 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 113.2 ± 1.2 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 114.5 ± 1.6 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 113.3 ± 1.6 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.7 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.7 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.7 ± 0.3 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 35.2 ± 0.4 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 35.8 ± 1.1 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 36.6 ± 2.2 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 102,934.9 ± 1,354.3 | — | 382,770.4 | — |
| `monocleModifyNames` | `size=64` | 9,347.2 ± 763.3 | — | 39,840.3 | — |
| `monocleModifyNames` | `size=8` | 1,448.5 ± 12.0 | — | 5,416.0 | — |
| `monocleModifyStreet` | `size=512` | 57,292.5 ± 409.7 | — | 169,085.1 | — |
| `monocleModifyStreet` | `size=64` | 6,930.4 ± 776.3 | — | 20,896.2 | — |
| `monocleModifyStreet` | `size=8` | 924.0 ± 4.4 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 36,670.6 ± 368.2 | — | 69,794.5 | — |
| `monocleReadStreet` | `size=64` | 4,687.7 ± 52.7 | — | 8,848.2 | — |
| `monocleReadStreet` | `size=8` | 492.2 ± 10.1 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 71,066.8 ± 485.4 | — | 226,300.3 | — |
| `naiveModifyNames` | `size=64` | 9,039.0 ± 54.4 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 1,110.5 ± 7.0 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 57,232.4 ± 409.5 | — | 169,062.9 | — |
| `naiveModifyStreet` | `size=64` | 7,451.9 ± 57.6 | — | 20,880.3 | — |
| `naiveModifyStreet` | `size=8` | 932.0 ± 9.0 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 36,762.0 ± 428.9 | — | 69,794.2 | — |
| `naiveReadStreet` | `size=64` | 4,692.7 ± 59.8 | — | 8,848.2 | — |
| `naiveReadStreet` | `size=8` | 486.0 ± 5.2 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 255,591.3 ± 4,426.4 | — | 626,488.8 | — |
| `Names` | `size=64` | 31,916.4 ± 779.9 | — | 79,285.9 | — |
| `Names` | `size=8` | 4,335.9 ± 120.5 | — | 10,856.2 | — |
| `Street` | `size=512` | 1,044.0 ± 27.1 | — | 2,721.4 | — |
| `Street` | `size=64` | 1,055.8 ± 24.0 | — | 2,720.2 | — |
| `Street` | `size=8` | 1,067.1 ± 30.4 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 1,013.8 ± 18.4 | — | 2,649.4 | — |
| `StreetCreate` | `size=64` | 988.6 ± 8.4 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 1,015.4 ± 10.1 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 80.6 ± 0.9 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 80.1 ± 3.1 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 75.0 ± 0.4 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 33.3 ± 0.6 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 32.8 ± 0.7 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 32.7 ± 0.9 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,024.8 ± 14.1 | — | 2,689.4 | — |
| `StreetPlace` | `size=64` | 991.6 ± 16.7 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 1,003.4 ± 18.6 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 31.8 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 31.8 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 32.0 ± 0.6 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 35.0 ± 0.3 | — | 104.1 | — |
| `StreetStrictMiss` | `size=64` | 35.1 ± 0.8 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 34.9 ± 0.2 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 48.3 ± 0.5 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 46.2 ± 0.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 45.3 ± 0.3 | — | 232.0 | — |
| `SumPrices` | `size=512` | 9,597.3 ± 138.2 | — | 34,966.2 | — |
| `SumPrices` | `size=64` | 1,056.4 ± 12.3 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 131.8 ± 1.6 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,948.9 ± 50.9 | — | 20,616.8 | — |
| `SumPricesMiss` | `size=64` | 705.7 ± 6.2 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 102.4 ± 0.9 | — | 448.0 | — |
| `directNames` | `size=512` | 246,304.5 ± 6,884.5 | — | 601,824.9 | — |
| `directNames` | `size=64` | 31,325.3 ± 1,495.8 | — | 76,679.3 | — |
| `directNames` | `size=8` | 4,048.9 ± 43.5 | — | 10,616.2 | — |
| `directStreet` | `size=512` | 1,057.3 ± 46.1 | — | 2,729.5 | — |
| `directStreet` | `size=64` | 1,029.9 ± 18.7 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 1,038.9 ± 20.5 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 241,438.3 ± 4,574.8 | — | 610,172.3 | — |
| `hcursorNames` | `size=64` | 30,810.6 ± 958.2 | — | 77,848.1 | — |
| `hcursorNames` | `size=8` | 4,178.7 ± 97.0 | — | 10,688.2 | — |
| `hcursorStreet` | `size=512` | 1,130.8 ± 12.7 | — | 3,038.9 | — |
| `hcursorStreet` | `size=64` | 1,120.3 ± 26.3 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 1,166.6 ± 57.8 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 232,102.5 ± 1,680.3 | — | 1,119,848.1 | — |
| `monocleNames` | `size=64` | 25,237.5 ± 413.0 | — | 131,704.9 | — |
| `monocleNames` | `size=8` | 3,799.0 ± 48.2 | — | 19,339.4 | — |
| `monocleStreet` | `size=512` | 187,604.0 ± 3,158.6 | — | 909,168.4 | — |
| `monocleStreet` | `size=64` | 21,724.9 ± 620.1 | — | 112,401.5 | — |
| `monocleStreet` | `size=8` | 3,326.3 ± 34.7 | — | 16,920.1 | — |
| `naiveNames` | `size=512` | 198,912.0 ± 1,758.9 | — | 963,336.0 | — |
| `naiveNames` | `size=64` | 23,854.5 ± 357.3 | — | 119,776.6 | — |
| `naiveNames` | `size=8` | 3,479.6 ± 28.9 | — | 17,685.5 | — |
| `naiveStreet` | `size=512` | 188,875.9 ± 2,766.9 | — | 909,166.7 | — |
| `naiveStreet` | `size=64` | 22,135.9 ± 301.1 | — | 112,724.5 | — |
| `naiveStreet` | `size=8` | 3,267.1 ± 49.8 | — | 16,912.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 4,035.6 ± 41.1 | — | 42,027.5 | — |
| `ModifyStreet` | `size=64` | 674.9 ± 27.5 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 308.1 ± 4.9 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 200.2 ± 3.9 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 199.3 ± 3.8 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 196.0 ± 4.2 | — | 128.0 | — |
| `SumPrices` | `size=512` | 87,893.5 ± 3,729.3 | — | 51,378.3 | — |
| `SumPrices` | `size=64` | 11,121.2 ± 264.8 | — | 6,537.1 | — |
| `SumPrices` | `size=8` | 1,499.8 ± 28.3 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 163,481.7 ± 1,087.6 | — | 333,535.3 | — |
| `monocleModifyStreet` | `size=64` | 19,880.6 ± 269.8 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,021.0 ± 33.5 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 96,814.6 ± 2,291.0 | — | 193,234.9 | — |
| `monocleReadStreet` | `size=64` | 11,878.4 ± 136.0 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,768.5 ± 17.6 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 424,478.8 ± 5,052.6 | — | 1,178,446.4 | — |
| `monocleSumPrices` | `size=64` | 15,927.0 ± 163.7 | — | 46,316.3 | — |
| `monocleSumPrices` | `size=8` | 2,408.9 ± 54.3 | — | 6,448.1 | — |
| `naiveModifyStreet` | `size=512` | 164,800.8 ± 1,812.1 | — | 333,536.4 | — |
| `naiveModifyStreet` | `size=64` | 19,824.5 ± 187.0 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,062.0 ± 55.9 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 95,567.8 ± 1,105.1 | — | 193,233.8 | — |
| `naiveReadStreet` | `size=64` | 11,895.2 ± 151.0 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,779.4 ± 29.2 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 100,555.1 ± 1,579.0 | — | 230,126.1 | — |
| `naiveSumPrices` | `size=64` | 12,467.2 ± 145.1 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,865.9 ± 25.9 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 36,464.1 ± 355.9 | — | 792.8 | — |
| `nativeReadStreet` | `size=64` | 5,171.0 ± 170.1 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 975.2 ± 9.9 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 74,486.7 ± 982.5 | — | 147,839.9 | — |
| `nativeSumPrices` | `size=64` | 9,312.7 ± 171.5 | — | 18,737.1 | — |
| `nativeSumPrices` | `size=8` | 1,387.6 ± 12.9 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,566.1 ± 21.2 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 289.7 ± 3.7 | — | 568.0 | — |
| `EachModify` | `size=8` | 46.4 ± 0.7 | — | 120.0 | — |
| `handMap` | `size=512` | 1,830.4 ± 12.1 | — | 8,248.0 | — |
| `handMap` | `size=64` | 200.3 ± 1.6 | — | 296.0 | — |
| `handMap` | `size=8` | 23.2 ± 0.2 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 110,027.2 ± 1,503.3 | — | 491,612.1 | — |
| `EverywhereVarName` | `n=512` | 15,118.2 ± 295.0 | — | 61,449.5 | — |
| `EverywhereVarName` | `n=64` | 1,674.2 ± 17.5 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 137,064.9 ± 794.6 | — | 568,099.8 | — |
| `EverywhereVarNameGeneric` | `n=512` | 20,400.0 ± 199.7 | — | 76,482.1 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,111.6 ± 9.7 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 96,902.0 ± 1,013.4 | — | 409,790.5 | — |
| `TransformCDeep` | `n=512` | 8,570.1 ± 105.7 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 1,011.6 ± 8.2 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 102,970.8 ± 786.0 | — | 458,778.9 | — |
| `TransformCExpr` | `n=512` | 12,698.5 ± 84.1 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,554.3 ± 7.1 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 97,093.8 ± 653.7 | — | 397,630.7 | — |
| `TransformDeep` | `n=512` | 7,833.6 ± 83.2 | — | 20,520.8 | — |
| `TransformDeep` | `n=64` | 714.4 ± 5.2 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 87,810.6 ± 806.1 | 162,279.0 ± 1,223.9 | 360,511.9 | 753,734.1 |
| `TransformExpr` | `n=512` | 11,411.7 ± 86.3 | 15,317.3 ± 90.9 | 45,057.2 | 69,585.6 |
| `TransformExpr` | `n=64` | 1,356.3 ± 12.4 | 2,491.0 ± 26.8 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 162,216.4 ± 1,198.4 | — | 801,174.1 | — |
| `TransformMDeep` | `n=512` | 18,264.8 ± 210.6 | — | 84,209.9 | — |
| `TransformMDeep` | `n=64` | 1,796.1 ± 20.3 | — | 7,160.0 | — |
| `TransformMExpr` | `n=4096` | 151,921.2 ± 969.0 | 171,121.2 ± 4,402.5 | 638,470.6 | 805,732.5 |
| `TransformMExpr` | `n=512` | 20,665.8 ± 140.3 | 25,130.2 ± 340.6 | 89,602.1 | 104,658.6 |
| `TransformMExpr` | `n=64` | 2,292.0 ± 61.2 | 2,975.0 ± 326.1 | 9,248.0 | 12,136.1 |
| `UniverseDeep` | `n=4096` | 87,499.7 ± 650.4 | — | 360,687.7 | — |
| `UniverseDeep` | `n=512` | 10,684.2 ± 74.0 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,714.6 ± 14.0 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 77,822.7 ± 2,381.7 | 2,862,719.6 ± 175,380.4 | 295,032.6 | 4,687,760.0 |
| `UniverseExpr` | `n=512` | 11,194.1 ± 201.2 | 208,684.6 ± 2,610.3 | 36,929.1 | 475,013.3 |
| `UniverseExpr` | `n=64` | 1,255.1 ± 8.6 | 18,223.1 ± 652.0 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 197,976.7 ± 2,054.9 | 3,176,448.7 ± 114,476.6 | 393,400.1 | 6,489,851.3 |
| `UniverseJson` | `n=512` | 22,911.5 ± 179.3 | 240,949.4 ± 7,536.5 | 49,194.3 | 699,920.7 |
| `UniverseJson` | `n=64` | 2,934.1 ± 86.5 | 22,365.4 ± 766.8 | 6,152.1 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 42,122.1 ± 225.6 | — | 163,886.7 | — |
| `visitorTransformDeep` | `n=512` | 4,893.5 ± 35.6 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 428.6 ± 3.6 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 63,340.1 ± 1,197.6 | — | 360,470.1 | — |
| `visitorTransformExpr` | `n=512` | 7,546.1 ± 55.2 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 977.4 ± 7.0 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 66,545.4 ± 10,566.4 | — | 338,693.8 | — |
| `visitorTransformMDeep` | `n=512` | 6,236.9 ± 34.2 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 579.1 ± 8.3 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 87,178.2 ± 1,074.4 | — | 447,863.5 | — |
| `visitorTransformMExpr` | `n=512` | 10,121.7 ± 79.1 | — | 50,489.0 | — |
| `visitorTransformMExpr` | `n=64` | 1,326.0 ± 11.5 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 54,786.0 ± 464.9 | — | 196,703.9 | — |
| `visitorUniverseDeep` | `n=512` | 6,517.6 ± 64.3 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 745.6 ± 6.4 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,717.6 ± 355.3 | — | 196,654.4 | — |
| `visitorUniverseExpr` | `n=512` | 6,547.6 ± 40.0 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 797.9 ± 2.7 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 101,715.4 ± 1,201.1 | — | 196,706.0 | — |
| `visitorUniverseJson` | `n=512` | 9,193.6 ± 77.9 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,344.4 ± 9.1 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.8 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.5 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 85.9 ± 1.7 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 14.9 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 402.2 ± 9.4 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.0 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,162.4 ± 100.8 | — | 41,413.7 | — |
| `Modify_powerEach` | `size=16` | 258.1 ± 3.6 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 3,020.7 ± 31.9 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 123.9 ± 1.2 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 51,511.1 ± 1,765.8 | — | 164,371.9 | — |
| `Modify_powerEach` | `size=64` | 768.2 ± 11.8 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 60,004.9 ± 1,186.0 | — | 279,432.9 | — |
| `monocle_powerEach` | `size=16` | 603.9 ± 4.6 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 22,094.2 ± 491.1 | — | 107,339.7 | — |
| `monocle_powerEach` | `size=4` | 219.0 ± 9.0 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 180,808.5 ± 4,179.3 | — | 967,846.4 | — |
| `monocle_powerEach` | `size=64` | 2,150.0 ± 10.2 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 6,711.7 ± 27.6 | — | 28,731.1 | — |
| `naive_powerEach` | `size=16` | 101.3 ± 1.1 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,612.3 ± 6.9 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 25.0 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 26,866.7 ± 163.4 | — | 114,787.9 | — |
| `naive_powerEach` | `size=64` | 396.0 ± 2.7 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 72,694.3 ± 1,279.2 | — | 210,521.7 | — |
| `Modify_nested` | `size=16` | 1,446.0 ± 19.0 | — | 4,744.1 | — |
| `Modify_nested` | `size=256` | 17,971.3 ± 423.0 | — | 53,675.2 | — |
| `Modify_nested` | `size=4` | 694.9 ± 6.1 | — | 2,240.0 | — |
| `Modify_nested` | `size=64` | 4,600.5 ± 68.9 | — | 14,693.9 | — |
| `monocle_nested` | `size=1024` | 249,454.2 ± 3,294.6 | — | 1,118,854.1 | — |
| `monocle_nested` | `size=16` | 2,614.5 ± 29.8 | — | 15,696.1 | — |
| `monocle_nested` | `size=256` | 92,063.2 ± 785.9 | — | 430,208.8 | — |
| `monocle_nested` | `size=4` | 1,369.2 ± 115.6 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 8,988.1 ± 134.5 | — | 58,833.8 | — |
| `naive_nested` | `size=1024` | 21,701.5 ± 247.2 | — | 115,071.7 | — |
| `naive_nested` | `size=16` | 364.8 ± 3.0 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,253.6 ± 65.0 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 126.1 ± 2.6 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,322.1 ± 10.2 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,366.7 ± 52.7 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 23,933.0 ± 808.7 | — | 104,683.0 | — |
| `Modify_sparse` | `size=32` | 345.3 ± 3.1 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,695.7 ± 38.9 | — | 24,785.6 | — |
| `Modify_sparse` | `size=8` | 119.0 ± 1.3 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,894.2 ± 49.1 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 105,815.3 ± 739.8 | — | 523,146.2 | — |
| `monocle_sparse` | `size=32` | 1,060.7 ± 22.2 | — | 7,032.0 | — |
| `monocle_sparse` | `size=512` | 32,885.1 ± 321.5 | — | 166,685.6 | — |
| `monocle_sparse` | `size=8` | 338.2 ± 3.7 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 286.9 ± 2.8 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,995.5 ± 46.3 | — | 24,612.3 | — |
| `naive_sparse` | `size=32` | 73.9 ± 0.3 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,170.0 ± 11.4 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 25.0 ± 0.2 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.3 ± 0.0 | 2.4 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.3 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.4 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 19.4 ± 0.2 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 33.9 ± 0.2 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.3 ± 0.1 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.8 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 11.1 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 86,763.4 ± 1,176.6 | — | 458,656.6 | — |
| `Cata` | `-` | 59,292.6 ± 378.7 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 36,298.9 ± 261.8 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 22,516.7 ± 178.3 | — | 0.2 | — |
| `DerivedPara` | `-` | 66,044.9 ± 551.6 | — | 361,408.5 | — |
| `FusedAna` | `-` | 20,550.1 ± 435.3 | — | 163,816.1 | — |
| `FusedCata` | `-` | 14,768.1 ± 162.6 | — | 0.1 | — |
| `FusedHylo` | `-` | 10,804.3 ± 180.4 | — | 0.1 | — |
| `Hylo` | `-` | 91,072.8 ± 734.3 | — | 295,848.6 | — |
| `TypedAna` | `-` | 64,256.8 ± 1,410.1 | — | 327,656.5 | — |
| `TypedAnaMEval` | `-` | 333,106.4 ± 4,440.0 | — | 820,522.4 | — |
| `TypedAnaMId` | `-` | 232,447.0 ± 3,479.7 | — | 328,785.6 | — |
| `TypedAnaMOption` | `-` | 231,979.1 ± 4,536.1 | — | 328,801.6 | — |
| `TypedApo` | `-` | 97,603.5 ± 734.0 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 605,068.1 ± 7,203.4 | — | 2,131,084.4 | — |
| `TypedApoMId` | `-` | 270,579.1 ± 7,223.6 | — | 590,897.9 | — |
| `TypedApoMOption` | `-` | 268,189.0 ± 2,674.2 | — | 590,913.9 | — |
| `TypedCata` | `-` | 54,875.7 ± 530.4 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 322,246.4 ± 9,801.9 | — | 625,130.3 | — |
| `TypedCataMId` | `-` | 234,662.9 ± 2,215.8 | — | 165,977.7 | — |
| `TypedCataMOption` | `-` | 237,297.2 ± 5,313.1 | — | 166,009.7 | — |
| `TypedElgot` | `-` | 55,157.2 ± 505.1 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 380,866.1 ± 1,723.7 | — | 919,794.7 | — |
| `TypedElgotMId` | `-` | 267,046.4 ± 1,772.9 | — | 231,497.9 | — |
| `TypedElgotMOption` | `-` | 253,477.3 ± 8,886.3 | — | 231,513.8 | — |
| `TypedFutu` | `-` | 97,668.9 ± 451.6 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 358,251.2 ± 1,753.8 | — | 951,578.5 | — |
| `TypedFutuMId` | `-` | 257,204.9 ± 2,311.3 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 250,455.0 ± 2,937.0 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 72,503.4 ± 402.8 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 523,859.3 ± 2,985.1 | — | 2,099,499.8 | — |
| `TypedHistoMId` | `-` | 267,129.2 ± 1,854.7 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 279,876.7 ± 7,298.4 | — | 460,874.0 | — |
| `TypedHylo` | `-` | 36,135.5 ± 798.5 | — | 98,284.5 | — |
| `TypedHyloMEval` | `-` | 439,075.8 ± 6,286.8 | — | 1,083,651.1 | — |
| `TypedHyloMId` | `-` | 289,281.4 ± 11,011.7 | — | 165,978.0 | — |
| `TypedHyloMOption` | `-` | 281,904.4 ± 4,762.9 | — | 165,994.0 | — |
| `TypedMutu` | `-` | 83,651.9 ± 475.9 | — | 362,440.6 | — |
| `TypedPara` | `-` | 75,605.0 ± 930.2 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 520,337.3 ± 6,983.2 | — | 2,001,219.8 | — |
| `TypedParaMId` | `-` | 255,513.2 ± 4,550.8 | — | 362,561.8 | — |
| `TypedParaMOption` | `-` | 258,109.5 ± 10,383.9 | — | 362,593.8 | — |
| `TypedZygo` | `-` | 105,292.1 ± 1,097.7 | — | 526,256.7 | — |
| `drosteAna` | `-` | 46,543.2 ± 1,215.0 | — | 327,632.3 | — |
| `drosteCata` | `-` | 37,969.0 ± 203.9 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 64,221.8 ± 811.6 | — | 328,640.5 | — |
| `handAna` | `-` | 20,650.9 ± 252.6 | — | 163,816.1 | — |
| `handCata` | `-` | 12,641.5 ± 115.8 | — | 0.1 | — |
| `handHylo` | `-` | 9,996.7 ± 649.0 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 21,270.2 ± 176.0 | — | 163,816.1 | — |
| `anaFused` | `shape=spine` | 109,874.3 ± 763.1 | — | 510,227.6 | — |
| `anaFusedValue` | `shape=balanced` | 40,716.0 ± 424.6 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 113,639.5 ± 378.9 | — | 538,882.7 | — |
| `anaGeneric` | `shape=balanced` | 44,872.0 ± 2,065.5 | — | 327,632.3 | — |
| `anaGeneric` | `shape=spine` | 143,539.9 ± 8,655.3 | — | 538,881.0 | — |
| `anaHand` | `shape=balanced` | 21,195.7 ± 282.3 | — | 163,816.1 | — |
| `anaHand` | `shape=spine` | 26,415.7 ± 489.7 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 63,356.0 ± 1,128.6 | — | 327,656.5 | — |
| `anaHandBasis` | `shape=spine` | 187,229.2 ± 1,735.7 | — | 739,625.3 | — |
| `anaUntyped` | `shape=balanced` | 88,576.7 ± 639.5 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 124,010.5 ± 833.6 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 14,879.4 ± 229.7 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 82,326.1 ± 2,351.0 | — | 147,672.9 | — |
| `cataFusedValue` | `shape=balanced` | 23,007.5 ± 399.1 | — | 0.2 | — |
| `cataFusedValue` | `shape=spine` | 101,384.7 ± 1,011.3 | — | 155,861.2 | — |
| `cataGeneric` | `shape=balanced` | 41,619.1 ± 412.2 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 130,062.1 ± 2,444.0 | — | 375,040.9 | — |
| `cataHand` | `shape=balanced` | 12,683.9 ± 91.4 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 19,612.5 ± 113.8 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 54,435.0 ± 434.7 | — | 164,848.4 | — |
| `cataHandBasis` | `shape=spine` | 170,356.7 ± 897.3 | — | 575,801.2 | — |
| `cataUntyped` | `shape=balanced` | 59,531.2 ± 618.4 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 111,282.6 ± 2,057.3 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 12,364.5 ± 283.8 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 98,717.2 ± 1,454.2 | — | 346,378.6 | — |
| `hyloFusedValue` | `shape=balanced` | 40,347.9 ± 441.0 | — | 98,286.0 | — |
| `hyloFusedValue` | `shape=spine` | 124,989.9 ± 486.8 | — | 375,024.9 | — |
| `hyloGeneric` | `shape=balanced` | 62,923.0 ± 328.7 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 159,045.6 ± 1,071.7 | — | 536,841.1 | — |
| `hyloHand` | `shape=balanced` | 11,217.1 ± 82.7 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 12,500.6 ± 128.6 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 92,092.0 ± 953.2 | — | 295,848.7 | — |
| `hyloUntyped` | `shape=spine` | 140,612.5 ± 2,028.0 | — | 741,729.0 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.5 ± 0.1 | 2.4 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 11.4 ± 0.3 | 28.2 ± 0.2 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.6 ± 0.1 | 64.2 ± 0.7 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.4 ± 0.0 | 3.4 ± 0.2 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 4,996.6 ± 132.3 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 533.5 ± 3.4 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 49.3 ± 0.6 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,892.6 ± 39.2 | 31,276.5 ± 280.4 | 12,312.3 | 162,565.0 |
| `FoldPrices` | `size=64` | 156.2 ± 2.1 | 2,080.0 ± 18.8 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 25.6 ± 0.1 | 324.3 ± 1.3 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,325.0 ± 206.3 | 33,362.6 ± 328.9 | 36,897.2 | 176,891.0 |
| `Modify` | `size=64` | 843.3 ± 4.5 | 1,793.8 ± 20.5 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 95.0 ± 1.1 | 283.9 ± 2.2 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 11.6 ± 0.5 | — | 0.0 | — |
| `DrillModify` | `-` | 92.7 ± 0.9 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.2 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 63.5 ± 0.4 | — | 400.0 | — |
| `handDrillGet` | `-` | 14.0 ± 0.2 | — | 120.0 | — |
| `handDrillModify` | `-` | 88.1 ± 0.8 | — | 592.0 | — |
| `handServiceGet` | `-` | 13.9 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 77.2 ± 3.6 | — | 520.0 | — |

