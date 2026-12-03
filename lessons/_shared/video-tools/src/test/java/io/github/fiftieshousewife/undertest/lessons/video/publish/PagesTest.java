package io.github.fiftieshousewife.undertest.lessons.video.publish;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests the index page, the lessons table, and what the table reads from each lesson's own files. */
class PagesTest {

    @TempDir
    Path temporary;

    private Repo repo;

    @BeforeEach
    void repository() throws IOException {
        repo = new Repo(SiteFixture.write(temporary));
    }

    @Test
    void readsALessonsLevelWhatItBuildsOnAndWhatItDoes() {
        assertAll(
                () -> assertThat(About.of(repo, "masking")).isEqualTo(new About("intermediate",
                        List.of("characterisation-tests", "gone"), "Hides what must not leak.")),
                () -> assertThat(About.of(repo, "mutation")).isEqualTo(new About("", List.of(), "")));
    }

    @Test
    void indexNumbersTheStagesThatAskAQuestion() {
        final String page = IndexPage.page(CatalogueGroups.of(SiteFixture.CATALOGUE, repo::hasDeck));

        assertAll(
                () -> assertThat(page).startsWith("<!doctype html>").contains("A journey in 2 stages"),
                () -> assertThat(page).contains("<a href=\"characterisation-tests.html#1\">Start here: "
                        + "Characterisation tests</a>"),
                () -> assertThat(page).contains("<button class=\"stage\" data-open=\"stage-1\"><span class=\"number\">1"
                        + "</span><span class=\"name\">Plug the leaks</span><span class=\"question\">What could leak?"),
                () -> assertThat(page).contains("<h2>1. Plug the leaks</h2><p class=\"question\">What could leak?</p>"
                        + "<p>Find it.</p><ul>"),
                () -> assertThat(page).contains("<p class=\"kit\"><b>Techniques:</b> masking."),
                () -> assertThat(page).contains("<h2>2. Take stock</h2>").doesNotContain("__"),
                () -> assertThat(page).contains("<input type=\"search\" id=\"problem\"", "<script src=\"search.js\">",
                        "pick one of the 2 stages below"));
    }

    @Test
    void tableHasARowForEachLessonWithItsLevelAndTheLessonsToDoFirst() {
        final String page = LessonsTable.page(CatalogueRows.of(SiteFixture.CATALOGUE, repo::hasDeck),
                lesson -> About.of(repo, lesson), repo.setting("lessonsRepoUrl"));

        assertAll(
                () -> assertThat(page).contains("<tr data-id=\"masking\" data-stage=\"1\" data-level=\"1\"><td><a href="
                        + "\"masking.html#1\">Masking</a></td><td data-sort=\"01\">1. Plug the leaks</td>"
                        + "<td>What could leak?</td>"
                        + "<td>Hides what must not leak.</td><td>Logbook</td><td data-sort=\"1\"><span class=\"level"
                        + " intermediate\">intermediate</span></td><td>hides <i>data</i></td><td><a href="
                        + "\"characterisation-tests.html#1\">Characterisation tests</a>, <a href=\"gone.html#1\">gone"
                        + "</a></td><td><a href=\"https://example.com/lessons/tree/main/lessons/masking\">code</a>"),
                () -> assertThat(page).contains(
                        "<tr data-id=\"characterisation-tests\" data-stage=\"0\" data-level=\"9\">",
                        "data-sort=\"00\">Start"),
                () -> assertThat(page).contains("<script src=\"search.js\"></script>",
                        "LessonSearch.find(prepared, q, rows.length)", "fetch(\"search.json\")"),
                () -> assertThat(page).contains("<option value=\"\">All stages</option><option value=\"0\">Start here"
                        + "</option><option value=\"1\">1. Plug the leaks</option><option value=\"2\">2. Take stock"),
                () -> assertThat(page).contains("<span id=\"shown\">3</span> of 3 lessons"));
    }

    @Test
    void aMissingSettingIsEmpty() {
        assertThat(repo.setting("toolkitRepoUrl")).isEmpty();
    }
}
