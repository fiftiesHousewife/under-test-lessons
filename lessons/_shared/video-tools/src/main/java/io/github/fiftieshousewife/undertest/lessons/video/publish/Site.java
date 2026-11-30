package io.github.fiftieshousewife.undertest.lessons.video.publish;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/*
 * Writes the published site into a folder, adding to what is there: each deck as <id>.html with its voice clips
 * (<id>.deck-voice/) and, when it plays live runs, the asciinema player (vendor/); series.js; the index page; and
 * lessons.html.
 */
final class Site {

    private final Repo repo;
    private final Path out;

    Site(final Repo repo, final Path out) {
        this.repo = repo;
        this.out = out;
    }

    /* Writes the site and says how many decks it holds. */
    int write() {
        final List<String> catalogue = Repo.lines(repo.catalogue());
        final List<Group> groups = CatalogueGroups.of(catalogue, repo::hasDeck);
        final List<Lesson> order = groups.stream().flatMap(group -> group.lessons().stream()).toList();
        final Map<String, String> groupOf = new HashMap<>();
        groups.forEach(group -> group.lessons().forEach(lesson -> groupOf.put(lesson.id(), group.title())));
        save("series.js", Template.read("series.js"));
        for (int i = 0; i < order.size(); i++) {
            final String previous = i > 0 ? order.get(i - 1).id() : "";
            final String next = i + 1 < order.size() ? order.get(i + 1).id() : "";
            final String label = "Lesson " + (i + 1) + " of " + order.size() + " · " + groupOf.get(order.get(i).id());
            deck(order.get(i).id(), new DeckPage.Place(previous, next, label));
        }
        save("index.html", IndexPage.page(groups));
        save("lessons.html", LessonsTable.page(CatalogueRows.of(catalogue, repo::hasDeck),
                lesson -> About.of(repo, lesson), repo.setting("lessonsRepoUrl")));
        return order.size();
    }

    private void deck(final String lesson, final DeckPage.Place place) {
        final String page = DeckPage.published(Repo.text(repo.deck(lesson)), place);
        save(lesson + ".html", page);
        if (Files.isDirectory(repo.voice(lesson))) {
            copy(repo.voice(lesson), out.resolve(lesson + ".deck-voice"));
        }
        if (DeckPage.playsCasts(page)) {
            copy(repo.vendor(), out.resolve("vendor"));
        }
    }

    private void save(final String name, final String text) {
        try {
            Files.createDirectories(out);
            Files.writeString(out.resolve(name), text);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* Copies a folder and everything in it, replacing files already there. */
    private static void copy(final Path from, final Path to) {
        try (Stream<Path> files = Files.walk(from)) {
            for (final Path file : files.toList()) {
                final Path target = to.resolve(from.relativize(file).toString());
                if (Files.isDirectory(file)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
