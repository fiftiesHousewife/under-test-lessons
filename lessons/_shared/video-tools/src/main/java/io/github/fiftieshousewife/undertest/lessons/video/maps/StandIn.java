package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.List;

/**
 * A stand-in a view draws in place of real parts, such as WireMock in place of the warehouse, and the ids it replaces.
 */
public record StandIn(Part part, List<String> replaces) {

    /** Keeps its own copy of the ids. */
    public StandIn {
        replaces = List.copyOf(replaces);
    }
}
