package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Which person each picture of each lesson's deck shows. A picture may come in several drawings, one for each person
 * who can stand for its kind of slide: the folder named after the picture, beside it, holds them
 * ({@code ink/magnifier.svg}, and {@code ink/magnifier/why-1.svg} to {@code why-5.svg}). Pictures whose folders hold
 * the same drawings share their people.
 *
 * <p>The people are handed out in turn along the series: each lesson starts with the person after the last one the
 * lesson before it showed, so neighbouring lessons share nobody unless together they need more people of a kind than
 * there are. Within one deck the people are shown in turn too, so nobody twice while there is anyone else. No two
 * lessons show the same set of people: where an earlier lesson already showed a lesson's set, one group of its people
 * starts further on, and a series where that can't be done is refused. A picture with no drawings is shown as it is.
 */
public final class Cast {

    private static final String SVG = ".svg";

    private final List<Path> folders;
    private final Map<String, List<String>> found = new HashMap<>();
    private final Map<String, Integer> next = new HashMap<>();
    private final Map<String, Integer> sizes = new HashMap<>();
    private final Set<Set<String>> shown = new HashSet<>();

    private Cast(final List<Path> folders) {
        this.folders = folders;
    }

    /**
     * The picture each slide of each lesson's deck shows, in the slides' order.
     *
     * @param series each lesson's slides' picture names, empty for none, lesson by lesson in the series' order
     * @param folders where pictures come from, the first folder with a picture winning
     * @return each lesson's names as given, or as {@code name/drawing} where the picture has drawings
     * @throws IllegalStateException if a lesson can only show a set of people an earlier lesson shows
     */
    public static Map<String, List<String>> choose(final SequencedMap<String, List<String>> series,
            final List<Path> folders) {
        final Cast cast = new Cast(folders);
        final Map<String, List<String>> chosen = new LinkedHashMap<>();
        series.forEach((lesson, pictures) -> chosen.put(lesson, cast.deck(lesson, pictures)));
        return chosen;
    }

    /* The people who can stand for a kind of slide: the figures named <kind>-<number>.svg, in number order. */
    static List<Path> people(final Path figures, final String kind) {
        final Pattern person = Pattern.compile(Pattern.quote(kind) + "-\\d+");
        return svgs(figures).filter(file -> person.matcher(name(file)).matches()).toList();
    }

    /*
     * The lesson's deck: each group of people from where the last lesson left it; if an earlier lesson shows that set,
     * one group starts further on, trying each group in the deck's order, and each start in turn.
     */
    private List<String> deck(final String lesson, final List<String> pictures) {
        final List<Turns> tries = new ArrayList<>(List.of(new Turns("", 0)));
        pictures.stream().map(this::drawings).filter(people -> !people.isEmpty()).distinct()
                .forEach(people -> IntStream.range(1, people.size())
                        .forEach(shift -> tries.add(new Turns(String.join(" ", people), shift))));
        for (final Turns turns : tries) {
            final List<String> chosen = pictures.stream().map(picture -> person(picture, turns)).toList();
            final Set<String> people = people(chosen);
            if (people.isEmpty() || shown.add(people)) {
                turns.counts().forEach((group, count) -> next.put(group,
                        (start(group, turns) + count) % sizes.get(group)));
                return chosen;
            }
        }
        throw new IllegalStateException("The lesson " + lesson + " can only show people another lesson shows: "
                + "give its slides another picture, or a kind of picture more people");
    }

    /* The drawing of the picture this try shows, or the picture as it is when it has none. */
    private String person(final String picture, final Turns turns) {
        final List<String> people = drawings(picture);
        if (people.isEmpty()) {
            return picture;
        }
        final String group = String.join(" ", people);
        final int turn = turns.counts().merge(group, 1, Integer::sum) - 1;
        sizes.put(group, people.size());
        return picture + "/" + people.get((start(group, turns) + turn) % people.size());
    }

    /* Where a group starts in this try: where the last lesson left it, further on if this try moves that group. */
    private int start(final String group, final Turns turns) {
        return next.getOrDefault(group, 0) + (group.equals(turns.moved()) ? turns.shift() : 0);
    }

    /* The people a deck shows: each drawing's name, from picture/drawing. */
    private static Set<String> people(final List<String> chosen) {
        return chosen.stream().filter(name -> name.contains("/")).map(name -> name.substring(name.indexOf('/') + 1))
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /* The picture's drawings in the first folder that has the picture, by name; none if that folder has none. */
    private List<String> drawings(final String picture) {
        return picture.isEmpty() ? List.of() : found.computeIfAbsent(picture, this::find);
    }

    private List<String> find(final String picture) {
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

    /* One try at a deck: the group it moves on, how far, and how many of each group the deck has shown. */
    private record Turns(String moved, int shift, Map<String, Integer> counts) {

        Turns(final String moved, final int shift) {
            this(moved, shift, new HashMap<>());
        }
    }
}
