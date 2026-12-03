package io.github.fiftieshousewife.undertest.lessons.video;

import java.nio.file.Path;

/*
 * The files the voice review reads and writes, from the repository's root: the review's own folder in build (the
 * review set, its clips, the clips tried on the page and the saved answers), the pronunciation list, and the page.
 */
record ReviewFiles(Path root) {

    Path review() {
        return root.resolve("build/voice-review");
    }

    Path items() {
        return review().resolve("items.json");
    }

    Path results() {
        return review().resolve("results.json");
    }

    Path list() {
        return root.resolve("lessons/_shared/pronunciations.txt");
    }

    Path page() {
        return root.resolve("production/voice-review/page.html");
    }

    Path reviewSet() {
        return root.resolve("production/voice-review/review-set.txt");
    }

    /* What reads text files into WAV files, as the decks are voiced: speak-kokoro.py, in the voice's Python. */
    Path voicePython() {
        return root.resolve("build/voice/venv/bin/python");
    }

    Path speakScript() {
        return root.resolve("production/deck-voice/speak-kokoro.py");
    }
}
