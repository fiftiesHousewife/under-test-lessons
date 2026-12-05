package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests making a lesson's media folder, such as the folder its deck voice is kept in. */
class MediaTest {

    @TempDir
    Path root;

    @Test
    void aLessonsFolderIsMadeOnceAndThenFound() {
        final Media media = new Media(root, "demo");

        final Path made = media.madeFolder(DeckVoice.FOLDER);

        assertThat(media.madeFolder(DeckVoice.FOLDER)).isEqualTo(made).isDirectory()
                .isEqualTo(media.file(DeckVoice.FOLDER));
    }
}
