package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Predicate;

/**
 * The lessons in the series' order, as the published index lists them: the catalogue's groups in order, and the
 * lessons in each, every lesson once, in the first group that lists it.
 */
public final class SeriesOrder {

    private SeriesOrder() {
    }

    /**
     * The lessons the catalogue lists, in the series' order.
     *
     * @param root the repository
     * @param built whether a lesson is built enough to be in the series
     * @return the lessons' ids; none if there is no catalogue
     */
    public static List<String> of(final Path root, final Predicate<String> built) {
        final Path catalogue = new Repo(root).catalogue();
        if (!Files.isRegularFile(catalogue)) {
            return List.of();
        }
        return CatalogueGroups.of(Repo.lines(catalogue), built).stream()
                .flatMap(group -> group.lessons().stream()).map(Lesson::id).toList();
    }
}
