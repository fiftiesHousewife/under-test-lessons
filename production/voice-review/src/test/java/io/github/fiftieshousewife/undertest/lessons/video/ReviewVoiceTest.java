package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReviewVoiceTest {

    @TempDir
    Path folder;

    private final List<String> asked = new ArrayList<>();

    @Test
    void eachPartBetweenPausesIsVoicedAndJoinedWithSilence() {
        final Path out = folder.resolve("try.wav");

        new ReviewVoice(recording()).voice("//kˈɛtəl ‖ ‖ nˈɛt//", out);

        assertAll(
                () -> assertThat(asked).containsExactly("kˈɛtəl as sounds", "nˈɛt as sounds"),
                () -> assertThat(WavFile.read(out).seconds()).isEqualTo(0.42),
                () -> assertThat(folder.toFile().list()).containsExactly("try.wav"));
    }

    @Test
    void wordsAreVoicedAsWords() {
        new ReviewVoice(recording()).voice("A /tˈɛst/ kettle", folder.resolve("words.wav"));

        assertAll(
                () -> assertThat(asked).containsExactly("A /tˈɛst/ kettle as words"),
                () -> assertThatIllegalArgumentException().isThrownBy(() -> new ReviewVoice(recording())
                        .voice("/", folder.resolve("none.wav"))));
    }

    private Speaker recording() {
        return (text, sounds, wav) -> {
            asked.add(text + (sounds ? " as sounds" : " as words"));
            DemoLesson.SILENCE.speak(text, sounds, wav);
        };
    }
}
