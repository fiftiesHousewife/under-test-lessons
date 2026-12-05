package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import static io.github.fiftieshousewife.undertest.lessons.video.pictures.InkSet.lessons;
import static io.github.fiftieshousewife.undertest.lessons.video.pictures.InkSet.people;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * Tests handing people out along the series: each lesson after the last, the same each time, neighbours apart where
 * there are people enough, and no two lessons with the same set.
 */
class CastSeriesTest {

    private static final Pattern MAGNIFIER_OR_GLOBE = Pattern.compile("(magnifier/why|globe/more)-\\d");

    @TempDir
    Path root;

    private Path ink;

    @BeforeEach
    void writeTheInkSet() throws IOException {
        ink = InkSet.write(root);
    }

    private Map<String, List<String>> series(final Map<String, List<String>> lessons) {
        return InkSet.series(ink, lessons);
    }

    @Test
    void aSeriesAlwaysShowsTheSamePeople() {
        final Map<String, List<String>> lessons = lessons(4, "magnifier", "globe");

        assertThat(series(lessons)).isEqualTo(series(lessons))
                .allSatisfy((lesson, chosen) -> assertThat(chosen).allMatch(
                        name -> MAGNIFIER_OR_GLOBE.matcher(name).matches()));
    }

    @Test
    void eachLessonStartsWithThePersonAfterTheLastOneTheLessonBeforeShowed() {
        final Map<String, List<String>> chosen = series(lessons(3, "globe", "globe"));

        assertThat(chosen.values()).containsExactly(List.of("globe/more-1", "globe/more-2"),
                List.of("globe/more-3", "globe/more-4"), List.of("globe/more-5", "globe/more-1"));
    }

    @Test
    void neighboursShareNobodyWhenThereArePeopleEnough() {
        final List<List<String>> chosen = List.copyOf(series(lessons(12, "magnifier", "globe", "globe")).values());

        assertThat(IntStream.range(1, chosen.size()).mapToObj(i -> List.of(chosen.get(i - 1), chosen.get(i))))
                .allSatisfy(pair -> assertThat(people(pair.get(0))).doesNotContainAnyElementsOf(people(pair.get(1))));
    }

    @Test
    void noTwoLessonsShowTheSameSetOfPeople() {
        final List<Set<String>> sets = series(lessons(15, "globe", "magnifier")).values().stream()
                .map(InkSet::people).toList();

        assertThat(sets).hasSize(15).doesNotHaveDuplicates();
    }

    @Test
    void aLessonWhoseSetIsTakenMovesOneGroupOn() {
        final Map<String, List<String>> chosen = series(Map.of("a", List.of("globe", "magnifier"),
                "b", List.of("globe", "globe", "globe", "globe"), "c", List.of("magnifier", "magnifier"),
                "d", List.of("globe", "magnifier")));

        assertAll(
                () -> assertThat(chosen.get("a")).containsExactly("globe/more-1", "magnifier/why-1"),
                () -> assertThat(chosen.get("d")).containsExactly("globe/more-2", "magnifier/why-1"));
    }

    @Test
    void aSeriesWithMoreLessonsThanSetsOfPeopleIsRefused() {
        final Map<String, List<String>> six = lessons(6, "globe");

        assertThatThrownBy(() -> series(six)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("lesson-f");
    }
}
