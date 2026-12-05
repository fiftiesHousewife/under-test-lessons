package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/*
 * The deck in review mode, where the voice review answers at localhost: Problem pauses it and keeps a note with the
 * slide and the sentence being said, and Check fixes plays a fixed problem's slide to accept it. Runs
 * deck-review.test.js with Node, where Node is installed.
 */
class DeckReviewTest {

    @Test
    void keepsAProblemWithItsSlideAndChecksAFix() {
        Assumptions.assumeTrue(Node.installed(), "needs Node");
        final String report = Node.onTheDeck("/deck-review.test.js");

        assertThat(report).doesNotContain("FAIL").contains("ok   with none left to check, the box closes");
    }
}
