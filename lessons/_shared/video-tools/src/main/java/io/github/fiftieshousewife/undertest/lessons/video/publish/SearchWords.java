package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/*
 * What the search matches a lesson by from its own files: its level, its toolkit techniques as plain words (the ids in
 * lesson.yaml's "techniques: [a-b, c]", hyphens as spaces, so "property-based-testing" is found as "property based
 * testing"), and the problems it solves. A missing lesson.yaml gives no techniques.
 */
record SearchWords(String level, String techniques, List<String> problems) {

    private static final String KEY = "techniques:";

    SearchWords {
        problems = List.copyOf(problems);
    }

    static SearchWords of(final Repo repo, final String lesson) {
        return new SearchWords(About.of(repo, lesson).level(), techniques(repo, lesson),
                ProblemSentences.of(repo, lesson));
    }

    private static String techniques(final Repo repo, final String lesson) {
        if (!Files.exists(repo.lessonFile(lesson))) {
            return "";
        }
        return Repo.lines(repo.lessonFile(lesson)).stream().filter(line -> line.startsWith(KEY)).findFirst()
                .map(line -> Arrays.stream(Text.strip(Text.strip(line.substring(KEY.length())), "[]").split(",", -1))
                        .map(Text::strip).filter(id -> !id.isEmpty()).map(id -> id.replace('-', ' '))
                        .collect(Collectors.joining(", ")))
                .orElse("");
    }
}
