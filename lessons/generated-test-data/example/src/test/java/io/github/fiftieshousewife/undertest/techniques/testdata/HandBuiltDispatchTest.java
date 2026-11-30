package io.github.fiftieshousewife.undertest.techniques.testdata;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/* BEFORE: every test builds its order by hand, typing out every field, and they all pass on today's dispatch. */
class HandBuiltDispatchTest {

    private final Dispatch dispatch = Dispatches.chosen();

    @Test
    void aSmallOrderInAustraliaPaysTheDomesticRate() {
        final Address home = Address.builder().line1("12 Harbour Street").line2("").suburb("Sydney")
                .state("NSW").postcode("2000").country("Australia").build();
        final Customer ava = Customer.builder().name("Ava Nguyen").email("ava.nguyen@example.com")
                .phone("0412 345 678").billingAddress(home).build();
        final Order order = Order.builder().orderNumber("A-1001").customer(ava).deliveryAddress(home)
                .subtotal(4_500).placedOn(LocalDate.of(2026, 3, 2)).build();
        assertThat(dispatch.chargeFor(order)).as("delivery charge").isEqualTo(995);
    }

    @Test
    void anOrderOf100DollarsOrMoreShipsFreeInAustralia() {
        final Address flat = Address.builder().line1("7 Collins Lane").line2("").suburb("Melbourne")
                .state("VIC").postcode("3000").country("Australia").build();
        final Customer liam = Customer.builder().name("Liam Walker").email("liam.walker@example.com")
                .phone("0423 456 789").billingAddress(flat).build();
        final Order order = Order.builder().orderNumber("A-1002").customer(liam).deliveryAddress(flat)
                .subtotal(12_000).placedOn(LocalDate.of(2026, 3, 9)).build();
        assertThat(dispatch.chargeFor(order)).as("delivery charge").isZero();
    }

    @Test
    void anOrderAbroadPaysTheOverseasRate() {
        final Address house = Address.builder().line1("3 Queen Street").line2("").suburb("Auckland")
                .state("AUK").postcode("1010").country("New Zealand").build();
        final Customer mia = Customer.builder().name("Mia Taylor").email("mia.taylor@example.com")
                .phone("021 555 0199").billingAddress(house).build();
        final Order order = Order.builder().orderNumber("A-1003").customer(mia).deliveryAddress(house)
                .subtotal(6_000).placedOn(LocalDate.of(2026, 3, 16)).build();
        assertThat(dispatch.chargeFor(order)).as("delivery charge").isEqualTo(2_995);
    }

    @Test
    void theLabelShowsTheNameAndDeliveryAddress() {
        final Address unit = Address.builder().line1("40 Eagle Terrace").line2("").suburb("Brisbane")
                .state("QLD").postcode("4000").country("Australia").build();
        final Customer noah = Customer.builder().name("Noah Brown").email("noah.brown@example.com")
                .phone("0434 567 890").billingAddress(unit).build();
        final Order order = Order.builder().orderNumber("A-1004").customer(noah).deliveryAddress(unit)
                .subtotal(3_000).placedOn(LocalDate.of(2026, 3, 23)).build();
        assertThat(dispatch.labelFor(order)).as("label")
                .containsExactly("Noah Brown", "40 Eagle Terrace", "Brisbane QLD 4000", "Australia");
    }
}
