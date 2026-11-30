package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* One line of a map file split into words: a word in double quotes keeps its spaces. */
final class Words {

    private static final Pattern WORD = Pattern.compile("\"([^\"]*)\"|(\\S+)");

    private Words() {
    }

    /* The words of a line, quotes taken off; a quote left open is a mistake. */
    static List<String> of(final String line) {
        if (line.chars().filter(c -> c == '"').count() % 2 != 0) {
            throw new IllegalArgumentException("a quote is left open");
        }
        final List<String> words = new ArrayList<>();
        final Matcher word = WORD.matcher(line);
        while (word.find()) {
            words.add(word.group(1) == null ? word.group(2) : word.group(1));
        }
        return words;
    }

    /* The word at that place, or a mistake naming the line's first word if it has too few. */
    static String at(final List<String> words, final int index) {
        if (index >= words.size()) {
            throw new IllegalArgumentException("\"" + words.getFirst() + "\" is missing a word");
        }
        return words.get(index);
    }

    /* An arrow's line: arrow <from> -> <to>. */
    static Arrow arrow(final List<String> words) {
        if (words.size() != 4 || !"->".equals(words.get(2))) {
            throw new IllegalArgumentException("an arrow is written: arrow <from> -> <to>");
        }
        return new Arrow(words.get(1), words.get(3));
    }

    /* What follows a line's first word, as written: a title, a view's name or a caption. */
    static String rest(final String line) {
        final String stripped = line.strip();
        final int space = stripped.indexOf(' ');
        return space < 0 ? "" : stripped.substring(space + 1).strip();
    }

    /* The words after the given one, or a mistake naming what is missing if it isn't there. */
    static List<String> after(final List<String> words, final String word) {
        final int at = words.indexOf(word);
        if (at < 0 || at == words.size() - 1) {
            throw new IllegalArgumentException("\"" + word + "\" and the ids after it are missing");
        }
        return words.subList(at + 1, words.size());
    }
}
