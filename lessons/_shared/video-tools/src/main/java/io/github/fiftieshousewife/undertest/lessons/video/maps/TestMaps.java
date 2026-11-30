package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * A lesson's test map, {@code media/<id>.map}: the system's parts, the calls between them, and for each test a lesson
 * contrasts, a view with a frame around what that test treats as its subject. Slides show a view with a line
 * {@code Diagram: <view name>}; the map is drawn as SVG, by hand in look, the same way every time.
 */
public final class TestMaps {

    private TestMaps() {
    }

    /** Reads a map file; a mistake in it is an {@link IllegalArgumentException} naming its line. */
    public static TestMap read(final Path file) {
        return MapReader.read(file);
    }

    /** A view drawn for a slide: a figure holding the map as SVG, with the view's caption under it. */
    public static String figure(final TestMap map, final String view) {
        final View chosen = map.view(view).orElseThrow(() -> new IllegalArgumentException(missing(map, view)));
        return "<figure class=\"map\">" + MapSvg.draw(map, chosen) + "<figcaption>"
                + MapSvg.escape(chosen.getCaption()) + "</figcaption></figure>";
    }

    /**
     * What is wrong with a lesson's map, given the views its slides name: a map file that can't be read, or a view it
     * doesn't have. With no views named and no map file, nothing is wrong.
     */
    public static List<String> problems(final Path file, final List<String> views) {
        if (!Files.isRegularFile(file)) {
            return views.isEmpty() ? List.of()
                    : List.of("a slide shows Diagram: " + views.getFirst() + ", but there is no map file " + file);
        }
        final List<String> problems = new ArrayList<>();
        try {
            final TestMap map = read(file);
            views.stream().filter(view -> map.view(view).isEmpty()).forEach(view -> problems.add(missing(map, view)));
        } catch (IllegalArgumentException e) {
            problems.add(e.getMessage());
        }
        return problems;
    }

    private static String missing(final TestMap map, final String view) {
        return "a slide shows Diagram: " + view + ", which the map doesn't have; its views are "
                + map.views().stream().map(View::getName).collect(Collectors.joining(", "));
    }
}
