"""
parse_jit_log.py
----------------
Parses HotSpot C2 JIT compilation logs and extracts per-method statistics
into a CSV file.

Usage:
    python parse_jit_log.py <input.txt> [output.csv]

Output columns:
    benchmark_class   - JMH benchmark class  (e.g. GetFileSizes)
    benchmark_method  - JMH benchmark method (e.g. constantPropogateCIDispatch)
    compiled_method   - the JIT-compiled Java method name (e.g. constantPropogate)
    is_osr            - True/False, whether this was an OSR compilation
    phase_count       - total phase lines from 'parse' up to and including 'output'
    parse_lgw         - live_graph_walk of the 'parse' phase
    output_lgw        - live_graph_walk of the 'output' phase
    main_code_bytes   - size of main code section in bytes
    stub_code_bytes   - size of stub code section in bytes

State machine overview
----------------------
  IDLE
    │  # Benchmark: ...         → record benchmark name, stay IDLE
    │  [Parsing method: X ...   → create record, → PARSING
    │
  PARSING
    │  phase name='parse' ...   → record parse_lgw
    │  Optimizing: X            → → OPTIMIZING
    │  [Parsing method: X ...   → flush old, create new record
    │
  OPTIMIZING
    │  any phase line           → phase_count++, track last_lgw
    │  Compiled method (c2) ... → record compiled_method name + code sizes inline
    │  main code / stub code    → record sizes
    │  phase name='output' ...  → final last_lgw, → ASSEMBLY
    │  [Parsing method: X ...   → flush, → PARSING
    │
  ASSEMBLY  (post-output cleanup; catch straggler code-size lines)
    │  [Parsing method: X ...   → flush, → PARSING
    │  main code / stub code    → fill in if still missing
"""

import re
import csv
import sys
from pathlib import Path
from dataclasses import dataclass
from typing import Optional


# ---------------------------------------------------------------------------
# Patterns
# ---------------------------------------------------------------------------

# JMH benchmark header
# # Benchmark: com.OsGrGreen.IrreCrucible.GetFileSizes.constantPropogateCIDispatch
RE_JMH_BENCHMARK = re.compile(
    r"#\s+Benchmark:\s+com\.OsGrGreen\.IrreCrucible\.(?P<bclass>\w+)\.(?P<bmethod>\w+)"
)

# [Parsing method: constantPropogate (OSR: 1)
RE_PARSING = re.compile(
    r"\[Parsing method:\s+(?P<method>\w+)\s*(?:\(OSR:\s*(?P<osr>\d+)\))?"
)

# Optimizing: constantPropogate
RE_OPTIMIZING = re.compile(r"^Optimizing:\s+(?P<method>\w+)\s*$")

# Any phase line
RE_PHASE = re.compile(
    r"phase name='(?P<pname>[^']+)'\s+nodes='\d+'\s+live='\d+'\s+live_graph_walk='(?P<lgw>\d+)'"
)

# Compiled method (c2) line inside the assembly block
# e.g.: Compiled method (c2) 1478  842 %  4  com.OsGrGreen.IrreCrucible.LoopBenchmarks::constantPropogate @ 8 (25 bytes)
RE_COMPILED_METHOD = re.compile(
    r"Compiled method \(c2\).*?com\.OsGrGreen\.IrreCrucible\.\w+::(?P<method>\w+)"
)

# Memory size lines
RE_MAIN_CODE = re.compile(r"^\s*main code\s+\[.*?\]\s*=\s*(?P<size>\d+)")
RE_STUB_CODE = re.compile(r"^\s*stub code\s+\[.*?\]\s*=\s*(?P<size>\d+)")


# ---------------------------------------------------------------------------
# Record
# ---------------------------------------------------------------------------

@dataclass
class CompRecord:
    benchmark_class:  str = ""
    benchmark_method: str = ""
    compiled_method:  str = ""
    is_osr:           bool = False
    phase_count:      int = 0
    parse_lgw:        Optional[int] = None   # live_graph_walk of 'parse' phase
    output_lgw:       Optional[int] = None   # live_graph_walk of 'output' phase
    main_code_bytes:  Optional[int] = None
    stub_code_bytes:  Optional[int] = None


