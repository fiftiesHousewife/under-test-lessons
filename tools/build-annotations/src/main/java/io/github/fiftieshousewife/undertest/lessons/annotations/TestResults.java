package io.github.fiftieshousewife.undertest.lessons.annotations;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/*
 * The failed tests in the JUnit XML results under a folder: each TEST-<name>.xml in a build/test-results/<task>/
 * folder at any depth, in the order of their paths, folders whose names start with a dot left out, as a file search
 * does.
 */
final class TestResults {

    private static final Pattern RESULT_FILE = Pattern.compile("TEST-.*\\.xml", Pattern.DOTALL);
    private static final int TASK_AT = 2;
    private static final int RESULTS_AT = 3;
    private static final int BUILD_AT = 4;

    private TestResults() {
    }

    /* Each failed test, as "class > test: message", failures before errors within each test. */
    static List<String> failures(final Path folder) throws IOException {
        final List<String> found = new ArrayList<>();
        for (final Path result : results(folder)) {
            found.addAll(JUnitResult.failures(result));
        }
        return found;
    }

    private static List<Path> results(final Path folder) throws IOException {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> paths = Files.walk(folder)) {
            return paths.filter(Files::isRegularFile).filter(path -> isResult(folder.relativize(path)))
                    .map(Path::toString).sorted().map(Path::of).toList();
        }
    }

    static boolean isResult(final Path relative) {
        final int names = relative.getNameCount();
        return names >= BUILD_AT && inResultsFolder(relative, names)
                && IntStream.rangeClosed(0, names - TASK_AT).noneMatch(at -> name(relative, at).startsWith("."));
    }

    private static boolean inResultsFolder(final Path relative, final int names) {
        return RESULT_FILE.matcher(name(relative, names - 1)).matches()
                && "test-results".equals(name(relative, names - RESULTS_AT))
                && "build".equals(name(relative, names - BUILD_AT));
    }

    private static String name(final Path path, final int at) {
        return path.getName(at).toString();
    }
}
