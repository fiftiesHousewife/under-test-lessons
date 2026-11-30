package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/*
 * Where each part of a view goes. Parts stand in columns, left to right, by how many calls they are from a caller: the
 * caller first, then the code it calls, then what that code calls. A stand-in takes the column and place of the first
 * part it replaces; a column left empty closes up. Each column's parts stack from the top, the column centred on the
 * tallest. Nothing here is random, so the same map always lays out the same way.
 */
final class Layout {

    static final double MARGIN = 44;
    static final double TOP = 76;
    static final double BOTTOM = 104;
    static final double HEIGHT = 96;
    private static final double MIN_WIDTH = 170;
    private static final double COLUMN_GAP = 76;
    private static final double ROW_GAP = 52;

    private Layout() {
    }

    /* A part drawn, where it goes, and whether it is a stand-in. */
    record Placed(Part part, Box box, boolean standIn) {

        /* True for a real caller, drawn as a person; a stand-in for one is a box, since a test is not a person. */
        boolean person() {
            return part.kind() == Kind.CALLER && !standIn;
        }
    }

    /* A view laid out: its parts placed, the calls between them, and the drawing's size. */
    record Plan(List<Placed> placed, List<Arrow> arrows, Point size) {

        Optional<Placed> placed(final String id) {
            return placed.stream().filter(one -> one.part().id().equals(id)).findFirst();
        }
    }

    static Plan of(final TestMap map, final View view) {
        final List<Slot> slots = Slots.of(map.wiring(), view);
        final List<Integer> columns = slots.stream().map(Slot::column).distinct().sorted().toList();
        final Map<Integer, Double> widths = new HashMap<>();
        slots.forEach(slot -> widths.merge(slot.column(), width(slot.part()), Math::max));
        final Map<Integer, List<Slot>> stacks = slots.stream().collect(Collectors.groupingBy(Slot::column));
        final double tallest = stacks.values().stream().mapToDouble(stack -> stackHeight(stack.size())).max().orElse(0);
        final Map<Integer, Double> lefts = lefts(columns, widths);
        final List<Placed> placed = slots.stream().map(slot -> {
            final List<Slot> stack = stacks.get(slot.column());
            final double top = TOP + (tallest - stackHeight(stack.size())) / 2
                    + stack.indexOf(slot) * (HEIGHT + ROW_GAP);
            return new Placed(slot.part(), Box.of(lefts.get(slot.column()), top,
                    new Point(widths.get(slot.column()), HEIGHT)), slot.standIn());
        }).toList();
        final double width = widths.values().stream().mapToDouble(Double::doubleValue).sum()
                + (columns.size() - 1) * COLUMN_GAP + 2 * MARGIN;
        return new Plan(placed, arrows(map.wiring(), view), new Point(width, TOP + tallest + BOTTOM));
    }

    /* Each column's left edge, the columns side by side with a gap between. */
    private static Map<Integer, Double> lefts(final List<Integer> columns, final Map<Integer, Double> widths) {
        final Map<Integer, Double> lefts = new HashMap<>();
        double left = MARGIN;
        for (final int column : columns) {
            lefts.put(column, left);
            left += widths.get(column) + COLUMN_GAP;
        }
        return lefts;
    }

    /* The calls a view draws: each end moved to the stand-in that replaces it, calls within one stand-in left out. */
    private static List<Arrow> arrows(final TestMap.Wiring wiring, final View view) {
        final Map<String, String> drawnAs = new HashMap<>();
        view.getStandIns().forEach(standIn -> standIn.replaces().forEach(id -> drawnAs.put(id, standIn.part().id())));
        final Function<String, String> end = id -> drawnAs.getOrDefault(id, id);
        return wiring.arrows().stream().map(arrow -> new Arrow(end.apply(arrow.from()), end.apply(arrow.to())))
                .filter(arrow -> !arrow.from().equals(arrow.to())).distinct().toList();
    }

    /* A part's width: room for its name and its note, at the sizes {@link MapSvg} writes them. */
    static double width(final Part part) {
        return Math.max(MIN_WIDTH, Math.max(part.label().name().length() * 13.4, part.label().note().length() * 9.6)
                + 36);
    }

    private static double stackHeight(final int parts) {
        return parts * HEIGHT + (parts - 1) * ROW_GAP;
    }

    /* A part to draw, and its column before empty columns close up. */
    record Slot(Part part, int column, boolean standIn) {
    }
}
