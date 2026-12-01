package io.github.fiftieshousewife.undertest.lessons.checks;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
 * The README's "lessons" badge counts the lessons: every folder with a lesson.yaml. A README with no such badge is
 * left alone.
 */
final class LessonCount {

    static final String README = "README.md";

    private static final Pattern BADGE = Pattern.compile("img\\.shields\\.io/badge/lessons-(\\d+)-");

    private LessonCount() {
    }

    static List<Problem> check(final Path root, final List<Lesson> lessons) {
        final Path readme = root.resolve(README);
        if (!Files.isRegularFile(readme)) {
            return List.of();
        }
        final Matcher badge = BADGE.matcher(text(readme));
        if (!badge.find() || Integer.parseInt(badge.group(1)) == lessons.size()) {
            return List.of();
        }
        return List.of(new Problem(readme, "the lessons badge says " + badge.group(1) + ", but there are "
                + lessons.size() + " lessons; change both numbers in its line to " + lessons.size()));
    }

    private static String text(final Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException("could not read " + file, e);
        }
    }
}
