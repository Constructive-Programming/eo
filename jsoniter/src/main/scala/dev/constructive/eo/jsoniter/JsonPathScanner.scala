package dev.constructive.eo.jsoniter

import scala.annotation.tailrec

// This scanner is the project's one sanctioned `return` exception (see `.scalafix.conf`
// `noReturns`). Each method is a hot bytecode-level scan whose guard checks read far better as
// flat early `return`s than as the deep if/else pyramids a return-free rewrite forces. The loops
// are `@tailrec` (the project bans `while`); the early `return`s are the non-recursive miss / hit
// exits, and the sole recursive self-call in each stays in tail position.
// scalafix:off DisableSyntax.return

/** Hand-rolled JSON byte scanner. Resolves a [[PathStep]] list against a JSON document in an
  * `Array[Byte]` — the whole array, or a range `[from, until)` of it — and returns the byte span
  * `[start, end)` of the resolved value, or a negative start if the path doesn't match. Every
  * helper threads the range's `until` as its bound, so a ranged scan never reads past it.
  *
  * '''Why a scan missed.''' With `detail = false` a miss is the shared [[Miss]] sentinel: no
  * allocation, no reason. With `detail = true` a miss is `Span(-code, step)`: `code` is [[Absent]]
  * (a field or index that is not there), [[WrongShape]] (a field step on a non-object, an index or
  * wildcard step on a non-array) or [[Malformed]] (bytes that are not JSON where the scan had to
  * read), and `step` is the index in the path of the step the scan stopped at (`path.length` for
  * the focused value itself). A hit is the same `Span(start, end)` either way and costs the same:
  * the flag is read only on a miss.
  *
  * Why hand-rolled rather than reusing `jsoniter-scala-core`'s `JsonReader`: the scanner only needs
  * to skip-with-backtracking, not decode. Embedding `JsonReader` would force us to thread its mark
  * / rollback state through every call site, and its API doesn't expose byte offsets directly.
  * 100-ish LoC of dispatch is cheaper than the impedance mismatch.
  *
  * The scanner is permissive about whitespace (skips it everywhere) and strict about structure
  * (unbalanced quotes / brackets short-circuit to "miss"). It does NOT validate the document; an
  * invalid JSON whose path step happens to resolve will return a span — decoding is the layer that
  * surfaces validity failures.
  *
  * @group Scanner
  */
