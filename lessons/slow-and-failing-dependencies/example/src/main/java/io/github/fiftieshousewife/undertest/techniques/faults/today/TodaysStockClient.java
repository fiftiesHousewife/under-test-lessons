package io.github.fiftieshousewife.undertest.techniques.faults.today;

import io.github.fiftieshousewife.undertest.techniques.faults.StockAnswer;
import io.github.fiftieshousewife.undertest.techniques.faults.StockCheck;
import io.github.fiftieshousewife.undertest.techniques.faults.SupplierAnswers;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import tools.jackson.databind.json.JsonMapper;

/**
 * TODAY: no timeout, so a slow supplier holds up the shop for as long as it likes, and a dropped connection or a
 * broken answer escapes as an exception, so the customer sees an error page.
 */
public final class TodaysStockClient implements StockCheck {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private final HttpClient http = HttpClient.newHttpClient();
    private final URI supplier;

    public TodaysStockClient(final URI supplier) {
        this.supplier = supplier;
    }

    @Override
    public StockAnswer check(final String sku) {
        try {
            final HttpRequest request = SupplierAnswers.stockRequest(supplier, sku).build();
            return readOnTrust(http.send(request, HttpResponse.BodyHandlers.ofString()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    /* The units from a 200 answer, taken on trust: a body that isn't JSON throws, and missing units read as 0. */
    private static StockAnswer readOnTrust(final HttpResponse<String> answer) {
        if (answer.statusCode() != 200) {
            return SupplierAnswers.errorStatus(answer);
        }
        return StockAnswer.inStock(JSON.readTree(answer.body()).path("units").asInt());
    }
}
