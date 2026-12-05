package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/*
 * Casts made from the outputs already kept, for runs that can't be repeated where the capture runs (a lesson that needs
 * a container runtime, say): each line follows the last at an even pace, after a second's start.
 */
final class KeptCasts {

    private static final Pattern TRAILING_NEWLINES = Pattern.compile("\n+$");
    private static final double START = 1.0;
    private static final double PACE = 0.15;
    private static final String TXT = ".txt";

    private KeptCasts() {
    }

    /* Makes a cast beside each of the lesson's kept outputs; returns how many it made. */
    static int make(final Path root, final String lesson, final CleanOutput cleaner) {
        final Path folder = LessonCapture.folder(root, lesson);
        final Asciicast asciicast = new Asciicast(cleaner);
        int made = 0;
        for (final String name : keptOutputs(folder)) {
            final List<String> lines = lines(folder.resolve(name));
            final String first = lines.getFirst();
            final String command = first.startsWith("$ ") ? first.substring(2) : first;
            final List<String> output = lines.subList(1, lines.size());
            final String cast = asciicast.of(command, String.join("\n", output), evenlyPaced(output));
            LessonCapture.write(folder.resolve(name.substring(0, name.length() - TXT.length()) + ".cast"), cast);
            made++;
        }
        return made;
    }

    /* The lines as if printed one after another at an even pace, the first after a second. */
    static List<TimedLine> evenlyPaced(final List<String> lines) {
        final List<TimedLine> timed = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            timed.add(new TimedLine(START + PACE * i, lines.get(i)));
        }
        return timed;
    }

    private static List<String> keptOutputs(final Path folder) {
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(file -> String.valueOf(file.getFileName())).filter(name -> name.endsWith(TXT)).sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* The file's lines, any line break read as one, with no empty lines after the last line of text. */
    static List<String> lines(final Path file) {
        try {
            final String text = Files.readString(file).replace("\r\n", "\n").replace('\r', '\n');
            return Arrays.asList(TRAILING_NEWLINES.matcher(text).replaceFirst("").split("\n", -1));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
