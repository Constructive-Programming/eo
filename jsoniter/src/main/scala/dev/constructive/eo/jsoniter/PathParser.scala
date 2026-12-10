package dev.constructive.eo.jsoniter

import scala.annotation.tailrec

/** Parser for the JSONPath subset we accept in [[JsoniterPrism]] / [[JsoniterTraversal]]. Grammar:
  *
  * {{{
  *   path  := '$' (step)*
  *   step  := '.' ident | '[' int ']' | '[*]'
  *   ident := [A-Za-z_][A-Za-z_0-9]*
  *   int   := [0-9]+
  * }}}
  *
  * `[*]` is the wildcard step — only meaningful inside a multi-focus [[JsoniterTraversal]];
  * [[JsoniterPrism]] rejects paths containing it at construction. Filters / recursive descent are
  * still out of scope.
  *
  * @group Parser
  */
object PathParser:

  /** Parse a path string into the step list, or return a human-readable error.
    *
    * @group Parser
    */
  def parse(input: String): Either[String, List[PathStep]] =
    if input.isEmpty then Left("empty path")
    else if input.charAt(0) != '$' then
      Left(s"path must start with '$$' (got '${input.charAt(0)}')")
    else parseSteps(input, 1, Nil)

  private def parseSteps(
      s: String,
      pos: Int,
      acc: List[PathStep],
  ): Either[String, List[PathStep]] =
    if pos >= s.length then Right(acc.reverse)
    else
      s.charAt(pos) match
        case '.' => parseField(s, pos + 1, acc)
        case '[' => parseIndex(s, pos + 1, acc)
        case c   => Left(s"unexpected '$c' at position $pos (expected '.' or '[')")

  private def parseField(
      s: String,
      pos: Int,
      acc: List[PathStep],
  ): Either[String, List[PathStep]] =
    if pos >= s.length || !isIdentStart(s.charAt(pos)) then
      Left(s"expected identifier at position $pos")
    else
      @tailrec def scanEnd(end: Int): Int =
        if end < s.length && isIdentPart(s.charAt(end)) then scanEnd(end + 1)
        else end
      val end = scanEnd(pos + 1)
      val name = s.substring(pos, end)
      parseSteps(s, end, PathStep.Field(name) :: acc)

  private def parseIndex(
      s: String,
      pos: Int,
      acc: List[PathStep],
  ): Either[String, List[PathStep]] =
    if pos < s.length && s.charAt(pos) == '*' then
      if pos + 1 >= s.length || s.charAt(pos + 1) != ']' then
        Left(s"expected ']' after '*' at position ${pos + 1}")
      else parseSteps(s, pos + 2, PathStep.Wildcard :: acc)
    else
      @tailrec def scanEnd(end: Int): Int =
        if end < s.length && s.charAt(end).isDigit then scanEnd(end + 1)
        else end
      val end = scanEnd(pos)
      if end == pos then Left(s"expected integer or '*' at position $pos")
      else if end >= s.length || s.charAt(end) != ']' then Left(s"expected ']' at position $end")
      else
        s.substring(pos, end).toIntOption match
          case Some(i) => parseSteps(s, end + 1, PathStep.Index(i) :: acc)
          case None    => Left(s"index out of range at position $pos")

  private inline def isIdentStart(c: Char): Boolean =
    (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || c == '_'

  private inline def isIdentPart(c: Char): Boolean =
    isIdentStart(c) || (c >= '0' && c <= '9')
