# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `738bee6aa7b56675f1ff870f9df1d08f783d4a40` · date: `2026-12-23` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.2 ± 0.1 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 14.5 ± 0.1 | 10.1 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 28.8 ± 0.4 | 23.7 ± 0.4 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 161.4 ± 3.4 | — | 720.0 | — |
| `ModifyCountry` | `-` | 311.7 ± 5.5 | — | 928.0 | — |
| `ModifyPartner` | `-` | 401.3 ± 10.5 | — | 989.3 | — |
| `ReadCountry` | `-` | 175.8 ± 5.2 | — | 509.3 | — |
| `ReadPartner` | `-` | 212.0 ± 3.2 | — | 485.3 | — |
| `SliceGraftPayload` | `-` | 313.5 ± 3.3 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,544.1 ± 16.1 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,614.9 ± 112.0 | — | 7,536.0 | — |
| `naivePassthroughPayload` | `-` | 3,844.0 ± 52.5 | — | 10,600.1 | — |
| `naiveReadCountry` | `-` | 1,647.5 ± 28.6 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,635.9 ± 21.3 | — | 4,264.0 | — |
| `prunedReadCountry` | `-` | 945.6 ± 20.1 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 608.7 ± 9.0 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 401.1 ± 2.9 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 430.3 ± 4.5 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,308.4 ± 13.4 | — | 3,666.7 | — |
| `freshDecodeRecord` | `-` | 1,273.4 ± 8.9 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 3.2 ± 0.1 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 57.2 ± 0.4 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 606.1 ± 9.2 | — | 568.0 | — |
| `handwritten_stream` | `-` | 161.8 ± 10.6 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 614.4 ± 13.0 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,876.5 ± 33.0 | — | 4,696.0 | — |
| `ClickToJson` | `-` | 2,040.3 ± 31.8 | — | 3,568.0 | — |
| `WideToAvro` | `-` | 915.0 ± 11.7 | — | 2,040.0 | — |
| `WideToJson` | `-` | 626.4 ± 14.2 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,347.1 ± 25.7 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,242.7 ± 26.7 | — | 4,696.0 | — |
| `naiveWideToAvro` | `-` | 939.3 ± 5.6 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,776.5 ± 15.0 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 366.9 ± 10.4 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 310.9 ± 19.5 | — | 685.4 | — |
| `circeStrictFull` | `-` | 366.9 ± 17.4 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.2 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 733.9 ± 13.0 | — | 2,637.4 | — |
| `jsoniterDefaultsFull` | `-` | 1,164.4 ± 7.4 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 322.2 ± 4.1 | — | 704.0 | — |
| `jsoniterStrictFull` | `-` | 1,167.5 ± 14.2 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 466.2 ± 9.0 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 703.6 ± 11.9 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 191.9 ± 2.8 | — | 832.0 | — |
| `decode_native` | `-` | 19.4 ± 0.5 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 189.2 ± 2.2 | — | 832.0 | — |
| `encode_bridged` | `-` | 245.0 ± 1.9 | — | 1,224.0 | — |
| `encode_native` | `-` | 13.0 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 246.6 ± 9.8 | — | 1,224.0 | — |
| `fieldGet_bridged` | `-` | 104.5 ± 1.0 | — | 437.3 | — |
| `fieldGet_native` | `-` | 103.8 ± 0.9 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 401.6 ± 5.8 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 168.5 ± 6.2 | — | 600.0 | — |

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
| `foldMapDerivedHeld` | `-` | 22.1 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.1 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.9 ± 0.5 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 27.1 ± 0.3 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.1 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.1 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.3 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.4 ± 0.2 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 15.0 ± 0.3 | — | 56.0 | — |
| `modifyFDirect` | `-` | 8.0 ± 0.0 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 117.9 ± 0.6 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 121.4 ± 0.8 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 120.6 ± 2.6 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 126.5 ± 6.8 | — | 472.0 | — |
| `modifyFExt` | `-` | 15.4 ± 0.9 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.3 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 29.8 ± 0.2 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 30.0 ± 0.1 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 24.9 ± 0.9 | — | 160.0 | — |
| `GetterRead` | `-` | 13.4 ± 0.2 | — | 48.0 | — |
| `Patch` | `-` | 6.4 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 15.9 ± 0.3 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 21.3 ± 0.4 | — | 160.0 | — |
| `TransformFocus` | `-` | 833.9 ± 13.7 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,129.1 ± 13.7 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 897.7 ± 7.9 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.3 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 22.8 ± 0.3 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 23.2 ± 0.5 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 36.2 ± 0.2 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.5 ± 0.3 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.6 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.4 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.9 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 19.3 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 807.9 ± 2.6 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 995.9 ± 61.2 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,371.9 ± 32.8 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 4.4 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.7 ± 0.4 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.4 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 18.8 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.2 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.2 ± 0.1 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 412.3 ± 2.5 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 388.8 ± 2.8 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 266.9 ± 2.5 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.7 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 18.5 ± 0.3 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 5.6 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 533.3 ± 23.0 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 542.3 ± 12.5 | — | 744.0 | — |
| `encode_hand` | `-` | 141.1 ± 0.7 | — | 768.0 | — |
| `encode_positional` | `-` | 6,316.8 ± 82.0 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 7,768.4 ± 70.4 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 5.7 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 21.5 ± 0.1 | — | 184.0 | — |
| `buildLens6` | `-` | 38.6 ± 0.2 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 25.9 ± 0.2 | — | 240.0 | — |
| `condHand` | `-` | 1,076.3 ± 13.1 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,110.0 ± 29.9 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,123.3 ± 22.2 | — | 2,824.0 | — |
| `condOptHand` | `-` | 4.6 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 8.6 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 9.7 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 1,067.0 ± 25.8 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,094.1 ± 11.0 | — | 2,800.0 | — |
| `kitFusedModify` | `-` | 23.3 ± 1.0 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.6 ± 1.9 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.5 ± 0.1 | — | 16.0 | — |
| `kitHandModify` | `-` | 17.9 ± 0.3 | — | 112.0 | — |
| `reuseLeaf` | `-` | 4.7 ± 2.9 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.5 ± 0.2 | — | 40.0 | — |
| `reuseLens3` | `-` | 45.4 ± 0.2 | — | 72.0 | — |
| `reuseLens6` | `-` | 125.2 ± 1.5 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 45.2 ± 0.2 | — | 136.0 | — |

## CopyBuilderBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `copyNested` | `-` | 6.0 ± 0.0 | — | 72.0 | — |
| `copyThreeFields` | `-` | 2.6 ± 0.0 | — | 32.0 | — |
| `copyTwoFields` | `-` | 2.7 ± 0.0 | — | 32.0 | — |
| `editEach` | `-` | 31.3 ± 0.2 | — | 168.0 | — |
| `editNested` | `-` | 8.1 ± 0.0 | — | 72.0 | — |
| `editPick` | `-` | 4.2 ± 0.1 | — | 48.0 | — |
| `editThreeFields` | `-` | 2.6 ± 0.0 | — | 32.0 | — |
| `editTwoFields` | `-` | 2.8 ± 0.0 | — | 32.0 | — |
| `editWhen` | `-` | 7.9 ± 0.1 | — | 48.0 | — |
| `fullLensThreeFields` | `-` | 4.0 ± 0.1 | — | 32.0 | — |
| `handEach` | `-` | 30.6 ± 0.3 | — | 168.0 | — |
| `handPick` | `-` | 4.2 ± 0.2 | — | 48.0 | — |
| `handWhen` | `-` | 4.7 ± 0.1 | — | 48.0 | — |
| `multiLensTwoFields` | `-` | 3.7 ± 0.0 | — | 32.0 | — |
| `outerMultiLens` | `-` | 6.3 ± 0.0 | — | 72.0 | — |
| `twoLenses` | `-` | 39.6 ± 6.2 | — | 224.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,236.9 ± 10.8 | 1,242.6 ± 14.0 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 156.9 ± 0.6 | 156.8 ± 0.9 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 21.5 ± 0.1 | 21.0 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,171.0 ± 32.4 | 2,138.7 ± 21.4 | 12,312.4 | 12,312.3 |
| `FoldPrices` | `size=64` | 156.2 ± 1.9 | 155.9 ± 1.3 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 25.5 ± 0.1 | 26.2 ± 0.1 | 216.0 | 216.0 |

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
| `rawLensModify` | `-` | 2.3 ± 0.1 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 2.9 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.2 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 16.3 ± 0.1 | 8.5 ± 0.5 | 0.0 | 0.0 |
| `Get_6` | `-` | 37.3 ± 0.2 | 27.4 ± 1.7 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 357,337.5 ± 7,080.1 | — | 1,263,479.9 | — |
| `Eval` | `size=small` | 6,435.0 ± 81.3 | — | 24,082.7 | — |
| `StateTEither` | `size=large` | 457,276.4 ± 11,159.9 | — | 2,005,147.1 | — |
| `StateTEither` | `size=small` | 8,240.6 ± 94.7 | — | 36,352.1 | — |
| `StateTEitherPerCall` | `size=large` | 460,192.3 ± 3,865.3 | — | 2,004,070.3 | — |
| `StateTEitherPerCall` | `size=small` | 8,748.0 ± 609.7 | — | 37,474.7 | — |
| `StateTEitherTEval` | `size=large` | 843,381.0 ± 18,750.2 | — | 3,328,414.6 | — |
| `StateTEitherTEval` | `size=small` | 16,429.8 ± 342.6 | — | 66,544.1 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 839,017.4 ± 17,654.5 | — | 3,329,208.5 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 16,713.5 ± 86.2 | — | 67,120.1 | — |
| `handWritten` | `size=large` | 144,234.9 ± 3,539.5 | — | 710,958.3 | — |
| `handWritten` | `size=small` | 2,532.7 ± 36.7 | — | 13,664.0 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.5 ± 0.0 | 3.6 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 3.0 ± 0.0 | 3.1 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 419,319.6 ± 9,028.4 | — | 1,066,776.2 | — |
| `cModifyId` | `size=64` | 51,540.2 ± 670.7 | — | 136,293.4 | — |
| `cModifyId` | `size=8` | 8,686.6 ± 338.0 | — | 20,952.1 | — |
| `cReadId` | `size=512` | 209,168.9 ± 3,638.6 | — | 797,979.5 | — |
| `cReadId` | `size=64` | 25,735.2 ± 249.2 | — | 101,336.7 | — |
| `cReadId` | `size=8` | 4,111.7 ± 48.5 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 217,694.0 ± 9,956.9 | — | 797,981.9 | — |
| `cReadStreet` | `size=64` | 25,488.3 ± 508.8 | — | 101,336.7 | — |
| `cReadStreet` | `size=8` | 4,152.7 ± 62.2 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 445,101.7 ± 55,157.8 | — | 1,066,720.8 | — |
| `cReplaceId` | `size=64` | 52,447.1 ± 902.8 | — | 136,246.2 | — |
| `cReplaceId` | `size=8` | 8,536.9 ± 122.3 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 359,794.6 ± 5,417.9 | — | 1,295,058.6 | — |
| `cSumPrices` | `size=64` | 43,494.7 ± 731.2 | — | 161,959.1 | — |
| `cSumPrices` | `size=8` | 6,631.5 ± 109.0 | — | 23,696.1 | — |
| `jMiss` | `size=512` | 174.8 ± 4.3 | — | 0.0 | — |
| `jMiss` | `size=64` | 177.8 ± 1.9 | — | 0.0 | — |
| `jMiss` | `size=8` | 172.1 ± 3.8 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 181.7 ± 7.4 | — | 0.1 | — |
| `jMissStrict` | `size=64` | 182.0 ± 10.3 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 182.7 ± 8.0 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 178.5 ± 2.7 | — | 0.1 | — |
| `jModifyAbsentLenient` | `size=64` | 176.8 ± 3.6 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 181.7 ± 7.7 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 179.6 ± 8.4 | — | 0.1 | — |
| `jModifyAbsentStrict` | `size=64` | 185.1 ± 7.5 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 177.7 ± 2.0 | — | 0.0 | — |
| `jModifyId` | `size=512` | 3,799.1 ± 15.2 | — | 41,921.1 | — |
| `jModifyId` | `size=64` | 489.6 ± 5.4 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 116.5 ± 4.7 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 46.9 ± 0.6 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 46.3 ± 0.7 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 46.7 ± 0.9 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 118,111.2 ± 705.1 | — | 132,132.8 | — |
| `jModifyPrices` | `size=64` | 15,358.2 ± 304.3 | — | 16,680.4 | — |
| `jModifyPrices` | `size=8` | 1,985.8 ± 16.1 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 37.6 ± 0.5 | — | 48.0 | — |
| `jReadId` | `size=64` | 37.3 ± 0.4 | — | 48.0 | — |
| `jReadId` | `size=8` | 37.7 ± 0.6 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 200.3 ± 3.9 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 199.2 ± 3.5 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 197.8 ± 1.8 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 3,813.5 ± 23.2 | — | 41,889.1 | — |
| `jReplaceId` | `size=64` | 484.2 ± 9.6 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 110.0 ± 1.5 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 80,939.1 ± 3,447.4 | — | 24,652.8 | — |
| `jSumAbsentStrict` | `size=64` | 10,518.6 ± 514.0 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,483.1 ± 87.3 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 85,874.1 ± 1,231.7 | — | 51,324.6 | — |
| `jSumPrices` | `size=64` | 11,305.3 ± 419.4 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,464.9 ± 26.3 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 86.4 ± 1.9 | — | 320.0 | — |
| `MapDrillModify` | `-` | 39.1 ± 0.3 | — | 216.0 | — |
| `MapGet` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 63.9 ± 0.6 | — | 216.0 | — |
| `handEnvUse` | `-` | 85.2 ± 0.5 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 34.0 ± 0.2 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 72.1 ± 17.9 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.1 ± 0.1 | 4.7 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 27.3 ± 0.5 | 29.9 ± 0.3 | 152.0 | 176.0 |
| `Replace` | `-` | 3.5 ± 0.0 | 3.4 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 14,263.3 ± 689.4 | — | 43,035.7 | — |
| `Fold_powerEach` | `size=256` | 3,174.1 ± 74.8 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 377.9 ± 3.8 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 85.4 ± 0.5 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 52,149.6 ± 2,382.6 | — | 331,135.8 | — |
| `Modify_multiFocus` | `size=256` | 11,247.0 ± 79.8 | — | 76,128.8 | — |
| `Modify_multiFocus` | `size=32` | 1,369.9 ± 20.4 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 228.1 ± 5.8 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 34,837.6 ± 759.2 | — | 115,177.0 | — |
| `Modify_powerEach` | `size=256` | 8,225.5 ± 40.7 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 931.8 ± 110.7 | — | 3,168.0 | — |
| `Modify_powerEach` | `size=4` | 195.0 ± 4.0 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,355.6 ± 80.3 | — | 65,578.2 | — |
| `naive_listMap` | `size=256` | 2,078.8 ± 22.5 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 251.2 ± 1.9 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 32.8 ± 0.2 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,122.2 ± 64.8 | — | 16,129.1 | — |
| `naive_sumQty` | `size=256` | 707.1 ± 42.6 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 58.4 ± 0.3 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 8.2 ± 0.2 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 32.4 ± 0.7 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 122.4 ± 0.9 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 8.7 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 30.5 ± 0.1 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 29.6 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 7.6 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 14.2 ± 0.1 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 157.4 ± 1.7 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.2 ± 0.2 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,124.9 ± 8.1 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,072.9 ± 22.1 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.6 ± 0.1 | — | 16.0 | — |
| `Modify_0` | `-` | 20.1 ± 0.2 | 21.7 ± 0.2 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 45.0 ± 0.4 | 70.5 ± 0.7 | 136.0 | 304.0 |
| `Modify_6` | `-` | 115.0 ± 8.6 | 123.5 ± 5.7 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 35.0 ± 0.4 | 13.6 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 14.9 ± 0.2 | 16.3 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 18.4 ± 0.4 | — | 64.0 | — |
| `Replace_0` | `-` | 4.5 ± 0.0 | 3.7 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 7.8 ± 0.1 | 7.3 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 8.4 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 16.8 ± 0.3 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 16.6 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 19.9 ± 5.4 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 42,957.7 ± 582.1 | — | 92,500.3 | — |
| `ModifyNames` | `size=64` | 3,731.7 ± 39.1 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 533.4 ± 17.8 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 35.5 ± 0.4 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 35.7 ± 0.6 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 36.9 ± 2.5 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 112.9 ± 1.8 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 114.2 ± 1.3 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 113.6 ± 1.6 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 19.0 ± 0.6 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.7 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.6 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 36.1 ± 1.7 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 36.9 ± 2.9 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 35.3 ± 0.6 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 103,425.6 ± 1,349.7 | — | 382,769.8 | — |
| `monocleModifyNames` | `size=64` | 8,728.2 ± 204.3 | — | 39,832.3 | — |
| `monocleModifyNames` | `size=8` | 1,418.3 ± 25.2 | — | 5,400.0 | — |
| `monocleModifyStreet` | `size=512` | 53,828.6 ± 5,360.2 | — | 169,083.3 | — |
| `monocleModifyStreet` | `size=64` | 7,438.2 ± 45.4 | — | 20,904.3 | — |
| `monocleModifyStreet` | `size=8` | 938.3 ± 10.2 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 36,822.5 ± 358.0 | — | 69,794.6 | — |
| `monocleReadStreet` | `size=64` | 4,692.4 ± 61.8 | — | 8,848.2 | — |
| `monocleReadStreet` | `size=8` | 486.3 ± 6.7 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 71,557.3 ± 898.6 | — | 226,300.4 | — |
| `naiveModifyNames` | `size=64` | 9,081.3 ± 107.1 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 1,110.6 ± 12.5 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 57,567.8 ± 755.8 | — | 169,063.0 | — |
| `naiveModifyStreet` | `size=64` | 7,483.1 ± 76.7 | — | 20,880.3 | — |
| `naiveModifyStreet` | `size=8` | 942.2 ± 11.8 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 36,514.1 ± 277.9 | — | 69,794.1 | — |
| `naiveReadStreet` | `size=64` | 4,686.0 ± 38.1 | — | 8,848.2 | — |
| `naiveReadStreet` | `size=8` | 482.0 ± 3.2 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 265,175.5 ± 7,327.3 | — | 626,502.0 | — |
| `Names` | `size=64` | 32,352.5 ± 1,110.0 | — | 78,765.9 | — |
| `Names` | `size=8` | 4,303.0 ± 44.1 | — | 10,784.2 | — |
| `Street` | `size=512` | 1,055.2 ± 17.0 | — | 2,721.5 | — |
| `Street` | `size=64` | 1,070.0 ± 10.6 | — | 2,720.2 | — |
| `Street` | `size=8` | 1,065.9 ± 11.6 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 1,009.7 ± 25.8 | — | 2,649.4 | — |
| `StreetCreate` | `size=64` | 1,027.4 ± 17.1 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 1,019.1 ± 37.8 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 80.6 ± 1.5 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 79.0 ± 0.8 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 75.1 ± 0.6 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 33.5 ± 0.7 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 33.9 ± 0.9 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 33.3 ± 0.7 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,034.3 ± 39.7 | — | 2,665.4 | — |
| `StreetPlace` | `size=64` | 1,038.8 ± 29.8 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 995.3 ± 11.6 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 31.8 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 32.2 ± 0.5 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 31.9 ± 0.3 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 35.0 ± 0.3 | — | 104.1 | — |
| `StreetStrictMiss` | `size=64` | 35.2 ± 0.6 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 34.8 ± 1.1 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 48.4 ± 0.6 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 46.9 ± 0.8 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 45.7 ± 0.5 | — | 232.0 | — |
| `SumPrices` | `size=512` | 9,600.2 ± 116.2 | — | 34,950.2 | — |
| `SumPrices` | `size=64` | 1,046.5 ± 9.1 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 132.3 ± 1.2 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,929.1 ± 70.5 | — | 20,616.8 | — |
| `SumPricesMiss` | `size=64` | 708.4 ± 7.7 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 103.6 ± 1.3 | — | 448.0 | — |
| `directNames` | `size=512` | 240,104.8 ± 12,918.6 | — | 601,816.4 | — |
| `directNames` | `size=64` | 30,240.3 ± 592.7 | — | 77,197.6 | — |
| `directNames` | `size=8` | 4,160.9 ± 100.0 | — | 10,688.2 | — |
| `directStreet` | `size=512` | 1,013.8 ± 8.8 | — | 2,681.4 | — |
| `directStreet` | `size=64` | 1,045.8 ± 15.0 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 1,077.7 ± 20.0 | — | 2,736.0 | — |
| `hcursorNames` | `size=512` | 243,302.0 ± 4,305.9 | — | 606,069.8 | — |
| `hcursorNames` | `size=64` | 30,802.5 ± 854.5 | — | 77,328.0 | — |
| `hcursorNames` | `size=8` | 4,244.5 ± 114.0 | — | 10,760.2 | — |
| `hcursorStreet` | `size=512` | 1,120.7 ± 13.3 | — | 3,020.2 | — |
| `hcursorStreet` | `size=64` | 1,111.2 ± 23.7 | — | 3,037.5 | — |
| `hcursorStreet` | `size=8` | 1,123.3 ± 41.8 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 236,030.7 ± 4,415.6 | — | 1,113,705.6 | — |
| `monocleNames` | `size=64` | 25,053.0 ± 210.9 | — | 131,705.1 | — |
| `monocleNames` | `size=8` | 3,765.0 ± 35.6 | — | 19,333.5 | — |
| `monocleStreet` | `size=512` | 189,392.3 ± 2,661.5 | — | 906,086.7 | — |
| `monocleStreet` | `size=64` | 22,518.1 ± 667.8 | — | 113,084.6 | — |
| `monocleStreet` | `size=8` | 3,306.0 ± 12.8 | — | 16,920.1 | — |
| `naiveNames` | `size=512` | 206,383.6 ± 6,415.9 | — | 963,347.5 | — |
| `naiveNames` | `size=64` | 23,718.2 ± 236.6 | — | 119,776.7 | — |
| `naiveNames` | `size=8` | 3,494.9 ± 44.4 | — | 17,690.8 | — |
| `naiveStreet` | `size=512` | 192,245.8 ± 6,633.9 | — | 911,903.0 | — |
| `naiveStreet` | `size=64` | 22,142.0 ± 491.8 | — | 112,735.1 | — |
| `naiveStreet` | `size=8` | 3,313.1 ± 28.6 | — | 16,912.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 4,007.2 ± 13.3 | — | 42,027.5 | — |
| `ModifyStreet` | `size=64` | 672.6 ± 5.8 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 322.7 ± 23.6 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 200.1 ± 4.0 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 196.7 ± 2.1 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 198.9 ± 4.2 | — | 128.0 | — |
| `SumPrices` | `size=512` | 85,218.2 ± 1,024.9 | — | 51,376.7 | — |
| `SumPrices` | `size=64` | 11,074.7 ± 228.9 | — | 6,537.3 | — |
| `SumPrices` | `size=8` | 1,508.0 ± 76.5 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 165,419.2 ± 2,037.6 | — | 333,558.2 | — |
| `monocleModifyStreet` | `size=64` | 19,985.3 ± 313.7 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,030.2 ± 31.5 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 94,629.9 ± 792.6 | — | 193,233.0 | — |
| `monocleReadStreet` | `size=64` | 11,871.0 ± 81.0 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,772.5 ± 13.8 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 424,220.2 ± 5,096.2 | — | 1,178,443.2 | — |
| `monocleSumPrices` | `size=64` | 16,002.7 ± 260.2 | — | 46,337.6 | — |
| `monocleSumPrices` | `size=8` | 2,393.6 ± 30.5 | — | 6,448.1 | — |
| `naiveModifyStreet` | `size=512` | 165,414.7 ± 2,005.5 | — | 333,502.2 | — |
| `naiveModifyStreet` | `size=64` | 19,768.5 ± 201.4 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,050.9 ± 36.3 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 95,147.1 ± 1,453.6 | — | 193,233.5 | — |
| `naiveReadStreet` | `size=64` | 11,852.4 ± 91.9 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,779.3 ± 24.6 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 99,775.7 ± 847.4 | — | 230,125.4 | — |
| `naiveSumPrices` | `size=64` | 12,453.6 ± 86.4 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,866.8 ± 22.2 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 36,365.6 ± 323.3 | — | 792.7 | — |
| `nativeReadStreet` | `size=64` | 5,161.2 ± 163.0 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 973.9 ± 7.0 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 75,166.5 ± 2,099.7 | — | 147,839.4 | — |
| `nativeSumPrices` | `size=64` | 9,501.9 ± 335.0 | — | 18,721.1 | — |
| `nativeSumPrices` | `size=8` | 1,377.9 ± 18.8 | — | 2,608.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,553.2 ± 17.5 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 290.1 ± 3.1 | — | 568.0 | — |
| `EachModify` | `size=8` | 47.1 ± 1.4 | — | 120.0 | — |
| `handMap` | `size=512` | 1,823.7 ± 6.2 | — | 8,248.0 | — |
| `handMap` | `size=64` | 200.8 ± 3.6 | — | 296.0 | — |
| `handMap` | `size=8` | 23.3 ± 0.3 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 110,075.8 ± 998.8 | — | 491,612.0 | — |
| `EverywhereVarName` | `n=512` | 14,939.5 ± 104.1 | — | 61,449.5 | — |
| `EverywhereVarName` | `n=64` | 1,679.3 ± 14.4 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 138,195.8 ± 1,219.7 | — | 568,100.6 | — |
| `EverywhereVarNameGeneric` | `n=512` | 20,443.6 ± 214.2 | — | 76,482.1 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,121.9 ± 24.6 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 96,616.3 ± 548.3 | — | 409,790.3 | — |
| `TransformCDeep` | `n=512` | 8,602.7 ± 123.0 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 1,014.8 ± 15.2 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 105,502.9 ± 3,539.9 | — | 458,780.8 | — |
| `TransformCExpr` | `n=512` | 12,633.8 ± 73.2 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,566.0 ± 16.9 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 96,970.2 ± 1,004.1 | — | 397,630.6 | — |
| `TransformDeep` | `n=512` | 7,915.4 ± 86.1 | — | 20,520.8 | — |
| `TransformDeep` | `n=64` | 714.3 ± 4.4 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 88,258.8 ± 1,175.3 | 166,376.1 ± 3,402.0 | 360,512.2 | 753,737.1 |
| `TransformExpr` | `n=512` | 11,439.5 ± 70.1 | 15,396.8 ± 256.6 | 45,057.2 | 69,585.6 |
| `TransformExpr` | `n=64` | 1,350.9 ± 8.1 | 2,498.5 ± 32.8 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 166,072.6 ± 3,344.8 | — | 801,176.9 | — |
| `TransformMDeep` | `n=512` | 18,442.0 ± 236.0 | — | 84,209.9 | — |
| `TransformMDeep` | `n=64` | 1,793.2 ± 17.5 | — | 7,202.7 | — |
| `TransformMExpr` | `n=4096` | 156,702.1 ± 1,741.1 | 173,852.5 ± 1,094.0 | 638,642.1 | 873,870.5 |
| `TransformMExpr` | `n=512` | 20,751.3 ± 197.9 | 23,633.1 ± 2,384.5 | 89,602.1 | 97,642.4 |
| `TransformMExpr` | `n=64` | 2,351.3 ± 19.9 | 3,067.7 ± 279.0 | 9,744.0 | 13,200.1 |
| `UniverseDeep` | `n=4096` | 87,824.9 ± 737.2 | — | 360,687.9 | — |
| `UniverseDeep` | `n=512` | 10,685.5 ± 77.8 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,702.6 ± 4.0 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 78,214.0 ± 2,331.4 | 2,821,725.2 ± 168,533.2 | 295,032.9 | 4,687,730.5 |
| `UniverseExpr` | `n=512` | 11,175.3 ± 134.2 | 205,300.3 ± 5,622.1 | 36,929.1 | 475,013.0 |
| `UniverseExpr` | `n=64` | 1,249.7 ± 6.6 | 18,377.3 ± 765.1 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 198,504.8 ± 1,475.3 | 3,127,515.5 ± 156,747.7 | 393,400.5 | 6,489,817.4 |
| `UniverseJson` | `n=512` | 22,970.4 ± 174.0 | 235,924.9 ± 2,308.0 | 49,194.4 | 699,920.1 |
| `UniverseJson` | `n=64` | 2,922.7 ± 38.5 | 22,784.1 ± 741.7 | 6,152.1 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 42,222.7 ± 235.8 | — | 163,886.7 | — |
| `visitorTransformDeep` | `n=512` | 4,892.9 ± 36.0 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 427.1 ± 6.6 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 64,345.0 ± 650.3 | — | 360,470.8 | — |
| `visitorTransformExpr` | `n=512` | 7,542.4 ± 59.7 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 978.4 ± 7.7 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 66,649.5 ± 10,455.9 | — | 338,693.8 | — |
| `visitorTransformMDeep` | `n=512` | 6,249.1 ± 52.2 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 577.2 ± 3.3 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 87,292.7 ± 750.1 | — | 447,863.5 | — |
| `visitorTransformMExpr` | `n=512` | 10,181.5 ± 78.5 | — | 50,489.0 | — |
| `visitorTransformMExpr` | `n=64` | 1,328.8 ± 11.6 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 54,225.8 ± 624.3 | — | 196,703.5 | — |
| `visitorUniverseDeep` | `n=512` | 6,468.3 ± 52.6 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 744.2 ± 2.3 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,667.1 ± 346.3 | — | 196,654.3 | — |
| `visitorUniverseExpr` | `n=512` | 6,530.9 ± 48.5 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 798.1 ± 3.1 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 102,544.2 ± 861.8 | — | 196,706.6 | — |
| `visitorUniverseJson` | `n=512` | 9,189.0 ± 57.3 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,348.8 ± 9.3 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.7 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.5 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 89.2 ± 5.2 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 14.9 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 401.4 ± 3.4 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.4 ± 0.1 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.0 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 20,093.5 ± 12,652.0 | — | 41,417.5 | — |
| `Modify_powerEach` | `size=16` | 258.2 ± 1.4 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,994.3 ± 20.3 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 123.6 ± 1.0 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 51,322.4 ± 1,943.1 | — | 164,371.6 | — |
| `Modify_powerEach` | `size=64` | 791.8 ± 8.6 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 60,103.8 ± 1,339.5 | — | 279,432.9 | — |
| `monocle_powerEach` | `size=16` | 599.0 ± 3.7 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 21,990.7 ± 1,006.3 | — | 107,331.5 | — |
| `monocle_powerEach` | `size=4` | 211.9 ± 5.6 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 181,609.0 ± 4,047.2 | — | 967,847.7 | — |
| `monocle_powerEach` | `size=64` | 2,154.7 ± 27.2 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 6,713.9 ± 42.0 | — | 28,731.1 | — |
| `naive_powerEach` | `size=16` | 101.0 ± 0.6 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,613.6 ± 11.7 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 25.1 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 26,848.7 ± 155.2 | — | 114,787.9 | — |
| `naive_powerEach` | `size=64` | 396.7 ± 3.1 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 73,192.6 ± 1,759.9 | — | 210,578.6 | — |
| `Modify_nested` | `size=16` | 1,444.9 ± 23.6 | — | 4,744.1 | — |
| `Modify_nested` | `size=256` | 17,654.7 ± 371.0 | — | 53,707.0 | — |
| `Modify_nested` | `size=4` | 684.8 ± 10.3 | — | 2,240.0 | — |
| `Modify_nested` | `size=64` | 4,653.6 ± 126.3 | — | 14,608.5 | — |
| `monocle_nested` | `size=1024` | 251,342.8 ± 3,101.6 | — | 1,118,857.6 | — |
| `monocle_nested` | `size=16` | 2,650.7 ± 11.3 | — | 15,696.1 | — |
| `monocle_nested` | `size=256` | 92,346.9 ± 582.6 | — | 430,208.8 | — |
| `monocle_nested` | `size=4` | 1,336.8 ± 74.0 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 9,064.3 ± 169.9 | — | 58,833.0 | — |
| `naive_nested` | `size=1024` | 21,789.6 ± 247.9 | — | 115,071.7 | — |
| `naive_nested` | `size=16` | 364.4 ± 3.9 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,247.5 ± 47.9 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 126.0 ± 2.0 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,325.5 ± 18.7 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,326.5 ± 8.2 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 23,448.0 ± 975.0 | — | 104,682.7 | — |
| `Modify_sparse` | `size=32` | 346.2 ± 3.6 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,711.0 ± 60.8 | — | 24,785.6 | — |
| `Modify_sparse` | `size=8` | 118.6 ± 0.7 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,859.4 ± 49.0 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 105,978.4 ± 985.0 | — | 523,146.3 | — |
| `monocle_sparse` | `size=32` | 1,073.9 ± 14.1 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 33,716.3 ± 357.8 | — | 166,686.1 | — |
| `monocle_sparse` | `size=8` | 350.3 ± 13.3 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 287.6 ± 2.6 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,976.6 ± 53.2 | — | 24,612.2 | — |
| `naive_sparse` | `size=32` | 74.2 ± 0.9 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,170.4 ± 10.0 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 25.0 ± 0.3 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 1.1 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.3 ± 0.0 | 2.4 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.3 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.3 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 19.4 ± 0.2 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 34.1 ± 0.5 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.6 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 10.9 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 86,250.4 ± 1,013.6 | — | 458,656.6 | — |
| `Cata` | `-` | 59,302.0 ± 317.9 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 35,855.9 ± 227.6 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 22,626.8 ± 159.3 | — | 0.2 | — |
| `DerivedPara` | `-` | 67,577.7 ± 2,588.2 | — | 361,408.5 | — |
| `FusedAna` | `-` | 20,531.7 ± 411.5 | — | 163,816.1 | — |
| `FusedCata` | `-` | 14,709.8 ± 91.2 | — | 0.1 | — |
| `FusedHylo` | `-` | 10,653.5 ± 113.1 | — | 0.1 | — |
| `Hylo` | `-` | 91,475.6 ± 1,125.4 | — | 295,848.6 | — |
| `TypedAna` | `-` | 64,987.7 ± 758.3 | — | 327,656.5 | — |
| `TypedAnaMEval` | `-` | 337,397.0 ± 4,360.7 | — | 820,522.4 | — |
| `TypedAnaMId` | `-` | 234,260.9 ± 3,043.7 | — | 328,785.7 | — |
| `TypedAnaMOption` | `-` | 236,734.4 ± 10,264.7 | — | 328,801.7 | — |
| `TypedApo` | `-` | 97,055.1 ± 543.1 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 611,709.3 ± 5,958.7 | — | 2,131,084.4 | — |
| `TypedApoMId` | `-` | 275,759.8 ± 3,701.9 | — | 590,897.9 | — |
| `TypedApoMOption` | `-` | 270,445.3 ± 4,272.4 | — | 590,913.9 | — |
| `TypedCata` | `-` | 54,805.1 ± 618.2 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 328,054.3 ± 7,564.9 | — | 625,130.3 | — |
| `TypedCataMId` | `-` | 232,812.2 ± 4,097.1 | — | 165,977.6 | — |
| `TypedCataMOption` | `-` | 261,771.6 ± 35,953.9 | — | 166,009.8 | — |
| `TypedElgot` | `-` | 56,003.4 ± 709.3 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 384,525.8 ± 4,738.3 | — | 919,794.7 | — |
| `TypedElgotMId` | `-` | 254,268.8 ± 10,208.5 | — | 231,497.8 | — |
| `TypedElgotMOption` | `-` | 258,753.5 ± 8,184.5 | — | 231,513.8 | — |
| `TypedFutu` | `-` | 97,810.5 ± 768.1 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 419,419.2 ± 100,936.0 | — | 951,579.0 | — |
| `TypedFutuMId` | `-` | 252,974.9 ± 4,888.1 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 258,871.7 ± 2,284.9 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 72,723.1 ± 533.3 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 523,221.8 ± 1,999.3 | — | 2,099,499.8 | — |
| `TypedHistoMId` | `-` | 265,081.3 ± 5,384.9 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 275,001.8 ± 4,559.2 | — | 460,873.9 | — |
| `TypedHylo` | `-` | 35,294.8 ± 427.2 | — | 98,284.1 | — |
| `TypedHyloMEval` | `-` | 439,348.3 ± 5,472.5 | — | 1,083,651.1 | — |
| `TypedHyloMId` | `-` | 289,698.3 ± 10,289.6 | — | 165,978.0 | — |
| `TypedHyloMOption` | `-` | 286,604.7 ± 2,411.8 | — | 165,994.0 | — |
| `TypedMutu` | `-` | 84,106.8 ± 893.0 | — | 362,440.6 | — |
| `TypedPara` | `-` | 75,671.0 ± 522.3 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 514,496.4 ± 3,155.5 | — | 2,001,219.7 | — |
| `TypedParaMId` | `-` | 251,216.7 ± 2,775.2 | — | 362,561.8 | — |
| `TypedParaMOption` | `-` | 255,249.0 ± 3,271.6 | — | 362,593.8 | — |
| `TypedZygo` | `-` | 105,573.3 ± 1,163.7 | — | 526,256.7 | — |
| `drosteAna` | `-` | 46,148.6 ± 510.2 | — | 327,632.3 | — |
| `drosteCata` | `-` | 37,957.2 ± 135.5 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 63,622.9 ± 1,075.8 | — | 328,640.5 | — |
| `handAna` | `-` | 20,573.7 ± 208.6 | — | 163,816.1 | — |
| `handCata` | `-` | 12,613.1 ± 127.2 | — | 0.1 | — |
| `handHylo` | `-` | 9,555.9 ± 94.9 | — | 0.1 | — |

## SchemesChainBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `hand` | `events=20000` | 117,609.7 ± 861.9 | — | 900,000.8 | — |
| `hand` | `events=500` | 2,612.9 ± 32.0 | — | 17,856.0 | — |
| `hyloFused` | `events=20000` | 87,327.6 ± 965.3 | — | 262,066.9 | — |
| `hyloFused` | `events=500` | 560.9 ± 3.8 | — | 0.0 | — |
| `hyloFusedValue` | `events=20000` | 162,060.1 ± 2,061.8 | — | 900,001.1 | — |
| `hyloFusedValue` | `events=500` | 3,228.5 ± 10.3 | — | 13,952.0 | — |
| `logAna` | `events=20000` | 151,307.1 ± 1,817.8 | — | 1,052,833.1 | — |
| `logAna` | `events=500` | 1,878.6 ± 14.3 | — | 11,000.0 | — |
| `logAnaHand` | `events=20000` | 48,606.2 ± 1,763.8 | — | 440,000.3 | — |
| `logAnaHand` | `events=500` | 1,187.3 ± 7.8 | — | 11,000.0 | — |
| `logCata` | `events=20000` | 120,372.1 ± 882.4 | — | 262,066.3 | — |
| `logCata` | `events=500` | 2,711.0 ± 39.9 | — | 0.0 | — |
| `logCataHand` | `events=20000` | 70,424.2 ± 2,382.5 | — | 262,048.5 | — |
| `logCataHand` | `events=500` | 1,312.6 ± 19.4 | — | 3,904.0 | — |
| `logHylo` | `events=20000` | 137,109.3 ± 465.9 | — | 612,833.0 | — |
| `logHylo` | `events=500` | 1,335.2 ± 124.8 | — | 0.0 | — |
| `logHyloHand` | `events=20000` | 26,141.2 ± 852.7 | — | 0.2 | — |
| `logHyloHand` | `events=500` | 666.9 ± 4.8 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 21,301.2 ± 166.1 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 108,934.6 ± 2,083.1 | — | 510,227.8 | — |
| `anaFusedValue` | `shape=balanced` | 40,577.3 ± 443.0 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 113,069.8 ± 605.0 | — | 538,882.9 | — |
| `anaGeneric` | `shape=balanced` | 44,059.0 ± 1,159.4 | — | 327,632.3 | — |
| `anaGeneric` | `shape=spine` | 137,017.4 ± 1,274.5 | — | 538,881.0 | — |
| `anaHand` | `shape=balanced` | 21,396.2 ± 370.7 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 26,311.3 ± 1,834.6 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 85,704.1 ± 48,916.5 | — | 327,656.6 | — |
| `anaHandBasis` | `shape=spine` | 186,935.3 ± 1,254.7 | — | 739,625.3 | — |
| `anaUntyped` | `shape=balanced` | 89,185.8 ± 1,030.4 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 124,117.3 ± 1,366.3 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 14,813.6 ± 125.1 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 81,644.4 ± 2,846.9 | — | 147,673.0 | — |
| `cataFusedValue` | `shape=balanced` | 22,630.4 ± 145.0 | — | 0.2 | — |
| `cataFusedValue` | `shape=spine` | 100,518.8 ± 1,427.9 | — | 155,861.4 | — |
| `cataGeneric` | `shape=balanced` | 41,612.8 ± 306.1 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 128,340.0 ± 1,309.5 | — | 375,040.9 | — |
| `cataHand` | `shape=balanced` | 12,703.3 ± 121.8 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 19,401.5 ± 114.3 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 53,172.6 ± 2,548.5 | — | 164,848.4 | — |
| `cataHandBasis` | `shape=spine` | 173,086.9 ± 4,259.1 | — | 575,801.2 | — |
| `cataUntyped` | `shape=balanced` | 59,461.8 ± 804.9 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 110,747.6 ± 954.3 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 12,390.4 ± 279.3 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 99,839.1 ± 767.4 | — | 346,378.1 | — |
| `hyloFusedValue` | `shape=balanced` | 40,787.5 ± 605.9 | — | 98,286.2 | — |
| `hyloFusedValue` | `shape=spine` | 124,688.6 ± 6,199.4 | — | 375,025.0 | — |
| `hyloGeneric` | `shape=balanced` | 62,664.6 ± 742.5 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 159,481.3 ± 1,845.5 | — | 536,841.1 | — |
| `hyloHand` | `shape=balanced` | 11,091.6 ± 235.4 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 12,479.0 ± 43.4 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 94,741.9 ± 1,046.1 | — | 295,848.7 | — |
| `hyloUntyped` | `shape=spine` | 142,425.7 ± 1,695.6 | — | 741,729.0 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.4 ± 0.0 | 2.4 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 11.2 ± 0.1 | 28.1 ± 0.4 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.6 ± 0.1 | 66.6 ± 3.2 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.2 ± 0.0 | 3.3 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,016.9 ± 101.3 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 529.0 ± 2.8 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 54.1 ± 4.3 | — | 392.0 | — |
| `FoldPrices` | `size=512` | 1,881.4 ± 37.1 | 31,308.0 ± 345.8 | 12,312.3 | 162,565.0 |
| `FoldPrices` | `size=64` | 155.6 ± 2.1 | 2,065.1 ± 12.6 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 25.5 ± 0.1 | 322.9 ± 6.9 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,326.4 ± 351.6 | 35,626.7 ± 6,681.5 | 36,897.2 | 176,891.4 |
| `Modify` | `size=64` | 848.7 ± 12.3 | 1,799.1 ± 12.3 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 95.2 ± 0.9 | 287.8 ± 6.8 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 10.9 ± 0.4 | — | 0.0 | — |
| `DrillModify` | `-` | 92.3 ± 1.0 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.2 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 63.5 ± 0.4 | — | 400.0 | — |
| `handDrillGet` | `-` | 14.0 ± 0.4 | — | 120.0 | — |
| `handDrillModify` | `-` | 89.4 ± 1.4 | — | 592.0 | — |
| `handServiceGet` | `-` | 13.8 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 74.4 ± 0.5 | — | 520.0 | — |

