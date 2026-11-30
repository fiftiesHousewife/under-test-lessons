package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

/**
 * Builds the black-and-white picture set: each slide's picture is a hand-drawn figure, chosen by the kind of slide,
 * with a speech bubble of a few words saying what the slide is about. Entry point: {@code ComposePictures <root>}.
 *
 * <p>Reads the figures in {@code lessons/_shared/slides/figures/} and the picture names in
 * {@code lessons/_shared/slides/pictures/} (the colour set), and writes one picture of each name to
 * {@code pictures/ink/}. (Objects as small badges beside the figures were tried; at that size they read as smudges,
 * so figures stand alone.)
 */
@Slf4j
public final class ComposePictures {

    private static final String SLIDES = "lessons/_shared/slides";
    private static final String INK = SLIDES + "/pictures/ink";
    private static final String SVG = ".svg";

    private ComposePictures() {
    }

    /**
     * Writes the picture set.
     *
     * @param args the repository root
     * @throws IOException if a figure can't be read or a picture written
     */
    public static void main(final String... args) throws IOException {
        if (args.length == 0) {
            throw new IllegalArgumentException("usage: ComposePictures <root>");
        }
        final int written = write(Path.of(args[0]));
        log.info("{} pictures written to {}", written, INK);
    }

    /* Writes a picture for every name in the colour set, and says how many. */
    static int write(final Path root) throws IOException {
        final Path slides = root.resolve(SLIDES);
        final Path out = Files.createDirectories(root.resolve(INK));
        final List<String> names = names(slides.resolve("pictures"));
        for (final String name : names) {
            final String figure = read(slides.resolve("figures").resolve(Roles.figure(name) + SVG));
            Files.writeString(out.resolve(name + SVG), Picture.compose(figure, Roles.words(name)),
                    StandardCharsets.UTF_8);
        }
        return names.size();
    }

    /* The colour set's picture names, in order, without the shared definitions. */
    private static List<String> names(final Path pictures) throws IOException {
        try (Stream<Path> files = Files.list(pictures)) {
            return files.map(file -> pictures.relativize(file).toString())
                    .filter(file -> file.endsWith(SVG) && !"defs.svg".equals(file))
                    .map(file -> file.substring(0, file.length() - SVG.length())).sorted().toList();
        }
    }

    /* A figure's text, its line breaks all line feeds. */
    private static String read(final Path figure) throws IOException {
        return Files.readString(figure, StandardCharsets.UTF_8).replace("\r\n", "\n").replace('\r', '\n');
    }
}
