package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests reading a lesson's live commands from its scene file, and its exercise answer from its README. */
class LiveCommandsTest {

    @TempDir
    Path root;

    private void lesson(final String name, final String scenes) throws IOException {
        final Path media = Files.createDirectories(root.resolve("lessons").resolve(name).resolve("media"));
        Files.writeString(media.resolve(name + ".scenes"), scenes);
    }

    @Test
    void readsTheLiveCommandsInOrder() throws IOException {
        lesson("demo", """
                ## Scene 1: the run
                  run_live "./gradlew :lessons:demo:test -Pcode=today"
                note "run_live is how a scene runs a command"
                run_with_notes   "./gradlew :lessons:demo:test" "a note"
                run_live unquoted
                """);

        assertThat(LiveCommands.of(root, "demo")).containsExactly("./gradlew :lessons:demo:test -Pcode=today",
                "./gradlew :lessons:demo:test");
    }

    @Test
    void findsEveryLessonWithASceneFileInOrder() throws IOException {
        lesson("zebra", "");
        lesson("alpha", "");
        Files.createDirectories(root.resolve("lessons/_shared/media"));

        assertThat(LiveCommands.lessons(root)).containsExactly("alpha", "zebra");
    }

    @Test
    void readsTheExerciseAnswerCommandFromTheReadme() throws IOException {
        lesson("demo", "");
        lesson("plain", "");
        Files.writeString(root.resolve("lessons/demo/README.md"), """
                ./gradlew :lessons:demo:test   # every test passes
                  ./gradlew :lessons:demo:test   -Pcode=answer   # the answer passes
                ./gradlew :lessons:demo:test -Pcode=answered
                """);
        Files.writeString(root.resolve("lessons/plain/README.md"), "No exercise.\n");

        assertAll(
                () -> assertThat(LiveCommands.answer(root, "demo")).contains(
                        "./gradlew :lessons:demo:test -Pcode=answer"),
                () -> assertThat(LiveCommands.answer(root, "plain")).isEmpty(),
                () -> assertThat(LiveCommands.answer(root, "missing")).isEmpty());
    }
}
