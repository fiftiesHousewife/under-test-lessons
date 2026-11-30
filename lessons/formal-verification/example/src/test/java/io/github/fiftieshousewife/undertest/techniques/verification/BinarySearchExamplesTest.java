package io.github.fiftieshousewife.undertest.techniques.verification;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/*
 * The example tests: small sorted arrays, a number at the start, the middle and the end, and one that isn't there.
 * They pass on today's code and on the fix: no array here comes near a billion numbers.
 */
class BinarySearchExamplesTest {

    private static final int[] ORDER_NUMBERS = {1001, 1004, 1009, 1012, 1020, 1033, 1047};

    private final BinarySearch search = Searches.current();

    @Test
    void findsTheFirstNumber() {
        assertThat(search.indexOf(ORDER_NUMBERS, 1001)).isZero();
    }

    @Test
    void findsTheMiddleAndTheLastNumbers() {
        assertThat(new int[] {search.indexOf(ORDER_NUMBERS, 1012), search.indexOf(ORDER_NUMBERS, 1047)})
                .containsExactly(3, 6);
    }

    @Test
    void saysMinusOneForANumberThatIsNotThere() {
        assertThat(search.indexOf(ORDER_NUMBERS, 1010)).isEqualTo(-1);
    }
}
