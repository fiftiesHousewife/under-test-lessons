package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DiagramSlidesTest {

    private static final String MAP = """
            map The shop
            caller customer "A customer"
            code handler "Handler"
            arrow customer -> handler
            view The test
            caption The handler, tested whole.
            frame "Black-box test" handler
            """;

    @TempDir
    Path root;

    private Media lesson(final String diagram) throws IOException {
        final Path shared = Files.createDirectories(root.resolve("lessons/_shared/slides"));
        Files.writeString(shared.resolve("slides.css"), "h1 { }");
        Files.writeString(shared.resolve("deck.css"), ".deck-slide { }");
        Files.writeString(shared.resolve("maps.css"), ".map { }");
        Files.writeString(shared.resolve("deck.js"), "// controls");
        final Path media = Files.createDirectories(root.resolve("lessons/shop/media"));
        Files.writeString(media.resolve("shop.slides.md"), "Sources: x\n## intro: The tests\n- A point\nDiagram: "
                + diagram + "\nSay: Here they are.\n## closing: Bye\n- {lessons-repo}\nSay: Bye.\n");
        Files.writeString(media.resolve("shop.map"), MAP);
        return new Media(root, "shop");
    }

    @Test
    void drawsADiagramWhereThePictureGoes() throws IOException {
        final Media media = lesson("The test");
        final String deck = SlideDeck.html(media);
        assertAll(
                () -> assertThat(media.slides().diagramViews()).containsExactly("The test"),
                () -> assertThat(media.slides().intro().getFirst().heading().diagram().drawing()).isEmpty(),
                () -> assertThat(deck).contains("<main class=\"slide with-map\">", "<figure class=\"map\"><svg",
                        "<figcaption>The handler, tested whole.</figcaption>", ".map { }"),
                () -> assertThat(SlideDrawing.stylesheets(media)).last().asString().endsWith("maps.css"));
    }

    @Test
    void refusesADiagramNeverDrawn() throws IOException {
        final Slide slide = lesson("The test").slides().intro().getFirst();
        assertThatIllegalStateException().isThrownBy(() -> SlideHtml.body(slide, List.of(), ""))
                .withMessageContaining("was never drawn");
    }

    @Test
    void checksFindAViewTheMapDoesNotHave() throws IOException {
        lesson("A test it doesn't have");
        assertThat(new SceneFileChecker().check(root)).extracting(Problem::message)
                .anyMatch(message -> message.contains("Diagram: A test it doesn't have, which the map doesn't have"));
    }

    @Test
    void leavesSlidesWithoutDiagramsAsTheyWere() throws IOException {
        final Media media = lesson("The test");
        Files.writeString(media.file(".slides.md"), "## intro: Plain\nSay: Plain.\n");
        Files.delete(media.file(".map"));
        assertAll(
                () -> assertThat(media.drawnSlides()).isEqualTo(media.slides()),
                () -> assertThat(SlideDeck.html(media)).doesNotContain("with-map", ".map { }"),
                () -> assertThat(new SceneFileChecker().check(root)).extracting(Problem::file)
                        .doesNotContain(media.file(".map")));
    }
}
