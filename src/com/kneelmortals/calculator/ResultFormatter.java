package com.kneelmortals.calculator;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Turns a raw {@code double} into a result that reads well. */
public final class ResultFormatter {

    /** How many decimal places survive before the result is rounded. */
    private static final int MAX_DECIMALS = 12;

    private ResultFormatter() {
    }

    /**
     * Formats a value without the noise a raw double would add: 14 instead of
     * 14.0, and 0.3 instead of 0.30000000000000004.
     */
    public static String format(double value) {
        if (Double.isNaN(value)) {
            return "NaN";
        }
        if (Double.isInfinite(value)) {
            return value > 0 ? "Infinity" : "-Infinity";
        }
        if (value == 0) {
            return "0";
        }

        BigDecimal decimal = BigDecimal.valueOf(value);
        if (decimal.scale() > MAX_DECIMALS) {
            decimal = decimal.setScale(MAX_DECIMALS, RoundingMode.HALF_UP);
        }
        decimal = decimal.stripTrailingZeros();

        // Plain notation for everyday values, scientific notation for the
        // extremes: 20 stays 20, but 1e300 does not become 300 digits.
        double magnitude = Math.abs(value);
        if (magnitude >= 1e15 || magnitude < 1e-9) {
            return decimal.toString();
        }
        return decimal.toPlainString();
    }
}
