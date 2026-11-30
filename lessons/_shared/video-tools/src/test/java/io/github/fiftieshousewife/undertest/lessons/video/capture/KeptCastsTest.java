package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests casts made from kept outputs, at an even pace, for runs that can't be repeated. */
class KeptCastsTest {

    @TempDir
    Path root;

    @Test
    void pacesLinesEvenlyAfterASecond() {
        assertThat(KeptCasts.evenlyPaced(List.of("a", "b", "c"))).containsExactly(new TimedLine(1.0, "a"),
                new TimedLine(1.15, "b"), new TimedLine(1.0 + 0.15 * 2, "c"));
    }

    @Test
    void readsAKeptFileWithAnyLineBreaksAndNoTrailingEmptyLines() throws IOException {
        final Path file = Files.writeString(root.resolve("01.txt"), "$ c\r\nline\rlast\n\n\n");

        assertThat(KeptCasts.lines(file)).containsExactly("$ c", "line", "last");
    }

    @Test
    void makesACastBesideEachKeptOutput() throws IOException {
        final Path folder = Files.createDirectories(LessonCapture.folder(root, "demo"));
        Files.writeString(folder.resolve("01.txt"), "$ ./gradlew test\nATest > a() PASSED\n1 test passed.\n");
        Files.writeString(folder.resolve("answer.txt"), "no command line\n");
        Files.writeString(folder.resolve("notes.md"), "not an output\n");

        final int made = KeptCasts.make(root, "demo", CleanOutput.at("/repo", "/home/pat"));

        assertAll(
                () -> assertThat(made).isEqualTo(2),
                () -> assertThat(Files.readString(folder.resolve("01.cast"))).endsWith("""
                        [0.0, "o", "$ ./gradlew test\\r\\n"]
                        [1.01, "o", "ATest > a() \\u001b[32mPASSED\\u001b[0m\\r\\n"]
                        [1.17, "o", "\\u001b[1m1 test passed.\\u001b[0m\\r\\n"]
                        """),
                () -> assertThat(Files.readString(folder.resolve("answer.cast"))).contains("\"title\": \"no command"));
    }
}
