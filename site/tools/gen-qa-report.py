#!/usr/bin/env python3
"""Regenerate the data tables on the site/docs/quality-assurance/ pages.

Three tables, each written between a `<!-- BEGIN GENERATED: <id> -->` / `<!-- END GENERATED: <id> -->` marker pair so the hand-authored prose around

them is preserved:

  - matrix   : the composition matrix as a pass (✓) / fail (✗) map, parsed
               straight from tests/.../CompositionMatrixSpec.scala (the spec is
               the single source of truth — every `typeChecks(...) must beTrue`
               is a cell that composes, every `must beFalse` a void-by-design
               cell).
  - grate    : the same pass/fail projection for the fixed-index Indexed
               prototype, parsed from tests/.../GrateShapeSpec.scala. The main
               grid's `trav` / `fold` rows describe MultiFocus[PSVec], not
               fixed-index full-grid composition.
  - coverage : per-package statement % and branch % with their BC/SC ratio,
               computed from the scoverage AGGREGATE report by counting
               <statement> elements directly (matches scoverage's own
               definition; doesn't trust the rate attributes).
  - mutation : per-module stryker4s results (killed / survived / no-coverage /
               compile-error / score) from each module's latest
               target/stryker4s-report/<ts>/report.json (schema v2).

Run after `sbt coverageAll` and `sbt mutationAll` (see build.sbt aliases). Both
the developer and .github/workflows/quality.yml invoke this. Idempotent:
re-running with the same inputs yields no diff.

    python3 site/tools/gen-qa-report.py            # rewrite the page in place
    python3 site/tools/gen-qa-report.py --check     # exit 1 if it would change
"""
import collections
import glob
import json
import os
import re
import sys
import xml.etree.ElementTree as ET

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
QA_DIR = os.path.join(ROOT, "site", "docs", "quality-assurance")
# Generated table id -> the page that carries its marker pair.
PAGES = {
    "matrix": "composition-matrix.md",
    "grate": "composition-matrix.md",
    "coverage": "coverage.md",
    "mutation": "mutation-testing.md",
}
SPEC = os.path.join(
    ROOT, "tests", "src", "test", "scala", "dev", "constructive", "eo",
    "CompositionMatrixSpec.scala",
)

# The fixed-index Indexed prototype's own grid.
GRATE_SPEC = os.path.join(
    ROOT, "tests", "src", "test", "scala", "dev", "constructive", "eo",
    "GrateShapeSpec.scala",
)

# Outer/inner family order — matches the spec's row order and the optics/README.md
# taxonomy. `trav` = Traversal, `affold` = AffineFold.
FAMILIES = [
    "iso", "lens", "prism", "optional", "trav",
    "getter", "affold", "fold", "modify", "review", "unfold",
]

# Modules stryker mutates. value = (on-disk module dir, human label, note).
# The FIRST element is the DIRECTORY, not the sbt project id — `latest_report`
# globs `<dir>/target/stryker4s-report/*/report.json`. Several ids differ from
# their directory (`circeIntegration` → `circe/`, `zioIntegration` → `zio/`,
# `schemesLaws` → `schemes-laws/`); use the directory here and the id in the
# `mutationAll` alias / quality.yml loop.
# The note is the Notes-column annotation; for modules that can't be scored it
# doubles as the "why" shown when no report.json exists. If a report later
# appears, its numbers take over and the note still annotates the row — so a
# note that claims a module is unscoreable MUST be retired here once numbers
# land, or the page contradicts its own table (that is how the avro/jsoniter
# "not scored" caveats survived months of real reports).
MUTATION_MODULES = [
    ("core", "core", "Scored against the cross-module suite in `tests/`, task-borrowed into core's Test scope by `mutationAll`."),
    ("laws", "laws", "Borrowed `tests/` suite; the negative fixtures in `UnlawfulFixturesSpec` keep the law-weakening mutants dead — see prose."),
    ("generics", "generics", "Macro code: it expands at compile time, so mutants leave no runtime footprint for the test run to cover."),
    ("schemes", "schemes", ""),
    ("schemes-laws", "schemes-laws", "Recursion-scheme laws (hylo fusion so far; more expected). Like `laws`, mutating it probes whether the law spec notices a corrupted law."),
    ("circe", "circe", ""),
    ("avro", "avro", "Scores fine (~2 min): the old \"forked test-runner fails to initialise\" caveat no longer reproduces. Its no-coverage mutants are `AvroPrismMacro` quoted-macro bodies — compile-time only, like `generics`."),
    ("jsoniter", "jsoniter", "Mutates clean end to end (0 compile errors): the old `PathParser.parseField` 64 KB method-size caveat no longer reproduces."),
    ("iron", "iron", ""),
    ("zio", "zio", ""),
    ("chimney", "chimney", ""),
    ("kyo", "kyo", "The no-coverage block is all `RecordIsoMacro`: quoted-macro code that expands at compile time, so like `generics` its mutants leave no runtime footprint. The covered score is the one that reads the hand-written optics."),
]


