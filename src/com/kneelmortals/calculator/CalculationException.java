package com.kneelmortals.calculator;

/**
 * Thrown for every user-facing problem: a bad character, an unknown name,
 * a division by zero or an unbalanced parenthesis.
 *
 * <p>The optional position lets the command line point a caret at the exact
 * character that caused the problem.
 */
public class CalculationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int position;

    public CalculationException(String message) {
        this(message, -1);
    }

    public CalculationException(String message, int position) {
        super(message);
        this.position = position;
    }

    /** The zero-based source position of the problem, or -1 when unknown. */
    public int position() {
        return position;
    }
}
