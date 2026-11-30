package io.github.fiftieshousewife.undertest.techniques.load.today;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import io.github.fiftieshousewife.undertest.techniques.load.PriceAnswers;
import io.github.fiftieshousewife.undertest.techniques.load.PriceList;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * TODAY: reads the price list again for every request, into one map that every request shares. So that two requests
 * never fill the map at once, the whole handler is synchronized: requests take turns, and each waits for all before it.
 */
public final class TodaysPriceHandler implements HttpHandler {

    private static final long DATABASE_MILLIS = 20;

    private final Map<String, Integer> prices = new HashMap<>();

    @Override
    public synchronized void handle(final HttpExchange exchange) throws IOException {
        prices.clear();
        prices.putAll(readPriceList());
        PriceAnswers.answer(exchange, prices);
    }

    private static Map<String, Integer> readPriceList() {
        // Reading the price list from the shop's database takes about 20 ms. Only today's code reads it on every
        // request, so only today's code sleeps, to stand in for that read.
        try {
            Thread.sleep(DATABASE_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return PriceList.read();
    }
}
