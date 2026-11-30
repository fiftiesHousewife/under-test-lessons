package io.github.fiftieshousewife.undertest.techniques.load;

import java.util.Map;

/** The shop's price list, in Canadian cents, as the shop's database holds it. */
public final class PriceList {

    private PriceList() {
    }

    public static Map<String, Integer> read() {
        return Map.of("tent", 24_999, "sleeping-bag", 8_999, "stove", 5_499);
    }
}
