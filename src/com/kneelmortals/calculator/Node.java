package com.kneelmortals.calculator;

import java.util.List;

/**
 * The abstract syntax tree produced by the parser.
 *
 * <p>Every node is a record, so the tree is immutable and easy to inspect.
 */
public sealed interface Node {

    /** A literal number. */
    record NumberNode(double value) implements Node {}

    /** A named constant such as {@code pi}. */
    record ConstantNode(String name, double value) implements Node {}

    /** A reference to a variable in the current scope. */
    record VariableNode(String name) implements Node {}

    /** An assignment, such as {@code x = 5}. */
    record AssignNode(String name, Node value) implements Node {}

    /** A unary plus or minus. */
    record UnaryNode(char operator, Node operand) implements Node {}

    /** A binary operation. */
    record BinaryNode(char operator, Node left, Node right) implements Node {}

    /** A function call. */
    record FunctionNode(String name, List<Node> arguments) implements Node {}

    /** A postfix factorial. */
    record FactorialNode(Node operand) implements Node {}

    /** An explicitly parenthesised expression, kept so implicit multiplication can be detected. */
    record GroupNode(Node inner) implements Node {}
}
