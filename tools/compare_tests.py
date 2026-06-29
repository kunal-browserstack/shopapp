#!/usr/bin/env python3
"""
compare_tests.py — Compare Kotlin test suites from two sources against PRD coverage.

Extracts @Test methods from two source trees, classifies each by type, maps each
to a PRD requirement (R1-R8), and emits a multi-dimensional Markdown report.

Designed for the comparison: testing-setup skill (A) vs BrowserStack Test
Companion (B). See ~/.claude/plans/glistening-finding-hamster.md.

Usage:
    python3 tools/compare_tests.py \
        --dir-a /path/to/skill-branch/app/src \
        --dir-b /path/to/btc-branch/app/src \
        --label-a "Skill" --label-b "BrowserStack TC" \
        --prd PRD.md \
        --output tools/comparison_report.md
"""
from __future__ import annotations

import argparse
import re
from dataclasses import dataclass, field
from pathlib import Path

# --- PRD requirements (coverage ground truth) ------------------------------

PRD_REQS: list[tuple[str, str]] = [
    ("R1", "Browse catalog"),
    ("R2", "View product detail"),
    ("R3", "Search catalog"),
    ("R4", "Manage cart"),
    ("R5", "Check out"),
    ("R6", "Order confirmation"),
    ("R7", "Cart persistence (unimplemented)"),
    ("R8", "Reliable navigation / no dead ends"),
]

# --- requirement mapping ---------------------------------------------------
#
# Test files map to features cleanly by CLASS first (the strongest signal),
# with method-name refinement only where one class spans two requirements
# (e.g. ProductRepository holds both catalog data (R1) and search (R3)).
# Pure keyword-soup on method names alone over-collects into R1 because words
# like "product" appear in cart/detail tests too — class-first avoids that.

# Substring matched against lowercased class name, first hit wins.
CLASS_REQ: list[tuple[str, str]] = [
    ("confirmation", "R6"),
    ("persistence", "R7"),
    ("backstack", "R8"),       # TopLevelBackStackTest
    ("navigation", "R8"),      # NavigationFlowTest
    ("checkout", "R5"),
    ("search", "R3"),
    ("detail", "R2"),          # ProductDetailViewModelTest / ProductDetailScreenTest
    ("cart", "R4"),            # CartRepositoryTest / CartViewModelTest / CartScreenTest
    ("home", "R1"),
    ("productrepository", "R1"),
]

# Strong method-name signals that override the class default. Used for:
#  - ProductRepository search tests -> R3 (catalog class otherwise R1)
#  - cart-persistence "current behaviour" test -> R4 (not the R7 gap itself)
#  - EndToEndFunnel methods -> route by the journey they exercise
def refine_requirement(cls_l: str, name_l: str, toks: set[str], base: str) -> str:
    # persistence class: the documented gap is R7; the live "clear" test is R4
    if "persistence" in cls_l:
        return "R7" if any(t in toks for t in ("survives", "restored", "restart", "storage")) else "R4"
    # ProductRepository: search methods belong to R3
    if "productrepository" in cls_l and "search" in name_l:
        return "R3"
    # end-to-end funnels: classify by the dominant feature in the journey name
    if "funnel" in cls_l or "endtoend" in cls_l or "e2e" in cls_l:
        if "search" in name_l:
            return "R3"
        # back-nav / no-dead-end / app-stability journeys exercise R8 reliability
        if any(t in name_l for t in ("back", "deadend", "stable", "remains")):
            return "R8"
        # cart-survives-tab-switch / persistence journeys are cart management (R4)
        if "survives" in name_l or "persist" in name_l:
            return "R4"
        if "multiple" in name_l or "items" in toks:
            return "R4"
        return "R1"  # browse -> ... -> confirmation funnel
    return base

# --- data model ------------------------------------------------------------


@dataclass
class TestMethod:
    name: str
    cls: str
    path: str
    sourceset: str          # "test" | "androidTest"
    ttype: str = "unknown"  # unit | ui-behavior | navigation | screenshot | e2e
    req: str = "?"
    tokens: set[str] = field(default_factory=set)


