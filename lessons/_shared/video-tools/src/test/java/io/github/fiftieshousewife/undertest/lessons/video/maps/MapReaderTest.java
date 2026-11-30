package io.github.fiftieshousewife.undertest.lessons.video.maps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MapReaderTest {

    @Test
    void readsPartsArrowsAndViews() {
        final TestMap map = MapFiles.shop();
        final View unit = map.view("The unit test").orElseThrow();
        assertAll(
                () -> assertThat(map.title()).isEqualTo("The shop & its <orders>"),
                () -> assertThat(map.wiring().part("handler").orElseThrow())
                        .isEqualTo(new Part("handler", Kind.CODE, new Part.Label("Handler", "takes requests"))),
                () -> assertThat(map.wiring().arrows()).contains(new Arrow("tables", "database")),
                () -> assertThat(unit.getCaption()).isEqualTo("Only the handler."),
                () -> assertThat(unit.getStandIns().get(1).part().kind()).isEqualTo(Kind.CODE),
                () -> assertThat(unit.getStandIns().get(1).replaces()).containsExactly("tables", "database"),
                () -> assertThat(unit.getFrame()).isEqualTo(new View.Frame("Unit test", List.of("handler"))),
                () -> assertThat(map.view("The whole service").orElseThrow().getNotes())
                        .containsEntry("tables", "never commits"),
                () -> assertThat(map.view("missing")).isEmpty());
    }

    @Test
    void namesTheLineOfAMistake() {
        assertAll(
                () -> mistake(List.of("map M", "robot r \"R\""), "line 2: no kind of part \"robot\""),
                () -> mistake(List.of("map M", "code a \"A"), "line 2: a quote is left open"),
                () -> mistake(List.of("map M", "arrow a b"), "arrow <from> -> <to>"),
                () -> mistake(List.of("map M", "caption x"), "belongs inside a view"),
                () -> mistake(List.of("map M", "view V", "code a \"A\""), "belongs before the first view"),
                () -> mistake(List.of("map M", "view"), "a view needs a name"),
                () -> mistake(List.of("map M", "code"), "\"code\" is missing a word"),
                () -> mistake(List.of("map M", "view V", "stand-in s \"S\" for x"), "no part \"x\""),
                () -> mistake(List.of("map M", "view V", "stand-in s \"S\""), "\"for\" and the ids"));
    }

    @Test
    void checksEveryIdALineNames() {
        assertAll(
                () -> mistake(List.of("code a \"A\""), "no \"map <title>\" line"),
                () -> mistake(List.of("map M", "code a \"A\"", "code a \"B\""), "\"a\" is used twice"),
                () -> mistake(List.of("map M", "code a \"A\"", "arrow a -> b"), "an arrow name \"b\""),
                () -> mistake(List.of("map M", "code a \"A\"", "view V"), "has no frame line"),
                () -> mistake(List.of("map M", "code a \"A\"", "view V", "frame \"T\""), "frames no parts"),
                () -> mistake(List.of("map M", "code a \"A\"", "view V", "frame \"T\" z"), "frame name \"z\""),
                () -> mistake(withView("note z \"n\""), "notes name \"z\""),
                () -> mistake(withView("stand-in a \"S\" for a"), "\"a\" is used twice"),
                () -> mistake(withView("stand-in s \"S\" for a z"), "stand-ins name \"z\""));
    }

    private static List<String> withView(final String line) {
        final List<String> lines = new ArrayList<>(List.of("map M", "code a \"A\"", "view V", "frame \"T\" a"));
        lines.add(line);
        return lines;
    }

    private static void mistake(final List<String> lines, final String message) {
        assertThatIllegalArgumentException().isThrownBy(() -> MapReader.read(lines)).withMessageContaining(message);
    }
}
