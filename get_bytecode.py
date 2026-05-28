#!/usr/bin/env python3
"""
analyze_bytecode.py
-------------------
Analyzes Java .class files in a directory using `javap -c` to count
bytecode instructions per method, then outputs results to the CLI
and a CSV file.

Usage:
    python analyze_bytecode.py <directory> [--output <csv_file>]

Examples:
    python analyze_bytecode.py ./classes
    python analyze_bytecode.py ./classes --output results.csv
"""

import argparse
import csv
import os
import re
import subprocess
import sys
from dataclasses import dataclass, fields
from pathlib import Path


# ── Data model ────────────────────────────────────────────────────────────────

@dataclass
class MethodStats:
    class_file: str          # relative path to the .class file
    class_name: str          # decompiled class name reported by javap
    method_signature: str    # full method signature
    instruction_count: int   # number of bytecode instructions


# ── Parsing helpers ───────────────────────────────────────────────────────────

# Matches a bytecode instruction line, e.g.:
#   "         0: aload_0"
#   "        10: invokevirtual #2 // Method ..."
_INSTRUCTION_RE = re.compile(r"^\s+\d+:\s+\S+")

# Matches the class declaration line javap emits, e.g.:
#   "public class com/example/Foo"
#   "class Foo"
_CLASS_DECL_RE = re.compile(r"^(?:public\s+|protected\s+|private\s+)?(?:abstract\s+|final\s+)?(?:class|interface|enum)\s+(\S+)")

# Matches a method/constructor header inside javap -c output, e.g.:
#   "  public static void main(java.lang.String[]);"
#   "  Foo();"
_METHOD_HEADER_RE = re.compile(r"^  (?!Code:|LineNumber|LocalVariable|StackMap|Exception|flags:|Signature|Deprecated|RuntimeV)(\S.*\);)$")


def run_javap(class_file: Path) -> str | None:
    """Run `javap -c` on *class_file* and return its stdout, or None on error."""
    try:
        result = subprocess.run(
            ["javap", "-c", str(class_file)],
            capture_output=True,
            text=True,
        )
        if result.returncode != 0:
            print(f"  [WARN] javap failed for {class_file}: {result.stderr.strip()}", file=sys.stderr)
            return None
        return result.stdout
    except FileNotFoundError:
        print("[ERROR] 'javap' not found. Make sure the JDK is installed and on your PATH.", file=sys.stderr)
        sys.exit(1)


def parse_javap_output(output: str, class_file_path: str) -> list[MethodStats]:
    """
    Parse the output of `javap -c` and return one MethodStats per method.
    Strategy:
      - Track the current class name from the class declaration line.
      - Track the current method from method-header lines.
      - Count instruction lines between "Code:" and the next method/blank block.
    """
    stats: list[MethodStats] = []

    class_name = ""
    current_method: str | None = None
    in_code_block = False
    instruction_count = 0

    def flush_method():
        nonlocal current_method, instruction_count, in_code_block
        if current_method is not None:
            stats.append(MethodStats(
                class_file=class_file_path,
                class_name=class_name,
                method_signature=current_method,
                instruction_count=instruction_count,
            ))
        current_method = None
        instruction_count = 0
        in_code_block = False

    for line in output.splitlines():
        # Detect class declaration
        m = _CLASS_DECL_RE.match(line)
        if m:
            class_name = m.group(1)
            continue

        # Detect method header
        m = _METHOD_HEADER_RE.match(line)
        if m:
            flush_method()
            current_method = m.group(1).strip()
            continue

        # Detect start of Code block
        if line.strip() == "Code:":
            in_code_block = True
            continue

        # Count bytecode instructions inside a Code block
        if in_code_block and _INSTRUCTION_RE.match(line):
            instruction_count += 1

    # Flush the last method
    flush_method()
    return stats


# ── Main logic ────────────────────────────────────────────────────────────────

def collect_class_files(directory: Path) -> list[Path]:
    """Recursively find all .class files under *directory*."""
    return sorted(directory.rglob("*.class"))