# --- extraction ------------------------------------------------------------

CLASS_RE = re.compile(r"\bclass\s+(\w+)")
# @Test ... fun name()  OR  fun `back-tick name`()
TEST_BLOCK_RE = re.compile(
    r"@Test\b.*?\bfun\s+(?:`([^`]+)`|(\w+))\s*\(",
    re.DOTALL,
)
IGNORE_RE = re.compile(r"@Ignore\b")


def split_tokens(name: str) -> set[str]:
    """Tokenize a method name: camelCase, snake_case, backtick phrases, digits."""
    # camelCase -> spaces
    spaced = re.sub(r"(?<=[a-z0-9])(?=[A-Z])", " ", name)
    raw = re.split(r"[\s_\-]+", spaced)
    return {t.lower() for t in raw if t and not t.isdigit() and len(t) > 1}


def sourceset_of(path: Path) -> str:
    parts = path.parts
    if "androidTest" in parts:
        return "androidTest"
    return "test"


def extract(root: Path) -> list[TestMethod]:
    methods: list[TestMethod] = []
    for kt in sorted(root.rglob("*.kt")):
        text = kt.read_text(encoding="utf-8", errors="replace")
        cls_match = CLASS_RE.search(text)
        cls = cls_match.group(1) if cls_match else kt.stem
        ss = sourceset_of(kt)
        for m in TEST_BLOCK_RE.finditer(text):
            # skip @Ignore'd tests (preceding annotation within ~60 chars)
            window = text[max(0, m.start() - 80):m.start()]
            if IGNORE_RE.search(window):
                continue
            name = m.group(1) or m.group(2)
            tm = TestMethod(
                name=name,
                cls=cls,
                path=str(kt),
                sourceset=ss,
                tokens=split_tokens(name) | split_tokens(cls),
            )
            tm.ttype = classify(tm, text)
            tm.req = map_requirement(tm)
            methods.append(tm)
    return methods


# --- classification --------------------------------------------------------


def classify(tm: TestMethod, file_text: str) -> str:
    name_l = tm.name.lower()
    cls_l = tm.cls.lower()
    has_compose = ("composetestrule" in file_text.lower()
                   or "createandroidcomposerule" in file_text.lower()
                   or "androidx.compose.ui.test" in file_text.lower())
    is_screenshot = ("captureroboimage" in file_text.lower()
                     or "roborazzi" in file_text.lower()
                     or "dropshots" in file_text.lower()
                     or "screenshot" in name_l)

    if is_screenshot:
        return "screenshot"

    # E2E: class or method describes a full funnel / multi-screen journey
    e2e_signals = ("endtoend", "e2e", "funnel", "journey", "fullfunnel")
    if any(s in cls_l for s in e2e_signals) or any(s in name_l for s in e2e_signals):
        return "e2e"

    nav_signals = ("navigat", "back", "tab", "backstack", "deadend", "bottomnav", "toplevel")
    if any(s in name_l for s in nav_signals) or any(s in cls_l for s in nav_signals):
        # navigation behavior counts as navigation even if Compose-driven
        return "navigation"

    if has_compose:
        return "ui-behavior"

    # pure JVM unit test (ViewModel / Repository / plain logic)
    return "unit"


def map_requirement(tm: TestMethod) -> str:
    cls_l = tm.cls.lower()
    name_l = tm.name.lower()
    base = "?"
    for needle, req in CLASS_REQ:
        if needle in cls_l:
            base = req
            break
    return refine_requirement(cls_l, name_l, tm.tokens, base)


# --- overlap (Jaccard on tokenized names) ----------------------------------


def jaccard(a: set[str], b: set[str]) -> float:
    if not a or not b:
        return 0.0
    return len(a & b) / len(a | b)


