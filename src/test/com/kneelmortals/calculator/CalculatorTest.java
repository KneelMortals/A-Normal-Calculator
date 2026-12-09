package com.kneelmortals.calculator;

import java.util.ArrayList;
import java.util.List;

/**
 * A zero-dependency test suite.
 *
 * <p>Run it with {@code java -cp out/classes:out/test-classes
 * com.kneelmortals.calculator.CalculatorTest}. The script build.sh does that
 * for you. The suite exits with status 1 when a check fails, so it can be used
 * directly in CI.
 */
public final class CalculatorTest {

    private static final List<String> failures = new ArrayList<>();
    private static int checks = 0;

    public static void main(String[] args) {
        arithmetic();
        precedence();
        functions();
        constants();
        variables();
        formatting();
        errors();

        System.out.println();
        if (failures.isEmpty()) {
            System.out.println(checks + " checks passed.");
            return;
        }
        System.out.println(failures.size() + " of " + checks + " checks FAILED:");
        for (String failure : failures) {
            System.out.println("  " + failure);
        }
        System.exit(1);
    }

    private static void arithmetic() {
        check("addition", 5, "2 + 3");
        check("subtraction", -1, "2 - 3");
        check("multiplication", 6, "2 * 3");
        check("division", 2.5, "5 / 2");
        check("remainder", 1, "10 % 3");
        check("negative remainder", -1, "-10 % 3");
        check("unary minus", -5, "-5");
        check("double unary minus", 5, "--5");
        check("unary plus", 5, "+5");
        check("factorial", 120, "5!");
        check("factorial of zero", 1, "0!");
        check("factorial in a sum", 7, "3! + 1");
        check("nested factorial", 720, "6!");
    }

    private static void precedence() {
        check("multiplication before addition", 14, "2 + 3 * 4");
        check("parentheses win", 20, "(2 + 3) * 4");
        check("left associativity", 1, "10 - 5 - 4");
        check("power is right associative", 512, "2 ^ 3 ^ 2");
        check("power beats unary minus", -4, "-2 ^ 2");
        check("signed exponent", 0.25, "2 ^ -2");
        check("implicit multiplication with a group", 14, "2(3+4)");
        check("implicit multiplication with a constant", Math.PI * 3, "3pi");
        check("implicit multiplication with a function", 6, "2sqrt(9)");
        check("remainder before addition", 3, "2 + 10 % 3");
    }

    private static void functions() {
        check("sqrt", 4, "sqrt(16)");
        check("cbrt", 3, "cbrt(27)");
        check("abs", 5, "abs(-5)");
        check("floor", -3, "floor(-2.1)");
        check("ceil", 3, "ceil(2.1)");
        check("round", 3, "round(2.567)");
        check("trunc", 2, "trunc(2.9)");
        check("signum", -1, "signum(-7)");
        check("ln", 1, "ln(e)");
        check("log", 3, "log(1000)");
        check("log2", 10, "log2(1024)");
        check("log10", 2, "log10(100)");
        check("exp", Math.E, "exp(1)");
        check("sin", 0, "sin(0)");
        check("cos", 1, "cos(0)");
        check("tan", 0, "tan(0)");
        check("asin", 0, "asin(0)");
        check("acos", 0, "acos(1)");
        check("atan", 0, "atan(0)");
        check("atan2", Math.PI / 4, "atan2(1, 1)");
        check("sinh", 0, "sinh(0)");
        check("cosh", 1, "cosh(0)");
        check("tanh", 0, "tanh(0)");
        check("pow", 1024, "pow(2, 10)");
        check("hypot", 5, "hypot(3, 4)");
        check("min", 1, "min(3, 1, 2)");
        check("max", 3, "max(3, 1, 2)");
        check("gcd", 6, "gcd(12, 18)");
        check("lcm", 12, "lcm(4, 6)");
    }

    private static void constants() {
        check("pi", Math.PI, "pi");
        check("e", Math.E, "e");
        check("tau", Math.PI * 2, "tau");
        check("phi", (1 + Math.sqrt(5)) / 2, "phi");
        check("constant inside an expression", Math.PI * 2, "2 * pi");
        check("scientific notation", 2000, "2e3");
        check("scientific notation with a negative exponent", 0.015, "1.5e-2");
    }

