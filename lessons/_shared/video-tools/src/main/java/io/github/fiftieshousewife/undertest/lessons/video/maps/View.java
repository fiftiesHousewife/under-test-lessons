package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Value;

/**
 * One way of drawing a map, for one test: its name (what a slide's {@code Diagram:} line gives), its caption, the
 * stand-ins it draws in place of real parts, the frame around what the test treats as its subject, and short notes
 * drawn under parts, by id.
 */
@Value
@Builder
public class View {

    String name;
    String caption;
    Frame frame;
    List<StandIn> standIns;
    Map<String, String> notes;

    /** The frame around a test's subject: the test's name, and the ids of the parts inside it. */
    public record Frame(String label, List<String> parts) {

        /** Keeps its own copy of the ids. */
        public Frame {
            parts = List.copyOf(parts);
        }
    }
}
