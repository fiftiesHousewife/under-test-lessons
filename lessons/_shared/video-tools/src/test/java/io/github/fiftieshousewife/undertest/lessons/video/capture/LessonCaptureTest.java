package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests running a lesson's live commands and keeping what each showed, with its cast. */
class LessonCaptureTest {

    @TempDir
    Path temporary;

    private Path root;
    private LessonCapture capture;

    @BeforeEach
    void newCapture() throws IOException {
        root = temporary.toRealPath();
        final Clock stopped = Clock.fixed(Instant.EPOCH, ZoneOffset.UTC);
        capture = new LessonCapture(root, new LiveRun(stopped, root, "-Xmx1g"), CleanOutput.at(root.toString(), "/nh"));
    }

    private void lesson(final String scenes) throws IOException {
        final Path media = Files.createDirectories(root.resolve("lessons/demo/media"));
        Files.writeString(media.resolve("demo.scenes"), scenes);
    }

    @Test
    void runsACommandFromTheRootWithGradleQuietAndNothingTyped() throws IOException {
        Files.writeString(root.resolve("marker.txt"), "in the root\n");

        final List<TimedLine> printed = new LiveRun(Clock.systemUTC(), root, "-Xmx1g").run("printf 'a\\r\\nb\\n';"
                + " echo \"$GRADLE_OPTS\" >&2; cat marker.txt; read -r typed || echo nothing typed");

        assertThat(printed).extracting(TimedLine::text).containsExactly("a", "b", "-Xmx1g" + LiveRun.QUIET,
                "in the root", "nothing typed");
    }

    @Test
    void keepsEachLiveRunAndTheExerciseAnswer() throws IOException {
        lesson("## Scene 1: runs\nrun_live \"printf 'ATest > a() PASSED\\n\\n\\033[0m%s/build\\n' $PWD\"\n");
        Files.writeString(root.resolve("lessons/demo/README.md"), "./gradlew :lessons:demo:test -Pcode=answer\n");

        capture.capture("demo");

        final Path outputs = LessonCapture.folder(root, "demo");
        assertAll(
                () -> assertThat(Files.readString(outputs.resolve("01.txt"))).isEqualTo(
                        "$ printf 'ATest > a() PASSED\\n\\n\\033[0m%s/build\\n' $PWD\nATest > a() PASSED\nbuild\n"),
                () -> assertThat(Files.readString(outputs.resolve("01.cast"))).contains("[0.01, \"o\", \"ATest > a()"),
                () -> assertThat(outputs.resolve("answer.txt")).isRegularFile(),
                () -> assertThat(outputs.resolve("answer.cast")).isRegularFile());
    }

    @Test
    void refusesARunThatShowsAPersonalPath() throws IOException {
        lesson("## Scene 1: runs\nrun_live \"echo /Users/someone/secrets\"\n");

        assertThatThrownBy(() -> capture.capture("demo")).isInstanceOf(LessonCapture.Refused.class)
                .hasMessage("`echo /Users/someone/secrets` didn't run properly, so its output isn't kept: its output"
                        + " shows a personal path: ~/secrets");
    }

    @Test
    void keepsNothingFromARunInWhichEveryTestWasSkipped() throws IOException {
        lesson("## Scene 1: runs\nrun_live \"echo 'No tests ran; 3 skipped.'\"\n");

        assertAll(
                () -> assertThatThrownBy(() -> capture.capture("demo")).isInstanceOf(LessonCapture.Refused.class)
                        .hasMessageEndingWith("every test was skipped and none ran (no container runtime, or a missing"
                                + " service)"),
                () -> assertThat(LessonCapture.folder(root, "demo").resolve("01.txt")).doesNotExist());
    }
}
