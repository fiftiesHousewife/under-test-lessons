package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.util.Arrays;

/*
 * A hand-drawn speech bubble, top right of a picture, pointing down towards the figure's head, with its words centred
 * in it: one to three lines, in a smaller size when a line is longer than ten characters, unless the large size is
 * asked for.
 */
final class Bubble {

    private static final String OUTLINE = "<path d=\"M190 70 C188 30 240 10 292 12 C346 14 394 34 394 74"
            + " C395 114 352 136 298 136 C282 136 268 135 254 131 L218 160 L230 124 C204 113 191 94 190 70 Z\""
            + " fill=\"#fff\" stroke=\"#111\" stroke-width=\"5\" stroke-linejoin=\"round\"/>";
    private static final int SHORT_LINE = 10;
    private static final int LARGE_SIZE = 26;
    private static final int SMALL = 21;
    private static final int LEADING = 4;
    private static final int MIDDLE = 82;

    private Bubble() {
    }

    /* The bubble with these words, a line feed between its lines. */
    static String of(final String words) {
        final int longest = Arrays.stream(words.split("\n", -1)).mapToInt(line -> line.codePointCount(0,
                line.length())).max().orElse(0);
        return of(words, longest <= SHORT_LINE ? LARGE_SIZE : SMALL);
    }

    /* The bubble with these words in the large size, for a picture shown small, its lines kept short. */
    static String large(final String words) {
        return of(words, LARGE_SIZE);
    }

    @SuppressFBWarnings(value = "POTENTIAL_XML_INJECTION", justification = "Every line of words is escaped")
    private static String of(final String words, final int size) {
        final String[] lines = words.split("\n", -1);
        final int first = MIDDLE - (lines.length - 1) * (size + LEADING) / 2;
        final StringBuilder text = new StringBuilder(OUTLINE);
        for (int i = 0; i < lines.length; i++) {
            text.append("<text x=\"290\" y=\"").append(first + i * (size + LEADING))
                    .append("\" text-anchor=\"middle\" font-family=\"Georgia, serif\" font-style=\"italic\""
                            + " font-weight=\"bold\" font-size=\"").append(size).append("\" fill=\"#111\">")
                    .append(escape(lines[i])).append("</text>");
        }
        return text.toString();
    }

    /* The text with the characters markup gives meaning to written as references, quotes included. */
    static String escape(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }
}
