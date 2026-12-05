package io.github.fiftieshousewife.undertest.techniques.afterrelease;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;
import java.time.Duration;
import java.util.Set;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * The release the checks run against: the one at the address -PreleaseUrl gives, or, with none, the chosen release
 * started on this machine from its own settings file: today's with -Pcode=today or -Pcode=answer, else the fixed one.
 */
public final class Release implements BeforeAllCallback, AfterAllCallback {

    private static final Duration FIVE_SECONDS = Duration.ofSeconds(5);

    private ShopService startedHere;
    private String address;

    @Override
    public void beforeAll(final ExtensionContext context) {
        address = System.getProperty("releaseUrl", "");
        if (address.isBlank()) {
            final boolean today = Set.of("today", "answer").contains(System.getProperty("code"));
            startedHere = ShopService.start(ShopSettings.release(today ? "today" : "fixed"));
            address = startedHere.address();
        }
    }

    /** Every check's requests: to the release, reading only, and given five seconds to connect and to answer. */
    public RequestSpecification requests() {
        return requestsTo(address);
    }

    static RequestSpecification requestsTo(final String address) {
        return new RequestSpecBuilder().setBaseUri(address).addFilter(new ReadOnly())
                .setConfig(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .connectTimeout(FIVE_SECONDS).readTimeout(FIVE_SECONDS)))
                .build();
    }

    @Override
    public void afterAll(final ExtensionContext context) {
        if (startedHere != null) {
            startedHere.close();
        }
    }
}
