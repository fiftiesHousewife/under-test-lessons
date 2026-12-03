package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class StressRulesTest {

    @Test
    void aJoinMakesARuleForTheTwoWords() {
        final List<Token> found = List.of(Token.word("a", "ɐ"), Token.word("test", "tˈɛst"),
                Token.word("dependency", "dɪpˈɛndənsi"));
        final String state = """
                [{"st": ["weak"]}, {"st": ["strong"]}, {"st": ["weak", "weak", "weak", "weak"], "joinPrev": true}]""";

        assertThat(StressRules.of(found, Json.parse(state)))
                .containsExactly(new StressRules.Rule("test dependency", "/tˈɛstdɪpɛndənsi/"));
    }

    @Test
    void stressOnASmallWordCoversItsWholeStretch() {
        final List<Token> found = List.of(Token.word("can", "kan"), Token.word("the", "ðə"),
                Token.word("tests", "tˈɛsts"), Token.punctuation("?"));
        final String state = "[{\"st\": [\"strong\"]}, {\"st\": [\"weak\"]}, {\"st\": [\"strong\"]}, null]";

        assertThat(StressRules.of(found, Json.parse(state)))
                .containsExactly(new StressRules.Rule("can the tests", "/kˈan ðə tˈɛsts/"));
    }

    @Test
    void oneChangedWordTakesTheWordBeforeItAtTheEndOfItsRun() {
        final List<Token> found = List.of(Token.word("flaky", "flˈeɪki"), Token.word("tests", "tˈɛsts"));
        final String state = "[{\"st\": [\"strong\", \"weak\"]}, {\"st\": [\"weak\"]}]";

        assertThat(StressRules.of(found, Json.parse(state)))
                .containsExactly(new StressRules.Rule("flaky tests", "/flˈeɪki tɛsts/"));
    }

    @Test
    void aPauseStartsANewRunAndALoneChangedWordMakesNoRule() {
        final List<Token> found = List.of(Token.word("flaky", "flˈeɪki"), Token.word("tests", "tˈɛsts"));
        final String state = "[{\"st\": [\"strong\", \"weak\"]}, {\"st\": [\"weak\"], \"pausePrev\": true}]";

        assertThat(StressRules.of(found, Json.parse(state))).isEmpty();
    }

    @Test
    void anUnchangedSentenceNeedsNoRule() {
        final List<Token> found = List.of(Token.word("flaky", "flˈeɪki"), Token.word("tests", "tˈɛsts"));

        assertAll(
                () -> assertThat(StressRules.of(found, Json.parse("[{\"st\": [\"strong\", \"weak\"]}, {\"st\":"
                        + " [\"strong\"]}]"))).isEmpty(),
                () -> assertThat(StressRules.of(found, Json.parse("[]"))).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"dʒakˈəʊkəʊ", "tˈɛstkəntˌeɪnəz", "lˈɪkwɪbeɪs", "ˌɛskjˌuːˈɛl"})
    void aSyllableRoundTripKeepsTheSounds(final String sounds) {
        assertThat(Syllables.stressed(sounds, Syllables.of(sounds).stress())).isEqualTo(sounds);
    }

    @Test
    void aWordWithNoVowelSoundIsOneStrongSyllable() {
        assertAll(
                () -> assertThat(Syllables.of("ʃ")).isEqualTo(new Syllables("ʃ", List.of(0), List.of("strong"))),
                () -> assertThatIllegalArgumentException().isThrownBy(() -> Syllables.stressed("ʃ", List.of("loud"))));
    }
}
