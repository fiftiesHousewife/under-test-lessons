package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/*
 * A small ink set for the cast's tests: a magnifier and a coverage picture drawn with the same three why people, a
 * globe with five more people, and a plain picture with none; and a series of lessons to choose people for.
 */
final class InkSet {

    private InkSet() {
    }

    static Path write(final Path root) throws IOException {
        final Path ink = Files.createDirectories(root.resolve("ink"));
        for (final String picture : List.of("magnifier", "coverage", "globe", "plain")) {
            Files.writeString(ink.resolve(picture + ".svg"), "<svg/>");
        }
        drawings(ink.resolve("magnifier"), "why", 3);
        drawings(ink.resolve("coverage"), "why", 3);
        drawings(ink.resolve("globe"), "more", 5);
        return ink;
    }

    private static void drawings(final Path picture, final String kind, final int people) throws IOException {
        final Path folder = Files.createDirectories(picture);
        for (int i = 1; i <= people; i++) {
            Files.writeString(folder.resolve(kind + "-" + i + ".svg"), "<svg/>");
        }
    }

    /* The people the cast chooses for each lesson, the lessons in the order of their names. */
    static Map<String, List<String>> series(final Path ink, final Map<String, List<String>> lessons) {
        return Cast.choose(new LinkedHashMap<>(new TreeMap<>(lessons)), List.of(ink));
    }

    /* So many lessons, named lesson-a on, each with the same pictures. */
    static Map<String, List<String>> lessons(final int count, final String... pictures) {
        return IntStream.range(0, count).boxed()
                .collect(Collectors.toMap(i -> "lesson-" + (char) ('a' + i), _ -> List.of(pictures)));
    }

    /* The people a deck shows, from each picture/drawing. */
    static Set<String> people(final List<String> chosen) {
        return chosen.stream().map(name -> name.substring(name.indexOf('/') + 1)).collect(Collectors.toSet());
    }
}
