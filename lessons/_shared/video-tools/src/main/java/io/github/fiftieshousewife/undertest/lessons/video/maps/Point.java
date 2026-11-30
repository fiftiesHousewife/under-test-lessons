package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.Locale;

/* A point on a map's drawing, in pixels from its top left corner. */
record Point(double x, double y) {

    Point plus(final double dx, final double dy) {
        return new Point(x + dx, y + dy);
    }

    /* The point a share of the way from here to there. */
    Point toward(final Point there, final double share) {
        return new Point(x + (there.x - x) * share, y + (there.y - y) * share);
    }

    double distance(final Point there) {
        return Math.hypot(there.x - x, there.y - y);
    }

    /* As SVG path data writes it: "x,y", to a tenth of a pixel. */
    String svg() {
        return number(x) + "," + number(y);
    }

    static String number(final double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
