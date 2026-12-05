package io.github.fiftieshousewife.undertest.lessons.video.maps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MapSvgTest {

    private final TestMap map = MapFiles.shop();

    @Test
    void drawsTheSameViewTheSameWayEveryTime() {
        final View view = map.view("The whole service").orElseThrow();
        final String svg = MapSvg.draw(map, view);
        assertAll(
                () -> assertThat(MapSvg.draw(MapFiles.shop(), view)).isEqualTo(svg),
                () -> assertThat(svg).startsWith("<svg xmlns=\"http://www.w3.org/2000/svg\" class=\"test-map\"")
                        .endsWith("</svg>"),
                () -> assertThat(svg).isNotEqualTo(MapSvg.draw(map, map.view("The unit test").orElseThrow())));
    }

    @Test
    void escapesWordsAndDashesStandIns() {
        final String svg = MapSvg.draw(map, map.view("The whole service").orElseThrow());
        assertAll(
                () -> assertThat(svg).contains("aria-label=\"The shop &amp; its &lt;orders&gt;: The whole service\"")
                        .doesNotContain("<orders>"),
                () -> assertThat(svg).contains(">Black-box test</text>", ">never commits</text>", ">Fake stock</text>"),
                () -> assertThat(svg).contains("map-dashed", "clip-path=\"url(#" + MapSvg.id(map,
                        map.view("The whole service").orElseThrow()) + ")\""),
                () -> assertThat(svg).contains(">real code</text>", ">stand-in</text>",
                        ">what the test covers</text>"));
    }

    @Test
    void drawsEachKindOfPart() {
        final String svg = MapSvg.draw(map, map.view("The whole service").orElseThrow());
        assertAll(
                () -> assertThat(svg).contains("<ellipse class=\"map-paper\""),
                () -> assertThat(svg).contains(">A customer</text>", ">Report</text>", ">Clock</text>"),
                () -> assertThat(svg).contains("font-style=\"italic\" text-anchor=\"middle\">takes requests</text>"));
    }

    @Test
    void wobblesLinesFromAFixedSeed() {
        final Pen pen = new Pen(Jitter.of("map", "line"));
        final String line = pen.line(new Point(0, 0), new Point(600, 0));
        assertAll(
                () -> assertThat(line).isEqualTo(new Pen(Jitter.of("map", "line")).line(new Point(0, 0),
                        new Point(600, 0))),
                () -> assertThat(line).isNotEqualTo(new Pen(Jitter.of("map", "other")).line(new Point(0, 0),
                        new Point(600, 0))),
                () -> assertThat(line.split("M")).hasSize(3),
                () -> assertThat(Jitter.of("a", "b").next()).isBetween(0.0, 1.0));
    }

    @Test
    void drawsACallThatIsNotRightwardsFromTheBottomOfOneBoxToTheTopOfTheOther() {
        final List<String> lines = new ArrayList<>(MapFiles.SHOP_LINES);
        lines.add(lines.indexOf("arrow handler -> clock") + 1, "arrow tables -> handler");
        final TestMap within = MapReader.read(lines);
        final String svg = MapSvg.draw(within, within.view("The whole service").orElseThrow());
        final String plain = MapSvg.draw(map, map.view("The whole service").orElseThrow());

        assertThat(svg.split("class=\"map-ink\" d=", -1)).hasSize(plain.split("class=\"map-ink\" d=", -1).length + 1);
    }
}
