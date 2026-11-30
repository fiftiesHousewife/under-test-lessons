package io.github.fiftieshousewife.undertest.lessons.video.publish;

/* A built lesson's row in the catalogue, under the stage it first appears in. */
record CatalogueRow(Stage stage, Lesson lesson, Cells cells) {

    /* A stage: its number (0 for a group with no question, such as Start here), its title and its question. */
    record Stage(int number, String title, String question) {
    }

    /* What the row says the lesson shows, and its tools, as markdown. */
    record Cells(String shows, String tools) {
    }
}
