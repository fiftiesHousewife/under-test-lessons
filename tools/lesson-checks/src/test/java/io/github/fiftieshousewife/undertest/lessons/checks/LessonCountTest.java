package io.github.fiftieshousewife.undertest.lessons.checks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LessonCountTest {

    private static final List<Lesson> TWO = List.of(
            new Lesson("nested-tests", "Nested tests", List.of()),
            new Lesson("fuzzing", "Fuzzing", List.of()));

    @TempDir
    Path root;

    private List<String> messages(final String readme) throws IOException {
        Files.writeString(root.resolve(LessonCount.README), readme);
        return LessonCount.check(root, TWO).stream().map(Problem::message).toList();
    }

    @Test
    void acceptsABadgeThatCountsTheLessonsAndAReadmeWithoutOne() throws IOException {
        assertAll(
                () -> assertThat(messages("[![lessons: 2](https://img.shields.io/badge/lessons-2-green)](x)"))
                        .isEmpty(),
                () -> assertThat(messages("# No badge here")).isEmpty(),
                () -> assertThat(LessonCount.check(root.resolve("missing"), TWO)).isEmpty());
    }

    @Test
    void reportsABadgeThatCountsWrongly() throws IOException {
        assertThat(messages("[![lessons: 38](https://img.shields.io/badge/lessons-38-green)](x)"))
                .containsExactly("the lessons badge says 38, but there are 2 lessons; change both numbers in its"
                        + " line to 2");
    }
}
