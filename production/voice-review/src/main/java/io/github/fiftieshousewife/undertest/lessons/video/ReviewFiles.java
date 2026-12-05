package io.github.fiftieshousewife.undertest.lessons.video;

import java.nio.file.Path;
import java.util.Locale;

/*
 * The files the voice review reads and writes, from the repository's root: the review's own folder in build (the
 * review set, its clips, the clips tried on the page and the saved answers), the pronunciation list, the page, and
 * the problems found reviewing the decks, kept in the repository so they can be worked through later.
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

    Path problems() {
        return root.resolve("review/problems.md");
    }

    Path page() {
        return root.resolve("production/voice-review/page.html");
    }

    Path reviewSet() {
        return root.resolve("production/voice-review/review-set.txt");
    }

    /* What reads text files into WAV files, as the decks are voiced: speak-kokoro.py, in the voice's Python. */
    Path voicePython() {
        return venvPython(root.resolve("build/voice/venv"), System.getProperty("os.name"));
    }

    /* A Python environment's own Python: Scripts\python.exe on Windows, bin/python elsewhere. */
    static Path venvPython(final Path venv, final String system) {
        return system.toLowerCase(Locale.ROOT).contains("windows") ? venv.resolve("Scripts").resolve("python.exe")
                : venv.resolve("bin").resolve("python");
    }

    Path speakScript() {
        return root.resolve("production/deck-voice/speak-kokoro.py");
    }
}
