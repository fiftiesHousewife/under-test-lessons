package io.github.fiftieshousewife.undertest.lessons.video.problems;

/*
 * A problem a person found reviewing a deck: the slide it is on, the sentence the voice was saying when they pressed
 * Problem (empty if the voice wasn't playing), and their note, which may be empty too.
 */
record Problem(Place place, String said, String note) {
}
