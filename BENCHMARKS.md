# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `bae9f0e56bd25908936684c07bf72f3324abdf28` · date: `2026-12-16` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.2 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 14.5 ± 0.1 | 10.0 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 28.9 ± 0.3 | 23.6 ± 0.7 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 163.7 ± 2.4 | — | 720.0 | — |
| `ModifyCountry` | `-` | 316.6 ± 5.8 | — | 928.0 | — |
| `ModifyPartner` | `-` | 399.2 ± 15.5 | — | 994.7 | — |
| `ReadCountry` | `-` | 175.6 ± 4.7 | — | 520.0 | — |
| `ReadPartner` | `-` | 212.6 ± 5.7 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 317.7 ± 5.4 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,615.6 ± 27.6 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,916.6 ± 29.8 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 4,850.0 ± 38.3 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,634.8 ± 19.6 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 2,031.1 ± 22.6 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 951.7 ± 22.4 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 610.0 ± 6.1 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 402.7 ± 14.5 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 421.9 ± 8.1 | — | 1,546.7 | — |
| `confluentRecordReaderFresh` | `-` | 1,337.4 ± 36.8 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,343.4 ± 99.7 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 3.4 ± 0.3 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 54.1 ± 0.4 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 601.0 ± 16.2 | — | 568.0 | — |
| `handwritten_stream` | `-` | 160.3 ± 1.7 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 642.0 ± 29.1 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,954.9 ± 45.1 | — | 4,664.0 | — |
| `ClickToJson` | `-` | 2,079.7 ± 52.5 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 910.2 ± 11.3 | — | 2,040.0 | — |
| `WideToJson` | `-` | 641.0 ± 23.8 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,348.0 ± 13.5 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,630.7 ± 39.0 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 941.1 ± 16.1 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,792.0 ± 31.5 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 369.8 ± 7.8 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 325.4 ± 8.7 | — | 754.7 | — |
| `circeStrictFull` | `-` | 370.0 ± 6.1 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.2 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 723.2 ± 20.6 | — | 2,432.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,178.3 ± 7.2 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 324.1 ± 7.3 | — | 704.0 | — |
| `jsoniterStrictFull` | `-` | 1,167.4 ± 9.3 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 472.6 ± 3.1 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 714.3 ± 6.7 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 194.2 ± 3.8 | — | 832.0 | — |
| `decode_native` | `-` | 19.0 ± 0.2 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 188.0 ± 2.6 | — | 832.0 | — |
| `encode_bridged` | `-` | 252.8 ± 13.6 | — | 1,250.7 | — |
| `encode_native` | `-` | 12.6 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 253.3 ± 7.2 | — | 1,256.0 | — |
| `fieldGet_bridged` | `-` | 102.4 ± 1.2 | — | 432.0 | — |
| `fieldGet_native` | `-` | 102.3 ± 1.4 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 409.1 ± 20.9 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 174.3 ± 8.3 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.9 ± 0.3 | — | 72.0 | — |
| `FirstModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.8 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.2 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 22.1 ± 0.2 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.0 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 21.4 ± 0.2 | — | 0.0 | — |
| `getCap` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.8 ± 0.3 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 27.1 ± 0.2 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.2 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.7 ± 0.1 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.1 ± 0.1 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.3 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.4 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 14.9 ± 0.2 | — | 56.0 | — |
| `modifyFDirect` | `-` | 8.2 ± 0.4 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 119.6 ± 1.7 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 121.5 ± 0.5 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 120.0 ± 2.9 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 122.0 ± 0.7 | — | 472.0 | — |
| `modifyFExt` | `-` | 15.0 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.3 ± 0.0 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 30.0 ± 0.6 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 30.3 ± 0.4 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 24.3 ± 0.2 | — | 160.0 | — |
| `GetterRead` | `-` | 13.5 ± 0.2 | — | 48.0 | — |
| `Patch` | `-` | 6.4 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.2 ± 0.3 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 21.1 ± 0.3 | — | 160.0 | — |
| `TransformFocus` | `-` | 833.2 ± 10.6 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,135.3 ± 14.9 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 900.3 ± 10.8 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.3 ± 0.0 | — | 48.0 | — |
| `TransformImage` | `-` | 22.7 ± 0.1 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 22.9 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 36.4 ± 0.4 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.5 ± 0.2 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.6 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.5 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 14.0 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 19.2 ± 0.1 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 810.1 ± 5.2 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 958.4 ± 6.0 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,343.9 ± 12.5 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 4.3 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.6 ± 0.2 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.4 ± 0.2 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 18.9 ± 0.2 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.2 ± 0.0 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.2 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 415.3 ± 5.6 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 385.8 ± 4.5 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 266.1 ± 1.7 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.7 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 18.5 ± 0.2 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 5.6 ± 0.1 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 527.0 ± 10.4 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 530.9 ± 7.6 | — | 744.0 | — |
| `encode_hand` | `-` | 141.4 ± 1.9 | — | 768.0 | — |
| `encode_positional` | `-` | 6,373.0 ± 59.9 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 7,883.5 ± 118.1 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 5.6 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 21.4 ± 0.0 | — | 184.0 | — |
| `buildLens6` | `-` | 38.4 ± 0.1 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 25.9 ± 0.1 | — | 240.0 | — |
| `condHand` | `-` | 1,072.2 ± 10.9 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,088.9 ± 12.0 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,135.6 ± 27.0 | — | 2,872.0 | — |
| `condOptHand` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 8.6 ± 0.0 | — | 40.0 | — |
| `condOptLifted` | `-` | 9.7 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 1,121.9 ± 36.2 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,112.0 ± 11.9 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 22.8 ± 0.3 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.1 ± 0.2 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.1 ± 0.1 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.4 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 45.5 ± 0.3 | — | 72.0 | — |
| `reuseLens6` | `-` | 124.9 ± 1.2 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 45.1 ± 0.2 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,237.0 ± 7.6 | 1,245.2 ± 20.0 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 157.7 ± 1.1 | 157.4 ± 0.8 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 21.5 ± 0.2 | 20.9 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,151.7 ± 24.0 | 2,137.9 ± 18.0 | 12,312.4 | 12,312.3 |
| `FoldPrices` | `size=64` | 156.0 ± 0.6 | 155.2 ± 0.5 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 25.7 ± 0.2 | 26.2 ± 0.2 | 216.0 | 216.0 |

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
| `rawLensModify` | `-` | 2.2 ± 0.0 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 2.8 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.2 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 16.3 ± 0.1 | 8.6 ± 0.6 | 0.0 | 0.0 |
| `Get_6` | `-` | 28.7 ± 0.3 | 26.1 ± 1.6 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.5 ± 0.0 | 3.6 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 3.0 ± 0.0 | 3.2 ± 0.1 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 402,816.6 ± 6,362.1 | — | 1,066,755.8 | — |
| `cModifyId` | `size=64` | 51,613.8 ± 864.9 | — | 136,293.4 | — |
| `cModifyId` | `size=8` | 8,730.1 ± 153.7 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 210,311.1 ± 6,260.4 | — | 797,979.8 | — |
| `cReadId` | `size=64` | 26,021.1 ± 304.1 | — | 101,336.7 | — |
| `cReadId` | `size=8` | 4,085.0 ± 74.1 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 207,751.9 ± 3,687.1 | — | 797,979.1 | — |
| `cReadStreet` | `size=64` | 25,828.2 ± 311.2 | — | 101,336.7 | — |
| `cReadStreet` | `size=8` | 4,114.0 ± 50.3 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 408,443.0 ± 11,505.9 | — | 1,066,709.4 | — |
| `cReplaceId` | `size=64` | 52,316.6 ± 1,097.6 | — | 136,245.7 | — |
| `cReplaceId` | `size=8` | 8,718.2 ± 282.9 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 345,365.5 ± 5,620.6 | — | 1,242,827.8 | — |
| `cSumPrices` | `size=64` | 42,192.0 ± 920.2 | — | 157,382.5 | — |
| `cSumPrices` | `size=8` | 6,257.7 ± 136.4 | — | 22,789.4 | — |
| `jMiss` | `size=512` | 177.2 ± 2.5 | — | 0.1 | — |
| `jMiss` | `size=64` | 179.0 ± 9.2 | — | 0.0 | — |
| `jMiss` | `size=8` | 174.3 ± 4.8 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 179.9 ± 2.4 | — | 0.1 | — |
| `jMissStrict` | `size=64` | 174.9 ± 3.1 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 178.7 ± 2.7 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 178.3 ± 5.5 | — | 0.1 | — |
| `jModifyAbsentLenient` | `size=64` | 181.2 ± 7.7 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 182.9 ± 10.6 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 182.0 ± 6.0 | — | 0.1 | — |
| `jModifyAbsentStrict` | `size=64` | 176.4 ± 2.2 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 181.7 ± 5.1 | — | 0.0 | — |
| `jModifyId` | `size=512` | 3,815.8 ± 34.0 | — | 41,913.1 | — |
| `jModifyId` | `size=64` | 495.6 ± 7.2 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 116.9 ± 2.9 | — | 960.0 | — |
| `jModifyIdRejected` | `size=512` | 48.9 ± 2.3 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 48.5 ± 3.5 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 46.5 ± 0.4 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 118,279.3 ± 860.8 | — | 132,131.2 | — |
| `jModifyPrices` | `size=64` | 15,226.8 ± 339.4 | — | 16,680.4 | — |
| `jModifyPrices` | `size=8` | 2,007.8 ± 33.7 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 38.1 ± 0.6 | — | 48.0 | — |
| `jReadId` | `size=64` | 37.6 ± 0.8 | — | 48.0 | — |
| `jReadId` | `size=8` | 37.4 ± 0.6 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 198.8 ± 4.0 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 198.8 ± 2.4 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 200.8 ± 4.2 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 3,820.8 ± 31.7 | — | 41,889.1 | — |
| `jReplaceId` | `size=64` | 483.5 ± 9.1 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 112.5 ± 2.3 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 83,852.1 ± 4,924.8 | — | 24,652.2 | — |
| `jSumAbsentStrict` | `size=64` | 10,634.5 ± 399.2 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,434.9 ± 37.1 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 87,457.5 ± 2,450.5 | — | 51,324.0 | — |
| `jSumPrices` | `size=64` | 11,523.9 ± 759.0 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,473.2 ± 15.6 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 85.7 ± 0.8 | — | 320.0 | — |
| `MapDrillModify` | `-` | 39.9 ± 1.0 | — | 216.0 | — |
| `MapGet` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 69.5 ± 4.4 | — | 216.0 | — |
| `handEnvUse` | `-` | 85.9 ± 1.5 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 34.5 ± 0.4 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 65.6 ± 4.4 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.1 ± 0.0 | 4.7 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 27.1 ± 0.2 | 29.9 ± 0.2 | 152.0 | 176.0 |
| `Replace` | `-` | 3.5 ± 0.1 | 3.6 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 14,306.1 ± 593.2 | — | 43,035.7 | — |
| `Fold_powerEach` | `size=256` | 3,183.8 ± 84.8 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 377.0 ± 2.6 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 86.1 ± 1.3 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 52,038.6 ± 2,417.2 | — | 331,136.0 | — |
| `Modify_multiFocus` | `size=256` | 11,666.4 ± 627.4 | — | 76,134.1 | — |
| `Modify_multiFocus` | `size=32` | 1,365.4 ± 9.1 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 216.3 ± 2.8 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 34,848.5 ± 584.0 | — | 115,177.0 | — |
| `Modify_powerEach` | `size=256` | 8,269.8 ± 80.6 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 1,007.5 ± 14.5 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 192.9 ± 1.9 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,391.1 ± 58.2 | — | 65,578.2 | — |
| `naive_listMap` | `size=256` | 2,085.9 ± 33.6 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 251.7 ± 2.1 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 33.1 ± 0.3 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,106.9 ± 62.8 | — | 16,129.1 | — |
| `naive_sumQty` | `size=256` | 725.8 ± 33.0 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 58.3 ± 0.4 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 8.3 ± 0.3 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 32.6 ± 1.0 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 123.5 ± 1.2 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 8.8 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 30.6 ± 0.1 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 29.6 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 7.7 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 14.4 ± 0.1 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 157.9 ± 1.6 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.2 ± 0.2 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,111.9 ± 25.8 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,093.4 ± 22.5 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.6 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 20.1 ± 0.1 | 21.7 ± 0.2 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 45.0 ± 0.2 | 71.3 ± 1.9 | 136.0 | 304.0 |
| `Modify_6` | `-` | 110.3 ± 0.8 | 120.8 ± 1.2 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 34.7 ± 0.3 | 13.6 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 14.0 ± 0.8 | 16.3 ± 0.2 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 18.5 ± 0.5 | — | 64.0 | — |
| `Replace_0` | `-` | 4.5 ± 0.0 | 3.7 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 7.6 ± 0.1 | 7.0 ± 0.0 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 7.9 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 17.0 ± 0.7 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 16.5 ± 0.2 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 16.4 ± 0.2 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 30,226.9 ± 1,089.5 | — | 92,475.1 | — |
| `ModifyNames` | `size=64` | 3,960.9 ± 175.4 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 535.6 ± 13.4 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 34.8 ± 0.7 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 34.7 ± 0.3 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 34.7 ± 0.4 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 113.8 ± 1.3 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 114.7 ± 3.5 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 114.2 ± 3.0 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.6 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.9 ± 0.3 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.6 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 34.8 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 35.2 ± 0.5 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 35.0 ± 0.5 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 94,487.6 ± 5,107.1 | — | 382,774.1 | — |
| `monocleModifyNames` | `size=64` | 8,892.7 ± 74.3 | — | 39,832.3 | — |
| `monocleModifyNames` | `size=8` | 1,425.5 ± 53.0 | — | 5,400.0 | — |
| `monocleModifyStreet` | `size=512` | 45,064.4 ± 1,312.3 | — | 169,080.0 | — |
| `monocleModifyStreet` | `size=64` | 5,964.5 ± 75.6 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 919.4 ± 20.7 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 25,038.4 ± 347.7 | — | 69,783.5 | — |
| `monocleReadStreet` | `size=64` | 3,222.8 ± 33.9 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 480.2 ± 5.6 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 59,935.1 ± 642.8 | — | 226,296.3 | — |
| `naiveModifyNames` | `size=64` | 7,586.3 ± 89.2 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 1,092.9 ± 11.5 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 45,064.4 ± 469.0 | — | 169,056.3 | — |
| `naiveModifyStreet` | `size=64` | 5,967.4 ± 50.6 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 930.0 ± 12.6 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 25,241.8 ± 758.5 | — | 69,783.4 | — |
| `naiveReadStreet` | `size=64` | 3,234.4 ± 38.7 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 485.4 ± 11.0 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 261,345.6 ± 7,343.7 | — | 618,289.8 | — |
| `Names` | `size=64` | 32,815.1 ± 840.4 | — | 79,286.1 | — |
| `Names` | `size=8` | 4,362.5 ± 82.4 | — | 10,784.2 | — |
| `Street` | `size=512` | 1,060.2 ± 10.3 | — | 2,721.5 | — |
| `Street` | `size=64` | 1,055.7 ± 20.8 | — | 2,720.2 | — |
| `Street` | `size=8` | 1,058.3 ± 6.2 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 1,010.9 ± 30.2 | — | 2,649.4 | — |
| `StreetCreate` | `size=64` | 1,005.1 ± 16.4 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 1,016.1 ± 22.8 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 81.2 ± 1.1 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 79.3 ± 1.1 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 76.7 ± 1.4 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 33.8 ± 0.5 | — | 72.1 | — |
| `StreetLenientMiss` | `size=64` | 33.5 ± 0.5 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 33.8 ± 1.1 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,031.2 ± 16.8 | — | 2,689.4 | — |
| `StreetPlace` | `size=64` | 1,012.1 ± 21.0 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 1,022.2 ± 21.2 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 32.1 ± 0.7 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 32.4 ± 0.8 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 32.0 ± 0.4 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 35.4 ± 0.3 | — | 104.1 | — |
| `StreetStrictMiss` | `size=64` | 35.8 ± 0.6 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 37.6 ± 3.9 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 48.7 ± 0.4 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 46.8 ± 0.7 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 45.8 ± 0.2 | — | 232.0 | — |
| `SumPrices` | `size=512` | 9,588.7 ± 124.3 | — | 34,958.3 | — |
| `SumPrices` | `size=64` | 1,059.6 ± 24.3 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 134.2 ± 3.6 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,948.7 ± 53.5 | — | 20,616.9 | — |
| `SumPricesMiss` | `size=64` | 721.4 ± 7.3 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 103.1 ± 1.4 | — | 448.0 | — |
| `directNames` | `size=512` | 248,709.8 ± 3,462.6 | — | 605,935.2 | — |
| `directNames` | `size=64` | 31,280.1 ± 290.6 | — | 77,198.9 | — |
| `directNames` | `size=8` | 4,288.1 ± 105.9 | — | 10,472.2 | — |
| `directStreet` | `size=512` | 1,030.8 ± 15.1 | — | 2,729.4 | — |
| `directStreet` | `size=64` | 1,063.7 ± 35.5 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 1,070.5 ± 60.7 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 242,455.2 ± 5,682.1 | — | 606,071.7 | — |
| `hcursorNames` | `size=64` | 31,216.5 ± 658.5 | — | 77,848.7 | — |
| `hcursorNames` | `size=8` | 4,159.1 ± 84.3 | — | 10,760.2 | — |
| `hcursorStreet` | `size=512` | 1,132.4 ± 36.6 | — | 3,009.6 | — |
| `hcursorStreet` | `size=64` | 1,122.3 ± 21.7 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 1,164.7 ± 37.6 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 228,817.3 ± 2,132.7 | — | 1,121,951.8 | — |
| `monocleNames` | `size=64` | 24,198.0 ± 218.2 | — | 132,772.9 | — |
| `monocleNames` | `size=8` | 3,695.3 ± 29.2 | — | 19,504.1 | — |
| `monocleStreet` | `size=512` | 182,409.3 ± 2,765.5 | — | 908,185.7 | — |
| `monocleStreet` | `size=64` | 21,336.5 ± 208.5 | — | 113,833.3 | — |
| `monocleStreet` | `size=8` | 3,200.0 ± 27.6 | — | 17,085.5 | — |
| `naiveNames` | `size=512` | 200,068.0 ± 7,441.2 | — | 965,441.7 | — |
| `naiveNames` | `size=64` | 23,042.1 ± 253.6 | — | 120,866.4 | — |
| `naiveNames` | `size=8` | 3,366.8 ± 20.7 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 185,549.3 ± 7,510.4 | — | 908,189.9 | — |
| `naiveStreet` | `size=64` | 21,259.5 ± 133.9 | — | 113,803.9 | — |
| `naiveStreet` | `size=8` | 3,220.4 ± 43.1 | — | 17,077.5 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 4,003.0 ± 72.7 | — | 42,027.5 | — |
| `ModifyStreet` | `size=64` | 668.6 ± 7.2 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 336.1 ± 33.5 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 212.5 ± 7.6 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 199.2 ± 4.2 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 199.2 ± 3.4 | — | 128.0 | — |
| `SumPrices` | `size=512` | 86,006.4 ± 1,258.2 | — | 51,377.0 | — |
| `SumPrices` | `size=64` | 11,423.7 ± 564.3 | — | 6,537.3 | — |
| `SumPrices` | `size=8` | 1,498.2 ± 18.7 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 164,047.9 ± 2,842.4 | — | 333,578.4 | — |
| `monocleModifyStreet` | `size=64` | 19,795.4 ± 104.6 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,045.2 ± 33.6 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 95,126.3 ± 1,308.2 | — | 193,233.4 | — |
| `monocleReadStreet` | `size=64` | 11,951.7 ± 151.0 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,783.6 ± 35.0 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 425,865.7 ± 3,706.5 | — | 1,178,445.7 | — |
| `monocleSumPrices` | `size=64` | 16,073.7 ± 205.5 | — | 45,825.6 | — |
| `monocleSumPrices` | `size=8` | 2,397.2 ± 30.4 | — | 6,448.1 | — |
| `naiveModifyStreet` | `size=512` | 164,959.8 ± 3,394.2 | — | 333,536.5 | — |
| `naiveModifyStreet` | `size=64` | 19,922.9 ± 326.0 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,082.2 ± 82.2 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 95,489.2 ± 1,163.1 | — | 193,233.7 | — |
| `naiveReadStreet` | `size=64` | 11,871.4 ± 77.3 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,776.5 ± 22.0 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 102,207.5 ± 4,588.9 | — | 230,127.5 | — |
| `naiveSumPrices` | `size=64` | 12,460.2 ± 120.9 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,862.3 ± 11.6 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 36,448.1 ± 392.7 | — | 792.8 | — |
| `nativeReadStreet` | `size=64` | 5,168.3 ± 161.1 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 978.4 ± 12.4 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 74,729.5 ± 892.6 | — | 147,839.0 | — |
| `nativeSumPrices` | `size=64` | 9,368.6 ± 170.8 | — | 18,721.1 | — |
| `nativeSumPrices` | `size=8` | 1,398.7 ± 45.5 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,552.6 ± 13.2 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 289.2 ± 3.7 | — | 568.0 | — |
| `EachModify` | `size=8` | 46.2 ± 0.4 | — | 120.0 | — |
| `handMap` | `size=512` | 1,834.9 ± 26.0 | — | 8,248.0 | — |
| `handMap` | `size=64` | 201.1 ± 1.5 | — | 296.0 | — |
| `handMap` | `size=8` | 23.3 ± 0.2 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 111,442.5 ± 1,961.8 | — | 491,612.8 | — |
| `EverywhereVarName` | `n=512` | 15,118.3 ± 246.8 | — | 61,449.5 | — |
| `EverywhereVarName` | `n=64` | 1,702.5 ± 30.6 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 137,963.3 ± 1,952.8 | — | 568,100.4 | — |
| `EverywhereVarNameGeneric` | `n=512` | 20,537.5 ± 274.6 | — | 76,482.1 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,072.0 ± 106.5 | — | 8,336.0 | — |
| `TransformCDeep` | `n=4096` | 96,603.5 ± 618.0 | — | 409,790.3 | — |
| `TransformCDeep` | `n=512` | 8,551.8 ± 47.5 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 1,013.6 ± 8.6 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 104,018.7 ± 922.5 | — | 458,779.7 | — |
| `TransformCExpr` | `n=512` | 12,660.1 ± 97.4 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,574.8 ± 23.2 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 97,582.3 ± 1,366.6 | — | 397,631.0 | — |
| `TransformDeep` | `n=512` | 7,747.8 ± 125.8 | — | 20,520.8 | — |
| `TransformDeep` | `n=64` | 720.6 ± 8.3 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 89,802.2 ± 2,299.9 | 167,319.3 ± 4,720.7 | 360,513.4 | 753,737.8 |
| `TransformExpr` | `n=512` | 11,493.8 ± 59.5 | 15,348.6 ± 132.8 | 45,057.2 | 69,585.6 |
| `TransformExpr` | `n=64` | 1,364.0 ± 17.2 | 2,499.2 ± 20.7 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 164,435.4 ± 1,985.4 | — | 801,175.7 | — |
| `TransformMDeep` | `n=512` | 18,396.8 ± 237.5 | — | 84,209.9 | — |
| `TransformMDeep` | `n=64` | 1,791.6 ± 21.7 | — | 7,160.0 | — |
| `TransformMExpr` | `n=4096` | 155,935.4 ± 1,493.9 | 184,271.0 ± 17,055.5 | 638,473.5 | 861,910.1 |
| `TransformMExpr` | `n=512` | 20,820.3 ± 114.3 | 22,652.8 ± 2,078.4 | 89,602.1 | 97,322.3 |
| `TransformMExpr` | `n=64` | 2,369.5 ± 21.7 | 3,178.9 ± 60.9 | 9,656.0 | 13,008.1 |
| `UniverseDeep` | `n=4096` | 88,032.5 ± 932.8 | — | 360,688.1 | — |
| `UniverseDeep` | `n=512` | 10,662.8 ± 105.0 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,722.3 ± 34.1 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 78,721.5 ± 3,037.1 | 2,867,398.4 ± 156,160.5 | 295,033.3 | 4,687,764.5 |
| `UniverseExpr` | `n=512` | 11,289.7 ± 202.0 | 228,221.0 ± 29,677.7 | 36,929.2 | 475,015.3 |
| `UniverseExpr` | `n=64` | 1,254.7 ± 15.0 | 18,376.0 ± 616.5 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 198,559.0 ± 1,186.6 | 3,231,270.5 ± 178,938.8 | 393,400.5 | 6,489,892.2 |
| `UniverseJson` | `n=512` | 23,252.4 ± 234.0 | 245,152.0 ± 6,505.8 | 49,194.4 | 699,921.0 |
| `UniverseJson` | `n=64` | 2,927.3 ± 21.5 | 22,318.6 ± 863.3 | 6,152.1 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 42,338.6 ± 257.1 | — | 163,886.8 | — |
| `visitorTransformDeep` | `n=512` | 4,913.4 ± 59.2 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 432.1 ± 9.9 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 64,489.0 ± 633.5 | — | 360,470.9 | — |
| `visitorTransformExpr` | `n=512` | 7,601.3 ± 45.7 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 978.8 ± 11.7 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 52,367.3 ± 220.9 | — | 229,446.1 | — |
| `visitorTransformMDeep` | `n=512` | 6,224.8 ± 35.1 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 579.9 ± 3.3 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 88,651.3 ± 609.9 | — | 447,864.5 | — |
| `visitorTransformMExpr` | `n=512` | 10,201.1 ± 79.8 | — | 50,489.0 | — |
| `visitorTransformMExpr` | `n=64` | 1,349.2 ± 13.2 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 55,106.5 ± 1,027.1 | — | 196,704.1 | — |
| `visitorUniverseDeep` | `n=512` | 6,533.8 ± 75.9 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 748.8 ± 8.2 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 53,069.5 ± 652.4 | — | 196,654.6 | — |
| `visitorUniverseExpr` | `n=512` | 6,584.9 ± 118.5 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 802.0 ± 7.5 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 102,392.6 ± 1,008.3 | — | 196,706.5 | — |
| `visitorUniverseJson` | `n=512` | 9,273.3 ± 127.7 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,349.2 ± 11.8 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.8 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.6 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 90.8 ± 4.5 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 15.0 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 404.8 ± 12.0 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.0 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,102.3 ± 98.7 | — | 41,413.7 | — |
| `Modify_powerEach` | `size=16` | 260.8 ± 2.4 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 3,009.6 ± 58.8 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 124.0 ± 1.0 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 51,108.6 ± 1,866.2 | — | 164,371.3 | — |
| `Modify_powerEach` | `size=64` | 788.6 ± 10.0 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 61,028.6 ± 693.9 | — | 279,433.5 | — |
| `monocle_powerEach` | `size=16` | 602.2 ± 6.0 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 21,562.3 ± 292.4 | — | 107,331.3 | — |
| `monocle_powerEach` | `size=4` | 213.1 ± 3.3 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 176,826.8 ± 1,180.5 | — | 967,839.9 | — |
| `monocle_powerEach` | `size=64` | 2,152.4 ± 11.4 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 6,719.9 ± 45.1 | — | 28,731.1 | — |
| `naive_powerEach` | `size=16` | 101.0 ± 0.4 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,620.0 ± 10.4 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 25.1 ± 0.1 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 26,845.8 ± 186.2 | — | 114,787.7 | — |
| `naive_powerEach` | `size=64` | 396.9 ± 4.2 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 73,818.5 ± 1,375.1 | — | 210,502.4 | — |
| `Modify_nested` | `size=16` | 1,468.7 ± 20.0 | — | 4,792.1 | — |
| `Modify_nested` | `size=256` | 17,518.0 ± 198.5 | — | 53,739.0 | — |
| `Modify_nested` | `size=4` | 702.3 ± 19.4 | — | 2,240.0 | — |
| `Modify_nested` | `size=64` | 4,581.5 ± 61.2 | — | 14,592.5 | — |
| `monocle_nested` | `size=1024` | 249,990.5 ± 3,315.0 | — | 1,118,855.1 | — |
| `monocle_nested` | `size=16` | 2,639.8 ± 30.1 | — | 15,696.1 | — |
| `monocle_nested` | `size=256` | 92,365.6 ± 992.0 | — | 430,208.9 | — |
| `monocle_nested` | `size=4` | 1,362.1 ± 91.8 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 8,991.5 ± 48.1 | — | 58,833.8 | — |
| `naive_nested` | `size=1024` | 21,680.9 ± 187.6 | — | 115,071.5 | — |
| `naive_nested` | `size=16` | 364.7 ± 4.8 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,236.2 ± 18.4 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 126.0 ± 2.4 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,324.5 ± 12.7 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,316.8 ± 10.6 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 24,157.5 ± 957.6 | — | 104,692.2 | — |
| `Modify_sparse` | `size=32` | 349.9 ± 2.8 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,702.2 ± 93.4 | — | 24,777.6 | — |
| `Modify_sparse` | `size=8` | 120.3 ± 1.5 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,978.0 ± 205.2 | — | 27,794.9 | — |
| `monocle_sparse` | `size=2048` | 106,293.3 ± 700.7 | — | 523,146.5 | — |
| `monocle_sparse` | `size=32` | 1,059.9 ± 24.1 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 33,284.3 ± 221.5 | — | 166,685.9 | — |
| `monocle_sparse` | `size=8` | 356.5 ± 3.5 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 288.0 ± 4.0 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,932.6 ± 21.4 | — | 24,612.2 | — |
| `naive_sparse` | `size=32` | 74.5 ± 1.0 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,166.2 ± 7.7 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 24.9 ± 0.1 | — | 128.0 | — |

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
| `ReverseGet_3` | `-` | 19.5 ± 0.3 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 33.9 ± 0.2 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.6 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 11.0 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 86,567.7 ± 756.3 | — | 458,656.6 | — |
| `Cata` | `-` | 59,742.1 ± 755.9 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 36,204.8 ± 326.7 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 22,658.5 ± 216.4 | — | 0.2 | — |
| `DerivedPara` | `-` | 66,155.1 ± 688.3 | — | 361,408.5 | — |
| `FusedAna` | `-` | 20,500.2 ± 406.8 | — | 163,816.1 | — |
| `FusedCata` | `-` | 14,844.9 ± 204.6 | — | 0.1 | — |
| `FusedHylo` | `-` | 10,722.1 ± 122.7 | — | 0.1 | — |
| `Hylo` | `-` | 90,166.7 ± 1,178.0 | — | 295,848.6 | — |
| `TypedAna` | `-` | 64,955.8 ± 473.0 | — | 327,656.5 | — |
| `TypedAnaMEval` | `-` | 330,110.2 ± 3,977.2 | — | 820,514.3 | — |
| `TypedAnaMId` | `-` | 226,258.4 ± 3,063.2 | — | 328,785.6 | — |
| `TypedAnaMOption` | `-` | 229,819.0 ± 2,353.4 | — | 328,801.6 | — |
| `TypedApo` | `-` | 98,549.7 ± 685.1 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 613,395.5 ± 8,621.2 | — | 2,131,076.4 | — |
| `TypedApoMId` | `-` | 261,703.4 ± 2,428.6 | — | 590,897.8 | — |
| `TypedApoMOption` | `-` | 269,562.8 ± 2,200.8 | — | 590,913.9 | — |
| `TypedCata` | `-` | 54,783.6 ± 622.0 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 331,444.9 ± 5,853.6 | — | 625,122.3 | — |
| `TypedCataMId` | `-` | 235,662.8 ± 9,587.9 | — | 165,977.7 | — |
| `TypedCataMOption` | `-` | 233,036.1 ± 7,607.9 | — | 166,009.6 | — |
| `TypedElgot` | `-` | 55,888.1 ± 479.9 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 381,948.1 ± 2,216.4 | — | 919,786.7 | — |
| `TypedElgotMId` | `-` | 250,754.6 ± 2,557.9 | — | 231,497.8 | — |
| `TypedElgotMOption` | `-` | 262,433.7 ± 10,529.4 | — | 231,513.9 | — |
| `TypedFutu` | `-` | 97,958.8 ± 1,309.9 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 360,798.6 ± 7,326.9 | — | 951,570.6 | — |
| `TypedFutuMId` | `-` | 251,189.9 ± 2,809.3 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 253,253.8 ± 4,480.7 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 72,883.6 ± 415.3 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 522,233.4 ± 5,682.2 | — | 2,099,491.8 | — |
| `TypedHistoMId` | `-` | 264,953.5 ± 5,198.8 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 264,610.9 ± 5,047.9 | — | 460,873.9 | — |
| `TypedHylo` | `-` | 36,650.1 ± 473.1 | — | 98,284.7 | — |
| `TypedHyloMEval` | `-` | 429,676.9 ± 3,043.2 | — | 1,083,643.1 | — |
| `TypedHyloMId` | `-` | 285,891.9 ± 6,161.7 | — | 165,978.0 | — |
| `TypedHyloMOption` | `-` | 287,808.8 ± 9,752.9 | — | 165,994.0 | — |
| `TypedMutu` | `-` | 84,474.6 ± 1,203.0 | — | 362,440.6 | — |
| `TypedPara` | `-` | 75,507.6 ± 643.0 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 517,026.5 ± 7,279.5 | — | 2,001,211.7 | — |
| `TypedParaMId` | `-` | 243,445.3 ± 2,529.8 | — | 362,561.7 | — |
| `TypedParaMOption` | `-` | 247,143.5 ± 978.5 | — | 362,593.7 | — |
| `TypedZygo` | `-` | 105,674.6 ± 827.8 | — | 526,256.8 | — |
| `drosteAna` | `-` | 46,319.4 ± 496.7 | — | 327,632.3 | — |
| `drosteCata` | `-` | 38,195.9 ± 351.9 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 63,654.6 ± 817.8 | — | 328,640.5 | — |
| `handAna` | `-` | 20,635.3 ± 245.6 | — | 163,816.1 | — |
| `handCata` | `-` | 12,652.4 ± 77.3 | — | 0.1 | — |
| `handHylo` | `-` | 9,579.4 ± 121.5 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 21,270.4 ± 270.4 | — | 163,816.1 | — |
| `anaFused` | `shape=spine` | 119,197.1 ± 2,591.0 | — | 362,562.8 | — |
| `anaFusedValue` | `shape=balanced` | 40,428.5 ± 399.9 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 122,364.0 ± 1,175.5 | — | 391,218.0 | — |
| `anaGeneric` | `shape=balanced` | 43,724.3 ± 429.0 | — | 327,632.3 | — |
| `anaGeneric` | `shape=spine` | 146,227.4 ± 2,368.1 | — | 391,217.0 | — |
| `anaHand` | `shape=balanced` | 21,048.7 ± 196.9 | — | 163,816.1 | — |
| `anaHand` | `shape=spine` | 26,440.9 ± 791.7 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 63,742.2 ± 823.3 | — | 327,656.5 | — |
| `anaHandBasis` | `shape=spine` | 194,782.7 ± 1,379.0 | — | 591,961.4 | — |
| `anaUntyped` | `shape=balanced` | 88,715.4 ± 1,500.6 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 124,214.9 ± 1,057.9 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 14,767.2 ± 53.9 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 88,514.8 ± 40,876.7 | — | 11.6 | — |
| `cataFusedValue` | `shape=balanced` | 23,083.8 ± 120.7 | — | 0.2 | — |
| `cataFusedValue` | `shape=spine` | 94,044.9 ± 3,004.9 | — | 8,199.4 | — |
| `cataGeneric` | `shape=balanced` | 41,492.2 ± 352.1 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 127,437.1 ± 6,711.6 | — | 227,376.9 | — |
| `cataHand` | `shape=balanced` | 12,653.0 ± 135.6 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 19,422.3 ± 96.8 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 53,111.9 ± 2,345.0 | — | 164,848.4 | — |
| `cataHandBasis` | `shape=spine` | 169,632.6 ± 2,173.3 | — | 428,137.2 | — |
| `cataUntyped` | `shape=balanced` | 59,730.4 ± 635.7 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 110,036.2 ± 839.4 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 12,414.2 ± 300.9 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 97,421.9 ± 3,253.5 | — | 198,715.7 | — |
| `hyloFusedValue` | `shape=balanced` | 40,045.0 ± 275.8 | — | 98,285.9 | — |
| `hyloFusedValue` | `shape=spine` | 125,430.9 ± 2,799.1 | — | 227,360.9 | — |
| `hyloGeneric` | `shape=balanced` | 62,842.9 ± 763.8 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 168,924.1 ± 6,536.9 | — | 389,177.2 | — |
| `hyloHand` | `shape=balanced` | 11,240.1 ± 125.7 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 12,601.0 ± 185.2 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 93,698.7 ± 1,339.6 | — | 295,848.7 | — |
| `hyloUntyped` | `shape=spine` | 139,793.0 ± 1,472.9 | — | 741,729.0 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.4 ± 0.0 | 2.4 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 11.3 ± 0.1 | 28.0 ± 0.2 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.5 ± 0.1 | 64.0 ± 0.5 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.2 ± 0.0 | 3.3 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,114.4 ± 113.9 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 534.5 ± 4.2 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 51.9 ± 4.0 | — | 360.0 | — |
| `FoldPrices` | `size=512` | 1,919.4 ± 31.4 | 31,232.9 ± 483.3 | 12,312.3 | 162,565.0 |
| `FoldPrices` | `size=64` | 158.2 ± 3.6 | 2,057.2 ± 13.9 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 25.6 ± 0.1 | 326.0 ± 2.3 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,278.1 ± 266.3 | 33,072.0 ± 362.6 | 36,897.2 | 176,890.7 |
| `Modify` | `size=64` | 840.8 ± 4.5 | 1,789.1 ± 17.3 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 95.0 ± 0.4 | 283.8 ± 2.0 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 10.5 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 93.5 ± 0.9 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.2 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 63.8 ± 0.8 | — | 400.0 | — |
| `handDrillGet` | `-` | 14.3 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 88.2 ± 0.7 | — | 592.0 | — |
| `handServiceGet` | `-` | 14.0 ± 0.2 | — | 120.0 | — |
| `handServiceReplace` | `-` | 74.4 ± 0.9 | — | 520.0 | — |

