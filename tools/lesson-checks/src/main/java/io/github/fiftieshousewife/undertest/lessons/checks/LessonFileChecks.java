package io.github.fiftieshousewife.undertest.lessons.checks;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

/**
 * Entry point: {@code <repository root> [<toolkit checkout>]}. Fails if the lesson.yaml files, the catalogue, the
 * lessons index and (when a toolkit checkout is given) the toolkit's techniques disagree, or if a lesson with an
 * example teaches no toolkit technique.
 */
@Slf4j
public final class LessonFileChecks {

    private static final List<String> SECTIONS = List.of("## Exercise", "## On older Java");

    private LessonFileChecks() {
    }

    public static void main(final String... args) {
        checkUsage(args);
        final Optional<Toolkit> toolkit = args.length == 2
                ? Optional.of(new Toolkit(Path.of(args[1])))
                : Optional.empty();
        if (toolkit.isEmpty()) {
            log.warn("No toolkit checkout found, so lessons were not checked against the toolkit's techniques."
                    + " Put under-test beside this repository, or pass -PtoolkitDir=<path>.");
        }
        final Path root = Path.of(args[0]);
        final List<Problem> problems = new ArrayList<>(check(root, toolkit.map(Toolkit::techniqueIds)));
        failOn(problems);
    }

    private static void checkUsage(final String... args) {
        if (args.length == 0 || args.length > 2) {
            throw new IllegalArgumentException("usage: LessonFileChecks <repository root> [<toolkit checkout>]");
        }
    }

    static List<Problem> check(final Path root, final Optional<Set<String>> techniques) {
        final List<Problem> problems = new ArrayList<>();
        final List<Lesson> lessons = new LessonReader().read(root, problems);
        problems.addAll(LessonTables.catalogue(root, lessons, techniques));
        problems.addAll(LessonTables.index(root, lessons));
        problems.addAll(LessonCount.check(root, lessons));
        problems.addAll(ProblemLists.check(root, lessons));
        problems.addAll(lessonsWithoutATechnique(root, lessons));
        problems.addAll(lessonsWithoutAnExercise(root, lessons));
        techniques.ifPresent(ids -> {
            problems.addAll(unknownTechniques(root, lessons, ids));
            problems.addAll(TechniqueLinks.check(root, ids));
        });
        return problems;
    }

    /*
     * Every lesson with an example teaches at least one of the toolkit's techniques, so the two repositories match
     * both ways. A lesson without an example, such as the overview, which maps the others, needn't name one.
     */
    private static List<Problem> lessonsWithoutATechnique(final Path root, final List<Lesson> lessons) {
        return lessons.stream().filter(lesson -> lesson.techniques().isEmpty() && hasExample(root, lesson))
                .map(lesson -> new Problem(folder(root, lesson).resolve("lesson.yaml"), "names no toolkit technique:"
                        + " name what it teaches in techniques, or ask for it to be added to the toolkit"))
                .toList();
    }

    private static Path folder(final Path root, final Lesson lesson) {
        return root.resolve("lessons/" + lesson.id());
    }

    private static boolean hasExample(final Path root, final Lesson lesson) {
        return Files.isDirectory(folder(root, lesson).resolve("example"));
    }

    /*
     * Every lesson with an example has an exercise whose answer the build checks: an {@code answer} package in its
     * example, and an "Exercise" section in its README (docs/decisions/0029). Its README also says what to use on
     * older Java (docs/decisions/0028).
     */
    private static List<Problem> lessonsWithoutAnExercise(final Path root, final List<Lesson> lessons) {
        final List<Problem> problems = new ArrayList<>();
        lessons.stream().filter(lesson -> hasExample(root, lesson)).map(lesson -> folder(root, lesson))
                .forEach(folder -> {
                    if (!hasAnswerPackage(folder.resolve("example"))) {
                        problems.add(new Problem(folder.resolve("example"), "has no answer package for its exercise"));
                    }
                    problems.addAll(missingSections(folder.resolve("README.md")));
                });
        return problems;
    }

    private static List<Problem> missingSections(final Path readme) {
        final List<String> lines = Files.isRegularFile(readme) ? Text.read(readme).lines().toList() : List.of();
        return SECTIONS.stream().filter(section -> !lines.contains(section))
                .map(section -> new Problem(readme, "has no \"" + section + "\" section")).toList();
    }

    private static boolean hasAnswerPackage(final Path example) {
        try (Stream<Path> paths = Files.walk(example)) {
            return paths.anyMatch(path -> Files.isDirectory(path) && "answer".equals(String.valueOf(path.getFileName()))
                    && !path.toString().contains("/build/"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }


    private static List<Problem> unknownTechniques(final Path root, final List<Lesson> lessons, final Set<String> ids) {
        final List<Problem> problems = new ArrayList<>();
        for (final Lesson lesson : lessons) {
            final Path file = root.resolve("lessons/" + lesson.id() + "/lesson.yaml");
            lesson.techniques().stream().filter(technique -> !ids.contains(technique))
                    .forEach(technique -> problems.add(new Problem(file,
                            "names the technique " + technique + ", which the toolkit doesn't have")));
        }
        return problems;
    }

    private static void failOn(final List<Problem> problems) {
        problems.forEach(problem -> log.error("{}", problem.toString().replace('\r', ' ').replace('\n', ' ')));
        if (!problems.isEmpty()) {
            throw new IllegalStateException(problems.size() + " problem(s) between the lessons and the toolkit");
        }
        log.info("Lessons and the toolkit agree: lesson.yaml files, catalogue, lessons index and technique links.");
    }
}
