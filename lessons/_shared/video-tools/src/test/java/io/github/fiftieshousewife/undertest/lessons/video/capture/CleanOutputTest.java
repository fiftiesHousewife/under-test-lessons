package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/* Tests a run's output as a viewer sees it, and the runs whose output can't be kept. */
class CleanOutputTest {

    private final CleanOutput cleaner = CleanOutput.at("/home/pat/repo", "/home/pat/");

    @Test
    void takesOutColoursNoticesAndBlankEnds() {
        assertThat(cleaner.clean("\n\u001b[32mATest > works() PASSED\u001b[0m   \n"
                + "Picked up JAVA_TOOL_OPTIONS: -Dx\nBUILD SUCCESSFUL in 3s\n  indented\n\n"))
                .isEqualTo("ATest > works() PASSED\n  indented");
    }

    @Test
    void makesPathsReadTheSameOnAnyMachine() {
        assertThat(cleaner.clean("file:///home/pat/repo/build/report.html in /home/pat/repo, from /home/pat/.m2"))
                .isEqualTo("file://build/report.html in ., from ~/.m2");
    }

    @Test
    void takesTheHomeFolderAsAShellGivesIt() {
        assertAll(
                () -> assertThat(cleaner.home()).isEqualTo("/home/pat"),
                () -> assertThat(CleanOutput.at("/r", "/").home()).isEqualTo("/"));
    }

    @Test
    void refusesARunThatCouldNotStartOrShowsAPersonalPath() {
        assertAll(
                () -> assertThat(CleanOutput.problem("ok\nGradle could not start your build.")).contains(
                        "Gradle could not start the build"),
                () -> assertThat(CleanOutput.problem("fine\n  see /Users/someone/x and C:\\Users\\sam  ")).contains(
                        "its output shows a personal path: see ~/x and ~sam"),
                () -> assertThat(CleanOutput.problem("see ~/x")).isEmpty());
    }

    @Test
    void refusesARunInWhichEveryTestWasSkipped() {
        assertAll(
                () -> assertThat(CleanOutput.problem("> Task :x:test\nNo tests ran; 3 skipped.")).contains(
                        "every test was skipped and none ran (no container runtime, or a missing service)"),
                () -> assertThat(CleanOutput.problem("ATest > works() PASSED\nNo tests ran; 2 skipped.")).isEmpty(),
                () -> assertThat(CleanOutput.problem("ATest > works() FAILED\nNo tests ran; 1 skipped.")).isEmpty());
    }

    @Test
    void showsAtMostOneHundredAndSixtyCharactersOfAPersonalPathLine() {
        assertThat(CleanOutput.problem("/home/someone " + "x".repeat(300)).orElseThrow())
                .hasSize("its output shows a personal path: ".length() + 160);
    }
}
