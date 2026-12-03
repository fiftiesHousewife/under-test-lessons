package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/*
 * Gives the words a rule for several words covers their sounds: one sound for each word or, where the rule says them
 * as one word, each word its share of the joined sounds, the later ones marked as joined to the word before. The
 * rules with the most words are tried first, and a word keeps the first rule that covers it.
 */
final class PhraseRules {

    private static final int THE_REST = 1_000_000;

    private PhraseRules() {
    }

    static void apply(final List<Token> found, final Map<String, String> rules, final Phonemizer voice) {
        final List<Token> words = found.stream().filter(Token::isWord).toList();
        rules.keySet().stream()
                .filter(rule -> rule.contains(" ") && rules.get(rule).startsWith("/"))
                .sorted(Comparator.comparingInt(rule -> -ReviewText.words(rule).length))
                .forEach(rule -> applyRule(words, Map.entry(rule, rules.get(rule)), voice));
    }

    private static void applyRule(final List<Token> words, final Map.Entry<String, String> rule,
            final Phonemizer voice) {
        final List<String> parts = Arrays.asList(ReviewText.words(rule.getKey()));
        final String[] said = Tokens.betweenSlashes(rule.getValue()).split(" ", -1);
        for (int a = 0; a + parts.size() <= words.size(); a++) {
            final List<Token> run = words.subList(a, a + parts.size());
            if (unruled(run, parts)) {
                rule(run, said, voice);
            }
        }
    }

    /* The run is the rule's words, and no other rule has covered any of them. */
    private static boolean unruled(final List<Token> run, final List<String> parts) {
        return run.stream().map(Token::word).toList().equals(parts) && run.stream().noneMatch(Token::ruled);
    }

    private static void rule(final List<Token> run, final String[] said, final Phonemizer voice) {
        if (said.length == run.size()) {
            for (int j = 0; j < run.size(); j++) {
                run.get(j).ruled(said[j], null);
            }
        } else if (said.length == 1) {
            share(run, said[0], voice);
        }
    }

    /* Each word of the run takes as many of the joined sounds as the voice gives it alone; the last takes the rest. */
    private static void share(final List<Token> run, final String joined, final Phonemizer voice) {
        int at = 0;
        for (int j = 0; j < run.size(); j++) {
            final Token token = run.get(j);
            final int end = pieceEnd(joined, at, ownLength(run, j, voice));
            token.ruled(end > at ? joined.substring(at, end) : token.sounds(), j > 0);
            at = end;
        }
    }

    /* How many sounds the word has alone, without stress marks; the run's last word takes all that is left. */
    private static int ownLength(final List<Token> run, final int j, final Phonemizer voice) {
        return j < run.size() - 1 ? Syllables.withoutMarks(voice.phonemize(run.get(j).word())).length() : THE_REST;
    }

    /* Where a piece of {@code take} sounds from {@code from} ends, the stress marks within and after it included. */
    private static int pieceEnd(final String joined, final int from, final int take) {
        int at = from;
        int left = take;
        while (at < joined.length() && (left > 0 || Syllables.isMark(joined.charAt(at)))) {
            left -= Syllables.isMark(joined.charAt(at)) ? 0 : 1;
            at++;
        }
        return at;
    }
}
