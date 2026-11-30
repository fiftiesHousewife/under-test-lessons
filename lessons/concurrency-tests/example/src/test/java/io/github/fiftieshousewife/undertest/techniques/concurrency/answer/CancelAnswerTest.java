package io.github.fiftieshousewife.undertest.techniques.concurrency.answer;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import io.github.fiftieshousewife.undertest.techniques.concurrency.BoxOffice;
import io.github.fiftieshousewife.undertest.techniques.concurrency.BoxOfficeLincheckTest;
import io.github.fiftieshousewife.undertest.techniques.concurrency.BoxOffices;
import io.github.fiftieshousewife.undertest.techniques.concurrency.ShortLincheckFailures;
import org.jetbrains.lincheck.Lincheck;
import org.jetbrains.lincheck.datastructures.Operation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/*
 * THE EXERCISE'S ANSWER: a Lincheck test of returns. The show is sold out, and customers hand seats back from two
 * threads at once. Run it against today's box office with -Pcode=answer: two cancellations made together can put
 * back one seat, not two, so a seat is lost from sale.
 */
@ExtendWith(ShortLincheckFailures.class)
public class CancelAnswerTest {

    private final BoxOffice office = BoxOffices.withSeats(0);

    @Operation
    public void cancel() {
        office.cancel();
    }

    @Operation
    public int seatsLeft() {
        return office.seatsLeft();
    }

    @Test
    void customersCancellingTogetherPutEverySeatBack() {
        assertDoesNotThrow(() -> Lincheck.runConcurrentTest(BoxOfficeLincheckTest.settings(), getClass()));
    }
}
