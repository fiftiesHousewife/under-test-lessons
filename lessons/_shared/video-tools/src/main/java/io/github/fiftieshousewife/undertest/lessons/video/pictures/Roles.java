package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import java.util.Map;
import java.util.Set;

/*
 * Which kind of figure each picture gets, and the words in its bubble. The shared slides' pictures each have their own
 * kind; any other picture gets the example kind if it shows an example, or the explaining one. Several people can
 * stand for each kind (figures/<kind>-<number>.svg). The words are a few, on two
 * short lines at most, saying what the slide is about; a picture with none has no bubble.
 */
final class Roles {

    private static final Map<String, String> FIGURES = Map.ofEntries(Map.entry("scales", "compare"),
            Map.entry("magnifier", "why"), Map.entry("checklist", "why"), Map.entry("robot", "how"),
            Map.entry("blocks", "build"), Map.entry("map", "when"), Map.entry("book", "history"),
            Map.entry("globe", "more"), Map.entry("terminal", "explaining"), Map.entry("boundary", "idea"),
            Map.entry("coverage", "why"));
    private static final Set<String> EXAMPLES = Set.of("basket", "statement", "pizza", "tag");
    private static final Map<String, String> BUBBLE_WORDS = Map.ofEntries(Map.entry("bug", "Caught it!"),
            Map.entry("basket", "5% off\nover £50"), Map.entry("boundary", "≥ or >?"),
            Map.entry("scales", "Weak or\nstrong?"), Map.entry("coverage", "100%...\nso what?"),
            Map.entry("robot", "Plant a bug,\nrun the tests"), Map.entry("blocks", "One plugin,\nevery module"),
            Map.entry("map", "Where do\nI start?"), Map.entry("book", "Since\nwhen?"), Map.entry("globe", "Read\nmore"),
            Map.entry("magnifier", "Why does\nit matter?"), Map.entry("checklist", "Why does\nit matter?"),
            Map.entry("statement", "Same output\nas today?"), Map.entry("pizza", "Fair\nshares?"),
            Map.entry("tag", "20% VAT"), Map.entry("camera", "Snapshot!"), Map.entry("dice", "Any input"),
            Map.entry("table", "Every case"), Map.entry("layers", "No\nshortcuts!"), Map.entry("plug", "Pass it in"),
            Map.entry("braces", "{ JSON }"), Map.entry("door", "201?"), Map.entry("queue", "Delivered?"),
            Map.entry("folders", "Grouped"), Map.entry("twins", "Old = new?"), Map.entry("switch", "On or off?"),
            Map.entry("files", "File in,\nfile out"), Map.entry("server", "Wired\nright?"),
            Map.entry("database", "Real\nPostgreSQL"), Map.entry("changelog", "Every\nchange"),
            Map.entry("terminal", "Watch\nthis"));

    private Roles() {
    }

    /* The kind of figure a picture of this name gets, by its file name without .svg. */
    static String figure(final String picture) {
        return FIGURES.getOrDefault(picture, EXAMPLES.contains(picture) ? "example" : "explaining");
    }

    /* The words in the picture's bubble, a line feed between its lines; empty for a picture with no bubble. */
    static String words(final String picture) {
        return BUBBLE_WORDS.getOrDefault(picture, "");
    }
}
