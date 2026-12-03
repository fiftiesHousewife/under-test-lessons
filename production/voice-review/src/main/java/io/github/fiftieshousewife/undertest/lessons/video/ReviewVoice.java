package io.github.fiftieshousewife.undertest.lessons.video;

import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 * Voices what the page asks to hear: words, words with /sounds/, or all sounds between slashes, where ‖ is a pause.
 * Each part between pauses is voiced on its own, and the parts are joined with 0.4 seconds of silence, as the decks
 * make [pause 400ms], so what is heard here is what the deck will say.
 */
final class ReviewVoice {

    static final String PAUSE_MARK = "‖";
    private static final double PAUSE_SECONDS = 0.4;

    private final Speaker speaker;

    ReviewVoice(final Speaker speaker) {
        this.speaker = speaker;
    }

    void voice(final String text, final Path out) {
        final boolean sounds = text.startsWith("/") && text.endsWith("/");
        final List<String> parts = Arrays.stream((sounds ? withoutSlashes(text) : text).split(PAUSE_MARK, -1))
                .map(String::strip).filter(part -> !part.isEmpty()).toList();
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("there is nothing to voice");
        }
        final List<WavFile> spoken = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
            final Path part = out.resolveSibling(out.getFileName() + ".part" + (i + 1) + ".wav");
            speaker.speak(parts.get(i), sounds, part);
            spoken.add(WavFile.read(part));
            ReviewText.delete(part);
        }
        joined(spoken).write(out);
    }

    private static WavFile joined(final List<WavFile> spoken) {
        final WavFile first = spoken.getFirst();
        final ByteArrayOutputStream joined = new ByteArrayOutputStream();
        for (int i = 0; i < spoken.size(); i++) {
            if (i > 0) {
                joined.writeBytes(first.silence(PAUSE_SECONDS).samples());
            }
            joined.writeBytes(spoken.get(i).samples());
        }
        return new WavFile(first.sampleRate(), first.channels(), joined.toByteArray());
    }

    /* The text without the slashes at either end, as Python's {@code text.strip("/")}. */
    private static String withoutSlashes(final String text) {
        int start = 0;
        int end = text.length();
        while (start < end && text.charAt(start) == '/') {
            start++;
        }
        while (end > start && text.charAt(end - 1) == '/') {
            end--;
        }
        return text.substring(start, end);
    }
}
