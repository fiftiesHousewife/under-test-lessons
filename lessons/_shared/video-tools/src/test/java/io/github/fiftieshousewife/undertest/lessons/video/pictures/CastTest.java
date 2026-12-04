package io.github.fiftieshousewife.undertest.lessons.video.pictures;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/*
 * Tests choosing the people one lesson's deck shows: in turn, so nobody twice while there is anyone else, shared by
 * pictures with the same drawings, and pictures with no drawings shown as they are. The series is in CastSeriesTest.
 */
class CastTest {

    @TempDir
    Path root;

    private Path ink;

    @BeforeEach
    void writeTheInkSet() throws IOException {
        ink = InkSet.write(root);
    }

    private List<String> choose(final String lesson, final String... pictures) {
        return InkSet.series(ink, Map.of(lesson, List.of(pictures))).get(lesson);
    }

    @Test
    void picturesWithTheSameDrawingsShareTheirPeople() {
        assertThat(choose("boundary-tests", "magnifier", "coverage", "magnifier", "coverage"))
                .containsExactly("magnifier/why-1", "coverage/why-2", "magnifier/why-3", "coverage/why-1");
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
        final SequencedMap<String, List<String>> any = new LinkedHashMap<>(Map.of("any", List.of("globe")));

        assertAll(
                () -> assertThat(choose("any", "plain", "", "missing")).containsExactly("plain", "", "missing"),
                () -> assertThat(InkSet.series(ink, Map.of("a", List.of("plain"), "b", List.of("plain"))).values())
                        .containsOnly(List.of("plain")),
                () -> assertThat(Cast.choose(any, List.of(company, ink)).get("any")).containsExactly("globe"));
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
