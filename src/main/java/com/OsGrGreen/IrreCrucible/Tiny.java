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
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import java.util.Random;
import java.util.Arrays;


@State(Scope.Benchmark)
public class Tiny {

     // Test with constant propogation since why does this not want to not OSR compile...

    // How it looks: 
    // Done with parsing `method`]: 
     // phase name='1' nodes='x' live='y' live_graph_walk='z' 
      // phase name='2' nodes='x' live='y' live_graph_walk='z' 
    // === C2 Compiled ===
    // Header info
    // OptoAssembly (ignore)
    // ----
    // --- Assembly ---
    // Compiled method (c2) num num num name (bytecode size)
    // total in heap
    // main code
    // stub code 

  public int iterations = 10_000;
  public Random r  = new Random();

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {
        "-XX:+PrintOpto",
        "-XX:+PrintOptoInlining",
        //"-XX:+PrintOptoStatistics",
        //"-XX:+PrintParseStatistics",
        "-XX:-Inline", 
        //"-XX:+CountOpts",
        //"-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=DispatchFixError.xml",
        //"-XX:+CIIrrDebug",
        //"-XX:+TraceBytecodesTruncated",
        //"-XX:+CIPrintTypeFlowCFGs",
        "-XX:+TraceOptoParse",
       // "-XX:+PrintCompilation", "-XX:+UnlockDiagnosticVMOptions", "-XX:+PrintInlining",
        //"-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/LoopBenchmarks.*",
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

   /*@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix", "-XX:+CountOpts", "-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"})
    public void PeelingStripMinTest1Nodesplitting(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }

        @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch", "-XX:+CountOpts", "-XX:+PrintIdealNodeCount", "-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"})
    public void PeelingStripMinTest1Dispatch(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CountOpts", "-XX:CompileCommand=printassembly,com/OsGrGreen/IrreCrucible/*.*"})
    public void PeelingStripMinTest1Original(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }*/

}
