package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/*
 * Where the published site's sources are in the repository, and how they are read: as UTF-8, with every line ending
 * (a carriage return, a line feed, or both) read as a line feed, so a deck written on Windows publishes the same.
 */
final class Repo {

    private final Path root;

    Repo(final Path root) {
        this.root = root;
    }

    Path folder() {
        return root;
    }

    Path catalogue() {
        return root.resolve("lessons/CATALOGUE.md");
    }

    Path deck(final String lesson) {
        return root.resolve("lessons").resolve(lesson).resolve("media").resolve(lesson + ".deck.html");
    }

    Path voice(final String lesson) {
        return root.resolve("lessons").resolve(lesson).resolve("media").resolve(lesson + ".deck-voice");
    }

    Path lessonFile(final String lesson) {
        return root.resolve("lessons").resolve(lesson).resolve("lesson.yaml");
    }

    Path readme(final String lesson) {
        return root.resolve("lessons").resolve(lesson).resolve("README.md");
    }

    /* The asciinema player the decks share, published beside them. */
    Path vendor() {
        return root.resolve("lessons/_shared/slides/vendor");
    }

    /* The hand-drawn people the slides use; the index page shows one on each stage's card. */
    Path figures() {
        return root.resolve("lessons/_shared/slides/figures");
    }

    /* The few words the person on each stage's card says, where the stage's question is too long. */
    Path stageBubbles() {
        return root.resolve("lessons/_shared/stage-bubbles.txt");
    }

    /* The search's synonym groups, published beside its index. */
    Path searchSynonyms() {
        return root.resolve("lessons/_shared/search-synonyms.txt");
    }

    boolean hasDeck(final String lesson) {
        return Files.isRegularFile(deck(lesson));
    }

    /* A setting from gradle.properties, such as the lessons' repository address, or nothing. */
    String setting(final String name) {
        return lines(root.resolve("gradle.properties")).stream().filter(line -> line.startsWith(name + "="))
                .findFirst().map(line -> Text.strip(line.substring(name.length() + 1))).orElse("");
    }

    static List<String> lines(final Path file) {
        try {
            return Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static String text(final Path file) {
        try {
            return Files.readString(file).replace("\r\n", "\n").replace('\r', '\n');
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
