package io.github.fiftieshousewife.undertest.lessons.video.capture;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

/* Tests what a live run shows on screen: Gradle's padding taken out, never a result. */
class ScreenOutputTest {

    @Test
    void dropsBlankLinesAndTheJdksWarnings() {
        assertThat(ScreenOutput.shown(List.of(
                "WARNING: A terminally deprecated method in sun.misc.Unsafe has been called",
                "OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because",
                "WARNING: something else entirely",
                "ATest > works() PASSED",
                "",
                "   ",
                "FAILURE: Build failed with an exception.",
                "1 test completed, 0 failed")))
                .containsExactly("WARNING: something else entirely", "ATest > works() PASSED",
                        "1 test completed, 0 failed");
    }

    @Test
    void dropsGradlesAdviceAfterAFailure() {
        assertThat(ScreenOutput.shown(List.of("* Try:", "> Run with --stacktrace.", "", "> Get more help.",
                "BUILD FAILED in 2s", "> not advice now"))).containsExactly("BUILD FAILED in 2s", "> not advice now");
    }

    @Test
    void dropsTheTestSummarysWhatWentWrongAndItsReason() {
        assertThat(ScreenOutput.shown(List.of("2 tests completed, 1 failed", "* What went wrong:",
                "Execution failed for task ':lessons:demo:testSummary'.", "> 1 of 2 tests failed", "after")))
                .containsExactly("2 tests completed, 1 failed", "after");
    }

    @Test
    void keepsAnyOtherWhatWentWrong() {
        assertThat(ScreenOutput.shown(List.of("* What went wrong:", "Execution failed for task ':lessons:demo:test'.",
                "> There were failing tests."))).containsExactly("* What went wrong:",
                "Execution failed for task ':lessons:demo:test'.", "> There were failing tests.");
    }

    @Test
    void handsTheNextLineOnAfterAHeldOne() {
        assertThat(ScreenOutput.shown(List.of("* What went wrong:", "* What went wrong:", "* Try:", "> advice",
                "shown", "* What went wrong:"))).containsExactly("* What went wrong:", "* What went wrong:", "shown");
    }
}
