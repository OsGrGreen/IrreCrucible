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
  public class DispatchBranch {

    @State(Scope.Benchmark)
      public static class LoopState {
        int[] array = new int[iterations];

        @Setup
          public void prepare() {
            Random r = new Random();
            switch(path) {
              case "Only one": 
                Arrays.fill(array, r.nextInt(5));
                for (int i = 0; i < iterations / 1000; i++) {
                  array[i] = i % 5;
                }
                break;

              case "Two random":
                for (int i = 0; i < array.length; i++){
                  array[i] = r.nextInt(2);
                }
                for (int i = 0; i < iterations / 1000; i++) {
                  array[i] = i % 5;
                }
                break;

              case "Three random":  
                for (int i = 0; i < array.length; i++){
                  array[i] = r.nextInt(3);
                }

                for (int i = 0; i < iterations / 1000; i++) {
                  array[i] = i % 5;
                }
                break;

              case "Four random":  
                for (int i = 0; i < array.length; i++){
                  array[i] = r.nextInt(4);
                }

                for (int i = 0; i < iterations / 1000; i++) {
                  array[i] = i % 5;
                }
                break;

              default: 
                for (int i = 0; i < array.length; i++){
                  array[i] = r.nextInt(5);
                }

                for (int i = 0; i < iterations / 1000; i++) {
                  array[i] = i % 5;
                }
            }
          }
      }


    @Param({"Only one", "Two random", "Three random", "Four random", "All random"})
    public static String path;
    public static int iterations = 10_000;



      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
      public int DispatchPrediction(LoopState s){ 
        int target = 0;
        for (int i = 0; i < iterations / 100; i++) {
          int path = s.array[i]; 
          int sum = DispatchBenchmarks.testDispatch(path, iterations);
          target += sum;
        }
        return target;
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
      public int DispatchPredictionNodeSplitting(LoopState s){ 
        int target = 0;
        for (int i = 0; i < iterations / 100; i++) {
          int path = s.array[i]; 
          int sum = DispatchBenchmarks.testDispatch(path, iterations);
          target += sum;
        }
        return target;
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {})
      public int DispatchPredictionOg(LoopState s){ 
        int target = 0;
        for (int i = 0; i < iterations / 100; i++) {
          int path = s.array[i]; 
          int sum = DispatchBenchmarks.testDispatch(path, iterations);
          target += sum;
        }
        return target;
      }
  }