    private static void variables() {
        CalculatorEngine engine = new CalculatorEngine();

        checks++;
        try {
            engine.evaluate("x = 5");
            double value = engine.evaluate("x * 2");
            if (Math.abs(value - 10) > 1e-9) {
                failures.add("variable reuse: expected 10 but got " + value);
            }
        } catch (RuntimeException error) {
            failures.add("variable reuse: threw " + error.getMessage());
        }

        checks++;
        try {
            engine.evaluate("y = z = 3");
            double value = engine.evaluate("y + z");
            if (Math.abs(value - 6) > 1e-9) {
                failures.add("chained assignment: expected 6 but got " + value);
            }
        } catch (RuntimeException error) {
            failures.add("chained assignment: threw " + error.getMessage());
        }

        checks++;
        try {
            if (!engine.variables().containsKey("x")) {
                failures.add("variables(): x is missing");
            }
            engine.clearVariables();
            if (!engine.variables().isEmpty()) {
                failures.add("clearVariables(): the scope is not empty");
            }
        } catch (RuntimeException error) {
            failures.add("variables(): threw " + error.getMessage());
        }
    }

    private static void formatting() {
        checkText("no trailing zero", "14", "2 + 3 * 4");
        checkText("floating point noise removed", "0.3", "0.1 + 0.2");
        checkText("rounded to twelve decimals", "0.333333333333", "1 / 3");
        checkText("zero", "0", "5 - 5");
        checkText("negative", "-4", "2 - 6");
        checkText("round number", "20", "(2 + 3) * 4");
        checkText("factorial", "120", "5!");
        checkText("scientific notation", "2000", "2e3");
        checkText("huge number", "1E+300", "1e300");
        checkText("tiny number", "1E-10", "1e-10");
        checkText("power", "1024", "2^10");
    }

    private static void errors() {
        checkError("division by zero", "1 / 0", "division by zero");
        checkError("modulo by zero", "1 % 0", "modulo by zero");
        checkError("unknown name", "unknown", "unknown name");
        checkError("unknown function", "nope(1)", "unknown function");
        checkError("unexpected character", "2 @ 3", "unexpected character");
        checkError("unbalanced parenthesis", "(1 + 2", "expected");
        checkError("empty expression", "", "empty");
        checkError("sqrt of a negative", "sqrt(-1)", "non-negative");
        checkError("log of zero", "log(0)", "positive");
        checkError("asin out of range", "asin(2)", "between");
        checkError("wrong argument count", "sqrt(1, 2)", "expects");
        checkError("fractional factorial", "3.5!", "whole number");
        checkError("negative factorial", "(-3)!", "whole number");
        checkError("gcd of fractions", "gcd(1.5, 2)", "whole numbers");

        checks++;
        try {
            CalculationException error = new CalculationException("boom", 4);
            String text = Main.formatError(error, "1 + 2");
            if (!text.contains("^")) {
                failures.add("error caret: the caret is missing");
            }
        } catch (RuntimeException error) {
            failures.add("error caret: threw " + error.getMessage());
        }
    }

    private static void check(String label, double expected, String expression) {
        checks++;
        try {
            double actual = new CalculatorEngine().evaluate(expression);
            if (Math.abs(expected - actual) > 1e-9) {
                failures.add(label + ": expected " + expected + " but got " + actual + " for [" + expression + "]");
            }
        } catch (RuntimeException error) {
            failures.add(label + ": threw " + error.getClass().getSimpleName()
                    + " (" + error.getMessage() + ") for [" + expression + "]");
        }
    }

    private static void checkText(String label, String expected, String expression) {
        checks++;
        try {
            String actual = ResultFormatter.format(new CalculatorEngine().evaluate(expression));
            if (!actual.equals(expected)) {
                failures.add(label + ": expected [" + expected + "] but got [" + actual + "] for [" + expression + "]");
            }
        } catch (RuntimeException error) {
            failures.add(label + ": threw " + error.getClass().getSimpleName()
                    + " (" + error.getMessage() + ") for [" + expression + "]");
        }
    }

    private static void checkError(String label, String expression, String expectedMessage) {
        checks++;
        try {
            new CalculatorEngine().evaluate(expression);
            failures.add(label + ": expected an error for [" + expression + "]");
        } catch (CalculationException error) {
            if (!error.getMessage().toLowerCase().contains(expectedMessage.toLowerCase())) {
                failures.add(label + ": expected a message containing [" + expectedMessage
                        + "] but got [" + error.getMessage() + "]");
            }
        } catch (RuntimeException error) {
            failures.add(label + ": expected CalculationException but got "
                    + error.getClass().getSimpleName() + " for [" + expression + "]");
        }
    }
}
