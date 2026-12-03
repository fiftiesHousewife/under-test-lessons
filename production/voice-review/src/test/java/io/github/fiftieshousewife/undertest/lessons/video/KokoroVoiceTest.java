package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.UncheckedIOException;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/* The link to the voice, with a Java stand-in for voice_helper.py. */
class KokoroVoiceTest {

    @Test
    void asksTheHelperAndRemembersWhatItSaid() throws URISyntaxException {
        final KokoroVoice voice = new KokoroVoice(StandInVoiceHelper.command(StandInVoiceHelper.ANSWERS));

        assertAll(
                () -> assertThat(voice.phonemize("kettle")).isEqualTo("ˈkɛtəl"),
                () -> assertThat(voice.phonemize("kettle")).isEqualTo("ˈkɛtəl"),
                () -> voice.speak("kettle", false, Path.of("x.wav")),
                () -> assertThat(voice.phonemize("net")).isEqualTo("other"));
    }

    @Test
    void theHelpersErrorAndItsStoppingAreErrorsHere() throws URISyntaxException {
        final KokoroVoice voice = new KokoroVoice(StandInVoiceHelper.command(StandInVoiceHelper.FAILS));

        assertAll(
                () -> assertThatIllegalStateException().isThrownBy(() -> voice.phonemize("a"))
                        .withMessage("no voice"),
                () -> assertThatIllegalStateException().isThrownBy(() -> voice.phonemize("b"))
                        .withMessageContaining("the voice stopped"),
                () -> assertThatThrownBy(() -> new KokoroVoice(List.of("no-such-voice-program")).phonemize("c"))
                        .isInstanceOf(UncheckedIOException.class));
    }

    @Test
    void theVoicesPythonIsWhereTheSystemsEnvironmentsPutIt() {
        final Path venv = Path.of("build", "voice", "venv");

        assertAll(
                () -> assertThat(ReviewFiles.venvPython(venv, "Windows Server 2022"))
                        .isEqualTo(venv.resolve("Scripts").resolve("python.exe")),
                () -> assertThat(ReviewFiles.venvPython(venv, "Mac OS X"))
                        .isEqualTo(venv.resolve("bin").resolve("python")),
                () -> assertThat(KokoroVoice.in(new ReviewFiles(Path.of("repo")))).isNotNull());
    }
}
