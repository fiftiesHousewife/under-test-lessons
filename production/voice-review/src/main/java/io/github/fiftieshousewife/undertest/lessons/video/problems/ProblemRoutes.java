package io.github.fiftieshousewife.undertest.lessons.video.problems;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/*
 * The routes a deck in review mode posts to: a problem found on a slide, a lesson's open and fixed problems, and a
 * fixed problem accepted or found again. Each change reads review/problems.md and writes it back whole, one at a time.
 */
public final class ProblemRoutes {

    private static final Pattern LESSON_NAME = Pattern.compile("[a-z0-9-]+");
    private static final Pattern SPACES = Pattern.compile("\\s+");
    private static final JsonNodeFactory NODES = JsonNodeFactory.instance;

    private final Path file;
    private final ReentrantLock writing = new ReentrantLock();

    public ProblemRoutes(final Path file) {
        this.file = file;
    }

    /* Each route's path, after the server's own, and what it answers. */
    public Map<String, Function<ObjectNode, JsonNode>> routes() {
        return Map.of("/problem", this::add, "/problems", this::list, "/problem/accept", this::accept,
                "/problem/again", this::again);
    }

    private JsonNode add(final ObjectNode body) {
        final Problem problem = problem(body);
        change(problems -> problems.opened(problem));
        return list(body);
    }

    private JsonNode list(final ObjectNode body) {
        final String lesson = lesson(body);
        final Problems problems = read();
        final ArrayNode open = NODES.arrayNode();
        final ArrayNode toCheck = NODES.arrayNode();
        problems.open().stream().filter(problem -> problem.place().lesson().equals(lesson))
                .forEach(problem -> open.add(json(problem)));
        problems.toCheck().stream().filter(fixed -> fixed.problem().place().lesson().equals(lesson))
                .forEach(fixed -> toCheck.add(json(fixed.problem()).put("fix", fixed.fix())));
        final ObjectNode answer = NODES.objectNode();
        answer.set("open", open);
        answer.set("toCheck", toCheck);
        return answer;
    }

    private JsonNode accept(final ObjectNode body) {
        final Problem problem = problem(body);
        change(problems -> {
            problems.waiting(problem);
            return problems.checked(problem);
        });
        return list(body);
    }

    /* The fix didn't do it: the problem opens again with the new note, keeping the old note and the fix tried. */
    private JsonNode again(final ObjectNode body) {
        final Problem problem = problem(body);
        final String note = words(body.get("again"));
        change(problems -> {
            final Fixed fixed = problems.waiting(problem);
            final String earlier = (note.isEmpty() ? "Still wrong." : note) + " (Before: "
                    + (problem.note().isEmpty() ? "no note" : problem.note()) + " Fix tried: " + fixed.fix() + ")";
            return problems.checked(problem).opened(new Problem(problem.place(), problem.said(), earlier));
        });
        return list(body);
    }

    private void change(final UnaryOperator<Problems> how) {
        writing.lock();
        try {
            final String text = ProblemsFile.text(how.apply(read()));
            final Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            Files.writeString(file, text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            writing.unlock();
        }
    }

    private Problems read() {
        try {
            return Files.exists(file) ? ProblemsFile.read(Files.readString(file)) : Problems.none();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Problem problem(final ObjectNode body) {
        final JsonNode slide = body.get("slide");
        if (slide == null || !slide.canConvertToInt() || slide.asInt() < 1) {
            throw new IllegalArgumentException("A problem needs its slide's number, counted from 1.");
        }
        final Place place = new Place(lesson(body), slide.asInt(), words(body.get("title")));
        return new Problem(place, words(body.get("said")), words(body.get("note")));
    }

    private static String lesson(final ObjectNode body) {
        final String lesson = words(body.get("lesson"));
        if (!LESSON_NAME.matcher(lesson).matches()) {
            throw new IllegalArgumentException("Not a lesson's name: " + lesson);
        }
        return lesson;
    }

    // One line of plain words: the file keeps each field on a line of its own.
    private static String words(final JsonNode value) {
        return value == null || !value.isString() ? "" : SPACES.matcher(value.asString()).replaceAll(" ").strip();
    }

    private static ObjectNode json(final Problem problem) {
        return NODES.objectNode().put("lesson", problem.place().lesson()).put("slide", problem.place().slide())
                .put("title", problem.place().title()).put("said", problem.said()).put("note", problem.note());
    }
}