# ---------------------------------------------------------------------------
# Parser
# ---------------------------------------------------------------------------

class LogParser:
    IDLE       = "IDLE"
    PARSING    = "PARSING"
    OPTIMIZING = "OPTIMIZING"
    ASSEMBLY   = "ASSEMBLY"

    def __init__(self):
        self.state   = self.IDLE
        self.current: Optional[CompRecord] = None
        self.records: list[CompRecord] = []

        # Most-recently seen JMH benchmark (persists across compilations)
        self._cur_benchmark_class  = ""
        self._cur_benchmark_method = ""

    # ------------------------------------------------------------------
    def _flush(self):
        if self.current and self.current.compiled_method:
            self.records.append(self.current)
        self.current = None

    def _new_record(self, method: str, is_osr: bool) -> CompRecord:
        r = CompRecord()
        r.compiled_method   = method
        r.is_osr            = is_osr
        r.benchmark_class   = self._cur_benchmark_class
        r.benchmark_method  = self._cur_benchmark_method
        return r

    # ------------------------------------------------------------------
    def feed(self, line: str):
        s = line.strip()

        # JMH benchmark header can appear anywhere — always capture it.
        # Only update an open record's benchmark if it hasn't been set yet
        # (i.e. don't overwrite the benchmark that was current when parsing started).
        m_jmh = RE_JMH_BENCHMARK.search(s)
        if m_jmh:
            self._cur_benchmark_class  = m_jmh.group("bclass")
            self._cur_benchmark_method = m_jmh.group("bmethod")
            if self.current and not self.current.benchmark_class:
                self.current.benchmark_class  = self._cur_benchmark_class
                self.current.benchmark_method = self._cur_benchmark_method
            return

        # ── IDLE ──────────────────────────────────────────────────────
        if self.state == self.IDLE:
            m = RE_PARSING.search(s)
            if m:
                self._flush()
                osr = bool(m.group("osr") and int(m.group("osr")) > 0)
                self.current = self._new_record(m.group("method"), osr)
                self.state = self.PARSING
            return

        # ── PARSING ───────────────────────────────────────────────────
        if self.state == self.PARSING:
            # Capture the 'parse' phase live_graph_walk (appears before "Optimizing:")
            m_ph = RE_PHASE.search(s)
            if m_ph:
                if m_ph.group("pname") == "parse":
                    self.current.parse_lgw = int(m_ph.group("lgw"))
                    self.current.phase_count += 1
                return

            m_opt = RE_OPTIMIZING.match(s)
            if m_opt:
                self.state = self.OPTIMIZING
                return

            # New compilation starts before previous one finished properly
            m_new = RE_PARSING.search(s)
            if m_new:
                self._flush()
                osr = bool(m_new.group("osr") and int(m_new.group("osr")) > 0)
                self.current = self._new_record(m_new.group("method"), osr)
                # stay in PARSING
            return

        # ── OPTIMIZING ────────────────────────────────────────────────
        if self.state == self.OPTIMIZING:
            # New compilation block — save current and restart
            m_new = RE_PARSING.search(s)
            if m_new:
                self._flush()
                osr = bool(m_new.group("osr") and int(m_new.group("osr")) > 0)
                self.current = self._new_record(m_new.group("method"), osr)
                self.state = self.PARSING
                return

            # Assembly header — grab authoritative method name
            m_cm = RE_COMPILED_METHOD.search(s)
            if m_cm:
                self.current.compiled_method = m_cm.group("method")
                return

            # Code sizes (can appear inside the assembly block mid-OPTIMIZING)
            m_main = RE_MAIN_CODE.match(line)
            if m_main:
                self.current.main_code_bytes = int(m_main.group("size"))
                return

            m_stub = RE_STUB_CODE.match(line)
            if m_stub:
                self.current.stub_code_bytes = int(m_stub.group("size"))
                return

            # Phase lines
            m_ph = RE_PHASE.search(s)
            if m_ph:
                self.current.phase_count += 1
                lgw = int(m_ph.group("lgw"))

                if m_ph.group("pname") == "output":
                    self.current.output_lgw = lgw
                    self.state = self.ASSEMBLY

            return

        # ── ASSEMBLY ──────────────────────────────────────────────────
        if self.state == self.ASSEMBLY:
            m_new = RE_PARSING.search(s)
            if m_new:
                self._flush()
                osr = bool(m_new.group("osr") and int(m_new.group("osr")) > 0)
                self.current = self._new_record(m_new.group("method"), osr)
                self.state = self.PARSING
                return

            # Straggler code sizes
            if self.current.main_code_bytes is None:
                m_main = RE_MAIN_CODE.match(line)
                if m_main:
                    self.current.main_code_bytes = int(m_main.group("size"))
                    return

            if self.current.stub_code_bytes is None:
                m_stub = RE_STUB_CODE.match(line)
                if m_stub:
                    self.current.stub_code_bytes = int(m_stub.group("size"))
                    return

    # ------------------------------------------------------------------
    def finalize(self):
        self._flush()


