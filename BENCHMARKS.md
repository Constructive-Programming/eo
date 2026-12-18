# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `592253c2988365d7181408e87c42867728feaa7d` · date: `2026-12-18` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.7 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.7 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 12.0 ± 0.3 | 8.0 ± 0.0 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 22.8 ± 0.3 | 19.5 ± 0.5 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 115.8 ± 1.6 | — | 720.0 | — |
| `ModifyCountry` | `-` | 226.2 ± 3.6 | — | 928.0 | — |
| `ModifyPartner` | `-` | 272.3 ± 2.8 | — | 984.0 | — |
| `ReadCountry` | `-` | 142.3 ± 4.8 | — | 520.0 | — |
| `ReadPartner` | `-` | 162.6 ± 1.1 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 235.5 ± 2.7 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,017.6 ± 15.4 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,043.3 ± 16.6 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,014.8 ± 71.1 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,224.3 ± 22.7 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,236.0 ± 28.7 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 680.2 ± 4.2 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 441.5 ± 5.4 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 315.6 ± 5.7 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 348.7 ± 23.4 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,006.7 ± 22.7 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 981.6 ± 12.5 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 2.3 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 48.2 ± 1.6 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 475.0 ± 75.9 | — | 568.0 | — |
| `handwritten_stream` | `-` | 118.5 ± 5.6 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 561.5 ± 33.8 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,349.0 ± 57.9 | — | 4,717.4 | — |
| `ClickToJson` | `-` | 1,528.9 ± 18.0 | — | 3,568.0 | — |
| `WideToAvro` | `-` | 633.6 ± 54.1 | — | 2,040.0 | — |
| `WideToJson` | `-` | 426.2 ± 4.9 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,012.2 ± 20.0 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 1,778.8 ± 151.5 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 704.7 ± 14.3 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,342.2 ± 10.1 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 281.2 ± 10.1 | — | 1,248.0 | — |
| `circeDefaultsSparse` | `-` | 263.4 ± 63.3 | — | 706.7 | — |
| `circeStrictFull` | `-` | 273.5 ± 3.2 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 502.4 ± 9.9 | — | 2,488.1 | — |
| `jsoniterDefaultsFull` | `-` | 859.3 ± 7.7 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 252.0 ± 32.0 | — | 704.0 | — |
| `jsoniterStrictFull` | `-` | 865.2 ± 25.6 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 311.7 ± 10.4 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 519.3 ± 9.0 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 155.4 ± 22.6 | — | 832.0 | — |
| `decode_native` | `-` | 16.5 ± 2.8 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 143.8 ± 1.8 | — | 832.0 | — |
| `encode_bridged` | `-` | 176.0 ± 1.9 | — | 1,224.0 | — |
| `encode_native` | `-` | 10.4 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 176.6 ± 4.1 | — | 1,229.3 | — |
| `fieldGet_bridged` | `-` | 79.5 ± 0.9 | — | 432.0 | — |
| `fieldGet_native` | `-` | 79.2 ± 1.3 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 272.3 ± 4.8 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 130.5 ± 1.1 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 14.6 ± 0.1 | — | 72.0 | — |
| `FirstModify` | `-` | 8.7 ± 0.2 | — | 24.0 | — |
| `SecondModify` | `-` | 8.6 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 2.6 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 2.5 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 16.3 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 16.7 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 16.4 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 16.2 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.8 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 3.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 25.0 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 22.1 ± 0.3 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 4.1 ± 0.2 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 3.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 3.1 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 6.8 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.5 ± 0.2 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 12.0 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 6.8 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 94.8 ± 2.1 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 95.0 ± 0.7 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 91.7 ± 1.3 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 95.0 ± 0.5 | — | 472.0 | — |
| `modifyFExt` | `-` | 12.0 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 6.1 ± 0.7 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 21.1 ± 0.8 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 25.4 ± 0.2 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 20.8 ± 0.4 | — | 160.0 | — |
| `GetterRead` | `-` | 10.7 ± 0.1 | — | 48.0 | — |
| `Patch` | `-` | 5.1 ± 0.0 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 12.9 ± 0.1 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 17.5 ± 0.3 | — | 160.0 | — |
| `TransformFocus` | `-` | 703.9 ± 3.0 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 909.2 ± 10.8 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 692.8 ± 7.7 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 7.1 ± 0.0 | — | 48.0 | — |
| `TransformImage` | `-` | 17.8 ± 0.1 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 19.2 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 29.9 ± 0.9 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 23.1 ± 0.2 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 11.8 ± 1.2 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 3.8 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 11.0 ± 0.0 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 17.1 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 650.9 ± 2.0 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 787.7 ± 4.3 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,115.6 ± 71.2 | — | 10,578.7 | — |
| `chimneyTransformFocusWrite` | `-` | 3.7 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 21.4 ± 0.1 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 11.9 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 16.0 ± 0.3 | — | 144.0 | — |
| `handCodecModify` | `-` | 11.5 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 3.7 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.5 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.5 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 371.3 ± 3.0 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 317.2 ± 0.6 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 260.9 ± 0.9 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 3.9 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 14.9 ± 0.1 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 4.3 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.7 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 469.8 ± 10.8 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 461.3 ± 10.6 | — | 744.0 | — |
| `encode_hand` | `-` | 111.3 ± 0.3 | — | 768.0 | — |
| `encode_positional` | `-` | 5,124.2 ± 46.8 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 6,241.7 ± 42.5 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 3.9 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 17.1 ± 0.0 | — | 184.0 | — |
| `buildLens6` | `-` | 31.8 ± 0.4 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 20.5 ± 0.2 | — | 240.0 | — |
| `condHand` | `-` | 744.2 ± 11.6 | — | 2,736.0 | — |
| `condImplied` | `-` | 771.5 ± 9.3 | — | 2,800.0 | — |
| `condLifted` | `-` | 773.4 ± 14.5 | — | 2,872.0 | — |
| `condOptHand` | `-` | 3.8 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 6.8 ± 0.0 | — | 40.0 | — |
| `condOptLifted` | `-` | 7.8 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 741.4 ± 14.9 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 777.3 ± 9.4 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 19.0 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.4 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 23.6 ± 0.2 | — | 112.0 | — |
| `kitGenericRead` | `-` | 3.7 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 14.4 ± 0.1 | — | 112.0 | — |
| `reuseLeaf` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 12.8 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 37.6 ± 0.5 | — | 72.0 | — |
| `reuseLens6` | `-` | 105.6 ± 0.7 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 36.8 ± 0.2 | — | 136.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 5.1 ± 0.0 | — | 72.0 | — |
| `copyThreeFields` | `-` | 2.2 ± 0.0 | — | 32.0 | — |
| `copyTwoFields` | `-` | 2.3 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 25.4 ± 0.3 | — | 168.0 | — |
| `editNested` | `-` | 5.5 ± 0.0 | — | 72.0 | — |
| `editPick` | `-` | 3.2 ± 0.0 | — | 48.0 | — |
| `editThreeFields` | `-` | 2.2 ± 0.0 | — | 32.0 | — |
| `editTwoFields` | `-` | 2.2 ± 0.0 | — | 32.0 | — |
| `editWhen` | `-` | 6.2 ± 0.1 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 3.1 ± 0.0 | — | 32.0 | — |
| `handEach` | `-` | 25.8 ± 0.5 | — | 168.0 | — |
| `handPick` | `-` | 3.2 ± 0.0 | — | 48.0 | — |
| `handWhen` | `-` | 3.6 ± 0.0 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 2.8 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 5.4 ± 0.0 | — | 72.0 | — |
| `twoLenses` | `-` | 22.8 ± 0.3 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,085.7 ± 14.0 | 1,085.5 ± 17.0 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 131.6 ± 10.8 | 125.9 ± 1.4 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 16.2 ± 0.1 | 16.0 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 1,892.2 ± 56.5 | 1,897.2 ± 49.1 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 120.1 ± 2.2 | 119.4 ± 0.9 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 16.5 ± 0.1 | 16.4 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `genPairLensModify` | `-` | 2.8 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 1.7 ± 0.2 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 1.7 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 2.0 ± 0.0 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 2.2 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 1.4 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 1.8 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.7 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 14.0 ± 0.1 | 7.2 ± 0.5 | 0.0 | 0.0 |
| `Get_6` | `-` | 25.2 ± 0.6 | 20.1 ± 0.7 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.7 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 269,697.5 ± 9,077.8 | — | 1,262,428.6 | — |
| `Eval` | `size=small` | 4,751.5 ± 81.9 | — | 24,173.4 | — |
| `StateTEither` | `size=large` | 332,703.7 ± 4,090.3 | — | 2,023,736.2 | — |
| `StateTEither` | `size=small` | 6,385.6 ± 134.7 | — | 36,202.7 | — |
| `StateTEitherPerCall` | `size=large` | 329,036.6 ± 7,364.1 | — | 2,005,375.7 | — |
| `StateTEitherPerCall` | `size=small` | 6,563.9 ± 162.7 | — | 36,453.4 | — |
| `StateTEitherTEval` | `size=large` | 594,607.2 ± 8,607.1 | — | 3,328,926.6 | — |
| `StateTEitherTEval` | `size=small` | 11,890.8 ± 347.8 | — | 66,872.1 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 605,628.9 ± 21,420.6 | — | 3,329,692.5 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 11,883.4 ± 208.0 | — | 67,128.1 | — |
| `handWritten` | `size=large` | 111,159.9 ± 2,246.6 | — | 712,302.0 | — |
| `handWritten` | `size=small` | 1,845.1 ± 21.9 | — | 13,664.0 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 2.8 ± 0.1 | 2.9 ± 0.1 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 2.6 ± 0.1 | 2.6 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 327,340.6 ± 5,589.1 | — | 1,066,713.5 | — |
| `cModifyId` | `size=64` | 41,906.4 ± 426.7 | — | 136,291.0 | — |
| `cModifyId` | `size=8` | 6,800.4 ± 126.0 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 161,669.0 ± 2,475.5 | — | 797,966.0 | — |
| `cReadId` | `size=64` | 20,488.9 ± 349.8 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,125.3 ± 36.4 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 161,802.8 ± 3,552.2 | — | 797,966.0 | — |
| `cReadStreet` | `size=64` | 20,683.0 ± 350.5 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,159.3 ± 41.7 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 329,278.0 ± 6,014.7 | — | 1,066,669.7 | — |
| `cReplaceId` | `size=64` | 42,267.0 ± 754.6 | — | 136,235.4 | — |
| `cReplaceId` | `size=8` | 6,789.1 ± 83.0 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 281,872.2 ± 3,784.4 | — | 1,295,032.1 | — |
| `cSumPrices` | `size=64` | 34,795.4 ± 633.4 | — | 162,293.1 | — |
| `cSumPrices` | `size=8` | 5,043.0 ± 40.2 | — | 23,653.4 | — |
| `jMiss` | `size=512` | 148.2 ± 5.4 | — | 0.0 | — |
| `jMiss` | `size=64` | 146.0 ± 1.3 | — | 0.0 | — |
| `jMiss` | `size=8` | 146.0 ± 2.2 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 147.3 ± 2.1 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 149.1 ± 6.3 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 146.7 ± 1.1 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 149.4 ± 4.4 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 146.0 ± 1.3 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 147.8 ± 5.3 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 146.9 ± 1.5 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 149.9 ± 7.0 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 146.5 ± 2.5 | — | 0.0 | — |
| `jModifyId` | `size=512` | 2,787.2 ± 57.8 | — | 41,920.8 | — |
| `jModifyId` | `size=64` | 287.5 ± 9.2 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 82.5 ± 1.6 | — | 960.0 | — |
| `jModifyIdRejected` | `size=512` | 37.6 ± 0.6 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 37.1 ± 0.4 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 36.8 ± 0.5 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 97,868.6 ± 1,131.6 | — | 132,136.3 | — |
| `jModifyPrices` | `size=64` | 11,911.5 ± 158.3 | — | 16,680.3 | — |
| `jModifyPrices` | `size=8` | 1,524.7 ± 13.8 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 30.5 ± 0.6 | — | 48.0 | — |
| `jReadId` | `size=64` | 30.3 ± 0.7 | — | 48.0 | — |
| `jReadId` | `size=8` | 30.3 ± 0.6 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 162.6 ± 2.1 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 163.6 ± 2.3 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 163.9 ± 2.5 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 2,806.8 ± 53.6 | — | 41,888.8 | — |
| `jReplaceId` | `size=64` | 281.5 ± 9.9 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 82.1 ± 3.8 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 65,342.8 ± 1,656.3 | — | 24,651.7 | — |
| `jSumAbsentStrict` | `size=64` | 8,267.5 ± 219.1 | — | 3,104.2 | — |
| `jSumAbsentStrict` | `size=8` | 1,140.6 ± 44.4 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 72,009.1 ± 545.8 | — | 51,333.1 | — |
| `jSumPrices` | `size=64` | 8,806.4 ± 112.3 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,145.5 ± 8.3 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 66.7 ± 1.7 | — | 320.0 | — |
| `MapDrillModify` | `-` | 31.0 ± 0.2 | — | 216.0 | — |
| `MapGet` | `-` | 1.8 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 54.6 ± 0.9 | — | 216.0 | — |
| `handEnvUse` | `-` | 65.0 ± 0.5 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 27.2 ± 0.8 | — | 216.0 | — |
| `handMapGet` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 50.7 ± 1.2 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 3.1 ± 0.1 | 3.5 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 22.5 ± 0.7 | 23.8 ± 0.7 | 152.0 | 176.0 |
| `Replace` | `-` | 2.8 ± 0.2 | 2.7 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 13,421.3 ± 383.9 | — | 43,035.5 | — |
| `Fold_powerEach` | `size=256` | 2,944.9 ± 34.6 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 301.7 ± 3.7 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 62.0 ± 1.7 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 48,288.0 ± 308.5 | — | 331,159.9 | — |
| `Modify_multiFocus` | `size=256` | 10,604.5 ± 113.7 | — | 76,112.6 | — |
| `Modify_multiFocus` | `size=32` | 1,092.9 ± 18.9 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 162.1 ± 2.2 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 31,097.3 ± 396.6 | — | 115,176.1 | — |
| `Modify_powerEach` | `size=256` | 7,317.4 ± 112.0 | — | 26,080.5 | — |
| `Modify_powerEach` | `size=32` | 797.4 ± 6.6 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 145.7 ± 1.8 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,282.2 ± 45.5 | — | 65,578.1 | — |
| `naive_listMap` | `size=256` | 2,104.8 ± 38.8 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 216.2 ± 2.5 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 31.4 ± 0.4 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 3,762.1 ± 82.4 | — | 16,129.0 | — |
| `naive_sumQty` | `size=256` | 696.6 ± 50.0 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 50.6 ± 0.5 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 5.5 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 28.0 ± 0.6 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 89.1 ± 0.7 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 6.9 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 21.0 ± 0.1 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.4 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 25.9 ± 0.3 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 6.4 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 11.6 ± 0.2 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 128.8 ± 2.2 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 32.6 ± 0.2 | — | 192.0 | — |
| `buildAndUse` | `-` | 828.1 ± 28.1 | — | 2,888.0 | — |
| `reuseUse` | `-` | 773.4 ± 27.3 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 2.9 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 16.5 ± 0.2 | 17.8 ± 0.2 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 0.8 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 37.3 ± 0.5 | 53.2 ± 0.6 | 136.0 | 304.0 |
| `Modify_6` | `-` | 93.0 ± 1.0 | 87.4 ± 0.6 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 27.1 ± 0.2 | 11.4 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 13.0 ± 0.3 | 13.0 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 14.5 ± 0.1 | — | 64.0 | — |
| `Replace_0` | `-` | 3.6 ± 0.1 | 2.9 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 6.1 ± 0.0 | 6.0 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 5.9 ± 0.0 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 13.8 ± 0.3 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 13.7 ± 0.4 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 13.7 ± 0.2 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 35,911.1 ± 815.8 | — | 92,495.1 | — |
| `ModifyNames` | `size=64` | 3,106.7 ± 48.7 | — | 11,842.8 | — |
| `ModifyNames` | `size=8` | 437.5 ± 7.1 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 28.2 ± 1.1 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 27.4 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 28.2 ± 1.2 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 96.1 ± 1.3 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 97.0 ± 2.2 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 99.1 ± 4.9 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 16.1 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 16.0 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.3 ± 3.5 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 28.0 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 27.9 ± 0.2 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 27.9 ± 0.4 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 84,120.6 ± 1,227.7 | — | 382,779.7 | — |
| `monocleModifyNames` | `size=64` | 8,001.7 ± 729.8 | — | 39,840.3 | — |
| `monocleModifyNames` | `size=8` | 1,026.5 ± 21.4 | — | 5,405.3 | — |
| `monocleModifyStreet` | `size=512` | 47,060.7 ± 882.0 | — | 169,079.7 | — |
| `monocleModifyStreet` | `size=64` | 5,605.6 ± 585.3 | — | 20,896.2 | — |
| `monocleModifyStreet` | `size=8` | 699.2 ± 6.9 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 29,796.3 ± 553.6 | — | 69,787.5 | — |
| `monocleReadStreet` | `size=64` | 3,866.8 ± 114.2 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 386.7 ± 5.8 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 58,545.4 ± 578.3 | — | 226,295.6 | — |
| `naiveModifyNames` | `size=64` | 7,343.5 ± 60.8 | — | 27,936.2 | — |
| `naiveModifyNames` | `size=8` | 830.0 ± 8.1 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 46,626.2 ± 441.8 | — | 169,057.1 | — |
| `naiveModifyStreet` | `size=64` | 5,998.5 ± 48.8 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 701.5 ± 13.2 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 29,653.0 ± 234.9 | — | 69,787.4 | — |
| `naiveReadStreet` | `size=64` | 3,860.4 ± 67.9 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 384.9 ± 2.2 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 184,305.7 ± 6,234.7 | — | 614,076.1 | — |
| `Names` | `size=64` | 22,227.0 ± 449.9 | — | 78,244.1 | — |
| `Names` | `size=8` | 3,015.1 ± 63.4 | — | 10,712.1 | — |
| `Street` | `size=512` | 762.4 ± 12.9 | — | 2,721.1 | — |
| `Street` | `size=64` | 744.0 ± 4.3 | — | 2,720.1 | — |
| `Street` | `size=8` | 742.6 ± 8.4 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 737.7 ± 23.1 | — | 2,649.0 | — |
| `StreetCreate` | `size=64` | 716.0 ± 5.9 | — | 2,672.1 | — |
| `StreetCreate` | `size=8` | 713.7 ± 6.4 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 65.0 ± 0.6 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 63.4 ± 0.5 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 61.9 ± 0.8 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 28.3 ± 0.1 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 29.4 ± 1.4 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 28.0 ± 0.6 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 748.3 ± 16.4 | — | 2,689.0 | — |
| `StreetPlace` | `size=64` | 723.3 ± 18.6 | — | 2,688.1 | — |
| `StreetPlace` | `size=8` | 726.7 ± 11.3 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 25.7 ± 0.6 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 25.9 ± 0.6 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 26.7 ± 2.0 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 30.2 ± 0.5 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 29.7 ± 1.9 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 32.8 ± 4.7 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 40.5 ± 2.5 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 37.2 ± 0.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 36.1 ± 0.8 | — | 232.0 | — |
| `SumPrices` | `size=512` | 7,836.9 ± 116.4 | — | 34,947.6 | — |
| `SumPrices` | `size=64` | 928.9 ± 19.7 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 106.3 ± 1.3 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 4,982.0 ± 75.0 | — | 20,615.3 | — |
| `SumPricesMiss` | `size=64` | 590.1 ± 2.6 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 88.6 ± 1.6 | — | 448.0 | — |
| `directNames` | `size=512` | 176,791.9 ± 5,322.9 | — | 605,834.6 | — |
| `directNames` | `size=64` | 22,008.4 ± 700.9 | — | 77,180.0 | — |
| `directNames` | `size=8` | 3,062.5 ± 59.7 | — | 10,688.1 | — |
| `directStreet` | `size=512` | 778.8 ± 13.7 | — | 2,729.1 | — |
| `directStreet` | `size=64` | 738.5 ± 6.0 | — | 2,728.1 | — |
| `directStreet` | `size=8` | 739.7 ± 8.0 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 181,974.1 ± 5,286.8 | — | 610,090.5 | — |
| `hcursorNames` | `size=64` | 22,298.8 ± 495.5 | — | 77,844.1 | — |
| `hcursorNames` | `size=8` | 3,103.0 ± 80.5 | — | 10,832.1 | — |
| `hcursorStreet` | `size=512` | 809.6 ± 21.4 | — | 3,043.8 | — |
| `hcursorStreet` | `size=64` | 792.3 ± 33.7 | — | 3,032.1 | — |
| `hcursorStreet` | `size=8` | 795.5 ± 23.4 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 186,025.2 ± 7,471.0 | — | 1,119,791.6 | — |
| `monocleNames` | `size=64` | 20,223.9 ± 295.1 | — | 131,699.7 | — |
| `monocleNames` | `size=8` | 2,969.7 ± 44.5 | — | 19,344.1 | — |
| `monocleStreet` | `size=512` | 145,660.8 ± 3,839.8 | — | 909,107.8 | — |
| `monocleStreet` | `size=64` | 17,386.6 ± 240.3 | — | 112,747.2 | — |
| `monocleStreet` | `size=8` | 2,560.3 ± 40.9 | — | 16,920.1 | — |
| `naiveNames` | `size=512` | 156,311.0 ± 2,359.5 | — | 960,211.3 | — |
| `naiveNames` | `size=64` | 18,701.0 ± 296.5 | — | 119,784.8 | — |
| `naiveNames` | `size=8` | 2,719.9 ± 38.4 | — | 17,680.1 | — |
| `naiveStreet` | `size=512` | 144,024.8 ± 2,010.9 | — | 906,033.7 | — |
| `naiveStreet` | `size=64` | 17,344.5 ± 373.6 | — | 112,728.6 | — |
| `naiveStreet` | `size=8` | 2,577.5 ± 39.6 | — | 16,912.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 2,884.5 ± 16.7 | — | 42,026.6 | — |
| `ModifyStreet` | `size=64` | 410.6 ± 4.6 | — | 5,432.0 | — |
| `ModifyStreet` | `size=8` | 235.9 ± 4.0 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 163.6 ± 4.1 | — | 128.1 | — |
| `ReadStreet` | `size=64` | 163.1 ± 6.2 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 163.7 ± 2.0 | — | 128.0 | — |
| `SumPrices` | `size=512` | 71,989.9 ± 1,734.1 | — | 51,376.4 | — |
| `SumPrices` | `size=64` | 8,767.6 ± 71.3 | — | 6,537.0 | — |
| `SumPrices` | `size=8` | 1,165.7 ± 14.5 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 127,370.5 ± 1,490.5 | — | 333,478.1 | — |
| `monocleModifyStreet` | `size=64` | 15,414.9 ± 157.6 | — | 30,081.6 | — |
| `monocleModifyStreet` | `size=8` | 2,382.1 ± 35.6 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 73,510.5 ± 1,492.2 | — | 193,214.9 | — |
| `monocleReadStreet` | `size=64` | 9,135.1 ± 146.7 | — | 24,704.9 | — |
| `monocleReadStreet` | `size=8` | 1,418.5 ± 27.6 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 350,738.1 ± 7,617.9 | — | 1,178,380.2 | — |
| `monocleSumPrices` | `size=64` | 12,431.0 ± 227.6 | — | 45,825.3 | — |
| `monocleSumPrices` | `size=8` | 1,875.8 ± 40.1 | — | 6,509.4 | — |
| `naiveModifyStreet` | `size=512` | 127,691.6 ± 1,153.2 | — | 333,457.1 | — |
| `naiveModifyStreet` | `size=64` | 15,467.7 ± 344.6 | — | 30,057.6 | — |
| `naiveModifyStreet` | `size=8` | 2,336.7 ± 21.6 | — | 4,640.0 | — |
| `naiveReadStreet` | `size=512` | 73,309.2 ± 1,472.4 | — | 193,214.7 | — |
| `naiveReadStreet` | `size=64` | 9,078.4 ± 28.1 | — | 24,704.9 | — |
| `naiveReadStreet` | `size=8` | 1,428.7 ± 30.4 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 77,804.2 ± 852.4 | — | 230,106.6 | — |
| `naiveSumPrices` | `size=64` | 9,575.4 ± 136.7 | — | 29,337.0 | — |
| `naiveSumPrices` | `size=8` | 1,471.7 ± 24.1 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 31,579.3 ± 305.0 | — | 788.4 | — |
| `nativeReadStreet` | `size=64` | 4,302.4 ± 158.0 | — | 760.5 | — |
| `nativeReadStreet` | `size=8` | 811.0 ± 13.9 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 60,936.7 ± 1,731.9 | — | 147,834.7 | — |
| `nativeSumPrices` | `size=64` | 7,567.9 ± 123.3 | — | 18,720.9 | — |
| `nativeSumPrices` | `size=8` | 1,127.6 ± 13.2 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,073.8 ± 37.7 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 253.7 ± 4.8 | — | 568.0 | — |
| `EachModify` | `size=8` | 38.9 ± 0.5 | — | 120.0 | — |
| `handMap` | `size=512` | 1,558.9 ± 16.0 | — | 8,248.0 | — |
| `handMap` | `size=64` | 180.6 ± 2.5 | — | 296.0 | — |
| `handMap` | `size=8` | 20.1 ± 0.3 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 89,738.5 ± 1,023.4 | — | 491,603.4 | — |
| `EverywhereVarName` | `n=512` | 12,139.6 ± 151.1 | — | 61,449.2 | — |
| `EverywhereVarName` | `n=64` | 1,376.6 ± 16.4 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 112,137.1 ± 1,709.8 | — | 568,093.4 | — |
| `EverywhereVarNameGeneric` | `n=512` | 16,982.5 ± 301.3 | — | 76,481.7 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,728.0 ± 33.0 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 88,092.7 ± 716.6 | — | 409,784.1 | — |
| `TransformCDeep` | `n=512` | 7,213.9 ± 114.3 | — | 32,784.7 | — |
| `TransformCDeep` | `n=64` | 858.7 ± 17.0 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 83,727.6 ± 3,904.0 | — | 458,764.9 | — |
| `TransformCExpr` | `n=512` | 10,168.6 ± 177.8 | — | 57,297.0 | — |
| `TransformCExpr` | `n=64` | 1,235.8 ± 20.2 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 90,476.4 ± 2,055.4 | — | 397,625.9 | — |
| `TransformDeep` | `n=512` | 6,760.1 ± 87.7 | — | 20,520.7 | — |
| `TransformDeep` | `n=64` | 569.3 ± 6.6 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 72,290.6 ± 1,777.9 | 135,633.3 ± 1,927.6 | 360,500.6 | 753,714.7 |
| `TransformExpr` | `n=512` | 9,581.2 ± 139.4 | 12,691.3 ± 152.8 | 45,057.0 | 69,585.3 |
| `TransformExpr` | `n=64` | 1,085.9 ± 12.8 | 2,077.7 ± 22.9 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 140,760.7 ± 4,299.7 | — | 801,158.5 | — |
| `TransformMDeep` | `n=512` | 15,908.3 ± 92.8 | — | 84,209.6 | — |
| `TransformMDeep` | `n=64` | 1,502.0 ± 17.3 | — | 7,194.7 | — |
| `TransformMExpr` | `n=4096` | 123,203.1 ± 2,583.8 | 166,493.2 ± 1,720.0 | 638,450.1 | 837,961.2 |
| `TransformMExpr` | `n=512` | 16,391.2 ± 242.3 | 17,823.0 ± 2,058.2 | 89,601.7 | 90,625.8 |
| `TransformMExpr` | `n=64` | 1,881.5 ± 43.0 | 2,392.8 ± 268.2 | 9,656.0 | 12,136.0 |
| `UniverseDeep` | `n=4096` | 73,615.1 ± 1,061.6 | — | 360,677.6 | — |
| `UniverseDeep` | `n=512` | 9,149.2 ± 214.8 | — | 45,184.9 | — |
| `UniverseDeep` | `n=64` | 1,281.8 ± 263.4 | — | 5,666.7 | — |
| `UniverseExpr` | `n=4096` | 61,858.8 ± 2,841.3 | 2,408,162.2 ± 135,939.8 | 295,021.0 | 4,687,431.6 |
| `UniverseExpr` | `n=512` | 9,281.1 ± 181.4 | 153,866.5 ± 9,551.4 | 36,928.9 | 475,007.7 |
| `UniverseExpr` | `n=64` | 1,013.3 ± 5.7 | 14,755.4 ± 159.5 | 4,640.0 | 45,424.3 |
| `UniverseJson` | `n=4096` | 149,539.6 ± 1,791.3 | 2,759,907.2 ± 182,931.8 | 393,364.8 | 6,489,548.9 |
| `UniverseJson` | `n=512` | 17,946.4 ± 229.3 | 187,413.2 ± 11,081.3 | 49,193.8 | 699,915.1 |
| `UniverseJson` | `n=64` | 2,229.1 ± 34.7 | 17,059.7 ± 807.3 | 6,152.0 | 73,208.3 |
| `visitorTransformDeep` | `n=4096` | 36,737.2 ± 475.8 | — | 163,882.7 | — |
| `visitorTransformDeep` | `n=512` | 3,662.4 ± 226.6 | — | 20,496.4 | — |
| `visitorTransformDeep` | `n=64` | 348.9 ± 4.1 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 53,197.4 ± 642.1 | — | 360,462.7 | — |
| `visitorTransformExpr` | `n=512` | 6,576.5 ± 97.9 | — | 45,032.7 | — |
| `visitorTransformExpr` | `n=64` | 800.0 ± 19.9 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 48,561.8 ± 905.5 | — | 229,443.3 | — |
| `visitorTransformMDeep` | `n=512` | 6,124.2 ± 107.4 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 486.9 ± 6.4 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 68,764.5 ± 1,467.3 | — | 447,850.1 | — |
| `visitorTransformMExpr` | `n=512` | 8,341.4 ± 128.0 | — | 50,488.9 | — |
| `visitorTransformMExpr` | `n=64` | 1,032.6 ± 14.2 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 48,306.7 ± 1,175.5 | — | 196,699.2 | — |
| `visitorUniverseDeep` | `n=512` | 5,776.4 ± 56.7 | — | 24,632.6 | — |
| `visitorUniverseDeep` | `n=64` | 621.7 ± 8.2 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 45,900.1 ± 987.1 | — | 196,649.4 | — |
| `visitorUniverseExpr` | `n=512` | 5,544.6 ± 56.5 | — | 24,584.6 | — |
| `visitorUniverseExpr` | `n=64` | 633.4 ± 9.6 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 74,449.2 ± 928.7 | — | 196,686.2 | — |
| `visitorUniverseJson` | `n=512` | 7,766.3 ± 137.4 | — | 24,600.8 | — |
| `visitorUniverseJson` | `n=64` | 1,057.4 ± 17.3 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 8.4 ± 0.2 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 68.5 ± 3.8 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 13.4 ± 0.4 | — | 104.0 | — |
| `UniverseNested` | `-` | 306.7 ± 2.6 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.0 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 6.9 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 11,067.5 ± 245.8 | — | 41,413.2 | — |
| `Modify_powerEach` | `size=16` | 212.2 ± 4.9 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,771.2 ± 99.2 | — | 10,688.4 | — |
| `Modify_powerEach` | `size=4` | 90.3 ± 1.6 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 43,456.1 ± 1,015.0 | — | 164,358.8 | — |
| `Modify_powerEach` | `size=64` | 624.8 ± 1.8 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 46,926.6 ± 715.0 | — | 279,423.9 | — |
| `monocle_powerEach` | `size=16` | 434.7 ± 8.2 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 17,184.0 ± 371.5 | — | 107,330.6 | — |
| `monocle_powerEach` | `size=4` | 146.6 ± 2.2 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 143,208.2 ± 3,168.3 | — | 967,785.2 | — |
| `monocle_powerEach` | `size=64` | 1,756.1 ± 27.3 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 5,656.8 ± 89.7 | — | 28,730.6 | — |
| `naive_powerEach` | `size=16` | 84.4 ± 0.9 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,346.0 ± 21.4 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 21.0 ± 0.4 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 22,489.7 ± 445.6 | — | 114,780.7 | — |
| `naive_powerEach` | `size=64` | 336.9 ± 12.6 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 56,726.3 ± 4,540.2 | — | 210,599.3 | — |
| `Modify_nested` | `size=16` | 1,111.4 ± 14.9 | — | 4,768.0 | — |
| `Modify_nested` | `size=256` | 15,436.1 ± 177.1 | — | 53,673.7 | — |
| `Modify_nested` | `size=4` | 495.9 ± 7.8 | — | 2,240.0 | — |
| `Modify_nested` | `size=64` | 4,064.1 ± 137.6 | — | 14,640.5 | — |
| `monocle_nested` | `size=1024` | 192,253.5 ± 4,180.5 | — | 1,118,750.0 | — |
| `monocle_nested` | `size=16` | 1,987.7 ± 51.1 | — | 15,722.7 | — |
| `monocle_nested` | `size=256` | 72,245.8 ± 1,161.7 | — | 430,203.0 | — |
| `monocle_nested` | `size=4` | 936.7 ± 93.0 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 7,625.2 ± 216.4 | — | 58,912.8 | — |
| `naive_nested` | `size=1024` | 20,264.1 ± 84.5 | — | 115,068.9 | — |
| `naive_nested` | `size=16` | 299.7 ± 4.5 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,215.2 ± 226.7 | — | 29,019.2 | — |
| `naive_nested` | `size=4` | 106.1 ± 2.8 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,205.8 ± 32.8 | — | 7,512.1 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,067.8 ± 15.5 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 20,656.6 ± 754.2 | — | 104,680.6 | — |
| `Modify_sparse` | `size=32` | 278.8 ± 2.0 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,148.2 ± 82.2 | — | 24,785.4 | — |
| `Modify_sparse` | `size=8` | 94.3 ± 1.5 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,514.8 ± 183.2 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 78,728.9 ± 1,160.4 | — | 523,132.7 | — |
| `monocle_sparse` | `size=32` | 779.5 ± 15.0 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 26,247.5 ± 633.7 | — | 166,679.8 | — |
| `monocle_sparse` | `size=8` | 230.6 ± 2.0 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 246.2 ± 1.1 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,230.0 ± 68.1 | — | 24,611.6 | — |
| `naive_sparse` | `size=32` | 63.5 ± 1.1 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,077.6 ± 29.6 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 19.2 ± 0.3 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.7 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.7 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.0 ± 0.0 | 2.1 ± 0.1 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.0 ± 0.0 | 2.0 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.0 ± 0.0 | 2.1 ± 0.1 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.0 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 16.1 ± 0.3 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 28.0 ± 0.5 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 1.9 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 5.3 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 8.9 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 65,645.2 ± 1,313.7 | — | 458,656.5 | — |
| `Cata` | `-` | 45,858.4 ± 259.1 | — | 99,288.3 | — |
| `DerivedAna` | `-` | 28,031.5 ± 362.9 | — | 262,096.2 | — |
| `DerivedCata` | `-` | 19,173.0 ± 260.1 | — | 0.1 | — |
| `DerivedPara` | `-` | 49,787.7 ± 709.9 | — | 361,408.4 | — |
| `FusedAna` | `-` | 19,446.1 ± 1,092.3 | — | 163,816.1 | — |
| `FusedCata` | `-` | 11,775.0 ± 139.2 | — | 0.1 | — |
| `FusedHylo` | `-` | 9,131.6 ± 115.9 | — | 0.1 | — |
| `Hylo` | `-` | 68,288.0 ± 890.0 | — | 295,848.5 | — |
| `TypedAna` | `-` | 46,239.6 ± 992.8 | — | 327,656.3 | — |
| `TypedAnaMEval` | `-` | 247,850.2 ± 2,317.1 | — | 820,521.7 | — |
| `TypedAnaMId` | `-` | 186,314.3 ± 1,604.9 | — | 328,785.3 | — |
| `TypedAnaMOption` | `-` | 188,404.8 ± 2,700.1 | — | 328,801.3 | — |
| `TypedApo` | `-` | 75,076.4 ± 1,557.9 | — | 458,712.5 | — |
| `TypedApoMEval` | `-` | 428,814.3 ± 2,997.7 | — | 2,131,083.1 | — |
| `TypedApoMId` | `-` | 207,141.8 ± 2,228.6 | — | 590,897.5 | — |
| `TypedApoMOption` | `-` | 208,304.8 ± 2,892.6 | — | 590,913.5 | — |
| `TypedCata` | `-` | 43,094.5 ± 434.4 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 255,259.7 ± 6,215.0 | — | 625,129.8 | — |
| `TypedCataMId` | `-` | 182,762.2 ± 2,990.2 | — | 165,977.3 | — |
| `TypedCataMOption` | `-` | 184,975.4 ± 2,026.9 | — | 166,009.3 | — |
| `TypedElgot` | `-` | 43,759.4 ± 531.1 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 288,503.1 ± 1,658.9 | — | 919,794.0 | — |
| `TypedElgotMId` | `-` | 198,055.7 ± 2,046.6 | — | 231,497.4 | — |
| `TypedElgotMOption` | `-` | 199,667.7 ± 5,206.4 | — | 231,513.4 | — |
| `TypedFutu` | `-` | 75,641.4 ± 1,520.0 | — | 458,712.5 | — |
| `TypedFutuMEval` | `-` | 264,780.6 ± 6,568.5 | — | 951,577.9 | — |
| `TypedFutuMId` | `-` | 198,905.2 ± 1,441.3 | — | 459,841.4 | — |
| `TypedFutuMOption` | `-` | 199,359.8 ± 2,156.0 | — | 459,857.4 | — |
| `TypedHisto` | `-` | 60,303.4 ± 1,649.5 | — | 361,432.4 | — |
| `TypedHistoMEval` | `-` | 357,963.2 ± 5,127.5 | — | 2,099,498.5 | — |
| `TypedHistoMId` | `-` | 209,236.7 ± 7,427.3 | — | 460,841.5 | — |
| `TypedHistoMOption` | `-` | 207,738.7 ± 1,970.8 | — | 460,873.5 | — |
| `TypedHylo` | `-` | 29,005.3 ± 279.7 | — | 98,281.8 | — |
| `TypedHyloMEval` | `-` | 322,049.4 ± 3,009.6 | — | 1,083,650.3 | — |
| `TypedHyloMId` | `-` | 216,716.3 ± 2,911.3 | — | 165,977.5 | — |
| `TypedHyloMOption` | `-` | 218,378.7 ± 5,253.7 | — | 165,993.5 | — |
| `TypedMutu` | `-` | 68,646.6 ± 2,026.0 | — | 362,440.5 | — |
| `TypedPara` | `-` | 57,883.2 ± 916.1 | — | 361,432.4 | — |
| `TypedParaMEval` | `-` | 361,578.0 ± 9,754.7 | — | 2,001,218.6 | — |
| `TypedParaMId` | `-` | 197,243.8 ± 2,191.2 | — | 362,561.4 | — |
| `TypedParaMOption` | `-` | 197,163.5 ± 2,923.8 | — | 362,593.4 | — |
| `TypedZygo` | `-` | 83,791.8 ± 2,765.3 | — | 526,256.6 | — |
| `drosteAna` | `-` | 35,992.5 ± 491.7 | — | 327,632.3 | — |
| `drosteCata` | `-` | 31,244.0 ± 296.5 | — | 164,824.2 | — |
| `drosteHylo` | `-` | 39,025.3 ± 226.9 | — | 328,640.3 | — |
| `handAna` | `-` | 19,014.2 ± 177.0 | — | 163,816.1 | — |
| `handCata` | `-` | 10,037.4 ± 61.0 | — | 0.1 | — |
| `handHylo` | `-` | 8,198.7 ± 533.4 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 20,436.6 ± 627.2 | — | 163,816.1 | — |
| `anaFused` | `shape=spine` | 91,922.9 ± 944.4 | — | 510,231.1 | — |
| `anaFusedValue` | `shape=balanced` | 32,763.4 ± 860.9 | — | 262,096.2 | — |
| `anaFusedValue` | `shape=spine` | 96,802.1 ± 1,174.9 | — | 538,886.2 | — |
| `anaGeneric` | `shape=balanced` | 34,854.1 ± 333.8 | — | 327,632.2 | — |
| `anaGeneric` | `shape=spine` | 119,581.0 ± 1,655.9 | — | 538,880.8 | — |
| `anaHand` | `shape=balanced` | 20,661.1 ± 1,710.2 | — | 163,816.1 | — |
| `anaHand` | `shape=spine` | 21,590.0 ± 322.3 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 47,012.1 ± 932.3 | — | 327,656.3 | — |
| `anaHandBasis` | `shape=spine` | 158,503.1 ± 3,915.6 | — | 739,625.1 | — |
| `anaUntyped` | `shape=balanced` | 66,000.1 ± 794.8 | — | 458,656.5 | — |
| `anaUntyped` | `shape=spine` | 105,587.2 ± 3,440.3 | — | 674,080.8 | — |
| `cataFused` | `shape=balanced` | 11,872.0 ± 103.8 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 70,015.5 ± 961.2 | — | 147,675.2 | — |
| `cataFusedValue` | `shape=balanced` | 19,167.0 ± 160.9 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 88,754.6 ± 1,130.2 | — | 155,863.7 | — |
| `cataGeneric` | `shape=balanced` | 34,587.0 ± 630.5 | — | 164,824.2 | — |
| `cataGeneric` | `shape=spine` | 107,415.1 ± 1,554.9 | — | 375,040.8 | — |
| `cataHand` | `shape=balanced` | 10,296.5 ± 185.8 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 20,710.6 ± 72.8 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 43,279.4 ± 524.3 | — | 164,848.3 | — |
| `cataHandBasis` | `shape=spine` | 143,483.9 ± 1,640.8 | — | 575,801.0 | — |
| `cataUntyped` | `shape=balanced` | 46,007.7 ± 545.2 | — | 99,288.3 | — |
| `cataUntyped` | `shape=spine` | 94,225.2 ± 1,814.1 | — | 293,056.7 | — |
| `hyloFused` | `shape=balanced` | 9,821.8 ± 70.0 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 83,162.1 ± 1,142.6 | — | 346,384.9 | — |
| `hyloFusedValue` | `shape=balanced` | 33,433.8 ± 1,267.7 | — | 98,283.2 | — |
| `hyloFusedValue` | `shape=spine` | 103,466.7 ± 1,014.1 | — | 375,033.0 | — |
| `hyloGeneric` | `shape=balanced` | 55,140.5 ± 1,280.9 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 132,475.5 ± 1,473.2 | — | 536,840.9 | — |
| `hyloHand` | `shape=balanced` | 8,812.1 ± 90.8 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 17,242.1 ± 86.5 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 69,820.9 ± 310.5 | — | 295,848.5 | — |
| `hyloUntyped` | `shape=spine` | 116,013.6 ± 1,022.7 | — | 741,728.8 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 1.9 ± 0.0 | 1.9 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 9.6 ± 0.1 | 21.6 ± 0.2 | 72.0 | 168.0 |
| `Modify_6` | `-` | 18.7 ± 0.2 | 45.4 ± 0.7 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 2.6 ± 0.0 | 2.7 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 4,644.9 ± 55.7 | — | 20,200.7 | — |
| `FoldNested` | `size=64` | 422.5 ± 4.3 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 39.8 ± 0.4 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,838.4 ± 38.8 | 24,719.3 ± 196.8 | 12,312.3 | 162,563.9 |
| `FoldPrices` | `size=64` | 119.8 ± 0.8 | 1,735.4 ± 23.0 | 1,560.0 | 15,408.0 |
| `FoldPrices` | `size=8` | 16.7 ± 0.3 | 218.4 ± 11.8 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,137.0 ± 621.3 | 26,952.1 ± 295.3 | 36,897.1 | 176,886.2 |
| `Modify` | `size=64` | 662.4 ± 6.7 | 1,552.5 ± 34.6 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 80.1 ± 0.7 | 215.9 ± 2.7 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 8.6 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 71.8 ± 0.5 | — | 472.0 | — |
| `ServiceGet` | `-` | 4.0 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 49.9 ± 0.4 | — | 400.0 | — |
| `handDrillGet` | `-` | 12.1 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 67.5 ± 1.0 | — | 592.0 | — |
| `handServiceGet` | `-` | 11.7 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 55.2 ± 1.0 | — | 520.0 | — |

