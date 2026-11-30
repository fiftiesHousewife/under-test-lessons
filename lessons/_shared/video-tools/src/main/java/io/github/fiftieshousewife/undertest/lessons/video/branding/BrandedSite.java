package io.github.fiftieshousewife.undertest.lessons.video.branding;

import java.nio.file.Path;

/**
 * What publishing changes in a branded site: the recordings of the company's own slides are published once, in
 * {@code VOICE} ({@code branding-voice/}), and every deck plays them from there; and the place in the series goes
 * above the lesson's own first title, not the company's opening slide's.
 */
public final class BrandedSite {

    public static final String VOICE = "branding-voice";

    private static final String FIRST_TITLE = "document.querySelector('.deck-slide h1')";

    private BrandedSite() {
    }

    /** A deck as published, its company recordings played from {@link #VOICE}; {@code root} is the repository. */
    public static String page(final String deck, final Path root, final Branding branding) {
        final String inRepository = branding.voiceFrom(root.resolve("lessons/any/media")) + "/";
        return deck.replace("src=\"" + inRepository, "src=\"" + VOICE + "/");
    }

    /** The series script, which names the lesson's place above the first title that isn't the company's. */
    public static String series(final String script) {
        return script.replace(FIRST_TITLE, "document.querySelector('.deck-slide:not(.company) h1')");
    }
}
