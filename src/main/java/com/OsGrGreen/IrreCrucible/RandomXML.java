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
public class RandomXML {

    public int iterations = 1_000;
    public Random r = new Random();

////// Nodesplitting

        @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void PeelingStripMinTest1Node(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestOverunrollingTest1Node(){ 
      for (int i = 0; i < iterations; i++) {
        for (int j = 0; j < 42; j++) {
            TestOverunrolling.test1(j, r.nextBoolean());
          }
      }
    }

       
    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestBackEdgeLoadTest6Node(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_006(r.nextBoolean()); 
      }
    }
   
    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestBackEdgeLoadTest8Node(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_008(null, r.nextBoolean()); 
      }
    }


        @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleNode6() {
      IrreducibleBenchmark6.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleNode16() {
      IrreducibleBenchmark16.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleNode33() {
      IrreducibleBenchmark33.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleNode36() {
      IrreducibleBenchmark36.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIIrrFix","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleNode38() {
      IrreducibleBenchmark38.meth_2();
    }

////// Dispatch


        @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
         "-XX:+CIDispatch", "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void PeelingStripMinTest1Dispatch(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
         "-XX:+CIDispatch", "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestOverunrollingTest1Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        for (int j = 0; j < 42; j++) {
            TestOverunrolling.test1(j, r.nextBoolean());
          }
      }
    }

       
    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
         "-XX:+CIDispatch", "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestBackEdgeLoadTest6Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_006(r.nextBoolean()); 
      }
    }
   
    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
         "-XX:+CIDispatch", "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestBackEdgeLoadTest8Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_008(null, r.nextBoolean()); 
      }
    }


        @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
         "-XX:+CIDispatch", "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleDispatch6() {
      IrreducibleBenchmark6.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
         "-XX:+CIDispatch","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleDispatch16() {
      IrreducibleBenchmark16.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
         "-XX:+CIDispatch","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleDispatch33() {
      IrreducibleBenchmark33.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
         "-XX:+CIDispatch","-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleDispatch36() {
      IrreducibleBenchmark36.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CIDispatch", "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleDispatch38() {
      IrreducibleBenchmark38.meth_2();
    }


////// Baseline
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void testBackEdgeLoad9Original() {
        for (int i = 0; i < iterations; i++) {
            TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean());
        }
    }

        @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void PeelingStripMinTest1Original(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestOverunrollingTest1Original(){ 
      for (int i = 0; i < iterations; i++) {
        for (int j = 0; j < 42; j++) {
            TestOverunrolling.test1(j, r.nextBoolean());
          }
      }
    }

       
    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestBackEdgeLoadTest6Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_006(r.nextBoolean()); 
      }
    }
   
    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void TestBackEdgeLoadTest8Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_008(null, r.nextBoolean()); 
      }
    }


        @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleBase6() {
      IrreducibleBenchmark6.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleBase16() {
      IrreducibleBenchmark16.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleBase33() {
      IrreducibleBenchmark33.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleBase36() {
      IrreducibleBenchmark36.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {
        "-XX:+CountOpts", "-XX:-Inline", "-XX:+PrintIdealNodeCount","-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"
    })
    public void irreducibleBase38() {
      IrreducibleBenchmark38.meth_2();
    }
}