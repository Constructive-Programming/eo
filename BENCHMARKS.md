# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `81d82e77bf3904bc83e3a1d8d8b7a1f4111aca85` · date: `2026-12-02` · jdk: `temurin-21` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.3 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 15.5 ± 0.2 | 10.3 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 29.3 ± 0.3 | 25.2 ± 0.7 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.1 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.1 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 155.3 ± 1.0 | — | 720.0 | — |
| `ModifyCountry` | `-` | 284.8 ± 4.1 | — | 928.0 | — |
| `ModifyPartner` | `-` | 354.9 ± 5.6 | — | 989.3 | — |
| `ReadCountry` | `-` | 183.2 ± 2.0 | — | 520.0 | — |
| `ReadPartner` | `-` | 206.5 ± 3.1 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 316.2 ± 13.4 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,610.3 ± 27.5 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 3,028.5 ± 54.6 | — | 8,696.1 | — |
| `naivePassthroughPayload` | `-` | 4,919.5 ± 68.1 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,615.7 ± 23.6 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 2,001.0 ± 16.4 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 868.7 ± 14.1 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 569.4 ± 4.1 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 413.2 ± 3.3 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 464.1 ± 27.0 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,300.5 ± 16.4 | — | 3,696.0 | — |
| `freshDecodeRecord` | `-` | 1,264.7 ± 7.2 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeToAny` | `-` | 55.3 ± 0.3 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 595.9 ± 7.5 | — | 568.0 | — |
| `handwritten_stream` | `-` | 156.5 ± 0.7 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 668.1 ± 57.5 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,905.7 ± 41.4 | — | 4,664.0 | — |
| `ClickToJson` | `-` | 2,509.2 ± 26.9 | — | 3,968.0 | — |
| `WideToAvro` | `-` | 722.8 ± 14.0 | — | 2,040.0 | — |
| `WideToJson` | `-` | 594.5 ± 22.0 | — | 1,472.0 | — |
| `naiveClickToAvro` | `-` | 1,300.2 ± 16.0 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,653.8 ± 19.7 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 899.5 ± 8.5 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,759.2 ± 19.7 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 354.3 ± 5.0 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 315.8 ± 9.8 | — | 754.7 | — |
| `circeStrictFull` | `-` | 351.3 ± 2.8 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.1 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 642.4 ± 14.9 | — | 2,458.7 | — |
| `jsoniterDefaultsFull` | `-` | 1,124.8 ± 15.3 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 317.1 ± 2.9 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 1,093.7 ± 13.1 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 405.0 ± 15.0 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 694.7 ± 30.3 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 188.7 ± 1.4 | — | 832.0 | — |
| `decode_native` | `-` | 17.4 ± 0.2 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 182.9 ± 1.4 | — | 832.0 | — |
| `encode_bridged` | `-` | 225.1 ± 7.6 | — | 1,218.7 | — |
| `encode_native` | `-` | 12.5 ± 0.0 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 225.1 ± 6.4 | — | 1,218.7 | — |
| `fieldGet_bridged` | `-` | 100.9 ± 1.0 | — | 432.0 | — |
| `fieldGet_native` | `-` | 101.9 ± 1.1 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 350.9 ± 6.1 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 169.5 ± 2.4 | — | 600.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 21.1 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 21.4 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 21.0 ± 0.0 | — | 0.0 | — |
| `foldMapDirect` | `-` | 20.9 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.3 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 4.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 30.7 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 37.2 ± 0.3 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.1 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 4.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 4.0 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 8.8 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.9 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 15.4 ± 0.0 | — | 56.0 | — |
| `modifyFDirect` | `-` | 8.7 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 121.0 ± 1.9 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 123.8 ± 1.0 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 118.6 ± 1.8 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 122.9 ± 0.9 | — | 472.0 | — |
| `modifyFExt` | `-` | 15.7 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.3 ± 0.0 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 27.0 ± 0.2 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 35.7 ± 0.8 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 26.7 ± 0.4 | — | 160.0 | — |
| `GetterRead` | `-` | 13.5 ± 0.3 | — | 48.0 | — |
| `Patch` | `-` | 6.9 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.7 ± 0.1 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 22.2 ± 0.2 | — | 160.0 | — |
| `TransformFocus` | `-` | 837.9 ± 5.1 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,157.6 ± 11.3 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 869.5 ± 7.2 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 9.0 ± 0.0 | — | 48.0 | — |
| `TransformImage` | `-` | 23.8 ± 0.2 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 24.8 ± 0.4 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 37.5 ± 0.1 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 29.7 ± 0.5 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 14.2 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 4.8 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.8 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 21.9 ± 0.1 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 823.7 ± 5.3 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 981.4 ± 24.9 | — | 6,266.7 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,386.8 ± 16.1 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 4.8 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 27.7 ± 0.3 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.1 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 20.6 ± 0.6 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.9 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 4.8 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 2.0 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.0 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 484.5 ± 4.2 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 406.8 ± 1.0 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 270.7 ± 2.1 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 4.9 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 19.2 ± 0.2 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 5.5 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 594.6 ± 20.6 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 589.9 ± 12.6 | — | 744.0 | — |
| `encode_hand` | `-` | 142.5 ± 1.8 | — | 768.0 | — |
| `encode_positional` | `-` | 6,654.2 ± 53.2 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 8,062.6 ± 45.9 | — | 28,408.1 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 5.1 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 21.9 ± 0.0 | — | 184.0 | — |
| `buildLens6` | `-` | 40.7 ± 0.1 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 26.3 ± 0.0 | — | 240.0 | — |
| `kitFusedModify` | `-` | 24.4 ± 0.3 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.4 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 30.6 ± 0.4 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.7 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.6 ± 0.1 | — | 112.0 | — |
| `reuseLeaf` | `-` | 2.9 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.6 ± 0.2 | — | 40.0 | — |
| `reuseLens3` | `-` | 48.6 ± 0.6 | — | 72.0 | — |
| `reuseLens6` | `-` | 135.7 ± 1.5 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 47.8 ± 0.3 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,353.5 ± 10.4 | 1,348.4 ± 12.2 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 161.5 ± 1.7 | 161.2 ± 0.6 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 20.9 ± 0.1 | 20.6 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,356.8 ± 59.2 | 2,360.6 ± 37.1 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 153.4 ± 0.5 | 153.3 ± 0.6 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 21.3 ± 0.3 | 21.1 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 3.7 ± 0.1 | — | 24.0 | — |
| `genPrismGetHit` | `-` | 2.1 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.1 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 3.0 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 2.6 ± 0.0 | — | 24.0 | — |
| `rawPrismGetHit` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 2.3 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.9 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 18.0 ± 0.1 | 9.3 ± 0.2 | 0.0 | 0.0 |
| `Get_6` | `-` | 31.9 ± 0.3 | 25.1 ± 0.4 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.9 ± 0.0 | 0.6 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 3.7 ± 0.0 | 3.9 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 3.3 ± 0.0 | 3.5 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 425,919.0 ± 6,479.5 | — | 1,066,766.7 | — |
| `cModifyId` | `size=64` | 54,942.5 ± 682.8 | — | 136,294.2 | — |
| `cModifyId` | `size=8` | 9,111.0 ± 172.1 | — | 20,936.1 | — |
| `cReadId` | `size=512` | 210,414.4 ± 1,927.0 | — | 797,931.8 | — |
| `cReadId` | `size=64` | 26,772.0 ± 336.4 | — | 101,295.8 | — |
| `cReadId` | `size=8` | 4,083.8 ± 50.4 | — | 15,568.0 | — |
| `cReadStreet` | `size=512` | 210,541.7 ± 1,431.3 | — | 797,931.9 | — |
| `cReadStreet` | `size=64` | 26,811.5 ± 145.9 | — | 101,295.5 | — |
| `cReadStreet` | `size=8` | 4,117.6 ± 48.5 | — | 15,568.0 | — |
| `cReplaceId` | `size=512` | 427,765.4 ± 4,828.3 | — | 1,066,715.2 | — |
| `cReplaceId` | `size=64` | 59,319.7 ± 3,674.7 | — | 136,247.6 | — |
| `cReplaceId` | `size=8` | 9,139.2 ± 211.7 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 346,952.0 ± 4,831.6 | — | 1,240,738.7 | — |
| `cSumPrices` | `size=64` | 42,838.7 ± 458.8 | — | 156,998.3 | — |
| `cSumPrices` | `size=8` | 6,213.1 ± 137.4 | — | 22,720.1 | — |
| `jMiss` | `size=512` | 189.8 ± 5.4 | — | 0.1 | — |
| `jMiss` | `size=64` | 189.5 ± 5.1 | — | 0.0 | — |
| `jMiss` | `size=8` | 189.5 ± 0.7 | — | 0.0 | — |
| `jModifyId` | `size=512` | 3,057.3 ± 11.8 | — | 41,920.9 | — |
| `jModifyId` | `size=64` | 283.9 ± 6.3 | — | 5,336.0 | — |
| `jModifyId` | `size=8` | 103.4 ± 2.3 | — | 976.0 | — |
| `jReadId` | `size=512` | 37.9 ± 2.4 | — | 56.0 | — |
| `jReadId` | `size=64` | 37.3 ± 2.2 | — | 56.0 | — |
| `jReadId` | `size=8` | 38.5 ± 2.4 | — | 64.0 | — |
| `jReadStreet` | `size=512` | 208.7 ± 2.5 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 206.6 ± 2.7 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 207.0 ± 1.8 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 3,046.4 ± 11.6 | — | 41,888.9 | — |
| `jReplaceId` | `size=64` | 276.0 ± 5.9 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 104.0 ± 10.4 | — | 936.0 | — |
| `jSumPrices` | `size=512` | 91,526.0 ± 1,809.5 | — | 63,657.6 | — |
| `jSumPrices` | `size=64` | 11,403.0 ± 112.4 | — | 8,120.3 | — |
| `jSumPrices` | `size=8` | 1,518.1 ± 6.6 | — | 1,176.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 85.4 ± 1.8 | — | 320.0 | — |
| `MapDrillModify` | `-` | 41.9 ± 0.5 | — | 216.0 | — |
| `MapGet` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 70.1 ± 1.3 | — | 216.0 | — |
| `handEnvUse` | `-` | 83.7 ± 0.5 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 37.5 ± 0.3 | — | 216.0 | — |
| `handMapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 66.4 ± 0.7 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.0 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 4.1 ± 0.0 | 4.4 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 37.0 ± 0.1 | 30.8 ± 0.2 | 152.0 | 176.0 |
| `Replace` | `-` | 3.5 ± 0.0 | 3.4 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 16,687.8 ± 983.8 | — | 43,036.3 | — |
| `Fold_powerEach` | `size=256` | 3,556.2 ± 105.7 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 386.8 ± 6.4 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 78.1 ± 0.7 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 54,690.5 ± 440.5 | — | 331,098.1 | — |
| `Modify_multiFocus` | `size=256` | 12,771.5 ± 98.1 | — | 76,112.9 | — |
| `Modify_multiFocus` | `size=32` | 1,385.9 ± 10.3 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 207.1 ± 1.8 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 38,116.3 ± 692.3 | — | 115,177.9 | — |
| `Modify_powerEach` | `size=256` | 9,022.5 ± 51.5 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 1,027.9 ± 6.0 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 185.8 ± 1.0 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 9,798.6 ± 73.3 | — | 65,578.5 | — |
| `naive_listMap` | `size=256` | 2,437.1 ± 12.6 | — | 16,424.2 | — |
| `naive_listMap` | `size=32` | 268.3 ± 1.8 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 34.8 ± 0.3 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,888.8 ± 127.3 | — | 16,129.3 | — |
| `naive_sumQty` | `size=256` | 883.1 ± 62.4 | — | 3,840.1 | — |
| `naive_sumQty` | `size=32` | 64.5 ± 0.4 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 7.2 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 35.4 ± 0.4 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 133.3 ± 1.0 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 8.6 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 27.2 ± 0.2 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 33.2 ± 0.1 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 8.1 ± 0.0 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 14.9 ± 0.1 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 161.3 ± 1.3 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 47.4 ± 0.2 | — | 184.0 | — |
| `buildAndUse` | `-` | 1,059.6 ± 23.8 | — | 2,888.0 | — |
| `reuseUse` | `-` | 992.3 ± 14.2 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 21.5 ± 0.1 | 23.0 ± 0.1 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.1 ± 0.0 | 1.4 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 48.0 ± 0.9 | 68.1 ± 0.8 | 136.0 | 304.0 |
| `Modify_6` | `-` | 119.5 ± 1.2 | 115.1 ± 4.7 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 39.7 ± 0.3 | 14.5 ± 0.0 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 16.4 ± 0.1 | 16.7 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.5 ± 0.0 | 0.0 | 0.0 |
| `Replace_0` | `-` | 4.5 ± 0.0 | 3.7 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 7.6 ± 0.1 | 7.6 ± 0.0 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 7.4 ± 0.0 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyNames` | `size=512` | 44,436.5 ± 866.4 | — | 169,667.8 | — |
| `ModifyNames` | `size=64` | 5,953.1 ± 44.9 | — | 20,794.9 | — |
| `ModifyNames` | `size=8` | 689.1 ± 13.9 | — | 2,597.3 | — |
| `ModifyStreet` | `size=512` | 124.7 ± 1.3 | — | 344.0 | — |
| `ModifyStreet` | `size=64` | 127.6 ± 4.6 | — | 344.0 | — |
| `ModifyStreet` | `size=8` | 126.8 ± 2.8 | — | 344.0 | — |
| `ReadStreet` | `size=512` | 34.8 ± 0.4 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 34.9 ± 0.5 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 34.9 ± 0.5 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 93,767.3 ± 842.7 | — | 382,773.6 | — |
| `monocleModifyNames` | `size=64` | 9,540.7 ± 62.4 | — | 39,848.3 | — |
| `monocleModifyNames` | `size=8` | 1,356.6 ± 38.8 | — | 5,400.0 | — |
| `monocleModifyStreet` | `size=512` | 46,038.3 ± 1,249.3 | — | 169,080.3 | — |
| `monocleModifyStreet` | `size=64` | 6,211.2 ± 38.0 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 915.9 ± 16.2 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 27,073.8 ± 518.1 | — | 69,785.2 | — |
| `monocleReadStreet` | `size=64` | 3,459.9 ± 35.7 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 506.7 ± 4.8 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 62,288.5 ± 527.8 | — | 226,297.6 | — |
| `naiveModifyNames` | `size=64` | 7,998.1 ± 60.8 | — | 27,929.2 | — |
| `naiveModifyNames` | `size=8` | 1,064.0 ± 8.6 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 50,848.3 ± 5,340.4 | — | 169,059.8 | — |
| `naiveModifyStreet` | `size=64` | 6,257.1 ± 43.9 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 893.2 ± 30.5 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 26,672.0 ± 326.1 | — | 69,784.9 | — |
| `naiveReadStreet` | `size=64` | 3,465.3 ± 33.5 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 508.9 ± 10.2 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 234,578.1 ± 3,579.1 | — | 626,340.0 | — |
| `Names` | `size=64` | 28,727.4 ± 707.8 | — | 79,299.0 | — |
| `Names` | `size=8` | 3,894.5 ± 35.2 | — | 10,944.1 | — |
| `NamesIor` | `size=512` | 250,326.3 ± 4,595.1 | — | 695,856.6 | — |
| `NamesIor` | `size=64` | 30,789.9 ± 521.1 | — | 86,976.9 | — |
| `NamesIor` | `size=8` | 4,074.5 ± 60.4 | — | 11,560.1 | — |
| `Street` | `size=512` | 989.6 ± 21.8 | — | 2,720.8 | — |
| `Street` | `size=64` | 993.1 ± 18.4 | — | 2,720.1 | — |
| `Street` | `size=8` | 1,001.0 ± 25.3 | — | 2,720.0 | — |
| `StreetIor` | `size=512` | 994.7 ± 13.6 | — | 2,736.8 | — |
| `StreetIor` | `size=64` | 1,000.9 ± 15.3 | — | 2,736.1 | — |
| `StreetIor` | `size=8` | 986.0 ± 9.2 | — | 2,736.0 | — |
| `directNames` | `size=512` | 229,966.9 ± 3,615.1 | — | 605,776.3 | — |
| `directNames` | `size=64` | 27,525.3 ± 374.9 | — | 76,664.7 | — |
| `directNames` | `size=8` | 3,722.9 ± 27.4 | — | 10,616.1 | — |
| `directStreet` | `size=512` | 1,003.3 ± 9.1 | — | 2,728.8 | — |
| `directStreet` | `size=64` | 1,009.7 ± 24.5 | — | 2,728.1 | — |
| `directStreet` | `size=8` | 1,007.4 ± 12.1 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 227,456.4 ± 2,327.2 | — | 609,878.3 | — |
| `hcursorNames` | `size=64` | 27,444.1 ± 202.2 | — | 76,263.6 | — |
| `hcursorNames` | `size=8` | 3,821.8 ± 71.0 | — | 10,736.1 | — |
| `hcursorStreet` | `size=512` | 1,060.5 ± 17.2 | — | 3,032.8 | — |
| `hcursorStreet` | `size=64` | 1,065.7 ± 25.5 | — | 3,032.1 | — |
| `hcursorStreet` | `size=8` | 1,043.2 ± 13.1 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 226,946.4 ± 2,815.0 | — | 1,121,792.5 | — |
| `monocleNames` | `size=64` | 23,954.0 ± 320.8 | — | 132,780.7 | — |
| `monocleNames` | `size=8` | 3,580.3 ± 34.8 | — | 19,498.7 | — |
| `monocleStreet` | `size=512` | 171,710.8 ± 2,407.2 | — | 908,051.4 | — |
| `monocleStreet` | `size=64` | 20,721.0 ± 174.1 | — | 113,815.2 | — |
| `monocleStreet` | `size=8` | 3,094.3 ± 15.4 | — | 17,085.4 | — |
| `naiveNames` | `size=512` | 188,143.8 ± 826.5 | — | 965,294.4 | — |
| `naiveNames` | `size=64` | 22,517.3 ± 128.0 | — | 120,186.4 | — |
| `naiveNames` | `size=8` | 3,278.4 ± 29.6 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 172,710.6 ± 1,648.4 | — | 908,057.4 | — |
| `naiveStreet` | `size=64` | 20,793.4 ± 124.0 | — | 113,796.5 | — |
| `naiveStreet` | `size=8` | 3,090.7 ± 22.6 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 3,279.8 ± 9.6 | — | 42,026.9 | — |
| `ModifyStreet` | `size=64` | 492.1 ± 3.6 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 302.8 ± 2.5 | — | 1,088.0 | — |
| `ReadStreet` | `size=512` | 211.7 ± 3.1 | — | 136.2 | — |
| `ReadStreet` | `size=64` | 209.3 ± 4.2 | — | 136.0 | — |
| `ReadStreet` | `size=8` | 208.5 ± 1.2 | — | 128.0 | — |
| `SumPrices` | `size=512` | 92,394.1 ± 1,839.0 | — | 63,715.8 | — |
| `SumPrices` | `size=64` | 11,612.1 ± 168.5 | — | 8,121.2 | — |
| `SumPrices` | `size=8` | 1,521.0 ± 12.8 | — | 1,176.0 | — |
| `monocleModifyStreet` | `size=512` | 165,715.4 ± 1,185.5 | — | 333,467.8 | — |
| `monocleModifyStreet` | `size=64` | 20,099.3 ± 126.5 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,050.3 ± 45.1 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 97,527.5 ± 673.9 | — | 193,235.5 | — |
| `monocleReadStreet` | `size=64` | 12,140.5 ± 140.8 | — | 24,705.2 | — |
| `monocleReadStreet` | `size=8` | 1,809.0 ± 13.1 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 447,476.1 ± 3,837.2 | — | 1,178,464.2 | — |
| `monocleSumPrices` | `size=64` | 16,236.4 ± 247.9 | — | 46,329.7 | — |
| `monocleSumPrices` | `size=8` | 2,311.4 ± 87.4 | — | 6,330.7 | — |
| `naiveModifyStreet` | `size=512` | 165,937.8 ± 2,932.9 | — | 333,468.0 | — |
| `naiveModifyStreet` | `size=64` | 20,108.3 ± 165.9 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,034.7 ± 34.2 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 97,458.1 ± 772.6 | — | 193,235.4 | — |
| `naiveReadStreet` | `size=64` | 12,107.2 ± 122.5 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,804.3 ± 12.7 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 102,966.4 ± 1,148.7 | — | 230,128.1 | — |
| `naiveSumPrices` | `size=64` | 12,724.8 ± 168.0 | — | 29,337.3 | — |
| `naiveSumPrices` | `size=8` | 1,901.6 ± 35.8 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 40,484.2 ± 403.3 | — | 796.4 | — |
| `nativeReadStreet` | `size=64` | 5,547.5 ± 190.2 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 1,043.9 ± 4.0 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 78,199.6 ± 845.1 | — | 147,840.8 | — |
| `nativeSumPrices` | `size=64` | 9,900.1 ± 80.2 | — | 18,721.2 | — |
| `nativeSumPrices` | `size=8` | 1,456.4 ± 14.7 | — | 2,592.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 119,512.9 ± 824.3 | — | 491,616.0 | — |
| `EverywhereVarName` | `n=512` | 16,549.4 ± 319.2 | — | 61,449.7 | — |
| `EverywhereVarName` | `n=64` | 1,838.9 ± 13.0 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 148,117.0 ± 1,080.8 | — | 568,107.8 | — |
| `EverywhereVarNameGeneric` | `n=512` | 22,013.1 ± 209.0 | — | 76,482.3 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,277.4 ± 14.8 | — | 8,896.0 | — |
| `TransformDeep` | `n=4096` | 152,937.6 ± 936.1 | — | 455,015.3 | — |
| `TransformDeep` | `n=512` | 8,638.2 ± 81.1 | — | 20,520.9 | — |
| `TransformDeep` | `n=64` | 730.9 ± 2.3 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 92,133.9 ± 995.3 | 173,083.8 ± 2,186.1 | 360,515.1 | 753,742.0 |
| `TransformExpr` | `n=512` | 11,657.9 ± 890.4 | 16,189.0 ± 90.2 | 45,057.2 | 69,585.7 |
| `TransformExpr` | `n=64` | 1,427.9 ± 24.2 | 2,651.1 ± 25.9 | 5,632.0 | 11,728.1 |
| `TransformMDeep` | `n=4096` | 172,731.8 ± 1,451.3 | — | 764,373.7 | — |
| `TransformMDeep` | `n=512` | 21,726.0 ± 167.0 | — | 82,146.2 | — |
| `TransformMDeep` | `n=64` | 1,862.9 ± 439.9 | — | 5,826.7 | — |
| `TransformMExpr` | `n=4096` | 180,042.1 ± 1,306.9 | 173,315.0 ± 30,927.1 | 566,491.0 | 861,902.1 |
| `TransformMExpr` | `n=512` | 22,047.9 ± 541.5 | 26,512.8 ± 251.6 | 70,778.3 | 104,658.7 |
| `TransformMExpr` | `n=64` | 2,758.5 ± 24.2 | 2,987.3 ± 449.9 | 8,792.1 | 13,200.1 |
| `UniverseDeep` | `n=4096` | 93,418.9 ± 734.7 | — | 360,692.0 | — |
| `UniverseDeep` | `n=512` | 11,558.2 ± 31.8 | — | 45,185.2 | — |
| `UniverseDeep` | `n=64` | 1,972.5 ± 5.8 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 81,971.2 ± 574.4 | 2,964,572.4 ± 124,254.4 | 295,035.7 | 4,687,834.7 |
| `UniverseExpr` | `n=512` | 10,288.7 ± 73.2 | 207,494.5 ± 9,741.4 | 36,929.1 | 475,013.4 |
| `UniverseExpr` | `n=64` | 1,585.0 ± 9.1 | 18,558.1 ± 923.8 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 201,935.7 ± 2,068.2 | 3,394,225.5 ± 171,506.8 | 393,403.0 | 6,490,009.6 |
| `UniverseJson` | `n=512` | 24,434.4 ± 238.5 | 229,856.6 ± 10,602.8 | 49,194.5 | 699,919.5 |
| `UniverseJson` | `n=64` | 3,067.3 ± 14.5 | 22,243.9 ± 1,074.6 | 6,152.1 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 45,291.6 ± 512.2 | — | 163,889.0 | — |
| `visitorTransformDeep` | `n=512` | 4,214.1 ± 152.8 | — | 20,496.4 | — |
| `visitorTransformDeep` | `n=64` | 438.6 ± 2.8 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 66,726.1 ± 412.4 | — | 360,472.6 | — |
| `visitorTransformExpr` | `n=512` | 8,445.3 ± 96.5 | — | 45,032.9 | — |
| `visitorTransformExpr` | `n=64` | 1,018.5 ± 7.9 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 82,831.8 ± 644.5 | — | 393,324.3 | — |
| `visitorTransformMDeep` | `n=512` | 7,636.8 ± 33.1 | — | 28,704.8 | — |
| `visitorTransformMDeep` | `n=64` | 621.2 ± 3.4 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 87,888.8 ± 413.0 | — | 447,864.0 | — |
| `visitorTransformMExpr` | `n=512` | 10,799.7 ± 69.4 | — | 50,489.1 | — |
| `visitorTransformMExpr` | `n=64` | 1,341.2 ± 8.9 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 59,000.7 ± 944.7 | — | 196,706.9 | — |
| `visitorUniverseDeep` | `n=512` | 7,187.4 ± 121.7 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 789.7 ± 4.6 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 56,328.8 ± 1,181.5 | — | 196,657.0 | — |
| `visitorUniverseExpr` | `n=512` | 6,952.8 ± 41.2 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 814.4 ± 6.6 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 95,503.5 ± 1,048.6 | — | 196,701.5 | — |
| `visitorUniverseJson` | `n=512` | 9,836.2 ± 94.7 | — | 24,601.0 | — |
| `visitorUniverseJson` | `n=64` | 1,356.5 ± 7.1 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.9 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 10.5 ± 0.0 | — | 64.0 | — |
| `handChildrenMany` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.6 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 7.4 ± 0.0 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 13,325.3 ± 99.8 | — | 41,414.3 | — |
| `Modify_powerEach` | `size=16` | 264.6 ± 3.7 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 3,321.5 ± 71.6 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 116.8 ± 0.6 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 53,783.1 ± 1,345.1 | — | 164,375.6 | — |
| `Modify_powerEach` | `size=64` | 804.5 ± 7.4 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 58,657.3 ± 544.8 | — | 279,431.9 | — |
| `monocle_powerEach` | `size=16` | 543.4 ± 3.7 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 21,436.2 ± 188.2 | — | 107,331.3 | — |
| `monocle_powerEach` | `size=4` | 186.7 ± 1.5 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 186,333.3 ± 6,834.5 | — | 967,855.4 | — |
| `monocle_powerEach` | `size=64` | 2,185.7 ± 50.1 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 7,036.0 ± 33.5 | — | 28,731.3 | — |
| `naive_powerEach` | `size=16` | 108.7 ± 0.6 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,699.0 ± 8.5 | — | 7,224.3 | — |
| `naive_powerEach` | `size=4` | 26.3 ± 0.1 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 27,855.4 ± 106.7 | — | 114,789.4 | — |
| `naive_powerEach` | `size=64` | 423.5 ± 1.2 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 73,400.7 ± 903.8 | — | 210,523.0 | — |
| `Modify_nested` | `size=16` | 1,414.1 ± 11.6 | — | 4,744.1 | — |
| `Modify_nested` | `size=256` | 18,623.5 ± 173.6 | — | 53,771.7 | — |
| `Modify_nested` | `size=4` | 650.7 ± 6.2 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 4,900.2 ± 42.1 | — | 14,699.2 | — |
| `monocle_nested` | `size=1024` | 237,862.3 ± 2,520.6 | — | 1,118,833.0 | — |
| `monocle_nested` | `size=16` | 2,281.1 ± 49.1 | — | 15,749.4 | — |
| `monocle_nested` | `size=256` | 90,543.9 ± 694.3 | — | 430,208.3 | — |
| `monocle_nested` | `size=4` | 1,196.3 ± 98.9 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 9,370.4 ± 104.0 | — | 58,833.0 | — |
| `naive_nested` | `size=1024` | 23,974.5 ± 177.8 | — | 115,075.7 | — |
| `naive_nested` | `size=16` | 391.6 ± 4.5 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 6,000.7 ± 39.6 | — | 29,019.8 | — |
| `naive_nested` | `size=4` | 138.6 ± 3.0 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,452.5 ± 11.6 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,367.2 ± 18.6 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 24,476.7 ± 188.6 | — | 104,676.5 | — |
| `Modify_sparse` | `size=32` | 358.2 ± 3.2 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 6,183.1 ± 49.5 | — | 24,785.7 | — |
| `Modify_sparse` | `size=8` | 121.5 ± 1.3 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 4,142.5 ± 33.5 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 97,603.6 ± 590.9 | — | 523,141.8 | — |
| `monocle_sparse` | `size=32` | 981.2 ± 4.3 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 32,788.7 ± 639.4 | — | 166,685.6 | — |
| `monocle_sparse` | `size=8` | 303.7 ± 2.0 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 316.7 ± 1.4 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 5,204.8 ± 36.8 | — | 24,612.5 | — |
| `naive_sparse` | `size=32` | 81.6 ± 0.6 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,296.0 ± 13.2 | — | 6,176.4 | — |
| `naive_sparse` | `size=8` | 24.6 ± 0.3 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.5 ± 0.0 | 2.7 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.5 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.5 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.6 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 20.6 ± 0.2 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 35.8 ± 0.3 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 6.8 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 11.3 ± 0.0 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 93,230.2 ± 576.2 | — | 589,712.7 | — |
| `Cata` | `-` | 60,015.7 ± 746.5 | — | 99,288.4 | — |
| `Hylo` | `-` | 88,283.9 ± 1,133.5 | — | 295,848.6 | — |
| `drosteAna` | `-` | 45,489.4 ± 201.2 | — | 327,632.3 | — |
| `drosteCata` | `-` | 39,139.2 ± 393.6 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 49,904.6 ± 234.4 | — | 328,640.4 | — |
| `handAna` | `-` | 24,195.3 ± 1,195.1 | — | 163,816.2 | — |
| `handCata` | `-` | 13,379.0 ± 73.1 | — | 0.1 | — |
| `handHylo` | `-` | 9,765.3 ± 82.4 | — | 0.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 2.4 ± 0.0 | 2.5 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 12.2 ± 0.1 | 27.6 ± 0.3 | 72.0 | 168.0 |
| `Modify_6` | `-` | 23.9 ± 0.2 | 58.0 ± 0.5 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 3.4 ± 0.0 | 3.4 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,524.0 ± 93.5 | — | 20,200.9 | — |
| `FoldNested` | `size=64` | 547.7 ± 2.9 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 53.1 ± 4.2 | — | 360.0 | — |
| `FoldPrices` | `size=512` | 2,164.3 ± 55.8 | 30,678.9 ± 247.5 | 12,312.3 | 162,564.9 |
| `FoldPrices` | `size=64` | 153.7 ± 0.8 | 2,094.4 ± 9.4 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 21.1 ± 0.1 | 278.6 ± 1.5 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 8,110.4 ± 172.4 | 33,123.1 ± 299.6 | 36,897.3 | 176,890.7 |
| `Modify` | `size=64` | 878.7 ± 3.1 | 1,826.0 ± 8.5 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 101.4 ± 0.5 | 237.9 ± 5.3 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 11.0 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 95.8 ± 0.6 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.2 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 64.0 ± 0.3 | — | 400.0 | — |
| `handDrillGet` | `-` | 15.3 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 85.9 ± 0.4 | — | 592.0 | — |
| `handServiceGet` | `-` | 16.0 ± 1.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 70.5 ± 0.5 | — | 520.0 | — |

