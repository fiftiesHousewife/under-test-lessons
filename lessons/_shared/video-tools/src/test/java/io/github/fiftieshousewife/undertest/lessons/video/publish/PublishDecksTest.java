package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests the published site as a whole: the decks in order with their voice and player, and the pages beside them. */
class PublishDecksTest {

    @TempDir
    Path temporary;

    private Path root;
    private Path out;

    @BeforeEach
    void repository() throws IOException {
        root = SiteFixture.write(temporary.resolve("repo"));
        out = temporary.resolve("site");
        final Path voice = Files.createDirectories(root.resolve("lessons/masking/media/masking.deck-voice/clips"));
        Files.writeString(voice.resolve("01.m4a"), "clip");
        Files.writeString(root.resolve("lessons/mutation/media/mutation.deck.html"),
                "<script src=\"../../_shared/slides/vendor/asciinema-player/p.js\"></script></body>");
        final Path player = Files.createDirectories(root.resolve("lessons/_shared/slides/vendor/asciinema-player"));
        Files.writeString(player.resolve("p.js"), "player");
    }

    @Test
    void writesEachDeckInOrderWithItsPlaceItsVoiceAndThePlayer() throws IOException {
        PublishDecks.main(root.toString(), out.toString());

        assertAll(
                () -> assertThat(Files.readString(out.resolve("masking.html"))).isEqualTo("<html>\n<body>masking"
                        + "<script src=\"series.js\" data-previous=\"characterisation-tests\" data-next=\"mutation\""
                        + " data-place=\"Lesson 2 of 3 · Plug the leaks\"></script></body></html>\n"),
                () -> assertThat(out.resolve("masking.deck-voice/clips/01.m4a")).hasContent("clip"),
                () -> assertThat(out.resolve("vendor/asciinema-player/p.js")).hasContent("player"),
                () -> assertThat(out.resolve("characterisation-tests.deck-voice")).doesNotExist(),
                () -> assertThat(Files.readString(out.resolve("series.js"))).contains("Next lesson ›"),
                () -> assertThat(out.resolve("index.html")).isRegularFile(),
                () -> assertThat(out.resolve("lessons.html")).isRegularFile());
    }

    @Test
    void needsTheRootAndTheFolderToWriteInto() {
        assertThatThrownBy(() -> PublishDecks.main(root.toString())).hasMessageStartingWith("usage:");
    }
}
