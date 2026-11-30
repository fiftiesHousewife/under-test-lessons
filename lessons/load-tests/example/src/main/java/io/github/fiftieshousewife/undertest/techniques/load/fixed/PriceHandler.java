package io.github.fiftieshousewife.undertest.techniques.load.fixed;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import io.github.fiftieshousewife.undertest.techniques.load.PriceAnswers;
import io.github.fiftieshousewife.undertest.techniques.load.PriceList;
import java.io.IOException;
import java.util.Map;

/**
 * FIXED: reads the price list once, when the service starts, into a map that no request changes. With nothing shared
 * to change, no request waits for another.
 */
public final class PriceHandler implements HttpHandler {

    private final Map<String, Integer> prices = Map.copyOf(PriceList.read());

    @Override
    public void handle(final HttpExchange exchange) throws IOException {
        PriceAnswers.answer(exchange, prices);
    }
}
