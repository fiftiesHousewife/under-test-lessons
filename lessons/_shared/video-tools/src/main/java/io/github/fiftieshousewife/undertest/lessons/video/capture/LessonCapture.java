package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.io.IOException;
import java.io.Serial;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;

/*
 * Runs a lesson's live commands, one after another, and keeps what each showed in
 * lessons/<id>/media/<id>.outputs/01.txt, 02.txt and so on, the command on the first line, with a cast of each
 * (01.cast) for the deck to play. The exercise answer's command is kept as answer.txt and answer.cast beside them. A
 * run that couldn't start, or whose output still shows a personal path once paths are made machine-independent, isn't
 * kept: the capture stops and says why ({@link Refused}).
 */
@Slf4j
final class LessonCapture {

    static final String OUTPUTS = ".outputs";

    private final Path root;
    private final LiveRun live;
    private final CleanOutput cleaner;

    LessonCapture(final Path root, final LiveRun live, final CleanOutput cleaner) {
        this.root = root;
        this.live = live;
        this.cleaner = cleaner;
    }

    /* Why a live command's output can't be kept. */
    static final class Refused extends IllegalStateException {

        @Serial
        private static final long serialVersionUID = 1L;

        Refused(final String message) {
            super(message);
        }
    }

    /* The folder a lesson's outputs and casts are kept in. */
    static Path folder(final Path root, final String lesson) {
        return root.resolve("lessons").resolve(lesson).resolve("media").resolve(lesson + OUTPUTS);
    }

    /* Runs every live command of the lesson, and its exercise answer, keeping each one's output and cast. */
    void capture(final String lesson) {
        final Path folder = folder(root, lesson);
        createFolder(folder);
        final List<String> commands = LiveCommands.of(root, lesson);
        for (int i = 0; i < commands.size(); i++) {
            keep(commands.get(i), folder, String.format(Locale.ROOT, "%02d", i + 1));
        }
        final Optional<String> answer = LiveCommands.answer(root, lesson);
        answer.ifPresent(command -> keep(command, folder, "answer"));
        log.info("{}: output of {} live commands kept{}", TextLines.oneLine(lesson), commands.size(),
                answer.isPresent() ? ", and the exercise answer's" : "");
    }

    /* Runs the command and keeps its output, {@code <name>.txt}, and cast, {@code <name>.cast}, in the folder. */
    void keep(final String command, final Path folder, final String name) {
        final List<TimedLine> timed = live.run(command);
        final String output = cleaner.clean(String.join("\n",
                ScreenOutput.shown(timed.stream().map(TimedLine::text).toList())));
        final Optional<String> problem = CleanOutput.problem(output);
        if (problem.isPresent()) {
            throw new Refused("`" + command + "` didn't run properly, so its output isn't kept: " + problem.get());
        }
        write(folder.resolve(name + ".txt"), "$ " + command + "\n" + output + "\n");
        write(folder.resolve(name + ".cast"), new Asciicast(cleaner).of(command, output, timed));
    }

    static void write(final Path file, final String text) {
        try {
            Files.writeString(file, text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void createFolder(final Path folder) {
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