# ---------------------------------------------------------------------------
# I/O helpers
# ---------------------------------------------------------------------------

FIELDS = [
    "benchmark_class",
    "benchmark_method",
    "compiled_method",
    "is_osr",
    "phase_count",
    "parse_lgw",
    "output_lgw",
    "main_code_bytes",
    "stub_code_bytes",
]


def parse_file(path: Path) -> list[CompRecord]:
    parser = LogParser()
    with path.open("r", encoding="utf-8", errors="replace") as fh:
        for line in fh:
            parser.feed(line)
    parser.finalize()
    return parser.records


def write_csv(records: list[CompRecord], path: Path):
    with path.open("w", newline="", encoding="utf-8") as fh:
        w = csv.DictWriter(fh, fieldnames=FIELDS)
        w.writeheader()
        for r in records:
            w.writerow({
                "benchmark_class":  r.benchmark_class,
                "benchmark_method": r.benchmark_method,
                "compiled_method":  r.compiled_method,
                "is_osr":           r.is_osr,
                "phase_count":      r.phase_count,
                "parse_lgw":        r.parse_lgw   if r.parse_lgw  is not None else "",
                "output_lgw":       r.output_lgw  if r.output_lgw is not None else "",
                "main_code_bytes":  r.main_code_bytes if r.main_code_bytes is not None else "",
                "stub_code_bytes":  r.stub_code_bytes if r.stub_code_bytes is not None else "",
            })


def print_table(records: list[CompRecord]):
    H = f"{'bmark_class':<20} {'bmark_method':<35} {'method':<25} {'osr':<5} " \
        f"{'phases':<7} {'parse_lgw':<10} {'out_lgw':<8} {'main':>6} {'stub':>6}"
    print(H)
    print("-" * len(H))
    for r in records:
        print(
            f"{r.benchmark_class:<20} {r.benchmark_method:<35} {r.compiled_method:<25} "
            f"{str(r.is_osr):<5} {r.phase_count:<7} "
            f"{str(r.parse_lgw) if r.parse_lgw is not None else 'N/A':<10} "
            f"{str(r.output_lgw) if r.output_lgw is not None else 'N/A':<8} "
            f"{str(r.main_code_bytes) if r.main_code_bytes is not None else 'N/A':>6} "
            f"{str(r.stub_code_bytes) if r.stub_code_bytes is not None else 'N/A':>6}"
        )


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------

def main():
    if len(sys.argv) < 2:
        print(__doc__)
        print("Usage: python parse_jit_log.py <input.txt> [output.csv]")
        sys.exit(1)

    input_path  = Path(sys.argv[1])
    output_path = Path(sys.argv[2]) if len(sys.argv) > 2 else input_path.with_suffix(".csv")

    if not input_path.exists():
        print(f"Error: file not found: {input_path}")
        sys.exit(1)

    records = parse_file(input_path)

    if not records:
        print("No compilation records found — check that the log format matches expectations.")
        sys.exit(0)

    write_csv(records, output_path)
    print(f"Wrote {len(records)} record(s) to {output_path}\n")
    print_table(records)


if __name__ == "__main__":
    main()