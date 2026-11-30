package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * What a part of a test map is, which sets how it is drawn: a caller (whoever sends the system its requests: a person,
 * another system or a test), the application's own code, a store such as a database, an external service it calls
 * over the network, a file it reads or writes, or the clock it reads the time from.
 */
public enum Kind {
    CALLER, CODE, STORE, EXTERNAL, FILE, CLOCK;

    /** The kind a map file names, in lower case. */
    public static Kind named(final String word) {
        return Arrays.stream(values()).filter(kind -> kind.word().equals(word)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no kind of part \"" + word + "\"; the kinds are "
                        + Arrays.stream(values()).map(Kind::word).collect(Collectors.joining(", "))));
    }

    /** The kind as a map file writes it. */
    public String word() {
        return name().toLowerCase(Locale.ROOT);
    }
}
