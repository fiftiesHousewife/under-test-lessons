package io.github.fiftieshousewife.undertest.lessons.video;

import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/*
 * Where a lesson's narration is written, as the voice review reads and changes it: the slides' {@code Say:}
 * paragraphs, then the scenes' numbered lines. Each file comes with the shape of its paragraphs (the lead, such as
 * "Say: " or "1. ", then the words, up to a blank line or the next paragraph) and the indent its later lines take.
 */
record LessonParagraphs(Path file, Pattern shape, String indent) {

    static final Pattern SAY = Pattern.compile("^(Say: )(.*?)(?=\\n\\S|\\n\\n|\\z)",
            Pattern.DOTALL | Pattern.MULTILINE | Pattern.UNICODE_CHARACTER_CLASS);
    static final Pattern SCENE = Pattern.compile("^(\\d+\\. )(.*?)(?=\\n\\d+\\. |\\n\\n|\\z)",
            Pattern.DOTALL | Pattern.MULTILINE | Pattern.UNICODE_CHARACTER_CLASS);

    static List<LessonParagraphs> of(final Path root, final String lesson) {
        return List.of(new LessonParagraphs(slides(root, lesson), SAY, "  "),
                new LessonParagraphs(scenes(root, lesson), SCENE, "   "));
    }

    static Path slides(final Path root, final String lesson) {
        return media(root, lesson).resolve(lesson + ".slides.md");
    }

    static Path scenes(final Path root, final String lesson) {
        return media(root, lesson).resolve(lesson + ".narration.md");
    }

    private static Path media(final Path root, final String lesson) {
        return root.resolve("lessons").resolve(lesson).resolve("media");
    }
}
