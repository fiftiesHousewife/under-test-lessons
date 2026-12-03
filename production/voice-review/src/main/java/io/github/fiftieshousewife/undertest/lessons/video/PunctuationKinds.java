package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/*
 * The kinds of punctuation and numbers the review set holds, each found in the decks by a pattern: two sentences each,
 * of about {@link #AIMED_LENGTH} characters, none heard in another line already.
 */
final class PunctuationKinds {

    static final String GROUP = "Punctuation and numbers";
    private static final int EACH = 2;
    private static final int AIMED_LENGTH = 110;
    private static final Map<String, Pattern> PATTERNS = new LinkedHashMap<>();

    static {
        kind("a colon before a list", ":\\s+\\w+,\\s+\\w+,? and ");
        kind("a colon before an explanation", "\\w: [a-z]");
        kind("brackets", "\\(");
        kind("a dash", " (—|–|-) ");
        kind("quotation marks", "\"[^\"]+\"");
        kind("a question", "\\?$");
        kind("a list of three, with commas", "\\w+, \\w+(,)? and \\w+");
        kind("a year", "\\b(19|20)\\d\\d\\b");
        kind("money", "(£|\\$)\\d|\\bpence\\b|\\bpounds\\b");
        kind("a percentage", "\\d+ ?(%|percent)");
        kind("a decimal or version", "\\b\\d+\\.\\d+\\b");
        kind("an HTTP status code", "\\b(200|201|404|409|500)\\b");
        kind("a number range", "\\b\\d+ (to|-) \\d+\\b");
        kind("a large number", "\\b\\d{1,3}(,\\d{3})+\\b|\\b\\d{5,}\\b");
        kind("a slash", "\\w/\\w");
        kind("a semicolon", ";");
        kind("an abbreviation such as e.g.", "\\b(e\\.g\\.|i\\.e\\.|etc\\.)");
        kind("a possessive name", "\\b[A-Z][a-z]+'s\\b");
    }

    private PunctuationKinds() {
    }

    static Set<String> kinds() {
        return PATTERNS.keySet();
    }

    /*
     * The sentences to hear a kind in: those it had, still said, then the nearest to the aimed length of the others
     * with the kind, not taken by another line, up to two in all.
     */
    static List<DeckSentences.Said> sentences(final String kind, final List<DeckSentences.Said> had,
            final ReviewSet.Taken taken) {
        final List<DeckSentences.Said> hits = new ArrayList<>(had);
        final Pattern pattern = PATTERNS.get(kind);
        taken.said().stream()
                .filter(hit -> pattern.matcher(hit.sentence()).find() && !taken.sentences().contains(hit.sentence())
                        && !had.contains(hit))
                .sorted(Comparator.comparingInt(hit -> Math.abs(DeckSentences.length(hit) - AIMED_LENGTH)))
                .limit(Math.max(0, EACH - had.size()))
                .forEach(hits::add);
        return hits;
    }

    private static void kind(final String name, final String pattern) {
        PATTERNS.put(name, Pattern.compile(pattern, Pattern.UNICODE_CHARACTER_CLASS));
    }
}
