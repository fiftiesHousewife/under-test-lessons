package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* Tests a deck as it is published: its links, the player beside it and its place in the series. */
class DeckPageTest {

    private static final DeckPage.Place PLACE = new DeckPage.Place("first", "", "Lesson 2 of 2 · Pin \"it\" down");

    @Test
    void linksOtherDecksAndThePlayerAsPublished() {
        final String page = DeckPage.published("<a href=\"../../other/media/other.deck.html#1\">"
                + "<a href=\"../../other/media/else.deck.html\"><script src=\"../../_shared/slides/vendor/"
                + "asciinema-player/p.js\"></script></body></body>", PLACE);

        assertAll(
                () -> assertThat(page).startsWith("<a href=\"other.html#1\">"
                        + "<a href=\"../../other/media/else.deck.html\">"),
                () -> assertThat(page).contains("src=\"vendor/asciinema-player/p.js\""),
                () -> assertThat(page).endsWith("<script src=\"series.js\" data-previous=\"first\" data-next=\"\""
                        + " data-place=\"Lesson 2 of 2 · Pin &quot;it&quot; down\"></script></body></body>"),
                () -> assertThat(DeckPage.playsCasts(page)).isTrue());
    }

    @Test
    void leavesAPageWithNoBodyAndNoPlayerAsItIs() {
        final String page = DeckPage.published("<p>slides</p>", PLACE);

        assertAll(
                () -> assertThat(page).isEqualTo("<p>slides</p>"),
                () -> assertThat(DeckPage.playsCasts(page)).isFalse());
    }
}
