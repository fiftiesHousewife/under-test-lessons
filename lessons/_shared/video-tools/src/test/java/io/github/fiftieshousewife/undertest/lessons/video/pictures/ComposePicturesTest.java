package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests writing the picture set: one picture for each name in the colour set, the shared definitions left out. */
class ComposePicturesTest {

    @TempDir
    Path root;

    @Test
    void writesAPictureForEveryNameInTheColourSet() throws IOException {
        final Path slides = root.resolve("lessons/_shared/slides");
        final Path pictures = Files.createDirectories(slides.resolve("pictures"));
        final Path figures = Files.createDirectories(slides.resolve("figures"));
        for (final String name : new String[] {"bug", "pizza", "defs"}) {
            Files.writeString(pictures.resolve(name + ".svg"), "<svg/>");
        }
        Files.writeString(figures.resolve("explaining.svg"), "<svg viewBox=\"0 0 1 1\">\r\n<g/>\r\n</svg>\r\n");
        Files.writeString(figures.resolve("example.svg"), "<svg viewBox=\"0 0 2 2\"><g/></svg>");

        ComposePictures.main(root.toString());

        final Path ink = pictures.resolve("ink");
        assertAll(
                () -> assertThat(Files.readString(ink.resolve("bug.svg"))).contains(
                        "viewBox=\"0 0 1 1\"", "Caught it!"),
                () -> assertThat(Files.readString(ink.resolve("pizza.svg"))).contains("viewBox=\"0 0 2 2\""),
                () -> assertThat(ink.resolve("defs.svg")).doesNotExist(),
                () -> assertThat(ComposePictures.write(root)).isEqualTo(2));
    }

    @Test
    void needsTheRepository() {
        assertThatThrownBy(ComposePictures::main).isInstanceOf(IllegalArgumentException.class);
    }
}
