package io.github.fiftieshousewife.undertest.lessons.video.capture;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/*
 * Runs a live command as a viewer would type it, with bash, from the repository root, and notes when each line it
 * prints appears. Output and errors come as one stream and nothing is typed in. Gradle is quietened, so the output
 * shows what matters, and runs without a daemon: each run is its own process, so a daemon left over from another
 * session, a sandbox, or the build running this one can't get in the way. The commands stay as written.
 */
final class LiveRun {

    static final String QUIET = " -Dorg.gradle.warning.mode=none -Dorg.gradle.configuration-cache=false"
            + " -Dorg.gradle.logging.level=quiet -Dorg.gradle.daemon=false";
    private static final double NANOS_PER_SECOND = 1e9;

    private final Clock clock;
    private final Path root;
    private final String gradleOptions;

    /* Runs commands from {@code root}, timed by {@code clock}, the quiet options added to {@code gradleOptions}. */
    LiveRun(final Clock clock, final Path root, final String gradleOptions) {
        this.clock = clock;
        this.root = root;
        this.gradleOptions = gradleOptions;
    }

    /* Every line the command printed, each with the seconds since it started. */
    @SuppressFBWarnings(value = "COMMAND_INJECTION",
            justification = "Runs the live commands of the lessons' own scene files, as a person would type them")
    List<TimedLine> run(final String command) {
        final ProcessBuilder builder = new ProcessBuilder("bash", "-c", command).directory(root.toFile())
                .redirectErrorStream(true).redirectInput(ProcessBuilder.Redirect.from(nullDevice()));
        builder.environment().put("GRADLE_OPTS", gradleOptions + QUIET);
        try {
            final Instant start = clock.instant();
            final Process process = builder.start();
            final List<TimedLine> timed = read(process, start);
            process.waitFor();
            return timed;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while running a live command", e);
        }
    }

    private List<TimedLine> read(final Process process, final Instant start) throws IOException {
        final List<TimedLine> timed = new ArrayList<>();
        try (BufferedReader output = new BufferedReader(new InputStreamReader(process.getInputStream(),
                StandardCharsets.UTF_8))) {
            for (String line = output.readLine(); line != null; line = output.readLine()) {
                timed.add(new TimedLine(Duration.between(start, clock.instant()).toNanos() / NANOS_PER_SECOND, line));
            }
        }
        return timed;
    }

    private static File nullDevice() {
        return new File(File.separatorChar == '\\' ? "NUL" : "/dev/null");
    }
}
