package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.zip.CRC32;

/**
 * Which person each picture of a lesson's deck shows. A picture may come in several drawings, one for each person who
 * can stand for its kind of slide: the folder named after the picture, beside it, holds them
 * ({@code ink/magnifier.svg}, and {@code ink/magnifier/why-1.svg} to {@code why-5.svg}). A deck shows one drawing of
 * each, chosen from a hash of the lesson's id, so the same lesson always shows the same people and other lessons show
 * others. Within one deck no person is shown twice while there is anyone else to show, and nobody more often than the
 * rest. A picture with no drawings is shown as it is.
 */
public final class Cast {

    private static final String SVG = ".svg";

    private Cast() {
    }

    /**
     * The picture each slide of a lesson's deck shows, in the slides' order.
     *
     * @param lesson the lesson's id
     * @param pictures each slide's picture name, empty for none
     * @param folders where pictures come from, the first folder with a picture winning
     * @return each name as given, or as {@code name/drawing} where the picture has drawings
     */
    public static List<String> choose(final String lesson, final List<String> pictures, final List<Path> folders) {
        final Map<String, Integer> shown = new HashMap<>();
        final List<String> chosen = new ArrayList<>();
        for (final String picture : pictures) {
            final List<String> drawings = picture.isEmpty() ? List.of() : drawings(folders, picture);
            chosen.add(drawings.isEmpty() ? picture : picture + "/" + pick(lesson, drawings, shown));
        }
        return chosen;
    }

    /* The people who can stand for a kind of slide: the figures named <kind>-<number>.svg, in number order. */
    static List<Path> people(final Path figures, final String kind) {
        return svgs(figures).filter(file -> name(file).matches(kind + "-\\d+")).toList();
    }

    /* The drawing the lesson shows: from its hash on, the first of those the deck has shown least. */
    private static String pick(final String lesson, final List<String> drawings, final Map<String, Integer> shown) {
        final int start = (int) (hash(lesson + "\n" + String.join(" ", drawings)) % drawings.size());
        final String person = IntStream.range(0, drawings.size())
                .mapToObj(i -> drawings.get((start + i) % drawings.size()))
                .min(Comparator.comparingInt(name -> shown.getOrDefault(name, 0))).orElseThrow();
        shown.merge(person, 1, Integer::sum);
        return person;
    }

    /* The picture's drawings in the first folder that has the picture, by name; none if that folder has none. */
    private static List<String> drawings(final List<Path> folders, final String picture) {
        final Optional<Path> folder = folders.stream().filter(it -> Files.isRegularFile(it.resolve(picture + SVG)))
                .findFirst().map(it -> it.resolve(picture));
        return folder.filter(Files::isDirectory).map(it -> svgs(it).map(Cast::name).toList()).orElse(List.of());
    }

    /* The SVG files in a folder, shorter names first, so that why-2 comes before why-10. */
    private static Stream<Path> svgs(final Path folder) {
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.toString().endsWith(SVG))
                    .sorted(Comparator.comparing((Path file) -> name(file).length()).thenComparing(Cast::name))
                    .toList().stream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String name(final Path file) {
        final String name = String.valueOf(file.getFileName());
        return name.substring(0, name.length() - SVG.length());
    }

    private static long hash(final String text) {
        final CRC32 crc = new CRC32();
        crc.update(text.getBytes(StandardCharsets.UTF_8));
        return crc.getValue();
    }
}
