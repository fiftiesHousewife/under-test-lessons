package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/*
 * The deck's Listen control keeps playing slide after slide in a browser that guards autoplay (as Safari does), and
 * says when the last slide has been read. Runs deck-listen.test.js with Node, where Node is installed.
 */
class DeckListenTest {

    @Test
    void keepsPlayingEverySlideAfterTheFirstClick() {
        Assumptions.assumeTrue(Node.installed(), "needs Node");
        final String report = Node.onTheDeck("/deck-listen.test.js");

        assertThat(report).doesNotContain("FAIL").contains("ok   the third slide plays after the second");
    }
}
