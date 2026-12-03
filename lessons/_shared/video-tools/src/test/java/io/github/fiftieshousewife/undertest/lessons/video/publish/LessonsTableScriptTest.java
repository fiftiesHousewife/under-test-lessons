package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.fiftieshousewife.undertest.lessons.video.Node;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * The lessons table's Find box, run with Node where Node is installed: a reader's problem shows the matching lessons'
 * rows, best first, with the stage filter still applied, and the rows' order comes back when the box is cleared; where
 * the search can't load, it finds the words in a row.
 */
class LessonsTableScriptTest {

    @TempDir
    Path site;

    @BeforeEach
    void publish() throws IOException {
        final Repo repo = new Repo(SiteFixture.write(site));
        Files.writeString(repo.lessonFile("masking"), "id: masking\nlevel: intermediate\nproblems:\n"
                + "  - our logs show customers' card numbers\n");
        Files.writeString(repo.lessonFile("characterisation-tests"), "id: characterisation-tests\nproblems:\n"
                + "  - our old reports print card numbers\n");
        final List<CatalogueRow> rows = CatalogueRows.of(SiteFixture.CATALOGUE, repo::hasDeck);
        Files.writeString(site.resolve("lessons.html"), LessonsTable.page(rows, lesson -> About.of(repo, lesson), ""));
        SiteFixture.writeSearch(repo, rows, site);
    }

    @Test
    void findsTheLessonsForAProblemBestFirstAndPutsTheRowsBackWhenCleared() throws URISyntaxException {
        assertThat(run("loads")).containsExactly("problem: masking characterisation-tests (2)",
                "problem in the first stage: characterisation-tests (1)",
                "cleared: characterisation-tests masking mutation (3)", "word: mutation (1)");
    }

    @Test
    void findsTheWordsInARowWhereTheSearchCannotLoad() throws URISyntaxException {
        assertThat(run("fails")).containsExactly("problem:  (0)", "problem in the first stage:  (0)",
                "cleared: characterisation-tests masking mutation (3)", "word: mutation (1)");
    }

    private List<String> run(final String load) throws URISyntaxException {
        Assumptions.assumeTrue(Node.installed(), "needs Node");
        final Path runner = Path.of(Objects.requireNonNull(getClass().getResource("/lessons-table.test.js")).toURI());
        return Node.run(site, runner.toString(), site.resolve("lessons.html").toString(),
                site.resolve(SearchIndex.MATCHER).toString(), site.resolve(SearchIndex.INDEX).toString(),
                site.resolve(SearchIndex.SYNONYMS).toString(), load).lines().toList();
    }
}
