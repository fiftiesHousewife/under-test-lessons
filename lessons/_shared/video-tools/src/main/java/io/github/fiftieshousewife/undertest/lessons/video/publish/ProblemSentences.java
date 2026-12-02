package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * A lesson's problems list, from its lesson.yaml: the problems it solves, in a reader's words, one to a line under
 * "problems:", each line "  - a sentence". Read line by line, as About reads the file; a sentence in quotes loses
 * them. A lesson without a list, or without a lesson.yaml, has none.
 */
final class ProblemSentences {

    private static final String KEY = "problems:";
    private static final Pattern ITEM = Pattern.compile("\\s*-\\s+(.+)");

    private ProblemSentences() {
    }

    static List<String> of(final Repo repo, final String lesson) {
        final Path file = repo.lessonFile(lesson);
        final List<String> lines = Files.exists(file)
                ? Repo.lines(file).stream().map(String::stripTrailing).toList()
                : List.of();
        final int start = lines.indexOf(KEY);
        if (start < 0) {
            return List.of();
        }
        return lines.subList(start + 1, lines.size()).stream()
                .takeWhile(line -> line.isEmpty() || line.startsWith(" ") || line.startsWith("-"))
                .map(ITEM::matcher).filter(Matcher::matches).map(item -> unquote(Text.strip(item.group(1))))
                .toList();
    }

    private static String unquote(final String value) {
        if (quoted(value, "\"")) {
            return value.substring(1, value.length() - 1).replace("\\\"", "\"");
        }
        return quoted(value, "'") ? value.substring(1, value.length() - 1).replace("''", "'") : value;
    }

    private static boolean quoted(final String value, final String mark) {
        return value.length() > 1 && value.startsWith(mark) && value.endsWith(mark);
    }
}
