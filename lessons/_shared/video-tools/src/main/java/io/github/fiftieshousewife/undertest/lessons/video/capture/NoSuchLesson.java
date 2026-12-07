package io.github.fiftieshousewife.undertest.lessons.video.capture;

import java.io.Serial;

/*
 * A lesson named that isn't one. Its message is the whole story, so it carries no stack trace: the capture prints
 * one line saying what was named and where lessons are.
 */
final class NoSuchLesson extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    NoSuchLesson(final String lesson) {
        super("no lesson called " + TextLines.oneLine(lesson) + "; lessons are in lessons/<id>/", null, false, false);
    }

    /* Just the message, which is what the JVM prints for an exception main throws: one line, no class name. */
    @Override
    public String toString() {
        return getMessage();
    }
}
