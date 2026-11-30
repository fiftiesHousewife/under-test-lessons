package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * A run as an asciicast (version 2, asciinema's format), so a deck can play it as it happened: a header, the command,
 * then each line the viewer sees at the time it appeared. A kept line takes the time of the first printed line, after
 * the last one matched, that reads the same once cleaned, or of which one starts the other; each line is a hundredth
 * of a second after the one before at least, and the decks shorten long waits when they play it. Passed is coloured
 * green, failed red, skipped yellow, and the summary line is bold, as a terminal shows them.
 */
final class Asciicast {

    private static final int MIN_WIDTH = 80;
    private static final int MAX_WIDTH = 160;
    private static final int MAX_HEIGHT = 36;
    private static final double STEP = 0.01;
    private static final String END = "\r\n";
    private static final List<Pattern> WORDS = List.of(Pattern.compile("(?U)\\bPASSED\\b"),
            Pattern.compile("(?U)\\bFAILED\\b"), Pattern.compile("(?U)\\bSKIPPED\\b"));
    private static final List<String> COLOURS = List.of("32", "31", "33");
    private static final Pattern SUMMARY = Pattern.compile("(?U)^(All \\d+ tests? passed\\.|\\d+ tests? passed\\."
            + "|\\d+ of \\d+ tests? passed.*|\\d+ tests? completed, \\d+ failed.*|No tests ran.*)$");

    private final CleanOutput cleaner;

    Asciicast(final CleanOutput cleaner) {
        this.cleaner = cleaner;
    }

    /* The cast of a command whose kept output is {@code output}, from what it printed and when ({@code timed}). */
    String of(final String command, final String output, final List<TimedLine> timed) {
        final List<TimedLine> printed = timed.stream()
                .map(line -> new TimedLine(line.seconds(), cleaner.clean(line.text()))).toList();
        final List<String> lines = TextLines.split(output);
        final List<String> events = new ArrayList<>(List.of(event(0.0, "$ " + command + END)));
        double seconds = 0.0;
        int at = 0;
        for (final String line : lines) {
            final int found = firstMatch(printed, at, line);
            if (found >= 0) {
                seconds = Math.max(seconds, printed.get(found).seconds());
                at = found + 1;
            }
            events.add(event(Json.thousandths(seconds + STEP * events.size()), coloured(line) + END));
        }
        return header(command, lines) + "\n" + String.join("\n", events) + "\n";
    }

    private static int firstMatch(final List<TimedLine> printed, final int from, final String line) {
        for (int k = from; k < printed.size(); k++) {
            if (readsAs(printed.get(k).text(), line)) {
                return k;
            }
        }
        return -1;
    }

    /* A printed line, cleaned, that reads as the kept line: the same, or one starts the other. */
    private static boolean readsAs(final String printed, final String line) {
        return !printed.isEmpty() && (printed.equals(line) || line.startsWith(printed) || printed.startsWith(line));
    }

    private static String header(final String command, final List<String> lines) {
        final int longest = lines.stream().mapToInt(TextLines::length).max().orElse(MIN_WIDTH);
        final int width = Math.min(MAX_WIDTH, Math.max(MIN_WIDTH, longest + 2));
        final int height = Math.min(MAX_HEIGHT, lines.size() + 3);
        return "{\"version\": 2, \"width\": " + width + ", \"height\": " + height
                + ", \"env\": {\"TERM\": \"xterm-256color\"}, \"title\": " + Json.string(command) + "}";
    }

    private static String event(final double seconds, final String text) {
        return "[" + Json.number(seconds) + ", \"o\", " + Json.string(text) + "]";
    }

    /* A line as a terminal colours it: passed green, failed red, skipped yellow, and the summary in bold. */
    static String coloured(final String line) {
        String result = line;
        for (int i = 0; i < WORDS.size(); i++) {
            final String colour = COLOURS.get(i);
            result = WORDS.get(i).matcher(result).replaceAll(
                    word -> Matcher.quoteReplacement("\u001b[" + colour + "m" + word.group() + "\u001b[0m"));
        }
        return SUMMARY.matcher(result).find() ? "\u001b[1m" + result + "\u001b[0m" : result;
    }
}
