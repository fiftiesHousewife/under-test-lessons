package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/*
 * Draws a lesson's slides as images: each slide's HTML page, styled by the shared stylesheet and then any user
 * stylesheet (the system property {@code video.slideCss}), screenshotted by the browser into the voice folder. A
 * lesson whose slides show test maps gets their stylesheet, {@code maps.css}, after the shared one.
 */
final class SlideDrawing {

    private SlideDrawing() {
    }

    /* Draws one slide as {@code <name>.png} in the lesson's voice folder, and returns the image. */
    static Path draw(final Media media, final String name, final Slide slide) {
        final Path folder = media.file(".voice");
        try {
            Files.createDirectories(folder);
            final Path page = folder.resolve(name + ".html");
            final List<Path> pictures = media.pictureFolders();
            Files.writeString(page, SlideHtml.page(slide, stylesheets(media), pictures));
            final Path png = folder.resolve(name + ".png");
            Browser.screenshot(page, png);
            return png;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* Draws every intro and closing slide of a lesson as a picture, for a quick look. */
    static List<Path> drawAll(final Media media) {
        final Slides slides = media.drawnSlides();
        final List<Path> images = new ArrayList<>();
        for (int i = 0; i < slides.intro().size(); i++) {
            images.add(draw(media, "intro-" + (i + 1), slides.intro().get(i)));
        }
        for (int i = 0; i < slides.closing().size(); i++) {
            images.add(draw(media, "closing-" + (i + 1), slides.closing().get(i)));
        }
        return images;
    }

    static List<Path> stylesheets(final Media media) {
        final List<Path> sheets = new ArrayList<>(List.of(media.sharedSlides().resolve("slides.css")));
        if (!media.slides().diagramViews().isEmpty()) {
            sheets.add(media.sharedSlides().resolve("maps.css"));
        }
        final String user = CompanyDeck.userStylesheet();
        if (!user.isEmpty()) {
            sheets.add(Path.of(user));
        }
        return sheets;
    }
}
