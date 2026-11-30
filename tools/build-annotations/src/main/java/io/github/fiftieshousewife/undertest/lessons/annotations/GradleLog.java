package io.github.fiftieshousewife.undertest.lessons.annotations;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* What a Gradle log says went wrong: its "What went wrong" sections, and the problems the lesson checks printed. */
final class GradleLog {

    private static final String WRONG = "* What went wrong:";
    private static final String TRY = "* Try:";
    private static final Pattern BREAK = Pattern.compile("\r\n|\r|\n");
    private static final Pattern LESSON_PROBLEM = Pattern.compile(
            "(lessons/[^" + Text.SPACES + ":]+\\.(?:scenes|md|yaml)): (.+)",
            Pattern.UNICODE_CHARACTER_CLASS | Pattern.UNIX_LINES);

    private GradleLog() {
    }

    /* The log's lines, read as UTF-8 with anything that isn't replaced, split at any line break. */
    static List<String> lines(final byte[] log) {
        return List.of(BREAK.split(new String(log, StandardCharsets.UTF_8), -1));
    }

    /* The text of each "What went wrong" section, up to its "Try" section: its lines that aren't blank, trimmed at the
     * end. */
    static List<String> reasons(final List<String> lines) {
        final List<List<String>> sections = new ArrayList<>();
        boolean inside = false;
        for (final String line : lines) {
            inside = read(line, sections, inside);
        }
        return sections.stream().filter(section -> !section.isEmpty()).map(section -> String.join("\n", section))
                .toList();
    }

    private static boolean read(final String line, final List<List<String>> sections, final boolean inside) {
        if (line.startsWith(WRONG)) {
            sections.add(new ArrayList<>());
            return true;
        }
        if (line.startsWith(TRY)) {
            return false;
        }
        if (inside && !Text.strip(line).isEmpty()) {
            sections.getLast().add(Text.stripEnd(line));
        }
        return inside;
    }

    /* Each problem the lesson checks printed, as "file: what is wrong", once each, in the order first printed. */
    static List<String> lessonProblems(final List<String> lines) {
        return lines.stream().map(LESSON_PROBLEM::matcher).filter(Matcher::find).map(Matcher::group).distinct()
                .toList();
    }
}