def splice(page: str, marker: str, body: str) -> str:
    """Replace the content between BEGIN/END GENERATED markers for `marker`."""
    begin = f"<!-- BEGIN GENERATED: {marker} -->"
    end = f"<!-- END GENERATED: {marker} -->"
    pat = re.compile(re.escape(begin) + r".*?" + re.escape(end), re.DOTALL)
    if not pat.search(page):
        raise SystemExit(f"marker pair for '{marker}' not found in {PAGES[marker]}")
    # The blank lines are load-bearing: Laika only recognises the pipe table
    # as a table if it starts its own block — glued to the marker line it
    # parses as paragraph continuation text.
    return pat.sub(f"{begin}\n\n{body}\n\n{end}", page)


# --------------------------------------------------------------------------
# matrix
# --------------------------------------------------------------------------
def parse_cells(spec: str) -> dict:
    """Parse one spec file into `{(outer, inner): composes}`.

    Cell titles read `"<outer> ∘ <inner> ..." >>`; the verdict is the first
    `typeChecks("...andThen...") must beTrue|beFalse` inside the cell block.
    """
    src = open(spec, encoding="utf-8").read()
    cell_re = re.compile(r'"(\w+)\s*∘\s*(\w+)[^"]*"\s*>>')
    verdict_re = re.compile(r"must\s+(beTrue|beFalse)")
    cells = {}
    matches = list(cell_re.finditer(src))
    for i, m in enumerate(matches):
        outer, inner = m.group(1), m.group(2)
        end = matches[i + 1].start() if i + 1 < len(matches) else len(src)
        block = src[m.end():end]
        v = verdict_re.search(block)
        if v:
            cells[(outer, inner)] = v.group(1) == "beTrue"
    return cells


def cell(ok) -> str:
    """Render one parsed verdict; `None` (no cell in the spec) is `·`."""
    if ok is None:
        return "·"
    return "✓" if ok else "✗"


def gen_matrix() -> str:
    cells = parse_cells(SPEC)

    # The extra `fallible` inner column (a write that may be refused) is counted apart, so the
    # 11-family grid's totals stay comparable.
    inners = [*FAMILIES, "fallible"]
    head = "| outer ∘ inner | " + " | ".join(inners) + " |"
    sep = "|" + "---|" * (len(inners) + 1)
    rows = [head, sep]
    n_pass = n_fail = f_pass = f_fail = 0
    for o in FAMILIES:
        line = [f"**{o}**"]
        for i in inners:
            ok = cells.get((o, i))
            line.append(cell(ok))
            if ok is not None and i in FAMILIES:
                n_pass, n_fail = (n_pass + 1, n_fail) if ok else (n_pass, n_fail + 1)
            elif ok is not None:
                f_pass, f_fail = (f_pass + 1, f_fail) if ok else (f_pass, f_fail + 1)
        rows.append("| " + " | ".join(line) + " |")
    legend = (
        f"\n*✓ composes import-free at the strength shown in the "
        f"[optic taxonomy](../optics/README.md); ✗ does not compile (void by design — "
        f"building through a read-only optic, reading through a write-only one, "
        f"etc.). {n_pass} composing / {n_fail} void cells, pinned by "
        f"`CompositionMatrixSpec`.*\n"
        f"\n*The `fallible` column is a write that may be refused (a `ConditionalOptional`, a "
        f"`ConditionalPrism` or a module prism such as `JsonPrism`): the writable outers imply "
        f"`.conditional[E]`, so the composite's write is fallible; read-only outers read through "
        f"it. `modify` ∘ fallible is not supported yet (it needs a fallible `Modify`); "
        f"`review` and `unfold` cannot read the focus. {f_pass} composing / {f_fail} "
        f"non-composing cells.*\n"
        f"\n*✓ is a **typing claim**: the chain resolves with no expected-type "
        f"ascription and no `given` imports, landing at the family shown. It does "
        f"not say the composite is *behaved* — runtime semantics are pinned by "
        f"behaviour specs (`MultiFocusCrossFamilySpec` for the container carrier's "
        f"composition rules). The grid is also carrier-level: `trav` and `fold` "
        f"describe `MultiFocus[PSVec]` (the `Traversal` class, `each`, `Plated`); "
        f"the fixed-index `Indexed` prototype has its own table below.*"
    )
    return "\n".join(rows) + "\n" + legend


