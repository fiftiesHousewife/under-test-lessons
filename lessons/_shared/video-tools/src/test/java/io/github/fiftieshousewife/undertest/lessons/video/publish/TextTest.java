package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* Tests trimming text as the published pages always have. */
class TextTest {

    @Test
    void trimsWhiteSpaceNoBreakSpacesIncluded() {
        assertAll(
                () -> assertThat(Text.strip("  words\t\u0085")).isEqualTo("words"),
                () -> assertThat(Text.strip("   ")).isEmpty());
    }

    @Test
    void trimsTheCharactersGiven() {
        assertThat(Text.strip("[[a, b]]", "[]")).isEqualTo("a, b");
    }
}
