package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/*
 * Text files as the voice review reads and writes them: UTF-8, read and written whole, with \n line endings, whatever
 * line endings a checkout gave them (as Python reads text).
 */
final class ReviewText {

    private static final Pattern WHITESPACE = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);

    private ReviewText() {
    }

    static String read(final Path file) {
        try {
            return Files.readString(file).replace("\r\n", "\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static void write(final Path file, final String text) {
        try {
            Files.writeString(file, text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static void delete(final Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* The text's words, split at any run of white space, with none empty: Python's {@code str.split()}. */
    static String[] words(final String text) {
        final String stripped = text.strip();
        return stripped.isEmpty() ? new String[0] : WHITESPACE.split(stripped);
    }

    /* The text with every run of white space made one space, and none at either end. */
    static String flat(final String text) {
        return WHITESPACE.matcher(text).replaceAll(" ").strip();
    }

    /* The text on one line, as it is logged, so a log line can't be split in two. */
    static String oneLine(final String text) {
        return text.replace('\r', ' ').replace('\n', ' ');
    }

    /* The text without the newlines at its end. */
    static String withoutTrailingNewlines(final String text) {
        int end = text.length();
        while (end > 0 && text.charAt(end - 1) == '\n') {
            end--;
        }
        return text.substring(0, end);
    }
}
