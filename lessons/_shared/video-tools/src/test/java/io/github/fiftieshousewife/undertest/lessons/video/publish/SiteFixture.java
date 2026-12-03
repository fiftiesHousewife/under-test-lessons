package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/*
 * A small repository to publish: a catalogue with a group with no question, two stages and a group of planned lessons,
 * and three built lessons, one listed twice, one planned lesson with no deck; the figures of the first two stages'
 * people, and a shorter question for the second stage's bubble.
 */
final class SiteFixture {

    static final List<String> CATALOGUE = List.of(
            "# The lessons", "Read in order.",
            "## Start here",
            "| [Characterisation tests](characterisation-tests/README.md) | Pins it | ApprovalTests |",
            "## Plug the leaks",
            "**What could leak?** Find it.",
            "**Techniques:** masking. **Tools:** [Logbook](https://example.com/logbook).",
            "| Lesson | Tools |",
            "| [Masking](masking/README.md): hides *data* | Logbook |",
            "**Late:** not said.",
            "| [Planned](planned/README.md) | Nothing |",
            "## Take stock",
            "**Can the tests be trusted?** Measure them.",
            "| [Masking](masking/README.md) | Again |",
            "| [Mutation testing](mutation/README.md) | PIT |",
            "## Next lessons",
            "| [Planned](planned/README.md) | Nothing |");

    static final List<String> BUILT = List.of("characterisation-tests", "masking", "mutation");

    private SiteFixture() {
    }

    /* Writes the repository under the folder and gives its root. */
    static Path write(final Path root) throws IOException {
        Files.createDirectories(root.resolve("lessons/_shared"));
        Files.writeString(root.resolve("lessons/_shared/search-synonyms.txt"), "slow long\n");
        Files.writeString(root.resolve("lessons/_shared/stage-bubbles.txt"), "# A note | not words\n"
                + "Take stock | Trust / the tests?\n");
        final Path figures = Files.createDirectories(root.resolve("lessons/_shared/slides/figures"));
        Files.writeString(figures.resolve("explaining-2.svg"), "<svg viewBox=\"0 0 9 9\"><g id=\"explaining\"/></svg>");
        Files.writeString(figures.resolve("why-3.svg"), "<svg viewBox=\"0 0 9 9\"><g id=\"why\"/></svg>");
        Files.write(root.resolve("lessons/CATALOGUE.md"), CATALOGUE);
        Files.writeString(root.resolve("gradle.properties"), "other=1\nlessonsRepoUrl= https://example.com/lessons\n");
        for (final String lesson : BUILT) {
            final Path media = Files.createDirectories(root.resolve("lessons").resolve(lesson).resolve("media"));
            Files.writeString(media.resolve(lesson + ".deck.html"), "<html>\r\n<body>" + lesson + "</body></html>\n");
        }
        Files.writeString(root.resolve("lessons/masking/lesson.yaml"), "id: masking\nlevel: intermediate\n"
                + "buildsOn: [characterisation-tests, gone]\nnote\n");
        Files.writeString(root.resolve("lessons/masking/README.md"), "# Masking\n\n**Hides what\nmust not leak.**  \n");
        return root;
    }

    /* Writes the search's files for the rows into the folder, as publishDecks does. */
    static void writeSearch(final Repo repo, final List<CatalogueRow> rows, final Path site) throws IOException {
        for (final Map.Entry<String, String> file : SearchIndex.files(repo, rows).entrySet()) {
            Files.writeString(site.resolve(file.getKey()), file.getValue());
        }
    }
}
