#!/usr/bin/env bash
#
# Build, test and package A Normal Calculator.
#
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT="$ROOT/out"
CLASSES="$OUT/classes"
TEST_CLASSES="$OUT/test-classes"
JAR="$OUT/a-normal-calculator.jar"

rm -rf "$OUT"
mkdir -p "$CLASSES" "$TEST_CLASSES"

echo "==> Compiling the library"
find "$ROOT/src" -name '*.java' ! -path '*/test/*' > "$OUT/sources.txt"
javac -encoding UTF-8 -d "$CLASSES" @"$OUT/sources.txt"

echo "==> Running the test suite"
find "$ROOT/src/test" -name '*.java' > "$OUT/test-sources.txt"
javac -encoding UTF-8 -cp "$CLASSES" -d "$TEST_CLASSES" @"$OUT/test-sources.txt"
java -cp "$CLASSES:$TEST_CLASSES" com.kneelmortals.calculator.CalculatorTest

echo "==> Building the jar"
jar --create --file "$JAR" --main-class com.kneelmortals.calculator.Main -C "$CLASSES" .
echo "Built $JAR"
