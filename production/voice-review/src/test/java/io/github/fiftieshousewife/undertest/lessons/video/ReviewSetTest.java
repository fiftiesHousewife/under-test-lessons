package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;

class ReviewSetTest {

    private static final String SET = """
            # The review set

            ## Phrases
            safety net
            loan
            toaster
            """;

    @TempDir
    Path root;

    private ReviewFiles files;
    private final List<String> voiced = new ArrayList<>();

    @BeforeEach
    void writeTheLesson() throws IOException {
        files = DemoLesson.in(root);
        Files.createDirectories(root.resolve("production/voice-review"));
        Files.writeString(files.reviewSet(), SET);
        Files.writeString(DemoLesson.slides(root), "\n## more: Questions\nSay: Is it kettles, toasters and pans?\n",
                StandardOpenOption.APPEND);
    }

    @Test
    void eachPhraseIsHeardInOneSentenceAndPunctuationInTwo() throws IOException {
        build();
        final JsonNode items = Json.parse(Files.readString(files.items()));

        assertAll(
                () -> assertThat(items.get(0).toString()).isEqualTo("{\"group\":\"Phrases\",\"phrase\":\"safety net\","
                        + "\"lesson\":\"demo\",\"sentence\":\"Each order has a safety net.\",\"id\":1}"),
                () -> assertThat(items.get(1).get("sentence").asString())
                        .isEqualTo("Here is the code under test, today's loan."),
                () -> assertThat(items.findValuesAsString("phrase")).containsExactly("safety net", "loan",
                        "a question"),
                () -> assertThat(Files.readString(files.review().resolve("001.txt")))
                        .isEqualTo("Each order has a safety net."),
                () -> assertThat(voiced).hasSize(1));
    }

    @Test
    void aBuildAgainKeepsNumbersAndVoicesOnlyChangedLines() throws IOException {
        build();
        final String first = Files.readString(files.items());
        Files.writeString(DemoLesson.slides(root), Files.readString(DemoLesson.slides(root))
                .replace("Each order has a safety net.", "Every order has a safety net."));
        Files.writeString(files.review().resolve("001.wav"), "clip");
        Files.writeString(files.review().resolve("002.wav"), "clip");
        build();
        final JsonNode items = Json.parse(Files.readString(files.items()));

        assertAll(
                () -> assertThat(first).startsWith("[\n {\n  \"group\": \"Phrases\",\n"),
                () -> assertThat(items.get(0).get("sentence").asString()).isEqualTo("Every order has a safety net."),
                () -> assertThat(items.get(0).get("id").asInt()).isEqualTo(1),
                () -> assertThat(files.review().resolve("001.wav")).doesNotExist(),
                () -> assertThat(files.review().resolve("002.wav")).exists(),
                () -> assertThat(Files.readString(files.review().resolve("to-voice.txt")))
                        .startsWith(files.review().resolve("001.txt") + "\t"));
    }

    @Test
    void theBestSentenceIsOfASensibleLengthAndNotAfterThe() {
        final List<DeckSentences.Said> said = List.of(
                new DeckSentences.Said("a", "The loan is late."),
                new DeckSentences.Said("b", "Every loan that a person asks for is checked by the bank first."),
                new DeckSentences.Said("c", "A loan, short."),
                new DeckSentences.Said("d", "A loan-shark."));

        assertThat(DeckSentences.best("loan", said)).hasValue(said.get(1));
    }

    private void build() {
        ReviewSet.build(files, listing -> voiced.add(listing.toString()));
    }
}
