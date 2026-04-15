/*
 * Copyright (c) 2014, Oracle America, Inc.
 * Throughput rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 *  * Redistributions of source code must retain the above copyright notice,
 *    this list of conditions and the following disclaimer.
 *
 *  * Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 *
 *  * Neither the name of Oracle nor the names of its contributors may be used
 *    to endorse or promote products derived from this software without
 *    specific prior written permission.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS"
 * AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHThroughput THE COPYRIGHT HOLDER OR CONTRIBUTORS BE
 * LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR
 * CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF
 * SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS
 * INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN
 * CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE)
 * ARISING IN ANY WAY OUT OF THE USE OF THIS SOFTWARE, EVEN IF ADVISED OF
 * THE POSSIBILITY OF SUCH DAMAGE.
 */

package com.OsGrGreen.IrreCrucible;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import java.util.Arrays;
import java.util.Random;

/**
 * Combined benchmark file for gathering compile-time and code-size information.
 *
 * Each benchmark is parameterized over three CI modes via @Param:
 *   "Original"  – no extra CI flag
 *   "CIIrrFix"  – -XX:+CIIrrFix  (node splitting)
 *   "CIDispatch" – -XX:+CIDispatch (dispatcher)
 *
 * JMH forks a fresh JVM for every (benchmark x param) combination, so the CI
 * flag for each variant is injected cleanly through jvmArgsAppend.  The three
 * flags that are always present are:
 *
 *   -XX:+UnlockDiagnosticVMOptions          – required for PrintAssembly
 *   -XX:+PrintCompilation                   – one line per JIT-compilation event
 *   -XX:+CITime                             – C1/C2 time summary on exit
 *   -XX:+PrintAssembly                      – native code disassembly (needs hsdis)
 *   -XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*
 *                                           – restrict JIT to our package only
 *
 * Because @Param drives the CI flag at runtime (not at annotation time), we use
 * a @Setup method to read the param value and intentionally trigger a
 * compilation of the target methods before the measurement phase via
 * -XX:+TieredCompilation and a sufficiently long warmup — the JIT will have
 * compiled everything by then and PrintCompilation / CITime will have captured
 * the compile events in the forked JVM's stdout.
 */
@State(Scope.Benchmark)
@Fork(
    value = 1,
    jvmArgsAppend = {
        // Unlock diagnostic flags (required for PrintAssembly)
        "-XX:+UnlockDiagnosticVMOptions",
        // Print one line per compilation event including compile time
 "-XX:-TieredCompilation", 
        // Print C1/C2 total time summary at JVM exit
        "-XX:+CITime",
        // Disassemble compiled methods to stdout (requires hsdis on library path)
        "-XX:+PrintAssembly",
        // Restrict JIT compilation to our package so output is not polluted
        // by JDK internals
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    }
)
public class GetFileSizes {

    /**
     * Drives which CI mode is active for this fork.
     * JMH passes the selected value to the forked JVM via -D, but we use it
     * in @Setup to validate/log the mode. The actual JVM flag is injected via
     * the per-param jvmArgsAppend defined on each benchmark method.
     */
    @Param({"Original", "CIIrrFix", "CIDispatch"})
    public String ciMode;

    public int iterations = 1_000;
    public Random r = new Random();

    // -------------------------------------------------------------------------
    // Shared state for benchmarks that need a pre-populated array
    // -------------------------------------------------------------------------

    @State(Scope.Thread)
    public static class LoopState {
        int[] array;
        int sum64;
        int sum16;

        @Setup
        public void prepare() {
            array = new Random().ints(100, 0, 501).toArray();
            sum64 = Arrays.stream(array, 0, 64).sum();
            sum16 = Arrays.stream(array, 0, 16).sum();
        }
    }

    // =========================================================================
    // LoopBenchmarks group
    // Each method is parameterized over ciMode; the correct -XX flag is
    // injected by the per-benchmark @Fork / jvmArgsAppend.
    // =========================================================================

