package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.List;

/**
 * One slide: its heading (title, and the picture or diagram beside the points), the points shown, and the narration
 * spoken.
 */
public record Slide(Heading heading, List<String> points, String narration) {

    /** A slide's title, the name of its picture (empty for none), and the test map view it shows instead, if any. */
    public record Heading(String title, String picture, Diagram diagram) {

        /** A heading with no diagram. */
        public Heading(final String title, final String picture) {
            this(title, picture, Diagram.NONE);
        }
    }

    /**
     * A view of the lesson's test map, shown in place of a picture: its name, from a {@code Diagram:} line, and its
     * drawing (HTML), empty until the deck builder draws it from the map. {@code NONE} is no diagram.
     */
    public record Diagram(String view, String drawing) {

        public static final Diagram NONE = new Diagram("", "");
    }

    /** Keeps its own copy of the points. */
    public Slide {
        points = List.copyOf(points);
    }

    public String title() {
        return heading.title();
    }

    /* The same slide, showing the picture named. */
    Slide pictured(final String picture) {
        return new Slide(new Heading(heading.title(), picture, heading.diagram()), points, narration);
    }

    /* The same slide, its diagram drawn as given. */
    Slide drawn(final String drawing) {
        return new Slide(new Heading(heading.title(), heading.picture(),
                new Diagram(heading.diagram().view(), drawing)), points, narration);
    }
}
