package io.github.fiftieshousewife.undertest.lessons.video.maps;

import java.util.stream.Collectors;

/* A view's notes: a few words under a part, in bold italics, underlined by hand, such as "never commits". */
final class MapNotes {

    private static final String STYLE = "font-size=\"18\" font-weight=\"700\" font-style=\"italic\""
            + " text-anchor=\"middle\"";

    private MapNotes() {
    }

    static String draw(final TestMap map, final View view, final Layout.Plan plan) {
        return view.getNotes().entrySet().stream().map(note -> {
            final Box box = plan.placed(note.getKey()).orElseThrow().box();
            final Point at = new Point(box.centre().x(), box.bottom() + 27);
            final double half = note.getValue().length() * 5.2;
            final Pen pen = MapSvg.pen(map, "note " + note.getKey());
            return MapSvg.text(at, note.getValue(), STYLE) + "<path class=\"map-ink\" fill=\"none\""
                    + " stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" d=\""
                    + pen.line(at.plus(-half, 7), at.plus(half, 6)) + "\"/>";
        }).collect(Collectors.joining());
    }
}
