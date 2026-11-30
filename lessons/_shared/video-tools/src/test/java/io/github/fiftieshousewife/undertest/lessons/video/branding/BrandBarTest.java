package io.github.fiftieshousewife.undertest.lessons.video.branding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BrandBarTest {

    @TempDir
    Path folder;

    @Test
    void theHeaderHasTheLogoInlineAndTheTextEscaped() throws IOException {
        Files.writeString(folder.resolve("logo.svg"), "<svg/>");
        Files.writeString(folder.resolve("branding.properties"), "header.text=R&D <team>\nfooter.text=Say \"hi\"\n");

        final String bar = BrandBar.html(Branding.of(folder));

        assertAll(
                () -> assertThat(bar).startsWith("<header class=\"brand-header\"><img class=\"brand-logo\" alt=\"\""
                        + " src=\"data:image/svg+xml;base64," + Base64.getEncoder().encodeToString("<svg/>"
                        .getBytes(StandardCharsets.UTF_8)) + "\">"),
                () -> assertThat(bar).contains("<span class=\"brand-text\">R&amp;D &lt;team&gt;</span></header>"),
                () -> assertThat(bar).endsWith("<footer class=\"brand-footer\">Say &quot;hi&quot;</footer>"));
    }

    @Test
    void aPictureLogoKeepsItsTypeAndMissingPartsAreLeftOut() throws IOException {
        Files.writeString(folder.resolve("logo.PNG"), "png");
        Files.writeString(folder.resolve("branding.properties"), "header.logo=logo.PNG\n");

        final String bar = BrandBar.html(Branding.of(folder));

        assertAll(
                () -> assertThat(bar).contains("src=\"data:image/png;base64,"),
                () -> assertThat(bar).doesNotContain("brand-text", "brand-footer"));
    }

    @Test
    void aFolderWithNoHeaderOrFooterAddsNothing() {
        assertThat(BrandBar.html(Branding.of(folder))).isEmpty();
    }

    @Test
    void theBarGoesInsideTheSlideSoItScalesAndPrintsWithIt() {
        final String section = "<section><main class=\"slide\"><h1>T</h1></main><aside>n</aside></section>";

        assertAll(
                () -> assertThat(BrandBar.within(section, "<footer/>")).isEqualTo("<section><main class=\"slide\">"
                        + "<h1>T</h1><footer/></main><aside>n</aside></section>"),
                () -> assertThat(BrandBar.within(section, "")).isEqualTo(section),
                () -> assertThat(BrandBar.within("<p/>", "<footer/>")).isEqualTo("<p/>"));
    }
}
