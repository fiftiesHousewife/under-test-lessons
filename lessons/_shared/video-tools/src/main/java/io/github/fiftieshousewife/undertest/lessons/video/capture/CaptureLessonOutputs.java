package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;

/**
 * Keeps what each live command in the lessons' scene files prints, for the decks and the checks, with a cast of each
 * run for the deck to play. Entry point: {@code CaptureLessonOutputs <root> <mode> <lessons>}, the lessons named with
 * commas between them, or {@code all} for every lesson with a scene file. The modes:
 * <ul>
 *   <li>{@code capture}: runs each live command and keeps its output and cast ({@code LessonCapture});</li>
 *   <li>{@code list}: prints the commands, {@code <lesson>: <command>}, without running them;</li>
 *   <li>{@code from-kept}: makes casts from the outputs already kept, without running anything, for runs that can't
 *   be repeated here; only for lessons named, since it replaces the real timings with an even pace.</li>
 * </ul>
 * On GitHub Actions a refused run is also shown as an annotation on the workflow run.
 */
@Slf4j
public final class CaptureLessonOutputs {

    private static final String USAGE = "usage: CaptureLessonOutputs <root> capture|list|from-kept <lesson>[,<lesson>"
            + "...]|all";

    private CaptureLessonOutputs() {
    }

    /**
     * Runs the mode for the lessons named.
     *
     * @param args the repository root, the mode, and the lessons
     */
    public static void main(final String... args) {
        if (args.length < 3) {
            throw new IllegalArgumentException(USAGE);
        }
        run(Path.of(args[0]), args[1], args[2]);
    }

    private static void run(final Path root, final String mode, final String named) {
        switch (mode) {
            case "list" -> list(root, lessons(root, named));
            case "from-kept" -> fromKept(root, named, lessons(root, named));
            case "capture" -> capture(root, lessons(root, named));
            default -> throw new IllegalArgumentException(USAGE);
        }
    }

    private static List<String> lessons(final Path root, final String named) {
        if ("all".equals(named)) {
            return LiveCommands.lessons(root);
        }
        final List<String> lessons = List.of(named.split(","));
        lessons.stream().filter(lesson -> !isLesson(root, lesson)).findFirst()
                .ifPresent(missing -> {
                    throw new NoSuchLesson(missing);
                });
        return lessons;
    }

    /* A lesson is a folder of lessons/ with a lesson.yaml; a folder a mistyped run once left is not. */
    private static boolean isLesson(final Path root, final String lesson) {
        return Files.isRegularFile(root.resolve("lessons").resolve(lesson).resolve("lesson.yaml"));
    }

    private static void list(final Path root, final List<String> lessons) {
        for (final String lesson : lessons) {
            for (final String command : LiveCommands.of(root, lesson)) {
                log.info("{}: {}", TextLines.oneLine(lesson), TextLines.oneLine(command));
            }
        }
    }

    private static void fromKept(final Path root, final String named, final List<String> lessons) {
        if ("all".equals(named)) {
            throw new IllegalArgumentException("name the lessons whose runs can't be repeated (-Plesson=<id>):"
                    + " casts made from kept outputs lose the real timings");
        }
        for (final String lesson : lessons) {
            final int made = KeptCasts.make(root, lesson, cleaner(root));
            log.info("{}: {} casts made from the kept outputs", TextLines.oneLine(lesson), made);
        }
    }

    private static void capture(final Path root, final List<String> lessons) {
        final String gradleOptions = Objects.requireNonNullElse(System.getenv("GRADLE_OPTS"), "");
        final LessonCapture capture = new LessonCapture(root, new LiveRun(Clock.systemUTC(), root, gradleOptions),
                cleaner(root));
        try {
            lessons.forEach(capture::capture);
        } catch (LessonCapture.Refused e) {
            if (!Objects.requireNonNullElse(System.getenv("GITHUB_ACTIONS"), "").isEmpty()) {
                log.error("::error title=Live command didn't run::{}", TextLines.oneLine(e.getMessage()));
            }
            throw e;
        }
    }

    private static CleanOutput cleaner(final Path root) {
        final String home = System.getProperty("user.home", "");
        return CleanOutput.at(root.toString(), home);
    }
}
