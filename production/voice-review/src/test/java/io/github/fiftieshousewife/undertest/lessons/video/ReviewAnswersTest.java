package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.node.ObjectNode;

class ReviewAnswersTest {

    @TempDir
    Path root;

    private ReviewFiles files;
    private ReviewAnswers answers;

    @BeforeEach
    void writeTheLesson() throws IOException {
        files = DemoLesson.in(root);
        answers = new ReviewAnswers(files, DemoLesson.FAKE);
    }

    @Test
    void everyClickIsKeptMergedWithWhatTheLineHad() throws IOException {
        answers.save(body("{\"id\": 7, \"verdict\": \"\", \"note\": \"first\"}"));
        answers.save(body("{\"id\": 7, \"verdict\": \"ok\"}"));

        assertThat(Files.readString(files.results())).isEqualTo(
                "{\n \"7\": {\n  \"id\": 7,\n  \"verdict\": \"ok\",\n  \"note\": \"first\"\n }\n}");
    }

    @Test
    void theTickMakesThePhrasesTheWordsAndTheSentencesRules() throws IOException {
        final var reply = answers.save(body("""
                {"id": 1, "phrase": "safety net", "sentence": "It sells kettles.", "rule": true,
                 "sounds": "/sˈeɪftinɛt/", "word_rules": [{"word": "order", "sounds": "/ɔːdˈə/"}],
                 "state": [{"st": ["strong"]}, {"st": ["weak"]}, {"st": ["strong", "weak"]}, null]}"""));

        assertAll(
                () -> assertThat(reply.toString()).isEqualTo("{\"saved\":true}"),
                () -> assertThat(Files.readString(files.list())).isEqualTo(DemoLesson.LIST + "\n"
                        + ReviewAnswers.SECTION + "\nsafety net = /sˈeɪftinɛt/\norder = /ɔːdˈə/\n"
                        + "sells kettles = /sells kˈettles/\n"),
                () -> assertThat(answers.results().get("1").get("rules_made").toString())
                        .isEqualTo("[\"sells kettles\"]"));
    }

    @Test
    void theTickWritesChangedWordsIntoTheLessonOnce() throws IOException {
        final String change = """
                {"id": "demo:1", "sentence": "It sells kettles.", "rule": true, "lesson": "demo",
                 "written": "It sells kettles and toasters."}""";

        answers.save(body(change));
        answers.save(body(change));

        assertAll(
                () -> assertThat(Files.readString(DemoLesson.slides(root)))
                        .contains("It sells kettles and toasters. [pause 400ms]"),
                () -> assertThat(answers.results().get("demo:1").get("in_lesson").asString())
                        .isEqualTo("It sells kettles and toasters."));
    }

    @Test
    void aSentenceNoLongerInTheLessonIsAnError() {
        final var reply = answers.save(body("""
                {"id": "demo:2", "sentence": "Nothing says this.", "rule": true, "lesson": "demo",
                 "written": "Anything."}"""));

        assertAll(
                () -> assertThat(reply.get("error").asString())
                        .isEqualTo("That sentence isn't in the lesson's narration any more."),
                () -> assertThat(files.results()).doesNotExist());
    }

    private static ObjectNode body(final String json) {
        return (ObjectNode) Json.parse(json);
    }
}
