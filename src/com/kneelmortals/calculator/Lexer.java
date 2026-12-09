package com.kneelmortals.calculator;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns a source expression into a list of tokens.
 *
 * <p>Handles numbers (including decimals and scientific notation such as
 * {@code 1.5e3}), identifiers, the operator set, parentheses, commas and the
 * assignment operator. Anything else is rejected with the position of the
 * offending character.
 */
public final class Lexer {

    private final String source;
    private int pos;

    public Lexer(String source) {
        this.source = source == null ? "" : source;
    }

    /** Tokenises the whole source and appends an {@link TokenType#END} token. */
    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (true) {
            skipWhitespace();

            if (pos >= source.length()) {
                tokens.add(new Token(TokenType.END, "", 0, pos));
                return tokens;
            }

            char c = source.charAt(pos);

            if (Character.isDigit(c) || (c == '.' && pos + 1 < source.length() && Character.isDigit(source.charAt(pos + 1)))) {
                tokens.add(readNumber());
            } else if (Character.isLetter(c) || c == '_') {
                tokens.add(readIdentifier());
            } else {
                tokens.add(readSymbol());
            }
        }
    }

    private void skipWhitespace() {
        while (pos < source.length() && Character.isWhitespace(source.charAt(pos))) {
            pos++;
        }
    }

    private Token readNumber() {
        int start = pos;

        while (pos < source.length() && Character.isDigit(source.charAt(pos))) {
            pos++;
        }

        if (pos < source.length() && source.charAt(pos) == '.') {
            pos++;
            while (pos < source.length() && Character.isDigit(source.charAt(pos))) {
                pos++;
            }
        }

        // Scientific notation, but only when the exponent really is a number:
        // "2e" must lex as the number 2 followed by the name "e".
        if (pos < source.length() && (source.charAt(pos) == 'e' || source.charAt(pos) == 'E')) {
            int save = pos;
            int probe = pos + 1;
            if (probe < source.length() && (source.charAt(probe) == '+' || source.charAt(probe) == '-')) {
                probe++;
            }
            if (probe < source.length() && Character.isDigit(source.charAt(probe))) {
                pos = probe;
                while (pos < source.length() && Character.isDigit(source.charAt(pos))) {
                    pos++;
                }
            } else {
                pos = save;
            }
        }

        String text = source.substring(start, pos);
        try {
            return new Token(TokenType.NUMBER, text, Double.parseDouble(text), start);
        } catch (NumberFormatException ex) {
            throw new CalculationException("Invalid number " + text, start);
        }
    }

    private Token readIdentifier() {
        int start = pos;
        while (pos < source.length() && (Character.isLetterOrDigit(source.charAt(pos)) || source.charAt(pos) == '_')) {
            pos++;
        }
        return new Token(TokenType.IDENTIFIER, source.substring(start, pos), 0, start);
    }

    private Token readSymbol() {
        int start = pos;
        char c = source.charAt(pos);

        switch (c) {
            case '(':
                pos++;
                return new Token(TokenType.LEFT_PAREN, "(", 0, start);
            case ')':
                pos++;
                return new Token(TokenType.RIGHT_PAREN, ")", 0, start);
            case ',':
                pos++;
                return new Token(TokenType.COMMA, ",", 0, start);
            case '=':
                pos++;
                return new Token(TokenType.ASSIGN, "=", 0, start);
            case '+':
            case '-':
            case '*':
            case '/':
            case '%':
            case '^':
            case '!':
                pos++;
                return new Token(TokenType.OPERATOR, String.valueOf(c), 0, start);
            default:
                throw new CalculationException("Unexpected character " + c, start);
        }
    }
}
