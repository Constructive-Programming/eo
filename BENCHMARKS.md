# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `0992c83f9a9f7fdb503ba924a9334ed5373c54e7` · date: `2026-12-11` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 0.8 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.6 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.8 ± 0.0 | 0.7 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 10.0 ± 0.1 | 6.4 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 19.1 ± 0.2 | 18.1 ± 1.1 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.8 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 118.5 ± 0.8 | — | 720.0 | — |
| `ModifyCountry` | `-` | 242.7 ± 5.8 | — | 933.3 | — |
| `ModifyPartner` | `-` | 294.2 ± 6.6 | — | 984.0 | — |
| `ReadCountry` | `-` | 137.5 ± 2.9 | — | 520.0 | — |
| `ReadPartner` | `-` | 150.7 ± 1.1 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 228.4 ± 7.2 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,240.5 ± 36.2 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,636.7 ± 30.3 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 4,374.6 ± 122.6 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,287.4 ± 18.6 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,668.8 ± 18.0 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 804.9 ± 7.6 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 553.4 ± 14.1 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 285.6 ± 2.7 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 328.8 ± 5.3 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,150.2 ± 20.2 | — | 3,696.0 | — |
| `freshDecodeRecord` | `-` | 1,080.2 ± 20.2 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 4.6 ± 0.1 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 53.2 ± 0.8 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 467.6 ± 9.7 | — | 568.0 | — |
| `handwritten_stream` | `-` | 152.7 ± 6.8 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 742.7 ± 21.5 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,329.5 ± 60.9 | — | 4,664.0 | — |
| `ClickToJson` | `-` | 1,624.3 ± 20.4 | — | 3,552.0 | — |
| `WideToAvro` | `-` | 699.9 ± 13.2 | — | 2,040.0 | — |
| `WideToJson` | `-` | 441.6 ± 10.9 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,282.5 ± 27.8 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,202.6 ± 30.5 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 993.8 ± 13.0 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,495.0 ± 44.4 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 275.9 ± 12.5 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 253.4 ± 2.8 | — | 856.0 | — |
| `circeStrictFull` | `-` | 278.5 ± 7.4 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 2.7 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 631.9 ± 10.8 | — | 2,464.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,114.1 ± 24.6 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 241.4 ± 4.7 | — | 640.0 | — |
| `jsoniterStrictFull` | `-` | 1,157.3 ± 19.1 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 582.1 ± 13.8 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 529.1 ± 13.0 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 154.3 ± 1.8 | — | 832.0 | — |
| `decode_native` | `-` | 12.2 ± 0.1 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 152.3 ± 2.3 | — | 832.0 | — |
| `encode_bridged` | `-` | 198.2 ± 2.6 | — | 1,234.7 | — |
| `encode_native` | `-` | 10.5 ± 0.2 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 200.7 ± 3.7 | — | 1,250.7 | — |
| `fieldGet_bridged` | `-` | 81.6 ± 0.7 | — | 432.0 | — |
| `fieldGet_native` | `-` | 82.5 ± 0.6 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 287.5 ± 3.6 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 128.2 ± 1.7 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 14.9 ± 0.2 | — | 72.0 | — |
| `FirstModify` | `-` | 7.6 ± 0.0 | — | 24.0 | — |
| `SecondModify` | `-` | 8.0 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 17.5 ± 0.2 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 18.6 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 17.6 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 17.4 ± 0.3 | — | 0.0 | — |
| `getCap` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 1.7 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 5.8 ± 0.1 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.8 ± 0.4 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 26.6 ± 0.2 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 6.1 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 5.9 ± 0.1 | — | 40.0 | — |
| `modifyDirect` | `-` | 5.9 ± 0.1 | — | 40.0 | — |
| `modifyFCap` | `-` | 9.6 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.0 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 11.6 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 9.4 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 90.7 ± 0.5 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 93.5 ± 1.3 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 90.6 ± 0.8 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 94.2 ± 0.5 | — | 472.0 | — |
| `modifyFExt` | `-` | 11.5 ± 0.1 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 7.0 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 36.0 ± 0.5 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 24.6 ± 0.4 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 28.1 ± 0.3 | — | 160.0 | — |
| `GetterRead` | `-` | 10.2 ± 0.0 | — | 48.0 | — |
| `Patch` | `-` | 7.6 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.4 ± 0.1 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 26.5 ± 0.3 | — | 160.0 | — |
| `TransformFocus` | `-` | 984.1 ± 26.9 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,174.7 ± 14.0 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 1,171.9 ± 24.4 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 8.5 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 17.6 ± 0.1 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 16.9 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 32.2 ± 1.3 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 22.4 ± 0.3 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 13.3 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 7.2 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.1 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 26.4 ± 0.4 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 1,023.5 ± 5.7 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 1,095.5 ± 16.4 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,758.8 ± 26.8 | — | 10,541.3 | — |
| `chimneyTransformFocusWrite` | `-` | 7.1 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 25.9 ± 0.2 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 16.3 ± 0.3 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 23.8 ± 0.2 | — | 144.0 | — |
| `handCodecModify` | `-` | 12.7 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 7.0 ± 0.1 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 513.8 ± 4.3 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 697.9 ± 12.1 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 472.0 ± 5.9 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 7.1 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 16.7 ± 0.1 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 9.1 ± 0.1 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.7 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 401.6 ± 13.0 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 397.1 ± 3.8 | — | 744.0 | — |
| `encode_hand` | `-` | 121.1 ± 1.5 | — | 768.0 | — |
| `encode_positional` | `-` | 4,604.5 ± 44.4 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 5,546.6 ± 129.5 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 10.7 ± 0.3 | — | 72.0 | — |
| `buildLens3` | `-` | 28.5 ± 0.3 | — | 184.0 | — |
| `buildLens6` | `-` | 54.7 ± 0.5 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 36.9 ± 0.5 | — | 240.0 | — |
| `condHand` | `-` | 795.1 ± 16.4 | — | 2,736.0 | — |
| `condImplied` | `-` | 802.7 ± 7.9 | — | 2,800.0 | — |
| `condLifted` | `-` | 804.1 ± 12.9 | — | 2,872.0 | — |
| `condOptHand` | `-` | 6.1 ± 0.1 | — | 40.0 | — |
| `condOptImplied` | `-` | 7.4 ± 0.0 | — | 40.0 | — |
| `condOptLifted` | `-` | 7.6 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 779.1 ± 17.4 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 822.8 ± 19.9 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 20.3 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.5 ± 0.1 | — | 16.0 | — |
| `kitGenericModify` | `-` | 32.4 ± 0.1 | — | 184.0 | — |
| `kitGenericRead` | `-` | 3.5 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.4 ± 0.2 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 10.7 ± 0.1 | — | 40.0 | — |
| `reuseLens3` | `-` | 29.1 ± 0.2 | — | 72.0 | — |
| `reuseLens6` | `-` | 80.8 ± 0.4 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 32.2 ± 0.2 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,425.0 ± 64.4 | 1,396.9 ± 14.0 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 147.2 ± 1.0 | 146.7 ± 2.0 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 17.2 ± 0.2 | 17.1 ± 0.2 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,413.4 ± 36.6 | 2,402.5 ± 40.7 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 230.2 ± 1.5 | 231.1 ± 2.5 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 32.1 ± 0.8 | 31.5 ± 0.2 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 4.0 ± 0.1 | — | 24.0 | — |
| `genPairLensModify` | `-` | 4.8 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 3.5 ± 0.1 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.8 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 4.7 ± 0.2 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 2.7 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 3.6 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.7 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 10.5 ± 0.3 | 6.0 ± 0.8 | 0.0 | 0.0 |
| `Get_6` | `-` | 20.3 ± 0.3 | 20.9 ± 1.7 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.7 ± 0.0 | 0.4 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 4.8 ± 0.1 | 4.9 ± 0.1 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 4.7 ± 0.1 | 4.7 ± 0.1 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 296,034.8 ± 5,077.7 | — | 1,066,700.2 | — |
| `cModifyId` | `size=64` | 38,258.9 ± 596.7 | — | 136,290.2 | — |
| `cModifyId` | `size=8` | 6,430.6 ± 77.9 | — | 20,705.2 | — |
| `cReadId` | `size=512` | 158,366.1 ± 2,070.9 | — | 797,965.0 | — |
| `cReadId` | `size=64` | 19,988.3 ± 318.1 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,143.5 ± 106.6 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 156,536.8 ± 2,069.9 | — | 797,964.5 | — |
| `cReadStreet` | `size=64` | 20,132.7 ± 271.6 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,163.1 ± 68.7 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 296,411.2 ± 4,995.6 | — | 1,066,660.3 | — |
| `cReplaceId` | `size=64` | 37,899.0 ± 268.7 | — | 136,241.8 | — |
| `cReplaceId` | `size=8` | 6,408.7 ± 78.5 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 265,451.2 ± 4,112.0 | — | 1,242,803.5 | — |
| `cSumPrices` | `size=64` | 33,815.7 ± 425.2 | — | 158,057.3 | — |
| `cSumPrices` | `size=8` | 5,015.8 ± 152.0 | — | 22,840.1 | — |
| `jMiss` | `size=512` | 154.2 ± 2.0 | — | 0.0 | — |
| `jMiss` | `size=64` | 150.8 ± 5.1 | — | 0.0 | — |
| `jMiss` | `size=8` | 152.1 ± 2.6 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 147.6 ± 3.7 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 151.0 ± 1.9 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 150.8 ± 1.4 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 147.4 ± 1.8 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 146.1 ± 2.3 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 146.9 ± 2.3 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 150.7 ± 1.7 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 147.1 ± 2.0 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 146.1 ± 3.7 | — | 0.0 | — |
| `jModifyId` | `size=512` | 6,194.9 ± 316.9 | — | 41,913.8 | — |
| `jModifyId` | `size=64` | 745.7 ± 20.8 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 158.8 ± 2.8 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 40.1 ± 0.4 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 39.4 ± 0.6 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 39.6 ± 0.8 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 101,653.4 ± 2,882.1 | — | 132,136.2 | — |
| `jModifyPrices` | `size=64` | 12,744.6 ± 196.8 | — | 16,664.4 | — |
| `jModifyPrices` | `size=8` | 1,727.9 ± 50.3 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 31.3 ± 4.1 | — | 48.0 | — |
| `jReadId` | `size=64` | 31.3 ± 4.5 | — | 48.0 | — |
| `jReadId` | `size=8` | 31.3 ± 4.4 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 150.9 ± 1.8 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 151.2 ± 2.9 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 153.4 ± 1.9 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 5,906.6 ± 84.9 | — | 41,889.7 | — |
| `jReplaceId` | `size=64` | 727.5 ± 22.4 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 157.2 ± 5.0 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 68,166.8 ± 1,866.8 | — | 24,653.8 | — |
| `jSumAbsentStrict` | `size=64` | 8,651.0 ± 194.4 | — | 3,104.2 | — |
| `jSumAbsentStrict` | `size=8` | 1,195.8 ± 21.6 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 71,397.4 ± 985.5 | — | 51,333.8 | — |
| `jSumPrices` | `size=64` | 9,006.3 ± 126.8 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,193.0 ± 12.6 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 89.3 ± 1.8 | — | 320.0 | — |
| `MapDrillModify` | `-` | 37.9 ± 0.5 | — | 216.0 | — |
| `MapGet` | `-` | 1.9 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 74.9 ± 0.5 | — | 216.0 | — |
| `handEnvUse` | `-` | 86.8 ± 0.9 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 36.3 ± 0.4 | — | 216.0 | — |
| `handMapGet` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 65.9 ± 0.4 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 6.0 ± 0.1 | 5.9 ± 0.1 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 26.8 ± 0.2 | 30.0 ± 0.4 | 152.0 | 176.0 |
| `Replace` | `-` | 5.9 ± 0.1 | 5.7 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 15,670.6 ± 1,296.8 | — | 43,036.1 | — |
| `Fold_powerEach` | `size=256` | 2,785.2 ± 37.4 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 284.4 ± 2.6 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 62.1 ± 0.8 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 58,976.7 ± 1,281.1 | — | 331,116.4 | — |
| `Modify_multiFocus` | `size=256` | 13,500.1 ± 198.3 | — | 76,112.9 | — |
| `Modify_multiFocus` | `size=32` | 1,609.1 ± 36.8 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 204.6 ± 4.5 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 30,880.1 ± 634.6 | — | 115,176.0 | — |
| `Modify_powerEach` | `size=256` | 6,817.5 ± 123.8 | — | 26,080.5 | — |
| `Modify_powerEach` | `size=32` | 823.2 ± 21.9 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 137.0 ± 1.8 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 10,489.1 ± 100.1 | — | 65,578.7 | — |
| `naive_listMap` | `size=256` | 2,600.6 ± 26.3 | — | 16,424.2 | — |
| `naive_listMap` | `size=32` | 334.6 ± 2.8 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 47.4 ± 0.2 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,649.4 ± 184.0 | — | 16,129.2 | — |
| `naive_sumQty` | `size=256` | 629.2 ± 7.5 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 52.8 ± 0.2 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 5.5 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 24.6 ± 0.1 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 135.0 ± 2.1 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 13.7 ± 0.2 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 36.7 ± 0.3 | — | 248.0 | — |
| `naive_constSum` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 22.3 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 13.3 ± 0.2 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 25.3 ± 0.5 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 216.5 ± 1.5 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 34.1 ± 0.1 | — | 192.0 | — |
| `buildAndUse` | `-` | 809.8 ± 16.3 | — | 2,888.0 | — |
| `reuseUse` | `-` | 772.2 ± 8.5 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 2.9 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 15.5 ± 0.1 | 19.1 ± 0.1 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 0.9 ± 0.0 | 1.3 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 31.1 ± 0.2 | 55.1 ± 1.0 | 136.0 | 304.0 |
| `Modify_6` | `-` | 73.2 ± 0.5 | 90.1 ± 2.4 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 29.6 ± 0.2 | 16.5 ± 0.3 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 14.9 ± 0.5 | 17.4 ± 0.3 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 0.9 ± 0.0 | 1.4 ± 0.2 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 13.7 ± 0.1 | — | 64.0 | — |
| `Replace_0` | `-` | 5.9 ± 0.1 | 5.7 ± 0.1 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 12.5 ± 0.2 | 12.3 ± 0.3 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 14.9 ± 0.2 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 13.2 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 13.2 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 13.1 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 24,617.1 ± 4,230.5 | — | 92,476.2 | — |
| `ModifyNames` | `size=64` | 2,804.1 ± 18.9 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 399.8 ± 7.3 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 24.5 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 24.5 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 24.5 ± 0.3 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 88.5 ± 0.6 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 88.4 ± 0.8 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 88.0 ± 0.6 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 17.3 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 17.3 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 17.2 ± 0.2 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 25.0 ± 0.1 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 25.0 ± 0.1 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 25.0 ± 0.3 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 76,930.4 ± 878.4 | — | 382,784.1 | — |
| `monocleModifyNames` | `size=64` | 7,737.6 ± 50.1 | — | 39,832.3 | — |
| `monocleModifyNames` | `size=8` | 1,160.3 ± 33.6 | — | 5,416.0 | — |
| `monocleModifyStreet` | `size=512` | 35,708.4 ± 559.4 | — | 169,072.6 | — |
| `monocleModifyStreet` | `size=64` | 4,577.0 ± 47.6 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 725.4 ± 9.4 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 17,884.5 ± 64.5 | — | 69,780.3 | — |
| `monocleReadStreet` | `size=64` | 2,316.2 ± 25.7 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 343.4 ± 4.6 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 46,465.2 ± 263.2 | — | 226,289.0 | — |
| `naiveModifyNames` | `size=64` | 5,908.0 ± 63.5 | — | 27,936.2 | — |
| `naiveModifyNames` | `size=8` | 866.6 ± 15.2 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 35,592.9 ± 266.0 | — | 169,048.2 | — |
| `naiveModifyStreet` | `size=64` | 4,617.3 ± 39.4 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 735.3 ± 8.4 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 17,924.8 ± 99.2 | — | 69,780.3 | — |
| `naiveReadStreet` | `size=64` | 2,279.7 ± 11.2 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 342.5 ± 3.6 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 170,363.2 ± 4,414.9 | — | 622,268.6 | — |
| `Names` | `size=64` | 21,762.0 ± 451.7 | — | 77,724.0 | — |
| `Names` | `size=8` | 3,016.7 ± 30.6 | — | 10,712.1 | — |
| `Street` | `size=512` | 787.1 ± 11.3 | — | 2,721.1 | — |
| `Street` | `size=64` | 780.5 ± 9.6 | — | 2,720.1 | — |
| `Street` | `size=8` | 767.5 ± 8.6 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 769.4 ± 10.8 | — | 2,673.1 | — |
| `StreetCreate` | `size=64` | 749.7 ± 6.5 | — | 2,672.1 | — |
| `StreetCreate` | `size=8` | 747.5 ± 9.5 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 74.4 ± 0.9 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 74.4 ± 1.0 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 72.5 ± 0.8 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 25.0 ± 0.1 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 24.5 ± 1.1 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 25.0 ± 0.1 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 772.0 ± 21.0 | — | 2,689.1 | — |
| `StreetPlace` | `size=64` | 787.4 ± 20.6 | — | 2,688.1 | — |
| `StreetPlace` | `size=8` | 764.8 ± 30.9 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 22.6 ± 0.2 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 22.5 ± 0.2 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 22.4 ± 0.1 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 26.5 ± 0.1 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 26.4 ± 0.1 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 25.9 ± 0.4 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 41.9 ± 0.6 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 42.1 ± 0.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 41.6 ± 0.4 | — | 232.0 | — |
| `SumPrices` | `size=512` | 7,393.6 ± 80.7 | — | 34,947.1 | — |
| `SumPrices` | `size=64` | 922.1 ± 11.9 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 114.1 ± 0.8 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 4,940.1 ± 51.1 | — | 20,615.4 | — |
| `SumPricesMiss` | `size=64` | 634.2 ± 9.4 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 84.5 ± 1.0 | — | 448.0 | — |
| `directNames` | `size=512` | 161,898.5 ± 4,742.5 | — | 605,816.2 | — |
| `directNames` | `size=64` | 21,479.7 ± 380.4 | — | 77,180.0 | — |
| `directNames` | `size=8` | 2,905.2 ± 99.4 | — | 10,544.1 | — |
| `directStreet` | `size=512` | 791.2 ± 23.9 | — | 2,729.1 | — |
| `directStreet` | `size=64` | 760.8 ± 11.5 | — | 2,728.1 | — |
| `directStreet` | `size=8` | 797.2 ± 41.9 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 167,550.3 ± 4,125.9 | — | 605,967.9 | — |
| `hcursorNames` | `size=64` | 20,944.3 ± 328.3 | — | 77,323.9 | — |
| `hcursorNames` | `size=8` | 2,957.5 ± 71.0 | — | 10,760.1 | — |
| `hcursorStreet` | `size=512` | 836.7 ± 13.0 | — | 3,043.8 | — |
| `hcursorStreet` | `size=64` | 835.0 ± 26.6 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 838.3 ± 16.7 | — | 3,037.4 | — |
| `monocleNames` | `size=512` | 198,293.9 ± 1,298.9 | — | 1,121,910.4 | — |
| `monocleNames` | `size=64` | 22,122.2 ± 243.5 | — | 132,796.1 | — |
| `monocleNames` | `size=8` | 3,474.0 ± 77.8 | — | 19,504.1 | — |
| `monocleStreet` | `size=512` | 151,177.7 ± 1,444.1 | — | 908,142.1 | — |
| `monocleStreet` | `size=64` | 18,844.5 ± 197.4 | — | 113,827.5 | — |
| `monocleStreet` | `size=8` | 2,957.3 ± 31.5 | — | 17,085.4 | — |
| `naiveNames` | `size=512` | 158,337.8 ± 2,079.1 | — | 965,385.5 | — |
| `naiveNames` | `size=64` | 19,639.4 ± 257.2 | — | 120,865.0 | — |
| `naiveNames` | `size=8` | 3,078.5 ± 73.4 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 149,036.7 ± 2,756.2 | — | 908,149.9 | — |
| `naiveStreet` | `size=64` | 18,645.5 ± 256.8 | — | 113,814.1 | — |
| `naiveStreet` | `size=8` | 2,882.2 ± 31.2 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 5,934.8 ± 161.7 | — | 42,029.3 | — |
| `ModifyStreet` | `size=64` | 852.8 ± 7.1 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 243.1 ± 6.6 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 147.6 ± 1.6 | — | 128.1 | — |
| `ReadStreet` | `size=64` | 149.6 ± 1.0 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 150.2 ± 1.5 | — | 128.0 | — |
| `SumPrices` | `size=512` | 69,821.8 ± 870.4 | — | 51,377.4 | — |
| `SumPrices` | `size=64` | 8,948.1 ± 54.8 | — | 6,537.0 | — |
| `SumPrices` | `size=8` | 1,180.8 ± 10.7 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 121,410.3 ± 728.0 | — | 333,434.6 | — |
| `monocleModifyStreet` | `size=64` | 14,696.6 ± 734.9 | — | 30,081.5 | — |
| `monocleModifyStreet` | `size=8` | 2,292.3 ± 30.4 | — | 4,664.0 | — |
| `monocleReadStreet` | `size=512` | 63,320.1 ± 475.3 | — | 193,206.2 | — |
| `monocleReadStreet` | `size=64` | 7,991.7 ± 51.9 | — | 24,704.8 | — |
| `monocleReadStreet` | `size=8` | 1,225.7 ± 12.7 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 304,518.4 ± 3,512.9 | — | 1,178,340.7 | — |
| `monocleSumPrices` | `size=64` | 11,851.9 ± 70.9 | — | 45,825.2 | — |
| `monocleSumPrices` | `size=8` | 1,855.0 ± 29.8 | — | 6,512.0 | — |
| `naiveModifyStreet` | `size=512` | 120,512.9 ± 1,020.3 | — | 333,444.9 | — |
| `naiveModifyStreet` | `size=64` | 13,978.5 ± 129.4 | — | 30,057.4 | — |
| `naiveModifyStreet` | `size=8` | 2,237.4 ± 30.3 | — | 4,640.0 | — |
| `naiveReadStreet` | `size=512` | 63,555.8 ± 764.0 | — | 193,206.4 | — |
| `naiveReadStreet` | `size=64` | 7,978.5 ± 66.0 | — | 24,704.8 | — |
| `naiveReadStreet` | `size=8` | 1,214.4 ± 12.9 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 68,950.4 ± 502.7 | — | 230,099.1 | — |
| `naiveSumPrices` | `size=64` | 8,690.1 ± 52.5 | — | 29,336.9 | — |
| `naiveSumPrices` | `size=8` | 1,296.9 ± 17.5 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 34,920.0 ± 1,993.2 | — | 791.4 | — |
| `nativeReadStreet` | `size=64` | 4,650.9 ± 119.5 | — | 760.5 | — |
| `nativeReadStreet` | `size=8` | 792.8 ± 8.2 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 50,934.5 ± 711.4 | — | 147,833.0 | — |
| `nativeSumPrices` | `size=64` | 6,590.1 ± 311.9 | — | 18,720.8 | — |
| `nativeSumPrices` | `size=8` | 989.4 ± 20.1 | — | 2,608.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,427.5 ± 30.4 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 218.9 ± 2.9 | — | 568.0 | — |
| `EachModify` | `size=8` | 35.0 ± 0.4 | — | 120.0 | — |
| `handMap` | `size=512` | 1,743.3 ± 22.7 | — | 8,248.0 | — |
| `handMap` | `size=64` | 147.4 ± 1.7 | — | 296.0 | — |
| `handMap` | `size=8` | 19.8 ± 0.1 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 94,556.6 ± 680.2 | — | 491,605.9 | — |
| `EverywhereVarName` | `n=512` | 11,951.7 ± 127.4 | — | 61,449.2 | — |
| `EverywhereVarName` | `n=64` | 1,452.9 ± 19.2 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 110,288.8 ± 922.4 | — | 568,095.1 | — |
| `EverywhereVarNameGeneric` | `n=512` | 16,093.4 ± 208.7 | — | 76,481.6 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,715.3 ± 18.6 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 91,969.1 ± 622.5 | — | 409,786.9 | — |
| `TransformCDeep` | `n=512` | 8,935.3 ± 61.8 | — | 32,784.9 | — |
| `TransformCDeep` | `n=64` | 831.1 ± 6.9 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 90,175.1 ± 546.4 | — | 458,769.6 | — |
| `TransformCExpr` | `n=512` | 11,202.3 ± 89.2 | — | 57,297.2 | — |
| `TransformCExpr` | `n=64` | 1,374.5 ± 10.7 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 90,881.1 ± 1,662.0 | — | 397,626.1 | — |
| `TransformDeep` | `n=512` | 5,926.9 ± 43.5 | — | 20,520.6 | — |
| `TransformDeep` | `n=64` | 610.9 ± 3.2 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 74,592.2 ± 1,611.6 | 142,881.1 ± 2,215.9 | 360,502.3 | 753,720.0 |
| `TransformExpr` | `n=512` | 9,071.6 ± 99.6 | 13,195.4 ± 84.6 | 45,056.9 | 69,585.3 |
| `TransformExpr` | `n=64` | 1,159.2 ± 8.1 | 2,208.1 ± 19.3 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 146,075.0 ± 699.6 | — | 801,162.3 | — |
| `TransformMDeep` | `n=512` | 16,066.0 ± 142.7 | — | 84,209.6 | — |
| `TransformMDeep` | `n=64` | 1,441.0 ± 23.6 | — | 7,165.4 | — |
| `TransformMExpr` | `n=4096` | 120,277.2 ± 905.0 | 165,131.8 ± 10,160.9 | 638,448.7 | 849,928.2 |
| `TransformMExpr` | `n=512` | 16,757.3 ± 211.0 | 16,599.6 ± 518.2 | 89,868.4 | 83,609.7 |
| `TransformMExpr` | `n=64` | 1,869.5 ± 20.5 | 2,132.0 ± 136.0 | 9,912.0 | 11,456.0 |
| `UniverseDeep` | `n=4096` | 81,731.4 ± 607.4 | — | 360,683.5 | — |
| `UniverseDeep` | `n=512` | 10,247.5 ± 94.1 | — | 45,185.0 | — |
| `UniverseDeep` | `n=64` | 1,347.2 ± 15.6 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 72,434.4 ± 595.4 | 4,611,525.8 ± 223,992.7 | 295,028.7 | 4,841,926.9 |
| `UniverseExpr` | `n=512` | 9,407.9 ± 159.7 | 322,468.2 ± 6,797.6 | 36,929.0 | 475,025.1 |
| `UniverseExpr` | `n=64` | 1,085.6 ± 6.0 | 28,664.8 ± 328.0 | 4,640.0 | 45,424.6 |
| `UniverseJson` | `n=4096` | 157,961.9 ± 1,159.3 | 4,925,848.0 ± 270,917.8 | 393,371.0 | 6,491,120.4 |
| `UniverseJson` | `n=512` | 19,592.0 ± 125.4 | 349,289.3 ± 4,158.5 | 49,194.0 | 699,931.7 |
| `UniverseJson` | `n=64` | 2,128.4 ± 7.9 | 31,689.9 ± 289.3 | 6,152.0 | 73,208.6 |
| `visitorTransformDeep` | `n=4096` | 42,173.7 ± 432.1 | — | 163,886.7 | — |
| `visitorTransformDeep` | `n=512` | 4,568.4 ± 45.9 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 515.4 ± 4.2 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 68,289.2 ± 540.3 | — | 360,473.7 | — |
| `visitorTransformExpr` | `n=512` | 7,960.5 ± 54.0 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 1,037.1 ± 11.6 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 72,113.5 ± 15,485.3 | — | 338,697.8 | — |
| `visitorTransformMDeep` | `n=512` | 6,018.0 ± 74.4 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 665.0 ± 6.4 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 80,912.3 ± 790.7 | — | 447,858.9 | — |
| `visitorTransformMExpr` | `n=512` | 9,263.1 ± 73.3 | — | 50,488.9 | — |
| `visitorTransformMExpr` | `n=64` | 1,249.9 ± 13.3 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 59,138.5 ± 323.9 | — | 196,707.0 | — |
| `visitorUniverseDeep` | `n=512` | 7,184.2 ± 35.2 | — | 24,632.7 | — |
| `visitorUniverseDeep` | `n=64` | 742.6 ± 5.1 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 52,859.8 ± 640.3 | — | 196,654.5 | — |
| `visitorUniverseExpr` | `n=512` | 6,441.2 ± 43.1 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 756.7 ± 2.9 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 84,900.2 ± 548.2 | — | 196,693.8 | — |
| `visitorUniverseJson` | `n=512` | 9,027.2 ± 60.9 | — | 24,600.9 | — |
| `visitorUniverseJson` | `n=64` | 1,226.4 ± 11.6 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 11.7 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 73.7 ± 2.1 | — | 370.7 | — |
| `PlateModifyNode` | `-` | 16.5 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 310.6 ± 5.8 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.6 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 10.2 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 11,859.7 ± 210.4 | — | 41,413.6 | — |
| `Modify_powerEach` | `size=16` | 201.7 ± 3.6 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,725.6 ± 27.5 | — | 10,688.4 | — |
| `Modify_powerEach` | `size=4` | 99.6 ± 1.1 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 47,384.7 ± 1,049.5 | — | 164,365.2 | — |
| `Modify_powerEach` | `size=64` | 711.3 ± 5.8 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 54,974.9 ± 731.9 | — | 279,429.4 | — |
| `monocle_powerEach` | `size=16` | 645.2 ± 16.4 | — | 3,728.0 | — |
| `monocle_powerEach` | `size=256` | 19,249.2 ± 208.5 | — | 107,339.0 | — |
| `monocle_powerEach` | `size=4` | 175.4 ± 1.6 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 183,964.1 ± 2,524.5 | — | 967,851.6 | — |
| `monocle_powerEach` | `size=64` | 2,324.7 ± 42.8 | — | 14,514.7 | — |
| `naive_powerEach` | `size=1024` | 5,555.5 ± 53.9 | — | 28,730.6 | — |
| `naive_powerEach` | `size=16` | 90.7 ± 1.5 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,320.4 ± 13.2 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 27.1 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 21,805.2 ± 110.5 | — | 114,779.7 | — |
| `naive_powerEach` | `size=64` | 340.9 ± 3.8 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 53,973.0 ± 1,908.9 | — | 210,626.2 | — |
| `Modify_nested` | `size=16` | 1,124.5 ± 8.3 | — | 4,792.0 | — |
| `Modify_nested` | `size=256` | 15,253.2 ± 385.6 | — | 53,705.6 | — |
| `Modify_nested` | `size=4` | 537.5 ± 14.4 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 3,869.3 ± 46.0 | — | 14,717.8 | — |
| `monocle_nested` | `size=1024` | 216,413.2 ± 2,643.2 | — | 1,118,794.0 | — |
| `monocle_nested` | `size=16` | 2,653.8 ± 27.3 | — | 15,776.1 | — |
| `monocle_nested` | `size=256` | 78,081.8 ± 571.8 | — | 430,205.2 | — |
| `monocle_nested` | `size=4` | 1,044.4 ± 59.7 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 9,384.1 ± 92.2 | — | 58,886.4 | — |
| `naive_nested` | `size=1024` | 20,835.7 ± 196.8 | — | 115,070.1 | — |
| `naive_nested` | `size=16` | 362.0 ± 3.0 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,199.1 ± 72.4 | — | 29,019.3 | — |
| `naive_nested` | `size=4` | 129.3 ± 0.9 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,300.4 ± 13.4 | — | 7,512.1 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,183.8 ± 27.0 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 20,235.2 ± 502.7 | — | 104,680.4 | — |
| `Modify_sparse` | `size=32` | 284.8 ± 3.1 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,149.0 ± 77.4 | — | 24,785.4 | — |
| `Modify_sparse` | `size=8` | 95.4 ± 1.8 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 4,430.4 ± 41.7 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 97,591.4 ± 969.0 | — | 523,143.1 | — |
| `monocle_sparse` | `size=32` | 1,141.9 ± 12.5 | — | 7,032.0 | — |
| `monocle_sparse` | `size=512` | 30,055.8 ± 380.0 | — | 166,682.6 | — |
| `monocle_sparse` | `size=8` | 348.1 ± 5.4 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 288.9 ± 2.3 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 4,532.7 ± 40.5 | — | 24,611.8 | — |
| `naive_sparse` | `size=32` | 75.0 ± 0.5 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,205.7 ± 12.4 | — | 6,176.3 | — |
| `naive_sparse` | `size=8` | 21.1 ± 0.1 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.7 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.7 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.5 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.5 ± 0.0 | 2.5 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.5 ± 0.0 | 2.5 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 14.0 ± 0.1 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 23.9 ± 0.3 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 10.2 ± 0.1 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 16.9 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 80,536.0 ± 440.2 | — | 458,656.6 | — |
| `Cata` | `-` | 43,346.7 ± 254.9 | — | 99,288.3 | — |
| `DerivedAna` | `-` | 45,228.2 ± 407.6 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 17,595.5 ± 153.4 | — | 0.6 | — |
| `DerivedPara` | `-` | 61,152.8 ± 388.2 | — | 361,408.4 | — |
| `FusedAna` | `-` | 30,265.6 ± 170.4 | — | 163,816.2 | — |
| `FusedCata` | `-` | 13,844.0 ± 102.2 | — | 0.1 | — |
| `FusedHylo` | `-` | 10,691.1 ± 387.1 | — | 0.1 | — |
| `Hylo` | `-` | 72,125.5 ± 406.4 | — | 295,848.5 | — |
| `TypedAna` | `-` | 57,712.9 ± 509.8 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 236,226.9 ± 5,981.5 | — | 820,513.7 | — |
| `TypedAnaMId` | `-` | 163,835.3 ± 984.7 | — | 328,785.2 | — |
| `TypedAnaMOption` | `-` | 168,956.5 ± 868.1 | — | 328,801.2 | — |
| `TypedApo` | `-` | 83,036.3 ± 579.9 | — | 458,712.6 | — |
| `TypedApoMEval` | `-` | 439,760.4 ± 8,669.8 | — | 2,120,155.1 | — |
| `TypedApoMId` | `-` | 185,992.3 ± 2,558.3 | — | 590,897.3 | — |
| `TypedApoMOption` | `-` | 190,926.7 ± 5,232.1 | — | 590,913.3 | — |
| `TypedCata` | `-` | 41,905.5 ± 284.3 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 229,062.2 ± 5,145.6 | — | 625,121.6 | — |
| `TypedCataMId` | `-` | 172,639.1 ± 771.3 | — | 165,993.2 | — |
| `TypedCataMOption` | `-` | 175,128.6 ± 1,053.5 | — | 166,009.2 | — |
| `TypedElgot` | `-` | 42,583.3 ± 288.5 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 263,668.4 ± 4,209.4 | — | 919,785.9 | — |
| `TypedElgotMId` | `-` | 173,606.6 ± 1,924.5 | — | 231,497.2 | — |
| `TypedElgotMOption` | `-` | 174,761.7 ± 1,333.0 | — | 231,513.2 | — |
| `TypedFutu` | `-` | 83,388.8 ± 462.9 | — | 458,712.6 | — |
| `TypedFutuMEval` | `-` | 249,379.3 ± 3,974.4 | — | 951,569.8 | — |
| `TypedFutuMId` | `-` | 177,293.8 ± 690.2 | — | 459,841.3 | — |
| `TypedFutuMOption` | `-` | 175,602.0 ± 2,391.0 | — | 459,857.2 | — |
| `TypedHisto` | `-` | 64,095.7 ± 344.9 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 392,653.8 ± 2,505.6 | — | 2,099,490.8 | — |
| `TypedHistoMId` | `-` | 185,372.3 ± 811.7 | — | 460,841.3 | — |
| `TypedHistoMOption` | `-` | 187,084.6 ± 2,309.1 | — | 460,873.3 | — |
| `TypedHylo` | `-` | 27,910.4 ± 173.9 | — | 98,281.2 | — |
| `TypedHyloMEval` | `-` | 289,594.2 ± 2,031.0 | — | 1,083,642.0 | — |
| `TypedHyloMId` | `-` | 196,644.4 ± 2,275.5 | — | 165,977.4 | — |
| `TypedHyloMOption` | `-` | 196,169.0 ± 4,149.9 | — | 165,993.4 | — |
| `TypedMutu` | `-` | 67,373.4 ± 444.1 | — | 362,440.5 | — |
| `TypedPara` | `-` | 63,722.9 ± 564.1 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 381,069.2 ± 1,954.2 | — | 2,001,210.7 | — |
| `TypedParaMId` | `-` | 179,515.6 ± 1,132.8 | — | 362,569.3 | — |
| `TypedParaMOption` | `-` | 183,207.5 ± 2,779.0 | — | 362,593.3 | — |
| `TypedZygo` | `-` | 87,247.8 ± 315.6 | — | 526,256.6 | — |
| `drosteAna` | `-` | 53,822.1 ± 518.2 | — | 327,632.4 | — |
| `drosteCata` | `-` | 32,313.0 ± 154.5 | — | 164,824.2 | — |
| `drosteHylo` | `-` | 54,275.8 ± 382.1 | — | 328,640.4 | — |
| `handAna` | `-` | 29,484.1 ± 571.1 | — | 163,816.2 | — |
| `handCata` | `-` | 12,984.3 ± 137.6 | — | 0.1 | — |
| `handHylo` | `-` | 10,766.3 ± 386.6 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 30,861.5 ± 284.7 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 189,447.8 ± 551.3 | — | 362,561.3 | — |
| `anaFusedValue` | `shape=balanced` | 46,483.9 ± 368.8 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 190,841.7 ± 563.8 | — | 391,217.3 | — |
| `anaGeneric` | `shape=balanced` | 57,140.0 ± 1,135.1 | — | 327,632.4 | — |
| `anaGeneric` | `shape=spine` | 204,035.2 ± 3,273.4 | — | 391,217.4 | — |
| `anaHand` | `shape=balanced` | 29,994.0 ± 188.2 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 35,801.6 ± 482.0 | — | 163,856.3 | — |
| `anaHandBasis` | `shape=balanced` | 59,597.2 ± 447.8 | — | 327,656.4 | — |
| `anaHandBasis` | `shape=spine` | 230,949.0 ± 942.8 | — | 591,961.6 | — |
| `anaUntyped` | `shape=balanced` | 82,692.4 ± 1,450.4 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 128,402.0 ± 1,798.1 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 13,520.7 ± 57.2 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 54,525.9 ± 435.5 | — | 8.8 | — |
| `cataFusedValue` | `shape=balanced` | 17,562.0 ± 87.6 | — | 0.4 | — |
| `cataFusedValue` | `shape=spine` | 68,127.2 ± 3,098.2 | — | 5,472.3 | — |
| `cataGeneric` | `shape=balanced` | 34,174.6 ± 227.8 | — | 164,824.2 | — |
| `cataGeneric` | `shape=spine` | 125,252.3 ± 25,359.3 | — | 227,376.9 | — |
| `cataHand` | `shape=balanced` | 13,125.2 ± 197.2 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 20,847.1 ± 87.6 | — | 0.1 | — |
| `cataHandBasis` | `shape=balanced` | 42,231.6 ± 423.7 | — | 164,848.3 | — |
| `cataHandBasis` | `shape=spine` | 187,048.6 ± 21,345.2 | — | 428,121.3 | — |
| `cataUntyped` | `shape=balanced` | 44,127.8 ± 383.9 | — | 99,288.3 | — |
| `cataUntyped` | `shape=spine` | 97,708.7 ± 2,545.5 | — | 293,056.7 | — |
| `hyloFused` | `shape=balanced` | 13,932.1 ± 262.3 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 125,674.8 ± 19,869.8 | — | 198,719.0 | — |
| `hyloFusedValue` | `shape=balanced` | 31,018.4 ± 352.5 | — | 98,282.3 | — |
| `hyloFusedValue` | `shape=spine` | 141,429.8 ± 25,624.7 | — | 227,366.1 | — |
| `hyloGeneric` | `shape=balanced` | 52,066.0 ± 798.0 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 203,204.8 ± 6,658.8 | — | 389,177.4 | — |
| `hyloHand` | `shape=balanced` | 11,490.4 ± 113.4 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 16,776.8 ± 227.7 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 73,702.2 ± 490.1 | — | 295,848.5 | — |
| `hyloUntyped` | `shape=spine` | 148,006.6 ± 1,231.6 | — | 741,729.0 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 3.5 ± 0.1 | 3.5 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 11.9 ± 0.1 | 27.6 ± 0.4 | 72.0 | 168.0 |
| `Modify_6` | `-` | 21.3 ± 0.2 | 51.6 ± 0.5 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 5.5 ± 0.0 | 5.4 ± 0.1 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 4,735.6 ± 82.9 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 552.4 ± 9.2 | — | 2,648.0 | — |
| `FoldNested` | `size=8` | 51.5 ± 0.5 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 2,053.4 ± 17.8 | 29,245.3 ± 312.5 | 12,312.3 | 162,564.6 |
| `FoldPrices` | `size=64` | 224.7 ± 2.2 | 2,470.1 ± 22.8 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 30.9 ± 0.6 | 381.8 ± 8.2 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 7,609.8 ± 73.8 | 32,638.1 ± 333.4 | 36,897.2 | 176,890.2 |
| `Modify` | `size=64` | 871.8 ± 10.3 | 2,332.6 ± 33.5 | 4,640.0 | 14,408.1 |
| `Modify` | `size=8` | 102.2 ± 0.8 | 327.6 ± 5.5 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 7.7 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 91.4 ± 1.1 | — | 472.0 | — |
| `ServiceGet` | `-` | 4.2 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 77.5 ± 1.2 | — | 400.0 | — |
| `handDrillGet` | `-` | 18.1 ± 0.2 | — | 120.0 | — |
| `handDrillModify` | `-` | 100.1 ± 1.0 | — | 592.0 | — |
| `handServiceGet` | `-` | 18.1 ± 0.2 | — | 120.0 | — |
| `handServiceReplace` | `-` | 89.5 ± 1.5 | — | 520.0 | — |

