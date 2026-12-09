package com.kneelmortals.calculator;

import java.util.List;
import java.util.Map;

/**
 * The public entry point of the library.
 *
 * <p>An engine keeps its variables between calls, so it can be used either as
 * a one-shot evaluator or as the engine behind an interactive session.
 *
 * <pre>{@code
 * CalculatorEngine engine = new CalculatorEngine();
 * engine.evaluate("x = 5");
 * double result = engine.evaluate("x * 2");   // 10
 * }</pre>
 */
public final class CalculatorEngine {

    private final Scope scope = new Scope();

    /** Parses and evaluates an expression. */
    public double evaluate(String expression) {
        return evaluateNode(parse(expression));
    }

    /** Parses an expression into its syntax tree without evaluating it. */
    public Node parse(String expression) {
        if (expression == null || expression.isBlank()) {
            throw new CalculationException("The expression is empty");
        }
        List<Token> tokens = new Lexer(expression).tokenize();
        return new Parser(tokens).parse();
    }

    /** Evaluates an already parsed tree in this engine's scope. */
    public double evaluateNode(Node node) {
        return new Evaluator(scope).evaluate(node);
    }

    /** The variables currently defined, in insertion order. */
    public Map<String, Double> variables() {
        return scope.asMap();
    }

    /** Forgets every variable. */
    public void clearVariables() {
        scope.clear();
    }
}
