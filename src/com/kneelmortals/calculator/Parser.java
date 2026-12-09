package com.kneelmortals.calculator;

import java.util.ArrayList;
import java.util.List;

/**
 * A recursive-descent parser with operator precedence climbing.
 *
 * <pre>
 * expression     := assignment
 * assignment     := IDENTIFIER '=' expression
 * expression     := additive
 * additive       := multiplicative (('+' | '-') multiplicative)*
 * multiplicative := unary (('*' | '/' | '%') unary)*
 * unary          := ('+' | '-') unary | power
 * power          := postfix ('^' unary)?           // right associative
 * postfix        := primary ('!')*
 * primary        := NUMBER | IDENTIFIER
 *                 | IDENTIFIER '(' arguments ')'
 *                 | '(' expression ')'
 * </pre>
 */
public final class Parser {

    private final List<Token> tokens;
    private int index;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    /** Parses a token list into an abstract syntax tree. */
    public Node parse() {
        Node node = parseAssignment();
        Token next = peek();
        if (!next.is(TokenType.END)) {
            throw new CalculationException("Unexpected " + next.describe(), next.position());
        }
        return node;
    }

    private Node parseAssignment() {
        if (peek().is(TokenType.IDENTIFIER) && peekNext().is(TokenType.ASSIGN)) {
            Token name = next();
            next(); // consume '='
            return new Node.AssignNode(name.text(), parseAssignment());
        }
        return parseAdditive();
    }

    private Node parseAdditive() {
        Node left = parseMultiplicative();

        while (peek().isOperator("+") || peek().isOperator("-")) {
            Token operator = next();
            Node right = parseMultiplicative();
            left = new Node.BinaryNode(operator.text().charAt(0), left, right);
        }
        return left;
    }

    private Node parseMultiplicative() {
        Node left = parseUnary();

        while (true) {
            Token token = peek();

            if (token.isOperator("*") || token.isOperator("/") || token.isOperator("%")) {
                next();
                Node right = parseUnary();
                left = new Node.BinaryNode(token.text().charAt(0), left, right);
                continue;
            }

            if (startsImplicitProduct(left, token)) {
                Node right = parseUnary();
                left = new Node.BinaryNode('*', left, right);
                continue;
            }

            return left;
        }
    }

    /**
     * Detects the implicit multiplication that most calculators accept, such as
     * {@code 2(3+4)} or {@code 3pi}. It is deliberately conservative: only a
     * literal number or a parenthesised group may be followed by a factor, so
     * {@code x y} stays an error instead of silently becoming a product.
     */
    private boolean startsImplicitProduct(Node left, Token token) {
        boolean leftAllows = left instanceof Node.NumberNode || left instanceof Node.GroupNode;
        if (!leftAllows) {
            return false;
        }
        if (token.is(TokenType.LEFT_PAREN)) {
            return true;
        }
        if (token.is(TokenType.IDENTIFIER)) {
            return Builtins.isConstant(token.text()) || peekNext().is(TokenType.LEFT_PAREN);
        }
        return false;
    }

    private Node parseUnary() {
        Token token = peek();
        if (token.isOperator("-") || token.isOperator("+")) {
            next();
            Node operand = parseUnary();
            return token.isOperator("-")
                    ? new Node.UnaryNode('-', operand)
                    : new Node.UnaryNode('+', operand);
        }
        return parsePower();
    }

    private Node parsePower() {
        Node base = parsePostfix();
        if (peek().isOperator("^")) {
            next();
            // Right associative, and the exponent may itself be signed: 2^-2.
            Node exponent = parseUnary();
            return new Node.BinaryNode('^', base, exponent);
        }
        return base;
    }

    private Node parsePostfix() {
        Node node = parsePrimary();
        while (peek().isOperator("!")) {
            next();
            node = new Node.FactorialNode(node);
        }
        return node;
    }

    private Node parsePrimary() {
        Token token = peek();

        if (token.is(TokenType.NUMBER)) {
            next();
            return new Node.NumberNode(token.value());
        }

        if (token.is(TokenType.LEFT_PAREN)) {
            next();
            Node inner = parseAssignment();
            expect(TokenType.RIGHT_PAREN, "')'");
            return new Node.GroupNode(inner);
        }

        if (token.is(TokenType.IDENTIFIER)) {
            next();
            String name = token.text();

            if (peek().is(TokenType.LEFT_PAREN)) {
                if (!Builtins.isFunction(name)) {
                    throw new CalculationException("Unknown function " + name, token.position());
                }
                next(); // consume '('
                List<Node> arguments = new ArrayList<>();
                if (!peek().is(TokenType.RIGHT_PAREN)) {
                    arguments.add(parseAssignment());
                    while (peek().is(TokenType.COMMA)) {
                        next();
                        arguments.add(parseAssignment());
                    }
                }
                expect(TokenType.RIGHT_PAREN, "')'");
                return new Node.FunctionNode(name, List.copyOf(arguments));
            }

            if (Builtins.isConstant(name)) {
                return new Node.ConstantNode(name, Builtins.CONSTANTS.get(name));
            }
            return new Node.VariableNode(name);
        }

        throw new CalculationException("Unexpected " + token.describe(), token.position());
    }

    private void expect(TokenType type, String expected) {
        Token token = peek();
        if (!token.is(type)) {
            throw new CalculationException(
                    "Expected " + expected + " but found " + token.describe(), token.position());
        }
        next();
    }

    private Token peek() {
        return tokens.get(index);
    }

    private Token peekNext() {
        return index + 1 < tokens.size() ? tokens.get(index + 1) : tokens.get(tokens.size() - 1);
    }

    private Token next() {
        Token token = tokens.get(index);
        if (index < tokens.size() - 1) {
            index++;
        }
        return token;
    }
}
