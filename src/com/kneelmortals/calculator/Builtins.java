package com.kneelmortals.calculator;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The built-in constants and functions available to every expression.
 */
public final class Builtins {

    /** Named mathematical constants. */
    public static final Map<String, Double> CONSTANTS = new LinkedHashMap<>();

    static {
        CONSTANTS.put("pi", Math.PI);
        CONSTANTS.put("e", Math.E);
        CONSTANTS.put("tau", Math.PI * 2);
        CONSTANTS.put("phi", (1 + Math.sqrt(5)) / 2);
    }

    private Builtins() {
    }

    /** True when the name is a known constant. */
    public static boolean isConstant(String name) {
        return CONSTANTS.containsKey(name);
    }

    /** True when the name is a known function. */
    public static boolean isFunction(String name) {
        return switch (name) {
            case "sqrt", "cbrt", "abs", "floor", "ceil", "round", "trunc", "signum",
                 "ln", "log", "log2", "log10", "exp",
                 "sin", "cos", "tan", "asin", "acos", "atan", "atan2",
                 "sinh", "cosh", "tanh",
                 "pow", "hypot", "min", "max", "gcd", "lcm" -> true;
            default -> false;
        };
    }

    /** The names of every built-in function, in the order the help text lists them. */
    public static List<String> functionNames() {
        return List.of(
                "sqrt", "cbrt", "abs", "floor", "ceil", "round", "trunc", "signum",
                "ln", "log", "log2", "log10", "exp",
                "sin", "cos", "tan", "asin", "acos", "atan", "atan2",
                "sinh", "cosh", "tanh",
                "pow", "hypot", "min", "max", "gcd", "lcm");
    }

    /** Evaluates a built-in function. */
    public static double call(String name, List<Double> args) {
        int n = args.size();

        switch (name) {
            case "sqrt":
                arity(name, n, 1);
                requireNonNegative(name, args.get(0));
                return Math.sqrt(args.get(0));
            case "cbrt":
                arity(name, n, 1);
                return Math.cbrt(args.get(0));
            case "abs":
                arity(name, n, 1);
                return Math.abs(args.get(0));
            case "floor":
                arity(name, n, 1);
                return Math.floor(args.get(0));
            case "ceil":
                arity(name, n, 1);
                return Math.ceil(args.get(0));
            case "round":
                arity(name, n, 1);
                return Math.round(args.get(0));
            case "trunc":
                arity(name, n, 1);
                return truncate(args.get(0));
            case "signum":
                arity(name, n, 1);
                return Math.signum(args.get(0));
            case "ln":
                arity(name, n, 1);
                requirePositive(name, args.get(0));
                return Math.log(args.get(0));
            case "log":
            case "log10":
                arity(name, n, 1);
                requirePositive(name, args.get(0));
                return Math.log10(args.get(0));
            case "log2":
                arity(name, n, 1);
                requirePositive(name, args.get(0));
                return Math.log(args.get(0)) / Math.log(2);
            case "exp":
                arity(name, n, 1);
                return Math.exp(args.get(0));
            case "sin":
                arity(name, n, 1);
                return Math.sin(args.get(0));
            case "cos":
                arity(name, n, 1);
                return Math.cos(args.get(0));
            case "tan":
                arity(name, n, 1);
                return Math.tan(args.get(0));
            case "asin":
                arity(name, n, 1);
                requireRange(name, args.get(0), -1, 1);
                return Math.asin(args.get(0));
            case "acos":
                arity(name, n, 1);
                requireRange(name, args.get(0), -1, 1);
                return Math.acos(args.get(0));
            case "atan":
                arity(name, n, 1);
                return Math.atan(args.get(0));
            case "atan2":
                arity(name, n, 2);
                return Math.atan2(args.get(0), args.get(1));
            case "sinh":
                arity(name, n, 1);
                return Math.sinh(args.get(0));
            case "cosh":
                arity(name, n, 1);
                return Math.cosh(args.get(0));
            case "tanh":
                arity(name, n, 1);
                return Math.tanh(args.get(0));
            case "pow":
                arity(name, n, 2);
                return Math.pow(args.get(0), args.get(1));
            case "hypot":
                arity(name, n, 2, 3, 4, 5, 6, 7, 8);
                return hypot(args.stream().mapToDouble(Double::doubleValue).toArray());
            case "min":
                arity(name, n, 1, 2, 3, 4, 5, 6, 7, 8);
                return args.stream().mapToDouble(Double::doubleValue).min().orElseThrow();
            case "max":
                arity(name, n, 1, 2, 3, 4, 5, 6, 7, 8);
                return args.stream().mapToDouble(Double::doubleValue).max().orElseThrow();
            case "gcd":
                arity(name, n, 2);
                return gcd(asWholeNumber(name, args.get(0)), asWholeNumber(name, args.get(1)));
            case "lcm":
                arity(name, n, 2);
                return lcm(asWholeNumber(name, args.get(0)), asWholeNumber(name, args.get(1)));
            default:
                throw new CalculationException("Unknown function " + name);
        }
    }

    private static void arity(String name, int actual, int... allowed) {
        for (int expected : allowed) {
            if (expected == actual) {
                return;
            }
        }
        throw new CalculationException(
                name + "() expects " + Arrays.toString(allowed) + " argument(s) but got " + actual);
    }

    private static void requireNonNegative(String name, double value) {
        if (value < 0) {
            throw new CalculationException(name + "() needs a non-negative argument");
        }
    }

    private static void requirePositive(String name, double value) {
        if (value <= 0) {
            throw new CalculationException(name + "() needs a positive argument");
        }
    }

    private static void requireRange(String name, double value, double low, double high) {
        if (value < low || value > high) {
            throw new CalculationException(name + "() needs an argument between " + low + " and " + high);
        }
    }

    /** Truncates towards zero without relying on a platform specific helper. */
    private static double truncate(double value) {
        return value < 0 ? Math.ceil(value) : Math.floor(value);
    }

    /**
     * The length of the hypotenuse of a right angled triangle with the given
     * sides. The largest side is factored out first so that very large or very
     * small inputs do not overflow.
     */
    private static double hypot(double... values) {
        double largest = 0;
        for (double value : values) {
            largest = Math.max(largest, Math.abs(value));
        }
        if (largest == 0) {
            return 0;
        }
        double sum = 0;
        for (double value : values) {
            double scaled = value / largest;
            sum += scaled * scaled;
        }
        return largest * Math.sqrt(sum);
    }

    private static long asWholeNumber(String name, double value) {
        if (value != Math.rint(value)) {
            throw new CalculationException(name + "() needs whole numbers");
        }
        return (long) value;
    }

    private static long gcd(long a, long b) {
        return Math.abs(b) == 0 ? Math.abs(a) : gcd(b, a % b);
    }

    private static long lcm(long a, long b) {
        if (a == 0 || b == 0) {
            return 0;
        }
        return Math.abs(a / gcd(a, b) * b);
    }
}
