package io.github.fiftieshousewife.undertest.lessons.video;

/* Turns words into the sounds the voice gives them, stress marked (ˈ, ˌ): the Kokoro voice's own, or a stand-in. */
@FunctionalInterface
interface Phonemizer {

    String phonemize(String words);
}
