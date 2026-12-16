# Benchmarks

> **Generated file — do not edit.** Written by the bench-sweep
> workflow (see `.github/bench/`). eo vs [Monocle](https://www.optics.dev/Monocle/) on JMH.
>
> GitHub-hosted shared 2-vCPU runner: **B/op (allocation) is the
> authoritative, run-to-run comparable metric; ns/op is
> directional** and not comparable across runs/VMs. The usual JMH
> disclaimer applies: "the numbers below are just data".

<sub>source_sha: `224f2eab343ee38986905784229a7885e2b66ba4` · date: `2026-12-15` · jdk: `temurin-25` · runner: `ubuntu-22.04` · jmh_params: `-i 5 -wi 3 -f 3 -t 1 -foe true -prof gc -rf json -jvmArgsAppend -XX:-ResizeTLAB -jvmArgsAppend -Xms1g -jvmArgsAppend -Xmx1g` · profile: `sweep:-i5-wi3-f3-t1-gc-rt1g`</sub>


## AffineFoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOption_0` | `-` | 1.0 ± 0.0 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_0_asAffineFold` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `GetOption_0_asOptional` | `-` | 2.7 ± 0.0 | — | 16.0 | — |
| `GetOption_0_empty` | `-` | 0.9 ± 0.1 | 0.8 ± 0.0 | 0.0 | 0.0 |
| `GetOption_3` | `-` | 11.7 ± 0.1 | 7.4 ± 0.0 | 16.0 | 0.0 |
| `GetOption_6` | `-` | 22.3 ± 0.1 | 21.7 ± 0.1 | 16.0 | 0.0 |
| `GetOption_loyalty` | `-` | 0.9 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOption_loyalty_empty` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |

## AvroBytesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GraftPayload` | `-` | 122.0 ± 0.7 | — | 720.0 | — |
| `ModifyCountry` | `-` | 289.5 ± 5.4 | — | 928.0 | — |
| `ModifyPartner` | `-` | 334.9 ± 6.7 | — | 984.0 | — |
| `ReadCountry` | `-` | 153.2 ± 2.1 | — | 520.0 | — |
| `ReadPartner` | `-` | 175.7 ± 2.8 | — | 480.0 | — |
| `SliceGraftPayload` | `-` | 247.3 ± 2.7 | — | 1,208.0 | — |
| `naiveModifyCountry` | `-` | 2,450.8 ± 15.1 | — | 7,616.0 | — |
| `naiveModifyPartner` | `-` | 2,903.7 ± 28.6 | — | 8,696.0 | — |
| `naivePassthroughPayload` | `-` | 4,825.8 ± 36.1 | — | 14,088.1 | — |
| `naiveReadCountry` | `-` | 1,445.0 ± 17.3 | — | 4,256.0 | — |
| `naiveReadPartner` | `-` | 1,851.7 ± 23.9 | — | 5,424.0 | — |
| `prunedReadCountry` | `-` | 888.0 ± 7.3 | — | 1,976.0 | — |
| `prunedReadPartner` | `-` | 619.4 ± 4.9 | — | 1,592.0 | — |

## AvroDecodeReuseBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cachedDecodeRecord` | `-` | 317.2 ± 2.6 | — | 1,224.0 | — |
| `confluentRecordReader` | `-` | 354.9 ± 4.5 | — | 1,560.0 | — |
| `confluentRecordReaderFresh` | `-` | 1,285.3 ± 16.7 | — | 3,704.0 | — |
| `freshDecodeRecord` | `-` | 1,199.2 ± 16.8 | — | 3,344.0 | — |

## AvroEncodeRouteBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `eo_encodeRefused` | `-` | 4.3 ± 0.0 | — | 32.0 | — |
| `eo_encodeToAny` | `-` | 53.8 ± 0.9 | — | 312.0 | — |
| `eo_encodeValue` | `-` | 529.6 ± 10.5 | — | 568.0 | — |
| `handwritten_stream` | `-` | 169.4 ± 6.9 | — | 240.0 | — |
| `naive_freshPlumbing` | `-` | 758.6 ± 4.8 | — | 2,624.0 | — |

## AvroJsonBridgeBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ClickToAvro` | `-` | 2,647.6 ± 27.3 | — | 4,674.7 | — |
| `ClickToJson` | `-` | 1,881.6 ± 22.1 | — | 3,536.0 | — |
| `WideToAvro` | `-` | 805.8 ± 35.4 | — | 2,098.7 | — |
| `WideToJson` | `-` | 509.6 ± 14.2 | — | 1,328.0 | — |
| `naiveClickToAvro` | `-` | 1,358.0 ± 15.4 | — | 3,928.0 | — |
| `naiveClickToJson` | `-` | 2,484.1 ± 19.9 | — | 5,856.0 | — |
| `naiveWideToAvro` | `-` | 1,042.6 ± 21.5 | — | 3,504.0 | — |
| `naiveWideToJson` | `-` | 1,589.6 ± 18.7 | — | 4,376.0 | — |

## AvroJsonDefaultsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `circeDefaultsFull` | `-` | 299.2 ± 1.9 | — | 1,216.0 | — |
| `circeDefaultsSparse` | `-` | 273.6 ± 6.8 | — | 781.4 | — |
| `circeStrictFull` | `-` | 300.2 ± 2.4 | — | 1,216.0 | — |
| `circeStrictSparse` | `-` | 3.0 ± 0.0 | — | 0.0 | — |
| `circeWithDefaults` | `-` | 673.0 ± 12.6 | — | 2,469.4 | — |
| `jsoniterDefaultsFull` | `-` | 1,191.7 ± 21.8 | — | 4,192.0 | — |
| `jsoniterDefaultsSparse` | `-` | 273.1 ± 7.7 | — | 672.0 | — |
| `jsoniterStrictFull` | `-` | 1,175.9 ± 16.2 | — | 4,192.0 | — |
| `jsoniterStrictSparse` | `-` | 568.5 ± 5.7 | — | 2,888.0 | — |
| `jsoniterWithDefaults` | `-` | 598.1 ± 10.8 | — | 1,016.0 | — |

## AvroVulcanBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `decode_bridged` | `-` | 161.2 ± 1.4 | — | 832.0 | — |
| `decode_native` | `-` | 14.4 ± 0.1 | — | 48.0 | — |
| `decode_vulcanRaw` | `-` | 158.2 ± 1.4 | — | 832.0 | — |
| `encode_bridged` | `-` | 201.6 ± 2.8 | — | 1,229.3 | — |
| `encode_native` | `-` | 11.0 ± 0.0 | — | 56.0 | — |
| `encode_vulcanRaw` | `-` | 199.9 ± 1.3 | — | 1,224.0 | — |
| `fieldGet_bridged` | `-` | 86.8 ± 0.7 | — | 432.0 | — |
| `fieldGet_native` | `-` | 87.1 ± 0.7 | — | 432.0 | — |
| `rootGet_bridged` | `-` | 316.6 ± 2.5 | — | 1,424.0 | — |
| `rootGet_native` | `-` | 142.0 ± 2.6 | — | 608.0 | — |

## BitraverseModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `BothModify` | `-` | 15.9 ± 0.1 | — | 72.0 | — |
| `FirstModify` | `-` | 8.5 ± 0.1 | — | 24.0 | — |
| `SecondModify` | `-` | 8.9 ± 0.1 | — | 24.0 | — |
| `handBothModify` | `-` | 3.7 ± 0.0 | — | 24.0 | — |
| `handFirstModify` | `-` | 3.6 ± 0.1 | — | 24.0 | — |
| `handSecondModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |

## CapsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `foldMapCap` | `-` | 19.9 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedHeld` | `-` | 21.2 ± 0.1 | — | 0.0 | — |
| `foldMapDerivedPerCall` | `-` | 20.0 ± 0.1 | — | 0.0 | — |
| `foldMapDirect` | `-` | 19.7 ± 0.1 | — | 0.0 | — |
| `getCap` | `-` | 1.1 ± 0.0 | — | 0.0 | — |
| `getDeepCap` | `-` | 1.4 ± 0.0 | — | 0.0 | — |
| `getDeepDirect` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `getDerivedHeld` | `-` | 2.0 ± 0.0 | — | 0.0 | — |
| `getDerivedPerCall` | `-` | 1.3 ± 0.0 | — | 0.0 | — |
| `getDirect` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `modifyCap` | `-` | 5.4 ± 0.0 | — | 40.0 | — |
| `modifyDeepCap` | `-` | 29.6 ± 0.1 | — | 176.0 | — |
| `modifyDeepDirect` | `-` | 26.5 ± 0.2 | — | 152.0 | — |
| `modifyDerivedHeld` | `-` | 5.8 ± 0.0 | — | 40.0 | — |
| `modifyDerivedPerCall` | `-` | 5.6 ± 0.0 | — | 40.0 | — |
| `modifyDirect` | `-` | 5.5 ± 0.0 | — | 40.0 | — |
| `modifyFCap` | `-` | 9.3 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedHeld` | `-` | 12.9 ± 0.1 | — | 56.0 | — |
| `modifyFDerivedPerCall` | `-` | 12.2 ± 0.1 | — | 56.0 | — |
| `modifyFDirect` | `-` | 9.2 ± 0.0 | — | 56.0 | — |
| `modifyFEachDerivedHeld` | `-` | 99.8 ± 0.4 | — | 432.0 | — |
| `modifyFEachDerivedPerCall` | `-` | 102.0 ± 0.7 | — | 472.0 | — |
| `modifyFEachDirect` | `-` | 99.8 ± 1.6 | — | 448.0 | — |
| `modifyFEachExt` | `-` | 101.5 ± 0.7 | — | 472.0 | — |
| `modifyFExt` | `-` | 15.7 ± 5.7 | — | 56.0 | — |
| `modifyFModifyDirect` | `-` | 7.1 ± 0.0 | — | 40.0 | — |
| `modifyFModifyGeneric` | `-` | 34.5 ± 0.6 | — | 224.0 | — |

## ChimneyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CodecModify` | `-` | 27.0 ± 0.8 | — | 152.0 | — |
| `CodecModifyMiss` | `-` | 28.0 ± 0.1 | — | 160.0 | — |
| `GetterRead` | `-` | 11.2 ± 0.1 | — | 48.0 | — |
| `Patch` | `-` | 7.4 ± 0.1 | — | 48.0 | — |
| `ResultFoldRead` | `-` | 16.7 ± 0.3 | — | 96.0 | — |
| `ResultFoldReadMiss` | `-` | 26.1 ± 0.1 | — | 160.0 | — |
| `TransformFocus` | `-` | 1,027.8 ± 78.4 | — | 5,480.0 | — |
| `TransformFocusPartial` | `-` | 1,218.1 ± 13.2 | — | 6,504.0 | — |
| `TransformFocusPartialFailing` | `-` | 1,186.2 ± 47.1 | — | 7,317.3 | — |
| `TransformFocusWrite` | `-` | 8.7 ± 0.1 | — | 48.0 | — |
| `TransformImage` | `-` | 18.7 ± 0.2 | — | 96.0 | — |
| `TransformImagePartial` | `-` | 18.6 ± 0.2 | — | 120.0 | — |
| `TransformImagePartialFailing` | `-` | 33.9 ± 0.6 | — | 184.0 | — |
| `chimneyCodecModify` | `-` | 24.6 ± 0.2 | — | 128.0 | — |
| `chimneyCodecModifyMiss` | `-` | 13.2 ± 0.1 | — | 72.0 | — |
| `chimneyGetterRead` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `chimneyPatch` | `-` | 6.6 ± 0.0 | — | 48.0 | — |
| `chimneyResultFoldRead` | `-` | 13.0 ± 0.1 | — | 72.0 | — |
| `chimneyResultFoldReadMiss` | `-` | 26.0 ± 0.2 | — | 160.0 | — |
| `chimneyTransformFocus` | `-` | 988.5 ± 3.9 | — | 6,144.0 | — |
| `chimneyTransformFocusPartial` | `-` | 1,078.3 ± 16.1 | — | 6,266.7 | — |
| `chimneyTransformFocusPartialFailing` | `-` | 1,691.0 ± 13.0 | — | 10,578.7 | — |
| `chimneyTransformFocusWrite` | `-` | 6.6 ± 0.1 | — | 48.0 | — |
| `chimneyTransformImage` | `-` | 26.1 ± 0.1 | — | 152.0 | — |
| `chimneyTransformImagePartial` | `-` | 15.9 ± 0.1 | — | 96.0 | — |
| `chimneyTransformImagePartialFailing` | `-` | 23.4 ± 0.1 | — | 144.0 | — |
| `handCodecModify` | `-` | 13.2 ± 0.1 | — | 72.0 | — |
| `handCodecModifyMiss` | `-` | 0.9 ± 0.1 | — | 0.0 | — |
| `handGetterRead` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handPatch` | `-` | 6.5 ± 0.0 | — | 48.0 | — |
| `handResultFoldRead` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handResultFoldReadMiss` | `-` | 2.4 ± 0.0 | — | 16.0 | — |
| `handTransformFocus` | `-` | 519.5 ± 3.1 | — | 3,072.0 | — |
| `handTransformFocusPartial` | `-` | 694.6 ± 4.2 | — | 4,624.0 | — |
| `handTransformFocusPartialFailing` | `-` | 465.8 ± 3.9 | — | 3,088.0 | — |
| `handTransformFocusWrite` | `-` | 6.7 ± 0.1 | — | 48.0 | — |
| `handTransformImage` | `-` | 17.0 ± 0.2 | — | 96.0 | — |
| `handTransformImagePartial` | `-` | 8.4 ± 0.0 | — | 64.0 | — |
| `handTransformImagePartialFailing` | `-` | 0.8 ± 0.0 | — | 0.0 | — |

## ClickRecordBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `encode_derived` | `-` | 454.0 ± 4.1 | — | 744.0 | — |
| `encode_derivedThroughPrism` | `-` | 453.5 ± 2.6 | — | 744.0 | — |
| `encode_hand` | `-` | 127.1 ± 0.8 | — | 768.0 | — |
| `encode_positional` | `-` | 4,785.1 ± 96.9 | — | 23,912.0 | — |
| `encode_vulcanFull` | `-` | 5,893.3 ± 50.3 | — | 28,408.0 | — |

## CompositionBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `buildLens1` | `-` | 9.8 ± 0.0 | — | 72.0 | — |
| `buildLens3` | `-` | 27.3 ± 0.5 | — | 184.0 | — |
| `buildLens6` | `-` | 52.1 ± 0.5 | — | 352.0 | — |
| `buildLensOptional3` | `-` | 35.4 ± 0.6 | — | 240.0 | — |
| `condHand` | `-` | 903.2 ± 28.4 | — | 2,736.0 | — |
| `condImplied` | `-` | 889.9 ± 19.6 | — | 2,800.0 | — |
| `condLifted` | `-` | 921.3 ± 31.7 | — | 2,872.0 | — |
| `condOptHand` | `-` | 5.9 ± 0.1 | — | 40.0 | — |
| `condOptImplied` | `-` | 7.9 ± 0.1 | — | 40.0 | — |
| `condOptLifted` | `-` | 8.0 ± 0.1 | — | 40.0 | — |
| `condPrism` | `-` | 878.2 ± 16.8 | — | 2,720.0 | — |
| `condPrismCarrier` | `-` | 891.7 ± 20.5 | — | 2,808.0 | — |
| `kitFusedModify` | `-` | 20.8 ± 0.2 | — | 112.0 | — |
| `kitFusedRead` | `-` | 3.9 ± 0.0 | — | 16.0 | — |
| `kitGenericModify` | `-` | 32.8 ± 0.2 | — | 184.0 | — |
| `kitGenericRead` | `-` | 4.0 ± 0.0 | — | 16.0 | — |
| `kitHandModify` | `-` | 18.7 ± 0.1 | — | 112.0 | — |
| `reuseLeaf` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `reuseLens1` | `-` | 12.0 ± 0.0 | — | 40.0 | — |
| `reuseLens3` | `-` | 33.8 ± 0.3 | — | 72.0 | — |
| `reuseLens6` | `-` | 93.7 ± 0.3 | — | 120.0 | — |
| `reuseLensOptional3` | `-` | 36.0 ± 0.2 | — | 136.0 | — |

## FoldBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldMap` | `size=512` | 1,403.6 ± 7.8 | 1,422.2 ± 11.3 | 7,936.2 | 7,936.2 |
| `FoldMap` | `size=64` | 154.1 ± 0.8 | 154.5 ± 0.8 | 768.0 | 768.0 |
| `FoldMap` | `size=8` | 19.6 ± 0.1 | 19.4 ± 0.1 | 0.0 | 0.0 |
| `FoldPrices` | `size=512` | 2,655.7 ± 44.7 | 2,649.0 ± 29.0 | 12,312.4 | 12,312.4 |
| `FoldPrices` | `size=64` | 216.7 ± 1.0 | 216.9 ± 0.8 | 1,560.0 | 1,560.0 |
| `FoldPrices` | `size=8` | 29.1 ± 0.1 | 29.2 ± 0.1 | 216.0 | 216.0 |

## GenericsBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `genLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genLensModify` | `-` | 4.1 ± 0.0 | — | 24.0 | — |
| `genPairLensModify` | `-` | 4.6 ± 0.0 | — | 32.0 | — |
| `genPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `genPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `genPrismModifyHit` | `-` | 3.4 ± 0.1 | — | 24.0 | — |
| `genPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensGet` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handLensModify` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handPrismGetHit` | `-` | 2.5 ± 0.0 | — | 16.0 | — |
| `handPrismGetMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `handPrismModifyHit` | `-` | 3.4 ± 0.0 | — | 24.0 | — |
| `handPrismModifyMiss` | `-` | 0.9 ± 0.0 | — | 0.0 | — |
| `rawLensGet` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `rawLensModify` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `rawPairLensModify` | `-` | 4.3 ± 0.0 | — | 32.0 | — |
| `rawPrismGetHit` | `-` | 2.7 ± 0.0 | — | 16.0 | — |
| `rawPrismModifyHit` | `-` | 3.3 ± 0.0 | — | 24.0 | — |

## GetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_0` | `-` | 0.8 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |
| `Get_3` | `-` | 12.1 ± 0.1 | 7.9 ± 0.1 | 0.0 | 0.0 |
| `Get_6` | `-` | 23.7 ± 0.2 | 21.2 ± 2.1 | 0.0 | 0.0 |
| `Get_orderId` | `-` | 0.8 ± 0.0 | 0.5 ± 0.0 | 0.0 | 0.0 |

## IsoBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 4.6 ± 0.0 | 4.6 ± 0.0 | 32.0 | 32.0 |
| `ReverseGet` | `-` | 4.4 ± 0.0 | 4.5 ± 0.1 | 32.0 | 32.0 |

## JsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `cModifyId` | `size=512` | 328,692.1 ± 3,117.1 | — | 1,066,711.5 | — |
| `cModifyId` | `size=64` | 42,342.6 ± 266.0 | — | 136,291.2 | — |
| `cModifyId` | `size=8` | 7,209.7 ± 60.7 | — | 20,712.1 | — |
| `cReadId` | `size=512` | 174,024.1 ± 1,982.2 | — | 797,969.5 | — |
| `cReadId` | `size=64` | 22,196.9 ± 358.3 | — | 101,336.6 | — |
| `cReadId` | `size=8` | 3,431.3 ± 54.1 | — | 15,616.0 | — |
| `cReadStreet` | `size=512` | 173,797.4 ± 1,456.3 | — | 797,969.4 | — |
| `cReadStreet` | `size=64` | 22,458.8 ± 203.3 | — | 101,336.6 | — |
| `cReadStreet` | `size=8` | 3,476.6 ± 53.8 | — | 15,616.0 | — |
| `cReplaceId` | `size=512` | 329,433.8 ± 6,174.3 | — | 1,066,669.8 | — |
| `cReplaceId` | `size=64` | 42,199.5 ± 417.1 | — | 136,243.2 | — |
| `cReplaceId` | `size=8` | 7,203.8 ± 93.7 | — | 20,664.1 | — |
| `cSumPrices` | `size=512` | 285,522.0 ± 1,840.8 | — | 1,242,809.2 | — |
| `cSumPrices` | `size=64` | 35,689.8 ± 340.9 | — | 157,627.5 | — |
| `cSumPrices` | `size=8` | 5,500.1 ± 36.6 | — | 22,797.4 | — |
| `jMiss` | `size=512` | 170.2 ± 3.6 | — | 0.0 | — |
| `jMiss` | `size=64` | 167.0 ± 4.6 | — | 0.0 | — |
| `jMiss` | `size=8` | 165.9 ± 2.8 | — | 0.0 | — |
| `jMissStrict` | `size=512` | 168.0 ± 1.0 | — | 0.0 | — |
| `jMissStrict` | `size=64` | 168.1 ± 5.8 | — | 0.0 | — |
| `jMissStrict` | `size=8` | 165.7 ± 4.7 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=512` | 167.5 ± 4.7 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=64` | 169.6 ± 2.5 | — | 0.0 | — |
| `jModifyAbsentLenient` | `size=8` | 168.2 ± 4.2 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=512` | 169.1 ± 3.2 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=64` | 168.2 ± 3.4 | — | 0.0 | — |
| `jModifyAbsentStrict` | `size=8` | 169.2 ± 3.8 | — | 0.0 | — |
| `jModifyId` | `size=512` | 5,847.1 ± 47.4 | — | 41,921.7 | — |
| `jModifyId` | `size=64` | 693.2 ± 4.3 | — | 5,328.0 | — |
| `jModifyId` | `size=8` | 149.7 ± 1.6 | — | 968.0 | — |
| `jModifyIdRejected` | `size=512` | 43.8 ± 0.4 | — | 144.0 | — |
| `jModifyIdRejected` | `size=64` | 46.2 ± 3.6 | — | 144.0 | — |
| `jModifyIdRejected` | `size=8` | 47.8 ± 3.1 | — | 144.0 | — |
| `jModifyPrices` | `size=512` | 112,493.4 ± 1,063.6 | — | 132,135.9 | — |
| `jModifyPrices` | `size=64` | 14,027.7 ± 192.6 | — | 16,664.4 | — |
| `jModifyPrices` | `size=8` | 1,862.9 ± 32.3 | — | 2,416.0 | — |
| `jReadId` | `size=512` | 34.4 ± 5.2 | — | 48.0 | — |
| `jReadId` | `size=64` | 34.2 ± 5.4 | — | 48.0 | — |
| `jReadId` | `size=8` | 34.5 ± 5.2 | — | 48.0 | — |
| `jReadStreet` | `size=512` | 172.5 ± 1.8 | — | 128.0 | — |
| `jReadStreet` | `size=64` | 171.3 ± 3.3 | — | 128.0 | — |
| `jReadStreet` | `size=8` | 169.9 ± 2.8 | — | 128.0 | — |
| `jReplaceId` | `size=512` | 5,819.9 ± 49.6 | — | 41,889.7 | — |
| `jReplaceId` | `size=64` | 691.4 ± 5.4 | — | 5,296.0 | — |
| `jReplaceId` | `size=8` | 151.1 ± 1.4 | — | 936.0 | — |
| `jSumAbsentStrict` | `size=512` | 77,203.8 ± 2,086.3 | — | 24,653.9 | — |
| `jSumAbsentStrict` | `size=64` | 9,927.5 ± 274.1 | — | 3,104.3 | — |
| `jSumAbsentStrict` | `size=8` | 1,375.6 ± 34.8 | — | 416.0 | — |
| `jSumPrices` | `size=512` | 81,143.2 ± 1,050.1 | — | 51,328.1 | — |
| `jSumPrices` | `size=64` | 10,323.1 ± 126.4 | — | 6,536.3 | — |
| `jSumPrices` | `size=8` | 1,348.5 ± 9.2 | — | 936.0 | — |

## KyoDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EnvFocus` | `-` | 98.7 ± 0.5 | — | 320.0 | — |
| `MapDrillModify` | `-` | 37.8 ± 0.2 | — | 216.0 | — |
| `MapGet` | `-` | 2.2 ± 0.0 | — | 0.0 | — |
| `VarUpdateFocus` | `-` | 78.8 ± 3.7 | — | 216.0 | — |
| `handEnvUse` | `-` | 98.4 ± 2.6 | — | 312.0 | — |
| `handMapDrillModify` | `-` | 35.3 ± 0.3 | — | 216.0 | — |
| `handMapGet` | `-` | 1.7 ± 0.0 | — | 0.0 | — |
| `handVarUpdate` | `-` | 77.0 ± 4.0 | — | 200.0 | — |

## LensBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `Modify` | `-` | 5.5 ± 0.0 | 5.5 ± 0.0 | 40.0 | 40.0 |
| `ModifyDeep` | `-` | 26.3 ± 0.2 | 28.9 ± 0.3 | 152.0 | 176.0 |
| `Replace` | `-` | 5.3 ± 0.0 | 5.2 ± 0.0 | 40.0 | 40.0 |

## MultiFocusBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Fold_powerEach` | `size=1024` | 17,398.1 ± 1,532.1 | — | 43,036.5 | — |
| `Fold_powerEach` | `size=256` | 3,025.9 ± 21.8 | — | 9,240.2 | — |
| `Fold_powerEach` | `size=32` | 326.0 ± 1.5 | — | 920.0 | — |
| `Fold_powerEach` | `size=4` | 63.9 ± 0.4 | — | 328.0 | — |
| `Modify_multiFocus` | `size=1024` | 59,505.3 ± 1,218.6 | — | 331,115.3 | — |
| `Modify_multiFocus` | `size=256` | 13,412.0 ± 69.8 | — | 76,112.9 | — |
| `Modify_multiFocus` | `size=32` | 1,568.8 ± 14.8 | — | 8,600.0 | — |
| `Modify_multiFocus` | `size=4` | 200.0 ± 1.6 | — | 1,320.0 | — |
| `Modify_powerEach` | `size=1024` | 33,748.6 ± 901.2 | — | 115,176.8 | — |
| `Modify_powerEach` | `size=256` | 7,092.0 ± 121.7 | — | 26,080.5 | — |
| `Modify_powerEach` | `size=32` | 869.1 ± 12.6 | — | 3,152.0 | — |
| `Modify_powerEach` | `size=4` | 145.5 ± 1.5 | — | 800.0 | — |
| `naive_listMap` | `size=1024` | 10,560.8 ± 51.0 | — | 65,578.7 | — |
| `naive_listMap` | `size=256` | 2,578.5 ± 19.7 | — | 16,424.2 | — |
| `naive_listMap` | `size=32` | 321.7 ± 2.6 | — | 2,088.0 | — |
| `naive_listMap` | `size=4` | 46.0 ± 0.4 | — | 296.0 | — |
| `naive_sumQty` | `size=1024` | 5,512.0 ± 263.2 | — | 16,129.4 | — |
| `naive_sumQty` | `size=256` | 662.7 ± 7.2 | — | 3,840.0 | — |
| `naive_sumQty` | `size=32` | 60.6 ± 0.3 | — | 256.0 | — |
| `naive_sumQty` | `size=4` | 6.5 ± 0.1 | — | 0.0 | — |

## MultiFocusCollectBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `CollectList_listSum` | `-` | 29.2 ± 0.2 | — | 56.0 | — |
| `CollectMap_constSum` | `-` | 1.6 ± 0.0 | — | 0.0 | — |
| `CollectMap_zipMean` | `-` | 133.5 ± 1.3 | — | 880.0 | — |
| `Modify_multiFocusTuple3` | `-` | 12.9 ± 0.1 | — | 96.0 | — |
| `Modify_multiFocusTuple6` | `-` | 35.2 ± 0.4 | — | 248.0 | — |
| `naive_constSum` | `-` | 2.4 ± 0.1 | — | 16.0 | — |
| `naive_listSum` | `-` | 26.6 ± 0.2 | — | 56.0 | — |
| `naive_tuple3Rewrite` | `-` | 12.6 ± 0.1 | — | 96.0 | — |
| `naive_tuple6Rewrite` | `-` | 23.9 ± 0.2 | — | 184.0 | — |
| `naive_zipMeanBroadcast` | `-` | 228.8 ± 1.7 | — | 1,176.0 | — |

## OpticBuildBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `build` | `-` | 36.1 ± 0.3 | — | 192.0 | — |
| `buildAndUse` | `-` | 920.7 ± 6.7 | — | 2,888.0 | — |
| `reuseUse` | `-` | 869.3 ± 10.4 | — | 2,720.0 | — |

## OptionalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Get_pickConditional` | `-` | 3.3 ± 0.0 | — | 16.0 | — |
| `Modify_0` | `-` | 16.8 ± 0.1 | 19.7 ± 0.1 | 88.0 | 112.0 |
| `Modify_0_empty` | `-` | 1.0 ± 0.0 | 1.5 ± 0.1 | 0.0 | 0.0 |
| `Modify_3` | `-` | 35.9 ± 0.3 | 58.1 ± 0.2 | 136.0 | 304.0 |
| `Modify_6` | `-` | 86.8 ± 0.6 | 103.2 ± 7.8 | 184.0 | 496.0 |
| `Modify_firstQty` | `-` | 30.6 ± 0.5 | 16.1 ± 0.3 | 160.0 | 104.0 |
| `Modify_loyalty` | `-` | 15.1 ± 0.4 | 18.1 ± 0.1 | 88.0 | 112.0 |
| `Modify_loyalty_empty` | `-` | 1.0 ± 0.0 | 1.6 ± 0.1 | 0.0 | 0.0 |
| `Modify_pickConditional` | `-` | 15.7 ± 0.2 | — | 64.0 | — |
| `Replace_0` | `-` | 5.6 ± 0.0 | 5.4 ± 0.0 | 40.0 | 40.0 |
| `Replace_loyalty` | `-` | 11.6 ± 0.1 | 11.6 ± 0.1 | 88.0 | 88.0 |
| `handModify_firstQty` | `-` | 13.8 ± 0.1 | — | 104.0 | — |

## OrderAvroBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyLenientMiss` | `size=512` | 14.4 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=64` | 14.3 ± 0.1 | — | 72.0 | — |
| `ModifyLenientMiss` | `size=8` | 14.3 ± 0.1 | — | 72.0 | — |
| `ModifyNames` | `size=512` | 36,281.5 ± 327.9 | — | 92,495.3 | — |
| `ModifyNames` | `size=64` | 3,238.0 ± 24.4 | — | 11,842.8 | — |
| `ModifyNames` | `size=8` | 465.7 ± 15.6 | — | 1,632.0 | — |
| `ModifyRejected` | `size=512` | 29.4 ± 0.2 | — | 72.0 | — |
| `ModifyRejected` | `size=64` | 30.2 ± 1.3 | — | 72.0 | — |
| `ModifyRejected` | `size=8` | 29.3 ± 0.1 | — | 72.0 | — |
| `ModifyStreet` | `size=512` | 107.1 ± 0.9 | — | 328.0 | — |
| `ModifyStreet` | `size=64` | 105.7 ± 1.3 | — | 328.0 | — |
| `ModifyStreet` | `size=8` | 105.5 ± 0.8 | — | 328.0 | — |
| `ModifyStrictMiss` | `size=512` | 18.1 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=64` | 18.0 ± 0.1 | — | 104.0 | — |
| `ModifyStrictMiss` | `size=8` | 18.0 ± 0.1 | — | 104.0 | — |
| `ReadStreet` | `size=512` | 29.7 ± 0.1 | — | 88.0 | — |
| `ReadStreet` | `size=64` | 31.4 ± 1.4 | — | 88.0 | — |
| `ReadStreet` | `size=8` | 29.7 ± 0.2 | — | 88.0 | — |
| `monocleModifyNames` | `size=512` | 82,504.8 ± 1,066.3 | — | 382,780.6 | — |
| `monocleModifyNames` | `size=64` | 8,341.5 ± 40.5 | — | 39,832.3 | — |
| `monocleModifyNames` | `size=8` | 1,236.3 ± 4.7 | — | 5,410.7 | — |
| `monocleModifyStreet` | `size=512` | 39,044.1 ± 961.2 | — | 169,076.0 | — |
| `monocleModifyStreet` | `size=64` | 5,127.1 ± 81.6 | — | 20,904.2 | — |
| `monocleModifyStreet` | `size=8` | 808.6 ± 7.2 | — | 2,992.0 | — |
| `monocleReadStreet` | `size=512` | 20,551.1 ± 423.6 | — | 69,780.9 | — |
| `monocleReadStreet` | `size=64` | 2,660.7 ± 18.6 | — | 8,848.1 | — |
| `monocleReadStreet` | `size=8` | 396.7 ± 2.2 | — | 1,208.0 | — |
| `naiveModifyNames` | `size=512` | 50,447.2 ± 859.0 | — | 226,291.2 | — |
| `naiveModifyNames` | `size=64` | 6,560.1 ± 81.8 | — | 27,936.2 | — |
| `naiveModifyNames` | `size=8` | 952.0 ± 8.5 | — | 3,752.0 | — |
| `naiveModifyStreet` | `size=512` | 39,094.3 ± 380.1 | — | 169,051.9 | — |
| `naiveModifyStreet` | `size=64` | 5,141.6 ± 73.1 | — | 20,880.2 | — |
| `naiveModifyStreet` | `size=8` | 800.6 ± 6.1 | — | 2,968.0 | — |
| `naiveReadStreet` | `size=512` | 20,769.4 ± 88.3 | — | 69,781.0 | — |
| `naiveReadStreet` | `size=64` | 2,635.0 ± 13.6 | — | 8,848.1 | — |
| `naiveReadStreet` | `size=8` | 408.2 ± 21.0 | — | 1,208.0 | — |

## OrderCirceBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Names` | `size=512` | 202,786.7 ± 4,201.8 | — | 622,313.6 | — |
| `Names` | `size=64` | 25,886.5 ± 623.4 | — | 78,764.8 | — |
| `Names` | `size=8` | 3,484.3 ± 66.5 | — | 10,712.1 | — |
| `Street` | `size=512` | 891.1 ± 31.0 | — | 2,721.2 | — |
| `Street` | `size=64` | 873.9 ± 27.7 | — | 2,720.2 | — |
| `Street` | `size=8` | 872.2 ± 11.8 | — | 2,720.0 | — |
| `StreetCreate` | `size=512` | 868.5 ± 45.6 | — | 2,673.2 | — |
| `StreetCreate` | `size=64` | 851.8 ± 16.7 | — | 2,672.2 | — |
| `StreetCreate` | `size=8` | 836.2 ± 6.2 | — | 2,672.0 | — |
| `StreetCreateUnreadable` | `size=512` | 77.4 ± 0.6 | — | 424.1 | — |
| `StreetCreateUnreadable` | `size=64` | 76.9 ± 0.8 | — | 424.0 | — |
| `StreetCreateUnreadable` | `size=8` | 74.1 ± 0.8 | — | 424.0 | — |
| `StreetLenientMiss` | `size=512` | 28.6 ± 0.3 | — | 72.0 | — |
| `StreetLenientMiss` | `size=64` | 27.8 ± 1.0 | — | 72.0 | — |
| `StreetLenientMiss` | `size=8` | 28.6 ± 0.2 | — | 72.0 | — |
| `StreetPlace` | `size=512` | 858.5 ± 7.1 | — | 2,689.2 | — |
| `StreetPlace` | `size=64` | 842.7 ± 15.3 | — | 2,688.2 | — |
| `StreetPlace` | `size=8` | 836.3 ± 10.4 | — | 2,688.0 | — |
| `StreetRejected` | `size=512` | 25.2 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=64` | 25.2 ± 0.3 | — | 88.0 | — |
| `StreetRejected` | `size=8` | 25.2 ± 0.3 | — | 88.0 | — |
| `StreetStrictMiss` | `size=512` | 29.8 ± 0.2 | — | 104.0 | — |
| `StreetStrictMiss` | `size=64` | 29.3 ± 0.1 | — | 104.0 | — |
| `StreetStrictMiss` | `size=8` | 29.4 ± 0.2 | — | 104.0 | — |
| `StreetUnreadable` | `size=512` | 42.7 ± 0.5 | — | 232.1 | — |
| `StreetUnreadable` | `size=64` | 42.5 ± 0.4 | — | 232.0 | — |
| `StreetUnreadable` | `size=8` | 41.6 ± 0.2 | — | 232.0 | — |
| `SumPrices` | `size=512` | 8,197.4 ± 106.3 | — | 34,948.3 | — |
| `SumPrices` | `size=64` | 962.5 ± 10.5 | — | 4,472.2 | — |
| `SumPrices` | `size=8` | 117.9 ± 1.1 | — | 664.0 | — |
| `SumPricesMiss` | `size=512` | 5,485.0 ± 58.8 | — | 20,616.2 | — |
| `SumPricesMiss` | `size=64` | 678.6 ± 8.1 | — | 2,688.1 | — |
| `SumPricesMiss` | `size=8` | 93.4 ± 1.0 | — | 448.0 | — |
| `directNames` | `size=512` | 197,092.7 ± 7,666.9 | — | 614,074.5 | — |
| `directNames` | `size=64` | 25,846.9 ± 609.1 | — | 77,184.4 | — |
| `directNames` | `size=8` | 3,461.2 ± 59.8 | — | 10,688.1 | — |
| `directStreet` | `size=512` | 869.3 ± 15.3 | — | 2,729.2 | — |
| `directStreet` | `size=64` | 868.5 ± 10.3 | — | 2,728.2 | — |
| `directStreet` | `size=8` | 869.8 ± 14.1 | — | 2,728.0 | — |
| `hcursorNames` | `size=512` | 195,391.3 ± 5,539.6 | — | 610,111.3 | — |
| `hcursorNames` | `size=64` | 24,792.5 ± 996.7 | — | 77,844.6 | — |
| `hcursorNames` | `size=8` | 3,438.6 ± 42.9 | — | 10,832.1 | — |
| `hcursorStreet` | `size=512` | 941.8 ± 16.5 | — | 3,038.6 | — |
| `hcursorStreet` | `size=64` | 937.4 ± 17.9 | — | 3,032.2 | — |
| `hcursorStreet` | `size=8` | 939.1 ± 7.8 | — | 3,042.7 | — |
| `monocleNames` | `size=512` | 202,132.2 ± 1,827.6 | — | 1,121,904.9 | — |
| `monocleNames` | `size=64` | 22,591.7 ± 379.9 | — | 132,780.4 | — |
| `monocleNames` | `size=8` | 3,504.6 ± 45.6 | — | 19,488.1 | — |
| `monocleStreet` | `size=512` | 153,306.6 ± 1,047.0 | — | 908,152.9 | — |
| `monocleStreet` | `size=64` | 19,254.4 ± 220.3 | — | 113,827.6 | — |
| `monocleStreet` | `size=8` | 3,040.6 ± 27.2 | — | 17,080.1 | — |
| `naiveNames` | `size=512` | 165,847.8 ± 1,194.8 | — | 965,394.0 | — |
| `naiveNames` | `size=64` | 20,607.1 ± 225.7 | — | 120,870.5 | — |
| `naiveNames` | `size=8` | 3,156.7 ± 51.0 | — | 17,840.1 | — |
| `naiveStreet` | `size=512` | 153,637.6 ± 1,570.8 | — | 908,150.0 | — |
| `naiveStreet` | `size=64` | 19,057.4 ± 128.7 | — | 113,808.9 | — |
| `naiveStreet` | `size=8` | 3,065.4 ± 27.7 | — | 17,072.1 | — |

## OrderJsoniterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ModifyStreet` | `size=512` | 5,980.3 ± 100.4 | — | 42,029.4 | — |
| `ModifyStreet` | `size=64` | 855.3 ± 6.7 | — | 5,432.1 | — |
| `ModifyStreet` | `size=8` | 277.1 ± 4.0 | — | 1,072.0 | — |
| `ReadStreet` | `size=512` | 174.2 ± 0.9 | — | 128.2 | — |
| `ReadStreet` | `size=64` | 174.2 ± 1.3 | — | 128.0 | — |
| `ReadStreet` | `size=8` | 174.4 ± 1.3 | — | 128.0 | — |
| `SumPrices` | `size=512` | 80,741.8 ± 683.3 | — | 51,379.4 | — |
| `SumPrices` | `size=64` | 10,421.6 ± 204.8 | — | 6,537.2 | — |
| `SumPrices` | `size=8` | 1,375.5 ± 12.0 | — | 936.0 | — |
| `monocleModifyStreet` | `size=512` | 135,860.6 ± 1,407.1 | — | 333,477.3 | — |
| `monocleModifyStreet` | `size=64` | 16,289.5 ± 162.8 | — | 30,081.6 | — |
| `monocleModifyStreet` | `size=8` | 2,597.7 ± 16.1 | — | 4,664.1 | — |
| `monocleReadStreet` | `size=512` | 73,399.5 ± 458.4 | — | 193,214.8 | — |
| `monocleReadStreet` | `size=64` | 9,235.2 ± 132.5 | — | 24,704.9 | — |
| `monocleReadStreet` | `size=8` | 1,409.7 ± 11.1 | — | 3,648.0 | — |
| `monocleSumPrices` | `size=512` | 339,035.1 ± 4,140.0 | — | 1,178,370.2 | — |
| `monocleSumPrices` | `size=64` | 13,243.2 ± 146.8 | — | 45,817.4 | — |
| `monocleSumPrices` | `size=8` | 2,109.4 ± 25.9 | — | 6,589.4 | — |
| `naiveModifyStreet` | `size=512` | 136,017.3 ± 839.9 | — | 333,477.4 | — |
| `naiveModifyStreet` | `size=64` | 16,103.7 ± 209.3 | — | 30,057.6 | — |
| `naiveModifyStreet` | `size=8` | 2,588.4 ± 23.9 | — | 4,640.1 | — |
| `naiveReadStreet` | `size=512` | 73,133.8 ± 1,164.2 | — | 193,214.6 | — |
| `naiveReadStreet` | `size=64` | 9,284.8 ± 120.6 | — | 24,705.0 | — |
| `naiveReadStreet` | `size=8` | 1,403.6 ± 18.7 | — | 3,648.0 | — |
| `naiveSumPrices` | `size=512` | 79,036.2 ± 687.6 | — | 230,107.7 | — |
| `naiveSumPrices` | `size=64` | 10,108.3 ± 236.5 | — | 29,337.0 | — |
| `naiveSumPrices` | `size=8` | 1,506.2 ± 15.3 | — | 4,248.0 | — |
| `nativeReadStreet` | `size=512` | 39,783.0 ± 254.6 | — | 795.7 | — |
| `nativeReadStreet` | `size=64` | 5,398.6 ± 137.5 | — | 760.6 | — |
| `nativeReadStreet` | `size=8` | 924.1 ± 8.9 | — | 760.0 | — |
| `nativeSumPrices` | `size=512` | 58,941.8 ± 606.7 | — | 147,834.8 | — |
| `nativeSumPrices` | `size=64` | 7,296.1 ± 85.9 | — | 18,720.8 | — |
| `nativeSumPrices` | `size=8` | 1,132.5 ± 6.0 | — | 2,592.0 | — |

## PSVecEachModifyBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EachModify` | `size=512` | 2,598.6 ± 31.1 | — | 10,312.0 | — |
| `EachModify` | `size=64` | 255.0 ± 2.0 | — | 568.0 | — |
| `EachModify` | `size=8` | 40.6 ± 0.3 | — | 120.0 | — |
| `handMap` | `size=512` | 1,864.7 ± 24.9 | — | 8,248.0 | — |
| `handMap` | `size=64` | 171.4 ± 0.7 | — | 296.0 | — |
| `handMap` | `size=8` | 23.1 ± 0.1 | — | 72.0 | — |

## PlatedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `EverywhereVarName` | `n=4096` | 102,313.7 ± 990.5 | — | 491,609.2 | — |
| `EverywhereVarName` | `n=512` | 13,098.0 ± 62.1 | — | 61,449.3 | — |
| `EverywhereVarName` | `n=64` | 1,590.8 ± 13.9 | — | 7,688.0 | — |
| `EverywhereVarNameGeneric` | `n=4096` | 121,062.2 ± 1,308.9 | — | 568,091.5 | — |
| `EverywhereVarNameGeneric` | `n=512` | 18,181.9 ± 112.9 | — | 76,481.9 | — |
| `EverywhereVarNameGeneric` | `n=64` | 1,875.0 ± 11.8 | — | 8,896.0 | — |
| `TransformCDeep` | `n=4096` | 101,021.1 ± 744.3 | — | 409,793.5 | — |
| `TransformCDeep` | `n=512` | 10,163.6 ± 91.4 | — | 32,785.0 | — |
| `TransformCDeep` | `n=64` | 927.7 ± 8.9 | — | 4,112.0 | — |
| `TransformCExpr` | `n=4096` | 99,196.6 ± 741.0 | — | 458,776.2 | — |
| `TransformCExpr` | `n=512` | 12,246.7 ± 47.2 | — | 57,297.3 | — |
| `TransformCExpr` | `n=64` | 1,507.0 ± 12.3 | — | 7,120.0 | — |
| `TransformDeep` | `n=4096` | 99,440.1 ± 383.0 | — | 397,632.4 | — |
| `TransformDeep` | `n=512` | 6,754.5 ± 52.8 | — | 20,520.7 | — |
| `TransformDeep` | `n=64` | 674.8 ± 4.1 | — | 2,600.0 | — |
| `TransformExpr` | `n=4096` | 81,803.5 ± 2,166.6 | 153,135.3 ± 779.8 | 360,507.5 | 753,727.5 |
| `TransformExpr` | `n=512` | 10,096.6 ± 134.8 | 13,934.8 ± 122.2 | 45,057.0 | 69,585.4 |
| `TransformExpr` | `n=64` | 1,292.7 ± 9.6 | 2,375.3 ± 20.6 | 5,632.0 | 11,728.0 |
| `TransformMDeep` | `n=4096` | 158,527.4 ± 442.4 | — | 801,171.4 | — |
| `TransformMDeep` | `n=512` | 17,619.0 ± 90.3 | — | 84,209.8 | — |
| `TransformMDeep` | `n=64` | 1,594.3 ± 8.5 | — | 7,181.4 | — |
| `TransformMExpr` | `n=4096` | 129,438.1 ± 811.8 | 161,693.0 ± 13,777.8 | 638,638.2 | 861,893.7 |
| `TransformMExpr` | `n=512` | 17,959.8 ± 104.7 | 20,812.0 ± 2,292.0 | 89,601.8 | 97,642.1 |
| `TransformMExpr` | `n=64` | 1,993.3 ± 24.1 | 2,458.5 ± 248.8 | 9,832.0 | 12,328.0 |
| `UniverseDeep` | `n=4096` | 90,981.0 ± 447.6 | — | 360,690.2 | — |
| `UniverseDeep` | `n=512` | 11,288.2 ± 91.8 | — | 45,185.2 | — |
| `UniverseDeep` | `n=64` | 1,516.3 ± 9.8 | — | 5,656.0 | — |
| `UniverseExpr` | `n=4096` | 80,138.5 ± 650.6 | 5,109,871.6 ± 255,328.7 | 295,034.3 | 4,689,386.2 |
| `UniverseExpr` | `n=512` | 10,620.1 ± 62.3 | 361,772.8 ± 3,080.5 | 36,929.1 | 475,029.1 |
| `UniverseExpr` | `n=64` | 1,226.5 ± 6.6 | 31,737.1 ± 180.4 | 4,640.0 | 45,424.6 |
| `UniverseJson` | `n=4096` | 183,765.6 ± 1,404.3 | 5,454,503.0 ± 227,792.6 | 393,389.7 | 6,491,500.3 |
| `UniverseJson` | `n=512` | 22,795.7 ± 159.9 | 396,984.7 ± 3,329.9 | 49,194.3 | 699,936.5 |
| `UniverseJson` | `n=64` | 2,470.4 ± 24.3 | 36,112.8 ± 326.9 | 6,152.0 | 73,208.7 |
| `visitorTransformDeep` | `n=4096` | 45,204.6 ± 267.5 | — | 163,888.9 | — |
| `visitorTransformDeep` | `n=512` | 4,825.9 ± 26.7 | — | 20,496.5 | — |
| `visitorTransformDeep` | `n=64` | 542.9 ± 6.2 | — | 2,576.0 | — |
| `visitorTransformExpr` | `n=4096` | 68,823.2 ± 971.3 | — | 360,474.1 | — |
| `visitorTransformExpr` | `n=512` | 8,018.8 ± 119.3 | — | 45,032.8 | — |
| `visitorTransformExpr` | `n=64` | 1,053.1 ± 3.9 | — | 5,608.0 | — |
| `visitorTransformMDeep` | `n=4096` | 53,439.9 ± 416.8 | — | 229,446.9 | — |
| `visitorTransformMDeep` | `n=512` | 6,096.6 ± 56.3 | — | 28,704.6 | — |
| `visitorTransformMDeep` | `n=64` | 669.7 ± 5.4 | — | 3,616.0 | — |
| `visitorTransformMExpr` | `n=4096` | 81,145.0 ± 590.3 | — | 447,859.1 | — |
| `visitorTransformMExpr` | `n=512` | 9,343.6 ± 80.6 | — | 50,489.0 | — |
| `visitorTransformMExpr` | `n=64` | 1,251.0 ± 11.1 | — | 6,968.0 | — |
| `visitorUniverseDeep` | `n=4096` | 61,498.4 ± 556.6 | — | 196,708.8 | — |
| `visitorUniverseDeep` | `n=512` | 7,482.6 ± 41.0 | — | 24,632.8 | — |
| `visitorUniverseDeep` | `n=64` | 762.4 ± 2.4 | — | 3,128.0 | — |
| `visitorUniverseExpr` | `n=4096` | 53,920.1 ± 172.3 | — | 196,655.2 | — |
| `visitorUniverseExpr` | `n=512` | 6,667.0 ± 42.9 | — | 24,584.7 | — |
| `visitorUniverseExpr` | `n=64` | 786.6 ± 7.4 | — | 3,080.0 | — |
| `visitorUniverseJson` | `n=4096` | 87,836.1 ± 737.8 | — | 196,695.9 | — |
| `visitorUniverseJson` | `n=512` | 9,338.1 ± 68.8 | — | 24,601.0 | — |
| `visitorUniverseJson` | `n=64` | 1,254.0 ± 8.2 | — | 3,096.0 | — |

## PlatedChildrenBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ChildrenMany` | `-` | 1.2 ± 0.0 | — | 0.0 | — |
| `ChildrenPair` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `MapChildrenMany` | `-` | 11.5 ± 0.1 | — | 64.0 | — |
| `PlateModifyCall` | `-` | 75.2 ± 0.5 | — | 384.0 | — |
| `PlateModifyNode` | `-` | 16.4 ± 0.1 | — | 104.0 | — |
| `UniverseNested` | `-` | 321.0 ± 4.9 | — | 1,208.0 | — |
| `handChildrenMany` | `-` | 0.7 ± 0.0 | — | 0.0 | — |
| `handChildrenPair` | `-` | 3.6 ± 0.0 | — | 24.0 | — |
| `handMapChildrenMany` | `-` | 10.2 ± 0.1 | — | 64.0 | — |

## PowerSeriesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_powerEach` | `size=1024` | 12,083.9 ± 93.7 | — | 41,413.7 | — |
| `Modify_powerEach` | `size=16` | 211.3 ± 1.9 | — | 1,088.0 | — |
| `Modify_powerEach` | `size=256` | 2,808.1 ± 19.4 | — | 10,688.4 | — |
| `Modify_powerEach` | `size=4` | 101.7 ± 0.7 | — | 608.0 | — |
| `Modify_powerEach` | `size=4096` | 49,278.3 ± 1,140.0 | — | 164,368.3 | — |
| `Modify_powerEach` | `size=64` | 751.3 ± 8.6 | — | 3,008.0 | — |
| `monocle_powerEach` | `size=1024` | 57,479.3 ± 581.4 | — | 279,431.1 | — |
| `monocle_powerEach` | `size=16` | 648.5 ± 9.8 | — | 3,720.0 | — |
| `monocle_powerEach` | `size=256` | 20,326.8 ± 73.8 | — | 107,339.1 | — |
| `monocle_powerEach` | `size=4` | 182.1 ± 5.8 | — | 1,176.0 | — |
| `monocle_powerEach` | `size=4096` | 193,245.4 ± 5,044.9 | — | 967,866.7 | — |
| `monocle_powerEach` | `size=64` | 2,350.7 ± 34.1 | — | 14,520.1 | — |
| `naive_powerEach` | `size=1024` | 5,894.9 ± 39.8 | — | 28,730.8 | — |
| `naive_powerEach` | `size=16` | 93.2 ± 0.5 | — | 504.0 | — |
| `naive_powerEach` | `size=256` | 1,388.2 ± 12.8 | — | 7,224.2 | — |
| `naive_powerEach` | `size=4` | 28.0 ± 0.3 | — | 168.0 | — |
| `naive_powerEach` | `size=4096` | 23,350.0 ± 89.5 | — | 114,782.0 | — |
| `naive_powerEach` | `size=64` | 354.4 ± 1.8 | — | 1,848.0 | — |

## PowerSeriesNestedBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_nested` | `size=1024` | 59,330.2 ± 2,011.0 | — | 210,582.7 | — |
| `Modify_nested` | `size=16` | 1,342.4 ± 114.5 | — | 4,768.0 | — |
| `Modify_nested` | `size=256` | 16,608.4 ± 199.5 | — | 53,674.4 | — |
| `Modify_nested` | `size=4` | 605.9 ± 9.2 | — | 2,264.0 | — |
| `Modify_nested` | `size=64` | 4,263.1 ± 40.6 | — | 14,693.8 | — |
| `monocle_nested` | `size=1024` | 232,010.6 ± 2,730.3 | — | 1,118,822.4 | — |
| `monocle_nested` | `size=16` | 2,721.0 ± 50.0 | — | 15,776.1 | — |
| `monocle_nested` | `size=256` | 84,583.5 ± 752.4 | — | 430,206.8 | — |
| `monocle_nested` | `size=4` | 1,075.3 ± 22.1 | — | 5,536.0 | — |
| `monocle_nested` | `size=64` | 9,686.3 ± 212.4 | — | 58,859.7 | — |
| `naive_nested` | `size=1024` | 21,681.6 ± 215.3 | — | 115,071.5 | — |
| `naive_nested` | `size=16` | 379.7 ± 4.6 | — | 2,136.0 | — |
| `naive_nested` | `size=256` | 5,333.4 ± 50.6 | — | 29,019.4 | — |
| `naive_nested` | `size=4` | 134.9 ± 1.9 | — | 792.0 | — |
| `naive_nested` | `size=64` | 1,336.5 ± 13.2 | — | 7,512.2 | — |

## PowerSeriesPrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_sparse` | `size=128` | 1,265.4 ± 10.3 | — | 4,816.1 | — |
| `Modify_sparse` | `size=2048` | 22,236.6 ± 521.9 | — | 104,681.8 | — |
| `Modify_sparse` | `size=32` | 321.9 ± 2.7 | — | 1,360.0 | — |
| `Modify_sparse` | `size=512` | 5,555.9 ± 59.2 | — | 24,785.5 | — |
| `Modify_sparse` | `size=8` | 106.9 ± 1.2 | — | 496.0 | — |
| `monocle_sparse` | `size=128` | 4,511.8 ± 25.6 | — | 27,808.2 | — |
| `monocle_sparse` | `size=2048` | 104,133.4 ± 1,103.5 | — | 523,146.0 | — |
| `monocle_sparse` | `size=32` | 1,197.2 ± 20.5 | — | 7,010.7 | — |
| `monocle_sparse` | `size=512` | 31,905.2 ± 298.5 | — | 166,684.2 | — |
| `monocle_sparse` | `size=8` | 375.2 ± 13.6 | — | 1,952.0 | — |
| `naive_sparse` | `size=128` | 315.2 ± 3.1 | — | 1,568.0 | — |
| `naive_sparse` | `size=2048` | 5,010.5 ± 34.6 | — | 24,612.2 | — |
| `naive_sparse` | `size=32` | 82.7 ± 1.1 | — | 416.0 | — |
| `naive_sparse` | `size=512` | 1,316.7 ± 16.3 | — | 6,176.4 | — |
| `naive_sparse` | `size=8` | 22.8 ± 0.2 | — | 128.0 | — |

## PrismBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `GetOptionAbsent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetOptionPresent` | `-` | 0.8 ± 0.0 | 0.9 ± 0.0 | 0.0 | 0.0 |
| `GetRightAbsent` | `-` | 0.9 ± 0.0 | 1.0 ± 0.0 | 0.0 | 0.0 |
| `GetRightPresent` | `-` | 2.6 ± 0.0 | 2.7 ± 0.0 | 16.0 | 16.0 |
| `ReverseGet` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |
| `RightReverseGet` | `-` | 2.6 ± 0.0 | 2.6 ± 0.0 | 16.0 | 16.0 |

## ReviewBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `ReverseGet_0` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `ReverseGet_3` | `-` | 15.0 ± 0.2 | — | 72.0 | — |
| `ReverseGet_6` | `-` | 26.2 ± 0.2 | — | 120.0 | — |
| `naiveBuild_0` | `-` | 3.5 ± 0.0 | — | 24.0 | — |
| `naiveBuild_3` | `-` | 9.8 ± 0.0 | — | 72.0 | — |
| `naiveBuild_6` | `-` | 16.4 ± 0.2 | — | 120.0 | — |

## SchemesBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Ana` | `-` | 86,457.2 ± 722.6 | — | 458,656.6 | — |
| `Cata` | `-` | 50,978.2 ± 306.3 | — | 99,288.4 | — |
| `DerivedAna` | `-` | 47,697.6 ± 849.6 | — | 262,096.3 | — |
| `DerivedCata` | `-` | 20,518.5 ± 121.2 | — | 0.1 | — |
| `DerivedPara` | `-` | 63,941.1 ± 361.4 | — | 361,408.5 | — |
| `FusedAna` | `-` | 32,188.8 ± 141.9 | — | 163,816.2 | — |
| `FusedCata` | `-` | 15,956.4 ± 198.2 | — | 0.1 | — |
| `FusedHylo` | `-` | 12,228.4 ± 48.1 | — | 0.1 | — |
| `Hylo` | `-` | 82,886.5 ± 548.2 | — | 295,848.6 | — |
| `TypedAna` | `-` | 60,541.1 ± 349.4 | — | 327,656.4 | — |
| `TypedAnaMEval` | `-` | 265,699.4 ± 3,120.2 | — | 820,513.9 | — |
| `TypedAnaMId` | `-` | 190,664.6 ± 2,168.4 | — | 328,785.3 | — |
| `TypedAnaMOption` | `-` | 196,054.9 ± 1,347.7 | — | 328,801.4 | — |
| `TypedApo` | `-` | 86,306.1 ± 663.2 | — | 458,712.6 | — |
| `TypedApoMEval` | `-` | 482,025.3 ± 3,108.2 | — | 2,131,075.5 | — |
| `TypedApoMId` | `-` | 215,806.5 ± 2,837.4 | — | 590,897.5 | — |
| `TypedApoMOption` | `-` | 217,794.6 ± 2,079.6 | — | 590,913.5 | — |
| `TypedCata` | `-` | 48,099.5 ± 531.4 | — | 164,848.3 | — |
| `TypedCataMEval` | `-` | 258,257.0 ± 8,374.6 | — | 625,121.8 | — |
| `TypedCataMId` | `-` | 200,951.0 ± 1,445.3 | — | 165,977.4 | — |
| `TypedCataMOption` | `-` | 203,720.3 ± 1,421.8 | — | 166,009.4 | — |
| `TypedElgot` | `-` | 46,505.0 ± 398.4 | — | 208,512.3 | — |
| `TypedElgotMEval` | `-` | 299,823.8 ± 4,005.9 | — | 919,786.1 | — |
| `TypedElgotMId` | `-` | 206,448.4 ± 6,634.8 | — | 231,497.5 | — |
| `TypedElgotMOption` | `-` | 203,071.9 ± 1,534.9 | — | 231,513.4 | — |
| `TypedFutu` | `-` | 88,625.3 ± 1,712.7 | — | 458,712.6 | — |
| `TypedFutuMEval` | `-` | 284,409.2 ± 2,015.8 | — | 951,570.0 | — |
| `TypedFutuMId` | `-` | 205,521.0 ± 2,893.3 | — | 459,841.4 | — |
| `TypedFutuMOption` | `-` | 204,993.0 ± 1,901.4 | — | 459,857.4 | — |
| `TypedHisto` | `-` | 67,632.6 ± 596.9 | — | 361,432.5 | — |
| `TypedHistoMEval` | `-` | 421,382.4 ± 6,336.5 | — | 2,099,491.0 | — |
| `TypedHistoMId` | `-` | 217,405.6 ± 2,660.8 | — | 460,841.5 | — |
| `TypedHistoMOption` | `-` | 226,521.8 ± 7,415.5 | — | 460,873.6 | — |
| `TypedHylo` | `-` | 32,364.5 ± 207.7 | — | 98,282.8 | — |
| `TypedHyloMEval` | `-` | 338,437.0 ± 8,896.1 | — | 1,083,642.4 | — |
| `TypedHyloMId` | `-` | 228,896.4 ± 4,926.3 | — | 165,977.6 | — |
| `TypedHyloMOption` | `-` | 235,883.2 ± 1,439.0 | — | 165,993.7 | — |
| `TypedMutu` | `-` | 72,853.3 ± 408.6 | — | 362,440.5 | — |
| `TypedPara` | `-` | 66,313.8 ± 638.3 | — | 361,432.5 | — |
| `TypedParaMEval` | `-` | 411,502.4 ± 3,817.6 | — | 2,001,210.9 | — |
| `TypedParaMId` | `-` | 212,176.9 ± 3,161.7 | — | 362,561.5 | — |
| `TypedParaMOption` | `-` | 212,157.4 ± 1,591.7 | — | 362,593.5 | — |
| `TypedZygo` | `-` | 90,775.4 ± 434.3 | — | 526,256.6 | — |
| `drosteAna` | `-` | 56,062.0 ± 432.4 | — | 327,632.4 | — |
| `drosteCata` | `-` | 36,421.7 ± 229.7 | — | 164,824.3 | — |
| `drosteHylo` | `-` | 56,965.0 ± 250.7 | — | 328,640.4 | — |
| `handAna` | `-` | 30,729.2 ± 112.8 | — | 163,816.2 | — |
| `handCata` | `-` | 15,056.9 ± 228.8 | — | 0.1 | — |
| `handHylo` | `-` | 17,094.2 ± 7,652.9 | — | 0.1 | — |

## SchemesTiersBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `anaFused` | `shape=balanced` | 32,594.5 ± 253.7 | — | 163,816.2 | — |
| `anaFused` | `shape=spine` | 217,221.7 ± 1,396.4 | — | 362,561.5 | — |
| `anaFusedValue` | `shape=balanced` | 47,933.0 ± 514.7 | — | 262,096.3 | — |
| `anaFusedValue` | `shape=spine` | 218,033.2 ± 707.7 | — | 391,217.5 | — |
| `anaGeneric` | `shape=balanced` | 57,095.5 ± 658.4 | — | 327,632.4 | — |
| `anaGeneric` | `shape=spine` | 230,777.0 ± 3,972.7 | — | 391,217.6 | — |
| `anaHand` | `shape=balanced` | 31,609.1 ± 228.3 | — | 163,816.2 | — |
| `anaHand` | `shape=spine` | 38,190.4 ± 556.7 | — | 163,856.3 | — |
| `anaHandBasis` | `shape=balanced` | 60,495.5 ± 912.9 | — | 327,656.4 | — |
| `anaHandBasis` | `shape=spine` | 257,860.2 ± 2,856.1 | — | 591,961.8 | — |
| `anaUntyped` | `shape=balanced` | 85,884.2 ± 862.0 | — | 458,656.6 | — |
| `anaUntyped` | `shape=spine` | 134,425.8 ± 1,143.7 | — | 669,984.9 | — |
| `cataFused` | `shape=balanced` | 15,726.4 ± 179.5 | — | 0.1 | — |
| `cataFused` | `shape=spine` | 63,086.9 ± 681.1 | — | 10.1 | — |
| `cataFusedValue` | `shape=balanced` | 20,341.0 ± 141.4 | — | 0.1 | — |
| `cataFusedValue` | `shape=spine` | 79,064.0 ± 2,436.5 | — | 8,202.4 | — |
| `cataGeneric` | `shape=balanced` | 37,724.7 ± 268.9 | — | 164,824.3 | — |
| `cataGeneric` | `shape=spine` | 139,589.5 ± 24,587.7 | — | 227,377.0 | — |
| `cataHand` | `shape=balanced` | 15,161.5 ± 236.6 | — | 0.1 | — |
| `cataHand` | `shape=spine` | 23,798.7 ± 113.7 | — | 0.2 | — |
| `cataHandBasis` | `shape=balanced` | 47,296.5 ± 196.3 | — | 164,848.3 | — |
| `cataHandBasis` | `shape=spine` | 195,579.8 ± 33,630.4 | — | 389,881.4 | — |
| `cataUntyped` | `shape=balanced` | 50,509.3 ± 397.2 | — | 99,288.4 | — |
| `cataUntyped` | `shape=spine` | 108,996.0 ± 3,142.8 | — | 293,056.8 | — |
| `hyloFused` | `shape=balanced` | 15,268.2 ± 1,207.0 | — | 1.1 | — |
| `hyloFused` | `shape=spine` | 139,228.7 ± 30,907.0 | — | 198,713.8 | — |
| `hyloFusedValue` | `shape=balanced` | 35,453.9 ± 352.6 | — | 98,284.0 | — |
| `hyloFusedValue` | `shape=spine` | 153,457.0 ± 31,630.1 | — | 227,361.1 | — |
| `hyloGeneric` | `shape=balanced` | 54,585.9 ± 1,056.5 | — | 263,128.4 | — |
| `hyloGeneric` | `shape=spine` | 223,260.1 ± 26,957.4 | — | 389,177.6 | — |
| `hyloHand` | `shape=balanced` | 13,060.4 ± 137.8 | — | 0.1 | — |
| `hyloHand` | `shape=spine` | 19,430.6 ± 243.6 | — | 0.1 | — |
| `hyloUntyped` | `shape=balanced` | 84,747.5 ± 1,171.9 | — | 295,848.6 | — |
| `hyloUntyped` | `shape=spine` | 154,757.5 ± 1,112.8 | — | 741,729.1 | — |

## SetterBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `Modify_0` | `-` | 3.5 ± 0.0 | 3.4 ± 0.0 | 24.0 | 24.0 |
| `Modify_3` | `-` | 12.1 ± 0.0 | 28.4 ± 0.1 | 72.0 | 168.0 |
| `Modify_6` | `-` | 22.1 ± 0.1 | 54.9 ± 0.5 | 120.0 | 288.0 |
| `Modify_orderId` | `-` | 5.3 ± 0.0 | 5.2 ± 0.0 | 40.0 | 40.0 |

## TraversalBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `FoldNested` | `size=512` | 5,211.9 ± 77.5 | — | 20,200.8 | — |
| `FoldNested` | `size=64` | 603.9 ± 4.3 | — | 2,680.0 | — |
| `FoldNested` | `size=8` | 54.2 ± 0.2 | — | 328.0 | — |
| `FoldPrices` | `size=512` | 2,231.2 ± 36.7 | 30,623.2 ± 149.1 | 12,312.4 | 162,564.9 |
| `FoldPrices` | `size=64` | 218.1 ± 2.0 | 2,494.5 ± 16.3 | 1,560.0 | 15,408.1 |
| `FoldPrices` | `size=8` | 29.4 ± 0.2 | 390.6 ± 5.2 | 216.0 | 2,000.0 |
| `Modify` | `size=512` | 8,022.5 ± 62.4 | 33,432.0 ± 260.6 | 36,897.3 | 176,890.6 |
| `Modify` | `size=64` | 907.5 ± 8.1 | 2,275.4 ± 22.7 | 4,640.0 | 14,408.1 |
| `Modify` | `size=8` | 107.4 ± 1.6 | 346.8 ± 3.1 | 608.0 | 1,896.0 |

## ZioDiBench

| Benchmark | params | eo ns/op | monocle ns/op | eo B/op | monocle B/op |
|---|---|---:|---:|---:|---:|
| `DrillGet` | `-` | 9.0 ± 0.0 | — | 0.0 | — |
| `DrillModify` | `-` | 100.6 ± 0.6 | — | 472.0 | — |
| `ServiceGet` | `-` | 4.9 ± 0.0 | — | 0.0 | — |
| `ServiceReplace` | `-` | 85.0 ± 0.4 | — | 400.0 | — |
| `handDrillGet` | `-` | 17.4 ± 0.1 | — | 120.0 | — |
| `handDrillModify` | `-` | 105.6 ± 0.7 | — | 592.0 | — |
| `handServiceGet` | `-` | 17.2 ± 0.1 | — | 120.0 | — |
| `handServiceReplace` | `-` | 96.1 ± 0.6 | — | 520.0 | — |

