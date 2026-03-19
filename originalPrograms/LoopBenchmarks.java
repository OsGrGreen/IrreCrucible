package com.OsGrGreen.IrreCrucible;


public class LoopBenchmarks {

  static int unrollAndVectorize(int[] a, boolean irr) {
    int sum = 0;

    if (irr) {
    }

    for (int i = 0; i < a.length; i++) {
      sum += a[i];
    }

    return sum;
  }

  static int constantPropogate(boolean irr) {
    int sum = 0;

    if (irr) {
    }

    for (int i = 0; i < 64; i++){
      sum++;
    }
    return sum;
  }

  static int fullyUnroll(int[] a, boolean irr) {
    int sum = 0;

    if (irr) {
    }

    for (int i = 0; i < 16; i++) {
      sum += a[i];
    }
    return sum;
  }

  static int fullyUnrollAndConstantPropogate(boolean irr) {
    int sum = 0;

    if (irr){
    }

    for (int i = 0; i < 16; i++) {
      sum += i % 2 == 0 ? 10 : 20;
    }
    return sum;
  }

  static int empty(boolean irr) {
    int sum = 0;

    if (irr) {
    }

    for (int i = 0; i < 64; i++) {
      int a = 0; 
    }
    return sum;
  }

}
