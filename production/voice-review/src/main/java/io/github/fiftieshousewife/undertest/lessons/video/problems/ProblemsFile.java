package io.github.fiftieshousewife.undertest.lessons.video.problems;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * review/problems.md, the open list of problems found reviewing the decks, in a form a person reads and the review
 * writes back: under "Open" and "Fixed, to check", one heading per problem naming its lesson, slide and title, then
 * its Note, Said and, once fixed, Fix lines. A line it can't place stops the reading, so a hand edit can't be lost.
 */
final class ProblemsFile {

    static final String INTRO = """
            # Problems found in review

            The decks' Problem button writes here, while the voice review runs
            (`./gradlew :production:voice-review:reviewVoice`): each problem names its lesson and slide, the sentence
            the voice was saying, and the note typed. Fixing one moves it to "Fixed, to check" with a Fix line saying
            what changed; the deck's Check fixes button then plays those slides again, to accept each fix, which
            deletes it, or to reopen it. Git keeps what has gone.
            """;
    private static final String OPEN = "## Open";
    private static final String TO_CHECK = "## Fixed, to check";
    private static final Pattern HEADING = Pattern.compile("^### ([a-z0-9-]+), slide (\\d+):\\s?(.*)$");
    private static final Pattern FIELD = Pattern.compile("^(Note|Said|Fix): ?(.*)$");

    private ProblemsFile() {
    }

    static String text(final Problems problems) {
        final StringBuilder text = new StringBuilder(INTRO).append('\n').append(OPEN).append('\n');
        problems.open().forEach(problem -> entry(text, problem).append('\n'));
        text.append('\n').append(TO_CHECK).append('\n');
        problems.toCheck().forEach(fixed -> entry(text, fixed.problem()).append("\nFix: ").append(fixed.fix())
                .append('\n'));
        return text.toString();
    }

    static Problems read(final String text) {
        final Reading reading = new Reading();
        final String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            reading.line(lines[i].strip(), i + 1);
        }
        return reading.done();
    }

    private static StringBuilder entry(final StringBuilder text, final Problem problem) {
        text.append("\n### ").append(problem.place().heading()).append("\nNote: ").append(problem.note());
        return problem.said().isEmpty() ? text : text.append("\nSaid: ").append(problem.said());
    }

    /* The reading so far: which list it is in, and the problem whose lines come next. */
    private static final class Reading {

        private final List<Problem> open = new ArrayList<>();
        private final List<Fixed> toCheck = new ArrayList<>();
        private boolean checking;
        private Place place;
        private String said = "";
        private String note = "";
        private String fix = "";

        void line(final String line, final int number) {
            if (OPEN.equals(line) || TO_CHECK.equals(line)) {
                finish();
                checking = TO_CHECK.equals(line);
                return;
            }
            final Matcher heading = HEADING.matcher(line);
            if (heading.matches()) {
                finish();
                place = new Place(heading.group(1), Integer.parseInt(heading.group(2)), heading.group(3));
            } else if (place != null) {
                field(line, number);
            }
        }

        Problems done() {
            finish();
            return new Problems(open, toCheck);
        }

        private void field(final String line, final int number) {
            final Matcher field = FIELD.matcher(line);
            if (field.matches()) {
                set(field.group(1), field.group(2));
            } else if (!line.isEmpty()) {
                throw new IllegalStateException("review/problems.md line " + number + " is not a Note, Said or Fix"
                        + " line: " + line);
            }
        }

        private void set(final String name, final String value) {
            switch (name) {
                case "Note" -> note = value;
                case "Said" -> said = value;
                default -> fix = value;
            }
        }

        private void finish() {
            if (place != null) {
                final Problem problem = new Problem(place, said, note);
                if (checking) {
                    toCheck.add(new Fixed(problem, fix));
                } else {
                    open.add(problem);
                }
            }
            place = null;
            said = "";
            note = "";
            fix = "";
        }
    }
}
