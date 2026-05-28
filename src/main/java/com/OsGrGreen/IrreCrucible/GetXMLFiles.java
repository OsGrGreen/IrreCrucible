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
public class GetXMLFiles {

  public int iterations = 1_000;
  public Random r  = new Random();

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


      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=cpNS.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void constantPropogateNodeSplitting(){ 
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.constantPropogate(path);
        }
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=urVecns.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void unrollAndVectorizeNodeSplitting(LoopState s){ 
        int target = s.sum64;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
        }
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=urns.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void fullyUnrollNodeSplitting(LoopState s){ 
        int target = s.sum16;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnroll(s.array, path);
        }
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=urcpns.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void fullyUnrollAndConstantPropogateNodeSplitting(){ 
        int target = 136;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
        }
      }


      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=emns.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void emptyNodeSplitting(){ 
        int target = 0;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0  ? true : false;
          int sum = LoopBenchmarks.empty(path);
        }
    } 

    // Dispatcher 

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=cpDis.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void constantPropogateDispatcher(){  
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.constantPropogate(path);
        }
      }


      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=urvecdis.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void unrollAndVectorizeDispatcher(LoopState s){ 
        int target = s.sum64;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
        }
      }


      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=urDis.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void fullyUnrollDispatcher(LoopState s){ 
        int target = s.sum16;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnroll(s.array, path);
        }
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=urcpDis.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void fullyUnrollAndConstantPropogateDispatcher(){   
        int target = 136;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
        }
      }


      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=emDis.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void emptyDispatcher(){ 
        int target = 0;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0  ? true : false;
          int sum = LoopBenchmarks.empty(path);
        }
    } 

    // Original benchmarks

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=cp.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void constantPropogateOriginal(){ 
        int target = 2080;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.constantPropogate(path);
        }
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=urVec.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void unrollAndVectorizeOriginal(LoopState s){  
        int target = s.sum64;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.unrollAndVectorize(s.array, path);
        }
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=ur.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void fullyUnrollOriginal(LoopState s){   
        int target = s.sum16;
       
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnroll(s.array, path);
        }
      }

      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=urcp.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void fullyUnrollAndConstantPropogateOriginal(){ 
        int target = 136;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0 ? true : false;
          int sum = LoopBenchmarks.fullyUnrollAndConstantPropogate(path);
        }
      }
    
      @Benchmark @BenchmarkMode(Mode.Throughput)
      @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=em.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
      public void emptyOriginal(){ 
        int target = 0;
        for (int i = 0; i < iterations; i++) {
          boolean path = i % 2 == 0  ? true : false;
          int sum = LoopBenchmarks.empty(path);
        }
    } 


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=PeelingStripMinTest1Nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void PeelingStripMinTest1Nodesplitting(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=TestOverunrollingTest1Nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestOverunrollingTest1Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        for (int j = 0; j < 42; j++) {
            TestOverunrolling.test1(j, r.nextBoolean());
          }
      }
    }

  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=peelingstripminnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void PeelingStripMinNodesplitting(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        PeelingAndLoopStripMining.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testoverunrollingnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestOverunrollingNodesplitting(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestOverunrolling.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testrceafterunrollingnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestRCEAfterUnrollingNodesplitting(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestRCEAfterUnrolling.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testunswitchpredicatecloningnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestUnswitchPredicateCloningNodesplitting(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestUnswitchPredicateCloning.main(args); 
      }
    }


  
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtoplevelcountedloopnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelCountedLoopNodesplitting(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoop(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtoplevelcountedloopwithdomnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelCountedLoopWithDomNodesplitting(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtopleveluncountedloopnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelUncountedLoopNodesplitting(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoop(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtopleveluncountedloopwithdomnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelUncountedLoopWithDomNodesplitting(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoopWithDomCall(r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterloopwithdomnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterLoopWithDomNodesplitting(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterandinnerloopwithdomnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterAndInnerLoopWithDomNodesplitting(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterAndInnerLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterloopwithlocalnoncallsafepointnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterLoopWithLocalNonCallSafepointNodesplitting(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithLocalNonCallSafepoint(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testloopneedstopreservesafepointnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testLoopNeedsToPreserveSafepointNodesplitting(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testLoopNeedsToPreserveSafepoint(r.nextBoolean()); 
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadmainnodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void testBackEdgeLoadMainNodeSplitting(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.main(args);
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest1nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest1Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_001(r.nextBoolean()); 
      }
    }

   
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest2nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest2Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_002(r.nextBoolean()); 
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest3nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest3Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_003(r.nextBoolean()); 
      }
    }

   
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest4nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest4Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_004(r.nextBoolean()); 
      }
    }



    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest5nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void TestBackEdgeLoadTest5Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_005(r.nextBoolean()); 
      }
    }

   
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest6nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest6Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_006(r.nextBoolean()); 
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest7nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest7Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_007(r.nextBoolean()); 
      }
    }

   
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest8nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest8Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_008(null, r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest9nodesplitting.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void TestBackEdgeLoadTest9Nodesplitting(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean()); 
      }
    }

// ---------------------


    @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=TestOverunrollingTest1Dispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void TestOverunrollingTest1Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        for (int j = 0; j < 42; j++) {
            TestOverunrolling.test1(j, r.nextBoolean());
          }
      }
    }

      @Benchmark @BenchmarkMode(Mode.Throughput)
        @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=PeelingStripMinTest1Dispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void PeelingStripMinTest1Dispatch(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtoplevelcountedloopdispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelCountedLoopDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoop(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtoplevelcountedloopwithdomdispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelCountedLoopWithDomDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtopleveluncountedloopdispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelUncountedLoopDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoop(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtopleveluncountedloopwithdomdispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelUncountedLoopWithDomDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoopWithDomCall(r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterloopwithdomdispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterLoopWithDomDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterandinnerloopwithdomdispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterAndInnerLoopWithDomDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterAndInnerLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterloopwithlocalnoncallsafepointdispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterLoopWithLocalNonCallSafepointDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithLocalNonCallSafepoint(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testloopneedstopreservesafepointdispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testLoopNeedsToPreserveSafepointDispatch(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testLoopNeedsToPreserveSafepoint(r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest5dispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void TestBackEdgeLoadTest5Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_005(r.nextBoolean()); 
      }
    }

   
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest6dispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest6Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_006(r.nextBoolean()); 
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest7dispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest7Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_007(r.nextBoolean()); 
      }
    }

   
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest8dispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest8Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_008(null, r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch",             "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest9dispatch.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void TestBackEdgeLoadTest9Dispatch(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean()); 
      }
    }


// -------------------------


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=PeelingStripMinTest1Original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void PeelingStripMinTest1Original(){ 
      PeelingAndLoopStripMining _instance = new SubClass();
      for (int i = 0; i < iterations; i++) {
        _instance.test(12, r.nextBoolean()); 
      }
    }
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=TestOverunrolling1Original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestOverunrollingTest1Original(){ 
      for (int i = 0; i < iterations; i++) {
        for (int j = 0; j < 42; j++) {
            TestOverunrolling.test1(j, r.nextBoolean());
          }
      }
    }

   //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=peelingstripminoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void PeelingStripMinOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        PeelingAndLoopStripMining.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testoverunrollingoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestOverunrollingOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestOverunrolling.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testrceafterunrollingoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestRCEAfterUnrollingOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestRCEAfterUnrolling.main(args); 
      }
    }


  //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testunswitchpredicatecloningoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestUnswitchPredicateCloningOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestUnswitchPredicateCloning.main(args); 
      }
    }



    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtoplevelcountedlooporiginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelCountedLoopOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoop(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtoplevelcountedloopwithdomoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelCountedLoopWithDomOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelCountedLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtopleveluncountedlooporiginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelUncountedLoopOriginal(){
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoop(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testtopleveluncountedloopwithdomoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testTopLevelUncountedLoopWithDomOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testTopLevelUncountedLoopWithDomCall(r.nextBoolean()); 
      }
    }

    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterloopwithdomoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterLoopWithDomOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterandinnerloopwithdomoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterAndInnerLoopWithDomOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterAndInnerLoopWithDomCall(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testouterloopwithlocalnoncallsafepointoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testOuterLoopWithLocalNonCallSafepointOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testOuterLoopWithLocalNonCallSafepoint(r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testloopneedstopreservesafepointoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void testLoopNeedsToPreserveSafepointOriginal(){ 
      TestRedundantSafepointElimination tt = new TestRedundantSafepointElimination();
      for (int i = 0; i < iterations; i++) {
        tt.testLoopNeedsToPreserveSafepoint(r.nextBoolean()); 
      }
    }



    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadmainoriginal.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void testBackEdgeLoadMainOriginal(){ 
      String[] args = new String[0];
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.main(args);
      }
    }


    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest1original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest1Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_001(r.nextBoolean()); 
      }
    }

   
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest2original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest2Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_002(r.nextBoolean()); 
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest3original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest3Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_003(r.nextBoolean()); 
      }
    }

   
    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest4original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest4Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_004(r.nextBoolean()); 
      }
    }



    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest5original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void TestBackEdgeLoadTest5Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_005(r.nextBoolean()); 
      }
    }

   
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest6original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest6Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_006(r.nextBoolean()); 
      }
    }

    //@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest7original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest7Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_007(r.nextBoolean()); 
      }
    }

   
    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest8original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*"})
    public void TestBackEdgeLoadTest8Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_008(null, r.nextBoolean()); 
      }
    }


    @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {            "-XX:+UnlockDiagnosticVMOptions",
            "-XX:+CITime",

            "-XX:PrintIdealGraphLevel=6","-XX:PrintIdealGraphFile=testbackedgeloadtest9original.xml", "-XX:CompileCommand=compileonly,com/OsGrGreen/IrreCrucible/*.*"})
    public void TestBackEdgeLoadTest9Original(){ 
      for (int i = 0; i < iterations; i++) {
        TestBackedgeLoadArrayFillMain.test_009(r.nextBoolean()); 
      }
    }
}
