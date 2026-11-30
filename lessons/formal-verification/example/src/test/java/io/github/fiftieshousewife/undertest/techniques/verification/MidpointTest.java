package io.github.fiftieshousewife.undertest.techniques.verification;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/*
 * The open proof made concrete: the midpoint of two indexes in an array of a billion and a half numbers, without the
 * array. It must lie between them. Today's midpoint adds them first, and the sum wraps round to a negative number.
 */
class MidpointTest {

    private static final int LOW = 1_200_000_000;
    private static final int HIGH = 1_500_000_000;

    @Test
    void theMidpointOfTwoLargeIndexesLiesBetweenThem() {
        assertThat(Searches.current().midpoint(LOW, HIGH)).as("the midpoint of %,d and %,d", LOW, HIGH)
                .isBetween(LOW, HIGH);
    }
}
