package io.github.fiftieshousewife.undertest.lessons.video;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PronunciationListTest {

    @TempDir
    Path folder;

    @Test
    void aRuleIsAddedUnderItsHeadingThenReplaced() throws IOException {
        final Path list = Files.writeString(folder.resolve("pronunciations.txt"), "# The list\nPIT = pit\n\n");

        PronunciationList.save(list, "safety net", "/sˈeɪfti nɛt/");
        PronunciationList.save(list, "safety net", "/sˈeɪftinɛt/");
        PronunciationList.save(list, "PIT", "pitt");

        assertThat(Files.readString(list)).isEqualTo("# The list\nPIT = pitt\n\n" + ReviewAnswers.SECTION
                + "\nsafety net = /sˈeɪftinɛt/\n");
    }

    @Test
    void theRulesAreReadLongestFirstSkippingComments() throws IOException {
        final Path list = Files.writeString(folder.resolve("pronunciations.txt"),
                "# a = b\ncode = kode\nold code = /əʊld kˈəʊd/\nnot a rule\n");

        assertThat(PronunciationList.rules(list)).containsExactly(
                Map.entry("old code", "/əʊld kˈəʊd/"), Map.entry("code", "kode"));
    }

    @Test
    void theListAppliesTheLongestMatchFirst() throws IOException {
        final Path list = Files.writeString(folder.resolve("pronunciations.txt"),
                "code = kode\nold code = /əʊld kˈəʊd/\n");

        assertAll(
                () -> assertThat(PronunciationList.apply("the old code and the code", list))
                        .isEqualTo("the /əʊld kˈəʊd/ and the kode"),
                () -> assertThat(PronunciationList.apply("codes", list)).isEqualTo("codes"));
    }
}
