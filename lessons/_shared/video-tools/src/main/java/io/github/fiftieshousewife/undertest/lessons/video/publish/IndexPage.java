package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/*
 * The index page: the journey's stages on one screen, a card each with its number, name, question and how many lessons
 * it has. A card opens a lightbox with what the catalogue says of the stage and its lessons, each a link to its deck.
 * A group that asks no question ("Start here") becomes a link in the header. The header also holds the search
 * (SearchIndex): a reader describes a problem, and the lessons that fit open in a panel over the stages, or, where
 * none does, a line pointing at the stages.
 */
final class IndexPage {

    private static final String LOOKING_AHEAD = "Looking ahead";

    private IndexPage() {
    }

    static String page(final List<Group> groups) {
        final List<Group> stages = stages(groups);
        final String start = groups.stream().filter(group -> group.said().isEmpty())
                .flatMap(group -> group.lessons().stream()).map(IndexPage::startLink).collect(Collectors.joining());
        return Template.read("index.html").replace("__STAGE_COUNT__", String.valueOf(stages.size()))
                .replace("__START__", start).replace("__CARDS__", numbered(stages, IndexPage::card))
                .replace("__DIALOGS__", numbered(stages, IndexPage::dialog));
    }

    /* The groups that ask a question, each a stage of the journey. */
    static List<Group> stages(final List<Group> groups) {
        return groups.stream().filter(group -> !group.said().isEmpty()).toList();
    }

    private static String numbered(final List<Group> stages, final BiFunction<Group, Integer, String> render) {
        return IntStream.range(0, stages.size()).mapToObj(i -> render.apply(stages.get(i), i + 1))
                .collect(Collectors.joining());
    }

    private static String card(final Group stage, final int number) {
        final int lessons = stage.lessons().size();
        return "<li><button class=\"stage" + (LOOKING_AHEAD.equals(stage.title()) ? " ahead" : "")
                + "\" data-open=\"stage-" + number + "\"><span class=\"number\">" + number
                + "</span><span class=\"name\">" + Html.escape(stage.title()) + "</span><span class=\"question\">"
                + Html.inline(question(stage)) + "</span>" + figure(number) + "<span class=\"count\">" + lessons
                + (lessons == 1 ? " lesson" : " lessons") + "</span></button></li>";
    }

    /* The stage's person, saying its question (StagePictures). */
    private static String figure(final int number) {
        return "<img class=\"figure\" src=\"" + StagePictures.path(number) + "\" alt=\"\">";
    }

    private static String dialog(final Group stage, final int number) {
        final String kit = stage.said().stream().skip(1).map(line -> "<p class=\"kit\">" + Html.inline(line) + "</p>")
                .collect(Collectors.joining());
        final String[] parts = parts(stage);
        return "<dialog id=\"stage-" + number + "\"><form method=\"dialog\">"
                + "<button class=\"close\" aria-label=\"Close\">&times;</button></form><h2>" + number + ". "
                + Html.escape(stage.title()) + "</h2><p class=\"question\">" + Html.inline(parts[0]) + "</p><p>"
                + Html.inline(parts[1]) + "</p><ul>" + lessonLinks(stage) + "</ul>" + kit + "</dialog>";
    }

    /* A stage's question, in markdown. */
    static String question(final Group stage) {
        return parts(stage)[0];
    }

    /* A stage's first line, "**question** what it means", as its question and the rest. */
    private static String[] parts(final Group stage) {
        final String first = stage.said().getFirst().strip();
        final int end = first.indexOf("**", 2);
        return first.startsWith("**") && end > 0
                ? new String[] {first.substring(2, end), first.substring(end + 2).strip()}
                : new String[] {first, ""};
    }

    private static String lessonLinks(final Group stage) {
        return stage.lessons().stream().map(lesson -> "<li><a href=\"" + Html.escape(lesson.id()) + ".html#1\">"
                + Html.escape(lesson.name()) + "</a></li>").collect(Collectors.joining());
    }

    private static String startLink(final Lesson lesson) {
        return "<a href=\"" + Html.escape(lesson.id()) + ".html#1\">Start here: " + Html.escape(lesson.name()) + "</a>";
    }
}
