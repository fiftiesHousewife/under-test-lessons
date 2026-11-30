package io.github.fiftieshousewife.undertest.lessons.video.maps;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class LayoutTest {

    private final TestMap map = MapFiles.shop();

    @Test
    void putsPartsInColumnsByHowManyCallsTheyAreFromTheCaller() {
        assertThat(Slots.columns(map.wiring())).containsEntry("customer", 0).containsEntry("handler", 1)
                .containsEntry("tables", 2).containsEntry("database", 3).containsEntry("stock", 2);
    }

    @Test
    void drawsAStandInWhereThePartsItReplacesWere() {
        final Layout.Plan plan = Layout.of(map, map.view("The unit test").orElseThrow());
        final Layout.Placed list = plan.placed("list").orElseThrow();
        assertAll(
                () -> assertThat(plan.placed().stream().map(placed -> placed.part().id()))
                        .containsExactly("test", "handler", "list", "stock", "report", "clock"),
                () -> assertThat(list.standIn()).isTrue(),
                () -> assertThat(list.box().left()).isEqualTo(plan.placed("stock").orElseThrow().box().left()),
                () -> assertThat(plan.placed("handler").orElseThrow().box().left())
                        .isGreaterThan(plan.placed("test").orElseThrow().box().right()),
                () -> assertThat(plan.arrows()).contains(new Arrow("test", "handler"), new Arrow("handler", "list"))
                        .doesNotContain(new Arrow("list", "list")));
    }

    @Test
    void closesUpEmptyColumnsAndCentresShortOnes() {
        final View view = View.builder().name("V").caption("").frame(new View.Frame("T", List.of("handler")))
                .standIns(List.of(new StandIn(map.wiring().part("customer").orElseThrow(),
                        List.of("customer", "handler")))).notes(Map.of()).build();
        final Layout.Plan plan = Layout.of(map, view);
        final Box customer = plan.placed("customer").orElseThrow().box();
        final Box tables = plan.placed("tables").orElseThrow().box();
        assertAll(
                () -> assertThat(customer.left()).isEqualTo(Layout.MARGIN),
                () -> assertThat(tables.left()).isLessThan(customer.right() + 100),
                () -> assertThat(customer.centre().y()).isGreaterThan(tables.centre().y()),
                () -> assertThat(plan.size().x()).isGreaterThan(plan.placed("database").orElseThrow().box().right()));
    }

    @Test
    void makesARoomyPartWideEnoughForItsWords() {
        final Part part = new Part("p", Kind.CODE, new Part.Label("AVeryLongClassNameIndeed", "short"));
        assertAll(
                () -> assertThat(Layout.width(part)).isGreaterThan(300),
                () -> assertThat(Layout.width(new Part("q", Kind.CODE, new Part.Label("A", "")))).isEqualTo(170));
    }
}
