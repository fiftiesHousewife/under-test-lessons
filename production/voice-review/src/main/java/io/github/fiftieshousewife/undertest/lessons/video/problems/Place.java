package io.github.fiftieshousewife.undertest.lessons.video.problems;

/* Where in the decks a problem is: the lesson, the slide's number counted from 1, and the slide's title. */
record Place(String lesson, int slide, String title) {

    String heading() {
        return lesson + ", slide " + slide + ": " + title;
    }
}
