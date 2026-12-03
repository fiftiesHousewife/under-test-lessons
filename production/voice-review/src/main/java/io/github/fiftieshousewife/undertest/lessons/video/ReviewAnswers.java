package io.github.fiftieshousewife.undertest.lessons.video;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/*
 * The answers given on the page, kept in results.json: every click saves a line's state, merged with what it had, and
 * the tick does the rest. On the tick a changed phrase becomes a rule in the pronunciation list, a word whose stress
 * moved gets its own rule, the rest of the sentence's stress and joins become rules for this sentence, and changed
 * words or pauses are written into the lesson's narration.
 */
final class ReviewAnswers {

    static final String SECTION = "# From the voice review: stress chosen by ear.";
    private static final String NOT_THERE = "That sentence isn't in the lesson's narration any more.";

    private final ReviewFiles files;
    private final Phonemizer voice;

    ReviewAnswers(final ReviewFiles files, final Phonemizer voice) {
        this.files = files;
        this.voice = voice;
    }

    ObjectNode results() {
        return (ObjectNode) Json.read(files.results(), Json.object());
    }

    /* Keeps a line's answer, merged with what it had. */
    void record(final ObjectNode answer) {
        final ObjectNode kept = results();
        final String key = Json.text(answer.get("id"));
        final ObjectNode merged = kept.get(key) instanceof ObjectNode was ? was : Json.object();
        merged.setAll(answer);
        kept.set(key, merged);
        Json.write(files.results(), kept);
    }

    /* A line's answer, saved; on the tick ("rule"), its rules and narration changes made too. */
    JsonNode save(final ObjectNode body) {
        if (Json.truthy(body.get("rule"))) {
            saveRules(body);
            if (!rewordLesson(body)) {
                return Json.object().put("error", NOT_THERE);
            }
        }
        record(body);
        return Json.object().put("saved", true);
    }

    private void saveRules(final ObjectNode body) {
        if (Json.truthy(body.get("sounds"))) {
            PronunciationList.save(files.list(), body.get("phrase").asString(), body.get("sounds").asString());
        }
        if (Json.truthy(body.get("word_rules"))) {
            body.get("word_rules").forEach(word -> PronunciationList.save(files.list(), word.get("word").asString(),
                    word.get("sounds").asString()));
        }
        if (Json.truthy(body.get("state"))) {
            saveSentenceRules(body);
        }
    }

    /* The rest of the sentence's stress and joins: rules for this sentence, named in the answer. */
    private void saveSentenceRules(final ObjectNode body) {
        final JsonNode text = Json.truthy(body.get("text")) ? body.get("text") : body.get("sentence");
        final var found = Tokens.of(LessonLines.plain(text.asString()), PronunciationList.rules(files.list()), voice);
        final ArrayNode made = body.putArray("rules_made");
        for (final StressRules.Rule rule : StressRules.of(found, body.get("state"))) {
            PronunciationList.save(files.list(), rule.written(), rule.sounds());
            made.add(rule.written());
        }
    }

    /* Writes changed words into the lesson's narration; false when the sentence isn't there any more. */
    private boolean rewordLesson(final ObjectNode body) {
        if (!Json.truthy(body.get("written")) || !Json.truthy(body.get("lesson"))) {
            return true;
        }
        final String before = wordsInTheLesson(body);
        return before.equals(body.get("written").asString()) || reword(body, before);
    }

    /* The line's words as the lesson has them: as last written there from the page, else the sentence. */
    private String wordsInTheLesson(final ObjectNode body) {
        final JsonNode wasWritten = results().path(Json.text(body.get("id"))).get("in_lesson");
        return Json.truthy(wasWritten) ? wasWritten.asString() : body.get("sentence").asString();
    }

    private boolean reword(final ObjectNode body, final String before) {
        final String written = body.get("written").asString();
        final var change = new NarrationEdit.Rewording(body.get("lesson").asString(), before, written);
        if (!NarrationEdit.apply(files.root(), change)) {
            return false;
        }
        body.put("in_lesson", written);
        return true;
    }
}
