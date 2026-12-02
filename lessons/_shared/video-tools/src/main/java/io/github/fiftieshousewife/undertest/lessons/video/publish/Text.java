package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.function.IntPredicate;
import java.util.regex.Pattern;

/*
 * Text trimmed as the published pages have always trimmed it: white space is any character Unicode counts as a space,
 * the next-line control character (U+0085) and the no-break spaces included. And a line of markdown as plain words.
 */
final class Text {

    private static final Pattern MARKS = Pattern.compile("[*`]");

    private Text() {
    }

    /* The text without white space at either end. */
    static String strip(final String text) {
        return strip(text, c -> Character.isWhitespace(c) || Character.isSpaceChar(c) || c == '\u0085');
    }

    /* A line of markdown as plain words: a link as its words, without bold, italics or code marks. */
    static String plain(final String markdown) {
        return strip(MARKS.matcher(withoutLinks(markdown)).replaceAll(""));
    }

    /* Each markdown link, [words](address), as its words alone. */
    private static String withoutLinks(final String markdown) {
        final StringBuilder plain = new StringBuilder(markdown);
        int open = plain.indexOf("[");
        while (open >= 0) {
            final int middle = plain.indexOf("](", open);
            final int close = middle < 0 ? -1 : plain.indexOf(")", middle);
            if (close < 0) {
                break;
            }
            plain.replace(middle, close + 1, "").deleteCharAt(open);
            open = plain.indexOf("[", open);
        }
        return plain.toString();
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
