package io.github.fiftieshousewife.undertest.lessons.video;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import tools.jackson.databind.JsonNode;

/*
 * The rules a sentence's changed stress and joins need, from the page's state of each token. A run of words between
 * punctuation and pauses is cut down to the changed words, with the word before each join; a stress on a small word
 * ("can", "is") covers the whole run, so the rule belongs to this sentence alone; one word takes a neighbour, so a rule
 * is always a phrase. A word's own pronunciation (its stress moved) is a word rule, made elsewhere.
 */
final class StressRules {

    /* A rule for the list: the words as written, and their sounds between slashes. */
    record Rule(String written, String sounds) {
    }

    private StressRules() {
    }

    static List<Rule> of(final List<Token> found, final JsonNode state) {
        if (state.size() != found.size()) {
            return List.of();
        }
        final List<List<Integer>> runs = runs(found, state);
        final Set<Integer> changed = changed(found, state, runs);
        final List<Rule> rules = new ArrayList<>();
        for (final List<Integer> run : runs) {
            final List<Integer> hit = run.stream().filter(changed::contains).toList();
            if (!hit.isEmpty()) {
                span(found, run, hit).ifPresent(span -> rules.add(rule(found, state, span)));
            }
        }
        return rules;
    }

    /* The runs of words, split at punctuation and at a pause or dropped punctuation the page asks for. */
    private static List<List<Integer>> runs(final List<Token> found, final JsonNode state) {
        final List<List<Integer>> runs = new ArrayList<>(List.of(new ArrayList<>()));
        for (int i = 0; i < found.size(); i++) {
            final JsonNode asked = state.get(i);
            if (!found.get(i).isWord()) {
                runs.add(new ArrayList<>());
                continue;
            }
            if (Json.truthy(asked) && breaksTheRun(asked)) {
                runs.add(new ArrayList<>());
            }
            runs.getLast().add(i);
        }
        return runs;
    }

    private static boolean breaksTheRun(final JsonNode asked) {
        return Json.truthy(asked.get("pausePrev")) || Json.truthy(asked.get("longPause"))
                || Json.truthy(asked.get("dropPunct"));
    }

    /* The words whose stress changed, and each newly joined word with the word before it in its run. */
    private static Set<Integer> changed(final List<Token> found, final JsonNode state, final List<List<Integer>> runs) {
        final Set<Integer> changed = new HashSet<>();
        for (final List<Integer> run : runs) {
            for (int p = 1; p <= run.size(); p++) {
                changed.addAll(changedAt(found, state, run.subList(0, p)));
            }
        }
        return changed;
    }

    /* The changed words at the end of a run so far: its last word, and the word before it when it is newly joined. */
    private static List<Integer> changedAt(final List<Token> found, final JsonNode state, final List<Integer> upTo) {
        final int i = upTo.getLast();
        final JsonNode asked = state.get(i);
        if (!Json.truthy(asked)) {
            return List.of();
        }
        final List<Integer> changed = new ArrayList<>();
        if (!stress(asked).equals(Syllables.of(found.get(i).sounds()).stress())) {
            changed.add(i);
        }
        if (Json.truthy(asked.get("joinPrev")) && !found.get(i).joinPrev()) {
            changed.add(i);
            changed.addAll(wordBefore(upTo));
        }
        return changed;
    }

    private static List<Integer> wordBefore(final List<Integer> upTo) {
        return upTo.size() > 1 ? List.of(upTo.get(upTo.size() - 2)) : List.of();
    }

    /* The changed stretch of the run: all of it for a small word, else the changed words, at least two of them. */
    private static Optional<List<Integer>> span(final List<Token> found, final List<Integer> run,
            final List<Integer> hit) {
        if (hit.stream().anyMatch(i -> SmallWords.contains(found.get(i).word()))) {
            return Optional.of(run);
        }
        final int a = run.indexOf(hit.getFirst());
        final int b = run.indexOf(hit.getLast());
        if (a != b) {
            return Optional.of(run.subList(a, b + 1));
        }
        if (b + 1 < run.size()) {
            return Optional.of(run.subList(a, b + 2));
        }
        return a > 0 ? Optional.of(run.subList(a - 1, b + 1)) : Optional.empty();
    }

    private static Rule rule(final List<Token> found, final JsonNode state, final List<Integer> span) {
        final StringBuilder sounds = new StringBuilder();
        for (int j = 0; j < span.size(); j++) {
            final int i = span.get(j);
            final boolean joined = Json.truthy(state.get(i).get("joinPrev"));
            sounds.append(j > 0 && !joined ? " " : "").append(Syllables.stressed(found.get(i).sounds(),
                    stress(state.get(i))));
        }
        final String written = span.stream().map(i -> found.get(i).word()).collect(Collectors.joining(" "));
        return new Rule(written, "/" + sounds + "/");
    }

    private static List<String> stress(final JsonNode asked) {
        return StreamSupport.stream(asked.get("st").spliterator(), false).map(JsonNode::asString).toList();
    }
}
