package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/*
 * A sentence as words and punctuation, each word with the sounds the voice gives it: the list's rules first, a
 * phrase's included ({@link PhraseRules}); the plain words sounded together where that gives one sound a word, else
 * one by one; and the articles in their weak forms, as speak-kokoro.py gives them: "the" is "thee" before a vowel.
 */
final class Tokens {

    private static final Pattern TOKEN = Pattern.compile("\\w[\\w'’.+#-]*\\w|\\w|[^\\w\\s]",
            Pattern.UNICODE_CHARACTER_CLASS);
    private static final Map<String, String> WEAK = Map.of("a", "ɐ", "an", "ən", "the", "ðə");
    private static final Map<String, String> BEFORE_A_VOWEL = Map.of("the", "ði");
    private static final String VOWELS = "aeiouæɑɐɒɔəɛɜɪʊʌ";

    private Tokens() {
    }

    static List<Token> of(final String sentence, final Map<String, String> rules, final Phonemizer voice) {
        final List<Token> found = TOKEN.matcher(sentence).results().map(match -> Token.of(match.group())).toList();
        soundPlainWords(found, rules, voice);
        found.stream().filter(token -> token.isWord() && token.sounds() == null)
                .forEach(token -> token.sounds(ruledSounds(rules.get(token.word()), voice)));
        PhraseRules.apply(found, rules, voice);
        weakArticles(found);
        return found;
    }

    /* What a rule says between its slashes, as Python's {@code said[1:-1]}. */
    static String betweenSlashes(final String said) {
        return said.length() < 2 ? "" : said.substring(1, said.length() - 1);
    }

    private static void soundPlainWords(final List<Token> found, final Map<String, String> rules,
            final Phonemizer voice) {
        final List<Token> plain = found.stream().filter(t -> t.isWord() && !rules.containsKey(t.word())).toList();
        if (plain.isEmpty()) {
            return;
        }
        final String[] together = ReviewText.words(voice.phonemize(
                plain.stream().map(Token::word).collect(Collectors.joining(" "))));
        final boolean oneEach = together.length == plain.size();
        for (int i = 0; i < plain.size(); i++) {
            final Token token = plain.get(i);
            token.sounds(oneEach ? together[i] : voice.phonemize(token.word()).replace(" ", ""));
        }
    }

    private static String ruledSounds(final String said, final Phonemizer voice) {
        return (said.startsWith("/") ? betweenSlashes(said) : voice.phonemize(said)).replace(" ", "");
    }

    private static void weakArticles(final List<Token> found) {
        for (int i = 0; i < found.size(); i++) {
            final Token token = found.get(i);
            final String article = token.isWord() ? token.word().toLowerCase(Locale.ROOT) : "";
            if (WEAK.containsKey(article)) {
                token.sounds(weakForm(article, soundsAfter(found, i)));
            }
        }
    }

    /* The article's weak form: "the" is "thee" before a vowel. */
    private static String weakForm(final String article, final String soundsAfter) {
        return startsWithAVowel(soundsAfter) ? BEFORE_A_VOWEL.getOrDefault(article, WEAK.get(article))
                : WEAK.get(article);
    }

    private static String soundsAfter(final List<Token> found, final int at) {
        return found.stream().skip(at + 1L).filter(Token::isWord).map(Token::sounds).findFirst().orElse("");
    }

    /* As speak-kokoro.py tests it: the first sound after the stress marks, where no sound at all counts as a vowel. */
    private static boolean startsWithAVowel(final String sounds) {
        int i = 0;
        while (i < sounds.length() && Syllables.isMark(sounds.charAt(i))) {
            i++;
        }
        return i == sounds.length() || VOWELS.indexOf(sounds.charAt(i)) >= 0;
    }
}
