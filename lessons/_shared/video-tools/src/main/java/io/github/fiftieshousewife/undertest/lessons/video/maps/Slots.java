package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * The parts a view draws, in the map file's order, each with its column: how many calls it is from a caller, by the
 * longest way round. A part a stand-in replaces gives way to the stand-in, which takes the place of the first part it
 * replaces and the column of the nearest one; the others it replaces aren't drawn.
 */
final class Slots {

    private Slots() {
    }

    static List<Layout.Slot> of(final TestMap.Wiring wiring, final View view) {
        final Map<String, Integer> columns = columns(wiring);
        return wiring.parts().stream().map(part -> slot(part, view, columns)).flatMap(Optional::stream).toList();
    }

    private static Optional<Layout.Slot> slot(final Part part, final View view, final Map<String, Integer> columns) {
        final Optional<StandIn> replacing = view.getStandIns().stream()
                .filter(standIn -> standIn.replaces().contains(part.id())).findFirst();
        if (replacing.isEmpty()) {
            return Optional.of(new Layout.Slot(part, columns.get(part.id()), false));
        }
        final StandIn standIn = replacing.get();
        if (!standIn.replaces().getFirst().equals(part.id())) {
            return Optional.empty();
        }
        final int column = standIn.replaces().stream().mapToInt(columns::get).min().orElse(0);
        return Optional.of(new Layout.Slot(standIn.part(), column, true));
    }

    /* Each part's column: none for a part nothing calls, else one more than the furthest part that calls it. */
    static Map<String, Integer> columns(final TestMap.Wiring wiring) {
        final Map<String, Integer> columns = new HashMap<>();
        wiring.parts().forEach(part -> columns.put(part.id(), 0));
        for (int round = 0; round < wiring.parts().size(); round++) {
            wiring.arrows().forEach(arrow -> columns.merge(arrow.to(), columns.get(arrow.from()) + 1, Math::max));
        }
        return columns;
    }
}
