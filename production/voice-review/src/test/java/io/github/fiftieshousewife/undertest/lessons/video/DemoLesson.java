package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/* A made-up lesson in a folder laid out as the repository is, and a stand-in for the voice. */
final class DemoLesson {

    static final String SLIDES_TEXT = """
            # Demo

            ## intro: Our example
            - A shop
            Say: Our example is a small shop. It sells
              kettles. [pause 400ms] Each order has a safety net.

            ## closing: Find out more
            Say: To find out more, read the guide.
            """;
    static final String SCENES_TEXT = """
            # Narration: demo

            1. Here is the code under test, today's loan. A loan is requested, then approved, then repaid.
            """;
    static final String LIST = "# The list\nPIT = pit\n";

    static final Phonemizer FAKE =
            // The voice's phonemizer, stood in for: each word stressed on its first letter, in lower case.
            words -> Arrays.stream(ReviewText.words(words))
                    .map(word -> "ˈ" + word.toLowerCase(Locale.ROOT)).collect(Collectors.joining(" "));
    static final Speaker SILENCE =
            // The voice, stood in for: a short silence for any text.
            (text, sounds, wav) -> new WavFile(24_000, 1, new byte[480]).write(wav);

    private DemoLesson() {
    }

    /* Writes the demo lesson and the pronunciation list under the root; returns its files. */
    static ReviewFiles in(final Path root) throws IOException {
        final Path media = Files.createDirectories(root.resolve("lessons/demo/media"));
        Files.writeString(media.resolve("demo.slides.md"), SLIDES_TEXT);
        Files.writeString(media.resolve("demo.narration.md"), SCENES_TEXT);
        Files.createDirectories(root.resolve("lessons/_shared"));
        Files.writeString(root.resolve("lessons/_shared/pronunciations.txt"), LIST);
        final ReviewFiles files = new ReviewFiles(root);
        Files.createDirectories(files.review());
        return files;
    }

    static Path slides(final Path root) {
        return root.resolve("lessons/demo/media/demo.slides.md");
    }

    static Path scenes(final Path root) {
        return root.resolve("lessons/demo/media/demo.narration.md");
    }
}