object JsonPathScanner:

  /** Result of a scan: `start >= 0` means hit; a negative `start` is a miss — the [[Miss]]
    * sentinel, or `Span(-code, step)` from a `detail` scan. Avoids `Option` allocation on the hot
    * path.
    *
    * @group Scanner
    */
  final case class Span(start: Int, end: Int):

    /** True when the scan resolved — `start >= 0`. */
    inline def isHit: Boolean = start >= 0

    /** A detailed miss's reason: [[Absent]], [[WrongShape]] or [[Malformed]]. */
    inline def code: Int = -start

    /** A detailed miss's step: the index in the path of the step the scan stopped at. */
    inline def step: Int = end

  /** The single sentinel "miss" Span, for scans that don't ask why. */
  val Miss: Span = Span(-1, -1)

  /** Miss code: a field or array index that is not there. */
  inline val Absent = 1

  /** Miss code: a field step on a value that is not an object, or an index / wildcard step on one
    * that is not an array.
    */
  inline val WrongShape = 2

  /** Miss code: bytes that are not JSON where the scan had to read. */
  inline val Malformed = 3

  // What `findFieldValue` / `findArrayElement` return when they find no position: a miss code,
  // negated.
  private inline val NotFound = -Absent
  private inline val Broken = -Malformed

  /** Resolve `path` against `bytes`. Returns the byte span of the focused value (start, end), or a
    * miss if any step fails to match. Rejects [[PathStep.Wildcard]] — wildcards produce 0-or-many
    * results and don't fit a single-Span return; route them through [[findAll]]. The whole-array
    * case of the ranged overload below.
    *
    * @group Scanner
    */
  def find(bytes: Array[Byte], path: List[PathStep], detail: Boolean = false): Span =
    find(bytes, 0, bytes.length, path, detail)

  /** Resolve `path` against the document in `bytes[from, until)`, reading nothing outside that
    * range: a value that runs past `until` is malformed, exactly as one that runs past the end of
    * an array of its own. Spans are absolute positions in `bytes`. The caller guarantees
    * `0 <= from <= until <= bytes.length` ([[JsonSlice]] checks it once, at construction). `detail`
    * picks what a miss is: the [[Miss]] sentinel, or `Span(-code, step)`.
    *
    * @group Scanner
    */
  def find(bytes: Array[Byte], from: Int, until: Int, path: List[PathStep], detail: Boolean): Span =
    val found = scan(bytes, from, until, path)
    // The one `Span` a scan builds, here rather than in the walk: `find` is small enough to inline
    // into its caller, so a hit's span is scalar-replaced there.
    if found >= 0 || detail then Span(packedStart(found), packedEnd(found)) else Miss

  /** The ranged [[find]] with `detail = false`: a miss is the [[Miss]] sentinel.
    *
    * @group Scanner
    */
  def find(bytes: Array[Byte], from: Int, until: Int, path: List[PathStep]): Span =
    find(bytes, from, until, path, false)

  /** [[find]]'s result before it becomes a `Span`, so nothing is allocated, hit or miss: a hit is
    * non-negative, `start` in the high half ([[packedStart]]) and `end` in the low one
    * ([[packedEnd]]); a miss is negative, its `-code` in the high half and its `step` in the low.
    */
  private[jsoniter] def scan(
      bytes: Array[Byte],
      from: Int,
      until: Int,
      path: List[PathStep]
  ): Long =
    val start0 = skipWs(bytes, until, from)
    if start0 >= until then packMiss(Malformed, 0) else walk(bytes, until, start0, path, 0)

  /** The high half of a [[scan]] result: a hit's `start`, a miss's `-code`. */
  private[jsoniter] inline def packedStart(found: Long): Int = (found >> 32).toInt

  /** The low half of a [[scan]] result: a hit's `end`, a miss's `step`. */
  private[jsoniter] inline def packedEnd(found: Long): Int = found.toInt

  /** Resolve `path` against `bytes`, returning every span that matches. Wildcard steps fan out
    * across array elements; a path with no wildcards returns 0 or 1 spans. Spans are returned in
    * document order. On any structural mismatch (wrong context for a step, malformed JSON), the
    * sub-tree is skipped: with `detail = false` the caller sees fewer spans, with `detail = true` a
    * miss `Span(-code, step)` stands in its place, in document order. The whole-array case of the
    * ranged overload below.
    *
    * @group Scanner
    */
  def findAll(bytes: Array[Byte], path: List[PathStep], detail: Boolean = false): List[Span] =
    findAll(bytes, 0, bytes.length, path, detail)

  /** The ranged [[findAll]] with `detail = false`: a sub-tree that does not match adds no span.
    *
    * @group Scanner
    */
  def findAll(bytes: Array[Byte], from: Int, until: Int, path: List[PathStep]): List[Span] =
    findAll(bytes, from, until, path, false)

  /** [[findAll]] over the document in `bytes[from, until)`, reading nothing outside that range.
    * Spans are absolute positions in `bytes`; same precondition on the range as the ranged
    * [[find]].
    *
    * @group Scanner
    */
  def findAll(
      bytes: Array[Byte],
      from: Int,
      until: Int,
      path: List[PathStep],
      detail: Boolean,
  ): List[Span] =
    val start0 = skipWs(bytes, until, from)
    if start0 >= until then if detail then List(Span(-Malformed, 0)) else Nil
    else
      val buf = scala.collection.mutable.ListBuffer.empty[Span]
      walkAll(bytes, until, start0, path, 0, detail, buf)
      buf.toList

  // ----- misses ----------------------------------------------------------

  /** A walk's result, packed in a `Long` so the walk allocates nothing: a hit is `(start, end)`, a
    * miss `(-code, step)` — negative, as its high half is.
    */
  private inline def packHit(start: Int, end: Int): Long =
    (start.toLong << 32) | (end & 0xffffffffL)

  private inline def packMiss(code: Int, step: Int): Long = (-code.toLong << 32) | step

  /** Why the value at `pos` is not the object / array a step needs: it is another JSON value, or
    * not JSON at all.
    */
  private inline def shapeMiss(bytes: Array[Byte], until: Int, pos: Int): Int =
    peek(bytes, until, pos) match
      case '{' | '[' | '"' | 't' | 'f' | 'n' | '-' => WrongShape
      case c if c >= '0' && c <= '9'               => WrongShape
      case _                                       => Malformed

  // ----- recursive walker ----------------------------------------------

  /** Resolve `path` — the steps from index `at` on — at `pos`, packed as [[packHit]] /
    * [[packMiss]].
    */
  @tailrec private def walk(
      bytes: Array[Byte],
      until: Int,
      pos: Int,
      path: List[PathStep],
      at: Int,
  ): Long =
    path match
      case Nil =>
        // No steps left — current position is the focus. Skip the value to find its end.
        val end = skipValue(bytes, until, pos)
        if end < 0 then packMiss(Malformed, at) else packHit(pos, end)

      case step :: rest =>
        val vp = enter(bytes, until, pos, step)
        if vp < 0 then packMiss(-vp, at) else walk(bytes, until, vp, rest, at + 1)

  // `enter` and `shapeMiss` are inline so `walk` stays above C2's FreqInlineSize (325 bytecode
  // bytes) and is never inlined into `find`: inlined, it made every prism scan too big to inline
  // into its caller, and a lenient miss's `Affine.Miss` escaped (+16 B).
  /** Take one non-wildcard `step` from the value at `pos`: the position of the value it leads to,
    * or a miss code, negated. A [[PathStep.Wildcard]] is multi-focus: a single-span walk can't take
    * it (route it via [[findAll]]), and [[walkAll]] fans out before getting here.
    */
  private inline def enter(bytes: Array[Byte], until: Int, pos: Int, step: PathStep): Int =
    step match
      case PathStep.Field(name) =>
        if peek(bytes, until, pos) == '{' then findFieldValue(bytes, until, pos + 1, name)
        else -shapeMiss(bytes, until, pos)
      case PathStep.Index(i) =>
        if peek(bytes, until, pos) == '[' then findArrayElement(bytes, until, pos + 1, i)
        else -shapeMiss(bytes, until, pos)
      case PathStep.Wildcard => -WrongShape

  private def walkAll(
      bytes: Array[Byte],
      until: Int,
      pos: Int,
      path: List[PathStep],
      step: Int,
      detail: Boolean,
      buf: Spans,
  ): Unit =
    path match
      case Nil =>
        val end = skipValue(bytes, until, pos)
        if end >= 0 then buf += Span(pos, end)
        else if detail then buf += Span(-Malformed, step)
        ()

      case PathStep.Wildcard :: rest =>
        // Walk every element and apply `rest` to each; an empty array (`[]`) produces no spans.
        if peek(bytes, until, pos) == '[' then
          val first = skipWs(bytes, until, pos + 1)
          if first >= until || bytes(first) != ']' then
            walkAllArrayElementsLoop(bytes, until, first, rest, step, detail, buf)
        else if detail then buf += Span(-shapeMiss(bytes, until, pos), step)

      case next :: rest =>
        val vp = enter(bytes, until, pos, next)
        if vp >= 0 then walkAll(bytes, until, vp, rest, step + 1, detail, buf)
        else if detail then buf += Span(vp, step)

  private type Spans = scala.collection.mutable.ListBuffer[Span]

  /** [[walkAll]]'s loop over a wildcard's array elements: apply `rest` to the element at `pos`,
    * then advance past the following comma to the next element. It stops at `]`; anything else ends
    * a malformed array, which a `detail` scan reports at the wildcard's `step`.
    */
  @tailrec private def walkAllArrayElementsLoop(
      bytes: Array[Byte],
      until: Int,
      pos: Int,
      rest: List[PathStep],
      step: Int,
      detail: Boolean,
      buf: Spans,
  ): Unit =
    if pos >= until then
      if detail then buf += Span(-Malformed, step)
      return
    val before = buf.length
    walkAll(bytes, until, pos, rest, step + 1, detail, buf)
    val p1 = skipValue(bytes, until, pos)
    val p2 = if p1 < 0 then until else skipWs(bytes, until, p1)
    if p2 < until && bytes(p2) == ',' then
      walkAllArrayElementsLoop(bytes, until, skipWs(bytes, until, p2 + 1), rest, step, detail, buf)
    else if detail && (p2 >= until || bytes(p2) != ']') then
      // An element that does not skip, whose own walk already reported a miss, is reported once.
      if p1 >= 0 || buf.length == before || buf.last.isHit then buf += Span(-Malformed, step)

  // ----- object field lookup -------------------------------------------

  /** From a position just past `{`, scan key/value pairs looking for `target`. Returns the position
    * of the value, [[NotFound]] (`-1`) when the object has no such key, or [[Broken]] when it is
    * malformed.
    */
  private def findFieldValue(bytes: Array[Byte], until: Int, pos0: Int, target: String): Int =
    val start = skipWs(bytes, until, pos0)
    if start < until && bytes(start) == '}' then -1
    else findFieldValueLoop(bytes, until, start, target)

  /** Loop body of [[findFieldValue]]: at each key/value pair, return the value position on a key
    * match, else skip the value and advance past the following comma (stopping at `}` or end).
    */
  @tailrec private def findFieldValueLoop(
      bytes: Array[Byte],
      until: Int,
      pos: Int,
      target: String
  ): Int =
    if pos >= until then return Broken
    val kpos = skipWs(bytes, until, pos) // key
    if kpos >= until || bytes(kpos) != '"' then return Broken
    val keyEnd = skipString(bytes, until, kpos)
    if keyEnd < 0 then return Broken
    val matches = stringEqualsAscii(bytes, until, kpos + 1, keyEnd - 1, target)
    val cpos = skipWs(bytes, until, keyEnd) // ':'
    if cpos >= until || bytes(cpos) != ':' then return Broken
    val vpos = skipWs(bytes, until, cpos + 1)
    if matches then return vpos
    val ap = skipValue(bytes, until, vpos) // skip value, then comma / close
    if ap < 0 then return Broken
    val bp = skipWs(bytes, until, ap)
    if bp >= until then return Broken
    bytes(bp) match
      case ',' => findFieldValueLoop(bytes, until, skipWs(bytes, until, bp + 1), target)
      case '}' => NotFound
      case _   => Broken

  /** Compare a JSON-encoded string slice (without surrounding quotes — `[from, to)` covers the
    * inner bytes) against an ASCII target. Returns true on byte-for-byte match.
    *
    * Permissive: doesn't decode JSON-string escapes, only matches when the encoded form is
    * literally the target. Field names with escapes will not match by ASCII compare — acceptable
    * for v1 since real-world JSON keys are overwhelmingly plain ASCII.
    */
  private def stringEqualsAscii(
      bytes: Array[Byte],
      until: Int,
      from: Int,
      to: Int,
      target: String,
  ): Boolean =
    to - from == target.length && matches(bytes, until, from, target)

  // ----- array element lookup ------------------------------------------

  /** From a position just past `[`, skip `targetIdx` elements and return the position of the
    * target: [[NotFound]] (`-1`) when the array is shorter, [[Broken]] when it is malformed.
    */
  private def findArrayElement(bytes: Array[Byte], until: Int, pos0: Int, targetIdx: Int): Int =
    val start = skipWs(bytes, until, pos0)
    if start < until && bytes(start) == ']' then -1
    else findArrayElementLoop(bytes, until, start, 0, targetIdx)

  /** Loop body of [[findArrayElement]]: return `pos` when `idx` reaches `targetIdx`, else skip the
    * element and advance past the following comma (stopping at `]` or end-of-input).
    */
  @tailrec private def findArrayElementLoop(
      bytes: Array[Byte],
      until: Int,
      pos: Int,
      idx: Int,
      targetIdx: Int,
  ): Int =
    if pos >= until then return Broken
    if idx == targetIdx then return pos
    val p1 = skipValue(bytes, until, pos)
    if p1 < 0 then return Broken
    val p2 = skipWs(bytes, until, p1)
    if p2 >= until then return Broken
    bytes(p2) match
      case ',' =>
        findArrayElementLoop(bytes, until, skipWs(bytes, until, p2 + 1), idx + 1, targetIdx)
      case ']' => NotFound
      case _   => Broken

  // ----- value-skip dispatch -------------------------------------------

  /** Skip the JSON value at `pos`; return the position just past it, or -1 on malformed input. */
  private def skipValue(bytes: Array[Byte], until: Int, pos: Int): Int =
    val p = skipWs(bytes, until, pos)
    if p >= until then -1
    else
      bytes(p) match
        case '{'                                     => skipObject(bytes, until, p + 1)
        case '['                                     => skipArray(bytes, until, p + 1)
        case '"'                                     => skipString(bytes, until, p)
        case 't' | 'f' | 'n'                         => skipLiteral(bytes, until, p)
        case c if c == '-' || (c >= '0' && c <= '9') => skipNumber(bytes, until, p)
        case _                                       => -1

  private def skipObject(bytes: Array[Byte], until: Int, pos0: Int): Int =
    val start = skipWs(bytes, until, pos0)
    if start < until && bytes(start) == '}' then start + 1
    else skipObjectLoop(bytes, until, start)

  /** Loop body of [[skipObject]]: skip each `"key": value` pair, advancing past commas; return the
    * position just past the closing `}`, or -1 on malformed input.
    */
  @tailrec private def skipObjectLoop(bytes: Array[Byte], until: Int, pos: Int): Int =
    if pos >= until then return -1
    val kpos = skipWs(bytes, until, pos)
    if kpos >= until || bytes(kpos) != '"' then return -1
    val keyEnd = skipString(bytes, until, kpos)
    if keyEnd < 0 then return -1
    val cpos = skipWs(bytes, until, keyEnd)
    if cpos >= until || bytes(cpos) != ':' then return -1
    val vpos = skipValue(bytes, until, cpos + 1)
    if vpos < 0 then return -1
    val np = skipWs(bytes, until, vpos)
    if np >= until then return -1
    bytes(np) match
      case ',' => skipObjectLoop(bytes, until, np + 1)
      case '}' => np + 1
      case _   => -1

  private def skipArray(bytes: Array[Byte], until: Int, pos0: Int): Int =
    @tailrec def loop(pos: Int): Int =
      if pos < until then
        val p1 = skipValue(bytes, until, pos)
        if p1 < 0 then -1
        else
          val p2 = skipWs(bytes, until, p1)
          if p2 >= until then -1
          else
            bytes(p2) match
              case ',' => loop(p2 + 1)
              case ']' => p2 + 1
              case _   => -1
      else -1
    val start = skipWs(bytes, until, pos0)
    if start < until && bytes(start) == ']' then start + 1
    else loop(start)

  /** Skip a JSON string starting at `pos` (pointing at the opening `"`). Returns the position just
    * past the closing quote. Handles `\"`, `\\`, `\/`, `\b`, `\f`, `\n`, `\r`, `\t`, `\uXXXX`.
    * Returns -1 on unterminated string.
    */
  private def skipString(bytes: Array[Byte], until: Int, pos: Int): Int =
    @tailrec def loop(i: Int): Int =
      if i < until then
        bytes(i) match
          case '"'  => i + 1
          case '\\' =>
            loop(
              i + 2
            ) // any escape is one extra byte; \uXXXX consumes 5 but the trailing 4 are scanned through naturally
          case _ => loop(i + 1)
      else -1
    loop(pos + 1)

  /** Skip `true` / `false` / `null`. Returns -1 if the literal isn't a recognised one. */
  private def skipLiteral(bytes: Array[Byte], until: Int, pos: Int): Int =
    bytes(pos) match
      case 't' if matches(bytes, until, pos, "true")  => pos + 4
      case 'f' if matches(bytes, until, pos, "false") => pos + 5
      case 'n' if matches(bytes, until, pos, "null")  => pos + 4
      case _                                          => -1

  /** Skip a number — sign, digits, fraction, exponent. Returns the position just past the last
    * numeric char.
    */
  private def skipNumber(bytes: Array[Byte], until: Int, pos: Int): Int =
    val afterSign = if bytes(pos) == '-' then pos + 1 else pos
    val afterInt = skipDigits(bytes, until, afterSign)
    val afterFrac =
      if afterInt < until && bytes(afterInt) == '.' then skipDigits(bytes, until, afterInt + 1)
      else afterInt
    if afterFrac < until && (bytes(afterFrac) == 'e' || bytes(afterFrac) == 'E') then
      val afterE = afterFrac + 1
      val afterExpSign =
        if afterE < until && (bytes(afterE) == '+' || bytes(afterE) == '-') then afterE + 1
        else afterE
      skipDigits(bytes, until, afterExpSign)
    else afterFrac

  /** Skip a run of ASCII digits from `i`; return the first non-digit position (or `i` if none). */
  @tailrec private def skipDigits(bytes: Array[Byte], until: Int, i: Int): Int =
    if i < until && bytes(i) >= '0' && bytes(i) <= '9' then skipDigits(bytes, until, i + 1)
    else i

  // ----- byte-level helpers --------------------------------------------

  private def skipWs(bytes: Array[Byte], until: Int, pos: Int): Int =
    @tailrec def loop(i: Int): Int =
      if i < until && (bytes(i) match
          case ' ' | '\t' | '\n' | '\r' => true
          case _                        => false)
      then loop(i + 1)
      else i
    loop(pos)

  private def peek(bytes: Array[Byte], until: Int, pos: Int): Byte =
    if pos >= until then 0 else bytes(pos)

  private def matches(bytes: Array[Byte], until: Int, pos: Int, target: String): Boolean =
    if pos + target.length > until then false
    else
      @tailrec def loop(i: Int): Boolean =
        if i < target.length then
          if bytes(pos + i) != target.charAt(i).toByte then false
          else loop(i + 1)
        else true
      loop(0)
