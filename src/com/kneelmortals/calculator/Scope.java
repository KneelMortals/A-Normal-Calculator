package com.kneelmortals.calculator;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** The variables that are currently in scope. */
public final class Scope {

    private final Map<String, Double> variables = new LinkedHashMap<>();

    /** The value of a variable, or null when it is not defined. */
    public Double get(String name) {
        return variables.get(name);
    }

    /** Defines or updates a variable. */
    public void set(String name, double value) {
        variables.put(name, value);
    }

    /** True when no variable has been defined yet. */
    public boolean isEmpty() {
        return variables.isEmpty();
    }

    /** The variables in scope, in insertion order. */
    public Map<String, Double> asMap() {
        return Collections.unmodifiableMap(variables);
    }

    /** Forgets every variable. */
    public void clear() {
        variables.clear();
    }
}
