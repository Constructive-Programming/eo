# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `0df96eb09964ae54cc9e0e74c82c2b3553f21bc0` · date: `2026-12-09` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.7 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 1.9 ± 0.2 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.7 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 12.0 ± 0.2 | 8.0 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 22.7 ± 0.2 | 19.9 ± 0.5 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 118.9 ± 2.9 | — | 720.0 | — |
| `ModifyCountry` | `-` | 225.6 ± 4.7 | — | 928.0 | — |
| `ModifyPartner` | `-` | 269.7 ± 2.8 | — | 984.0 | — |
| `ReadCountry` | `-` | 141.7 ± 4.3 | — | 520.0 | — |
| `ReadPartner` | `-` | 161.6 ± 6.1 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 237.8 ± 4.9 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,014.9 ± 28.7 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,390.2 ± 11.2 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 3,803.9 ± 50.2 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,236.7 ± 34.0 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,537.6 ± 19.4 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 675.8 ± 9.6 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 463.2 ± 25.2 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 313.3 ± 4.1 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 336.2 ± 3.5 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,002.6 ± 15.6 | — | 3,696.0 | — |
| `freshDecodeRecord` | `-` | 980.7 ± 16.2 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeToAny` | `-` | 43.3 ± 0.3 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 461.0 ± 6.2 | — | 568.0 | — |
| `handwritten_stream` | `-` | 116.9 ± 2.4 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 535.8 ± 35.5 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,244.1 ± 55.6 | — | 4,685.4 | — |
| `ClickToJson` | `-` | 1,928.4 ± 19.7 | — | 3,968.0 | — |
| `WideToAvro` | `-` | 551.0 ± 12.5 | — | 2,040.0 | — |
| `WideToJson` | `-` | 463.1 ± 14.1 | — | 1,488.0 | — |
| `naiveClickToAvro` | `-` | 1,009.1 ± 22.6 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,078.0 ± 87.8 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 705.4 ± 18.1 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,361.2 ± 21.4 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 278.1 ± 8.7 | — | 1,213.3 | — |
| `circeDefaultsSparse` | `-` | 252.7 ± 8.5 | — | 746.7 | — |
| `circeStrictFull` | `-` | 274.8 ± 10.6 | — | 1,200.0 | — |
| `circeStrictSparse` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 527.6 ± 6.8 | — | 2,528.1 | — |
| `jsoniterDefaultsFull` | `-` | 874.1 ± 17.0 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 246.2 ± 2.9 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 861.5 ± 5.1 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 318.8 ± 10.2 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 524.0 ± 12.4 | — | 952.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 148.0 ± 1.9 | — | 832.0 | — |
| `decode_native` | `-` | 13.4 ± 0.3 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 143.0 ± 1.1 | — | 832.0 | — |
| `encode_bridged` | `-` | 174.6 ± 4.8 | — | 1,224.0 | — |
| `encode_native` | `-` | 9.3 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 175.4 ± 2.0 | — | 1,224.0 | — |
| `fieldGet_bridged` | `-` | 78.5 ± 0.9 | — | 432.0 | — |
| `fieldGet_native` | `-` | 79.9 ± 2.5 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 271.2 ± 4.4 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 131.8 ± 1.3 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 16.0 ± 2.1 | — | 72.0 | — |
| `FirstModify` | `-` | 8.6 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 8.7 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 2.6 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 2.5 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 2.4 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 16.4 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 16.7 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 16.3 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 16.3 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.8 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.9 ± 0.2 | — | 0.0 | — |
| `modifyCap` | `-` | 3.3 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 24.2 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 29.9 ± 1.3 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 4.0 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 3.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 3.1 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 6.9 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.6 ± 0.2 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 12.0 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 6.8 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 93.0 ± 0.3 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 96.7 ± 2.1 | — | 488.0 | — |
| `modifyFEachDirect` | `-` | 92.2 ± 1.3 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 96.5 ± 2.0 | — | 472.0 | — |
| `modifyFExt` | `-` | 12.8 ± 0.8 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.9 ± 0.0 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 21.0 ± 0.1 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 27.8 ± 0.7 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 20.8 ± 0.4 | — | 160.0 | — |
| `GetterRead` | `-` | 10.8 ± 0.2 | — | 48.0 | — |
| `Patch` | `-` | 5.2 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 12.7 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 17.4 ± 0.3 | — | 160.0 | — |
| `TransformFocus` | `-` | 706.4 ± 3.9 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 908.8 ± 3.8 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 696.5 ± 11.2 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 7.3 ± 0.2 | — | 48.0 | — |
| `TransformImage` | `-` | 18.6 ± 1.1 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 19.2 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 29.7 ± 0.5 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 23.2 ± 0.4 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 11.0 ± 0.2 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 3.8 ± 0.1 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 11.0 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 17.1 ± 0.3 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 657.8 ± 16.2 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 781.4 ± 17.1 | — | 6,266.7 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,094.2 ± 23.7 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 3.7 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 21.5 ± 0.3 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 12.0 ± 0.2 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 16.0 ± 0.2 | — | 144.0 | — |
| `handCodecModify` | `-` | 11.5 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 3.7 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.5 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.5 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 373.6 ± 5.0 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 321.7 ± 4.9 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 263.3 ± 2.9 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 3.9 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 15.0 ± 0.1 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 4.4 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.7 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 449.8 ± 12.9 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 463.6 ± 16.3 | — | 744.0 | — |
| `encode_hand` | `-` | 112.0 ± 1.3 | — | 768.0 | — |
| `encode_positional` | `-` | 5,258.8 ± 68.0 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 6,271.7 ± 57.8 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 4.0 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 17.1 ± 0.1 | — | 184.0 | — |
| `buildLens6` | `-` | 32.2 ± 0.5 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 20.7 ± 0.2 | — | 240.0 | — |
| `kitFusedModify` | `-` | 19.1 ± 0.3 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.5 ± 0.1 | — | 16.0 | — |
| `kitGenericModify` | `-` | 23.6 ± 0.3 | — | 112.0 | — |
| `kitGenericRead` | `-` | 3.8 ± 0.1 | — | 16.0 | — |
| `kitHandModify` | `-` | 14.6 ± 0.3 | — | 112.0 | — |
| `reuseLeaf` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 12.9 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 37.8 ± 0.5 | — | 72.0 | — |
| `reuseLens6` | `-` | 104.6 ± 0.4 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 37.2 ± 0.7 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,108.8 ± 52.8 | 1,106.4 ± 25.8 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 125.5 ± 1.2 | 126.6 ± 2.4 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 16.2 ± 0.1 | 16.0 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 1,930.4 ± 42.2 | 1,949.5 ± 75.3 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 120.4 ± 1.5 | 121.1 ± 5.3 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 16.7 ± 0.2 | 16.6 ± 0.3 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |
| `genPrismGetHit` | `-` | 1.7 ± 0.0 | — | 16.0 | — |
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
| `rawPrismGetHit` | `-` | 1.4 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 1.8 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.7 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 14.1 ± 0.1 | 7.5 ± 0.1 | 0.0 | 0.0 |
| `Get_6` | `-` | 24.8 ± 0.2 | 19.6 ± 0.5 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.7 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 2.8 ± 0.1 | 2.9 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 324,100.8 ± 2,190.2 | — | 1,066,719.1 | — |
| `cModifyId` | `size=64` | 42,083.5 ± 667.5 | — | 136,291.0 | — |
| `cModifyId` | `size=8` | 6,794.1 ± 129.1 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 161,696.6 ± 3,947.2 | — | 797,966.0 | — |
| `cReadId` | `size=64` | 20,451.4 ± 233.0 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,129.7 ± 56.9 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 160,355.3 ± 1,781.2 | — | 797,965.6 | — |
| `cReadStreet` | `size=64` | 20,473.4 ± 143.3 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,154.0 ± 71.9 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 325,074.7 ± 4,720.9 | — | 1,066,660.5 | — |
| `cReplaceId` | `size=64` | 41,834.2 ± 310.7 | — | 136,243.1 | — |
| `cReplaceId` | `size=8` | 6,741.9 ± 69.9 | — | 20,664.7 | — |
| `cSumPrices` | `size=512` | 268,832.7 ± 4,175.4 | — | 1,242,804.5 | — |
| `cSumPrices` | `size=64` | 33,652.4 ± 553.1 | — | 157,751.2 | — |
| `cSumPrices` | `size=8` | 4,751.4 ± 70.3 | — | 22,816.0 | — |
| `jMiss` | `size=512` | 147.9 ± 3.1 | — | 0.0 | — |
| `jMiss` | `size=64` | 148.1 ± 3.5 | — | 0.0 | — |
| `jMiss` | `size=8` | 145.7 ± 2.8 | — | 0.0 | — |
| `jModifyId` | `size=512` | 2,712.5 ± 45.7 | — | 41,920.8 | — |
| `jModifyId` | `size=64` | 255.9 ± 6.2 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 81.9 ± 1.4 | — | 992.0 | — |
| `jReadId` | `size=512` | 28.0 ± 0.6 | — | 48.0 | — |
| `jReadId` | `size=64` | 28.2 ± 0.6 | — | 48.0 | — |
| `jReadId` | `size=8` | 29.7 ± 1.5 | — | 56.0 | — |
| `jReadStreet` | `size=512` | 159.7 ± 1.5 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 159.0 ± 1.3 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 159.7 ± 2.3 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 2,707.2 ± 12.3 | — | 41,896.8 | — |
| `jReplaceId` | `size=64` | 252.3 ± 3.5 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 78.9 ± 2.5 | — | 944.0 | — |
| `jSumPrices` | `size=512` | 71,482.2 ± 1,091.2 | — | 63,669.7 | — |
| `jSumPrices` | `size=64` | 8,963.9 ± 140.7 | — | 8,120.3 | — |
| `jSumPrices` | `size=8` | 1,168.4 ± 9.9 | — | 1,176.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 67.0 ± 1.4 | — | 320.0 | — |
| `MapDrillModify` | `-` | 32.1 ± 1.5 | — | 216.0 | — |
| `MapGet` | `-` | 1.8 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 55.3 ± 3.4 | — | 216.0 | — |
| `handEnvUse` | `-` | 65.4 ± 0.6 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 27.9 ± 0.3 | — | 216.0 | — |
| `handMapGet` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 50.2 ± 0.7 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 3.1 ± 0.0 | 3.5 ± 0.1 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 29.7 ± 0.4 | 23.2 ± 0.3 | 152.0 | 176.0 |
| `Replace` | `-` | 2.7 ± 0.0 | 2.7 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 13,431.6 ± 507.7 | — | 43,035.5 | — |
| `Fold_powerEach` | `size=256` | 2,930.7 ± 54.1 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 302.2 ± 4.5 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 61.4 ± 1.0 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 47,010.9 ± 1,378.8 | — | 331,138.7 | — |
| `Modify_multiFocus` | `size=256` | 10,573.7 ± 152.6 | — | 76,112.5 | — |
| `Modify_multiFocus` | `size=32` | 1,073.8 ± 17.0 | — | 8,616.0 | — |
| `Modify_multiFocus` | `size=4` | 159.4 ± 1.0 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 30,832.7 ± 668.6 | — | 115,176.0 | — |
| `Modify_powerEach` | `size=256` | 7,367.7 ± 290.6 | — | 26,080.5 | — |
| `Modify_powerEach` | `size=32` | 808.4 ± 18.4 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 145.5 ± 1.7 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 8,283.5 ± 508.6 | — | 65,578.1 | — |
| `naive_listMap` | `size=256` | 2,100.4 ± 49.5 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 214.6 ± 3.4 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 31.0 ± 0.5 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 3,830.9 ± 113.9 | — | 16,129.0 | — |
| `naive_sumQty` | `size=256` | 692.0 ± 40.4 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 50.5 ± 0.8 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 5.5 ± 0.0 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 27.8 ± 0.8 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 88.8 ± 1.4 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 6.8 ± 0.2 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 21.1 ± 0.2 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.4 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 26.0 ± 0.4 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 6.3 ± 0.2 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 11.5 ± 0.1 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 128.0 ± 1.9 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 67.1 ± 1.2 | — | 336.0 | — |
| `buildAndUse` | `-` | 865.7 ± 25.5 | — | 3,056.0 | — |
| `reuseUse` | `-` | 780.6 ± 39.4 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 16.6 ± 0.2 | 17.8 ± 0.8 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 0.8 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 36.9 ± 0.3 | 52.5 ± 0.6 | 136.0 | 304.0 |
| `Modify_6` | `-` | 93.8 ± 2.1 | 87.5 ± 0.4 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 31.0 ± 0.5 | 11.3 ± 0.2 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 12.7 ± 0.1 | 13.1 ± 0.2 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Replace_0` | `-` | 3.5 ± 0.0 | 2.9 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 6.0 ± 0.1 | 5.9 ± 0.0 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 5.8 ± 0.0 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyNames` | `size=512` | 34,850.1 ± 815.6 | — | 172,389.1 | — |
| `ModifyNames` | `size=64` | 4,630.9 ± 90.2 | — | 20,800.2 | — |
| `ModifyNames` | `size=8` | 528.5 ± 7.3 | — | 2,597.3 | — |
| `ModifyStreet` | `size=512` | 96.9 ± 0.4 | — | 344.0 | — |
| `ModifyStreet` | `size=64` | 98.8 ± 4.5 | — | 344.0 | — |
| `ModifyStreet` | `size=8` | 98.0 ± 1.7 | — | 344.0 | — |
| `ReadStreet` | `size=512` | 27.1 ± 0.5 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 27.1 ± 0.7 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 28.4 ± 2.4 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 75,302.6 ± 1,465.0 | — | 382,784.5 | — |
| `monocleModifyNames` | `size=64` | 7,590.4 ± 153.3 | — | 39,848.3 | — |
| `monocleModifyNames` | `size=8` | 1,042.1 ± 20.7 | — | 5,400.0 | — |
| `monocleModifyStreet` | `size=512` | 38,581.4 ± 907.7 | — | 169,075.5 | — |
| `monocleModifyStreet` | `size=64` | 4,927.3 ± 73.8 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 702.4 ± 20.8 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 21,138.8 ± 434.4 | — | 69,781.1 | — |
| `monocleReadStreet` | `size=64` | 2,771.7 ± 55.6 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 386.1 ± 2.1 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 50,006.0 ± 998.7 | — | 226,291.9 | — |
| `naiveModifyNames` | `size=64` | 6,220.1 ± 41.8 | — | 27,928.2 | — |
| `naiveModifyNames` | `size=8` | 829.2 ± 11.3 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 38,191.2 ± 549.9 | — | 169,050.8 | — |
| `naiveModifyStreet` | `size=64` | 4,925.3 ± 51.3 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 678.9 ± 19.2 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 21,418.9 ± 297.1 | — | 69,781.1 | — |
| `naiveReadStreet` | `size=64` | 2,761.9 ± 26.6 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 387.7 ± 4.9 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 181,199.7 ± 3,884.6 | — | 626,282.3 | — |
| `Names` | `size=64` | 22,370.5 ± 691.2 | — | 79,282.5 | — |
| `Names` | `size=8` | 3,034.7 ± 42.7 | — | 10,856.1 | — |
| `Street` | `size=512` | 782.1 ± 19.5 | — | 2,720.6 | — |
| `Street` | `size=64` | 763.5 ± 18.4 | — | 2,720.1 | — |
| `Street` | `size=8` | 770.1 ± 13.7 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 733.3 ± 12.5 | — | 2,672.6 | — |
| `StreetCreate` | `size=64` | 759.8 ± 17.6 | — | 2,672.1 | — |
| `StreetCreate` | `size=8` | 740.9 ± 12.9 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 62.0 ± 1.0 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=64` | 62.1 ± 0.8 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 62.1 ± 1.1 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 28.4 ± 0.2 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 28.5 ± 0.4 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 28.0 ± 0.6 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 745.5 ± 11.0 | — | 2,688.6 | — |
| `StreetPlace` | `size=64` | 738.5 ± 14.6 | — | 2,688.1 | — |
| `StreetPlace` | `size=8` | 745.4 ± 11.1 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 25.5 ± 0.2 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 25.5 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 25.4 ± 0.1 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 29.7 ± 0.4 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 29.8 ± 0.2 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 30.0 ± 0.6 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 36.2 ± 0.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=64` | 36.8 ± 1.5 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 36.1 ± 0.3 | — | 232.0 | — |
| `directNames` | `size=512` | 185,831.3 ± 11,075.7 | — | 613,950.1 | — |
| `directNames` | `size=64` | 21,812.9 ± 361.9 | — | 77,698.4 | — |
| `directNames` | `size=8` | 2,953.9 ± 39.9 | — | 10,616.1 | — |
| `directStreet` | `size=512` | 766.5 ± 11.8 | — | 2,728.6 | — |
| `directStreet` | `size=64` | 758.2 ± 8.0 | — | 2,728.1 | — |
| `directStreet` | `size=8` | 778.5 ± 14.5 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 178,662.0 ± 2,169.1 | — | 609,984.3 | — |
| `hcursorNames` | `size=64` | 21,978.8 ± 442.1 | — | 77,322.4 | — |
| `hcursorNames` | `size=8` | 2,996.2 ± 103.4 | — | 10,760.1 | — |
| `hcursorStreet` | `size=512` | 805.7 ± 14.1 | — | 3,032.6 | — |
| `hcursorStreet` | `size=64` | 818.2 ± 25.7 | — | 3,032.1 | — |
| `hcursorStreet` | `size=8` | 798.7 ± 14.7 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 176,393.8 ± 4,783.6 | — | 1,121,759.8 | — |
| `monocleNames` | `size=64` | 19,139.4 ± 318.5 | — | 132,783.2 | — |
| `monocleNames` | `size=8` | 2,888.0 ± 51.8 | — | 19,493.4 | — |
| `monocleStreet` | `size=512` | 135,106.2 ± 1,474.8 | — | 908,027.7 | — |
| `monocleStreet` | `size=64` | 16,368.4 ± 265.2 | — | 113,825.6 | — |
| `monocleStreet` | `size=8` | 2,496.8 ± 31.3 | — | 17,085.4 | — |
| `naiveNames` | `size=512` | 146,620.4 ± 3,146.5 | — | 965,267.6 | — |
| `naiveNames` | `size=64` | 17,932.8 ± 442.1 | — | 120,857.7 | — |
| `naiveNames` | `size=8` | 2,641.0 ± 47.7 | — | 17,845.4 | — |
| `naiveStreet` | `size=512` | 135,064.9 ± 3,117.1 | — | 908,038.4 | — |
| `naiveStreet` | `size=64` | 16,505.7 ± 203.0 | — | 113,806.9 | — |
| `naiveStreet` | `size=8` | 2,477.5 ± 35.5 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 2,913.4 ± 75.3 | — | 42,026.6 | — |
| `ModifyStreet` | `size=64` | 422.0 ± 12.7 | — | 5,432.0 | — |
| `ModifyStreet` | `size=8` | 231.8 ± 1.3 | — | 1,080.0 | — |
| `ReadStreet` | `size=512` | 160.6 ± 4.8 | — | 128.1 | — |
| `ReadStreet` | `size=64` | 160.7 ± 2.1 | — | 136.0 | — |
| `ReadStreet` | `size=8` | 161.2 ± 2.3 | — | 136.0 | — |
| `SumPrices` | `size=512` | 71,867.5 ± 1,118.3 | — | 63,714.6 | — |
| `SumPrices` | `size=64` | 8,957.0 ± 94.7 | — | 8,121.0 | — |
| `SumPrices` | `size=8` | 1,187.7 ± 16.8 | — | 1,176.0 | — |
| `monocleModifyStreet` | `size=512` | 127,780.1 ± 1,501.8 | — | 333,435.8 | — |
| `monocleModifyStreet` | `size=64` | 15,399.2 ± 205.2 | — | 30,081.6 | — |
| `monocleModifyStreet` | `size=8` | 2,379.6 ± 35.4 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 73,567.5 ± 1,033.3 | — | 193,215.0 | — |
| `monocleReadStreet` | `size=64` | 9,089.7 ± 92.7 | — | 24,704.9 | — |
| `monocleReadStreet` | `size=8` | 1,422.2 ± 31.1 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 348,180.2 ± 4,185.9 | — | 1,178,378.0 | — |
| `monocleSumPrices` | `size=64` | 12,381.5 ± 197.4 | — | 45,817.3 | — |
| `monocleSumPrices` | `size=8` | 1,801.1 ± 72.2 | — | 6,333.4 | — |
| `naiveModifyStreet` | `size=512` | 127,251.4 ± 1,524.9 | — | 333,435.4 | — |
| `naiveModifyStreet` | `size=64` | 15,358.5 ± 134.2 | — | 30,057.5 | — |
| `naiveModifyStreet` | `size=8` | 2,366.5 ± 28.7 | — | 4,640.0 | — |
| `naiveReadStreet` | `size=512` | 73,128.5 ± 723.4 | — | 193,214.6 | — |
| `naiveReadStreet` | `size=64` | 9,181.8 ± 139.7 | — | 24,704.9 | — |
| `naiveReadStreet` | `size=8` | 1,418.7 ± 34.7 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 77,627.9 ± 1,180.1 | — | 230,106.5 | — |
| `naiveSumPrices` | `size=64` | 9,639.3 ± 311.7 | — | 29,337.0 | — |
| `naiveSumPrices` | `size=8` | 1,468.3 ± 16.5 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 31,513.2 ± 287.5 | — | 788.1 | — |
| `nativeReadStreet` | `size=64` | 4,299.4 ± 173.4 | — | 760.5 | — |
| `nativeReadStreet` | `size=8` | 805.7 ± 9.1 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 59,100.2 ± 377.3 | — | 147,834.8 | — |
| `nativeSumPrices` | `size=64` | 7,576.9 ± 177.3 | — | 18,720.9 | — |
| `nativeSumPrices` | `size=8` | 1,115.5 ± 13.4 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,077.2 ± 27.6 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 252.3 ± 2.8 | — | 568.0 | — |
| `EachModify` | `size=8` | 38.9 ± 0.4 | — | 120.0 | — |
| `handMap` | `size=512` | 1,559.7 ± 19.6 | — | 8,248.0 | — |
| `handMap` | `size=64` | 181.0 ± 7.1 | — | 296.0 | — |
| `handMap` | `size=8` | 19.9 ± 0.1 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 92,962.9 ± 467.5 | — | 491,604.9 | — |
| `EverywhereVarName` | `n=512` | 13,093.2 ± 158.6 | — | 61,449.3 | — |
| `EverywhereVarName` | `n=64` | 1,443.4 ± 25.7 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 116,485.6 ± 1,988.3 | — | 568,091.9 | — |
| `EverywhereVarNameGeneric` | `n=512` | 17,433.3 ± 351.6 | — | 76,481.8 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,804.2 ± 26.0 | — | 8,896.0 | — |
| `TransformDeep` | `n=4096` | 119,995.1 ± 1,606.4 | — | 454,991.3 | — |
| `TransformDeep` | `n=512` | 6,702.2 ± 80.5 | — | 20,520.7 | — |
| `TransformDeep` | `n=64` | 571.2 ± 4.1 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 73,687.6 ± 587.1 | 135,369.3 ± 1,831.3 | 360,501.6 | 753,714.5 |
| `TransformExpr` | `n=512` | 9,737.7 ± 358.7 | 12,752.0 ± 161.2 | 45,057.0 | 69,585.3 |
| `TransformExpr` | `n=64` | 1,146.3 ± 19.7 | 2,078.8 ± 16.4 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 138,503.4 ± 2,994.5 | — | 764,348.8 | — |
| `TransformMDeep` | `n=512` | 17,193.2 ± 178.8 | — | 82,145.8 | — |
| `TransformMDeep` | `n=64` | 1,230.6 ± 15.0 | — | 5,152.0 | — |
| `TransformMExpr` | `n=4096` | 144,985.8 ± 1,723.4 | 133,863.3 ± 24,590.9 | 566,465.5 | 861,873.4 |
| `TransformMExpr` | `n=512` | 19,266.0 ± 1,879.9 | 20,480.0 ± 162.0 | 79,319.3 | 104,658.1 |
| `TransformMExpr` | `n=64` | 2,473.0 ± 29.3 | 2,390.0 ± 243.0 | 10,058.7 | 12,136.0 |
| `UniverseDeep` | `n=4096` | 75,413.6 ± 928.6 | — | 360,678.9 | — |
| `UniverseDeep` | `n=512` | 9,354.6 ± 92.7 | — | 45,185.0 | — |
| `UniverseDeep` | `n=64` | 1,525.7 ± 5.1 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 64,621.9 ± 821.8 | 2,538,156.2 ± 171,360.4 | 295,023.0 | 4,687,524.3 |
| `UniverseExpr` | `n=512` | 8,111.4 ± 172.7 | 164,704.6 ± 13,578.1 | 36,928.8 | 475,008.8 |
| `UniverseExpr` | `n=64` | 1,217.2 ± 17.1 | 13,722.7 ± 717.2 | 4,640.0 | 45,424.3 |
| `UniverseJson` | `n=4096` | 150,982.6 ± 3,100.5 | 2,671,813.1 ± 192,962.4 | 393,365.9 | 6,882,653.7 |
| `UniverseJson` | `n=512` | 17,998.3 ± 137.7 | 189,582.1 ± 3,644.6 | 49,193.8 | 699,915.4 |
| `UniverseJson` | `n=64` | 2,230.5 ± 19.0 | 16,956.8 ± 685.2 | 6,152.0 | 73,208.3 |
| `visitorTransformDeep` | `n=4096` | 37,116.6 ± 1,652.0 | — | 163,883.0 | — |
| `visitorTransformDeep` | `n=512` | 3,745.4 ± 254.0 | — | 20,496.4 | — |
| `visitorTransformDeep` | `n=64` | 348.4 ± 3.3 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 53,036.4 ± 837.3 | — | 360,462.6 | — |
| `visitorTransformExpr` | `n=512` | 6,600.9 ± 122.1 | — | 45,032.7 | — |
| `visitorTransformExpr` | `n=64` | 806.0 ± 11.9 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 60,576.2 ± 9,723.4 | — | 338,689.4 | — |
| `visitorTransformMDeep` | `n=512` | 6,056.6 ± 109.8 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 483.4 ± 2.5 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 68,256.3 ± 1,439.9 | — | 447,849.7 | — |
| `visitorTransformMExpr` | `n=512` | 8,273.8 ± 39.7 | — | 50,488.9 | — |
| `visitorTransformMExpr` | `n=64` | 1,048.8 ± 26.3 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 47,764.3 ± 841.9 | — | 196,698.8 | — |
| `visitorUniverseDeep` | `n=512` | 5,743.6 ± 77.3 | — | 24,632.6 | — |
| `visitorUniverseDeep` | `n=64` | 618.9 ± 3.2 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 45,894.5 ± 2,009.7 | — | 196,649.4 | — |
| `visitorUniverseExpr` | `n=512` | 5,533.6 ± 25.5 | — | 24,584.6 | — |
| `visitorUniverseExpr` | `n=64` | 631.9 ± 3.7 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 74,264.6 ± 1,006.5 | — | 196,686.1 | — |
| `visitorUniverseJson` | `n=512` | 7,768.3 ± 138.2 | — | 24,600.8 | — |
| `visitorUniverseJson` | `n=64` | 1,056.6 ± 14.2 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 8.4 ± 0.1 | — | 64.0 | — |
| `handChildrenMany` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.0 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 6.8 ± 0.0 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 10,930.0 ± 144.9 | — | 41,413.1 | — |
| `Modify_powerEach` | `size=16` | 209.0 ± 3.2 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,833.9 ± 132.4 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 90.7 ± 1.1 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 43,347.3 ± 1,712.4 | — | 164,358.6 | — |
| `Modify_powerEach` | `size=64` | 628.9 ± 6.3 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 47,316.6 ± 1,819.7 | — | 279,424.0 | — |
| `monocle_powerEach` | `size=16` | 438.5 ± 7.6 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 16,856.0 ± 109.6 | — | 107,330.6 | — |
| `monocle_powerEach` | `size=4` | 147.9 ± 2.4 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 146,264.0 ± 5,366.5 | — | 967,790.2 | — |
| `monocle_powerEach` | `size=64` | 1,788.3 ± 63.8 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 5,624.3 ± 32.3 | — | 28,730.6 | — |
| `naive_powerEach` | `size=16` | 83.9 ± 0.5 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,339.3 ± 14.5 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 20.8 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 22,412.4 ± 482.6 | — | 114,780.5 | — |
| `naive_powerEach` | `size=64` | 330.0 ± 3.4 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 59,883.9 ± 1,333.1 | — | 210,498.3 | — |
| `Modify_nested` | `size=16` | 1,092.9 ± 10.6 | — | 4,744.0 | — |
| `Modify_nested` | `size=256` | 15,576.8 ± 274.1 | — | 53,705.8 | — |
| `Modify_nested` | `size=4` | 519.2 ± 32.3 | — | 2,216.0 | — |
| `Modify_nested` | `size=64` | 3,958.2 ± 59.1 | — | 14,723.1 | — |
| `monocle_nested` | `size=1024` | 193,371.3 ± 3,507.2 | — | 1,118,752.1 | — |
| `monocle_nested` | `size=16` | 1,977.0 ± 53.1 | — | 15,749.4 | — |
| `monocle_nested` | `size=256` | 71,862.8 ± 727.0 | — | 430,202.8 | — |
| `monocle_nested` | `size=4` | 1,040.8 ± 7.9 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 7,775.7 ± 338.8 | — | 58,859.5 | — |
| `naive_nested` | `size=1024` | 20,352.2 ± 160.1 | — | 115,069.1 | — |
| `naive_nested` | `size=16` | 301.5 ± 9.0 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,157.0 ± 85.9 | — | 29,019.2 | — |
| `naive_nested` | `size=4` | 107.3 ± 3.6 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,193.0 ± 12.9 | — | 7,512.1 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,061.3 ± 10.1 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 20,459.3 ± 612.4 | — | 104,680.4 | — |
| `Modify_sparse` | `size=32` | 279.9 ± 3.6 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,146.1 ± 108.4 | — | 24,785.4 | — |
| `Modify_sparse` | `size=8` | 93.9 ± 1.0 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,482.2 ± 90.3 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 78,563.3 ± 1,856.8 | — | 523,132.7 | — |
| `monocle_sparse` | `size=32` | 793.2 ± 11.0 | — | 7,032.0 | — |
| `monocle_sparse` | `size=512` | 26,015.0 ± 340.5 | — | 166,679.7 | — |
| `monocle_sparse` | `size=8` | 229.1 ± 2.2 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 248.0 ± 3.2 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,192.2 ± 38.5 | — | 24,611.5 | — |
| `naive_sparse` | `size=32` | 63.1 ± 0.3 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,050.6 ± 9.8 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 19.1 ± 0.2 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.7 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.7 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.0 ± 0.0 | 2.1 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.0 ± 0.0 | 2.0 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.0 ± 0.0 | 2.0 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 2.0 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 16.0 ± 0.2 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 27.7 ± 0.1 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 1.9 ± 0.1 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 5.4 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 8.8 ± 0.0 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 73,743.2 ± 1,296.8 | — | 589,712.5 | — |
| `Cata` | `-` | 46,607.8 ± 249.2 | — | 99,288.3 | — |
| `Hylo` | `-` | 68,025.5 ± 509.4 | — | 295,848.5 | — |
| `TypedAna` | `-` | 45,854.5 ± 1,211.2 | — | 327,656.3 | — |
| `TypedAnaMEval` | `-` | 247,602.1 ± 5,288.9 | — | 820,449.7 | — |
| `TypedAnaMId` | `-` | 186,745.3 ± 3,215.4 | — | 328,785.3 | — |
| `TypedAnaMOption` | `-` | 190,480.4 ± 8,547.8 | — | 328,801.3 | — |
| `TypedApo` | `-` | 70,032.5 ± 420.0 | — | 458,712.5 | — |
| `TypedApoMEval` | `-` | 375,853.8 ± 6,572.0 | — | 2,131,010.7 | — |
| `TypedApoMId` | `-` | 206,722.1 ± 2,132.3 | — | 590,897.5 | — |
| `TypedApoMOption` | `-` | 205,711.9 ± 2,758.1 | — | 590,913.5 | — |
| `TypedCata` | `-` | 43,007.9 ± 555.3 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 252,568.1 ± 8,929.7 | — | 625,009.8 | — |
| `TypedCataMId` | `-` | 181,003.1 ± 2,161.6 | — | 165,977.3 | — |
| `TypedCataMOption` | `-` | 180,808.0 ± 750.9 | — | 165,993.3 | — |
| `TypedElgot` | `-` | 43,742.6 ± 515.1 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 295,847.1 ± 4,164.9 | — | 919,722.1 | — |
| `TypedElgotMId` | `-` | 183,910.7 ± 2,431.0 | — | 231,497.3 | — |
| `TypedElgotMOption` | `-` | 184,240.9 ± 2,127.0 | — | 231,513.3 | — |
| `TypedFutu` | `-` | 74,235.2 ± 927.8 | — | 458,712.5 | — |
| `TypedFutuMEval` | `-` | 267,964.8 ± 3,874.7 | — | 951,505.9 | — |
| `TypedFutuMId` | `-` | 197,892.5 ± 3,015.7 | — | 459,841.4 | — |
| `TypedFutuMOption` | `-` | 195,742.1 ± 2,410.1 | — | 459,857.4 | — |
| `TypedHisto` | `-` | 59,556.5 ± 1,242.3 | — | 361,432.4 | — |
| `TypedHistoMEval` | `-` | 364,534.9 ± 5,498.4 | — | 2,099,378.6 | — |
| `TypedHistoMId` | `-` | 202,464.9 ± 1,885.7 | — | 460,841.4 | — |
| `TypedHistoMOption` | `-` | 204,630.7 ± 3,006.0 | — | 460,857.4 | — |
| `TypedHylo` | `-` | 57,811.5 ± 276.3 | — | 328,664.4 | — |
| `TypedHyloMEval` | `-` | 342,312.8 ± 5,695.2 | — | 1,083,578.4 | — |
| `TypedHyloMId` | `-` | 207,360.9 ± 6,067.1 | — | 165,977.5 | — |
| `TypedHyloMOption` | `-` | 205,882.6 ± 4,920.5 | — | 165,993.5 | — |
| `TypedMutu` | `-` | 66,529.3 ± 1,203.2 | — | 362,440.5 | — |
| `TypedPara` | `-` | 57,647.9 ± 621.6 | — | 361,432.4 | — |
| `TypedParaMEval` | `-` | 362,862.4 ± 5,271.2 | — | 2,033,858.6 | — |
| `TypedParaMId` | `-` | 193,620.9 ± 2,236.0 | — | 362,561.4 | — |
| `TypedParaMOption` | `-` | 200,362.8 ± 3,634.3 | — | 362,577.4 | — |
| `TypedZygo` | `-` | 81,916.3 ± 585.1 | — | 526,256.6 | — |
| `drosteAna` | `-` | 35,859.0 ± 585.7 | — | 327,632.3 | — |
| `drosteCata` | `-` | 31,188.1 ± 660.2 | — | 164,824.2 | — |
| `drosteHylo` | `-` | 38,827.2 ± 212.2 | — | 328,640.3 | — |
| `handAna` | `-` | 19,019.8 ± 199.9 | — | 163,816.1 | — |
| `handCata` | `-` | 10,076.4 ± 101.5 | — | 0.1 | — |
| `handHylo` | `-` | 7,948.5 ± 600.4 | — | 0.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 1.9 ± 0.0 | 1.9 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 9.8 ± 0.5 | 21.6 ± 0.3 | 72.0 | 168.0 |
| `Modify_6` | `-` | 18.8 ± 0.3 | 48.0 ± 4.9 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 4,623.4 ± 166.4 | — | 20,200.7 | — |
| `FoldNested` | `size=64` | 415.4 ± 12.4 | — | 2,648.0 | — |
| `FoldNested` | `size=8` | 40.1 ± 1.0 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,788.4 ± 55.5 | 24,364.7 ± 158.2 | 12,312.3 | 162,563.9 |
| `FoldPrices` | `size=64` | 122.0 ± 6.0 | 1,723.4 ± 31.7 | 1,560.0 | 15,408.0 |
| `FoldPrices` | `size=8` | 16.6 ± 0.3 | 231.8 ± 2.3 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 6,836.3 ± 161.6 | 26,592.9 ± 207.8 | 36,897.1 | 176,885.7 |
| `Modify` | `size=64` | 659.0 ± 4.4 | 1,523.6 ± 11.7 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 79.8 ± 0.8 | 214.4 ± 1.9 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 8.6 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 73.0 ± 0.3 | — | 472.0 | — |
| `ServiceGet` | `-` | 4.0 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 49.6 ± 0.6 | — | 400.0 | — |
| `handDrillGet` | `-` | 12.0 ± 0.3 | — | 120.0 | — |
| `handDrillModify` | `-` | 66.7 ± 0.8 | — | 592.0 | — |
| `handServiceGet` | `-` | 11.6 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 54.3 ± 0.1 | — | 520.0 | — |

