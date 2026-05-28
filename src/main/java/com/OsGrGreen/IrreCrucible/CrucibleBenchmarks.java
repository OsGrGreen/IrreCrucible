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
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Param;

public class CrucibleBenchmarks {

  /* Node splitting benchmarks! */

  /*@Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodesplitting1() {
      IrreducibleBenchmark1.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodeSplitting2() {
      IrreducibleBenchmark2.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodeSplitting3() {
      IrreducibleBenchmark3.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodesplitting4() {
      IrreducibleBenchmark4.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodeSplitting5() {
      IrreducibleBenchmark5.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodeSplitting6() {
      IrreducibleBenchmark6.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodesplitting7() {
      IrreducibleBenchmark7.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodeSplitting8() {
      IrreducibleBenchmark8.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodesplitting10() {
      IrreducibleBenchmark10.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodeSplitting11() {
      IrreducibleBenchmark11.meth_2();
    }*/

  //@Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNodeSplitting12() {
      IrreducibleBenchmark12.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNode6() {
      IrreducibleBenchmark6.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNode16() {
      IrreducibleBenchmark16.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNode33() {
      IrreducibleBenchmark33.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNode36() {
      IrreducibleBenchmark36.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIIrrFix"})
    public void irreducibleNode38() {
      IrreducibleBenchmark38.meth_2();
    }

 /* Dispatcher */


 // 8,7,5 all fail because of deopt I think
 // No 7, 5 fail because of my weird as way of combining the state...


  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void irreducibleDispatch6() {
      IrreducibleBenchmark6.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void irreducibleDispatch16() {
      IrreducibleBenchmark16.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void irreducibleDispatch33() {
      IrreducibleBenchmark33.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void irreducibleDispatch36() {
      IrreducibleBenchmark36.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void irreducibleDispatch38() {
      IrreducibleBenchmark38.meth_2();
    }

  //@Benchmark @BenchmarkMode(Mode.Throughput) -- infinite loop ?
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void irreducibleDispatch21() {
      // IrreducibleBenchmark21.meth_2();
  }

  //@Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void irreducibleDispatch12() {
      IrreducibleBenchmark38.meth_2();
    }
/*
  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch"})
    public void irreducible2Dispatch() {
      IrreducibleBenchmark2.meth_2();
    }
  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1, jvmArgsAppend = {"-XX:+CIDispatch", "-XX:+CIPrintTypeFlowCFGs"})
    public void irreducible5Dispatch() {
      IrreducibleBenchmark5.meth_2();
    }

    
  // Original benchmarks 

 @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1)
    public void irreducible1() {
      IrreducibleBenchmark1.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1)
    public void irreducible2() {
      IrreducibleBenchmark2.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1)
    public void irreducible3() {
      IrreducibleBenchmark3.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1)
    public void irreducible4() {
      IrreducibleBenchmark4.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1)
    public void irreducible5() {
      IrreducibleBenchmark5.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
    @Fork(value = 1)
    public void irreducible6() {
      IrreducibleBenchmark6.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducible7() {
      IrreducibleBenchmark7.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducible8() {
      IrreducibleBenchmark8.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducible10() {
      IrreducibleBenchmark10.meth_2();
    }


  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducible11() {
      IrreducibleBenchmark11.meth_2();
    }
*/
  //@Benchmark @BenchmarkMode(Mode.Throughput) 
  @Fork(value = 1)

    public void irreducible12() {
      IrreducibleBenchmark12.meth_2();
    }


      @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducibleBase6() {
      IrreducibleBenchmark6.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducibleBase16() {
      IrreducibleBenchmark16.meth_2();
    }

  // This one works...
  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducibleBase33() {
      IrreducibleBenchmark33.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducibleBase36() {
      IrreducibleBenchmark36.meth_2();
    }

  @Benchmark @BenchmarkMode(Mode.Throughput)
  @Fork(value = 1)
    public void irreducibleBase38() {
      IrreducibleBenchmark38.meth_2();
    }
   
}
