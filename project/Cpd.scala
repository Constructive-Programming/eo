import sbt._
import sbt.Keys._

import scala.sys.process.Process
import scala.xml.XML

/** Copy-paste detection (PMD CPD) as a build gate.
  *
  * The codebase carries ~1300 pre-existing duplications at the 25-token threshold (fused-overload
  * families, law-suite scaffolding, JMH headers), so the gate is a ratchet on the CHANGE, not on
  * the tree: `cpdCheck` fails on any duplication that overlaps a line changed since the merge base
  * with [[cpdBase]] (committed, staged, unstaged and untracked `.scala` files alike). On `main`
  * itself the merge base is `HEAD`, so nothing is changed and the check passes.
  *
  * A duplication is not gated when ANY one of its occurrences (CPD's token runs are identical, but
  * their line layout can differ) is one of:
  *   - a single code line (a long type);
  *   - two code lines, one of them a `def` / `given` signature: a restated signature plus one body
  *     line, as an override or a capability given must repeat what it implements;
  *   - one `def` / `given` signature split over several lines, up to its `=` at most: the same
  *     restatement, with none of the body in it;
  *   - only skeleton lines: closing brackets, one-line named arguments (`name = value`), call
  *     openings (`Optional.fused(`, `new T(`), and `def` / `given` signatures whose same-line body
  *     is empty or itself one of those. That is an overload family's shape, whose kernels differ. A
  *     signature with logic after its `=` is not skeleton, nor is any other statement;
  *   - wholly inside one of the effectful scheme definitions (`cataM` … `apoM` in `Schemes.scala`):
  *     their evidence bundles restate the same signature around different algebra/coalgebra bodies,
  *     so the repetition is the API, not copied logic.
  * Blank and comment lines are not counted. Anything else that touches a changed line is gated.
  *
  * PMD's `CPD-OFF` / `CPD-ON` suppression comments are banned: `cpdCheck` fails if any Scala source
  * outside `project/` carries one. Extract the shared code instead.
  *
  * PMD runs in a forked JVM from its own dependency configuration, so its Scala 2.13 / scalameta
  * stack never meets the sbt meta-build's classpath.
  */
object Cpd {

  val CpdTool = config("cpd-tool").hide

  val cpdMinimumTokens = settingKey[Int]("Smallest duplication, in tokens, CPD reports.")

  val cpdBase = settingKey[String](
    "Git ref the change is measured against (env CPD_BASE, default origin/main)."
  )

  val cpdCheck = taskKey[Unit](
    "Fail if CPD finds a duplication overlapping lines changed since the merge base with cpdBase."
  )

  private val pmdVersion = "7.27.0"

  private val Suppression = "CPD-(OFF|ON)".r

  private val CallHead = """(new\s+)?[\w.]+(\[[^\]]*\])?\(""".r
  private val NamedArgument = """[a-z]\w*\s*=(?!=)\s*\S.*""".r
  private val Closer = """[)\]]+,?""".r

  /** A line that opens a method or given: modifiers, then `def` / `given`. */
  private val Signature =
    """^\s*((override|inline|final|transparent|abstract|private(\[\w+\])?|protected(\[\w+\])?)\s+)*(def|given)\b""".r

  /** The effectful scheme family's definitions. */
  private val EffectfulScheme =
    """^\s*def (cataM|paraM|histoM|hyloM|elgotM|anaM|futuM|apoM)\b""".r

  /** The next `def` / `given` after a scheme definition, marking where its body ends. */
  private val NextDefinition =
    """^\s*((override|inline|final|transparent|abstract|private(\[\w+\])?|protected(\[\w+\])?)\s+)*(def|given)\b""".r

  /** Brackets and separators left over from the statement before a run. */
  private val LeadingClosers = """^[)\]},\s]+""".r

  /** Lines and columns are 1-based; `end` is the last token's line, `endColumn` the column after
    * it.
    */
  final case class Occurrence(path: String, begin: Int, end: Int, column: Int, endColumn: Int)
  final case class Duplication(tokens: Int, occurrences: Seq[Occurrence])

