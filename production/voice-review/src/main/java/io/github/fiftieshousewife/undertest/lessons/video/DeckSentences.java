package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/*
 * What the review set is built from: every sentence the decks say, with its lesson; the phrases review-set.txt asks
 * to hear, under their groups; and the best sentence to hear a phrase in: the shortest of a sensible length and, where
 * one exists, one in which the phrase doesn't follow "the", so the line tests the phrase rather than the article.
 */
final class DeckSentences {

    private static final int SENSIBLE_LENGTH = 40;
    private static final int TOO_SHORT = 999;

    /* A sentence a deck says, and its lesson. */
    record Said(String lesson, String sentence) {
    }

    /* A phrase review-set.txt asks to hear, under its group's heading. */
    record Wanted(String group, String phrase) {
    }

    private DeckSentences() {
    }

    /* Every sentence the decks say, the lessons in the order of their slide files' paths. */
    static List<Said> said(final Path root) {
        final List<Said> found = new ArrayList<>();
        for (final String slides : slideFiles(root)) {
            final String lesson = Path.of(slides).getName(1).toString();
            LessonLines.items(root, lesson).forEach(item -> found.add(new Said(lesson,
                    item.get("sentence").asString())));
        }
        return found;
    }

    static List<Wanted> wanted(final Path reviewSet) {
        final List<Wanted> found = new ArrayList<>();
        String group = null;
        for (final String raw : ReviewText.read(reviewSet).split("\n", -1)) {
            final String line = raw.strip();
            if (line.startsWith("## ")) {
                group = line.substring(3);
            } else if (!line.isEmpty() && !line.startsWith("#")) {
                found.add(new Wanted(group, line));
            }
        }
        return found;
    }

    static Optional<Said> best(final String phrase, final List<Said> said) {
        final Pattern whole = Pattern.compile("(?<![\\w-])" + Pattern.quote(phrase) + "(?![\\w-])",
                Pattern.UNICODE_CHARACTER_CLASS);
        final Pattern afterThe = Pattern.compile("\\b[Tt]he\\s+" + Pattern.quote(phrase) + "(?![\\w-])",
                Pattern.UNICODE_CHARACTER_CLASS);
        final Comparator<Said> better = Comparator.<Said>comparingInt(hit -> afterThe.matcher(hit.sentence()).find()
                ? 1 : 0).thenComparingInt(hit -> length(hit) > SENSIBLE_LENGTH ? length(hit) : TOO_SHORT);
        return said.stream().filter(hit -> whole.matcher(hit.sentence()).find())
                .reduce((first, next) -> better.compare(next, first) < 0 ? next : first);
    }

    /* A sentence's length in characters, as Python counts them. */
    static int length(final Said hit) {
        return hit.sentence().codePointCount(0, hit.sentence().length());
    }

    /* The slide files, as paths from the root ("lessons/<id>/media/<f>.slides.md"), sorted as text, none hidden. */
    private static List<String> slideFiles(final Path root) {
        try (Stream<Path> lessons = Files.list(root.resolve("lessons"))) {
            return lessons.map(lesson -> lesson.resolve("media")).filter(Files::isDirectory)
                    .flatMap(DeckSentences::slidesIn).map(file -> root.relativize(file).toString().replace('\\', '/'))
                    .filter(path -> !path.contains("/.")).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Stream<Path> slidesIn(final Path media) {
        try (Stream<Path> files = Files.list(media)) {
            return files.filter(file -> file.toString().endsWith(".slides.md")).toList().stream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