# --------------------------------------------------------------------------
# grate
# --------------------------------------------------------------------------
def gen_grate() -> str:
    """The fixed-index prototype's footprint, in the two directions that matter.

    Rows are the same families as the main grid plus `grate`; the two columns are
    "family as the outer, grate as the inner" and its mirror. `grate ∘ grate` is
    the same cell in both columns.
    """
    cells = parse_cells(GRATE_SPEC)
    rows = [
        "| family `f` | `f` ∘ grate | grate ∘ `f` |",
        "|---|---|---|",
    ]
    n_pass = n_fail = n_missing = 0
    for f in [*FAMILIES, "grate"]:
        inner_ok = cells.get((f, "grate"))
        outer_ok = cells.get(("grate", f))
        for ok in (inner_ok, outer_ok):
            if ok is None:
                n_missing += 1
            elif ok:
                n_pass += 1
            else:
                n_fail += 1
        rows.append(f"| **{f}** | {cell(inner_ok)} | {cell(outer_ok)} |")
    legend = (
        f"\n*The fixed-index `Indexed` prototype, constructed with "
        f"`Indexed.representable`: "
        f"{n_pass} composing / {n_fail} void cells, pinned by `GrateShapeSpec`"
        + (f" — {n_missing} cell(s) missing.\n" if n_missing else ".\n")
        + f"Full-grid glass composition retains both index axes; it does not sample "
        f"a representative coordinate or compare indexes. An Iso can be constructed "
        f"explicitly with `Indexed.iso`, which has a `Unit` index; this is not "
        f"an automatic bridge from the classical Iso family. A ✗ cell records the "
        f"current API's unsupported seam, not a proof that such an optic cannot "
        f"exist. Runtime round trips, polymorphic writes and reassociated nested "
        f"grids are exercised by `GlassSpec`.*"
    )
    return "\n".join(rows) + "\n" + legend


# --------------------------------------------------------------------------
# coverage
# --------------------------------------------------------------------------
def find_scoverage_xml() -> str:
    # `coverageAll` aggregates on `rootJVM` (base dir `.jvm`); the pre-cross-build layout was `target/`.
    hits = []
    for base in (".jvm/target", "target"):
        hits += glob.glob(os.path.join(ROOT, base, "scala-*", "scoverage-report", "scoverage.xml"))
    return max(hits, key=os.path.getmtime) if hits else ""


def gen_coverage() -> str:
    xml = find_scoverage_xml()
    if not xml:
        return ("> _No scoverage aggregate report found. Run `sbt coverageAll`, "
                "then re-run `site/tools/gen-qa-report.py`._")
    root = ET.parse(xml).getroot()
    rows = [
        "| Package | Statements | Stmt&nbsp;% | Branches | Branch&nbsp;% | BC/SC |",
        "|---|--:|--:|--:|--:|--:|",
    ]
    packages = root.find("packages")
    pkgs = packages.findall("package") if packages is not None else []
    for pkg in sorted(pkgs, key=lambda p: p.get("name", "")):
        name = pkg.get("name", "")
        stmts = pkg.findall(".//statement")
        total = len(stmts)
        if total == 0:
            continue
        invoked = sum(1 for s in stmts if int(s.get("invocation-count", "0")) > 0)
        bstmts = [s for s in stmts if s.get("branch", "false") == "true"]
        btotal = len(bstmts)
        binvoked = sum(1 for s in bstmts if int(s.get("invocation-count", "0")) > 0)
        srate = 100.0 * invoked / total
        if btotal:
            brate = 100.0 * binvoked / btotal
            bcell = f"{binvoked}/{btotal}"
            bpct = f"{brate:.1f}%"
            ratio = f"{brate / srate:.2f}" if srate else "—"
        else:
            bcell, bpct, ratio = "—", "—", "—"
        rows.append(
            f"| `{name}` | {invoked}/{total} | {srate:.1f}% | {bcell} | {bpct} | {ratio} |"
        )
    return "\n".join(rows)


