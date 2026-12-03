package io.github.fiftieshousewife.undertest.lessons.video.pictures;

/**
 * A wide picture for a small space, such as a card on the published home page: a hand-drawn figure on the left and,
 * beside its head, a speech bubble with a few words in the bubble's large size, so they stay readable when the
 * picture is shown a few hundred pixels wide. The picture is cropped close round the two.
 */
public final class SpeakingFigure {

    private SpeakingFigure() {
    }

    /**
     * The picture of a figure saying some words.
     *
     * @param figure the figure's SVG, as in {@code lessons/_shared/slides/figures/}
     * @param words up to three short lines, a line feed between them, ten characters or so each; none for a figure
     *     alone, in the slides' square
     * @return the picture's SVG
     */
    public static String of(final String figure, final String words) {
        if (words.isEmpty()) {
            return Picture.compose(figure, words);
        }
        return "<svg viewBox=\"60 8 338 154\" xmlns=\"http://www.w3.org/2000/svg\">"
                + "<svg x=\"62\" y=\"10\" width=\"130\" height=\"152\" viewBox=\"" + Picture.viewBox(figure)
                + "\" preserveAspectRatio=\"xMidYMax meet\">" + Picture.drawing(figure) + "</svg>"
                + Bubble.large(words) + "</svg>\n";
    }
}
