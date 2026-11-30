package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * The catalogue's groups, in order, each with its built lessons: a lesson listed in more than one group belongs to the
 * first, and a group with no built lesson is left out. What a group says is each bold line that ends its bold words
 * with a question mark or a colon, before the group's first lesson.
 */
final class CatalogueGroups {

    static final Pattern HEADING = Pattern.compile("## (.+)", Pattern.UNIX_LINES);
    static final Pattern ROW = Pattern.compile("\\| \\[([^\\]]+)\\]\\(([a-z0-9-]+)/README\\.md\\)");
    private static final Pattern SAID = Pattern.compile("\\*\\*[^*]+(\\?|:)\\*\\*");

    private final List<Draft> groups = new ArrayList<>();

    private CatalogueGroups() {
    }

    /* The groups in the catalogue's lines, with only the lessons that have a deck. */
    static List<Group> of(final List<String> catalogue, final Predicate<String> hasDeck) {
        final CatalogueGroups read = new CatalogueGroups();
        catalogue.forEach(read::read);
        return read.built(hasDeck);
    }

    private void read(final String line) {
        final Matcher heading = HEADING.matcher(line);
        if (heading.matches()) {
            groups.add(new Draft(Text.strip(heading.group(1))));
        } else if (!groups.isEmpty()) {
            say(groups.getLast(), line);
        }
    }

    private static void say(final Draft current, final String line) {
        if (current.lessons.isEmpty() && SAID.matcher(line).lookingAt()) {
            current.said.add(Text.strip(line));
        }
        final Matcher row = ROW.matcher(line);
        if (row.lookingAt()) {
            current.lessons.add(new Lesson(row.group(2), row.group(1)));
        }
    }

    private List<Group> built(final Predicate<String> hasDeck) {
        final Set<String> seen = new HashSet<>();
        final List<Group> built = new ArrayList<>();
        for (final Draft group : groups) {
            final List<Lesson> fresh = group.lessons.stream()
                    .filter(lesson -> !seen.contains(lesson.id()) && hasDeck.test(lesson.id())).toList();
            fresh.forEach(lesson -> seen.add(lesson.id()));
            if (!fresh.isEmpty()) {
                built.add(new Group(group.title, group.said, fresh));
            }
        }
        return built;
    }

    private static final class Draft {

        private final String title;
        private final List<String> said = new ArrayList<>();
        private final List<Lesson> lessons = new ArrayList<>();

        Draft(final String title) {
            this.title = title;
        }
    }
}