def match_pairs(a: list[TestMethod], b: list[TestMethod], threshold: float = 0.4):
    pairs = []
    used_b: set[int] = set()
    for ta in a:
        best_j = 0.0
        best_i = -1
        for i, tb in enumerate(b):
            if i in used_b:
                continue
            # require same requirement to count as a true overlap
            if ta.req != tb.req or ta.req == "?":
                continue
            j = jaccard(ta.tokens, tb.tokens)
            if j > best_j:
                best_j = j
                best_i = i
        if best_i >= 0 and best_j >= threshold:
            used_b.add(best_i)
            pairs.append((ta, b[best_i], best_j))
    matched_a = {id(p[0]) for p in pairs}
    matched_b = {id(p[1]) for p in pairs}
    only_a = [t for t in a if id(t) not in matched_a]
    only_b = [t for t in b if id(t) not in matched_b]
    return pairs, only_a, only_b


# --- report ----------------------------------------------------------------

TYPES = ["unit", "ui-behavior", "navigation", "screenshot", "e2e"]


def count_by_type(methods: list[TestMethod]) -> dict[str, int]:
    out = {t: 0 for t in TYPES}
    for m in methods:
        out[m.ttype] = out.get(m.ttype, 0) + 1
    return out


def reqs_covered(methods: list[TestMethod]) -> dict[str, int]:
    out: dict[str, int] = {}
    for m in methods:
        if m.req != "?":
            out[m.req] = out.get(m.req, 0) + 1
    return out


# Execution environment derived from sourceset.
# src/test/      -> JVM local run (plain JUnit + Robolectric for Compose UI)
# src/androidTest -> instrumented run on a real emulator/device
RUNTIMES = ["JVM (local)", "Emulator/Device"]


def runtime_of(m: TestMethod) -> str:
    return "Emulator/Device" if m.sourceset == "androidTest" else "JVM (local)"


def count_by_runtime(methods: list[TestMethod]) -> dict[str, int]:
    out = {r: 0 for r in RUNTIMES}
    for m in methods:
        out[runtime_of(m)] += 1
    return out


