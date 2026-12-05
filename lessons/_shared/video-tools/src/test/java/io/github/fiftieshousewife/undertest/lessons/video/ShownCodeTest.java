package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import io.github.fiftieshousewife.undertest.lessons.video.SceneContent.Panel;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* A show line that finds its lines by a pattern: the block around the match, or a version list's matching lines. */
class ShownCodeTest {

    @TempDir
    Path root;

    private List<Path> places() throws IOException {
        final Path lesson = Files.createDirectories(root.resolve("lessons/demo"));
        Files.writeString(lesson.resolve("Thing.java"),
                "class Thing {\n    int size() {\n        return 1;\n    }\n}\n");
        Files.writeString(lesson.resolve("libs.versions.toml"), "[versions]\njunit = \"6\"\n");
        return List.of(lesson);
    }

    @Test
    void aPatternShowsTheBlockAroundItsMatchUnderItsLabelOrTheFilesName() throws IOException {
        final List<Path> places = places();

        final Panel labelled = ShownCode.panel(root, places, List.of("Thing", "/int size/", "the size", "--mark", "2"));
        final Panel named = ShownCode.panel(root, places, List.of("Thing", "/int size/"));
        final Panel versions = ShownCode.panel(root, places, List.of("libs.versions.toml", "/junit/"));

        assertAll(
                () -> assertThat(labelled.label()).isEqualTo("the size"),
                () -> assertThat(labelled.marked()).containsExactly(2),
                () -> assertThat(named.label()).isEqualTo("Thing.java"),
                () -> assertThat(named.lines()).anyMatch(line -> line.contains("return 1;")),
                () -> assertThat(versions.lines()).anyMatch(line -> line.contains("junit = \"6\"")));
    }
}
