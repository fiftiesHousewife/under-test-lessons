package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/* Tests choosing the people a lesson's deck shows: stable for a lesson, different across lessons, none twice. */
class CastTest {

    @TempDir
    Path root;

    private Path ink;

    @BeforeEach
    void writeTheInkSet() throws IOException {
        ink = Files.createDirectories(root.resolve("ink"));
        for (final String picture : List.of("magnifier", "coverage", "globe", "plain")) {
            Files.writeString(ink.resolve(picture + ".svg"), "<svg/>");
        }
        for (final String picture : List.of("magnifier", "coverage")) {
            drawings(picture, "why", 3);
        }
        drawings("globe", "more", 5);
    }

    private void drawings(final String picture, final String kind, final int people) throws IOException {
        final Path folder = Files.createDirectories(ink.resolve(picture));
        for (int i = 1; i <= people; i++) {
            Files.writeString(folder.resolve(kind + "-" + i + ".svg"), "<svg/>");
        }
    }

    private List<String> choose(final String lesson, final String... pictures) {
        return Cast.choose(lesson, List.of(pictures), List.of(ink));
    }

    @Test
    void aLessonAlwaysShowsTheSamePeople() {
        assertThat(choose("nested-tests", "magnifier", "globe")).isEqualTo(choose("nested-tests", "magnifier", "globe"))
                .allMatch(name -> name.matches("(magnifier/why|globe/more)-\\d"));
    }

    @Test
    void lessonsShowDifferentPeople() {
        final Set<String> shown = IntStream.range(0, 20).mapToObj(i -> choose("lesson-" + i, "globe").getFirst())
                .collect(Collectors.toSet());

        assertThat(shown).hasSizeGreaterThan(2);
    }

    @Test
    void aDeckShowsNobodyTwiceWhileThereIsAnyoneElse() {
        final List<String> chosen = choose("boundary-tests", "magnifier", "coverage", "magnifier", "coverage");
        final List<String> people = chosen.stream().map(name -> name.substring(name.indexOf('/') + 1)).toList();

        assertAll(
                () -> assertThat(people.subList(0, 3)).doesNotHaveDuplicates(),
                () -> assertThat(people.get(3)).isIn(people.subList(0, 3)));
    }

    @Test
    void aDeckWithMorePicturesThanPeopleShowsThemAll() {
        final String[] seven = Collections.nCopies(7, "globe").toArray(String[]::new);
        final Map<String, Long> times = choose("formal-verification", seven).stream()
                .collect(Collectors.groupingBy(name -> name, Collectors.counting()));

        assertThat(times).hasSize(5).allSatisfy((person, count) -> assertThat(count).isBetween(1L, 2L));
    }

    @Test
    void picturesWithoutDrawingsAreShownAsTheyAre() throws IOException {
        final Path company = Files.createDirectories(root.resolve("company"));
        Files.writeString(company.resolve("globe.svg"), "<svg/>");

        assertAll(
                () -> assertThat(choose("any", "plain", "", "missing")).containsExactly("plain", "", "missing"),
                () -> assertThat(Cast.choose("any", List.of("globe"), List.of(company, ink))).containsExactly("globe"));
    }

    @Test
    void peopleAreInNumberOrder() throws IOException {
        final Path figures = Files.createDirectories(root.resolve("figures"));
        for (final String name : List.of("why-10", "why-2", "why-1", "whys-3", "how-1")) {
            Files.writeString(figures.resolve(name + ".svg"), "<svg/>");
        }
        Files.writeString(figures.resolve("README.md"), "");

        assertThat(Cast.people(figures, "why")).extracting(path -> String.valueOf(path.getFileName()))
                .containsExactly("why-1.svg", "why-2.svg", "why-10.svg");
    }
}
