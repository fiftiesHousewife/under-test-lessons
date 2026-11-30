package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/*
 * Draws lines the way a hand does, after rough.js, the library behind Excalidraw: each line is a curve through points
 * moved a little at random, drawn twice so it looks pencilled. Returns SVG path data; the wobble comes from the
 * element's own {@link Jitter}, so the same element always looks the same.
 */
final class Pen {

    private static final double WOBBLE = 2.2;
    private static final double BOWING = 1.2;
    private static final int ELLIPSE_POINTS = 10;

    private final Jitter jitter;

    Pen(final Jitter jitter) {
        this.jitter = jitter;
    }

    /* An angle swept from one angle to another, in radians, for drawing part of an ellipse. */
    record Sweep(double from, double to) {
    }

    /* How far a quick hand runs a box's side past its corner. */
    double overshoot() {
        return jitter.between(1, 6);
    }

    /* A straight line, drawn twice: the second stroke wobbles half as much. */
    String line(final Point from, final Point to) {
        final double wobble = WOBBLE * gain(from.distance(to));
        return stroke(from, to, wobble) + " " + stroke(from, to, wobble / 2);
    }

    /* Lines through the points, one after another, each drawn as {@link #line} draws it. */
    String lines(final List<Point> points) {
        return IntStream.range(1, points.size()).mapToObj(i -> line(points.get(i - 1), points.get(i)))
                .collect(Collectors.joining(" "));
    }

    /* An ellipse, or part of one from one angle to another (in radians), drawn twice, each time a little off. */
    String arc(final Point centre, final Point radii, final Sweep sweep) {
        return arcStroke(centre, radii, sweep) + " " + arcStroke(centre, radii, sweep);
    }

    /* A whole ellipse, starting anywhere and running a little past its start, as a hand closes a loop. */
    String ellipse(final Point centre, final Point radii) {
        final double start = jitter.between(0, Math.PI);
        return arc(centre, radii, new Sweep(start, start + 2 * Math.PI + jitter.between(0.2, 0.5)));
    }

    /* A loose rounded outline around the box, drawn twice; its ends overlap rather than meet. */
    String loop(final Box box, final double radius) {
        return curve(roundedPoints(box, radius)) + " " + curve(roundedPoints(box, radius));
    }

    private String stroke(final Point from, final Point to, final double wobble) {
        final double diverge = jitter.between(0.2, 0.4);
        final double bow = jitter.within(BOWING * wobble / 200);
        final Point across = new Point((from.y() - to.y()) * bow, (to.x() - from.x()) * bow);
        final Point first = jitter.shake(from.toward(to, diverge).plus(across.x(), across.y()), wobble);
        final Point second = jitter.shake(from.toward(to, 2 * diverge).plus(across.x(), across.y()), wobble);
        return "M" + jitter.shake(from, wobble).svg() + " C" + first.svg() + " " + second.svg() + " "
                + jitter.shake(to, wobble).svg();
    }

    private String arcStroke(final Point centre, final Point radii, final Sweep sweep) {
        final double step = (sweep.to() - sweep.from()) / ELLIPSE_POINTS;
        final Point middle = jitter.shake(centre, 1);
        return curve(IntStream.rangeClosed(0, ELLIPSE_POINTS).mapToObj(i -> {
            final double angle = sweep.from() + step * i;
            final double scale = 1 + jitter.within(0.04);
            return middle.plus(Math.cos(angle) * radii.x() * scale, Math.sin(angle) * radii.y() * scale);
        }).toList());
    }

    /*
     * Three points round each corner of a rounded box and two along each side, each moved a little, then the first two
     * again, so the ends overlap.
     */
    private List<Point> roundedPoints(final Box box, final double radius) {
        final List<Point> corners = List.of(new Point(box.left() + radius, box.top() + radius),
                new Point(box.right() - radius, box.top() + radius),
                new Point(box.right() - radius, box.bottom() - radius),
                new Point(box.left() + radius, box.bottom() - radius));
        final List<Point> points = IntStream.range(0, 20).mapToObj(i -> {
            final int which = i / 5;
            final int step = i - 5 * which;
            final double angle = Math.PI + which * Math.PI / 2 + Math.min(step, 2) * Math.PI / 4;
            final Point around = new Point(Math.cos(angle) * radius, Math.sin(angle) * radius);
            final Point onCorner = corners.get(which).plus(around.x(), around.y());
            final Point onNext = corners.get((which + 1) % 4).plus(around.x(), around.y());
            return jitter.shake(onCorner.toward(onNext, Math.max(step - 2, 0) / 3.0), 2.5);
        }).toList();
        return Stream.concat(points.stream(), points.subList(0, 2).stream()).toList();
    }

    /* How much a line wobbles for its length: fully up to 200 pixels, less on longer lines, as rough.js does. */
    private static double gain(final double length) {
        return Math.clamp(1 - 0.6 * (length - 200) / 300, 0.4, 1);
    }

    /* A smooth curve through the points: Catmull-Rom, written as cubic curves. */
    static String curve(final List<Point> points) {
        final int last = points.size() - 1;
        return "M" + points.getFirst().svg() + IntStream.range(0, last).mapToObj(i -> {
            final Point before = points.get(Math.max(i - 1, 0));
            final Point from = points.get(i);
            final Point to = points.get(i + 1);
            final Point after = points.get(Math.min(i + 2, last));
            return " C" + from.plus((to.x() - before.x()) / 6, (to.y() - before.y()) / 6).svg() + " "
                    + to.plus((from.x() - after.x()) / 6, (from.y() - after.y()) / 6).svg() + " " + to.svg();
        }).collect(Collectors.joining());
    }
}
