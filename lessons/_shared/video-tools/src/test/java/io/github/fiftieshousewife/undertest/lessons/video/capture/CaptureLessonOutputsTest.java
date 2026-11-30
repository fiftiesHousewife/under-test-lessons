package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests the capture's entry point: its modes and the lessons it is given. */
class CaptureLessonOutputsTest {

    @TempDir
    Path temporary;

    private Path root;
    private Path outputs;

    @BeforeEach
    void lesson() throws IOException {
        root = temporary.toRealPath();
        final Path media = Files.createDirectories(root.resolve("lessons/demo/media"));
        Files.writeString(media.resolve("demo.scenes"), "## Scene 1: runs\nrun_live \"echo 1 test passed.\"\n");
        outputs = media.resolve("demo.outputs");
    }

    @Test
    void capturesEveryLessonAndMakesCastsFromWhatWasKept() throws IOException {
        CaptureLessonOutputs.main(root.toString(), "capture", "all");
        final String kept = Files.readString(outputs.resolve("01.txt"));
        Files.delete(outputs.resolve("01.cast"));

        CaptureLessonOutputs.main(root.toString(), "from-kept", "demo");

        assertAll(
                () -> assertThat(kept).isEqualTo("$ echo 1 test passed.\n1 test passed.\n"),
                () -> assertThat(Files.readString(outputs.resolve("01.cast"))).contains("[1.01, \"o\", \"\\u001b[1m1"));
    }

    @Test
    void listsTheCommandsWithoutRunningThem() {
        CaptureLessonOutputs.main(root.toString(), "list", "demo");

        assertThat(outputs).doesNotExist();
    }

    @Test
    void refusesToReplaceEveryLessonsTimingsOrAModeItDoesNotKnow() {
        assertAll(
                () -> assertThatThrownBy(() -> CaptureLessonOutputs.main(root.toString(), "from-kept", "all"))
                        .hasMessageContaining("name the lessons"),
                () -> assertThatThrownBy(() -> CaptureLessonOutputs.main(root.toString(), "record", "demo"))
                        .hasMessageStartingWith("usage:"),
                () -> assertThatThrownBy(() -> CaptureLessonOutputs.main(root.toString()))
                        .hasMessageStartingWith("usage:"));
    }
}
