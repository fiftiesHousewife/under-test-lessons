package io.github.fiftieshousewife.undertest.lessons.video.problems;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/* The open problems, and the fixed ones waiting to be checked, each kept in order of lesson and slide. */
record Problems(List<Problem> open, List<Fixed> toCheck) {

    private static final Comparator<Place> BY_PLACE = Comparator.comparing(Place::lesson)
            .thenComparingInt(Place::slide);

    Problems {
        open = sorted(open, Problem::place);
        toCheck = sorted(toCheck, fixed -> fixed.problem().place());
    }

    static Problems none() {
        return new Problems(List.of(), List.of());
    }

    Problems opened(final Problem problem) {
        return new Problems(plus(open, problem), toCheck);
    }

    Problems checked(final Problem problem) {
        return new Problems(open, toCheck.stream().filter(fixed -> !fixed.problem().equals(problem)).toList());
    }

    Fixed waiting(final Problem problem) {
        return toCheck.stream().filter(fixed -> fixed.problem().equals(problem)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No fixed problem to check on "
                        + problem.place().heading() + ": it may have been checked already."));
    }

    private static <T> List<T> plus(final List<T> list, final T item) {
        return Stream.concat(list.stream(), Stream.of(item)).toList();
    }

    private static <T> List<T> sorted(final List<T> list, final Function<T, Place> place) {
        return list.stream().sorted(Comparator.comparing(place, BY_PLACE)).toList();
    }
}
