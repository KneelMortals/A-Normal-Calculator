# A Normal Calculator

A command-line expression evaluator written in Java. It parses an expression
into an abstract syntax tree, evaluates that tree, and prints a clean result —
with operator precedence, functions, constants and variables instead of a
single row of buttons.

No dependencies, no build tool, no framework. A JDK and one command are
enough.

## Quick start

### macOS and Linux

```sh
git clone https://github.com/KneelMortals/A-Normal-Calculator.git
cd A-Normal-Calculator
./run
```

### Windows

```bat
git clone https://github.com/KneelMortals/A-Normal-Calculator.git
cd A-Normal-Calculator
run.cmd
```

The launcher compiles the sources into `out/classes` and starts the
calculator. Later runs reuse the compiled classes.

To evaluate one expression and exit, pass it as an argument:

```sh
./run "2 + 3 * 4"
# 14
```

## Requirements

- macOS, Linux or Windows
- A JDK 21 or newer — the source uses records, sealed interfaces and pattern
  matching for `instanceof`

If you do not have one, grab it from [Adoptium](https://adoptium.net/).

## What it does

- **Correct precedence and associativity** — `2 + 3 * 4` is `14`, not `20`,
  and `2 ^ 3 ^ 2` is `512` because the power operator is right associative.
- **30 built-in functions** — roots, logarithms, trigonometry, hyperbolics,
  rounding, `pow`, `hypot`, `min`, `max`, `gcd` and `lcm`.
- **4 constants** — `pi`, `e`, `tau` and `phi`.
- **Variables** — `x = 5` defines a name that stays in scope for the session,
  and `vars` lists them.
- **Factorial** — postfix `!`, for whole numbers up to 170.
- **Implicit multiplication** — `2(3 + 4)` and `3pi` work the way a phone
  calculator does, but `x y` is still an error rather than a silent product.
- **Scientific notation** — `2e3` is `2000`, `1.5e-2` is `0.015`.
- **Errors that point at the problem** — the message repeats your input and
  puts a caret under the exact character that caused the failure.

## Examples

| Expression | Result | Why it is interesting |
| --- | --- | --- |
| `2 + 3 * 4` | `14` | precedence, not left to right |
| `(2 + 3) * 4` | `20` | grouping wins over precedence |
| `2 ^ 3 ^ 2` | `512` | the power operator is right associative |
| `-2 ^ 2` | `-4` | unary minus binds looser than the power operator |
| `10 % 3` | `1` | remainder |
| `5!` | `120` | postfix factorial |
| `sqrt(16)` | `4` | functions |
| `log(1000)` | `3` | base-10 logarithm |
| `gcd(12, 18)` | `6` | whole numbers only |
| `2(3 + 4)` | `14` | implicit multiplication |
| `3pi` | `9.424777960769` | implicit multiplication with a constant |
| `x = 5` then `x * 2` | `10` | variables stay in scope |
| `0.1 + 0.2` | `0.3` | the floating point noise is rounded away |

## Commands

| Command | Effect |
| --- | --- |
| `./run` | Start the interactive calculator |
| `./run "2 + 3 * 4"` | Evaluate one expression and exit |
| `help` | Show the commands of the interactive session |
| `vars` | Show the variables in scope |
| `history` | Show the expressions you entered |
| `clear` | Forget the variables and the history |
| `exit` | Leave the session |

## Errors

```sh
$ ./run "1 / 0"
Error: Division by zero

$ ./run "2 @ 3"
Error: Unexpected character '@'
  2 @ 3
    ^
```

Every failure raises a `CalculationException` carrying the position of the
offending character, so the command line can point a caret at it.

## Architecture

The pipeline is deliberately split into four stages, and each stage is a small
class with one job:

```text
source text
    |
    v
Lexer ......... text  -> tokens        (numbers, names, operators)
    |
    v
Parser ........ tokens -> syntax tree  (recursive descent, precedence climbing)
    |
    v
Evaluator ....... tree  -> value        (walks the tree, reads and writes the scope)
    |
    v
ResultFormatter  value -> text         (rounds the floating point noise away)
```

The grammar the parser accepts:

```text
expression     := assignment
assignment     := IDENTIFIER '=' expression
expression     := additive
additive       := multiplicative (('+' | '-') multiplicative)*
multiplicative := unary (('*' | '/' | '%') unary)*
unary          := ('+' | '-') unary | power
power          := postfix ('^' unary)?           // right associative
postfix        := primary ('!')*
primary        := NUMBER | IDENTIFIER
                | IDENTIFIER '(' arguments ')'
                | '(' expression ')'
```

## Using it as a library

```java
CalculatorEngine engine = new CalculatorEngine();
engine.evaluate("x = 5");
double result = engine.evaluate("x * 2");   // 10
```

## Project layout

```text
A-Normal-Calculator/
├── run                              compile and start (macOS and Linux)
├── run.cmd                          compile and start (Windows)
└── src/com/kneelmortals/calculator/
    ├── Lexer.java
    ├── Parser.java
    ├── Node.java
    ├── Evaluator.java
    ├── Scope.java
    ├── Builtins.java
    ├── ResultFormatter.java
    ├── CalculatorEngine.java
    ├── Main.java
    ├── Token.java
    ├── TokenType.java
    └── CalculationException.java
```

## License

MIT — see [LICENSE](LICENSE).