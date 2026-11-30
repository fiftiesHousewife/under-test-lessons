package io.github.fiftieshousewife.undertest.techniques.concurrency;

import io.github.fiftieshousewife.undertest.techniques.concurrency.fixed.FixedBoxOffice;
import io.github.fiftieshousewife.undertest.techniques.concurrency.today.TodaysBoxOffice;
import java.util.Set;

/**
 * The box office the tests run against: the fixed one, or today's with -Pcode=today, and with -Pcode=answer, which
 * runs the exercise's answer against today's box office.
 */
public final class BoxOffices {

    private BoxOffices() {
    }

    /** A box office with this many seats left for the show. */
    public static BoxOffice withSeats(final int seats) {
        final boolean today = Set.of("today", "answer").contains(System.getProperty("code"));
        return today ? new TodaysBoxOffice(seats) : new FixedBoxOffice(seats);
    }
}
