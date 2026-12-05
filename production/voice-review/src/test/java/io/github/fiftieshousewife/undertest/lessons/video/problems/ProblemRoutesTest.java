package io.github.fiftieshousewife.undertest.lessons.video.problems;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/* A deck in review mode keeps the problems it finds in review/problems.md, and checks the fixed ones. */
class ProblemRoutesTest {

    @TempDir
    Path root;

    private Path file() {
        return root.resolve("review/problems.md");
    }

    private JsonNode post(final String path, final ObjectNode body) {
        return new ProblemRoutes(file()).routes().get(path).apply(body);
    }

    private static ObjectNode found(final String lesson, final int slide, final String note) {
        return JsonNodeFactory.instance.objectNode().put("lesson", lesson).put("slide", slide)
                .put("title", "Why the tests fail").put("said", "So why do the\n reports go wrong?").put("note", note);
    }

    private void fixed(final String fix) throws IOException {
        // The one open problem moves under "Fixed, to check", with a Fix line, as a fix written by hand would.
        Files.writeString(file(), Files.readString(file()).replace("## Fixed, to check\n", "")
                .replace("## Open\n", "## Open\n\n## Fixed, to check\n")
                .replace("\nSaid:", "\nFix: " + fix + "\nSaid:"));
    }

    @Test
    void aProblemIsKeptUnderItsLessonAndSlideInOrder() throws IOException {
        post("/problem", found("masking-captured-data", 7, "Too fast."));
        post("/problem", found("masking-captured-data", 3, "Says PII as a word."));
        final JsonNode answer = post("/problem", found("black-box-tests", 2, ""));

        assertAll(
                () -> assertThat(Files.readString(file())).startsWith(ProblemsFile.INTRO).contains("""
                        ## Open

                        ### black-box-tests, slide 2: Why the tests fail
                        Note:\s
                        Said: So why do the reports go wrong?

                        ### masking-captured-data, slide 3: Why the tests fail
                        Note: Says PII as a word.
                        Said: So why do the reports go wrong?
                        """).contains("### masking-captured-data, slide 7"),
                () -> assertThat(answer.get("open")).hasSize(1),
                () -> assertThat(answer.get("toCheck")).isEmpty());
    }

    @Test
    void aFixedProblemIsAcceptedAndGone() throws IOException {
        post("/problem", found("masking-captured-data", 3, "Says PII as a word."));
        fixed("PII is said as letters.");
        final JsonNode listed = post("/problems", found("masking-captured-data", 1, ""));

        final ObjectNode checked = (ObjectNode) listed.get("toCheck").get(0);
        final JsonNode answer = post("/problem/accept", checked);

        assertAll(
                () -> assertThat(checked.get("fix").asString()).isEqualTo("PII is said as letters."),
                () -> assertThat(answer.get("toCheck")).isEmpty(),
                () -> assertThat(Files.readString(file())).doesNotContain("PII"));
    }

    @Test
    void aFixThatDidNotWorkOpensItsProblemAgainWithItsHistory() throws IOException {
        post("/problem", found("masking-captured-data", 3, "Says PII as a word."));
        fixed("Respelled.");
        final ObjectNode checked = (ObjectNode) post("/problems", found("masking-captured-data", 1, ""))
                .get("toCheck").get(0);

        final JsonNode answer = post("/problem/again", checked.put("again", "Still a word."));

        assertAll(
                () -> assertThat(answer.get("toCheck")).isEmpty(),
                () -> assertThat(answer.get("open").get(0).get("note").asString())
                        .isEqualTo("Still a word. (Before: Says PII as a word. Fix tried: Respelled.)"));
    }

    @Test
    void checkingAProblemThatIsNotWaitingSaysSo() {
        post("/problem", found("masking-captured-data", 3, "Open still."));

        assertThatThrownBy(() -> post("/problem/accept", found("masking-captured-data", 3, "Open still.")))
                .hasMessageContaining("No fixed problem to check on masking-captured-data, slide 3");
    }

    @Test
    void aProblemNeedsALessonsNameAndASlide() {
        assertAll(
                () -> assertThatThrownBy(() -> post("/problem", found("../etc", 1, "")))
                        .hasMessageContaining("Not a lesson's name"),
                () -> assertThatThrownBy(() -> post("/problem", found("demo", 0, "")))
                        .hasMessageContaining("slide's number"));
    }

    @Test
    void aLessonWithNoListHasNoProblems() {
        final JsonNode answer = post("/problems", found("demo", 1, ""));

        assertAll(
                () -> assertThat(answer.get("open")).isEmpty(),
                () -> assertThat(answer.get("toCheck")).isEmpty());
    }
}
