# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `bba838f8417cfa482a86f58716dbb80b6060dc69` · date: `2026-12-10` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.2 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 14.7 ± 0.2 | 9.7 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 29.1 ± 0.9 | 23.9 ± 0.3 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 162.8 ± 4.2 | — | 720.0 | — |
| `ModifyCountry` | `-` | 302.2 ± 12.6 | — | 933.3 | — |
| `ModifyPartner` | `-` | 386.1 ± 10.8 | — | 989.3 | — |
| `ReadCountry` | `-` | 181.3 ± 5.8 | — | 520.0 | — |
| `ReadPartner` | `-` | 211.3 ± 5.0 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 332.0 ± 9.2 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,618.4 ± 42.5 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,969.3 ± 27.8 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 4,912.5 ± 70.3 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,659.1 ± 30.6 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 2,036.3 ± 20.5 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 943.8 ± 12.3 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 608.8 ± 10.8 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 408.9 ± 10.1 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 442.4 ± 23.3 | — | 1,565.3 | — |
| `confluentRecordReaderFresh` | `-` | 1,327.5 ± 16.6 | — | 3,685.3 | — |
| `freshDecodeRecord` | `-` | 1,297.1 ± 15.3 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 3.7 ± 0.2 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 54.9 ± 0.5 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 595.7 ± 15.4 | — | 568.0 | — |
| `handwritten_stream` | `-` | 160.3 ± 2.2 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 647.7 ± 26.7 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,889.7 ± 23.8 | — | 4,674.7 | — |
| `ClickToJson` | `-` | 2,059.8 ± 20.1 | — | 3,584.0 | — |
| `WideToAvro` | `-` | 870.3 ± 15.1 | — | 2,040.0 | — |
| `WideToJson` | `-` | 647.3 ± 19.1 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,355.8 ± 9.4 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,623.7 ± 24.2 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 964.4 ± 16.4 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,814.5 ± 27.4 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 392.4 ± 24.1 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 306.6 ± 17.3 | — | 640.0 | — |
| `circeStrictFull` | `-` | 367.6 ± 6.8 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.2 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 711.3 ± 5.4 | — | 2,432.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,197.8 ± 15.4 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 321.8 ± 5.4 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 1,202.2 ± 24.3 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 496.7 ± 10.7 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 701.4 ± 10.5 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 195.4 ± 3.4 | — | 832.0 | — |
| `decode_native` | `-` | 17.5 ± 0.1 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 189.2 ± 3.9 | — | 832.0 | — |
| `encode_bridged` | `-` | 254.1 ± 7.1 | — | 1,229.3 | — |
| `encode_native` | `-` | 12.6 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 251.1 ± 6.4 | — | 1,229.3 | — |
| `fieldGet_bridged` | `-` | 102.7 ± 1.2 | — | 432.0 | — |
| `fieldGet_native` | `-` | 104.4 ± 1.8 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 406.9 ± 11.3 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 175.5 ± 8.5 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.8 ± 0.1 | — | 72.0 | — |
| `FirstModify` | `-` | 9.7 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.8 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.3 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 22.2 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.0 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 21.5 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.5 ± 0.1 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 30.3 ± 0.4 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 42.9 ± 14.5 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.3 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.8 ± 0.1 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.3 ± 0.1 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.6 ± 0.4 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 16.1 ± 1.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 14.9 ± 0.2 | — | 56.0 | — |
| `modifyFDirect` | `-` | 8.1 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 120.2 ± 2.9 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 122.5 ± 1.0 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 120.3 ± 2.3 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 122.6 ± 0.5 | — | 472.0 | — |
| `modifyFExt` | `-` | 15.0 ± 0.1 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.5 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 30.4 ± 0.4 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 31.1 ± 0.3 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 24.6 ± 0.3 | — | 160.0 | — |
| `GetterRead` | `-` | 13.8 ± 0.2 | — | 48.0 | — |
| `Patch` | `-` | 11.2 ± 7.2 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.4 ± 0.4 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 21.8 ± 0.4 | — | 160.0 | — |
| `TransformFocus` | `-` | 870.6 ± 29.2 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,157.3 ± 19.3 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 948.2 ± 18.2 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.4 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 22.8 ± 0.1 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 23.2 ± 0.3 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 36.7 ± 0.5 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.8 ± 0.2 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.8 ± 0.2 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.9 ± 0.2 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 14.2 ± 0.2 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 20.7 ± 1.1 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 829.5 ± 13.3 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 982.9 ± 15.9 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,388.0 ± 16.7 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 4.8 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.8 ± 0.2 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.5 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 19.2 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.3 ± 0.2 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.5 ± 0.1 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.9 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.0 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 419.8 ± 3.2 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 437.8 ± 14.7 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 295.3 ± 9.0 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.9 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 18.6 ± 0.2 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 6.1 ± 0.1 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 573.6 ± 60.8 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 537.4 ± 11.6 | — | 744.0 | — |
| `encode_hand` | `-` | 142.6 ± 1.3 | — | 768.0 | — |
| `encode_positional` | `-` | 6,454.1 ± 43.7 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 7,888.4 ± 61.0 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 6.5 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 21.9 ± 0.2 | — | 184.0 | — |
| `buildLens6` | `-` | 39.4 ± 0.5 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 26.4 ± 0.3 | — | 240.0 | — |
| `condHand` | `-` | 1,071.3 ± 6.7 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,110.5 ± 30.9 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,145.1 ± 15.9 | — | 2,872.0 | — |
| `condOptHand` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 8.7 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 9.7 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 1,058.1 ± 24.2 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,123.4 ± 26.2 | — | 2,800.0 | — |
| `kitFusedModify` | `-` | 23.1 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.6 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.2 ± 0.2 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.5 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.3 ± 0.2 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.1 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.4 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 45.7 ± 0.8 | — | 72.0 | — |
| `reuseLens6` | `-` | 124.9 ± 1.4 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 45.5 ± 0.5 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,255.2 ± 21.2 | 1,274.0 ± 26.2 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 159.0 ± 2.0 | 158.0 ± 1.0 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 21.5 ± 0.1 | 21.0 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,145.2 ± 48.6 | 2,177.4 ± 23.4 | 12,312.3 | 12,312.4 |
| `FoldPrices` | `size=64` | 160.4 ± 1.1 | 163.5 ± 2.2 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 26.1 ± 0.3 | 26.9 ± 0.2 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `genPrismGetHit` | `-` | 2.1 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 2.9 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 2.9 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.1 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 2.9 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 2.5 ± 0.1 | — | 24.0 | — |
| `rawPrismGetHit` | `-` | 1.9 ± 0.1 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.5 ± 0.1 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 16.4 ± 0.2 | 8.6 ± 0.6 | 0.0 | 0.0 |
| `Get_6` | `-` | 28.8 ± 0.6 | 26.3 ± 1.8 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.6 ± 0.1 | 3.8 ± 0.1 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 3.3 ± 0.0 | 3.4 ± 0.1 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 418,325.3 ± 5,829.1 | — | 1,066,777.1 | — |
| `cModifyId` | `size=64` | 53,107.2 ± 1,239.4 | — | 136,294.0 | — |
| `cModifyId` | `size=8` | 8,661.0 ± 128.3 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 212,473.4 ± 3,240.7 | — | 797,980.4 | — |
| `cReadId` | `size=64` | 25,767.7 ± 226.2 | — | 101,336.7 | — |
| `cReadId` | `size=8` | 4,099.5 ± 123.2 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 210,474.6 ± 4,233.0 | — | 797,979.9 | — |
| `cReadStreet` | `size=64` | 26,128.6 ± 356.4 | — | 101,336.8 | — |
| `cReadStreet` | `size=8` | 4,216.5 ± 112.0 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 411,035.9 ± 10,018.4 | — | 1,066,698.9 | — |
| `cReplaceId` | `size=64` | 52,631.0 ± 1,307.1 | — | 136,245.6 | — |
| `cReplaceId` | `size=8` | 8,669.7 ± 209.7 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 349,609.1 ± 5,169.1 | — | 1,242,829.2 | — |
| `cSumPrices` | `size=64` | 42,359.8 ± 485.7 | — | 157,391.7 | — |
| `cSumPrices` | `size=8` | 6,351.2 ± 180.6 | — | 22,840.1 | — |
| `jMiss` | `size=512` | 179.4 ± 2.8 | — | 0.1 | — |
| `jMiss` | `size=64` | 183.7 ± 5.0 | — | 0.0 | — |
| `jMiss` | `size=8` | 178.2 ± 4.1 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 181.8 ± 8.7 | — | 0.1 | — |
| `jModifyAbsentLenient` | `size=64` | 184.0 ± 7.2 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 187.4 ± 7.7 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 195.3 ± 5.8 | — | 112.1 | — |
| `jModifyAbsentStrict` | `size=64` | 196.5 ± 6.2 | — | 112.0 | — |
| `jModifyAbsentStrict` | `size=8` | 193.9 ± 2.1 | — | 112.0 | — |
| `jModifyId` | `size=512` | 4,412.6 ± 179.1 | — | 41,921.3 | — |
| `jModifyId` | `size=64` | 553.0 ± 16.6 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 122.4 ± 2.8 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 46.3 ± 0.7 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 46.7 ± 0.9 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 46.7 ± 0.4 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 121,693.1 ± 1,314.6 | — | 144,450.7 | — |
| `jModifyPrices` | `size=64` | 16,653.5 ± 414.0 | — | 18,248.5 | — |
| `jModifyPrices` | `size=8` | 2,052.0 ± 23.6 | — | 2,640.0 | — |
| `jReadId` | `size=512` | 38.1 ± 1.0 | — | 48.0 | — |
| `jReadId` | `size=64` | 37.3 ± 1.0 | — | 48.0 | — |
| `jReadId` | `size=8` | 37.1 ± 0.5 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 197.0 ± 0.9 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 199.0 ± 4.2 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 200.9 ± 5.0 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 4,093.5 ± 99.1 | — | 41,889.2 | — |
| `jReplaceId` | `size=64` | 549.0 ± 17.0 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 122.5 ± 5.4 | — | 936.0 | — |
| `jSumPrices` | `size=512` | 90,639.1 ± 2,507.2 | — | 63,642.4 | — |
| `jSumPrices` | `size=64` | 11,333.0 ± 184.8 | — | 8,104.2 | — |
| `jSumPrices` | `size=8` | 1,506.6 ± 15.5 | — | 1,160.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 86.1 ± 0.5 | — | 320.0 | — |
| `MapDrillModify` | `-` | 39.4 ± 0.5 | — | 216.0 | — |
| `MapGet` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 65.2 ± 1.3 | — | 216.0 | — |
| `handEnvUse` | `-` | 85.4 ± 1.4 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 34.6 ± 0.6 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 63.8 ± 2.1 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.4 ± 0.2 | 4.9 ± 0.2 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 33.4 ± 0.3 | 31.0 ± 0.8 | 152.0 | 176.0 |
| `Replace` | `-` | 4.1 ± 0.1 | 4.2 ± 0.2 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 14,852.3 ± 864.7 | — | 43,035.9 | — |
| `Fold_powerEach` | `size=256` | 3,222.1 ± 75.0 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 377.4 ± 2.6 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 85.4 ± 0.8 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 53,156.5 ± 2,638.1 | — | 331,134.0 | — |
| `Modify_multiFocus` | `size=256` | 11,775.7 ± 223.7 | — | 76,112.8 | — |
| `Modify_multiFocus` | `size=32` | 1,419.4 ± 32.6 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 224.3 ± 3.2 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 35,285.8 ± 735.5 | — | 115,177.1 | — |
| `Modify_powerEach` | `size=256` | 8,429.3 ± 188.4 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 1,010.6 ± 11.6 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 203.2 ± 12.3 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,706.2 ± 195.9 | — | 65,578.3 | — |
| `naive_listMap` | `size=256` | 2,179.8 ± 80.1 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 255.2 ± 2.7 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 34.1 ± 0.5 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,044.5 ± 61.4 | — | 16,129.0 | — |
| `naive_sumQty` | `size=256` | 727.3 ± 40.2 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 58.8 ± 0.5 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 8.6 ± 0.3 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 33.1 ± 0.4 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 126.1 ± 1.8 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 9.6 ± 0.3 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 31.9 ± 0.8 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 29.8 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 8.5 ± 0.2 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 16.7 ± 0.4 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 160.0 ± 1.5 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.4 ± 0.2 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,123.4 ± 25.4 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,075.0 ± 26.5 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 20.3 ± 0.3 | 21.9 ± 0.4 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 45.5 ± 0.4 | 71.1 ± 0.5 | 136.0 | 304.0 |
| `Modify_6` | `-` | 111.0 ± 1.1 | 121.5 ± 1.3 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 41.5 ± 0.7 | 13.7 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 15.3 ± 0.2 | 16.4 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Replace_0` | `-` | 4.7 ± 0.1 | 4.0 ± 0.1 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 8.5 ± 0.3 | 8.1 ± 0.2 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 9.2 ± 0.2 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 16.7 ± 0.2 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 16.6 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 16.5 ± 0.2 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 31,308.4 ± 1,171.8 | — | 92,476.0 | — |
| `ModifyNames` | `size=64` | 3,803.5 ± 101.5 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 535.6 ± 21.5 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 35.6 ± 1.1 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 36.1 ± 1.7 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 35.2 ± 0.3 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 113.3 ± 2.3 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 111.7 ± 0.7 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 116.2 ± 7.9 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.8 ± 0.3 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.8 ± 0.3 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.8 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 35.3 ± 1.5 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 35.0 ± 0.5 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 34.9 ± 0.4 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 92,602.8 ± 779.9 | — | 382,773.7 | — |
| `monocleModifyNames` | `size=64` | 9,059.0 ± 99.9 | — | 39,840.3 | — |
| `monocleModifyNames` | `size=8` | 1,408.5 ± 15.6 | — | 5,405.3 | — |
| `monocleModifyStreet` | `size=512` | 45,972.0 ± 1,071.7 | — | 169,079.4 | — |
| `monocleModifyStreet` | `size=64` | 6,023.3 ± 61.2 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 915.8 ± 23.9 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 25,219.8 ± 412.9 | — | 69,784.0 | — |
| `monocleReadStreet` | `size=64` | 3,228.0 ± 29.9 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 479.9 ± 4.2 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 59,560.0 ± 1,533.8 | — | 226,296.2 | — |
| `naiveModifyNames` | `size=64` | 7,641.6 ± 67.1 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 1,102.8 ± 14.7 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 46,853.6 ± 740.1 | — | 169,057.3 | — |
| `naiveModifyStreet` | `size=64` | 6,062.4 ± 89.7 | — | 20,872.2 | — |
| `naiveModifyStreet` | `size=8` | 926.5 ± 20.2 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 25,192.0 ± 319.7 | — | 69,783.5 | — |
| `naiveReadStreet` | `size=64` | 3,243.6 ± 30.1 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 482.1 ± 5.3 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 266,309.3 ± 3,876.3 | — | 618,143.0 | — |
| `Names` | `size=64` | 32,619.8 ± 739.2 | — | 79,283.6 | — |
| `Names` | `size=8` | 4,493.4 ± 61.0 | — | 10,784.1 | — |
| `Street` | `size=512` | 1,083.9 ± 53.3 | — | 2,720.9 | — |
| `Street` | `size=64` | 1,084.8 ± 14.1 | — | 2,720.1 | — |
| `Street` | `size=8` | 1,070.7 ± 16.0 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 1,056.9 ± 19.3 | — | 2,672.8 | — |
| `StreetCreate` | `size=64` | 1,048.5 ± 38.4 | — | 2,672.1 | — |
| `StreetCreate` | `size=8` | 1,009.9 ± 11.8 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 75.5 ± 0.4 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 76.1 ± 1.1 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 76.5 ± 1.6 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 33.5 ± 0.4 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 33.2 ± 0.7 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 33.3 ± 0.4 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,004.8 ± 25.0 | — | 2,688.8 | — |
| `StreetPlace` | `size=64` | 1,028.1 ± 35.1 | — | 2,688.1 | — |
| `StreetPlace` | `size=8` | 1,010.2 ± 11.6 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 32.6 ± 0.9 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 32.3 ± 1.1 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 32.2 ± 0.7 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 35.8 ± 0.5 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 35.2 ± 1.1 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 35.6 ± 0.4 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 45.9 ± 0.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=64` | 46.0 ± 0.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 45.8 ± 0.4 | — | 232.0 | — |
| `directNames` | `size=512` | 253,024.1 ± 4,822.1 | — | 609,900.3 | — |
| `directNames` | `size=64` | 31,257.7 ± 762.2 | — | 77,188.2 | — |
| `directNames` | `size=8` | 4,150.1 ± 57.1 | — | 10,616.1 | — |
| `directStreet` | `size=512` | 1,052.3 ± 19.2 | — | 2,728.8 | — |
| `directStreet` | `size=64` | 1,062.2 ± 15.1 | — | 2,728.1 | — |
| `directStreet` | `size=8` | 1,094.2 ± 41.4 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 248,473.2 ± 7,014.6 | — | 610,039.5 | — |
| `hcursorNames` | `size=64` | 30,675.6 ± 538.0 | — | 77,846.1 | — |
| `hcursorNames` | `size=8` | 4,253.0 ± 83.1 | — | 10,832.1 | — |
| `hcursorStreet` | `size=512` | 1,133.7 ± 19.1 | — | 3,032.9 | — |
| `hcursorStreet` | `size=64` | 1,140.0 ± 31.6 | — | 3,032.1 | — |
| `hcursorStreet` | `size=8` | 1,127.2 ± 32.3 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 230,077.8 ± 2,762.2 | — | 1,121,802.2 | — |
| `monocleNames` | `size=64` | 24,084.0 ± 385.8 | — | 132,443.1 | — |
| `monocleNames` | `size=8` | 3,741.0 ± 45.9 | — | 19,499.3 | — |
| `monocleStreet` | `size=512` | 192,375.4 ± 9,482.5 | — | 908,066.6 | — |
| `monocleStreet` | `size=64` | 21,614.2 ± 111.8 | — | 113,148.8 | — |
| `monocleStreet` | `size=8` | 3,253.7 ± 37.1 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 196,705.1 ± 3,196.1 | — | 965,301.6 | — |
| `naiveNames` | `size=64` | 22,880.6 ± 367.1 | — | 120,859.0 | — |
| `naiveNames` | `size=8` | 3,418.5 ± 30.1 | — | 17,850.8 | — |
| `naiveStreet` | `size=512` | 186,497.0 ± 6,637.2 | — | 908,068.0 | — |
| `naiveStreet` | `size=64` | 21,267.9 ± 678.6 | — | 113,458.1 | — |
| `naiveStreet` | `size=8` | 3,253.6 ± 29.1 | — | 17,082.8 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 4,336.4 ± 107.3 | — | 42,027.8 | — |
| `ModifyStreet` | `size=64` | 703.7 ± 9.4 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 312.8 ± 3.4 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 200.3 ± 2.8 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 200.3 ± 5.8 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 199.3 ± 4.4 | — | 128.0 | — |
| `SumPrices` | `size=512` | 88,501.5 ± 1,969.3 | — | 63,696.8 | — |
| `SumPrices` | `size=64` | 11,522.8 ± 369.5 | — | 8,105.2 | — |
| `SumPrices` | `size=8` | 1,517.1 ± 12.0 | — | 1,160.0 | — |
| `monocleModifyStreet` | `size=512` | 167,228.4 ± 1,789.6 | — | 333,538.4 | — |
| `monocleModifyStreet` | `size=64` | 20,405.2 ± 414.4 | — | 30,082.1 | — |
| `monocleModifyStreet` | `size=8` | 3,049.1 ± 30.8 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 95,088.8 ± 1,234.5 | — | 193,233.4 | — |
| `monocleReadStreet` | `size=64` | 12,030.6 ± 257.2 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,776.6 ± 12.1 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 427,749.5 ± 3,738.0 | — | 1,178,447.9 | — |
| `monocleSumPrices` | `size=64` | 16,023.2 ± 233.7 | — | 45,825.6 | — |
| `monocleSumPrices` | `size=8` | 2,399.5 ± 27.1 | — | 6,448.1 | — |
| `naiveModifyStreet` | `size=512` | 167,646.4 ± 2,079.4 | — | 333,573.4 | — |
| `naiveModifyStreet` | `size=64` | 19,955.8 ± 220.4 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,058.2 ± 31.2 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 97,760.0 ± 2,905.4 | — | 193,235.7 | — |
| `naiveReadStreet` | `size=64` | 12,046.6 ± 138.7 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,796.9 ± 27.2 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 100,611.7 ± 662.4 | — | 230,126.1 | — |
| `naiveSumPrices` | `size=64` | 12,749.3 ± 246.1 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,927.1 ± 46.6 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 36,508.5 ± 215.2 | — | 792.5 | — |
| `nativeReadStreet` | `size=64` | 5,228.6 ± 147.6 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 986.8 ± 16.5 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 75,973.8 ± 1,424.2 | — | 147,839.7 | — |
| `nativeSumPrices` | `size=64` | 9,379.2 ± 115.9 | — | 18,721.1 | — |
| `nativeSumPrices` | `size=8` | 1,401.2 ± 14.0 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,596.3 ± 21.3 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 291.6 ± 4.1 | — | 568.0 | — |
| `EachModify` | `size=8` | 46.5 ± 0.4 | — | 120.0 | — |
| `handMap` | `size=512` | 1,853.8 ± 17.7 | — | 8,248.0 | — |
| `handMap` | `size=64` | 201.8 ± 2.4 | — | 296.0 | — |
| `handMap` | `size=8` | 23.6 ± 0.4 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 110,764.0 ± 1,507.9 | — | 491,612.2 | — |
| `EverywhereVarName` | `n=512` | 13,695.8 ± 116.3 | — | 61,449.4 | — |
| `EverywhereVarName` | `n=64` | 1,705.2 ± 18.0 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 140,166.6 ± 1,823.2 | — | 568,102.0 | — |
| `EverywhereVarNameGeneric` | `n=512` | 20,969.8 ± 343.4 | — | 76,482.1 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,137.2 ± 30.4 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 99,400.2 ± 1,981.2 | — | 409,792.3 | — |
| `TransformCDeep` | `n=512` | 8,614.2 ± 82.3 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 1,024.4 ± 12.3 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 105,284.6 ± 2,487.6 | — | 458,780.6 | — |
| `TransformCExpr` | `n=512` | 12,837.0 ± 98.8 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,576.5 ± 15.3 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 99,213.2 ± 950.2 | — | 397,632.2 | — |
| `TransformDeep` | `n=512` | 7,760.5 ± 124.2 | — | 20,520.8 | — |
| `TransformDeep` | `n=64` | 734.3 ± 18.7 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 90,256.8 ± 1,809.7 | 164,688.6 ± 1,808.1 | 360,513.7 | 753,735.9 |
| `TransformExpr` | `n=512` | 11,618.0 ± 161.6 | 15,381.1 ± 92.7 | 45,057.2 | 69,585.6 |
| `TransformExpr` | `n=64` | 1,376.4 ± 17.1 | 2,537.8 ± 47.0 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 166,602.6 ± 2,177.5 | — | 801,177.3 | — |
| `TransformMDeep` | `n=512` | 18,550.5 ± 205.5 | — | 84,209.9 | — |
| `TransformMDeep` | `n=64` | 1,824.6 ± 37.2 | — | 7,181.4 | — |
| `TransformMExpr` | `n=4096` | 155,091.9 ± 2,850.4 | 185,341.9 ± 15,246.2 | 638,656.9 | 861,910.9 |
| `TransformMExpr` | `n=512` | 20,939.0 ± 297.1 | 25,239.7 ± 200.9 | 89,735.5 | 104,658.6 |
| `TransformMExpr` | `n=64` | 2,368.5 ± 25.9 | 3,159.5 ± 45.3 | 9,744.0 | 13,008.1 |
| `UniverseDeep` | `n=4096` | 89,568.6 ± 1,213.0 | — | 360,689.2 | — |
| `UniverseDeep` | `n=512` | 10,821.6 ± 193.5 | — | 45,185.1 | — |
| `UniverseDeep` | `n=64` | 1,722.8 ± 11.7 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 79,355.4 ± 3,021.8 | 3,102,869.0 ± 275,935.7 | 295,033.8 | 4,687,934.6 |
| `UniverseExpr` | `n=512` | 11,190.4 ± 213.2 | 207,873.5 ± 7,277.2 | 36,929.1 | 475,013.2 |
| `UniverseExpr` | `n=64` | 1,280.1 ± 33.8 | 17,607.6 ± 99.1 | 4,640.0 | 45,424.3 |
| `UniverseJson` | `n=4096` | 199,279.3 ± 2,171.5 | 3,409,756.0 ± 145,096.0 | 393,401.0 | 6,490,020.1 |
| `UniverseJson` | `n=512` | 23,346.9 ± 544.9 | 245,799.9 ± 5,882.8 | 49,194.4 | 699,921.1 |
| `UniverseJson` | `n=64` | 2,976.3 ± 64.1 | 23,003.8 ± 508.4 | 6,152.1 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 42,349.0 ± 492.6 | — | 163,886.8 | — |
| `visitorTransformDeep` | `n=512` | 4,949.7 ± 54.3 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 440.8 ± 7.4 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 64,938.0 ± 601.7 | — | 360,471.3 | — |
| `visitorTransformExpr` | `n=512` | 7,619.9 ± 81.1 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 982.2 ± 16.9 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 53,437.3 ± 836.6 | — | 229,446.9 | — |
| `visitorTransformMDeep` | `n=512` | 6,326.4 ± 60.2 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 588.1 ± 5.7 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 89,596.7 ± 416.6 | — | 447,865.2 | — |
| `visitorTransformMExpr` | `n=512` | 10,253.0 ± 42.3 | — | 50,489.1 | — |
| `visitorTransformMExpr` | `n=64` | 1,362.8 ± 16.7 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 55,377.4 ± 566.8 | — | 196,704.3 | — |
| `visitorUniverseDeep` | `n=512` | 6,563.0 ± 102.4 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 752.0 ± 5.1 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 53,377.8 ± 428.2 | — | 196,654.9 | — |
| `visitorUniverseExpr` | `n=512` | 6,542.4 ± 47.1 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 802.6 ± 3.9 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 103,243.2 ± 1,633.7 | — | 196,707.1 | — |
| `visitorUniverseJson` | `n=512` | 9,270.6 ± 98.7 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,357.8 ± 12.0 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.8 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.7 ± 0.1 | — | 64.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.6 ± 0.1 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 8.2 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,457.1 ± 188.5 | — | 41,413.9 | — |
| `Modify_powerEach` | `size=16` | 260.5 ± 3.7 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 3,059.9 ± 54.4 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 123.8 ± 0.8 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 53,020.7 ± 1,908.6 | — | 164,374.4 | — |
| `Modify_powerEach` | `size=64` | 794.3 ± 8.0 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 61,802.5 ± 801.5 | — | 279,434.1 | — |
| `monocle_powerEach` | `size=16` | 610.7 ± 4.5 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 21,987.1 ± 301.3 | — | 107,331.9 | — |
| `monocle_powerEach` | `size=4` | 211.6 ± 2.1 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 184,007.9 ± 4,900.0 | — | 967,851.6 | — |
| `monocle_powerEach` | `size=64` | 2,193.8 ± 25.1 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 6,792.5 ± 56.6 | — | 28,731.2 | — |
| `naive_powerEach` | `size=16` | 101.5 ± 0.5 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,633.9 ± 15.4 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 25.2 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 27,301.8 ± 538.6 | — | 114,788.5 | — |
| `naive_powerEach` | `size=64` | 399.1 ± 2.0 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 74,433.9 ± 1,100.2 | — | 210,631.5 | — |
| `Modify_nested` | `size=16` | 1,469.1 ± 20.8 | — | 4,744.1 | — |
| `Modify_nested` | `size=256` | 17,782.6 ± 219.0 | — | 53,763.2 | — |
| `Modify_nested` | `size=4` | 687.0 ± 6.8 | — | 2,216.0 | — |
| `Modify_nested` | `size=64` | 4,718.8 ± 86.9 | — | 14,669.9 | — |
| `monocle_nested` | `size=1024` | 258,350.6 ± 5,168.5 | — | 1,118,870.3 | — |
| `monocle_nested` | `size=16` | 2,651.8 ± 46.3 | — | 15,722.8 | — |
| `monocle_nested` | `size=256` | 94,904.8 ± 2,438.8 | — | 430,209.4 | — |
| `monocle_nested` | `size=4` | 1,283.9 ± 112.9 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 8,959.4 ± 196.0 | — | 58,859.6 | — |
| `naive_nested` | `size=1024` | 22,384.2 ± 323.0 | — | 115,072.9 | — |
| `naive_nested` | `size=16` | 370.7 ± 3.7 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,344.5 ± 44.6 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 127.8 ± 2.9 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,352.3 ± 16.6 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,350.3 ± 19.2 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 23,037.0 ± 279.2 | — | 104,675.0 | — |
| `Modify_sparse` | `size=32` | 359.3 ± 12.3 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,737.8 ± 22.2 | — | 24,785.6 | — |
| `Modify_sparse` | `size=8` | 119.3 ± 1.4 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,990.9 ± 253.5 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 105,782.2 ± 915.0 | — | 523,145.8 | — |
| `monocle_sparse` | `size=32` | 1,076.9 ± 22.7 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 33,874.3 ± 584.5 | — | 166,686.2 | — |
| `monocle_sparse` | `size=8` | 351.9 ± 5.5 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 290.6 ± 3.9 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 5,079.9 ± 55.3 | — | 24,612.2 | — |
| `naive_sparse` | `size=32` | 74.9 ± 1.1 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,172.8 ± 12.0 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 25.1 ± 0.2 | — | 128.0 | — |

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
| `ReverseGet_0` | `-` | 2.6 ± 0.3 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 19.5 ± 0.2 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 34.3 ± 0.3 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.4 ± 0.1 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 7.0 ± 0.4 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 11.9 ± 0.5 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 96,025.3 ± 1,387.8 | — | 589,712.7 | — |
| `Cata` | `-` | 59,805.6 ± 834.3 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 64,528.3 ± 434.1 | — | 327,656.5 | — |
| `DerivedCata` | `-` | 55,320.0 ± 422.6 | — | 164,848.4 | — |
| `Hylo` | `-` | 90,674.7 ± 886.5 | — | 295,848.6 | — |
| `TypedAna` | `-` | 65,018.2 ± 1,305.7 | — | 327,656.5 | — |
| `TypedAnaMEval` | `-` | 338,575.9 ± 1,651.4 | — | 820,450.4 | — |
| `TypedAnaMId` | `-` | 233,430.7 ± 2,402.5 | — | 328,785.6 | — |
| `TypedAnaMOption` | `-` | 232,793.1 ± 12,925.8 | — | 328,801.6 | — |
| `TypedApo` | `-` | 96,638.7 ± 459.9 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 543,447.3 ± 2,385.4 | — | 2,131,011.9 | — |
| `TypedApoMId` | `-` | 271,580.1 ± 4,929.2 | — | 590,897.9 | — |
| `TypedApoMOption` | `-` | 265,731.4 ± 1,143.3 | — | 590,913.9 | — |
| `TypedCata` | `-` | 54,890.0 ± 443.1 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 337,328.8 ± 1,760.6 | — | 625,010.4 | — |
| `TypedCataMId` | `-` | 227,498.4 ± 1,083.0 | — | 165,977.6 | — |
| `TypedCataMOption` | `-` | 241,157.5 ± 13,073.6 | — | 165,993.7 | — |
| `TypedElgot` | `-` | 55,967.8 ± 534.5 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 394,247.9 ± 5,952.5 | — | 919,722.8 | — |
| `TypedElgotMId` | `-` | 232,152.9 ± 2,536.7 | — | 231,497.6 | — |
| `TypedElgotMOption` | `-` | 239,538.3 ± 2,793.8 | — | 231,513.7 | — |
| `TypedFutu` | `-` | 98,489.7 ± 1,191.4 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 364,049.2 ± 3,964.0 | — | 940,586.6 | — |
| `TypedFutuMId` | `-` | 255,918.4 ± 2,624.7 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 254,951.4 ± 3,731.9 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 76,311.7 ± 5,583.3 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 532,414.1 ± 4,921.8 | — | 2,099,379.8 | — |
| `TypedHistoMId` | `-` | 267,427.6 ± 4,184.4 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 266,953.4 ± 5,322.6 | — | 460,857.9 | — |
| `TypedHylo` | `-` | 74,864.0 ± 1,094.4 | — | 328,664.5 | — |
| `TypedHyloMEval` | `-` | 459,720.0 ± 6,297.5 | — | 1,083,579.3 | — |
| `TypedHyloMId` | `-` | 266,630.3 ± 3,658.1 | — | 165,977.9 | — |
| `TypedHyloMOption` | `-` | 272,062.3 ± 4,107.3 | — | 165,993.9 | — |
| `TypedMutu` | `-` | 84,468.9 ± 1,156.4 | — | 362,440.6 | — |
| `TypedPara` | `-` | 76,415.8 ± 1,249.3 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 523,171.7 ± 8,820.4 | — | 2,001,099.8 | — |
| `TypedParaMId` | `-` | 246,264.0 ± 8,387.9 | — | 362,561.7 | — |
| `TypedParaMOption` | `-` | 248,525.5 ± 2,770.7 | — | 362,577.8 | — |
| `TypedZygo` | `-` | 106,388.2 ± 765.8 | — | 526,256.8 | — |
| `drosteAna` | `-` | 47,212.4 ± 538.9 | — | 327,632.3 | — |
| `drosteCata` | `-` | 38,432.4 ± 347.0 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 63,970.1 ± 615.5 | — | 328,640.5 | — |
| `handAna` | `-` | 21,380.9 ± 202.8 | — | 163,816.2 | — |
| `handCata` | `-` | 12,663.2 ± 100.6 | — | 0.1 | — |
| `handHylo` | `-` | 10,247.9 ± 608.9 | — | 0.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.6 ± 0.1 | 2.6 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 11.5 ± 0.2 | 28.9 ± 0.5 | 72.0 | 168.0 |
| `Modify_6` | `-` | 24.1 ± 0.6 | 65.8 ± 1.6 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.9 ± 0.1 | 3.9 ± 0.1 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,152.1 ± 183.5 | — | 20,224.8 | — |
| `FoldNested` | `size=64` | 538.7 ± 3.2 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 49.9 ± 0.6 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,912.0 ± 48.0 | 31,949.0 ± 369.0 | 12,312.3 | 162,565.1 |
| `FoldPrices` | `size=64` | 162.7 ± 2.1 | 2,146.1 ± 31.9 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 26.8 ± 0.8 | 330.5 ± 2.1 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,438.2 ± 361.4 | 34,001.6 ± 332.9 | 36,897.2 | 176,891.6 |
| `Modify` | `size=64` | 852.9 ± 8.4 | 1,909.1 ± 26.1 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 96.0 ± 1.0 | 288.6 ± 3.0 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 11.2 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 92.8 ± 1.0 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.2 ± 0.1 | — | 0.0 | — |
| `ServiceReplace` | `-` | 64.6 ± 0.8 | — | 400.0 | — |
| `handDrillGet` | `-` | 14.4 ± 0.2 | — | 120.0 | — |
| `handDrillModify` | `-` | 90.2 ± 1.0 | — | 592.0 | — |
| `handServiceGet` | `-` | 14.3 ± 0.2 | — | 120.0 | — |
| `handServiceReplace` | `-` | 76.3 ± 1.3 | — | 520.0 | — |

