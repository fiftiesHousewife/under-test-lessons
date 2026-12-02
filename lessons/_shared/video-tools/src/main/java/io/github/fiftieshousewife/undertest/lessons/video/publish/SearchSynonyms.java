package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/*
 * The search's synonym groups, lessons/_shared/search-synonyms.txt: one group of everyday words a reader uses for the
 * same thing to a line, such as "slow long lengthy", with lines starting # as comments. Each group has two words or
 * more, in lower case, and a word belongs to one group only, so the search treats each the same way wherever it is.
 */
final class SearchSynonyms {

    private static final Pattern WORD = Pattern.compile("[a-z0-9]+");

    private SearchSynonyms() {
    }

    /* The file's text, once every group in it is as the search expects; otherwise fails, naming each wrong line. */
    static String checked(final Path file) {
        final String text = Repo.text(file);
        final List<String> wrong = new ArrayList<>();
        final Map<String, String> groupOf = new HashMap<>();
        text.lines().filter(line -> !line.isBlank() && !line.startsWith("#"))
                .forEach(line -> wrong.addAll(mistakes(line, groupOf)));
        if (!wrong.isEmpty()) {
            throw new IllegalStateException("search-synonyms.txt: " + String.join("; ", wrong));
        }
        return text;
    }

    /* What is wrong with a group, given the groups before it, which it joins. */
    private static List<String> mistakes(final String line, final Map<String, String> groupOf) {
        final List<String> wrong = new ArrayList<>();
        final String[] words = line.split(" ", -1);
        if (words.length < 2 || !Arrays.stream(words).allMatch(word -> WORD.matcher(word).matches())) {
            wrong.add(line + " (two words or more, in lower case, one space apart)");
        }
        for (final String word : words) {
            final String earlier = groupOf.putIfAbsent(word, line);
            if (earlier != null) {
                wrong.add(line + " (" + word + " is already in " + earlier + ")");
            }
        }
        return wrong;
    }
}
