package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/*
 * What a live run in a lesson deck shows: a command's output with Gradle's padding taken out, so one run fits one
 * screen. It takes out only padding, never a result:
 *   - blank lines, which Gradle prints after every test's result line;
 *   - the JVM's warning that class sharing is off when an agent extends the boot class path;
 *   - the JDK's warnings about Lombok's use of sun.misc.Unsafe, and about Gradle's native library, which a newer JDK
 *     prints before a build starts;
 *   - Gradle's general advice after a failure ("* Try:" and its "> Run with --stacktrace" lines), and its
 *     "FAILURE: Build failed with an exception." heading;
 *   - the "* What went wrong:" block of the build's own test summary task (testSummary), which only repeats the line
 *     "N tests completed, M failed" printed just above it. Any other "* What went wrong:" and its reason stay.
 * A "* What went wrong:" line is held until the next line says what failed; one left held at the end is dropped.
 */
final class ScreenOutput {

    private static final String WENT_WRONG = "* What went wrong:";
    private static final Pattern SUMMARY_TASK = Pattern.compile(
            "(?d)^Execution failed for task '[^']*:\\w*([Ff]ailures|[Ss]ummary)'");
    private static final Pattern BLANK = Pattern.compile("\\s*");
    private static final List<Pattern> PADDING = List.of(
            Pattern.compile("(?d)^FAILURE: Build failed with an exception\\.$"),
            Pattern.compile("(?d)^OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader"
                    + " classes"),
            Pattern.compile("(?d)^WARNING: .*(sun\\.misc\\.Unsafe|lombok\\.permit|terminally deprecated method"
                    + "|restricted method|System::load|--enable-native-access|Restricted methods will be blocked)"));

    private final List<String> lines = new ArrayList<>();
    private boolean inAdvice;
    private String held;

    private ScreenOutput() {
    }

    /* The lines a viewer sees, in order, from every line the command printed. */
    static List<String> shown(final List<String> printed) {
        final ScreenOutput screen = new ScreenOutput();
        printed.forEach(screen::take);
        return List.copyOf(screen.lines);
    }

    private void take(final String line) {
        final boolean goesWithHeld = held != null && passHeld(line);
        if (!goesWithHeld && !startsBlock(line)) {
            show(line);
        }
    }

    /* Starts holding a "* What went wrong:" line, or Gradle's advice; true if the line is one of them. */
    private boolean startsBlock(final String line) {
        if (line.startsWith(WENT_WRONG)) {
            held = line;
            return true;
        }
        if (line.startsWith("* Try:")) {
            inAdvice = true;
            return true;
        }
        return false;
    }

    private void show(final String line) {
        if (!isAdvice(line) && !isPadding(line)) {
            lines.add(line);
        }
    }

    /* Shows the held line unless this one says the test summary failed; true if this line goes with it. */
    private boolean passHeld(final String line) {
        final boolean summary = SUMMARY_TASK.matcher(line).find();
        if (!summary) {
            lines.add(held);
        }
        held = null;
        inAdvice = inAdvice || summary;
        return summary;
    }

    /* A line of Gradle's advice, or the end of it. */
    private boolean isAdvice(final String line) {
        if (!inAdvice) {
            return false;
        }
        if (line.startsWith("> ") || BLANK.matcher(line).matches()) {
            return true;
        }
        inAdvice = false;
        return false;
    }

    private static boolean isPadding(final String line) {
        return BLANK.matcher(line).matches() || PADDING.stream().anyMatch(pattern -> pattern.matcher(line).find());
    }
}
