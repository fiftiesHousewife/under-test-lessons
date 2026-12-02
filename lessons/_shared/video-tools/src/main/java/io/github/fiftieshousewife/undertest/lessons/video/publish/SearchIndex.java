package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/*
 * The home page's search (docs/decisions/0045): search.json, each built lesson with what a reader's words are matched
 * against (its title, its stage and the stage's question, its level, its tools, what the catalogue says it shows,
 * and the problems it solves, from its
 * lesson.yaml, an empty list where it has none yet); the synonym groups, search-synonyms.txt; and the matcher,
 * search.js. The toolkit technique's "needed when" lines are left for a later step.
 */
final class SearchIndex {

    static final String INDEX = "search.json";
    static final String SYNONYMS = "search-synonyms.txt";
    static final String MATCHER = "search.js";

    private SearchIndex() {
    }

    /* The search's files, by name, for the rows' lessons. */
    static Map<String, String> files(final Repo repo, final List<CatalogueRow> rows) {
        return Map.of(INDEX, json(rows, lesson -> About.of(repo, lesson), lesson -> ProblemSentences.of(repo, lesson)),
                SYNONYMS, SearchSynonyms.checked(repo.searchSynonyms()), MATCHER, Template.read(MATCHER));
    }

    static String json(final List<CatalogueRow> rows, final Function<String, About> about,
            final Function<String, List<String>> problems) {
        return rows.stream().map(row -> entry(row, about.apply(row.lesson().id()), problems.apply(row.lesson().id())))
                .collect(Collectors.joining(",\n", "{\"lessons\": [\n", "\n]}\n"));
    }

    private static String entry(final CatalogueRow row, final About about, final List<String> problems) {
        final String id = row.lesson().id();
        return "{" + field("id", id) + ", " + field("title", row.lesson().name()) + ", " + field("deck", id + ".html#1")
                + ", \"stageNumber\": " + row.stage().number() + ", " + field("stage", row.stage().title()) + ", "
                + field("question", Text.plain(row.stage().question())) + ", " + field("level", about.level()) + ", "
                + field("tools", Text.plain(row.cells().tools())) + ", "
                + field("about", Text.plain(row.cells().shows())) + ", \"problems\": ["
                + problems.stream().map(SearchIndex::quoted).collect(Collectors.joining(", ")) + "]}";
    }

    private static String field(final String name, final String value) {
        return quoted(name) + ": " + quoted(value);
    }

    /* The text as a JSON string. */
    static String quoted(final String text) {
        final StringBuilder json = new StringBuilder("\"");
        text.chars().forEach(c -> json.append(escaped((char) c)));
        return json.append('"').toString();
    }

    private static String escaped(final char c) {
        return switch (c) {
            case '"' -> "\\\"";
            case '\\' -> "\\\\";
            case '\n' -> "\\n";
            default -> c < ' ' ? String.format(Locale.ROOT, "\\u%04x", (int) c) : String.valueOf(c);
        };
    }
}
