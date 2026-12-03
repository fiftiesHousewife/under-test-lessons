package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/*
 * A word's sounds as the page shows them: a syllable for each vowel sound, each strong (ˈ), light (ˌ) or weak. The
 * bare sounds are the sounds without their stress marks; each syllable's vowel sound starts at its place in {@code
 * starts}, and {@code stress} names each syllable's stress. page.html splits words the same way.
 */
record Syllables(String bare, List<Integer> starts, List<String> stress) {

    static final String STRONG = "strong";
    static final String LIGHT = "light";
    static final String WEAK = "weak";
    static final char STRONG_MARK = 'ˈ';
    static final char LIGHT_MARK = 'ˌ';
    private static final String VOWELS = "aeiouæɑɐɒɔəɛɜɪʊʌɚɝœøyɨʉ";
    private static final char LONG = 'ː';

    Syllables {
        starts = List.copyOf(starts);
        stress = List.copyOf(stress);
    }

    static Syllables of(final String sounds) {
        final String bare = withoutMarks(sounds);
        final List<Integer> starts = vowelStarts(bare);
        if (starts.isEmpty()) {
            return new Syllables(bare, List.of(0), List.of(STRONG));
        }
        final List<Integer> onsets = onsets(bare, starts);
        final Map<Integer, Character> marks = marks(sounds);
        final List<String> stress = new ArrayList<>();
        for (int k = 0; k < onsets.size(); k++) {
            final int end = k + 1 < onsets.size() ? onsets.get(k + 1) : bare.length();
            stress.add(stressBetween(marks, onsets.get(k), end));
        }
        return new Syllables(bare, starts, stress);
    }

    /* The sounds without their stress marks. */
    static String withoutMarks(final String sounds) {
        return sounds.replace(String.valueOf(STRONG_MARK), "").replace(String.valueOf(LIGHT_MARK), "");
    }

    /* Each stress mark, at the place in the bare sounds it stands before. */
    private static Map<Integer, Character> marks(final String sounds) {
        final Map<Integer, Character> marks = new HashMap<>();
        int at = 0;
        for (final char c : sounds.toCharArray()) {
            if (isMark(c)) {
                marks.put(at, c);
            } else {
                at++;
            }
        }
        return marks;
    }

    /* Where each syllable starts: the first at 0, each later one at the sound before its vowel, if not a vowel. */
    private static List<Integer> onsets(final String bare, final List<Integer> starts) {
        final List<Integer> onsets = new ArrayList<>(List.of(0));
        starts.stream().skip(1).forEach(start -> onsets.add(isVowel(bare.charAt(start - 1)) ? start : start - 1));
        return onsets;
    }

    /* The word's sounds with each syllable's stress marked just before its vowel sound, as the voice expects. */
    static String stressed(final String sounds, final List<String> stress) {
        final Syllables word = of(sounds);
        final StringBuilder out = new StringBuilder();
        int last = 0;
        for (int k = 0; k < word.starts().size(); k++) {
            final int start = word.starts().get(k);
            out.append(word.bare(), last, start).append(mark(stress.get(k)));
            last = start;
        }
        return out.append(word.bare().substring(last)).toString();
    }

    static boolean isMark(final char c) {
        return c == STRONG_MARK || c == LIGHT_MARK;
    }

    private static boolean isVowel(final char c) {
        return VOWELS.indexOf(c) >= 0;
    }

    private static List<Integer> vowelStarts(final CharSequence bare) {
        final List<Integer> starts = new ArrayList<>();
        int i = 0;
        while (i < bare.length()) {
            if (isVowel(bare.charAt(i))) {
                starts.add(i);
                i = afterVowel(bare, i);
            } else {
                i++;
            }
        }
        return starts;
    }

    private static int afterVowel(final CharSequence bare, final int start) {
        int i = start;
        while (i < bare.length() && isVowel(bare.charAt(i))) {
            i++;
        }
        return i < bare.length() && bare.charAt(i) == LONG ? i + 1 : i;
    }

    private static String stressBetween(final Map<Integer, Character> marks, final int from, final int to) {
        final Set<Character> found = marks.entrySet().stream()
                .filter(mark -> mark.getKey() >= from && mark.getKey() < to)
                .map(Map.Entry::getValue).collect(Collectors.toSet());
        if (found.contains(STRONG_MARK)) {
            return STRONG;
        }
        return found.contains(LIGHT_MARK) ? LIGHT : WEAK;
    }

    private static String mark(final String stress) {
        return switch (stress) {
            case STRONG -> String.valueOf(STRONG_MARK);
            case LIGHT -> String.valueOf(LIGHT_MARK);
            case WEAK -> "";
            default -> throw new IllegalArgumentException("no such stress: " + stress);
        };
    }
}
