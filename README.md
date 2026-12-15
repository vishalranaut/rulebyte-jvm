# rulebyte-jvm

Evaluate typed policies within an instruction budget.

Compile a small expression language to typed stack instructions. Type-check children before folding constants, validate variable slots at compile time, and bound execution with an instruction counter. Arithmetic uses checked integer operations.

## Run the checks

Use JDK 21. From the repository root run the same checks as CI.

```sh
bash verify.sh
```

## Executable example

[Source](src/Engine.java) · [Full test suite](test/Checks.java) · [Design decision](docs/design.md)

Distinguish compile-time type errors from execution budget failures. Check constant folding and checked arithmetic. The following example is the full contents of `test/Checks.java`.

```java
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
```

## Limits

Programs are constructed from trusted expression objects rather than source text. The supported types are long and boolean. Limit input tree depth before compilation.

## Further work

Cache subexpressions. See [contribution notes](CONTRIBUTING.md) and [license](LICENSE).
