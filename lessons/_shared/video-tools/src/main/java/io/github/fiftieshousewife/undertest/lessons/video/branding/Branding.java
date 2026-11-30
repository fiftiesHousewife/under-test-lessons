package io.github.fiftieshousewife.undertest.lessons.video.branding;

import io.github.fiftieshousewife.undertest.lessons.video.Slide;
import io.github.fiftieshousewife.undertest.lessons.video.Slides;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/**
 * A company's branding folder (docs/branding-the-decks.md), named by the {@code lessonBranding} setting and given to
 * the tools as the system property {@code video.branding}: its stylesheet ({@code theme.css}), pictures
 * ({@code pictures/}), the header and footer from {@code branding.properties}, its opening and closing slides
 * ({@code intro.md}, {@code closing.md}) and their recordings ({@code voice/}). Every file is optional. Where
 * {@code SETTING} is empty or unset, the decks are not branded.
 */
public final class Branding {

    public static final String SETTING = "video.branding";

    private final Path home;
    private final Properties settings;

    private Branding(final Path folder, final Properties settings) {
        this.home = folder;
        this.settings = settings;
    }

    /** The branding folder the build names, if it names one. */
    public static Optional<Branding> configured() {
        final String named = System.getProperty(SETTING, "").strip();
        return named.isEmpty() ? Optional.empty() : Optional.of(of(Path.of(named)));
    }

    /** The branding in a folder, which must exist; {@code branding.properties} may be left out. */
    public static Branding of(final Path folder) {
        if (!Files.isDirectory(folder)) {
            throw new IllegalArgumentException("no branding folder " + folder + "; check lessonBranding");
        }
        return new Branding(folder.toAbsolutePath().normalize(), read(folder.resolve("branding.properties")));
    }

    private static Properties read(final Path file) {
        final Properties settings = new Properties();
        if (!Files.isRegularFile(file)) {
            return settings;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            settings.load(reader);
            return settings;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The folder itself. */
    public Path folder() {
        return home;
    }

    /** The company's stylesheet, which takes the place of {@code lessonSlideCss}, if the folder has one. */
    public Optional<Path> stylesheet() {
        return Optional.of(home.resolve("theme.css")).filter(Files::isRegularFile);
    }

    /** The company's pictures, found by name before the shared set, in place of {@code lessonPictures}. */
    public Optional<Path> pictures() {
        return Optional.of(home.resolve("pictures")).filter(Files::isDirectory);
    }

    /** Where recordings of the company's own slides are kept, by the names the timed script gives. */
    public Path voice() {
        return home.resolve("voice");
    }

    /** The logo for the header ({@code header.logo}, by default {@code logo.svg}), if the file is there. */
    public Optional<Path> logo() {
        return Optional.of(value("header.logo", "logo.svg")).filter(name -> !name.isEmpty()).map(home::resolve)
                .filter(Files::isRegularFile);
    }

    /** The header's line of text ({@code header.text}), or nothing. */
    public String headerText() {
        return value("header.text", "");
    }

    /** The footer's line of text ({@code footer.text}), or nothing. */
    public String footerText() {
        return value("footer.text", "");
    }

    /** The file of opening slides ({@code intro}, by default {@code intro.md}). */
    public Path introFile() {
        return home.resolve(value("intro", "intro.md"));
    }

    /** The file of closing slides ({@code closing}, by default {@code closing.md}). */
    public Path closingFile() {
        return home.resolve(value("closing", "closing.md"));
    }

    /** The opening slides, every slide in the file whatever its heading says; includes come from {@code shared}. */
    public List<Slide> opening(final Path shared) {
        return slides(introFile(), shared);
    }

    /** The closing slides, every slide in the file; includes come from {@code shared}. */
    public List<Slide> closing(final Path shared) {
        return slides(closingFile(), shared);
    }

    /** The address of the voice folder from a lesson's media folder, with forward slashes, as a deck links it. */
    public String voiceFrom(final Path media) {
        return media.toAbsolutePath().normalize().relativize(voice()).toString().replace('\\', '/');
    }

    private static List<Slide> slides(final Path file, final Path shared) {
        final Slides slides = Slides.read(file, shared);
        final List<Slide> all = new ArrayList<>(slides.intro());
        all.addAll(slides.closing());
        return all;
    }

    private String value(final String name, final String otherwise) {
        return settings.getProperty(name, otherwise).strip();
    }
}
