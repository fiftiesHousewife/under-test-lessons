package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.StreamSupport;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/*
 * The review set's lines, each a phrase or a kind of punctuation heard in one sentence from the decks. A line keeps
 * its sentence while the decks still say it, and keeps its number when the set is built again, so saved answers stay
 * with their lines; a new line takes the next number.
 */
@Slf4j
final class ReviewSetLines {

    /* What names a line: its group and phrase, and, for punctuation, its sentence too. */
    private record Key(String group, String phrase, String sentence) {
    }

    private final List<JsonNode> old;
    private final List<DeckSentences.Said> said;
    private final Set<String> stillSaid = new HashSet<>();

    ReviewSetLines(final JsonNode old, final List<DeckSentences.Said> said) {
        this.old = StreamSupport.stream(old.spliterator(), false).toList();
        this.said = List.copyOf(said);
        said.forEach(hit -> stillSaid.add(hit.sentence()));
    }

    /* The lines, numbered and in their numbers' order. */
    List<ObjectNode> lines(final List<DeckSentences.Wanted> wanted) {
        final List<ObjectNode> lines = phraseLines(wanted);
        final Set<String> taken = new HashSet<>();
        lines.forEach(line -> taken.add(line.get("sentence").asString()));
        for (final String kind : PunctuationKinds.kinds()) {
            final List<DeckSentences.Said> had = old.stream().filter(line -> sameKind(line, kind)).map(this::saidIn)
                    .filter(hit -> stillSaid.contains(hit.sentence())).toList();
            for (final DeckSentences.Said hit : PunctuationKinds.sentences(kind, had,
                    new ReviewSet.Taken(said, taken))) {
                lines.add(line(new DeckSentences.Wanted(PunctuationKinds.GROUP, kind), hit));
                taken.add(hit.sentence());
            }
        }
        number(lines);
        lines.sort(Comparator.comparingInt(line -> line.get("id").asInt()));
        return lines;
    }

    private List<ObjectNode> phraseLines(final List<DeckSentences.Wanted> wanted) {
        final Map<DeckSentences.Wanted, JsonNode> kept = new HashMap<>();
        old.stream().filter(line -> stillSaid.contains(Json.string(line.get("sentence"))))
                .forEach(line -> kept.put(new DeckSentences.Wanted(Json.string(line.get("group")),
                        Json.string(line.get("phrase"))), line));
        final List<ObjectNode> lines = new ArrayList<>();
        for (final DeckSentences.Wanted phrase : wanted) {
            final JsonNode before = kept.get(phrase);
            final Optional<DeckSentences.Said> hit = before != null ? Optional.of(saidIn(before))
                    : DeckSentences.best(phrase.phrase(), said);
            hit.ifPresentOrElse(found -> lines.add(line(phrase, found)),
                    () -> log.info("not in the narration any more: {}", ReviewText.oneLine(phrase.phrase())));
        }
        return lines;
    }

    private void number(final List<ObjectNode> lines) {
        final Map<Key, Integer> numbers = new HashMap<>();
        old.forEach(line -> numbers.put(key(line), line.get("id").asInt()));
        int next = old.stream().mapToInt(line -> line.get("id").asInt()).max().orElse(0) + 1;
        for (final ObjectNode line : lines) {
            final Key key = key(line);
            if (!numbers.containsKey(key)) {
                numbers.put(key, next++);
            }
            line.put("id", numbers.get(key));
        }
    }

    private static boolean sameKind(final JsonNode line, final String kind) {
        return PunctuationKinds.GROUP.equals(Json.string(line.get("group"))) && kind.equals(
                Json.string(line.get("phrase")));
    }

    private DeckSentences.Said saidIn(final JsonNode line) {
        return new DeckSentences.Said(Json.string(line.get("lesson")), Json.string(line.get("sentence")));
    }

    private static Key key(final JsonNode line) {
        final String group = Json.string(line.get("group"));
        final String sentence = PunctuationKinds.GROUP.equals(group) ? Json.string(line.get("sentence")) : "";
        return new Key(group, Json.string(line.get("phrase")), sentence);
    }

    private static ObjectNode line(final DeckSentences.Wanted phrase, final DeckSentences.Said hit) {
        return Json.object().put("group", phrase.group()).put("phrase", phrase.phrase()).put("lesson", hit.lesson())
                .put("sentence", hit.sentence());
    }
}
