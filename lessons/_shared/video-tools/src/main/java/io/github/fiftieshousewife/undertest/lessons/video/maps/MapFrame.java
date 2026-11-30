package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.stream.Collectors;
import java.util.stream.IntStream;

/*
 * The frame around what a view's test treats as its subject: a loose rounded outline drawn by hand, shaded with light
 * diagonal hatching, and the test's name in its top left corner on a patch of paper.
 */
final class MapFrame {

    private static final double ROUNDING = 26;
    private static final double HATCH_GAP = 15;

    private MapFrame() {
    }

    static String draw(final TestMap map, final View view, final Layout.Plan plan) {
        final Box box = box(view, plan);
        final Pen pen = MapSvg.pen(map, "frame " + view.getFrame().label());
        final String clip = MapSvg.id(map, view);
        return "<defs><clipPath id=\"" + clip + "\"><rect " + box.svg(ROUNDING) + "/></clipPath></defs>"
                + "<path class=\"map-hatch\" clip-path=\"url(#" + clip + ")\" stroke-opacity=\"0.22\""
                + " stroke-width=\"1.6\" d=\"" + hatching(box, pen) + "\"/>"
                + "<path class=\"map-ink\" stroke-width=\"2.6\" d=\"" + pen.loop(box, ROUNDING) + "\"/>"
                + name(view.getFrame().label(), box);
    }

    /* Around the framed parts, with room above them for the test's name and below for their notes. */
    static Box box(final View view, final Layout.Plan plan) {
        return view.getFrame().parts().stream().map(id -> plan.placed(id).orElseThrow().box())
                .reduce(Box::around).orElseThrow().grown(26, new Point(50, 36));
    }

    /* Lines across the box at forty-five degrees, a hatching gap apart, each one drawn once. */
    private static String hatching(final Box box, final Pen pen) {
        final int lines = (int) Math.ceil((box.width() + box.height()) / HATCH_GAP);
        return IntStream.rangeClosed(1, lines).mapToObj(i -> {
            final double x = box.left() + i * HATCH_GAP;
            return pen.line(new Point(x, box.top()), new Point(x - box.height(), box.bottom()));
        }).collect(Collectors.joining(" "));
    }

    private static String name(final String label, final Box box) {
        final Point at = new Point(box.left() + 22, box.top() + 33);
        return "<rect class=\"map-paper\" fill=\"#fff\" stroke=\"none\" x=\"" + Point.number(at.x() - 8) + "\" y=\""
                + Point.number(at.y() - 23) + "\" width=\"" + Point.number(label.length() * 12.2 + 16)
                + "\" height=\"31\" rx=\"4\"/>"
                + MapSvg.text(at, label, "font-size=\"21\" font-weight=\"700\" text-anchor=\"start\"");
    }
}
