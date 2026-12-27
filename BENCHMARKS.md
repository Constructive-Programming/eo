# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `9aa4ec5f3c3f4db00e140ec63c5d1696e74b6464` · date: `2026-12-27` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.2 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 11.8 ± 0.2 | 9.7 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 20.9 ± 0.4 | 23.6 ± 0.5 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 157.9 ± 2.6 | — | 720.0 | — |
| `ModifyCountry` | `-` | 312.1 ± 5.3 | — | 928.0 | — |
| `ModifyPartner` | `-` | 393.1 ± 17.3 | — | 984.0 | — |
| `ReadCountry` | `-` | 175.4 ± 4.6 | — | 520.0 | — |
| `ReadPartner` | `-` | 210.8 ± 3.0 | — | 485.3 | — |
| `SliceGraftPayload` | `-` | 328.5 ± 16.6 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,578.7 ± 28.4 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,606.8 ± 15.2 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,874.4 ± 36.5 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,630.8 ± 29.1 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,653.8 ± 18.5 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 948.3 ± 30.8 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 609.9 ± 4.6 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 403.6 ± 4.4 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 429.7 ± 5.3 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,320.2 ± 16.3 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,273.4 ± 9.2 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 3.4 ± 0.1 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 61.9 ± 4.5 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 598.1 ± 9.2 | — | 568.0 | — |
| `handwritten_stream` | `-` | 160.3 ± 3.1 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 618.0 ± 8.4 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 3,023.2 ± 76.4 | — | 4,696.0 | — |
| `ClickToJson` | `-` | 2,080.9 ± 31.8 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 893.7 ± 8.1 | — | 2,040.0 | — |
| `WideToJson` | `-` | 625.3 ± 18.5 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,350.4 ± 20.1 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,273.0 ± 12.1 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 933.1 ± 4.9 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,807.1 ± 28.4 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 370.4 ± 17.6 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 310.7 ± 15.7 | — | 706.7 | — |
| `circeStrictFull` | `-` | 372.9 ± 5.7 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.2 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 716.0 ± 23.6 | — | 2,488.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,189.2 ± 9.3 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 326.6 ± 15.5 | — | 640.0 | — |
| `jsoniterStrictFull` | `-` | 1,171.2 ± 15.1 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 479.3 ± 4.1 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 707.8 ± 15.1 | — | 984.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 193.0 ± 2.2 | — | 832.0 | — |
| `decode_native` | `-` | 19.4 ± 0.3 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 186.6 ± 2.6 | — | 832.0 | — |
| `encode_bridged` | `-` | 255.9 ± 5.4 | — | 1,256.0 | — |
| `encode_native` | `-` | 13.0 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 244.9 ± 2.6 | — | 1,224.0 | — |
| `fieldGet_bridged` | `-` | 103.7 ± 1.1 | — | 432.0 | — |
| `fieldGet_native` | `-` | 103.7 ± 1.3 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 396.1 ± 13.1 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 169.8 ± 4.6 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.7 ± 0.1 | — | 72.0 | — |
| `FirstModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.2 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 22.2 ± 0.2 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.1 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 21.4 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.3 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 30.0 ± 0.3 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 27.2 ± 0.1 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.2 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.8 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.5 ± 0.6 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.4 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.4 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 16.7 ± 2.9 | — | 56.0 | — |
| `modifyFDirect` | `-` | 8.0 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 119.1 ± 0.6 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 124.7 ± 1.3 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 120.5 ± 1.5 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 123.0 ± 1.8 | — | 488.0 | — |
| `modifyFExt` | `-` | 15.5 ± 0.9 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.4 ± 0.0 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 30.3 ± 0.5 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 28.1 ± 0.3 | — | 128.0 | — |
| `CodecModifyMiss` | `-` | 34.2 ± 0.2 | — | 184.0 | — |
| `GetterRead` | `-` | 12.5 ± 1.2 | — | 48.0 | — |
| `Patch` | `-` | 6.6 ± 0.2 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 15.6 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 21.5 ± 0.5 | — | 160.0 | — |
| `TransformFocus` | `-` | 860.8 ± 43.8 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,138.5 ± 8.8 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 929.8 ± 39.2 | — | 7,317.3 | — |
| `TransformFocusWrite` | `-` | 8.4 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 22.9 ± 0.3 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 23.0 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 36.4 ± 0.1 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.7 ± 0.4 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.7 ± 0.2 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.5 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 14.0 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 19.4 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 811.6 ± 3.0 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 962.0 ± 7.5 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,366.1 ± 9.3 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 4.5 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.7 ± 0.4 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.5 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 18.8 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.3 ± 0.2 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.3 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 415.7 ± 1.9 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 411.9 ± 5.3 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 279.1 ± 3.0 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.8 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 18.5 ± 0.3 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 5.8 ± 0.1 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 529.2 ± 8.4 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 543.3 ± 8.8 | — | 744.0 | — |
| `encode_hand` | `-` | 141.8 ± 1.0 | — | 768.0 | — |
| `encode_positional` | `-` | 6,414.8 ± 112.6 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 7,818.6 ± 63.9 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 6.3 ± 0.1 | — | 80.0 | — |
| `buildLens3` | `-` | 25.0 ± 0.2 | — | 240.0 | — |
| `buildLens6` | `-` | 45.6 ± 0.3 | — | 480.0 | — |
| `buildLensOptional3` | `-` | 19.6 ± 0.1 | — | 184.0 | — |
| `condHand` | `-` | 1,064.2 ± 26.6 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,112.8 ± 14.2 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,130.7 ± 16.5 | — | 2,848.0 | — |
| `condOptHand` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 8.0 ± 0.2 | — | 40.0 | — |
| `condOptLifted` | `-` | 10.0 ± 0.4 | — | 40.0 | — |
| `condPrism` | `-` | 1,078.7 ± 18.4 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,103.7 ± 20.9 | — | 2,792.0 | — |
| `kitFusedModify` | `-` | 22.8 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.8 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.2 ± 0.3 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 17.9 ± 0.2 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.1 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 5.8 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 29.4 ± 0.3 | — | 72.0 | — |
| `reuseLens6` | `-` | 78.6 ± 1.3 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 41.8 ± 0.2 | — | 136.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 6.3 ± 0.1 | — | 72.0 | — |
| `copyThreeFields` | `-` | 2.8 ± 0.1 | — | 32.0 | — |
| `copyTwoFields` | `-` | 2.9 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 31.5 ± 0.3 | — | 168.0 | — |
| `editNested` | `-` | 8.3 ± 0.1 | — | 72.0 | — |
| `editPick` | `-` | 4.3 ± 0.1 | — | 48.0 | — |
| `editThreeFields` | `-` | 2.8 ± 0.1 | — | 32.0 | — |
| `editTwoFields` | `-` | 2.9 ± 0.0 | — | 32.0 | — |
| `editWhen` | `-` | 7.9 ± 0.1 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 4.0 ± 0.0 | — | 32.0 | — |
| `handEach` | `-` | 30.9 ± 0.4 | — | 168.0 | — |
| `handPick` | `-` | 4.1 ± 0.1 | — | 48.0 | — |
| `handWhen` | `-` | 4.6 ± 0.1 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 3.7 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 6.4 ± 0.0 | — | 72.0 | — |
| `twoLenses` | `-` | 35.3 ± 0.5 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,241.0 ± 10.9 | 1,246.2 ± 13.3 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 157.7 ± 1.1 | 157.1 ± 1.6 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 21.5 ± 0.1 | 21.1 ± 0.2 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,168.5 ± 24.0 | 2,154.5 ± 39.2 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 161.1 ± 1.5 | 158.1 ± 0.9 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 26.2 ± 0.2 | 26.4 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `chainNestedGet` | `-` | 8.9 ± 0.1 | — | 0.0 | — |
| `chainNestedModify` | `-` | 19.2 ± 0.2 | — | 104.0 | — |
| `genLensGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `genNestedGet` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `genNestedModify` | `-` | 21.1 ± 0.1 | — | 104.0 | — |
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
| `rawNestedGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `rawNestedModify` | `-` | 9.0 ± 0.1 | — | 104.0 | — |
| `rawPairLensModify` | `-` | 2.8 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.3 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 4.3 ± 0.0 | 8.2 ± 0.6 | 0.0 | 0.0 |
| `Get_6` | `-` | 7.8 ± 0.0 | 25.7 ± 2.0 | 0.0 | 0.0 |
| `Get_mixed` | `-` | 2.6 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 354,936.9 ± 2,874.8 | — | 1,261,874.5 | — |
| `Eval` | `size=small` | 6,374.8 ± 53.0 | — | 24,173.4 | — |
| `StateTEither` | `size=large` | 467,627.4 ± 10,502.7 | — | 2,005,150.5 | — |
| `StateTEither` | `size=small` | 8,230.9 ± 71.9 | — | 36,186.7 | — |
| `StateTEitherPerCall` | `size=large` | 455,447.9 ± 11,038.1 | — | 2,005,376.0 | — |
| `StateTEitherPerCall` | `size=small` | 8,444.5 ± 146.0 | — | 36,456.1 | — |
| `StateTEitherTEval` | `size=large` | 853,085.3 ± 15,505.4 | — | 3,329,511.1 | — |
| `StateTEitherTEval` | `size=small` | 16,776.8 ± 233.3 | — | 66,912.8 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 841,455.1 ± 17,028.6 | — | 3,328,684.1 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 17,121.8 ± 475.8 | — | 67,157.5 | — |
| `handWritten` | `size=large` | 144,495.2 ± 1,968.5 | — | 709,617.0 | — |
| `handWritten` | `size=small` | 2,556.9 ± 14.1 | — | 13,664.0 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.5 ± 0.0 | 3.7 ± 0.0 | 32.0 | 32.0 |
| `Get_6` | `-` | 6.6 ± 0.0 | 23.6 ± 0.5 | 0.0 | 0.0 |
| `ReverseGet` | `-` | 3.3 ± 0.0 | 3.3 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet_6` | `-` | 10.4 ± 0.1 | 26.9 ± 0.1 | 96.0 | 96.0 |
| `ReverseGet_mixed` | `-` | 4.6 ± 0.1 | 9.4 ± 0.1 | 48.0 | 48.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 409,337.2 ± 8,075.0 | — | 1,066,775.8 | — |
| `cModifyId` | `size=64` | 51,570.3 ± 1,017.2 | — | 136,293.5 | — |
| `cModifyId` | `size=8` | 8,614.1 ± 141.1 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 214,225.1 ± 3,979.0 | — | 797,980.9 | — |
| `cReadId` | `size=64` | 25,709.9 ± 668.0 | — | 101,336.7 | — |
| `cReadId` | `size=8` | 4,051.7 ± 89.3 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 205,036.9 ± 3,224.4 | — | 797,978.3 | — |
| `cReadStreet` | `size=64` | 25,832.3 ± 459.4 | — | 101,336.7 | — |
| `cReadStreet` | `size=8` | 4,055.6 ± 121.2 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 406,055.5 ± 6,602.2 | — | 1,066,702.3 | — |
| `cReplaceId` | `size=64` | 52,592.9 ± 886.1 | — | 136,245.7 | — |
| `cReplaceId` | `size=8` | 8,707.7 ± 119.8 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 359,327.1 ± 4,020.4 | — | 1,295,059.6 | — |
| `cSumPrices` | `size=64` | 43,650.5 ± 361.7 | — | 161,943.4 | — |
| `cSumPrices` | `size=8` | 6,674.1 ± 150.9 | — | 23,696.1 | — |
| `jMiss` | `size=512` | 181.1 ± 7.2 | — | 0.1 | — |
| `jMiss` | `size=64` | 182.7 ± 4.9 | — | 0.0 | — |
| `jMiss` | `size=8` | 174.2 ± 4.1 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 183.0 ± 5.6 | — | 0.1 | — |
| `jMissStrict` | `size=64` | 179.4 ± 4.5 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 180.1 ± 7.2 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 177.7 ± 0.8 | — | 0.1 | — |
| `jModifyAbsentLenient` | `size=64` | 179.8 ± 6.7 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 183.5 ± 9.4 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 177.0 ± 1.6 | — | 0.1 | — |
| `jModifyAbsentStrict` | `size=64` | 181.2 ± 6.1 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 176.6 ± 1.3 | — | 0.0 | — |
| `jModifyId` | `size=512` | 3,880.9 ± 103.2 | — | 41,921.1 | — |
| `jModifyId` | `size=64` | 493.1 ± 4.5 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 112.8 ± 2.1 | — | 960.0 | — |
| `jModifyIdRejected` | `size=512` | 46.1 ± 0.8 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 46.3 ± 0.7 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 47.1 ± 1.4 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 119,853.6 ± 1,729.7 | — | 132,130.7 | — |
| `jModifyPrices` | `size=64` | 15,081.9 ± 432.8 | — | 16,680.4 | — |
| `jModifyPrices` | `size=8` | 1,994.8 ± 36.9 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 38.0 ± 0.5 | — | 48.0 | — |
| `jReadId` | `size=64` | 38.5 ± 0.9 | — | 48.0 | — |
| `jReadId` | `size=8` | 37.6 ± 0.6 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 198.3 ± 2.8 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 200.6 ± 5.7 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 198.5 ± 3.1 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 3,794.7 ± 22.5 | — | 41,889.1 | — |
| `jReplaceId` | `size=64` | 474.5 ± 8.2 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 111.3 ± 2.1 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 83,800.6 ± 4,915.7 | — | 24,652.2 | — |
| `jSumAbsentStrict` | `size=64` | 10,555.4 ± 389.8 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,438.5 ± 63.1 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 86,637.0 ± 2,010.8 | — | 51,324.6 | — |
| `jSumPrices` | `size=64` | 11,795.9 ± 458.5 | — | 6,536.2 | — |
| `jSumPrices` | `size=8` | 1,465.6 ± 19.3 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 85.8 ± 1.3 | — | 320.0 | — |
| `MapDrillModify` | `-` | 34.7 ± 0.2 | — | 216.0 | — |
| `MapGet` | `-` | 2.8 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 64.8 ± 1.4 | — | 216.0 | — |
| `handEnvUse` | `-` | 84.8 ± 0.6 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 34.0 ± 0.4 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 61.4 ± 0.6 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.2 ± 0.1 | 4.7 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 27.6 ± 0.4 | 30.2 ± 0.7 | 152.0 | 176.0 |
| `Replace` | `-` | 3.8 ± 0.3 | 3.5 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 14,577.2 ± 762.1 | — | 43,035.8 | — |
| `Fold_powerEach` | `size=256` | 3,188.4 ± 90.4 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 377.3 ± 2.9 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 85.2 ± 0.9 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 52,916.0 ± 2,830.7 | — | 331,134.1 | — |
| `Modify_multiFocus` | `size=256` | 11,469.0 ± 169.9 | — | 76,112.8 | — |
| `Modify_multiFocus` | `size=32` | 1,412.4 ± 19.8 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 225.1 ± 4.0 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 35,024.7 ± 382.4 | — | 115,177.1 | — |
| `Modify_powerEach` | `size=256` | 8,358.1 ± 131.6 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 1,015.6 ± 14.0 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 199.7 ± 4.0 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,602.1 ± 100.7 | — | 65,578.2 | — |
| `naive_listMap` | `size=256` | 2,137.2 ± 31.8 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 255.2 ± 2.0 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 33.9 ± 0.4 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,095.8 ± 60.5 | — | 16,129.1 | — |
| `naive_sumQty` | `size=256` | 728.9 ± 42.5 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 58.7 ± 0.3 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 8.0 ± 0.2 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 33.0 ± 0.3 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 124.7 ± 0.9 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 9.5 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 31.4 ± 0.3 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 29.9 ± 0.3 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 8.8 ± 0.2 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 16.4 ± 0.5 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 160.6 ± 1.5 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.4 ± 0.5 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,168.0 ± 71.9 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,075.8 ± 12.6 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionMiss_chain` | `-` | 39.5 ± 0.3 | 47.6 ± 0.8 | 192.0 | 96.0 |
| `GetOption_chain` | `-` | 25.2 ± 0.4 | 47.3 ± 0.7 | 112.0 | 96.0 |
| `Get_pickConditional` | `-` | 3.2 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 20.2 ± 0.1 | 21.8 ± 0.1 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 42.1 ± 0.4 | 71.0 ± 1.1 | 136.0 | 304.0 |
| `Modify_6` | `-` | 91.3 ± 0.7 | 122.7 ± 1.8 | 184.0 | 496.0 |
| `Modify_chain` | `-` | 68.9 ± 0.9 | 150.1 ± 3.5 | 304.0 | 488.0 |
| `Modify_firstQty` | `-` | 14.8 ± 0.2 | 13.9 ± 0.2 | 104.0 | 104.0 |
| `Modify_loyalty` | `-` | 14.8 ± 1.0 | 16.4 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 17.9 ± 0.2 | — | 64.0 | — |
| `Replace_0` | `-` | 4.7 ± 0.1 | 3.9 ± 0.1 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 8.2 ± 0.2 | 8.2 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 9.3 ± 0.3 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 16.6 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 16.7 ± 0.3 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 16.6 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 34,388.4 ± 7,221.6 | — | 92,483.5 | — |
| `ModifyNames` | `size=64` | 3,856.0 ± 189.9 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 545.6 ± 3.8 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 35.7 ± 0.4 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 35.8 ± 1.1 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 35.6 ± 0.5 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 112.4 ± 1.4 | — | 320.0 | — |
| `ModifyStreet` | `size=64` | 113.2 ± 1.0 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 114.8 ± 1.8 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.7 ± 0.4 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.7 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.7 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 35.3 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 35.3 ± 0.5 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 35.1 ± 0.2 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 102,918.5 ± 630.5 | — | 382,770.0 | — |
| `monocleModifyNames` | `size=64` | 9,904.4 ± 752.1 | — | 39,848.3 | — |
| `monocleModifyNames` | `size=8` | 1,440.5 ± 23.3 | — | 5,410.7 | — |
| `monocleModifyStreet` | `size=512` | 57,495.7 ± 714.0 | — | 169,081.7 | — |
| `monocleModifyStreet` | `size=64` | 6,462.0 ± 747.0 | — | 20,888.2 | — |
| `monocleModifyStreet` | `size=8` | 944.9 ± 7.3 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 36,566.8 ± 222.4 | — | 69,794.5 | — |
| `monocleReadStreet` | `size=64` | 4,673.8 ± 26.5 | — | 8,848.2 | — |
| `monocleReadStreet` | `size=8` | 486.9 ± 7.1 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 70,805.3 ± 358.0 | — | 226,300.5 | — |
| `naiveModifyNames` | `size=64` | 9,078.7 ± 48.1 | — | 27,937.4 | — |
| `naiveModifyNames` | `size=8` | 1,092.9 ± 20.2 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 57,558.0 ± 562.3 | — | 169,063.1 | — |
| `naiveModifyStreet` | `size=64` | 7,437.8 ± 71.2 | — | 20,881.1 | — |
| `naiveModifyStreet` | `size=8` | 927.0 ± 18.5 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 36,834.5 ± 553.3 | — | 69,794.3 | — |
| `naiveReadStreet` | `size=64` | 4,700.3 ± 49.5 | — | 8,848.2 | — |
| `naiveReadStreet` | `size=8` | 489.2 ± 9.3 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 259,837.9 ± 13,464.7 | — | 622,389.6 | — |
| `Names` | `size=64` | 32,371.7 ± 738.1 | — | 79,286.0 | — |
| `Names` | `size=8` | 4,284.7 ± 62.5 | — | 10,928.2 | — |
| `Street` | `size=512` | 1,062.2 ± 9.7 | — | 2,673.5 | — |
| `Street` | `size=64` | 1,068.1 ± 13.0 | — | 2,720.2 | — |
| `Street` | `size=8` | 1,049.7 ± 19.9 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 1,015.1 ± 13.4 | — | 2,649.4 | — |
| `StreetCreate` | `size=64` | 1,019.8 ± 12.8 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 1,017.7 ± 35.7 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 81.2 ± 1.1 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 78.5 ± 0.3 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 75.3 ± 0.6 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 33.3 ± 0.5 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 32.8 ± 0.7 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 33.6 ± 1.9 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,032.7 ± 10.0 | — | 2,689.4 | — |
| `StreetPlace` | `size=64` | 1,029.6 ± 15.8 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 1,017.3 ± 10.0 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 32.0 ± 0.5 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 31.9 ± 0.2 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 31.8 ± 0.3 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 35.2 ± 0.3 | — | 104.1 | — |
| `StreetStrictMiss` | `size=64` | 35.1 ± 0.3 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 35.2 ± 1.8 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 48.4 ± 0.3 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 46.6 ± 0.6 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 45.6 ± 0.4 | — | 232.0 | — |
| `SumPrices` | `size=512` | 9,605.0 ± 113.3 | — | 34,958.2 | — |
| `SumPrices` | `size=64` | 1,054.5 ± 15.6 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 134.6 ± 3.4 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,965.9 ± 51.8 | — | 20,616.8 | — |
| `SumPricesMiss` | `size=64` | 712.3 ± 6.5 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 102.8 ± 1.7 | — | 448.0 | — |
| `directNames` | `size=512` | 248,628.2 ± 4,669.5 | — | 601,828.1 | — |
| `directNames` | `size=64` | 31,042.6 ± 423.2 | — | 77,198.7 | — |
| `directNames` | `size=8` | 4,213.6 ± 82.7 | — | 10,616.2 | — |
| `directStreet` | `size=512` | 1,032.8 ± 35.7 | — | 2,705.4 | — |
| `directStreet` | `size=64` | 1,038.4 ± 22.1 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 1,058.3 ± 12.3 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 247,122.8 ± 4,694.8 | — | 614,285.1 | — |
| `hcursorNames` | `size=64` | 30,633.7 ± 1,335.6 | — | 77,848.2 | — |
| `hcursorNames` | `size=8` | 4,321.8 ± 133.9 | — | 10,760.2 | — |
| `hcursorStreet` | `size=512` | 1,134.1 ± 37.8 | — | 3,009.6 | — |
| `hcursorStreet` | `size=64` | 1,127.0 ± 38.4 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 1,138.8 ± 22.6 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 236,055.6 ± 2,309.8 | — | 1,119,847.2 | — |
| `monocleNames` | `size=64` | 25,541.2 ± 714.6 | — | 133,929.7 | — |
| `monocleNames` | `size=8` | 3,826.0 ± 55.6 | — | 19,339.4 | — |
| `monocleStreet` | `size=512` | 188,686.2 ± 2,521.4 | — | 906,106.0 | — |
| `monocleStreet` | `size=64` | 21,872.7 ± 577.2 | — | 112,406.8 | — |
| `monocleStreet` | `size=8` | 3,315.3 ± 20.3 | — | 16,925.5 | — |
| `naiveNames` | `size=512` | 206,560.6 ± 6,036.9 | — | 963,341.1 | — |
| `naiveNames` | `size=64` | 23,873.5 ± 175.7 | — | 119,793.1 | — |
| `naiveNames` | `size=8` | 3,493.6 ± 50.2 | — | 17,680.1 | — |
| `naiveStreet` | `size=512` | 192,489.0 ± 5,089.4 | — | 909,182.4 | — |
| `naiveStreet` | `size=64` | 22,343.8 ± 1,042.6 | — | 112,735.2 | — |
| `naiveStreet` | `size=8` | 3,336.2 ± 42.8 | — | 16,917.5 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 4,108.3 ± 50.4 | — | 42,027.7 | — |
| `ModifyStreet` | `size=64` | 678.5 ± 7.6 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 313.6 ± 12.5 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 202.3 ± 3.1 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 197.1 ± 5.5 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 198.5 ± 6.2 | — | 128.0 | — |
| `SumPrices` | `size=512` | 86,905.6 ± 1,492.6 | — | 51,377.8 | — |
| `SumPrices` | `size=64` | 11,004.4 ± 173.6 | — | 6,537.3 | — |
| `SumPrices` | `size=8` | 1,495.3 ± 25.7 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 177,932.3 ± 25,457.8 | — | 333,563.4 | — |
| `monocleModifyStreet` | `size=64` | 19,889.6 ± 186.6 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,083.1 ± 31.8 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 98,305.1 ± 3,279.0 | — | 193,236.2 | — |
| `monocleReadStreet` | `size=64` | 12,129.5 ± 131.6 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,790.2 ± 15.4 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 425,789.0 ± 6,713.1 | — | 1,178,447.0 | — |
| `monocleSumPrices` | `size=64` | 16,131.4 ± 305.2 | — | 45,841.7 | — |
| `monocleSumPrices` | `size=8` | 2,415.8 ± 47.0 | — | 6,333.4 | — |
| `naiveModifyStreet` | `size=512` | 164,139.0 ± 1,397.6 | — | 333,570.5 | — |
| `naiveModifyStreet` | `size=64` | 19,825.4 ± 141.7 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,071.9 ± 46.1 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 95,652.0 ± 1,703.3 | — | 193,233.9 | — |
| `naiveReadStreet` | `size=64` | 11,962.9 ± 170.7 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,767.6 ± 9.1 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 101,312.6 ± 1,833.2 | — | 230,126.7 | — |
| `naiveSumPrices` | `size=64` | 12,582.7 ± 131.2 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,879.5 ± 29.8 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 36,615.5 ± 464.1 | — | 792.9 | — |
| `nativeReadStreet` | `size=64` | 5,181.6 ± 161.5 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 981.6 ± 7.2 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 75,542.4 ± 1,736.5 | — | 147,839.3 | — |
| `nativeSumPrices` | `size=64` | 9,503.0 ± 160.9 | — | 18,721.1 | — |
| `nativeSumPrices` | `size=8` | 1,378.9 ± 8.8 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,589.4 ± 24.3 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 292.6 ± 3.2 | — | 568.0 | — |
| `EachModify` | `size=8` | 46.8 ± 0.9 | — | 120.0 | — |
| `handMap` | `size=512` | 1,857.3 ± 19.5 | — | 8,248.0 | — |
| `handMap` | `size=64` | 201.5 ± 2.5 | — | 296.0 | — |
| `handMap` | `size=8` | 23.5 ± 0.4 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 109,644.6 ± 819.2 | — | 491,611.7 | — |
| `EverywhereVarName` | `n=512` | 14,208.5 ± 184.8 | — | 61,449.5 | — |
| `EverywhereVarName` | `n=64` | 1,742.8 ± 91.8 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 121,210.0 ± 1,651.0 | — | 524,409.0 | — |
| `EverywhereVarNameGeneric` | `n=512` | 17,402.9 ± 164.8 | — | 73,761.8 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,859.5 ± 15.9 | — | 8,224.0 | — |
| `TransformCDeep` | `n=4096` | 98,361.9 ± 1,360.7 | — | 409,791.6 | — |
| `TransformCDeep` | `n=512` | 8,649.3 ± 91.0 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 1,019.3 ± 12.0 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 104,952.8 ± 1,524.2 | — | 458,780.4 | — |
| `TransformCExpr` | `n=512` | 12,745.5 ± 91.9 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,574.8 ± 10.4 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 98,511.8 ± 840.1 | — | 397,631.7 | — |
| `TransformDeep` | `n=512` | 7,858.9 ± 99.6 | — | 20,520.8 | — |
| `TransformDeep` | `n=64` | 723.3 ± 12.3 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 89,508.5 ± 1,642.8 | 172,052.7 ± 10,060.6 | 360,513.1 | 753,741.2 |
| `TransformExpr` | `n=512` | 11,494.2 ± 126.9 | 15,426.5 ± 143.7 | 45,057.2 | 69,585.6 |
| `TransformExpr` | `n=64` | 1,359.7 ± 15.6 | 2,516.6 ± 12.8 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 168,495.2 ± 2,826.5 | — | 801,178.6 | — |
| `TransformMDeep` | `n=512` | 18,536.8 ± 82.5 | — | 84,209.9 | — |
| `TransformMDeep` | `n=64` | 1,857.5 ± 83.5 | — | 7,165.4 | — |
| `TransformMExpr` | `n=4096` | 156,272.9 ± 1,551.3 | 186,541.9 ± 21,897.0 | 638,473.7 | 793,775.8 |
| `TransformMExpr` | `n=512` | 20,890.9 ± 153.1 | 23,756.8 ± 2,412.7 | 89,602.1 | 97,642.4 |
| `TransformMExpr` | `n=64` | 2,357.4 ± 18.4 | 3,254.5 ± 129.2 | 9,656.0 | 13,008.1 |
| `UniverseDeep` | `n=4096` | 89,906.8 ± 1,742.6 | — | 360,689.4 | — |
| `UniverseDeep` | `n=512` | 10,944.2 ± 104.8 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,719.6 ± 9.2 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 79,548.6 ± 2,926.8 | 2,996,410.4 ± 144,706.5 | 295,033.9 | 4,687,858.5 |
| `UniverseExpr` | `n=512` | 11,199.8 ± 187.9 | 204,002.5 ± 7,108.5 | 36,929.1 | 475,013.0 |
| `UniverseExpr` | `n=64` | 1,267.0 ± 19.8 | 18,316.7 ± 814.4 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 202,407.1 ± 3,797.7 | 3,510,556.8 ± 201,543.2 | 393,403.3 | 6,883,262.4 |
| `UniverseJson` | `n=512` | 23,104.1 ± 257.5 | 245,195.8 ± 8,940.4 | 49,194.4 | 699,921.0 |
| `UniverseJson` | `n=64` | 2,946.0 ± 41.9 | 23,589.5 ± 362.7 | 6,152.1 | 73,208.5 |
| `visitorTransformDeep` | `n=4096` | 42,965.0 ± 759.3 | — | 163,887.3 | — |
| `visitorTransformDeep` | `n=512` | 4,948.5 ± 53.9 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 436.3 ± 6.0 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 64,617.7 ± 483.9 | — | 360,471.0 | — |
| `visitorTransformExpr` | `n=512` | 7,548.1 ± 59.7 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 984.0 ± 5.9 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 67,402.6 ± 11,434.5 | — | 338,694.4 | — |
| `visitorTransformMDeep` | `n=512` | 6,223.6 ± 62.3 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 581.7 ± 5.7 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 88,576.7 ± 1,329.9 | — | 447,864.5 | — |
| `visitorTransformMExpr` | `n=512` | 10,289.4 ± 93.0 | — | 50,489.1 | — |
| `visitorTransformMExpr` | `n=64` | 1,333.7 ± 7.3 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 54,832.8 ± 609.5 | — | 196,703.9 | — |
| `visitorUniverseDeep` | `n=512` | 6,514.4 ± 97.6 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 749.5 ± 9.3 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,853.9 ± 504.2 | — | 196,654.5 | — |
| `visitorUniverseExpr` | `n=512` | 6,521.8 ± 74.3 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 797.6 ± 4.2 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 102,770.0 ± 1,187.5 | — | 196,706.8 | — |
| `visitorUniverseJson` | `n=512` | 9,220.0 ± 66.6 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,350.0 ± 12.3 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.8 ± 0.1 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.5 ± 0.2 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 87.4 ± 3.6 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 15.0 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 395.3 ± 5.5 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.0 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,207.2 ± 70.7 | — | 41,413.7 | — |
| `Modify_powerEach` | `size=16` | 258.8 ± 4.2 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 3,030.1 ± 21.1 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 124.1 ± 1.7 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 51,378.1 ± 1,853.6 | — | 164,371.6 | — |
| `Modify_powerEach` | `size=64` | 773.9 ± 13.7 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 60,911.5 ± 411.9 | — | 279,433.4 | — |
| `monocle_powerEach` | `size=16` | 599.8 ± 3.1 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 21,524.0 ± 273.4 | — | 107,331.3 | — |
| `monocle_powerEach` | `size=4` | 212.8 ± 5.6 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 181,197.9 ± 4,914.6 | — | 967,847.1 | — |
| `monocle_powerEach` | `size=64` | 2,146.9 ± 10.8 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 6,753.2 ± 44.7 | — | 28,731.1 | — |
| `naive_powerEach` | `size=16` | 101.2 ± 0.6 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,616.4 ± 11.9 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 25.2 ± 0.3 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 26,992.8 ± 189.7 | — | 114,788.0 | — |
| `naive_powerEach` | `size=64` | 396.2 ± 3.4 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 69,169.5 ± 5,524.5 | — | 210,485.9 | — |
| `Modify_nested` | `size=16` | 1,450.3 ± 12.7 | — | 4,744.1 | — |
| `Modify_nested` | `size=256` | 17,762.1 ± 277.1 | — | 53,731.0 | — |
| `Modify_nested` | `size=4` | 688.8 ± 22.9 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 4,667.3 ± 117.5 | — | 14,640.5 | — |
| `monocle_nested` | `size=1024` | 250,664.3 ± 2,488.3 | — | 1,118,856.3 | — |
| `monocle_nested` | `size=16` | 2,656.7 ± 28.8 | — | 15,696.1 | — |
| `monocle_nested` | `size=256` | 94,586.6 ± 4,156.8 | — | 430,209.5 | — |
| `monocle_nested` | `size=4` | 1,358.8 ± 100.9 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 8,997.3 ± 64.1 | — | 58,834.6 | — |
| `naive_nested` | `size=1024` | 21,846.5 ± 185.8 | — | 115,071.8 | — |
| `naive_nested` | `size=16` | 380.3 ± 26.0 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,265.3 ± 52.4 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 126.4 ± 2.1 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,330.3 ± 20.6 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,343.2 ± 29.0 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 39,147.2 ± 23,750.7 | — | 104,695.6 | — |
| `Modify_sparse` | `size=32` | 345.0 ± 1.5 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,733.4 ± 51.0 | — | 24,785.6 | — |
| `Modify_sparse` | `size=8` | 119.7 ± 1.2 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,897.0 ± 46.1 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 106,406.2 ± 1,086.4 | — | 523,145.9 | — |
| `monocle_sparse` | `size=32` | 1,058.3 ± 8.9 | — | 7,032.0 | — |
| `monocle_sparse` | `size=512` | 33,251.0 ± 322.2 | — | 166,685.8 | — |
| `monocle_sparse` | `size=8` | 347.5 ± 15.8 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 287.6 ± 2.1 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,969.7 ± 23.4 | — | 24,612.3 | — |
| `naive_sparse` | `size=32` | 74.2 ± 0.5 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,174.7 ± 17.3 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 25.1 ± 0.3 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOptionMiss_6` | `-` | 17.3 ± 0.1 | 31.7 ± 0.2 | 32.0 | 80.0 |
| `GetOptionPresent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_6` | `-` | 17.7 ± 0.1 | 31.4 ± 0.3 | 48.0 | 96.0 |
| `GetRightAbsent` | `-` | 1.0 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.3 ± 0.1 | 2.4 ± 0.0 | 16.0 | 16.0 |
| `Modify_6` | `-` | 28.6 ± 0.1 | 70.0 ± 1.0 | 152.0 | 264.0 |
| `ReverseGet` | `-` | 2.3 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet_6` | `-` | 10.5 ± 0.2 | 26.9 ± 0.2 | 96.0 | 96.0 |
| `RightReverseGet` | `-` | 2.3 ± 0.0 | 2.7 ± 0.1 | 16.0 | 16.0 |
| `TearGetOptionMiss_6` | `-` | 24.3 ± 0.3 | — | 96.0 | — |
| `TearGetOption_6` | `-` | 21.7 ± 0.3 | — | 48.0 | — |
| `TearModify_6` | `-` | 31.0 ± 0.4 | — | 152.0 | — |
| `TearReverseGet_6` | `-` | 10.4 ± 0.1 | — | 96.0 | — |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 8.6 ± 0.1 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 18.4 ± 0.2 | — | 120.0 | — |
| `ReverseGet_mixed` | `-` | 9.0 ± 0.1 | — | 72.0 | — |
| `naiveBuild_0` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.9 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 11.5 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 85,061.8 ± 727.7 | — | 458,656.6 | — |
| `Cata` | `-` | 59,704.1 ± 1,019.3 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 36,417.2 ± 331.8 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 22,645.2 ± 330.9 | — | 0.2 | — |
| `DerivedPara` | `-` | 67,262.8 ± 1,515.2 | — | 361,408.5 | — |
| `FusedAna` | `-` | 20,560.1 ± 226.1 | — | 163,816.1 | — |
| `FusedCata` | `-` | 14,724.6 ± 179.2 | — | 0.1 | — |
| `FusedHylo` | `-` | 10,631.5 ± 44.1 | — | 0.1 | — |
| `Hylo` | `-` | 89,341.3 ± 736.4 | — | 295,848.6 | — |
| `TypedAna` | `-` | 66,122.5 ± 1,918.1 | — | 327,656.5 | — |
| `TypedAnaMEval` | `-` | 331,062.0 ± 2,146.7 | — | 817,794.4 | — |
| `TypedAnaMId` | `-` | 231,477.0 ± 1,505.5 | — | 328,785.6 | — |
| `TypedAnaMOption` | `-` | 231,746.1 ± 4,260.9 | — | 328,801.6 | — |
| `TypedApo` | `-` | 97,946.7 ± 655.1 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 612,482.0 ± 10,278.9 | — | 2,131,084.4 | — |
| `TypedApoMId` | `-` | 270,713.4 ± 3,151.2 | — | 590,897.9 | — |
| `TypedApoMOption` | `-` | 266,030.9 ± 2,091.1 | — | 590,913.9 | — |
| `TypedCata` | `-` | 55,032.3 ± 629.1 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 321,744.3 ± 9,737.3 | — | 625,130.3 | — |
| `TypedCataMId` | `-` | 236,963.3 ± 1,737.9 | — | 165,977.7 | — |
| `TypedCataMOption` | `-` | 240,762.1 ± 6,009.2 | — | 166,009.7 | — |
| `TypedElgot` | `-` | 55,627.8 ± 932.8 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 395,398.7 ± 20,727.2 | — | 919,794.8 | — |
| `TypedElgotMId` | `-` | 255,419.3 ± 9,166.7 | — | 231,497.8 | — |
| `TypedElgotMOption` | `-` | 254,633.4 ± 7,470.2 | — | 231,513.8 | — |
| `TypedFutu` | `-` | 98,268.1 ± 742.7 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 358,303.0 ± 4,084.8 | — | 951,578.5 | — |
| `TypedFutuMId` | `-` | 250,208.5 ± 2,617.6 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 254,266.7 ± 5,206.1 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 73,030.9 ± 406.9 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 526,611.5 ± 4,632.7 | — | 2,099,499.8 | — |
| `TypedHistoMId` | `-` | 269,656.1 ± 5,013.4 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 270,126.6 ± 5,555.3 | — | 460,873.9 | — |
| `TypedHylo` | `-` | 35,236.5 ± 276.8 | — | 98,280.2 | — |
| `TypedHyloMEval` | `-` | 434,971.0 ± 3,922.3 | — | 1,083,651.1 | — |
| `TypedHyloMId` | `-` | 284,424.0 ± 2,828.3 | — | 165,978.0 | — |
| `TypedHyloMOption` | `-` | 285,103.8 ± 2,236.1 | — | 165,994.0 | — |
| `TypedMutu` | `-` | 84,433.7 ± 1,395.6 | — | 362,440.6 | — |
| `TypedPara` | `-` | 75,747.1 ± 683.3 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 520,757.1 ± 5,486.5 | — | 2,001,219.8 | — |
| `TypedParaMId` | `-` | 251,855.6 ± 2,757.7 | — | 362,561.8 | — |
| `TypedParaMOption` | `-` | 262,177.5 ± 9,744.8 | — | 362,593.8 | — |
| `TypedZygo` | `-` | 106,016.4 ± 1,002.4 | — | 526,256.8 | — |
| `drosteAna` | `-` | 46,354.6 ± 273.6 | — | 327,632.3 | — |
| `drosteCata` | `-` | 38,431.7 ± 533.7 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 63,539.4 ± 416.1 | — | 328,640.4 | — |
| `handAna` | `-` | 20,973.7 ± 267.8 | — | 163,816.1 | — |
| `handCata` | `-` | 12,620.2 ± 128.0 | — | 0.1 | — |
| `handHylo` | `-` | 9,765.9 ± 318.4 | — | 0.1 | — |

## SchemesChainBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `hand` | `events=20000` | 119,294.7 ± 745.3 | — | 900,000.8 | — |
| `hand` | `events=500` | 2,640.9 ± 15.8 | — | 17,856.0 | — |
| `hyloFused` | `events=20000` | 88,404.2 ± 1,794.2 | — | 262,048.6 | — |
| `hyloFused` | `events=500` | 560.0 ± 3.7 | — | 0.0 | — |
| `hyloFusedValue` | `events=20000` | 170,362.5 ± 12,445.8 | — | 900,001.2 | — |
| `hyloFusedValue` | `events=500` | 3,225.8 ± 12.8 | — | 13,952.0 | — |
| `logAna` | `events=20000` | 151,489.3 ± 862.3 | — | 1,052,833.1 | — |
| `logAna` | `events=500` | 1,890.2 ± 15.1 | — | 11,000.0 | — |
| `logAnaHand` | `events=20000` | 48,979.3 ± 1,489.1 | — | 440,000.3 | — |
| `logAnaHand` | `events=500` | 1,204.7 ± 13.6 | — | 11,000.0 | — |
| `logCata` | `events=20000` | 121,067.4 ± 870.9 | — | 262,066.0 | — |
| `logCata` | `events=500` | 2,788.9 ± 156.6 | — | 0.0 | — |
| `logCataHand` | `events=20000` | 71,490.3 ± 2,110.9 | — | 262,048.5 | — |
| `logCataHand` | `events=500` | 1,305.1 ± 16.4 | — | 3,904.0 | — |
| `logHylo` | `events=20000` | 138,509.6 ± 672.6 | — | 612,833.0 | — |
| `logHylo` | `events=500` | 1,260.5 ± 22.9 | — | 0.0 | — |
| `logHyloHand` | `events=20000` | 26,087.6 ± 590.9 | — | 0.2 | — |
| `logHyloHand` | `events=500` | 666.6 ± 7.1 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 21,410.6 ± 142.3 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 110,992.8 ± 872.8 | — | 510,227.3 | — |
| `anaFusedValue` | `shape=balanced` | 40,586.5 ± 440.9 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 114,844.2 ± 999.9 | — | 538,882.6 | — |
| `anaGeneric` | `shape=balanced` | 44,906.0 ± 1,377.9 | — | 327,632.3 | — |
| `anaGeneric` | `shape=spine` | 138,075.0 ± 1,153.4 | — | 538,881.0 | — |
| `anaHand` | `shape=balanced` | 21,610.8 ± 327.6 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 26,551.8 ± 503.9 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 63,203.8 ± 678.6 | — | 327,656.4 | — |
| `anaHandBasis` | `shape=spine` | 188,706.0 ± 2,315.6 | — | 739,625.3 | — |
| `anaUntyped` | `shape=balanced` | 88,693.1 ± 1,139.6 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 124,185.7 ± 1,027.6 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 14,856.3 ± 152.1 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 80,571.0 ± 1,383.0 | — | 147,673.3 | — |
| `cataFusedValue` | `shape=balanced` | 22,655.0 ± 246.7 | — | 0.2 | — |
| `cataFusedValue` | `shape=spine` | 101,467.6 ± 1,508.4 | — | 155,861.2 | — |
| `cataGeneric` | `shape=balanced` | 41,641.3 ± 359.8 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 129,246.4 ± 1,175.6 | — | 375,040.9 | — |
| `cataHand` | `shape=balanced` | 12,615.7 ± 84.4 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 19,562.0 ± 82.9 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 54,784.9 ± 460.6 | — | 164,848.4 | — |
| `cataHandBasis` | `shape=spine` | 171,737.4 ± 933.8 | — | 575,801.2 | — |
| `cataUntyped` | `shape=balanced` | 59,539.0 ± 586.7 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 110,644.7 ± 694.3 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 12,273.3 ± 263.6 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 100,126.6 ± 1,250.2 | — | 346,368.7 | — |
| `hyloFusedValue` | `shape=balanced` | 40,025.9 ± 299.6 | — | 98,280.3 | — |
| `hyloFusedValue` | `shape=spine` | 125,399.0 ± 686.9 | — | 375,024.9 | — |
| `hyloGeneric` | `shape=balanced` | 63,076.2 ± 961.2 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 159,760.7 ± 1,037.0 | — | 536,841.1 | — |
| `hyloHand` | `shape=balanced` | 11,232.7 ± 95.8 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 12,470.4 ± 55.5 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 93,237.5 ± 1,750.2 | — | 295,848.7 | — |
| `hyloUntyped` | `shape=spine` | 139,505.4 ± 2,516.8 | — | 741,729.0 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.5 ± 0.0 | 2.5 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 10.3 ± 0.1 | 28.3 ± 0.3 | 72.0 | 168.0 |
| `Modify_6` | `-` | 24.8 ± 0.5 | 65.1 ± 0.7 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.5 ± 0.1 | 3.6 ± 0.1 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,144.4 ± 142.9 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 535.7 ± 7.7 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 49.4 ± 0.2 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,904.8 ± 38.2 | 31,252.4 ± 323.9 | 12,312.3 | 162,565.0 |
| `FoldPrices` | `size=64` | 157.8 ± 1.3 | 2,083.5 ± 20.1 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 25.9 ± 0.3 | 326.5 ± 1.4 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,267.6 ± 197.7 | 33,694.7 ± 684.6 | 36,897.2 | 176,891.2 |
| `Modify` | `size=64` | 850.6 ± 11.7 | 1,818.4 ± 13.9 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 95.6 ± 1.1 | 286.4 ± 2.6 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 7.4 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 85.2 ± 0.4 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.4 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 67.1 ± 5.4 | — | 400.0 | — |
| `handDrillGet` | `-` | 13.9 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 88.5 ± 1.5 | — | 592.0 | — |
| `handServiceGet` | `-` | 14.0 ± 0.2 | — | 120.0 | — |
| `handServiceReplace` | `-` | 75.9 ± 0.6 | — | 520.0 | — |

