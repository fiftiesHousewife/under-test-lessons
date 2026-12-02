package io.github.fiftieshousewife.undertest.techniques.faults.fixed;

import io.github.fiftieshousewife.undertest.techniques.faults.StockAnswer;
import io.github.fiftieshousewife.undertest.techniques.faults.StockCheck;
import io.github.fiftieshousewife.undertest.techniques.faults.SupplierAnswers;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * FIXED: a connect timeout, a response timeout, and a limit on the whole answer, so a slow supplier costs the shop a
 * known, short wait, and every failure (too slow, an answer that trickles in, a dropped connection, a broken answer)
 * becomes a clear "supplier unavailable".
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
        final HttpRequest request = SupplierAnswers.stockRequest(supplier, sku).timeout(responseTimeout).build();
        final CompletableFuture<HttpResponse<String>> answer =
                http.sendAsync(request, HttpResponse.BodyHandlers.ofString());
        try {
            return SupplierAnswers.read(answer.get(wholeAnswerLimit().toMillis(), TimeUnit.MILLISECONDS));
        } catch (TimeoutException e) {
            answer.cancel(true);
            return StockAnswer.supplierUnavailable("no whole answer within " + wholeAnswerLimit().toMillis() + " ms");
        } catch (ExecutionException e) {
            return failed(e.getCause());
        } catch (InterruptedException e) {
            answer.cancel(true);
            Thread.currentThread().interrupt();
            return StockAnswer.supplierUnavailable("the stock check was interrupted");
        }
    }

    /*
     * The response timeout stops only the wait for the answer's headers; a body that trickles in after them could
     * take for ever. So the whole answer, body included, gets the connect timeout and the response timeout together.
     */
    private Duration wholeAnswerLimit() {
        return connectTimeout.plus(responseTimeout);
    }

    /* A timeout says which limit ran out; any other failure is a failed connection. */
    private StockAnswer failed(final Throwable cause) {
        if (cause instanceof HttpTimeoutException timeout) {
            return StockAnswer.supplierUnavailable(whichLimit(timeout));
        }
        return StockAnswer.supplierUnavailable("the connection failed");
    }

    /* Which limit ran out, and how long it was: the connect timeout, or the response timeout. */
    private String whichLimit(final HttpTimeoutException timeout) {
        final boolean connecting = timeout instanceof HttpConnectTimeoutException;
        final Duration limit = connecting ? connectTimeout : responseTimeout;
        return (connecting ? "no connection within " : "no answer within ") + limit.toMillis() + " ms";
    }
}
