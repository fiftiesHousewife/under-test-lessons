package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * A lesson's slides, from {@code <id>.slides.md}: intro slides come before the scenes, closing slides
 * after them. Each slide is a heading {@code ## intro: Title} or {@code ## closing: Title}, then {@code - } lines for
 * the points on screen (a point that is a URL is drawn as a link, and never spoken), an optional {@code Picture:}
 * line naming a picture in {@code lessons/_shared/slides/pictures} (or a {@code Diagram:} line naming a view of the
 * lesson's test map, {@code <id>.map}, drawn in its place), then a {@code Say:} line (continued on indented
 * lines) for the narration. A line {@code Include: <name>} brings in the slides from
 * {@code lessons/_shared/slides/<name>.md}, so slides every lesson shares are written once.
 */
public record Slides(List<Slide> intro, List<Slide> closing) {

    /** Keeps its own copies of the lists. */
    public Slides {
        intro = List.copyOf(intro);
        closing = List.copyOf(closing);
    }

    /** The slides in a file, or none if there is no file. Includes come from {@code shared/<name>.md}. */
    public static Slides read(final Path file, final Path shared) {
        if (!Files.isRegularFile(file)) {
            return new Slides(List.of(), List.of());
        }
        final List<Slide> intro = new ArrayList<>();
        final List<Slide> closing = new ArrayList<>();
        Builder current = null;
        for (final String line : withIncludes(lines(file), shared)) {
            if (line.startsWith("## ")) {
                add(current, intro, closing);
                current = Builder.from(line.substring(3).strip());
            } else if (current != null) {
                current.take(line);
            }
        }
        add(current, intro, closing);
        return new Slides(intro, closing);
    }

    /** The views of the lesson's test map its slides show, in order. */
    public List<String> diagramViews() {
        return Stream.concat(intro.stream(), closing.stream())
                .map(slide -> slide.heading().diagram().view()).filter(view -> !view.isEmpty()).toList();
    }

    /* The file's lines, with each {@code Include: <name>} line replaced by that shared file's lines. */
    static List<String> withIncludes(final List<String> lines, final Path shared) {
        final List<String> out = new ArrayList<>();
        for (final String line : lines) {
            if (line.startsWith("Include:")) {
                out.addAll(included(shared.resolve(line.substring("Include:".length()).strip() + ".md")));
            } else {
                out.add(line);
            }
        }
        return out;
    }

    private static List<String> included(final Path file) {
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException("no shared slides file " + file);
        }
        return lines(file);
    }

    private static void add(final Builder slide, final List<Slide> intro, final List<Slide> closing) {
        if (slide != null) {
            (slide.closing ? closing : intro).add(slide.build());
        }
    }

    /* Collects one slide's lines while reading. */
    private static final class Builder {
        private final boolean closing;
        private final String title;
        private final List<String> points = new ArrayList<>();
        private final StringBuilder narration = new StringBuilder();
        private String picture = "";
        private String diagram = "";
        private boolean saying;

        private Builder(final boolean closing, final String title) {
            this.closing = closing;
            this.title = title;
        }

        static Builder from(final String heading) {
            final int colon = heading.indexOf(':');
            final String kind = colon < 0 ? "" : heading.substring(0, colon).strip();
            if (!"intro".equals(kind) && !"closing".equals(kind)) {
                throw new IllegalArgumentException("slide heading must start with intro: or closing: - " + heading);
            }
            return new Builder("closing".equals(kind), heading.substring(colon + 1).strip());
        }

        void take(final String line) {
            if (line.startsWith("- ")) {
                points.add(RepoLinks.fill(line.substring(2).strip()));
                saying = false;
            } else if (!takesArt(line)) {
                takeSaying(line);
            }
        }

        private void takeSaying(final String line) {
            if (line.startsWith("Say:")) {
                narration.append(line.substring(4).strip());
                saying = true;
            } else if (saying && line.startsWith(" ") && !line.isBlank()) {
                narration.append(' ').append(line.strip());
            }
        }

        /* A Picture: or Diagram: line, taken if it is one. */
        private boolean takesArt(final String line) {
            if (line.startsWith("Picture:")) {
                picture = line.substring("Picture:".length()).strip();
            } else if (line.startsWith("Diagram:")) {
                diagram = line.substring("Diagram:".length()).strip();
            }
            return line.startsWith("Picture:") || line.startsWith("Diagram:");
        }

        Slide build() {
            if (narration.isEmpty()) {
                throw new IllegalArgumentException("slide \"" + title + "\" has no Say: line");
            }
            return new Slide(new Slide.Heading(title, picture, new Slide.Diagram(diagram, "")), points,
                    narration.toString());
        }
    }

    private static List<String> lines(final Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
