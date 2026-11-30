package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.List;
import java.util.Optional;

/** A lesson's test map: its title, the system's parts and the calls between them, and its views, one per test. */
public record TestMap(String title, Wiring wiring, List<View> views) {

    /** Keeps its own copy of the views. */
    public TestMap {
        views = List.copyOf(views);
    }

    /** The view of that name, if the map has one. */
    public Optional<View> view(final String name) {
        return views.stream().filter(view -> view.getName().equals(name)).findFirst();
    }

    /** The system's parts, in the order the map file declares them, and the calls between them. */
    public record Wiring(List<Part> parts, List<Arrow> arrows) {

        /** Keeps its own copies of the lists. */
        public Wiring {
            parts = List.copyOf(parts);
            arrows = List.copyOf(arrows);
        }

        /** The part with that id, if there is one. */
        public Optional<Part> part(final String id) {
            return parts.stream().filter(part -> part.id().equals(id)).findFirst();
        }
    }
}
