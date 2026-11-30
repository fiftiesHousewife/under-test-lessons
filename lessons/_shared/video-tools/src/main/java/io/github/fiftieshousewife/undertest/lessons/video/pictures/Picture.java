package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * One picture of the black-and-white set: a figure, standing at the bottom of a square, and, when the slide has words
 * for it, a hand-drawn speech bubble top right, pointing down towards the figure's head. The SVG is written as text,
 * so every number and attribute stays where it has always been.
 */
final class Picture {

    private static final Pattern VIEW_BOX = Pattern.compile("viewBox=\"([^\"]+)\"");
    private static final Pattern OPENING = Pattern.compile("^.*?<svg[^>]*>", Pattern.DOTALL);
    private static final Pattern CLOSING = Pattern.compile("</svg>\\z");
    private static final Pattern AROUND = Pattern.compile("\\A[\\s\\x1c-\\x1f]+|[\\s\\x1c-\\x1f]+\\z",
            Pattern.UNICODE_CHARACTER_CLASS);

    private Picture() {
    }

    /* The picture of this figure, with a bubble of these words unless there are none. */
    static String compose(final String figure, final String words) {
        final boolean speaks = !words.isEmpty();
        return "<svg viewBox=\"0 0 400 400\" xmlns=\"http://www.w3.org/2000/svg\">"
                + "<svg x=\"" + (speaks ? -10 : 10) + "\" y=\"40\" width=\"" + (speaks ? 330 : 380)
                + "\" height=\"360\" viewBox=\"" + viewBox(figure) + "\" preserveAspectRatio=\"xMidYMax meet\">"
                + drawing(figure) + "</svg>" + (speaks ? Bubble.of(words) : "") + "</svg>\n";
    }

    /* The first viewBox in the figure's SVG. */
    static String viewBox(final String svg) {
        final Matcher box = VIEW_BOX.matcher(svg);
        if (!box.find()) {
            throw new IllegalArgumentException("A figure has no viewBox");
        }
        return box.group(1);
    }

    /* The drawing inside the figure's outermost svg element, without the white space around it. */
    static String drawing(final String svg) {
        final String body = AROUND.matcher(OPENING.matcher(svg).replaceFirst("")).replaceAll("");
        return CLOSING.matcher(body).replaceFirst("");
    }
}
