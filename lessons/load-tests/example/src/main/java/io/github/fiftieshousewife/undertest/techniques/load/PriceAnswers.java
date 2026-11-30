package io.github.fiftieshousewife.undertest.techniques.load;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** The price service's answer to GET /prices/{product}: the price as JSON, or 404 Not Found. */
public final class PriceAnswers {

    private static final String PATH = "/prices/";

    private PriceAnswers() {
    }

    public static void answer(final HttpExchange exchange, final Map<String, Integer> prices) throws IOException {
        final String product = exchange.getRequestURI().getPath().substring(PATH.length());
        final Integer cents = prices.get(product);
        if (cents == null) {
            send(exchange, 404, "{\"error\":\"no such product\"}");
        } else {
            send(exchange, 200, "{\"product\":\"" + product + "\",\"priceCents\":" + cents + ",\"currency\":\"CAD\"}");
        }
    }

    private static void send(final HttpExchange exchange, final int status, final String json) throws IOException {
        final byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
