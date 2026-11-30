package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/*
 * The outline of each kind of part, drawn by hand with a {@link Pen}: code as a box whose corners overshoot, a store as
 * a cylinder, another service as a rounded box, a file as a page with a folded corner, the clock as a box with a clock
 * face, and a caller as a person. A stand-in has the outline of what it replaces, dashed; a stand-in for a caller is a
 * box, since a test is not a person. Each outline sits on a paper fill, so the frame's hatching stays behind it.
 */
final class Shapes {

    static final double CYLINDER_LID = 11;
    private static final double ROUNDING = 18;
    private static final double FOLD = 20;

    private static final Map<Kind, BiFunction<Box, Pen, String>> OUTLINES = new EnumMap<>(Map.of(
            Kind.STORE, Shapes::cylinder,
            Kind.EXTERNAL, (box, pen) -> pen.loop(box, ROUNDING),
            Kind.FILE, Shapes::page,
            Kind.CLOCK, (box, pen) -> rectangle(box, pen) + " " + clockFace(box, pen)));

    private Shapes() {
    }

    /* A part's paper fill and its outline, as SVG elements. */
    static String part(final Layout.Placed placed, final Pen pen) {
        final Box box = placed.box();
        final boolean person = placed.person();
        final String outline = person ? person(box, pen) : outline(placed.part().kind(), box, pen);
        return (person ? "" : fill(placed.part().kind(), box)) + "<path class=\"map-ink"
                + (placed.standIn() ? " map-dashed\" stroke-dasharray=\"11 9" : "") + "\" d=\"" + outline + "\"/>";
    }

    private static String outline(final Kind kind, final Box box, final Pen pen) {
        return OUTLINES.getOrDefault(kind, Shapes::rectangle).apply(box, pen);
    }

    private static String fill(final Kind kind, final Box box) {
        if (kind == Kind.STORE) {
            final Point lid = new Point(box.width() / 2, CYLINDER_LID);
            return paper(Box.of(box.left(), box.top() + CYLINDER_LID, box.size().plus(0, -2 * CYLINDER_LID)), 0)
                    + oval(new Point(box.centre().x(), box.top() + CYLINDER_LID), lid)
                    + oval(new Point(box.centre().x(), box.bottom() - CYLINDER_LID), lid);
        }
        return paper(box, kind == Kind.EXTERNAL ? ROUNDING : 0);
    }

    private static String paper(final Box box, final double rounding) {
        return "<rect class=\"map-paper\" fill=\"#fff\" stroke=\"none\" " + box.svg(rounding) + "/>";
    }

    private static String oval(final Point centre, final Point radii) {
        return "<ellipse class=\"map-paper\" fill=\"#fff\" stroke=\"none\" cx=\"" + Point.number(centre.x())
                + "\" cy=\"" + Point.number(centre.y()) + "\" rx=\"" + Point.number(radii.x()) + "\" ry=\""
                + Point.number(radii.y()) + "\"/>";
    }

    /* Four sides, each running a few pixels past its corners, as a quick hand draws a box. */
    static String rectangle(final Box box, final Pen pen) {
        return String.join(" ",
                pen.line(new Point(box.left() - pen.overshoot(), box.top()),
                        new Point(box.right() + pen.overshoot(), box.top())),
                pen.line(new Point(box.right(), box.top() - pen.overshoot()),
                        new Point(box.right(), box.bottom() + pen.overshoot())),
                pen.line(new Point(box.right() + pen.overshoot(), box.bottom()),
                        new Point(box.left() - pen.overshoot(), box.bottom())),
                pen.line(new Point(box.left(), box.bottom() + pen.overshoot()),
                        new Point(box.left(), box.top() - pen.overshoot())));
    }

    private static String cylinder(final Box box, final Pen pen) {
        final Point lid = new Point(box.width() / 2, CYLINDER_LID);
        final double top = box.top() + CYLINDER_LID;
        final double bottom = box.bottom() - CYLINDER_LID;
        return String.join(" ", pen.ellipse(new Point(box.centre().x(), top), lid),
                pen.line(new Point(box.left(), top), new Point(box.left(), bottom)),
                pen.line(new Point(box.right(), top), new Point(box.right(), bottom)),
                pen.arc(new Point(box.centre().x(), bottom), lid, new Pen.Sweep(0, Math.PI)));
    }

    private static String page(final Box box, final Pen pen) {
        final Point foldTop = new Point(box.right() - FOLD, box.top());
        final Point foldSide = new Point(box.right(), box.top() + FOLD);
        return pen.lines(List.of(new Point(box.left(), box.top()), foldTop, foldSide,
                new Point(box.right(), box.bottom()), new Point(box.left(), box.bottom()),
                new Point(box.left(), box.top()))) + " "
                + pen.lines(List.of(foldTop, new Point(foldTop.x(), foldSide.y()), foldSide));
    }

    private static String clockFace(final Box box, final Pen pen) {
        final Point centre = new Point(box.right() - 22, box.top() + 22);
        return String.join(" ", pen.ellipse(centre, new Point(12, 12)), pen.line(centre, centre.plus(0, -8)),
                pen.line(centre, centre.plus(6, 0)));
    }

    /* A person: a round head over a pair of shoulders, at the top of the part's box, the label under them. */
    private static String person(final Box box, final Pen pen) {
        final double middle = box.centre().x();
        return pen.ellipse(new Point(middle, box.top() + 16), new Point(13, 13)) + " "
                + pen.arc(new Point(middle, box.top() + 58), new Point(24, 22), new Pen.Sweep(Math.PI, 2 * Math.PI));
    }
}
