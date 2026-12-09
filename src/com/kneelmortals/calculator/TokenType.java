package com.kneelmortals.calculator;

/**
 * The kinds of token the lexer can produce.
 */
public enum TokenType {
    NUMBER,
    IDENTIFIER,
    OPERATOR,
    LEFT_PAREN,
    RIGHT_PAREN,
    COMMA,
    ASSIGN,
    END
}
