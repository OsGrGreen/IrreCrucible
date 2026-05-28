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
public class InterpreterExisting {

  public int iterations = 1_000;
  public Random r  = new Random();

    
  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void PeelingStripMinOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        PeelingAndLoopStripMining.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestOverunrollingOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestOverunrolling.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestRCEAfterUnrollingOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestRCEAfterUnrolling.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestUnswitchPredicateCloningOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestUnswitchPredicateCloning.main(args); 
      }
    }



    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testTopLevelCountedLoopOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoop(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testTopLevelCountedLoopWithDomOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testTopLevelUncountedLoopOriginal(){
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoop(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testTopLevelUncountedLoopWithDomOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoopWithDomCall(r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testOuterLoopWithDomOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testOuterAndInnerLoopWithDomOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterAndInnerLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testOuterLoopWithLocalNonCallSafepointOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithLocalNonCallSafepoint(r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void PeelingStripMinTest1Original(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestOverunrollingTest1Original(){ 
      for (int i = 0; i < iterations; i++) {
        for (int j = 0; j < 42; j++) {
            TestOverunrolling.test1(j, r.nextBoolean());
          }
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testLoopNeedsToPreserveSafepointOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testLoopNeedsToPreserveSafepoint(r.nextBoolean()); 
      }
    }



    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void testBackEdgeLoadMainOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.main(args);
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest1Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_001(r.nextBoolean()); 
      }
    }

   
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest2Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_002(r.nextBoolean()); 
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest3Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_003(r.nextBoolean()); 
      }
    }

   
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest4Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_004(r.nextBoolean()); 
      }
    }



    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest5Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_005(r.nextBoolean()); 
      }
    }

   
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest6Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_006(r.nextBoolean()); 
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest7Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_007(r.nextBoolean()); 
      }
    }

   
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest8Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_008(null, r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-Xint"})
    public void TestBackEdgeLoadTest9Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean()); 
      }
    }
}
