package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * Tests writing the picture set: for each name in the colour set, a picture with the first person of its kind, and a
 * folder of the name with a picture for every person; the shared definitions left out.
 */
class ComposePicturesTest {

    @TempDir
    Path root;

    private Path slides() {
        return root.resolve("lessons/_shared/slides");
    }

    private Path writeTheColourSetAndFigures() throws IOException {
        final Path pictures = Files.createDirectories(slides().resolve("pictures"));
        final Path figures = Files.createDirectories(slides().resolve("figures"));
        for (final String name : new String[] {"bug", "pizza", "defs"}) {
            Files.writeString(pictures.resolve(name + ".svg"), "<svg/>");
        }
        Files.writeString(figures.resolve("explaining-1.svg"), "<svg viewBox=\"0 0 1 1\">\r\n<g/>\r\n</svg>\r\n");
        Files.writeString(figures.resolve("explaining-2.svg"), "<svg viewBox=\"0 0 3 3\"><g/></svg>");
        Files.writeString(figures.resolve("example-1.svg"), "<svg viewBox=\"0 0 2 2\"><g/></svg>");
        return pictures.resolve("ink");
    }

    @Test
    void writesAPictureForEveryNameInTheColourSetWithEveryPerson() throws IOException {
        final Path ink = writeTheColourSetAndFigures();
        Files.createDirectories(ink.resolve("bug"));
        Files.writeString(ink.resolve("bug/explaining-9.svg"), "<svg/>");

        ComposePictures.main(root.toString());

        assertAll(
                () -> assertThat(Files.readString(ink.resolve("bug.svg"))).contains(
                        "viewBox=\"0 0 1 1\"", "Caught it!"),
                () -> assertThat(Files.readString(ink.resolve("bug/explaining-2.svg"))).contains(
                        "viewBox=\"0 0 3 3\"", "Caught it!"),
                () -> assertThat(ink.resolve("bug/explaining-1.svg")).hasSameTextualContentAs(ink.resolve("bug.svg")),
                () -> assertThat(ink.resolve("bug/explaining-9.svg")).doesNotExist(),
                () -> assertThat(Files.readString(ink.resolve("pizza.svg"))).contains("viewBox=\"0 0 2 2\""),
                () -> assertThat(ink.resolve("defs.svg")).doesNotExist(),
                () -> assertThat(ComposePictures.write(root)).isEqualTo(2));
    }

    @Test
    void aKindWithNobodyToStandForItIsAMistake() throws IOException {
        writeTheColourSetAndFigures();
        Files.delete(slides().resolve("figures/example-1.svg"));

        assertThatThrownBy(() -> ComposePictures.write(root)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("example");
    }

    @Test
    void needsTheRepository() {
        assertThatThrownBy(ComposePictures::main).isInstanceOf(IllegalArgumentException.class);
    }
}
