package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.util.List;
import org.junit.jupiter.api.Test;

/* Tests a run written as an asciicast: its header, its timing and its colours. */
class AsciicastTest {

    private final Asciicast asciicast = new Asciicast(CleanOutput.at("/repo", "/home/pat"));

    @Test
    void writesAHeaderTheCommandAndEachLine() {
        final String cast = asciicast.of("./gradlew test", "one\ntwo", List.of());

        assertThat(cast).isEqualTo("""
                {"version": 2, "width": 80, "height": 5, "env": {"TERM": "xterm-256color"}, "title": "./gradlew test"}
                [0.0, "o", "$ ./gradlew test\\r\\n"]
                [0.01, "o", "one\\r\\n"]
                [0.02, "o", "two\\r\\n"]
                """);
    }

    @Test
    void sizesTheScreenToTheLongestLineAndAtMostOneScreen() {
        final String wide = asciicast.of("c", "x".repeat(100) + "\n" + "y\n".repeat(40), List.of());
        final String widest = asciicast.of("c", "x".repeat(300), List.of());
        final String empty = asciicast.of("c", "", List.of());
        assertAll(
                () -> assertThat(wide).startsWith("{\"version\": 2, \"width\": 102, \"height\": 36,"),
                () -> assertThat(widest).startsWith("{\"version\": 2, \"width\": 160, \"height\": 4,"),
                () -> assertThat(empty).startsWith("{\"version\": 2, \"width\": 82, \"height\": 3,"));
    }

    @Test
    void timesEachLineByThePrintedLineThatReadsTheSame() {
        final List<TimedLine> printed = List.of(new TimedLine(0.5, "Picked up JAVA_TOOL_OPTIONS: x"),
                new TimedLine(1.2, "\u001b[32mfirst line\u001b[0m"), new TimedLine(2.0, ""),
                new TimedLine(3.0, "second line, longer than kept"), new TimedLine(4.0, "third"));
        final List<String> events = asciicast.of("c", "first line\nsecond line\nunmatched\nthird", printed).lines()
                .skip(2).map(line -> line.substring(0, line.indexOf(','))).toList();

        assertThat(events).containsExactly("[1.21", "[3.02", "[3.03", "[4.04");
    }

    @Test
    void neverGoesBackInTime() {
        final List<TimedLine> printed = List.of(new TimedLine(5.0, "late"), new TimedLine(1.0, "early"));

        assertThat(asciicast.of("c", "late\nearly", printed)).contains("[5.01, \"o\", \"late").contains(
                "[5.02, \"o\", \"early");
    }

    @Test
    void coloursResultsAndMakesTheSummaryBold() {
        assertAll(
                () -> assertThat(Asciicast.coloured("ATest > a() PASSED")).isEqualTo(
                        "ATest > a() \u001b[32mPASSED\u001b[0m"),
                () -> assertThat(Asciicast.coloured("FAILED, SKIPPED, UNPASSED")).isEqualTo(
                        "\u001b[31mFAILED\u001b[0m, \u001b[33mSKIPPED\u001b[0m, UNPASSED"),
                () -> assertThat(Asciicast.coloured("3 tests completed, 1 failed")).isEqualTo(
                        "\u001b[1m3 tests completed, 1 failed\u001b[0m"),
                () -> assertThat(Asciicast.coloured("All 4 tests passed.")).startsWith("\u001b[1m"),
                () -> assertThat(Asciicast.coloured("All 4 tests passed. Or not")).doesNotStartWith("\u001b[1m"));
    }
}
