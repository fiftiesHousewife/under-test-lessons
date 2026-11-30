package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.util.ArrayList;
import java.util.List;

/*
 * Text split into lines and trimmed as the capture step has always done it, so the files it keeps stay the same: a line
 * ends at any of the breaks below (a carriage return and line feed together are one break), and white space is any
 * character Unicode counts as a space, the next-line control character (U+0085) and the no-break spaces included.
 */
final class TextLines {

    private static final String BREAKS = "\n\r\u000B\f\u001C\u001D\u001E\u0085  ";

    private TextLines() {
    }

    /* The text's lines, without their breaks; no empty line after a final break, and none at all for empty text. */
    static List<String> split(final String text) {
        final List<String> lines = new ArrayList<>();
        int start = 0;
        int at = 0;
        while (at < text.length()) {
            if (BREAKS.indexOf(text.charAt(at)) < 0) {
                at++;
                continue;
            }
            lines.add(text.substring(start, at));
            at += text.startsWith("\r\n", at) ? 2 : 1;
            start = at;
        }
        if (start < text.length()) {
            lines.add(text.substring(start));
        }
        return lines;
    }

    static boolean isSpace(final char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '\u0085';
    }

    /* The text without white space at its end. */
    static String stripEnd(final String text) {
        int end = text.length();
        while (end > 0 && isSpace(text.charAt(end - 1))) {
            end--;
        }
        return text.substring(0, end);
    }

    /* The text without white space at either end. */
    static String strip(final String text) {
        final String end = stripEnd(text);
        int start = 0;
        while (start < end.length() && isSpace(end.charAt(start))) {
            start++;
        }
        return end.substring(start);
    }

    /* The text's words, split at runs of white space, joined by single spaces. */
    static String singleSpaced(final String text) {
        final String stripped = strip(text);
        final StringBuilder spaced = new StringBuilder(stripped.length());
        for (int i = 0; i < stripped.length(); i++) {
            final char c = stripped.charAt(i);
            if (!isSpace(c)) {
                spaced.append(c);
            } else if (!isSpace(stripped.charAt(i - 1))) {
                spaced.append(' ');
            }
        }
        return spaced.toString();
    }

    /* At most this many characters from the start of the text, never splitting a character in two. */
    static String first(final String text, final int characters) {
        return text.codePointCount(0, text.length()) <= characters ? text
                : text.substring(0, text.offsetByCodePoints(0, characters));
    }

    /* How many characters the text holds, a character outside the basic plane counting once. */
    static int length(final String text) {
        return text.codePointCount(0, text.length());
    }

    /* The text on one line, for the log: carriage returns and line feeds become spaces. */
    static String oneLine(final String text) {
        return text.replace('\r', ' ').replace('\n', ' ');
    }
}
