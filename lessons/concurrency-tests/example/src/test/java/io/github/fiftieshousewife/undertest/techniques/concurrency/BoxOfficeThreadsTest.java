package io.github.fiftieshousewife.undertest.techniques.concurrency;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/*
 * BEFORE, TOO: a test that starts threads itself. Two customers wait at a gate, then book the last seat together.
 * It passes almost every run on today's box office: the two steps inside reserve take a few nanoseconds, so the
 * threads seldom meet between them. Whether they do is up to the machine, so the test can't be relied on.
 */
class BoxOfficeThreadsTest {

    @Test
    void twoCustomersBookingAtOnceGetOneSeat() throws InterruptedException {
        final BoxOffice office = BoxOffices.withSeats(1);
        final CountDownLatch gate = new CountDownLatch(1);
        final AtomicInteger seatsSold = new AtomicInteger();
        final Runnable customer = () -> {
            waitAt(gate);
            if (office.reserve()) {
                seatsSold.incrementAndGet();
            }
        };
        final Thread first = Thread.ofPlatform().start(customer);
        final Thread second = Thread.ofPlatform().start(customer);
        gate.countDown();
        first.join();
        second.join();
        assertThat(seatsSold.get()).as("seats sold to two customers").isEqualTo(1);
    }

    private static void waitAt(final CountDownLatch gate) {
        try {
            gate.await();
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
