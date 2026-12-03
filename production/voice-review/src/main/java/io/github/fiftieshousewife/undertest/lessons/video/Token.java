package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.regex.Pattern;
import tools.jackson.databind.node.ObjectNode;

/*
 * A word of a sentence with the sounds the voice gives it, or a mark of punctuation. A word a rule in the list gave
 * its sounds is ruled; a word a phrase's rule says as one with the word before it is joined to it ({@code joinPrev}).
 * A word's join is unset until a phrase's rule sets it, so the page is sent it only then.
 */
final class Token {

    private static final Pattern STARTS_A_WORD = Pattern.compile("\\w", Pattern.UNICODE_CHARACTER_CLASS);

    private final String written;
    private final String mark;
    private String heard;
    private boolean byRule;
    private Boolean joined;

    private Token(final String written, final String mark) {
        this.written = written;
        this.mark = mark;
    }

    /* A piece of a sentence: a word if it starts with a letter or digit, else punctuation. */
    static Token of(final String piece) {
        return STARTS_A_WORD.matcher(piece).lookingAt() ? new Token(piece, null) : new Token(null, piece);
    }

    static Token word(final String word, final String sounds) {
        final Token token = new Token(word, null);
        token.heard = sounds;
        return token;
    }

    static Token punctuation(final String mark) {
        return new Token(null, mark);
    }

    boolean isWord() {
        return written != null;
    }

    String word() {
        return written;
    }

    String sounds() {
        return heard;
    }

    void sounds(final String given) {
        this.heard = given;
    }

    boolean ruled() {
        return byRule;
    }

    /* Given its sounds by a rule, and joined to the word before it or not. */
    void ruled(final String given, final Boolean joinedToTheWordBefore) {
        this.heard = given;
        this.byRule = true;
        this.joined = joinedToTheWordBefore;
    }

    boolean joinPrev() {
        return Boolean.TRUE.equals(joined);
    }

    /* The token as the page reads it: word and sounds, with ruled and joinPrev where a rule set them. */
    ObjectNode json() {
        final ObjectNode json = Json.object();
        if (!isWord()) {
            return json.put("punct", mark);
        }
        json.put("word", written).put("sounds", heard);
        if (byRule) {
            json.put("ruled", true);
        }
        if (joined != null) {
            json.put("joinPrev", joined);
        }
        return json;
    }
}
