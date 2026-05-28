#!/usr/bin/env python3
"""
JMH +CITime Benchmark Parser
Extracts C2 compile time metrics from JMH benchmark output files and
computes averages across multiple runs.

Output columns:
  Benchmark, Flag, C2_Total_s, C2_Parse_s, C2_Optimize_s, C2_IdealLoop_s
"""

import re
import os
import sys
import csv
from pathlib import Path
from collections import defaultdict


# ──────────────────────────────────────────────────────────────────────────────
# Helpers
# ──────────────────────────────────────────────────────────────────────────────

def detect_flag(header_text: str) -> str:
    """Return the JVM flag found in the # VM options line, or 'none'."""
    m = re.search(r"#\s+VM options:\s+(.*)", header_text)
    if not m:
        return "none"
    opts = m.group(1)
    if "CIIrrFix" in opts:
        return "CIIrrFix"
    if "CIDispatch" in opts:
        return "CIDispatch"
    return "none"


def detect_benchmark(header_text: str) -> str:
    """Return the short benchmark name from the # Benchmark line."""
    m = re.search(r"#\s+Benchmark:\s+(\S+)", header_text)
    if not m:
        return "Unknown"
    full = m.group(1)
    # Keep only the class-level short name (last component)
    return full.split(".")[-1]


def parse_seconds(line: str) -> float | None:
    """
    Extract the first floating-point number from a line, interpreting it
    as seconds.  Returns None if nothing is found.
    """
    m = re.search(r"(\d+\.\d+)\s*s", line)
    return float(m.group(1)) if m else None


# ──────────────────────────────────────────────────────────────────────────────
# Per-run block parser
# ──────────────────────────────────────────────────────────────────────────────

def parse_run_block(block: str) -> dict | None:
    """
    Parse a single JMH run block (from '# JMH version' to 'Result ...').
    Returns a dict with keys:
        benchmark, flag, c2_total, c2_parse, c2_optimize, c2_idealloop
    or None if the C2 section is absent.
    """
    benchmark = detect_benchmark(block)
    flag = detect_flag(block)

    # Locate the C2 Compile Time section
    c2_section_match = re.search(
        r"C2 Compile Time:\s+(\d+\.\d+)\s*s(.*?)(?=\n\s{4}[A-Z]|\Z)",
        block,
        re.DOTALL,
    )
    if not c2_section_match:
        return None

    c2_total = float(c2_section_match.group(1))
    c2_body = c2_section_match.group(2)

    # Parse: 'Parse:  X.XXX s'
    parse_val = None
    m = re.search(r"^\s+Parse:\s+(\d+\.\d+)\s*s", c2_body, re.MULTILINE)
    if m:
        parse_val = float(m.group(1))

    # Parse: 'Optimize:  X.XXX s'
    optimize_val = None
    m = re.search(r"^\s+Optimize:\s+(\d+\.\d+)\s*s", c2_body, re.MULTILINE)
    if m:
        optimize_val = float(m.group(1))

    # Parse: top-level 'IdealLoop:  X.XXX s'
    # The indentation for the top-level IdealLoop inside Optimize is deeper
    # than Parse/Optimize themselves.  We grab ALL IdealLoop occurrences and
    # take the last one (the standalone top-level one that appears after GVN).
    idealloop_val = None
    for m in re.finditer(r"^\s+IdealLoop:\s+(\d+\.\d+)\s*s", c2_body, re.MULTILINE):
        idealloop_val = float(m.group(1))   # last match wins (top-level IdealLoop)

    return {
        "benchmark": benchmark,
        "flag": flag,
        "c2_total": c2_total,
        "c2_parse": parse_val,
        "c2_optimize": optimize_val,
        "c2_idealloop": idealloop_val,
    }


# ──────────────────────────────────────────────────────────────────────────────
# File parser
# ──────────────────────────────────────────────────────────────────────────────

def parse_file(path: str) -> list[dict]:
    """Split a file into per-benchmark run blocks and parse each one."""
    text = Path(path).read_text(encoding="utf-8", errors="replace")

    # Each run starts with '# JMH version'
    blocks = re.split(r"(?=^# JMH version)", text, flags=re.MULTILINE)
    results = []
    for block in blocks:
        block = block.strip()
        if not block:
            continue
        record = parse_run_block(block)
        if record:
            results.append(record)
    return results


