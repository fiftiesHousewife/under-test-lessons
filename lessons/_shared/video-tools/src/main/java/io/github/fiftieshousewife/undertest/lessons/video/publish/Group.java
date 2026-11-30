package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.util.List;

/*
 * One of the catalogue's groups (a stage of the journey, or Start here): its title, what the catalogue says of it
 * before its lessons (the stage's question and why, then its techniques, tools and references, as markdown lines), and
 * its built lessons in order.
 */
record Group(String title, List<String> said, List<Lesson> lessons) {

    Group {
        said = List.copyOf(said);
        lessons = List.copyOf(lessons);
    }
}
