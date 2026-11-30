package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * What the lessons table says of a lesson from its own files: its level and the lessons it builds on, from its
 * lesson.yaml (read line by line, each line a key and a value, the lessons it builds on written [a, b]), and what the
 * technique does, the README's one bold paragraph. A missing file says nothing.
 */
record About(String level, List<String> buildsOn, String does) {

    private static final Pattern BOLD = Pattern.compile("^\\*\\*(.+?)\\*\\*\\s*$",
            Pattern.MULTILINE | Pattern.DOTALL | Pattern.UNIX_LINES | Pattern.UNICODE_CHARACTER_CLASS);
    private static final Pattern SPACES = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    About {
        buildsOn = List.copyOf(buildsOn);
    }

    static About of(final Repo repo, final String lesson) {
        final List<String> lessonFile = Files.exists(repo.lessonFile(lesson)) ? Repo.lines(repo.lessonFile(lesson))
                : List.of();
        return new About(value(lessonFile, "level"), buildsOn(value(lessonFile, "buildsOn")), does(repo, lesson));
    }

    /* The last value given for the key, trimmed, or nothing. */
    private static String value(final List<String> lines, final String key) {
        return lines.stream().filter(line -> line.startsWith(key + ":")).reduce((earlier, later) -> later)
                .map(line -> Text.strip(line.substring(key.length() + 1))).orElse("");
    }

    private static List<String> buildsOn(final String value) {
        final List<String> lessons = new ArrayList<>();
        Arrays.stream(Text.strip(value, "[]").split(",", -1)).map(Text::strip).filter(id -> !id.isEmpty())
                .forEach(lessons::add);
        return lessons;
    }

    private static String does(final Repo repo, final String lesson) {
        if (!Files.exists(repo.readme(lesson))) {
            return "";
        }
        final Matcher bold = BOLD.matcher(Repo.text(repo.readme(lesson)));
        return bold.find() ? Text.strip(SPACES.matcher(bold.group(1)).replaceAll(" ")) : "";
    }
}
