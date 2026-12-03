package io.github.fiftieshousewife.undertest.lessons.video;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/*
 * Writes a changed sentence into a lesson's narration, in place of the old one: the slide's Say paragraph or the
 * scene's numbered line that holds it, found across line breaks and pauses, then rewrapped to the narration files'
 * line length, its later lines indented under its first.
 */
final class NarrationEdit {

    static final int WIDTH = 120;
    private static final String BETWEEN = "\\s+(?:\\[pause \\d+m?s\\]\\s+)?";
    private static final Pattern WRAP_SPACE = Pattern.compile("[ \\t\\n\\x0B\\f\\r]+");

    /* A sentence of a lesson's narration, as it was and as it is to be. */
    record Rewording(String lesson, String before, String after) {
    }

    private NarrationEdit() {
    }

    /* True when the old words were found, and the new ones written in their place. */
    static boolean apply(final Path root, final Rewording change) {
        final Pattern wanted = Pattern.compile(Arrays.stream(ReviewText.words(change.before()))
                .map(Pattern::quote).collect(Collectors.joining(BETWEEN)), Pattern.UNICODE_CHARACTER_CLASS);
        for (final LessonParagraphs paragraphs : LessonParagraphs.of(root, change.lesson())) {
            if (Files.exists(paragraphs.file()) && rewrite(paragraphs, wanted, change.after())) {
                return true;
            }
        }
        return false;
    }

    private static boolean rewrite(final LessonParagraphs paragraphs, final Pattern wanted, final String after) {
        final String text = ReviewText.read(paragraphs.file());
        final Matcher paragraph = paragraphs.shape().matcher(text);
        while (paragraph.find()) {
            final String flat = ReviewText.flat(paragraph.group(2));
            final Matcher hit = wanted.matcher(flat);
            if (hit.find()) {
                final String changed = flat.substring(0, hit.start()) + after + flat.substring(hit.end());
                final String wrapped = fill(changed, paragraph.group(1), paragraphs.indent());
                ReviewText.write(paragraphs.file(), text.substring(0, paragraph.start()) + wrapped
                        + text.substring(paragraph.end()));
                return true;
            }
        }
        return false;
    }

    /*
     * The text wrapped as Python's textwrap.fill wraps it, words never broken: each line as many words as fit in
     * {@link #WIDTH}, the first after its lead, the rest after the indent; a word too long for a line has one alone.
     */
    static String fill(final String text, final String lead, final String indent) {
        final String stripped = text.strip();
        if (stripped.isEmpty()) {
            return "";
        }
        final String[] words = WRAP_SPACE.split(stripped);
        final List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder(lead).append(words[0]);
        for (int i = 1; i < words.length; i++) {
            if (line.length() + 1 + words[i].length() > WIDTH) {
                lines.add(line.toString());
                line = new StringBuilder(indent).append(words[i]);
            } else {
                line.append(' ').append(words[i]);
            }
        }
        lines.add(line.toString());
        return String.join("\n", lines);
    }
}
