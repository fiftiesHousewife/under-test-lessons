package io.github.fiftieshousewife.undertest.lessons.video.maps;

/* The key under every map, the same each time: a solid box is real code, a dashed one a stand-in, shading a test. */
final class MapKey {

    private static final String STYLE = "font-size=\"17\" text-anchor=\"start\"";
    private static final Point SWATCH = new Point(36, 22);

    private MapKey() {
    }

    static String draw(final TestMap map, final Layout.Plan plan) {
        final double top = plan.size().y() - 46;
        final Box real = Box.of(Layout.MARGIN, top, SWATCH);
        final Box standIn = Box.of(real.right() + 150, top, SWATCH);
        final Box frame = Box.of(standIn.right() + 140, top, SWATCH);
        final Pen pen = MapSvg.pen(map, "key");
        return "<g fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\">"
                + "<path class=\"map-ink\" d=\"" + Shapes.rectangle(real, pen) + "\"/>"
                + "<path class=\"map-ink map-dashed\" stroke-dasharray=\"8 6\" d=\"" + Shapes.rectangle(standIn, pen)
                + "\"/><path class=\"map-ink\" d=\"" + pen.loop(frame, 8) + "\"/><path class=\"map-hatch\""
                + " stroke-opacity=\"0.35\" stroke-width=\"1.4\" d=\"" + pen.line(frame.corner().plus(10, 22),
                        frame.corner().plus(22, 0)) + " " + pen.line(frame.corner().plus(22, 22),
                        frame.corner().plus(34, 0)) + "\"/></g>"
                + label(real, "real code") + label(standIn, "stand-in") + label(frame, "what the test covers");
    }

    private static String label(final Box swatch, final String words) {
        return MapSvg.text(new Point(swatch.right() + 12, swatch.bottom() - 4), words, STYLE);
    }
}
