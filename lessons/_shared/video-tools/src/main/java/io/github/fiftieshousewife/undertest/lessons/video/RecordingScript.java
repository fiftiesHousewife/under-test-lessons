package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;
import lombok.extern.slf4j.Slf4j;

/**
 * A printable script for a person to voice a lesson's deck, where no speech engine runs: one entry per clip, with the
 * file to save it as, how long it takes at the decks' pace, the slide's title, the words with their pauses as
 * directions, and hints from the pronunciation list. Entry point: {@code RecordingScript <root> <lesson> [missing]},
 * which writes {@code build/recording-scripts/<lesson>.html}; with {@code missing}, only the slides with no clip yet.
 * In place of the lesson, {@code --branding} writes {@code branding.html}: the script for a company's own opening and
 * closing slides, from the branding folder the build names, whose recordings are kept in its {@code voice/}.
 */
@Slf4j
public final class RecordingScript {

    private RecordingScript() {
    }

    /* What a script lists: its title, the folder its clips are saved in, and the clips. */
    record Script(String title, Path folder, List<Clip> clips) {
    }

    /* One clip: the slide's title, its words, and its reading hints (already HTML). */
    record Clip(String title, Spoken words, List<String> hints) {

        static Clip of(final String title, final Spoken words, final Pronunciation pronunciation) {
            return new Clip(title, words, Pronunciation.hints(pronunciation.used(words.written())));
        }
    }

    public static void main(final String... args) {
        if (args.length < 2 || args[1].isBlank()) {
            throw new IllegalArgumentException("usage: RecordingScript <root> <lesson|" + CompanyDeck.SCRIPT
                    + "> [missing]; name the lesson with -Plesson=<id>, or -Pbranding=true for your own slides");
        }
        final Path root = Path.of(args[0]);
        final String name = CompanyDeck.SCRIPT.equals(args[1]) ? "branding" : new Media(root, args[1]).safeLesson();
        final Script script = chosen(root, args[1]);
        final boolean missingOnly = args.length > 2 && "missing".equals(args[2]);
        final int entries = write(script, missingOnly, root.resolve("build/recording-scripts").resolve(name + ".html"));
        log.info("{}: recording script with {} clip(s) written to build/recording-scripts/{}.html", name, entries,
                name);
    }

    /* The company's script where {@code which} is {@code --branding}, else the lesson's. */
    private static Script chosen(final Path root, final String which) {
        return CompanyDeck.SCRIPT.equals(which) ? CompanyDeck.recordingScript(root) : script(new Media(root, which));
    }

    /* A lesson's script: every slide of its deck. */
    static Script script(final Media media) {
        final List<Spoken> slides = DeckVoice.spoken(media);
        final List<String> titles = DeckVoice.titles(media);
        final Pronunciation pronunciation = DeckVoice.pronunciation(media);
        return new Script(SlideDeck.title(media), media.file(DeckVoice.FOLDER), IntStream.range(0, slides.size())
                .mapToObj(i -> Clip.of(i < titles.size() ? titles.get(i) : "", slides.get(i), pronunciation))
                .toList());
    }

    /* Writes the script to {@code page}; returns how many clips it lists. */
    static int write(final Script script, final boolean missingOnly, final Path page) {
        final StringBuilder html = new StringBuilder(heading(script));
        int entries = 0;
        for (int i = 0; i < script.clips().size(); i++) {
            final Clip clip = script.clips().get(i);
            if (!missingOnly || DeckVoice.clips(script.folder(), clip.words()).isEmpty()) {
                html.append(entry((i + 1) + ". " + clip.title(), clip));
                entries++;
            }
        }
        html.append(entries == 0 ? "<p>Every slide has its clip: there is nothing to record.</p>" : "")
                .append("</body></html>\n");
        save(page, html);
        return entries;
    }

    private static void save(final Path page, final CharSequence html) {
        try {
            final Path pages = page.toAbsolutePath().getParent();
            if (pages != null) {
                Files.createDirectories(pages);
            }
            Files.writeString(page, html);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* The page's head, title and how to record. */
    private static String heading(final Script script) {
        final String title = SlideHtml.escape(script.title());
        return "<!doctype html><html lang=\"en\"><head><meta charset=\"utf-8\"><title>Recording script: " + title
                + "</title><style>body{font:16px/1.5 sans-serif;max-width:46em;margin:2em auto;padding:0 1em}"
                + ".clip{border-top:1px solid #999;padding:.6em 0;break-inside:avoid}"
                + ".file{font-family:monospace}.words{font-size:1.2em}.pause{color:#666;font-style:italic}"
                + ".hints{color:#444}</style></head><body><h1>Recording script: " + title + "</h1><p>Record each clip"
                + " in one take, the same person, microphone and room throughout; trim the silence from both ends, and"
                + " level the loudness to about −16 LUFS. Save it in <span class=\"file\">"
                + SlideHtml.escape(String.valueOf(script.folder().getFileName())) + "/</span> under the name shown, as"
                + " .m4a, .wav or .mp3.</p>";
    }

    /* One clip to record: its label, file name, how long it takes at the decks' pace, words, and reading hints. */
    private static String entry(final String label, final Clip clip) {
        final Spoken slide = clip.words();
        final List<String> hints = clip.hints();
        return "<div class=\"clip\"><p><b>" + SlideHtml.escape(label) + "</b> · save as <span"
                + " class=\"file\">" + slide.clipStem() + ".m4a</span> · about "
                + Math.round(Pauses.spokenSeconds(slide.written())) + " seconds</p><p class=\"words\">"
                + SlideHtml.withPauseDirections(slide.written()) + "</p>"
                + (hints.isEmpty() ? "" : "<p class=\"hints\">" + String.join(" · ", hints) + "</p>")
                + "</div>";
    }
}
