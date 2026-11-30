package io.github.fiftieshousewife.undertest.techniques.concurrency;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import org.junit.jupiter.api.Test;

/*
 * BEFORE: the box office's tests, written when one thread took every booking. Each customer books after the one
 * before has finished, so the steps inside reserve never mix with another customer's, and every test passes.
 */
class BoxOfficeExamplesTest {

    @Test
    void theLastSeatGoesToOneCustomer() {
        final BoxOffice office = BoxOffices.withSeats(1);
        assertAll(
                () -> assertThat(office.reserve()).as("the first customer gets a seat").isTrue(),
                () -> assertThat(office.reserve()).as("the second customer gets a seat").isFalse(),
                () -> assertThat(office.seatsLeft()).as("seats left").isZero());
    }

    @Test
    void aCancelledSeatIsForSaleAgain() {
        final BoxOffice office = BoxOffices.withSeats(1);
        office.reserve();
        office.cancel();
        assertAll(
                () -> assertThat(office.seatsLeft()).as("seats left after a cancellation").isEqualTo(1),
                () -> assertThat(office.reserve()).as("the next customer gets a seat").isTrue());
    }
}
