package io.github.fiftieshousewife.undertest.lessons.video.maps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestMapsTest {

    @TempDir
    Path folder;

    @Test
    void drawsAViewAsAFigureWithItsCaption() throws IOException {
        final TestMap map = TestMaps.read(Files.write(folder.resolve("shop.map"), MapFiles.SHOP_LINES));
        final String figure = TestMaps.figure(map, "The unit test");
        assertAll(
                () -> assertThat(figure).startsWith("<figure class=\"map\"><svg")
                        .endsWith("<figcaption>Only the handler.</figcaption></figure>"),
                () -> assertThatIllegalArgumentException().isThrownBy(() -> TestMaps.figure(map, "Nope"))
                        .withMessageContaining("its views are The unit test, The whole service"));
    }

    @Test
    void findsViewsAMapDoesNotHaveAndMapsThatCannotBeRead() throws IOException {
        final Path good = Files.write(folder.resolve("good.map"), MapFiles.SHOP_LINES);
        final Path bad = Files.write(folder.resolve("bad.map"), List.of("map M", "robot r \"R\""));
        final Path none = folder.resolve("none.map");
        assertAll(
                () -> assertThat(TestMaps.problems(good, List.of("The unit test"))).isEmpty(),
                () -> assertThat(TestMaps.problems(good, List.of("Nope"))).singleElement().asString()
                        .contains("Diagram: Nope, which the map doesn't have"),
                () -> assertThat(TestMaps.problems(bad, List.of())).singleElement().asString().contains("line 2"),
                () -> assertThat(TestMaps.problems(none, List.of())).isEmpty(),
                () -> assertThat(TestMaps.problems(none, List.of("V"))).singleElement().asString()
                        .contains("there is no map file"));
    }

    @Test
    void namesEachKindAsAMapFileWritesIt() {
        assertAll(
                () -> assertThat(Kind.named("store")).isEqualTo(Kind.STORE),
                () -> assertThatIllegalArgumentException().isThrownBy(() -> Kind.named("Store"))
                        .withMessageContaining("caller, code, store, external, file, clock"));
    }
}
