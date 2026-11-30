package io.github.fiftieshousewife.undertest.techniques.verification;

import java.util.Map;

/*
 * Which rules for int KeY proves with. KEYS_DEFAULT is KeY's own default, under which an int is a mathematical whole
 * number, so adding two never overflows. JAVAS is Java's rules: an int has 32 bits, and a sum past the largest wraps
 * round to a negative number.
 */
enum IntegerRules {

    KEYS_DEFAULT(Map.of()),
    JAVAS(Map.of("intRules", "intRules:javaSemantics"));

    private final Map<String, String> settings;

    IntegerRules(final Map<String, String> settings) {
        this.settings = settings;
    }

    // KeY's settings for these rules, to put over its defaults.
    Map<String, String> choices() {
        return settings;
    }
}
