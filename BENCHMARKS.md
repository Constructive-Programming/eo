# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `c79b0a7510ec16157b320fc646b50b0571ada924` · date: `2026-12-19` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.1 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 14.6 ± 0.2 | 10.0 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 30.0 ± 3.8 | 23.5 ± 0.6 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.1 ± 0.2 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 157.8 ± 1.9 | — | 720.0 | — |
| `ModifyCountry` | `-` | 330.4 ± 27.5 | — | 957.3 | — |
| `ModifyPartner` | `-` | 399.2 ± 22.7 | — | 989.3 | — |
| `ReadCountry` | `-` | 175.4 ± 2.8 | — | 520.0 | — |
| `ReadPartner` | `-` | 211.6 ± 4.0 | — | 485.3 | — |
| `SliceGraftPayload` | `-` | 312.4 ± 9.7 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,575.2 ± 26.2 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,605.4 ± 22.1 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,841.1 ± 73.5 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,638.8 ± 26.9 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,641.1 ± 15.5 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 947.2 ± 12.9 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 597.8 ± 13.8 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 403.3 ± 8.1 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 429.9 ± 5.0 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,307.9 ± 11.5 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,294.9 ± 13.8 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 3.5 ± 0.1 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 56.8 ± 0.5 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 609.3 ± 25.3 | — | 568.0 | — |
| `handwritten_stream` | `-` | 159.3 ± 1.5 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 598.9 ± 6.3 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,918.1 ± 21.5 | — | 4,712.0 | — |
| `ClickToJson` | `-` | 2,075.3 ± 36.6 | — | 3,568.0 | — |
| `WideToAvro` | `-` | 889.0 ± 15.5 | — | 2,040.0 | — |
| `WideToJson` | `-` | 623.5 ± 12.2 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,324.9 ± 11.7 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,302.4 ± 56.5 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 937.5 ± 7.0 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,805.5 ± 9.6 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 361.3 ± 9.4 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 330.9 ± 30.5 | — | 813.4 | — |
| `circeStrictFull` | `-` | 367.7 ± 6.7 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.2 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 733.9 ± 7.4 | — | 2,712.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,157.6 ± 16.3 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 328.7 ± 5.4 | — | 640.0 | — |
| `jsoniterStrictFull` | `-` | 1,163.5 ± 19.6 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 471.9 ± 14.5 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 705.1 ± 15.1 | — | 984.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 193.7 ± 1.8 | — | 832.0 | — |
| `decode_native` | `-` | 19.4 ± 0.3 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 186.6 ± 2.9 | — | 832.0 | — |
| `encode_bridged` | `-` | 247.3 ± 8.3 | — | 1,240.0 | — |
| `encode_native` | `-` | 12.9 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 251.8 ± 4.7 | — | 1,245.3 | — |
| `fieldGet_bridged` | `-` | 106.6 ± 3.9 | — | 442.7 | — |
| `fieldGet_native` | `-` | 102.7 ± 1.6 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 393.3 ± 8.6 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 176.9 ± 9.1 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.7 ± 0.2 | — | 72.0 | — |
| `FirstModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.2 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 22.1 ± 0.0 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.1 ± 0.2 | — | 0.0 | — |
| `foldMapDirect` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.5 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 27.0 ± 0.2 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.1 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.1 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.3 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.3 ± 0.2 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 14.9 ± 0.2 | — | 56.0 | — |
| `modifyFDirect` | `-` | 8.0 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 119.7 ± 2.5 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 122.6 ± 2.3 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 117.9 ± 1.5 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 124.8 ± 2.7 | — | 472.0 | — |
| `modifyFExt` | `-` | 15.0 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.4 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 29.6 ± 0.3 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 29.9 ± 0.3 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 25.3 ± 1.8 | — | 160.0 | — |
| `GetterRead` | `-` | 13.5 ± 0.1 | — | 48.0 | — |
| `Patch` | `-` | 6.4 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 15.9 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 20.8 ± 0.2 | — | 160.0 | — |
| `TransformFocus` | `-` | 839.9 ± 28.1 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,132.9 ± 14.3 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 897.0 ± 6.1 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.5 ± 0.3 | — | 48.0 | — |
| `TransformImage` | `-` | 22.6 ± 0.2 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 22.8 ± 0.1 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 36.4 ± 0.4 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.3 ± 0.2 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.6 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.5 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.9 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 19.3 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 805.1 ± 3.6 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 955.1 ± 9.4 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,427.9 ± 115.3 | — | 10,578.7 | — |
| `chimneyTransformFocusWrite` | `-` | 4.3 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.5 ± 0.3 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 19.6 ± 6.7 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 18.6 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.3 ± 0.2 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.2 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 413.0 ± 4.2 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 386.8 ± 4.7 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 265.3 ± 1.9 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.7 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 18.7 ± 0.5 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 5.6 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 523.5 ± 10.1 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 540.9 ± 11.9 | — | 744.0 | — |
| `encode_hand` | `-` | 139.8 ± 1.1 | — | 768.0 | — |
| `encode_positional` | `-` | 6,367.9 ± 59.7 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 7,762.8 ± 59.3 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 5.5 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 21.4 ± 0.1 | — | 184.0 | — |
| `buildLens6` | `-` | 38.5 ± 0.3 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 25.7 ± 0.1 | — | 240.0 | — |
| `condHand` | `-` | 1,088.9 ± 24.0 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,115.2 ± 23.9 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,120.9 ± 19.4 | — | 2,872.0 | — |
| `condOptHand` | `-` | 4.6 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 8.7 ± 0.3 | — | 40.0 | — |
| `condOptLifted` | `-` | 9.8 ± 0.2 | — | 40.0 | — |
| `condPrism` | `-` | 1,069.5 ± 21.5 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,105.0 ± 10.4 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 22.6 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.7 ± 0.4 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.0 ± 0.2 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.0 ± 0.6 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.4 ± 0.2 | — | 40.0 | — |
| `reuseLens3` | `-` | 45.5 ± 0.5 | — | 72.0 | — |
| `reuseLens6` | `-` | 125.7 ± 5.6 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 55.5 ± 17.2 | — | 136.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 6.0 ± 0.0 | — | 72.0 | — |
| `copyThreeFields` | `-` | 2.6 ± 0.0 | — | 32.0 | — |
| `copyTwoFields` | `-` | 2.7 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 31.2 ± 0.3 | — | 168.0 | — |
| `editNested` | `-` | 8.1 ± 0.1 | — | 72.0 | — |
| `editPick` | `-` | 4.2 ± 0.0 | — | 48.0 | — |
| `editThreeFields` | `-` | 2.6 ± 0.0 | — | 32.0 | — |
| `editTwoFields` | `-` | 2.8 ± 0.0 | — | 32.0 | — |
| `editWhen` | `-` | 7.9 ± 0.1 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 4.0 ± 0.0 | — | 32.0 | — |
| `handEach` | `-` | 30.5 ± 0.2 | — | 168.0 | — |
| `handPick` | `-` | 4.0 ± 0.0 | — | 48.0 | — |
| `handWhen` | `-` | 4.5 ± 0.0 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 3.7 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 6.1 ± 0.0 | — | 72.0 | — |
| `twoLenses` | `-` | 35.3 ± 0.2 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,234.1 ± 6.6 | 1,233.4 ± 9.0 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 156.3 ± 0.6 | 155.7 ± 0.7 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 21.5 ± 0.1 | 21.0 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,148.6 ± 38.4 | 2,142.7 ± 23.4 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 154.7 ± 0.9 | 155.4 ± 1.4 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 25.4 ± 0.1 | 26.1 ± 0.2 | 216.0 | 216.0 |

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
| `rawPairLensModify` | `-` | 2.8 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.2 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 16.3 ± 0.1 | 8.7 ± 0.7 | 0.0 | 0.0 |
| `Get_6` | `-` | 34.6 ± 4.6 | 27.0 ± 2.0 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 349,673.3 ± 3,557.3 | — | 1,263,202.5 | — |
| `Eval` | `size=small` | 6,409.7 ± 41.3 | — | 24,136.0 | — |
| `StateTEither` | `size=large` | 454,084.4 ± 4,558.4 | — | 2,005,141.9 | — |
| `StateTEither` | `size=small` | 8,779.9 ± 528.9 | — | 37,226.7 | — |
| `StateTEitherPerCall` | `size=large` | 460,677.7 ± 5,274.7 | — | 1,996,848.2 | — |
| `StateTEitherPerCall` | `size=small` | 8,292.9 ± 172.5 | — | 36,381.4 | — |
| `StateTEitherTEval` | `size=large` | 856,311.2 ± 12,652.6 | — | 3,328,412.9 | — |
| `StateTEitherTEval` | `size=small` | 16,509.9 ± 115.6 | — | 66,909.4 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 836,600.9 ± 10,299.0 | — | 3,329,254.5 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 16,903.5 ± 237.8 | — | 67,192.6 | — |
| `handWritten` | `size=large` | 142,803.3 ± 1,908.6 | — | 709,617.0 | — |
| `handWritten` | `size=small` | 2,519.8 ± 25.2 | — | 13,664.0 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.5 ± 0.0 | 3.6 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 3.0 ± 0.0 | 3.2 ± 0.1 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 409,039.4 ± 9,381.1 | — | 1,066,767.8 | — |
| `cModifyId` | `size=64` | 50,974.5 ± 592.3 | — | 136,293.3 | — |
| `cModifyId` | `size=8` | 8,788.1 ± 471.9 | — | 20,952.1 | — |
| `cReadId` | `size=512` | 212,304.3 ± 7,074.9 | — | 797,980.4 | — |
| `cReadId` | `size=64` | 25,493.1 ± 349.5 | — | 101,336.7 | — |
| `cReadId` | `size=8` | 4,075.5 ± 138.8 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 214,627.4 ± 12,568.2 | — | 797,981.0 | — |
| `cReadStreet` | `size=64` | 25,796.0 ± 460.6 | — | 101,336.7 | — |
| `cReadStreet` | `size=8` | 4,082.2 ± 59.8 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 403,415.3 ± 6,627.9 | — | 1,066,705.2 | — |
| `cReplaceId` | `size=64` | 51,359.7 ± 780.3 | — | 136,237.7 | — |
| `cReplaceId` | `size=8` | 8,616.3 ± 167.9 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 374,033.8 ± 6,703.0 | — | 1,295,062.7 | — |
| `cSumPrices` | `size=64` | 43,754.9 ± 492.8 | — | 161,948.1 | — |
| `cSumPrices` | `size=8` | 6,551.7 ± 86.9 | — | 23,696.1 | — |
| `jMiss` | `size=512` | 184.0 ± 7.5 | — | 0.1 | — |
| `jMiss` | `size=64` | 179.9 ± 8.2 | — | 0.0 | — |
| `jMiss` | `size=8` | 179.3 ± 7.2 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 182.9 ± 10.0 | — | 0.1 | — |
| `jMissStrict` | `size=64` | 186.5 ± 5.9 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 184.8 ± 7.5 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 189.9 ± 1.8 | — | 0.1 | — |
| `jModifyAbsentLenient` | `size=64` | 185.6 ± 8.4 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 188.7 ± 11.9 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 183.7 ± 6.9 | — | 0.1 | — |
| `jModifyAbsentStrict` | `size=64` | 180.9 ± 6.2 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 184.9 ± 6.7 | — | 0.0 | — |
| `jModifyId` | `size=512` | 3,686.2 ± 18.2 | — | 41,913.0 | — |
| `jModifyId` | `size=64` | 478.8 ± 6.2 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 111.4 ± 1.1 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 46.9 ± 0.8 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 46.8 ± 0.7 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 46.9 ± 0.6 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 124,067.0 ± 4,611.3 | — | 132,147.7 | — |
| `jModifyPrices` | `size=64` | 14,994.0 ± 288.1 | — | 16,680.4 | — |
| `jModifyPrices` | `size=8` | 1,980.5 ± 18.8 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 38.2 ± 0.3 | — | 48.0 | — |
| `jReadId` | `size=64` | 38.6 ± 0.9 | — | 48.0 | — |
| `jReadId` | `size=8` | 38.0 ± 0.7 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 199.9 ± 4.7 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 193.8 ± 2.1 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 197.4 ± 2.9 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 3,643.0 ± 25.5 | — | 41,889.0 | — |
| `jReplaceId` | `size=64` | 451.8 ± 4.2 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 115.2 ± 4.4 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 81,747.8 ± 3,219.9 | — | 24,652.6 | — |
| `jSumAbsentStrict` | `size=64` | 10,479.1 ± 338.3 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,450.8 ± 74.7 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 87,579.1 ± 2,101.3 | — | 51,324.3 | — |
| `jSumPrices` | `size=64` | 11,134.5 ± 274.2 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,491.2 ± 18.6 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 85.7 ± 1.5 | — | 320.0 | — |
| `MapDrillModify` | `-` | 38.9 ± 0.5 | — | 216.0 | — |
| `MapGet` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 63.9 ± 1.0 | — | 216.0 | — |
| `handEnvUse` | `-` | 84.9 ± 0.9 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 33.7 ± 0.2 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 61.4 ± 0.5 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.1 ± 0.0 | 4.7 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 27.1 ± 0.3 | 29.5 ± 0.3 | 152.0 | 176.0 |
| `Replace` | `-` | 3.4 ± 0.1 | 3.3 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 14,180.1 ± 562.5 | — | 43,035.7 | — |
| `Fold_powerEach` | `size=256` | 3,171.2 ± 66.1 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 376.5 ± 4.2 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 85.0 ± 0.9 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 51,831.6 ± 2,060.1 | — | 331,137.3 | — |
| `Modify_multiFocus` | `size=256` | 11,435.9 ± 271.8 | — | 76,112.8 | — |
| `Modify_multiFocus` | `size=32` | 1,405.8 ± 47.7 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 394.1 ± 269.8 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 34,836.3 ± 648.9 | — | 115,177.0 | — |
| `Modify_powerEach` | `size=256` | 8,164.2 ± 62.8 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 1,010.4 ± 14.9 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 196.2 ± 5.5 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,298.5 ± 54.5 | — | 65,578.2 | — |
| `naive_listMap` | `size=256` | 2,049.5 ± 14.4 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 248.7 ± 1.8 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 32.8 ± 0.3 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,147.8 ± 51.2 | — | 16,129.1 | — |
| `naive_sumQty` | `size=256` | 715.1 ± 44.7 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 58.0 ± 0.3 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 8.1 ± 0.2 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 32.4 ± 0.5 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 122.3 ± 1.1 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 8.7 ± 0.0 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 30.4 ± 0.2 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 29.6 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 7.5 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 14.0 ± 0.2 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 155.8 ± 0.4 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 40.3 ± 7.0 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,119.2 ± 20.7 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,070.5 ± 19.2 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.6 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 20.0 ± 0.1 | 21.5 ± 0.2 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 44.9 ± 0.3 | 70.6 ± 0.8 | 136.0 | 304.0 |
| `Modify_6` | `-` | 121.2 ± 40.1 | 125.6 ± 5.1 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 34.5 ± 0.2 | 13.4 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 14.5 ± 0.9 | 16.0 ± 0.2 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 18.2 ± 0.3 | — | 64.0 | — |
| `Replace_0` | `-` | 4.5 ± 0.0 | 3.6 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 7.5 ± 0.1 | 7.0 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 7.8 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 16.4 ± 0.2 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 16.5 ± 0.2 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 16.4 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 34,213.1 ± 6,873.0 | — | 92,483.4 | — |
| `ModifyNames` | `size=64` | 3,860.1 ± 164.0 | — | 11,850.8 | — |
| `ModifyNames` | `size=8` | 530.5 ± 18.9 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 35.7 ± 0.4 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 35.5 ± 0.3 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 35.7 ± 0.6 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 114.3 ± 2.5 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 115.4 ± 2.9 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 113.6 ± 1.2 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.6 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.4 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.4 ± 0.1 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 35.2 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 35.1 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 35.3 ± 0.3 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 99,509.5 ± 5,780.4 | — | 382,763.9 | — |
| `monocleModifyNames` | `size=64` | 9,404.1 ± 802.7 | — | 39,840.3 | — |
| `monocleModifyNames` | `size=8` | 1,423.2 ± 30.4 | — | 5,405.3 | — |
| `monocleModifyStreet` | `size=512` | 57,330.2 ± 340.7 | — | 169,081.5 | — |
| `monocleModifyStreet` | `size=64` | 5,937.7 ± 66.3 | — | 20,880.2 | — |
| `monocleModifyStreet` | `size=8` | 923.1 ± 13.0 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 36,483.0 ± 258.2 | — | 69,794.4 | — |
| `monocleReadStreet` | `size=64` | 4,683.0 ± 44.6 | — | 8,848.2 | — |
| `monocleReadStreet` | `size=8` | 487.4 ± 8.9 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 71,927.4 ± 835.2 | — | 226,300.5 | — |
| `naiveModifyNames` | `size=64` | 9,100.2 ± 74.7 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 1,097.5 ± 13.3 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 57,359.1 ± 238.4 | — | 169,062.9 | — |
| `naiveModifyStreet` | `size=64` | 7,405.9 ± 31.1 | — | 20,880.3 | — |
| `naiveModifyStreet` | `size=8` | 931.4 ± 6.7 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 36,972.1 ± 425.0 | — | 69,794.3 | — |
| `naiveReadStreet` | `size=64` | 4,706.0 ± 50.5 | — | 8,848.2 | — |
| `naiveReadStreet` | `size=8` | 481.9 ± 3.3 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 254,169.3 ± 7,501.4 | — | 618,276.8 | — |
| `Names` | `size=64` | 31,298.9 ± 381.5 | — | 78,245.7 | — |
| `Names` | `size=8` | 4,306.2 ± 151.5 | — | 10,784.2 | — |
| `Street` | `size=512` | 1,036.2 ± 12.1 | — | 2,721.4 | — |
| `Street` | `size=64` | 1,069.0 ± 35.1 | — | 2,720.2 | — |
| `Street` | `size=8` | 1,076.6 ± 11.0 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 1,018.5 ± 15.7 | — | 2,649.4 | — |
| `StreetCreate` | `size=64` | 1,013.0 ± 26.4 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 1,017.9 ± 9.6 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 80.7 ± 0.9 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 78.5 ± 1.1 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 74.6 ± 0.5 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 33.0 ± 1.2 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 33.0 ± 0.3 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 32.5 ± 0.6 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,031.1 ± 23.5 | — | 2,689.4 | — |
| `StreetPlace` | `size=64` | 1,009.0 ± 12.7 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 1,014.7 ± 24.8 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 31.8 ± 0.6 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 31.6 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 31.9 ± 0.6 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 35.2 ± 0.4 | — | 104.1 | — |
| `StreetStrictMiss` | `size=64` | 36.0 ± 0.9 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 34.8 ± 0.2 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 48.1 ± 0.4 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 46.3 ± 0.3 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 45.3 ± 0.4 | — | 232.0 | — |
| `SumPrices` | `size=512` | 9,591.7 ± 156.6 | — | 34,950.1 | — |
| `SumPrices` | `size=64` | 1,040.2 ± 14.2 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 131.3 ± 1.6 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,943.6 ± 77.3 | — | 20,616.8 | — |
| `SumPricesMiss` | `size=64` | 706.9 ± 5.8 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 102.7 ± 1.0 | — | 448.0 | — |
| `directNames` | `size=512` | 249,336.9 ± 3,794.2 | — | 614,144.2 | — |
| `directNames` | `size=64` | 30,637.9 ± 726.3 | — | 76,678.1 | — |
| `directNames` | `size=8` | 4,039.7 ± 90.7 | — | 10,544.2 | — |
| `directStreet` | `size=512` | 1,043.4 ± 24.9 | — | 2,681.4 | — |
| `directStreet` | `size=64` | 1,048.7 ± 21.8 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 1,051.8 ± 35.9 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 245,671.8 ± 10,507.3 | — | 610,178.0 | — |
| `hcursorNames` | `size=64` | 31,058.8 ± 894.2 | — | 77,328.0 | — |
| `hcursorNames` | `size=8` | 4,176.2 ± 88.6 | — | 10,760.2 | — |
| `hcursorStreet` | `size=512` | 1,141.8 ± 17.2 | — | 3,014.9 | — |
| `hcursorStreet` | `size=64` | 1,125.9 ± 57.2 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 1,126.7 ± 22.7 | — | 3,037.4 | — |
| `monocleNames` | `size=512` | 234,210.6 ± 5,049.3 | — | 1,119,853.9 | — |
| `monocleNames` | `size=64` | 25,008.4 ± 208.7 | — | 131,704.8 | — |
| `monocleNames` | `size=8` | 3,800.2 ± 29.1 | — | 19,386.8 | — |
| `monocleStreet` | `size=512` | 189,057.8 ± 4,386.1 | — | 906,094.9 | — |
| `monocleStreet` | `size=64` | 22,018.9 ± 131.1 | — | 112,753.7 | — |
| `monocleStreet` | `size=8` | 3,273.5 ± 21.4 | — | 16,920.1 | — |
| `naiveNames` | `size=512` | 201,160.8 ± 1,926.6 | — | 966,410.3 | — |
| `naiveNames` | `size=64` | 23,785.0 ± 261.6 | — | 119,782.1 | — |
| `naiveNames` | `size=8` | 3,486.9 ± 59.3 | — | 17,674.8 | — |
| `naiveStreet` | `size=512` | 186,700.6 ± 1,366.7 | — | 902,998.6 | — |
| `naiveStreet` | `size=64` | 23,593.5 ± 2,246.8 | — | 116,320.2 | — |
| `naiveStreet` | `size=8` | 3,265.7 ± 16.7 | — | 16,912.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 3,977.8 ± 32.1 | — | 42,027.5 | — |
| `ModifyStreet` | `size=64` | 666.9 ± 24.7 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 311.9 ± 4.4 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 197.4 ± 1.3 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 196.0 ± 1.6 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 195.8 ± 2.6 | — | 128.0 | — |
| `SumPrices` | `size=512` | 87,274.6 ± 1,785.3 | — | 51,378.2 | — |
| `SumPrices` | `size=64` | 11,024.1 ± 172.6 | — | 6,537.3 | — |
| `SumPrices` | `size=8` | 1,494.8 ± 23.9 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 164,793.5 ± 1,552.7 | — | 333,579.0 | — |
| `monocleModifyStreet` | `size=64` | 20,067.0 ± 571.9 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,010.1 ± 17.2 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 95,197.6 ± 1,179.1 | — | 193,233.5 | — |
| `monocleReadStreet` | `size=64` | 11,950.6 ± 156.9 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,781.8 ± 23.5 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 424,837.7 ± 5,284.4 | — | 1,178,445.3 | — |
| `monocleSumPrices` | `size=64` | 15,866.6 ± 108.9 | — | 45,833.6 | — |
| `monocleSumPrices` | `size=8` | 2,390.9 ± 32.2 | — | 6,448.1 | — |
| `naiveModifyStreet` | `size=512` | 164,762.4 ± 2,575.8 | — | 333,536.3 | — |
| `naiveModifyStreet` | `size=64` | 19,914.5 ± 286.7 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,024.1 ± 39.8 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 94,476.8 ± 612.7 | — | 193,232.9 | — |
| `naiveReadStreet` | `size=64` | 11,868.0 ± 113.2 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,780.8 ± 20.4 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 100,599.7 ± 2,184.3 | — | 230,126.1 | — |
| `naiveSumPrices` | `size=64` | 12,475.6 ± 160.7 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,878.3 ± 24.3 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 37,849.2 ± 1,905.2 | — | 793.8 | — |
| `nativeReadStreet` | `size=64` | 5,155.1 ± 150.5 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 986.5 ± 11.5 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 76,018.6 ± 2,638.0 | — | 147,840.7 | — |
| `nativeSumPrices` | `size=64` | 9,332.0 ± 104.1 | — | 18,721.1 | — |
| `nativeSumPrices` | `size=8` | 1,369.0 ± 11.7 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,540.5 ± 26.2 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 290.2 ± 2.8 | — | 568.0 | — |
| `EachModify` | `size=8` | 46.2 ± 0.5 | — | 120.0 | — |
| `handMap` | `size=512` | 1,819.1 ± 7.0 | — | 8,248.0 | — |
| `handMap` | `size=64` | 200.2 ± 1.6 | — | 296.0 | — |
| `handMap` | `size=8` | 23.3 ± 0.2 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 109,927.3 ± 1,102.8 | — | 491,611.9 | — |
| `EverywhereVarName` | `n=512` | 14,861.4 ± 103.0 | — | 61,449.5 | — |
| `EverywhereVarName` | `n=64` | 1,683.7 ± 15.3 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 136,946.9 ± 679.8 | — | 568,099.7 | — |
| `EverywhereVarNameGeneric` | `n=512` | 20,418.3 ± 223.5 | — | 76,482.1 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,111.7 ± 15.7 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 96,583.2 ± 731.3 | — | 409,790.3 | — |
| `TransformCDeep` | `n=512` | 8,581.9 ± 81.0 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 1,014.2 ± 8.7 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 102,934.6 ± 1,055.3 | — | 458,778.9 | — |
| `TransformCExpr` | `n=512` | 12,632.0 ± 164.6 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,558.0 ± 9.7 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 96,798.1 ± 694.0 | — | 397,630.5 | — |
| `TransformDeep` | `n=512` | 7,802.5 ± 96.6 | — | 20,520.8 | — |
| `TransformDeep` | `n=64` | 714.4 ± 5.6 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 88,414.9 ± 1,528.4 | 161,668.6 ± 1,142.8 | 360,512.4 | 753,733.7 |
| `TransformExpr` | `n=512` | 11,384.1 ± 92.1 | 15,161.4 ± 160.0 | 45,057.2 | 69,585.5 |
| `TransformExpr` | `n=64` | 1,351.1 ± 15.3 | 2,479.8 ± 26.1 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 166,428.0 ± 3,827.2 | — | 801,177.1 | — |
| `TransformMDeep` | `n=512` | 18,399.9 ± 275.8 | — | 84,209.9 | — |
| `TransformMDeep` | `n=64` | 1,778.6 ± 21.0 | — | 7,202.7 | — |
| `TransformMExpr` | `n=4096` | 152,819.6 ± 2,125.8 | 182,808.0 ± 15,788.3 | 638,639.2 | 861,909.1 |
| `TransformMExpr` | `n=512` | 20,688.1 ± 218.8 | 24,056.6 ± 1,737.4 | 89,735.4 | 104,338.5 |
| `TransformMExpr` | `n=64` | 2,303.2 ± 21.1 | 2,982.5 ± 219.4 | 9,656.0 | 13,200.1 |
| `UniverseDeep` | `n=4096` | 87,848.5 ± 1,401.5 | — | 360,687.9 | — |
| `UniverseDeep` | `n=512` | 10,653.9 ± 85.8 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,702.9 ± 6.8 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 77,460.6 ± 2,253.7 | 2,876,810.6 ± 184,282.2 | 295,032.4 | 4,687,770.7 |
| `UniverseExpr` | `n=512` | 11,329.2 ± 199.0 | 207,587.9 ± 1,694.0 | 36,929.2 | 475,013.3 |
| `UniverseExpr` | `n=64` | 1,252.6 ± 7.7 | 18,230.9 ± 612.1 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 198,004.6 ± 1,618.4 | 3,241,706.5 ± 190,722.9 | 393,400.1 | 6,489,899.3 |
| `UniverseJson` | `n=512` | 22,811.4 ± 118.6 | 234,118.2 ± 1,989.7 | 49,194.3 | 699,919.9 |
| `UniverseJson` | `n=64` | 2,913.6 ± 19.1 | 22,377.1 ± 741.4 | 6,152.1 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 42,023.6 ± 352.3 | — | 163,886.6 | — |
| `visitorTransformDeep` | `n=512` | 4,868.0 ± 17.8 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 424.3 ± 3.6 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 64,371.9 ± 790.3 | — | 360,470.9 | — |
| `visitorTransformExpr` | `n=512` | 7,490.0 ± 46.0 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 977.3 ± 6.0 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 59,675.8 ± 11,267.0 | — | 284,070.1 | — |
| `visitorTransformMDeep` | `n=512` | 6,251.4 ± 71.0 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 574.1 ± 4.7 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 86,881.8 ± 1,194.4 | — | 447,863.2 | — |
| `visitorTransformMExpr` | `n=512` | 10,074.0 ± 43.7 | — | 50,489.0 | — |
| `visitorTransformMExpr` | `n=64` | 1,323.7 ± 12.5 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 53,969.4 ± 463.7 | — | 196,703.3 | — |
| `visitorUniverseDeep` | `n=512` | 6,451.8 ± 73.4 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 744.0 ± 6.9 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,691.3 ± 526.7 | — | 196,654.4 | — |
| `visitorUniverseExpr` | `n=512` | 6,493.4 ± 35.3 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 798.2 ± 6.8 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 101,964.6 ± 1,506.4 | — | 196,706.2 | — |
| `visitorUniverseJson` | `n=512` | 9,222.3 ± 97.8 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,348.7 ± 12.6 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.7 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.4 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 85.5 ± 1.3 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 14.8 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 404.7 ± 8.7 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.0 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,142.6 ± 120.4 | — | 41,413.7 | — |
| `Modify_powerEach` | `size=16` | 256.5 ± 4.5 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 3,013.1 ± 48.7 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 122.9 ± 1.3 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 51,542.4 ± 1,886.2 | — | 164,372.0 | — |
| `Modify_powerEach` | `size=64` | 785.1 ± 11.6 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 59,728.9 ± 1,114.8 | — | 279,432.7 | — |
| `monocle_powerEach` | `size=16` | 599.4 ± 3.3 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 21,906.5 ± 899.9 | — | 107,331.4 | — |
| `monocle_powerEach` | `size=4` | 207.9 ± 2.0 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 178,968.1 ± 3,658.4 | — | 967,843.4 | — |
| `monocle_powerEach` | `size=64` | 2,135.6 ± 20.5 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 6,689.3 ± 23.1 | — | 28,731.1 | — |
| `naive_powerEach` | `size=16` | 101.0 ± 0.9 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,608.0 ± 5.7 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 24.9 ± 0.1 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 26,770.6 ± 194.2 | — | 114,787.6 | — |
| `naive_powerEach` | `size=64` | 394.1 ± 1.1 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 73,442.2 ± 1,112.3 | — | 210,576.4 | — |
| `Modify_nested` | `size=16` | 1,472.7 ± 26.5 | — | 4,792.1 | — |
| `Modify_nested` | `size=256` | 17,497.8 ± 141.9 | — | 53,730.9 | — |
| `Modify_nested` | `size=4` | 682.3 ± 4.6 | — | 2,216.0 | — |
| `Modify_nested` | `size=64` | 4,608.3 ± 45.7 | — | 14,608.5 | — |
| `monocle_nested` | `size=1024` | 248,502.2 ± 1,951.2 | — | 1,118,852.4 | — |
| `monocle_nested` | `size=16` | 2,616.6 ± 28.7 | — | 15,696.1 | — |
| `monocle_nested` | `size=256` | 92,287.1 ± 1,862.0 | — | 430,208.8 | — |
| `monocle_nested` | `size=4` | 1,225.4 ± 26.6 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 8,898.4 ± 110.6 | — | 58,833.0 | — |
| `naive_nested` | `size=1024` | 21,544.9 ± 172.5 | — | 115,071.2 | — |
| `naive_nested` | `size=16` | 362.8 ± 3.6 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,212.8 ± 50.0 | — | 29,019.2 | — |
| `naive_nested` | `size=4` | 126.0 ± 3.2 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,308.3 ± 6.4 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,322.1 ± 14.2 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 22,623.4 ± 276.8 | — | 104,674.4 | — |
| `Modify_sparse` | `size=32` | 343.8 ± 1.9 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,621.2 ± 48.2 | — | 24,785.5 | — |
| `Modify_sparse` | `size=8` | 120.0 ± 2.3 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,796.5 ± 74.7 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 105,189.9 ± 1,069.6 | — | 523,145.8 | — |
| `monocle_sparse` | `size=32` | 1,048.4 ± 8.0 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 32,844.9 ± 608.7 | — | 166,685.5 | — |
| `monocle_sparse` | `size=8` | 357.5 ± 18.5 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 284.8 ± 1.6 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,925.9 ± 64.5 | — | 24,612.1 | — |
| `naive_sparse` | `size=32` | 73.6 ± 0.4 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,157.1 ± 9.2 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 25.0 ± 0.3 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 1.0 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.3 ± 0.0 | 2.4 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.3 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.3 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 19.3 ± 0.1 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 33.9 ± 0.4 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.2 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.6 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 10.9 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 85,742.3 ± 674.1 | — | 458,656.6 | — |
| `Cata` | `-` | 59,495.2 ± 815.2 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 35,742.6 ± 330.6 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 22,614.7 ± 212.8 | — | 0.2 | — |
| `DerivedPara` | `-` | 65,813.4 ± 457.1 | — | 361,408.5 | — |
| `FusedAna` | `-` | 20,252.6 ± 381.5 | — | 163,816.1 | — |
| `FusedCata` | `-` | 14,772.5 ± 98.8 | — | 0.1 | — |
| `FusedHylo` | `-` | 10,747.5 ± 140.1 | — | 0.1 | — |
| `Hylo` | `-` | 89,870.2 ± 2,213.6 | — | 295,848.6 | — |
| `TypedAna` | `-` | 64,953.3 ± 869.3 | — | 327,656.5 | — |
| `TypedAnaMEval` | `-` | 336,786.3 ± 7,611.9 | — | 820,522.4 | — |
| `TypedAnaMId` | `-` | 235,837.5 ± 5,034.0 | — | 328,785.7 | — |
| `TypedAnaMOption` | `-` | 233,308.3 ± 1,497.6 | — | 328,801.6 | — |
| `TypedApo` | `-` | 96,697.7 ± 671.2 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 630,619.1 ± 39,255.6 | — | 2,131,084.5 | — |
| `TypedApoMId` | `-` | 275,357.4 ± 1,923.7 | — | 590,897.9 | — |
| `TypedApoMOption` | `-` | 268,434.5 ± 8,632.0 | — | 590,913.9 | — |
| `TypedCata` | `-` | 53,162.8 ± 2,266.9 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 323,390.5 ± 7,393.6 | — | 625,130.3 | — |
| `TypedCataMId` | `-` | 233,849.9 ± 3,967.0 | — | 165,977.6 | — |
| `TypedCataMOption` | `-` | 238,339.4 ± 7,857.8 | — | 166,009.7 | — |
| `TypedElgot` | `-` | 55,283.6 ± 715.4 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 383,403.8 ± 3,003.6 | — | 919,794.7 | — |
| `TypedElgotMId` | `-` | 251,599.9 ± 5,351.4 | — | 231,497.8 | — |
| `TypedElgotMOption` | `-` | 264,395.2 ± 3,255.4 | — | 231,513.9 | — |
| `TypedFutu` | `-` | 98,228.2 ± 1,330.3 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 359,658.5 ± 3,812.4 | — | 951,578.6 | — |
| `TypedFutuMId` | `-` | 252,751.2 ± 4,582.5 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 254,795.1 ± 3,538.4 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 72,683.4 ± 393.4 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 518,195.1 ± 4,698.3 | — | 2,099,499.8 | — |
| `TypedHistoMId` | `-` | 269,052.2 ± 5,868.8 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 262,907.1 ± 2,947.0 | — | 460,873.9 | — |
| `TypedHylo` | `-` | 36,249.9 ± 1,006.6 | — | 98,284.5 | — |
| `TypedHyloMEval` | `-` | 431,781.9 ± 2,881.7 | — | 1,083,651.1 | — |
| `TypedHyloMId` | `-` | 286,289.1 ± 2,173.5 | — | 165,978.0 | — |
| `TypedHyloMOption` | `-` | 281,193.5 ± 2,986.1 | — | 165,994.0 | — |
| `TypedMutu` | `-` | 83,626.3 ± 1,251.1 | — | 362,440.6 | — |
| `TypedPara` | `-` | 75,174.3 ± 631.9 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 516,581.6 ± 3,429.5 | — | 2,001,219.7 | — |
| `TypedParaMId` | `-` | 248,535.3 ± 2,546.9 | — | 362,561.7 | — |
| `TypedParaMOption` | `-` | 266,140.3 ± 8,907.5 | — | 362,593.9 | — |
| `TypedZygo` | `-` | 104,607.1 ± 560.9 | — | 526,256.7 | — |
| `drosteAna` | `-` | 45,561.6 ± 248.1 | — | 327,632.3 | — |
| `drosteCata` | `-` | 38,293.0 ± 641.3 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 63,551.3 ± 860.5 | — | 328,640.4 | — |
| `handAna` | `-` | 20,113.7 ± 90.2 | — | 163,816.1 | — |
| `handCata` | `-` | 12,612.9 ± 107.4 | — | 0.1 | — |
| `handHylo` | `-` | 9,530.7 ± 52.2 | — | 0.1 | — |

## SchemesChainBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `hand` | `events=20000` | 115,893.9 ± 500.0 | — | 900,000.8 | — |
| `hand` | `events=500` | 2,568.1 ± 15.5 | — | 17,856.0 | — |
| `hyloFused` | `events=20000` | 87,076.1 ± 1,644.4 | — | 262,067.3 | — |
| `hyloFused` | `events=500` | 559.9 ± 2.5 | — | 0.0 | — |
| `hyloFusedValue` | `events=20000` | 161,154.5 ± 1,657.4 | — | 900,001.1 | — |
| `hyloFusedValue` | `events=500` | 3,212.6 ± 8.7 | — | 13,952.0 | — |
| `logAna` | `events=20000` | 149,485.3 ± 1,744.4 | — | 1,052,833.1 | — |
| `logAna` | `events=500` | 1,871.4 ± 12.3 | — | 11,000.0 | — |
| `logAnaHand` | `events=20000` | 48,555.1 ± 1,895.5 | — | 440,000.3 | — |
| `logAnaHand` | `events=500` | 1,187.8 ± 18.3 | — | 11,000.0 | — |
| `logCata` | `events=20000` | 119,585.4 ± 1,415.9 | — | 262,066.5 | — |
| `logCata` | `events=500` | 2,704.8 ± 35.1 | — | 0.0 | — |
| `logCataHand` | `events=20000` | 69,911.2 ± 1,977.9 | — | 262,048.5 | — |
| `logCataHand` | `events=500` | 1,309.7 ± 14.9 | — | 3,904.0 | — |
| `logHylo` | `events=20000` | 137,413.2 ± 1,072.7 | — | 612,833.0 | — |
| `logHylo` | `events=500` | 1,262.9 ± 14.8 | — | 0.0 | — |
| `logHyloHand` | `events=20000` | 26,197.0 ± 757.2 | — | 0.2 | — |
| `logHyloHand` | `events=500` | 664.4 ± 1.7 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 21,163.8 ± 218.1 | — | 163,816.1 | — |
| `anaFused` | `shape=spine` | 109,063.5 ± 1,049.9 | — | 510,227.6 | — |
| `anaFusedValue` | `shape=balanced` | 40,207.7 ± 315.7 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 114,076.1 ± 1,840.5 | — | 538,882.7 | — |
| `anaGeneric` | `shape=balanced` | 44,801.5 ± 2,690.7 | — | 327,632.3 | — |
| `anaGeneric` | `shape=spine` | 135,830.6 ± 1,298.9 | — | 538,881.0 | — |
| `anaHand` | `shape=balanced` | 21,075.6 ± 363.4 | — | 163,816.1 | — |
| `anaHand` | `shape=spine` | 26,368.9 ± 460.1 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 64,124.3 ± 308.1 | — | 327,656.5 | — |
| `anaHandBasis` | `shape=spine` | 187,010.5 ± 1,668.8 | — | 739,625.3 | — |
| `anaUntyped` | `shape=balanced` | 87,584.3 ± 1,134.4 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 122,900.6 ± 989.8 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 14,876.5 ± 152.8 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 79,087.9 ± 433.9 | — | 147,673.5 | — |
| `cataFusedValue` | `shape=balanced` | 22,687.9 ± 165.3 | — | 0.2 | — |
| `cataFusedValue` | `shape=spine` | 100,061.7 ± 1,220.0 | — | 155,861.5 | — |
| `cataGeneric` | `shape=balanced` | 41,435.4 ± 256.6 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 127,339.4 ± 674.2 | — | 375,040.9 | — |
| `cataHand` | `shape=balanced` | 12,658.8 ± 96.3 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 19,637.3 ± 463.2 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 54,492.2 ± 657.3 | — | 164,848.4 | — |
| `cataHandBasis` | `shape=spine` | 170,397.9 ± 976.5 | — | 575,801.2 | — |
| `cataUntyped` | `shape=balanced` | 59,835.2 ± 1,249.7 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 109,591.1 ± 677.9 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 12,434.7 ± 326.1 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 98,582.1 ± 1,681.7 | — | 346,378.7 | — |
| `hyloFusedValue` | `shape=balanced` | 39,940.5 ± 370.0 | — | 98,285.9 | — |
| `hyloFusedValue` | `shape=spine` | 123,873.1 ± 623.6 | — | 375,024.9 | — |
| `hyloGeneric` | `shape=balanced` | 62,922.0 ± 384.0 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 158,289.5 ± 1,357.0 | — | 536,841.1 | — |
| `hyloHand` | `shape=balanced` | 11,214.3 ± 64.0 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 12,521.3 ± 67.1 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 91,874.6 ± 636.7 | — | 295,848.7 | — |
| `hyloUntyped` | `shape=spine` | 138,031.3 ± 1,385.9 | — | 741,729.0 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 5.9 ± 5.5 | 2.4 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 11.2 ± 0.1 | 27.8 ± 0.1 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.8 ± 0.3 | 64.0 ± 0.7 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.2 ± 0.0 | 3.2 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 4,892.3 ± 86.7 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 559.3 ± 41.8 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 48.9 ± 0.6 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,898.9 ± 36.0 | 31,020.5 ± 395.9 | 12,312.3 | 162,564.9 |
| `FoldPrices` | `size=64` | 153.9 ± 1.4 | 2,052.0 ± 15.8 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 25.4 ± 0.1 | 323.0 ± 2.2 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,392.8 ± 309.7 | 33,031.8 ± 369.1 | 36,897.2 | 176,890.7 |
| `Modify` | `size=64` | 834.7 ± 5.2 | 1,773.8 ± 9.1 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 94.3 ± 0.6 | 281.9 ± 4.1 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 10.5 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 91.6 ± 0.6 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.2 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 63.0 ± 0.6 | — | 400.0 | — |
| `handDrillGet` | `-` | 14.0 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 88.2 ± 0.9 | — | 592.0 | — |
| `handServiceGet` | `-` | 13.7 ± 0.3 | — | 120.0 | — |
| `handServiceReplace` | `-` | 73.6 ± 0.8 | — | 520.0 | — |

