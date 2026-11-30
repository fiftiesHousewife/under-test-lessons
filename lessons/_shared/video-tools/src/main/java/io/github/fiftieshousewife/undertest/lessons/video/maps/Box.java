package io.github.fiftieshousewife.undertest.lessons.video.maps;

/* A rectangle on a map's drawing: its top left corner, and its width and height as a point. */
record Box(Point corner, Point size) {

    static Box of(final double x, final double y, final Point size) {
        return new Box(new Point(x, y), size);
    }

    double left() {
        return corner.x();
    }

    double top() {
        return corner.y();
    }

    double right() {
        return corner.x() + size.x();
    }

    double bottom() {
        return corner.y() + size.y();
    }

    double width() {
        return size.x();
    }

    double height() {
        return size.y();
    }

    Point centre() {
        return new Point(left() + width() / 2, top() + height() / 2);
    }

    /* The box grown by the given margins: left and right, then top and bottom given as a point. */
    Box grown(final double sides, final Point topAndBottom) {
        return new Box(corner.plus(-sides, -topAndBottom.x()),
                size.plus(2 * sides, topAndBottom.x() + topAndBottom.y()));
    }

    /* As an SVG rectangle's attributes, with the given rounding at its corners. */
    String svg(final double rounding) {
        return "x=\"" + Point.number(left()) + "\" y=\"" + Point.number(top()) + "\" width=\"" + Point.number(width())
                + "\" height=\"" + Point.number(height()) + "\" rx=\"" + Point.number(rounding) + "\"";
    }

    /* The smallest box around both. */
    Box around(final Box other) {
        final double left = Math.min(left(), other.left());
        final double top = Math.min(top(), other.top());
        return new Box(new Point(left, top), new Point(Math.max(right(), other.right()) - left,
                Math.max(bottom(), other.bottom()) - top));
    }
}
