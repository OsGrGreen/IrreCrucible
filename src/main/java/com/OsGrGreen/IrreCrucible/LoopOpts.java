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
  public class LoopOpts {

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


      public int iterations = 1_000;

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=cpNS.xml"})
      public void constantPropogateNodeSplitting(){ 
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.constantPropogate(path);
          assert(sum == target);
        }
      }


    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=urVecns.xml"})
      public void unrollAndVectorizeNodeSplitting(LoopState s){ 
        int target = s.sum64;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
          if (!path) assert(sum == target);
        }
      }

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=urns.xml"})
      public void fullyUnrollNodeSplitting(LoopState s){ 
        int target = s.sum16;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnroll(s.array, path);
          if (!path) assert(sum == target);
        }
      }

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=urcpns.xml"})
      public void fullyUnrollAndConstantPropogateNodeSplitting(){ 
        int target = 136;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
          if (!path) assert(sum == target);
        }
      }


    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=emns.xml"})
      public void emptyNodeSplitting(){ 
        int target = 0;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0  ? true : false;
          int sum = LoopBenchmarks.empty(path);
          assert(sum == target);
        }
    } 

    // Dispatcher 

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=cpDis.xml"})
      public void constantPropogateDispatcher(){  
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.constantPropogate(path);
          assert(sum == target);
        }
      }


    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=urvecdis.xml"})
      public void unrollAndVectorizeDispatcher(LoopState s){ 
        int target = s.sum64;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
          if (!path) assert(sum == target);
        }
      }


    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=urDis.xml"})
      public void fullyUnrollDispatcher(LoopState s){ 
        int target = s.sum16;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnroll(s.array, path);
          if (!path) assert(sum == target);
        }
      }

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=urcpDis.xml"})
      public void fullyUnrollAndConstantPropogateDispatcher(){   
        int target = 136;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
          if (!path) assert(sum == target);
        }
      }


    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch","-XX:PrintIdealGraphLevel=6", "-XX:PrintIdealGraphFile=emDis.xml"})
      public void emptyDispatcher(){ 
        int target = 0;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0  ? true : false;
          int sum = LoopBenchmarks.empty(path);
          assert(sum == target);
        }
    } 

    // Original benchmarks

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:PrintIdealGraphLevel=6"    , "-XX:PrintIdealGraphFile=cp.xml"})
      public void constantPropogateOriginal(){ 
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.constantPropogate(path);
          assert(sum == target);
        }
      }

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:PrintIdealGraphLevel=6"    , "-XX:PrintIdealGraphFile=urVec.xml"})
      public void unrollAndVectorizeOriginal(LoopState s){  
        int target = s.sum64;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
          if (!path) assert(sum == target);
        }
      }

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:PrintIdealGraphLevel=6"    , "-XX:PrintIdealGraphFile=ur.xml"})
      public void fullyUnrollOriginal(LoopState s){   
        int target = s.sum16;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnroll(s.array, path);
          if (!path) assert(sum == target);
        }
      }

    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:PrintIdealGraphLevel=6"    , "-XX:PrintIdealGraphFile=urcp.xml"})
      public void fullyUnrollAndConstantPropogateOriginal(){ 
        int target = 136;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
          if (!path) assert(sum == target);
        }
      }
    
    @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:PrintIdealGraphLevel=6"    , "-XX:PrintIdealGraphFile=em.xml"})
      public void emptyOriginal(){ 
        int target = 0;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0  ? true : false;
          int sum = LoopBenchmarks.empty(path);
          assert(sum == target);
        }
    } 
}
