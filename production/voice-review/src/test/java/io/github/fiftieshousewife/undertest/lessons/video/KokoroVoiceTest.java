package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/* The link to the voice, with a shell script standing in for voice_helper.py. */
class KokoroVoiceTest {

    @Test
    void asksTheHelperAndRemembersWhatItSaid() {
        final KokoroVoice voice = helper("""
                read line; echo '{"sounds": "ˈkɛtəl"}'
                read line; echo '{"wav": "x.wav"}'
                read line; echo '{"sounds": "other"}'""");

        assertAll(
                () -> assertThat(voice.phonemize("kettle")).isEqualTo("ˈkɛtəl"),
                () -> assertThat(voice.phonemize("kettle")).isEqualTo("ˈkɛtəl"),
                () -> voice.speak("kettle", false, Path.of("x.wav")),
                () -> assertThat(voice.phonemize("net")).isEqualTo("other"));
    }

    @Test
    void theHelpersErrorAndItsStoppingAreErrorsHere() {
        final KokoroVoice voice = helper("read line; echo '{\"error\": \"no voice\"}'");

        assertAll(
                () -> assertThatIllegalStateException().isThrownBy(() -> voice.phonemize("a"))
                        .withMessage("no voice"),
                () -> assertThatIllegalStateException().isThrownBy(() -> voice.phonemize("b"))
                        .withMessageContaining("the voice stopped"),
                () -> assertThatThrownBy(() -> new KokoroVoice(List.of("/no/such/voice")).phonemize("c"))
                        .isInstanceOf(UncheckedIOException.class));
    }

    @Test
    void theRepositorysHelperRunsInTheVoicesPython() {
        assertThat(KokoroVoice.in(Path.of("repo"))).isNotNull();
    }

    private static KokoroVoice helper(final String script) {
        return new KokoroVoice(List.of("sh", "-c", script));
    }
}
