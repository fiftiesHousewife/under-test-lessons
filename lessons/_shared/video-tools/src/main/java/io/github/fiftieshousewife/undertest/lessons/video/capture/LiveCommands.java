package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/*
 * The commands a lesson runs live: each {@code run_live} or {@code run_with_notes} line of its scene file
 * (lessons/<id>/media/<id>.scenes), in order, and the command its README gives for the exercise answer
 * ({@code -Pcode=answer}), which no scene runs.
 */
final class LiveCommands {

    private static final Pattern LIVE = Pattern.compile("(?U)^(?:run_live|run_with_notes)\\s+\"([^\"]+)\"");
    private static final Pattern ANSWER_COMMAND = Pattern.compile(
            "(?U)^(\\./gradlew :lessons:\\S+[^#]*-Pcode=answer)\\b");

    private LiveCommands() {
    }

    /* Every lesson with a scene file, by name. */
    static List<String> lessons(final Path root) {
        try (Stream<Path> folders = Files.list(root.resolve("lessons"))) {
            return folders.map(folder -> String.valueOf(folder.getFileName()))
                    .filter(lesson -> Files.isRegularFile(scenes(root, lesson))).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* The lesson's live commands, in scene file order. */
    static List<String> of(final Path root, final String lesson) {
        return lines(scenes(root, lesson)).stream().map(line -> LIVE.matcher(TextLines.strip(line)))
                .filter(Matcher::lookingAt).map(live -> live.group(1)).toList();
    }

    /* The command the lesson's README gives for its exercise answer, if it gives one. */
    static Optional<String> answer(final Path root, final String lesson) {
        final Path readme = root.resolve("lessons").resolve(lesson).resolve("README.md");
        if (!Files.isRegularFile(readme)) {
            return Optional.empty();
        }
        return lines(readme).stream().map(line -> ANSWER_COMMAND.matcher(TextLines.strip(line)))
                .filter(Matcher::lookingAt).map(found -> TextLines.singleSpaced(found.group(1))).findFirst();
    }

    private static Path scenes(final Path root, final String lesson) {
        return root.resolve("lessons").resolve(lesson).resolve("media").resolve(lesson + ".scenes");
    }

    private static List<String> lines(final Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