def analyze_directory(directory: Path) -> list[MethodStats]:
    """Analyze every .class file in *directory* and return all MethodStats."""
    class_files = collect_class_files(directory)
    if not class_files:
        print(f"[WARN] No .class files found in '{directory}'.", file=sys.stderr)
        return []

    all_stats: list[MethodStats] = []
    for cf in class_files:
        rel = cf.relative_to(directory)
        print(f"Analyzing: {rel} ...", end=" ", flush=True)
        output = run_javap(cf)
        if output is None:
            print("skipped")
            continue
        method_stats = parse_javap_output(output, str(rel))
        print(f"{len(method_stats)} method(s) found")
        all_stats.extend(method_stats)

    return all_stats


def print_table(stats: list[MethodStats]) -> None:
    """Pretty-print results as an aligned table to stdout."""
    if not stats:
        print("\nNo results to display.")
        return

    # Column widths
    w_file  = max(len("Class File"),  max(len(s.class_file)         for s in stats))
    w_class = max(len("Class Name"),  max(len(s.class_name)         for s in stats))
    w_sig   = max(len("Method"),      max(len(s.method_signature)   for s in stats))
    w_ins   = max(len("Instructions"),max(len(str(s.instruction_count)) for s in stats))

    sep  = f"+-{'-'*w_file}-+-{'-'*w_class}-+-{'-'*w_sig}-+-{'-'*w_ins}-+"
    hdr  = f"| {'Class File':<{w_file}} | {'Class Name':<{w_class}} | {'Method':<{w_sig}} | {'Instructions':>{w_ins}} |"

    print(f"\n{'='*len(sep)}")
    print(" BYTECODE INSTRUCTION ANALYSIS")
    print(f"{'='*len(sep)}")
    print(sep)
    print(hdr)
    print(sep)
    for s in stats:
        print(f"| {s.class_file:<{w_file}} | {s.class_name:<{w_class}} | {s.method_signature:<{w_sig}} | {s.instruction_count:>{w_ins}} |")
    print(sep)
    print(f"\nTotal methods analyzed : {len(stats)}")
    print(f"Total instructions     : {sum(s.instruction_count for s in stats)}")
    # Top 5 methods by instruction count
    top5 = sorted(stats, key=lambda s: s.instruction_count, reverse=True)[:5]
    print("\nTop 5 methods by instruction count:")
    for i, s in enumerate(top5, 1):
        print(f"  {i}. [{s.instruction_count:>5}]  {s.class_name} :: {s.method_signature}")


def write_csv(stats: list[MethodStats], csv_path: Path) -> None:
    """Write all MethodStats rows to a CSV file."""
    with csv_path.open("w", newline="", encoding="utf-8") as f:
        writer = csv.DictWriter(f, fieldnames=[fd.name for fd in fields(MethodStats)])
        writer.writeheader()
        for s in stats:
            writer.writerow({
                "class_file":        s.class_file,
                "class_name":        s.class_name,
                "method_signature":  s.method_signature,
                "instruction_count": s.instruction_count,
            })
    print(f"\nCSV written to: {csv_path.resolve()}")


# ── Entry point ───────────────────────────────────────────────────────────────

def main() -> None:
    parser = argparse.ArgumentParser(
        description="Count bytecode instructions per method in Java .class files.",
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog=__doc__,
    )
    parser.add_argument(
        "directory",
        type=Path,
        help="Directory containing .class files (searched recursively).",
    )
    parser.add_argument(
        "--output", "-o",
        type=Path,
        default=Path("bytecode_analysis.csv"),
        metavar="CSV_FILE",
        help="Output CSV file path (default: bytecode_analysis.csv).",
    )
    args = parser.parse_args()

    if not args.directory.is_dir():
        print(f"[ERROR] '{args.directory}' is not a valid directory.", file=sys.stderr)
        sys.exit(1)

    print(f"Scanning '{args.directory.resolve()}' for .class files...\n")
    stats = analyze_directory(args.directory)

    print_table(stats)

    if stats:
        write_csv(stats, args.output)


if __name__ == "__main__":
    main()
