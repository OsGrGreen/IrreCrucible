public class Nested {


  public static void main(String []args) {
    int s = 0;
    for (int i = 0; i < 10; i++) {
      runLoop(10, true);        
    }
    System.out.println(s);
  }

  public static int runLoop(int max, boolean skip){
    int sum = 0;
    if (skip) {
    }
    for (int l = 0; l < max; l++) {
      for (int m = 0; m < max; m++) {
        sum += 1;
      }
    }
    return sum;
  }
}
