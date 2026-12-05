package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/*
 * A run's output as a viewer sees it: no colour codes, no notices the JVM or a sandbox adds, no Gradle closing time
 * line, no blank lines at either end, and paths that read the same on any machine (the repository's own folder, the
 * root, made relative, and the home folder shown as ~).
 */
record CleanOutput(String root, String home) {

    private static final Pattern TRAILING_SLASHES = Pattern.compile("/+$");
    private static final Pattern ESCAPE = Pattern.compile("\u001b\\[[0-9;?]*[A-Za-z]");
    private static final List<String> NOISE = List.of("Picked up JAVA_TOOL_OPTIONS", "Caught exception: Could not",
            "BUILD SUCCESSFUL in ", "BUILD FAILED in ");
    private static final Pattern PERSONAL_PATH = Pattern.compile(
            "(?U)/Users/[^/\\s]+|/home/[^/\\s]+|[A-Z]:\\\\Users\\\\");
    private static final int SHOWN_CHARACTERS = 160;
    private static final Pattern NONE_RAN = Pattern.compile("No tests ran; \\d+ skipped\\.");
    private static final Pattern RESULT = Pattern.compile("(?m) (?:PASSED|FAILED)$");

    /* For a repository at this root, on this machine: the home folder from HOME, as a shell gives it. */
    static CleanOutput at(final String root, final String home) {
        final String trimmed = TRAILING_SLASHES.matcher(home).replaceAll("");
        return new CleanOutput(root, trimmed.isEmpty() ? "/" : trimmed);
    }

    String clean(final String output) {
        final String text = ESCAPE.matcher(output).replaceAll("").replace(root + "/", "").replace(root, ".")
                .replace(home, "~");
        final List<String> lines = TextLines.split(text).stream().filter(line -> !isNoise(line))
                .map(TextLines::stripEnd).toList();
        return TextLines.strip(String.join("\n", lines));
    }

    private static boolean isNoise(final String line) {
        return NOISE.stream().anyMatch(line::startsWith);
    }

    /*
     * Why a run's cleaned output can't be kept: Gradle couldn't start, every test was skipped and none ran, or a
     * personal path still shows.
     */
    static Optional<String> problem(final String output) {
        if (output.contains("Gradle could not start your build")) {
            return Optional.of("Gradle could not start the build");
        }
        if (NONE_RAN.matcher(output).find() && !RESULT.matcher(output).find()) {
            return Optional.of("every test was skipped and none ran (no container runtime, or a missing service)");
        }
        return TextLines.split(output).stream().filter(line -> PERSONAL_PATH.matcher(line).find()).findFirst()
                .map(line -> "its output shows a personal path: " + TextLines.first(
                        TextLines.strip(PERSONAL_PATH.matcher(line).replaceAll("~")), SHOWN_CHARACTERS));
    }
}
