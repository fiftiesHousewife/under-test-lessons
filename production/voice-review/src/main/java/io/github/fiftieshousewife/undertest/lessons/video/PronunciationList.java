package io.github.fiftieshousewife.undertest.lessons.video;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * The pronunciation list (lessons/_shared/pronunciations.txt) as the voice review reads and changes it: its rules,
 * a rule saved from the page, and text with the list applied as the decks apply it ({@link Pronunciation}).
 */
final class PronunciationList {

    private static final String EQUALS = " = ";

    private PronunciationList() {
    }

    /* The list's rules, written form to how it is said, the longest written form first. */
    static Map<String, String> rules(final Path list) {
        final List<String[]> found = new ArrayList<>();
        for (final String line : ReviewText.read(list).split("\n", -1)) {
            if (!line.startsWith("#") && line.contains(EQUALS)) {
                final int at = line.indexOf(EQUALS);
                found.add(new String[] {line.substring(0, at).strip(), line.substring(at + EQUALS.length()).strip()});
            }
        }
        found.sort(Comparator.comparingInt(rule -> -rule[0].length()));
        final Map<String, String> rules = new LinkedHashMap<>();
        found.forEach(rule -> rules.put(rule[0], rule[1]));
        return rules;
    }

    /* The text as the decks give it to the voice: the list's rules applied, the longest first. */
    static String apply(final String text, final Path list) {
        return Pronunciation.read(list).forSpeech(text);
    }

    /* Adds a rule for the phrase to the list, under the section's heading, or replaces the rule it already has. */
    static void save(final Path list, final String phrase, final String sounds) {
        final List<String> lines = new ArrayList<>(Arrays.asList(
                ReviewText.withoutTrailingNewlines(ReviewText.read(list)).split("\n", -1)));
        final String rule = phrase + EQUALS + sounds;
        final int at = ruleFor(lines, phrase);
        if (at >= 0) {
            lines.set(at, rule);
        } else {
            if (!lines.contains(ReviewAnswers.SECTION)) {
                lines.add("");
                lines.add(ReviewAnswers.SECTION);
            }
            lines.add(rule);
        }
        ReviewText.write(list, String.join("\n", lines) + "\n");
    }

    private static int ruleFor(final List<String> lines, final String phrase) {
        for (int i = 0; i < lines.size(); i++) {
            final String line = lines.get(i);
            if (!line.startsWith("#") && written(line).equals(phrase)) {
                return i;
            }
        }
        return -1;
    }

    /* What a line says is written: before " = ", or the whole line. */
    private static String written(final String line) {
        final int at = line.indexOf(EQUALS);
        return (at < 0 ? line : line.substring(0, at)).strip();
    }
}
