package io.github.fiftieshousewife.undertest.lessons.video.branding;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BrandedSiteTest {

    @TempDir
    Path root;

    @Test
    void theCompanysRecordingsPlayFromTheirPublishedFolder() throws IOException {
        final Branding branding = Branding.of(Files.createDirectories(root.resolve("branding")));
        final String deck = "<audio class=\"voice\" src=\"../../../branding/voice/a1.m4a\"></audio>"
                + "<audio class=\"voice\" src=\"demo.deck-voice/b2.m4a\"></audio>";

        assertThat(BrandedSite.page(deck, root, branding)).isEqualTo(
                "<audio class=\"voice\" src=\"branding-voice/a1.m4a\"></audio>"
                        + "<audio class=\"voice\" src=\"demo.deck-voice/b2.m4a\"></audio>");
    }

    @Test
    void theLessonsPlaceGoesAboveItsOwnFirstTitle() {
        assertThat(BrandedSite.series("var title = document.querySelector('.deck-slide h1');"))
                .isEqualTo("var title = document.querySelector('.deck-slide:not(.company) h1');");
    }
}
