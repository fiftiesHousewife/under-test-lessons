package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import io.github.fiftieshousewife.undertest.lessons.video.branding.Branding;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* A deck branded from a company's folder: its slides around the lesson's, the header and footer, silent by default. */
class CompanyDeckTest {

    private static final String WELCOME = "Welcome to the academy.";

    @TempDir
    Path root;

    private Path brand;

    @BeforeEach
    void lessonAndBranding() throws IOException {
        final Path shared = Files.createDirectories(root.resolve("lessons/_shared/slides"));
        final String[][] files = {{"slides.css", "h1 { color: teal; }"}, {"deck.css", ".deck-slide { }"},
            {"branding.css", ".brand-header { }"}, {"deck.js", "// controls"}, {"company.js", "// company"}};
        for (final String[] file : files) {
            Files.writeString(shared.resolve(file[0]), file[1]);
        }
        final Path media = Files.createDirectories(root.resolve("lessons/demo/media"));
        Files.writeString(media.resolve("demo.slides.md"), "## intro: Hello\nSay: Hi.\n## closing: Bye\nSay: Bye.\n");
        brand = Files.createDirectories(root.resolve("branding"));
        Files.writeString(brand.resolve("branding.properties"), "header.text=Acme\nfooter.text=Internal\n");
        Files.writeString(brand.resolve("intro.md"), "## intro: Welcome\n- Five minutes\nSay: " + WELCOME + "\n");
        Files.writeString(brand.resolve("closing.md"), "## closing: Thanks\nSay: Thanks for watching.\n");
        Files.writeString(brand.resolve("theme.css"), "h1 { color: red; }");
        System.setProperty(Branding.SETTING, brand.toString());
        System.setProperty("video.slideCss", root.resolve("lessons/_shared/slides/deck.css").toString());
    }

    @AfterEach
    void unbrand() {
        System.clearProperty(Branding.SETTING);
        System.clearProperty("video.slideCss");
    }

    private String deck() {
        return SlideDeck.html(new Media(root, "demo"));
    }

    @Test
    void theCompanysSlidesOpenAndCloseTheDeckEachSlideWithTheHeaderAndFooter() {
        final String deck = deck();

        assertAll(
                () -> assertThat(deck.indexOf("<section class=\"deck-slide company\"><main class=\"slide\"><section"
                        + " class=\"text\"><h1>Welcome</h1>")).isLessThan(deck.indexOf("<h1>Hello</h1>"))
                        .isLessThan(deck.indexOf("<h1>Bye</h1>")).isLessThan(deck.indexOf("<h1>Thanks</h1>")),
                () -> assertThat(deck.split("<header class=\"brand-header\"><span class=\"brand-text\">Acme</span>"
                        + "</header><footer class=\"brand-footer\">Internal</footer></main>", -1)).hasSize(5),
                () -> assertThat(deck).contains("<aside class=\"notes\">" + WELCOME + "</aside></section>"),
                () -> assertThat(deck).contains(".brand-header { }", "h1 { color: red; }", "// company</script>"),
                () -> assertThat(deck).doesNotContain("<audio"));
    }

    @Test
    void aCompanySlidePlaysItsRecordingWhereTheVoiceFolderHasOne() throws IOException {
        final String clip = Spoken.of(WELCOME, Pronunciation.read(root.resolve("none"))).clipStem() + ".wav";
        Files.writeString(Files.createDirectories(brand.resolve("voice")).resolve(clip), "recorded");

        assertThat(deck()).contains("<audio class=\"voice\" preload=\"none\" src=\"../../../branding/voice/" + clip
                + "\"></audio></section>");
    }

    @Test
    void theCompanysPicturesComeFirst() throws IOException {
        Files.createDirectories(brand.resolve("pictures"));

        assertThat(new Media(root, "demo").pictureFolders()).first()
                .isEqualTo(brand.toAbsolutePath().normalize().resolve("pictures"));
    }

    @Test
    void withNoBrandingFolderTheDeckIsAsItWas() {
        System.clearProperty(Branding.SETTING);

        assertThat(deck()).doesNotContain("company", "brand-", "h1 { color: red; }").contains(".deck-slide { }");
    }

    @Test
    void theCompanysSlidesAreCheckedAsTheLessonsAre() throws IOException {
        Files.writeString(root.resolve("lessons/_shared/dont-say.txt"), "\\bsomeone\\b = name who\n");
        Files.writeString(brand.resolve("closing.md"), "## closing: Thanks\n- lesson: Gone (gone)\n"
                + "Say: Ask someone; they know.\n");

        assertThat(CompanyDeck.problems(root)).extracting(Problem::message).hasSize(3)
                .anySatisfy(message -> assertThat(message).contains("semicolon"))
                .anySatisfy(message -> assertThat(message).contains("lesson gone"))
                .anySatisfy(message -> assertThat(message).contains("/\\bsomeone\\b/"));
    }

    @Test
    void unvoicedSlidesAndNoBrandingAreNoProblem() {
        final boolean branded = CompanyDeck.problems(root).isEmpty();
        System.clearProperty(Branding.SETTING);

        assertAll(
                () -> assertThat(branded).isTrue(),
                () -> assertThat(CompanyDeck.problems(root)).isEmpty());
    }

    @Test
    void theTimedScriptListsEachOfTheCompanysSlides() throws IOException {
        RecordingScript.main(root.toString(), CompanyDeck.SCRIPT);
        final String page = Files.readString(root.resolve("build/recording-scripts/branding.html"));

        assertAll(
                () -> assertThat(page).contains("Recording script: your opening and closing slides",
                        "<span class=\"file\">voice/</span>"),
                () -> assertThat(page).contains("<b>1. Welcome</b> · save as <span class=\"file\">"
                        + new Spoken(WELCOME, WELCOME).clipStem() + ".m4a</span> · about 2 seconds"),
                () -> assertThat(page).contains("<b>2. Thanks</b>"));
    }

    @Test
    void theCompanysScriptNeedsABrandingFolder() {
        System.clearProperty(Branding.SETTING);

        assertThatThrownBy(() -> RecordingScript.main(root.toString(), CompanyDeck.SCRIPT))
                .hasMessageContaining("lessonBranding");
    }

    @Test
    void everySlideInTheIntroFileOpensWhateverItsHeadingSays() throws IOException {
        final Path company = Files.createDirectories(root.resolve("company"));
        Files.writeString(company.resolve("intro.md"),
                "## intro: Welcome\nSay: Welcome.\n## closing: Odd\nSay: Odd.\n");
        Files.writeString(company.resolve("closing.md"), "## closing: Bye\nSay: Bye.\n");
        final Branding branding = Branding.of(company);
        assertAll(
                () -> assertThat(CompanyDeck.opening(branding, company)).extracting(Slide::title)
                        .containsExactly("Welcome", "Odd"),
                () -> assertThat(CompanyDeck.closing(branding, company)).singleElement().extracting(Slide::title)
                        .isEqualTo("Bye"));
    }
}
