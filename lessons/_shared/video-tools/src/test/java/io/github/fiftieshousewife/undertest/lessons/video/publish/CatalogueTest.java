package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.util.List;
import org.junit.jupiter.api.Test;

/* Tests reading the catalogue's groups and rows, for the built lessons only. */
class CatalogueTest {

    @Test
    void groupsTheBuiltLessonsWhereTheyFirstAppearWithWhatEachGroupSays() {
        final List<Group> groups = CatalogueGroups.of(SiteFixture.CATALOGUE, SiteFixture.BUILT::contains);

        assertThat(groups).containsExactly(
                new Group("Start here", List.of(),
                        List.of(new Lesson("characterisation-tests", "Characterisation tests"))),
                new Group("Plug the leaks", List.of("**What could leak?** Find it.",
                        "**Techniques:** masking. **Tools:** [Logbook](https://example.com/logbook)."),
                        List.of(new Lesson("masking", "Masking"))),
                new Group("Take stock", List.of("**Can the tests be trusted?** Measure them."),
                        List.of(new Lesson("mutation", "Mutation testing"))));
    }

    @Test
    void numbersEachRowsStageByItsQuestionAndKeepsItsCells() {
        final List<CatalogueRow> rows = CatalogueRows.of(SiteFixture.CATALOGUE, SiteFixture.BUILT::contains);

        assertThat(rows).containsExactly(
                new CatalogueRow(new CatalogueRow.Stage(0, "Start here", ""),
                        new Lesson("characterisation-tests", "Characterisation tests"),
                        new CatalogueRow.Cells("", "Pins it")),
                new CatalogueRow(new CatalogueRow.Stage(1, "Plug the leaks", "What could leak?"),
                        new Lesson("masking", "Masking"), new CatalogueRow.Cells("hides *data*", "Logbook")),
                new CatalogueRow(new CatalogueRow.Stage(2, "Take stock", "Can the tests be trusted?"),
                        new Lesson("mutation", "Mutation testing"), new CatalogueRow.Cells("", "PIT")));
    }

    @Test
    void readsNothingBeforeTheFirstHeadingOrUnderAnEmptyOne() {
        final List<String> catalogue = List.of("| [A](a/README.md) | x |", "**Why?** No.", "##   ",
                "| [B](b/README.md) | y |");

        assertAll(
                () -> assertThat(CatalogueGroups.of(catalogue, lesson -> true)).containsExactly(
                        new Group("", List.of(), List.of(new Lesson("b", "B")))),
                () -> assertThat(CatalogueRows.of(catalogue, lesson -> true)).isEmpty());
    }
}
