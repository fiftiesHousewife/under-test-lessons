package io.github.fiftieshousewife.undertest.lessons.video.publish;

import io.github.fiftieshousewife.undertest.lessons.video.pictures.SpeakingFigure;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/*
 * The picture on each stage's card on the index page: a different person from the slides' cast, with a speech bubble
 * saying the stage's question in a few words. The words are the stage's line in stage-bubbles.txt where it has one,
 * or else its question as written, wrapped into at most three short lines; a question longer than that gets no bubble.
 */
final class StagePictures {

    static final String PEOPLE = "people";
    private static final List<String> FIGURES = List.of("explaining-2", "why-3", "compare-3", "how-3", "example-2",
            "idea-4", "when-2", "history-4", "more-3", "idea-2");
    private static final String SPLIT = " | ";
    private static final int LINE = 12;
    private static final int LINES = 3;

    private StagePictures() {
    }

    /* Where the card of the stage with this number finds its picture. */
    static String path(final int number) {
        return PEOPLE + "/stage-" + number + ".svg";
    }

    /* Each stage's picture, by its path in the site; none for a stage whose person's figure is missing. */
    static Map<String, String> of(final Repo repo, final List<Group> stages) {
        final Map<String, String> shortened = shortened(repo.stageBubbles());
        final Map<String, String> pictures = new LinkedHashMap<>();
        for (int i = 0; i < stages.size(); i++) {
            final Path figure = repo.figures().resolve(FIGURES.get(i % FIGURES.size()) + ".svg");
            if (Files.isRegularFile(figure)) {
                pictures.put(path(i + 1), SpeakingFigure.of(Repo.text(figure), words(stages.get(i), shortened)));
            }
        }
        return pictures;
    }

    /* The bubble's words for a stage, a line feed between its lines. */
    static String words(final Group stage, final Map<String, String> shortened) {
        return shortened.getOrDefault(stage.title(), wrapped(Text.plain(IndexPage.question(stage))));
    }

    /* The words in lines of at most twelve characters where a word allows, or none if that takes over three lines. */
    static String wrapped(final String words) {
        final List<String> lines = new ArrayList<>();
        for (final String word : words.split(" ")) {
            final int last = lines.size() - 1;
            if (fits(lines, word)) {
                lines.set(last, lines.get(last) + " " + word);
            } else if (!word.isEmpty()) {
                lines.add(word);
            }
        }
        return lines.size() > LINES ? "" : String.join("\n", lines);
    }

    /* Whether the word fits on the last line, a space after what is there. */
    private static boolean fits(final List<String> lines, final String word) {
        return !lines.isEmpty() && lines.getLast().length() + 1 + word.length() <= LINE;
    }

    private static Map<String, String> shortened(final Path file) {
        if (!Files.isRegularFile(file)) {
            return Map.of();
        }
        return Repo.lines(file).stream().filter(line -> !line.startsWith("#") && line.contains(SPLIT))
                .collect(Collectors.toMap(line -> line.substring(0, line.indexOf(SPLIT)).strip(),
                        line -> line.substring(line.indexOf(SPLIT) + SPLIT.length()).strip().replace(" / ", "\n"),
                        (first, second) -> first));
    }
}
