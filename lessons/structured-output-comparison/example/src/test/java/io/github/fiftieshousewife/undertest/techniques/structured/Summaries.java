package io.github.fiftieshousewife.undertest.techniques.structured;

import io.github.fiftieshousewife.undertest.techniques.structured.fixed.FixedOrderSummary;
import io.github.fiftieshousewife.undertest.techniques.structured.today.TodaysOrderSummary;
import java.time.Clock;
import java.util.List;
import java.util.Set;

/**
 * The summary the tests run against: the fixed one, or today's with -Pcode=today (and with -Pcode=answer, which adds
 * the exercise's answer), and the order they summarise.
 */
public final class Summaries {

    public static final List<Line> ORDER = List.of(new Line("Tea", 250, 4), new Line("Biscuits", 120, 1));

    private Summaries() {
    }

    /** The summary in use, given the clock it should take the time from. */
    public static OrderSummary summary(final Clock clock) {
        return Set.of("today", "answer").contains(System.getProperty("code"))
                ? new TodaysOrderSummary(clock) : new FixedOrderSummary(clock);
    }

    static String jsonForTheOrder() {
        return summary(Clock.systemUTC()).json(ORDER);
    }
}
