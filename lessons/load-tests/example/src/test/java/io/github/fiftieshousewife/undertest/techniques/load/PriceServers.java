package io.github.fiftieshousewife.undertest.techniques.load;

import io.github.fiftieshousewife.undertest.techniques.load.fixed.PriceHandler;
import io.github.fiftieshousewife.undertest.techniques.load.today.TodaysPriceHandler;
import java.util.Set;

/** The price service the tests and the load test start: the fixed one, or today's with -Pcode=today or answer. */
public final class PriceServers {

    private PriceServers() {
    }

    /** Starts the price service on a free port. */
    public static PriceServer start() {
        final boolean today = Set.of("today", "answer").contains(System.getProperty("code"));
        return new PriceServer(today ? new TodaysPriceHandler() : new PriceHandler());
    }
}
