package io.github.fiftieshousewife.undertest.techniques.testdata;

import static org.assertj.core.api.Assertions.assertThat;
import static org.instancio.Select.field;
import static org.instancio.Select.scope;

import org.instancio.Instancio;
import org.instancio.TargetSelector;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/* AFTER: each test sets only the fields it is about; Instancio fills in the rest, differently on each run. */
@ExtendWith(InstancioExtension.class)
class GeneratedDispatchTest {

    private static final TargetSelector DELIVERY_COUNTRY =
            field(Address::getCountry).within(scope(Order::getDeliveryAddress));

    private final Dispatch dispatch = Dispatches.chosen();

    @Test
    void aSmallOrderInAustraliaPaysTheDomesticRate() {
        final Order order = Instancio.of(Order.class)
                .set(DELIVERY_COUNTRY, "Australia")
                .set(field(Order::getSubtotal), 4_500L)
                .create();
        assertThat(dispatch.chargeFor(order)).as("delivery charge for %s", order).isEqualTo(995);
    }

    @Test
    void anOrderOf100DollarsOrMoreShipsFreeInAustralia() {
        final Order order = Instancio.of(Order.class)
                .set(DELIVERY_COUNTRY, "Australia")
                .set(field(Order::getSubtotal), 10_000L)
                .create();
        assertThat(dispatch.chargeFor(order)).as("delivery charge for %s", order).isZero();
    }

    @Test
    void anOrderAbroadPaysTheOverseasRate() {
        final Order order = Instancio.of(Order.class)
                .set(DELIVERY_COUNTRY, "New Zealand")
                .set(field(Address::getCountry).within(scope(Customer::getBillingAddress)), "Australia")
                .create();
        assertThat(dispatch.chargeFor(order)).as("delivery charge for %s", order).isEqualTo(2_995);
    }
}
