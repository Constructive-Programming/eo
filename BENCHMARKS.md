# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `1c24e9bbc21dbfa91ad07b75855741b8243378b6` · date: `2026-12-11` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.5 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 1.2 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.5 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 8.1 ± 0.2 | 5.2 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 15.9 ± 0.5 | 12.9 ± 0.3 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.5 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.5 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 79.0 ± 2.1 | — | 720.0 | — |
| `ModifyCountry` | `-` | 187.5 ± 7.3 | — | 928.0 | — |
| `ModifyPartner` | `-` | 216.8 ± 2.3 | — | 984.0 | — |
| `ReadCountry` | `-` | 112.0 ± 8.3 | — | 520.0 | — |
| `ReadPartner` | `-` | 117.5 ± 4.2 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 176.7 ± 3.8 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 1,542.5 ± 61.1 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 1,819.9 ± 46.0 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 2,897.7 ± 64.7 | — | 14,088.0 | — |
| `naiveReadCountry` | `-` | 866.5 ± 24.9 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,148.9 ± 22.1 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 491.7 ± 12.4 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 340.7 ± 9.5 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 219.2 ± 3.7 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 251.1 ± 9.5 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 796.5 ± 18.3 | — | 3,696.0 | — |
| `freshDecodeRecord` | `-` | 761.7 ± 16.1 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 1.6 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 29.6 ± 0.3 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 324.2 ± 5.4 | — | 568.0 | — |
| `handwritten_stream` | `-` | 101.4 ± 3.2 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 386.3 ± 10.3 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 1,782.9 ± 27.9 | — | 4,664.0 | — |
| `ClickToJson` | `-` | 1,208.5 ± 38.8 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 442.0 ± 6.5 | — | 2,040.0 | — |
| `WideToJson` | `-` | 302.7 ± 15.8 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 846.2 ± 59.5 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 1,552.2 ± 27.7 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 605.0 ± 10.5 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 985.8 ± 23.3 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 194.4 ± 7.2 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 170.4 ± 10.9 | — | 693.4 | — |
| `circeStrictFull` | `-` | 193.8 ± 5.5 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 380.4 ± 12.1 | — | 2,432.1 | — |
| `jsoniterDefaultsFull` | `-` | 725.3 ± 17.6 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 171.9 ± 4.9 | — | 640.0 | — |
| `jsoniterStrictFull` | `-` | 715.1 ± 24.6 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 354.5 ± 14.4 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 368.7 ± 7.6 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 107.5 ± 2.7 | — | 832.0 | — |
| `decode_native` | `-` | 9.4 ± 0.1 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 103.2 ± 1.2 | — | 832.0 | — |
| `encode_bridged` | `-` | 127.3 ± 2.8 | — | 1,224.0 | — |
| `encode_native` | `-` | 7.1 ± 0.2 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 122.6 ± 3.1 | — | 1,229.3 | — |
| `fieldGet_bridged` | `-` | 54.6 ± 1.9 | — | 437.3 | — |
| `fieldGet_native` | `-` | 53.4 ± 1.1 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 192.5 ± 8.0 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 88.8 ± 1.7 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 10.3 ± 0.3 | — | 72.0 | — |
| `FirstModify` | `-` | 5.2 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 5.2 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 1.8 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 1.8 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 1.8 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 11.1 ± 0.2 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 11.3 ± 0.2 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 10.9 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 10.9 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 2.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 18.8 ± 0.8 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 17.2 ± 0.4 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 2.9 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 2.6 ± 0.1 | — | 40.0 | — |
| `modifyDirect` | `-` | 2.2 ± 0.1 | — | 40.0 | — |
| `modifyFCap` | `-` | 5.0 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 9.5 ± 0.4 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 8.9 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 4.9 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 62.7 ± 2.1 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 61.7 ± 1.2 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 60.4 ± 0.8 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 60.7 ± 0.9 | — | 472.0 | — |
| `modifyFExt` | `-` | 8.8 ± 0.4 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 3.7 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 13.7 ± 0.4 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 16.7 ± 0.5 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 13.3 ± 0.6 | — | 160.0 | — |
| `GetterRead` | `-` | 7.6 ± 0.3 | — | 48.0 | — |
| `Patch` | `-` | 3.4 ± 0.2 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 8.8 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 11.7 ± 0.2 | — | 160.0 | — |
| `TransformFocus` | `-` | 733.8 ± 24.6 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 969.9 ± 35.9 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 812.7 ± 36.9 | — | 7,376.0 | — |
| `TransformFocusWrite` | `-` | 6.0 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 13.0 ± 0.2 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 12.7 ± 0.3 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 18.9 ± 0.4 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 15.7 ± 0.5 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 6.5 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 2.5 ± 0.1 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 7.3 ± 0.3 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 9.5 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 745.9 ± 20.0 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 810.9 ± 31.4 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,005.6 ± 41.1 | — | 10,578.7 | — |
| `chimneyTransformFocusWrite` | `-` | 2.2 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 13.9 ± 0.3 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 7.9 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 9.2 ± 0.2 | — | 144.0 | — |
| `handCodecModify` | `-` | 8.6 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.4 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 2.3 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.2 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.3 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 216.8 ± 5.3 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 292.4 ± 11.4 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 234.3 ± 9.3 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 2.1 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 10.3 ± 0.4 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 2.6 ± 0.1 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 281.2 ± 9.6 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 278.9 ± 12.2 | — | 744.0 | — |
| `encode_hand` | `-` | 75.2 ± 1.2 | — | 768.0 | — |
| `encode_positional` | `-` | 3,135.6 ± 59.6 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 3,833.2 ± 158.9 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 2.9 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 8.3 ± 0.1 | — | 184.0 | — |
| `buildLens6` | `-` | 15.4 ± 0.2 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 10.3 ± 0.3 | — | 240.0 | — |
| `condHand` | `-` | 522.5 ± 18.4 | — | 2,736.0 | — |
| `condImplied` | `-` | 532.1 ± 11.9 | — | 2,800.0 | — |
| `condLifted` | `-` | 545.5 ± 10.3 | — | 2,872.0 | — |
| `condOptHand` | `-` | 2.7 ± 0.1 | — | 40.0 | — |
| `condOptImplied` | `-` | 4.8 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 5.4 ± 0.5 | — | 40.0 | — |
| `condPrism` | `-` | 514.2 ± 8.2 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 559.2 ± 11.1 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 12.9 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 15.3 ± 0.3 | — | 112.0 | — |
| `kitGenericRead` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 10.8 ± 0.3 | — | 112.0 | — |
| `reuseLeaf` | `-` | 1.5 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 9.2 ± 0.3 | — | 40.0 | — |
| `reuseLens3` | `-` | 24.3 ± 0.5 | — | 72.0 | — |
| `reuseLens6` | `-` | 67.9 ± 1.1 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 25.6 ± 0.7 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 709.1 ± 33.4 | 693.1 ± 32.6 | 7,936.1 | 7,936.1 |
| `FoldMap` | `size=64` | 90.5 ± 1.7 | 87.9 ± 1.3 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 10.6 ± 0.1 | 10.3 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 1,536.7 ± 28.1 | 1,585.6 ± 39.0 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 86.4 ± 2.1 | 85.0 ± 0.6 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 11.9 ± 0.3 | 11.6 ± 0.2 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 1.9 ± 0.0 | — | 24.0 | — |
| `genPairLensModify` | `-` | 1.9 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 1.1 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 1.6 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 1.5 ± 0.1 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 1.1 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 1.6 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.3 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 1.2 ± 0.0 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 1.4 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 0.9 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 1.2 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.4 ± 0.0 | 0.2 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 8.5 ± 0.2 | 4.1 ± 0.2 | 0.0 | 0.0 |
| `Get_6` | `-` | 16.4 ± 0.2 | 12.4 ± 0.3 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.4 ± 0.0 | 0.2 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.9 ± 0.0 | 2.0 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 1.6 ± 0.0 | 1.7 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 214,685.1 ± 7,106.1 | — | 1,066,685.1 | — |
| `cModifyId` | `size=64` | 27,903.5 ± 572.3 | — | 136,275.3 | — |
| `cModifyId` | `size=8` | 4,745.3 ± 170.9 | — | 20,712.0 | — |
| `cReadId` | `size=512` | 100,740.5 ± 1,369.9 | — | 797,949.8 | — |
| `cReadId` | `size=64` | 13,291.4 ± 333.4 | — | 101,336.4 | — |
| `cReadId` | `size=8` | 2,038.7 ± 38.0 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 102,368.9 ± 3,739.3 | — | 797,949.9 | — |
| `cReadStreet` | `size=64` | 13,050.0 ± 148.7 | — | 101,336.4 | — |
| `cReadStreet` | `size=8` | 2,052.7 ± 41.8 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 215,343.3 ± 3,323.7 | — | 1,066,637.2 | — |
| `cReplaceId` | `size=64` | 27,723.0 ± 636.9 | — | 136,235.0 | — |
| `cReplaceId` | `size=8` | 4,555.7 ± 146.4 | — | 20,664.0 | — |
| `cSumPrices` | `size=512` | 190,905.8 ± 7,192.3 | — | 1,242,782.3 | — |
| `cSumPrices` | `size=64` | 23,554.8 ± 986.1 | — | 158,104.7 | — |
| `cSumPrices` | `size=8` | 3,261.2 ± 58.2 | — | 22,840.0 | — |
| `jMiss` | `size=512` | 101.2 ± 2.1 | — | 0.0 | — |
| `jMiss` | `size=64` | 100.8 ± 1.4 | — | 0.0 | — |
| `jMiss` | `size=8` | 102.3 ± 3.0 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 100.3 ± 2.0 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 101.4 ± 2.2 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 95.8 ± 1.3 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 100.8 ± 1.5 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 103.0 ± 1.6 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 100.3 ± 1.4 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 101.4 ± 1.9 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 101.9 ± 4.6 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 99.6 ± 3.6 | — | 0.0 | — |
| `jModifyId` | `size=512` | 1,857.2 ± 66.3 | — | 41,920.5 | — |
| `jModifyId` | `size=64` | 255.3 ± 12.0 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 68.6 ± 3.1 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 29.4 ± 2.1 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 27.5 ± 0.6 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 27.8 ± 0.6 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 68,167.0 ± 3,083.3 | — | 132,160.6 | — |
| `jModifyPrices` | `size=64` | 8,475.2 ± 176.1 | — | 16,664.2 | — |
| `jModifyPrices` | `size=8` | 1,099.0 ± 37.0 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 24.3 ± 2.1 | — | 48.0 | — |
| `jReadId` | `size=64` | 23.7 ± 1.6 | — | 48.0 | — |
| `jReadId` | `size=8` | 24.9 ± 3.1 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 113.2 ± 5.9 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 111.7 ± 4.8 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 115.5 ± 3.2 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 1,844.6 ± 26.9 | — | 41,888.5 | — |
| `jReplaceId` | `size=64` | 246.0 ± 5.9 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 64.0 ± 2.2 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 45,957.8 ± 3,854.2 | — | 24,638.1 | — |
| `jSumAbsentStrict` | `size=64` | 5,359.8 ± 85.5 | — | 3,104.2 | — |
| `jSumAbsentStrict` | `size=8` | 748.5 ± 14.8 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 48,978.2 ± 568.8 | — | 51,346.8 | — |
| `jSumPrices` | `size=64` | 6,276.4 ± 155.0 | — | 6,536.2 | — |
| `jSumPrices` | `size=8` | 785.9 ± 18.5 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 57.9 ± 2.1 | — | 320.0 | — |
| `MapDrillModify` | `-` | 21.7 ± 0.4 | — | 216.0 | — |
| `MapGet` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 50.9 ± 0.9 | — | 216.0 | — |
| `handEnvUse` | `-` | 56.4 ± 1.7 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 20.1 ± 1.2 | — | 216.0 | — |
| `handMapGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 48.1 ± 2.3 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.5 ± 0.0 | 0.6 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 2.1 ± 0.0 | 2.3 ± 0.1 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 17.4 ± 0.7 | 17.5 ± 0.3 | 152.0 | 176.0 |
| `Replace` | `-` | 1.7 ± 0.0 | 1.8 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 9,467.0 ± 172.4 | — | 43,034.5 | — |
| `Fold_powerEach` | `size=256` | 1,936.2 ± 56.2 | — | 9,240.1 | — |
| `Fold_powerEach` | `size=32` | 200.7 ± 4.9 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 37.4 ± 0.8 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 32,573.1 ± 1,046.3 | — | 331,096.2 | — |
| `Modify_multiFocus` | `size=256` | 7,092.8 ± 144.5 | — | 76,128.5 | — |
| `Modify_multiFocus` | `size=32` | 946.1 ± 49.9 | — | 8,642.7 | — |
| `Modify_multiFocus` | `size=4` | 110.0 ± 1.6 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 21,057.5 ± 410.5 | — | 115,173.5 | — |
| `Modify_powerEach` | `size=256` | 4,864.4 ± 133.7 | — | 26,080.3 | — |
| `Modify_powerEach` | `size=32` | 645.5 ± 19.5 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 95.3 ± 3.3 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 6,015.9 ± 145.0 | — | 65,577.6 | — |
| `naive_listMap` | `size=256` | 1,318.2 ± 35.5 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 131.1 ± 6.5 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 17.3 ± 0.8 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 2,945.8 ± 85.2 | — | 16,128.8 | — |
| `naive_sumQty` | `size=256` | 362.7 ± 64.2 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 33.8 ± 0.9 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 3.3 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 20.3 ± 0.4 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 60.9 ± 1.3 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 5.1 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 14.8 ± 0.3 | — | 248.0 | — |
| `naive_constSum` | `-` | 0.9 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 18.1 ± 0.4 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 4.4 ± 0.2 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 8.0 ± 0.4 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 87.7 ± 1.3 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 19.5 ± 0.3 | — | 192.0 | — |
| `buildAndUse` | `-` | 560.2 ± 13.6 | — | 2,888.0 | — |
| `reuseUse` | `-` | 541.8 ± 35.3 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 2.0 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 10.9 ± 0.1 | 12.4 ± 0.2 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 0.5 ± 0.0 | 0.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 24.7 ± 0.6 | 35.5 ± 1.0 | 136.0 | 304.0 |
| `Modify_6` | `-` | 59.0 ± 2.2 | 58.8 ± 1.3 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 18.4 ± 0.5 | 8.0 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 7.8 ± 0.7 | 8.7 ± 0.3 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 0.6 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 10.4 ± 0.3 | — | 64.0 | — |
| `Replace_0` | `-` | 2.5 ± 0.1 | 2.1 ± 0.1 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 4.2 ± 0.1 | 3.5 ± 0.0 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 4.2 ± 0.2 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 9.8 ± 0.2 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 10.1 ± 0.3 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 10.4 ± 0.5 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 25,867.4 ± 634.4 | — | 92,486.5 | — |
| `ModifyNames` | `size=64` | 2,188.7 ± 46.2 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 298.7 ± 6.8 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 19.7 ± 0.4 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 19.6 ± 0.4 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 19.8 ± 0.6 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 70.0 ± 2.2 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 69.6 ± 0.7 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 70.0 ± 1.9 | — | 320.0 | — |
| `ModifyStrictMiss` | `size=512` | 10.8 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 10.9 ± 0.4 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 11.0 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 19.4 ± 0.7 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 18.9 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 19.2 ± 0.5 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 55,715.0 ± 1,238.3 | — | 382,778.9 | — |
| `monocleModifyNames` | `size=64` | 5,284.6 ± 76.7 | — | 39,832.2 | — |
| `monocleModifyNames` | `size=8` | 858.0 ± 43.6 | — | 5,416.0 | — |
| `monocleModifyStreet` | `size=512` | 27,427.7 ± 650.1 | — | 169,064.1 | — |
| `monocleModifyStreet` | `size=64` | 3,504.7 ± 118.0 | — | 20,904.1 | — |
| `monocleModifyStreet` | `size=8` | 508.8 ± 15.1 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 14,498.0 ± 247.8 | — | 69,779.5 | — |
| `monocleReadStreet` | `size=64` | 1,836.4 ± 54.1 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 266.5 ± 6.0 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 37,197.9 ± 560.8 | — | 226,281.1 | — |
| `naiveModifyNames` | `size=64` | 4,473.1 ± 131.4 | — | 27,936.2 | — |
| `naiveModifyNames` | `size=8` | 703.8 ± 16.5 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 26,791.1 ± 1,380.1 | — | 169,038.8 | — |
| `naiveModifyStreet` | `size=64` | 3,349.8 ± 80.3 | — | 20,880.1 | — |
| `naiveModifyStreet` | `size=8` | 518.5 ± 13.7 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 13,792.0 ± 334.3 | — | 69,779.3 | — |
| `naiveReadStreet` | `size=64` | 1,732.2 ± 37.6 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 256.5 ± 3.2 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 117,105.8 ± 2,164.1 | — | 626,299.1 | — |
| `Names` | `size=64` | 15,663.7 ± 351.8 | — | 79,282.9 | — |
| `Names` | `size=8` | 2,060.4 ± 121.8 | — | 10,712.1 | — |
| `Street` | `size=512` | 524.0 ± 61.4 | — | 2,720.7 | — |
| `Street` | `size=64` | 491.7 ± 6.0 | — | 2,720.1 | — |
| `Street` | `size=8` | 495.2 ± 8.3 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 489.7 ± 19.8 | — | 2,648.7 | — |
| `StreetCreate` | `size=64` | 488.2 ± 16.7 | — | 2,672.1 | — |
| `StreetCreate` | `size=8` | 486.4 ± 8.3 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 46.2 ± 2.0 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 44.4 ± 1.8 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 42.0 ± 0.6 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 19.6 ± 0.4 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 20.1 ± 0.7 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 19.6 ± 0.3 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 497.2 ± 9.6 | — | 2,640.7 | — |
| `StreetPlace` | `size=64` | 498.9 ± 3.1 | — | 2,688.1 | — |
| `StreetPlace` | `size=8` | 500.0 ± 8.5 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 17.9 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 18.4 ± 0.4 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 17.8 ± 0.3 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 20.7 ± 0.5 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 21.2 ± 0.5 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 20.9 ± 0.7 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 25.3 ± 0.5 | — | 232.0 | — |
| `StreetUnreadable` | `size=64` | 24.7 ± 0.5 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 24.0 ± 0.3 | — | 232.0 | — |
| `SumPrices` | `size=512` | 5,670.6 ± 211.9 | — | 34,952.5 | — |
| `SumPrices` | `size=64` | 681.5 ± 19.7 | — | 4,472.1 | — |
| `SumPrices` | `size=8` | 73.1 ± 2.6 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 3,639.0 ± 65.6 | — | 20,613.4 | — |
| `SumPricesMiss` | `size=64` | 477.9 ± 11.6 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 59.8 ± 1.4 | — | 448.0 | — |
| `directNames` | `size=512` | 112,091.2 ± 2,353.6 | — | 613,973.0 | — |
| `directNames` | `size=64` | 14,532.6 ± 470.4 | — | 77,178.7 | — |
| `directNames` | `size=8` | 2,042.8 ± 184.6 | — | 10,616.1 | — |
| `directStreet` | `size=512` | 510.7 ± 16.7 | — | 2,704.7 | — |
| `directStreet` | `size=64` | 502.9 ± 10.2 | — | 2,728.1 | — |
| `directStreet` | `size=8` | 499.1 ± 15.7 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 122,418.5 ± 4,077.8 | — | 610,010.9 | — |
| `hcursorNames` | `size=64` | 15,034.1 ± 177.9 | — | 77,322.8 | — |
| `hcursorNames` | `size=8` | 2,053.5 ± 52.4 | — | 10,688.1 | — |
| `hcursorStreet` | `size=512` | 586.4 ± 26.0 | — | 3,024.8 | — |
| `hcursorStreet` | `size=64` | 594.7 ± 40.6 | — | 3,042.8 | — |
| `hcursorStreet` | `size=8` | 579.7 ± 17.4 | — | 3,037.4 | — |
| `monocleNames` | `size=512` | 124,699.2 ± 2,658.7 | — | 1,121,810.8 | — |
| `monocleNames` | `size=64` | 14,813.1 ± 360.6 | — | 132,773.4 | — |
| `monocleNames` | `size=8` | 2,180.5 ± 53.1 | — | 19,493.4 | — |
| `monocleStreet` | `size=512` | 97,260.0 ± 2,268.4 | — | 908,095.1 | — |
| `monocleStreet` | `size=64` | 12,907.7 ± 385.2 | — | 113,827.1 | — |
| `monocleStreet` | `size=8` | 1,835.5 ± 51.8 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 107,302.2 ± 2,927.5 | — | 965,322.0 | — |
| `naiveNames` | `size=64` | 13,686.9 ± 118.9 | — | 120,858.5 | — |
| `naiveNames` | `size=8` | 1,937.5 ± 31.6 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 97,624.7 ± 1,861.2 | — | 908,081.6 | — |
| `naiveStreet` | `size=64` | 12,940.6 ± 327.2 | — | 113,813.1 | — |
| `naiveStreet` | `size=8` | 1,847.3 ± 20.6 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 1,966.4 ± 24.2 | — | 42,025.8 | — |
| `ModifyStreet` | `size=64` | 374.0 ± 9.8 | — | 5,432.0 | — |
| `ModifyStreet` | `size=8` | 180.0 ± 6.5 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 117.9 ± 4.3 | — | 128.1 | — |
| `ReadStreet` | `size=64` | 124.6 ± 2.5 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 121.0 ± 5.9 | — | 128.0 | — |
| `SumPrices` | `size=512` | 49,576.8 ± 1,814.7 | — | 51,376.4 | — |
| `SumPrices` | `size=64` | 6,470.4 ± 132.2 | — | 6,536.7 | — |
| `SumPrices` | `size=8` | 827.6 ± 18.8 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 91,727.3 ± 443.3 | — | 333,496.2 | — |
| `monocleModifyStreet` | `size=64` | 11,228.6 ± 333.1 | — | 30,080.8 | — |
| `monocleModifyStreet` | `size=8` | 1,843.4 ± 33.2 | — | 4,664.0 | — |
| `monocleReadStreet` | `size=512` | 52,068.0 ± 1,130.4 | — | 193,196.6 | — |
| `monocleReadStreet` | `size=64` | 6,731.4 ± 144.1 | — | 24,704.7 | — |
| `monocleReadStreet` | `size=8` | 1,048.4 ± 21.3 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 238,853.2 ± 7,117.6 | — | 1,178,284.5 | — |
| `monocleSumPrices` | `size=64` | 9,136.8 ± 182.8 | — | 45,832.9 | — |
| `monocleSumPrices` | `size=8` | 1,389.2 ± 68.5 | — | 6,328.0 | — |
| `naiveModifyStreet` | `size=512` | 92,916.2 ± 2,388.5 | — | 333,469.6 | — |
| `naiveModifyStreet` | `size=64` | 11,217.6 ± 122.1 | — | 30,057.1 | — |
| `naiveModifyStreet` | `size=8` | 1,974.5 ± 191.9 | — | 4,640.0 | — |
| `naiveReadStreet` | `size=512` | 51,874.8 ± 1,103.8 | — | 193,196.4 | — |
| `naiveReadStreet` | `size=64` | 6,576.8 ± 202.8 | — | 24,704.7 | — |
| `naiveReadStreet` | `size=8` | 1,048.0 ± 16.2 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 56,051.2 ± 1,243.3 | — | 230,088.0 | — |
| `naiveSumPrices` | `size=64` | 6,926.3 ± 140.3 | — | 29,336.7 | — |
| `naiveSumPrices` | `size=8` | 1,099.1 ± 24.8 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 23,878.9 ± 428.2 | — | 781.5 | — |
| `nativeReadStreet` | `size=64` | 3,095.9 ± 50.8 | — | 760.4 | — |
| `nativeReadStreet` | `size=8` | 577.0 ± 12.4 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 42,475.5 ± 738.0 | — | 147,829.8 | — |
| `nativeSumPrices` | `size=64` | 5,263.6 ± 71.6 | — | 18,720.6 | — |
| `nativeSumPrices` | `size=8` | 789.1 ± 8.8 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 1,605.0 ± 49.0 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 159.4 ± 2.3 | — | 568.0 | — |
| `EachModify` | `size=8` | 25.7 ± 0.3 | — | 120.0 | — |
| `handMap` | `size=512` | 1,227.8 ± 34.9 | — | 8,248.0 | — |
| `handMap` | `size=64` | 108.5 ± 0.6 | — | 296.0 | — |
| `handMap` | `size=8` | 14.1 ± 0.1 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 63,264.3 ± 1,517.8 | — | 491,588.6 | — |
| `EverywhereVarName` | `n=512` | 8,526.8 ± 119.9 | — | 61,448.9 | — |
| `EverywhereVarName` | `n=64` | 973.3 ± 25.2 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 78,509.8 ± 2,112.3 | — | 568,105.0 | — |
| `EverywhereVarNameGeneric` | `n=512` | 11,828.8 ± 339.4 | — | 76,481.2 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,207.5 ± 23.7 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 60,123.8 ± 604.9 | — | 409,763.8 | — |
| `TransformCDeep` | `n=512` | 5,912.3 ± 261.9 | — | 32,784.6 | — |
| `TransformCDeep` | `n=64` | 651.9 ± 20.9 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 61,344.2 ± 2,556.2 | — | 458,748.7 | — |
| `TransformCExpr` | `n=512` | 7,277.3 ± 157.6 | — | 57,296.7 | — |
| `TransformCExpr` | `n=64` | 879.5 ± 11.2 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 61,676.6 ± 1,468.9 | — | 397,604.9 | — |
| `TransformDeep` | `n=512` | 4,474.8 ± 92.0 | — | 20,520.5 | — |
| `TransformDeep` | `n=64` | 422.4 ± 15.6 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 52,138.9 ± 707.8 | 92,916.2 ± 1,438.4 | 360,486.0 | 753,683.6 |
| `TransformExpr` | `n=512` | 6,892.9 ± 113.0 | 8,501.8 ± 119.9 | 45,056.7 | 69,584.9 |
| `TransformExpr` | `n=64` | 820.4 ± 11.9 | 1,420.5 ± 16.6 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 99,642.8 ± 3,832.4 | — | 801,129.6 | — |
| `TransformMDeep` | `n=512` | 10,799.4 ± 308.1 | — | 84,209.1 | — |
| `TransformMDeep` | `n=64` | 1,071.5 ± 19.2 | — | 7,160.0 | — |
| `TransformMExpr` | `n=4096` | 81,815.6 ± 1,034.5 | 93,535.5 ± 16,005.6 | 638,420.1 | 861,844.1 |
| `TransformMExpr` | `n=512` | 11,270.7 ± 277.9 | 12,192.1 ± 1,413.3 | 89,867.8 | 90,625.3 |
| `TransformMExpr` | `n=64` | 1,266.6 ± 33.0 | 1,625.7 ± 201.7 | 9,248.0 | 12,136.0 |
| `UniverseDeep` | `n=4096` | 54,390.9 ± 1,273.4 | — | 360,663.6 | — |
| `UniverseDeep` | `n=512` | 7,036.2 ± 158.7 | — | 45,184.7 | — |
| `UniverseDeep` | `n=64` | 1,029.0 ± 20.7 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 48,260.4 ± 5,127.8 | 2,842,415.5 ± 104,470.6 | 295,011.1 | 4,687,746.2 |
| `UniverseExpr` | `n=512` | 7,073.4 ± 603.2 | 227,115.0 ± 3,596.3 | 36,928.7 | 475,015.4 |
| `UniverseExpr` | `n=64` | 685.9 ± 17.2 | 20,597.7 ± 362.6 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 110,446.0 ± 1,839.9 | 3,022,388.0 ± 92,288.6 | 393,336.4 | 6,882,907.3 |
| `UniverseJson` | `n=512` | 13,296.8 ± 370.0 | 246,654.3 ± 3,129.9 | 49,193.4 | 699,921.2 |
| `UniverseJson` | `n=64` | 1,649.0 ± 37.1 | 23,037.6 ± 393.3 | 6,152.0 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 22,874.7 ± 402.1 | — | 163,872.7 | — |
| `visitorTransformDeep` | `n=512` | 2,429.2 ± 46.6 | — | 20,496.2 | — |
| `visitorTransformDeep` | `n=64` | 233.1 ± 3.0 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 37,460.9 ± 748.9 | — | 360,451.3 | — |
| `visitorTransformExpr` | `n=512` | 4,749.5 ± 88.9 | — | 45,032.5 | — |
| `visitorTransformExpr` | `n=64` | 580.0 ± 14.3 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 31,502.5 ± 6,387.0 | — | 284,049.6 | — |
| `visitorTransformMDeep` | `n=512` | 3,154.9 ± 106.7 | — | 28,704.3 | — |
| `visitorTransformMDeep` | `n=64` | 327.6 ± 4.5 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 47,864.5 ± 555.9 | — | 447,834.8 | — |
| `visitorTransformMExpr` | `n=512` | 5,697.8 ± 90.3 | — | 50,488.6 | — |
| `visitorTransformMExpr` | `n=64` | 734.6 ± 19.3 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 36,694.7 ± 1,736.6 | — | 196,690.7 | — |
| `visitorUniverseDeep` | `n=512` | 4,674.3 ± 152.2 | — | 24,632.5 | — |
| `visitorUniverseDeep` | `n=64` | 462.5 ± 9.7 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 30,420.9 ± 744.4 | — | 196,638.1 | — |
| `visitorUniverseExpr` | `n=512` | 3,745.2 ± 81.3 | — | 24,584.4 | — |
| `visitorUniverseExpr` | `n=64` | 453.2 ± 9.4 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 58,120.8 ± 876.6 | — | 196,674.3 | — |
| `visitorUniverseJson` | `n=512` | 5,860.4 ± 86.3 | — | 24,600.6 | — |
| `visitorUniverseJson` | `n=64` | 821.8 ± 7.5 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 1.6 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 5.8 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 45.1 ± 1.5 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 9.3 ± 0.2 | — | 104.0 | — |
| `UniverseNested` | `-` | 225.4 ± 4.5 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.4 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 1.3 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 4.5 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 7,594.6 ± 140.6 | — | 41,411.6 | — |
| `Modify_powerEach` | `size=16` | 138.3 ± 2.9 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 1,955.6 ± 47.1 | — | 10,688.3 | — |
| `Modify_powerEach` | `size=4` | 62.5 ± 1.3 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 29,573.4 ± 785.7 | — | 164,336.2 | — |
| `Modify_powerEach` | `size=64` | 499.4 ± 22.1 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 30,376.2 ± 1,141.8 | — | 279,407.8 | — |
| `monocle_powerEach` | `size=16` | 467.8 ± 29.4 | — | 3,728.0 | — |
| `monocle_powerEach` | `size=256` | 11,424.9 ± 184.2 | — | 107,329.8 | — |
| `monocle_powerEach` | `size=4` | 102.3 ± 1.1 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 100,648.4 ± 3,536.9 | — | 967,723.7 | — |
| `monocle_powerEach` | `size=64` | 1,254.4 ± 49.2 | — | 14,520.0 | — |
| `naive_powerEach` | `size=1024` | 4,028.6 ± 135.7 | — | 28,729.9 | — |
| `naive_powerEach` | `size=16` | 47.0 ± 0.6 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 817.2 ± 25.4 | — | 7,224.1 | — |
| `naive_powerEach` | `size=4` | 14.4 ± 0.4 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 14,164.6 ± 442.4 | — | 114,767.1 | — |
| `naive_powerEach` | `size=64` | 196.3 ± 7.0 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 37,603.6 ± 3,088.4 | — | 210,620.5 | — |
| `Modify_nested` | `size=16` | 904.9 ± 20.9 | — | 4,744.0 | — |
| `Modify_nested` | `size=256` | 10,212.6 ± 209.2 | — | 53,702.4 | — |
| `Modify_nested` | `size=4` | 356.9 ± 7.5 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 2,685.2 ± 119.5 | — | 14,640.3 | — |
| `monocle_nested` | `size=1024` | 123,856.6 ± 2,955.6 | — | 1,118,626.2 | — |
| `monocle_nested` | `size=16` | 1,489.6 ± 203.5 | — | 15,776.1 | — |
| `monocle_nested` | `size=256` | 50,744.2 ± 2,034.0 | — | 430,186.6 | — |
| `monocle_nested` | `size=4` | 669.1 ± 36.4 | — | 5,546.7 | — |
| `monocle_nested` | `size=64` | 4,699.9 ± 158.7 | — | 58,885.8 | — |
| `naive_nested` | `size=1024` | 13,606.0 ± 691.1 | — | 115,056.8 | — |
| `naive_nested` | `size=16` | 215.8 ± 9.8 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 3,740.6 ± 162.4 | — | 29,018.4 | — |
| `naive_nested` | `size=4` | 71.8 ± 2.4 | — | 792.0 | — |
| `naive_nested` | `size=64` | 871.4 ± 25.4 | — | 7,512.1 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 802.7 ± 29.0 | — | 4,816.0 | — |
| `Modify_sparse` | `size=2048` | 13,780.6 ± 348.7 | — | 104,667.1 | — |
| `Modify_sparse` | `size=32` | 188.8 ± 3.1 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 3,423.7 ± 107.6 | — | 24,784.9 | — |
| `Modify_sparse` | `size=8` | 63.6 ± 1.7 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 2,565.0 ± 104.0 | — | 27,808.1 | — |
| `monocle_sparse` | `size=2048` | 52,119.2 ± 838.5 | — | 523,110.2 | — |
| `monocle_sparse` | `size=32` | 774.3 ± 56.1 | — | 7,024.0 | — |
| `monocle_sparse` | `size=512` | 17,570.8 ± 666.1 | — | 166,676.3 | — |
| `monocle_sparse` | `size=8` | 197.6 ± 6.8 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 154.8 ± 4.1 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 3,080.6 ± 89.9 | — | 24,610.6 | — |
| `naive_sparse` | `size=32` | 41.3 ± 4.1 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 733.6 ± 28.1 | — | 6,176.2 | — |
| `naive_sparse` | `size=8` | 12.3 ± 0.3 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.4 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.4 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 0.5 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 1.3 ± 0.0 | 1.4 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 1.3 ± 0.0 | 1.4 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 1.3 ± 0.0 | 1.4 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 1.2 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 10.7 ± 0.4 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 18.3 ± 0.7 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 1.0 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 2.8 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 4.6 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 49,111.6 ± 859.3 | — | 458,656.3 | — |
| `Cata` | `-` | 31,253.9 ± 902.4 | — | 99,288.2 | — |
| `DerivedAna` | `-` | 18,657.9 ± 367.2 | — | 262,096.1 | — |
| `DerivedCata` | `-` | 12,285.0 ± 234.8 | — | 0.1 | — |
| `DerivedPara` | `-` | 31,859.4 ± 692.9 | — | 361,408.2 | — |
| `FusedAna` | `-` | 10,739.0 ± 361.2 | — | 163,816.1 | — |
| `FusedCata` | `-` | 7,704.1 ± 121.8 | — | 0.1 | — |
| `FusedHylo` | `-` | 6,212.3 ± 124.7 | — | 0.0 | — |
| `Hylo` | `-` | 46,208.4 ± 829.7 | — | 295,848.3 | — |
| `TypedAna` | `-` | 30,226.4 ± 871.5 | — | 327,656.2 | — |
| `TypedAnaMEval` | `-` | 167,989.9 ± 4,141.7 | — | 820,513.2 | — |
| `TypedAnaMId` | `-` | 115,131.2 ± 1,051.0 | — | 328,784.9 | — |
| `TypedAnaMOption` | `-` | 117,678.0 ± 1,502.1 | — | 328,800.9 | — |
| `TypedApo` | `-` | 49,325.4 ± 1,414.9 | — | 458,712.4 | — |
| `TypedApoMEval` | `-` | 300,077.0 ± 4,366.3 | — | 2,131,074.1 | — |
| `TypedApoMId` | `-` | 136,865.0 ± 2,252.0 | — | 590,897.0 | — |
| `TypedApoMOption` | `-` | 136,414.9 ± 3,789.8 | — | 590,913.0 | — |
| `TypedCata` | `-` | 30,690.0 ± 681.1 | — | 164,848.2 | — |
| `TypedCataMEval` | `-` | 165,030.9 ± 2,680.1 | — | 625,121.2 | — |
| `TypedCataMId` | `-` | 116,958.0 ± 3,000.6 | — | 165,976.9 | — |
| `TypedCataMOption` | `-` | 117,362.7 ± 3,366.2 | — | 166,008.9 | — |
| `TypedElgot` | `-` | 29,013.9 ± 816.1 | — | 208,512.2 | — |
| `TypedElgotMEval` | `-` | 191,823.0 ± 2,662.5 | — | 919,785.4 | — |
| `TypedElgotMId` | `-` | 123,242.1 ± 2,267.8 | — | 231,497.0 | — |
| `TypedElgotMOption` | `-` | 125,715.4 ± 1,548.8 | — | 231,513.0 | — |
| `TypedFutu` | `-` | 50,467.8 ± 1,063.9 | — | 458,712.4 | — |
| `TypedFutuMEval` | `-` | 175,621.7 ± 3,729.2 | — | 951,569.2 | — |
| `TypedFutuMId` | `-` | 126,577.8 ± 4,320.9 | — | 459,840.9 | — |
| `TypedFutuMOption` | `-` | 128,338.2 ± 3,913.1 | — | 459,856.9 | — |
| `TypedHisto` | `-` | 38,477.4 ± 1,340.0 | — | 361,432.3 | — |
| `TypedHistoMEval` | `-` | 249,495.4 ± 5,719.6 | — | 2,099,489.8 | — |
| `TypedHistoMId` | `-` | 130,689.1 ± 2,759.1 | — | 460,840.9 | — |
| `TypedHistoMOption` | `-` | 132,416.1 ± 2,978.6 | — | 460,872.9 | — |
| `TypedHylo` | `-` | 18,173.9 ± 345.2 | — | 98,280.1 | — |
| `TypedHyloMEval` | `-` | 212,762.4 ± 5,671.2 | — | 1,083,641.5 | — |
| `TypedHyloMId` | `-` | 137,254.3 ± 1,153.8 | — | 165,977.0 | — |
| `TypedHyloMOption` | `-` | 139,684.9 ± 972.4 | — | 165,993.0 | — |
| `TypedMutu` | `-` | 46,008.7 ± 2,508.3 | — | 362,440.3 | — |
| `TypedPara` | `-` | 39,554.2 ± 925.2 | — | 361,432.3 | — |
| `TypedParaMEval` | `-` | 252,302.8 ± 11,067.6 | — | 2,033,969.8 | — |
| `TypedParaMId` | `-` | 125,288.5 ± 4,986.0 | — | 362,560.9 | — |
| `TypedParaMOption` | `-` | 129,454.4 ± 4,248.9 | — | 362,592.9 | — |
| `TypedZygo` | `-` | 52,319.6 ± 855.4 | — | 526,256.4 | — |
| `drosteAna` | `-` | 22,488.0 ± 444.6 | — | 327,632.2 | — |
| `drosteCata` | `-` | 22,100.4 ± 962.1 | — | 164,824.2 | — |
| `drosteHylo` | `-` | 25,402.8 ± 434.9 | — | 328,640.2 | — |
| `handAna` | `-` | 10,409.2 ± 180.3 | — | 163,816.1 | — |
| `handCata` | `-` | 7,186.5 ± 151.9 | — | 0.1 | — |
| `handHylo` | `-` | 6,014.4 ± 160.3 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 11,318.1 ± 439.9 | — | 163,816.1 | — |
| `anaFused` | `shape=spine` | 126,311.8 ± 2,519.2 | — | 362,566.5 | — |
| `anaFusedValue` | `shape=balanced` | 22,264.5 ± 828.2 | — | 262,096.2 | — |
| `anaFusedValue` | `shape=spine` | 135,175.0 ± 3,586.8 | — | 391,220.8 | — |
| `anaGeneric` | `shape=balanced` | 23,712.3 ± 440.9 | — | 327,632.2 | — |
| `anaGeneric` | `shape=spine` | 141,755.3 ± 3,661.6 | — | 391,217.0 | — |
| `anaHand` | `shape=balanced` | 10,944.4 ± 275.1 | — | 163,816.1 | — |
| `anaHand` | `shape=spine` | 13,965.9 ± 527.4 | — | 163,856.1 | — |
| `anaHandBasis` | `shape=balanced` | 31,202.4 ± 897.6 | — | 327,656.2 | — |
| `anaHandBasis` | `shape=spine` | 154,010.5 ± 2,012.0 | — | 591,961.1 | — |
| `anaUntyped` | `shape=balanced` | 48,059.7 ± 1,267.9 | — | 458,656.3 | — |
| `anaUntyped` | `shape=spine` | 70,825.7 ± 972.7 | — | 674,080.5 | — |
| `cataFused` | `shape=balanced` | 7,864.1 ± 178.8 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 37,527.4 ± 1,055.2 | — | 3.9 | — |
| `cataFusedValue` | `shape=balanced` | 12,143.4 ± 125.6 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 49,735.1 ± 748.1 | — | 8,200.0 | — |
| `cataGeneric` | `shape=balanced` | 24,532.0 ± 389.9 | — | 164,824.2 | — |
| `cataGeneric` | `shape=spine` | 95,914.9 ± 8,720.9 | — | 227,376.7 | — |
| `cataHand` | `shape=balanced` | 7,018.7 ± 122.1 | — | 0.0 | — |
| `cataHand` | `shape=spine` | 8,901.4 ± 174.4 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 30,798.4 ± 254.6 | — | 164,848.2 | — |
| `cataHandBasis` | `shape=spine` | 119,006.2 ± 4,875.6 | — | 428,128.1 | — |
| `cataUntyped` | `shape=balanced` | 31,787.7 ± 1,449.1 | — | 99,288.2 | — |
| `cataUntyped` | `shape=spine` | 61,404.2 ± 567.5 | — | 293,056.4 | — |
| `hyloFused` | `shape=balanced` | 6,391.2 ± 56.5 | — | 0.0 | — |
| `hyloFused` | `shape=spine` | 93,762.7 ± 1,534.2 | — | 198,730.6 | — |
| `hyloFusedValue` | `shape=balanced` | 21,007.7 ± 347.3 | — | 98,280.1 | — |
| `hyloFusedValue` | `shape=spine` | 106,152.2 ± 1,028.4 | — | 227,379.3 | — |
| `hyloGeneric` | `shape=balanced` | 30,755.0 ± 404.1 | — | 263,128.2 | — |
| `hyloGeneric` | `shape=spine` | 148,232.3 ± 4,454.9 | — | 389,177.8 | — |
| `hyloHand` | `shape=balanced` | 5,967.4 ± 108.6 | — | 0.0 | — |
| `hyloHand` | `shape=spine` | 6,688.9 ± 178.3 | — | 0.0 | — |
| `hyloUntyped` | `shape=balanced` | 47,891.6 ± 1,614.6 | — | 295,848.3 | — |
| `hyloUntyped` | `shape=spine` | 76,116.9 ± 1,710.8 | — | 741,728.5 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 1.2 ± 0.0 | 1.3 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 6.6 ± 0.1 | 13.7 ± 0.2 | 72.0 | 168.0 |
| `Modify_6` | `-` | 12.8 ± 0.4 | 28.5 ± 0.4 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 1.7 ± 0.1 | 1.7 ± 0.1 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 3,188.6 ± 140.9 | — | 20,200.5 | — |
| `FoldNested` | `size=64` | 305.1 ± 7.0 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 27.7 ± 2.3 | — | 360.0 | — |
| `FoldPrices` | `size=512` | 1,419.0 ± 32.4 | 16,839.7 ± 510.7 | 12,312.2 | 162,562.7 |
| `FoldPrices` | `size=64` | 85.5 ± 2.2 | 1,421.8 ± 35.1 | 1,560.0 | 15,408.0 |
| `FoldPrices` | `size=8` | 11.7 ± 0.2 | 171.0 ± 6.2 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 5,160.6 ± 253.0 | 18,348.5 ± 257.7 | 36,896.8 | 176,882.9 |
| `Modify` | `size=64` | 646.5 ± 17.8 | 1,331.9 ± 78.8 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 49.6 ± 0.9 | 176.8 ± 8.4 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 6.1 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 64.1 ± 2.0 | — | 472.0 | — |
| `ServiceGet` | `-` | 3.0 ± 0.1 | — | 0.0 | — |
| `ServiceReplace` | `-` | 50.6 ± 0.7 | — | 400.0 | — |
| `handDrillGet` | `-` | 7.8 ± 0.3 | — | 120.0 | — |
| `handDrillModify` | `-` | 57.7 ± 1.3 | — | 592.0 | — |
| `handServiceGet` | `-` | 7.9 ± 0.2 | — | 120.0 | — |
| `handServiceReplace` | `-` | 50.7 ± 0.9 | — | 520.0 | — |

