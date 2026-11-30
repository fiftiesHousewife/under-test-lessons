package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.nio.file.Path;
import lombok.extern.slf4j.Slf4j;

/**
 * Gathers every lesson's slide deck into one folder for publishing, with an index page to work through them in order
 * and every lesson in one table. Entry point: {@code PublishDecks <root> <out folder>}.
 *
 * <p>The index follows the catalogue (lessons/CATALOGUE.md): its groups, and the built lessons in each, in order. Each
 * deck becomes {@code <out>/<lesson id>.html}, with its voice clips ({@code <lesson id>.deck-voice/}) beside it and
 * the asciinema player its live runs play in ({@code vendor/}), and gains series.js: its place in the series ("Lesson
 * 7 of 38 · a group"), links back to the index and on to the next lesson, and, while you listen, the next lesson
 * carries on when one ends. {@code lessons.html} lists every lesson by stage, question, tools and level, from the
 * catalogue, each lesson's lesson.yaml and its README. The decks in the repository are not changed.
 */
@Slf4j
public final class PublishDecks {

    private static final String USAGE = "usage: PublishDecks <root> <out folder>";

    private PublishDecks() {
    }

    /**
     * Writes the published site.
     *
     * @param args the repository root, and the folder to write into
     */
    public static void main(final String... args) {
        if (args.length < 2) {
            throw new IllegalArgumentException(USAGE);
        }
        final Path out = Path.of(args[1]);
        final int decks = new Site(new Repo(Path.of(args[0])), out).write();
        log.info("{} decks gathered into {}, in the catalogue's order, with every lesson in lessons.html", decks,
                out.toString().replace('\r', ' ').replace('\n', ' '));
    }
}
