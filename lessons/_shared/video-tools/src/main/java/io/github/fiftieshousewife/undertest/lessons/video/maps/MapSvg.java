package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.Locale;
import java.util.stream.Collectors;

/*
 * Draws a view of a test map as SVG text: the frame around the test's subject, shaded with hatching and named for its
 * test, the calls as arrows, each part over a paper fill, its words in the decks' plain sans-serif font, the view's
 * notes under their parts, and a key. Lines are in the current colour, so a slide's stylesheet sets the ink.
 */
final class MapSvg {

    static final String FONT = "Helvetica Neue, Helvetica, Arial, sans-serif";
    static final String NAME = "font-size=\"22\" font-weight=\"600\" text-anchor=\"middle\"";
    static final String NOTE = "font-size=\"17\" font-style=\"italic\" text-anchor=\"middle\"";

    private static final double SHOWN = 1.4;

    private MapSvg() {
    }

    static String draw(final TestMap map, final View view) {
        final Layout.Plan plan = Layout.of(map, view);
        final String width = Point.number(plan.size().x());
        final String height = Point.number(plan.size().y());
        return "<svg xmlns=\"http://www.w3.org/2000/svg\" class=\"test-map\" viewBox=\"0 0 " + width + " " + height
                + "\" width=\"" + Point.number(plan.size().x() * SHOWN) + "\" height=\""
                + Point.number(plan.size().y() * SHOWN) + "\" role=\"img\" aria-label=\""
                + escape(map.title() + ": " + view.getName()) + "\" font-family=\"" + FONT + "\">"
                + "<g fill=\"none\" stroke=\"currentColor\" stroke-width=\"3\" stroke-linecap=\"round\""
                + " stroke-linejoin=\"round\">" + MapFrame.draw(map, view, plan) + arrows(map, plan)
                + plan.placed().stream().map(placed -> Shapes.part(placed, pen(map, placed.part().id())))
                        .collect(Collectors.joining())
                + "</g>" + labels(plan) + MapNotes.draw(map, view, plan) + MapKey.draw(map, plan) + "</svg>";
    }

    static Pen pen(final TestMap map, final String element) {
        return new Pen(Jitter.of(map.title(), element));
    }

    private static String arrows(final TestMap map, final Layout.Plan plan) {
        return plan.arrows().stream()
                .map(arrow -> arrow(plan, arrow, pen(map, "arrow " + arrow.from() + " " + arrow.to())))
                .collect(Collectors.joining());
    }

    /* An arrow from one box's right side to the next one's left, or from the bottom to the top within a column. */
    private static String arrow(final Layout.Plan plan, final Arrow arrow, final Pen pen) {
        final Box from = plan.placed(arrow.from()).orElseThrow().box();
        final Box to = plan.placed(arrow.to()).orElseThrow().box();
        final boolean across = to.left() > from.right();
        final Point start = across ? new Point(from.right() + 8, from.centre().y())
                : new Point(from.centre().x(), from.bottom() + 8);
        final Point end = across ? new Point(to.left() - 10, to.centre().y())
                : new Point(to.centre().x(), to.top() - 10);
        final double angle = Math.atan2(end.y() - start.y(), end.x() - start.x());
        return "<path class=\"map-ink\" d=\"" + pen.line(start, end) + " " + pen.line(end, barb(end, angle + 2.6))
                + " " + pen.line(end, barb(end, angle - 2.6)) + "\"/>";
    }

    /* One side of an arrowhead: a short stroke back from the tip, at the given angle. */
    private static Point barb(final Point tip, final double angle) {
        return tip.plus(Math.cos(angle) * 17, Math.sin(angle) * 17);
    }

    private static String labels(final Layout.Plan plan) {
        return plan.placed().stream().map(MapSvg::label).collect(Collectors.joining());
    }

    /* A part's name, with its note under it in italics. */
    private static String label(final Layout.Placed placed) {
        final Point at = new Point(placed.box().centre().x(), nameLine(placed));
        final String note = placed.part().label().note();
        return text(at, placed.part().label().name(), NAME)
                + (note.isEmpty() ? "" : text(at.plus(0, 25), note, NOTE));
    }

    /* Where a part's name sits: under a person's figure, else in the middle, a little higher with a note. */
    private static double nameLine(final Layout.Placed placed) {
        if (placed.person()) {
            return placed.box().top() + 80;
        }
        final double lid = placed.part().kind() == Kind.STORE ? Shapes.CYLINDER_LID : 0;
        return placed.box().centre().y() + lid / 2 + (placed.part().label().note().isEmpty() ? 8 : -3);
    }

    /* Words at a point, with the given attributes (already escaped): their size, weight and how they align. */
    static String text(final Point at, final String words, final String attributes) {
        return "<text x=\"" + Point.number(at.x()) + "\" y=\"" + Point.number(at.y()) + "\" fill=\"currentColor\""
                + " stroke=\"none\" " + attributes + ">" + escape(words) + "</text>";
    }

    static String escape(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    /* An id for an element of this view, such as the frame's clipping path, unique to the map and view. */
    static String id(final TestMap map, final View view) {
        return "test-map-" + Integer.toHexString((map.title() + "\u0000" + view.getName()).hashCode())
                .toLowerCase(Locale.ROOT);
    }
}
