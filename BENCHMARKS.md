# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `1a12552c98857202ef5b14cc21122e02b9713bbe` · date: `2026-12-17` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.2 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 14.6 ± 0.2 | 9.7 ± 0.0 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 29.1 ± 0.8 | 23.8 ± 0.3 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 160.5 ± 2.8 | — | 709.3 | — |
| `ModifyCountry` | `-` | 309.4 ± 11.6 | — | 928.0 | — |
| `ModifyPartner` | `-` | 399.0 ± 9.1 | — | 984.0 | — |
| `ReadCountry` | `-` | 175.9 ± 3.3 | — | 520.0 | — |
| `ReadPartner` | `-` | 212.7 ± 3.1 | — | 485.3 | — |
| `SliceGraftPayload` | `-` | 308.2 ± 1.7 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,616.5 ± 22.6 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,912.1 ± 43.9 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 4,840.0 ± 29.4 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,650.8 ± 40.3 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 2,031.9 ± 33.2 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 948.9 ± 21.3 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 620.6 ± 8.5 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 406.7 ± 6.6 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 424.7 ± 3.6 | — | 1,541.3 | — |
| `confluentRecordReaderFresh` | `-` | 1,317.1 ± 15.5 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,278.8 ± 20.2 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 3.5 ± 0.1 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 53.7 ± 0.2 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 594.7 ± 13.4 | — | 568.0 | — |
| `handwritten_stream` | `-` | 160.3 ± 2.0 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 622.6 ± 36.0 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,903.1 ± 13.9 | — | 4,664.0 | — |
| `ClickToJson` | `-` | 2,101.9 ± 59.9 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 892.6 ± 29.5 | — | 2,040.0 | — |
| `WideToJson` | `-` | 668.1 ± 16.1 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,329.7 ± 15.0 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,609.8 ± 19.9 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 932.9 ± 11.6 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,811.9 ± 66.3 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 374.2 ± 7.0 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 324.9 ± 12.2 | — | 757.4 | — |
| `circeStrictFull` | `-` | 365.1 ± 5.4 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.2 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 720.0 ± 16.9 | — | 2,432.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,173.6 ± 7.8 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 333.9 ± 13.2 | — | 640.0 | — |
| `jsoniterStrictFull` | `-` | 1,175.5 ± 13.6 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 469.9 ± 9.1 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 711.4 ± 15.3 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 194.2 ± 2.3 | — | 832.0 | — |
| `decode_native` | `-` | 19.0 ± 0.3 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 189.8 ± 2.8 | — | 832.0 | — |
| `encode_bridged` | `-` | 248.3 ± 9.4 | — | 1,224.0 | — |
| `encode_native` | `-` | 12.6 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 246.4 ± 7.6 | — | 1,234.7 | — |
| `fieldGet_bridged` | `-` | 103.6 ± 2.2 | — | 432.0 | — |
| `fieldGet_native` | `-` | 103.1 ± 1.3 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 393.6 ± 12.4 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 184.2 ± 23.2 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.8 ± 0.2 | — | 72.0 | — |
| `FirstModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.7 ± 0.0 | — | 24.0 | — |
| `handBothModify` | `-` | 3.2 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 22.1 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.0 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 21.4 ± 0.0 | — | 0.0 | — |
| `getCap` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.8 ± 0.1 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 27.1 ± 0.3 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.1 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.1 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.3 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.4 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 14.8 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 7.9 ± 0.0 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 119.4 ± 1.2 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 122.4 ± 1.7 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 122.0 ± 6.1 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 121.6 ± 0.8 | — | 472.0 | — |
| `modifyFExt` | `-` | 14.9 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.3 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 30.9 ± 0.9 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 30.1 ± 0.3 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 24.2 ± 0.2 | — | 160.0 | — |
| `GetterRead` | `-` | 13.7 ± 0.2 | — | 48.0 | — |
| `Patch` | `-` | 6.4 ± 0.0 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.0 ± 0.1 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 20.9 ± 0.4 | — | 160.0 | — |
| `TransformFocus` | `-` | 830.5 ± 14.2 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,126.0 ± 13.3 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 906.2 ± 22.3 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.3 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 22.7 ± 0.3 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 22.9 ± 0.1 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 36.8 ± 0.7 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.4 ± 0.1 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.6 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.5 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.9 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 19.3 ± 0.4 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 808.7 ± 9.1 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 955.4 ± 6.2 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,357.1 ± 30.2 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 4.3 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.6 ± 0.3 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.5 ± 0.2 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 18.8 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.1 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.2 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 413.2 ± 4.4 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 393.0 ± 8.2 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 268.0 ± 2.3 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.8 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 18.5 ± 0.2 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 5.6 ± 0.1 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 535.5 ± 15.8 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 541.7 ± 22.1 | — | 744.0 | — |
| `encode_hand` | `-` | 142.2 ± 2.5 | — | 768.0 | — |
| `encode_positional` | `-` | 6,420.1 ± 69.2 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 7,824.0 ± 69.1 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 5.6 ± 0.2 | — | 72.0 | — |
| `buildLens3` | `-` | 21.4 ± 0.1 | — | 184.0 | — |
| `buildLens6` | `-` | 38.7 ± 0.3 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 25.7 ± 0.2 | — | 240.0 | — |
| `condHand` | `-` | 1,069.3 ± 17.2 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,134.5 ± 31.3 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,129.8 ± 13.4 | — | 2,872.0 | — |
| `condOptHand` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 8.6 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 9.6 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 1,074.7 ± 19.0 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,109.5 ± 18.4 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 22.8 ± 0.1 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.6 ± 0.2 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.2 ± 0.3 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 17.7 ± 0.1 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.4 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 45.5 ± 0.3 | — | 72.0 | — |
| `reuseLens6` | `-` | 125.3 ± 2.7 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 45.1 ± 0.2 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,237.7 ± 6.1 | 1,242.3 ± 14.6 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 157.1 ± 1.1 | 156.7 ± 0.9 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 21.5 ± 0.1 | 20.9 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,185.8 ± 28.5 | 2,158.3 ± 17.2 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 157.7 ± 1.8 | 155.6 ± 0.9 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 25.9 ± 0.2 | 26.2 ± 0.2 | 216.0 | 216.0 |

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
| `rawPairLensModify` | `-` | 2.7 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.2 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 16.3 ± 0.1 | 9.1 ± 0.1 | 0.0 | 0.0 |
| `Get_6` | `-` | 28.7 ± 0.4 | 25.2 ± 0.4 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## HyloMJsonBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Eval` | `size=large` | 351,247.0 ± 3,487.6 | — | 1,263,202.5 | — |
| `Eval` | `size=small` | 6,419.4 ± 40.1 | — | 24,136.0 | — |
| `StateTEither` | `size=large` | 462,410.7 ± 6,411.6 | — | 2,005,142.5 | — |
| `StateTEither` | `size=small` | 8,215.4 ± 192.8 | — | 36,269.4 | — |
| `StateTEitherPerCall` | `size=large` | 465,386.9 ± 5,450.8 | — | 2,005,396.2 | — |
| `StateTEitherPerCall` | `size=small` | 8,682.1 ± 439.7 | — | 37,664.1 | — |
| `StateTEitherTEval` | `size=large` | 845,158.9 ± 10,422.8 | — | 3,320,412.1 | — |
| `StateTEitherTEval` | `size=small` | 16,908.2 ± 192.7 | — | 66,888.1 | — |
| `StateTEitherTEvalPerCall` | `size=large` | 838,196.9 ± 9,750.5 | — | 3,329,780.4 | — |
| `StateTEitherTEvalPerCall` | `size=small` | 18,770.2 ± 2,795.9 | — | 67,141.5 | — |
| `handWritten` | `size=large` | 142,253.9 ± 1,017.2 | — | 709,617.0 | — |
| `handWritten` | `size=small` | 2,731.4 ± 307.8 | — | 14,002.7 | — |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.5 ± 0.0 | 3.6 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 3.0 ± 0.0 | 3.2 ± 0.1 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 408,285.5 ± 5,517.1 | — | 1,066,767.5 | — |
| `cModifyId` | `size=64` | 51,288.1 ± 846.4 | — | 136,293.3 | — |
| `cModifyId` | `size=8` | 8,774.4 ± 349.1 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 212,665.2 ± 6,107.4 | — | 797,980.5 | — |
| `cReadId` | `size=64` | 25,808.5 ± 564.6 | — | 101,336.7 | — |
| `cReadId` | `size=8` | 4,017.3 ± 62.0 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 203,463.6 ± 2,784.0 | — | 797,977.9 | — |
| `cReadStreet` | `size=64` | 25,827.0 ± 378.1 | — | 101,336.7 | — |
| `cReadStreet` | `size=8` | 4,240.1 ± 182.8 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 405,987.8 ± 10,448.5 | — | 1,066,708.4 | — |
| `cReplaceId` | `size=64` | 51,037.0 ± 816.5 | — | 136,237.3 | — |
| `cReplaceId` | `size=8` | 8,790.5 ± 219.0 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 341,375.9 ± 4,463.7 | — | 1,242,826.5 | — |
| `cSumPrices` | `size=64` | 41,734.7 ± 502.4 | — | 157,443.7 | — |
| `cSumPrices` | `size=8` | 6,220.2 ± 35.0 | — | 22,840.1 | — |
| `jMiss` | `size=512` | 172.1 ± 3.8 | — | 0.0 | — |
| `jMiss` | `size=64` | 186.2 ± 4.8 | — | 0.0 | — |
| `jMiss` | `size=8` | 182.0 ± 6.0 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 182.8 ± 6.0 | — | 0.1 | — |
| `jMissStrict` | `size=64` | 178.2 ± 2.4 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 185.5 ± 7.6 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 178.6 ± 2.8 | — | 0.1 | — |
| `jModifyAbsentLenient` | `size=64` | 177.3 ± 8.5 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 179.8 ± 6.1 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 180.5 ± 6.5 | — | 0.1 | — |
| `jModifyAbsentStrict` | `size=64` | 176.6 ± 2.7 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 183.3 ± 7.6 | — | 0.0 | — |
| `jModifyId` | `size=512` | 3,817.7 ± 20.6 | — | 41,913.1 | — |
| `jModifyId` | `size=64` | 488.5 ± 4.8 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 113.0 ± 1.9 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 45.9 ± 0.3 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 46.9 ± 0.4 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 46.3 ± 0.6 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 118,389.0 ± 1,111.3 | — | 132,131.2 | — |
| `jModifyPrices` | `size=64` | 15,870.6 ± 869.9 | — | 16,648.5 | — |
| `jModifyPrices` | `size=8` | 1,981.7 ± 22.7 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 37.9 ± 0.5 | — | 48.0 | — |
| `jReadId` | `size=64` | 38.1 ± 1.7 | — | 48.0 | — |
| `jReadId` | `size=8` | 38.2 ± 1.1 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 199.0 ± 2.6 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 198.2 ± 2.6 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 202.0 ± 4.5 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 3,769.8 ± 14.5 | — | 41,889.1 | — |
| `jReplaceId` | `size=64` | 473.7 ± 8.5 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 109.2 ± 1.4 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 82,937.6 ± 4,456.5 | — | 24,652.5 | — |
| `jSumAbsentStrict` | `size=64` | 10,449.8 ± 445.7 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,433.2 ± 54.0 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 87,375.9 ± 3,425.6 | — | 51,324.1 | — |
| `jSumPrices` | `size=64` | 11,484.5 ± 519.2 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,483.0 ± 32.1 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 87.4 ± 1.3 | — | 320.0 | — |
| `MapDrillModify` | `-` | 39.1 ± 0.6 | — | 216.0 | — |
| `MapGet` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 66.6 ± 3.7 | — | 216.0 | — |
| `handEnvUse` | `-` | 85.1 ± 1.0 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 34.8 ± 0.7 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 62.3 ± 0.7 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.1 ± 0.0 | 4.7 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 27.1 ± 0.2 | 29.9 ± 0.3 | 152.0 | 176.0 |
| `Replace` | `-` | 3.4 ± 0.0 | 3.4 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 14,411.8 ± 693.4 | — | 43,035.7 | — |
| `Fold_powerEach` | `size=256` | 3,173.8 ± 86.3 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 376.9 ± 2.5 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 85.0 ± 0.8 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 51,332.5 ± 2,135.8 | — | 331,137.0 | — |
| `Modify_multiFocus` | `size=256` | 11,189.8 ± 53.7 | — | 76,112.8 | — |
| `Modify_multiFocus` | `size=32` | 1,366.1 ± 11.6 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 221.0 ± 3.8 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 34,903.7 ± 407.9 | — | 115,177.0 | — |
| `Modify_powerEach` | `size=256` | 8,247.1 ± 83.2 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 1,003.4 ± 3.7 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 194.5 ± 3.3 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,371.3 ± 89.9 | — | 65,578.2 | — |
| `naive_listMap` | `size=256` | 2,045.6 ± 13.3 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 250.2 ± 1.4 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 33.0 ± 0.3 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,146.8 ± 51.6 | — | 16,129.1 | — |
| `naive_sumQty` | `size=256` | 716.9 ± 45.5 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 58.0 ± 0.2 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 8.4 ± 0.4 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 32.6 ± 0.5 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 122.5 ± 0.7 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 8.6 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 30.6 ± 0.6 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 29.7 ± 0.3 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 7.7 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 14.1 ± 0.1 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 156.9 ± 1.3 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.5 ± 0.8 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,124.2 ± 24.5 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,066.0 ± 20.6 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.6 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 20.1 ± 0.2 | 21.6 ± 0.2 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 45.0 ± 0.2 | 70.9 ± 1.7 | 136.0 | 304.0 |
| `Modify_6` | `-` | 110.5 ± 1.0 | 120.7 ± 1.1 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 43.2 ± 13.5 | 13.6 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 14.5 ± 0.9 | 16.2 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 18.3 ± 0.2 | — | 64.0 | — |
| `Replace_0` | `-` | 4.5 ± 0.1 | 3.7 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 7.5 ± 0.1 | 7.3 ± 0.3 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 8.0 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 16.5 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 16.8 ± 0.6 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 16.5 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 39,362.3 ± 7,868.4 | — | 92,492.1 | — |
| `ModifyNames` | `size=64` | 3,932.0 ± 192.9 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 547.1 ± 5.4 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 36.8 ± 4.8 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 34.6 ± 0.8 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 34.6 ± 0.6 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 114.9 ± 3.1 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 114.6 ± 2.3 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 112.2 ± 1.3 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.4 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.7 ± 0.3 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.7 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 35.1 ± 0.8 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 34.8 ± 0.2 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 34.9 ± 0.7 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 91,283.1 ± 1,496.1 | — | 382,775.4 | — |
| `monocleModifyNames` | `size=64` | 8,888.4 ± 96.4 | — | 39,840.3 | — |
| `monocleModifyNames` | `size=8` | 1,409.7 ± 36.6 | — | 5,416.0 | — |
| `monocleModifyStreet` | `size=512` | 44,280.7 ± 1,833.4 | — | 169,079.4 | — |
| `monocleModifyStreet` | `size=64` | 5,993.8 ± 89.2 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 929.0 ± 10.2 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 25,267.2 ± 520.9 | — | 69,783.3 | — |
| `monocleReadStreet` | `size=64` | 3,224.8 ± 28.6 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 484.5 ± 4.8 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 58,537.5 ± 1,278.1 | — | 226,296.6 | — |
| `naiveModifyNames` | `size=64` | 7,497.2 ± 187.8 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 1,099.3 ± 12.5 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 45,557.1 ± 361.2 | — | 169,056.6 | — |
| `naiveModifyStreet` | `size=64` | 6,080.8 ± 191.0 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 911.0 ± 23.1 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 25,021.4 ± 185.4 | — | 69,783.4 | — |
| `naiveReadStreet` | `size=64` | 3,223.6 ± 26.1 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 485.1 ± 6.0 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 266,897.8 ± 5,014.6 | — | 626,507.7 | — |
| `Names` | `size=64` | 31,459.5 ± 1,404.9 | — | 78,765.8 | — |
| `Names` | `size=8` | 4,264.9 ± 105.4 | — | 10,784.2 | — |
| `Street` | `size=512` | 1,069.5 ± 44.7 | — | 2,721.5 | — |
| `Street` | `size=64` | 1,073.8 ± 33.7 | — | 2,720.2 | — |
| `Street` | `size=8` | 1,056.9 ± 25.1 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 995.8 ± 20.6 | — | 2,673.4 | — |
| `StreetCreate` | `size=64` | 1,031.7 ± 22.2 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 1,043.0 ± 27.3 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 80.7 ± 0.4 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 78.5 ± 0.9 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 75.0 ± 0.8 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 33.1 ± 0.3 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 33.2 ± 0.1 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 32.6 ± 0.6 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,000.3 ± 17.0 | — | 2,665.4 | — |
| `StreetPlace` | `size=64` | 1,036.5 ± 30.7 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 1,017.9 ± 33.9 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 31.8 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 32.2 ± 0.6 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 31.9 ± 0.6 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 35.3 ± 0.7 | — | 104.1 | — |
| `StreetStrictMiss` | `size=64` | 35.4 ± 0.4 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 34.7 ± 0.7 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 48.5 ± 0.4 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 46.8 ± 0.8 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 45.6 ± 0.3 | — | 232.0 | — |
| `SumPrices` | `size=512` | 9,623.9 ± 198.0 | — | 34,966.4 | — |
| `SumPrices` | `size=64` | 1,043.7 ± 11.1 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 131.3 ± 0.8 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,947.9 ± 37.7 | — | 20,616.9 | — |
| `SumPricesMiss` | `size=64` | 715.5 ± 11.9 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 104.7 ± 2.5 | — | 448.0 | — |
| `directNames` | `size=512` | 252,469.3 ± 4,981.0 | — | 614,151.6 | — |
| `directNames` | `size=64` | 30,305.0 ± 537.1 | — | 77,717.3 | — |
| `directNames` | `size=8` | 4,203.0 ± 54.6 | — | 10,616.2 | — |
| `directStreet` | `size=512` | 1,042.1 ± 12.6 | — | 2,729.5 | — |
| `directStreet` | `size=64` | 1,037.6 ± 13.7 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 1,043.0 ± 26.0 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 251,399.8 ± 2,844.5 | — | 610,189.1 | — |
| `hcursorNames` | `size=64` | 30,843.7 ± 1,105.8 | — | 77,328.4 | — |
| `hcursorNames` | `size=8` | 4,218.5 ± 76.9 | — | 10,688.2 | — |
| `hcursorStreet` | `size=512` | 1,122.6 ± 13.9 | — | 3,033.6 | — |
| `hcursorStreet` | `size=64` | 1,109.2 ± 16.3 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 1,103.3 ± 19.9 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 227,764.0 ± 3,333.1 | — | 1,121,956.9 | — |
| `monocleNames` | `size=64` | 24,199.4 ± 187.7 | — | 132,794.1 | — |
| `monocleNames` | `size=8` | 3,747.7 ± 33.1 | — | 19,504.1 | — |
| `monocleStreet` | `size=512` | 182,416.4 ± 4,890.5 | — | 908,184.5 | — |
| `monocleStreet` | `size=64` | 21,215.6 ± 91.3 | — | 113,838.6 | — |
| `monocleStreet` | `size=8` | 3,240.6 ± 46.7 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 194,534.7 ± 2,375.5 | — | 965,434.2 | — |
| `naiveNames` | `size=64` | 22,812.7 ± 307.9 | — | 120,858.3 | — |
| `naiveNames` | `size=8` | 3,366.1 ± 17.5 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 180,825.8 ± 1,474.4 | — | 908,193.0 | — |
| `naiveStreet` | `size=64` | 21,378.6 ± 202.9 | — | 113,820.0 | — |
| `naiveStreet` | `size=8` | 3,211.4 ± 49.5 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 4,307.5 ± 261.7 | — | 42,027.8 | — |
| `ModifyStreet` | `size=64` | 696.8 ± 33.1 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 310.8 ± 14.2 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 196.6 ± 1.7 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 199.5 ± 3.1 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 199.7 ± 3.8 | — | 128.0 | — |
| `SumPrices` | `size=512` | 85,420.8 ± 837.4 | — | 51,377.2 | — |
| `SumPrices` | `size=64` | 11,113.5 ± 337.1 | — | 6,537.3 | — |
| `SumPrices` | `size=8` | 1,527.9 ± 44.4 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 163,965.7 ± 650.7 | — | 333,578.3 | — |
| `monocleModifyStreet` | `size=64` | 19,895.2 ± 202.2 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,044.2 ± 20.5 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 95,323.8 ± 1,393.6 | — | 193,233.6 | — |
| `monocleReadStreet` | `size=64` | 11,907.2 ± 80.6 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,780.1 ± 16.9 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 424,519.6 ± 4,422.6 | — | 1,178,445.5 | — |
| `monocleSumPrices` | `size=64` | 15,946.9 ± 189.4 | — | 45,841.6 | — |
| `monocleSumPrices` | `size=8` | 2,383.3 ± 32.3 | — | 6,448.1 | — |
| `naiveModifyStreet` | `size=512` | 165,084.0 ± 1,309.2 | — | 333,571.3 | — |
| `naiveModifyStreet` | `size=64` | 19,918.1 ± 235.8 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,051.4 ± 35.4 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 95,664.3 ± 1,171.3 | — | 193,233.9 | — |
| `naiveReadStreet` | `size=64` | 11,937.8 ± 221.3 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,778.8 ± 18.2 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 100,080.0 ± 2,065.3 | — | 230,125.7 | — |
| `naiveSumPrices` | `size=64` | 12,431.4 ± 83.2 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,868.2 ± 23.1 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 36,442.6 ± 388.9 | — | 792.7 | — |
| `nativeReadStreet` | `size=64` | 5,176.3 ± 170.5 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 986.7 ± 13.5 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 74,642.0 ± 853.4 | — | 147,839.3 | — |
| `nativeSumPrices` | `size=64` | 9,354.6 ± 69.7 | — | 18,721.1 | — |
| `nativeSumPrices` | `size=8` | 1,380.3 ± 18.4 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,564.4 ± 24.7 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 289.9 ± 3.7 | — | 568.0 | — |
| `EachModify` | `size=8` | 46.2 ± 0.3 | — | 120.0 | — |
| `handMap` | `size=512` | 1,837.7 ± 21.7 | — | 8,248.0 | — |
| `handMap` | `size=64` | 201.4 ± 3.0 | — | 296.0 | — |
| `handMap` | `size=8` | 23.3 ± 0.3 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 110,323.1 ± 1,297.8 | — | 491,612.1 | — |
| `EverywhereVarName` | `n=512` | 15,027.1 ± 223.1 | — | 61,449.5 | — |
| `EverywhereVarName` | `n=64` | 1,698.0 ± 16.8 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 138,670.7 ± 1,745.2 | — | 568,100.9 | — |
| `EverywhereVarNameGeneric` | `n=512` | 20,538.8 ± 105.3 | — | 76,482.1 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,117.5 ± 15.1 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 97,109.9 ± 1,043.8 | — | 409,790.7 | — |
| `TransformCDeep` | `n=512` | 8,598.7 ± 81.8 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 1,017.6 ± 13.5 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 104,783.8 ± 740.2 | — | 458,780.3 | — |
| `TransformCExpr` | `n=512` | 12,675.7 ± 42.7 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,566.0 ± 9.4 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 97,533.2 ± 894.6 | — | 397,631.0 | — |
| `TransformDeep` | `n=512` | 7,785.6 ± 40.7 | — | 20,520.8 | — |
| `TransformDeep` | `n=64` | 722.0 ± 11.8 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 89,253.5 ± 1,313.9 | 163,403.8 ± 1,782.3 | 360,513.0 | 753,734.9 |
| `TransformExpr` | `n=512` | 11,413.4 ± 43.2 | 15,409.2 ± 194.3 | 45,057.2 | 69,585.6 |
| `TransformExpr` | `n=64` | 1,358.2 ± 12.3 | 2,504.2 ± 15.6 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 165,297.9 ± 1,733.5 | — | 801,176.3 | — |
| `TransformMDeep` | `n=512` | 18,372.4 ± 90.3 | — | 84,209.9 | — |
| `TransformMDeep` | `n=64` | 1,781.8 ± 13.0 | — | 7,160.0 | — |
| `TransformMExpr` | `n=4096` | 154,055.2 ± 2,373.7 | 194,656.7 ± 16,701.5 | 638,472.1 | 849,949.7 |
| `TransformMExpr` | `n=512` | 20,918.7 ± 293.6 | 25,642.6 ± 585.6 | 89,751.5 | 104,658.6 |
| `TransformMExpr` | `n=64` | 2,353.4 ± 14.0 | 3,102.5 ± 314.2 | 9,728.0 | 13,200.1 |
| `UniverseDeep` | `n=4096` | 88,340.6 ± 749.1 | — | 360,688.3 | — |
| `UniverseDeep` | `n=512` | 10,728.3 ± 63.8 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,726.7 ± 20.7 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 79,033.6 ± 2,859.1 | 2,928,713.4 ± 132,416.9 | 295,033.5 | 4,687,807.6 |
| `UniverseExpr` | `n=512` | 11,174.3 ± 147.3 | 199,363.8 ± 1,986.3 | 36,929.1 | 475,012.5 |
| `UniverseExpr` | `n=64` | 1,254.8 ± 12.0 | 18,344.2 ± 504.4 | 4,640.0 | 47,797.7 |
| `UniverseJson` | `n=4096` | 198,121.4 ± 1,295.3 | 3,275,778.6 ± 152,640.6 | 393,400.2 | 6,468,078.8 |
| `UniverseJson` | `n=512` | 22,853.9 ± 109.5 | 242,535.7 ± 7,141.9 | 49,194.3 | 699,920.8 |
| `UniverseJson` | `n=64` | 2,923.0 ± 17.1 | 22,677.7 ± 564.0 | 6,152.1 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 42,009.5 ± 352.9 | — | 163,886.6 | — |
| `visitorTransformDeep` | `n=512` | 4,908.6 ± 22.5 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 431.8 ± 10.7 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 64,926.0 ± 1,082.7 | — | 360,471.3 | — |
| `visitorTransformExpr` | `n=512` | 7,697.2 ± 188.5 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 981.6 ± 4.2 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 67,460.0 ± 11,463.3 | — | 338,694.4 | — |
| `visitorTransformMDeep` | `n=512` | 6,272.6 ± 55.7 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 583.2 ± 5.4 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 88,051.3 ± 1,143.8 | — | 447,864.1 | — |
| `visitorTransformMExpr` | `n=512` | 10,308.3 ± 147.6 | — | 50,489.1 | — |
| `visitorTransformMExpr` | `n=64` | 1,340.6 ± 17.7 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 54,514.8 ± 551.3 | — | 196,703.7 | — |
| `visitorUniverseDeep` | `n=512` | 6,501.7 ± 68.1 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 750.0 ± 8.4 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,650.5 ± 606.7 | — | 196,654.3 | — |
| `visitorUniverseExpr` | `n=512` | 6,538.4 ± 94.7 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 796.4 ± 4.1 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 101,847.8 ± 884.0 | — | 196,706.1 | — |
| `visitorUniverseJson` | `n=512` | 9,218.2 ± 83.9 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,347.8 ± 14.6 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.8 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.6 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 102.0 ± 7.0 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 15.0 ± 0.2 | — | 104.0 | — |
| `UniverseNested` | `-` | 408.4 ± 4.8 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.0 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,183.8 ± 109.2 | — | 41,413.7 | — |
| `Modify_powerEach` | `size=16` | 260.0 ± 4.4 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 3,012.7 ± 34.0 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 123.3 ± 0.8 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 51,526.1 ± 2,084.5 | — | 164,371.9 | — |
| `Modify_powerEach` | `size=64` | 778.4 ± 12.4 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 59,942.9 ± 1,247.5 | — | 279,432.8 | — |
| `monocle_powerEach` | `size=16` | 600.0 ± 7.0 | — | 3,728.0 | — |
| `monocle_powerEach` | `size=256` | 21,492.7 ± 74.6 | — | 107,339.3 | — |
| `monocle_powerEach` | `size=4` | 218.9 ± 8.7 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 178,319.0 ± 3,749.1 | — | 967,842.4 | — |
| `monocle_powerEach` | `size=64` | 2,118.4 ± 45.8 | — | 14,509.4 | — |
| `naive_powerEach` | `size=1024` | 6,723.9 ± 27.4 | — | 28,731.2 | — |
| `naive_powerEach` | `size=16` | 100.9 ± 1.0 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,620.0 ± 11.5 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 25.1 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 27,010.9 ± 272.8 | — | 114,788.0 | — |
| `naive_powerEach` | `size=64` | 397.8 ± 5.2 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 69,249.0 ± 6,363.9 | — | 210,462.1 | — |
| `Modify_nested` | `size=16` | 1,469.9 ± 13.8 | — | 4,744.1 | — |
| `Modify_nested` | `size=256` | 17,720.5 ± 310.1 | — | 53,723.1 | — |
| `Modify_nested` | `size=4` | 696.0 ± 10.7 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 4,604.0 ± 29.3 | — | 14,640.5 | — |
| `monocle_nested` | `size=1024` | 285,266.5 ± 49,392.4 | — | 1,118,919.2 | — |
| `monocle_nested` | `size=16` | 2,631.5 ± 14.2 | — | 15,722.8 | — |
| `monocle_nested` | `size=256` | 95,989.6 ± 1,850.9 | — | 430,210.0 | — |
| `monocle_nested` | `size=4` | 1,284.1 ± 106.1 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 8,941.5 ± 91.6 | — | 58,833.0 | — |
| `naive_nested` | `size=1024` | 21,590.9 ± 228.2 | — | 115,071.3 | — |
| `naive_nested` | `size=16` | 365.7 ± 4.0 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,208.6 ± 23.7 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 125.8 ± 2.4 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,328.8 ± 14.7 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,324.4 ± 15.5 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 23,057.1 ± 289.3 | — | 104,675.0 | — |
| `Modify_sparse` | `size=32` | 345.1 ± 3.7 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,744.1 ± 89.0 | — | 24,777.6 | — |
| `Modify_sparse` | `size=8` | 119.4 ± 1.1 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,858.5 ± 51.0 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 106,220.9 ± 1,477.6 | — | 523,146.1 | — |
| `monocle_sparse` | `size=32` | 1,051.2 ± 16.2 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 33,271.0 ± 323.1 | — | 166,685.9 | — |
| `monocle_sparse` | `size=8` | 353.9 ± 12.9 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 287.5 ± 3.9 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,962.9 ± 41.4 | — | 24,612.3 | — |
| `naive_sparse` | `size=32` | 74.3 ± 0.7 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,164.3 ± 7.8 | — | 6,176.3 | — |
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
| `ReverseGet_6` | `-` | 34.0 ± 0.3 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.7 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 11.2 ± 0.7 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 85,047.3 ± 682.3 | — | 458,656.6 | — |
| `Cata` | `-` | 59,452.2 ± 754.7 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 36,223.9 ± 378.6 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 22,608.7 ± 100.3 | — | 0.2 | — |
| `DerivedPara` | `-` | 65,711.7 ± 534.1 | — | 361,408.5 | — |
| `FusedAna` | `-` | 20,259.8 ± 156.7 | — | 163,816.1 | — |
| `FusedCata` | `-` | 14,738.1 ± 93.4 | — | 0.1 | — |
| `FusedHylo` | `-` | 10,718.4 ± 119.6 | — | 0.1 | — |
| `Hylo` | `-` | 89,879.1 ± 1,224.0 | — | 295,848.6 | — |
| `TypedAna` | `-` | 62,929.7 ± 1,343.8 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 333,498.9 ± 1,683.5 | — | 820,522.4 | — |
| `TypedAnaMId` | `-` | 230,950.9 ± 2,208.2 | — | 328,785.6 | — |
| `TypedAnaMOption` | `-` | 233,640.7 ± 2,178.0 | — | 328,801.6 | — |
| `TypedApo` | `-` | 97,516.1 ± 360.0 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 614,087.3 ± 13,808.3 | — | 2,131,084.4 | — |
| `TypedApoMId` | `-` | 267,619.8 ± 3,261.8 | — | 590,897.9 | — |
| `TypedApoMOption` | `-` | 266,308.4 ± 2,329.3 | — | 590,913.9 | — |
| `TypedCata` | `-` | 54,590.0 ± 336.5 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 322,261.5 ± 9,105.4 | — | 625,130.3 | — |
| `TypedCataMId` | `-` | 236,709.4 ± 2,690.0 | — | 165,977.7 | — |
| `TypedCataMOption` | `-` | 238,918.7 ± 6,936.5 | — | 166,009.7 | — |
| `TypedElgot` | `-` | 55,667.7 ± 715.3 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 382,377.4 ± 3,576.2 | — | 919,794.7 | — |
| `TypedElgotMId` | `-` | 254,880.1 ± 11,165.2 | — | 231,497.8 | — |
| `TypedElgotMOption` | `-` | 263,675.9 ± 14,025.6 | — | 231,513.9 | — |
| `TypedFutu` | `-` | 97,762.1 ± 722.8 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 363,531.2 ± 3,589.5 | — | 951,578.6 | — |
| `TypedFutuMId` | `-` | 254,588.8 ± 3,693.4 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 255,877.1 ± 4,340.1 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 72,643.6 ± 467.0 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 520,551.0 ± 3,111.9 | — | 2,099,499.8 | — |
| `TypedHistoMId` | `-` | 267,200.1 ± 6,780.5 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 272,086.5 ± 5,569.4 | — | 460,873.9 | — |
| `TypedHylo` | `-` | 35,654.6 ± 862.1 | — | 98,284.3 | — |
| `TypedHyloMEval` | `-` | 435,165.1 ± 4,067.0 | — | 1,083,651.1 | — |
| `TypedHyloMId` | `-` | 288,724.9 ± 8,728.3 | — | 165,978.0 | — |
| `TypedHyloMOption` | `-` | 284,681.3 ± 1,101.7 | — | 165,994.0 | — |
| `TypedMutu` | `-` | 84,354.0 ± 1,140.1 | — | 362,440.6 | — |
| `TypedPara` | `-` | 75,545.8 ± 780.8 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 518,287.2 ± 3,155.3 | — | 2,001,219.8 | — |
| `TypedParaMId` | `-` | 259,242.3 ± 7,325.3 | — | 362,561.8 | — |
| `TypedParaMOption` | `-` | 262,995.0 ± 5,038.1 | — | 362,593.9 | — |
| `TypedZygo` | `-` | 105,418.0 ± 899.7 | — | 526,256.8 | — |
| `drosteAna` | `-` | 46,463.9 ± 480.6 | — | 327,632.3 | — |
| `drosteCata` | `-` | 38,097.9 ± 387.5 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 63,892.9 ± 977.9 | — | 328,640.5 | — |
| `handAna` | `-` | 20,925.3 ± 419.6 | — | 163,816.1 | — |
| `handCata` | `-` | 12,612.0 ± 76.7 | — | 0.1 | — |
| `handHylo` | `-` | 9,523.1 ± 36.4 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 21,487.1 ± 287.0 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 117,419.4 ± 1,453.4 | — | 362,563.1 | — |
| `anaFusedValue` | `shape=balanced` | 40,481.0 ± 327.5 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 123,071.5 ± 1,864.0 | — | 391,218.0 | — |
| `anaGeneric` | `shape=balanced` | 43,626.2 ± 394.3 | — | 327,632.3 | — |
| `anaGeneric` | `shape=spine` | 147,571.7 ± 4,052.8 | — | 391,217.0 | — |
| `anaHand` | `shape=balanced` | 21,353.0 ± 382.9 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 25,759.8 ± 470.8 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 63,891.8 ± 1,446.2 | — | 327,656.5 | — |
| `anaHandBasis` | `shape=spine` | 194,759.0 ± 2,087.4 | — | 591,961.4 | — |
| `anaUntyped` | `shape=balanced` | 88,422.1 ± 487.0 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 124,385.6 ± 941.2 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 14,847.4 ± 132.0 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 69,767.2 ± 766.0 | — | 11.2 | — |
| `cataFusedValue` | `shape=balanced` | 22,862.2 ± 274.7 | — | 0.2 | — |
| `cataFusedValue` | `shape=spine` | 95,417.4 ± 2,745.5 | — | 8,199.2 | — |
| `cataGeneric` | `shape=balanced` | 41,446.3 ± 378.7 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 125,930.5 ± 2,750.5 | — | 227,376.9 | — |
| `cataHand` | `shape=balanced` | 12,674.8 ± 124.5 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 19,209.0 ± 482.9 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 53,229.0 ± 2,310.4 | — | 164,848.4 | — |
| `cataHandBasis` | `shape=spine` | 172,856.0 ± 2,816.6 | — | 428,137.2 | — |
| `cataUntyped` | `shape=balanced` | 59,524.9 ± 516.9 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 110,803.0 ± 663.3 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 12,397.8 ± 302.2 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 97,811.3 ± 3,465.3 | — | 198,715.6 | — |
| `hyloFusedValue` | `shape=balanced` | 40,106.3 ± 325.9 | — | 98,285.9 | — |
| `hyloFusedValue` | `shape=spine` | 124,152.6 ± 2,793.0 | — | 227,361.0 | — |
| `hyloGeneric` | `shape=balanced` | 62,589.3 ± 577.8 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 167,182.6 ± 6,104.2 | — | 389,177.2 | — |
| `hyloHand` | `shape=balanced` | 11,321.2 ± 147.7 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 12,491.7 ± 92.6 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 93,185.8 ± 1,628.2 | — | 295,848.7 | — |
| `hyloUntyped` | `shape=spine` | 138,286.3 ± 1,617.3 | — | 741,729.0 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.5 ± 0.0 | 2.5 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 11.3 ± 0.2 | 28.0 ± 0.1 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.8 ± 0.2 | 64.6 ± 0.6 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.5 ± 0.0 | 3.5 ± 0.1 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 4,966.2 ± 120.9 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 539.4 ± 13.0 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 49.2 ± 0.6 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,910.5 ± 53.8 | 31,307.0 ± 400.0 | 12,312.3 | 162,565.0 |
| `FoldPrices` | `size=64` | 156.6 ± 1.0 | 2,073.8 ± 21.8 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 25.9 ± 0.2 | 325.4 ± 2.3 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,248.1 ± 294.5 | 33,389.6 ± 374.6 | 36,897.2 | 176,890.9 |
| `Modify` | `size=64` | 845.6 ± 8.4 | 1,806.4 ± 12.3 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 95.5 ± 1.0 | 285.5 ± 2.1 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 10.5 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 92.6 ± 1.4 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.2 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 63.8 ± 0.5 | — | 400.0 | — |
| `handDrillGet` | `-` | 13.9 ± 0.2 | — | 120.0 | — |
| `handDrillModify` | `-` | 88.3 ± 1.1 | — | 592.0 | — |
| `handServiceGet` | `-` | 13.8 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 74.8 ± 0.7 | — | 520.0 | — |

