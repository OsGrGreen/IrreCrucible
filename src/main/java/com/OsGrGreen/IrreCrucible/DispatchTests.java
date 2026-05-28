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
public class DispatchTests {

  public int iterations = 1_000;
  public Random r  = new Random();

// ---------------------



   // Does not work currently with the dispatcher :/
  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void PeelingStripMinTest1Dispatch(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }

   // Does not currently work with the dispatcher :/
  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void PeelingStripMinTest2Dispatch(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(300, r.nextBoolean()); 
      }
    }

    // Does not work Dispatch
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestOverunrollingTest1Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        for (int j = 0; j < 42; j++) {
            TestOverunrolling.test1(j, r.nextBoolean());
          }
      }
    }


    // Does not work dispatch
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestOverunrollingTest2Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestOverunrolling.test2(r.nextBoolean());
      }
    }

    // Does not work dispatch
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestOverunrollingTest3Dispatch(){ 
      int[] array = new int[8];
      for (int i = 0; i < iterations; i++) {
        TestOverunrolling.test3(array, r.nextBoolean());
      }
  }


    // Does not work dispatch
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestOverunrollingTest4Dispatch(){ 
      int[] array = new int[8];
      for (int i = 0; i < iterations; i++) {
        TestOverunrolling.test4(array, false, r.nextBoolean());
      }
    }

    // Does not work dispatch
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestOverunrollingTest5Dispatch(){ 
      int[] array = new int[8];
      for (int i = 0; i < iterations; i++) {
        TestOverunrolling.test5(array, r.nextBoolean());
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void testTopLevelCountedLoopDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoop(r.nextBoolean()); 
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void testTopLevelCountedLoopWithDomDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoopWithDomCall(r.nextBoolean()); 
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void testTopLevelUncountedLoopDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoop(r.nextBoolean()); 
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void testTopLevelUncountedLoopWithDomDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoopWithDomCall(r.nextBoolean()); 
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void testOuterLoopWithDomDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithDomCall(r.nextBoolean()); 
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void testOuterAndInnerLoopWithDomDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterAndInnerLoopWithDomCall(r.nextBoolean()); 
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void testOuterLoopWithLocalNonCallSafepointDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithLocalNonCallSafepoint(r.nextBoolean()); 
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void testLoopNeedsToPreserveSafepointDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testLoopNeedsToPreserveSafepoint(r.nextBoolean()); 
      }
    }
// Does not work for dispatch...
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch", "-XX:+CIIrrDebug"})
    public void PeelingStripMinDispatch(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        PeelingAndLoopStripMining.main(args); 
      }
    }

// Does not work for dispatch...
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestOverunrollingDispatch(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestOverunrolling.main(args); 
      }
    }

// Does not work for dispatch...
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestRCEAfterUnrollingDispatch(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestRCEAfterUnrolling.main(args); 
      }
    }

// Does not work for dispatch...
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestUnswitchPredicateCloningDispatch(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestUnswitchPredicateCloning.main(args); 
      }
    }



    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestBackEdgeLoadTest5Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_005(r.nextBoolean()); 
      }
    }

    // Does not work for dispatch...
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestBackEdgeLoadTest6Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_006(r.nextBoolean()); 
      }
    }

    // Does not work because of exception
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestBackEdgeLoadTest7Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_007(r.nextBoolean()); 
      }
    }

    // Does not work for dispatch...
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestBackEdgeLoadTest8Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_008(null, r.nextBoolean()); 
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void TestBackEdgeLoadTest9Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean()); 
      }
    }


}