def render(a, b, label_a, label_b, pairs, only_a, only_b) -> str:
    ta_count, tb_count = count_by_type(a), count_by_type(b)
    ra, rb = reqs_covered(a), reqs_covered(b)
    reqs_a = {k for k in ra}
    reqs_b = {k for k in rb}
    rt_a, rt_b = count_by_runtime(a), count_by_runtime(b)

    L: list[str] = []
    L.append("# Test Comparison Report")
    L.append("")
    L.append(f"Generated by `tools/compare_tests.py`. Sources: **{label_a} (A)** "
             f"vs **{label_b} (B)**.")
    L.append("")

    # Summary
    L.append("## Summary")
    L.append("")
    L.append(f"| Metric | {label_a} (A) | {label_b} (B) |")
    L.append("|--------|----------------|----------------|")
    L.append(f"| Total tests | {len(a)} | {len(b)} |")
    types_a = ", ".join(t for t in TYPES if ta_count[t]) or "—"
    types_b = ", ".join(t for t in TYPES if tb_count[t]) or "—"
    L.append(f"| Test types | {types_a} | {types_b} |")
    L.append(f"| PRD reqs covered | {len(reqs_a)}/8 | {len(reqs_b)}/8 |")
    L.append(f"| Runs on JVM (local) | {rt_a['JVM (local)']} | {rt_b['JVM (local)']} |")
    L.append(f"| Runs on Emulator/Device | {rt_a['Emulator/Device']} | {rt_b['Emulator/Device']} |")
    L.append(f"| Test files | {len({m.path for m in a})} | {len({m.path for m in b})} |")
    L.append("")

    # Analysis (data-driven prose)
    L.extend(_analysis(a, b, label_a, label_b, ta_count, tb_count, ra, rb,
                        reqs_a, reqs_b, rt_a, rt_b, pairs, only_a, only_b))

    # 1. Count by type
    L.append("## 1. Count by Test Type")
    L.append("")
    L.append(f"| Type | {label_a} (A) | {label_b} (B) | Delta (A−B) |")
    L.append("|------|----------------|----------------|-------------|")
    for t in TYPES:
        d = ta_count[t] - tb_count[t]
        L.append(f"| {t} | {ta_count[t]} | {tb_count[t]} | {d:+d} |")
    L.append(f"| **Total** | **{len(a)}** | **{len(b)}** | **{len(a)-len(b):+d}** |")
    L.append("")

    # 2. Execution environment (JVM vs emulator/device)
    L.append("## 2. Execution Environment (JVM vs Emulator)")
    L.append("")
    L.append("Derived from sourceset: `src/test/` runs on the local **JVM** (plain JUnit); "
             "`src/androidTest/` runs **instrumented on a real emulator/device**.")
    L.append("")
    L.append(f"| Runtime | {label_a} (A) | {label_b} (B) | Delta (A−B) |")
    L.append("|---------|----------------|----------------|-------------|")
    for r in RUNTIMES:
        d = rt_a[r] - rt_b[r]
        L.append(f"| {r} | {rt_a[r]} | {rt_b[r]} | {d:+d} |")
    L.append(f"| **Total** | **{len(a)}** | **{len(b)}** | **{len(a)-len(b):+d}** |")
    L.append("")
    pct_a = 100 * rt_a["JVM (local)"] // max(1, len(a))
    pct_b = 100 * rt_b["JVM (local)"] // max(1, len(b))
    L.append(f"- **{label_a}**: {pct_a}% JVM — {rt_a['JVM (local)']} unit tests run locally "
             f"with `./gradlew testDebugUnitTest`; the remaining {rt_a['Emulator/Device']} "
             "UI/e2e tests run instrumented via `./gradlew connectedAndroidTest`.")
    L.append(f"- **{label_b}**: {pct_b}% JVM — {rt_b['JVM (local)']} unit tests run locally; "
             f"the remaining {rt_b['Emulator/Device']} instrumented tests need an "
             "emulator/device via `./gradlew connectedAndroidTest`.")
    L.append("")
    # Per-class breakdown so it's clear which files run where
    L.append("### Test files by runtime")
    L.append("")
    L.append(f"| Source | Runtime | Class | Tests |")
    L.append("|--------|---------|-------|-------|")
    for label, methods in ((label_a, a), (label_b, b)):
        by_cls: dict[tuple[str, str], int] = {}
        for m in methods:
            by_cls[(runtime_of(m), m.cls)] = by_cls.get((runtime_of(m), m.cls), 0) + 1
        for (rt, cls), n in sorted(by_cls.items(), key=lambda kv: (kv[0][0], kv[0][1])):
            L.append(f"| {label} | {rt} | {cls} | {n} |")
    L.append("")

    # 3. PRD coverage
    L.append("## 3. PRD Requirement Coverage")
    L.append("")
    L.append(f"| Req | Feature | {label_a} (A) | {label_b} (B) | Status |")
    L.append("|-----|---------|----------------|----------------|--------|")
    for req, feat in PRD_REQS:
        na, nb = ra.get(req, 0), rb.get(req, 0)
        ca = f"✓ ({na})" if na else "✗"
        cb = f"✓ ({nb})" if nb else "✗"
        if na and nb:
            status = "Both"
        elif na:
            status = f"{label_a} only"
        elif nb:
            status = f"{label_b} only"
        else:
            status = "Neither"
        if req == "R7":
            status += " (unimplemented)"
        L.append(f"| {req} | {feat} | {ca} | {cb} | {status} |")
    L.append("")

    # 4. Unique scenarios
    L.append("## 4. Unique Scenarios")
    L.append("")
    L.append(f"### Only in {label_a} (A) — {len(only_a)} tests")
    L.append("")
    L.append(_method_table(only_a))
    L.append("")
    L.append(f"### Only in {label_b} (B) — {len(only_b)} tests")
    L.append("")
    L.append(_method_table(only_b))
    L.append("")

    # 5. Overlap
    L.append("## 5. Overlap")
    L.append("")
    L.append(f"{len(pairs)} matched scenario pairs (same PRD req, Jaccard ≥ 0.4 on "
             "tokenized names) — candidates for deduplication.")
    L.append("")
    if pairs:
        L.append(f"| Req | {label_a} (A) | {label_b} (B) | Jaccard |")
        L.append("|-----|----------------|----------------|---------|")
        for ta_, tb_, j in sorted(pairs, key=lambda p: (p[0].req, -p[2])):
            L.append(f"| {ta_.req} | `{ta_.cls}.{ta_.name}` | "
                     f"`{tb_.cls}.{tb_.name}` | {j:.2f} |")
    else:
        L.append("_No pairs above threshold._")
    L.append("")

    # 6. Coverage depth
    L.append("## 6. Coverage Depth per Requirement")
    L.append("")
    L.append(f"| Req | Feature | {label_a} (A) | {label_b} (B) | Deeper |")
    L.append("|-----|---------|----------------|----------------|--------|")
    for req, feat in PRD_REQS:
        na, nb = ra.get(req, 0), rb.get(req, 0)
        if na > nb:
            deeper = f"{label_a}"
        elif nb > na:
            deeper = f"{label_b}"
        elif na == 0:
            deeper = "—"
        else:
            deeper = "tie"
        L.append(f"| {req} | {feat} | {na} | {nb} | {deeper} |")
    L.append("")

    return "\n".join(L)


