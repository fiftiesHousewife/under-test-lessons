package io.github.fiftieshousewife.undertest.lessons.annotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* Tests writing annotations the way GitHub reads them. */
class AnnotationTest {

    @Test
    void keepsTheMessagesLinesAndEscapesItsPercentSigns() {
        assertThat(Annotation.error("A test failed", "100% sure\r\nor not")).isEqualTo(
                "::error title=A test failed::100%25 sure%0Aor not");
    }

    @Test
    void escapesATitlesColonsCommasAndLineBreaks() {
        assertThat(Annotation.property("a:b,c%d\r\ne")).isEqualTo("a%3Ab%2Cc%25d%0D%0Ae");
    }

    @Test
    void cutsALongMessageWithoutSplittingACharacter() {
        final String clef = "𝄞";
        final String message = Annotation.error("t", clef.repeat(4001)).substring("::error title=t::".length());
        assertAll(
                () -> assertThat(message).isEqualTo(clef.repeat(4000)),
                () -> assertThat(Text.first("ab", 5)).isEqualTo("ab"));
    }

    @Test
    void stripsUnicodeSpaceAndTheSeparatorControls() {
        assertAll(
                () -> assertThat(Text.strip("\u001c  a b　\n")).isEqualTo("a b"),
                () -> assertThat(Text.stripEnd("  a \u0085")).isEqualTo("  a"),
                () -> assertThat(Text.strip(" \t ")).isEmpty());
    }
}