# ──────────────────────────────────────────────────────────────────────────────
# Aggregation
# ──────────────────────────────────────────────────────────────────────────────

def aggregate(all_records: list[dict]) -> list[dict]:
    """
    Group records by (benchmark, flag) and compute the mean of each metric.
    Returns a sorted list of summary dicts.
    """
    groups: dict[tuple, list[dict]] = defaultdict(list)
    for r in all_records:
        key = (r["benchmark"], r["flag"])
        groups[key].append(r)

    summaries = []
    for (benchmark, flag), records in sorted(groups.items()):
        n = len(records)

        def avg(field):
            vals = [r[field] for r in records if r[field] is not None]
            return sum(vals) / len(vals) if vals else None

        summaries.append({
            "benchmark": benchmark,
            "flag": flag,
            "n_runs": n,
            "avg_c2_total_s": avg("c2_total"),
            "avg_c2_parse_s": avg("c2_parse"),
            "avg_c2_optimize_s": avg("c2_optimize"),
            "avg_c2_idealloop_s": avg("c2_idealloop"),
        })
    return summaries


# ──────────────────────────────────────────────────────────────────────────────
# Output helpers
# ──────────────────────────────────────────────────────────────────────────────

def fmt(val) -> str:
    return f"{val:.4f}" if val is not None else "N/A"


def print_table(summaries: list[dict]) -> None:
    col_w = [40, 12, 7, 12, 12, 12, 15]
    headers = [
        "Benchmark", "Flag", "Runs",
        "C2_Total_s", "C2_Parse_s", "C2_Optimize_s", "C2_IdealLoop_s",
    ]
    sep = "  ".join("-" * w for w in col_w)
    header_line = "  ".join(h.ljust(w) for h, w in zip(headers, col_w))

    print()
    print("JMH C2 Compile Time Summary")
    print("=" * len(sep))
    print(header_line)
    print(sep)

    for s in summaries:
        row = [
            s["benchmark"][:col_w[0]],
            s["flag"],
            str(s["n_runs"]),
            fmt(s["avg_c2_total_s"]),
            fmt(s["avg_c2_parse_s"]),
            fmt(s["avg_c2_optimize_s"]),
            fmt(s["avg_c2_idealloop_s"]),
        ]
        print("  ".join(v.ljust(w) for v, w in zip(row, col_w)))

    print(sep)
    print()


def write_csv(summaries: list[dict], out_path: str) -> None:
    fieldnames = [
        "benchmark", "flag", "n_runs",
        "avg_c2_total_s", "avg_c2_parse_s",
        "avg_c2_optimize_s", "avg_c2_idealloop_s",
    ]
    with open(out_path, "w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=fieldnames)
        writer.writeheader()
        for s in summaries:
            writer.writerow({k: fmt(s[k]) if isinstance(s[k], float) else s[k]
                             for k in fieldnames})
    print(f"CSV written → {out_path}")


# ──────────────────────────────────────────────────────────────────────────────
# Main
# ──────────────────────────────────────────────────────────────────────────────

def main():
    # Accept file paths as CLI args, or fall back to *.txt in cwd
    paths = sys.argv[1:] if len(sys.argv) > 1 else sorted(Path(".").glob("*.txt"))
    paths = [str(p) for p in paths]

    if not paths:
        print("Usage: python parse_citime.py file1.txt file2.txt ...")
        print("  Or place .txt files in the current directory and run without args.")
        sys.exit(1)

    all_records: list[dict] = []
    for path in paths:
        if not os.path.isfile(path):
            print(f"[WARN] File not found, skipping: {path}")
            continue
        records = parse_file(path)
        print(f"[INFO] {path}: {len(records)} benchmark run(s) parsed")
        all_records.extend(records)

    if not all_records:
        print("[ERROR] No C2 compile-time data found in any file.")
        sys.exit(1)

    summaries = aggregate(all_records)
    print_table(summaries)

    csv_out = "c2_compile_times.csv"
    write_csv(summaries, csv_out)


if __name__ == "__main__":
    main()