  def settings: Seq[Setting[_]] = Seq(
    ivyConfigurations += CpdTool,
    libraryDependencies ++= Seq(
      "net.sourceforge.pmd" % "pmd-cli" % pmdVersion % CpdTool,
      "net.sourceforge.pmd" % "pmd-scala_2.13" % pmdVersion % CpdTool,
    ),
    cpdMinimumTokens := 25,
    cpdBase := sys.env.getOrElse("CPD_BASE", "origin/main"),
    cpdCheck := {
      val log = streams.value.log
      val root = (ThisBuild / baseDirectory).value
      val min = cpdMinimumTokens.value
      val baseRef = cpdBase.value
      val toolCp = Classpaths.managedJars(CpdTool, classpathTypes.value, update.value).map(_.data)
      val out = target.value / "cpd"
      IO.createDirectory(out)

      val fenced =
        git(root, "ls-files", "--cached", "--others", "--exclude-standard", "--", "*.scala")
          .filterNot(_.startsWith("project/"))
          .filter(f => (root / f).exists)
          .flatMap { f =>
            IO.readLines(root / f).zipWithIndex.collect {
              case (line, i) if Suppression.findFirstIn(line).isDefined => s"$f:${i + 1}"
            }
          }
      if (fenced.nonEmpty) {
        fenced.foreach(at => log.error(s"CPD suppression comment: $at"))
        sys.error(
          s"cpdCheck: ${fenced.size} CPD-OFF / CPD-ON comment(s). Suppression is not allowed: " +
            "extract the shared code instead."
        )
      }

      val sources = scalaSources(root)
      val fileList = out / "files.txt"
      IO.writeLines(fileList, sources.map(f => (root / f).getAbsolutePath))
      val report = out / "cpd.xml"
      val args = Seq(
        "-cp",
        toolCp.mkString(java.io.File.pathSeparator),
        "net.sourceforge.pmd.cli.PmdCli",
        "cpd",
        "--language",
        "scala",
        "--minimum-tokens",
        min.toString,
        "--format",
        "xml",
        "--no-fail-on-violation",
        "--file-list",
        fileList.getAbsolutePath,
        "--report-file",
        report.getAbsolutePath,
      )
      val exit = Fork.java(ForkOptions().withJavaHome(javaHome.value), args)
      if (exit != 0) sys.error(s"CPD exited with $exit")

      val dups = parse(report, root)
      val base = git(root, "merge-base", "HEAD", baseRef)
        .headOption
        .getOrElse(
          sys.error(
            s"cpdCheck: no merge base between HEAD and '$baseRef' (fetch it, or set CPD_BASE)"
          )
        )
      val changed = changedLines(root, base)
      // The exemptions, as the header states them: an occurrence that is a single code line, a
      // signature plus one body line, or only skeleton.
      val source = scala.collection.mutable.Map.empty[String, Vector[String]]
      def codeLines(o: Occurrence): Vector[String] =
        source
          .getOrElseUpdate(o.path, IO.readLines(root / o.path).toVector)
          .slice(o.begin - 1, o.end)
          .filter(l => l.trim.nonEmpty && !isCommentLine(l))
      def signatureSized(o: Occurrence): Boolean = {
        val code = codeLines(o)
        code.size <= 1 || (code.size == 2 && code.exists(l => Signature.findFirstIn(l).isDefined))
      }
      // One signature over several lines, cut to the tokens CPD matched: nothing after its `=`, and
      // no second signature.
      def signatureOnly(o: Occurrence): Boolean = {
        val lines =
          source.getOrElseUpdate(o.path, IO.readLines(root / o.path).toVector).slice(0, o.end)
        val text = lines
          .updated(o.end - 1, lines(o.end - 1).take(o.endColumn - 1))
          .zipWithIndex
          .drop(o.begin - 1)
          .collect {
            // a run that starts after `def name`, as two signatures' names differ, keeps its line
            case (l, i) if !isCommentLine(l) =>
              if (i == o.begin - 1 && Signature.findFirstIn(l).isEmpty) l.drop(o.column - 1) else l
          }
          .mkString("\n")
        val signature = LeadingClosers.replaceFirstIn(text, "")
        Signature.findFirstIn(signature).isDefined && signatureBody(signature).isEmpty &&
        !signature.linesIterator.drop(1).exists(l => Signature.findFirstIn(l).isDefined)
      }
      // An overload family's shape (one `andThen` per inner optic, each
      // `Optional.fused(getOrModify = …, to = …)`): its one-line kernels differ per carrier. A
      // signature counts only when its same-line body is empty or skeleton too, so a block of
      // one-line methods with copied logic stays gated, as do `match` / `case` blocks and
      // statements.
      def skeleton(o: Occurrence): Boolean = codeLines(o).forall { l =>
        val t = l.trim
        if (Signature.findFirstIn(l).isDefined) {
          val body = signatureBody(t)
          body.isEmpty || skeletonPart(body)
        } else skeletonPart(t)
      }
      // An occurrence wholly inside one effectful scheme definition is the family's restated
      // evidence bundle, not copied logic; see the header.
      def insideEffectfulScheme(o: Occurrence): Boolean = {
        val lines = source.getOrElseUpdate(o.path, IO.readLines(root / o.path).toVector)
        val start =
          lines.lastIndexWhere(l => EffectfulScheme.findFirstIn(l).isDefined, o.begin - 1)
        if (start < 0) false
        else {
          val next =
            (start + 1 until lines.length).find(i => NextDefinition.findFirstIn(lines(i)).isDefined)
          next.exists(n => o.begin - 1 >= start && o.end - 1 < n)
        }
      }
      val offending = dups.filter { d =>
        val schemeOnly = d.occurrences.forall(insideEffectfulScheme)
        !schemeOnly && !d
          .occurrences
          .exists(o => signatureSized(o) || signatureOnly(o) || skeleton(o)) &&
        d.occurrences.exists { o =>
          changed.get(o.path).exists(lines => (o.begin to o.end).exists(lines))
        }
      }

      log.info(
        s"CPD: ${dups.size} duplications of >= $min tokens in ${sources.size} files; " +
          s"${offending.size} touch lines changed since $baseRef (${base.take(10)})."
      )
      if (offending.nonEmpty) {
        offending.sortBy(-_.tokens).foreach { d =>
          log.error(
            s"${d.tokens} tokens: " + d
              .occurrences
              .map(o => s"${o.path}:${o.begin}-${o.end}")
              .mkString(" | ")
          )
        }
        sys.error(
          s"cpdCheck: ${offending.size} duplication(s) involve changed lines. Extract the shared code. " +
            s"Full report: $report"
        )
      }
    },
  )

