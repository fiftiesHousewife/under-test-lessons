package io.github.fiftieshousewife.undertest.lessons.annotations;

import java.util.regex.Pattern;

/*
 * Text trimmed and cut as the build's annotations always have been: white space is any character Unicode counts as
 * white space, and the four separator controls (U+001C to U+001F); a character outside the basic plane counts once.
 */
final class Text {

    static final String SPACES = "\\s\\x1c-\\x1f";
    static final String SPACE = "[" + SPACES + "]";

    private static final Pattern AT_START = Pattern.compile("\\A" + SPACE + "+", Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern AT_END = Pattern.compile(SPACE + "+\\z", Pattern.UNICODE_CHARACTER_CLASS);

    private Text() {
    }

    /* The text without white space at its end. */
    static String stripEnd(final String text) {
        return AT_END.matcher(text).replaceFirst("");
    }

    /* The text without white space at either end. */
    static String strip(final String text) {
        return AT_START.matcher(stripEnd(text)).replaceFirst("");
    }

    /* At most this many characters from the start of the text, never splitting a character in two. */
    static String first(final String text, final int characters) {
        return text.codePointCount(0, text.length()) <= characters ? text
                : text.substring(0, text.offsetByCodePoints(0, characters));
    }
}
