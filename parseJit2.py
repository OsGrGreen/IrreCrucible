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

Filtering:
    Only records where the 'Compiled method (c2)' assembly line contains
    'com.OsGrGreen.IrreCrucible' are written to the CSV.
    Records without both main/stub code sizes are also dropped.
"""

import re
import csv
import sys
from pathlib import Path
from dataclasses import dataclass
from typing import Optional

TARGET_PKG = "com.OsGrGreen.IrreCrucible"

# ---------------------------------------------------------------------------
# Patterns
# ---------------------------------------------------------------------------

RE_JMH_BENCHMARK = re.compile(
    r"#\s+Benchmark:\s+com\.OsGrGreen\.IrreCrucible\.(?P<bclass>\w+)\.(?P<bmethod>\w+)"
)

RE_PARSING = re.compile(
    r"(?:\[Parsing method:\s*(?P<m1>\w+)\s*(?:\(OSR:\s*(?P<osr>\d+)\))?)"
    r"|(?:Optimizing:\s*(?P<m2>\w+))"
    r"|(?:method:\s*'(?P<m3>\w+)'\s+phase name='parse')"
)

RE_OPTIMIZING = re.compile(r"^Optimizing:\s+(?P<method>\w+)\s*$")

RE_OSR = re.compile(r"\(OSR:\s*(\d+)\)")

RE_PHASE = re.compile(
    r"(?:method:\s*'(?P<method>[^']+)'\s+)?"
    r"phase name='(?P<pname>[^']+)'\s+"
    r"nodes='\d+'\s+live='\d+'\s+live_graph_walk='(?P<lgw>\d+)'"
)

# Matches only if the package is correct — this is our package filter

RE_COMPILED_METHOD = re.compile(
    r"Compiled method \((?:c1|c2)\)"
    r".*?(?P<osr>%\s*)?"                  # optional OSR marker
    r"\d+\s+"
    + re.escape(TARGET_PKG) +
    r"\.(?P<cls>\w+)::(?P<method>\w+)"
    r"(?:\s+@\s*(?P<bci>\d+))?"          # optional OSR bci
)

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
    parse_lgw:        Optional[int] = None
    output_lgw:       Optional[int] = None
    main_code_bytes:  Optional[int] = None
    stub_code_bytes:  Optional[int] = None
    in_package:       bool = False   # True when Compiled method line matched target pkg

    def is_complete(self) -> bool:
        return (
            self.in_package
            and self.main_code_bytes is not None
            and self.stub_code_bytes is not None
        )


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
        self._cur_benchmark_class  = ""
        self._cur_benchmark_method = ""

    def _flush(self):
        if self.current and self.current.compiled_method and self.current.is_complete():
            self.records.append(self.current)
        self.current = None

    def _extract_parse_method(self, m) -> str:
        return m.group("m1") or m.group("m2") or m.group("m3")

    def _extract_osr(self, s: str) -> bool:
        m = RE_OSR.search(s)
        return bool(m and int(m.group(1)) > 0)

    def _consume_phase(self, s: str):
        if not self.current:
            return

        m_ph = RE_PHASE.search(s)
        if not m_ph:
            return

        phase_method = m_ph.group("method")

        if phase_method is not None and phase_method != self.current.compiled_method:
            return

        pname = m_ph.group("pname")
        lgw = int(m_ph.group("lgw"))

        self.current.phase_count += 1

        if pname == "parse":
            self.current.parse_lgw = lgw

        if pname == "output":
            self.current.output_lgw = lgw
            self.state = self.ASSEMBLY

    def _new_record(self, method: str, is_osr: bool) -> CompRecord:
        r = CompRecord()
        r.compiled_method  = method
        r.is_osr           = is_osr
        r.benchmark_class  = self._cur_benchmark_class
        r.benchmark_method = self._cur_benchmark_method
        return r

    def feed(self, line: str):
        s = line.strip()

        # JMH benchmark header — capture but don't overwrite an open record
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
                method = self._extract_parse_method(m)
                osr = self._extract_osr(s)
                self.current = self._new_record(method, osr)
                self.state = self.PARSING

                # <-- NEW
                self._consume_phase(s)
            return

        # ── PARSING ───────────────────────────────────────────────────
        if self.state == self.PARSING:
            m_ph = RE_PHASE.search(s)
            if m_ph:
                phase_method = m_ph.group("method")

                # Only count phases that belong to the current method
                if phase_method is None or phase_method == self.current.compiled_method:
                    if m_ph.group("pname") == "parse":
                        self.current.parse_lgw = int(m_ph.group("lgw"))
                    self.current.phase_count += 1
                return

            if RE_OPTIMIZING.match(s):
                self.state = self.OPTIMIZING
                return

            m_new = RE_PARSING.search(s)
            if m_new:
                self._flush()
                method = self._extract_parse_method(m_new)
                osr = self._extract_osr(s)
                self.current = self._new_record(method, osr)
                self.state = self.PARSING

                # <-- NEW
                self._consume_phase(s)
                return


        # ── OPTIMIZING ────────────────────────────────────────────────
        if self.state == self.OPTIMIZING:
            # New compilation block
            m_new = RE_PARSING.search(s)
            if m_new:
                self._flush()
                method = self._extract_parse_method(m_new)
                osr = self._extract_osr(s)
                self.current = self._new_record(method, osr)
                self.state = self.PARSING

                # <-- NEW
                self._consume_phase(s)
                return

            # Package-filtered assembly header
            m_cm = RE_COMPILED_METHOD.search(s)
            if m_cm:
                self.current.compiled_method = m_cm.group("method")
                self.current.in_package = True

                # OSR if either '%' exists OR '@ <bci>' exists
                if m_cm.group("osr") or m_cm.group("bci"):
                    self.current.is_osr = True

                return

            # Code sizes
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
                phase_method = m_ph.group("method")

                # Only use phases belonging to current method
                if phase_method is None or phase_method == self.current.compiled_method:
                    self.current.phase_count += 1

                    if m_ph.group("pname") == "output":
                        self.current.output_lgw = int(m_ph.group("lgw"))
                        self.state = self.ASSEMBLY
                return

        # ── ASSEMBLY ──────────────────────────────────────────────────
        if self.state == self.ASSEMBLY:
            m_new = RE_PARSING.search(s)
            if m_new:
                self._flush()
                method = self._extract_parse_method(m_new)
                osr = self._extract_osr(s)
                self.current = self._new_record(method, osr)
                self.state = self.PARSING

                # <-- NEW
                self._consume_phase(s)
                return

            # Catch any straggler code sizes after output (shouldn't happen per
            # the real log, but kept for robustness)
            if self.current.main_code_bytes is None:
                m_main = RE_MAIN_CODE.match(line)
                if m_main:
                    self.current.main_code_bytes = int(m_main.group("size"))
                    return

            if self.current.stub_code_bytes is None:
                m_stub = RE_STUB_CODE.match(line)
                if m_stub:
                    self.current.stub_code_bytes = int(m_stub.group("size"))

    def finalize(self):
        self._flush()


# ---------------------------------------------------------------------------
# I/O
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

def deduplicate_records(records: list[CompRecord]) -> list[CompRecord]:
    seen = set()
    unique = []

    for r in records:
        key = (
            r.benchmark_class,
            r.benchmark_method,
            r.compiled_method,
            r.is_osr,
            r.phase_count,
            r.parse_lgw,
            r.output_lgw,
            r.main_code_bytes,
            r.stub_code_bytes,
        )

        if key not in seen:
            seen.add(key)
            unique.append(r)

    return unique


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
                "parse_lgw":        r.parse_lgw       if r.parse_lgw       is not None else "",
                "output_lgw":       r.output_lgw      if r.output_lgw      is not None else "",
                "main_code_bytes":  r.main_code_bytes  if r.main_code_bytes  is not None else "",
                "stub_code_bytes":  r.stub_code_bytes  if r.stub_code_bytes  is not None else "",
            })


def print_table(records: list[CompRecord]):
    H = (f"{'bmark_class':<20} {'bmark_method':<35} {'method':<42} {'osr':<5} "
         f"{'phases':<7} {'parse_lgw':<10} {'out_lgw':<8} {'main':>6} {'stub':>6}")
    print(H)
    print("-" * len(H))
    for r in records:
        print(
            f"{r.benchmark_class:<20} {r.benchmark_method:<35} {r.compiled_method:<42} "
            f"{str(r.is_osr):<5} {r.phase_count:<7} "
            f"{str(r.parse_lgw)  if r.parse_lgw  is not None else 'N/A':<10} "
            f"{str(r.output_lgw) if r.output_lgw is not None else 'N/A':<8} "
            f"{str(r.main_code_bytes) if r.main_code_bytes is not None else 'N/A':>6} "
            f"{str(r.stub_code_bytes) if r.stub_code_bytes is not None else 'N/A':>6}"
        )


# ---------------------------------------------------------------------------
# Main
# ---------------------------------------------------------------------------

def main():
    if len(sys.argv) < 2:
        print("Usage: python parse_jit_log.py <input.txt> [output.csv]")
        sys.exit(1)

    input_path  = Path(sys.argv[1])
    output_path = Path(sys.argv[2]) if len(sys.argv) > 2 else input_path.with_suffix(".csv")

    if not input_path.exists():
        print(f"Error: file not found: {input_path}")
        sys.exit(1)

    records = deduplicate_records(parse_file(input_path))

    if not records:
        print(f"No records found for package '{TARGET_PKG}' with both code sizes present.")
        sys.exit(0)

    write_csv(records, output_path)
    print(f"Wrote {len(records)} record(s) to {output_path}\n")
    print_table(records)


if __name__ == "__main__":
    main()