  /** A call opening, a one-line named argument or closing brackets. */
  private def skeletonPart(t: String): Boolean =
    CallHead.pattern.matcher(t).matches || NamedArgument.pattern.matcher(t).matches ||
      Closer.pattern.matcher(t).matches

  /** What follows a signature's `=` on its line, trimmed ("" when the body is on later lines or
    * there is none): the first `=` outside brackets that is not part of `=>`, `==`, `<=`, `>=`,
    * `!=`, `:=` or `=:=`. Default arguments sit inside brackets, so they are skipped.
    */
  // ponytail: brackets inside string literals throw the depth off; a signature line rarely has one.
  private def signatureBody(t: String): String = {
    def isAssign(i: Int): Boolean =
      (i == 0 || !"=<>!:".contains(t(i - 1))) && (i + 1 == t.length || !"=>:".contains(t(i + 1)))
    @scala.annotation.tailrec
    def go(i: Int, depth: Int): String =
      if (i >= t.length) ""
      else
        t(i) match {
          case '(' | '[' | '{'                  => go(i + 1, depth + 1)
          case ')' | ']' | '}'                  => go(i + 1, depth - 1)
          case '=' if depth == 0 && isAssign(i) => t.substring(i + 1).trim
          case _                                => go(i + 1, depth)
        }
    go(0, 0)
  }

  /** Tracked and untracked (not ignored) Scala sources under any module's `src/main` / `src/test`.
    */
  private def scalaSources(root: File): Seq[String] =
    git(root, "ls-files", "--cached", "--others", "--exclude-standard", "--", "*.scala")
      .filter(_.matches(".*/src/(main|test)/.*"))
      .filter(f => (root / f).exists)

  private def parse(report: File, root: File): Seq[Duplication] = {
    val prefix = root.getAbsolutePath + java.io.File.separator
    (XML.loadFile(report) \\ "duplication").map { d =>
      val tokens = (d \ "@tokens").text.toInt
      val lines = (d \ "@lines").text.toInt
      val occurrences = (d \ "file").map { f =>
        val begin = (f \ "@line").text.toInt
        val end =
          Option((f \ "@endline").text).filter(_.nonEmpty).map(_.toInt).getOrElse(begin + lines - 1)
        Occurrence(
          (f \ "@path").text.stripPrefix(prefix),
          begin,
          end,
          (f \ "@column").text.toInt,
          (f \ "@endcolumn").text.toInt,
        )
      }
      Duplication(tokens, occurrences)
    }
  }

  /** Per file, the line numbers (in the working tree) added or changed since `base`; untracked
    * files count as entirely new. Comment-only lines are skipped: CPD's tokens are code, so a doc
    * comment reflow (a rename, a typo fix) cannot introduce duplication — but it can sit inside a
    * pre-existing duplication's line span, and counting it would fail the ratchet for a pure
    * documentation edit.
    */
  private def changedLines(root: File, base: String): Map[String, Set[Int]] = {
    val Hunk = """@@ -\S+ \+(\d+)(?:,(\d+))? @@.*""".r
    val fromDiff = git(root, "diff", "-U0", "--no-color", base, "--", "*.scala")
      .foldLeft((Option.empty[String], Map.empty[String, Set[Int]])) {
        case ((_, acc), line) if line.startsWith("+++ b/") => (Some(line.drop(6)), acc)
        case ((Some(file), acc), Hunk(start, count))       =>
          val n = Option(count).fold(1)(_.toInt)
          val lines = IO.readLines(root / file)
          val added = (start.toInt until start.toInt + n)
            .filter(i => !isCommentLine(lines(i - 1)))
            .toSet
          (Some(file), acc.updated(file, acc.getOrElse(file, Set.empty[Int]) ++ added))
        case (state, _) => state
      }
      ._2
    val untracked = git(root, "ls-files", "--others", "--exclude-standard", "--", "*.scala")
      .map(f => f -> (1 to IO.readLines(root / f).size).toSet)
    fromDiff ++ untracked
  }

  /** A line that carries no CPD token: a `//` line comment or the `*`-prefixed body of a block
    * comment (scaladoc included). Scala has no expression that starts with `*`, so the check is
    * exact.
    */
  private def isCommentLine(line: String): Boolean = {
    val t = line.trim
    t.startsWith("//") || t.startsWith("/*") || t.startsWith("*")
  }

  private def git(root: File, args: String*): Seq[String] =
    Process("git" +: args, root).!!.linesIterator.toVector

}
