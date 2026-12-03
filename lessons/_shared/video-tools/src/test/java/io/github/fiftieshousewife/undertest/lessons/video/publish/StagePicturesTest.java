package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests the picture on each stage's card: its person, and the words in its bubble. */
class StagePicturesTest {

    @TempDir
    Path temporary;

    @Test
    void givesEachStageItsPersonSayingItsQuestion() throws IOException {
        final Repo repo = new Repo(SiteFixture.write(temporary));
        final Map<String, String> pictures = StagePictures.of(repo,
                IndexPage.stages(CatalogueGroups.of(SiteFixture.CATALOGUE, repo::hasDeck)));

        assertAll(
                () -> assertThat(pictures).containsOnlyKeys("people/stage-1.svg", "people/stage-2.svg"),
                () -> assertThat(pictures.get("people/stage-1.svg")).startsWith("<svg viewBox=\"60 8 338 154\"")
                        .contains("<g id=\"explaining\"/>", ">What could</text>", ">leak?</text>"),
                () -> assertThat(pictures.get("people/stage-2.svg")).contains("<g id=\"why\"/>", ">Trust</text>"));
    }

    @Test
    void skipsAStageWhosePersonIsMissing() throws IOException {
        final Repo repo = new Repo(SiteFixture.write(temporary));
        Files.delete(repo.figures().resolve("why-3.svg"));
        Files.delete(repo.stageBubbles());

        final Map<String, String> pictures = StagePictures.of(repo,
                IndexPage.stages(CatalogueGroups.of(SiteFixture.CATALOGUE, repo::hasDeck)));

        assertThat(pictures).containsOnlyKeys("people/stage-1.svg");
    }

    @Test
    void wrapsAQuestionIntoThreeShortLinesOrLeavesItUnsaid() {
        final Group stage = new Group("Asks", List.of("**Can the [tests](t.md) be *trusted*?** Measure."), List.of());

        assertAll(
                () -> assertThat(StagePictures.words(stage, Map.of())).isEqualTo("Can the\ntests be\ntrusted?"),
                () -> assertThat(StagePictures.words(stage, Map.of("Asks", "Trust\nthem?"))).isEqualTo("Trust\nthem?"),
                () -> assertThat(StagePictures.wrapped("How do we  test it without the real systems around it?"))
                        .isEmpty(),
                () -> assertThat(StagePictures.wrapped("Uncharacteristically long?"))
                        .isEqualTo("Uncharacteristically\nlong?"));
    }
}
