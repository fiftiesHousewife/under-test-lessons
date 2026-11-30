package io.github.fiftieshousewife.undertest.lessons.video.branding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import io.github.fiftieshousewife.undertest.lessons.video.Slide;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BrandingTest {

    @TempDir
    Path folder;

    @AfterEach
    void unbrand() {
        System.clearProperty(Branding.SETTING);
    }

    @Test
    void readsTheHeaderFooterAndSlideFilesFromBrandingProperties() throws IOException {
        Files.writeString(folder.resolve("branding.properties"), "header.logo=mark.svg\nheader.text=Acme · Academy\n"
                + "footer.text= Internal \nintro=start.md\n");
        Files.writeString(folder.resolve("mark.svg"), "<svg/>");

        final Branding branding = Branding.of(folder);

        assertAll(
                () -> assertThat(branding.headerText()).isEqualTo("Acme · Academy"),
                () -> assertThat(branding.footerText()).isEqualTo("Internal"),
                () -> assertThat(branding.logo()).contains(folder.toAbsolutePath().normalize().resolve("mark.svg")),
                () -> assertThat(branding.introFile().getFileName()).hasToString("start.md"),
                () -> assertThat(branding.closingFile().getFileName()).hasToString("closing.md"));
    }

    @Test
    void anEmptyFolderBrandsNothingButTheFolderItself() {
        final Branding branding = Branding.of(folder);

        assertAll(
                () -> assertThat(branding.headerText()).isEmpty(),
                () -> assertThat(branding.logo()).isEmpty(),
                () -> assertThat(branding.stylesheet()).isEmpty(),
                () -> assertThat(branding.pictures()).isEmpty(),
                () -> assertThat(branding.opening(folder)).isEmpty(),
                () -> assertThat(branding.voice()).isEqualTo(branding.folder().resolve("voice")));
    }

    @Test
    void findsTheStylesheetPicturesAndLogoByTheirUsualNames() throws IOException {
        Files.writeString(folder.resolve("theme.css"), "h1 {}");
        Files.createDirectories(folder.resolve("pictures"));
        Files.writeString(folder.resolve("logo.svg"), "<svg/>");

        final Branding branding = Branding.of(folder);

        assertAll(
                () -> assertThat(branding.stylesheet()).isPresent(),
                () -> assertThat(branding.pictures()).isPresent(),
                () -> assertThat(branding.logo()).isPresent());
    }

    @Test
    void everySlideInTheIntroFileOpensWhateverItsHeadingSays() throws IOException {
        Files.writeString(folder.resolve("intro.md"), "## intro: Welcome\nSay: Welcome.\n## closing: Odd\nSay: Odd.\n");
        Files.writeString(folder.resolve("closing.md"), "## closing: Bye\nSay: Bye.\n");

        final Branding branding = Branding.of(folder);

        assertAll(
                () -> assertThat(branding.opening(folder)).extracting(Slide::title).containsExactly("Welcome", "Odd"),
                () -> assertThat(branding.closing(folder)).extracting(Slide::title).containsExactly("Bye"));
    }

    @Test
    void theVoiceFolderIsLinkedFromALessonsMediaFolder() throws IOException {
        final Path brand = Files.createDirectories(folder.resolve("branding"));
        final Path media = Files.createDirectories(folder.resolve("lessons/demo/media"));

        assertThat(Branding.of(brand).voiceFrom(media)).isEqualTo("../../../branding/voice");
    }

    @Test
    void theBuildNamesTheFolderOrLeavesTheDecksUnbranded() {
        System.setProperty(Branding.SETTING, folder.toString());
        final boolean named = Branding.configured().isPresent();
        System.setProperty(Branding.SETTING, " ");

        assertAll(
                () -> assertThat(named).isTrue(),
                () -> assertThat(Branding.configured()).isEmpty());
    }

    @Test
    void aMissingFolderIsAMistake() {
        assertThatThrownBy(() -> Branding.of(folder.resolve("gone"))).hasMessageContaining("lessonBranding");
    }
}
