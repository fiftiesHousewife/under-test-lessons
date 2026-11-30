package io.github.fiftieshousewife.undertest.lessons.annotations;

/*
 * A GitHub error annotation, written the way GitHub reads workflow commands: a property's %, carriage returns, line
 * feeds, colons and commas as %25, %0D, %0A, %3A and %2C; the message's % and line feeds as %25 and %0A, so it keeps
 * its lines, and its carriage returns dropped.
 */
final class Annotation {

    private static final int LIMIT = 4000;

    private Annotation() {
    }

    /* An error annotation with this title; the message is cut near where GitHub would cut it. */
    static String error(final String title, final String message) {
        return "::error title=" + property(title) + "::" + data(Text.first(message, LIMIT));
    }

    static String data(final String text) {
        return text.replace("%", "%25").replace("\r", "").replace("\n", "%0A");
    }

    static String property(final String text) {
        return text.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A").replace(":", "%3A")
                .replace(",", "%2C");
    }
}
