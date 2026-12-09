package com.kneelmortals.calculator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The command line front end.
 *
 * <pre>
 * java -jar a-normal-calculator.jar "2 + 3 * 4"   evaluate one expression
 * java -jar a-normal-calculator.jar               start the interactive session
 * java -jar a-normal-calculator.jar --help        show the usage
 * </pre>
 */
public final class Main {

    /** The version printed by --version and in the banner. */
    public static final String VERSION = "2.0.0";

    private static final String PROMPT = "calc> ";

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            if (args[0].equals("--help") || args[0].equals("-h")) {
                printHelp();
                return;
            }
            if (args[0].equals("--version") || args[0].equals("-v")) {
                System.out.println("A Normal Calculator " + VERSION);
                return;
            }
            String expression = String.join(" ", args);
            try {
                System.out.println(ResultFormatter.format(new CalculatorEngine().evaluate(expression)));
            } catch (CalculationException error) {
                System.out.println(formatError(error, expression));
                System.exit(1);
            }
            return;
        }
        runSession();
    }

    private static void runSession() {
        CalculatorEngine engine = new CalculatorEngine();
        List<String> history = new ArrayList<>();

        System.out.println("A Normal Calculator " + VERSION);
        System.out.println("Type 'help' for the list of commands, 'exit' to leave.");
        System.out.println();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            while (true) {
                System.out.print(PROMPT);
                System.out.flush();

                String line = reader.readLine();
                if (line == null) {
                    System.out.println();
                    return;
                }

                String input = line.trim();
                if (input.isEmpty()) {
                    continue;
                }

                if (input.equals("exit") || input.equals("quit")) {
                    System.out.println("Bye.");
                    return;
                }
                if (input.equals("help")) {
                    printCommands();
                    continue;
                }
                if (input.equals("clear")) {
                    engine.clearVariables();
                    history.clear();
                    System.out.println("Cleared.");
                    continue;
                }
                if (input.equals("vars")) {
                    printVariables(engine.variables());
                    continue;
                }
                if (input.equals("history")) {
                    printHistory(history);
                    continue;
                }

                history.add(input);

                try {
                    System.out.println("  = " + ResultFormatter.format(engine.evaluate(input)));
                } catch (CalculationException error) {
                    System.out.println(indent(formatError(error, input)));
                } catch (ArithmeticException error) {
                    System.out.println("  Error: " + error.getMessage());
                }
            }
        } catch (IOException error) {
            System.out.println("Could not read from the terminal: " + error.getMessage());
        }
    }

    private static void printHelp() {
        System.out.println("A Normal Calculator " + VERSION);
        System.out.println();
        System.out.println("USAGE");
        System.out.println("  java -jar a-normal-calculator.jar \"2 + 3 * 4\"   evaluate a single expression");
        System.out.println("  java -jar a-normal-calculator.jar               start an interactive session");
        System.out.println("  java -jar a-normal-calculator.jar --help        show this text");
        System.out.println("  java -jar a-normal-calculator.jar --version     show the version");
        System.out.println();
        System.out.println("OPERATORS");
        System.out.println("  +  -  *  /  %     addition, subtraction, multiplication, division, remainder");
        System.out.println("  ^                power, right associative");
        System.out.println("  !                factorial, postfix");
        System.out.println("  =                assignment to a variable");
        System.out.println("  ( )              grouping");
        System.out.println();
        System.out.println("FUNCTIONS");
        System.out.println("  sqrt cbrt abs floor ceil round trunc signum");
        System.out.println("  ln log log2 log10 exp");
        System.out.println("  sin cos tan asin acos atan atan2 sinh cosh tanh");
        System.out.println("  pow hypot min max gcd lcm");
        System.out.println();
        System.out.println("CONSTANTS");
        System.out.println("  pi  e  tau  phi");
    }

    private static void printCommands() {
        System.out.println("COMMANDS");
        System.out.println("  help      show this list");
        System.out.println("  vars      show the variables in scope");
        System.out.println("  history   show the expressions you entered");
        System.out.println("  clear     forget the variables and the history");
        System.out.println("  exit      leave the session");
    }

    private static void printVariables(Map<String, Double> variables) {
        if (variables.isEmpty()) {
            System.out.println("  (no variables yet)");
            return;
        }
        variables.forEach((name, value) ->
                System.out.println("  " + name + " = " + ResultFormatter.format(value)));
    }

    private static void printHistory(List<String> history) {
        if (history.isEmpty()) {
            System.out.println("  (nothing yet)");
            return;
        }
        for (int i = 0; i < history.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + history.get(i));
        }
    }

    /** Builds a message with a caret under the character that caused the error. */
    static String formatError(CalculationException error, String input) {
        StringBuilder message = new StringBuilder("Error: ").append(error.getMessage());
        int position = error.position();
        if (position >= 0 && input != null && position <= input.length()) {
            message.append(System.lineSeparator());
            message.append("  ").append(input);
            message.append(System.lineSeparator());
            message.append("  ").append(" ".repeat(position)).append('^');
        }
        return message.toString();
    }

    private static String indent(String text) {
        return text.replace(System.lineSeparator(), System.lineSeparator() + "  ");
    }
}
