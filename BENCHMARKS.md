# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `fb9edaf7d6f1cd355f3f22d1781754ba17487076` · date: `2026-12-16` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.2 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 14.6 ± 0.2 | 10.0 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 28.8 ± 0.2 | 23.7 ± 0.7 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 157.7 ± 1.6 | — | 714.7 | — |
| `ModifyCountry` | `-` | 313.1 ± 10.9 | — | 925.3 | — |
| `ModifyPartner` | `-` | 396.4 ± 10.4 | — | 984.0 | — |
| `ReadCountry` | `-` | 177.2 ± 3.6 | — | 520.0 | — |
| `ReadPartner` | `-` | 211.8 ± 5.1 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 312.5 ± 4.6 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,592.9 ± 24.1 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,894.0 ± 26.0 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 4,829.8 ± 47.3 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,631.9 ± 31.4 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 2,027.8 ± 21.1 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 939.0 ± 9.9 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 615.1 ± 20.7 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 406.2 ± 6.5 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 426.0 ± 5.8 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,306.4 ± 18.4 | — | 3,685.3 | — |
| `freshDecodeRecord` | `-` | 1,273.5 ± 11.0 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 3.6 ± 0.1 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 54.3 ± 0.5 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 604.4 ± 4.7 | — | 568.0 | — |
| `handwritten_stream` | `-` | 158.2 ± 1.0 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 629.2 ± 11.0 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,896.0 ± 37.2 | — | 4,664.0 | — |
| `ClickToJson` | `-` | 2,054.7 ± 13.3 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 858.7 ± 17.0 | — | 2,029.3 | — |
| `WideToJson` | `-` | 648.4 ± 8.4 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,345.1 ± 6.8 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,605.2 ± 20.3 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 948.0 ± 9.1 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,788.4 ± 22.3 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 367.5 ± 25.2 | — | 1,202.7 | — |
| `circeDefaultsSparse` | `-` | 328.3 ± 21.6 | — | 789.4 | — |
| `circeStrictFull` | `-` | 366.0 ± 6.5 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.2 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 708.8 ± 12.1 | — | 2,512.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,178.0 ± 16.9 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 313.9 ± 7.6 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 1,182.9 ± 11.8 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 477.2 ± 7.1 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 709.6 ± 26.5 | — | 984.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 193.5 ± 3.0 | — | 832.0 | — |
| `decode_native` | `-` | 19.3 ± 0.8 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 187.7 ± 1.4 | — | 832.0 | — |
| `encode_bridged` | `-` | 253.9 ± 4.3 | — | 1,256.0 | — |
| `encode_native` | `-` | 12.6 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 251.0 ± 12.0 | — | 1,240.0 | — |
| `fieldGet_bridged` | `-` | 102.7 ± 1.1 | — | 432.0 | — |
| `fieldGet_native` | `-` | 102.0 ± 1.7 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 394.5 ± 13.9 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 171.9 ± 7.8 | — | 608.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.7 ± 0.2 | — | 72.0 | — |
| `FirstModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.2 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 22.1 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.1 ± 0.0 | — | 0.0 | — |
| `foldMapDirect` | `-` | 21.4 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.7 ± 0.2 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.8 ± 0.3 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 27.1 ± 0.3 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.2 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.7 ± 0.1 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.1 ± 0.1 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.3 ± 0.0 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.7 ± 0.5 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 14.8 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 8.0 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 119.2 ± 1.3 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 124.4 ± 2.5 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 119.4 ± 2.3 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 128.6 ± 5.0 | — | 472.0 | — |
| `modifyFExt` | `-` | 14.8 ± 0.1 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.4 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 30.1 ± 0.2 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 30.0 ± 0.1 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 24.5 ± 0.2 | — | 160.0 | — |
| `GetterRead` | `-` | 13.5 ± 0.1 | — | 48.0 | — |
| `Patch` | `-` | 6.4 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.1 ± 0.1 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 21.2 ± 0.2 | — | 160.0 | — |
| `TransformFocus` | `-` | 840.0 ± 15.0 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,139.3 ± 6.0 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 914.3 ± 15.0 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.4 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 22.8 ± 0.3 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 22.9 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 36.3 ± 0.2 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.8 ± 0.3 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.7 ± 0.2 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.6 ± 0.1 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 14.0 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 19.3 ± 0.1 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 813.9 ± 7.9 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 967.3 ± 14.1 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,426.0 ± 128.0 | — | 10,578.7 | — |
| `chimneyTransformFocusWrite` | `-` | 4.7 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.7 ± 0.2 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.6 ± 0.2 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 18.9 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.2 ± 0.2 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.3 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 414.9 ± 6.8 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 410.0 ± 3.7 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 282.2 ± 2.4 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.8 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 18.4 ± 0.1 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 6.0 ± 0.1 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 524.2 ± 10.4 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 530.9 ± 7.1 | — | 744.0 | — |
| `encode_hand` | `-` | 142.2 ± 2.0 | — | 768.0 | — |
| `encode_positional` | `-` | 6,372.9 ± 53.6 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 7,817.3 ± 54.5 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 6.2 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 21.5 ± 0.2 | — | 184.0 | — |
| `buildLens6` | `-` | 38.6 ± 0.2 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 25.7 ± 0.1 | — | 240.0 | — |
| `condHand` | `-` | 1,073.9 ± 33.9 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,125.5 ± 40.3 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,124.5 ± 20.7 | — | 2,824.0 | — |
| `condOptHand` | `-` | 4.7 ± 0.1 | — | 40.0 | — |
| `condOptImplied` | `-` | 8.6 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 9.7 ± 0.0 | — | 40.0 | — |
| `condPrism` | `-` | 1,053.2 ± 22.7 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,165.7 ± 63.1 | — | 2,800.0 | — |
| `kitFusedModify` | `-` | 22.6 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.0 ± 0.3 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 20.5 ± 3.8 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.4 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 45.6 ± 0.5 | — | 72.0 | — |
| `reuseLens6` | `-` | 124.3 ± 0.7 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 45.1 ± 0.3 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,240.7 ± 11.8 | 1,260.0 ± 17.7 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 157.3 ± 1.3 | 167.4 ± 14.8 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 21.5 ± 0.1 | 21.0 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,143.2 ± 66.2 | 2,138.8 ± 32.8 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 166.4 ± 5.2 | 158.6 ± 2.7 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 25.6 ± 0.1 | 26.3 ± 0.2 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 3.6 ± 0.1 | — | 24.0 | — |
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
| `rawPrismModifyHit` | `-` | 2.3 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 16.3 ± 0.1 | 8.4 ± 0.5 | 0.0 | 0.0 |
| `Get_6` | `-` | 28.8 ± 0.3 | 28.6 ± 0.5 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.5 ± 0.0 | 3.7 ± 0.1 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 3.1 ± 0.1 | 3.2 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 406,313.8 ± 6,096.2 | — | 1,066,762.3 | — |
| `cModifyId` | `size=64` | 52,300.1 ± 1,101.4 | — | 136,293.6 | — |
| `cModifyId` | `size=8` | 8,718.1 ± 295.8 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 207,293.6 ± 3,113.1 | — | 797,978.9 | — |
| `cReadId` | `size=64` | 25,739.7 ± 284.1 | — | 101,336.7 | — |
| `cReadId` | `size=8` | 4,013.3 ± 66.1 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 208,634.1 ± 7,938.2 | — | 797,979.3 | — |
| `cReadStreet` | `size=64` | 25,864.0 ± 341.8 | — | 101,336.7 | — |
| `cReadStreet` | `size=8` | 4,172.2 ± 121.2 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 414,506.0 ± 12,934.2 | — | 1,066,700.8 | — |
| `cReplaceId` | `size=64` | 52,301.7 ± 793.7 | — | 136,246.3 | — |
| `cReplaceId` | `size=8` | 8,720.9 ± 215.0 | — | 20,656.1 | — |
| `cSumPrices` | `size=512` | 347,718.4 ± 10,680.7 | — | 1,242,828.4 | — |
| `cSumPrices` | `size=64` | 42,181.3 ± 517.3 | — | 157,388.8 | — |
| `cSumPrices` | `size=8` | 6,436.9 ± 109.2 | — | 22,864.1 | — |
| `jMiss` | `size=512` | 173.4 ± 4.1 | — | 0.0 | — |
| `jMiss` | `size=64` | 177.7 ± 10.0 | — | 0.0 | — |
| `jMiss` | `size=8` | 182.3 ± 5.1 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 180.2 ± 8.9 | — | 0.1 | — |
| `jMissStrict` | `size=64` | 186.8 ± 5.0 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 183.4 ± 8.6 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 188.0 ± 7.6 | — | 0.1 | — |
| `jModifyAbsentLenient` | `size=64` | 178.7 ± 2.5 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 178.5 ± 1.3 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 176.8 ± 1.6 | — | 0.1 | — |
| `jModifyAbsentStrict` | `size=64` | 180.6 ± 6.7 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 187.4 ± 5.0 | — | 0.0 | — |
| `jModifyId` | `size=512` | 3,882.5 ± 42.1 | — | 41,921.1 | — |
| `jModifyId` | `size=64` | 494.4 ± 4.2 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 114.6 ± 1.7 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 46.9 ± 1.3 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 48.8 ± 2.2 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 46.8 ± 0.4 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 119,393.7 ± 1,655.5 | — | 132,130.7 | — |
| `jModifyPrices` | `size=64` | 15,248.6 ± 525.8 | — | 16,664.4 | — |
| `jModifyPrices` | `size=8` | 1,992.2 ± 21.5 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 37.8 ± 0.4 | — | 48.0 | — |
| `jReadId` | `size=64` | 37.8 ± 0.6 | — | 48.0 | — |
| `jReadId` | `size=8` | 37.8 ± 0.7 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 205.8 ± 9.7 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 195.7 ± 1.6 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 201.5 ± 7.4 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 4,080.3 ± 324.4 | — | 41,889.2 | — |
| `jReplaceId` | `size=64` | 475.2 ± 8.0 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 111.0 ± 2.5 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 81,330.1 ± 3,251.6 | — | 24,652.7 | — |
| `jSumAbsentStrict` | `size=64` | 10,429.0 ± 419.8 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,445.0 ± 48.7 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 86,837.0 ± 2,855.6 | — | 51,324.4 | — |
| `jSumPrices` | `size=64` | 11,406.2 ± 481.9 | — | 6,536.2 | — |
| `jSumPrices` | `size=8` | 1,466.5 ± 26.6 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 89.2 ± 4.5 | — | 320.0 | — |
| `MapDrillModify` | `-` | 39.1 ± 0.3 | — | 216.0 | — |
| `MapGet` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 64.6 ± 0.9 | — | 216.0 | — |
| `handEnvUse` | `-` | 85.5 ± 0.8 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 34.5 ± 0.9 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 61.0 ± 0.4 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.1 ± 0.1 | 4.7 ± 0.1 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 27.2 ± 0.3 | 29.6 ± 0.3 | 152.0 | 176.0 |
| `Replace` | `-` | 3.4 ± 0.1 | 3.4 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 14,503.1 ± 651.6 | — | 43,035.8 | — |
| `Fold_powerEach` | `size=256` | 3,179.8 ± 63.4 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 379.2 ± 3.5 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 84.4 ± 0.5 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 53,326.6 ± 1,118.1 | — | 331,154.5 | — |
| `Modify_multiFocus` | `size=256` | 11,667.0 ± 573.9 | — | 76,134.1 | — |
| `Modify_multiFocus` | `size=32` | 1,415.3 ± 83.6 | — | 8,621.4 | — |
| `Modify_multiFocus` | `size=4` | 223.7 ± 6.1 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 35,193.1 ± 1,662.4 | — | 115,177.1 | — |
| `Modify_powerEach` | `size=256` | 8,262.9 ± 119.3 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 1,023.9 ± 10.8 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 191.0 ± 1.9 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,414.2 ± 94.7 | — | 65,578.2 | — |
| `naive_listMap` | `size=256` | 2,079.0 ± 29.4 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 250.0 ± 1.8 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 33.0 ± 0.3 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,104.8 ± 93.3 | — | 16,129.1 | — |
| `naive_sumQty` | `size=256` | 709.6 ± 39.0 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 58.2 ± 0.4 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 8.3 ± 0.3 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 33.0 ± 0.5 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 124.7 ± 1.7 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 8.8 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 30.5 ± 0.2 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 29.5 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 7.7 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 14.6 ± 0.4 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 157.0 ± 0.6 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.5 ± 0.6 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,129.2 ± 39.1 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,067.5 ± 11.6 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.6 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 20.1 ± 0.2 | 21.5 ± 0.1 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 45.0 ± 0.3 | 72.0 ± 0.8 | 136.0 | 304.0 |
| `Modify_6` | `-` | 111.1 ± 1.3 | 124.2 ± 6.9 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 34.5 ± 0.4 | 13.5 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 15.2 ± 0.1 | 16.5 ± 0.3 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 18.4 ± 0.3 | — | 64.0 | — |
| `Replace_0` | `-` | 4.6 ± 0.1 | 3.7 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 7.8 ± 0.1 | 7.3 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 8.5 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 16.5 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 16.5 ± 0.2 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 16.5 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 29,486.0 ± 311.8 | — | 92,474.7 | — |
| `ModifyNames` | `size=64` | 3,894.0 ± 166.6 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 534.0 ± 16.0 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 34.3 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 34.4 ± 0.6 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 35.0 ± 1.2 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 113.0 ± 1.2 | — | 320.0 | — |
| `ModifyStreet` | `size=64` | 112.6 ± 1.0 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 112.8 ± 2.0 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.6 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.5 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 20.0 ± 2.1 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 34.9 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 34.8 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 34.7 ± 0.2 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 91,238.8 ± 803.3 | — | 382,775.0 | — |
| `monocleModifyNames` | `size=64` | 8,881.1 ± 93.9 | — | 39,832.3 | — |
| `monocleModifyNames` | `size=8` | 1,438.3 ± 12.3 | — | 5,410.7 | — |
| `monocleModifyStreet` | `size=512` | 45,942.7 ± 489.3 | — | 169,079.7 | — |
| `monocleModifyStreet` | `size=64` | 6,306.8 ± 557.3 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 920.7 ± 22.9 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 25,279.6 ± 438.8 | — | 69,783.5 | — |
| `monocleReadStreet` | `size=64` | 3,228.5 ± 28.3 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 480.3 ± 3.1 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 59,451.6 ± 368.2 | — | 226,296.1 | — |
| `naiveModifyNames` | `size=64` | 7,584.8 ± 39.4 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 1,102.9 ± 6.6 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 45,976.2 ± 613.5 | — | 169,056.9 | — |
| `naiveModifyStreet` | `size=64` | 5,950.2 ± 40.0 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 917.1 ± 13.1 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 24,984.5 ± 392.9 | — | 69,783.6 | — |
| `naiveReadStreet` | `size=64` | 3,194.7 ± 35.0 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 479.7 ± 5.8 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 253,598.5 ± 3,425.3 | — | 622,384.2 | — |
| `Names` | `size=64` | 32,256.2 ± 716.0 | — | 78,246.0 | — |
| `Names` | `size=8` | 4,349.3 ± 76.1 | — | 10,856.2 | — |
| `Street` | `size=512` | 1,073.9 ± 14.7 | — | 2,721.5 | — |
| `Street` | `size=64` | 1,058.4 ± 33.1 | — | 2,720.2 | — |
| `Street` | `size=8` | 1,055.6 ± 10.1 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 1,118.0 ± 93.4 | — | 2,673.6 | — |
| `StreetCreate` | `size=64` | 1,018.5 ± 31.3 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 998.8 ± 19.6 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 81.0 ± 0.9 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 82.8 ± 5.1 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 75.8 ± 1.1 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 33.3 ± 0.3 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 33.2 ± 0.3 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 33.1 ± 0.5 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,026.1 ± 18.5 | — | 2,689.4 | — |
| `StreetPlace` | `size=64` | 1,034.5 ± 15.0 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 1,040.5 ± 11.4 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 32.3 ± 0.6 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 32.1 ± 0.5 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 31.8 ± 0.2 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 35.1 ± 0.4 | — | 104.1 | — |
| `StreetStrictMiss` | `size=64` | 35.1 ± 0.3 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 35.8 ± 0.3 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 48.5 ± 0.3 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 46.7 ± 0.6 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 45.6 ± 0.4 | — | 232.0 | — |
| `SumPrices` | `size=512` | 9,573.9 ± 113.2 | — | 34,958.2 | — |
| `SumPrices` | `size=64` | 1,052.3 ± 23.7 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 135.4 ± 5.1 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,964.1 ± 44.2 | — | 20,616.9 | — |
| `SumPricesMiss` | `size=64` | 712.9 ± 7.6 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 102.8 ± 0.7 | — | 448.0 | — |
| `directNames` | `size=512` | 250,832.6 ± 8,096.4 | — | 601,834.2 | — |
| `directNames` | `size=64` | 30,725.7 ± 870.6 | — | 76,158.0 | — |
| `directNames` | `size=8` | 4,254.9 ± 86.6 | — | 10,616.2 | — |
| `directStreet` | `size=512` | 1,041.0 ± 12.0 | — | 2,729.4 | — |
| `directStreet` | `size=64` | 1,060.6 ± 20.2 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 1,035.5 ± 13.9 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 243,525.3 ± 6,443.5 | — | 601,968.1 | — |
| `hcursorNames` | `size=64` | 31,663.7 ± 1,056.5 | — | 77,848.6 | — |
| `hcursorNames` | `size=8` | 4,209.7 ± 68.0 | — | 10,688.2 | — |
| `hcursorStreet` | `size=512` | 1,139.9 ± 37.0 | — | 3,033.6 | — |
| `hcursorStreet` | `size=64` | 1,117.6 ± 19.3 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 1,131.7 ± 17.7 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 226,340.7 ± 2,944.9 | — | 1,121,949.7 | — |
| `monocleNames` | `size=64` | 23,993.4 ± 333.6 | — | 132,423.1 | — |
| `monocleNames` | `size=8` | 3,681.5 ± 28.4 | — | 19,418.8 | — |
| `monocleStreet` | `size=512` | 182,538.5 ± 2,957.2 | — | 908,184.7 | — |
| `monocleStreet` | `size=64` | 21,277.4 ± 213.0 | — | 113,150.6 | — |
| `monocleStreet` | `size=8` | 3,213.5 ± 26.7 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 198,084.3 ± 2,730.1 | — | 965,437.7 | — |
| `naiveNames` | `size=64` | 23,095.2 ± 265.3 | — | 120,845.0 | — |
| `naiveNames` | `size=8` | 3,395.0 ± 25.4 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 184,847.7 ± 4,044.7 | — | 908,199.7 | — |
| `naiveStreet` | `size=64` | 21,159.8 ± 428.2 | — | 113,476.0 | — |
| `naiveStreet` | `size=8` | 3,274.0 ± 109.1 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 3,997.5 ± 54.6 | — | 42,027.6 | — |
| `ModifyStreet` | `size=64` | 674.9 ± 14.8 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 305.8 ± 3.5 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 200.5 ± 5.6 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 208.2 ± 10.3 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 196.5 ± 3.2 | — | 128.0 | — |
| `SumPrices` | `size=512` | 86,546.9 ± 1,543.2 | — | 51,377.5 | — |
| `SumPrices` | `size=64` | 10,934.6 ± 221.3 | — | 6,537.1 | — |
| `SumPrices` | `size=8` | 1,546.2 ± 76.6 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 164,887.6 ± 1,825.1 | — | 333,501.8 | — |
| `monocleModifyStreet` | `size=64` | 19,877.3 ± 279.6 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,034.9 ± 25.6 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 95,955.0 ± 1,603.7 | — | 193,234.2 | — |
| `monocleReadStreet` | `size=64` | 11,898.1 ± 99.6 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,778.9 ± 29.5 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 425,476.2 ± 4,780.9 | — | 1,178,446.5 | — |
| `monocleSumPrices` | `size=64` | 15,753.5 ± 123.5 | — | 45,825.6 | — |
| `monocleSumPrices` | `size=8` | 2,370.6 ± 28.9 | — | 6,482.7 | — |
| `naiveModifyStreet` | `size=512` | 165,565.2 ± 2,329.3 | — | 333,489.0 | — |
| `naiveModifyStreet` | `size=64` | 19,853.3 ± 154.3 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,092.9 ± 105.3 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 95,585.9 ± 1,062.1 | — | 193,233.8 | — |
| `naiveReadStreet` | `size=64` | 12,185.3 ± 499.6 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,791.3 ± 32.2 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 100,156.4 ± 1,519.5 | — | 230,125.7 | — |
| `naiveSumPrices` | `size=64` | 12,624.7 ± 186.7 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,858.0 ± 16.1 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 36,562.7 ± 356.4 | — | 792.9 | — |
| `nativeReadStreet` | `size=64` | 5,165.1 ± 149.2 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 979.9 ± 9.1 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 73,808.2 ± 521.1 | — | 147,838.4 | — |
| `nativeSumPrices` | `size=64` | 9,352.4 ± 60.5 | — | 18,721.1 | — |
| `nativeSumPrices` | `size=8` | 1,381.4 ± 25.4 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,553.6 ± 11.4 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 288.1 ± 3.0 | — | 568.0 | — |
| `EachModify` | `size=8` | 46.3 ± 0.3 | — | 120.0 | — |
| `handMap` | `size=512` | 1,831.3 ± 8.0 | — | 8,248.0 | — |
| `handMap` | `size=64` | 201.5 ± 1.5 | — | 296.0 | — |
| `handMap` | `size=8` | 23.3 ± 0.3 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 109,481.6 ± 899.8 | — | 491,611.6 | — |
| `EverywhereVarName` | `n=512` | 14,914.5 ± 102.1 | — | 61,449.5 | — |
| `EverywhereVarName` | `n=64` | 1,698.4 ± 19.2 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 138,960.5 ± 1,691.1 | — | 568,101.1 | — |
| `EverywhereVarNameGeneric` | `n=512` | 20,560.7 ± 361.6 | — | 76,482.1 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,064.8 ± 78.9 | — | 8,336.0 | — |
| `TransformCDeep` | `n=4096` | 96,591.9 ± 578.3 | — | 409,790.3 | — |
| `TransformCDeep` | `n=512` | 8,599.9 ± 123.0 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 1,016.9 ± 9.0 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 104,759.8 ± 1,095.1 | — | 458,780.3 | — |
| `TransformCExpr` | `n=512` | 12,760.3 ± 115.8 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,584.4 ± 20.6 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 97,202.2 ± 508.5 | — | 397,630.7 | — |
| `TransformDeep` | `n=512` | 7,791.5 ± 140.5 | — | 20,520.8 | — |
| `TransformDeep` | `n=64` | 715.8 ± 3.5 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 88,306.5 ± 833.4 | 163,074.4 ± 763.9 | 360,512.3 | 753,734.7 |
| `TransformExpr` | `n=512` | 11,451.5 ± 74.3 | 15,349.1 ± 169.0 | 45,057.2 | 69,585.6 |
| `TransformExpr` | `n=64` | 1,349.1 ± 9.3 | 2,493.8 ± 27.9 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 163,763.9 ± 1,255.6 | — | 801,175.2 | — |
| `TransformMDeep` | `n=512` | 18,407.6 ± 217.0 | — | 84,209.9 | — |
| `TransformMDeep` | `n=64` | 1,790.4 ± 15.3 | — | 7,160.0 | — |
| `TransformMExpr` | `n=4096` | 153,979.1 ± 2,261.9 | 185,095.0 ± 16,316.2 | 638,640.1 | 861,910.7 |
| `TransformMExpr` | `n=512` | 23,335.4 ± 4,205.2 | 24,254.1 ± 1,310.1 | 89,602.4 | 104,338.5 |
| `TransformMExpr` | `n=64` | 2,332.0 ± 26.6 | 3,151.2 ± 31.8 | 9,744.0 | 13,008.1 |
| `UniverseDeep` | `n=4096` | 88,637.7 ± 1,103.9 | — | 360,688.5 | — |
| `UniverseDeep` | `n=512` | 10,641.6 ± 62.0 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,710.2 ± 13.1 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 79,321.2 ± 2,800.8 | 2,902,463.6 ± 184,822.5 | 295,033.7 | 4,687,789.2 |
| `UniverseExpr` | `n=512` | 11,368.1 ± 103.9 | 209,924.7 ± 2,102.2 | 36,929.2 | 475,013.7 |
| `UniverseExpr` | `n=64` | 1,252.8 ± 4.7 | 18,254.7 ± 539.3 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 198,314.4 ± 1,442.2 | 3,256,366.3 ± 155,323.2 | 393,400.3 | 6,489,910.0 |
| `UniverseJson` | `n=512` | 23,107.9 ± 777.5 | 248,285.4 ± 4,411.1 | 49,194.4 | 699,921.4 |
| `UniverseJson` | `n=64` | 2,926.4 ± 31.4 | 22,555.6 ± 982.1 | 6,152.1 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 42,130.3 ± 444.2 | — | 163,886.7 | — |
| `visitorTransformDeep` | `n=512` | 4,893.7 ± 26.3 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 426.8 ± 3.2 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 64,412.4 ± 643.9 | — | 360,470.9 | — |
| `visitorTransformExpr` | `n=512` | 7,604.5 ± 74.5 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 978.8 ± 6.8 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 52,500.5 ± 419.7 | — | 229,446.2 | — |
| `visitorTransformMDeep` | `n=512` | 6,238.6 ± 45.1 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 579.1 ± 7.7 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 88,344.0 ± 1,155.2 | — | 447,864.3 | — |
| `visitorTransformMExpr` | `n=512` | 10,202.6 ± 96.3 | — | 50,489.0 | — |
| `visitorTransformMExpr` | `n=64` | 1,336.3 ± 10.9 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 54,260.1 ± 1,106.4 | — | 196,703.5 | — |
| `visitorUniverseDeep` | `n=512` | 6,546.0 ± 93.9 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 748.0 ± 9.4 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,837.6 ± 286.7 | — | 196,654.5 | — |
| `visitorUniverseExpr` | `n=512` | 6,517.2 ± 38.9 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 797.3 ± 4.4 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 101,651.5 ± 1,097.5 | — | 196,706.0 | — |
| `visitorUniverseJson` | `n=512` | 9,236.7 ± 91.8 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,349.6 ± 19.5 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.8 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.5 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 90.2 ± 5.2 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 14.9 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 408.4 ± 6.3 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.0 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,252.8 ± 114.6 | — | 41,413.8 | — |
| `Modify_powerEach` | `size=16` | 261.8 ± 2.6 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,997.0 ± 78.4 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 124.0 ± 1.3 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 51,777.7 ± 1,902.7 | — | 164,372.3 | — |
| `Modify_powerEach` | `size=64` | 780.1 ± 15.6 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 61,779.4 ± 1,420.4 | — | 279,434.0 | — |
| `monocle_powerEach` | `size=16` | 615.8 ± 9.3 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 21,475.3 ± 182.0 | — | 107,331.3 | — |
| `monocle_powerEach` | `size=4` | 214.1 ± 3.6 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 178,441.7 ± 5,007.5 | — | 967,842.6 | — |
| `monocle_powerEach` | `size=64` | 2,168.5 ± 44.7 | — | 14,509.4 | — |
| `naive_powerEach` | `size=1024` | 6,725.1 ± 39.3 | — | 28,731.1 | — |
| `naive_powerEach` | `size=16` | 101.2 ± 0.6 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,615.5 ± 11.9 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 25.1 ± 0.1 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 27,015.9 ± 262.8 | — | 114,788.0 | — |
| `naive_powerEach` | `size=64` | 396.1 ± 2.8 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 73,769.4 ± 1,459.8 | — | 210,470.3 | — |
| `Modify_nested` | `size=16` | 1,459.0 ± 5.3 | — | 4,720.1 | — |
| `Modify_nested` | `size=256` | 17,629.8 ± 163.9 | — | 53,707.0 | — |
| `Modify_nested` | `size=4` | 685.1 ± 18.4 | — | 2,240.0 | — |
| `Modify_nested` | `size=64` | 4,582.9 ± 33.6 | — | 14,640.5 | — |
| `monocle_nested` | `size=1024` | 252,900.4 ± 4,361.8 | — | 1,118,860.4 | — |
| `monocle_nested` | `size=16` | 2,603.9 ± 39.1 | — | 15,722.8 | — |
| `monocle_nested` | `size=256` | 95,327.4 ± 1,923.2 | — | 430,209.7 | — |
| `monocle_nested` | `size=4` | 1,296.7 ± 121.1 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 9,019.1 ± 61.3 | — | 58,835.3 | — |
| `naive_nested` | `size=1024` | 21,730.1 ± 204.8 | — | 115,071.6 | — |
| `naive_nested` | `size=16` | 366.5 ± 4.7 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,259.0 ± 60.6 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 126.3 ± 3.0 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,322.0 ± 8.9 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,330.4 ± 10.9 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 23,520.4 ± 994.4 | — | 104,683.3 | — |
| `Modify_sparse` | `size=32` | 374.6 ± 32.6 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,697.2 ± 54.5 | — | 24,785.6 | — |
| `Modify_sparse` | `size=8` | 119.6 ± 1.1 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,891.9 ± 56.7 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 106,460.8 ± 951.3 | — | 523,146.2 | — |
| `monocle_sparse` | `size=32` | 1,071.1 ± 23.6 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 33,589.0 ± 629.6 | — | 166,686.2 | — |
| `monocle_sparse` | `size=8` | 351.6 ± 11.8 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 288.8 ± 2.8 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,991.8 ± 80.1 | — | 24,612.3 | — |
| `naive_sparse` | `size=32` | 74.2 ± 0.4 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,173.8 ± 13.7 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 25.0 ± 0.2 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 1.0 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.3 ± 0.0 | 2.4 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.4 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.3 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 19.5 ± 0.2 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 34.0 ± 0.2 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.8 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 11.3 ± 0.2 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 86,323.8 ± 1,451.3 | — | 458,656.6 | — |
| `Cata` | `-` | 59,723.2 ± 544.1 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 36,150.3 ± 131.5 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 22,766.5 ± 433.5 | — | 0.2 | — |
| `DerivedPara` | `-` | 66,437.3 ± 472.8 | — | 361,408.5 | — |
| `FusedAna` | `-` | 20,473.7 ± 271.0 | — | 163,816.1 | — |
| `FusedCata` | `-` | 14,813.1 ± 133.2 | — | 0.1 | — |
| `FusedHylo` | `-` | 10,661.0 ± 106.2 | — | 0.1 | — |
| `Hylo` | `-` | 91,838.4 ± 780.2 | — | 295,848.7 | — |
| `TypedAna` | `-` | 66,235.4 ± 2,273.0 | — | 327,656.5 | — |
| `TypedAnaMEval` | `-` | 327,967.6 ± 6,723.2 | — | 820,514.3 | — |
| `TypedAnaMId` | `-` | 225,962.6 ± 1,965.9 | — | 328,785.6 | — |
| `TypedAnaMOption` | `-` | 230,665.1 ± 2,431.6 | — | 328,801.6 | — |
| `TypedApo` | `-` | 98,315.2 ± 1,649.8 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 606,942.0 ± 5,642.8 | — | 2,131,076.4 | — |
| `TypedApoMId` | `-` | 270,578.0 ± 3,642.0 | — | 590,897.9 | — |
| `TypedApoMOption` | `-` | 269,949.5 ± 3,144.6 | — | 590,913.9 | — |
| `TypedCata` | `-` | 54,915.7 ± 600.4 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 325,125.5 ± 4,224.9 | — | 625,122.3 | — |
| `TypedCataMId` | `-` | 237,023.5 ± 4,018.6 | — | 165,977.7 | — |
| `TypedCataMOption` | `-` | 227,917.3 ± 1,314.3 | — | 166,009.6 | — |
| `TypedElgot` | `-` | 56,271.8 ± 1,375.2 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 383,358.7 ± 4,709.0 | — | 919,786.7 | — |
| `TypedElgotMId` | `-` | 256,109.1 ± 7,966.1 | — | 231,497.8 | — |
| `TypedElgotMOption` | `-` | 262,754.2 ± 8,287.2 | — | 231,513.9 | — |
| `TypedFutu` | `-` | 97,960.2 ± 419.7 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 359,208.9 ± 4,950.4 | — | 951,570.5 | — |
| `TypedFutuMId` | `-` | 251,354.0 ± 2,552.6 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 257,581.3 ± 3,822.6 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 73,623.4 ± 1,217.2 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 520,643.4 ± 3,251.1 | — | 2,099,491.8 | — |
| `TypedHistoMId` | `-` | 263,409.1 ± 2,203.3 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 270,410.1 ± 12,413.0 | — | 460,873.9 | — |
| `TypedHylo` | `-` | 36,140.0 ± 802.5 | — | 98,284.5 | — |
| `TypedHyloMEval` | `-` | 430,988.9 ± 2,439.2 | — | 1,083,643.1 | — |
| `TypedHyloMId` | `-` | 286,762.1 ± 3,623.8 | — | 165,978.0 | — |
| `TypedHyloMOption` | `-` | 280,602.8 ± 3,976.4 | — | 165,994.0 | — |
| `TypedMutu` | `-` | 84,327.5 ± 1,196.8 | — | 362,440.6 | — |
| `TypedPara` | `-` | 75,401.8 ± 1,218.4 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 515,675.0 ± 6,425.7 | — | 2,001,211.7 | — |
| `TypedParaMId` | `-` | 246,955.0 ± 8,260.5 | — | 362,561.7 | — |
| `TypedParaMOption` | `-` | 246,250.9 ± 2,294.8 | — | 362,593.7 | — |
| `TypedZygo` | `-` | 105,672.8 ± 1,045.9 | — | 526,256.8 | — |
| `drosteAna` | `-` | 46,481.8 ± 333.2 | — | 327,632.3 | — |
| `drosteCata` | `-` | 38,447.5 ± 432.3 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 63,919.5 ± 1,548.6 | — | 328,640.5 | — |
| `handAna` | `-` | 20,846.9 ± 351.0 | — | 163,816.1 | — |
| `handCata` | `-` | 12,697.2 ± 156.2 | — | 0.1 | — |
| `handHylo` | `-` | 9,530.7 ± 46.0 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 21,450.1 ± 266.3 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 133,918.9 ± 23,185.0 | — | 362,562.3 | — |
| `anaFusedValue` | `shape=balanced` | 40,473.6 ± 317.7 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 122,246.5 ± 1,048.0 | — | 391,218.1 | — |
| `anaGeneric` | `shape=balanced` | 44,158.2 ± 789.7 | — | 327,632.3 | — |
| `anaGeneric` | `shape=spine` | 146,357.8 ± 2,424.3 | — | 391,217.0 | — |
| `anaHand` | `shape=balanced` | 21,132.5 ± 105.0 | — | 163,816.1 | — |
| `anaHand` | `shape=spine` | 27,081.5 ± 482.4 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 64,566.2 ± 1,141.0 | — | 327,656.5 | — |
| `anaHandBasis` | `shape=spine` | 195,570.8 ± 1,613.2 | — | 591,961.4 | — |
| `anaUntyped` | `shape=balanced` | 87,799.9 ± 960.7 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 125,193.3 ± 2,148.8 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 14,882.0 ± 196.0 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 70,173.5 ± 1,187.0 | — | 11.3 | — |
| `cataFusedValue` | `shape=balanced` | 24,556.2 ± 2,158.9 | — | 0.4 | — |
| `cataFusedValue` | `shape=spine` | 93,566.9 ± 2,627.1 | — | 8,199.6 | — |
| `cataGeneric` | `shape=balanced` | 41,731.0 ± 544.0 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 125,035.0 ± 3,930.0 | — | 227,376.9 | — |
| `cataHand` | `shape=balanced` | 12,688.1 ± 198.9 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 19,490.7 ± 86.1 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 54,686.3 ± 365.3 | — | 164,848.4 | — |
| `cataHandBasis` | `shape=spine` | 170,697.1 ± 2,747.3 | — | 428,126.5 | — |
| `cataUntyped` | `shape=balanced` | 59,594.8 ± 816.9 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 107,912.7 ± 4,946.7 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 12,403.9 ± 265.4 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 98,398.0 ± 2,724.2 | — | 198,715.4 | — |
| `hyloFusedValue` | `shape=balanced` | 40,349.9 ± 501.7 | — | 98,286.0 | — |
| `hyloFusedValue` | `shape=spine` | 125,301.2 ± 4,107.9 | — | 227,361.0 | — |
| `hyloGeneric` | `shape=balanced` | 63,010.6 ± 744.2 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 168,329.1 ± 6,582.6 | — | 389,177.2 | — |
| `hyloHand` | `shape=balanced` | 12,723.4 ± 2,315.6 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 12,566.1 ± 101.5 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 93,942.4 ± 1,800.8 | — | 295,848.7 | — |
| `hyloUntyped` | `shape=spine` | 140,970.7 ± 1,668.6 | — | 741,729.0 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.5 ± 0.1 | 2.4 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 11.4 ± 0.1 | 28.2 ± 0.2 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.6 ± 0.1 | 64.7 ± 0.8 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.4 ± 0.1 | 3.4 ± 0.2 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,046.2 ± 109.4 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 530.6 ± 4.5 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 54.9 ± 4.6 | — | 392.0 | — |
| `FoldPrices` | `size=512` | 1,867.8 ± 44.4 | 31,014.5 ± 207.0 | 12,312.3 | 162,564.9 |
| `FoldPrices` | `size=64` | 156.3 ± 1.5 | 2,097.5 ± 21.5 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 25.6 ± 0.4 | 328.2 ± 3.3 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,281.1 ± 276.7 | 33,688.2 ± 414.7 | 36,897.2 | 176,891.3 |
| `Modify` | `size=64` | 843.1 ± 4.3 | 1,841.5 ± 25.3 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 95.0 ± 0.6 | 285.2 ± 1.1 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 10.6 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 92.6 ± 1.0 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.3 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 64.4 ± 0.4 | — | 400.0 | — |
| `handDrillGet` | `-` | 14.2 ± 0.2 | — | 120.0 | — |
| `handDrillModify` | `-` | 89.6 ± 0.8 | — | 592.0 | — |
| `handServiceGet` | `-` | 14.0 ± 0.2 | — | 120.0 | — |
| `handServiceReplace` | `-` | 75.8 ± 1.6 | — | 520.0 | — |

