package io.github.fiftieshousewife.undertest.techniques.structured.today;

import io.github.fiftieshousewife.undertest.techniques.structured.Line;
import io.github.fiftieshousewife.undertest.techniques.structured.OrderSummary;
import io.github.fiftieshousewife.undertest.techniques.structured.SummaryJson;
import java.time.Clock;
import java.util.List;

/**
 * TODAY, with two bugs: the total adds up each line's price, and forgets how many were bought; and the time comes from
 * the machine's own clock, not the clock the summary is given.
 */
public final class TodaysOrderSummary implements OrderSummary {

    private final SummaryJson writer;

    public TodaysOrderSummary(final Clock clock) {
        this.writer = new SummaryJson(Clock.systemUTC()); // TODAY, too: ignores the clock it is given
    }

    @Override
    public String json(final List<Line> lines) {
        return writer.write(lines, lines.stream().mapToInt(Line::pricePence).sum());
    }
}
