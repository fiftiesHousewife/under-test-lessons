package io.github.fiftieshousewife.undertest.techniques.concurrency.today;

import io.github.fiftieshousewife.undertest.techniques.concurrency.BoxOffice;

/**
 * TODAY: the box office as it has run for years, written when one thread took every booking. The seats left are a
 * plain field: reserve checks there's a seat, then takes it, in two steps, and cancel adds one back. Two threads can
 * both pass the check before either takes the seat, so both customers get the last one.
 */
public final class TodaysBoxOffice implements BoxOffice {

    private int seats;

    public TodaysBoxOffice(final int seats) {
        this.seats = seats;
    }

    @Override
    public boolean reserve() {
        if (seats > 0) {
            seats = seats - 1;
            return true;
        }
        return false;
    }

    @Override
    public void cancel() {
        seats = seats + 1;
    }

    @Override
    public int seatsLeft() {
        return seats;
    }
}
