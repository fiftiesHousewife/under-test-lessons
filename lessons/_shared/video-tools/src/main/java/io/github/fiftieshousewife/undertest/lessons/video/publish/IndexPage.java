package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/*
 * The index page: each group of the catalogue in order, numbered when it asks a question, with what the catalogue says
 * of it (its question, then its techniques, tools and references) and its lessons, each a link to its deck.
 */
final class IndexPage {

    private static final String SECTIONS = "__SECTIONS__";

    private IndexPage() {
    }

    static String page(final List<Group> groups) {
        final String sections = IntStream.range(0, groups.size()).mapToObj(i -> section(groups.get(i),
                (int) groups.subList(0, i + 1).stream().filter(group -> !group.said().isEmpty()).count()))
                .collect(Collectors.joining());
        final String template = Template.read("index.html");
        final int at = template.indexOf(SECTIONS);
        return template.substring(0, at) + sections + template.substring(at + SECTIONS.length());
    }

    private static String section(final Group group, final int stage) {
        final String heading = (group.said().isEmpty() ? "" : stage + ". ") + Html.escape(group.title());
        final List<String> said = group.said();
        final String about = IntStream.range(0, said.size()).mapToObj(i -> "<p class=\""
                + (i == 0 ? "question" : "kit") + "\">" + Html.inline(said.get(i)) + "</p>")
                .collect(Collectors.joining());
        final String items = group.lessons().stream().map(lesson -> "<li><a href=\"" + Html.escape(lesson.id())
                + ".html#1\">" + Html.escape(lesson.name()) + "</a></li>").collect(Collectors.joining());
        return "<h2>" + heading + "</h2>" + about + "<ol>" + items + "</ol>";
    }
}
