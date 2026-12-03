package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class TokensTest {

    @Test
    void articlesAreWeakAndTheIsTheeBeforeAVowel() {
        final List<Token> found = Tokens.of("The order is a kettle.", Map.of(), DemoLesson.FAKE);

        assertThat(found).extracting(Token::sounds).containsExactly("ði", "ˈorder", "ˈis", "ɐ", "ˈkettle", null);
    }

    @Test
    void anArticleAtTheEndIsSaidAsBeforeAVowel() {
        assertThat(Tokens.of("say the", Map.of(), DemoLesson.FAKE).getLast().sounds()).isEqualTo("ði");
    }

    @Test
    void aRuleGivesAWordItsSounds() {
        final List<Token> found = Tokens.of("JaCoCo counts.", Map.of("JaCoCo", "/dʒakˈəʊkəʊ/"), DemoLesson.FAKE);

        assertThat(found.getFirst().sounds()).isEqualTo("dʒakˈəʊkəʊ");
    }

    @Test
    void aRuleInWordsIsSoundedByTheVoice() {
        final List<Token> found = Tokens.of("PIT runs.", Map.of("PIT", "pit"), DemoLesson.FAKE);

        assertThat(found.getFirst().sounds()).isEqualTo("ˈpit");
    }

    @Test
    void wordsTheVoiceSoundsAsOtherThanOneEachAreSoundedOneByOne() {
        final Phonemizer joining = words -> words.contains(" ") ? "ˈall" : "ˈ" + words;

        assertThat(Tokens.of("red kettle", Map.of(), joining)).extracting(Token::sounds)
                .containsExactly("ˈred", "ˈkettle");
    }

    @Test
    void aPhraseRuleSaidAsOneWordMarksTheJoin() {
        final List<Token> found = Tokens.of("a safety net", Map.of("safety net", "/ˈsafetynet/"), DemoLesson.FAKE);

        assertAll(
                () -> assertThat(found.subList(1, 3)).extracting(Token::word, Token::sounds, Token::joinPrev)
                        .containsExactly(tuple("safety", "ˈsafety", false), tuple("net", "net", true)),
                () -> assertThat(found.get(2).json().toString())
                        .isEqualTo("{\"word\":\"net\",\"sounds\":\"net\",\"ruled\":true,\"joinPrev\":true}"));
    }

    @Test
    void aPhraseRuleWithASoundForEachWord() {
        final List<Token> found = Tokens.of("tests we have now", Map.of("tests we have now",
                "/tˈɛsts wiː hˈav nˈaʊ/"), DemoLesson.FAKE);

        assertAll(
                () -> assertThat(found).extracting(Token::sounds)
                        .containsExactly("tˈɛsts", "wiː", "hˈav", "nˈaʊ"),
                () -> assertThat(found.getFirst().json().has("joinPrev")).isFalse());
    }

    @Test
    void aPunctuationMarkIsShownAsItIs() {
        final List<Token> found = Tokens.of("Yes, it's C++.", Map.of(), DemoLesson.FAKE);

        assertAll(
                () -> assertThat(found).extracting(token -> token.json().toString()).contains("{\"punct\":\",\"}"),
                () -> assertThat(found.stream().filter(Token::isWord).map(Token::word))
                        .containsExactly("Yes", "it's", "C"));
    }
}
