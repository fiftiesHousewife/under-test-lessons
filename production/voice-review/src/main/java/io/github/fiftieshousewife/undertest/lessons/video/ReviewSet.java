package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Builds the voice review set: build/voice-review/items.json and a clip for each line, from review-set.txt and the
 * decks' narration (production/voice-review/README.md). Each phrase or word in the list is heard in one real sentence
 * from the decks; kinds of punctuation and numbers are found by pattern, two sentences each. Only lines with no clip
 * yet, or whose sentence changed, are voiced, with the pronunciation list applied as the decks apply it.
 */
@Slf4j
public final class ReviewSet {

    /* The sentences the decks say, and those a line already has. */
    record Taken(List<DeckSentences.Said> said, Set<String> sentences) {
    }

    private ReviewSet() {
    }

    /** Builds the set: {@code ReviewSet <repository root>}. */
    public static void main(final String[] args) {
        final ReviewFiles files = new ReviewFiles(Path.of(args[0]).toAbsolutePath());
        build(files, listing -> ExternalCommand.run(List.of(files.voicePython().toString(),
                files.speakScript().toString(), "--list", listing.toString()), files.root()));
    }

    /* Builds the set; {@code voiceList} voices a list of text files and WAV files, one pair a line. */
    static void build(final ReviewFiles files, final Consumer<Path> voiceList) {
        try {
            Files.createDirectories(files.review());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        final JsonNode old = Json.read(files.items(), Json.array());
        final List<ObjectNode> lines = new ReviewSetLines(old, DeckSentences.said(files.root()))
                .lines(DeckSentences.wanted(files.reviewSet()));
        dropChangedClips(files, old, lines);
        final ArrayNode all = Json.array();
        lines.forEach(all::add);
        Json.write(files.items(), all);
        voiceMissing(files, lines, voiceList);
        log.info("{} lines in build/voice-review/items.json", lines.size());
    }

    /* A line whose sentence changed is voiced again. */
    private static void dropChangedClips(final ReviewFiles files, final JsonNode old, final List<ObjectNode> lines) {
        final Map<Integer, String> sentenceOf = new HashMap<>();
        old.forEach(line -> sentenceOf.put(line.get("id").asInt(), Json.string(line.get("sentence"))));
        for (final ObjectNode line : lines) {
            final String sentence = line.get("sentence").asString();
            if (!sentence.equals(sentenceOf.getOrDefault(line.get("id").asInt(), sentence))) {
                ReviewText.delete(clip(files, line, ".wav"));
                ReviewText.delete(clip(files, line, ".txt"));
            }
        }
    }

    private static void voiceMissing(final ReviewFiles files, final List<ObjectNode> lines,
            final Consumer<Path> voiceList) {
        final List<String> todo = new ArrayList<>();
        for (final ObjectNode line : lines) {
            final Path wav = clip(files, line, ".wav");
            if (!Files.exists(wav)) {
                final Path text = clip(files, line, ".txt");
                ReviewText.write(text, PronunciationList.apply(line.get("sentence").asString(), files.list()));
                todo.add(text + "\t" + wav);
            }
        }
        if (!todo.isEmpty()) {
            final Path listing = files.review().resolve("to-voice.txt");
            ReviewText.write(listing, String.join("\n", todo) + "\n");
            voiceList.accept(listing);
            log.info("{} clips voiced", todo.size());
        }
    }

    private static Path clip(final ReviewFiles files, final JsonNode line, final String ending) {
        return files.review().resolve(String.format(Locale.ROOT, "%03d", line.get("id").asInt()) + ending);
    }
}
