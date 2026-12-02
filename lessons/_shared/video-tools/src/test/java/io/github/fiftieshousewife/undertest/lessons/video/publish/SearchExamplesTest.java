package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import io.github.fiftieshousewife.undertest.lessons.video.Node;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * The home page's search finds the right lesson first for each example question in lessons/_shared/search-examples.txt,
 * and nothing where it must find nothing: the index is built from this repository's own lessons, as publishDecks builds
 * it, and search.js runs over it with Node, where Node is installed, as DeckListenTest runs the deck's script.
 */
class SearchExamplesTest {

    private static final Path ROOT = Path.of("../../..").toAbsolutePath().normalize();

    @TempDir
    Path site;

    @Test
    void findsTheRightLessonFirstForEveryExampleQuestion() throws IOException, URISyntaxException {
        Assumptions.assumeTrue(Node.installed(), "needs Node");
        final Repo repo = new Repo(ROOT);
        final List<CatalogueRow> rows = CatalogueRows.of(Repo.lines(repo.catalogue()), repo::hasDeck);
        for (final Map.Entry<String, String> file : SearchIndex.files(repo, rows).entrySet()) {
            Files.writeString(site.resolve(file.getKey()), file.getValue());
        }
        final Path runner = Path.of(Objects.requireNonNull(getClass().getResource("/search-examples.test.js")).toURI());
        final Path examples = ROOT.resolve("lessons/_shared/search-examples.txt");

        final String report = Node.run(site, runner.toString(), site.resolve(SearchIndex.MATCHER).toString(),
                site.resolve(SearchIndex.INDEX).toString(), site.resolve(SearchIndex.SYNONYMS).toString(),
                examples.toString());

        assertAll(
                () -> assertThat(report).doesNotContain("FAIL"),
                () -> assertThat(report.lines().filter(line -> line.startsWith("ok "))).hasSizeGreaterThanOrEqualTo(13),
                () -> assertThat(report).contains("ok   how do I bake sourdough bread -> none"));
    }
}
