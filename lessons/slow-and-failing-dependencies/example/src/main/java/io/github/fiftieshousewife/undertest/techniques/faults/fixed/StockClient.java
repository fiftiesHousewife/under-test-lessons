package io.github.fiftieshousewife.undertest.techniques.faults.fixed;

import io.github.fiftieshousewife.undertest.techniques.faults.StockAnswer;
import io.github.fiftieshousewife.undertest.techniques.faults.StockCheck;
import io.github.fiftieshousewife.undertest.techniques.faults.SupplierAnswers;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

/**
 * FIXED: a connect timeout and a response timeout, so a slow supplier costs the shop a known, short wait, and every
 * failure (too slow, a dropped connection, a broken answer) becomes a clear "supplier unavailable".
 */
public final class StockClient implements StockCheck {

    private final HttpClient http;
    private final URI supplier;
    private final Duration connectTimeout;
    private final Duration responseTimeout;

    public StockClient(final URI supplier, final Duration connectTimeout, final Duration responseTimeout) {
        this.http = HttpClient.newBuilder().connectTimeout(connectTimeout).build();
        this.supplier = supplier;
        this.connectTimeout = connectTimeout;
        this.responseTimeout = responseTimeout;
    }

    @Override
    public StockAnswer check(final String sku) {
        try {
            final HttpRequest request = SupplierAnswers.stockRequest(supplier, sku).timeout(responseTimeout).build();
            return SupplierAnswers.read(http.send(request, HttpResponse.BodyHandlers.ofString()));
        } catch (HttpTimeoutException e) {
            return StockAnswer.supplierUnavailable(whichLimit(e));
        } catch (IOException e) {
            return StockAnswer.supplierUnavailable("the connection failed");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return StockAnswer.supplierUnavailable("the stock check was interrupted");
        }
    }

    /* Which limit ran out, and how long it was: the connect timeout, or the response timeout. */
    private String whichLimit(final HttpTimeoutException timeout) {
        final boolean connecting = timeout instanceof HttpConnectTimeoutException;
        final Duration limit = connecting ? connectTimeout : responseTimeout;
        return (connecting ? "no connection within " : "no answer within ") + limit.toMillis() + " ms";
    }
}
