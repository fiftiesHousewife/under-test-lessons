package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/* The fixed parts of the published site, kept as files beside these classes: series.js and the pages' templates. */
final class Template {

    private Template() {
    }

    /* The file's text, with line feeds whatever the checkout did to its line endings. */
    static String read(final String name) {
        try (InputStream in = Template.class.getResourceAsStream(name)) {
            if (in == null) {
                throw new IllegalStateException("missing template: " + name);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
