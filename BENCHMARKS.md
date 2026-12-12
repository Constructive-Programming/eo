# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `db1bfd47324831345809585a93e79a7974055621` · date: `2026-12-12` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.9 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 1.0 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 13.7 ± 0.3 | 9.5 ± 0.1 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 27.6 ± 1.6 | 24.4 ± 2.5 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 1.2 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 1.2 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 157.6 ± 1.4 | — | 720.0 | — |
| `ModifyCountry` | `-` | 319.3 ± 4.2 | — | 928.0 | — |
| `ModifyPartner` | `-` | 398.1 ± 6.9 | — | 984.0 | — |
| `ReadCountry` | `-` | 179.0 ± 2.9 | — | 520.0 | — |
| `ReadPartner` | `-` | 209.4 ± 3.6 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 315.5 ± 2.6 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,670.9 ± 35.9 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 3,065.4 ± 21.8 | — | 8,696.1 | — |
| `naivePassthroughPayload` | `-` | 5,176.8 ± 47.0 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,646.9 ± 12.5 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 2,069.6 ± 18.2 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 915.5 ± 10.4 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 669.4 ± 7.8 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 372.0 ± 3.4 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 420.7 ± 3.4 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,449.1 ± 37.0 | — | 3,696.0 | — |
| `freshDecodeRecord` | `-` | 1,365.0 ± 10.5 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 5.2 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 57.6 ± 0.2 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 621.1 ± 4.8 | — | 568.0 | — |
| `handwritten_stream` | `-` | 169.6 ± 6.8 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 739.5 ± 27.8 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,897.5 ± 26.6 | — | 4,664.0 | — |
| `ClickToJson` | `-` | 2,036.1 ± 11.0 | — | 3,536.0 | — |
| `WideToAvro` | `-` | 856.2 ± 11.3 | — | 2,040.0 | — |
| `WideToJson` | `-` | 598.9 ± 6.4 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,389.5 ± 14.4 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,691.7 ± 19.5 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 1,037.2 ± 9.4 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,806.7 ± 25.8 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 368.8 ± 3.5 | — | 1,208.0 | — |
| `circeDefaultsSparse` | `-` | 299.7 ± 10.3 | — | 632.0 | — |
| `circeStrictFull` | `-` | 382.6 ± 4.2 | — | 1,202.7 | — |
| `circeStrictSparse` | `-` | 3.3 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 741.2 ± 17.2 | — | 2,432.1 | — |
| `jsoniterDefaultsFull` | `-` | 1,313.5 ± 17.8 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 318.0 ± 3.1 | — | 704.0 | — |
| `jsoniterStrictFull` | `-` | 1,304.2 ± 10.6 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 542.5 ± 4.8 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 710.7 ± 12.1 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 206.7 ± 3.1 | — | 832.0 | — |
| `decode_native` | `-` | 16.7 ± 0.3 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 203.1 ± 1.5 | — | 832.0 | — |
| `encode_bridged` | `-` | 256.1 ± 2.3 | — | 1,229.3 | — |
| `encode_native` | `-` | 13.2 ± 0.1 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 255.1 ± 4.9 | — | 1,229.3 | — |
| `fieldGet_bridged` | `-` | 101.7 ± 1.8 | — | 432.0 | — |
| `fieldGet_native` | `-` | 105.1 ± 4.9 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 406.8 ± 3.2 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 176.3 ± 2.8 | — | 600.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 18.7 ± 0.2 | — | 72.0 | — |
| `FirstModify` | `-` | 9.3 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 9.3 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.8 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 17.8 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 19.3 ± 0.5 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 17.6 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 17.4 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.2 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.6 ± 0.1 | — | 0.0 | — |
| `getDirect` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 5.2 ± 0.1 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 30.6 ± 0.2 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 28.8 ± 0.8 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 6.0 ± 0.1 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 5.7 ± 0.1 | — | 40.0 | — |
| `modifyDirect` | `-` | 5.1 ± 0.1 | — | 40.0 | — |
| `modifyFCap` | `-` | 9.2 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 15.7 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 15.0 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 9.0 ± 0.1 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 116.4 ± 0.9 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 119.2 ± 1.1 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 116.2 ± 1.3 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 120.6 ± 3.2 | — | 472.0 | — |
| `modifyFExt` | `-` | 15.2 ± 0.2 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 7.3 ± 0.1 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 35.9 ± 0.3 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 30.3 ± 0.3 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 27.8 ± 0.2 | — | 160.0 | — |
| `GetterRead` | `-` | 14.1 ± 0.7 | — | 48.0 | — |
| `Patch` | `-` | 7.4 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 18.1 ± 0.2 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 26.3 ± 0.4 | — | 160.0 | — |
| `TransformFocus` | `-` | 1,024.5 ± 5.6 | — | 5,464.0 | — |
| `TransformFocusPartial` | `-` | 1,260.3 ± 8.7 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 1,175.1 ± 14.9 | — | 7,288.0 | — |
| `TransformFocusWrite` | `-` | 9.1 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 24.0 ± 0.4 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 25.0 ± 0.1 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 37.6 ± 0.4 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 27.9 ± 0.3 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 13.5 ± 0.2 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 6.4 ± 0.1 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.6 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 26.2 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 940.3 ± 5.4 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 1,088.0 ± 6.0 | — | 6,256.0 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,719.1 ± 16.7 | — | 10,616.0 | — |
| `chimneyTransformFocusWrite` | `-` | 6.5 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 28.1 ± 0.2 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.9 ± 0.2 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 23.5 ± 0.2 | — | 144.0 | — |
| `handCodecModify` | `-` | 14.4 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 1.0 ± 0.0 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 6.5 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 510.2 ± 4.2 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 633.8 ± 3.9 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 445.1 ± 3.7 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 6.7 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 19.0 ± 0.1 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 9.1 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 1.1 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 502.2 ± 7.4 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 498.6 ± 7.3 | — | 744.0 | — |
| `encode_hand` | `-` | 174.4 ± 2.2 | — | 768.0 | — |
| `encode_positional` | `-` | 5,578.6 ± 114.4 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 6,566.5 ± 92.6 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 9.8 ± 0.1 | — | 72.0 | — |
| `buildLens3` | `-` | 29.0 ± 1.7 | — | 184.0 | — |
| `buildLens6` | `-` | 56.4 ± 0.5 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 37.9 ± 0.5 | — | 240.0 | — |
| `condHand` | `-` | 1,029.3 ± 7.0 | — | 2,736.0 | — |
| `condImplied` | `-` | 1,070.0 ± 4.5 | — | 2,800.0 | — |
| `condLifted` | `-` | 1,092.7 ± 12.0 | — | 2,872.0 | — |
| `condOptHand` | `-` | 6.0 ± 0.0 | — | 40.0 | — |
| `condOptImplied` | `-` | 9.0 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 10.3 ± 0.7 | — | 40.0 | — |
| `condPrism` | `-` | 1,034.5 ± 16.2 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 1,071.8 ± 12.1 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 23.1 ± 0.1 | — | 112.0 | — |
| `kitFusedRead` | `-` | 4.5 ± 0.1 | — | 16.0 | — |
| `kitGenericModify` | `-` | 27.9 ± 0.4 | — | 112.0 | — |
| `kitGenericRead` | `-` | 4.7 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 19.7 ± 0.2 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 16.4 ± 0.7 | — | 40.0 | — |
| `reuseLens3` | `-` | 40.5 ± 0.4 | — | 72.0 | — |
| `reuseLens6` | `-` | 118.1 ± 10.4 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 41.7 ± 0.4 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,366.6 ± 12.7 | 1,372.8 ± 8.8 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 158.6 ± 1.2 | 157.6 ± 1.0 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 17.6 ± 0.3 | 17.2 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,425.6 ± 30.4 | 2,428.1 ± 29.1 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 213.5 ± 1.6 | 212.9 ± 1.2 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 29.8 ± 0.1 | 29.6 ± 0.3 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 4.1 ± 0.0 | — | 24.0 | — |
| `genPairLensModify` | `-` | 4.5 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 3.1 ± 0.0 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 4.0 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 2.4 ± 0.1 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 3.2 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 1.0 ± 0.0 | 0.6 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 14.1 ± 0.1 | 7.7 ± 0.7 | 0.0 | 0.0 |
| `Get_6` | `-` | 30.2 ± 4.2 | 21.7 ± 0.9 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 1.0 ± 0.0 | 0.6 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 4.6 ± 0.0 | 4.8 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 4.1 ± 0.0 | 4.2 ± 0.0 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 404,083.5 ± 7,587.4 | — | 1,066,763.4 | — |
| `cModifyId` | `size=64` | 52,075.9 ± 637.8 | — | 136,293.5 | — |
| `cModifyId` | `size=8` | 8,255.5 ± 42.0 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 207,336.7 ± 2,239.1 | — | 797,979.0 | — |
| `cReadId` | `size=64` | 26,589.0 ± 184.1 | — | 101,336.8 | — |
| `cReadId` | `size=8` | 4,007.1 ± 57.7 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 209,380.9 ± 1,856.5 | — | 797,979.5 | — |
| `cReadStreet` | `size=64` | 26,873.8 ± 333.6 | — | 101,336.8 | — |
| `cReadStreet` | `size=8` | 4,024.4 ± 61.8 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 403,164.8 ± 6,824.1 | — | 1,066,697.6 | — |
| `cReplaceId` | `size=64` | 51,447.7 ± 545.2 | — | 136,237.4 | — |
| `cReplaceId` | `size=8` | 8,287.4 ± 100.4 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 351,145.8 ± 5,403.9 | — | 1,242,829.0 | — |
| `cSumPrices` | `size=64` | 43,346.4 ± 399.8 | — | 157,437.3 | — |
| `cSumPrices` | `size=8` | 6,263.1 ± 86.9 | — | 22,792.1 | — |
| `jMiss` | `size=512` | 170.6 ± 3.0 | — | 0.0 | — |
| `jMiss` | `size=64` | 171.9 ± 2.8 | — | 0.0 | — |
| `jMiss` | `size=8` | 169.7 ± 1.5 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 169.4 ± 0.7 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 171.9 ± 2.8 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 171.0 ± 2.1 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 167.7 ± 1.2 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 171.3 ± 3.8 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 170.9 ± 3.3 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 173.1 ± 2.7 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 172.2 ± 2.1 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 175.4 ± 6.2 | — | 0.0 | — |
| `jModifyId` | `size=512` | 5,598.7 ± 49.1 | — | 41,921.6 | — |
| `jModifyId` | `size=64` | 666.0 ± 5.5 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 143.5 ± 1.2 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 48.3 ± 0.6 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 48.6 ± 1.3 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 48.0 ± 0.4 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 116,816.9 ± 2,380.4 | — | 132,132.2 | — |
| `jModifyPrices` | `size=64` | 15,129.6 ± 138.8 | — | 16,664.4 | — |
| `jModifyPrices` | `size=8` | 2,120.8 ± 19.1 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 37.0 ± 1.3 | — | 48.0 | — |
| `jReadId` | `size=64` | 36.5 ± 1.9 | — | 48.0 | — |
| `jReadId` | `size=8` | 36.8 ± 2.2 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 188.0 ± 4.5 | — | 128.1 | — |
| `jReadStreet` | `size=64` | 189.9 ± 3.9 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 188.6 ± 3.4 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 5,656.4 ± 50.5 | — | 41,889.6 | — |
| `jReplaceId` | `size=64` | 671.0 ± 4.7 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 144.8 ± 0.9 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 78,065.3 ± 2,125.0 | — | 24,653.6 | — |
| `jSumAbsentStrict` | `size=64` | 9,771.5 ± 279.2 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,388.0 ± 39.7 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 84,830.1 ± 1,482.3 | — | 51,326.9 | — |
| `jSumPrices` | `size=64` | 11,151.6 ± 198.2 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,475.5 ± 19.3 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 104.8 ± 0.8 | — | 320.0 | — |
| `MapDrillModify` | `-` | 40.5 ± 0.3 | — | 216.0 | — |
| `MapGet` | `-` | 2.5 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 76.4 ± 3.5 | — | 216.0 | — |
| `handEnvUse` | `-` | 106.2 ± 1.1 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 35.9 ± 0.5 | — | 216.0 | — |
| `handMapGet` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 76.1 ± 2.6 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 1.2 ± 0.0 | 1.3 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 5.2 ± 0.0 | 5.6 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 28.3 ± 0.5 | 30.8 ± 0.9 | 152.0 | 176.0 |
| `Replace` | `-` | 4.9 ± 0.1 | 4.8 ± 0.1 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 16,577.7 ± 867.1 | — | 43,036.3 | — |
| `Fold_powerEach` | `size=256` | 3,232.3 ± 24.0 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 380.3 ± 2.9 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 76.5 ± 1.5 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 58,208.0 ± 605.5 | — | 331,098.7 | — |
| `Modify_multiFocus` | `size=256` | 13,297.8 ± 100.4 | — | 76,128.9 | — |
| `Modify_multiFocus` | `size=32` | 1,606.4 ± 11.1 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 237.3 ± 2.7 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 34,941.4 ± 896.7 | — | 115,177.1 | — |
| `Modify_powerEach` | `size=256` | 8,111.1 ± 104.5 | — | 26,080.6 | — |
| `Modify_powerEach` | `size=32` | 1,005.5 ± 9.2 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 190.3 ± 3.2 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 10,187.1 ± 113.8 | — | 65,578.6 | — |
| `naive_listMap` | `size=256` | 2,470.4 ± 31.8 | — | 16,424.2 | — |
| `naive_listMap` | `size=32` | 306.0 ± 3.5 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 43.8 ± 0.3 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 4,684.7 ± 158.9 | — | 16,129.2 | — |
| `naive_sumQty` | `size=256` | 678.5 ± 6.8 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 67.5 ± 0.5 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 6.9 ± 0.3 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 34.3 ± 0.3 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 139.0 ± 2.0 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 13.2 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 35.5 ± 0.3 | — | 248.0 | — |
| `naive_constSum` | `-` | 2.6 ± 0.0 | — | 16.0 | — |
| `naive_listSum` | `-` | 30.8 ± 0.3 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 12.8 ± 0.0 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 23.5 ± 0.2 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 207.5 ± 0.8 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 38.4 ± 0.3 | — | 192.0 | — |
| `buildAndUse` | `-` | 1,095.7 ± 8.5 | — | 2,888.0 | — |
| `reuseUse` | `-` | 1,051.0 ± 5.4 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.8 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 20.1 ± 0.2 | 22.3 ± 0.3 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.2 ± 0.0 | 1.5 ± 0.0 | 0.0 | 0.0 |
| `Modify_3` | `-` | 41.9 ± 0.4 | 68.4 ± 0.8 | 136.0 | 304.0 |
| `Modify_6` | `-` | 101.4 ± 1.3 | 129.1 ± 18.5 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 34.1 ± 0.3 | 16.4 ± 0.3 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 15.4 ± 0.7 | 19.0 ± 0.2 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.3 ± 0.0 | 1.6 ± 0.0 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 18.5 ± 0.1 | — | 64.0 | — |
| `Replace_0` | `-` | 6.2 ± 0.0 | 5.9 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 11.2 ± 0.1 | 11.2 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 12.8 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 17.4 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 17.4 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 17.4 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 38,407.0 ± 6,800.3 | — | 92,491.4 | — |
| `ModifyNames` | `size=64` | 3,642.1 ± 32.7 | — | 11,856.1 | — |
| `ModifyNames` | `size=8` | 524.8 ± 16.3 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 35.2 ± 0.3 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 35.1 ± 0.3 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 35.1 ± 0.6 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 123.0 ± 1.3 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 121.7 ± 0.9 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 121.8 ± 1.3 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 20.3 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 20.5 ± 0.2 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 20.4 ± 0.1 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 35.3 ± 0.4 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 35.7 ± 1.3 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 35.3 ± 0.6 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 93,530.7 ± 549.8 | — | 382,775.2 | — |
| `monocleModifyNames` | `size=64` | 9,628.0 ± 66.7 | — | 39,832.3 | — |
| `monocleModifyNames` | `size=8` | 1,479.8 ± 24.5 | — | 5,405.3 | — |
| `monocleModifyStreet` | `size=512` | 46,948.5 ± 377.7 | — | 169,081.3 | — |
| `monocleModifyStreet` | `size=64` | 6,137.0 ± 72.0 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 932.3 ± 11.7 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 25,000.7 ± 218.6 | — | 69,782.7 | — |
| `monocleReadStreet` | `size=64` | 3,168.8 ± 23.3 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 481.2 ± 4.9 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 59,029.7 ± 368.7 | — | 226,295.8 | — |
| `naiveModifyNames` | `size=64` | 7,563.5 ± 76.0 | — | 27,936.3 | — |
| `naiveModifyNames` | `size=8` | 1,128.9 ± 13.6 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 47,107.1 ± 279.4 | — | 169,057.4 | — |
| `naiveModifyStreet` | `size=64` | 6,181.0 ± 73.4 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 946.2 ± 7.2 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 25,005.8 ± 178.3 | — | 69,782.6 | — |
| `naiveReadStreet` | `size=64` | 3,148.2 ± 15.7 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 479.9 ± 3.0 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 248,026.2 ± 2,591.3 | — | 626,481.5 | — |
| `Names` | `size=64` | 31,339.2 ± 831.7 | — | 79,285.8 | — |
| `Names` | `size=8` | 4,132.2 ± 29.1 | — | 10,712.2 | — |
| `Street` | `size=512` | 1,046.4 ± 8.6 | — | 2,721.5 | — |
| `Street` | `size=64` | 1,049.4 ± 10.3 | — | 2,720.2 | — |
| `Street` | `size=8` | 1,036.2 ± 9.4 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 1,009.2 ± 9.4 | — | 2,649.4 | — |
| `StreetCreate` | `size=64` | 1,009.5 ± 16.4 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 1,012.0 ± 21.5 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 88.6 ± 1.2 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 88.4 ± 2.3 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 84.4 ± 1.2 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 35.2 ± 0.5 | — | 72.1 | — |
| `StreetLenientMiss` | `size=64` | 35.0 ± 0.5 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 35.2 ± 0.6 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 1,008.3 ± 9.9 | — | 2,689.4 | — |
| `StreetPlace` | `size=64` | 1,045.7 ± 31.0 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 1,021.0 ± 14.5 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 34.1 ± 0.7 | — | 88.1 | — |
| `StreetRejected` | `size=64` | 34.8 ± 0.5 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 34.3 ± 0.4 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 38.9 ± 0.8 | — | 104.1 | — |
| `StreetStrictMiss` | `size=64` | 38.6 ± 0.8 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 38.8 ± 0.9 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 49.8 ± 0.4 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 51.0 ± 0.8 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 48.3 ± 2.2 | — | 232.0 | — |
| `SumPrices` | `size=512` | 9,000.6 ± 94.0 | — | 34,957.4 | — |
| `SumPrices` | `size=64` | 1,095.9 ± 9.9 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 145.8 ± 1.1 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 6,015.9 ± 35.9 | — | 20,617.0 | — |
| `SumPricesMiss` | `size=64` | 748.0 ± 12.6 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 108.1 ± 1.1 | — | 448.0 | — |
| `directNames` | `size=512` | 235,516.3 ± 10,202.6 | — | 610,023.1 | — |
| `directNames` | `size=64` | 30,128.4 ± 445.6 | — | 77,194.3 | — |
| `directNames` | `size=8` | 4,137.1 ± 58.1 | — | 10,688.2 | — |
| `directStreet` | `size=512` | 1,036.9 ± 21.8 | — | 2,737.4 | — |
| `directStreet` | `size=64` | 1,010.5 ± 9.8 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 1,037.5 ± 23.6 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 234,315.1 ± 5,426.9 | — | 610,165.3 | — |
| `hcursorNames` | `size=64` | 30,117.8 ± 344.1 | — | 77,847.2 | — |
| `hcursorNames` | `size=8` | 4,035.3 ± 37.0 | — | 10,616.2 | — |
| `hcursorStreet` | `size=512` | 1,107.1 ± 14.3 | — | 3,049.5 | — |
| `hcursorStreet` | `size=64` | 1,107.6 ± 8.5 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 1,108.0 ± 15.1 | — | 3,032.0 | — |
| `monocleNames` | `size=512` | 229,764.3 ± 2,346.5 | — | 1,121,959.6 | — |
| `monocleNames` | `size=64` | 25,780.7 ± 170.0 | — | 132,784.0 | — |
| `monocleNames` | `size=8` | 3,967.5 ± 34.9 | — | 19,493.5 | — |
| `monocleStreet` | `size=512` | 178,375.7 ± 1,926.3 | — | 908,179.0 | — |
| `monocleStreet` | `size=64` | 21,997.0 ± 274.2 | — | 113,828.1 | — |
| `monocleStreet` | `size=8` | 3,360.3 ± 20.0 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 191,591.3 ± 1,226.9 | — | 965,430.0 | — |
| `naiveNames` | `size=64` | 23,651.7 ± 205.0 | — | 120,871.5 | — |
| `naiveNames` | `size=8` | 3,563.6 ± 26.7 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 176,656.5 ± 1,451.0 | — | 908,181.4 | — |
| `naiveStreet` | `size=64` | 21,802.4 ± 164.5 | — | 113,836.1 | — |
| `naiveStreet` | `size=8` | 3,348.5 ± 30.6 | — | 17,077.5 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 5,938.8 ± 71.7 | — | 42,029.3 | — |
| `ModifyStreet` | `size=64` | 864.7 ± 8.1 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 339.0 ± 3.2 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 191.2 ± 3.2 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 191.5 ± 2.9 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 189.4 ± 1.6 | — | 128.0 | — |
| `SumPrices` | `size=512` | 85,877.3 ± 849.2 | — | 51,378.1 | — |
| `SumPrices` | `size=64` | 10,923.5 ± 69.9 | — | 6,537.3 | — |
| `SumPrices` | `size=8` | 1,507.4 ± 21.9 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 162,944.8 ± 1,796.3 | — | 333,508.1 | — |
| `monocleModifyStreet` | `size=64` | 19,485.7 ± 194.4 | — | 30,082.0 | — |
| `monocleModifyStreet` | `size=8` | 3,099.5 ± 32.3 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 89,262.8 ± 1,027.0 | — | 193,228.4 | — |
| `monocleReadStreet` | `size=64` | 11,238.7 ± 103.8 | — | 24,705.1 | — |
| `monocleReadStreet` | `size=8` | 1,668.1 ± 14.6 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 400,314.6 ± 3,530.3 | — | 1,178,422.9 | — |
| `monocleSumPrices` | `size=64` | 15,520.5 ± 85.9 | — | 45,841.6 | — |
| `monocleSumPrices` | `size=8` | 2,422.6 ± 14.6 | — | 6,448.1 | — |
| `naiveModifyStreet` | `size=512` | 162,452.7 ± 1,400.6 | — | 333,499.7 | — |
| `naiveModifyStreet` | `size=64` | 19,441.5 ± 293.3 | — | 30,058.0 | — |
| `naiveModifyStreet` | `size=8` | 3,090.8 ± 33.9 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 89,555.4 ± 859.5 | — | 193,228.7 | — |
| `naiveReadStreet` | `size=64` | 11,251.0 ± 171.8 | — | 24,705.2 | — |
| `naiveReadStreet` | `size=8` | 1,669.5 ± 16.3 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 95,399.4 ± 1,023.2 | — | 230,121.7 | — |
| `naiveSumPrices` | `size=64` | 11,919.7 ± 122.5 | — | 29,337.2 | — |
| `naiveSumPrices` | `size=8` | 1,779.5 ± 17.8 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 38,600.4 ± 318.2 | — | 794.4 | — |
| `nativeReadStreet` | `size=64` | 5,497.3 ± 102.9 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 990.7 ± 6.7 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 70,731.1 ± 803.5 | — | 147,838.7 | — |
| `nativeSumPrices` | `size=64` | 9,022.9 ± 139.1 | — | 18,721.0 | — |
| `nativeSumPrices` | `size=8` | 1,352.4 ± 14.9 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,958.5 ± 21.0 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 288.3 ± 1.6 | — | 568.0 | — |
| `EachModify` | `size=8` | 46.1 ± 0.3 | — | 120.0 | — |
| `handMap` | `size=512` | 1,928.0 ± 19.0 | — | 8,248.0 | — |
| `handMap` | `size=64` | 197.8 ± 1.1 | — | 296.0 | — |
| `handMap` | `size=8` | 23.9 ± 0.2 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 117,149.9 ± 1,545.1 | — | 491,615.7 | — |
| `EverywhereVarName` | `n=512` | 15,872.5 ± 69.3 | — | 61,449.6 | — |
| `EverywhereVarName` | `n=64` | 1,813.0 ± 31.1 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 144,439.9 ± 849.5 | — | 568,105.1 | — |
| `EverywhereVarNameGeneric` | `n=512` | 21,356.7 ± 179.8 | — | 76,482.2 | — |
| `EverywhereVarNameGeneric` | `n=64` | 2,248.8 ± 27.4 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 113,992.4 ± 1,562.6 | — | 409,803.0 | — |
| `TransformCDeep` | `n=512` | 12,856.9 ± 102.0 | — | 32,785.3 | — |
| `TransformCDeep` | `n=64` | 1,412.0 ± 31.1 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 109,407.6 ± 1,168.2 | — | 458,783.6 | — |
| `TransformCExpr` | `n=512` | 13,399.5 ± 113.0 | — | 57,297.4 | — |
| `TransformCExpr` | `n=64` | 1,648.9 ± 7.7 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 114,923.7 ± 1,761.3 | — | 397,643.6 | — |
| `TransformDeep` | `n=512` | 9,001.3 ± 52.5 | — | 20,520.9 | — |
| `TransformDeep` | `n=64` | 869.5 ± 9.4 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 94,792.4 ± 1,199.8 | 176,287.2 ± 3,422.7 | 360,517.0 | 753,744.3 |
| `TransformExpr` | `n=512` | 12,149.3 ± 60.2 | 16,320.6 ± 172.2 | 45,057.2 | 69,585.7 |
| `TransformExpr` | `n=64` | 1,465.3 ± 19.1 | 2,670.5 ± 18.1 | 5,632.0 | 11,728.1 |
| `TransformMDeep` | `n=4096` | 186,149.1 ± 1,428.0 | — | 801,191.5 | — |
| `TransformMDeep` | `n=512` | 20,274.1 ± 247.2 | — | 84,210.1 | — |
| `TransformMDeep` | `n=64` | 1,942.1 ± 46.3 | — | 7,165.4 | — |
| `TransformMExpr` | `n=4096` | 159,402.4 ± 1,643.4 | 209,695.5 ± 32,770.0 | 638,476.0 | 849,960.6 |
| `TransformMExpr` | `n=512` | 21,225.4 ± 333.3 | 26,202.3 ± 3,201.5 | 89,602.2 | 104,338.7 |
| `TransformMExpr` | `n=64` | 2,446.6 ± 25.5 | 2,788.5 ± 70.0 | 9,800.0 | 10,392.1 |
| `UniverseDeep` | `n=4096` | 102,085.7 ± 823.9 | — | 360,698.3 | — |
| `UniverseDeep` | `n=512` | 12,235.6 ± 79.1 | — | 45,185.2 | — |
| `UniverseDeep` | `n=64` | 1,931.7 ± 11.0 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 87,479.3 ± 899.6 | 4,277,255.6 ± 173,192.1 | 295,039.7 | 4,688,785.5 |
| `UniverseExpr` | `n=512` | 11,703.0 ± 111.4 | 322,794.7 ± 6,328.4 | 36,929.2 | 475,025.1 |
| `UniverseExpr` | `n=64` | 1,463.6 ± 7.6 | 29,227.1 ± 217.4 | 4,640.0 | 45,424.6 |
| `UniverseJson` | `n=4096` | 195,704.8 ± 4,093.5 | 4,591,019.7 ± 124,342.4 | 393,398.4 | 7,670,380.4 |
| `UniverseJson` | `n=512` | 24,669.6 ± 179.7 | 358,800.0 ± 6,747.6 | 49,194.5 | 699,932.8 |
| `UniverseJson` | `n=64` | 2,848.0 ± 16.8 | 33,436.8 ± 510.2 | 6,152.1 | 73,208.7 |
| `visitorTransformDeep` | `n=4096` | 50,476.4 ± 237.9 | — | 163,892.7 | — |
| `visitorTransformDeep` | `n=512` | 5,848.0 ± 107.1 | — | 20,496.6 | — |
| `visitorTransformDeep` | `n=64` | 616.7 ± 18.1 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 70,649.4 ± 554.5 | — | 360,475.4 | — |
| `visitorTransformExpr` | `n=512` | 8,628.0 ± 89.8 | — | 45,032.9 | — |
| `visitorTransformExpr` | `n=64` | 1,082.1 ± 6.5 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 71,267.2 ± 12,830.9 | — | 284,078.5 | — |
| `visitorTransformMDeep` | `n=512` | 7,510.2 ± 228.8 | — | 28,704.8 | — |
| `visitorTransformMDeep` | `n=64` | 796.9 ± 20.2 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 89,123.3 ± 237.8 | — | 447,864.9 | — |
| `visitorTransformMExpr` | `n=512` | 10,970.4 ± 74.9 | — | 50,489.1 | — |
| `visitorTransformMExpr` | `n=64` | 1,356.9 ± 5.2 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 72,890.2 ± 322.5 | — | 196,717.1 | — |
| `visitorUniverseDeep` | `n=512` | 8,936.9 ± 36.4 | — | 24,632.9 | — |
| `visitorUniverseDeep` | `n=64` | 947.9 ± 5.6 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 54,364.7 ± 407.5 | — | 196,655.6 | — |
| `visitorUniverseExpr` | `n=512` | 6,673.3 ± 46.2 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 791.2 ± 5.9 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 96,064.9 ± 630.1 | — | 196,701.9 | — |
| `visitorUniverseJson` | `n=512` | 10,067.8 ± 94.8 | — | 24,601.0 | — |
| `visitorUniverseJson` | `n=64` | 1,414.4 ± 10.1 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 11.9 ± 0.3 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 86.4 ± 1.6 | — | 344.0 | — |
| `PlateModifyNode` | `-` | 17.7 ± 0.2 | — | 104.0 | — |
| `UniverseNested` | `-` | 422.7 ± 4.6 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 3.3 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 10.1 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 13,795.9 ± 145.2 | — | 41,414.5 | — |
| `Modify_powerEach` | `size=16` | 257.9 ± 3.3 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 3,332.0 ± 18.0 | — | 10,688.5 | — |
| `Modify_powerEach` | `size=4` | 117.5 ± 1.1 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 56,168.1 ± 879.1 | — | 164,379.5 | — |
| `Modify_powerEach` | `size=64` | 865.0 ± 4.7 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 61,364.2 ± 631.2 | — | 279,433.7 | — |
| `monocle_powerEach` | `size=16` | 702.2 ± 8.3 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 22,202.7 ± 237.6 | — | 107,331.4 | — |
| `monocle_powerEach` | `size=4` | 203.5 ± 1.4 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 211,525.3 ± 5,010.0 | — | 967,896.4 | — |
| `monocle_powerEach` | `size=64` | 2,599.7 ± 21.5 | — | 14,504.1 | — |
| `naive_powerEach` | `size=1024` | 5,623.5 ± 48.0 | — | 28,730.6 | — |
| `naive_powerEach` | `size=16` | 89.8 ± 1.1 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,303.3 ± 14.8 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 27.6 ± 0.2 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 22,748.0 ± 174.6 | — | 114,781.2 | — |
| `naive_powerEach` | `size=64` | 335.2 ± 3.0 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 78,472.1 ± 1,818.5 | — | 210,585.5 | — |
| `Modify_nested` | `size=16` | 1,559.8 ± 50.7 | — | 4,744.1 | — |
| `Modify_nested` | `size=256` | 19,106.3 ± 124.2 | — | 53,732.0 | — |
| `Modify_nested` | `size=4` | 717.3 ± 11.2 | — | 2,216.0 | — |
| `Modify_nested` | `size=64` | 5,022.6 ± 52.1 | — | 14,592.6 | — |
| `monocle_nested` | `size=1024` | 251,031.1 ± 3,084.4 | — | 1,118,857.0 | — |
| `monocle_nested` | `size=16` | 2,947.0 ± 22.9 | — | 15,696.1 | — |
| `monocle_nested` | `size=256` | 94,225.3 ± 886.4 | — | 430,210.0 | — |
| `monocle_nested` | `size=4` | 1,431.7 ± 122.8 | — | 5,557.4 | — |
| `monocle_nested` | `size=64` | 10,402.7 ± 326.0 | — | 58,859.8 | — |
| `naive_nested` | `size=1024` | 22,304.0 ± 228.4 | — | 115,072.8 | — |
| `naive_nested` | `size=16` | 376.9 ± 4.2 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,543.8 ± 110.9 | — | 29,019.5 | — |
| `naive_nested` | `size=4` | 138.1 ± 1.5 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,335.5 ± 17.4 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,493.6 ± 41.7 | — | 4,824.1 | — |
| `Modify_sparse` | `size=2048` | 25,625.9 ± 362.2 | — | 104,677.4 | — |
| `Modify_sparse` | `size=32` | 385.5 ± 5.3 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 6,231.6 ± 43.9 | — | 24,785.7 | — |
| `Modify_sparse` | `size=8` | 124.7 ± 1.7 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 4,722.9 ± 37.1 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 113,859.7 ± 646.3 | — | 523,150.6 | — |
| `monocle_sparse` | `size=32` | 1,245.7 ± 8.7 | — | 7,040.0 | — |
| `monocle_sparse` | `size=512` | 35,083.6 ± 1,344.8 | — | 166,686.4 | — |
| `monocle_sparse` | `size=8` | 387.6 ± 7.3 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 344.0 ± 3.2 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 5,755.3 ± 104.1 | — | 24,612.8 | — |
| `naive_sparse` | `size=32` | 88.8 ± 0.8 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,379.0 ± 7.9 | — | 6,176.4 | — |
| `naive_sparse` | `size=8` | 25.1 ± 0.3 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 1.0 ± 0.0 | 1.2 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 1.2 ± 0.0 | 1.3 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.6 ± 0.0 | 2.8 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.7 ± 0.0 | 2.7 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.7 ± 0.1 | 2.8 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 3.2 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 21.5 ± 5.3 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 32.0 ± 0.3 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 3.3 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 10.8 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 18.5 ± 0.1 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 87,390.7 ± 1,164.6 | — | 458,656.6 | — |
| `Cata` | `-` | 58,631.9 ± 478.8 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 42,211.7 ± 294.8 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 22,237.1 ± 136.5 | — | 0.2 | — |
| `DerivedPara` | `-` | 63,210.2 ± 547.8 | — | 361,408.5 | — |
| `FusedAna` | `-` | 29,477.5 ± 211.7 | — | 163,816.2 | — |
| `FusedCata` | `-` | 14,684.2 ± 169.6 | — | 0.1 | — |
| `FusedHylo` | `-` | 11,699.8 ± 108.0 | — | 0.1 | — |
| `Hylo` | `-` | 86,057.4 ± 881.4 | — | 295,848.6 | — |
| `TypedAna` | `-` | 61,936.6 ± 1,816.4 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 323,948.1 ± 5,473.1 | — | 820,514.3 | — |
| `TypedAnaMId` | `-` | 232,446.0 ± 1,959.8 | — | 328,785.6 | — |
| `TypedAnaMOption` | `-` | 229,430.7 ± 2,519.9 | — | 328,801.6 | — |
| `TypedApo` | `-` | 96,092.2 ± 698.7 | — | 458,712.7 | — |
| `TypedApoMEval` | `-` | 588,124.3 ± 6,838.3 | — | 2,131,076.2 | — |
| `TypedApoMId` | `-` | 260,816.8 ± 3,190.5 | — | 590,897.8 | — |
| `TypedApoMOption` | `-` | 267,457.3 ± 8,970.9 | — | 590,913.9 | — |
| `TypedCata` | `-` | 55,727.7 ± 529.8 | — | 164,848.4 | — |
| `TypedCataMEval` | `-` | 324,444.3 ± 13,126.6 | — | 625,122.3 | — |
| `TypedCataMId` | `-` | 234,718.6 ± 2,119.4 | — | 165,977.7 | — |
| `TypedCataMOption` | `-` | 238,790.5 ± 5,372.8 | — | 166,009.7 | — |
| `TypedElgot` | `-` | 52,727.4 ± 701.2 | — | 208,512.4 | — |
| `TypedElgotMEval` | `-` | 364,320.7 ± 5,646.1 | — | 919,786.6 | — |
| `TypedElgotMId` | `-` | 245,150.2 ± 9,304.7 | — | 231,497.7 | — |
| `TypedElgotMOption` | `-` | 241,898.3 ± 2,306.8 | — | 231,513.7 | — |
| `TypedFutu` | `-` | 97,467.0 ± 1,129.5 | — | 458,712.7 | — |
| `TypedFutuMEval` | `-` | 350,994.0 ± 9,711.3 | — | 951,570.5 | — |
| `TypedFutuMId` | `-` | 255,897.4 ± 1,936.6 | — | 459,841.8 | — |
| `TypedFutuMOption` | `-` | 249,891.3 ± 2,815.8 | — | 459,857.8 | — |
| `TypedHisto` | `-` | 72,622.9 ± 355.7 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 491,990.8 ± 3,783.7 | — | 2,099,491.6 | — |
| `TypedHistoMId` | `-` | 263,801.1 ± 1,850.2 | — | 460,841.9 | — |
| `TypedHistoMOption` | `-` | 260,680.2 ± 1,491.8 | — | 460,873.8 | — |
| `TypedHylo` | `-` | 34,916.2 ± 358.3 | — | 98,283.7 | — |
| `TypedHyloMEval` | `-` | 410,706.4 ± 3,241.0 | — | 1,083,642.9 | — |
| `TypedHyloMId` | `-` | 267,162.5 ± 1,957.9 | — | 165,977.9 | — |
| `TypedHyloMOption` | `-` | 275,216.7 ± 7,627.1 | — | 165,993.9 | — |
| `TypedMutu` | `-` | 88,821.0 ± 664.1 | — | 362,440.6 | — |
| `TypedPara` | `-` | 73,111.0 ± 272.6 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 486,248.5 ± 4,239.4 | — | 2,001,211.5 | — |
| `TypedParaMId` | `-` | 253,885.1 ± 6,877.9 | — | 362,561.8 | — |
| `TypedParaMOption` | `-` | 253,686.3 ± 2,905.3 | — | 362,593.8 | — |
| `TypedZygo` | `-` | 100,394.7 ± 452.1 | — | 526,256.7 | — |
| `drosteAna` | `-` | 52,509.6 ± 430.2 | — | 327,632.4 | — |
| `drosteCata` | `-` | 39,312.5 ± 301.2 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 57,447.6 ± 364.5 | — | 328,640.4 | — |
| `handAna` | `-` | 28,243.7 ± 249.1 | — | 163,816.2 | — |
| `handCata` | `-` | 13,708.4 ± 97.2 | — | 0.1 | — |
| `handHylo` | `-` | 11,106.9 ± 169.1 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 30,157.1 ± 500.8 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 229,414.6 ± 1,505.6 | — | 362,561.6 | — |
| `anaFusedValue` | `shape=balanced` | 45,591.0 ± 409.0 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 204,274.6 ± 1,117.4 | — | 391,217.4 | — |
| `anaGeneric` | `shape=balanced` | 53,374.3 ± 454.5 | — | 327,632.4 | — |
| `anaGeneric` | `shape=spine` | 208,717.2 ± 21,792.1 | — | 391,217.5 | — |
| `anaHand` | `shape=balanced` | 30,783.3 ± 156.6 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 40,479.1 ± 1,053.4 | — | 163,856.3 | — |
| `anaHandBasis` | `shape=balanced` | 64,379.3 ± 1,166.2 | — | 327,656.5 | — |
| `anaHandBasis` | `shape=spine` | 256,937.9 ± 7,081.5 | — | 591,961.8 | — |
| `anaUntyped` | `shape=balanced` | 87,494.2 ± 856.9 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 150,671.1 ± 2,327.9 | — | 674,081.1 | — |
| `cataFused` | `shape=balanced` | 14,587.7 ± 137.7 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 69,799.0 ± 1,434.0 | — | 11.2 | — |
| `cataFusedValue` | `shape=balanced` | 22,399.7 ± 261.3 | — | 0.2 | — |
| `cataFusedValue` | `shape=spine` | 91,792.3 ± 3,384.0 | — | 8,199.9 | — |
| `cataGeneric` | `shape=balanced` | 43,425.6 ± 351.7 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 134,996.7 ± 10,892.3 | — | 227,377.0 | — |
| `cataHand` | `shape=balanced` | 13,705.3 ± 68.9 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 32,179.5 ± 249.0 | — | 0.2 | — |
| `cataHandBasis` | `shape=balanced` | 56,156.8 ± 408.8 | — | 164,848.4 | — |
| `cataHandBasis` | `shape=spine` | 188,284.5 ± 20,030.7 | — | 313,417.3 | — |
| `cataUntyped` | `shape=balanced` | 58,007.9 ± 593.6 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 124,749.3 ± 1,495.6 | — | 293,056.9 | — |
| `hyloFused` | `shape=balanced` | 13,745.1 ± 84.9 | — | 0.1 | — |
| `hyloFused` | `shape=spine` | 134,917.4 ± 28,291.2 | — | 198,710.8 | — |
| `hyloFusedValue` | `shape=balanced` | 38,423.1 ± 694.9 | — | 98,285.0 | — |
| `hyloFusedValue` | `shape=spine` | 152,430.8 ± 30,209.5 | — | 227,361.1 | — |
| `hyloGeneric` | `shape=balanced` | 62,194.2 ± 396.8 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 216,775.4 ± 31,798.5 | — | 389,177.5 | — |
| `hyloHand` | `shape=balanced` | 12,058.0 ± 74.0 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 28,803.1 ± 412.7 | — | 0.2 | — |
| `hyloUntyped` | `shape=balanced` | 86,268.1 ± 867.2 | — | 295,848.6 | — |
| `hyloUntyped` | `shape=spine` | 173,625.9 ± 1,249.2 | — | 741,729.2 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 3.3 ± 0.0 | 3.4 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 12.9 ± 0.1 | 30.2 ± 0.2 | 72.0 | 168.0 |
| `Modify_6` | `-` | 26.0 ± 0.4 | 60.3 ± 1.3 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 4.9 ± 0.0 | 4.9 ± 0.1 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,360.8 ± 106.1 | — | 20,200.9 | — |
| `FoldNested` | `size=64` | 629.7 ± 4.9 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 56.6 ± 0.6 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 2,050.7 ± 29.3 | 31,826.6 ± 477.8 | 12,312.3 | 162,565.1 |
| `FoldPrices` | `size=64` | 211.3 ± 1.7 | 2,622.8 ± 24.5 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 29.3 ± 0.2 | 387.7 ± 4.4 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 8,274.9 ± 95.0 | 34,956.2 ± 637.7 | 36,897.3 | 176,891.2 |
| `Modify` | `size=64` | 909.9 ± 6.0 | 2,420.6 ± 13.8 | 4,640.0 | 14,408.1 |
| `Modify` | `size=8` | 105.0 ± 0.8 | 351.6 ± 4.5 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 10.8 ± 0.1 | — | 0.0 | — |
| `DrillModify` | `-` | 108.9 ± 1.4 | — | 472.0 | — |
| `ServiceGet` | `-` | 5.6 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 84.8 ± 0.5 | — | 400.0 | — |
| `handDrillGet` | `-` | 18.6 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 106.2 ± 1.4 | — | 592.0 | — |
| `handServiceGet` | `-` | 18.2 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 93.2 ± 0.8 | — | 520.0 | — |

