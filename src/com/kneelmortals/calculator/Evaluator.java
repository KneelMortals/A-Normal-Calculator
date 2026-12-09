package com.kneelmortals.calculator;

import java.util.ArrayList;
import java.util.List;

/** Walks an abstract syntax tree and computes its value. */
public final class Evaluator {

    private final Scope scope;

    public Evaluator(Scope scope) {
        this.scope = scope;
    }

    /** Computes the value of a node. */
    public double evaluate(Node node) {
        if (node instanceof Node.NumberNode n) {
            return n.value();
        }
        if (node instanceof Node.ConstantNode n) {
            return n.value();
        }
        if (node instanceof Node.GroupNode n) {
            return evaluate(n.inner());
        }
        if (node instanceof Node.VariableNode n) {
            Double value = scope.get(n.name());
            if (value == null) {
                throw new CalculationException("Unknown name " + n.name());
            }
            return value;
        }
        if (node instanceof Node.AssignNode n) {
            double value = evaluate(n.value());
            scope.set(n.name(), value);
            return value;
        }
        if (node instanceof Node.UnaryNode n) {
            double value = evaluate(n.operand());
            return n.operator() == '-' ? -value : value;
        }
        if (node instanceof Node.FactorialNode n) {
            return factorial(evaluate(n.operand()));
        }
        if (node instanceof Node.BinaryNode n) {
            double left = evaluate(n.left());
            double right = evaluate(n.right());
            return binary(n.operator(), left, right);
        }
        if (node instanceof Node.FunctionNode n) {
            List<Double> arguments = new ArrayList<>(n.arguments().size());
            for (Node argument : n.arguments()) {
                arguments.add(evaluate(argument));
            }
            return Builtins.call(n.name(), arguments);
        }
        throw new CalculationException("Cannot evaluate " + node.getClass().getSimpleName());
    }

    private static double binary(char operator, double left, double right) {
        return switch (operator) {
            case '+' -> left + right;
            case '-' -> left - right;
            case '*' -> left * right;
            case '/' -> {
                if (right == 0) {
                    throw new CalculationException("Division by zero");
                }
                yield left / right;
            }
            case '%' -> {
                if (right == 0) {
                    throw new CalculationException("Modulo by zero");
                }
                yield left % right;
            }
            case '^' -> Math.pow(left, right);
            default -> throw new CalculationException("Unknown operator " + operator);
        };
    }

    private static double factorial(double value) {
        if (value < 0 || value != Math.rint(value)) {
            throw new CalculationException("Factorial needs a non-negative whole number");
        }
        int n = (int) value;
        if (n > 170) {
            throw new CalculationException("Factorial is too large for a double (the limit is 170)");
        }
        double result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }
}
