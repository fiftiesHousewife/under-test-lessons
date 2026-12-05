package io.github.fiftieshousewife.undertest.techniques.differential;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import io.github.fiftieshousewife.undertest.techniques.differential.legacy.LegacyPostage;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/*
 * AFTER, FOR A WHOLE SERVICE: requests saved from the old service's traffic, replayed against two running builds, the
 * old one and the rewrite. Every quote gets a new id, so the old build answers twice first: whatever differs between
 * its two runs is noise, left out when the old answers are compared with the new.
 */
class SavedRequestsAgreeTest {

    @Test
    void rewriteAnswersEverySavedRequestAsTheOldBuildDoes() throws IOException, InterruptedException {
        final List<String> requests = Replay.savedRequests();
        final List<Map<String, String>> old = Replay.against(new LegacyPostage(), requests);
        final List<Map<String, String>> oldAgain = Replay.against(new LegacyPostage(), requests);
        final List<Map<String, String>> rewrite = Replay.against(Rewrites.current(), requests);

        final Set<String> noise = fieldsThatDiffer(old, oldAgain);
        assertAll(
                () -> assertThat(noise).as("fields that differ between two runs of the old build")
                        .containsExactly("quote"),
                () -> assertThat(realDifferences(old, rewrite, noise)).as("saved requests answered differently")
                        .isEmpty());
    }

    /* Every field whose value differs between two answers to the same request, in any of the requests. */
    private static Set<String> fieldsThatDiffer(final List<Map<String, String>> first,
            final List<Map<String, String>> second) {
        return IntStream.range(0, first.size()).boxed()
                .flatMap(index -> differingFields(first.get(index), second.get(index)).stream())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /* One line for each request whose answers differ in more than noise. */
    private static List<String> realDifferences(final List<Map<String, String>> old,
            final List<Map<String, String>> rewrite, final Set<String> noise) {
        return IntStream.range(0, old.size())
                .mapToObj(index -> realDifference(old.get(index), rewrite.get(index), noise))
                .filter(line -> !line.isEmpty())
                .toList();
    }

    /* The request, and the old and new value of each field that differs; empty when only noise differs. */
    private static String realDifference(final Map<String, String> was, final Map<String, String> now,
            final Set<String> noise) {
        final Set<String> fields = differingFields(was, now);
        fields.removeAll(noise);
        return fields.isEmpty() ? "" : String.format(Locale.ROOT, "%s: old %s, new %s",
                was.get(Replay.REQUEST), valuesOf(was, fields), valuesOf(now, fields));
    }

    private static Set<String> differingFields(final Map<String, String> one, final Map<String, String> other) {
        final Set<String> fields = new TreeSet<>(one.keySet());
        fields.addAll(other.keySet());
        fields.removeIf(field -> Objects.equals(one.get(field), other.get(field)));
        return fields;
    }

    private static String valuesOf(final Map<String, String> answer, final Set<String> fields) {
        return fields.stream().map(field -> field + " " + answer.get(field)).collect(Collectors.joining(", "));
    }
}
