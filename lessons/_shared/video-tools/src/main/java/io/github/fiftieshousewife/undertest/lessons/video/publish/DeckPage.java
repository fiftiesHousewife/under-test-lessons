package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.regex.Pattern;

/*
 * A deck as it is published: links to other lessons' decks, which point at their files in the repository, point at
 * their published pages (<id>.html); the asciinema player, kept once in lessons/_shared/slides/vendor, is published
 * beside the decks (vendor/); and the deck gains series.js, with its place in the series and its neighbours.
 */
final class DeckPage {

    private static final Pattern DECK_LINK =
            Pattern.compile("href=\"\\.\\./\\.\\./([a-z0-9-]+)/media/\\1\\.deck\\.html");
    private static final String BODY_END = "</body>";

    private DeckPage() {
    }

    /* Where a deck sits: the lessons before and after it (empty for none), and its place, as its page shows it. */
    record Place(String previous, String next, String label) {
    }

    static String published(final String deck, final Place place) {
        final String page = DECK_LINK.matcher(deck).replaceAll("href=\"$1.html")
                .replace("\"../../_shared/slides/vendor/", "\"vendor/");
        final String tag = "<script src=\"series.js\" data-previous=\"" + Html.escape(place.previous())
                + "\" data-next=\"" + Html.escape(place.next()) + "\" data-place=\"" + Html.escape(place.label())
                + "\"></script>";
        final int end = page.indexOf(BODY_END);
        return end < 0 ? page : page.substring(0, end) + tag + page.substring(end);
    }

    /* Whether the published page plays live runs, and so needs the player beside it. */
    static boolean playsCasts(final String page) {
        return page.contains("\"vendor/asciinema-player/");
    }
}
