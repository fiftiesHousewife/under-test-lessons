package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * Reads a map file, line by line: the title, the parts and arrows, then each view with its caption, stand-ins, frame
 * and notes. A mistake names its line. {@link MapRules} then checks that every id a line names exists.
 */
final class MapReader {

    private static final Set<String> VIEW_LINES = Set.of("caption", "frame", "stand-in", "note");

    private final List<Part> parts = new ArrayList<>();
    private final List<Arrow> arrows = new ArrayList<>();
    private final List<View> views = new ArrayList<>();
    private String title = "";
    private final List<StandIn> standIns = new ArrayList<>();
    private final Map<String, String> notes = new LinkedHashMap<>();
    private View.ViewBuilder view;

    private MapReader() {
    }

    static TestMap read(final Path file) {
        try {
            return read(Files.readAllLines(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static TestMap read(final List<String> lines) {
        final MapReader reader = new MapReader();
        for (int i = 0; i < lines.size(); i++) {
            reader.take(lines.get(i), i + 1);
        }
        return MapRules.checked(reader.finish());
    }

    private void take(final String line, final int number) {
        if (line.isBlank() || line.strip().startsWith("#")) {
            return;
        }
        try {
            take(line, Words.of(line));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("line " + number + ": " + e.getMessage(), e);
        }
    }

    private void take(final String line, final List<String> words) {
        final String first = words.getFirst();
        if (VIEW_LINES.contains(first)) {
            viewLine(first, line, words);
        } else if ("view".equals(first)) {
            startView(Words.rest(line));
        } else {
            systemLine(first, line, words);
        }
    }

    private void systemLine(final String first, final String line, final List<String> words) {
        if (view != null) {
            throw new IllegalArgumentException("\"" + first + "\" belongs before the first view");
        }
        if ("map".equals(first)) {
            title = Words.rest(line);
        } else if ("arrow".equals(first)) {
            arrows.add(Words.arrow(words));
        } else {
            parts.add(part(Kind.named(first), words));
        }
    }

    private void viewLine(final String first, final String line, final List<String> words) {
        if (view == null) {
            throw new IllegalArgumentException("\"" + first + "\" belongs inside a view");
        }
        if ("caption".equals(first)) {
            view.caption(Words.rest(line));
        } else {
            viewPart(first, words);
        }
    }

    private void viewPart(final String first, final List<String> words) {
        switch (first) {
            case "frame" -> view.frame(new View.Frame(Words.at(words, 1), words.subList(2, words.size())));
            case "note" -> notes.put(Words.at(words, 1), Words.at(words, 2));
            default -> standIns.add(standIn(words));
        }
    }

    private void startView(final String name) {
        if (name.isEmpty()) {
            throw new IllegalArgumentException("a view needs a name");
        }
        finishView();
        view = View.builder().name(name).caption("");
    }

    private StandIn standIn(final List<String> words) {
        final List<String> replaces = Words.after(words, "for");
        final List<String> label = words.subList(0, words.indexOf("for"));
        final Kind kind = replaced(replaces.getFirst()).kind();
        return new StandIn(new Part(Words.at(label, 1), kind, label(label)), replaces);
    }

    private Part replaced(final String id) {
        return parts.stream().filter(part -> part.id().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no part \"" + id + "\" to stand in for"));
    }

    private static Part part(final Kind kind, final List<String> words) {
        return new Part(Words.at(words, 1), kind, label(words));
    }

    private static Part.Label label(final List<String> words) {
        return new Part.Label(Words.at(words, 2), words.size() > 3 ? words.get(3) : "");
    }

    private void finishView() {
        if (view != null) {
            views.add(view.standIns(List.copyOf(standIns))
                    .notes(Collections.unmodifiableMap(new LinkedHashMap<>(notes))).build());
            standIns.clear();
            notes.clear();
        }
    }

    private TestMap finish() {
        finishView();
        return new TestMap(title, new TestMap.Wiring(parts, arrows), views);
    }
}
