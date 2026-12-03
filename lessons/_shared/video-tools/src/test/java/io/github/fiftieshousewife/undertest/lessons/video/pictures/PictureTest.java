package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* Tests a picture's text: the figure placed in the square, and the bubble beside it. */
class PictureTest {

    private static final String FIGURE = "<?xml version=\"1.0\"?>\n<svg xmlns=\"http://www.w3.org/2000/svg\"\n"
            + " viewBox=\"1 2 3 4\">\n  <g><path d=\"M0 0\"/></g>\n</svg>\n";

    @Test
    void placesAFigureWithoutWordsAcrossTheSquare() {
        assertThat(Picture.compose(FIGURE, "")).isEqualTo("<svg viewBox=\"0 0 400 400\""
                + " xmlns=\"http://www.w3.org/2000/svg\"><svg x=\"10\" y=\"40\" width=\"380\" height=\"360\""
                + " viewBox=\"1 2 3 4\" preserveAspectRatio=\"xMidYMax meet\"><g><path d=\"M0 0\"/></g>\n"
                + "</svg></svg>\n");
    }

    @Test
    void movesAFigureWithWordsLeftForItsBubble() {
        final String picture = Picture.compose(FIGURE, "Caught it!");
        assertAll(
                () -> assertThat(picture).contains("<svg x=\"-10\" y=\"40\" width=\"330\""),
                () -> assertThat(picture).contains("stroke-linejoin=\"round\"/><text x=\"290\" y=\"82\""),
                () -> assertThat(picture).endsWith("fill=\"#111\">Caught it!</text></svg>\n"));
    }

    @Test
    void centresTwoLinesAndShrinksLongOnes() {
        final String bubble = Bubble.of("Plant a bug,\nrun the tests");
        assertAll(
                () -> assertThat(bubble).contains("y=\"70\"", "y=\"95\"", "font-size=\"21\""),
                () -> assertThat(Bubble.of("Since\nwhen?")).contains("y=\"67\"", "y=\"97\"", "font-size=\"26\""),
                () -> assertThat(Bubble.escape("≥ & <'\">")).isEqualTo("≥ &amp; &lt;&#x27;&quot;&gt;"));
    }

    @Test
    void putsASpeakingFigureBesideItsBubbleInAWidePicture() {
        final String picture = SpeakingFigure.of(FIGURE, "What does\nit do?");
        assertAll(
                () -> assertThat(picture).startsWith("<svg viewBox=\"60 8 338 154\"")
                        .contains("viewBox=\"1 2 3 4\"", "<g><path d=\"M0 0\"/></g>", ">What does</text>"),
                () -> assertThat(picture).contains("font-size=\"26\"").doesNotContain("font-size=\"21\""),
                () -> assertThat(SpeakingFigure.of(FIGURE, "")).isEqualTo(Picture.compose(FIGURE, "")));
    }

    @Test
    void needsAViewBox() {
        assertAll(
                () -> assertThatThrownBy(() -> Picture.viewBox("<svg>")).isInstanceOf(IllegalArgumentException.class),
                () -> assertThat(Picture.drawing("  <g/>  ")).isEqualTo("<g/>"));
    }

    @Test
    void givesEachPictureItsFigureAndWords() {
        assertAll(
                () -> assertThat(Roles.figure("scales")).isEqualTo("compare"),
                () -> assertThat(Roles.figure("pizza")).isEqualTo("example"),
                () -> assertThat(Roles.figure("road")).isEqualTo("explaining"),
                () -> assertThat(Roles.words("basket")).isEqualTo("5% off\nover £50"),
                () -> assertThat(Roles.words("road")).isEmpty());
    }
}
