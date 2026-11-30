package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* Tests splitting and trimming text as the capture step always has. */
class TextLinesTest {

    @Test
    void splitsAtEveryKindOfLineBreak() {
        assertAll(
                () -> assertThat(TextLines.split("a\nb\r\nc\rd\u000Be\u0085f")).containsExactly("a", "b", "c", "d", "e",
                        "f"),
                () -> assertThat(TextLines.split("a\n\nb\n")).containsExactly("a", "", "b"),
                () -> assertThat(TextLines.split("")).isEmpty(),
                () -> assertThat(TextLines.split("\r\n")).containsExactly(""));
    }

    @Test
    void stripsUnicodeSpaceAndTheNextLineControl() {
        assertAll(
                () -> assertThat(TextLines.strip(" \t a b\u0085　 ")).isEqualTo("a b"),
                () -> assertThat(TextLines.stripEnd("  a  ")).isEqualTo("  a"),
                () -> assertThat(TextLines.strip("   ")).isEmpty());
    }

    @Test
    void joinsWordsWithSingleSpaces() {
        assertAll(
                () -> assertThat(TextLines.singleSpaced("  ./gradlew \t :a:test   -Pcode=answer ")).isEqualTo(
                        "./gradlew :a:test -Pcode=answer"),
                () -> assertThat(TextLines.singleSpaced("")).isEmpty());
    }

    @Test
    void countsAndCutsWholeCharacters() {
        final String clef = "𝄞";
        assertAll(
                () -> assertThat(TextLines.length(clef + "ab")).isEqualTo(3),
                () -> assertThat(TextLines.first(clef + "ab", 2)).isEqualTo(clef + "a"),
                () -> assertThat(TextLines.first("ab", 5)).isEqualTo("ab"),
                () -> assertThat(TextLines.oneLine("a\r\nb")).isEqualTo("a  b"));
    }
}
