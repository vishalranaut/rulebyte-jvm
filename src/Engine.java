import java.util.*;

public final class Engine {
  public sealed interface Expr permits Num, Var, Bin {}

  public record Num(long value) implements Expr {}

  public record Var(int index) implements Expr {}

  public record Bin(String op, Expr a, Expr b) implements Expr {}

  private record Op(String kind, long arg) {}

  private record Part(boolean bool, Long constant, List<Op> code) {}

  private static long eval(String op, long a, long b) {
    return switch (op) {
      case "+" -> Math.addExact(a, b);
      case "*" -> Math.multiplyExact(a, b);
      case "<" -> a < b ? 1 : 0;
      case "&" -> a & b;
      default -> throw new IllegalArgumentException();
    };
  }

  private static Part lower(Expr x, int slots, int depth) {
    if (depth > 128) throw new IllegalArgumentException("depth");
    if (x instanceof Num n) return new Part(false, n.value, List.of(new Op("push", n.value)));
    if (x instanceof Var v) {
      if (v.index < 0 || v.index >= slots) throw new IllegalArgumentException();
      return new Part(false, null, List.of(new Op("load", v.index)));
    }
    Bin b = (Bin) x;
    var a = lower(b.a, slots, depth + 1);
    var c = lower(b.b, slots, depth + 1);
    boolean and = b.op.equals("&"), bool = and || b.op.equals("<");
    if (a.bool != and || c.bool != and || !Set.of("&", "<", "+", "*").contains(b.op))
      throw new IllegalArgumentException("type");
    if (a.constant != null && c.constant != null) {
      long v = eval(b.op, a.constant, c.constant);
      return new Part(bool, v, List.of(new Op("push", v)));
    }
    List<Op> code = new ArrayList<>(a.code);
    code.addAll(c.code);
    code.add(new Op(b.op, 0));
    return new Part(bool, null, code);
  }

  private final Part program;
  private final int slots;

  public Engine(Expr x, int slots) {
    if (slots < 0) throw new IllegalArgumentException();
    this.slots = slots;
    program = lower(x, slots, 0);
  }

  public Object run(int budget, long... vars) {
    if (vars.length != slots || program.code.size() > budget)
      throw new IllegalArgumentException("budget or arity");
    long[] s = new long[program.code.size()];
    int n = 0;
    for (Op op : program.code) {
      switch (op.kind) {
        case "push" -> s[n++] = op.arg;
        case "load" -> s[n++] = vars[(int) op.arg];
        default -> {
          long r = s[--n];
          s[n - 1] = eval(op.kind, s[n - 1], r);
        }
      }
    }
    if (program.bool) return s[0] != 0;
    return s[0];
  }
}
