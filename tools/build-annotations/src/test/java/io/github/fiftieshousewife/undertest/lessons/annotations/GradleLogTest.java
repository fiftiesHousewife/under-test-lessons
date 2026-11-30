package io.github.fiftieshousewife.undertest.lessons.annotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/* Tests reading what a Gradle log says went wrong. */
class GradleLogTest {

    private static final List<String> LOG = GradleLog.lines(String.join("\r\n",
            "> Task :lessons:a:test FAILED",
            "lessons/a/media/a.scenes: scene 3 has no narration",
            "* What went wrong:",
            "Execution failed for task ':lessons:a:test'.   ",
            "",
            "> There were failing tests.",
            "* Try:",
            "> Run with --stacktrace.",
            "* What went wrong:",
            "* What went wrong:",
            "Could not resolve all files.",
            "  lessons/a/media/a.scenes: scene 3 has no narration",
            "lessons/b/README.md: no exercise").getBytes(StandardCharsets.UTF_8));

    @Test
    void splitsAtEveryKindOfLineBreak() {
        assertThat(GradleLog.lines("a\r\nb\rc\nd".getBytes(StandardCharsets.UTF_8))).containsExactly("a", "b", "c",
                "d");
    }

    @Test
    void takesEachWhatWentWrongSectionUpToItsTrySection() {
        assertThat(GradleLog.reasons(LOG)).containsExactly(
                "Execution failed for task ':lessons:a:test'.\n> There were failing tests.",
                "Could not resolve all files.\n  lessons/a/media/a.scenes: scene 3 has no narration\n"
                        + "lessons/b/README.md: no exercise");
    }

    @Test
    void takesEachLessonProblemOnce() {
        assertAll(
                () -> assertThat(GradleLog.lessonProblems(LOG)).containsExactly(
                        "lessons/a/media/a.scenes: scene 3 has no narration", "lessons/b/README.md: no exercise"),
                () -> assertThat(GradleLog.lessonProblems(List.of("lessons/a b.md: x", "lessons/a.java: x")))
                        .isEmpty());
    }
}
