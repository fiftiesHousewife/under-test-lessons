package io.github.fiftieshousewife.undertest.lessons.annotations;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests the annotations a failed build's log and test results make, in the order they are printed. */
class BuildFailureAnnotationsTest {

    @TempDir
    Path folder;

    @Test
    void annotatesTheReasonsThenTheLessonProblemsThenTheFailedTests() throws IOException {
        final Path log = Files.writeString(folder.resolve("check.log"),
                "lessons/a/README.md: no exercise\n* What went wrong:\nIt broke, 100%\n* Try:\n");
        TestResultsTest.result(folder, "a/build/test-results/test/TEST-A.xml",
                "<testcase classname=\"A\" name=\"t\"><failure message=\"no\"/></testcase>");
        final List<String> printed = new ArrayList<>();
        BuildFailureAnnotations.annotate(log, List.of(folder), printed::add);
        assertThat(printed).containsExactly("::error title=Why the checks failed::It broke, 100%25",
                "::error title=A lesson check failed::lessons/a/README.md: no exercise",
                "::error title=A test failed::A > t: no");
    }

    @Test
    void printsWithOrWithoutAFolderAndNeedsALog() throws IOException {
        final String log = Files.writeString(folder.resolve("check.log"), "* What went wrong:\nIt broke\n").toString();
        assertAll(
                () -> assertThatNoException().isThrownBy(() -> BuildFailureAnnotations.main(log)),
                () -> assertThatNoException().isThrownBy(() -> BuildFailureAnnotations.main(log, "", "ignored")),
                () -> assertThatNoException().isThrownBy(() -> BuildFailureAnnotations.main(log, folder.toString())),
                () -> assertThatThrownBy(BuildFailureAnnotations::main).isInstanceOf(IllegalArgumentException.class));
    }
}