# --------------------------------------------------------------------------
# mutation
# --------------------------------------------------------------------------
def latest_report(module_dir: str) -> str:
    # cross modules (CrossType.Pure) keep the JVM project's target under `<dir>/.jvm/`.
    hits = []
    for base in (".jvm/target", "target"):
        hits += glob.glob(os.path.join(ROOT, module_dir, base, "stryker4s-report", "*", "report.json"))
    return max(hits, key=os.path.getmtime) if hits else ""


def gen_mutation() -> str:
    rows = [
        "| Module | Killed | Timeout | Survived | No&nbsp;cov | Compile&nbsp;err | Score (total) | Score (covered) | Notes |",
        "|---|--:|--:|--:|--:|--:|--:|--:|---|",
    ]
    any_report = False
    for proj, label, note in MUTATION_MODULES:
        rep = latest_report(proj)
        if not rep:
            why = note if note else "_no report — run `sbt mutationAll`_"
            rows.append(f"| `{label}` | — | — | — | — | — | — | — | {why} |")
            continue
        any_report = True
        data = json.load(open(rep, encoding="utf-8"))
        counts = collections.Counter(
            m["status"]
            for f in data.get("files", {}).values()
            for m in f.get("mutants", [])
        )
        killed = counts.get("Killed", 0)
        survived = counts.get("Survived", 0)
        nocov = counts.get("NoCoverage", 0)
        timeout = counts.get("Timeout", 0)
        cerr = counts.get("CompileError", 0)
        detected = killed + timeout
        scored = detected + survived + nocov
        covered = detected + survived
        if scored:
            total_score = f"{100.0 * detected / scored:.1f}%"
            # All-NoCoverage modules (`generics`) do have mutants, they are just
            # never executed: total score 0%, covered score undefined.
            cov_score = f"{100.0 * detected / covered:.1f}%" if covered else "—"
        else:
            # A report exists but stryker generated NO mutants at all (excluding
            # Ignored ones). There is nothing to score, which is emphatically not
            # a score of zero — printing 0.0% here would read as a test-quality
            # failure for a module that offers a mutator no purchase. stryker's
            # own console prints `n/a%` in this case; match it.
            total_score = cov_score = "n/a"
        rows.append(
            f"| `{label}` | {killed} | {timeout} | {survived} | {nocov} | {cerr} | "
            f"{total_score} | {cov_score} | {note} |"
        )
    if not any_report:
        return ("> _No stryker4s reports found. Run `sbt mutationAll`, then "
                "re-run `site/tools/gen-qa-report.py`._")
    return "\n".join(rows)


def main() -> int:
    check = "--check" in sys.argv[1:]
    generators = {
        "matrix": gen_matrix,
        "grate": gen_grate,
        "coverage": gen_coverage,
        "mutation": gen_mutation,
    }
    stale = []
    for name in dict.fromkeys(PAGES.values()):
        path = os.path.join(QA_DIR, name)
        page = open(path, encoding="utf-8").read()
        out = page
        for marker, gen in generators.items():
            if PAGES[marker] == name:
                out = splice(out, marker, gen())
        if out == page:
            continue
        stale.append(name)
        if not check:
            open(path, "w", encoding="utf-8").write(out)
            print(f"Wrote {path}")
    if not stale:
        print("quality-assurance pages already up to date.")
        return 0
    if check:
        print(f"OUT OF DATE (run gen-qa-report.py): {', '.join(stale)}")
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
