package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;

/* A lesson's lines as the review page gets them: each slide's sentences, and a reworded line under its old answer. */
class ReviewRoutesTest {

    private static final String GUIDE = "To find out more, read the guide.";

    @TempDir
    Path root;

    private ReviewRoutes routes() throws IOException {
        final ReviewFiles files = DemoLesson.in(root);
        Files.writeString(DemoLesson.slides(root), DemoLesson.SLIDES_TEXT
                + "\n## points: Only points\n- a point\n\n## plain heading\nSay: Words without a title.\n");
        Files.writeString(files.results(), "{\"demo:kept\": {\"lesson\": \"demo\", \"in_lesson\": \"" + GUIDE + "\"},"
                + " \"other:1\": {\"lesson\": \"other\", \"in_lesson\": \"" + GUIDE + "\"},"
                + " \"demo:2\": {\"lesson\": \"demo\", \"in_lesson\": false},"
                + " \"demo:3\": {\"lesson\": \"demo\", \"in_lesson\": \"Something else.\"}}");
        final var voice = new ReviewRoutes.KokoroParts(DemoLesson.FAKE, DemoLesson.SILENCE);
        return new ReviewRoutes(files, voice, Clock.fixed(Instant.EPOCH, ZoneOffset.UTC));
    }

    private static JsonNode line(final JsonNode lines, final String sentence) {
        for (final JsonNode line : lines) {
            if (line.get("sentence").asString().equals(sentence)) {
                return line;
            }
        }
        throw new AssertionError("no line " + sentence);
    }

    @Test
    void aRewordedLineKeepsItsAnswerAndEverySpokenSlideIsListed() throws IOException {
        final ReviewRoutes routes = routes();

        final JsonNode lines = routes.lesson("demo").orElseThrow();

        assertAll(
                () -> assertThat(line(lines, GUIDE).get("id").asString()).isEqualTo("demo:kept"),
                () -> assertThat(line(lines, "Words without a title.").get("group").asString()).isEmpty(),
                () -> assertThat(lines).noneMatch(item -> item.get("group").asString().equals("Only points")),
                () -> assertThat(routes.lesson("Not a lesson")).isEmpty(),
                () -> assertThat(routes.lesson("missing")).isEmpty());
    }
}
