package io.github.fiftieshousewife.undertest.lessons.checks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ProblemListsTest {

    private static final String GOOD = "  - a test passes on its own and fails with the others\n"
            + "  - the tests pass or fail depending on their order\n"
            + "  - every test class repeats the same set-up code\n";

    @TempDir
    Path root;

    @Test
    void passesLessonsWithGoodLists() {
        final TestRepo repo = new TestRepo(root).lesson("extensions", "").lesson("tags", "");
        problems(repo, "extensions", GOOD);

        assertThat(messages()).isEmpty();
    }

    @Test
    void reportsALessonWithoutAList() {
        final TestRepo repo = new TestRepo(root).lesson("extensions", "");
        TestRepo.write(repo.root(), "lessons/extensions/lesson.yaml",
                "id: extensions\ntitle: A lesson\ntechniques: []\nlevel: beginner\n");

        assertThat(messages()).singleElement().asString().contains("problems");
    }

    @Test
    void reportsAListTooShortAndASentenceTooLong() {
        final TestRepo repo = new TestRepo(root).lesson("extensions", "").lesson("tags", "");
        problems(repo, "extensions", "  - a test passes on its own and fails with the others\n");
        problems(repo, "tags", GOOD + "  - " + "the build is slow ".repeat(7) + "\n");

        assertAll(
                () -> assertThat(messages()).anyMatch(message -> message.contains("at least 3 items")),
                () -> assertThat(messages()).anyMatch(message -> message.contains("at most 100 characters")));
    }

    @Test
    void reportsTwoSentencesAFullStopAndTheSameProblemInTwoLessons() {
        final TestRepo repo = new TestRepo(root).lesson("extensions", "").lesson("tags", "");
        problems(repo, "extensions", GOOD + "  - the build is slow. Nobody runs the tests\n");
        problems(repo, "tags", "  - A test passes on its own and fails  with the others\n"
                + "  - the build takes forty minutes.\n  - nobody runs the tests before they push\n");

        assertAll(
                () -> assertThat(messages()).anyMatch(message -> message.contains("more than one sentence")),
                () -> assertThat(messages()).anyMatch(message -> message.contains("ends with a full stop")),
                () -> assertThat(messages()).anyMatch(message -> message.contains("already a problem of extensions")),
                () -> assertThat(messages()).hasSize(3));
    }

    private void problems(final TestRepo repo, final String lesson, final String list) {
        TestRepo.write(repo.root(), "lessons/" + lesson + "/lesson.yaml", "id: " + lesson
                + "\ntitle: A lesson\ntechniques: []\nlevel: beginner\nproblems:\n" + list);
    }

    private List<String> messages() {
        final List<Problem> problems = new ArrayList<>();
        final List<Lesson> lessons = new LessonReader().read(root, problems);
        problems.addAll(ProblemLists.check(root, lessons));
        return problems.stream().map(Problem::message).toList();
    }
}
