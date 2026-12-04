# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `bda3872c3803d739349d1c4e7bbe52fce4b6e816` · date: `2026-12-04` · jdk: `temurin-21` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.6 ± 0.0 | 0.6 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 1.8 ± 0.1 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.7 ± 0.0 | 0.6 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 10.0 ± 0.5 | 5.6 ± 0.3 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 16.3 ± 0.2 | 13.7 ± 0.6 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.7 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.7 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 97.1 ± 1.3 | — | 720.0 | — |
| `ModifyCountry` | `-` | 211.4 ± 4.2 | — | 928.0 | — |
| `ModifyPartner` | `-` | 285.8 ± 10.9 | — | 984.0 | — |
| `ReadCountry` | `-` | 115.5 ± 4.5 | — | 520.0 | — |
| `ReadPartner` | `-` | 130.8 ± 5.2 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 188.1 ± 5.0 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 1,903.6 ± 60.1 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,213.3 ± 50.5 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 3,672.2 ± 90.1 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,208.6 ± 22.0 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,390.9 ± 28.9 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 735.9 ± 24.8 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 473.1 ± 13.9 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 248.6 ± 9.1 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 267.9 ± 7.1 | — | 1,541.3 | — |
| `confluentRecordReaderFresh` | `-` | 1,061.3 ± 10.0 | — | 3,696.0 | — |
| `freshDecodeRecord` | `-` | 1,033.9 ± 25.7 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeToAny` | `-` | 37.6 ± 1.6 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 397.0 ± 18.6 | — | 568.0 | — |
| `handwritten_stream` | `-` | 123.0 ± 6.2 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 699.2 ± 22.4 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,131.7 ± 43.8 | — | 4,680.0 | — |
| `ClickToJson` | `-` | 1,762.1 ± 39.9 | — | 4,000.0 | — |
| `WideToAvro` | `-` | 582.3 ± 55.0 | — | 2,130.7 | — |
| `WideToJson` | `-` | 390.9 ± 9.1 | — | 1,488.0 | — |
| `naiveClickToAvro` | `-` | 1,025.1 ± 50.2 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 1,989.9 ± 79.8 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 855.4 ± 35.9 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,327.6 ± 34.6 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 213.0 ± 5.8 | — | 1,194.7 | — |
| `circeDefaultsSparse` | `-` | 197.0 ± 6.9 | — | 632.0 | — |
| `circeStrictFull` | `-` | 224.5 ± 10.6 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 2.3 ± 0.1 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 510.8 ± 9.3 | — | 2,418.7 | — |
| `jsoniterDefaultsFull` | `-` | 910.7 ± 27.6 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 196.0 ± 7.7 | — | 704.0 | — |
| `jsoniterStrictFull` | `-` | 935.5 ± 8.6 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 476.3 ± 7.8 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 441.3 ± 13.2 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 132.8 ± 7.3 | — | 832.0 | — |
| `decode_native` | `-` | 15.3 ± 0.2 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 128.6 ± 4.3 | — | 832.0 | — |
| `encode_bridged` | `-` | 160.2 ± 7.4 | — | 1,229.3 | — |
| `encode_native` | `-` | 10.3 ± 0.6 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 153.5 ± 5.5 | — | 1,224.0 | — |
| `fieldGet_bridged` | `-` | 70.2 ± 5.5 | — | 432.0 | — |
| `fieldGet_native` | `-` | 69.9 ± 3.5 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 241.0 ± 1.8 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 106.3 ± 1.9 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 12.3 ± 0.7 | — | 72.0 | — |
| `FirstModify` | `-` | 9.6 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.5 ± 0.2 | — | 24.0 | — |
| `handBothModify` | `-` | 2.5 ± 0.3 | — | 24.0 | — |
| `handFirstModify` | `-` | 2.3 ± 0.1 | — | 24.0 | — |
| `handSecondModify` | `-` | 2.3 ± 0.1 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 14.1 ± 0.7 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 14.8 ± 0.5 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 13.9 ± 0.2 | — | 0.0 | — |
| `foldMapDirect` | `-` | 13.8 ± 0.5 | — | 0.0 | — |
| `getCap` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.5 ± 0.1 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.0 ± 0.1 | — | 0.0 | — |
| `getDirect` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 3.3 ± 0.1 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 21.6 ± 1.6 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 21.3 ± 0.6 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 3.7 ± 0.2 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 3.5 ± 0.1 | — | 40.0 | — |
| `modifyDirect` | `-` | 3.5 ± 0.2 | — | 40.0 | — |
| `modifyFCap` | `-` | 7.5 ± 0.5 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.4 ± 0.6 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 15.5 ± 0.3 | — | 56.0 | — |
| `modifyFDirect` | `-` | 6.7 ± 0.2 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 83.3 ± 1.7 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 86.9 ± 4.1 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 79.7 ± 0.8 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 84.2 ± 0.6 | — | 472.0 | — |
| `modifyFExt` | `-` | 15.6 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.6 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 22.5 ± 0.4 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 21.0 ± 0.4 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 21.9 ± 0.2 | — | 160.0 | — |
| `GetterRead` | `-` | 11.6 ± 0.5 | — | 48.0 | — |
| `Patch` | `-` | 4.9 ± 0.2 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 15.8 ± 0.4 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 18.8 ± 0.6 | — | 160.0 | — |
| `TransformFocus` | `-` | 895.6 ± 59.4 | — | 5,480.0 | — |
| `TransformFocusPartial` | `-` | 1,103.1 ± 28.6 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 1,168.6 ± 45.1 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 9.4 ± 0.2 | — | 48.0 | — |
| `TransformImage` | `-` | 15.2 ± 0.3 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 16.1 ± 0.3 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 25.6 ± 1.0 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 18.9 ± 0.5 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 13.4 ± 0.4 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.5 ± 0.2 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.2 ± 0.3 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 19.4 ± 1.1 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 669.9 ± 16.7 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 941.3 ± 36.8 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,602.4 ± 85.5 | — | 10,578.7 | — |
| `chimneyTransformFocusWrite` | `-` | 4.1 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 19.9 ± 0.6 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 11.9 ± 1.2 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 16.6 ± 1.3 | — | 144.0 | — |
| `handCodecModify` | `-` | 10.6 ± 0.2 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.4 ± 0.2 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.6 ± 0.1 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.6 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 452.2 ± 24.8 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 485.4 ± 5.7 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 370.9 ± 11.6 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.6 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 13.4 ± 0.3 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 5.4 ± 0.4 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.6 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 350.0 ± 12.2 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 337.9 ± 15.3 | — | 744.0 | — |
| `encode_hand` | `-` | 118.7 ± 5.8 | — | 768.0 | — |
| `encode_positional` | `-` | 4,172.1 ± 57.0 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 4,840.1 ± 100.9 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 6.2 ± 0.2 | — | 72.0 | — |
| `buildLens3` | `-` | 17.6 ± 0.8 | — | 184.0 | — |
| `buildLens6` | `-` | 33.1 ± 1.8 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 21.7 ± 0.7 | — | 240.0 | — |
| `kitFusedModify` | `-` | 16.1 ± 0.5 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.3 ± 0.2 | — | 16.0 | — |
| `kitGenericModify` | `-` | 24.3 ± 1.0 | — | 184.0 | — |
| `kitGenericRead` | `-` | 3.3 ± 0.2 | — | 16.0 | — |
| `kitHandModify` | `-` | 13.2 ± 0.4 | — | 112.0 | — |
| `reuseLeaf` | `-` | 2.2 ± 0.1 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.3 ± 0.2 | — | 40.0 | — |
| `reuseLens3` | `-` | 35.1 ± 0.6 | — | 72.0 | — |
| `reuseLens6` | `-` | 75.5 ± 0.5 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 28.5 ± 0.5 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,449.4 ± 37.7 | 1,442.6 ± 76.3 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 163.2 ± 3.9 | 160.7 ± 5.4 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 13.7 ± 0.2 | 13.8 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,097.2 ± 34.6 | 2,077.2 ± 74.2 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 156.3 ± 9.0 | 152.8 ± 6.2 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 19.8 ± 0.3 | 19.6 ± 0.3 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 3.7 ± 0.3 | — | 24.0 | — |
| `genPrismGetHit` | `-` | 1.6 ± 0.1 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 2.1 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 2.1 ± 0.1 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 1.5 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 2.1 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 2.3 ± 0.1 | — | 24.0 | — |
| `rawPrismGetHit` | `-` | 1.4 ± 0.1 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.2 ± 0.1 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.6 ± 0.0 | 0.3 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 8.9 ± 0.1 | 5.3 ± 0.4 | 0.0 | 0.0 |
| `Get_6` | `-` | 17.4 ± 0.3 | 16.0 ± 1.4 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.6 ± 0.0 | 0.3 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 2.7 ± 0.1 | 2.8 ± 0.1 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 2.9 ± 0.1 | 2.7 ± 0.1 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 286,131.7 ± 5,774.7 | — | 1,066,706.3 | — |
| `cModifyId` | `size=64` | 34,341.4 ± 1,204.5 | — | 136,287.8 | — |
| `cModifyId` | `size=8` | 5,584.3 ± 231.0 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 133,216.3 ± 804.6 | — | 797,909.9 | — |
| `cReadId` | `size=64` | 17,160.4 ± 256.5 | — | 101,288.5 | — |
| `cReadId` | `size=8` | 2,778.3 ± 75.6 | — | 15,568.0 | — |
| `cReadStreet` | `size=512` | 130,526.5 ± 1,009.4 | — | 797,909.1 | — |
| `cReadStreet` | `size=64` | 16,697.2 ± 130.2 | — | 101,288.5 | — |
| `cReadStreet` | `size=8` | 2,728.0 ± 22.8 | — | 15,568.0 | — |
| `cReplaceId` | `size=512` | 294,583.1 ± 15,460.9 | — | 1,066,659.8 | — |
| `cReplaceId` | `size=64` | 35,276.2 ± 1,821.6 | — | 136,239.7 | — |
| `cReplaceId` | `size=8` | 5,447.5 ± 112.2 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 249,764.4 ± 5,774.0 | — | 1,240,711.0 | — |
| `cSumPrices` | `size=64` | 28,300.5 ± 802.0 | — | 157,871.7 | — |
| `cSumPrices` | `size=8` | 4,525.4 ± 232.2 | — | 22,682.7 | — |
| `jMiss` | `size=512` | 134.6 ± 4.1 | — | 0.0 | — |
| `jMiss` | `size=64` | 132.2 ± 6.1 | — | 0.0 | — |
| `jMiss` | `size=8` | 130.3 ± 7.0 | — | 0.0 | — |
| `jModifyId` | `size=512` | 5,570.5 ± 118.7 | — | 41,929.6 | — |
| `jModifyId` | `size=64` | 701.9 ± 6.3 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 150.7 ± 3.5 | — | 984.0 | — |
| `jReadId` | `size=512` | 35.1 ± 7.1 | — | 56.0 | — |
| `jReadId` | `size=64` | 36.4 ± 6.7 | — | 64.0 | — |
| `jReadId` | `size=8` | 31.4 ± 5.5 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 132.7 ± 4.4 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 129.4 ± 1.7 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 136.2 ± 3.0 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 5,534.2 ± 55.2 | — | 41,889.6 | — |
| `jReplaceId` | `size=64` | 686.8 ± 5.6 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 155.2 ± 3.2 | — | 960.0 | — |
| `jSumPrices` | `size=512` | 65,685.7 ± 1,176.0 | — | 63,671.8 | — |
| `jSumPrices` | `size=64` | 8,506.2 ± 307.7 | — | 8,120.2 | — |
| `jSumPrices` | `size=8` | 1,100.2 ± 25.0 | — | 1,176.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 84.8 ± 3.5 | — | 320.0 | — |
| `MapDrillModify` | `-` | 28.4 ± 0.5 | — | 216.0 | — |
| `MapGet` | `-` | 1.8 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 65.9 ± 1.7 | — | 216.0 | — |
| `handEnvUse` | `-` | 80.7 ± 2.5 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 27.0 ± 1.1 | — | 216.0 | — |
| `handMapGet` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 60.0 ± 3.2 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 3.6 ± 0.1 | 3.5 ± 0.1 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 23.3 ± 0.8 | 21.9 ± 0.5 | 152.0 | 176.0 |
| `Replace` | `-` | 3.6 ± 0.2 | 3.5 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 15,249.7 ± 1,327.8 | — | 43,036.0 | — |
| `Fold_powerEach` | `size=256` | 2,715.7 ± 42.4 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 335.2 ± 29.5 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 54.3 ± 1.3 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 55,171.0 ± 1,280.6 | — | 331,115.0 | — |
| `Modify_multiFocus` | `size=256` | 12,222.9 ± 448.0 | — | 76,133.8 | — |
| `Modify_multiFocus` | `size=32` | 1,578.7 ± 23.3 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 166.6 ± 2.6 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 29,567.5 ± 891.3 | — | 115,175.7 | — |
| `Modify_powerEach` | `size=256` | 6,295.7 ± 540.0 | — | 26,080.4 | — |
| `Modify_powerEach` | `size=32` | 854.2 ± 42.2 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 128.5 ± 1.7 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,813.1 ± 113.1 | — | 65,578.3 | — |
| `naive_listMap` | `size=256` | 2,069.6 ± 55.0 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 259.6 ± 2.6 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 32.8 ± 0.7 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,316.5 ± 274.5 | — | 16,129.1 | — |
| `naive_sumQty` | `size=256` | 665.6 ± 23.7 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 63.5 ± 2.0 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 5.4 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 26.4 ± 0.4 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 108.0 ± 2.7 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 8.6 ± 0.5 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 23.8 ± 0.8 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.5 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 23.0 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 8.3 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 15.8 ± 0.7 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 184.5 ± 6.2 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 42.8 ± 0.9 | — | 184.0 | — |
| `buildAndUse` | `-` | 747.7 ± 27.3 | — | 2,888.0 | — |
| `reuseUse` | `-` | 661.2 ± 15.7 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 13.5 ± 0.2 | 15.2 ± 0.5 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 0.8 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 30.2 ± 0.6 | 47.2 ± 0.6 | 136.0 | 304.0 |
| `Modify_6` | `-` | 70.0 ± 1.4 | 82.4 ± 2.0 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 30.0 ± 1.2 | 10.2 ± 0.3 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 11.6 ± 0.2 | 12.4 ± 0.7 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 0.8 ± 0.0 | 1.1 ± 0.1 | 0.0 | 0.0 |
| `Replace_0` | `-` | 3.7 ± 0.2 | 3.5 ± 0.1 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 7.6 ± 0.4 | 7.2 ± 0.2 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 8.6 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyNames` | `size=512` | 32,945.2 ± 847.4 | — | 169,650.1 | — |
| `ModifyNames` | `size=64` | 4,021.5 ± 45.9 | — | 20,800.1 | — |
| `ModifyNames` | `size=8` | 475.2 ± 23.6 | — | 2,637.3 | — |
| `ModifyStreet` | `size=512` | 89.5 ± 1.7 | — | 344.0 | — |
| `ModifyStreet` | `size=64` | 90.5 ± 1.2 | — | 344.0 | — |
| `ModifyStreet` | `size=8` | 90.3 ± 3.0 | — | 344.0 | — |
| `ReadStreet` | `size=512` | 25.9 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 26.3 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 25.9 ± 0.2 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 80,618.1 ± 1,788.1 | — | 382,783.1 | — |
| `monocleModifyNames` | `size=64` | 7,277.1 ± 109.3 | — | 39,840.2 | — |
| `monocleModifyNames` | `size=8` | 1,110.4 ± 14.0 | — | 5,405.3 | — |
| `monocleModifyStreet` | `size=512` | 36,917.5 ± 529.9 | — | 169,073.7 | — |
| `monocleModifyStreet` | `size=64` | 4,880.4 ± 71.0 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 674.6 ± 29.2 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 18,657.6 ± 873.0 | — | 69,780.5 | — |
| `monocleReadStreet` | `size=64` | 3,219.4 ± 43.2 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 329.2 ± 4.8 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 46,931.2 ± 1,286.0 | — | 226,289.4 | — |
| `naiveModifyNames` | `size=64` | 5,731.0 ± 84.9 | — | 27,928.2 | — |
| `naiveModifyNames` | `size=8` | 779.0 ± 22.2 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 35,899.0 ± 555.0 | — | 169,048.4 | — |
| `naiveModifyStreet` | `size=64` | 4,814.2 ± 131.8 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 659.4 ± 22.0 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 18,336.9 ± 265.5 | — | 69,780.4 | — |
| `naiveReadStreet` | `size=64` | 3,158.7 ± 83.0 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 322.8 ± 6.6 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 148,659.4 ± 3,554.0 | — | 622,167.2 | — |
| `Names` | `size=64` | 18,496.0 ± 365.2 | — | 78,777.9 | — |
| `Names` | `size=8` | 2,610.0 ± 94.1 | — | 10,944.1 | — |
| `NamesIor` | `size=512` | 167,170.3 ± 8,300.4 | — | 691,686.0 | — |
| `NamesIor` | `size=64` | 21,110.9 ± 432.7 | — | 87,479.6 | — |
| `NamesIor` | `size=8` | 2,898.2 ± 116.8 | — | 11,560.1 | — |
| `Street` | `size=512` | 645.5 ± 14.1 | — | 2,720.5 | — |
| `Street` | `size=64` | 632.8 ± 13.0 | — | 2,720.1 | — |
| `Street` | `size=8` | 649.8 ± 13.9 | — | 2,720.0 | — |
| `StreetIor` | `size=512` | 644.2 ± 16.5 | — | 2,736.5 | — |
| `StreetIor` | `size=64` | 656.6 ± 28.6 | — | 2,736.1 | — |
| `StreetIor` | `size=8` | 636.0 ± 22.7 | — | 2,736.0 | — |
| `directNames` | `size=512` | 153,554.9 ± 3,689.1 | — | 613,923.1 | — |
| `directNames` | `size=64` | 19,352.8 ± 420.9 | — | 76,658.0 | — |
| `directNames` | `size=8` | 2,594.3 ± 39.4 | — | 10,616.1 | — |
| `directStreet` | `size=512` | 688.6 ± 23.7 | — | 2,728.5 | — |
| `directStreet` | `size=64` | 701.0 ± 31.5 | — | 2,736.1 | — |
| `directStreet` | `size=8` | 690.8 ± 40.3 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 145,555.9 ± 3,035.1 | — | 609,839.3 | — |
| `hcursorNames` | `size=64` | 18,669.6 ± 530.9 | — | 77,298.0 | — |
| `hcursorNames` | `size=8` | 2,536.4 ± 81.8 | — | 10,736.1 | — |
| `hcursorStreet` | `size=512` | 773.0 ± 29.3 | — | 3,008.6 | — |
| `hcursorStreet` | `size=64` | 767.0 ± 26.2 | — | 3,032.1 | — |
| `hcursorStreet` | `size=8` | 752.3 ± 38.5 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 208,953.1 ± 7,300.0 | — | 1,121,780.4 | — |
| `monocleNames` | `size=64` | 21,436.9 ± 847.0 | — | 132,783.3 | — |
| `monocleNames` | `size=8` | 3,406.3 ± 57.8 | — | 19,546.7 | — |
| `monocleStreet` | `size=512` | 158,536.7 ± 5,861.5 | — | 908,042.5 | — |
| `monocleStreet` | `size=64` | 16,986.6 ± 356.3 | — | 113,830.9 | — |
| `monocleStreet` | `size=8` | 2,921.4 ± 61.7 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 166,824.9 ± 5,726.8 | — | 965,280.1 | — |
| `naiveNames` | `size=64` | 17,950.0 ± 587.6 | — | 120,846.9 | — |
| `naiveNames` | `size=8` | 3,025.2 ± 142.0 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 155,242.5 ± 2,836.8 | — | 908,051.0 | — |
| `naiveStreet` | `size=64` | 16,873.5 ± 922.4 | — | 113,796.2 | — |
| `naiveStreet` | `size=8` | 2,822.6 ± 29.6 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 5,637.3 ± 179.9 | — | 42,029.1 | — |
| `ModifyStreet` | `size=64` | 867.5 ± 11.3 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 213.3 ± 7.0 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 129.7 ± 3.0 | — | 128.1 | — |
| `ReadStreet` | `size=64` | 129.2 ± 4.3 | — | 136.0 | — |
| `ReadStreet` | `size=8` | 126.6 ± 3.0 | — | 128.0 | — |
| `SumPrices` | `size=512` | 62,896.9 ± 1,693.3 | — | 63,713.1 | — |
| `SumPrices` | `size=64` | 8,290.5 ± 241.8 | — | 8,121.0 | — |
| `SumPrices` | `size=8` | 1,074.1 ± 33.6 | — | 1,176.0 | — |
| `monocleModifyStreet` | `size=512` | 111,823.5 ± 2,638.7 | — | 333,477.8 | — |
| `monocleModifyStreet` | `size=64` | 12,865.8 ± 408.2 | — | 30,081.3 | — |
| `monocleModifyStreet` | `size=8` | 1,952.0 ± 39.9 | — | 4,664.0 | — |
| `monocleReadStreet` | `size=512` | 60,909.5 ± 1,101.8 | — | 193,204.1 | — |
| `monocleReadStreet` | `size=64` | 7,620.1 ± 187.2 | — | 24,704.8 | — |
| `monocleReadStreet` | `size=8` | 1,130.4 ± 30.2 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 358,585.3 ± 13,391.0 | — | 1,178,386.9 | — |
| `monocleSumPrices` | `size=64` | 10,800.8 ± 281.5 | — | 45,825.1 | — |
| `monocleSumPrices` | `size=8` | 1,702.9 ± 37.7 | — | 6,392.0 | — |
| `naiveModifyStreet` | `size=512` | 115,186.2 ± 1,523.9 | — | 333,467.3 | — |
| `naiveModifyStreet` | `size=64` | 13,180.0 ± 203.3 | — | 30,057.3 | — |
| `naiveModifyStreet` | `size=8` | 2,067.2 ± 29.7 | — | 4,640.0 | — |
| `naiveReadStreet` | `size=512` | 62,442.3 ± 845.8 | — | 193,205.4 | — |
| `naiveReadStreet` | `size=64` | 7,955.3 ± 103.1 | — | 24,704.8 | — |
| `naiveReadStreet` | `size=8` | 1,201.8 ± 19.2 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 63,583.6 ± 693.9 | — | 230,094.4 | — |
| `naiveSumPrices` | `size=64` | 8,365.4 ± 95.7 | — | 29,336.9 | — |
| `naiveSumPrices` | `size=8` | 1,242.2 ± 28.5 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 31,538.0 ± 814.3 | — | 788.3 | — |
| `nativeReadStreet` | `size=64` | 4,278.7 ± 119.8 | — | 760.5 | — |
| `nativeReadStreet` | `size=8` | 728.8 ± 17.8 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 53,956.0 ± 1,966.9 | — | 147,834.2 | — |
| `nativeSumPrices` | `size=64` | 6,410.4 ± 213.1 | — | 18,720.7 | — |
| `nativeSumPrices` | `size=8` | 901.0 ± 21.3 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,308.7 ± 93.4 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 214.4 ± 5.6 | — | 568.0 | — |
| `EachModify` | `size=8` | 35.0 ± 0.6 | — | 120.0 | — |
| `handMap` | `size=512` | 1,719.4 ± 42.6 | — | 8,248.0 | — |
| `handMap` | `size=64` | 139.5 ± 4.8 | — | 296.0 | — |
| `handMap` | `size=8` | 18.0 ± 0.4 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 80,997.4 ± 1,980.4 | — | 491,600.2 | — |
| `EverywhereVarName` | `n=512` | 10,781.0 ± 465.4 | — | 61,449.1 | — |
| `EverywhereVarName` | `n=64` | 1,313.0 ± 63.1 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 99,605.7 ± 3,317.9 | — | 568,099.1 | — |
| `EverywhereVarNameGeneric` | `n=512` | 14,276.2 ± 334.8 | — | 76,481.5 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,574.2 ± 25.4 | — | 8,896.0 | — |
| `TransformDeep` | `n=4096` | 131,574.8 ± 2,129.4 | — | 454,999.8 | — |
| `TransformDeep` | `n=512` | 5,131.1 ± 164.3 | — | 20,520.5 | — |
| `TransformDeep` | `n=64` | 595.9 ± 9.2 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 72,466.9 ± 1,168.9 | 118,446.1 ± 3,410.8 | 360,500.7 | 753,702.2 |
| `TransformExpr` | `n=512` | 9,568.3 ± 319.8 | 11,296.6 ± 482.7 | 45,057.0 | 69,585.2 |
| `TransformExpr` | `n=64` | 1,048.2 ± 30.8 | 1,809.7 ± 36.2 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 153,210.4 ± 3,254.7 | — | 764,359.5 | — |
| `TransformMDeep` | `n=512` | 17,698.3 ± 700.5 | — | 82,145.8 | — |
| `TransformMDeep` | `n=64` | 1,324.4 ± 359.7 | — | 5,826.7 | — |
| `TransformMExpr` | `n=4096` | 117,783.4 ± 5,923.1 | 130,539.7 ± 14,705.4 | 566,446.9 | 861,871.0 |
| `TransformMExpr` | `n=512` | 16,775.4 ± 1,963.2 | 17,718.7 ± 3,066.4 | 87,100.4 | 97,641.8 |
| `TransformMExpr` | `n=64` | 2,078.8 ± 179.4 | 2,298.6 ± 239.0 | 8,792.0 | 12,328.0 |
| `UniverseDeep` | `n=4096` | 106,032.5 ± 3,954.4 | — | 360,701.2 | — |
| `UniverseDeep` | `n=512` | 10,832.5 ± 436.0 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,529.7 ± 65.1 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 76,993.2 ± 5,586.7 | 4,119,260.2 ± 302,254.1 | 295,032.0 | 4,688,672.6 |
| `UniverseExpr` | `n=512` | 9,569.7 ± 81.6 | 262,487.2 ± 5,865.0 | 36,929.0 | 475,018.8 |
| `UniverseExpr` | `n=64` | 1,171.2 ± 9.1 | 23,728.0 ± 753.9 | 4,640.0 | 45,424.5 |
| `UniverseJson` | `n=4096` | 146,561.1 ± 3,762.1 | 4,334,644.4 ± 225,076.7 | 393,362.7 | 6,490,691.7 |
| `UniverseJson` | `n=512` | 16,926.7 ± 279.1 | 307,029.0 ± 9,815.9 | 49,193.7 | 699,927.5 |
| `UniverseJson` | `n=64` | 1,926.9 ± 44.0 | 29,923.1 ± 1,344.2 | 6,152.0 | 73,208.6 |
| `visitorTransformDeep` | `n=4096` | 28,814.9 ± 572.9 | — | 163,877.0 | — |
| `visitorTransformDeep` | `n=512` | 3,559.7 ± 151.4 | — | 20,496.4 | — |
| `visitorTransformDeep` | `n=64` | 400.2 ± 8.6 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 55,531.9 ± 1,844.5 | — | 360,464.4 | — |
| `visitorTransformExpr` | `n=512` | 6,184.5 ± 83.6 | — | 45,032.6 | — |
| `visitorTransformExpr` | `n=64` | 827.5 ± 15.7 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 44,794.0 ± 10,440.2 | — | 284,059.3 | — |
| `visitorTransformMDeep` | `n=512` | 4,516.9 ± 331.9 | — | 28,704.5 | — |
| `visitorTransformMDeep` | `n=64` | 542.2 ± 16.4 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 65,955.4 ± 2,202.8 | — | 447,848.0 | — |
| `visitorTransformMExpr` | `n=512` | 7,502.3 ± 212.5 | — | 50,488.8 | — |
| `visitorTransformMExpr` | `n=64` | 1,003.5 ± 77.7 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 50,305.3 ± 1,473.0 | — | 196,700.6 | — |
| `visitorUniverseDeep` | `n=512` | 5,637.2 ± 137.5 | — | 24,632.6 | — |
| `visitorUniverseDeep` | `n=64` | 616.4 ± 19.2 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 53,832.6 ± 995.1 | — | 196,655.2 | — |
| `visitorUniverseExpr` | `n=512` | 6,461.3 ± 176.4 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 634.1 ± 17.8 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 73,475.4 ± 1,679.0 | — | 196,685.5 | — |
| `visitorUniverseJson` | `n=512` | 7,796.0 ± 207.4 | — | 24,600.8 | — |
| `visitorUniverseJson` | `n=64` | 1,192.6 ± 35.4 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.2 ± 0.1 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 12.0 ± 0.5 | — | 64.0 | — |
| `handChildrenMany` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.3 ± 0.1 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.5 ± 0.6 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 10,675.0 ± 257.2 | — | 41,413.0 | — |
| `Modify_powerEach` | `size=16` | 186.1 ± 5.2 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,844.1 ± 150.4 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 83.8 ± 0.6 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 43,741.0 ± 1,814.3 | — | 164,359.2 | — |
| `Modify_powerEach` | `size=64` | 595.2 ± 18.6 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 55,363.8 ± 1,992.7 | — | 279,429.5 | — |
| `monocle_powerEach` | `size=16` | 534.4 ± 7.0 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 17,918.0 ± 555.3 | — | 107,330.8 | — |
| `monocle_powerEach` | `size=4` | 140.4 ± 1.5 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 204,431.8 ± 5,992.1 | — | 967,884.9 | — |
| `monocle_powerEach` | `size=64` | 2,271.7 ± 29.3 | — | 14,514.7 | — |
| `naive_powerEach` | `size=1024` | 5,256.7 ± 110.0 | — | 28,730.5 | — |
| `naive_powerEach` | `size=16` | 77.2 ± 3.5 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,364.0 ± 25.5 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 21.7 ± 0.6 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 22,769.7 ± 354.6 | — | 114,781.1 | — |
| `naive_powerEach` | `size=64` | 351.6 ± 5.6 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 52,275.9 ± 1,422.9 | — | 210,537.8 | — |
| `Modify_nested` | `size=16` | 1,021.2 ± 38.6 | — | 4,768.0 | — |
| `Modify_nested` | `size=256` | 14,985.6 ± 385.4 | — | 53,769.4 | — |
| `Modify_nested` | `size=4` | 462.7 ± 13.7 | — | 2,208.0 | — |
| `Modify_nested` | `size=64` | 3,918.1 ± 160.8 | — | 14,592.4 | — |
| `monocle_nested` | `size=1024` | 226,354.0 ± 6,521.7 | — | 1,118,812.1 | — |
| `monocle_nested` | `size=16` | 2,481.0 ± 57.1 | — | 15,776.1 | — |
| `monocle_nested` | `size=256` | 74,782.9 ± 1,391.8 | — | 430,204.1 | — |
| `monocle_nested` | `size=4` | 939.8 ± 51.5 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 8,738.2 ± 333.7 | — | 58,886.3 | — |
| `naive_nested` | `size=1024` | 20,624.5 ± 247.0 | — | 115,069.6 | — |
| `naive_nested` | `size=16` | 317.1 ± 9.1 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,208.2 ± 212.1 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 98.5 ± 3.5 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,281.9 ± 43.3 | — | 7,512.1 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,361.2 ± 32.1 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 20,307.6 ± 190.1 | — | 104,672.5 | — |
| `Modify_sparse` | `size=32` | 311.2 ± 15.1 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,380.0 ± 171.3 | — | 24,785.5 | — |
| `Modify_sparse` | `size=8` | 93.5 ± 1.1 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 4,209.7 ± 61.0 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 99,219.5 ± 1,622.3 | — | 523,144.1 | — |
| `monocle_sparse` | `size=32` | 1,246.1 ± 41.0 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 30,607.5 ± 1,491.2 | — | 166,682.9 | — |
| `monocle_sparse` | `size=8` | 311.2 ± 17.7 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 350.6 ± 14.7 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 3,981.1 ± 50.5 | — | 24,611.5 | — |
| `naive_sparse` | `size=32` | 87.2 ± 1.5 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,211.7 ± 19.7 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 18.7 ± 0.2 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.6 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.6 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 0.7 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.4 ± 0.1 | 2.6 ± 0.3 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.2 ± 0.1 | 2.1 ± 0.1 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.2 ± 0.0 | 2.1 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.5 ± 0.2 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 19.7 ± 1.0 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 34.6 ± 1.0 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.2 ± 0.1 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.4 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 10.2 ± 0.2 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 85,516.9 ± 3,256.9 | — | 589,712.6 | — |
| `Cata` | `-` | 39,806.2 ± 1,204.4 | — | 99,288.3 | — |
| `Hylo` | `-` | 76,947.5 ± 878.0 | — | 295,848.5 | — |
| `TypedAna` | `-` | 58,056.2 ± 2,521.6 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 245,217.7 ± 6,640.8 | — | 820,449.7 | — |
| `TypedAnaMId` | `-` | 172,255.6 ± 4,999.5 | — | 328,785.2 | — |
| `TypedAnaMOption` | `-` | 171,314.6 ± 3,491.9 | — | 328,801.2 | — |
| `TypedApo` | `-` | 84,548.6 ± 5,886.8 | — | 458,712.6 | — |
| `TypedApoMEval` | `-` | 339,866.6 ± 7,611.3 | — | 2,131,010.4 | — |
| `TypedApoMId` | `-` | 211,651.7 ± 10,083.0 | — | 590,897.5 | — |
| `TypedApoMOption` | `-` | 217,701.3 ± 10,356.9 | — | 590,913.5 | — |
| `TypedCata` | `-` | 65,488.5 ± 609.7 | — | 164,848.5 | — |
| `TypedCataMEval` | `-` | 301,534.7 ± 8,662.7 | — | 625,010.1 | — |
| `TypedCataMId` | `-` | 163,336.2 ± 4,117.9 | — | 165,977.2 | — |
| `TypedCataMOption` | `-` | 161,272.0 ± 3,154.6 | — | 165,993.1 | — |
| `TypedElgot` | `-` | 59,165.6 ± 1,957.5 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 278,123.9 ± 9,246.2 | — | 919,722.0 | — |
| `TypedElgotMId` | `-` | 162,398.3 ± 5,095.4 | — | 231,497.1 | — |
| `TypedElgotMOption` | `-` | 173,672.1 ± 2,405.3 | — | 231,513.2 | — |
| `TypedFutu` | `-` | 86,313.1 ± 3,771.8 | — | 458,712.6 | — |
| `TypedFutuMEval` | `-` | 264,657.1 ± 5,844.2 | — | 940,585.9 | — |
| `TypedFutuMId` | `-` | 217,205.3 ± 4,136.0 | — | 459,841.5 | — |
| `TypedFutuMOption` | `-` | 215,197.0 ± 3,655.7 | — | 459,857.5 | — |
| `TypedHisto` | `-` | 60,073.8 ± 1,626.6 | — | 361,432.4 | — |
| `TypedHistoMEval` | `-` | 380,927.1 ± 6,164.6 | — | 2,099,378.7 | — |
| `TypedHistoMId` | `-` | 225,405.1 ± 2,108.4 | — | 460,841.6 | — |
| `TypedHistoMOption` | `-` | 229,098.4 ± 7,677.8 | — | 460,857.6 | — |
| `TypedHylo` | `-` | 68,855.8 ± 3,481.4 | — | 328,664.5 | — |
| `TypedHyloMEval` | `-` | 335,421.6 ± 5,111.3 | — | 1,083,578.4 | — |
| `TypedHyloMId` | `-` | 171,086.1 ± 3,171.6 | — | 165,977.2 | — |
| `TypedHyloMOption` | `-` | 173,693.5 ± 6,771.2 | — | 165,993.2 | — |
| `TypedMutu` | `-` | 66,125.9 ± 2,281.7 | — | 362,440.5 | — |
| `TypedPara` | `-` | 60,605.5 ± 3,027.4 | — | 361,432.4 | — |
| `TypedParaMEval` | `-` | 345,065.8 ± 13,104.3 | — | 2,001,098.4 | — |
| `TypedParaMId` | `-` | 189,355.7 ± 6,052.9 | — | 362,561.3 | — |
| `TypedParaMOption` | `-` | 193,747.4 ± 4,525.8 | — | 362,577.4 | — |
| `TypedZygo` | `-` | 80,835.5 ± 1,468.9 | — | 526,256.6 | — |
| `drosteAna` | `-` | 51,354.9 ± 5,643.4 | — | 327,632.4 | — |
| `drosteCata` | `-` | 41,079.6 ± 937.2 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 53,752.0 ± 2,223.2 | — | 328,640.4 | — |
| `handAna` | `-` | 30,892.1 ± 651.4 | — | 163,816.2 | — |
| `handCata` | `-` | 9,892.1 ± 321.1 | — | 0.1 | — |
| `handHylo` | `-` | 7,401.2 ± 122.9 | — | 0.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.4 ± 0.1 | 2.4 ± 0.1 | 24.0 | 24.0 |
| `Modify_3` | `-` | 9.8 ± 0.3 | 23.3 ± 1.4 | 72.0 | 168.0 |
| `Modify_6` | `-` | 19.0 ± 0.6 | 45.2 ± 1.4 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.1 ± 0.0 | 3.2 ± 0.1 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 4,393.4 ± 50.4 | — | 20,200.7 | — |
| `FoldNested` | `size=64` | 482.6 ± 8.9 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 41.7 ± 1.9 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,771.4 ± 81.1 | 26,641.3 ± 615.1 | 12,312.3 | 162,564.2 |
| `FoldPrices` | `size=64` | 159.0 ± 2.1 | 2,392.5 ± 100.6 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 20.2 ± 0.5 | 287.1 ± 11.0 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 6,925.0 ± 82.7 | 31,300.3 ± 642.7 | 36,897.1 | 176,888.6 |
| `Modify` | `size=64` | 801.0 ± 27.4 | 2,170.6 ± 60.6 | 4,640.0 | 14,408.1 |
| `Modify` | `size=8` | 87.2 ± 7.0 | 251.9 ± 5.0 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 6.9 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 88.4 ± 2.6 | — | 472.0 | — |
| `ServiceGet` | `-` | 3.9 ± 0.1 | — | 0.0 | — |
| `ServiceReplace` | `-` | 72.5 ± 0.7 | — | 400.0 | — |
| `handDrillGet` | `-` | 11.2 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 98.2 ± 1.0 | — | 592.0 | — |
| `handServiceGet` | `-` | 11.2 ± 0.3 | — | 120.0 | — |
| `handServiceReplace` | `-` | 87.8 ± 1.1 | — | 520.0 | — |

