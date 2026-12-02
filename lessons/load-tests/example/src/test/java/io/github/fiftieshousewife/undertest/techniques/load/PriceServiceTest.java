package io.github.fiftieshousewife.undertest.techniques.load;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTimeout;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/* BEFORE: ordinary tests send one request at a time. They pass on today's code: no caller waits for another. */
class PriceServiceTest {

    private final PriceServer service = PriceServers.start();

    @AfterEach
    void stop() {
        service.close();
    }

    @Test
    void aTentCosts249DollarsAnd99Cents() throws IOException, InterruptedException {
        final HttpResponse<String> answer = get("/prices/tent");
        assertAll(
                () -> assertThat(answer.statusCode()).isEqualTo(200),
                () -> assertThat(answer.body())
                        .isEqualTo("{\"product\":\"tent\",\"priceCents\":24999,\"currency\":\"CAD\"}"));
    }

    @Test
    void anUnknownProductIsNotFound() throws IOException, InterruptedException {
        assertThat(get("/prices/canoe").statusCode()).isEqualTo(404);
    }

    @Test
    void fivePricesInARowComeBackWithinOneSecond() throws IOException, InterruptedException {
        get("/prices/stove"); // the first request loads the JDK's HTTP classes, so it isn't timed
        assertTimeout(Duration.ofSeconds(1), () -> {
            for (int request = 0; request < 5; request++) {
                get("/prices/tent");
            }
        });
    }

    private HttpResponse<String> get(final String path) throws IOException, InterruptedException {
        try (HttpClient client = HttpClient.newHttpClient()) {
            final HttpRequest request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + service.port() + path))
                    .build();
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }
}
