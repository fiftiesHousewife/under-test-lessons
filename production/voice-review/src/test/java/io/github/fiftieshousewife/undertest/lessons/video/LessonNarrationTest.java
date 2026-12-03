package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LessonNarrationTest {

    @TempDir
    Path root;

    @BeforeEach
    void writeTheLesson() throws IOException {
        DemoLesson.in(root);
    }

    @Test
    void listsEverySentenceInTheDecksOrderOpeningScenesClosing() {
        final var items = LessonLines.items(root, "demo");

        assertAll(
                () -> assertThat(items).extracting(i -> i.get("group").asString() + " | " + i.get("sentence")
                        .asString()).containsExactly(
                                "Our example | Our example is a small shop.",
                                "Our example | It sells kettles.",
                                "Our example | Each order has a safety net.",
                                "Scene 1 | Here is the code under test, today's loan.",
                                "Scene 1 | A loan is requested, then approved, then repaid.",
                                "Find out more | To find out more, read the guide."),
                () -> assertThat(items).extracting(i -> i.get("lesson").asString()).containsOnly("demo"),
                () -> assertThat(items.getFirst().get("id").asString())
                        .isEqualTo(LessonLines.id("demo", "Our example is a small shop.")).hasSize(15));
    }

    @Test
    void aSentenceSaidTwiceIsNumberedTheSecondTime() throws IOException {
        Files.writeString(DemoLesson.scenes(root), "1. It sells kettles.\n");

        final var ids = LessonLines.items(root, "demo").stream().map(i -> i.get("id").asString()).toList();

        assertThat(ids).contains(LessonLines.id("demo", "It sells kettles.") + "-2");
    }

    @Test
    void writesAChangeAcrossLineBreaksAndPauses() throws IOException {
        final boolean changed = NarrationEdit.apply(root, new NarrationEdit.Rewording("demo",
                "It sells kettles. Each order", "It sells kettles and toasters. [pause 400ms] Each order"));
        final String text = Files.readString(DemoLesson.slides(root));

        assertAll(
                () -> assertThat(changed).isTrue(),
                () -> assertThat(text).contains("Say: Our example is a small shop. It sells kettles and toasters."
                        + " [pause 400ms] Each order has a safety net.\n"),
                () -> assertThat(text).contains("## closing: Find out more\nSay: To find out more, read the guide.\n"));
    }

    @Test
    void writesASceneLineAndWrapsIt() throws IOException {
        final String longer = "Here is the code under test, today's loan, "
                + "which the shop has run for many years ".repeat(3) + ".";

        final boolean changed = NarrationEdit.apply(root, new NarrationEdit.Rewording("demo",
                "Here is the code under test, today's loan.", longer));
        final List<String> lines = Files.readAllLines(DemoLesson.scenes(root));

        assertAll(
                () -> assertThat(changed).isTrue(),
                () -> assertThat(lines.get(2)).startsWith("1. Here is"),
                () -> assertThat(lines.get(3)).startsWith("   "),
                () -> assertThat(lines).allSatisfy(line -> assertThat(line).hasSizeLessThanOrEqualTo(
                        NarrationEdit.WIDTH)));
    }

    @Test
    void aSentenceNotInTheLessonIsLeftAlone() throws IOException {
        final boolean changed = NarrationEdit.apply(root, new NarrationEdit.Rewording("demo", "Nothing says this.",
                "Anything."));

        assertAll(
                () -> assertThat(changed).isFalse(),
                () -> assertThat(Files.readString(DemoLesson.slides(root))).isEqualTo(DemoLesson.SLIDES_TEXT));
    }

    @Test
    void wrapsAsTextwrapDoesAWordTooLongForALineAloneAndNothingForNoWords() {
        final String word = "x".repeat(130);

        assertAll(
                () -> assertThat(NarrationEdit.fill("a " + word + " b", "1. ", "   "))
                        .isEqualTo("1. a\n   " + word + "\n   b"),
                () -> assertThat(NarrationEdit.fill("  ", "1. ", "   ")).isEmpty());
    }

    @Test
    void aSentenceIsComparedWithoutItsPauses() {
        assertThat(LessonLines.plain("It sells  [pause 400ms] kettles. ")).isEqualTo("It sells kettles.");
    }
}
