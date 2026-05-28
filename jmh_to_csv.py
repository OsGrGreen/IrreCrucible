#!/usr/bin/env python3
"""
jmh_to_csv.py
Convert JMH benchmark output into a grouped CSV file.

Usage:
    python jmh_to_csv.py <input_file> [output_file]

The input file should contain JMH benchmark lines of the form:
    <Package>.<BenchmarkNameSuffix>  thrpt  <warmups>  <score> ±  <error>  ops/s

Where Suffix is one of: Original, Nodesplitting, Dispatch
(case-insensitive). Any benchmark that has no Original counterpart is skipped.

Output columns:
    Benchmark, Baseline, Error Baseline, NodeSplit, Error NodeSplit,
    x NodeSplit, Dispatch, Error Dispatch, x Dispatch
"""

import re
import csv
import sys
from collections import defaultdict

# ── Patterns ──────────────────────────────────────────────────────────────────
# Matches lines like:
#   Some.Package.BenchmarkFooOriginal   thrpt   5   12345.678 ±  9.012  ops/s
LINE_RE = re.compile(
    r"^(?P<full_name>\S+)\s+thrpt\s+\d+\s+"
    r"(?P<score>[0-9]+\.[0-9]+)\s*±\s*(?P<error>[0-9]+\.[0-9]+)"
)

# Variant suffixes to recognise (order matters for stripping)
VARIANTS = {
    "original":       "original",
    "nodesplitting":  "nodesplit",
    "dispatch":       "dispatch",
}


def strip_variant(name: str) -> tuple[str, str | None]:
    """Return (base_name, variant_key) or (name, None) if no suffix matches."""
    lower = name.lower()
    for suffix, key in VARIANTS.items():
        if lower.endswith(suffix):
            return name[: -len(suffix)], key
    return name, None


def short_name(full_name: str) -> str:
    """Drop the package prefix, keep only the class.method part."""
    parts = full_name.rsplit(".", 1)
    return parts[-1] if len(parts) > 1 else full_name


def parse(path: str) -> dict[str, dict[str, tuple[float, float]]]:
    """
    Returns:
        { base_name: { variant_key: (score, error) } }
    """
    data: dict[str, dict[str, tuple[float, float]]] = defaultdict(dict)

    with open(path) as fh:
        for line in fh:
            line = line.strip()
            m = LINE_RE.match(line)
            if not m:
                continue

            full = m.group("full_name")
            score = float(m.group("score"))
            error = float(m.group("error"))

            # Extract the last component (method name) then strip variant
            method = short_name(full)
            base, variant = strip_variant(method)

            if variant is None:
                print(f"  [warn] unrecognised variant, skipping: {full}", file=sys.stderr)
                continue

            data[base][variant] = (score, error)

    return dict(data)


def to_rows(data: dict) -> list[dict]:
    rows = []
    for base, variants in sorted(data.items()):
        if "original" not in variants:
            print(f"  [warn] no Original for '{base}', skipping", file=sys.stderr)
            continue

        baseline_score, baseline_error = variants["original"]

        def ratio(key: str) -> str:
            if key in variants:
                return f"{variants[key][0] / baseline_score:.3f}"
            return ""

        def val(key: str, idx: int) -> str:
            if key in variants:
                return f"{variants[key][idx]:.3f}"
            return ""

        rows.append({
            "Benchmark":       base,
            "Baseline":        f"{baseline_score:.3f}",
            "Error Baseline":  f"{baseline_error:.3f}",
            "NodeSplit":       val("nodesplit", 0),
            "Error NodeSplit":  val("nodesplit", 1),
            "x NodeSplit":     ratio("nodesplit"),
            "Dispatch":        val("dispatch", 0),
            "Error Dispatch":  val("dispatch", 1),
            "x Dispatch":      ratio("dispatch"),
        })
    return rows


FIELDNAMES = [
    "Benchmark",
    "Baseline",
    "Error Baseline",
    "NodeSplit",
    "Error NodeSplit",
    "x NodeSplit",
    "Dispatch",
    "Error Dispatch",
    "x Dispatch",
]


def write_csv(rows: list[dict], path: str) -> None:
    with open(path, "w", newline="") as fh:
        writer = csv.DictWriter(fh, fieldnames=FIELDNAMES)
        writer.writeheader()
        writer.writerows(rows)


def main() -> None:
    if len(sys.argv) < 2:
        print(f"Usage: {sys.argv[0]} <input_file> [output_file]")
        sys.exit(1)

    input_path  = sys.argv[1]
    output_path = sys.argv[2] if len(sys.argv) > 2 else "benchmarks.csv"

    print(f"Parsing: {input_path}")
    data = parse(input_path)
    rows = to_rows(data)

    write_csv(rows, output_path)
    print(f"Written {len(rows)} row(s) → {output_path}")


if __name__ == "__main__":
    main()
