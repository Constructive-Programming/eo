# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `e6ff15f152c4c22cc6d8100a56581a263c94fa08` · date: `2026-12-14` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.5 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 1.2 ± 0.1 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.5 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 7.9 ± 0.1 | 5.0 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 15.9 ± 1.1 | 12.5 ± 0.3 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.5 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.5 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 76.7 ± 3.2 | — | 720.0 | — |
| `ModifyCountry` | `-` | 183.4 ± 4.7 | — | 928.0 | — |
| `ModifyPartner` | `-` | 212.2 ± 4.9 | — | 989.3 | — |
| `ReadCountry` | `-` | 110.3 ± 5.3 | — | 520.0 | — |
| `ReadPartner` | `-` | 117.0 ± 2.9 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 176.6 ± 4.5 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 1,492.5 ± 77.6 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 1,720.0 ± 43.5 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 2,939.9 ± 55.1 | — | 14,088.0 | — |
| `naiveReadCountry` | `-` | 897.9 ± 37.2 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,194.2 ± 41.0 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 490.0 ± 17.5 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 335.3 ± 13.0 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 212.1 ± 3.7 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 246.1 ± 10.1 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 779.2 ± 31.4 | — | 3,696.0 | — |
| `freshDecodeRecord` | `-` | 700.7 ± 17.0 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 1.6 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 28.8 ± 1.1 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 317.6 ± 10.9 | — | 568.0 | — |
| `handwritten_stream` | `-` | 98.4 ± 4.3 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 344.9 ± 8.5 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 1,771.7 ± 47.7 | — | 4,648.0 | — |
| `ClickToJson` | `-` | 1,183.8 ± 28.7 | — | 3,536.0 | — |
| `WideToAvro` | `-` | 422.6 ± 18.7 | — | 2,040.0 | — |
| `WideToJson` | `-` | 283.9 ± 5.5 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 831.0 ± 50.1 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 1,551.4 ± 40.5 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 580.5 ± 20.0 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 927.6 ± 16.7 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 179.3 ± 4.7 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 160.6 ± 9.6 | — | 693.4 | — |
| `circeStrictFull` | `-` | 181.7 ± 6.0 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 368.6 ± 22.3 | — | 2,456.1 | — |
| `jsoniterDefaultsFull` | `-` | 682.2 ± 24.4 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 167.9 ± 3.2 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 710.8 ± 33.2 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 348.9 ± 19.4 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 348.7 ± 16.7 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 107.2 ± 2.0 | — | 832.0 | — |
| `decode_native` | `-` | 9.2 ± 0.2 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 100.8 ± 2.6 | — | 832.0 | — |
| `encode_bridged` | `-` | 123.9 ± 3.7 | — | 1,234.7 | — |
| `encode_native` | `-` | 6.7 ± 0.2 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 119.4 ± 2.7 | — | 1,229.3 | — |
| `fieldGet_bridged` | `-` | 53.0 ± 0.8 | — | 432.0 | — |
| `fieldGet_native` | `-` | 52.8 ± 1.3 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 192.5 ± 8.4 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 87.5 ± 2.6 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 10.3 ± 0.3 | — | 72.0 | — |
| `FirstModify` | `-` | 5.1 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 5.0 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 1.8 ± 0.1 | — | 24.0 | — |
| `handFirstModify` | `-` | 1.8 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 1.7 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 10.7 ± 0.2 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 10.6 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 10.5 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 10.8 ± 0.3 | — | 0.0 | — |
| `getCap` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 2.3 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 18.8 ± 0.7 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 18.3 ± 1.4 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 2.8 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 2.4 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 2.0 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 4.7 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 8.9 ± 0.2 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 8.8 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 4.8 ± 0.2 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 61.7 ± 1.8 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 62.0 ± 2.3 | — | 458.7 | — |
| `modifyFEachDirect` | `-` | 61.0 ± 2.3 | — | 464.0 | — |
| `modifyFEachExt` | `-` | 62.4 ± 1.3 | — | 472.0 | — |
| `modifyFExt` | `-` | 8.8 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 3.8 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 13.9 ± 0.2 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 17.0 ± 0.5 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 13.1 ± 0.2 | — | 160.0 | — |
| `GetterRead` | `-` | 7.5 ± 0.1 | — | 48.0 | — |
| `Patch` | `-` | 3.5 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 9.1 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 12.3 ± 0.2 | — | 160.0 | — |
| `TransformFocus` | `-` | 755.4 ± 16.3 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 970.9 ± 22.4 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 781.5 ± 37.2 | — | 7,346.7 | — |
| `TransformFocusWrite` | `-` | 6.0 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 13.4 ± 0.4 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 12.5 ± 0.3 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 18.9 ± 0.5 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 15.6 ± 0.4 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 6.8 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 2.5 ± 0.1 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 7.4 ± 0.3 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 9.4 ± 0.3 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 703.3 ± 26.5 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 769.2 ± 46.7 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 953.4 ± 75.0 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 2.2 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 13.6 ± 0.3 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 7.5 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 8.8 ± 0.2 | — | 144.0 | — |
| `handCodecModify` | `-` | 8.8 ± 0.3 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.4 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 2.4 ± 0.1 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.2 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.2 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 208.6 ± 5.0 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 286.8 ± 15.8 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 227.4 ± 10.4 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 2.2 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 10.4 ± 0.5 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 2.6 ± 0.1 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.9 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 282.7 ± 8.5 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 280.2 ± 12.0 | — | 744.0 | — |
| `encode_hand` | `-` | 78.1 ± 2.3 | — | 768.0 | — |
| `encode_positional` | `-` | 3,341.5 ± 304.3 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 3,806.2 ± 71.7 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 2.7 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 8.4 ± 0.3 | — | 184.0 | — |
| `buildLens6` | `-` | 15.7 ± 0.4 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 9.9 ± 0.1 | — | 240.0 | — |
| `condHand` | `-` | 506.6 ± 5.7 | — | 2,736.0 | — |
| `condImplied` | `-` | 576.5 ± 22.7 | — | 2,800.0 | — |
| `condLifted` | `-` | 589.8 ± 11.9 | — | 2,872.0 | — |
| `condOptHand` | `-` | 2.8 ± 0.1 | — | 40.0 | — |
| `condOptImplied` | `-` | 5.1 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 5.3 ± 0.2 | — | 40.0 | — |
| `condPrism` | `-` | 531.3 ± 19.0 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 559.2 ± 24.5 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 13.0 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 16.3 ± 0.6 | — | 112.0 | — |
| `kitGenericRead` | `-` | 2.6 ± 0.1 | — | 16.0 | — |
| `kitHandModify` | `-` | 11.9 ± 0.9 | — | 112.0 | — |
| `reuseLeaf` | `-` | 1.6 ± 0.1 | — | 24.0 | — |
| `reuseLens1` | `-` | 9.4 ± 0.2 | — | 40.0 | — |
| `reuseLens3` | `-` | 25.1 ± 1.3 | — | 72.0 | — |
| `reuseLens6` | `-` | 70.4 ± 6.5 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 25.6 ± 0.8 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 736.5 ± 60.2 | 754.2 ± 33.0 | 7,936.1 | 7,936.1 |
| `FoldMap` | `size=64` | 94.1 ± 1.5 | 90.8 ± 1.7 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 10.8 ± 0.4 | 10.4 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 1,554.0 ± 20.8 | 1,567.0 ± 21.5 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 88.8 ± 2.4 | 88.1 ± 1.8 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 12.1 ± 0.2 | 12.1 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 1.9 ± 0.0 | — | 24.0 | — |
| `genPairLensModify` | `-` | 1.9 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 1.1 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 1.6 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 1.6 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 1.1 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 1.7 ± 0.1 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.5 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.3 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 1.1 ± 0.0 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 1.3 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 0.9 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 1.2 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.4 ± 0.0 | 0.3 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 8.5 ± 0.2 | 4.3 ± 0.3 | 0.0 | 0.0 |
| `Get_6` | `-` | 16.3 ± 0.4 | 14.3 ± 1.4 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.4 ± 0.0 | 0.3 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 2.1 ± 0.1 | 2.2 ± 0.1 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 1.7 ± 0.1 | 1.7 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 219,859.1 ± 1,328.2 | — | 1,066,686.5 | — |
| `cModifyId` | `size=64` | 29,285.8 ± 713.1 | — | 136,284.4 | — |
| `cModifyId` | `size=8` | 4,885.1 ± 103.4 | — | 20,704.0 | — |
| `cReadId` | `size=512` | 106,800.3 ± 2,127.0 | — | 797,951.2 | — |
| `cReadId` | `size=64` | 14,050.2 ± 168.3 | — | 101,336.4 | — |
| `cReadId` | `size=8` | 2,117.6 ± 13.9 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 108,221.7 ± 1,341.9 | — | 797,951.6 | — |
| `cReadStreet` | `size=64` | 13,937.3 ± 125.5 | — | 101,336.4 | — |
| `cReadStreet` | `size=8` | 2,161.8 ± 30.4 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 217,941.6 ± 1,286.2 | — | 1,066,638.0 | — |
| `cReplaceId` | `size=64` | 29,609.3 ± 689.4 | — | 136,228.3 | — |
| `cReplaceId` | `size=8` | 4,867.5 ± 68.8 | — | 20,664.0 | — |
| `cSumPrices` | `size=512` | 187,259.0 ± 2,302.2 | — | 1,242,781.3 | — |
| `cSumPrices` | `size=64` | 23,871.3 ± 382.6 | — | 158,096.6 | — |
| `cSumPrices` | `size=8` | 3,355.1 ± 74.7 | — | 22,821.4 | — |
| `jMiss` | `size=512` | 104.4 ± 1.3 | — | 0.0 | — |
| `jMiss` | `size=64` | 101.9 ± 4.5 | — | 0.0 | — |
| `jMiss` | `size=8` | 103.0 ± 4.3 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 108.3 ± 2.2 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 103.8 ± 2.5 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 103.4 ± 3.4 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 106.9 ± 2.3 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 103.4 ± 5.1 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 101.8 ± 2.4 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 103.4 ± 2.8 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 100.1 ± 3.9 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 100.3 ± 3.7 | — | 0.0 | — |
| `jModifyId` | `size=512` | 1,902.4 ± 45.0 | — | 41,920.5 | — |
| `jModifyId` | `size=64` | 245.5 ± 1.5 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 68.9 ± 1.7 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 29.0 ± 0.9 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 29.9 ± 1.8 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 29.2 ± 0.7 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 71,821.7 ± 2,263.5 | — | 132,143.7 | — |
| `jModifyPrices` | `size=64` | 8,589.9 ± 226.9 | — | 16,664.2 | — |
| `jModifyPrices` | `size=8` | 1,111.9 ± 33.8 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 25.3 ± 2.4 | — | 48.0 | — |
| `jReadId` | `size=64` | 25.4 ± 3.1 | — | 48.0 | — |
| `jReadId` | `size=8` | 24.8 ± 1.9 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 118.1 ± 7.3 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 119.6 ± 2.9 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 120.7 ± 3.7 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 1,870.1 ± 27.1 | — | 41,888.5 | — |
| `jReplaceId` | `size=64` | 244.3 ± 3.0 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 63.8 ± 1.3 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 43,691.5 ± 1,104.4 | — | 24,636.1 | — |
| `jSumAbsentStrict` | `size=64` | 5,510.3 ± 117.3 | — | 3,104.2 | — |
| `jSumAbsentStrict` | `size=8` | 769.1 ± 12.1 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 47,587.5 ± 1,784.8 | — | 51,347.7 | — |
| `jSumPrices` | `size=64` | 6,077.9 ± 83.1 | — | 6,536.2 | — |
| `jSumPrices` | `size=8` | 774.8 ± 17.5 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 56.1 ± 1.0 | — | 320.0 | — |
| `MapDrillModify` | `-` | 20.5 ± 0.1 | — | 216.0 | — |
| `MapGet` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 52.2 ± 1.9 | — | 216.0 | — |
| `handEnvUse` | `-` | 58.0 ± 1.9 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 18.8 ± 0.9 | — | 216.0 | — |
| `handMapGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 47.1 ± 2.5 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.5 ± 0.0 | 0.6 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 2.1 ± 0.1 | 2.4 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 17.3 ± 0.6 | 18.8 ± 0.6 | 152.0 | 176.0 |
| `Replace` | `-` | 1.7 ± 0.0 | 1.8 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 10,223.7 ± 301.7 | — | 43,034.7 | — |
| `Fold_powerEach` | `size=256` | 2,063.4 ± 67.2 | — | 9,240.1 | — |
| `Fold_powerEach` | `size=32` | 205.9 ± 6.9 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 38.5 ± 1.4 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 33,766.1 ± 936.4 | — | 331,112.4 | — |
| `Modify_multiFocus` | `size=256` | 8,039.7 ± 260.0 | — | 76,133.9 | — |
| `Modify_multiFocus` | `size=32` | 926.1 ± 28.2 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 115.7 ± 2.5 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 21,284.9 ± 616.1 | — | 115,173.5 | — |
| `Modify_powerEach` | `size=256` | 4,907.9 ± 143.1 | — | 26,080.3 | — |
| `Modify_powerEach` | `size=32` | 630.1 ± 9.8 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 96.4 ± 1.8 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 5,881.4 ± 180.8 | — | 65,577.5 | — |
| `naive_listMap` | `size=256` | 1,401.5 ± 68.4 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 135.9 ± 2.7 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 18.1 ± 0.5 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 2,941.4 ± 60.5 | — | 16,128.8 | — |
| `naive_sumQty` | `size=256` | 386.5 ± 74.3 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 34.4 ± 0.6 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 3.5 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 20.3 ± 0.3 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 60.8 ± 0.6 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 5.1 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 15.2 ± 0.4 | — | 248.0 | — |
| `naive_constSum` | `-` | 0.9 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 18.4 ± 0.3 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 4.1 ± 0.2 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 7.6 ± 0.2 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 88.4 ± 1.8 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 20.2 ± 0.4 | — | 192.0 | — |
| `buildAndUse` | `-` | 583.5 ± 8.1 | — | 2,888.0 | — |
| `reuseUse` | `-` | 528.8 ± 5.8 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 2.1 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 11.3 ± 0.1 | 13.1 ± 1.0 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 0.5 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 25.5 ± 0.6 | 36.2 ± 0.7 | 136.0 | 304.0 |
| `Modify_6` | `-` | 57.9 ± 1.1 | 63.6 ± 3.0 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 18.3 ± 0.3 | 8.1 ± 0.1 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 8.0 ± 0.8 | 8.6 ± 0.4 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 0.6 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 10.4 ± 0.1 | — | 64.0 | — |
| `Replace_0` | `-` | 2.5 ± 0.0 | 2.0 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 4.2 ± 0.1 | 3.6 ± 0.0 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 4.1 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 10.3 ± 0.3 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 10.0 ± 0.2 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 10.2 ± 0.4 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 24,246.5 ± 4,720.2 | — | 92,481.2 | — |
| `ModifyNames` | `size=64` | 2,375.2 ± 116.7 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 316.1 ± 4.2 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 19.9 ± 0.5 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 19.4 ± 0.5 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 19.4 ± 0.4 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 71.6 ± 1.6 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 71.3 ± 2.0 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 71.1 ± 2.0 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 11.7 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 11.7 ± 0.5 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 11.4 ± 0.3 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 20.8 ± 0.6 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 19.8 ± 0.4 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 19.6 ± 0.4 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 57,811.9 ± 1,362.0 | — | 382,780.5 | — |
| `monocleModifyNames` | `size=64` | 5,601.5 ± 97.3 | — | 39,832.2 | — |
| `monocleModifyNames` | `size=8` | 845.8 ± 12.4 | — | 5,410.7 | — |
| `monocleModifyStreet` | `size=512` | 29,217.2 ± 299.5 | — | 169,065.6 | — |
| `monocleModifyStreet` | `size=64` | 3,598.3 ± 101.7 | — | 20,904.1 | — |
| `monocleModifyStreet` | `size=8` | 524.4 ± 12.9 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 14,393.8 ± 200.2 | — | 69,779.4 | — |
| `monocleReadStreet` | `size=64` | 1,808.7 ± 31.0 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 273.3 ± 7.3 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 35,786.3 ± 1,192.2 | — | 226,279.6 | — |
| `naiveModifyNames` | `size=64` | 4,407.8 ± 66.6 | — | 27,936.1 | — |
| `naiveModifyNames` | `size=8` | 651.4 ± 12.2 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 27,745.3 ± 475.3 | — | 169,039.9 | — |
| `naiveModifyStreet` | `size=64` | 3,518.9 ± 29.8 | — | 20,880.1 | — |
| `naiveModifyStreet` | `size=8` | 504.1 ± 18.9 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 14,781.2 ± 606.2 | — | 69,779.5 | — |
| `naiveReadStreet` | `size=64` | 1,880.0 ± 49.3 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 273.2 ± 8.0 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 124,859.5 ± 5,694.4 | — | 618,100.9 | — |
| `Names` | `size=64` | 15,969.2 ± 721.1 | — | 78,763.0 | — |
| `Names` | `size=8` | 2,103.7 ± 48.4 | — | 10,784.1 | — |
| `Street` | `size=512` | 549.8 ± 18.7 | — | 2,720.8 | — |
| `Street` | `size=64` | 525.8 ± 13.1 | — | 2,720.1 | — |
| `Street` | `size=8` | 532.7 ± 9.2 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 512.1 ± 20.7 | — | 2,648.7 | — |
| `StreetCreate` | `size=64` | 519.1 ± 15.0 | — | 2,672.1 | — |
| `StreetCreate` | `size=8` | 505.8 ± 5.6 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 46.0 ± 0.9 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 46.4 ± 1.0 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 43.3 ± 1.1 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 20.6 ± 0.8 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 20.2 ± 1.0 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 20.2 ± 0.2 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 507.3 ± 15.5 | — | 2,664.7 | — |
| `StreetPlace` | `size=64` | 511.7 ± 7.0 | — | 2,688.1 | — |
| `StreetPlace` | `size=8` | 540.6 ± 16.7 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 18.4 ± 0.4 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 19.2 ± 0.5 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 18.1 ± 0.4 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 21.3 ± 0.6 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 20.9 ± 1.4 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 21.5 ± 1.6 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 26.8 ± 0.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=64` | 25.1 ± 0.7 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 25.2 ± 1.0 | — | 232.0 | — |
| `SumPrices` | `size=512` | 5,622.6 ± 161.4 | — | 34,944.3 | — |
| `SumPrices` | `size=64` | 674.0 ± 23.2 | — | 4,472.1 | — |
| `SumPrices` | `size=8` | 74.6 ± 2.2 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 3,828.2 ± 72.3 | — | 20,613.7 | — |
| `SumPricesMiss` | `size=64` | 475.9 ± 16.1 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 60.3 ± 2.9 | — | 448.0 | — |
| `directNames` | `size=512` | 127,756.3 ± 6,257.2 | — | 609,875.0 | — |
| `directNames` | `size=64` | 15,793.5 ± 396.6 | — | 77,698.9 | — |
| `directNames` | `size=8` | 2,161.4 ± 84.9 | — | 10,688.1 | — |
| `directStreet` | `size=512` | 524.5 ± 18.6 | — | 2,704.7 | — |
| `directStreet` | `size=64` | 547.4 ± 20.0 | — | 2,728.1 | — |
| `directStreet` | `size=8` | 538.3 ± 16.2 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 126,534.6 ± 9,434.5 | — | 605,911.9 | — |
| `hcursorNames` | `size=64` | 15,455.8 ± 478.4 | — | 76,802.9 | — |
| `hcursorNames` | `size=8` | 2,177.9 ± 158.1 | — | 10,688.1 | — |
| `hcursorStreet` | `size=512` | 591.7 ± 11.6 | — | 3,019.5 | — |
| `hcursorStreet` | `size=64` | 584.6 ± 13.5 | — | 3,037.4 | — |
| `hcursorStreet` | `size=8` | 590.5 ± 17.5 | — | 3,037.4 | — |
| `monocleNames` | `size=512` | 122,623.5 ± 2,848.1 | — | 1,121,803.8 | — |
| `monocleNames` | `size=64` | 15,476.1 ± 629.4 | — | 132,752.2 | — |
| `monocleNames` | `size=8` | 2,279.5 ± 34.6 | — | 19,498.8 | — |
| `monocleStreet` | `size=512` | 97,917.2 ± 2,287.9 | — | 908,095.3 | — |
| `monocleStreet` | `size=64` | 12,720.3 ± 263.6 | — | 113,826.4 | — |
| `monocleStreet` | `size=8` | 1,881.3 ± 41.0 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 107,594.6 ± 3,105.3 | — | 965,322.3 | — |
| `naiveNames` | `size=64` | 13,721.1 ± 215.6 | — | 120,874.6 | — |
| `naiveNames` | `size=8` | 1,990.9 ± 65.1 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 99,035.9 ± 1,609.2 | — | 908,082.7 | — |
| `naiveStreet` | `size=64` | 13,099.0 ± 224.7 | — | 113,823.8 | — |
| `naiveStreet` | `size=8` | 1,919.4 ± 64.2 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 2,011.2 ± 20.5 | — | 42,025.8 | — |
| `ModifyStreet` | `size=64` | 398.9 ± 8.7 | — | 5,432.0 | — |
| `ModifyStreet` | `size=8` | 187.0 ± 12.5 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 115.8 ± 3.7 | — | 128.1 | — |
| `ReadStreet` | `size=64` | 120.5 ± 1.5 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 119.8 ± 2.8 | — | 128.0 | — |
| `SumPrices` | `size=512` | 49,157.5 ± 1,706.3 | — | 51,376.7 | — |
| `SumPrices` | `size=64` | 6,271.7 ± 114.7 | — | 6,536.7 | — |
| `SumPrices` | `size=8` | 813.7 ± 17.5 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 96,746.5 ± 12,379.4 | — | 333,497.8 | — |
| `monocleModifyStreet` | `size=64` | 11,519.7 ± 191.1 | — | 30,081.1 | — |
| `monocleModifyStreet` | `size=8` | 1,835.6 ± 38.8 | — | 4,664.0 | — |
| `monocleReadStreet` | `size=512` | 50,889.3 ± 1,541.3 | — | 193,195.6 | — |
| `monocleReadStreet` | `size=64` | 6,311.2 ± 266.2 | — | 24,704.6 | — |
| `monocleReadStreet` | `size=8` | 1,071.7 ± 38.6 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 234,259.6 ± 4,710.6 | — | 1,178,280.5 | — |
| `monocleSumPrices` | `size=64` | 9,061.2 ± 197.1 | — | 45,824.9 | — |
| `monocleSumPrices` | `size=8` | 1,354.2 ± 72.2 | — | 6,218.7 | — |
| `naiveModifyStreet` | `size=512` | 91,493.0 ± 2,311.8 | — | 333,509.2 | — |
| `naiveModifyStreet` | `size=64` | 11,360.7 ± 281.2 | — | 30,057.1 | — |
| `naiveModifyStreet` | `size=8` | 1,917.6 ± 74.9 | — | 4,640.0 | — |
| `naiveReadStreet` | `size=512` | 51,074.4 ± 588.0 | — | 193,195.7 | — |
| `naiveReadStreet` | `size=64` | 6,668.6 ± 210.8 | — | 24,704.7 | — |
| `naiveReadStreet` | `size=8` | 1,041.8 ± 26.6 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 56,221.9 ± 1,127.9 | — | 230,088.1 | — |
| `naiveSumPrices` | `size=64` | 6,960.7 ± 193.8 | — | 29,336.7 | — |
| `naiveSumPrices` | `size=8` | 1,064.4 ± 28.8 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 23,793.9 ± 287.2 | — | 781.4 | — |
| `nativeReadStreet` | `size=64` | 3,114.4 ± 87.3 | — | 760.4 | — |
| `nativeReadStreet` | `size=8` | 579.7 ± 13.0 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 42,548.3 ± 993.9 | — | 147,829.8 | — |
| `nativeSumPrices` | `size=64` | 5,249.0 ± 75.2 | — | 18,720.6 | — |
| `nativeSumPrices` | `size=8` | 808.9 ± 24.1 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 1,617.8 ± 41.7 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 157.0 ± 1.9 | — | 568.0 | — |
| `EachModify` | `size=8` | 25.4 ± 0.4 | — | 120.0 | — |
| `handMap` | `size=512` | 1,206.5 ± 25.9 | — | 8,248.0 | — |
| `handMap` | `size=64` | 111.5 ± 2.9 | — | 296.0 | — |
| `handMap` | `size=8` | 14.3 ± 0.3 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 61,941.7 ± 1,486.9 | — | 491,587.4 | — |
| `EverywhereVarName` | `n=512` | 8,411.8 ± 136.8 | — | 61,448.9 | — |
| `EverywhereVarName` | `n=64` | 962.5 ± 23.4 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 79,107.1 ± 2,547.8 | — | 568,104.4 | — |
| `EverywhereVarNameGeneric` | `n=512` | 11,742.3 ± 228.6 | — | 76,481.2 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,180.8 ± 21.9 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 60,074.0 ± 1,206.4 | — | 409,763.7 | — |
| `TransformCDeep` | `n=512` | 5,768.0 ± 252.2 | — | 32,784.6 | — |
| `TransformCDeep` | `n=64` | 675.6 ± 27.9 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 61,477.6 ± 2,910.8 | — | 458,748.7 | — |
| `TransformCExpr` | `n=512` | 7,095.0 ± 258.8 | — | 57,296.7 | — |
| `TransformCExpr` | `n=64` | 925.8 ± 19.4 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 61,880.6 ± 756.7 | — | 397,605.0 | — |
| `TransformDeep` | `n=512` | 4,518.4 ± 82.0 | — | 20,520.5 | — |
| `TransformDeep` | `n=64` | 429.8 ± 13.2 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 52,446.0 ± 759.8 | 97,057.3 ± 1,904.8 | 360,486.2 | 753,686.6 |
| `TransformExpr` | `n=512` | 6,921.6 ± 106.7 | 8,748.7 ± 250.8 | 45,056.7 | 69,584.9 |
| `TransformExpr` | `n=64` | 827.8 ± 8.8 | 1,366.7 ± 35.1 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 101,108.0 ± 3,147.3 | — | 801,130.3 | — |
| `TransformMDeep` | `n=512` | 10,673.2 ± 346.8 | — | 84,209.1 | — |
| `TransformMDeep` | `n=64` | 1,087.2 ± 50.5 | — | 7,160.0 | — |
| `TransformMExpr` | `n=4096` | 79,844.0 ± 1,301.2 | 103,059.2 ± 15,789.7 | 638,418.9 | 849,883.0 |
| `TransformMExpr` | `n=512` | 11,052.1 ± 288.1 | 13,868.1 ± 312.1 | 89,734.5 | 104,657.4 |
| `TransformMExpr` | `n=64` | 1,244.3 ± 15.6 | 1,677.3 ± 159.7 | 9,728.0 | 12,136.0 |
| `UniverseDeep` | `n=4096` | 53,818.6 ± 1,501.8 | — | 360,663.2 | — |
| `UniverseDeep` | `n=512` | 6,916.9 ± 147.9 | — | 45,184.7 | — |
| `UniverseDeep` | `n=64` | 1,033.7 ± 16.2 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 48,148.0 ± 7,415.3 | 2,812,235.7 ± 112,324.0 | 295,011.0 | 4,687,720.7 |
| `UniverseExpr` | `n=512` | 7,475.6 ± 711.1 | 226,614.5 ± 8,651.4 | 36,928.8 | 475,015.1 |
| `UniverseExpr` | `n=64` | 702.4 ± 20.3 | 21,257.2 ± 588.1 | 4,640.0 | 45,424.4 |
| `UniverseJson` | `n=4096` | 109,146.3 ± 2,354.6 | 2,934,877.6 ± 74,363.9 | 393,335.4 | 6,882,845.2 |
| `UniverseJson` | `n=512` | 13,014.4 ± 208.8 | 247,547.8 ± 4,907.1 | 49,193.3 | 699,921.3 |
| `UniverseJson` | `n=64` | 1,610.8 ± 19.6 | 22,244.9 ± 262.4 | 6,152.0 | 73,208.4 |
| `visitorTransformDeep` | `n=4096` | 21,590.9 ± 280.2 | — | 163,871.7 | — |
| `visitorTransformDeep` | `n=512` | 2,482.9 ± 66.8 | — | 20,496.3 | — |
| `visitorTransformDeep` | `n=64` | 232.3 ± 7.4 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 36,727.9 ± 420.9 | — | 360,450.7 | — |
| `visitorTransformExpr` | `n=512` | 4,622.8 ± 82.7 | — | 45,032.5 | — |
| `visitorTransformExpr` | `n=64` | 550.5 ± 10.7 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 35,377.2 ± 5,941.4 | — | 338,671.1 | — |
| `visitorTransformMDeep` | `n=512` | 3,202.7 ± 36.6 | — | 28,704.3 | — |
| `visitorTransformMDeep` | `n=64` | 325.1 ± 3.5 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 47,585.1 ± 945.8 | — | 447,834.6 | — |
| `visitorTransformMExpr` | `n=512` | 5,584.4 ± 80.7 | — | 50,488.6 | — |
| `visitorTransformMExpr` | `n=64` | 720.1 ± 8.2 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 35,622.6 ± 884.0 | — | 196,689.9 | — |
| `visitorUniverseDeep` | `n=512` | 4,256.2 ± 134.4 | — | 24,632.4 | — |
| `visitorUniverseDeep` | `n=64` | 440.1 ± 14.6 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 29,963.8 ± 1,120.5 | — | 196,637.8 | — |
| `visitorUniverseExpr` | `n=512` | 3,650.8 ± 93.8 | — | 24,584.4 | — |
| `visitorUniverseExpr` | `n=64` | 433.1 ± 13.3 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 60,536.4 ± 1,398.5 | — | 196,676.1 | — |
| `visitorUniverseJson` | `n=512` | 5,845.3 ± 72.2 | — | 24,600.6 | — |
| `visitorUniverseJson` | `n=64` | 807.8 ± 18.3 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 1.5 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 5.7 ± 0.2 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 44.9 ± 2.7 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 9.1 ± 0.3 | — | 104.0 | — |
| `UniverseNested` | `-` | 219.1 ± 5.9 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.4 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 1.3 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 4.4 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 7,378.8 ± 98.6 | — | 41,411.5 | — |
| `Modify_powerEach` | `size=16` | 142.6 ± 20.1 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 1,810.7 ± 45.7 | — | 10,688.3 | — |
| `Modify_powerEach` | `size=4` | 58.5 ± 1.0 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 28,373.9 ± 850.0 | — | 164,334.2 | — |
| `Modify_powerEach` | `size=64` | 476.8 ± 11.3 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 30,650.8 ± 960.9 | — | 279,408.1 | — |
| `monocle_powerEach` | `size=16` | 404.0 ± 11.7 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 11,949.7 ± 239.4 | — | 107,329.8 | — |
| `monocle_powerEach` | `size=4` | 101.3 ± 1.9 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 100,834.5 ± 898.1 | — | 967,724.0 | — |
| `monocle_powerEach` | `size=64` | 1,162.3 ± 36.6 | — | 14,520.0 | — |
| `naive_powerEach` | `size=1024` | 4,013.3 ± 106.0 | — | 28,729.9 | — |
| `naive_powerEach` | `size=16` | 49.4 ± 0.9 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 810.8 ± 12.9 | — | 7,224.1 | — |
| `naive_powerEach` | `size=4` | 14.6 ± 0.4 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 14,184.7 ± 347.5 | — | 114,767.2 | — |
| `naive_powerEach` | `size=64` | 203.5 ± 6.8 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 38,452.3 ± 995.9 | — | 210,491.3 | — |
| `Modify_nested` | `size=16` | 858.4 ± 33.3 | — | 4,768.0 | — |
| `Modify_nested` | `size=256` | 10,341.7 ± 231.0 | — | 53,734.5 | — |
| `Modify_nested` | `size=4` | 354.6 ± 6.9 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 2,753.0 ± 162.8 | — | 14,616.3 | — |
| `monocle_nested` | `size=1024` | 123,778.9 ± 2,551.2 | — | 1,118,626.2 | — |
| `monocle_nested` | `size=16` | 1,552.1 ± 298.7 | — | 15,776.1 | — |
| `monocle_nested` | `size=256` | 50,790.8 ± 1,095.8 | — | 430,186.6 | — |
| `monocle_nested` | `size=4` | 667.9 ± 51.5 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 4,615.8 ± 122.8 | — | 58,912.5 | — |
| `naive_nested` | `size=1024` | 13,357.3 ± 509.9 | — | 115,056.3 | — |
| `naive_nested` | `size=16` | 215.6 ± 9.2 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 3,559.7 ± 106.2 | — | 29,018.2 | — |
| `naive_nested` | `size=4` | 71.1 ± 1.2 | — | 792.0 | — |
| `naive_nested` | `size=64` | 855.5 ± 28.4 | — | 7,512.1 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 815.8 ± 21.0 | — | 4,816.0 | — |
| `Modify_sparse` | `size=2048` | 13,548.7 ± 442.6 | — | 104,666.7 | — |
| `Modify_sparse` | `size=32` | 182.7 ± 3.1 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 3,450.7 ± 59.7 | — | 24,784.9 | — |
| `Modify_sparse` | `size=8` | 60.9 ± 1.6 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 2,604.7 ± 85.7 | — | 27,794.8 | — |
| `monocle_sparse` | `size=2048` | 52,982.6 ± 1,389.3 | — | 523,111.2 | — |
| `monocle_sparse` | `size=32` | 729.6 ± 70.2 | — | 7,024.0 | — |
| `monocle_sparse` | `size=512` | 17,979.3 ± 450.4 | — | 166,676.4 | — |
| `monocle_sparse` | `size=8` | 200.4 ± 3.6 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 154.7 ± 2.4 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 2,969.4 ± 44.9 | — | 24,610.4 | — |
| `naive_sparse` | `size=32` | 40.7 ± 0.4 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 714.1 ± 44.0 | — | 6,176.2 | — |
| `naive_sparse` | `size=8` | 13.0 ± 0.2 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.4 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.4 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 0.5 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 1.4 ± 0.0 | 1.4 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 1.4 ± 0.0 | 1.4 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 1.4 ± 0.0 | 1.5 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 1.3 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 10.9 ± 0.2 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 18.2 ± 0.3 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 1.0 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 2.9 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 4.6 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 50,026.7 ± 1,198.7 | — | 458,656.4 | — |
| `Cata` | `-` | 31,446.7 ± 995.5 | — | 99,288.2 | — |
| `DerivedAna` | `-` | 18,189.6 ± 343.5 | — | 262,096.1 | — |
| `DerivedCata` | `-` | 12,027.0 ± 143.1 | — | 0.1 | — |
| `DerivedPara` | `-` | 32,651.9 ± 963.1 | — | 361,408.2 | — |
| `FusedAna` | `-` | 10,791.4 ± 384.2 | — | 163,816.1 | — |
| `FusedCata` | `-` | 7,877.5 ± 187.9 | — | 0.1 | — |
| `FusedHylo` | `-` | 6,325.1 ± 165.5 | — | 0.0 | — |
| `Hylo` | `-` | 47,631.1 ± 1,198.0 | — | 295,848.3 | — |
| `TypedAna` | `-` | 31,288.5 ± 1,211.7 | — | 327,656.2 | — |
| `TypedAnaMEval` | `-` | 171,785.3 ± 4,613.9 | — | 820,513.2 | — |
| `TypedAnaMId` | `-` | 120,407.4 ± 3,904.5 | — | 328,784.9 | — |
| `TypedAnaMOption` | `-` | 117,729.9 ± 2,664.4 | — | 328,800.9 | — |
| `TypedApo` | `-` | 48,545.4 ± 591.7 | — | 458,712.3 | — |
| `TypedApoMEval` | `-` | 312,616.3 ± 9,313.7 | — | 2,131,074.2 | — |
| `TypedApoMId` | `-` | 139,391.6 ± 2,603.5 | — | 590,897.0 | — |
| `TypedApoMOption` | `-` | 137,518.5 ± 1,482.6 | — | 590,913.0 | — |
| `TypedCata` | `-` | 32,362.3 ± 420.4 | — | 164,848.2 | — |
| `TypedCataMEval` | `-` | 172,546.8 ± 2,059.4 | — | 625,121.2 | — |
| `TypedCataMId` | `-` | 123,594.1 ± 4,498.1 | — | 165,977.0 | — |
| `TypedCataMOption` | `-` | 117,218.6 ± 3,762.9 | — | 166,008.9 | — |
| `TypedElgot` | `-` | 29,490.7 ± 672.8 | — | 208,512.2 | — |
| `TypedElgotMEval` | `-` | 206,431.3 ± 3,798.0 | — | 919,785.5 | — |
| `TypedElgotMId` | `-` | 122,883.8 ± 3,195.6 | — | 231,497.0 | — |
| `TypedElgotMOption` | `-` | 126,834.8 ± 2,898.6 | — | 231,513.0 | — |
| `TypedFutu` | `-` | 51,497.8 ± 973.0 | — | 458,712.4 | — |
| `TypedFutuMEval` | `-` | 176,463.8 ± 3,162.6 | — | 951,569.2 | — |
| `TypedFutuMId` | `-` | 124,178.5 ± 2,908.5 | — | 459,840.9 | — |
| `TypedFutuMOption` | `-` | 126,486.2 ± 2,059.1 | — | 459,856.9 | — |
| `TypedHisto` | `-` | 37,521.2 ± 482.1 | — | 361,432.3 | — |
| `TypedHistoMEval` | `-` | 246,095.3 ± 2,549.7 | — | 2,099,489.7 | — |
| `TypedHistoMId` | `-` | 129,907.7 ± 3,106.8 | — | 460,840.9 | — |
| `TypedHistoMOption` | `-` | 132,681.3 ± 4,161.2 | — | 460,872.9 | — |
| `TypedHylo` | `-` | 17,926.6 ± 310.3 | — | 98,280.1 | — |
| `TypedHyloMEval` | `-` | 216,795.6 ± 6,898.4 | — | 1,083,641.5 | — |
| `TypedHyloMId` | `-` | 141,326.1 ± 3,003.1 | — | 165,977.0 | — |
| `TypedHyloMOption` | `-` | 152,615.6 ± 6,076.7 | — | 165,993.1 | — |
| `TypedMutu` | `-` | 48,335.5 ± 1,134.7 | — | 362,440.3 | — |
| `TypedPara` | `-` | 40,517.2 ± 958.4 | — | 361,432.3 | — |
| `TypedParaMEval` | `-` | 249,230.4 ± 5,253.4 | — | 2,001,209.8 | — |
| `TypedParaMId` | `-` | 131,715.6 ± 3,472.1 | — | 362,560.9 | — |
| `TypedParaMOption` | `-` | 136,819.2 ± 7,118.7 | — | 362,593.0 | — |
| `TypedZygo` | `-` | 54,467.4 ± 1,342.7 | — | 526,256.4 | — |
| `drosteAna` | `-` | 22,873.8 ± 405.3 | — | 327,632.2 | — |
| `drosteCata` | `-` | 22,254.0 ± 220.4 | — | 164,824.2 | — |
| `drosteHylo` | `-` | 26,112.9 ± 382.7 | — | 328,640.2 | — |
| `handAna` | `-` | 10,733.5 ± 463.0 | — | 163,816.1 | — |
| `handCata` | `-` | 7,201.5 ± 145.2 | — | 0.1 | — |
| `handHylo` | `-` | 6,056.4 ± 223.9 | — | 0.0 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 11,535.7 ± 281.6 | — | 163,816.1 | — |
| `anaFused` | `shape=spine` | 127,707.2 ± 1,882.1 | — | 362,566.3 | — |
| `anaFusedValue` | `shape=balanced` | 22,586.0 ± 381.1 | — | 262,096.2 | — |
| `anaFusedValue` | `shape=spine` | 131,682.3 ± 1,503.8 | — | 391,220.9 | — |
| `anaGeneric` | `shape=balanced` | 24,436.0 ± 452.0 | — | 327,632.2 | — |
| `anaGeneric` | `shape=spine` | 140,046.6 ± 4,128.5 | — | 391,217.0 | — |
| `anaHand` | `shape=balanced` | 10,919.7 ± 332.0 | — | 163,816.1 | — |
| `anaHand` | `shape=spine` | 13,502.3 ± 278.9 | — | 163,856.1 | — |
| `anaHandBasis` | `shape=balanced` | 31,756.2 ± 986.8 | — | 327,656.2 | — |
| `anaHandBasis` | `shape=spine` | 158,395.3 ± 3,631.2 | — | 591,961.1 | — |
| `anaUntyped` | `shape=balanced` | 49,722.1 ± 1,218.3 | — | 458,656.4 | — |
| `anaUntyped` | `shape=spine` | 74,072.8 ± 1,783.5 | — | 669,984.5 | — |
| `cataFused` | `shape=balanced` | 8,162.5 ± 240.1 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 40,487.6 ± 1,174.4 | — | 4.9 | — |
| `cataFusedValue` | `shape=balanced` | 12,865.6 ± 419.1 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 53,719.0 ± 2,661.6 | — | 8,200.7 | — |
| `cataGeneric` | `shape=balanced` | 24,689.5 ± 659.4 | — | 164,824.2 | — |
| `cataGeneric` | `shape=spine` | 93,363.4 ± 5,054.5 | — | 227,376.7 | — |
| `cataHand` | `shape=balanced` | 7,091.5 ± 130.9 | — | 0.0 | — |
| `cataHand` | `shape=spine` | 8,810.0 ± 75.2 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 30,509.6 ± 341.5 | — | 164,848.2 | — |
| `cataHandBasis` | `shape=spine` | 118,017.3 ± 3,833.8 | — | 428,132.4 | — |
| `cataUntyped` | `shape=balanced` | 32,008.1 ± 703.6 | — | 99,288.2 | — |
| `cataUntyped` | `shape=spine` | 62,811.1 ± 1,689.4 | — | 293,056.4 | — |
| `hyloFused` | `shape=balanced` | 6,412.7 ± 97.7 | — | 0.0 | — |
| `hyloFused` | `shape=spine` | 93,844.9 ± 1,528.2 | — | 198,730.5 | — |
| `hyloFusedValue` | `shape=balanced` | 21,833.8 ± 590.2 | — | 98,280.2 | — |
| `hyloFusedValue` | `shape=spine` | 108,024.7 ± 1,620.8 | — | 227,378.3 | — |
| `hyloGeneric` | `shape=balanced` | 31,370.9 ± 539.6 | — | 263,128.2 | — |
| `hyloGeneric` | `shape=spine` | 144,088.1 ± 1,718.5 | — | 389,178.4 | — |
| `hyloHand` | `shape=balanced` | 6,032.5 ± 129.4 | — | 0.0 | — |
| `hyloHand` | `shape=spine` | 6,577.4 ± 67.3 | — | 0.0 | — |
| `hyloUntyped` | `shape=balanced` | 46,548.1 ± 392.7 | — | 295,848.3 | — |
| `hyloUntyped` | `shape=spine` | 75,830.6 ± 1,556.3 | — | 741,728.5 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 1.2 ± 0.0 | 1.3 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 6.7 ± 0.1 | 14.4 ± 0.4 | 72.0 | 168.0 |
| `Modify_6` | `-` | 12.6 ± 0.3 | 30.2 ± 0.8 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 1.7 ± 0.0 | 1.7 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 3,461.3 ± 83.3 | — | 20,200.5 | — |
| `FoldNested` | `size=64` | 312.9 ± 15.0 | — | 2,704.0 | — |
| `FoldNested` | `size=8` | 27.4 ± 0.4 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,412.4 ± 40.0 | 17,002.8 ± 484.2 | 12,312.2 | 162,562.7 |
| `FoldPrices` | `size=64` | 93.0 ± 2.6 | 1,470.4 ± 48.8 | 1,560.0 | 15,408.0 |
| `FoldPrices` | `size=8` | 11.9 ± 0.3 | 167.1 ± 3.4 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 5,168.6 ± 131.4 | 18,724.9 ± 577.1 | 36,896.8 | 176,883.0 |
| `Modify` | `size=64` | 643.7 ± 8.2 | 1,366.1 ± 20.9 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 53.4 ± 1.2 | 170.3 ± 2.4 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 6.2 ± 0.2 | — | 0.0 | — |
| `DrillModify` | `-` | 64.2 ± 2.9 | — | 472.0 | — |
| `ServiceGet` | `-` | 3.0 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 50.1 ± 1.2 | — | 400.0 | — |
| `handDrillGet` | `-` | 8.0 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 58.3 ± 1.3 | — | 592.0 | — |
| `handServiceGet` | `-` | 7.8 ± 0.2 | — | 120.0 | — |
| `handServiceReplace` | `-` | 52.9 ± 0.8 | — | 520.0 | — |

