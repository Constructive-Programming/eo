# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `92af1f80f2adc55adae2e4f6c1fc844ac7ab361d` · date: `2026-12-30` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.1 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.1 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.7 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 10.1 ± 0.0 | 7.4 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 17.3 ± 0.1 | 20.4 ± 1.0 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 123.6 ± 0.8 | — | 720.0 | — |
| `ModifyCountry` | `-` | 284.7 ± 5.8 | — | 928.0 | — |
| `ModifyPartner` | `-` | 334.5 ± 6.3 | — | 984.0 | — |
| `ReadCountry` | `-` | 150.6 ± 1.7 | — | 520.0 | — |
| `ReadPartner` | `-` | 186.5 ± 6.5 | — | 490.7 | — |
| `SliceGraftPayload` | `-` | 248.1 ± 2.1 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,462.9 ± 25.2 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,596.3 ± 12.6 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,811.9 ± 43.9 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,442.3 ± 10.3 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,526.0 ± 20.9 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 879.5 ± 24.0 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 622.6 ± 5.6 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 314.3 ± 1.7 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 358.2 ± 2.5 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,273.0 ± 21.8 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,204.3 ± 9.6 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 4.7 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 55.1 ± 0.6 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 517.3 ± 11.1 | — | 562.7 | — |
| `handwritten_stream` | `-` | 169.8 ± 7.0 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 741.5 ± 18.5 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,671.5 ± 45.6 | — | 4,696.0 | — |
| `ClickToJson` | `-` | 1,852.7 ± 55.4 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 791.6 ± 50.6 | — | 2,098.7 | — |
| `WideToJson` | `-` | 509.7 ± 17.9 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,334.4 ± 12.4 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,093.1 ± 17.6 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 1,043.7 ± 15.7 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,587.4 ± 14.7 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 302.5 ± 4.1 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 262.9 ± 11.7 | — | 706.7 | — |
| `circeStrictFull` | `-` | 299.9 ± 8.1 | — | 1,213.3 | — |
| `circeStrictSparse` | `-` | 3.0 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 683.1 ± 16.1 | — | 2,546.7 | — |
| `jsoniterDefaultsFull` | `-` | 1,190.8 ± 9.3 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 266.4 ± 10.9 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 1,203.5 ± 29.8 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 586.2 ± 8.0 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 608.1 ± 15.8 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 160.2 ± 1.1 | — | 832.0 | — |
| `decode_native` | `-` | 15.1 ± 0.2 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 157.1 ± 1.0 | — | 832.0 | — |
| `encode_bridged` | `-` | 202.9 ± 1.9 | — | 1,224.0 | — |
| `encode_native` | `-` | 11.1 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 202.0 ± 2.7 | — | 1,229.3 | — |
| `fieldGet_bridged` | `-` | 86.6 ± 0.4 | — | 432.0 | — |
| `fieldGet_native` | `-` | 86.5 ± 0.4 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 318.9 ± 2.0 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 138.8 ± 1.2 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.2 ± 0.1 | — | 72.0 | — |
| `FirstModify` | `-` | 9.0 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.3 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 19.9 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 21.2 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 20.0 ± 0.2 | — | 0.0 | — |
| `foldMapDirect` | `-` | 19.6 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 5.9 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 30.0 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 26.9 ± 0.2 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 6.0 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 5.9 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 5.9 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 9.6 ± 0.0 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.9 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 12.4 ± 0.2 | — | 56.0 | — |
| `modifyFDirect` | `-` | 9.5 ± 0.2 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 100.5 ± 0.5 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 101.8 ± 0.3 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 100.3 ± 0.5 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 102.1 ± 0.5 | — | 472.0 | — |
| `modifyFExt` | `-` | 12.3 ± 0.1 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 7.1 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 35.4 ± 0.3 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 24.7 ± 2.1 | — | 128.0 | — |
| `CodecModifyMiss` | `-` | 31.2 ± 0.2 | — | 184.0 | — |
| `GetterRead` | `-` | 4.0 ± 0.0 | — | 0.0 | — |
| `Patch` | `-` | 7.5 ± 0.0 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.7 ± 0.3 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 26.6 ± 0.1 | — | 160.0 | — |
| `TransformFocus` | `-` | 1,006.3 ± 12.7 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,245.6 ± 19.8 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 1,211.2 ± 45.3 | — | 7,317.3 | — |
| `TransformFocusWrite` | `-` | 8.7 ± 0.2 | — | 48.0 | — |
| `TransformImage` | `-` | 18.8 ± 0.5 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 18.8 ± 0.1 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 33.5 ± 0.2 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 24.7 ± 0.1 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 13.2 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 7.1 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 12.7 ± 0.0 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 26.2 ± 0.1 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 995.9 ± 4.9 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 1,073.8 ± 4.7 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,704.3 ± 9.5 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 7.1 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 26.2 ± 0.2 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 16.1 ± 0.4 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 23.9 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 13.3 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 7.1 ± 0.1 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 523.2 ± 1.5 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 704.4 ± 2.3 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 489.2 ± 24.3 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 7.2 ± 0.2 | — | 48.0 | — |
| `handTransformImage` | `-` | 17.1 ± 0.4 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 9.1 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.8 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 458.1 ± 14.0 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 446.4 ± 7.4 | — | 744.0 | — |
| `encode_hand` | `-` | 130.2 ± 2.6 | — | 768.0 | — |
| `encode_positional` | `-` | 4,849.8 ± 87.2 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 5,619.5 ± 73.6 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 11.8 ± 0.3 | — | 80.0 | — |
| `buildLens3` | `-` | 36.2 ± 0.2 | — | 240.0 | — |
| `buildLens6` | `-` | 70.3 ± 0.2 | — | 480.0 | — |
| `buildLensOptional3` | `-` | 28.1 ± 0.2 | — | 184.0 | — |
| `buildSplit5` | `-` | 80.1 ± 0.2 | — | 544.0 | — |
| `condHand` | `-` | 894.0 ± 24.4 | — | 2,736.0 | — |
| `condImplied` | `-` | 924.2 ± 9.6 | — | 2,800.0 | — |
| `condLifted` | `-` | 920.8 ± 13.9 | — | 2,872.0 | — |
| `condOptHand` | `-` | 6.0 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 6.9 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 8.1 ± 0.0 | — | 40.0 | — |
| `condPrism` | `-` | 867.9 ± 9.4 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 907.4 ± 13.6 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 20.8 ± 0.1 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.4 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 25.7 ± 0.4 | — | 112.0 | — |
| `kitGenericRead` | `-` | 3.7 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.9 ± 0.4 | — | 112.0 | — |
| `plainGet5` | `-` | 7.0 ± 0.0 | — | 0.0 | — |
| `plainModify5` | `-` | 25.6 ± 0.5 | — | 144.0 | — |
| `reuseLeaf` | `-` | 3.8 ± 0.1 | — | 24.0 | — |
| `reuseLens1` | `-` | 6.4 ± 0.0 | — | 40.0 | — |
| `reuseLens3` | `-` | 24.0 ± 0.5 | — | 72.0 | — |
| `reuseLens6` | `-` | 62.4 ± 0.6 | — | 120.0 | — |
| `reuseLensGet6` | `-` | 17.8 ± 0.1 | — | 0.0 | — |
| `reuseLensOptional3` | `-` | 30.8 ± 0.2 | — | 136.0 | — |
| `splitGet5` | `-` | 6.0 ± 0.0 | — | 0.0 | — |
| `splitModify5` | `-` | 20.1 ± 0.5 | — | 120.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 10.5 ± 0.0 | — | 72.0 | — |
| `copyThreeFields` | `-` | 4.7 ± 0.0 | — | 32.0 | — |
| `copyTwoFields` | `-` | 4.7 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 30.3 ± 0.2 | — | 168.0 | — |
| `editNested` | `-` | 10.9 ± 0.1 | — | 72.0 | — |
| `editPick` | `-` | 7.0 ± 0.0 | — | 48.0 | — |
| `editThreeFields` | `-` | 4.7 ± 0.0 | — | 32.0 | — |
| `editTwoFields` | `-` | 4.7 ± 0.0 | — | 32.0 | — |
| `editWhen` | `-` | 8.2 ± 0.0 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 4.8 ± 0.0 | — | 32.0 | — |
| `handEach` | `-` | 30.1 ± 0.2 | — | 168.0 | — |
| `handPick` | `-` | 6.9 ± 0.1 | — | 48.0 | — |
| `handWhen` | `-` | 7.0 ± 0.0 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 4.8 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 10.5 ± 0.0 | — | 72.0 | — |
| `twoLenses` | `-` | 34.8 ± 0.2 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,411.3 ± 15.5 | 1,403.9 ± 7.1 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 153.9 ± 0.6 | 153.5 ± 0.4 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 19.7 ± 0.1 | 19.5 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,658.6 ± 30.7 | 2,678.8 ± 36.3 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 229.2 ± 0.6 | 231.1 ± 0.8 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 31.4 ± 0.1 | 31.5 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `chainNestedGet` | `-` | 6.6 ± 0.0 | — | 0.0 | — |
| `chainNestedModify` | `-` | 18.8 ± 0.2 | — | 104.0 | — |
| `genLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 4.1 ± 0.0 | — | 24.0 | — |
| `genNestedGet` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `genNestedModify` | `-` | 19.0 ± 0.1 | — | 104.0 | — |
| `genPairLensModify` | `-` | 4.8 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 2.6 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.6 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `rawNestedGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `rawNestedModify` | `-` | 15.6 ± 0.0 | — | 104.0 | — |
| `rawPairLensModify` | `-` | 4.7 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 2.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 3.6 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.8 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 3.9 ± 0.0 | 7.2 ± 0.6 | 0.0 | 0.0 |
| `Get_6` | `-` | 7.5 ± 0.0 | 20.2 ± 1.9 | 0.0 | 0.0 |
| `Get_mixed` | `-` | 2.3 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.8 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 332,170.3 ± 7,906.0 | — | 1,300,674.4 | — |
| `Eval` | `size=small` | 5,877.9 ± 91.5 | — | 24,173.4 | — |
| `StateTEither` | `size=large` | 416,222.1 ± 3,556.6 | — | 2,005,141.7 | — |
| `StateTEither` | `size=small` | 7,779.2 ± 519.5 | — | 37,184.1 | — |
| `StateTEitherPerCall` | `size=large` | 411,908.3 ± 5,075.7 | — | 2,005,383.4 | — |
| `StateTEitherPerCall` | `size=small` | 8,011.6 ± 394.5 | — | 38,456.1 | — |
| `StateTEitherTEval` | `size=large` | 773,097.6 ± 8,320.5 | — | 3,329,486.2 | — |
| `StateTEitherTEval` | `size=small` | 14,564.6 ± 127.9 | — | 66,872.1 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 765,285.0 ± 7,134.2 | — | 3,330,261.9 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 14,651.0 ± 72.9 | — | 67,128.1 | — |
| `handWritten` | `size=large` | 141,591.5 ± 1,047.9 | — | 710,958.3 | — |
| `handWritten` | `size=small` | 2,517.5 ± 20.8 | — | 13,664.0 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 4.8 ± 0.0 | 4.8 ± 0.0 | 32.0 | 32.0 |
| `Get_6` | `-` | 6.2 ± 0.0 | 20.4 ± 1.0 | 0.0 | 0.0 |
| `ReverseGet` | `-` | 4.7 ± 0.0 | 4.7 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet_6` | `-` | 14.2 ± 0.0 | 23.4 ± 2.0 | 96.0 | 96.0 |
| `ReverseGet_mixed` | `-` | 7.0 ± 0.0 | 8.4 ± 0.0 | 48.0 | 48.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 335,153.8 ± 6,717.1 | — | 1,066,727.2 | — |
| `cModifyId` | `size=64` | 42,450.0 ± 334.3 | — | 136,291.1 | — |
| `cModifyId` | `size=8` | 7,268.6 ± 210.6 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 175,783.5 ± 1,262.0 | — | 797,970.0 | — |
| `cReadId` | `size=64` | 22,212.1 ± 132.2 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,426.1 ± 33.8 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 175,619.4 ± 2,700.9 | — | 797,969.9 | — |
| `cReadStreet` | `size=64` | 22,428.1 ± 399.3 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,458.4 ± 31.4 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 330,203.1 ± 3,973.5 | — | 1,066,675.4 | — |
| `cReplaceId` | `size=64` | 42,817.2 ± 399.7 | — | 136,243.2 | — |
| `cReplaceId` | `size=8` | 7,299.4 ± 175.2 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 301,861.4 ± 8,468.3 | — | 1,274,923.2 | — |
| `cSumPrices` | `size=64` | 37,946.8 ± 546.0 | — | 161,193.2 | — |
| `cSumPrices` | `size=8` | 5,853.8 ± 32.8 | — | 23,512.1 | — |
| `jMiss` | `size=512` | 170.0 ± 6.1 | — | 0.0 | — |
| `jMiss` | `size=64` | 169.8 ± 0.8 | — | 0.0 | — |
| `jMiss` | `size=8` | 169.8 ± 3.2 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 169.6 ± 4.1 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 170.1 ± 1.1 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 171.2 ± 4.2 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 170.6 ± 4.4 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 173.1 ± 3.9 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 175.2 ± 2.1 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 175.1 ± 1.8 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 170.7 ± 5.2 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 167.6 ± 3.4 | — | 0.0 | — |
| `jModifyId` | `size=512` | 6,139.9 ± 29.7 | — | 41,921.7 | — |
| `jModifyId` | `size=64` | 789.8 ± 3.1 | — | 5,320.0 | — |
| `jModifyId` | `size=8` | 153.3 ± 0.5 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 48.8 ± 3.7 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 48.3 ± 3.4 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 46.5 ± 3.5 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 115,493.5 ± 1,443.8 | — | 132,149.2 | — |
| `jModifyPrices` | `size=64` | 14,160.5 ± 98.9 | — | 16,664.4 | — |
| `jModifyPrices` | `size=8` | 1,934.6 ± 18.6 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 34.7 ± 4.6 | — | 48.0 | — |
| `jReadId` | `size=64` | 34.3 ± 4.5 | — | 48.0 | — |
| `jReadId` | `size=8` | 34.6 ± 5.3 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 173.5 ± 0.9 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 174.7 ± 2.2 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 174.4 ± 1.8 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 6,110.8 ± 34.4 | — | 41,889.7 | — |
| `jReplaceId` | `size=64` | 778.0 ± 9.6 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 155.4 ± 1.2 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 78,638.8 ± 2,745.1 | — | 24,653.9 | — |
| `jSumAbsentStrict` | `size=64` | 10,030.0 ± 292.0 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,370.1 ± 39.8 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 81,791.5 ± 801.9 | — | 51,328.3 | — |
| `jSumPrices` | `size=64` | 10,397.6 ± 98.7 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,354.7 ± 11.7 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 100.6 ± 2.3 | — | 320.0 | — |
| `MapDrillModify` | `-` | 35.8 ± 0.1 | — | 216.0 | — |
| `MapGet` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 83.8 ± 0.5 | — | 216.0 | — |
| `handEnvUse` | `-` | 97.2 ± 0.4 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 36.0 ± 0.1 | — | 216.0 | — |
| `handMapGet` | `-` | 1.7 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 75.3 ± 0.2 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 5.9 ± 0.0 | 5.9 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 26.6 ± 0.1 | 29.4 ± 0.1 | 152.0 | 176.0 |
| `Replace` | `-` | 5.8 ± 0.0 | 5.7 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 17,211.2 ± 1,593.3 | — | 43,036.5 | — |
| `Fold_powerEach` | `size=256` | 3,060.7 ± 23.3 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 330.0 ± 2.1 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 63.8 ± 0.2 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 61,579.0 ± 5,822.0 | — | 331,114.7 | — |
| `Modify_multiFocus` | `size=256` | 13,803.5 ± 316.9 | — | 76,131.6 | — |
| `Modify_multiFocus` | `size=32` | 1,677.3 ± 13.5 | — | 8,616.0 | — |
| `Modify_multiFocus` | `size=4` | 227.9 ± 6.0 | — | 1,336.0 | — |
| `Modify_powerEach` | `size=1024` | 34,058.9 ± 829.0 | — | 115,176.8 | — |
| `Modify_powerEach` | `size=256` | 7,367.8 ± 80.9 | — | 26,080.5 | — |
| `Modify_powerEach` | `size=32` | 891.5 ± 22.5 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 146.9 ± 0.9 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 10,777.0 ± 44.0 | — | 65,578.8 | — |
| `naive_listMap` | `size=256` | 2,841.5 ± 196.0 | — | 16,424.2 | — |
| `naive_listMap` | `size=32` | 333.2 ± 1.3 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 47.7 ± 0.8 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 5,529.4 ± 266.6 | — | 16,129.4 | — |
| `naive_sumQty` | `size=256` | 672.8 ± 1.8 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 61.3 ± 0.2 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 6.5 ± 0.0 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 29.6 ± 0.2 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 137.2 ± 0.5 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 14.0 ± 0.0 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 37.2 ± 0.1 | — | 248.0 | — |
| `naive_constSum` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 26.8 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 13.8 ± 0.3 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 26.3 ± 0.1 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 230.2 ± 5.8 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.1 ± 0.2 | — | 192.0 | — |
| `buildAndUse` | `-` | 955.1 ± 19.2 | — | 2,888.0 | — |
| `reuseUse` | `-` | 881.8 ± 10.3 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GenericGetOptionMiss_chain` | `-` | 45.9 ± 0.2 | — | 264.0 | — |
| `GenericGetOption_chain` | `-` | 49.3 ± 0.2 | — | 288.0 | — |
| `GenericModify_chain` | `-` | 87.0 ± 0.6 | — | 496.0 | — |
| `GetOptionMiss_chain` | `-` | 13.6 ± 0.1 | 40.8 ± 0.7 | 0.0 | 96.0 |
| `GetOption_chain` | `-` | 14.3 ± 0.1 | 40.9 ± 0.4 | 16.0 | 96.0 |
| `Get_pickConditional` | `-` | 3.1 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 16.8 ± 0.1 | 19.9 ± 0.1 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.5 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 30.9 ± 0.2 | 57.4 ± 0.5 | 136.0 | 304.0 |
| `Modify_6` | `-` | 68.6 ± 1.2 | 94.5 ± 2.2 | 184.0 | 496.0 |
| `Modify_chain` | `-` | 48.6 ± 0.3 | 124.1 ± 5.1 | 256.0 | 488.0 |
| `Modify_firstQty` | `-` | 16.7 ± 0.1 | 16.4 ± 0.1 | 104.0 | 104.0 |
| `Modify_loyalty` | `-` | 15.5 ± 0.4 | 18.4 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.6 ± 0.1 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 15.1 ± 0.1 | — | 64.0 | — |
| `Replace_0` | `-` | 5.9 ± 0.0 | 5.8 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 12.7 ± 0.0 | 12.6 ± 0.0 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 15.0 ± 0.0 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 14.3 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 14.3 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 14.3 ± 0.0 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 35,874.9 ± 482.2 | — | 92,494.9 | — |
| `ModifyNames` | `size=64` | 3,276.5 ± 33.3 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 479.3 ± 6.5 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 30.4 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 31.3 ± 1.4 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 31.7 ± 2.0 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 106.1 ± 0.7 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 106.1 ± 1.2 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 106.0 ± 1.4 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.0 ± 0.3 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.0 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.0 ± 0.1 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 32.0 ± 1.2 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 31.1 ± 0.2 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 31.0 ± 0.2 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 91,165.0 ± 429.8 | — | 382,776.8 | — |
| `monocleModifyNames` | `size=64` | 8,352.1 ± 52.9 | — | 39,832.3 | — |
| `monocleModifyNames` | `size=8` | 1,242.0 ± 28.0 | — | 5,410.7 | — |
| `monocleModifyStreet` | `size=512` | 48,663.2 ± 264.4 | — | 169,080.7 | — |
| `monocleModifyStreet` | `size=64` | 5,453.2 ± 611.1 | — | 20,888.2 | — |
| `monocleModifyStreet` | `size=8` | 779.3 ± 6.3 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 32,220.2 ± 383.0 | — | 69,789.5 | — |
| `monocleReadStreet` | `size=64` | 4,100.6 ± 38.9 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 430.8 ± 5.0 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 59,950.0 ± 874.1 | — | 226,297.4 | — |
| `naiveModifyNames` | `size=64` | 7,643.5 ± 85.1 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 947.8 ± 37.5 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 48,527.1 ± 329.6 | — | 169,058.2 | — |
| `naiveModifyStreet` | `size=64` | 6,299.7 ± 28.0 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 817.4 ± 16.7 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 31,870.5 ± 473.1 | — | 69,789.0 | — |
| `naiveReadStreet` | `size=64` | 4,082.7 ± 60.9 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 436.8 ± 5.8 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 207,783.5 ± 5,273.6 | — | 626,422.8 | — |
| `Names` | `size=64` | 26,041.4 ± 624.3 | — | 79,284.8 | — |
| `Names` | `size=8` | 3,623.1 ± 54.0 | — | 10,856.1 | — |
| `Street` | `size=512` | 894.0 ± 21.4 | — | 2,721.2 | — |
| `Street` | `size=64` | 888.7 ± 15.4 | — | 2,720.2 | — |
| `Street` | `size=8` | 905.5 ± 22.4 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 879.1 ± 24.9 | — | 2,673.2 | — |
| `StreetCreate` | `size=64` | 864.7 ± 10.9 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 853.6 ± 20.3 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 77.6 ± 0.5 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 76.4 ± 0.5 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 73.6 ± 0.5 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 30.0 ± 0.7 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 28.8 ± 0.2 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 28.2 ± 1.1 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 874.5 ± 40.6 | — | 2,689.2 | — |
| `StreetPlace` | `size=64` | 872.6 ± 20.7 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 888.2 ± 14.5 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 25.4 ± 0.2 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 25.5 ± 0.2 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 25.3 ± 0.1 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 29.9 ± 0.2 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 29.8 ± 0.1 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 29.7 ± 0.2 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 42.3 ± 0.3 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 42.5 ± 0.3 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 41.4 ± 0.2 | — | 232.0 | — |
| `SumPrices` | `size=512` | 8,289.4 ± 48.4 | — | 34,948.3 | — |
| `SumPrices` | `size=64` | 946.0 ± 17.5 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 116.6 ± 0.8 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,456.5 ± 41.2 | — | 20,616.1 | — |
| `SumPricesMiss` | `size=64` | 678.6 ± 4.0 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 93.9 ± 0.9 | — | 448.0 | — |
| `directNames` | `size=512` | 191,751.3 ± 2,449.2 | — | 605,855.1 | — |
| `directNames` | `size=64` | 25,169.5 ± 551.5 | — | 77,703.1 | — |
| `directNames` | `size=8` | 3,478.2 ± 69.3 | — | 10,688.1 | — |
| `directStreet` | `size=512` | 891.2 ± 46.3 | — | 2,729.2 | — |
| `directStreet` | `size=64` | 870.7 ± 3.6 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 881.8 ± 13.5 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 196,462.3 ± 4,338.7 | — | 614,215.2 | — |
| `hcursorNames` | `size=64` | 25,978.9 ± 624.8 | — | 77,845.3 | — |
| `hcursorNames` | `size=8` | 3,533.7 ± 89.8 | — | 10,832.1 | — |
| `hcursorStreet` | `size=512` | 945.5 ± 18.2 | — | 3,044.0 | — |
| `hcursorStreet` | `size=64` | 957.4 ± 12.6 | — | 3,048.2 | — |
| `hcursorStreet` | `size=8` | 953.0 ± 10.3 | — | 3,042.7 | — |
| `monocleNames` | `size=512` | 204,805.8 ± 1,249.7 | — | 1,122,876.5 | — |
| `monocleNames` | `size=64` | 23,134.6 ± 154.1 | — | 131,723.0 | — |
| `monocleNames` | `size=8` | 3,652.1 ± 102.0 | — | 19,290.8 | — |
| `monocleStreet` | `size=512` | 156,890.4 ± 672.8 | — | 909,113.4 | — |
| `monocleStreet` | `size=64` | 19,484.5 ± 95.5 | — | 112,742.3 | — |
| `monocleStreet` | `size=8` | 3,103.8 ± 25.8 | — | 16,920.1 | — |
| `naiveNames` | `size=512` | 169,231.8 ± 1,173.3 | — | 963,305.4 | — |
| `naiveNames` | `size=64` | 21,018.5 ± 179.4 | — | 119,790.6 | — |
| `naiveNames` | `size=8` | 3,227.1 ± 25.7 | — | 17,685.5 | — |
| `naiveStreet` | `size=512` | 157,254.8 ± 1,039.6 | — | 902,963.7 | — |
| `naiveStreet` | `size=64` | 19,616.5 ± 103.1 | — | 112,734.3 | — |
| `naiveStreet` | `size=8` | 3,111.5 ± 14.7 | — | 16,917.5 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 6,135.4 ± 43.1 | — | 42,029.5 | — |
| `ModifyStreet` | `size=64` | 894.5 ± 5.5 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 285.8 ± 2.9 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 175.9 ± 1.5 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 174.8 ± 1.0 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 173.9 ± 2.7 | — | 128.0 | — |
| `SumPrices` | `size=512` | 82,338.9 ± 730.6 | — | 51,378.2 | — |
| `SumPrices` | `size=64` | 10,477.9 ± 94.2 | — | 6,537.2 | — |
| `SumPrices` | `size=8` | 1,374.1 ± 10.4 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 137,733.7 ± 888.0 | — | 333,444.2 | — |
| `monocleModifyStreet` | `size=64` | 16,213.2 ± 103.6 | — | 30,081.6 | — |
| `monocleModifyStreet` | `size=8` | 2,603.4 ± 22.4 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 73,496.1 ± 773.7 | — | 193,214.9 | — |
| `monocleReadStreet` | `size=64` | 9,262.7 ± 150.3 | — | 24,704.9 | — |
| `monocleReadStreet` | `size=8` | 1,404.2 ± 8.4 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 343,876.5 ± 1,432.8 | — | 1,178,374.3 | — |
| `monocleSumPrices` | `size=64` | 13,153.0 ± 81.6 | — | 45,817.3 | — |
| `monocleSumPrices` | `size=8` | 2,057.8 ± 15.0 | — | 6,448.0 | — |
| `naiveModifyStreet` | `size=512` | 137,328.9 ± 913.8 | — | 333,478.5 | — |
| `naiveModifyStreet` | `size=64` | 16,119.7 ± 82.8 | — | 30,057.6 | — |
| `naiveModifyStreet` | `size=8` | 2,615.5 ± 46.4 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 73,337.2 ± 491.4 | — | 193,214.8 | — |
| `naiveReadStreet` | `size=64` | 9,176.1 ± 64.6 | — | 24,704.9 | — |
| `naiveReadStreet` | `size=8` | 1,399.2 ± 10.7 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 79,801.6 ± 585.3 | — | 230,108.3 | — |
| `naiveSumPrices` | `size=64` | 9,896.0 ± 68.2 | — | 29,337.0 | — |
| `naiveSumPrices` | `size=8` | 1,475.2 ± 19.1 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 39,695.8 ± 288.5 | — | 795.4 | — |
| `nativeReadStreet` | `size=64` | 5,350.6 ± 132.6 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 931.1 ± 5.9 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 61,911.6 ± 1,562.7 | — | 147,836.1 | — |
| `nativeSumPrices` | `size=64` | 7,447.8 ± 336.0 | — | 18,720.9 | — |
| `nativeSumPrices` | `size=8` | 1,162.1 ± 36.4 | — | 2,624.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,702.6 ± 44.8 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 251.5 ± 2.7 | — | 568.0 | — |
| `EachModify` | `size=8` | 40.4 ± 0.3 | — | 120.0 | — |
| `handMap` | `size=512` | 1,843.4 ± 11.9 | — | 8,248.0 | — |
| `handMap` | `size=64` | 172.8 ± 1.4 | — | 296.0 | — |
| `handMap` | `size=8` | 22.2 ± 0.1 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 97,859.6 ± 684.9 | — | 491,607.1 | — |
| `EverywhereVarName` | `n=512` | 11,739.3 ± 85.0 | — | 61,449.2 | — |
| `EverywhereVarName` | `n=64` | 1,500.3 ± 11.2 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 106,860.2 ± 567.8 | — | 502,574.9 | — |
| `EverywhereVarNameGeneric` | `n=512` | 14,081.2 ± 110.3 | — | 56,017.4 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,671.8 ± 8.3 | — | 7,888.0 | — |
| `TransformCDeep` | `n=4096` | 100,019.1 ± 453.4 | — | 409,792.8 | — |
| `TransformCDeep` | `n=512` | 10,026.5 ± 61.3 | — | 32,785.0 | — |
| `TransformCDeep` | `n=64` | 933.1 ± 4.4 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 98,202.6 ± 365.9 | — | 458,775.5 | — |
| `TransformCExpr` | `n=512` | 12,189.8 ± 38.0 | — | 57,297.2 | — |
| `TransformCExpr` | `n=64` | 1,501.0 ± 7.5 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 99,659.7 ± 607.1 | — | 397,632.5 | — |
| `TransformDeep` | `n=512` | 6,598.1 ± 72.6 | — | 20,520.7 | — |
| `TransformDeep` | `n=64` | 674.2 ± 3.4 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 83,332.6 ± 504.4 | 151,240.5 ± 648.8 | 360,508.7 | 753,726.1 |
| `TransformExpr` | `n=512` | 10,096.8 ± 135.5 | 13,622.3 ± 117.7 | 45,057.0 | 69,585.4 |
| `TransformExpr` | `n=64` | 1,283.6 ± 5.9 | 2,350.3 ± 39.1 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 158,635.1 ± 677.1 | — | 801,171.4 | — |
| `TransformMDeep` | `n=512` | 17,595.9 ± 97.4 | — | 84,209.8 | — |
| `TransformMDeep` | `n=64` | 1,582.2 ± 14.4 | — | 7,186.7 | — |
| `TransformMExpr` | `n=4096` | 127,606.0 ± 1,015.4 | 169,604.7 ± 13,928.5 | 638,620.9 | 849,931.4 |
| `TransformMExpr` | `n=512` | 17,676.5 ± 132.2 | 20,740.1 ± 2,364.2 | 90,017.8 | 97,642.2 |
| `TransformMExpr` | `n=64` | 1,986.2 ± 13.6 | 2,389.2 ± 289.0 | 9,896.0 | 11,264.0 |
| `UniverseDeep` | `n=4096` | 90,423.2 ± 420.5 | — | 360,689.8 | — |
| `UniverseDeep` | `n=512` | 11,268.2 ± 65.3 | — | 45,185.2 | — |
| `UniverseDeep` | `n=64` | 1,565.1 ± 11.1 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 79,144.1 ± 546.8 | 5,047,464.5 ± 194,133.2 | 295,033.6 | 4,689,342.7 |
| `UniverseExpr` | `n=512` | 10,609.9 ± 42.2 | 358,629.2 ± 2,424.4 | 36,929.1 | 475,028.6 |
| `UniverseExpr` | `n=64` | 1,208.6 ± 8.5 | 31,589.2 ± 217.0 | 4,640.0 | 45,424.6 |
| `UniverseJson` | `n=4096` | 182,999.6 ± 1,063.0 | 5,389,976.3 ± 253,515.6 | 393,389.2 | 6,469,614.0 |
| `UniverseJson` | `n=512` | 22,513.7 ± 118.3 | 394,760.5 ± 1,889.9 | 49,194.3 | 699,936.5 |
| `UniverseJson` | `n=64` | 2,462.0 ± 16.1 | 35,922.8 ± 305.5 | 6,152.0 | 73,208.7 |
| `visitorTransformDeep` | `n=4096` | 44,334.0 ± 196.6 | — | 163,888.3 | — |
| `visitorTransformDeep` | `n=512` | 4,761.0 ± 75.3 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 525.7 ± 2.8 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 66,455.1 ± 237.2 | — | 360,472.4 | — |
| `visitorTransformExpr` | `n=512` | 7,845.8 ± 49.7 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 1,023.9 ± 4.1 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 71,763.4 ± 15,039.0 | — | 338,697.6 | — |
| `visitorTransformMDeep` | `n=512` | 5,981.3 ± 24.5 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 652.9 ± 2.1 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 80,031.0 ± 503.0 | — | 447,858.3 | — |
| `visitorTransformMExpr` | `n=512` | 9,164.2 ± 31.1 | — | 50,488.9 | — |
| `visitorTransformMExpr` | `n=64` | 1,227.1 ± 7.1 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 60,959.6 ± 428.9 | — | 196,708.4 | — |
| `visitorUniverseDeep` | `n=512` | 7,408.0 ± 36.7 | — | 24,632.8 | — |
| `visitorUniverseDeep` | `n=64` | 758.6 ± 3.2 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,882.1 ± 284.2 | — | 196,654.5 | — |
| `visitorUniverseExpr` | `n=512` | 6,519.2 ± 29.5 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 773.2 ± 4.6 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 87,240.0 ± 862.1 | — | 196,695.5 | — |
| `visitorUniverseJson` | `n=512` | 9,170.6 ± 61.0 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,242.5 ± 12.4 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 11.3 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 74.2 ± 4.5 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 16.3 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 323.2 ± 6.0 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 10.1 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,010.2 ± 73.3 | — | 41,413.6 | — |
| `Modify_powerEach` | `size=16` | 209.7 ± 1.8 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,786.7 ± 18.4 | — | 10,688.4 | — |
| `Modify_powerEach` | `size=4` | 100.5 ± 0.8 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 48,791.0 ± 1,169.1 | — | 164,367.4 | — |
| `Modify_powerEach` | `size=64` | 750.9 ± 11.5 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 56,937.4 ± 1,130.0 | — | 279,430.7 | — |
| `monocle_powerEach` | `size=16` | 636.9 ± 3.4 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 20,340.9 ± 116.4 | — | 107,339.1 | — |
| `monocle_powerEach` | `size=4` | 177.3 ± 1.3 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 189,809.4 ± 1,592.6 | — | 967,861.1 | — |
| `monocle_powerEach` | `size=64` | 2,351.8 ± 14.0 | — | 14,520.1 | — |
| `naive_powerEach` | `size=1024` | 5,881.4 ± 97.4 | — | 28,730.8 | — |
| `naive_powerEach` | `size=16` | 92.4 ± 1.2 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,359.7 ± 5.0 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 28.1 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 22,889.8 ± 115.1 | — | 114,781.3 | — |
| `naive_powerEach` | `size=64` | 348.1 ± 1.8 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 59,885.4 ± 1,958.4 | — | 210,562.3 | — |
| `Modify_nested` | `size=16` | 1,281.3 ± 30.6 | — | 4,768.0 | — |
| `Modify_nested` | `size=256` | 17,092.6 ± 334.8 | — | 53,738.7 | — |
| `Modify_nested` | `size=4` | 606.1 ± 10.8 | — | 2,240.0 | — |
| `Modify_nested` | `size=64` | 4,277.8 ± 28.0 | — | 14,616.5 | — |
| `monocle_nested` | `size=1024` | 248,735.0 ± 29,174.2 | — | 1,118,852.8 | — |
| `monocle_nested` | `size=16` | 2,752.6 ± 29.4 | — | 15,749.4 | — |
| `monocle_nested` | `size=256` | 83,481.0 ± 1,561.1 | — | 430,206.6 | — |
| `monocle_nested` | `size=4` | 1,063.2 ± 7.0 | — | 5,546.7 | — |
| `monocle_nested` | `size=64` | 10,000.2 ± 215.4 | — | 58,859.8 | — |
| `naive_nested` | `size=1024` | 21,550.0 ± 226.6 | — | 115,071.2 | — |
| `naive_nested` | `size=16` | 374.2 ± 3.4 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,238.0 ± 39.0 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 134.4 ± 1.3 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,317.9 ± 10.1 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,303.6 ± 156.1 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 22,034.9 ± 540.7 | — | 104,689.7 | — |
| `Modify_sparse` | `size=32` | 326.5 ± 2.5 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,384.5 ± 40.4 | — | 24,785.5 | — |
| `Modify_sparse` | `size=8` | 105.6 ± 1.1 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 4,612.7 ± 119.7 | — | 27,794.9 | — |
| `monocle_sparse` | `size=2048` | 102,560.1 ± 901.7 | — | 523,145.4 | — |
| `monocle_sparse` | `size=32` | 1,165.5 ± 19.7 | — | 7,032.0 | — |
| `monocle_sparse` | `size=512` | 30,967.9 ± 448.8 | — | 166,683.6 | — |
| `monocle_sparse` | `size=8` | 348.2 ± 4.6 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 348.5 ± 3.2 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 5,299.2 ± 32.5 | — | 24,612.5 | — |
| `naive_sparse` | `size=32` | 89.5 ± 1.7 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,276.0 ± 9.5 | — | 6,176.4 | — |
| `naive_sparse` | `size=8` | 22.8 ± 0.1 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOptionMiss_6` | `-` | 12.1 ± 0.1 | 26.2 ± 0.4 | 32.0 | 80.0 |
| `GetOptionPresent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_6` | `-` | 12.7 ± 0.1 | 25.2 ± 0.1 | 48.0 | 96.0 |
| `GetRightAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.6 ± 0.0 | 2.7 ± 0.0 | 16.0 | 16.0 |
| `Modify_6` | `-` | 26.2 ± 0.1 | 56.3 ± 0.8 | 152.0 | 264.0 |
| `ReverseGet` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet_6` | `-` | 14.1 ± 0.1 | 21.5 ± 0.7 | 96.0 | 96.0 |
| `RightReverseGet` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `TearGetOptionMiss_6` | `-` | 20.4 ± 0.1 | — | 96.0 | — |
| `TearGetOption_6` | `-` | 16.8 ± 0.4 | — | 48.0 | — |
| `TearModify_6` | `-` | 27.7 ± 0.2 | — | 152.0 | — |
| `TearReverseGet_6` | `-` | 14.1 ± 0.0 | — | 96.0 | — |

## ReadComposeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Affine` | `-` | 6.3 ± 0.0 | — | 16.0 | — |
| `EachAffine` | `-` | 788.5 ± 13.8 | — | 2,432.0 | — |
| `EachGetter` | `-` | 686.8 ± 3.5 | — | 2,576.0 | — |
| `FoldEach` | `-` | 1,908.8 ± 11.2 | — | 8,248.0 | — |
| `FoldLens` | `-` | 489.4 ± 3.0 | — | 2,304.0 | — |
| `GetterLens` | `-` | 4.7 ± 0.0 | — | 0.0 | — |
| `LensCata` | `-` | 6.6 ± 0.0 | — | 0.0 | — |
| `handAffine` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handEachGetter` | `-` | 136.4 ± 0.9 | — | 768.0 | — |
| `handGetterLens` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handLensCata` | `-` | 5.8 ± 0.0 | — | 0.0 | — |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 11.2 ± 0.1 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 20.1 ± 0.1 | — | 120.0 | — |
| `ReverseGet_mixed` | `-` | 11.2 ± 0.1 | — | 72.0 | — |
| `naiveBuild_0` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 10.6 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 17.6 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 89,560.7 ± 11,876.1 | — | 458,656.6 | — |
| `Cata` | `-` | 49,727.6 ± 280.0 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 46,303.1 ± 780.7 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 20,114.4 ± 112.0 | — | 0.1 | — |
| `DerivedPara` | `-` | 62,514.0 ± 364.5 | — | 361,408.4 | — |
| `FusedAna` | `-` | 30,995.0 ± 114.9 | — | 163,816.2 | — |
| `FusedCata` | `-` | 15,754.0 ± 231.3 | — | 0.1 | — |
| `FusedHylo` | `-` | 11,917.1 ± 43.9 | — | 0.1 | — |
| `Hylo` | `-` | 81,289.5 ± 824.4 | — | 295,848.6 | — |
| `TypedAna` | `-` | 58,768.0 ± 642.3 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 269,007.8 ± 3,946.4 | — | 820,521.9 | — |
| `TypedAnaMId` | `-` | 190,286.8 ± 1,037.8 | — | 328,785.3 | — |
| `TypedAnaMOption` | `-` | 190,290.7 ± 3,121.6 | — | 328,801.3 | — |
| `TypedApo` | `-` | 84,014.6 ± 602.7 | — | 458,712.6 | — |
| `TypedApoMEval` | `-` | 475,756.6 ± 3,990.0 | — | 2,131,083.4 | — |
| `TypedApoMId` | `-` | 212,188.3 ± 1,792.8 | — | 590,897.5 | — |
| `TypedApoMOption` | `-` | 216,185.3 ± 1,627.6 | — | 590,913.5 | — |
| `TypedCata` | `-` | 47,085.0 ± 445.8 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 264,377.2 ± 1,124.1 | — | 625,129.9 | — |
| `TypedCataMId` | `-` | 204,568.3 ± 4,067.2 | — | 165,977.4 | — |
| `TypedCataMOption` | `-` | 198,714.5 ± 2,476.8 | — | 166,009.4 | — |
| `TypedElgot` | `-` | 45,308.6 ± 294.1 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 302,557.7 ± 1,763.1 | — | 919,794.1 | — |
| `TypedElgotMId` | `-` | 203,723.2 ± 4,897.7 | — | 231,497.4 | — |
| `TypedElgotMOption` | `-` | 209,093.5 ± 1,325.7 | — | 231,513.5 | — |
| `TypedFutu` | `-` | 85,668.0 ± 1,578.6 | — | 458,712.6 | — |
| `TypedFutuMEval` | `-` | 283,319.0 ± 5,384.7 | — | 951,578.0 | — |
| `TypedFutuMId` | `-` | 202,843.0 ± 1,822.5 | — | 459,841.4 | — |
| `TypedFutuMOption` | `-` | 208,218.1 ± 6,732.4 | — | 459,857.5 | — |
| `TypedHisto` | `-` | 66,078.9 ± 910.8 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 417,385.5 ± 3,871.3 | — | 2,099,499.0 | — |
| `TypedHistoMId` | `-` | 216,779.1 ± 1,583.1 | — | 460,841.5 | — |
| `TypedHistoMOption` | `-` | 221,248.1 ± 6,186.1 | — | 460,873.6 | — |
| `TypedHylo` | `-` | 31,622.1 ± 186.5 | — | 98,280.2 | — |
| `TypedHyloMEval` | `-` | 334,404.8 ± 2,039.0 | — | 1,083,650.4 | — |
| `TypedHyloMId` | `-` | 232,531.9 ± 2,995.9 | — | 165,977.6 | — |
| `TypedHyloMOption` | `-` | 231,411.2 ± 3,186.5 | — | 165,993.6 | — |
| `TypedMutu` | `-` | 71,533.9 ± 537.4 | — | 362,440.5 | — |
| `TypedPara` | `-` | 65,392.6 ± 341.7 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 416,053.5 ± 6,179.2 | — | 2,033,979.0 | — |
| `TypedParaMId` | `-` | 214,317.7 ± 3,689.1 | — | 362,561.5 | — |
| `TypedParaMOption` | `-` | 214,587.7 ± 2,518.3 | — | 362,593.5 | — |
| `TypedZygo` | `-` | 90,095.1 ± 422.3 | — | 526,256.6 | — |
| `drosteAna` | `-` | 56,286.7 ± 228.8 | — | 327,632.4 | — |
| `drosteCata` | `-` | 36,397.2 ± 145.7 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 56,911.7 ± 260.0 | — | 328,640.4 | — |
| `handAna` | `-` | 30,405.6 ± 99.9 | — | 163,816.2 | — |
| `handCata` | `-` | 15,008.5 ± 137.9 | — | 0.1 | — |
| `handHylo` | `-` | 12,363.6 ± 408.2 | — | 0.1 | — |

## SchemesChainBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `hand` | `events=20000` | 151,684.6 ± 650.4 | — | 900,001.1 | — |
| `hand` | `events=500` | 3,166.1 ± 13.6 | — | 17,856.0 | — |
| `hyloFused` | `events=20000` | 95,852.7 ± 841.3 | — | 262,048.7 | — |
| `hyloFused` | `events=500` | 488.3 ± 6.2 | — | 0.0 | — |
| `hyloFusedValue` | `events=20000` | 179,220.3 ± 930.8 | — | 900,001.3 | — |
| `hyloFusedValue` | `events=500` | 3,813.7 ± 37.4 | — | 13,952.0 | — |
| `logAna` | `events=20000` | 171,397.5 ± 907.9 | — | 1,052,833.2 | — |
| `logAna` | `events=500` | 2,291.8 ± 7.9 | — | 11,000.0 | — |
| `logAnaHand` | `events=20000` | 66,041.3 ± 1,157.6 | — | 440,000.5 | — |
| `logAnaHand` | `events=500` | 1,640.7 ± 7.1 | — | 11,000.0 | — |
| `logCata` | `events=20000` | 126,804.2 ± 1,416.3 | — | 262,064.9 | — |
| `logCata` | `events=500` | 1,377.4 ± 9.3 | — | 0.0 | — |
| `logCataHand` | `events=20000` | 89,453.4 ± 1,666.0 | — | 262,048.6 | — |
| `logCataHand` | `events=500` | 1,503.4 ± 8.3 | — | 3,904.0 | — |
| `logHylo` | `events=20000` | 141,733.9 ± 2,290.7 | — | 612,833.0 | — |
| `logHylo` | `events=500` | 1,357.2 ± 60.2 | — | 0.0 | — |
| `logHyloHand` | `events=20000` | 29,538.4 ± 1,534.6 | — | 0.2 | — |
| `logHyloHand` | `events=500` | 646.0 ± 23.6 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 32,079.9 ± 131.8 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 94,405.4 ± 489.0 | — | 411,750.8 | — |
| `anaFusedValue` | `shape=balanced` | 47,343.4 ± 848.6 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 99,131.2 ± 616.3 | — | 440,405.8 | — |
| `anaGeneric` | `shape=balanced` | 57,398.5 ± 628.0 | — | 327,632.4 | — |
| `anaGeneric` | `shape=spine` | 114,372.7 ± 778.0 | — | 440,400.8 | — |
| `anaHand` | `shape=balanced` | 31,219.5 ± 212.5 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 38,046.4 ± 510.7 | — | 163,856.3 | — |
| `anaHandBasis` | `shape=balanced` | 61,168.4 ± 1,054.6 | — | 327,656.4 | — |
| `anaHandBasis` | `shape=spine` | 152,209.6 ± 1,176.0 | — | 641,145.1 | — |
| `anaUntyped` | `shape=balanced` | 84,678.6 ± 437.2 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 133,964.9 ± 589.8 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 15,615.7 ± 88.8 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 67,636.7 ± 1,099.9 | — | 49,194.9 | — |
| `cataFusedValue` | `shape=balanced` | 20,364.7 ± 162.4 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 80,669.9 ± 483.8 | — | 57,385.5 | — |
| `cataGeneric` | `shape=balanced` | 37,590.8 ± 337.0 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 106,040.2 ± 1,058.8 | — | 276,560.7 | — |
| `cataHand` | `shape=balanced` | 15,032.6 ± 158.9 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 23,806.0 ± 57.1 | — | 0.2 | — |
| `cataHandBasis` | `shape=balanced` | 45,137.8 ± 3,652.0 | — | 164,848.3 | — |
| `cataHandBasis` | `shape=spine` | 137,026.6 ± 673.8 | — | 477,315.6 | — |
| `cataUntyped` | `shape=balanced` | 50,348.6 ± 527.1 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 110,294.7 ± 1,272.9 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 15,662.2 ± 282.8 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 84,360.9 ± 381.5 | — | 247,888.6 | — |
| `hyloFusedValue` | `shape=balanced` | 35,017.9 ± 156.6 | — | 98,280.2 | — |
| `hyloFusedValue` | `shape=spine` | 101,424.9 ± 1,598.1 | — | 276,544.7 | — |
| `hyloGeneric` | `shape=balanced` | 54,155.2 ± 689.2 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 132,194.8 ± 1,493.9 | — | 438,360.9 | — |
| `hyloHand` | `shape=balanced` | 13,261.1 ± 72.3 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 19,549.2 ± 119.5 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 85,379.1 ± 1,112.1 | — | 295,848.6 | — |
| `hyloUntyped` | `shape=spine` | 158,786.3 ± 721.8 | — | 741,729.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 3.6 ± 0.0 | 3.6 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 12.8 ± 0.0 | 28.3 ± 0.1 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.4 ± 0.1 | 53.2 ± 0.4 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 5.7 ± 0.0 | 5.7 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,153.3 ± 58.6 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 601.4 ± 3.1 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 53.8 ± 0.2 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 2,215.6 ± 33.1 | 30,348.8 ± 214.8 | 12,312.4 | 162,564.8 |
| `FoldPrices` | `size=64` | 230.6 ± 0.7 | 2,545.1 ± 19.8 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 31.4 ± 0.1 | 376.7 ± 2.4 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 8,028.1 ± 93.4 | 33,143.6 ± 328.5 | 36,897.3 | 176,890.4 |
| `Modify` | `size=64` | 889.3 ± 8.0 | 2,331.4 ± 9.1 | 4,640.0 | 14,408.1 |
| `Modify` | `size=8` | 105.4 ± 0.6 | 336.1 ± 4.0 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 6.6 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 93.3 ± 0.5 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.1 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 83.1 ± 0.4 | — | 400.0 | — |
| `handDrillGet` | `-` | 18.0 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 102.9 ± 0.5 | — | 592.0 | — |
| `handServiceGet` | `-` | 18.1 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 93.7 ± 0.4 | — | 520.0 | — |

