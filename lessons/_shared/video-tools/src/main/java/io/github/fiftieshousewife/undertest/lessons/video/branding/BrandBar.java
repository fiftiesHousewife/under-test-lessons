package io.github.fiftieshousewife.undertest.lessons.video.branding;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;

/**
 * The header and footer a branded deck shows on every slide: the logo and a line of text at the top, a line of text
 * at the bottom, styled by the shared {@code branding.css} and then the company's own stylesheet. The logo is written
 * into the deck as a data address, so the deck works on its own, opened from a file or published.
 */
public final class BrandBar {

    private static final Map<String, String> IMAGE_TYPES = Map.of("svg", "image/svg+xml", "png", "image/png",
            "jpg", "image/jpeg", "jpeg", "image/jpeg", "gif", "image/gif", "webp", "image/webp");

    private BrandBar() {
    }

    /** The header and footer, as HTML with every piece of text escaped; empty parts are left out. */
    public static String html(final Branding branding) {
        final String logo = branding.logo().map(BrandBar::logo).orElse("");
        final String header = branding.headerText().isEmpty() ? ""
                : "<span class=\"brand-text\">" + escape(branding.headerText()) + "</span>";
        final String top = logo.isEmpty() && header.isEmpty() ? ""
                : "<header class=\"brand-header\">" + logo + header + "</header>";
        final String bottom = branding.footerText().isEmpty() ? ""
                : "<footer class=\"brand-footer\">" + escape(branding.footerText()) + "</footer>";
        return top + bottom;
    }

    /** The slide's section with the header and footer inside its slide, so they scale and print with it. */
    public static String within(final String section, final String bar) {
        final int end = section.lastIndexOf("</main>");
        return end < 0 || bar.isEmpty() ? section : section.substring(0, end) + bar + section.substring(end);
    }

    /** The text with the characters HTML gives a meaning written as entities. */
    public static String escape(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private static String logo(final Path file) {
        final String name = String.valueOf(file.getFileName());
        final String type = IMAGE_TYPES.getOrDefault(name.substring(name.lastIndexOf('.') + 1)
                .toLowerCase(Locale.ROOT), "image/svg+xml");
        return "<img class=\"brand-logo\" alt=\"\" src=\"data:" + type + ";base64,"
                + Base64.getEncoder().encodeToString(bytes(file)) + "\">";
    }

    private static byte[] bytes(final Path file) {
        try {
            return Files.readAllBytes(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
