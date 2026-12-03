package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/*
 * lessons.html: every built lesson in one table, sortable and filtered by stage, level and a reader's words, which the
 * home page's search matches (search.js, over search.json; each row carries its lesson's id): its stage, the stage's
 * question, what it does, its tools, its level, what the lesson shows, the lessons to do first, and a link to its code.
 */
final class LessonsTable {

    private static final List<String> LEVELS = List.of("beginner", "intermediate", "advanced");
    private static final int NO_LEVEL = 9;

    private final Function<String, About> about;
    private final String repo;
    private final Map<String, String> names = new HashMap<>();

    private LessonsTable(final Function<String, About> about, final String repo) {
        this.about = about;
        this.repo = repo;
    }

    /* The page for the rows, each lesson's own files read through about, its code at the repository address. */
    static String page(final List<CatalogueRow> rows, final Function<String, About> about, final String repo) {
        final LessonsTable table = new LessonsTable(about, repo);
        rows.forEach(row -> table.names.put(row.lesson().id(), row.lesson().name()));
        final String body = rows.stream().map(table::row).collect(Collectors.joining());
        return Template.read("lessons.html").replace("__ROWS__", body).replace("__STAGES__", stages(rows))
                .replace("__COUNT__", String.valueOf(rows.size()));
    }

    private String row(final CatalogueRow row) {
        final About lesson = about.apply(row.lesson().id());
        final int stage = row.stage().number();
        final int level = LEVELS.contains(lesson.level()) ? LEVELS.indexOf(lesson.level()) : NO_LEVEL;
        return "<tr data-id=\"" + Html.escape(row.lesson().id()) + "\" data-stage=\"" + stage + "\" data-level=\""
                + level + "\">"
                + "<td><a href=\"" + Html.escape(row.lesson().id()) + ".html#1\">" + Html.escape(row.lesson().name())
                + "</a></td>" + "<td data-sort=\"" + String.format(Locale.ROOT, "%02d", stage) + "\">"
                + numbered(stage, row.stage().title()) + "</td>"
                + "<td>" + Html.inline(row.stage().question()) + "</td>"
                + "<td>" + Html.escape(lesson.does()) + "</td>"
                + "<td>" + Html.inline(row.cells().tools()) + "</td>"
                + "<td data-sort=\"" + level + "\"><span class=\"level " + Html.escape(lesson.level()) + "\">"
                + Html.escape(lesson.level()) + "</span></td>"
                + "<td>" + Html.inline(row.cells().shows()) + "</td>"
                + "<td>" + first(lesson) + "</td>"
                + "<td><a href=\"" + Html.escape(repo) + "/tree/main/lessons/" + Html.escape(row.lesson().id())
                + "\">code</a></td></tr>";
    }

    /* The lessons to do first, each a link to its deck, named as the catalogue names it. */
    private String first(final About lesson) {
        return lesson.buildsOn().stream().map(id -> "<a href=\"" + Html.escape(id) + ".html#1\">"
                + Html.escape(names.getOrDefault(id, id)) + "</a>").collect(Collectors.joining(", "));
    }

    /* The stage filter's choices: each stage once, by number, then title. */
    private static String stages(final List<CatalogueRow> rows) {
        return rows.stream().map(CatalogueRow::stage).map(stage -> new CatalogueRow.Stage(stage.number(),
                        stage.title(), "")).distinct()
                .sorted(Comparator.comparingInt(CatalogueRow.Stage::number).thenComparing(CatalogueRow.Stage::title))
                .map(stage -> "<option value=\"" + stage.number() + "\">" + numbered(stage.number(), stage.title())
                        + "</option>").collect(Collectors.joining());
    }

    /* A stage's title, escaped, after its number when it has one. */
    private static String numbered(final int number, final String title) {
        return (number == 0 ? "" : number + ". ") + Html.escape(title);
    }
}
