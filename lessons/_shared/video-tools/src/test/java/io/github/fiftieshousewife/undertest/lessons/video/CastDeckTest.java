package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests that a deck shows the people chosen for its lesson, and the same deck each time it is built. */
class CastDeckTest {

    @TempDir
    Path root;

    @Test
    void aDeckShowsOnePersonOfEachPictureAndIsBuiltTheSameEachTime() throws IOException {
        final Path pictures = Files.createDirectories(root.resolve("lessons/_shared/slides/pictures"));
        Files.writeString(pictures.resolveSibling("slides.css"), "body { }");
        Files.writeString(pictures.resolveSibling("deck.css"), "");
        Files.writeString(pictures.resolveSibling("deck.js"), "");
        Files.writeString(pictures.resolve("globe.svg"), "<svg id=\"everyone\"></svg>");
        final Path people = Files.createDirectories(pictures.resolve("globe"));
        Files.writeString(people.resolve("more-1.svg"), "<svg id=\"more-1\"></svg>");
        Files.writeString(people.resolve("more-2.svg"), "<svg id=\"more-2\"></svg>");
        final Path media = Files.createDirectories(root.resolve("lessons/demo/media"));
        Files.writeString(media.resolve("demo.slides.md"), "## intro: Hello\nPicture: globe\nSay: Hi.\n"
                + "## closing: Bye\nPicture: globe\nSay: Bye.\n");

        final String deck = SlideDeck.html(new Media(root, "demo"));

        assertAll(
                () -> assertThat(deck).contains("<svg id=\"more-1\">", "<svg id=\"more-2\">")
                        .doesNotContain("everyone"),
                () -> assertThat(SlideDeck.html(new Media(root, "demo"))).isEqualTo(deck));
    }
}
