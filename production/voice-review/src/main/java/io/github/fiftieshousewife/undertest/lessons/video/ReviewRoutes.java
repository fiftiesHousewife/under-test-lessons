package io.github.fiftieshousewife.undertest.lessons.video;

import io.github.fiftieshousewife.undertest.lessons.video.problems.ProblemRoutes;
import java.nio.file.Files;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/*
 * What the voice review's routes answer, as JSON: the review set's lines, a lesson's lines, a sentence's words with
 * their sounds, a clip voiced to try, the answers saved, and the problems a deck in review mode finds and checks.
 * {@link VoiceReviewServer} serves them.
 */
final class ReviewRoutes {

    private static final Pattern LESSON_NAME = Pattern.compile("[a-z0-9-]+");
    private static final Pattern NOT_IN_A_NAME = Pattern.compile("[^\\w-]", Pattern.UNICODE_CHARACTER_CLASS);

    private final ReviewFiles files;
    private final KokoroParts voice;
    private final Clock clock;
    private final ReviewAnswers answers;
    private final Map<String, Function<ObjectNode, JsonNode>> postRoutes;

    /* The voice's two halves: the sounds of words, and voicing a piece of text. */
    record KokoroParts(Phonemizer phonemizer, Speaker speaker) {
    }

    ReviewRoutes(final ReviewFiles files, final KokoroParts voice, final Clock clock) {
        this.files = files;
        this.voice = voice;
        this.clock = clock;
        this.answers = new ReviewAnswers(files, voice.phonemizer());
        final Map<String, Function<ObjectNode, JsonNode>> routes = new HashMap<>(Map.of("/sentences",
                this::sentences, "/sentence", this::sentence, "/try", this::tryOut, "/save", answers::save,
                "/results", body -> answers.results()));
        routes.putAll(new ProblemRoutes(files.problems()).routes());
        this.postRoutes = Map.copyOf(routes);
    }

    JsonNode reviewSet() {
        return Json.read(files.items(), Json.array());
    }

    /* A lesson's lines, a line reworded on the page keeping its answer under its new words; empty for no lesson. */
    Optional<JsonNode> lesson(final String lesson) {
        if (!isLesson(lesson)) {
            return Optional.empty();
        }
        final ArrayNode items = Json.array();
        final ObjectNode results = answers.results();
        for (final ObjectNode item : LessonLines.items(files.root(), lesson)) {
            final String id = reworded(results, lesson, item.get("sentence").asString());
            items.add(id == null ? item : item.put("id", id));
        }
        return Optional.of(items);
    }

    /* The answer to a POST: the route's JSON, or empty for no such route. */
    Optional<JsonNode> post(final String path, final ObjectNode body) {
        return Optional.ofNullable(postRoutes.get(path)).map(route -> route.apply(body));
    }

    private boolean isLesson(final String lesson) {
        return LESSON_NAME.matcher(lesson).matches()
                && Files.isDirectory(files.root().resolve("lessons").resolve(lesson));
    }

    private JsonNode sentence(final ObjectNode body) {
        return Json.object().set("tokens", tokens(body.get("sentence").asString(), rules()));
    }

    /* The answer kept under the sentence's new words, the last where several are. */
    private static String reworded(final ObjectNode results, final String lesson, final String sentence) {
        String found = null;
        for (final Map.Entry<String, JsonNode> answer : results.properties()) {
            final JsonNode inLesson = answer.getValue().get("in_lesson");
            if (Json.truthy(inLesson) && lesson.equals(Json.string(answer.getValue().get("lesson")))
                    && LessonLines.plain(inLesson.asString()).equals(sentence)) {
                found = answer.getKey();
            }
        }
        return found;
    }

    private JsonNode sentences(final ObjectNode body) {
        final Map<String, String> rules = rules();
        final ArrayNode all = Json.array();
        body.get("sentences").forEach(sentence -> all.add(tokens(sentence.asString(), rules)));
        return Json.object().set("tokens", all);
    }

    private ArrayNode tokens(final String sentence, final Map<String, String> rules) {
        final ArrayNode tokens = Json.array();
        Tokens.of(sentence, rules, voice.phonemizer()).forEach(token -> tokens.add(token.json()));
        return tokens;
    }

    /* Voices the sentence, with the list applied, or the raw text the page made, into a clip of its own. */
    private JsonNode tryOut(final ObjectNode body) {
        final String text = Json.truthy(body.get("raw")) ? body.get("raw").asString()
                : PronunciationList.apply(body.get("sentence").asString(), files.list());
        final String id = NOT_IN_A_NAME.matcher(Json.text(body.get("id"))).replaceAll("-");
        final String name = "try-" + id + "-" + clock.millis() + ".wav";
        new ReviewVoice(voice.speaker()).voice(text, files.review().resolve(name));
        return Json.object().put("url", name);
    }

    private Map<String, String> rules() {
        return PronunciationList.rules(files.list());
    }
}