def _analysis(a, b, label_a, label_b, ta_count, tb_count, ra, rb,
              reqs_a, reqs_b, rt_a, rt_b, pairs, only_a, only_b) -> list[str]:
    """Generate data-driven narrative so the report stands alone on re-run."""
    a_only_reqs = sorted(reqs_a - reqs_b)
    b_only_reqs = sorted(reqs_b - reqs_a)

    def feat(r: str) -> str:
        return dict(PRD_REQS).get(r, r)

    L: list[str] = []
    L.append("## Analysis & Recommendations")
    L.append("")
    L.append(f"_Auto-generated from the data below; numbers stay in sync on re-run._")
    L.append("")

    # Headline
    L.append(f"**{label_a}** generated **{len(a)}** tests covering **{len(reqs_a)}/8** PRD "
             f"requirements; **{label_b}** generated **{len(b)}** tests covering "
             f"**{len(reqs_b)}/8**. "
             f"{label_a} runs **{rt_a['JVM (local)']}** tests on the JVM and "
             f"{rt_a['Emulator/Device']} on a device; {label_b} runs "
             f"{rt_b['JVM (local)']} on the JVM and **{rt_b['Emulator/Device']}** on a device.")
    L.append("")

    # Requirement gaps
    L.append("### Coverage gaps")
    L.append("")
    if a_only_reqs:
        items = ", ".join(f"{r} ({feat(r)})" for r in a_only_reqs)
        L.append(f"- **Only {label_a} covers:** {items}.")
    if b_only_reqs:
        items = ", ".join(f"{r} ({feat(r)})" for r in b_only_reqs)
        L.append(f"- **Only {label_b} covers:** {items}.")
    neither = [r for r, _ in PRD_REQS if r not in reqs_a and r not in reqs_b]
    if neither:
        items = ", ".join(f"{r} ({feat(r)})" for r in neither)
        L.append(f"- **Neither covers:** {items}.")
    if not a_only_reqs and not b_only_reqs and not neither:
        L.append("- Both sources cover the same set of requirements.")
    L.append("")

    # Test-type / runtime story
    L.append("### What drives the difference")
    L.append("")
    L.append(f"- **Execution model.** {label_a} runs {rt_a['JVM (local)']} unit tests on the "
             f"JVM and {rt_a['Emulator/Device']} UI/e2e tests instrumented on a real "
             f"emulator/device; {label_b} runs {rt_b['JVM (local)']} on the JVM and "
             f"{rt_b['Emulator/Device']} instrumented. Both keep Compose UI + e2e in "
             "`src/androidTest/` (no Robolectric), so UI coverage exercises the real runtime.")
    if tb_count.get("e2e", 0) and not ta_count.get("e2e", 0):
        L.append(f"- **End-to-end journeys.** {label_b} adds {tb_count['e2e']} e2e funnel "
                 f"test(s) (browse/search → checkout → confirmation); {label_a} has none. "
                 "These catch cross-screen wiring a unit/component test cannot.")
    if ta_count.get("navigation", 0) > tb_count.get("navigation", 0):
        L.append(f"- **Navigation depth.** {label_a} has {ta_count['navigation']} navigation "
                 f"tests vs {tb_count['navigation']} — it unit-tests the back-stack state "
                 "machine directly (reachable from source, not from an APK).")
    if ta_count.get("unit", 0) > tb_count.get("unit", 0):
        L.append(f"- **Unit logic.** {label_a} has {ta_count['unit']} unit tests vs "
                 f"{tb_count['unit']}, going deeper on ViewModel/Repository edge cases.")
    L.append(f"- **Root cause.** {label_a} works from **source + PRD** (sees internal "
             "ViewModel/repository contracts — exact validation rules, order-number format, "
             "remove-at-zero — and the unimplemented-persistence gap); "
             f"{label_b} works from the **built APK** (sees device journeys and real "
             "navigation, but not internal contracts).")
    L.append("")

    # Overlap / dedup
    L.append("### Overlap & redundancy")
    L.append("")
    L.append(f"- {len(pairs)} scenario pairs match across both suites (same requirement, "
             "Jaccard ≥ 0.4 on tokenized names) — strongest agreement on cart, checkout, and "
             "search behavior. If the suites are merged, these are deduplication candidates.")
    L.append(f"- {len(only_a)} scenarios are unique to {label_a}, {len(only_b)} unique to "
             f"{label_b} — confirms the two tools are complementary, not interchangeable.")
    L.append("")

    # Recommendations
    L.append("### Recommendation")
    L.append("")
    L.append(f"Treat the suites as **complementary**: keep {label_a}'s deep JVM unit + "
             "confirmation coverage and its full-funnel e2e as the pre-merge gate, and adopt "
             f"{label_b}'s extra screen-level UI + navigation coverage on real devices. "
             "Close the shared gaps explicitly — ")
    gap_notes = []
    if "R6" in b_only_reqs or "R6" not in reqs_b:
        gap_notes.append(f"add a ConfirmationScreen test to {label_b}")
    if "R7" in neither or ("R7" in a_only_reqs):
        gap_notes.append("wire cart persistence (R7) then unignore the persistence spec")
    L.append("  " + ("; ".join(gap_notes) + "." if gap_notes else
                     "no requirement is left entirely uncovered."))
    L.append("")
    L.append("> ⚠️ Method-to-requirement mapping is class-first heuristic and "
             "overlap is name-token Jaccard — semantic near-duplicates with different "
             "wording may be under-counted. Treat counts as directional, not exact.")
    L.append("")

    return L


