package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/* What a map must hold once read: a title, ids used once each, and every id an arrow, stand-in, frame or note names. */
final class MapRules {

    private MapRules() {
    }

    static TestMap checked(final TestMap map) {
        if (map.title().isEmpty()) {
            throw new IllegalArgumentException("no \"map <title>\" line");
        }
        final Set<String> ids = ids(map.wiring().parts().stream().map(Part::id));
        map.wiring().arrows().forEach(arrow -> known(ids, List.of(arrow.from(), arrow.to()), "an arrow"));
        map.views().forEach(view -> checkView(view, ids));
        return map;
    }

    private static void checkView(final View view, final Set<String> ids) {
        final String where = "view \"" + view.getName() + "\"";
        if (view.getFrame() == null) {
            throw new IllegalArgumentException(where + " has no frame line");
        }
        if (view.getFrame().parts().isEmpty()) {
            throw new IllegalArgumentException(where + " frames no parts");
        }
        view.getStandIns().forEach(standIn -> known(ids, standIn.replaces(), where + "'s stand-ins"));
        final Set<String> drawn = ids(Stream.concat(ids.stream(), view.getStandIns().stream().map(s -> s.part().id())));
        known(drawn, view.getFrame().parts(), where + "'s frame");
        known(drawn, List.copyOf(view.getNotes().keySet()), where + "'s notes");
    }

    /* The ids, failing on one used twice. */
    private static Set<String> ids(final Stream<String> ids) {
        final Set<String> seen = new HashSet<>();
        ids.filter(id -> !seen.add(id)).findFirst().ifPresent(id -> {
            throw new IllegalArgumentException("the id \"" + id + "\" is used twice");
        });
        return seen;
    }

    private static void known(final Set<String> ids, final List<String> named, final String where) {
        named.stream().filter(id -> !ids.contains(id)).findFirst().ifPresent(id -> {
            throw new IllegalArgumentException(where + " name \"" + id + "\", which the map doesn't have");
        });
    }
}