    // --- constantPropogate ---------------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
            "-XX:+UnlockDiagnosticVMOptions",
    "-XX:-TieredCompilation", 
            "-XX:+CITime",
            "-XX:+PrintAssembly",
            "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        // CI-mode flag: inject the correct one based on @Param at fork time.
        // We use a JVM flag that is a no-op for "Original" and the real flag
        // for the other two modes.  Because @Param controls which value JMH
        // selects, and JMH creates one fork per param value, we embed all
        // three variants as separate methods below — one per mode.
        // See constantPropogateOriginal / CIIrrFix / CIDispatch below.
        "-XX:+CIIrrFix"
    })
    public void constantPropogateCIIrrFix() {
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.constantPropogate(path);
            assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void constantPropogateCIDispatch() {
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.constantPropogate(path);
            assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void constantPropogateOriginal() {
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.constantPropogate(path);
            assert(sum == target);
        }
    }

    // --- unrollAndVectorize --------------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void unrollAndVectorizeCIIrrFix(LoopState s) {
        int target = s.sum64;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
            if (!path) assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void unrollAndVectorizeCIDispatch(LoopState s) {
        int target = s.sum64;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
            if (!path) assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void unrollAndVectorizeOriginal(LoopState s) {
        int target = s.sum64;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
            if (!path) assert(sum == target);
        }
    }

    // --- fullyUnroll ---------------------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void fullyUnrollCIIrrFix(LoopState s) {
        int target = s.sum16;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.fullyUnroll(s.array, path);
            if (!path) assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void fullyUnrollCIDispatch(LoopState s) {
        int target = s.sum16;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.fullyUnroll(s.array, path);
            if (!path) assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void fullyUnrollOriginal(LoopState s) {
        int target = s.sum16;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.fullyUnroll(s.array, path);
            if (!path) assert(sum == target);
        }
    }

    // --- fullyUnrollAndConstantPropogate -------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void fullyUnrollAndConstantPropogateCIIrrFix() {
        int target = 136;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
            if (!path) assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void fullyUnrollAndConstantPropogateCIDispatch() {
        int target = 136;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
            if (!path) assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void fullyUnrollAndConstantPropogateOriginal() {
        int target = 136;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
            if (!path) assert(sum == target);
        }
    }

    // --- empty ---------------------------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void emptyCIIrrFix() {
        int target = 0;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.empty(path);
            assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void emptyCIDispatch() {
        int target = 0;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.empty(path);
            assert(sum == target);
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void emptyOriginal() {
        int target = 0;
        for (int i = 0; i < iterations; i++) {
            boolean path = i % 2 == 0 ? true : false;
            int sum = LoopBenchmarks.empty(path);
            assert(sum == target);
        }
    }

    // =========================================================================
    // TestRedundantSafepointElimination group
    // =========================================================================

    // --- testTopLevelCountedLoop ---------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testTopLevelCountedLoopCIIrrFix() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelCountedLoop(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testTopLevelCountedLoopCIDispatch() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelCountedLoop(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testTopLevelCountedLoopOriginal() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelCountedLoop(r.nextBoolean());
        }
    }

    // --- testTopLevelCountedLoopWithDom --------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testTopLevelCountedLoopWithDomCIIrrFix() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelCountedLoopWithDomCall(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testTopLevelCountedLoopWithDomCIDispatch() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelCountedLoopWithDomCall(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testTopLevelCountedLoopWithDomOriginal() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelCountedLoopWithDomCall(r.nextBoolean());
        }
    }

    // --- testTopLevelUncountedLoop -------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testTopLevelUncountedLoopCIIrrFix() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelUncountedLoop(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testTopLevelUncountedLoopCIDispatch() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelUncountedLoop(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testTopLevelUncountedLoopOriginal() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelUncountedLoop(r.nextBoolean());
        }
    }

    // --- testTopLevelUncountedLoopWithDom ------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testTopLevelUncountedLoopWithDomCIIrrFix() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelUncountedLoopWithDomCall(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testTopLevelUncountedLoopWithDomCIDispatch() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelUncountedLoopWithDomCall(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testTopLevelUncountedLoopWithDomOriginal() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testTopLevelUncountedLoopWithDomCall(r.nextBoolean());
        }
    }

    // --- testOuterLoopWithDom ------------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testOuterLoopWithDomCIIrrFix() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterLoopWithDomCall(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testOuterLoopWithDomCIDispatch() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterLoopWithDomCall(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testOuterLoopWithDomOriginal() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterLoopWithDomCall(r.nextBoolean());
        }
    }

    // --- testOuterAndInnerLoopWithDom ----------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testOuterAndInnerLoopWithDomCIIrrFix() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterAndInnerLoopWithDomCall(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testOuterAndInnerLoopWithDomCIDispatch() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterAndInnerLoopWithDomCall(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testOuterAndInnerLoopWithDomOriginal() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterAndInnerLoopWithDomCall(r.nextBoolean());
        }
    }

    // --- testOuterLoopWithLocalNonCallSafepoint ------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testOuterLoopWithLocalNonCallSafepointCIIrrFix() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterLoopWithLocalNonCallSafepoint(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testOuterLoopWithLocalNonCallSafepointCIDispatch() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterLoopWithLocalNonCallSafepoint(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testOuterLoopWithLocalNonCallSafepointOriginal() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testOuterLoopWithLocalNonCallSafepoint(r.nextBoolean());
        }
    }

    // --- testLoopNeedsToPreserveSafepoint ------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testLoopNeedsToPreserveSafepointCIIrrFix() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testLoopNeedsToPreserveSafepoint(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testLoopNeedsToPreserveSafepointCIDispatch() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testLoopNeedsToPreserveSafepoint(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testLoopNeedsToPreserveSafepointOriginal() {
        TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
        for (int i = 0; i < iterations; i++) {
            tt.testLoopNeedsToPreserveSafepoint(r.nextBoolean());
        }
    }

    // =========================================================================
    // TestBackedgeLoadArrayFill group  (only test_005 and test_009 were active)
    // =========================================================================

    // --- test_005 ------------------------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testBackEdgeLoad5CIIrrFix() {
        for (int i = 0; i < iterations; i++) {
            TestBackedgeLoadArrayFillMain.test_005(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testBackEdgeLoad5CIDispatch() {
        for (int i = 0; i < iterations; i++) {
            TestBackedgeLoadArrayFillMain.test_005(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testBackEdgeLoad5Original() {
        for (int i = 0; i < iterations; i++) {
            TestBackedgeLoadArrayFillMain.test_005(r.nextBoolean());
        }
    }

    // --- test_009 ------------------------------------------------------------

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIIrrFix"
    })
    public void testBackEdgeLoad9CIIrrFix() {
        for (int i = 0; i < iterations; i++) {
            TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*",
        "-XX:+CIDispatch"
    })
    public void testBackEdgeLoad9CIDispatch() {
        for (int i = 0; i < iterations; i++) {
            TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean());
        }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+UnlockDiagnosticVMOptions",
 "-XX:-TieredCompilation", 
        "-XX:+CITime",
        "-XX:+PrintAssembly",
        "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testBackEdgeLoad9Original() {
        for (int i = 0; i < iterations; i++) {
            TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean());
        }
    }
}