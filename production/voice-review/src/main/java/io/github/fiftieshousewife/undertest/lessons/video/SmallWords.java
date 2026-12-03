package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.Locale;
import java.util.Set;

/*
 * The small words of a sentence ("can", "is", "the"): a stress put on one changes how the whole stretch of words around
 * it is said, so a rule for it covers that stretch ({@link StressRules}).
 */
final class SmallWords {

    private static final Set<String> SMALL = Set.of(
            "a", "an", "the", "and", "or", "but", "of", "to", "in", "on", "at", "for", "with", "by", "from", "as",
            "is", "are", "was", "were", "be", "been", "it", "its", "this", "that", "these", "those", "which", "who",
            "what", "when", "where", "how", "why", "than", "then", "so", "if", "not", "no", "do", "does", "did", "can",
            "could", "will", "would", "should", "may", "might", "must", "has", "have", "had", "we", "you", "they",
            "he", "she", "i", "our", "your", "their", "there", "here", "one", "each", "every", "all", "any", "some",
            "just", "only", "also", "into", "out", "up", "over", "after", "before", "about", "such", "same", "other",
            "another", "both");

    private SmallWords() {
    }

    static boolean contains(final String word) {
        return SMALL.contains(word.toLowerCase(Locale.ROOT));
    }
}
