package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * Each built lesson's catalogue row, in the catalogue's order, under the first stage it appears in. Stages are numbered
 * by their questions (a bold line whose bold words end with a question mark), counted through the whole catalogue; a
 * group with no question, such as Start here, is stage 0.
 */
final class CatalogueRows {

    private static final Pattern ASKED = Pattern.compile("\\*\\*([^*]+\\?)\\*\\*");
    private static final Pattern ROW = Pattern.compile(CatalogueGroups.ROW.pattern()
            + "(?::\\s*([^|]*))?\\s*\\|\\s*([^|]*)\\|", Pattern.UNICODE_CHARACTER_CLASS);

    private final Predicate<String> hasDeck;
    private final List<CatalogueRow> rows = new ArrayList<>();
    private final Set<String> seen = new HashSet<>();
    private String stage = "";
    private String question = "";
    private int number;

    private CatalogueRows(final Predicate<String> hasDeck) {
        this.hasDeck = hasDeck;
    }

    /* The rows in the catalogue's lines, for the lessons that have a deck. */
    static List<CatalogueRow> of(final List<String> catalogue, final Predicate<String> hasDeck) {
        final CatalogueRows read = new CatalogueRows(hasDeck);
        catalogue.forEach(read::read);
        return List.copyOf(read.rows);
    }

    private void read(final String line) {
        final Matcher heading = CatalogueGroups.HEADING.matcher(line);
        if (heading.matches()) {
            stage = Text.strip(heading.group(1));
            question = "";
        } else if (!stage.isEmpty()) {
            ask(line);
            list(line);
        }
    }

    private void ask(final String line) {
        final Matcher asked = ASKED.matcher(line);
        if (asked.lookingAt()) {
            number++;
            question = asked.group(1);
        }
    }

    private void list(final String line) {
        final Matcher row = ROW.matcher(line);
        if (row.lookingAt() && !seen.contains(row.group(2)) && hasDeck.test(row.group(2))) {
            seen.add(row.group(2));
            final CatalogueRow.Stage where = new CatalogueRow.Stage(question.isEmpty() ? 0 : number, stage, question);
            final String shows = Text.strip(Objects.requireNonNullElse(row.group(3), ""));
            rows.add(new CatalogueRow(where, new Lesson(row.group(2), row.group(1)),
                    new CatalogueRow.Cells(shows, Text.strip(row.group(4)))));
        }
    }
}
