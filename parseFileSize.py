import re
import sys
from dataclasses import dataclass, field
from typing import Optional

TARGET_PACKAGE = "com.OsGrGreen.IrreCrucible."
TARGET_PREFIX = "com.OsGrGreen.IrreCrucible.GetFileSizes."


@dataclass
class CompiledMethod:
    compiler: str
    compile_id: int
    name: str
    benchmark: str
    is_osr: bool
    bytecode_size: Optional[int]
    total_size: int = 0
    main_code: int = 0
    stub_code: int = 0
    oops: int = 0
    metadata: int = 0
    scopes_data: int = 0
    scopes_pcs: int = 0
    relocation: int = 0
    dependencies: int = 0


@dataclass  
class CITimeSummary:
    nmethod_code_size: Optional[int] = None
    nmethod_total_size: Optional[int] = None
    total_compiled_methods: Optional[int] = None
    total_compiled_bytecodes: Optional[int] = None

def parse_jmh_output(text: str) -> tuple[list[CompiledMethod], CITimeSummary]:
    methods = []
    summary = CITimeSummary()

    benchmark_pattern = re.compile(r'# Benchmark:\s+(.+)')
    current_benchmark = "Unknown"


    # Match "Compiled method" header lines
    # e.g.: Compiled method (c2) 475   47 %           com.Foo::bar @ 8 (25 bytes)
    # e.g.: Compiled method (n/a) 64    1     n       java.lang.invoke.MethodHandle::linkToStatic(...)... (native)
    header_pattern = re.compile(
        r'Compiled method \((\S+)\)\s+(\d+)\s+(\d+)\s+'   # (compiler) timestamp compile_id
        r'(\S+)\s+'                                         # flags (%, n, etc.)
        r'([\w./\$<>]+::[\w<>\[\]()/$;]+)'                # method name
        r'(?:\s*@\s*\d+)?'                                  # optional @ offset (OSR)
        r'(?:\s+\((\d+) bytes\))?'                         # optional (N bytes)
    )

    # Match size breakdown lines like:
    #  main code      [0x...,0x...] = 216
    size_line_pattern = re.compile(
        r'^\s+(main code|stub code|oops|metadata|scopes data|scopes pcs|relocation|dependencies|'
        r'total in heap|mutable data|immutable data)\s+\[.*?\]\s*=\s*(\d+)'
    )

    # Match "nmethod code size" summary lines
    nmethod_code_pattern = re.compile(r'nmethod code size\s*:\s*(\d+) bytes')
    nmethod_total_pattern = re.compile(r'nmethod total size\s*:\s*(\d+) bytes')
    total_methods_pattern = re.compile(r'Total compiled methods\s*:\s*(\d+) methods')
    total_bytecodes_pattern = re.compile(r'Total compiled bytecodes\s*:\s*(\d+) bytes')

    current: Optional[CompiledMethod] = None

    for line in text.splitlines():
        m = benchmark_pattern.search(line)
        if m:
            current_benchmark = m.group(1).strip()

            if current_benchmark.startswith(TARGET_PREFIX):
                current_benchmark = current_benchmark[len(TARGET_PREFIX):]
            continue

        # Check for CITime summary lines
        m = nmethod_code_pattern.search(line)
        if m:
            summary.nmethod_code_size = int(m.group(1))
            continue

        m = nmethod_total_pattern.search(line)
        if m:
            summary.nmethod_total_size = int(m.group(1))
            continue

        m = total_methods_pattern.search(line)
        if m:
            summary.total_compiled_methods = int(m.group(1))
            continue

        m = total_bytecodes_pattern.search(line)
        if m:
            summary.total_compiled_bytecodes = int(m.group(1))
            continue

        # Check for new compiled method header
        m = header_pattern.search(line)
        if m:
            compiler   = m.group(1)
            compile_id = int(m.group(3))
            flags      = m.group(4)
            name       = m.group(5)
            byte_size  = int(m.group(6)) if m.group(6) else None
            is_osr     = "%" in flags

            if not name.startswith(TARGET_PACKAGE):
                current = None
                continue

            current = CompiledMethod(
                compiler=compiler,
                compile_id=compile_id,
                name=name,
                benchmark=current_benchmark,
                is_osr=is_osr,
                bytecode_size=byte_size,
            )

            methods.append(current)


            continue

        # Check for size breakdown lines belonging to current method
        if current is not None:
            m = size_line_pattern.match(line)
            if m:
                section = m.group(1).strip()
                size    = int(m.group(2))
                if section == "total in heap":
                    current.total_size = size
                elif section == "main code":
                    current.main_code = size
                elif section == "stub code":
                    current.stub_code = size
                elif section == "oops":
                    current.oops = size
                elif section == "metadata":
                    current.metadata = size
                elif section == "scopes data":
                    current.scopes_data = size
                elif section == "scopes pcs":
                    current.scopes_pcs = size
                elif section == "relocation":
                    current.relocation = size
                elif section == "dependencies":
                    current.dependencies = size

    return methods, summary


def print_report(methods: list[CompiledMethod], summary: CITimeSummary):
    print("=" * 90)
    print("PER-METHOD CODE SIZES")
    print("=" * 90)
    print(f"{'ID':>5} {'Compiler':<6} {'Benchmark':<45} {'Main':>8} Method")
    print("-" * 90)

    total_main = 0
    for m in methods:
        osr_flag   = "OSR" if m.is_osr else ""
        byte_str   = str(m.bytecode_size) if m.bytecode_size is not None else "native"
        total_main += m.main_code
        print(f"{m.compile_id:>5} {m.compiler:<6} {m.benchmark[:45]:<45} {m.main_code:>8} {m.name}")


    print("-" * 90)
    print(f"{'':>5}  {'':6}  {'':4}  {'':>9}  {total_main:>10}  {'':>6}  {'':>8}  TOTAL MAIN CODE")

    print()
    print("=" * 90)
    print("CITIME SUMMARY")
    print("=" * 90)
    if summary.total_compiled_methods is not None:
        print(f"  Total compiled methods  : {summary.total_compiled_methods}")
    if summary.total_compiled_bytecodes is not None:
        print(f"  Total compiled bytecodes: {summary.total_compiled_bytecodes} bytes")
    if summary.nmethod_code_size is not None:
        print(f"  nmethod code size       : {summary.nmethod_code_size} bytes")
    if summary.nmethod_total_size is not None:
        print(f"  nmethod total size      : {summary.nmethod_total_size} bytes")

    # Breakdown by compiler tier
    print()
    print("Breakdown by compiler:")
    by_compiler: dict[str, list[CompiledMethod]] = {}
    for m in methods:
        by_compiler.setdefault(m.compiler, []).append(m)
    for compiler, ms in sorted(by_compiler.items()):
        code  = sum(x.main_code for x in ms)
        total = sum(x.total_size for x in ms)
        print(f"  {compiler:<6}: {len(ms):>4} methods, "
              f"{code:>8} bytes main code, {total:>8} bytes total")


if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python parseFileSize.py <output_file>")
        sys.exit(1)

    with open(sys.argv[1], "r") as f:
        text = f.read()

    methods, summary = parse_jmh_output(text)
    print_report(methods, summary)