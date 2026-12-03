package io.github.fiftieshousewife.undertest.lessons.video;

import java.nio.file.Path;

/* Voices a piece of text into a WAV file: words, words with /sounds/, or, when {@code sounds} is true, all sounds. */
@FunctionalInterface
interface Speaker {

    void speak(String text, boolean sounds, Path wav);
}
