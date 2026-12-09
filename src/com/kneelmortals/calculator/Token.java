package com.kneelmortals.calculator;

/**
 * A single lexical token.
 *
 * @param type     the kind of token
 * @param text     the exact source text of the token
 * @param value    the numeric value, only meaningful for {@link TokenType#NUMBER}
 * @param position the zero-based index of the token in the source expression
 */
public record Token(TokenType type, String text, double value, int position) {

    /** True when this token has the given type. */
    public boolean is(TokenType other) {
        return type == other;
    }

    /** True when this token is the operator with the given symbol. */
    public boolean isOperator(String symbol) {
        return type == TokenType.OPERATOR && text.equals(symbol);
    }

    /** A short human readable description used in error messages. */
    public String describe() {
        return switch (type) {
            case END -> "end of expression";
            case NUMBER -> "number " + quote(text);
            case IDENTIFIER -> "name " + quote(text);
            default -> quote(text);
        };
    }

    private static String quote(String value) {
        return "'" + value + "'";
    }
}
