package io.github.fiftieshousewife.undertest.lessons.video.maps;

/** One part of the system a test map draws: its id in the map file, its kind, and the words drawn on it. */
public record Part(String id, Kind kind, Label label) {

    /** The words on a part: its name, and a short line under it saying what it does (empty for none). */
    public record Label(String name, String note) {
    }
}