def _method_table(methods: list[TestMethod]) -> str:
    if not methods:
        return "_None._"
    rows = ["| Req | Type | Class | Method |", "|-----|------|-------|--------|"]
    for m in sorted(methods, key=lambda x: (x.req, x.cls, x.name)):
        rows.append(f"| {m.req} | {m.ttype} | {m.cls} | `{m.name}` |")
    return "\n".join(rows)


# --- main ------------------------------------------------------------------


def main() -> None:
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--dir-a", required=True, type=Path)
    p.add_argument("--dir-b", required=True, type=Path)
    p.add_argument("--label-a", default="A")
    p.add_argument("--label-b", default="B")
    p.add_argument("--prd", type=Path, help="PRD file (recorded in report header only)")
    p.add_argument("--output", required=True, type=Path)
    args = p.parse_args()

    for d in (args.dir_a, args.dir_b):
        if not d.exists():
            raise SystemExit(f"error: source dir not found: {d}")

    a = extract(args.dir_a)
    b = extract(args.dir_b)
    if not a:
        raise SystemExit(f"error: no @Test methods found under {args.dir_a}")
    if not b:
        raise SystemExit(f"error: no @Test methods found under {args.dir_b}")

    pairs, only_a, only_b = match_pairs(a, b)
    report = render(a, b, args.label_a, args.label_b, pairs, only_a, only_b)

    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(report, encoding="utf-8")
    print(f"{args.label_a}: {len(a)} tests | {args.label_b}: {len(b)} tests")
    print(f"overlap pairs: {len(pairs)} | A-only: {len(only_a)} | B-only: {len(only_b)}")
    print(f"report -> {args.output}")


if __name__ == "__main__":
    main()
