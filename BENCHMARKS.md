# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `6ade783570073e28a7844577ebb6f26b9b9f1d28` · date: `2026-12-14` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.7 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 1.8 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.7 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 12.0 ± 0.1 | 8.0 ± 0.0 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 22.8 ± 0.2 | 19.7 ± 0.7 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 116.3 ± 0.9 | — | 720.0 | — |
| `ModifyCountry` | `-` | 229.0 ± 6.4 | — | 928.0 | — |
| `ModifyPartner` | `-` | 273.0 ± 2.9 | — | 984.0 | — |
| `ReadCountry` | `-` | 140.7 ± 2.0 | — | 520.0 | — |
| `ReadPartner` | `-` | 163.2 ± 3.0 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 238.7 ± 6.4 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,013.6 ± 33.2 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,373.2 ± 33.8 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 3,775.5 ± 43.7 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,210.0 ± 13.1 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,521.2 ± 8.2 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 687.7 ± 10.1 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 443.7 ± 6.3 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 309.5 ± 3.1 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 331.4 ± 1.4 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 999.4 ± 3.5 | — | 3,709.3 | — |
| `freshDecodeRecord` | `-` | 983.3 ± 17.2 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 2.3 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 44.0 ± 0.8 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 460.8 ± 13.6 | — | 562.7 | — |
| `handwritten_stream` | `-` | 116.5 ± 0.8 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 548.7 ± 21.8 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,260.6 ± 12.4 | — | 4,674.7 | — |
| `ClickToJson` | `-` | 1,536.2 ± 22.2 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 571.5 ± 14.4 | — | 2,040.0 | — |
| `WideToJson` | `-` | 434.3 ± 26.9 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,015.9 ± 22.9 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,042.8 ± 11.2 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 699.5 ± 18.3 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,342.1 ± 19.2 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 276.6 ± 5.9 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 258.7 ± 21.6 | — | 768.0 | — |
| `circeStrictFull` | `-` | 276.5 ± 2.0 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 2.4 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 508.5 ± 14.1 | — | 2,482.7 | — |
| `jsoniterDefaultsFull` | `-` | 862.5 ± 25.5 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 245.7 ± 3.6 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 865.1 ± 10.7 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 307.2 ± 3.0 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 522.9 ± 11.7 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 152.1 ± 2.6 | — | 832.0 | — |
| `decode_native` | `-` | 14.5 ± 0.1 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 144.8 ± 2.3 | — | 832.0 | — |
| `encode_bridged` | `-` | 179.1 ± 3.8 | — | 1,229.3 | — |
| `encode_native` | `-` | 10.4 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 175.2 ± 2.3 | — | 1,224.0 | — |
| `fieldGet_bridged` | `-` | 92.6 ± 21.1 | — | 432.0 | — |
| `fieldGet_native` | `-` | 78.5 ± 0.7 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 268.5 ± 2.4 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 131.6 ± 0.9 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 22.0 ± 11.8 | — | 72.0 | — |
| `FirstModify` | `-` | 8.6 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 8.6 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 2.6 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 2.4 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 2.4 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 16.3 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 16.6 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 16.3 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 16.2 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.8 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 3.2 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 24.8 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 22.0 ± 0.1 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 4.1 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 3.7 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 3.1 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 6.8 ± 0.0 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.4 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 12.0 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 6.8 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 93.6 ± 1.2 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 94.7 ± 0.4 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 91.7 ± 0.5 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 95.0 ± 1.0 | — | 472.0 | — |
| `modifyFExt` | `-` | 12.1 ± 0.1 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 5.9 ± 0.0 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 21.0 ± 0.2 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 25.4 ± 0.2 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 20.7 ± 0.3 | — | 160.0 | — |
| `GetterRead` | `-` | 10.6 ± 0.0 | — | 48.0 | — |
| `Patch` | `-` | 5.1 ± 0.0 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 12.8 ± 0.1 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 17.7 ± 0.5 | — | 160.0 | — |
| `TransformFocus` | `-` | 676.6 ± 24.9 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 908.2 ± 8.5 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 692.4 ± 4.4 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 7.2 ± 0.0 | — | 48.0 | — |
| `TransformImage` | `-` | 18.0 ± 0.1 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 19.1 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 29.3 ± 0.4 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 23.1 ± 0.2 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 11.0 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 3.8 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 11.0 ± 0.0 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 17.0 ± 0.1 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 654.3 ± 5.4 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 790.2 ± 8.2 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,084.6 ± 9.5 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 3.7 ± 0.0 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 21.4 ± 0.1 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 11.9 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 15.9 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 11.5 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 3.7 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 1.5 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 1.5 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 371.0 ± 4.2 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 319.0 ± 1.6 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 261.8 ± 0.8 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 3.9 ± 0.0 | — | 48.0 | — |
| `handTransformImage` | `-` | 15.1 ± 0.2 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 4.6 ± 0.4 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.7 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 456.7 ± 4.2 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 463.0 ± 12.0 | — | 744.0 | — |
| `encode_hand` | `-` | 111.7 ± 0.6 | — | 768.0 | — |
| `encode_positional` | `-` | 5,195.8 ± 74.1 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 6,286.3 ± 96.3 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 3.9 ± 0.0 | — | 72.0 | — |
| `buildLens3` | `-` | 17.1 ± 0.1 | — | 184.0 | — |
| `buildLens6` | `-` | 31.8 ± 0.4 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 20.5 ± 0.0 | — | 240.0 | — |
| `condHand` | `-` | 761.6 ± 45.7 | — | 2,736.0 | — |
| `condImplied` | `-` | 773.2 ± 6.3 | — | 2,800.0 | — |
| `condLifted` | `-` | 785.1 ± 18.1 | — | 2,872.0 | — |
| `condOptHand` | `-` | 3.8 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 6.8 ± 0.0 | — | 40.0 | — |
| `condOptLifted` | `-` | 7.8 ± 0.2 | — | 40.0 | — |
| `condPrism` | `-` | 751.1 ± 19.0 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 765.3 ± 9.3 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 19.1 ± 0.3 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.4 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 23.6 ± 0.2 | — | 112.0 | — |
| `kitGenericRead` | `-` | 3.7 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 14.4 ± 0.1 | — | 112.0 | — |
| `reuseLeaf` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 12.9 ± 0.2 | — | 40.0 | — |
| `reuseLens3` | `-` | 37.4 ± 0.1 | — | 72.0 | — |
| `reuseLens6` | `-` | 105.3 ± 1.0 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 37.5 ± 0.9 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,085.4 ± 11.8 | 1,078.9 ± 6.1 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 124.8 ± 0.4 | 127.8 ± 3.1 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 16.3 ± 0.1 | 15.9 ± 0.0 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 1,904.3 ± 52.8 | 1,883.1 ± 47.3 | 12,312.3 | 12,312.3 |
| `FoldPrices` | `size=64` | 119.0 ± 0.8 | 119.1 ± 0.7 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 16.5 ± 0.1 | 16.4 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 2.9 ± 0.0 | — | 24.0 | — |
| `genPairLensModify` | `-` | 2.8 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 1.6 ± 0.0 | — | 16.0 | — |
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
| `rawPairLensModify` | `-` | 2.2 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 1.4 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 1.8 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.7 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 14.0 ± 0.1 | 6.9 ± 0.5 | 0.0 | 0.0 |
| `Get_6` | `-` | 24.6 ± 0.1 | 20.6 ± 1.8 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.7 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 2.8 ± 0.0 | 2.9 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 2.6 ± 0.0 | 2.5 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 323,818.3 ± 2,546.2 | — | 1,066,717.2 | — |
| `cModifyId` | `size=64` | 41,800.7 ± 422.4 | — | 136,291.0 | — |
| `cModifyId` | `size=8` | 6,872.3 ± 47.3 | — | 20,704.1 | — |
| `cReadId` | `size=512` | 159,343.0 ± 612.5 | — | 797,965.3 | — |
| `cReadId` | `size=64` | 20,420.0 ± 420.3 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,093.8 ± 20.4 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 159,755.5 ± 1,356.4 | — | 797,965.4 | — |
| `cReadStreet` | `size=64` | 20,349.4 ± 80.2 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,105.7 ± 13.7 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 323,503.2 ± 2,759.3 | — | 1,066,652.0 | — |
| `cReplaceId` | `size=64` | 41,998.6 ± 530.6 | — | 136,243.0 | — |
| `cReplaceId` | `size=8` | 6,817.8 ± 166.3 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 267,908.8 ± 1,607.8 | — | 1,242,804.2 | — |
| `cSumPrices` | `size=64` | 33,472.1 ± 404.2 | — | 157,761.6 | — |
| `cSumPrices` | `size=8` | 4,717.0 ± 36.6 | — | 22,792.0 | — |
| `jMiss` | `size=512` | 144.9 ± 1.5 | — | 0.0 | — |
| `jMiss` | `size=64` | 145.9 ± 1.3 | — | 0.0 | — |
| `jMiss` | `size=8` | 146.2 ± 1.2 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 146.9 ± 1.4 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 149.9 ± 4.3 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 145.4 ± 1.7 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 152.2 ± 5.0 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 148.4 ± 4.1 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 149.4 ± 5.3 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 147.4 ± 1.8 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 145.9 ± 2.1 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 148.3 ± 5.6 | — | 0.0 | — |
| `jModifyId` | `size=512` | 2,679.9 ± 8.4 | — | 41,920.8 | — |
| `jModifyId` | `size=64` | 246.7 ± 3.1 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 81.3 ± 0.7 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 37.0 ± 0.2 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 37.2 ± 0.7 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 37.0 ± 0.4 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 97,277.3 ± 933.9 | — | 132,136.5 | — |
| `jModifyPrices` | `size=64` | 11,874.9 ± 138.9 | — | 16,664.3 | — |
| `jModifyPrices` | `size=8` | 1,521.2 ± 17.0 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 30.0 ± 0.5 | — | 48.0 | — |
| `jReadId` | `size=64` | 30.1 ± 0.8 | — | 48.0 | — |
| `jReadId` | `size=8` | 29.8 ± 0.5 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 162.1 ± 1.4 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 161.9 ± 1.0 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 162.7 ± 1.4 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 2,689.5 ± 25.9 | — | 41,888.8 | — |
| `jReplaceId` | `size=64` | 245.7 ± 7.2 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 81.2 ± 3.4 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 64,941.1 ± 1,434.3 | — | 24,651.5 | — |
| `jSumAbsentStrict` | `size=64` | 8,211.4 ± 165.1 | — | 3,104.2 | — |
| `jSumAbsentStrict` | `size=8` | 1,124.9 ± 30.1 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 71,281.2 ± 1,415.2 | — | 51,333.6 | — |
| `jSumPrices` | `size=64` | 8,763.9 ± 60.8 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,147.6 ± 6.9 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 65.7 ± 1.0 | — | 320.0 | — |
| `MapDrillModify` | `-` | 31.8 ± 1.1 | — | 216.0 | — |
| `MapGet` | `-` | 1.8 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 53.4 ± 1.0 | — | 216.0 | — |
| `handEnvUse` | `-` | 65.1 ± 0.6 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 27.9 ± 0.2 | — | 216.0 | — |
| `handMapGet` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 51.9 ± 0.3 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 3.0 ± 0.0 | 3.5 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 22.1 ± 0.2 | 23.3 ± 0.1 | 152.0 | 176.0 |
| `Replace` | `-` | 2.7 ± 0.0 | 2.7 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 13,197.0 ± 487.6 | — | 43,035.4 | — |
| `Fold_powerEach` | `size=256` | 2,912.5 ± 37.8 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 300.5 ± 2.2 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 61.0 ± 0.5 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 46,467.9 ± 1,042.9 | — | 331,141.2 | — |
| `Modify_multiFocus` | `size=256` | 10,596.9 ± 444.0 | — | 76,134.1 | — |
| `Modify_multiFocus` | `size=32` | 1,083.0 ± 8.9 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 160.6 ± 2.2 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 30,322.2 ± 847.2 | — | 115,175.9 | — |
| `Modify_powerEach` | `size=256` | 6,656.8 ± 829.2 | — | 26,080.5 | — |
| `Modify_powerEach` | `size=32` | 844.2 ± 78.4 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 135.8 ± 14.3 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 7,996.6 ± 110.4 | — | 65,578.1 | — |
| `naive_listMap` | `size=256` | 2,022.3 ± 11.3 | — | 16,424.1 | — |
| `naive_listMap` | `size=32` | 213.7 ± 2.5 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 30.7 ± 0.2 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 3,752.0 ± 119.6 | — | 16,129.0 | — |
| `naive_sumQty` | `size=256` | 694.0 ± 40.4 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 50.0 ± 0.2 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 5.6 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 27.6 ± 0.5 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.5 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 89.1 ± 1.1 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 6.8 ± 0.0 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 21.0 ± 0.1 | — | 248.0 | — |
| `naive_constSum` | `-` | 1.4 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 25.7 ± 0.1 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 6.3 ± 0.0 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 11.5 ± 0.1 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 127.3 ± 0.7 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 32.8 ± 0.6 | — | 192.0 | — |
| `buildAndUse` | `-` | 803.4 ± 13.6 | — | 2,888.0 | — |
| `reuseUse` | `-` | 761.2 ± 13.3 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 2.9 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 16.5 ± 0.1 | 17.7 ± 0.2 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 0.8 ± 0.0 | 1.1 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 37.1 ± 0.4 | 52.7 ± 0.3 | 136.0 | 304.0 |
| `Modify_6` | `-` | 93.0 ± 1.3 | 86.9 ± 0.7 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 26.9 ± 0.2 | 11.6 ± 0.6 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 12.7 ± 0.1 | 13.0 ± 0.2 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 14.6 ± 0.3 | — | 64.0 | — |
| `Replace_0` | `-` | 3.5 ± 0.0 | 2.9 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 6.0 ± 0.0 | 6.0 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 5.8 ± 0.0 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 13.7 ± 0.3 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 13.7 ± 0.3 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 13.6 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 24,999.9 ± 426.1 | — | 92,470.8 | — |
| `ModifyNames` | `size=64` | 3,091.4 ± 16.2 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 448.7 ± 6.1 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 26.7 ± 0.3 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 28.0 ± 2.2 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 26.7 ± 0.4 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 96.3 ± 0.6 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 96.7 ± 3.0 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 94.5 ± 0.5 | — | 320.0 | — |
| `ModifyStrictMiss` | `size=512` | 15.8 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 15.8 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 15.9 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 27.4 ± 0.6 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 27.1 ± 0.3 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 27.5 ± 0.6 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 74,372.2 ± 949.9 | — | 382,784.8 | — |
| `monocleModifyNames` | `size=64` | 7,477.0 ± 33.4 | — | 39,832.3 | — |
| `monocleModifyNames` | `size=8` | 1,032.4 ± 9.9 | — | 5,421.3 | — |
| `monocleModifyStreet` | `size=512` | 37,785.1 ± 344.1 | — | 169,074.8 | — |
| `monocleModifyStreet` | `size=64` | 4,861.1 ± 27.9 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 687.3 ± 10.6 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 21,193.5 ± 34.5 | — | 69,781.1 | — |
| `monocleReadStreet` | `size=64` | 2,743.1 ± 61.0 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 387.1 ± 6.4 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 49,397.4 ± 195.3 | — | 226,290.6 | — |
| `naiveModifyNames` | `size=64` | 6,231.5 ± 22.5 | — | 27,936.2 | — |
| `naiveModifyNames` | `size=8` | 856.4 ± 47.2 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 37,611.3 ± 450.4 | — | 169,050.4 | — |
| `naiveModifyStreet` | `size=64` | 4,900.9 ± 29.8 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 694.3 ± 5.8 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 21,032.4 ± 295.0 | — | 69,781.0 | — |
| `naiveReadStreet` | `size=64` | 2,735.7 ± 41.0 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 384.6 ± 3.4 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 185,970.9 ± 3,564.5 | — | 626,395.0 | — |
| `Names` | `size=64` | 22,809.9 ± 291.4 | — | 79,284.2 | — |
| `Names` | `size=8` | 2,956.7 ± 78.5 | — | 10,712.1 | — |
| `Street` | `size=512` | 743.1 ± 20.5 | — | 2,697.0 | — |
| `Street` | `size=64` | 748.2 ± 20.5 | — | 2,720.1 | — |
| `Street` | `size=8` | 729.7 ± 19.0 | — | 2,696.0 | — |
| `StreetCreate` | `size=512` | 746.8 ± 16.5 | — | 2,673.0 | — |
| `StreetCreate` | `size=64` | 714.6 ± 8.4 | — | 2,672.1 | — |
| `StreetCreate` | `size=8` | 722.7 ± 17.1 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 64.8 ± 0.2 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 64.2 ± 1.6 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 61.8 ± 0.8 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 28.4 ± 0.3 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 30.3 ± 3.3 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 28.4 ± 0.3 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 733.6 ± 9.0 | — | 2,665.0 | — |
| `StreetPlace` | `size=64` | 730.3 ± 20.2 | — | 2,688.1 | — |
| `StreetPlace` | `size=8` | 710.8 ± 3.5 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 25.6 ± 0.4 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 25.7 ± 0.4 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 25.8 ± 0.5 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 29.7 ± 1.0 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 30.0 ± 1.0 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 29.1 ± 1.0 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 38.9 ± 0.3 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 36.9 ± 0.5 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 35.8 ± 0.2 | — | 232.0 | — |
| `SumPrices` | `size=512` | 7,846.8 ± 79.0 | — | 34,963.7 | — |
| `SumPrices` | `size=64` | 914.6 ± 4.8 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 106.0 ± 1.4 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 4,937.6 ± 45.6 | — | 20,615.4 | — |
| `SumPricesMiss` | `size=64` | 585.5 ± 2.8 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 88.1 ± 1.4 | — | 448.0 | — |
| `directNames` | `size=512` | 176,219.1 ± 5,931.1 | — | 605,836.0 | — |
| `directNames` | `size=64` | 21,659.6 ± 220.2 | — | 77,180.0 | — |
| `directNames` | `size=8` | 2,993.9 ± 31.1 | — | 10,688.1 | — |
| `directStreet` | `size=512` | 760.7 ± 7.7 | — | 2,729.1 | — |
| `directStreet` | `size=64` | 744.1 ± 18.2 | — | 2,728.1 | — |
| `directStreet` | `size=8` | 732.0 ± 8.0 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 180,385.1 ± 2,608.5 | — | 614,195.2 | — |
| `hcursorNames` | `size=64` | 21,713.2 ± 713.6 | — | 76,804.0 | — |
| `hcursorNames` | `size=8` | 3,074.5 ± 69.0 | — | 10,832.1 | — |
| `hcursorStreet` | `size=512` | 817.7 ± 29.9 | — | 3,038.5 | — |
| `hcursorStreet` | `size=64` | 767.5 ± 4.5 | — | 3,032.1 | — |
| `hcursorStreet` | `size=8` | 782.8 ± 22.3 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 177,827.9 ± 3,061.4 | — | 1,121,882.4 | — |
| `monocleNames` | `size=64` | 19,048.7 ± 197.0 | — | 132,768.9 | — |
| `monocleNames` | `size=8` | 2,822.1 ± 16.6 | — | 19,493.4 | — |
| `monocleStreet` | `size=512` | 136,181.3 ± 3,440.6 | — | 902,661.7 | — |
| `monocleStreet` | `size=64` | 16,369.8 ± 142.0 | — | 113,837.7 | — |
| `monocleStreet` | `size=8` | 2,457.0 ± 19.3 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 150,150.3 ± 4,584.0 | — | 965,378.0 | — |
| `naiveNames` | `size=64` | 17,750.2 ± 178.3 | — | 120,859.3 | — |
| `naiveNames` | `size=8` | 2,601.3 ± 18.0 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 135,207.4 ± 1,897.6 | — | 908,130.9 | — |
| `naiveStreet` | `size=64` | 16,409.9 ± 121.0 | — | 113,819.0 | — |
| `naiveStreet` | `size=8` | 2,462.2 ± 12.1 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 2,860.1 ± 7.6 | — | 42,026.5 | — |
| `ModifyStreet` | `size=64` | 403.3 ± 4.5 | — | 5,432.0 | — |
| `ModifyStreet` | `size=8` | 234.1 ± 4.0 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 160.6 ± 3.6 | — | 128.1 | — |
| `ReadStreet` | `size=64` | 164.1 ± 1.3 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 164.4 ± 1.3 | — | 128.0 | — |
| `SumPrices` | `size=512` | 70,669.9 ± 996.0 | — | 51,376.9 | — |
| `SumPrices` | `size=64` | 8,769.7 ± 87.8 | — | 6,537.0 | — |
| `SumPrices` | `size=8` | 1,166.5 ± 11.8 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 127,776.9 ± 1,383.7 | — | 333,513.1 | — |
| `monocleModifyStreet` | `size=64` | 15,361.9 ± 98.0 | — | 30,081.5 | — |
| `monocleModifyStreet` | `size=8` | 2,355.6 ± 24.1 | — | 4,664.0 | — |
| `monocleReadStreet` | `size=512` | 73,146.3 ± 619.6 | — | 193,214.6 | — |
| `monocleReadStreet` | `size=64` | 9,158.8 ± 124.7 | — | 24,704.9 | — |
| `monocleReadStreet` | `size=8` | 1,404.6 ± 6.0 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 346,521.9 ± 2,544.7 | — | 1,178,376.6 | — |
| `monocleSumPrices` | `size=64` | 12,249.7 ± 118.0 | — | 45,817.3 | — |
| `monocleSumPrices` | `size=8` | 1,853.7 ± 28.6 | — | 6,448.0 | — |
| `naiveModifyStreet` | `size=512` | 127,578.4 ± 1,565.0 | — | 333,470.3 | — |
| `naiveModifyStreet` | `size=64` | 15,387.6 ± 137.5 | — | 30,057.5 | — |
| `naiveModifyStreet` | `size=8` | 2,371.5 ± 53.2 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 73,431.0 ± 455.0 | — | 193,214.9 | — |
| `naiveReadStreet` | `size=64` | 9,092.1 ± 58.5 | — | 24,704.9 | — |
| `naiveReadStreet` | `size=8` | 1,409.4 ± 10.3 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 77,555.3 ± 957.4 | — | 230,106.4 | — |
| `naiveSumPrices` | `size=64` | 9,519.3 ± 59.4 | — | 29,337.0 | — |
| `naiveSumPrices` | `size=8` | 1,468.3 ± 6.6 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 31,533.0 ± 316.6 | — | 788.3 | — |
| `nativeReadStreet` | `size=64` | 4,288.4 ± 142.5 | — | 760.5 | — |
| `nativeReadStreet` | `size=8` | 805.2 ± 5.8 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 59,307.3 ± 542.6 | — | 147,834.8 | — |
| `nativeSumPrices` | `size=64` | 7,542.2 ± 61.3 | — | 18,720.9 | — |
| `nativeSumPrices` | `size=8` | 1,126.4 ± 18.7 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,051.5 ± 9.9 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 250.9 ± 0.9 | — | 568.0 | — |
| `EachModify` | `size=8` | 39.0 ± 0.5 | — | 120.0 | — |
| `handMap` | `size=512` | 1,550.3 ± 19.6 | — | 8,248.0 | — |
| `handMap` | `size=64` | 179.5 ± 1.7 | — | 296.0 | — |
| `handMap` | `size=8` | 20.0 ± 0.2 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 89,191.0 ± 1,575.4 | — | 491,603.4 | — |
| `EverywhereVarName` | `n=512` | 12,272.5 ± 208.3 | — | 61,449.3 | — |
| `EverywhereVarName` | `n=64` | 1,367.1 ± 10.8 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 111,044.7 ± 681.6 | — | 568,093.1 | — |
| `EverywhereVarNameGeneric` | `n=512` | 16,819.9 ± 92.8 | — | 76,481.7 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,713.0 ± 13.0 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 87,137.7 ± 426.6 | — | 409,783.4 | — |
| `TransformCDeep` | `n=512` | 7,150.3 ± 30.1 | — | 32,784.7 | — |
| `TransformCDeep` | `n=64` | 851.1 ± 9.3 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 81,475.2 ± 741.9 | — | 458,763.3 | — |
| `TransformCExpr` | `n=512` | 9,977.9 ± 31.3 | — | 57,297.0 | — |
| `TransformCExpr` | `n=64` | 1,232.4 ± 17.5 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 89,188.4 ± 1,336.0 | — | 397,624.9 | — |
| `TransformDeep` | `n=512` | 6,645.9 ± 83.6 | — | 20,520.7 | — |
| `TransformDeep` | `n=64` | 561.0 ± 4.6 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 70,717.5 ± 614.7 | 134,585.6 ± 1,170.2 | 360,499.5 | 753,714.0 |
| `TransformExpr` | `n=512` | 9,544.7 ± 69.2 | 12,689.6 ± 164.5 | 45,057.0 | 69,585.3 |
| `TransformExpr` | `n=64` | 1,081.2 ± 6.6 | 2,070.2 ± 26.2 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 139,311.1 ± 2,981.7 | — | 801,157.4 | — |
| `TransformMDeep` | `n=512` | 15,850.2 ± 116.4 | — | 84,209.6 | — |
| `TransformMDeep` | `n=64` | 1,478.2 ± 11.2 | — | 7,160.0 | — |
| `TransformMExpr` | `n=4096` | 120,510.9 ± 1,701.9 | 133,726.7 ± 24,554.6 | 638,448.6 | 861,873.3 |
| `TransformMExpr` | `n=512` | 16,198.5 ± 113.9 | 19,456.2 ± 2,290.9 | 89,601.7 | 97,642.0 |
| `TransformMExpr` | `n=64` | 1,909.9 ± 60.9 | 2,387.9 ± 244.6 | 9,941.4 | 12,136.0 |
| `UniverseDeep` | `n=4096` | 72,276.6 ± 358.3 | — | 360,676.6 | — |
| `UniverseDeep` | `n=512` | 8,985.1 ± 51.3 | — | 45,184.9 | — |
| `UniverseDeep` | `n=64` | 1,431.5 ± 7.1 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 62,347.7 ± 4,778.1 | 2,367,155.3 ± 154,015.9 | 295,021.4 | 4,687,400.3 |
| `UniverseExpr` | `n=512` | 9,190.3 ± 156.1 | 155,266.1 ± 7,971.8 | 36,928.9 | 475,007.9 |
| `UniverseExpr` | `n=64` | 1,007.5 ± 3.4 | 14,660.5 ± 184.1 | 4,640.0 | 45,424.3 |
| `UniverseJson` | `n=4096` | 150,164.9 ± 1,438.4 | 2,686,786.8 ± 188,871.4 | 393,365.3 | 6,489,496.4 |
| `UniverseJson` | `n=512` | 18,902.4 ± 1,667.8 | 178,689.4 ± 10,611.4 | 49,193.9 | 699,914.2 |
| `UniverseJson` | `n=64` | 2,217.1 ± 8.2 | 17,407.0 ± 69.3 | 6,152.0 | 73,208.3 |
| `visitorTransformDeep` | `n=4096` | 36,165.4 ± 387.0 | — | 163,882.3 | — |
| `visitorTransformDeep` | `n=512` | 3,894.1 ± 357.2 | — | 20,496.4 | — |
| `visitorTransformDeep` | `n=64` | 351.2 ± 8.8 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 52,525.9 ± 265.4 | — | 360,462.2 | — |
| `visitorTransformExpr` | `n=512` | 6,479.0 ± 32.7 | — | 45,032.7 | — |
| `visitorTransformExpr` | `n=64` | 794.6 ± 7.6 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 53,374.8 ± 10,007.3 | — | 284,065.5 | — |
| `visitorTransformMDeep` | `n=512` | 5,993.4 ± 24.4 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 483.0 ± 2.7 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 67,742.7 ± 855.5 | — | 447,849.3 | — |
| `visitorTransformMExpr` | `n=512` | 8,315.7 ± 91.0 | — | 50,488.8 | — |
| `visitorTransformMExpr` | `n=64` | 1,025.3 ± 3.6 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 47,562.5 ± 775.1 | — | 196,698.6 | — |
| `visitorUniverseDeep` | `n=512` | 5,738.4 ± 80.1 | — | 24,632.6 | — |
| `visitorUniverseDeep` | `n=64` | 618.2 ± 2.3 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 45,254.2 ± 843.6 | — | 196,648.9 | — |
| `visitorUniverseExpr` | `n=512` | 5,483.2 ± 14.2 | — | 24,584.6 | — |
| `visitorUniverseExpr` | `n=64` | 631.1 ± 1.9 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 74,430.3 ± 848.2 | — | 196,686.2 | — |
| `visitorUniverseJson` | `n=512` | 7,633.8 ± 28.3 | — | 24,600.8 | — |
| `visitorUniverseJson` | `n=64` | 1,050.6 ± 6.1 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 2.3 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 8.3 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 65.9 ± 0.4 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 13.2 ± 0.5 | — | 104.0 | — |
| `UniverseNested` | `-` | 308.0 ± 7.0 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 2.0 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 6.9 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 10,648.0 ± 62.0 | — | 41,413.0 | — |
| `Modify_powerEach` | `size=16` | 208.3 ± 1.8 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,717.6 ± 32.6 | — | 10,688.4 | — |
| `Modify_powerEach` | `size=4` | 89.9 ± 1.0 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 42,604.3 ± 1,241.8 | — | 164,357.4 | — |
| `Modify_powerEach` | `size=64` | 626.5 ± 4.9 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 46,322.6 ± 584.0 | — | 279,423.5 | — |
| `monocle_powerEach` | `size=16` | 428.5 ± 3.7 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 16,746.0 ± 53.9 | — | 107,330.6 | — |
| `monocle_powerEach` | `size=4` | 145.8 ± 0.9 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 144,097.2 ± 6,461.9 | — | 967,786.7 | — |
| `monocle_powerEach` | `size=64` | 1,731.3 ± 21.1 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 5,618.4 ± 82.4 | — | 28,730.6 | — |
| `naive_powerEach` | `size=16` | 83.8 ± 0.3 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,334.5 ± 9.1 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 20.8 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 22,234.6 ± 126.3 | — | 114,780.2 | — |
| `naive_powerEach` | `size=64` | 329.9 ± 4.1 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 56,547.8 ± 4,773.2 | — | 210,492.3 | — |
| `Modify_nested` | `size=16` | 1,102.8 ± 10.7 | — | 4,768.0 | — |
| `Modify_nested` | `size=256` | 15,597.7 ± 440.2 | — | 53,673.8 | — |
| `Modify_nested` | `size=4` | 494.9 ± 5.7 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 3,985.3 ± 64.4 | — | 14,723.1 | — |
| `monocle_nested` | `size=1024` | 189,507.3 ± 2,316.6 | — | 1,118,745.0 | — |
| `monocle_nested` | `size=16` | 1,918.1 ± 90.0 | — | 15,749.4 | — |
| `monocle_nested` | `size=256` | 70,791.5 ± 556.6 | — | 430,202.6 | — |
| `monocle_nested` | `size=4` | 990.6 ± 96.9 | — | 5,568.0 | — |
| `monocle_nested` | `size=64` | 7,841.3 ± 233.2 | — | 58,859.5 | — |
| `naive_nested` | `size=1024` | 19,918.9 ± 90.3 | — | 115,068.3 | — |
| `naive_nested` | `size=16` | 298.6 ± 3.3 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,050.9 ± 21.3 | — | 29,019.2 | — |
| `naive_nested` | `size=4` | 106.0 ± 2.7 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,178.7 ± 18.7 | — | 7,512.1 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,054.5 ± 3.3 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 20,764.5 ± 890.3 | — | 104,688.4 | — |
| `Modify_sparse` | `size=32` | 283.5 ± 9.3 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,048.0 ± 29.4 | — | 24,785.4 | — |
| `Modify_sparse` | `size=8` | 93.6 ± 0.5 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 3,419.6 ± 59.3 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 78,277.5 ± 1,246.1 | — | 523,132.5 | — |
| `monocle_sparse` | `size=32` | 775.6 ± 18.5 | — | 7,032.0 | — |
| `monocle_sparse` | `size=512` | 25,835.6 ± 326.6 | — | 166,679.9 | — |
| `monocle_sparse` | `size=8` | 230.0 ± 2.8 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 246.6 ± 2.7 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,200.9 ± 91.7 | — | 24,611.6 | — |
| `naive_sparse` | `size=32` | 63.3 ± 0.6 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,040.8 ± 9.5 | — | 6,176.3 | — |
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
| `ReverseGet_3` | `-` | 15.9 ± 0.1 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 27.9 ± 0.3 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 1.9 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 5.3 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 8.8 ± 0.0 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 65,011.9 ± 568.8 | — | 458,656.5 | — |
| `Cata` | `-` | 45,733.0 ± 379.0 | — | 99,288.3 | — |
| `DerivedAna` | `-` | 27,804.5 ± 230.1 | — | 262,096.2 | — |
| `DerivedCata` | `-` | 19,015.8 ± 124.7 | — | 0.1 | — |
| `DerivedPara` | `-` | 49,028.4 ± 225.7 | — | 361,408.4 | — |
| `FusedAna` | `-` | 19,818.5 ± 180.4 | — | 163,816.1 | — |
| `FusedCata` | `-` | 11,721.7 ± 99.5 | — | 0.1 | — |
| `FusedHylo` | `-` | 9,074.7 ± 75.7 | — | 0.1 | — |
| `Hylo` | `-` | 67,825.2 ± 532.2 | — | 295,848.5 | — |
| `TypedAna` | `-` | 45,880.0 ± 394.4 | — | 327,656.3 | — |
| `TypedAnaMEval` | `-` | 251,714.1 ± 6,885.8 | — | 820,513.8 | — |
| `TypedAnaMId` | `-` | 183,522.7 ± 1,651.1 | — | 328,785.3 | — |
| `TypedAnaMOption` | `-` | 186,430.6 ± 1,576.9 | — | 328,801.3 | — |
| `TypedApo` | `-` | 75,563.4 ± 1,677.3 | — | 458,707.2 | — |
| `TypedApoMEval` | `-` | 424,286.8 ± 3,032.9 | — | 2,131,075.0 | — |
| `TypedApoMId` | `-` | 205,510.3 ± 1,624.4 | — | 590,897.4 | — |
| `TypedApoMOption` | `-` | 206,765.7 ± 990.5 | — | 590,913.5 | — |
| `TypedCata` | `-` | 42,791.8 ± 433.5 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 243,125.2 ± 5,189.6 | — | 625,121.7 | — |
| `TypedCataMId` | `-` | 179,706.6 ± 1,616.3 | — | 165,977.3 | — |
| `TypedCataMOption` | `-` | 182,843.1 ± 3,590.7 | — | 166,009.3 | — |
| `TypedElgot` | `-` | 43,575.1 ± 441.2 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 284,502.9 ± 1,606.0 | — | 919,786.0 | — |
| `TypedElgotMId` | `-` | 195,141.0 ± 1,337.6 | — | 231,497.4 | — |
| `TypedElgotMOption` | `-` | 200,214.8 ± 7,645.7 | — | 231,513.4 | — |
| `TypedFutu` | `-` | 74,149.6 ± 890.0 | — | 458,712.5 | — |
| `TypedFutuMEval` | `-` | 261,033.5 ± 3,375.4 | — | 951,569.8 | — |
| `TypedFutuMId` | `-` | 193,876.1 ± 737.4 | — | 459,841.4 | — |
| `TypedFutuMOption` | `-` | 196,321.9 ± 1,634.4 | — | 459,857.4 | — |
| `TypedHisto` | `-` | 58,991.2 ± 222.2 | — | 361,432.4 | — |
| `TypedHistoMEval` | `-` | 353,566.7 ± 3,807.1 | — | 2,099,490.5 | — |
| `TypedHistoMId` | `-` | 201,255.6 ± 1,086.4 | — | 460,841.4 | — |
| `TypedHistoMOption` | `-` | 207,232.0 ± 6,628.0 | — | 460,873.5 | — |
| `TypedHylo` | `-` | 28,747.5 ± 378.3 | — | 98,281.7 | — |
| `TypedHyloMEval` | `-` | 316,425.8 ± 2,912.4 | — | 1,083,642.2 | — |
| `TypedHyloMId` | `-` | 213,942.6 ± 908.7 | — | 165,977.5 | — |
| `TypedHyloMOption` | `-` | 223,654.2 ± 10,584.5 | — | 165,993.6 | — |
| `TypedMutu` | `-` | 66,131.9 ± 564.3 | — | 362,440.5 | — |
| `TypedPara` | `-` | 57,196.8 ± 430.8 | — | 361,432.4 | — |
| `TypedParaMEval` | `-` | 350,443.2 ± 2,131.2 | — | 2,001,210.5 | — |
| `TypedParaMId` | `-` | 193,636.5 ± 1,341.8 | — | 362,561.4 | — |
| `TypedParaMOption` | `-` | 203,025.8 ± 7,080.1 | — | 362,593.4 | — |
| `TypedZygo` | `-` | 81,687.6 ± 466.2 | — | 526,256.6 | — |
| `drosteAna` | `-` | 35,683.2 ± 265.3 | — | 327,632.3 | — |
| `drosteCata` | `-` | 30,722.6 ± 351.0 | — | 164,824.2 | — |
| `drosteHylo` | `-` | 38,774.2 ± 216.7 | — | 328,640.3 | — |
| `handAna` | `-` | 18,978.0 ± 141.8 | — | 163,816.1 | — |
| `handCata` | `-` | 10,190.7 ± 274.5 | — | 0.1 | — |
| `handHylo` | `-` | 8,320.4 ± 577.3 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 20,454.9 ± 392.0 | — | 163,816.1 | — |
| `anaFused` | `shape=spine` | 96,495.2 ± 1,227.2 | — | 362,566.9 | — |
| `anaFusedValue` | `shape=balanced` | 32,480.5 ± 268.8 | — | 262,096.2 | — |
| `anaFusedValue` | `shape=spine` | 101,248.8 ± 1,220.6 | — | 391,222.0 | — |
| `anaGeneric` | `shape=balanced` | 34,504.0 ± 357.3 | — | 327,632.2 | — |
| `anaGeneric` | `shape=spine` | 122,227.6 ± 948.7 | — | 391,216.9 | — |
| `anaHand` | `shape=balanced` | 20,593.1 ± 2,052.8 | — | 163,816.1 | — |
| `anaHand` | `shape=spine` | 22,511.5 ± 2,109.9 | — | 163,856.2 | — |
| `anaHandBasis` | `shape=balanced` | 46,284.0 ± 316.7 | — | 327,656.3 | — |
| `anaHandBasis` | `shape=spine` | 162,884.9 ± 1,990.6 | — | 591,966.5 | — |
| `anaUntyped` | `shape=balanced` | 65,922.8 ± 322.2 | — | 458,656.5 | — |
| `anaUntyped` | `shape=spine` | 101,997.8 ± 444.6 | — | 669,984.7 | — |
| `cataFused` | `shape=balanced` | 11,872.0 ± 91.6 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 56,967.6 ± 1,551.1 | — | 9.2 | — |
| `cataFusedValue` | `shape=balanced` | 19,297.6 ± 218.7 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 78,824.2 ± 1,951.7 | — | 8,202.4 | — |
| `cataGeneric` | `shape=balanced` | 35,069.5 ± 872.8 | — | 164,824.2 | — |
| `cataGeneric` | `shape=spine` | 102,842.5 ± 1,154.8 | — | 227,376.7 | — |
| `cataHand` | `shape=balanced` | 10,209.8 ± 105.7 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 21,139.6 ± 413.0 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 42,670.2 ± 230.8 | — | 164,848.3 | — |
| `cataHandBasis` | `shape=spine` | 141,810.3 ± 959.7 | — | 428,137.0 | — |
| `cataUntyped` | `shape=balanced` | 45,800.2 ± 306.1 | — | 99,288.3 | — |
| `cataUntyped` | `shape=spine` | 93,518.4 ± 1,346.3 | — | 293,056.7 | — |
| `hyloFused` | `shape=balanced` | 9,832.7 ± 107.7 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 88,492.2 ± 19,757.5 | — | 198,722.5 | — |
| `hyloFusedValue` | `shape=balanced` | 32,762.6 ± 270.4 | — | 98,283.2 | — |
| `hyloFusedValue` | `shape=spine` | 103,015.7 ± 3,350.1 | — | 227,370.1 | — |
| `hyloGeneric` | `shape=balanced` | 54,692.6 ± 1,639.2 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 133,574.7 ± 1,388.9 | — | 389,176.9 | — |
| `hyloHand` | `shape=balanced` | 8,804.1 ± 98.8 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 17,285.6 ± 213.1 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 69,706.4 ± 485.3 | — | 295,848.5 | — |
| `hyloUntyped` | `shape=spine` | 114,758.4 ± 1,173.3 | — | 741,728.8 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 1.9 ± 0.0 | 1.9 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 9.5 ± 0.1 | 21.6 ± 0.4 | 72.0 | 168.0 |
| `Modify_6` | `-` | 18.5 ± 0.1 | 44.7 ± 0.2 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 4,480.4 ± 63.9 | — | 20,200.7 | — |
| `FoldNested` | `size=64` | 436.3 ± 26.9 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 39.8 ± 0.5 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 1,740.0 ± 39.3 | 24,452.8 ± 218.1 | 12,312.3 | 162,563.9 |
| `FoldPrices` | `size=64` | 118.8 ± 0.5 | 1,721.6 ± 9.5 | 1,560.0 | 15,408.0 |
| `FoldPrices` | `size=8` | 16.4 ± 0.1 | 231.7 ± 1.1 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 6,682.0 ± 155.1 | 26,428.6 ± 315.5 | 36,897.1 | 176,885.6 |
| `Modify` | `size=64` | 658.1 ± 3.9 | 1,520.2 ± 6.4 | 4,640.0 | 14,408.0 |
| `Modify` | `size=8` | 79.4 ± 0.3 | 215.4 ± 2.4 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 8.6 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 71.3 ± 0.9 | — | 472.0 | — |
| `ServiceGet` | `-` | 4.0 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 49.8 ± 0.7 | — | 400.0 | — |
| `handDrillGet` | `-` | 12.0 ± 0.2 | — | 120.0 | — |
| `handDrillModify` | `-` | 66.6 ± 0.4 | — | 592.0 | — |
| `handServiceGet` | `-` | 11.7 ± 0.3 | — | 120.0 | — |
| `handServiceReplace` | `-` | 54.7 ± 0.5 | — | 520.0 | — |

