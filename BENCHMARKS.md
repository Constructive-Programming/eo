# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `53d9a988dfceaf8b301fdec181e61114d91881db` · date: `2026-12-25` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.6 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.8 ± 0.1 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 11.4 ± 0.1 | 7.2 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 21.8 ± 0.4 | 19.7 ± 1.0 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 122.0 ± 2.3 | — | 720.0 | — |
| `ModifyCountry` | `-` | 271.4 ± 3.5 | — | 928.0 | — |
| `ModifyPartner` | `-` | 327.9 ± 5.1 | — | 989.3 | — |
| `ReadCountry` | `-` | 149.0 ± 2.2 | — | 520.0 | — |
| `ReadPartner` | `-` | 169.1 ± 2.4 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 241.0 ± 2.5 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,394.2 ± 24.7 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,527.5 ± 31.7 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,690.0 ± 22.4 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,402.3 ± 6.5 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,474.2 ± 11.3 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 853.4 ± 23.6 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 599.4 ± 10.7 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 304.4 ± 2.0 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 343.0 ± 3.8 | — | 1,541.3 | — |
| `confluentRecordReaderFresh` | `-` | 1,250.8 ± 7.4 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,169.0 ± 8.3 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 4.5 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 53.7 ± 0.3 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 506.7 ± 2.5 | — | 562.7 | — |
| `handwritten_stream` | `-` | 164.7 ± 7.5 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 735.9 ± 14.7 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,604.0 ± 65.8 | — | 4,706.7 | — |
| `ClickToJson` | `-` | 1,808.0 ± 32.5 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 775.3 ± 42.8 | — | 2,109.3 | — |
| `WideToJson` | `-` | 490.5 ± 6.9 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,307.6 ± 16.1 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,065.6 ± 25.9 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 1,037.8 ± 13.7 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,540.7 ± 21.3 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 289.8 ± 5.8 | — | 1,202.7 | — |
| `circeDefaultsSparse` | `-` | 246.7 ± 5.1 | — | 656.0 | — |
| `circeStrictFull` | `-` | 290.7 ± 2.6 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 2.9 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 667.0 ± 6.4 | — | 2,418.7 | — |
| `jsoniterDefaultsFull` | `-` | 1,165.3 ± 9.0 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 270.3 ± 8.9 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 1,179.3 ± 12.9 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 569.9 ± 8.9 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 575.7 ± 6.7 | — | 984.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 157.3 ± 1.5 | — | 832.0 | — |
| `decode_native` | `-` | 14.4 ± 0.1 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 154.3 ± 2.0 | — | 832.0 | — |
| `encode_bridged` | `-` | 197.4 ± 3.4 | — | 1,224.0 | — |
| `encode_native` | `-` | 10.8 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 198.6 ± 5.2 | — | 1,229.3 | — |
| `fieldGet_bridged` | `-` | 84.3 ± 0.8 | — | 432.0 | — |
| `fieldGet_native` | `-` | 84.9 ± 0.7 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 310.8 ± 2.9 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 135.8 ± 0.7 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 15.7 ± 0.1 | — | 72.0 | — |
| `FirstModify` | `-` | 8.3 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 8.6 ± 0.0 | — | 24.0 | — |
| `handBothModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.5 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 19.2 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 20.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 19.3 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 19.1 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 5.6 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.3 ± 0.4 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 25.9 ± 0.1 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.8 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 5.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 5.6 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 9.3 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.5 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 11.9 ± 0.0 | — | 56.0 | — |
| `modifyFDirect` | `-` | 9.1 ± 0.2 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 97.5 ± 0.5 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 99.3 ± 0.6 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 98.0 ± 1.2 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 99.5 ± 0.6 | — | 472.0 | — |
| `modifyFExt` | `-` | 12.0 ± 0.1 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 7.0 ± 0.0 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 34.0 ± 0.2 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 27.5 ± 1.8 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 27.6 ± 0.2 | — | 160.0 | — |
| `GetterRead` | `-` | 10.9 ± 0.1 | — | 48.0 | — |
| `Patch` | `-` | 7.3 ± 0.0 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.3 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 25.8 ± 0.2 | — | 160.0 | — |
| `TransformFocus` | `-` | 985.0 ± 17.2 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,182.1 ± 10.3 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 1,141.9 ± 7.6 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.6 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 18.1 ± 0.2 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 18.3 ± 0.1 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 32.7 ± 0.2 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 23.9 ± 0.1 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 13.2 ± 0.4 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 6.8 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 12.9 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 25.5 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 974.2 ± 11.9 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 1,052.1 ± 6.3 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,651.0 ± 7.3 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 6.7 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 25.5 ± 0.2 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.4 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 22.9 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 13.0 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 6.8 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 513.1 ± 3.8 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 680.7 ± 3.0 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 460.6 ± 2.0 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 6.9 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 16.8 ± 0.1 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 8.7 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.8 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 439.7 ± 3.2 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 449.7 ± 11.6 | — | 744.0 | — |
| `encode_hand` | `-` | 125.5 ± 1.7 | — | 768.0 | — |
| `encode_positional` | `-` | 4,651.5 ± 36.6 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 5,568.4 ± 27.8 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 10.2 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 27.3 ± 0.1 | — | 184.0 | — |
| `buildLens6` | `-` | 52.2 ± 0.2 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 35.1 ± 0.2 | — | 240.0 | — |
| `condHand` | `-` | 850.7 ± 8.2 | — | 2,736.0 | — |
| `condImplied` | `-` | 897.9 ± 18.0 | — | 2,800.0 | — |
| `condLifted` | `-` | 911.7 ± 17.5 | — | 2,856.0 | — |
| `condOptHand` | `-` | 5.9 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 7.7 ± 0.0 | — | 40.0 | — |
| `condOptLifted` | `-` | 7.9 ± 0.2 | — | 40.0 | — |
| `condPrism` | `-` | 872.8 ± 16.3 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 875.3 ± 9.5 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 20.5 ± 0.1 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.8 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 23.6 ± 0.1 | — | 112.0 | — |
| `kitGenericRead` | `-` | 3.9 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.5 ± 0.1 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 11.8 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 32.9 ± 0.4 | — | 72.0 | — |
| `reuseLens6` | `-` | 91.9 ± 0.9 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 35.3 ± 0.3 | — | 136.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 10.0 ± 0.0 | — | 72.0 | — |
| `copyThreeFields` | `-` | 4.5 ± 0.0 | — | 32.0 | — |
| `copyTwoFields` | `-` | 4.5 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 30.0 ± 0.2 | — | 168.0 | — |
| `editNested` | `-` | 10.7 ± 0.2 | — | 72.0 | — |
| `editPick` | `-` | 6.7 ± 0.1 | — | 48.0 | — |
| `editThreeFields` | `-` | 4.5 ± 0.0 | — | 32.0 | — |
| `editTwoFields` | `-` | 4.4 ± 0.0 | — | 32.0 | — |
| `editWhen` | `-` | 8.1 ± 0.2 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 4.7 ± 0.0 | — | 32.0 | — |
| `handEach` | `-` | 29.8 ± 0.3 | — | 168.0 | — |
| `handPick` | `-` | 6.6 ± 0.1 | — | 48.0 | — |
| `handWhen` | `-` | 6.7 ± 0.1 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 4.6 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 10.1 ± 0.1 | — | 72.0 | — |
| `twoLenses` | `-` | 33.7 ± 0.4 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,391.9 ± 32.5 | 1,386.4 ± 17.7 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 150.7 ± 1.8 | 150.7 ± 1.6 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 19.0 ± 0.1 | 18.9 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,613.1 ± 59.6 | 2,598.3 ± 38.1 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 221.4 ± 1.1 | 221.4 ± 2.3 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 30.1 ± 0.2 | 30.2 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `chainNestedGet` | `-` | 7.9 ± 0.0 | — | 0.0 | — |
| `chainNestedModify` | `-` | 18.8 ± 0.1 | — | 104.0 | — |
| `genLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 4.0 ± 0.0 | — | 24.0 | — |
| `genNestedGet` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `genNestedModify` | `-` | 18.6 ± 0.1 | — | 104.0 | — |
| `genPairLensModify` | `-` | 4.6 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 3.4 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 3.4 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `rawNestedGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `rawNestedModify` | `-` | 14.9 ± 0.1 | — | 104.0 | — |
| `rawPairLensModify` | `-` | 4.4 ± 0.1 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 2.7 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 3.4 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.8 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 11.8 ± 0.1 | 6.2 ± 0.4 | 0.0 | 0.0 |
| `Get_6` | `-` | 24.2 ± 2.0 | 18.7 ± 0.8 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.8 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 324,858.6 ± 11,662.0 | — | 1,318,994.3 | — |
| `Eval` | `size=small` | 5,668.8 ± 69.3 | — | 24,082.7 | — |
| `StateTEither` | `size=large` | 405,844.6 ± 2,883.8 | — | 2,005,140.8 | — |
| `StateTEither` | `size=small` | 7,410.8 ± 68.3 | — | 36,530.7 | — |
| `StateTEitherPerCall` | `size=large` | 406,458.9 ± 2,497.1 | — | 2,005,375.8 | — |
| `StateTEitherPerCall` | `size=small` | 7,791.9 ± 520.5 | — | 37,533.4 | — |
| `StateTEitherTEval` | `size=large` | 746,894.7 ± 17,948.9 | — | 3,349,939.7 | — |
| `StateTEitherTEval` | `size=small` | 14,084.8 ± 147.3 | — | 66,872.1 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 756,118.2 ± 6,513.7 | — | 3,330,283.1 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 14,292.5 ± 100.7 | — | 67,128.1 | — |
| `handWritten` | `size=large` | 138,590.4 ± 1,528.8 | — | 709,617.0 | — |
| `handWritten` | `size=small` | 2,449.7 ± 51.9 | — | 13,664.0 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 4.6 ± 0.0 | 4.7 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 4.5 ± 0.0 | 4.5 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 321,577.8 ± 4,848.3 | — | 1,066,716.7 | — |
| `cModifyId` | `size=64` | 41,523.7 ± 336.0 | — | 136,290.8 | — |
| `cModifyId` | `size=8` | 7,038.5 ± 80.8 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 170,708.6 ± 3,177.1 | — | 797,968.5 | — |
| `cReadId` | `size=64` | 21,935.5 ± 285.2 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,385.2 ± 78.8 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 171,168.4 ± 2,061.0 | — | 797,968.7 | — |
| `cReadStreet` | `size=64` | 22,021.9 ± 241.9 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,492.8 ± 39.2 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 322,698.4 ± 3,154.8 | — | 1,066,669.5 | — |
| `cReplaceId` | `size=64` | 41,292.2 ± 300.0 | — | 136,242.8 | — |
| `cReplaceId` | `size=8` | 7,006.1 ± 31.6 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 289,840.9 ± 6,174.0 | — | 1,274,895.7 | — |
| `cSumPrices` | `size=64` | 36,638.7 ± 361.1 | — | 162,196.5 | — |
| `cSumPrices` | `size=8` | 5,771.7 ± 41.0 | — | 23,696.1 | — |
| `jMiss` | `size=512` | 162.6 ± 3.0 | — | 0.0 | — |
| `jMiss` | `size=64` | 166.1 ± 4.4 | — | 0.0 | — |
| `jMiss` | `size=8` | 164.6 ± 3.6 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 167.8 ± 2.6 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 166.3 ± 5.5 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 166.7 ± 1.8 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 165.5 ± 2.8 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 164.0 ± 3.4 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 166.9 ± 2.6 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 167.3 ± 2.4 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 163.0 ± 2.6 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 164.9 ± 5.1 | — | 0.0 | — |
| `jModifyId` | `size=512` | 5,990.4 ± 49.8 | — | 41,913.7 | — |
| `jModifyId` | `size=64` | 772.5 ± 7.0 | — | 5,320.0 | — |
| `jModifyId` | `size=8` | 151.0 ± 0.5 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 43.0 ± 0.4 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 44.9 ± 3.2 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 45.0 ± 3.0 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 111,602.8 ± 1,035.4 | — | 132,151.3 | — |
| `jModifyPrices` | `size=64` | 13,775.9 ± 98.0 | — | 16,680.4 | — |
| `jModifyPrices` | `size=8` | 1,881.2 ± 18.6 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 34.2 ± 5.2 | — | 48.0 | — |
| `jReadId` | `size=64` | 33.8 ± 4.8 | — | 48.0 | — |
| `jReadId` | `size=8` | 34.0 ± 5.5 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 170.4 ± 0.6 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 169.8 ± 1.2 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 168.6 ± 1.4 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 5,973.6 ± 41.4 | — | 41,889.7 | — |
| `jReplaceId` | `size=64` | 763.3 ± 8.5 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 151.5 ± 0.8 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 76,934.8 ± 2,445.3 | — | 24,654.2 | — |
| `jSumAbsentStrict` | `size=64` | 9,719.3 ± 306.1 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,325.6 ± 37.5 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 79,053.6 ± 490.5 | — | 51,329.7 | — |
| `jSumPrices` | `size=64` | 10,117.4 ± 106.4 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,309.1 ± 6.9 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 96.5 ± 0.7 | — | 320.0 | — |
| `MapDrillModify` | `-` | 37.7 ± 0.2 | — | 216.0 | — |
| `MapGet` | `-` | 2.2 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 81.5 ± 5.9 | — | 216.0 | — |
| `handEnvUse` | `-` | 94.6 ± 0.4 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 35.5 ± 0.7 | — | 216.0 | — |
| `handMapGet` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 75.7 ± 3.8 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 5.7 ± 0.0 | 5.7 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 26.3 ± 0.5 | 28.8 ± 0.1 | 152.0 | 176.0 |
| `Replace` | `-` | 5.6 ± 0.0 | 5.4 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 16,534.2 ± 1,567.2 | — | 43,036.3 | — |
| `Fold_powerEach` | `size=256` | 2,978.1 ± 17.8 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 319.5 ± 1.5 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 62.8 ± 0.5 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 59,485.8 ± 1,550.2 | — | 331,114.0 | — |
| `Modify_multiFocus` | `size=256` | 13,605.0 ± 477.8 | — | 76,134.3 | — |
| `Modify_multiFocus` | `size=32` | 1,563.7 ± 15.3 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 202.2 ± 2.1 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 32,077.9 ± 682.7 | — | 115,176.3 | — |
| `Modify_powerEach` | `size=256` | 7,163.6 ± 32.2 | — | 26,080.5 | — |
| `Modify_powerEach` | `size=32` | 855.8 ± 6.4 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 143.9 ± 1.2 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 10,474.0 ± 132.6 | — | 65,578.7 | — |
| `naive_listMap` | `size=256` | 2,566.7 ± 14.1 | — | 16,424.2 | — |
| `naive_listMap` | `size=32` | 323.6 ± 1.5 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 46.4 ± 0.2 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 5,395.8 ± 243.5 | — | 16,129.4 | — |
| `naive_sumQty` | `size=256` | 660.6 ± 4.6 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 59.7 ± 0.3 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 6.3 ± 0.0 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 30.5 ± 3.1 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 133.5 ± 0.8 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 13.4 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 36.0 ± 0.4 | — | 248.0 | — |
| `naive_constSum` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 26.0 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 12.9 ± 0.0 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 24.7 ± 0.1 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 221.6 ± 0.6 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 35.1 ± 0.2 | — | 192.0 | — |
| `buildAndUse` | `-` | 918.2 ± 31.2 | — | 2,888.0 | — |
| `reuseUse` | `-` | 864.4 ± 20.0 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.2 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 16.5 ± 0.1 | 19.4 ± 0.1 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.1 | 0.0 | 0.0 |
| `Modify_3` | `-` | 35.0 ± 0.3 | 56.4 ± 0.3 | 136.0 | 304.0 |
| `Modify_6` | `-` | 84.4 ± 0.6 | 101.0 ± 8.8 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 30.2 ± 0.4 | 16.0 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 15.1 ± 0.1 | 17.6 ± 0.6 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.6 ± 0.1 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 15.2 ± 0.1 | — | 64.0 | — |
| `Replace_0` | `-` | 5.7 ± 0.0 | 5.6 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 12.0 ± 0.1 | 11.9 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 14.1 ± 0.0 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 14.0 ± 0.3 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 14.1 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 14.0 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 34,800.0 ± 406.0 | — | 92,494.1 | — |
| `ModifyNames` | `size=64` | 3,245.7 ± 132.0 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 457.9 ± 8.8 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 29.3 ± 0.1 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 29.3 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 29.3 ± 0.2 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 102.7 ± 0.6 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 102.4 ± 0.6 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 103.6 ± 1.3 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 17.7 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 17.7 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 17.7 ± 0.1 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 29.6 ± 0.2 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 29.5 ± 0.2 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 29.5 ± 0.2 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 89,378.8 ± 485.7 | — | 382,777.5 | — |
| `monocleModifyNames` | `size=64` | 8,572.5 ± 684.5 | — | 39,840.3 | — |
| `monocleModifyNames` | `size=8` | 1,212.1 ± 15.5 | — | 5,405.3 | — |
| `monocleModifyStreet` | `size=512` | 47,192.0 ± 544.1 | — | 169,080.0 | — |
| `monocleModifyStreet` | `size=64` | 5,312.6 ± 606.4 | — | 20,888.2 | — |
| `monocleModifyStreet` | `size=8` | 769.4 ± 3.7 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 28,681.1 ± 164.0 | — | 69,786.6 | — |
| `monocleReadStreet` | `size=64` | 3,678.8 ± 24.1 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 385.8 ± 1.6 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 58,395.6 ± 415.2 | — | 226,295.4 | — |
| `naiveModifyNames` | `size=64` | 7,425.5 ± 46.3 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 936.5 ± 13.5 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 47,480.2 ± 412.8 | — | 169,057.6 | — |
| `naiveModifyStreet` | `size=64` | 6,134.4 ± 32.1 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 796.0 ± 6.1 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 28,926.0 ± 475.5 | — | 69,786.4 | — |
| `naiveReadStreet` | `size=64` | 3,686.9 ± 22.1 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 386.2 ± 4.3 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 194,290.6 ± 6,560.9 | — | 618,194.6 | — |
| `Names` | `size=64` | 25,047.9 ± 795.7 | — | 78,244.6 | — |
| `Names` | `size=8` | 3,500.8 ± 100.3 | — | 10,784.1 | — |
| `Street` | `size=512` | 864.2 ± 8.8 | — | 2,721.2 | — |
| `Street` | `size=64` | 877.9 ± 18.8 | — | 2,720.2 | — |
| `Street` | `size=8` | 862.9 ± 6.4 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 844.5 ± 30.4 | — | 2,673.2 | — |
| `StreetCreate` | `size=64` | 835.4 ± 7.4 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 841.3 ± 17.7 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 78.7 ± 8.5 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 75.5 ± 0.5 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 72.8 ± 0.7 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 28.1 ± 0.2 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 29.0 ± 2.7 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 28.0 ± 0.2 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 861.6 ± 27.5 | — | 2,689.2 | — |
| `StreetPlace` | `size=64` | 854.0 ± 9.5 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 833.6 ± 22.2 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 24.9 ± 0.1 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 24.8 ± 0.2 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 24.8 ± 0.2 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 29.1 ± 0.2 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 29.4 ± 0.2 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 29.2 ± 0.2 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 42.1 ± 0.2 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 42.2 ± 0.2 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 41.4 ± 0.2 | — | 232.0 | — |
| `SumPrices` | `size=512` | 8,133.0 ± 137.8 | — | 34,948.1 | — |
| `SumPrices` | `size=64` | 943.1 ± 8.3 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 116.1 ± 0.7 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,383.9 ± 36.6 | — | 20,616.0 | — |
| `SumPricesMiss` | `size=64` | 679.9 ± 8.3 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 92.2 ± 0.9 | — | 448.0 | — |
| `directNames` | `size=512` | 189,709.9 ± 9,168.9 | — | 609,957.1 | — |
| `directNames` | `size=64` | 24,187.7 ± 614.7 | — | 77,181.5 | — |
| `directNames` | `size=8` | 3,417.7 ± 71.8 | — | 10,616.1 | — |
| `directStreet` | `size=512` | 875.5 ± 18.8 | — | 2,729.2 | — |
| `directStreet` | `size=64` | 897.3 ± 29.4 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 869.8 ± 13.6 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 185,217.8 ± 4,410.3 | — | 605,990.1 | — |
| `hcursorNames` | `size=64` | 25,244.4 ± 1,230.9 | — | 77,324.8 | — |
| `hcursorNames` | `size=8` | 3,450.5 ± 74.0 | — | 10,832.1 | — |
| `hcursorStreet` | `size=512` | 937.5 ± 5.1 | — | 3,049.3 | — |
| `hcursorStreet` | `size=64` | 923.8 ± 22.4 | — | 3,042.8 | — |
| `hcursorStreet` | `size=8` | 933.6 ± 22.8 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 200,733.5 ± 1,390.6 | — | 1,119,806.4 | — |
| `monocleNames` | `size=64` | 22,617.3 ± 208.7 | — | 131,711.7 | — |
| `monocleNames` | `size=8` | 3,528.9 ± 22.5 | — | 19,338.8 | — |
| `monocleStreet` | `size=512` | 154,175.7 ± 926.3 | — | 906,042.8 | — |
| `monocleStreet` | `size=64` | 19,246.0 ± 108.6 | — | 112,752.9 | — |
| `monocleStreet` | `size=8` | 3,039.0 ± 20.4 | — | 16,925.5 | — |
| `naiveNames` | `size=512` | 166,125.7 ± 1,596.9 | — | 960,202.5 | — |
| `naiveNames` | `size=64` | 20,724.4 ± 82.2 | — | 119,795.9 | — |
| `naiveNames` | `size=8` | 3,222.6 ± 26.1 | — | 17,680.1 | — |
| `naiveStreet` | `size=512` | 153,063.0 ± 1,030.1 | — | 899,892.1 | — |
| `naiveStreet` | `size=64` | 19,296.8 ± 133.6 | — | 112,739.6 | — |
| `naiveStreet` | `size=8` | 3,038.4 ± 38.2 | — | 16,912.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 6,127.8 ± 40.9 | — | 42,029.5 | — |
| `ModifyStreet` | `size=64` | 889.0 ± 4.8 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 277.3 ± 2.5 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 167.0 ± 2.7 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 171.7 ± 5.8 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 170.5 ± 1.4 | — | 128.0 | — |
| `SumPrices` | `size=512` | 80,023.2 ± 936.9 | — | 51,377.9 | — |
| `SumPrices` | `size=64` | 10,185.7 ± 119.7 | — | 6,537.2 | — |
| `SumPrices` | `size=8` | 1,338.0 ± 7.5 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 134,289.2 ± 1,014.6 | — | 333,484.0 | — |
| `monocleModifyStreet` | `size=64` | 15,830.8 ± 126.8 | — | 30,081.6 | — |
| `monocleModifyStreet` | `size=8` | 2,531.6 ± 22.8 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 72,012.8 ± 905.8 | — | 193,213.6 | — |
| `monocleReadStreet` | `size=64` | 8,949.0 ± 72.2 | — | 24,704.9 | — |
| `monocleReadStreet` | `size=8` | 1,372.8 ± 10.7 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 333,375.2 ± 2,850.0 | — | 1,178,365.3 | — |
| `monocleSumPrices` | `size=64` | 12,949.3 ± 132.9 | — | 45,825.3 | — |
| `monocleSumPrices` | `size=8` | 1,998.4 ± 33.2 | — | 6,333.4 | — |
| `naiveModifyStreet` | `size=512` | 133,513.0 ± 441.1 | — | 333,510.0 | — |
| `naiveModifyStreet` | `size=64` | 15,821.7 ± 250.4 | — | 30,057.6 | — |
| `naiveModifyStreet` | `size=8` | 2,551.9 ± 22.0 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 72,106.9 ± 706.4 | — | 193,213.7 | — |
| `naiveReadStreet` | `size=64` | 8,936.8 ± 68.8 | — | 24,704.9 | — |
| `naiveReadStreet` | `size=8` | 1,355.1 ± 8.3 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 77,562.0 ± 596.4 | — | 230,106.4 | — |
| `naiveSumPrices` | `size=64` | 9,714.4 ± 134.3 | — | 29,337.0 | — |
| `naiveSumPrices` | `size=8` | 1,439.4 ± 9.5 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 38,822.5 ± 237.2 | — | 794.9 | — |
| `nativeReadStreet` | `size=64` | 5,273.8 ± 142.6 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 925.2 ± 8.7 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 58,756.1 ± 1,286.7 | — | 147,834.8 | — |
| `nativeSumPrices` | `size=64` | 7,149.4 ± 166.0 | — | 18,720.8 | — |
| `nativeSumPrices` | `size=8` | 1,116.5 ± 36.9 | — | 2,608.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,655.1 ± 18.1 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 244.1 ± 2.0 | — | 568.0 | — |
| `EachModify` | `size=8` | 39.3 ± 0.4 | — | 120.0 | — |
| `handMap` | `size=512` | 1,826.6 ± 15.0 | — | 8,248.0 | — |
| `handMap` | `size=64` | 167.3 ± 0.8 | — | 296.0 | — |
| `handMap` | `size=8` | 21.7 ± 0.2 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 100,341.8 ± 1,284.3 | — | 491,608.3 | — |
| `EverywhereVarName` | `n=512` | 12,746.1 ± 56.5 | — | 61,449.3 | — |
| `EverywhereVarName` | `n=64` | 1,541.4 ± 16.6 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 118,570.8 ± 810.1 | — | 568,091.6 | — |
| `EverywhereVarNameGeneric` | `n=512` | 17,724.3 ± 139.2 | — | 76,481.8 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,819.1 ± 7.2 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 98,880.6 ± 950.6 | — | 409,792.0 | — |
| `TransformCDeep` | `n=512` | 9,795.4 ± 77.5 | — | 32,785.0 | — |
| `TransformCDeep` | `n=64` | 920.3 ± 6.5 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 96,893.2 ± 638.6 | — | 458,774.5 | — |
| `TransformCExpr` | `n=512` | 12,008.8 ± 74.2 | — | 57,297.2 | — |
| `TransformCExpr` | `n=64` | 1,474.3 ± 9.3 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 97,529.5 ± 566.2 | — | 397,631.0 | — |
| `TransformDeep` | `n=512` | 6,499.1 ± 99.3 | — | 20,520.7 | — |
| `TransformDeep` | `n=64` | 662.4 ± 3.3 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 81,137.7 ± 936.3 | 149,458.0 ± 1,143.8 | 360,507.1 | 753,724.8 |
| `TransformExpr` | `n=512` | 9,855.1 ± 104.5 | 13,469.3 ± 53.8 | 45,057.0 | 69,585.4 |
| `TransformExpr` | `n=64` | 1,254.9 ± 5.3 | 2,312.4 ± 17.9 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 155,677.5 ± 781.2 | — | 801,169.3 | — |
| `TransformMDeep` | `n=512` | 17,318.5 ± 127.1 | — | 84,209.8 | — |
| `TransformMDeep` | `n=64` | 1,560.2 ± 10.7 | — | 7,216.0 | — |
| `TransformMExpr` | `n=4096` | 126,527.3 ± 696.9 | 164,653.6 ± 18,484.3 | 638,620.1 | 781,791.8 |
| `TransformMExpr` | `n=512` | 17,529.8 ± 133.8 | 17,546.3 ± 137.5 | 89,735.1 | 83,609.8 |
| `TransformMExpr` | `n=64` | 1,942.7 ± 26.2 | 2,200.6 ± 20.2 | 9,824.0 | 10,392.0 |
| `UniverseDeep` | `n=4096` | 88,671.2 ± 397.2 | — | 360,688.5 | — |
| `UniverseDeep` | `n=512` | 11,038.7 ± 51.9 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,568.8 ± 97.3 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 77,540.0 ± 574.6 | 5,017,692.9 ± 224,124.5 | 295,032.4 | 4,689,323.7 |
| `UniverseExpr` | `n=512` | 10,320.5 ± 42.4 | 351,144.6 ± 1,746.6 | 36,929.1 | 475,027.9 |
| `UniverseExpr` | `n=64` | 1,195.6 ± 10.2 | 30,697.6 ± 214.2 | 4,640.0 | 45,424.6 |
| `UniverseJson` | `n=4096` | 178,263.2 ± 873.3 | 5,216,920.8 ± 160,181.2 | 393,385.7 | 6,469,486.9 |
| `UniverseJson` | `n=512` | 21,973.3 ± 106.9 | 384,166.6 ± 2,109.0 | 49,194.3 | 699,935.2 |
| `UniverseJson` | `n=64` | 2,402.5 ± 18.2 | 34,942.9 ± 170.5 | 6,152.0 | 73,208.7 |
| `visitorTransformDeep` | `n=4096` | 43,972.8 ± 650.7 | — | 163,888.0 | — |
| `visitorTransformDeep` | `n=512` | 4,676.8 ± 28.1 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 526.5 ± 5.1 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 66,687.1 ± 329.8 | — | 360,472.5 | — |
| `visitorTransformExpr` | `n=512` | 7,809.5 ± 52.0 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 1,016.3 ± 5.1 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 71,167.2 ± 14,948.6 | — | 338,697.1 | — |
| `visitorTransformMDeep` | `n=512` | 5,975.8 ± 66.8 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 649.8 ± 2.2 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 80,071.6 ± 603.2 | — | 447,858.3 | — |
| `visitorTransformMExpr` | `n=512` | 9,103.3 ± 39.5 | — | 50,488.9 | — |
| `visitorTransformMExpr` | `n=64` | 1,220.0 ± 5.7 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 59,953.1 ± 227.7 | — | 196,707.6 | — |
| `visitorUniverseDeep` | `n=512` | 7,328.0 ± 87.9 | — | 24,632.8 | — |
| `visitorUniverseDeep` | `n=64` | 749.4 ± 6.1 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,502.1 ± 474.0 | — | 196,654.2 | — |
| `visitorUniverseExpr` | `n=512` | 6,514.7 ± 72.3 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 763.4 ± 4.2 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 85,295.9 ± 483.9 | — | 196,694.1 | — |
| `visitorUniverseJson` | `n=512` | 9,011.2 ± 63.6 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,225.6 ± 11.0 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 11.3 ± 0.0 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 70.4 ± 0.4 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 16.1 ± 0.2 | — | 104.0 | — |
| `UniverseNested` | `-` | 321.7 ± 6.8 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 9.9 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 11,832.7 ± 74.7 | — | 41,413.6 | — |
| `Modify_powerEach` | `size=16` | 204.3 ± 2.0 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,767.4 ± 17.2 | — | 10,688.4 | — |
| `Modify_powerEach` | `size=4` | 98.7 ± 0.6 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 48,189.0 ± 1,086.8 | — | 164,366.5 | — |
| `Modify_powerEach` | `size=64` | 740.1 ± 9.9 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 54,488.3 ± 300.6 | — | 279,429.0 | — |
| `monocle_powerEach` | `size=16` | 636.1 ± 9.6 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 19,644.8 ± 195.8 | — | 107,331.0 | — |
| `monocle_powerEach` | `size=4` | 173.1 ± 1.1 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 191,236.4 ± 4,143.5 | — | 967,863.4 | — |
| `monocle_powerEach` | `size=64` | 2,304.5 ± 13.0 | — | 14,520.1 | — |
| `naive_powerEach` | `size=1024` | 5,846.2 ± 39.3 | — | 28,730.8 | — |
| `naive_powerEach` | `size=16` | 90.8 ± 0.4 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,359.1 ± 16.4 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 27.6 ± 0.3 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 22,883.2 ± 153.2 | — | 114,781.3 | — |
| `naive_powerEach` | `size=64` | 344.3 ± 3.3 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 57,565.3 ± 1,036.6 | — | 210,600.8 | — |
| `Modify_nested` | `size=16` | 1,253.5 ± 30.9 | — | 4,768.0 | — |
| `Modify_nested` | `size=256` | 16,763.7 ± 423.4 | — | 53,730.5 | — |
| `Modify_nested` | `size=4` | 587.1 ± 11.9 | — | 2,240.0 | — |
| `Modify_nested` | `size=64` | 4,232.3 ± 28.6 | — | 14,616.5 | — |
| `monocle_nested` | `size=1024` | 228,639.1 ± 6,221.9 | — | 1,118,816.2 | — |
| `monocle_nested` | `size=16` | 2,748.0 ± 15.6 | — | 15,749.4 | — |
| `monocle_nested` | `size=256` | 83,372.9 ± 1,291.3 | — | 430,206.6 | — |
| `monocle_nested` | `size=4` | 1,156.3 ± 85.7 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 9,694.3 ± 166.2 | — | 58,859.7 | — |
| `naive_nested` | `size=1024` | 21,708.8 ± 173.0 | — | 115,071.8 | — |
| `naive_nested` | `size=16` | 377.7 ± 4.5 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,292.2 ± 38.7 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 134.0 ± 1.8 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,332.2 ± 11.1 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,263.1 ± 14.6 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 22,221.3 ± 636.1 | — | 104,689.3 | — |
| `Modify_sparse` | `size=32` | 321.0 ± 4.9 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,405.9 ± 39.7 | — | 24,785.5 | — |
| `Modify_sparse` | `size=8` | 105.5 ± 1.4 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 4,525.0 ± 46.6 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 102,341.9 ± 1,892.6 | — | 523,145.1 | — |
| `monocle_sparse` | `size=32` | 1,150.6 ± 15.4 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 31,880.2 ± 369.1 | — | 166,684.2 | — |
| `monocle_sparse` | `size=8` | 352.4 ± 3.3 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 350.9 ± 2.5 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 5,300.8 ± 46.7 | — | 24,612.7 | — |
| `naive_sparse` | `size=32` | 90.6 ± 1.0 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,272.4 ± 8.5 | — | 6,176.4 | — |
| `naive_sparse` | `size=8` | 23.0 ± 0.2 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.6 ± 0.0 | 2.7 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 19.6 ± 7.1 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 25.9 ± 0.2 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 10.2 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 16.8 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 85,288.6 ± 577.5 | — | 458,656.6 | — |
| `Cata` | `-` | 50,111.5 ± 651.1 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 46,690.7 ± 878.0 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 20,023.6 ± 124.8 | — | 0.1 | — |
| `DerivedPara` | `-` | 63,295.9 ± 593.8 | — | 361,408.5 | — |
| `FusedAna` | `-` | 31,335.9 ± 184.9 | — | 163,816.2 | — |
| `FusedCata` | `-` | 15,549.4 ± 204.3 | — | 0.1 | — |
| `FusedHylo` | `-` | 11,854.1 ± 37.6 | — | 0.1 | — |
| `Hylo` | `-` | 81,195.2 ± 672.4 | — | 295,848.6 | — |
| `TypedAna` | `-` | 60,391.6 ± 569.0 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 264,955.9 ± 2,866.8 | — | 820,521.9 | — |
| `TypedAnaMId` | `-` | 191,577.5 ± 1,293.9 | — | 328,785.4 | — |
| `TypedAnaMOption` | `-` | 194,708.4 ± 1,473.5 | — | 328,801.4 | — |
| `TypedApo` | `-` | 86,595.9 ± 682.6 | — | 458,712.6 | — |
| `TypedApoMEval` | `-` | 480,159.0 ± 5,238.6 | — | 2,131,083.5 | — |
| `TypedApoMId` | `-` | 213,475.4 ± 2,301.3 | — | 590,897.5 | — |
| `TypedApoMOption` | `-` | 216,161.2 ± 1,740.6 | — | 590,913.5 | — |
| `TypedCata` | `-` | 47,124.0 ± 291.4 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 260,972.5 ± 7,664.1 | — | 625,129.8 | — |
| `TypedCataMId` | `-` | 199,234.0 ± 3,625.2 | — | 165,977.4 | — |
| `TypedCataMOption` | `-` | 200,436.4 ± 2,542.1 | — | 166,009.4 | — |
| `TypedElgot` | `-` | 45,857.7 ± 544.4 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 303,372.1 ± 2,393.1 | — | 919,794.1 | — |
| `TypedElgotMId` | `-` | 202,098.3 ± 1,826.9 | — | 231,497.4 | — |
| `TypedElgotMOption` | `-` | 209,713.7 ± 1,566.6 | — | 231,513.5 | — |
| `TypedFutu` | `-` | 86,938.3 ± 1,463.8 | — | 458,712.6 | — |
| `TypedFutuMEval` | `-` | 280,114.3 ± 3,725.6 | — | 951,578.0 | — |
| `TypedFutuMId` | `-` | 204,300.6 ± 2,048.7 | — | 459,841.4 | — |
| `TypedFutuMOption` | `-` | 204,243.9 ± 1,315.0 | — | 459,857.4 | — |
| `TypedHisto` | `-` | 66,795.1 ± 386.4 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 423,851.8 ± 4,294.0 | — | 2,099,499.0 | — |
| `TypedHistoMId` | `-` | 218,223.8 ± 2,901.9 | — | 460,841.5 | — |
| `TypedHistoMOption` | `-` | 221,395.4 ± 3,095.2 | — | 460,873.6 | — |
| `TypedHylo` | `-` | 31,874.9 ± 264.2 | — | 98,282.8 | — |
| `TypedHyloMEval` | `-` | 337,387.6 ± 2,387.0 | — | 1,083,650.4 | — |
| `TypedHyloMId` | `-` | 231,432.4 ± 2,277.1 | — | 165,977.6 | — |
| `TypedHyloMOption` | `-` | 230,260.9 ± 2,308.0 | — | 165,993.6 | — |
| `TypedMutu` | `-` | 72,564.5 ± 481.0 | — | 362,440.5 | — |
| `TypedPara` | `-` | 66,576.0 ± 566.0 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 415,130.4 ± 2,503.4 | — | 2,001,219.0 | — |
| `TypedParaMId` | `-` | 211,457.2 ± 1,599.5 | — | 362,561.5 | — |
| `TypedParaMOption` | `-` | 212,708.0 ± 2,046.9 | — | 362,593.5 | — |
| `TypedZygo` | `-` | 91,601.7 ± 596.9 | — | 526,256.6 | — |
| `drosteAna` | `-` | 55,603.5 ± 554.9 | — | 327,632.4 | — |
| `drosteCata` | `-` | 35,839.0 ± 289.5 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 56,934.4 ± 502.6 | — | 328,640.4 | — |
| `handAna` | `-` | 30,827.2 ± 195.1 | — | 163,816.2 | — |
| `handCata` | `-` | 14,835.7 ± 184.1 | — | 0.1 | — |
| `handHylo` | `-` | 11,971.2 ± 52.1 | — | 0.1 | — |

## SchemesChainBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `hand` | `events=20000` | 152,818.4 ± 1,276.9 | — | 900,001.1 | — |
| `hand` | `events=500` | 3,180.9 ± 15.9 | — | 17,856.0 | — |
| `hyloFused` | `events=20000` | 96,721.2 ± 1,195.8 | — | 262,063.3 | — |
| `hyloFused` | `events=500` | 477.6 ± 2.0 | — | 0.0 | — |
| `hyloFusedValue` | `events=20000` | 181,423.6 ± 1,143.4 | — | 900,001.3 | — |
| `hyloFusedValue` | `events=500` | 3,822.7 ± 30.1 | — | 13,952.0 | — |
| `logAna` | `events=20000` | 173,676.9 ± 1,312.6 | — | 1,052,833.2 | — |
| `logAna` | `events=500` | 2,281.8 ± 7.6 | — | 11,000.0 | — |
| `logAnaHand` | `events=20000` | 65,690.9 ± 1,579.3 | — | 440,000.5 | — |
| `logAnaHand` | `events=500` | 1,627.6 ± 8.1 | — | 11,000.0 | — |
| `logCata` | `events=20000` | 128,042.2 ± 1,892.2 | — | 262,064.9 | — |
| `logCata` | `events=500` | 1,338.9 ± 7.3 | — | 0.0 | — |
| `logCataHand` | `events=20000` | 89,814.1 ± 1,745.5 | — | 262,048.6 | — |
| `logCataHand` | `events=500` | 1,512.4 ± 5.2 | — | 3,904.0 | — |
| `logHylo` | `events=20000` | 142,494.9 ± 707.5 | — | 612,833.0 | — |
| `logHylo` | `events=500` | 1,306.0 ± 66.5 | — | 0.0 | — |
| `logHyloHand` | `events=20000` | 27,089.9 ± 1,052.0 | — | 0.2 | — |
| `logHyloHand` | `events=500` | 621.4 ± 24.3 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 34,408.7 ± 2,763.8 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 106,823.2 ± 738.4 | — | 510,228.4 | — |
| `anaFusedValue` | `shape=balanced` | 48,147.7 ± 335.1 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 112,131.3 ± 881.5 | — | 538,883.4 | — |
| `anaGeneric` | `shape=balanced` | 58,221.2 ± 572.0 | — | 327,632.4 | — |
| `anaGeneric` | `shape=spine` | 134,953.7 ± 1,467.0 | — | 538,881.0 | — |
| `anaHand` | `shape=balanced` | 31,495.6 ± 197.5 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 38,501.3 ± 475.3 | — | 163,856.3 | — |
| `anaHandBasis` | `shape=balanced` | 60,853.0 ± 1,020.3 | — | 327,656.4 | — |
| `anaHandBasis` | `shape=spine` | 164,644.6 ± 1,130.8 | — | 739,625.2 | — |
| `anaUntyped` | `shape=balanced` | 85,701.1 ± 501.5 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 135,471.3 ± 1,559.5 | — | 669,985.0 | — |
| `cataFused` | `shape=balanced` | 15,592.6 ± 168.4 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 80,085.5 ± 1,070.5 | — | 147,673.7 | — |
| `cataFusedValue` | `shape=balanced` | 20,038.9 ± 85.4 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 93,604.7 ± 1,092.2 | — | 155,863.1 | — |
| `cataGeneric` | `shape=balanced` | 37,735.6 ± 292.1 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 118,318.1 ± 616.3 | — | 375,040.8 | — |
| `cataHand` | `shape=balanced` | 14,847.6 ± 216.8 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 23,445.5 ± 273.1 | — | 0.2 | — |
| `cataHandBasis` | `shape=balanced` | 47,058.5 ± 293.6 | — | 164,848.3 | — |
| `cataHandBasis` | `shape=spine` | 151,214.6 ± 978.9 | — | 575,795.7 | — |
| `cataUntyped` | `shape=balanced` | 50,036.6 ± 380.1 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 111,017.4 ± 690.7 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 15,576.7 ± 286.3 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 94,892.4 ± 834.1 | — | 346,380.5 | — |
| `hyloFusedValue` | `shape=balanced` | 34,954.9 ± 235.6 | — | 98,283.8 | — |
| `hyloFusedValue` | `shape=spine` | 112,280.4 ± 1,981.1 | — | 375,029.9 | — |
| `hyloGeneric` | `shape=balanced` | 54,905.2 ± 1,020.7 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 145,899.0 ± 1,337.2 | — | 536,841.0 | — |
| `hyloHand` | `shape=balanced` | 12,832.2 ± 145.3 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 19,165.3 ± 468.3 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 83,227.0 ± 802.4 | — | 295,848.6 | — |
| `hyloUntyped` | `shape=spine` | 156,554.8 ± 1,111.3 | — | 741,729.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 3.5 ± 0.0 | 3.5 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 12.1 ± 0.1 | 28.6 ± 0.2 | 72.0 | 168.0 |
| `Modify_6` | `-` | 22.0 ± 0.1 | 54.4 ± 0.2 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 5.5 ± 0.0 | 5.6 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,177.1 ± 96.5 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 605.9 ± 3.5 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 58.3 ± 6.3 | — | 360.0 | — |
| `FoldPrices` | `size=512` | 2,214.1 ± 30.7 | 30,069.1 ± 264.9 | 12,312.4 | 162,564.8 |
| `FoldPrices` | `size=64` | 225.1 ± 1.1 | 2,539.9 ± 20.2 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 30.6 ± 0.1 | 392.3 ± 4.5 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 8,065.7 ± 84.5 | 32,946.3 ± 465.9 | 36,897.3 | 176,890.2 |
| `Modify` | `size=64` | 901.4 ± 6.6 | 2,313.7 ± 13.8 | 4,640.0 | 14,408.1 |
| `Modify` | `size=8` | 106.6 ± 0.5 | 345.1 ± 4.2 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 8.7 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 98.1 ± 0.9 | — | 472.0 | — |
| `ServiceGet` | `-` | 4.7 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 82.6 ± 0.6 | — | 400.0 | — |
| `handDrillGet` | `-` | 17.8 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 102.8 ± 0.4 | — | 592.0 | — |
| `handServiceGet` | `-` | 17.8 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 93.4 ± 0.5 | — | 520.0 | — |

