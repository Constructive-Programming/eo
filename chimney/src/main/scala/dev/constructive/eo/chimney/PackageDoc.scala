package dev.constructive.eo

/** [[https://chimney.readthedocs.io chimney]] integration, in both directions. chimney → eo: the
  * [[dev.constructive.eo.chimney.Chimney]] constructors (`getter`, `iso`, `prism`, `resultFold`,
  * `patching`) and the matching `.toGetter` / `.toIso` / `.toPrism` / `.toResultFold` / `.toModify`
  * extensions turn chimney transformers, isos, codecs and patchers into eo optics. eo → chimney:
  * the `.patch`, `.transformFocus`, `.transformFocusPartial`, `.transformImage` and
  * `.transformImagePartial` extensions on any optic convert values at its focus or its write side.
  */
package object chimney
