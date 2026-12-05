package io.github.fiftieshousewife.undertest.lessons.video;

import io.github.fiftieshousewife.undertest.lessons.video.branding.BrandBar;
import io.github.fiftieshousewife.undertest.lessons.video.branding.Branding;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

/*
 * A deck as a company brands it (docs/branding-the-decks.md), where lessonBranding names a branding folder: its
 * opening slides before the lesson's first and its closing slides after the lesson's last, each slide with the header
 * and footer, the shared branding.css and company.js, and the company's slides checked as the lessons' are. The
 * company's slides play silent, their words in the speaker notes, unless the folder's voice/ holds their recording.
 * With no branding folder, every deck is as it was.
 */
@Slf4j
final class CompanyDeck {

    static final String SCRIPT = "--branding";
    static final String KIND = "deck-slide company";

    private CompanyDeck() {
    }

    /* The company's opening slides: every slide in its intro file, whatever its heading says. */
    static List<Slide> opening(final Branding branding, final Path shared) {
        return everySlide(branding.introFile(), shared);
    }

    /* The company's closing slides: every slide in its closing file. */
    static List<Slide> closing(final Branding branding, final Path shared) {
        return everySlide(branding.closingFile(), shared);
    }

    /* Every section of the deck, in order: the lesson's own (already voiced), around them the company's. */
    static List<String> sections(final Media media, final List<String> lesson) {
        return Branding.configured().map(branding -> branded(media, branding, lesson)).orElse(lesson);
    }

    private static List<String> branded(final Media media, final Branding branding, final List<String> lesson) {
        final List<String> all = new ArrayList<>(company(media, branding, opening(branding, media.sharedSlides())));
        all.addAll(lesson);
        all.addAll(company(media, branding, closing(branding, media.sharedSlides())));
        final String bar = BrandBar.html(branding);
        return all.stream().map(section -> BrandBar.within(section, bar)).toList();
    }

    private static List<String> company(final Media media, final Branding branding, final List<Slide> slides) {
        final Pronunciation pronunciation = DeckVoice.pronunciation(media);
        return slides.stream().map(slide -> DeckVoice.withVoice(SlideDeck.section(slide, media.pictureFolders(),
                KIND), source(media, branding, Spoken.of(slide.narration(), pronunciation)))).toList();
    }

    /* The slide's recording, relative to the deck, or empty: unvoiced by default. */
    private static String source(final Media media, final Branding branding, final Spoken slide) {
        return DeckVoice.clips(branding.voice(), slide).stream().findFirst()
                .map(clip -> branding.voiceFrom(media.folder()) + "/" + clip.getFileName()).orElse("");
    }

    /* The shared stylesheet for the header and footer, which the company's own comes after; none unbranded. */
    static List<Path> stylesheets(final Media media) {
        return Branding.configured().map(branding -> List.of(media.sharedSlides().resolve("branding.css")))
                .orElse(List.of());
    }

    /* The company's stylesheet, else the one lessonSlideCss names, else none. */
    static String userStylesheet() {
        return Branding.configured().flatMap(Branding::stylesheet).map(String::valueOf)
                .orElseGet(() -> System.getProperty("video.slideCss", ""));
    }

    /* The company's pictures, else those lessonPictures names, else none. */
    static String userPictures() {
        return Branding.configured().flatMap(Branding::pictures).map(String::valueOf)
                .orElseGet(() -> System.getProperty("video.pictures", ""));
    }

    /* company.js, after the deck's own script, in a branded deck; nothing in any other. */
    static String companyScript(final Media media) {
        return Branding.configured().isEmpty() ? ""
                : "<script>\n" + SlideHtml.read(media.sharedSlides().resolve("company.js")) + "</script>";
    }

    /* The company's slides checked as the lessons' are; a slide with no recording is not a problem. */
    static List<Problem> problems(final Path root) {
        return Branding.configured().map(branding -> problems(root, branding)).orElse(List.of());
    }

    private static List<Problem> problems(final Path root, final Branding branding) {
        final Path shared = root.resolve("lessons/_shared/slides");
        final List<Problem> problems = new ArrayList<>();
        for (final Path file : List.of(branding.introFile(), branding.closingFile())) {
            final Slides slides = Slides.read(file, shared);
            final List<String> said = Stream.concat(slides.intro().stream(), slides.closing().stream())
                    .map(Slide::narration).toList();
            problems.addAll(SlideFileChecks.spoken(file, root.resolve("lessons")));
            problems.addAll(DontSay.problems(root, file, said));
        }
        final List<RecordingScript.Clip> clips = recordingScript(root).clips();
        log.info("Your own slides: {} of {} recorded; the rest play silent", clips.stream()
                .filter(clip -> !DeckVoice.clips(branding.voice(), clip.words()).isEmpty()).count(), clips.size());
        return problems;
    }

    /* The timed script for a person to voice the company's opening and closing slides. */
    static RecordingScript.Script recordingScript(final Path root) {
        final Branding branding = Branding.configured().orElseThrow(() -> new IllegalStateException(
                "no branding folder: set lessonBranding in gradle.properties or with -PlessonBranding=<folder>"));
        final Path shared = root.resolve("lessons/_shared/slides");
        final Pronunciation pronunciation = Pronunciation.read(root.resolve("lessons/_shared/pronunciations.txt"));
        final List<RecordingScript.Clip> clips = Stream.concat(opening(branding, shared).stream(),
                closing(branding, shared).stream())
                .map(slide -> RecordingScript.Clip.of(slide.title(), Spoken.of(slide.narration(), pronunciation),
                        pronunciation))
                .toList();
        return new RecordingScript.Script("your opening and closing slides", branding.voice(), clips);
    }

    private static List<Slide> everySlide(final Path file, final Path shared) {
        final Slides slides = Slides.read(file, shared);
        final List<Slide> all = new ArrayList<>(slides.intro());
        all.addAll(slides.closing());
        return all;
    }
}
