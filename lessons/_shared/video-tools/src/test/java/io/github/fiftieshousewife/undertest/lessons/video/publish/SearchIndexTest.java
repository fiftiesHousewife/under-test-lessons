package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests the search's index, the problems lists it reads, and the synonym groups' check. */
class SearchIndexTest {

    @TempDir
    Path temporary;

    private Repo repo;

    @BeforeEach
    void repository() throws IOException {
        repo = new Repo(SiteFixture.write(temporary));
        Files.writeString(repo.lessonFile("masking"), "id: masking\nlevel: intermediate\n"
                + "techniques: [characterisation-tests, keyed-masking]\nproblems:\n"
                + "  - our logs show customers' card numbers\n\n  # a comment\n  - \"a test: \\\"quoted\\\"\"\n"
                + "  - 'it''s private'\nbuildsOn: [characterisation-tests]\n  - not a problem\n");
    }

    @Test
    void readsAProblemsListLineByLineAndNothingWhereThereIsNone() {
        assertAll(
                () -> assertThat(ProblemSentences.of(repo, "masking")).containsExactly(
                        "our logs show customers' card numbers", "a test: \"quoted\"", "it's private"),
                () -> assertThat(ProblemSentences.of(repo, "mutation")).isEmpty(),
                () -> assertThat(ProblemSentences.of(repo, "characterisation-tests")).isEmpty());
    }

    @Test
    void indexHoldsEachBuiltLessonWithWhatTheSearchMatches() {
        final String json = SearchIndex.json(CatalogueRows.of(SiteFixture.CATALOGUE, repo::hasDeck),
                lesson -> SearchWords.of(repo, lesson));

        assertAll(
                () -> assertThat(json).startsWith("{\"lessons\": [\n{\"id\": \"characterisation-tests\"")
                        .endsWith("]}\n"),
                () -> assertThat(json).contains("{\"id\": \"masking\", \"title\": \"Masking\", \"deck\": "
                        + "\"masking.html#1\", \"stageNumber\": 1, \"stage\": \"Plug the leaks\", \"question\": "
                        + "\"What could leak?\", \"level\": \"intermediate\", \"tools\": \"Logbook\", \"techniques\": "
                        + "\"characterisation tests, keyed masking\", \"about\": "
                        + "\"hides data\", \"problems\": "
                        + "[\"our logs show customers' card numbers\", \"a test: \\\"quoted\\\"\", \"it's private\"]}"),
                () -> assertThat(json).contains("\"id\": \"mutation\"", "\"techniques\": \"\"", "\"problems\": []}"));
    }

    @Test
    void writesTextAsJsonStrings() {
        assertThat(SearchIndex.quoted("a\\b\n\t")).isEqualTo("\"a\\\\b\\n\\u0009\"");
    }

    @Test
    void plainWordsDropMarkdown() {
        assertThat(Text.plain(" [Logbook](https://example.com), **JUnit** and `Clock` ")).isEqualTo(
                "Logbook, JUnit and Clock");
    }

    @Test
    void synonymGroupsMustHaveTwoLowerCaseWordsEachWordInOneGroup() throws IOException {
        final Path good = temporary.resolve("good.txt");
        Files.writeString(good, "# groups\nslow long\n\nfast quick\n");
        final Path bad = temporary.resolve("bad.txt");
        Files.write(bad, List.of("slow long", "Fast", "quick slow"));

        assertAll(
                () -> assertThat(SearchSynonyms.checked(good)).contains("slow long"),
                () -> assertThatThrownBy(() -> SearchSynonyms.checked(bad)).hasMessageContaining("Fast (two words")
                        .hasMessageContaining("slow is already in slow long"));
    }
}
