import java.util.*;

public class Checks {
  public static void main(String[] args) throws Exception {
    var two = new Engine.Num(2);
    var four = new Engine.Bin("*", two, two);
    var sum = new Engine.Bin("+", four, new Engine.Var(0));
    var program = new Engine(new Engine.Bin("<", sum, new Engine.Num(30)), 1);
    for (int i = -200; i <= 200; i++) assert program.run(5, i).equals(i + 4 < 30);
    assert new Engine(four, 0).run(1).equals(4L);
    try {
      program.run(4, 0);
      throw new AssertionError();
    } catch (IllegalArgumentException expected) {
    }
    try {
      new Engine(new Engine.Bin("&", four, two), 0);
      throw new AssertionError();
    } catch (IllegalArgumentException expected) {
    }
    try {
      program.run(5, Long.MAX_VALUE);
      throw new AssertionError();
    } catch (ArithmeticException expected) {
    }
    System.out.println("All assertions passed");
  }
}
