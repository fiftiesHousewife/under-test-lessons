package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.function.IntPredicate;

/*
 * Text trimmed as the published pages have always trimmed it: white space is any character Unicode counts as a space,
 * the next-line control character (U+0085) and the no-break spaces included.
 */
final class Text {

    private Text() {
    }

    /* The text without white space at either end. */
    static String strip(final String text) {
        return strip(text, c -> Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '\u0085');
    }

    /* The text without any of the given characters at either end. */
    static String strip(final String text, final String characters) {
        return strip(text, c -> characters.indexOf(c) >= 0);
    }

    private static String strip(final String text, final IntPredicate trimmed) {
        int start = 0;
        int end = text.length();
        while (start < end && trimmed.test(text.charAt(start))) {
            start++;
        }
        while (end > start && trimmed.test(text.charAt(end - 1))) {
            end--;
        }
        return text.substring(start, end);
    }
}
