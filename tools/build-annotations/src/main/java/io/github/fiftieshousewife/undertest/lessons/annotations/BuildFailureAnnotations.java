package io.github.fiftieshousewife.undertest.lessons.annotations;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;

/**
 * Says why a failed build failed, as GitHub annotations, so the workflow run's page and GitHub's API show it without
 * the log being downloaded. Entry point: {@code BuildFailureAnnotations <Gradle log> [<folder>]}. Each "What went
 * wrong" section of the log, each problem the lesson checks printed (a lesson's file, then what is wrong with it), and
 * each failed test in the JUnit XML results under the folder becomes one {@code ::error} line on standard output.
 */
@Slf4j
public final class BuildFailureAnnotations {

    private static final String USAGE = "usage: BuildFailureAnnotations <Gradle log> [<folder to search for test"
            + " results>]";
    private static final String WHY = "Why the checks failed";
    private static final String LESSON = "A lesson check failed";
    private static final String TEST = "A test failed";

    private BuildFailureAnnotations() {
    }

    /**
     * Prints the annotations.
     *
     * @param args the Gradle log, and the folder to search for test results, if any
     * @throws IOException if the log or a test result can't be read
     */
    @SuppressFBWarnings(value = "CRLF_INJECTION_LOGS",
            justification = "An annotation is one line: its message's and title's line breaks are escaped or dropped")
    public static void main(final String... args) throws IOException {
        if (args.length == 0) {
            throw new IllegalArgumentException(USAGE);
        }
        final List<Path> folders = Arrays.stream(args).skip(1).limit(1).filter(folder -> !folder.isEmpty())
                .map(Path::of).toList();
        annotate(Path.of(args[0]), folders, line -> log.info("{}", line));
    }

    /* Hands each annotation to the printer as soon as it is found, the log's first, then the failed tests'. */
    static void annotate(final Path gradleLog, final List<Path> folders, final Consumer<String> printer)
            throws IOException {
        final List<String> lines = GradleLog.lines(Files.readAllBytes(gradleLog));
        GradleLog.reasons(lines).forEach(reason -> printer.accept(Annotation.error(WHY, reason)));
        GradleLog.lessonProblems(lines).forEach(problem -> printer.accept(Annotation.error(LESSON, problem)));
        for (final Path folder : folders) {
            TestResults.failures(folder).forEach(test -> printer.accept(Annotation.error(TEST, test)));
        }
    }
}
