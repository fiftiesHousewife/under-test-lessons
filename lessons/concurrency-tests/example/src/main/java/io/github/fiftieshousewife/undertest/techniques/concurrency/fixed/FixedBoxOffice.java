package io.github.fiftieshousewife.undertest.techniques.concurrency.fixed;

import io.github.fiftieshousewife.undertest.techniques.concurrency.BoxOffice;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * FIXED: the seats left are an AtomicInteger, and each change is one atomic step: reserve checks and takes a seat in a
 * single update, so no other thread can come between the check and the change, and cancel adds one in the same way.
 */
public final class FixedBoxOffice implements BoxOffice {

    private final AtomicInteger seats;

    public FixedBoxOffice(final int seats) {
        this.seats = new AtomicInteger(seats);
    }

    @Override
    public boolean reserve() {
        return seats.getAndUpdate(left -> left > 0 ? left - 1 : left) > 0;
    }

    @Override
    public void cancel() {
        seats.incrementAndGet();
    }

    @Override
    public int seatsLeft() {
        return seats.get();
    }
}
