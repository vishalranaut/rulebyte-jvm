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
    var max = new Engine.Num(Long.MAX_VALUE);
    try {
      new Engine(new Engine.Bin("*", max, two), 0);
      throw new AssertionError("overflow during constant folding");
    } catch (ArithmeticException expected) {
    }
    var product = new Engine(new Engine.Bin("*", new Engine.Var(0), two), 1);
    try {
      product.run(3, Long.MIN_VALUE);
      throw new AssertionError("overflow in the interpreter");
    } catch (ArithmeticException expected) {
    }
    assert product.run(3, Long.MIN_VALUE / 2).equals(Long.MIN_VALUE);
    System.out.println("All assertions passed");
  }
}
