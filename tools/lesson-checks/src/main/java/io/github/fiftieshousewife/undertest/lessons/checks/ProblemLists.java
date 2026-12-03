package io.github.fiftieshousewife.undertest.lessons.checks;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

/*
 * Each lesson's problems list: the problems it solves, as a reader would say them, which the published site's search
 * matches (docs/decisions/0045). The schema holds its size, three to six sentences of up to 100 characters; here each
 * must be one sentence, with no full stop at its end, and no two lessons may give the same one. The schema also
 * requires the list, so a lesson without one fails as it is read.
 */
final class ProblemLists {

    private static final Pattern TWO_SENTENCES = Pattern.compile("[.?!]\\s");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private ProblemLists() {
    }

    static List<Problem> check(final Path root, final List<Lesson> lessons) {
        final YAMLMapper yaml = new YAMLMapper();
        final Map<String, String> givenBy = new HashMap<>();
        final List<Problem> problems = new ArrayList<>();
        for (final Lesson lesson : lessons) {
            final Path file = root.resolve("lessons/" + lesson.id() + "/lesson.yaml");
            final JsonNode list = yaml.readTree(Text.read(file)).path("problems");
            list.forEach(sentence -> problems.addAll(check(file, sentence.asString())));
            list.forEach(sentence -> {
                final String earlier = givenBy.putIfAbsent(key(sentence.asString()), lesson.id());
                if (earlier != null && !earlier.equals(lesson.id())) {
                    problems.add(new Problem(file, "\"" + sentence.asString() + "\" is already a problem of " + earlier
                            + ": say it once, in the lesson that helps most"));
                }
            });
        }
        return problems;
    }

    private static List<Problem> check(final Path file, final String sentence) {
        final List<Problem> problems = new ArrayList<>();
        if (TWO_SENTENCES.matcher(sentence).find()) {
            problems.add(new Problem(file, "\"" + sentence + "\" is more than one sentence: give each its own line"));
        }
        if (sentence.endsWith(".")) {
            problems.add(new Problem(file, "\"" + sentence + "\" ends with a full stop: leave it off, as a reader"
                    + " typing a search would"));
        }
        return problems;
    }

    /* The sentence as it is compared: lower case, with spaces between words only. */
    private static String key(final String sentence) {
        return SPACES.matcher(sentence.strip().toLowerCase(Locale.ROOT)).replaceAll(" ");
    }
}
